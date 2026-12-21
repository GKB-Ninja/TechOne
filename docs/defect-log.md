# Defect log

Add a row when we find a defect that affects behaviour, a requirement, the build or the deployment, and for every controlled exercise we run on purpose (a deliberate CI failure, fault injection, a diagnostic drill). Typos and failures fixed before the first push don't need a row. Repeated error messages from the same cause are one defect.

**Kind:** `defect` (found, not planned) or `exercise` (planned and run on purpose). The assignment asks us to label exercises accurately, so an exercise is never recorded as a defect.
**Categories:** requirement ambiguity, logic, boundary, integration, configuration, concurrency.
**Severity:** critical (blocks the main workflow or loses store data), major (a rule is wrong), minor (everything else).

For an exercise, "How found" is "planned exercise", "Root cause" is the fault we introduced, and "Fix" is how we restored it.

**Links:** if a row has a CI run, link it in the last column; the CI evidence log in `docs/ci.md` points back with this row's ID. An exercise run locally links its saved output instead. A defect found outside CI (in review, manual testing or the acceptance run) links the CI run of its fix PR as regression evidence.

| ID | Kind | Date | Symptom | How found | Affected behaviour / requirement | Category | Severity | Root cause | Fix (PR) | Regression test | CI run or saved output |
|---|---|---|---|---|---|---|---|---|---|---|---|
| D-01 | exercise | 2026-11-28 | Build and test check failed, Test results named `testsRunOnJava21OrNewer`, merge was blocked | planned exercise per SETUP-02's criteria (row added 2026-12-08) | a failing test is visible and blocks the merge | configuration (CI merge gate) | n/a (exercise) | `BuildSetupTest` changed on purpose to require Java 99 | reverted in the next commit on PR #24; PR closed without merging | `testsRunOnJava21OrNewer` passes again | [failed run](https://github.com/GKB-Ninja/TechOne/actions/runs/46081071299), [restored run](https://github.com/GKB-Ninja/TechOne/actions/runs/46083477894) |
| D-02 | defect | 2026-12-12 | `GET /products` returns no product id, so a client can't say which product to order | code review of PR #41 | CATALOG-01's API, which ORDER-01 and the customer pages use | integration | minor | CATALOG-01's criteria listed what the customer sees, not what later cards need from the API, and nobody checked the API against ORDER-01 | id added to the catalogue JSON in PR #41 | `CatalogHandlerTest.returnsCatalogueAsJson` now expects the id | [red run](https://github.com/GKB-Ninja/TechOne/actions/runs/49016270364), [green run](https://github.com/GKB-Ninja/TechOne/actions/runs/49016892671) |
| D-03 | exercise | 2026-12-16 | Build and test failed at **Check line endings**, which named `docs/crlf-exercise.md`; **Build image** was skipped and the merge was blocked | planned exercise per SETUP-04's criteria | a file committed with CRLF line endings can't be merged, and no image is built from a failing run (SETUP-04) | configuration (CI line-ending check) | n/a (exercise) | `docs/crlf-exercise.md` written into Git with CRLF on purpose, past `.gitattributes` (`git hash-object --no-filters`) | file deleted in the next commit on PR #48; PR closed without merging | **Check line endings** passes again | [failed run](https://github.com/GKB-Ninja/TechOne/actions/runs/49831964943), [restored run](https://github.com/GKB-Ninja/TechOne/actions/runs/49832663014) |
| D-04 | defect | 2026-12-17 | When the database fails during `POST /sign-in`, the connection closes with no answer and nothing is logged | code review of PR #52 | sign-in (USER-01); errors are logged with enough detail to diagnose them (SETUP-05) | integration | minor | `SignInHandler` didn't catch database errors, and USER-01's tests had no case for a failing database | 503 and a logged warning in PR #52 | `SignInHandlerTest.databaseDownGets503AndIsLogged` | [red run](https://github.com/GKB-Ninja/TechOne/actions/runs/50147043362), [green run](https://github.com/GKB-Ninja/TechOne/actions/runs/50149071636) |
| D-06 | defect | 2026-12-20 | **Build image** failed on PR #53, and again on PR #54: Maven inside the Docker build couldn't download `org.junit:junit-bom:5.14.4` (on PR #54: 429 Too Many Requests) | CI runs on PR #53 and PR #54 | the image build (SETUP-04); no app behaviour | configuration | minor | Every image build downloaded all Maven dependencies from Maven Central again, with no cache, and Maven Central refused some of those requests. **Build and test** passed both times; it has its own Maven cache | The image build reuses the image layers of earlier runs (`cache-from`/`cache-to: type=gha` in `ci.yml`, TEST-02), so the dependencies are only downloaded when `pom.xml` changes | none: the image build itself is the check | [PR #53 run](https://github.com/GKB-Ninja/TechOne/actions/runs/50639097662), [PR #53 next run](https://github.com/GKB-Ninja/TechOne/actions/runs/50639345021), [PR #54 run](https://github.com/GKB-Ninja/TechOne/actions/runs/50836829236) |
| D-05 | exercise | 2026-12-21 | `mvn verify` failed: `OrderServiceTest.quantity0IsRejected` and `OrderHandlerTest.quantity0Gets400` failed, so an order for 0 items was accepted (201) | planned exercise per TEST-02's criteria (fault injection) | ORDER-01: a quantity of 0 or less is rejected and no stock changes | boundary | n/a (exercise) | Fault put in on purpose in a separate working copy of `main` (e39cc98): `quantity() <= 0` changed to `quantity() < 0` in `OrderService.requireValid` ([diff](evidence/fault-injection/2026-12-21-quantity-boundary/fault.diff)) | Code restored with `git checkout`; never committed or pushed | the same two tests | [fault output](evidence/fault-injection/2026-12-21-quantity-boundary/1-fault-mvn-verify.txt) (50 tests, 2 failures), [restored output](evidence/fault-injection/2026-12-21-quantity-boundary/2-restored-mvn-verify.txt) (50 tests, 0 failures) |

## Analysis (TEST-02)

TEST-02 analyses at least three significant defects or exercises, in this section.

<!-- For each analysed row: what happened, why, what we changed so it doesn't happen again (a test, a policy, a requirement or the pipeline), and the evidence. Label exercises as exercises. -->

### D-02 (defect): `/products` had no product id

- **What happened:** CATALOG-01 was built and tested, but `GET /products` gave no id, so ORDER-01 and the customer pages couldn't say which product to order. Found in the review of PR #41.
- **Why:** CATALOG-01's criteria listed what a customer sees, not what later cards need from the API. The tests checked the criteria, so they passed.
- **What we changed:** a requirement and a test. CATALOG-01's answer now includes the id, `CatalogHandlerTest.returnsCatalogueAsJson` checks it (TDD log, CATALOG-01).
- **Evidence:** [red run](https://github.com/GKB-Ninja/TechOne/actions/runs/49016270364), [green run](https://github.com/GKB-Ninja/TechOne/actions/runs/49016892671).

### D-04 (defect): `/sign-in` gave no answer when the database failed

- **What happened:** with the database down, `POST /sign-in` closed the connection with no answer and logged nothing. Found in the review of PR #52; it had been on `main` since USER-01.
- **Why:** `SignInHandler` didn't catch database errors, and USER-01's tests had no case for a failing database. `/products` and `/orders` already answered 503, but nothing made every handler do it.
- **What we changed:** a test. `SignInHandlerTest.databaseDownGets503AndIsLogged` (TDD log, SETUP-05) fails if the handler stops answering 503 or logs the email or password. All three handlers now have a database-down test.
- **Evidence:** [red run](https://github.com/GKB-Ninja/TechOne/actions/runs/50147043362), [green run](https://github.com/GKB-Ninja/TechOne/actions/runs/50149071636).

### D-05 (exercise): fault injection in the quantity rule

- **What happened:** on purpose, in a separate working copy of `main`, `OrderService` was changed to accept a quantity of 0 (`< 0` instead of `<= 0`). `mvn verify` failed on two tests, one for the service and one for the HTTP answer. With the code restored, all 50 tests passed. Nothing was committed or pushed.
- **Why this rule:** "no order for 0 or fewer items" protects stock and orders (ORDER-01), and an off-by-one at a boundary is a fault that is easy to make and hard to see in review.
- **What we learned:** the boundary is covered at both layers, so the fault couldn't pass unseen. It was run locally rather than on a PR, so the evidence is the saved output.
- **Evidence:** [fault](evidence/fault-injection/2026-12-21-quantity-boundary/fault.diff), [fault output](evidence/fault-injection/2026-12-21-quantity-boundary/1-fault-mvn-verify.txt), [restored output](evidence/fault-injection/2026-12-21-quantity-boundary/2-restored-mvn-verify.txt).

### Lessons that changed something

| Lesson | From | Change | Kind of change |
|---|---|---|---|
| A card's criteria must cover what later cards need from it, not only what the user sees | D-02 | CATALOG-01's API includes the id, checked by a test | requirement, test |
| Every HTTP handler needs a database-down test | D-04 | `SignInHandlerTest.databaseDownGets503AndIsLogged`; all three handlers are covered | test |
| A broken file shouldn't reach `main` unseen | D-03 | **Check line endings** step in CI, which blocks the merge (SETUP-04) | pipeline |
| A failure that repeats isn't a one-off: after the second Maven Central failure, fix the cause | D-06 | **Build image** reuses cached layers, so it stops downloading every dependency on every run | pipeline |