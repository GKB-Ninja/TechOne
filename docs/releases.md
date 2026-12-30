# Releases

Card: RELEASE-01 (#39).

A release is a tag on `main`. Each tag points to one commit, and CI tested that commit, built its Docker image and deployed the image to the test environment. When a version is ready to release: [working agreement](working-agreement.md#release-ready).

## Released versions

| Tag | Commit | CI run on `main` | Docker image | Cards it completes |
|---|---|---|---|---|
| `v1.0.0` | [a4275c6](https://github.com/GKB-Ninja/TechOne/commit/a4275c653c18e75318bcb5c2e07cc15df4be5530) | [#240](https://github.com/GKB-Ninja/TechOne/actions/runs/52801482121) | `ghcr.io/gkb-ninja/techone:a4275c653c18e75318bcb5c2e07cc15df4be5530` | RETURN-06 (30 days to return a laptop), UI-01 (customer page) and UI-02 (staff page) |
| `v0.9.0` | [2d2ec13](https://github.com/GKB-Ninja/TechOne/commit/2d2ec133c874b864926d52e6fe1f8e2ddfd396e5) | [#198](https://github.com/GKB-Ninja/TechOne/actions/runs/52623594112) | `ghcr.io/gkb-ninja/techone:2d2ec133c874b864926d52e6fe1f8e2ddfd396e5` | The whole store through the JSON API. Features: CATALOG-01, USER-01, INVENTORY-01, ORDER-01 to ORDER-03, RETURN-01, RETURN-03 to RETURN-05. Also SETUP-01 to SETUP-05, KANBAN-01 to KANBAN-03, SCOPE-01, DESIGN-01, REQUIREMENTS-01 to REQUIREMENTS-04, TEST-01, TEST-02 |

`v0.9.0` was tagged on 2026-12-30, after its commit was merged, so that `v1.0.0` has a previous release to go back to. `v1.0.0` was tagged on the same day.

## Install a release

The steps are in the [README](../README.md#install-a-release).

### Back up the database first

Do this before you replace a running release with a newer one, while the database runs. The commands are the same in PowerShell, macOS and Linux:

```
docker compose exec db pg_dump -U techone -d techone --format=custom --file=/tmp/backup.dump
docker compose cp db:/tmp/backup.dump backup.dump
```

`backup.dump` holds all the store's data, including the accounts' password hashes, so keep it private. Git ignores it. If you changed `DB_USER` or `DB_NAME` in `.env`, use your values instead of `techone`.

## Go back to the previous release

The database stays as it is, and only the app's image changes. From the project folder, with the same `.env`, using the image of the release you go back to:

- Windows (PowerShell):
  ```
  $env:APP_IMAGE = "ghcr.io/gkb-ninja/techone:2d2ec133c874b864926d52e6fe1f8e2ddfd396e5"
  docker compose -f docker-compose.yml -f docker-compose.test.yml up --detach --no-build
  ```
- macOS or Linux:
  ```
  export APP_IMAGE=ghcr.io/gkb-ninja/techone:2d2ec133c874b864926d52e6fe1f8e2ddfd396e5
  docker compose -f docker-compose.yml -f docker-compose.test.yml up --detach --no-build
  ```

Then check that http://localhost:4567/health answers `{"status":"UP"}`. Never use `docker compose down -v` to go back: it deletes the database. If the newer release also damaged data, [restore the backup](#restore-the-backup) first. Everyone has to sign in again, because sessions are kept in memory.

The same steps recover from a failed deploy: put the image of the last release that worked in `APP_IMAGE`.

### Restore the backup

Going back normally keeps the database. Restore the backup only when the data itself has to be undone, for example after a wrong or failed migration. **Everything saved after the backup is lost.**

```
docker compose stop app
docker compose cp backup.dump db:/tmp/backup.dump
docker compose exec db dropdb -U techone techone
docker compose exec db createdb -U techone techone
docker compose exec db pg_restore -U techone -d techone --exit-on-error /tmp/backup.dump
```

Then start the older release as above. The database is as it was at the backup, so its migrations are the older release's again.

### What happens to the database migrations

- **Going back undoes no migration.** Flyway only moves forward. The tables and columns of the newer release stay, with their data.
- **The older release still starts.** Flyway warns that the database is newer than its latest migration, and changes nothing.
- **This works because our migrations only add things** (V1 to V8: tables, columns and allowed values). A migration that removes or renames something would break the older release. Such a change needs two releases: the first stops using the old column, the next one removes it.
- **`v1.0.0` and `v0.9.0` have the same migrations**, so going back between them changes nothing in the database.

## Rollback rehearsal

The **Rollback rehearsal** workflow (`.github/workflows/rollback.yml`) runs `scripts/rollback-rehearsal.sh`. Start it from the Actions tab with two tags, or two commits on `main`. It deploys both releases in one job, on the same database: older, newer, back to the older one, newer again, and then a reset to the seed data. After every change of release it checks `/health` and that no product, order or return changed. If something did, the run fails.

### Results on 2026-12-30

Beytullah started two runs, and both passed. The first goes back to the previous release. The second goes back to an older commit with fewer migrations, because `v1.0.0` and `v0.9.0` have the same ones.

| Step | `v1.0.0` and `v0.9.0` ([run #1](https://github.com/GKB-Ninja/TechOne/actions/runs/52802464286)) | `v1.0.0` and [dd0deae](https://github.com/GKB-Ninja/TechOne/commit/dd0deae1bd1ffaca7e4ddaf0363fb8a0cd7933d2) ([run #2](https://github.com/GKB-Ninja/TechOne/actions/runs/52802485446)) |
|---|---|---|
| 1. Older release, empty database | ready after 17 s, V1 to V8 | ready after 16 s, V1 to V4 |
| 2. Upgrade to `v1.0.0` | 4 s, no new migration, all data kept | 4 s, V5 to V8 applied, all data kept |
| 3. **Rollback to the older release** | **3 s, V1 to V8, all data kept** | **3 s, still V1 to V8, all data kept** |
| 4. `v1.0.0` again | 3 s, all data kept | 2 s, all data kept |
| 5. Reset with `docker compose down -v` | 9 s, only the seed data | 9 s, only the seed data |

A customer could order after steps 1, 2, 3 and 5. The data in steps 3 and 4 included a delivered order with a return request.

- **Migrations:** in run #2 Flyway warned during the rollback that the database "has a version (8) that is newer than the latest available migration (4)", and the older release started anyway.
- **A limit:** dd0deae is from before ORDER-03, so an order placed on it stays `CREATED`, and `v1.0.0` can't ship that order. This doesn't happen with `v0.9.0`.

## Independent install of v1.0.0

Kerem, who didn't build the release, installed it on 2026-12-30 with only the README, on Windows 11 with Docker Desktop ([report](https://github.com/GKB-Ninja/TechOne/issues/39#issuecomment-8229583195)). It took 10 minutes, of which 2 min 20 s was the first image build. The app started, but on an old database (first row below). The reset fixed that: Flyway created it again with the seed data, and the app set the passwords of the three seed accounts.

| Problem | What we changed in the README |
|---|---|
| Kerem's other clone was also in a folder called `TechOne`, so the new install used that clone's database, with its old data | "Install a release" clones into a folder with its own name and says why |
| `docker compose down` failed in the new folder, because `.env` didn't exist yet | It says to stop the other copy in its own folder, and to start with `.env` |
| The README didn't explain Git's "detached HEAD" message | It says that the message is expected |

The README inside the `v1.0.0` tag doesn't have these changes, because a tag doesn't move. Read the guide on `main`.

## Acceptance of v1.0.0

The store's owner (simulated client) tried the release on 2026-12-30 and accepted it without conditions: [client log](client-log.md#try-out-of-v100-during-release-01).

## Known limitations of v1.0.0

- [D-09, D-10 and D-11](defect-log.md) aren't fixed. All three are minor, and none of them loses or changes data.
- On a very slow disk the app can stop on the first start of an empty database ([D-14](defect-log.md)). Running `docker compose up` again starts it.
- Staff can't list the orders waiting to be shipped (CR-18) or the approved returns (CR-19), so they work with the order's or return's number.
- The app handles one request at a time. With 20 customers it still met the response time goal ([NFR-1](test-report.md#nfr-1-response-time-on-the-busiest-day)).
- Sessions are kept in memory, so everyone has to sign in again after a restart.
