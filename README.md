# TechOne
Small online technology store: product catalogue, stock that can't be oversold, simulated orders, and return requests that only staff can approve and restock.

- **Use it:** [install a release](#install-a-release), then follow the [quick-start guide](docs/quick-start.md) for customers and staff.
- **Read about it:** the [final report](docs/final-report.md), and the [evidence index](docs/evidence-index.md) with a link to everything else.
- **Scope:** what is in and out, and why, is in [docs/scope.md](docs/scope.md).

## Tech stack

| Part | Choice |
|---|---|
| Language | Java 21 |
| Build | Maven (3.9 or newer) |
| Tests | JUnit 5 |
| Version control | Git / GitHub |
| Continuous integration | GitHub Actions |
| Database | PostgreSQL 17 |
| Database migrations | Flyway |
| Web server | Java built-in HTTP server, no framework |
| Browser pages | Plain HTML, CSS and JavaScript served by the app, no framework. The customer page (UI-01) and the staff page (UI-02) only call the JSON API |
| Packaging and local run | Docker and Docker Compose |

## Run the app with Docker

Requirements: Docker Desktop, or Docker Engine with Docker Compose. You don't need Java or Maven for this.

1. In the project folder, create your local settings file `.env` by copying `.env.example`. `.env` holds the database name, user and password, the password of the seed accounts and the app's port. Git ignores it, so it is never committed. The values in `.env.example` work as they are for a local run.
   - Windows (PowerShell): `Copy-Item .env.example .env`
   - macOS or Linux: `cp .env.example .env`
2. Start the app and the database:
   ```
   docker compose up --build
   ```
   The first start creates the database. On a very slow disk the app can start before the database is ready, and stop with "the database system is starting up". Then run the same command again ([D-14](docs/defect-log.md)).
3. Open http://localhost:4567/health. It returns `{"status":"UP"}` when the app can reach the database.
4. Open http://localhost:4567/products to see the product catalogue as JSON: id, name, category, price, available stock, and `outOfStock` for products with no stock. The products are synthetic seed data.

5. Open http://localhost:4567/ for the customer pages: the products with their stock, signing in, ordering one or more products, your orders with the last return day of each item, requesting a return and following it. Sign in with a customer account (below). The pages only call the JSON API, so every rule and every refusal comes from the app, with its reason.
6. Open http://localhost:4567/staff.html for the staff page: the returns waiting for a decision, recording a returned item, marking orders as shipped and delivered, and changing stock. Sign in with the staff account (below). Anyone can open the page, but the app refuses everyone who isn't staff. Two things aren't listed there yet: orders waiting to be shipped (CR-18) and approved returns (CR-19). So staff use the order's number, and note a return's number and the date when they approve it.

Stop it with `Ctrl+C`, or with `docker compose down` from another terminal.

The app listens on port 4567. If that port is busy on your machine, change `PORT` in `.env`.

### Install a release

`main` can hold work that isn't released yet. To install a release, clone the project into a new folder and use the release's tag:

```
git clone https://github.com/GKB-Ninja/TechOne.git TechOne-v1.0.0
cd TechOne-v1.0.0
git checkout v1.0.0
```

Git answers with a message about a "detached HEAD". That is expected.

- **Use a folder name you don't have yet.** Docker Compose names the containers and the database after the folder. In a second folder called `TechOne`, the release would use the first one's database, with its old data and passwords.
- **If TechOne already runs from another folder, stop it first:** run `docker compose down` in that folder. Both use port 4567.

Then follow the steps above, starting with `.env`: without it, every `docker compose` command stops with "Copy .env.example to .env first". `docker compose up --build` builds the app from the tag's code, the same code as in the Docker image that CI built for that release.

To replace an installed release with a newer one and keep its data, stay in the same folder: [back up the database](docs/releases.md#back-up-the-database-first), then run `git fetch --tags`, `git checkout` with the new tag, and `docker compose up --build`.

The releases, how to go back to the previous one, and the known limitations: [docs/releases.md](docs/releases.md).

### Sign in

The seed data has three synthetic accounts: `customer1@techone.test` and `customer2@techone.test` are customers, `staff1@techone.test` is staff. They all use the password in `SEED_PASSWORD` in `.env`, which is `change-me` unless you changed it. The repository holds no password or password hash: the first time the app starts on an empty database, it saves a hash of `SEED_PASSWORD` for each account.

Sign in with a POST to `/sign-in`:

- Windows (PowerShell):
  ```
  Invoke-RestMethod -Method Post -Uri http://localhost:4567/sign-in -ContentType "application/json" -Body '{"email":"staff1@techone.test","password":"change-me"}'
  ```
- macOS or Linux:
  ```
  curl -X POST http://localhost:4567/sign-in -H "Content-Type: application/json" -d '{"email":"staff1@techone.test","password":"change-me"}'
  ```

The answer has a `token` and the account's `role`, `CUSTOMER` or `STAFF`. A wrong email or password gets 401. Send the token as `Authorization: Bearer <token>` with later requests. Staff-only actions, such as changing a product's stock, answer 401 without a valid token and 403 to customers. Sessions are kept in memory, so they end when the app restarts.

If you change `SEED_PASSWORD` later, the accounts keep the password they already have. Reset the database (below) to use the new one.

### Place an order

A signed-in customer places an order with a POST to `/orders`. The body lists each product's `productId` (the `id` in `/products`) and the `quantity`. Sign in as a customer first and send the token:

- Windows (PowerShell):
  ```
  $token = (Invoke-RestMethod -Method Post -Uri http://localhost:4567/sign-in -ContentType "application/json" -Body '{"email":"customer1@techone.test","password":"change-me"}').token
  Invoke-RestMethod -Method Post -Uri http://localhost:4567/orders -Headers @{Authorization = "Bearer $token"} -ContentType "application/json" -Body '{"lines":[{"productId":1,"quantity":2}]}'
  ```
- macOS or Linux:
  ```
  TOKEN=$(curl -s -X POST http://localhost:4567/sign-in -H "Content-Type: application/json" -d '{"email":"customer1@techone.test","password":"change-me"}' | sed 's/.*"token":"\([^"]*\)".*/\1/')
  curl -X POST http://localhost:4567/orders -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"lines":[{"productId":1,"quantity":2}]}'
  ```

The answer is 201 with the order: its `id`, `customerId`, `status` (`PAID`, because the simulated payment always succeeds) and its lines, each with the price at the time of the order. The stock of every product in the order goes down, and `/products` shows the new stock.

The order is all or nothing. If any product doesn't have enough stock, the answer is 409 and no stock changes. It lists every short product with its `productId`, `name` and `availableStock`, for example `{"error":"Not enough stock","shortProducts":[{"productId":3,"name":"Wireless mouse","availableStock":0}]}` (change CH-2). A product on two lines is listed once, with the stock it had before the order. A product id that doesn't exist is listed with no name and stock 0. A quantity below 1, an empty order or a body that isn't this JSON gets 400. Without a valid token the answer is 401. Staff accounts get 403: only customers order (the client's decision, 2026-12-16), so staff who want to buy use a separate customer account.

### Follow an order until it is delivered

An order moves `CREATED` → `PAID` → `SHIPPED` → `DELIVERED`, one step at a time. Placing it already pays it. The next two steps are POST requests with a staff account's token, without a body:

- `/orders/<id>/ship`: staff handed the order to the delivery service.
- `/orders/<id>/deliver`: the delivery service delivered it. The service is simulated, so staff send its message. The time of delivery is saved.

- Windows (PowerShell):
  ```
  $staff = (Invoke-RestMethod -Method Post -Uri http://localhost:4567/sign-in -ContentType "application/json" -Body '{"email":"staff1@techone.test","password":"change-me"}').token
  Invoke-RestMethod -Method Post -Uri http://localhost:4567/orders/1/ship -Headers @{Authorization = "Bearer $staff"}
  Invoke-RestMethod -Method Post -Uri http://localhost:4567/orders/1/deliver -Headers @{Authorization = "Bearer $staff"}
  ```
- macOS or Linux:
  ```
  STAFF=$(curl -s -X POST http://localhost:4567/sign-in -H "Content-Type: application/json" -d '{"email":"staff1@techone.test","password":"change-me"}' | sed 's/.*"token":"\([^"]*\)".*/\1/')
  curl -X POST http://localhost:4567/orders/1/ship -H "Authorization: Bearer $STAFF"
  curl -X POST http://localhost:4567/orders/1/deliver -H "Authorization: Bearer $STAFF"
  ```

The answer is 200 with the order's `id` and new `status`. Skipping, repeating or reversing a step gets 409 and changes nothing. An order that doesn't exist gets 404, a customer's token 403, and no valid token 401.

A signed-in customer sees their own orders, and only those, with a GET to `/orders`. Each order has its `id`, `status`, `lines` and, once it is delivered, `deliveredAt` (in UTC). Each line has its `id`, `productId`, `quantity` and `unitPrice`, and once the order is delivered, `lastReturnDay`: the last day a return of that line can be requested, day 30 for a laptop and day 14 for everything else (change CH-1).

### Request a return

A signed-in customer asks to return one whole line of a delivered order with a POST to `/returns`. The body names the line by its `id` from the order list:

- Windows (PowerShell):
  ```
  Invoke-RestMethod -Method Post -Uri http://localhost:4567/returns -Headers @{Authorization = "Bearer $token"} -ContentType "application/json" -Body '{"orderLineId":1}'
  ```
- macOS or Linux:
  ```
  curl -X POST http://localhost:4567/returns -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"orderLineId":1}'
  ```

The answer is 201 with the request: its `id`, `orderLineId`, `status` (`REQUESTED`) and `requestedAt`. A return can be requested from the delivery until midnight at the end of the line's last day, store time (Turkey): day 30 for a laptop, day 14 for everything else. For an order delivered on 1 March, a laptop until the end of 31 March, other items until the end of 15 March. Each line can have only one request, whatever happened to it.

A line that doesn't exist, or isn't on one of the customer's own orders, gets 404. An order that isn't delivered yet, a request after the last return day and a second request for the same line get 409 with the reason. Staff accounts get 403, no valid token 401, and a body that isn't this JSON 400. The rules are decision table DT-1 in [docs/srs.md](docs/srs.md).

### Follow a return

A return moves `REQUESTED` → `APPROVED` or `REJECTED`, and `APPROVED` → `RESTOCKED` or `CLOSED`. Every change is saved with its time and the user who made it. Staff approve or reject a return, and then record what happened to the item (both below).

A signed-in customer sees their own returns, and only those, with a GET to `/returns`. Staff see the returns waiting for a decision, oldest first, with a GET to `/returns/waiting`. `$staff` and `$STAFF` hold a staff account's token, as in "Follow an order until it is delivered":

- Windows (PowerShell):
  ```
  Invoke-RestMethod -Uri http://localhost:4567/returns -Headers @{Authorization = "Bearer $token"}
  Invoke-RestMethod -Uri http://localhost:4567/returns/waiting -Headers @{Authorization = "Bearer $staff"}
  ```
- macOS or Linux:
  ```
  curl http://localhost:4567/returns -H "Authorization: Bearer $TOKEN"
  curl http://localhost:4567/returns/waiting -H "Authorization: Bearer $STAFF"
  ```

Each return in the customer's list has its `id`, `orderId`, `orderLineId`, `productId`, `productName`, `quantity`, `status` and `changes`, the date of every status change (in UTC). It also has a `reason` when there is one, for a rejected or closed return, and a `nextStep` while it is approved. It doesn't say which member of staff decided. The waiting list has the item, the `customerId` and `requestedAt`.

Without a valid token both lists answer 401. The customer's list answers 403 to staff, and the waiting list 403 to customers.

### Decide a return

Staff approve or reject a return that is `REQUESTED`. Both are POST requests with a staff account's token, and `1` is the return's `id` from the waiting list. A rejection needs a `reason`, which the customer sees in their list:

- Windows (PowerShell):
  ```
  Invoke-RestMethod -Method Post -Uri http://localhost:4567/returns/1/approve -Headers @{Authorization = "Bearer $staff"}
  Invoke-RestMethod -Method Post -Uri http://localhost:4567/returns/1/reject -Headers @{Authorization = "Bearer $staff"} -ContentType "application/json" -Body '{"reason":"Requested by mistake"}'
  ```
- macOS or Linux:
  ```
  curl -X POST http://localhost:4567/returns/1/approve -H "Authorization: Bearer $STAFF"
  curl -X POST http://localhost:4567/returns/1/reject -H "Authorization: Bearer $STAFF" -H "Content-Type: application/json" -d '{"reason":"Requested by mistake"}'
  ```

The answer is 200 with the return's `id` and new `status`. A decision is final: deciding the same return again gets 409. A rejection without a reason gets 400, and a return that doesn't exist 404. A customer's token gets 403, and no valid token 401. In all these cases nothing changes.

### Record a returned item

When the item of an `APPROVED` return arrives, staff open the parcel and record what they found, with a POST and a staff account's token. `1` is the return's `id`, and `outcome` is one of these:

- `GOOD`: complete and undamaged. The units of the order line go back in stock, and the return becomes `RESTOCKED`.
- `DAMAGED`: damaged or incomplete. The stock stays the same, and the return becomes `CLOSED`.
- `NEVER_RECEIVED`: the item never arrived. The stock stays the same, and the return becomes `CLOSED`. The store's rule is to wait at least 14 days after the approval first; the app doesn't check this. Staff can't list approved returns yet (CR-19 in [docs/srs.md](docs/srs.md)), so they note the `id` and the date when they approve.

- Windows (PowerShell):
  ```
  Invoke-RestMethod -Method Post -Uri http://localhost:4567/returns/1/record -Headers @{Authorization = "Bearer $staff"} -ContentType "application/json" -Body '{"outcome":"GOOD"}'
  ```
- macOS or Linux:
  ```
  curl -X POST http://localhost:4567/returns/1/record -H "Authorization: Bearer $STAFF" -H "Content-Type: application/json" -d '{"outcome":"GOOD"}'
  ```

The answer is 200 with the return's `id` and new `status`. `/products` shows the new stock at once, and the customer sees in their list why a return was closed. A return can be recorded only once: recording it again, or recording one that isn't `APPROVED`, gets 409, so it never adds stock twice. Another or a missing `outcome` gets 400, and a return that doesn't exist 404. A customer's token gets 403, and no valid token 401. In all these cases nothing changes.

### Change a product's stock

Staff add the goods that arrived to a product's stock, or subtract what was sold at the counter. Both are POST requests with a staff account's token:

- `/stock/<product id>/add`: goods arrived.
- `/stock/<product id>/subtract`: sold at the counter.

The body has the number of units as `amount`. `$staff` and `$STAFF` hold the token, as in "Follow an order until it is delivered":

- Windows (PowerShell):
  ```
  Invoke-RestMethod -Method Post -Uri http://localhost:4567/stock/1/add -Headers @{Authorization = "Bearer $staff"} -ContentType "application/json" -Body '{"amount":10}'
  Invoke-RestMethod -Method Post -Uri http://localhost:4567/stock/1/subtract -Headers @{Authorization = "Bearer $staff"} -ContentType "application/json" -Body '{"amount":2}'
  ```
- macOS or Linux:
  ```
  curl -X POST http://localhost:4567/stock/1/add -H "Authorization: Bearer $STAFF" -H "Content-Type: application/json" -d '{"amount":10}'
  curl -X POST http://localhost:4567/stock/1/subtract -H "Authorization: Bearer $STAFF" -H "Content-Type: application/json" -d '{"amount":2}'
  ```

The answer is 200 with the product's `id` and its new `availableStock`, and `/products` shows the new stock at once. An order placed at the same moment still counts, because the database adds to or subtracts from the stock it has at that moment. For the same reason, sending a request twice changes the stock twice.

The amount is a whole number of 1 or more. Anything else gets 400: 0, a negative number, a fraction or a body that isn't this JSON. So does an addition that would take the stock above 2,147,483,647, the largest number the database can hold. Subtracting more than there is in stock gets 409, and a product that doesn't exist gets 404. A customer's token gets 403, and no valid token 401. In all these cases no stock changes.

### Reset the database to the seed data

```
docker compose down -v
docker compose up --build
```

`down -v` deletes the database volume. On the next start Flyway creates the tables again from `src/main/resources/db/migration` and loads the seed data from `R__seed_data.sql`.

## For developers

You only need this part to change the code. Running the app needs only the steps above.

### Build and run the tests

Requirements: JDK 21 and Maven 3.9 or newer.

```
mvn verify
```

This compiles the code and runs every test. CI runs exactly the same command on every pull request and on every push to `main`.

The integration tests, such as ORDER-02's two orders for the last unit, and the acceptance tests, which use the API of the whole app, need a real PostgreSQL database. Without one they are skipped. To run them too, point them at an empty database that may be changed, for example on macOS or Linux:

```
TEST_DB_URL=jdbc:postgresql://localhost:5432/techone_test TEST_DB_USER=techone TEST_DB_PASSWORD=<password> mvn verify
```

In CI they always run, with a database of their own ([docs/ci.md](docs/ci.md#test-database)).

Without Java and Maven, run the same command in a Docker container. In PowerShell, macOS or Linux, from the project folder:

```
docker run --rm -v "${PWD}:/app" -v techone-m2:/root/.m2 -w /app maven:3.9-eclipse-temurin-21 mvn verify
```

The first run downloads the Maven dependencies, so it takes a minute or more. They are kept in the Docker volume `techone-m2`, so later runs reuse them; `docker volume rm techone-m2` deletes them. The build output goes to `target/`, which Git ignores.

### Database changes

Every schema change is a new migration file, `V2__...sql`, `V3__...sql` and so on, in `src/main/resources/db/migration`. Flyway runs the ones that haven't run yet when the app starts. Never edit a migration that has already run, add a new one instead.

## Continuous integration

Every pull request is built and tested automatically. A pull request can only be merged into `main` when the **Build and test** check is green and another team member has approved it. After a merge, CI also pushes the Docker image of `main` to GitHub Container Registry and deploys it to the test environment, where a smoke test checks `/health`. How the pipeline works and how to read a failed run are described in [docs/ci.md](docs/ci.md).

## Project documents

- [Evidence index](docs/evidence-index.md): the release to grade, and one link to every kind of evidence
- [Final report](docs/final-report.md): scope, decisions, deviations, requirement changes, test results, contributions, limitations and what we learned
- [Quick-start guide](docs/quick-start.md): how customers and staff use the pages
- [Proposal](docs/proposal.md): team, method, client, MVP, stack, candidate requirements, how we get feedback, for scope approval
- [Scope](docs/scope.md): problem, system boundary, interfaces, MVP, deferred and out-of-scope features, feasibility, instructor decisions
- [Client and stakeholders](docs/client.md): the simulated client, its goals, operating context, and who decides what
- [Software requirements specification (SRS)](docs/srs.md): the requirements baseline: user, system, non-functional and organisational requirements, form-based specifications, the return decision table and the resolved conflicts, with the glossary, interfaces, models and assumptions
- [Scenarios](docs/scenarios.md): detailed scenarios from the client sessions, each with its acceptance test
- [Traceability matrix](docs/traceability.md): each requirement with its card, its tests and its status
- [Releases](docs/releases.md): the released versions, how to go back to the previous one, and the known limitations
- [Third-party licences](docs/licences.md): the libraries, images and tools we use, with their licences
- [Test report](docs/test-report.md): the acceptance scenarios, the integration tests and the results of the non-functional checks
- [SRS review](docs/srs-review.md): the client role-player's review of the SRS before the baseline, with the issues found and the decisions
- [Change log](docs/change-log.md): every requirement change after the first baseline, with its impact and decision
- [Client log](docs/client-log.md): client sessions with questions, findings and decisions, and the numbered assumptions we use until the client answers
- [Risk register](docs/risks.md): risks with owner, likelihood, impact and mitigation, reviewed at every weekly check
- [Working agreement](docs/working-agreement.md): board rules, card format, WIP limits, Definition of Done, release readiness
- [Dependency map](docs/dependency-map.md): which cards block which
- [Weekly notes](docs/weekly-notes.md): flow numbers, problems and decisions from each Tuesday check
- [AI usage log](docs/ai-usage.md): where AI output was used and what we checked or changed
- [Continuous integration](docs/ci.md): automated build/test pipeline rules, failure troubleshooting, and CI run evidence log
- [TDD log](docs/tdd-log.md): Red–Green–Refactor evidence for each Feature card
- [Defect log](docs/defect-log.md): recorded defects or exercises, their root cause, fix and the test that now catches them
- [Architecture note](docs/design/architecture-note.md): UML diagrams, layers, design decisions and open questions