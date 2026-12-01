# TechOne
Lightweight tech retailer platform with strict stock management, category-specific return rules, staff authorization pipelines, and simulated fulfillment.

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
| Packaging and local run | Docker and Docker Compose |

## Run the app with Docker

Requirements: Docker Desktop, or Docker Engine with Docker Compose. You don't need Java or Maven for this.

1. Copy `.env.example` to `.env`. The values in it work as they are for a local run.
2. Start the app and the database:
   ```
   docker compose up --build
   ```
3. Open http://localhost:4567/health. It returns `{"status":"UP"}` when the app can reach the database.

Stop it with `Ctrl+C`, or with `docker compose down` from another terminal.

The app listens on port 4567. If that port is busy on your machine, change `PORT` in `.env`.

### Reset the database to the seed data

```
docker compose down -v
docker compose up --build
```

`down -v` deletes the database volume. On the next start Flyway creates the tables again from `src/main/resources/db/migration` and loads the seed data from `R__seed_data.sql`.

### Database changes

Every schema change is a new migration file, `V2__...sql`, `V3__...sql` and so on, in `src/main/resources/db/migration`. Flyway runs the ones that haven't run yet when the app starts. Never edit a migration that has already run, add a new one instead.

## Build and run the tests

Requirements: JDK 21 and Maven 3.9 or newer.

```
mvn verify
```

This compiles the code and runs every test. CI runs exactly the same command on every pull request and on every push to `main`.

## Continuous integration

Every pull request is built and tested automatically. A pull request can only be merged into `main` when the **Build and test** check is green and another team member has approved it. How the pipeline works and how to read a failed run are described in [docs/ci.md](docs/ci.md).

## Project documents

- [Working agreement](docs/working-agreement.md): board rules, WIP limits, Definition of Done
- [Dependency map](docs/dependency-map.md)
- [Weekly notes](docs/weekly-notes.md)
- [AI usage log](docs/ai-usage.md)
- [Continuous integration](docs/ci.md)
