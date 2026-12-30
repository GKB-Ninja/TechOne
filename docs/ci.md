# Continuous integration (CI)

Cards: **SETUP-02 — CI pipeline: build + test on every PR**, **SETUP-04 — CI reports coverage and builds a versioned image**, **SETUP-05 — Deploy to the test environment**

## What CI does for us

Every time someone opens a pull request (PR), pushes new commits to a PR, or something is merged into `main`, GitHub starts a fresh Linux machine, downloads our code, builds it with Maven and runs every JUnit test. If anything fails, the PR gets a red ✗ and cannot be merged. If everything passes, it gets a green ✓. Nobody has to remember to run the tests, and `main` stays working.

## Where things are

| What | Where |
|---|---|
| Pipeline definition ("pipeline as code") | `.github/workflows/ci.yml` |
| Build definition | `pom.xml` |
| Run history | GitHub → **Actions** tab → workflow **CI** |
| Result on a PR | bottom of the PR page ("Checks") and the PR's **Checks** tab |
| Test results per run | the **Test results** check, plus the run's **Summary** page |
| Raw test reports (XML) | the run's **Summary** page → *Artifacts* → `test-reports-<commit>` (kept 90 days) |
| Line coverage | the run's **Summary** page, under "Line coverage" |
| Coverage report (HTML) | the run's **Summary** page → *Artifacts* → `coverage-report-<commit>`, open `index.html` (kept 90 days) |
| Docker image of a `main` build | GitHub Container Registry: `ghcr.io/gkb-ninja/techone:<commit hash>`, also listed under the repository's **Packages** |
| Test reports of older evidence runs | [docs/evidence/ci-reports/](evidence/ci-reports/) (saved before their 30 days ran out) |
| Line-ending rule | `.gitattributes` |
| Test deploys | the **Deploy to test** job of each `main` run, and the repository's **Environments** → `test` (see [Test environment](#test-environment)) |
| Rollback rehearsal | `.github/workflows/rollback.yml`, started by hand: GitHub → **Actions** tab → workflow **Rollback rehearsal** (see [Releases](releases.md#rollback-rehearsal)) |
| Response time (NFR-1) | the **Deploy to test** job of a run started by hand with its box ticked (see [Response time check](#response-time-check-nfr-1)); the result is in the [test report](test-report.md#nfr-1-response-time-on-the-busiest-day) |

## When it runs

| Event | Runs? |
|---|---|
| A PR is opened, or new commits are pushed to a PR branch | yes |
| A push (merge) to `main` | yes |
| Someone clicks **Run workflow** in the Actions tab | yes |
| A push to a feature branch with no PR | no, open a PR (a draft PR is fine) to get CI |

If you push twice quickly to the same PR, the older run is cancelled and only the newest commit is checked. Each run on `main` gets its own concurrency group, so it is never cancelled and never dropped from the queue: every merge is tested, built and deployed on its own. (With one shared group, GitHub keeps only one waiting run, so after three quick merges the middle one could be skipped.)

## What it does

There are three jobs. The first is called **Build and test**. Its steps are:

1. **Check out the code** — the exact commit being checked.
2. **Set up Java 21** — Eclipse Temurin JDK 21. Downloaded Maven dependencies are cached between runs to make builds faster.
3. **Build and run all tests** — `mvn --batch-mode --no-transfer-progress verify`, with the job's own test database (see [Test database](#test-database)). This compiles the code, runs every test under `src/test/java`, packages the jar and writes a coverage report. Any compile error or failing test makes this step, and therefore the job, fail. The build also fails if no tests are found, so a green run always means tests actually ran.
4. **Report line coverage** — writes the line coverage to the run's **Summary** page (see [Coverage](#coverage)).
5. **Upload coverage report** — saves the HTML coverage report as the artifact `coverage-report-<commit>`, kept 90 days.
6. **Publish test results** — runs even if step 3 failed. Adds a **Test results** check listing every test (passed and failed), with the failure message shown next to the failing test.
7. **Upload raw test reports** — runs even if step 3 failed. Saves the Surefire XML reports as a downloadable artifact named after the commit hash, so a result can always be tied to an exact source revision. They are kept 90 days, the most GitHub allows for a public repository, so this term's reports are still there at final delivery.
8. **Check line endings** — runs even if step 3 failed. Fails the job if a committed text file is stored with CRLF line endings, or with a mix of CRLF and LF (see [Line endings](#line-endings)).

The second job, **Build image**, only starts when **Build and test** succeeded. It builds the Docker image from the `Dockerfile`, tagged with the commit hash. On a PR the image is only built, to show the Dockerfile still works. On `main` it is also pushed to the registry (see [Docker image](#docker-image)). It reuses the image layers of earlier runs from the GitHub Actions cache, so the Maven dependencies are only downloaded again when `pom.xml` or the base image changes, or the cache expires (TEST-02, [D-06](defect-log.md)). The cache of a PR isn't shared with `main`.

The third job, **Deploy to test**, only runs on `main` and only starts when **Build image** succeeded. It deploys that image to the test environment and checks `/health` (see [Test environment](#test-environment)). On a PR it shows as skipped.

## Test database

Since ORDER-02 the **Build and test** job has a PostgreSQL 17 database of its own, a `postgres:17` service container. It starts empty in every run and is thrown away after it. The job waits until it is healthy (`pg_isready`) before the steps start.

The integration tests, such as `LastUnitTest` (ORDER-02, NFR-3), use it through `TestDatabase` in `src/test/java`. It brings the database to the app's schema with Flyway, as the app does at start-up, so the migrations and the seed data are also checked in every run. The acceptance tests (TEST-01, [test report](test-report.md#acceptance-scenarios)) start the whole app with this database and use its API. The address and the user are set as `TEST_DB_URL`, `TEST_DB_USER` and `TEST_DB_PASSWORD` on step 3. The password only guards this throwaway database, so it is in `ci.yml` and isn't a secret.

Without `TEST_DB_URL`, for example in a plain `mvn verify` on your own computer, the integration and acceptance tests are skipped. CI also sets `TEST_DB_REQUIRED=true`: then a missing database fails the run instead, so a green run always means they ran. `TestDatabaseTest` checks that the database is there and has the schema.

## Coverage

JaCoCo (`jacoco-maven-plugin` in `pom.xml`) records which lines the tests run. `mvn verify` writes the report to `target/site/jacoco/` (open `index.html`), both in CI and on your own computer.

**What is counted:** every class in `src/main/java`, except the one below. That is the business logic in the services (architecture note D2), the classes around it that have their own unit tests (handlers, `StaffOnly`, `PasswordHasher`, `Sessions`, records and enums), and since ORDER-02 the database adapters (`Jdbc*`), which the integration tests run against the [test database](#test-database).

**What is excluded, and why:**

| Excluded | Why |
|---|---|
| `App` | Start-up wiring: reads the settings, runs Flyway, opens the database and starts the server. It holds no business rule. Since TEST-01 the acceptance tests run its `start` method, but it still isn't counted, because it isn't business logic. |

The exclusion is only this one, and only for the reason above. It is never widened to raise the number (the assignment, section 7, asks us not to manipulate exclusions). Until ORDER-02 the `Jdbc*` classes were excluded too, because CI had no database. ORDER-02 counted them again: that took the number from 98.8 % to 72.7 %, so ORDER-02 also added an integration test class for each of them (`JdbcProductRepositoryTest`, `JdbcUserRepositoryTest`, `JdbcOrderRepositoryTest`, `JdbcReturnRepositoryTest`). These test behaviour that was already there, so they are not TDD cycles; their CI run is the evidence.

**Target:** at least 80 % line coverage of the counted classes (assignment section 7). The number is reported on every run; it doesn't fail the build. If it drops below 80 %, the PR's review should ask for tests before approving. The percentage alone proves little: what matters more is that the critical rules have tests. On the SETUP-04 branch it was 97.2 % (171 of 176 lines, `mvn verify` run locally). With the `Jdbc*` classes counted it was 96.6 % (735 of 761 lines) on the ORDER-02 branch. Only CI's number counts: a `mvn verify` without a test database skips the integration tests, so on your own computer the number is lower (67.1 % on the ORDER-02 branch).

## Docker image

Every good build of `main` is packaged as a Docker image and stored in GitHub Container Registry (GHCR):

```
ghcr.io/gkb-ninja/techone:<commit hash>
```

The tag is the full commit hash of the `main` commit it was built from, the same hash as in the run's artifact names. So an image always points to one exact source revision, and the run that tested it.

- **No image without green tests:** the **Build image** job has `needs: build-and-test`. If the build, a test or the line-ending check fails, the job doesn't start and no image is built or pushed.
- **Only from `main`:** PR runs build the image but don't push it, so the registry only holds images of merged, reviewed code.
- **Pull it:** `docker pull ghcr.io/gkb-ninja/techone:<commit hash>`. If GHCR creates the package as private, this only works without logging in once the repository owner has made it public (package settings → **Change visibility**; a public package can't be made private again). Until then, log in first with `docker login ghcr.io`, using your GitHub username and a personal access token with `read:packages`. The hash is on the run's **Summary** page under "Docker image". To start it, it still needs a database and the settings in `.env`, as in the README.

CI logs in to GHCR with the run's own `GITHUB_TOKEN` (permission `packages: write`), so no password is stored anywhere.

## Test environment

Every good build of `main` is deployed to the test environment by the **Deploy to test** job. Nobody deploys from their own machine (working agreement, "Release ready").

**Where it is:** the job's own GitHub Actions runner, a fresh Linux machine with Docker. The app and a PostgreSQL 17 database run there with Docker Compose, using `docker-compose.yml` with `docker-compose.test.yml`. The second file replaces the app's build with the image from the registry, so the test environment runs exactly the image CI built and pushed for that commit. The machine only exists while the job runs: each deploy starts with an empty database, Flyway runs every migration, and the seed data is loaded.

**How a deploy works:**

1. **Choose the image and the test passwords:** the image is `ghcr.io/gkb-ninja/techone:<commit hash>`, the one **Build image** pushed in the same run. The database password and `SEED_PASSWORD` are new random values for every deploy, so none is stored anywhere, and they are masked in the log.
2. **Log in to GitHub Container Registry** with the run's own `GITHUB_TOKEN` (permission `packages: read`).
3. **Deploy the image:** `docker compose up --detach --no-build` pulls the image and starts the app and the database.
4. **Smoke test /health:** asks `http://localhost:4567/health` every 3 seconds, for up to 2 minutes. Each try gives up after 5 seconds, so the step ends after about 2 minutes even when the app never answers. `/health` answers 200 only when the app runs and reaches its database. If it doesn't get 200, the job fails, and so does the run.
5. **Show the logs of the app and the database:** runs whether the deploy worked or not. The log shows the containers' state and everything the app and the database wrote, including Flyway's migrations and any error. The passwords are masked, and the app never logs them.

**When it doesn't deploy:** the job has `needs: image`, and **Build image** has `needs: build-and-test`. So if the build, a test, the line-ending check or the image build fails, there is nothing to deploy and the job doesn't start. PR runs skip it, because only `main` is deployed.

**Deploy by hand:** Actions tab → **CI** → **Run workflow** on `main` builds, tests and deploys the latest `main` again. Leave the response time box unticked for a plain deploy. To make every deploy wait for a person's approval, the repository owner can add a required reviewer under Settings → Environments → `test`; the job then waits until someone approves it.

**Where to see the result:** the run's **Summary** page shows "Test deploy" with the image and the `/health` answer. The repository's **Environments** → `test` lists every deploy with its run.

**What it doesn't do:** the environment doesn't stay up after the job, and it starts from an empty database. So it doesn't check upgrading the data of an older release. The [rollback rehearsal](releases.md#rollback-rehearsal) does: it changes releases on one database.

### Response time check (NFR-1)

TEST-01 measures [NFR-1](srs.md#non-functional-requirements) in the test environment, against the image that was just deployed. It takes about 6 minutes, so it doesn't run on every merge, only when someone asks for it:

1. Actions tab → **CI** → **Run workflow**, branch `main`, tick **Also measure the response time**, and start it. On another branch the box does nothing, because only `main` is deployed.
2. After the smoke test, the **Deploy to test** job loads `src/test/resources/nfr/nfr-1-products.sql` (40 products with a stock of 100,000 each) and runs `ResponseTimeCheck`: 20 customers, 5 minutes, after a 30-second warm-up. The load runs on the same machine as the app.
3. The report is in the log of the step **Measure the response time (NFR-1)** and on the run's **Summary** page, with the machine it ran on. If NFR-1 isn't met, the job fails.
4. Record the result in the [test report](test-report.md#nfr-1-response-time-on-the-busiest-day).

The products and orders of the check disappear with the runner, so they never reach another run.

## Line endings

Windows and Linux end text lines differently (CRLF and LF). Before SETUP-04 a file saved with CRLF showed up in a diff as if every line had changed (PRs #23 and #28).

- `.gitattributes` tells Git to store every text file with LF, whatever your editor or your `core.autocrlf` setting does. Your editor can still show the file however it likes.
- The existing files were converted once in a separate commit ("renormalize line endings to LF"), so that commit holds no other change.
- CI's **Check line endings** step fails if a committed text file is still stored with CRLF, or with a mix of CRLF and LF, and names the file. Fix it with `git add --renormalize <file>` and commit.

## How a failing test blocks a merge

The `main` branch has a ruleset that requires the **Build and test** check to pass and one approval from another team member before a PR can be merged. Nobody can bypass it. On a PR, the check is marked **Required**. Anyone with read access can see the active rules on the repository's [rules page](https://github.com/GKB-Ninja/TechOne/rules).

## Run the same check on your own computer

You need **JDK 21** and **Maven 3.9 or newer**.

```
mvn verify
```

Without Java and Maven, run it in a Docker container instead, with the command in the README section [Build and run the tests](../README.md#build-and-run-the-tests).

If this passes locally, CI should pass too. If CI fails but your machine passes, read the CI log first: the difference is usually a file that wasn't committed, or a test that depends on your machine (time zone, file paths, ordering).

## Reading a failed run

1. On the PR, click **Details** next to the red ✗ check.
2. Open the **Test results** check to see which test failed and why.
3. If no tests are listed, the build failed before testing: open the **Build and run all tests** step log and look for `[ERROR]` lines (usually a compile error).
4. Fix it on the same branch and push. CI runs again automatically.

## Controlled failure exercise

The assignment asks us to show at least one failed pipeline, its cause and the fix, and to label a deliberate one as a controlled exercise. We do this once, after `main` requires the **Build and test** check:

1. Create a branch `SETUP-02-controlled-failure` from `main`.
2. In `BuildSetupTest`, temporarily change `feature >= 21` to `feature >= 99`. Commit with the message `SETUP-02: controlled failure exercise - deliberately failing test`.
3. Open a PR titled `SETUP-02: controlled failure exercise (do not merge)`.
4. Check: the **Build and test** check is red, the **Test results** check names `testsRunOnJava21OrNewer` with its failure message, and the **Merge** button is blocked.
5. Revert the change, push, and check that everything turns green.
6. Close the PR **without merging**. Keep the branch, so the failing revision stays available as evidence.
7. Record the run links in the table below.

*Completed on 2026-11-28 in PR #24, see [D-01](defect-log.md). The run differed slightly from the steps above: the failing test was in a copy named `BuildSetupTest (failure).java`, and the commit messages were different. At the end, it never touched `main`, so `main` was never broken.*

## Line-ending exercise (SETUP-04)

SETUP-04 shows once, with a labelled controlled exercise, that the **Check line endings** step stops a file committed with CRLF:

1. Create a branch `SETUP-04-crlf-exercise` from the SETUP-04 branch.
2. Add a file `docs/crlf-exercise.md` stored with CRLF. `.gitattributes` would convert it to LF on `git add`, so it is written straight into Git without that conversion: `git hash-object -w --no-filters docs/crlf-exercise.md`, then `git update-index --add --cacheinfo 100644,<hash>,docs/crlf-exercise.md`. Commit with the message `SETUP-04: controlled exercise - commit a file with CRLF line endings`.
3. Open a PR titled `SETUP-04: line-ending check exercise (do not merge)`.
4. Check: **Build and test** is red, the **Check line endings** step names `docs/crlf-exercise.md`, **Build image** didn't run, and the **Merge** button is blocked.
5. Delete the file in a second commit, push, and check that everything turns green.
6. Close the PR **without merging**. Keep the branch, so the failing revision stays available as evidence.
7. Record both runs in the table below and in [docs/defect-log.md](defect-log.md) as an `exercise`.

*Completed on 2026-12-16 in PR #48, see [D-03](defect-log.md). Since the file never reached `main`, `main` was never broken.*

## CI evidence log

Record notable runs here: controlled exercises, and every genuine failure on a PR or on `main`, with its cause and fix. This is what the instructor looks at for the "failure diagnosis" part of the CI grade. Ordinary green runs don't need a row, because the **Actions** tab keeps the full run history.

Artifacts of a run are deleted after their retention period (30 days before SETUP-04, 90 days now). The test reports of the runs below from before SETUP-04 are saved in [docs/evidence/ci-reports/](evidence/ci-reports/) and linked as "saved reports". Runs from SETUP-04 on keep their artifacts for 90 days, which reaches past final delivery.

If a run is about a defect or a controlled exercise, put its defect-log ID & link (for example `see D-01`) in **Fix / follow-up**. The full analysis lives in [docs/defect-log.md](defect-log.md), and its row links back to the run.

| Date | PR / run link | Commit | Result | Genuine or controlled | Cause | Fix / follow-up |
|---|---|---|---|---|---|---|
| 2026-11-28 | [PR #24 run](https://github.com/GKB-Ninja/TechOne/actions/runs/46081071299), [saved reports](evidence/ci-reports/run-46081071299/) | e285157 | Failed | Controlled | Test deliberately changed to require Java 99, so testsRunOnJava21OrNewer failed. | Changed back to Java 21 in the next commit; see [D-01](defect-log.md) |
| 2026-11-28 | [PR #24 run](https://github.com/GKB-Ninja/TechOne/actions/runs/46083477894), [saved reports](evidence/ci-reports/run-46083477894/) | 9ebc653 | Passed | Controlled | Undo of the deliberate failure | PR closed without merging; branch kept as evidence; see [D-01](defect-log.md) |
| 2026-12-12 | [PR #41 run](https://github.com/GKB-Ninja/TechOne/actions/runs/49016270364), [saved reports](evidence/ci-reports/run-49016270364/) | 3f64504 | Failed | Genuine (TDD Red) | `returnsCatalogueAsJson` expected the product id, which `/products` didn't return yet; the expected JSON also had a dropped space | Space put back in 4596144; see [D-02](defect-log.md) |
| 2026-12-12 | [PR #41 run](https://github.com/GKB-Ninja/TechOne/actions/runs/49016786022), [saved reports](evidence/ci-reports/run-49016786022/) | 4596144 | Failed | Genuine (TDD Red) | Same test, now failing only on the missing id | id added in 809e686; see [D-02](defect-log.md) |
| 2026-12-12 | [PR #41 run](https://github.com/GKB-Ninja/TechOne/actions/runs/49016892671), [saved reports](evidence/ci-reports/run-49016892671/) | 809e686 | Passed | Genuine (TDD Green) | Fix for the missing id | see [D-02](defect-log.md) |
| 2026-12-14 | [PR #46 run](https://github.com/GKB-Ninja/TechOne/actions/runs/49172533944) | 719d7a2 | Failed | Genuine (TDD Red) | USER-01 cycle 1: `Access.requireStaff` was still empty, so anonymous users and customers weren't refused (2 tests) | Fixed by the Green commit 0d41b45 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/49173332107)); see the [TDD log](tdd-log.md) |
| 2026-12-14 | [PR #46 run](https://github.com/GKB-Ninja/TechOne/actions/runs/49174966218) | d39aa28 | Failed | Genuine (TDD Red) | USER-01 cycle 2: the `PasswordHasher` skeleton returned the password itself as the hash and matched nothing (3 tests) | Fixed by the Green commit 7d2313c ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/49176075217)); see the [TDD log](tdd-log.md) |
| 2026-12-14 | [PR #46 run](https://github.com/GKB-Ninja/TechOne/actions/runs/49177955441) | 1f2ee9f | Failed | Genuine (TDD Red) | USER-01 cycle 3: the `SignInService` skeleton signed nobody in (2 tests) | Fixed by the Green commit c86bd3b ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/49178964035)); see the [TDD log](tdd-log.md) |
| 2026-12-14 | [PR #46 run](https://github.com/GKB-Ninja/TechOne/actions/runs/49301876983) | e848c2d | Failed | Genuine (TDD Red) | USER-01 cycle 4: the `Sessions` skeleton returned an empty token and found nobody (2 tests) | Fixed by the Green commit 3bcde71 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/49303355446)); see the [TDD log](tdd-log.md) |
| 2026-12-14 | [PR #46 run](https://github.com/GKB-Ninja/TechOne/actions/runs/49305839879) | d837bb0 | Failed | Genuine (TDD Red) | USER-01 cycle 5: the `StaffOnly` skeleton ran the action for everyone, so it answered 204 instead of 401 or 403 (3 tests) | Fixed by the Green commit 1f554f9 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/49306737554)); see the [TDD log](tdd-log.md) |
| 2026-12-14 | [PR #46 run](https://github.com/GKB-Ninja/TechOne/actions/runs/49309894010) | 751c463 | Failed | Genuine (TDD Red) | USER-01 cycle 6: the `SignInHandler` skeleton answered 501 to every `POST /sign-in` (3 tests) | Fixed by the Green commit 5e7b6bf ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/49310882051)); see the [TDD log](tdd-log.md) |
| 2026-12-16 | [PR #48 run](https://github.com/GKB-Ninja/TechOne/actions/runs/49831964943) | baa083b | Failed | Controlled | `docs/crlf-exercise.md` committed with CRLF on purpose; **Check line endings** failed and named it, and **Build image** was skipped | File deleted in the next commit; see [D-03](defect-log.md) |
| 2026-12-16 | [PR #48 run](https://github.com/GKB-Ninja/TechOne/actions/runs/49832663014) | 0e94610 | Passed | Controlled | Undo of the exercise | PR closed without merging; branch kept as evidence; see [D-03](defect-log.md) |
| 2026-12-17 | [PR #51 run](https://github.com/GKB-Ninja/TechOne/actions/runs/49932135679) | 744ce37 | Failed | Genuine (TDD Red) | ORDER-01 cycle 1: `OrderService.placeOrder` was a skeleton that saved nothing and took no stock, so 3 tests failed on their assertions | Fixed by the Green commit 6dbbde3 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/49932739429)); see the [TDD log](tdd-log.md) |
| 2026-12-17 | [PR #51 run](https://github.com/GKB-Ninja/TechOne/actions/runs/49933278058) | b744e2a | Failed | Genuine (TDD Red) | ORDER-01 cycle 2: a short product failed with `NoSuchElementException` instead of `InsufficientStockException` naming the product (3 tests) | Fixed by the Green commit 079e2b4 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/49933636832)); see the [TDD log](tdd-log.md) |
| 2026-12-17 | [PR #51 run](https://github.com/GKB-Ninja/TechOne/actions/runs/49934296497) | da36964 | Failed | Genuine (TDD Red) | ORDER-01 cycle 3: a quantity of 0 or less and an empty order were not rejected (3 tests) | Fixed by the Green commit 88bbda7 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/49934619121)); see the [TDD log](tdd-log.md) |
| 2026-12-17 | [PR #51 run](https://github.com/GKB-Ninja/TechOne/actions/runs/49936541595) | 7e3c714 | Failed | Genuine (TDD Red) | ORDER-01 cycle 4: the `OrderHandler` skeleton answered 501 to every `POST /orders` (6 tests) | Fixed by the Green commit 3906a88 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/49937141778)); see the [TDD log](tdd-log.md) |
| 2026-12-17 | [PR #51 run](https://github.com/GKB-Ninja/TechOne/actions/runs/49938840650) | 135ef67 | Failed | Genuine (TDD Red) | ORDER-01 cycle 5: `GET /orders` got 400 instead of 405, and a database error got the stand-in 501 instead of 503 (2 tests) | Fixed by the Green commit adfa71a ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/49939236779)); see the [TDD log](tdd-log.md) |
| 2026-12-17 | [PR #51 run](https://github.com/GKB-Ninja/TechOne/actions/runs/50135011404) | 3176261 | Failed | Genuine (TDD Red) | ORDER-01 cycle 6 (review of PR #51): the lines were reserved in the order the customer sent them, not in productId order (1 test) | Fixed by the Green commit 2422dc3 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/50135644926)); see the [TDD log](tdd-log.md) and [D-05](defect-log.md) |
| 2026-12-17 | [PR #52 run](https://github.com/GKB-Ninja/TechOne/actions/runs/50147043362) | f7b43bd | Failed | Genuine (TDD Red) | SETUP-05 (review of PR #52): a database error during `POST /sign-in` got the stand-in 501 instead of 503, and no warning was logged (1 test) | Fixed by the Green commit a4e49d6 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/50149071636)); see the [TDD log](tdd-log.md) and [D-04](defect-log.md) |
| 2026-12-20 | [PR #53 run](https://github.com/GKB-Ninja/TechOne/actions/runs/50639097662) | 7e9f1fc | Failed | Genuine (outside) | **Build image** failed: Maven inside the Docker build couldn't download `org.junit:junit-bom:5.14.4` from Maven Central. **Build and test** passed, and the commit only changed docs. | Next push passed with no change to `pom.xml` (run #101, 3896c61), so it looked like a temporary download failure (it came back on PR #54); see [D-06](defect-log.md) |
| 2026-12-21 | [PR #54 run](https://github.com/GKB-Ninja/TechOne/actions/runs/50836829236) | 67aedd6 | Failed | Genuine (outside) | **Build image** failed again: Maven Central answered 429 Too Many Requests for `org.junit:junit-bom:5.14.4`. **Build and test** passed | Second time (after run #100), so not a one-off: the image build now reuses cached layers; the download step says `CACHED` in [run #107](https://github.com/GKB-Ninja/TechOne/actions/runs/52167723257); see [D-06](defect-log.md) |
| 2026-12-27 | [PR #55 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52168971777) | 537ad92 | Failed | Genuine (TDD Red) | ORDER-03 cycle 1: `OrderService.moveTo` was an empty skeleton, so no order moved and no wrong step was refused (3 tests) | Fixed by the Green commit 86b390f ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52169484159)); see the [TDD log](tdd-log.md) |
| 2026-12-27 | [PR #55 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52170121656) | aad7131 | Failed | Genuine (TDD Red) | ORDER-03 cycle 2: a placed order was not charged or marked Paid, and no delivery time was saved (3 tests) | Fixed by the Green commit 487d4a6 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52170638963)); see the [TDD log](tdd-log.md) |
| 2026-12-28 | [PR #55 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52170949798) | 38027ab | Failed | Genuine (TDD Red) | ORDER-03 cycle 3: `GET /orders` still answered 405, and the `OrderStepHandler` skeleton answered 501 (9 tests) | Fixed by the Green commit e19a4de ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52171437870)); see the [TDD log](tdd-log.md) |
| 2026-12-28 | [PR #55 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52347434787) | 3a4e8e7 | Failed | Genuine (TDD Red) | ORDER-03 cycle 4, from Kerem's review: when the Paid step failed, the order and the taken stock stayed (1 test) | Fixed by the Green commit 6f035f3 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52348028825)); see the [TDD log](tdd-log.md) and [D-08](defect-log.md) |
| 2026-12-29 | [PR #57 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52393263470) | 2d17cfe | Failed | Genuine (TDD Red) | RETURN-01 cycle 1: the `ReturnService` skeleton saved nothing and refused nothing at the day-14 boundary (3 tests) | Fixed by the Green commit 79c52b2 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52393613386)); see the [TDD log](tdd-log.md) |
| 2026-12-29 | [PR #57 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52395692070) | c04e1da | Failed | Genuine (TDD Red) | RETURN-01 cycle 2: another customer's line was saved, and a missing line or delivery time failed with `NoSuchElementException` (4 tests) | Fixed by the Green commit 4e20adb ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52396040459)); see the [TDD log](tdd-log.md) |
| 2026-12-29 | [PR #57 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52396700521) | 8b75734 | Failed | Genuine (TDD Red) | RETURN-01 cycle 3: a second request for a line was saved, for each of the five statuses of the first one (5 tests) | Fixed by the Green commit 7130f0b ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52397299151)); see the [TDD log](tdd-log.md) |
| 2026-12-29 | [PR #57 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52399182722) | 333feb6 | Failed | Genuine (TDD Red) | RETURN-01 cycle 4: the order list gave no `lastReturnDay` for a delivered order (1 test) | Fixed by the Green commit 003bdc1 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52399555446)); see the [TDD log](tdd-log.md) |
| 2026-12-29 | [PR #57 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52400167921) | 450e2ee | Failed | Genuine (TDD Red) | RETURN-01 cycle 5: the `ReturnHandler` skeleton answered 501 to every `POST /returns` (8 tests) | Fixed by the Green commit def8c04 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52400597773)); see the [TDD log](tdd-log.md) |
| 2026-12-29 | [PR #58 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52405728196) | 44b0588 | Failed | Genuine (TDD Red) | RETURN-05 cycle 1: the `ReturnService.moveTo` skeleton made no step and refused none (26 tests) | Fixed by the Green commit d40e9e6 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52406099485)); see the [TDD log](tdd-log.md) |
| 2026-12-29 | [PR #58 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52406592076) | e55af90 | Failed | Genuine (TDD Red) | RETURN-05 cycle 2: status changes were not saved in a history (5 tests) | Fixed by the Green commit bfce637 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52407074794)); see the [TDD log](tdd-log.md) |
| 2026-12-29 | [PR #58 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52407488098) | 82b8a9d | Failed | Genuine (TDD Red) | RETURN-05 cycle 3: `GET /returns` still answered 405, and the `WaitingReturnsHandler` skeleton answered 501 (10 tests) | Fixed by the Green commit d8db440 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52408068578)); see the [TDD log](tdd-log.md) |
| 2026-12-29 | [PR #59 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52411750405) | 771d107 | Failed | Genuine (TDD Red) | ORDER-02: with the stock condition removed on purpose, the second order for the last unit got a database error (the CHECK constraint) instead of not enough stock, in all 100 runs | Fixed by the Green commit ad47790, which puts the condition back ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52412203632)); see the [TDD log](tdd-log.md) |
| 2026-12-29 | [PR #60 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52409095991) | 736c4ce | Failed | Genuine (TDD Red) | INVENTORY-01 cycle 1: the `InventoryService` skeleton changed no stock (3 tests) | Fixed by the Green commit 6106828 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52410425064)); see the [TDD log](tdd-log.md) |
| 2026-12-29 | [PR #60 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52411002240) | 95a24b1 | Failed | Genuine (TDD Red) | INVENTORY-01 cycle 2: an amount of 0 or less was accepted, and a change the stock doesn't allow failed with `NoSuchElementException` (5 tests) | Fixed by the Green commit 0b805b7 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52411792951)); see the [TDD log](tdd-log.md) |
| 2026-12-29 | [PR #60 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52412186169) | 4bb1ef9 | Failed | Genuine (TDD Red) | INVENTORY-01 cycle 3: the `StockHandler` skeleton answered 501 to every request (8 tests) | Fixed by the Green commit 32f45b2 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52413698896)); see the [TDD log](tdd-log.md) |
| 2026-12-29 | [PR #61 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52495618694) | fc02ed4 | Failed | Genuine (TDD Red) | RETURN-03 cycle 1: the `ReturnService.approve` and `reject` skeletons decided nothing, and `moveTo` took a reason on any step (16 tests) | Fixed by the Green commit d23c0cf ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52495906144)); see the [TDD log](tdd-log.md) |
| 2026-12-29 | [PR #61 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52496914229) | 1a979a0 | Failed | Genuine (TDD Red) | RETURN-03 cycle 2: the `ReturnDecisionHandler` skeleton answered 501 to every decision (13 tests) | Fixed by the Green commit 9c4a332 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52505469394)); see the [TDD log](tdd-log.md) |
| 2026-12-29 | [PR #63 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52521408889) | 46dd3bb | Failed | Genuine (TDD Red) | RETURN-04 cycle 1: the `ReturnService.recordItem` skeleton recorded nothing and refused nothing (13 tests) | Fixed by the Green commit c402fd0 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52525067052)); see the [TDD log](tdd-log.md) |
| 2026-12-29 | [PR #63 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52526800226) | 2f97f54 | Failed | Genuine (TDD Red) | RETURN-04 cycle 2: the `JdbcReturnRepository.addToStock` skeleton left the saved stock unchanged (127 test runs of 4 tests, two of them repeated 100 and 25 times) | Fixed by the Green commit 33087eb ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52528170019)); see the [TDD log](tdd-log.md) |
| 2026-12-29 | [PR #63 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52529440810) | 82f6248 | Failed | Genuine (TDD Red) | RETURN-04 cycle 3: `/returns/<id>/record` still answered 404 (18 tests) | Fixed by the Green commit 41268a8 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52531409398)); see the [TDD log](tdd-log.md) |
| 2026-12-30 | [PR #66 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52647832000) | 40c2140 | Failed | Genuine (TDD Red) | RETURN-06 cycle 1, change CH-1: a laptop still had 14 days and the line was read without its category (5 tests) | Fixed by the Green commit fafc433 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52648458939)); see the [TDD log](tdd-log.md) |
| 2026-12-30 | [PR #66 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52649609556) | 29459fe | Failed | Genuine (TDD Red) | RETURN-06 cycle 2, change CH-1: `GET /orders` gave no last return day on the lines (3 tests, one of them acceptance test AT-7) | Fixed by the Green commit 18c73a6 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52650110150)); see the [TDD log](tdd-log.md) |
| 2026-12-30 | [PR #68 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52671475032) | 755a59f | Failed | Genuine (TDD Red) | UI-01, change CH-2: a refused order still named only its first short product, by id (5 tests, one of them acceptance test AT-5) | Fixed by the Green commit 2364650 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52671897689)); see the [TDD log](tdd-log.md) |
| 2026-12-30 | [PR #68 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52675685880) | b6c7f0d | Failed | Genuine (TDD Red) | UI-01, change CH-2, from Beytullah's review: a product on two lines was listed with the stock left after its first line, or twice (3 tests) | Fixed by the Green commit c3a3f79 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52676138053)); see the [TDD log](tdd-log.md) |
| 2026-12-30 | [PR #69 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52679774169) | 235eb19 | Failed | Genuine (TDD Red) | UI-01: the `PageHandler` skeleton served no page (3 tests) | Fixed by the Green commit 1e4d2d1 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52680195496)); see the [TDD log](tdd-log.md) |
| 2026-12-30 | [PR #70 run](https://github.com/GKB-Ninja/TechOne/actions/runs/52759057568) | 28d6d02 | Failed | Genuine (TDD Red) | UI-02: there was no staff page, so `/staff.html` got 404 (2 tests) | Fixed by the Green commit 51868cf ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52761033287)); see the [TDD log](tdd-log.md) |

## What each card added

SETUP-02 added build and test, SETUP-04 added the coverage report, the Docker image and the line-ending check, SETUP-05 added the test deploy, ORDER-02 added the test database, and TEST-01 added the acceptance tests and the response time check. RELEASE-01 added the [rollback rehearsal](releases.md#rollback-rehearsal), in a workflow of its own because it is started by hand and tests releases that CI has already built.
