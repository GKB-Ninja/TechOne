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

## Analysis (TEST-02)

TEST-02 analyses at least three significant defects or exercises, in this section.

<!-- For each analysed row: what happened, why, what we changed so it doesn't happen again (a test, a policy, a requirement or the pipeline), and the evidence. Label exercises as exercises. -->