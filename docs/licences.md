# Third-party dependencies and licences

Card: RELEASE-01 (#39). Checked on 2026-12-30 against `pom.xml`, `Dockerfile`, `docker-compose.yml` and the workflows. The libraries' licences come from their own Maven files, the others from their projects' repositories.

## In the app

These libraries are packed into the app's jar, and so into its Docker image.

| Library | Version | Used for | Licence |
|---|---|---|---|
| Flyway (`flyway-core`, `flyway-database-postgresql`) | 13.12.2 | database migrations | Apache-2.0 |
| PostgreSQL JDBC driver (`postgresql`) | 42.7.14 | database connection | BSD-2-Clause |
| Gson (`gson`) | 2.15.0 | reading and writing JSON | Apache-2.0 |
| `flyway-database-cockroachdb` | 13.12.2 | comes with Flyway's PostgreSQL support | Apache-2.0 |
| `error_prone_annotations` | 2.50.0 | comes with Gson | Apache-2.0 |
| `checker-qual` | 3.55.1 | comes with the PostgreSQL driver | MIT |

## Only for tests and the build

These aren't in the app.

| Tool | Version | Used for | Licence |
|---|---|---|---|
| JUnit 5 (`junit-jupiter` and its platform libraries) | 5.14.4, platform 1.14.4 | tests | EPL-2.0 |
| `opentest4j`, `apiguardian-api` | 1.3.0, 1.1.2 | come with JUnit | Apache-2.0 |
| JaCoCo Maven plugin | 0.8.16 | coverage | EPL-2.0 |
| Maven and its compiler, resources, surefire, jar and shade plugins | see `pom.xml` | build | Apache-2.0 |

## Docker images

| Image | Used for | Licence of the main software |
|---|---|---|
| `eclipse-temurin:21-jre` | runs the app; our image is built on it | GPL-2.0 with the Classpath Exception (OpenJDK) |
| `postgres:17` | database | PostgreSQL Licence |
| `maven:3.9-eclipse-temurin-21` | builds the app | Apache-2.0 (Maven), GPL-2.0 with the Classpath Exception (OpenJDK) |

The images also hold Linux system packages with their own licences.

## GitHub Actions

| Action | Licence |
|---|---|
| `actions/checkout`, `actions/setup-java`, `actions/upload-artifact` | MIT |
| `docker/setup-buildx-action`, `docker/login-action`, `docker/build-push-action` | Apache-2.0 |
| `mikepenz/action-junit-report` | Apache-2.0 |

## What this means for us

We use all of them unchanged. The Classpath Exception allows our code to run on OpenJDK without taking over its licence. TechOne itself has no licence file.
