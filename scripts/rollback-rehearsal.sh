#!/usr/bin/env bash
# RELEASE-01: rehearses going back to an older release, on one database (docs/releases.md).
#
#   DB_PASSWORD=... SEED_PASSWORD=... bash scripts/rollback-rehearsal.sh <newer image> <older image>
#
# older release (empty database) -> newer release -> back to the older one -> newer again -> reset.
# Each step does some work through the API and then checks that the change of release kept all data.
# It uses its own Compose project, so it never touches the database of a normal local run.
set -euo pipefail

newer=${1:?Give the newer image}
older=${2:?Give the older image}
: "${DB_PASSWORD:?Set DB_PASSWORD}" "${SEED_PASSWORD:?Set SEED_PASSWORD}"

export COMPOSE_PROJECT_NAME=techone-rollback
export COMPOSE_FILE=docker-compose.yml:docker-compose.test.yml
export COMPOSE_PATH_SEPARATOR=:
export DB_NAME=techone DB_USER=techone
export PORT=${PORT:-4567}
export APP_IMAGE=$older
api=http://localhost:$PORT

fail() {
  echo "::error::$*"
  docker compose ps --all || true
  docker compose logs --no-color --tail 40 app || true
  exit 1
}

report() {
  echo "$*"
  if [ -n "${GITHUB_STEP_SUMMARY:-}" ]; then echo "$*" >> "$GITHUB_STEP_SUMMARY"; fi
}

sql() {
  docker compose exec -T db psql --username techone --dbname techone --no-align --tuples-only \
    --set ON_ERROR_STOP=1 --command "$1" < /dev/null | tr -d '\r'
}

# Starts the app from an image on the current database, and waits until /health answers 200.
deploy() {
  APP_IMAGE=$1
  local start=$SECONDS
  docker compose up --detach --no-build || fail "$APP_IMAGE didn't start"
  until curl --silent --fail --max-time 5 --output /dev/null "$api/health"; do
    [ $((SECONDS - start)) -lt 120 ] || fail "/health didn't answer 200 within 2 minutes on $APP_IMAGE"
    sleep 1
  done
  took=$((SECONDS - start))
}

migrations() {
  sql "SELECT string_agg(version, ', ' ORDER BY installed_rank) FROM flyway_schema_history WHERE success AND version IS NOT NULL"
}

# Everything that customers and staff have saved. Releases before RETURN-01 have no table of returns.
saved_data() {
  sql "SELECT 'product', id, available_stock FROM product ORDER BY id"
  sql "SELECT 'order', id, customer_id, status FROM customer_order ORDER BY id"
  sql "SELECT 'line', id, order_id, product_id, quantity, unit_price FROM order_line ORDER BY id"
  if [ -n "$(sql "SELECT to_regclass('return_request')")" ]; then
    sql "SELECT 'return', id, order_line_id, status FROM return_request ORDER BY id"
  fi
}

same_data() {
  [ "$(saved_data)" = "$1" ] || fail "$2: the saved data changed. Before: $1. After: $(saved_data)"
}

# post <account> <path> <JSON body> <expected status>: sends a request as a seed account.
post() {
  local token status
  token=$(curl --silent --max-time 10 --header 'Content-Type: application/json' \
    --data "{\"email\":\"$1\",\"password\":\"$SEED_PASSWORD\"}" "$api/sign-in" | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')
  [ -n "$token" ] || fail "$1 can't sign in"
  status=$(curl --silent --max-time 10 --output /dev/null --write-out '%{http_code}' \
    --header "Authorization: Bearer $token" --header 'Content-Type: application/json' --data "$3" "$api$2")
  [ "$status" = "$4" ] || fail "POST $2 answered $status instead of $4"
}

customer=customer1@techone.test
staff=staff1@techone.test
cable='{"lines":[{"productId":3,"quantity":1}]}'

trap 'docker compose down --volumes > /dev/null 2>&1 || true' EXIT
docker compose down --volumes > /dev/null 2>&1

report "## Rollback rehearsal"
report "- Newer: \`$newer\`"
report "- Older: \`$older\`"
report ""
report "| Step | Ready after | Migrations in the database | Checked |"
report "|---|---|---|---|"

deploy "$older"
seed=$(saved_data)
post "$customer" /orders "$cable" 201
report "| 1. Older release, empty database | $took s | $(migrations) | seed data loaded, a customer placed an order |"

before=$(saved_data)
deploy "$newer"
same_data "$before" "Upgrade"
newer_migrations=$(migrations)
post "$customer" /orders "$cable" 201
order=$(sql "SELECT max(id) FROM customer_order")
post "$staff" "/orders/$order/ship" '' 200
post "$staff" "/orders/$order/deliver" '' 200
line=$(sql "SELECT id FROM order_line WHERE order_id = $order")
post "$customer" /returns "{\"orderLineId\":$line}" 201
report "| 2. Upgrade to the newer release | $took s | $newer_migrations | all data kept; an order was placed, delivered, and its return requested |"

before=$(saved_data)
deploy "$older"
same_data "$before" "Rollback"
[ "$(migrations)" = "$newer_migrations" ] || fail "The rollback changed the applied migrations"
warning=$(docker compose logs --no-color --no-log-prefix app | grep 'newer than the latest available migration' || true)
post "$customer" /orders "$cable" 201
report "| 3. **Rollback to the older release** | $took s | $(migrations) | all data kept, also the return; a customer placed another order |"

before=$(saved_data)
deploy "$newer"
same_data "$before" "Upgrade after the rollback"
post "$staff" "/orders/$order/ship" '' 409
report "| 4. Newer release again | $took s | $(migrations) | all data kept; the delivered order can't be shipped again |"

docker compose down --volumes
deploy "$newer"
same_data "$seed" "Reset"
post "$customer" /orders "$cable" 201
report "| 5. Reset (\`docker compose down -v\`) | $took s | $(migrations) | only the seed data is there; a customer can order |"

report ""
report "Flyway's message during the rollback: ${warning:-none, both releases have the same migrations}"
