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
| D-02 | defect | 2026-12-12 | `GET /products` returns no product id, so a client can't say which product to order | code review of PR #41 | CATALOG-01's API, which ORDER-01 and the customer pages use | integration | critical | CATALOG-01's criteria listed what the customer sees, not what later cards need from the API, and nobody checked the API against ORDER-01 | id added to the catalogue JSON in PR #41 | `CatalogHandlerTest.returnsCatalogueAsJson` now expects the id | [red run](https://github.com/GKB-Ninja/TechOne/actions/runs/49016270364), [green run](https://github.com/GKB-Ninja/TechOne/actions/runs/49016892671) |
| D-03 | exercise | 2026-12-16 | Build and test failed at **Check line endings**, which named `docs/crlf-exercise.md`; **Build image** was skipped and the merge was blocked | planned exercise per SETUP-04's criteria | a file committed with CRLF line endings can't be merged, and no image is built from a failing run (SETUP-04) | configuration (CI line-ending check) | n/a (exercise) | `docs/crlf-exercise.md` written into Git with CRLF on purpose, past `.gitattributes` (`git hash-object --no-filters`) | file deleted in the next commit on PR #48; PR closed without merging | **Check line endings** passes again | [failed run](https://github.com/GKB-Ninja/TechOne/actions/runs/49831964943), [restored run](https://github.com/GKB-Ninja/TechOne/actions/runs/49832663014) |
| D-04 | defect | 2026-12-17 | When the database fails during `POST /sign-in`, the connection closes with no answer and nothing is logged | code review of PR #52 | sign-in (USER-01); errors are logged with enough detail to diagnose them (SETUP-05) | integration | minor | `SignInHandler` didn't catch database errors, and USER-01's tests had no case for a failing database | 503 and a logged warning in PR #52 | `SignInHandlerTest.databaseDownGets503AndIsLogged` | [red run](https://github.com/GKB-Ninja/TechOne/actions/runs/50147043362), [green run](https://github.com/GKB-Ninja/TechOne/actions/runs/50149071636) |
| D-05 | defect | 2026-12-17 | Two orders for the same products in opposite order could lock each other; PostgreSQL would cancel one, and that customer would get 503 although the item was in stock | code review of PR #51, by reasoning | ORDER-01: an order within the available stock is accepted | concurrency | major | `OrderService` reserved the products in the order the customer sent them, and each reserved product stays locked until the transaction ends | products are reserved in productId order in PR #51 | `OrderServiceTest.linesAreReservedInProductIdOrder` | [red run](https://github.com/GKB-Ninja/TechOne/actions/runs/50135011404), [green run](https://github.com/GKB-Ninja/TechOne/actions/runs/50135644926) |
| D-06 | defect | 2026-12-20 | **Build image** failed on PR #53, and again on PR #54: Maven inside the Docker build couldn't download `org.junit:junit-bom:5.14.4` | CI runs on PR #53 and PR #54 | the image build (SETUP-04); no app behaviour | configuration | minor | Every image build downloaded all Maven dependencies from Maven Central again, with no cache, so one failed download failed the build. Run #100 said "Could not find artifact", run #105 got 429 Too Many Requests. **Build and test** passed both times; it has its own Maven cache | The image build reuses the image layers of earlier runs (`cache-from`/`cache-to: type=gha` in `ci.yml`, TEST-02), so the dependencies are only downloaded again when `pom.xml` or the base image changes, or the cache expires | none: the image build itself is the check | [PR #53 run](https://github.com/GKB-Ninja/TechOne/actions/runs/50639097662), [PR #53 next run](https://github.com/GKB-Ninja/TechOne/actions/runs/50639345021), [PR #54 run](https://github.com/GKB-Ninja/TechOne/actions/runs/50836829236), [PR #54 run with the cache](https://github.com/GKB-Ninja/TechOne/actions/runs/52167723257) |
| D-07 | exercise | 2026-12-21 | `mvn verify` failed: `OrderServiceTest.quantity0IsRejected` and `OrderHandlerTest.quantity0Gets400` failed, so an order for 0 items was accepted (201). The 201 comes from the tests' fake repository: in the real app `CHECK (quantity > 0)` in `V4__orders.sql` would still refuse the order, so nothing would be saved and the customer would get 503 instead of 400 | planned exercise per TEST-02's criteria (fault injection) | ORDER-01: a quantity of 0 or less is rejected and no stock changes | boundary | n/a (exercise) | Fault put in on purpose in a separate working copy of `main` (e39cc98): `quantity() <= 0` changed to `quantity() < 0` in `OrderService.requireValid` ([diff](evidence/fault-injection/2026-12-21-quantity-boundary/fault.diff)) | Code restored with `git checkout`; never committed or pushed | the same two tests | [fault output](evidence/fault-injection/2026-12-21-quantity-boundary/1-fault-mvn-verify.txt) (50 tests, 2 failures), [restored output](evidence/fault-injection/2026-12-21-quantity-boundary/2-restored-mvn-verify.txt) (50 tests, 0 failures) |
| D-08 | defect | 2026-12-28 | If marking a new order as Paid failed, the customer got 503, but the order and the taken stock stayed. A customer who tried again would take the stock twice | code review of PR #55 | ORDER-03, ORDER-01: a failed order leaves no order and no stock change | integration | major | `OrderService.placeOrder` saved the order in one transaction and marked it Paid in a second one | reserve, save, mark as Paid and charge are one transaction in PR #55 | `OrderServiceTest.failedPaidStepLeavesNothingBehind` | [red run](https://github.com/GKB-Ninja/TechOne/actions/runs/52347434787), [green run](https://github.com/GKB-Ninja/TechOne/actions/runs/52348028825) |
| D-09 | defect | 2026-12-29 | `/health`, `/products` and `/sign-in` also answer longer paths: `GET /products/abc` gives the whole catalogue with 200 instead of 404 | code review of PR #58 | an address that doesn't exist gets 404, as in `/orders` and `/returns`; no data is changed or shown that isn't public | logic | minor | `HttpServer` sends every longer path to the same handler, and these three handlers don't check the path | not fixed: [known limitation of v1.0.0](releases.md#known-limitations-of-v100) (RELEASE-01), because nothing in the app uses such an address, and it shows no private data | none | n/a (not fixed) |
| D-10 | defect | 2026-12-15 | `GET /sign-in` gets 400 "Send email and password as JSON" instead of 405 (row added 2026-12-29) | code review of PR #46 | another method than POST gets 405, as in the other handlers | logic | minor | `SignInHandler` doesn't check the method | not fixed: [known limitation of v1.0.0](releases.md#known-limitations-of-v100) (RELEASE-01), because the pages only send POST, and a wrong request is refused either way | none | n/a (not fixed) |
| D-11 | defect | 2026-12-29 | When staff record a returned item as good and the stock would go above 2,147,483,647, they get 503, as if the database were down, and trying again gives the same answer. The stock and the return stay as they were | code review of PR #63 | recording a returned item (RETURN-04, SR-16, which doesn't name this case); SR-9 answers 400 for the same limit when staff add stock | boundary | minor | `ADD_TO_STOCK` in `JdbcReturnRepository` doesn't check the limit first, as `CHANGE_STOCK` in `JdbcProductRepository` does, so PostgreSQL refuses the number and the handler reports a database error | not fixed: known limitation, because no real stock gets near this number | none | n/a (not fixed) |
| D-12 | defect | 2026-12-30 | On the customer page, signing in with a wrong password shows nothing: no message, and the form stays as it was. The API answers 401 "Wrong email or password" | manual check in a browser while building the staff page (UI-02) | "when the API refuses a request, the page shows the reason" (UI-01's criterion, UR-8) | logic | minor | `refused` in `app.js` said nothing on any 401 when nobody was signed in, because it took it for an ended session. That check came with 5520afe, a fix from the review of PR #69; a wrong password was checked in the review before that fix, and the check after it doesn't mention one | `api` now says itself whether a session ended, so only that case is skipped. The pages also say when the store doesn't answer at all, which showed nothing before. PR #70 | none: the pages have no automated browser tests. Checked by hand on both pages, before and after the fix | [fix run](https://github.com/GKB-Ninja/TechOne/actions/runs/52762794525) |
| D-13 | defect | 2026-12-30 | On the staff page, when the session has ended (for example after a restart of the app) and staff approve or reject a return, the page says "The waiting returns couldn't be loaded again: Sign in first" instead of "Your session has ended. Please sign in again." It sounds as if the decision was saved, but it wasn't | code review of PR #70 | "when the API refuses a request, the page shows the reason and doesn't show the action as done" (UI-02's criterion, UR-8) | logic | minor | `approveReturn` and `rejectReturn` in `staff.js` loaded the list again even when the session had ended, and the refusal of that second request replaced the message. The first browser check of an ended session only tried shipping an order, which loads nothing again | the list isn't loaded again when the session has ended, in PR #70. Changing stock and the customer page don't have this problem | none: the pages have no automated browser tests. Checked by hand for approve and reject, after the problem was reproduced | [PR #70 runs](https://github.com/GKB-Ninja/TechOne/pull/70/checks) |

## Analysis (TEST-02)

TEST-02 analyses D-02 to D-07 here. Exercises are labelled as exercises. A defect found before it reached `main` is rated by what it would have done there.

### D-02 (defect): `/products` had no product id

- **Category and severity:** integration, critical. Without the id nobody could say which product to order, which blocks the main workflow. It was first rated minor because the review caught it before ORDER-01 was built.
- **Symptom:** `GET /products` answered without a product id.
- **How found:** code review of [PR #41](https://github.com/GKB-Ninja/TechOne/pull/41).
- **Affected:** CATALOG-01 ([#6](https://github.com/GKB-Ninja/TechOne/issues/6)), whose API is used by ORDER-01 ([#8](https://github.com/GKB-Ninja/TechOne/issues/8)) and the customer pages.
- **Root cause:** CATALOG-01's criteria listed what a customer sees, not what later cards need from the API. The tests checked the criteria, so they passed.
- **Fix and regression test:** the id was added to the answer in PR #41, and `CatalogHandlerTest.returnsCatalogueAsJson` expects it (TDD log, "CATALOG-01 /products includes the product id").
- **Evidence:** [red run](https://github.com/GKB-Ninja/TechOne/actions/runs/49016270364), [green run](https://github.com/GKB-Ninja/TechOne/actions/runs/49016892671).

### D-03 (exercise): a file committed with CRLF

- **Category and severity:** configuration (CI line-ending check), n/a (exercise).
- **Symptom:** **Build and test** failed at **Check line endings**, which named `docs/crlf-exercise.md`. **Build image** was skipped and the merge was blocked.
- **How found:** planned exercise on [PR #48](https://github.com/GKB-Ninja/TechOne/pull/48).
- **Affected:** SETUP-04 ([#27](https://github.com/GKB-Ninja/TechOne/issues/27)): a file with CRLF line endings can't be merged.
- **Root cause:** the fault was put in on purpose, past `.gitattributes`. The check itself comes from the week 3 decision about PRs #23 and #28, where small edits showed up as whole-file changes.
- **Fix and regression test:** the file was deleted and the PR closed without merging. The check runs on every PR.
- **Evidence:** [failed run](https://github.com/GKB-Ninja/TechOne/actions/runs/49831964943), [restored run](https://github.com/GKB-Ninja/TechOne/actions/runs/49832663014).

### D-04 (defect): `/sign-in` gave no answer when the database failed

- **Category and severity:** integration, minor. Nobody can sign in while the database is down, with or without this defect; what was missing was a clear answer and a log line. It is still worth analysing because the same gap was in two handlers.
- **Symptom:** with the database down, `POST /sign-in` closed the connection with no answer and logged nothing.
- **How found:** code review of [PR #52](https://github.com/GKB-Ninja/TechOne/pull/52). It had been on `main` since USER-01.
- **Affected:** sign-in (USER-01, [#17](https://github.com/GKB-Ninja/TechOne/issues/17)) and the logging criterion of SETUP-05 ([#35](https://github.com/GKB-Ninja/TechOne/issues/35)).
- **Root cause:** `SignInHandler` didn't catch database errors, and USER-01's tests had no case for a failing database.
- **Pattern:** `/orders` had the same problem while ORDER-01 was being built, found and fixed earlier the same day (TDD log, "ORDER-01 POST /orders answers 405 to other methods and 503 when the database is down"). Nobody then checked the other handlers. A fix in one place wasn't checked in the places like it.
- **Fix and regression test:** 503 and a logged warning in PR #52, checked by `SignInHandlerTest.databaseDownGets503AndIsLogged` (TDD log, SETUP-05). All four endpoints that use the database (`/health`, `/products`, `/orders`, `/sign-in`) now have a database-down test.
- **Prevention:** a new line in the working agreement: when a failure is fixed in one handler, every handler is checked for the same case.
- **Evidence:** [red run](https://github.com/GKB-Ninja/TechOne/actions/runs/50147043362), [green run](https://github.com/GKB-Ninja/TechOne/actions/runs/50149071636).

### D-05 (defect): two orders could lock each other

- **Category and severity:** concurrency, major. A rule is wrong: an order within the available stock could be refused.
- **Symptom:** one order reserves product A then B, another B then A. Each can wait for the other, PostgreSQL cancels one, and that customer gets 503 although the item was in stock.
- **How found:** by reasoning, in the code review of [PR #51](https://github.com/GKB-Ninja/TechOne/pull/51). It was never seen happening: a local race of 40 such pairs didn't trigger it, because each order is short.
- **Affected:** ORDER-01 ([#8](https://github.com/GKB-Ninja/TechOne/issues/8)). It was fixed before the merge, so it never reached `main`.
- **Root cause:** `OrderService` reserved the products in the order the customer sent them, and each one stays locked until the transaction ends.
- **Fix and regression test:** products are reserved in productId order, so all orders lock them in the same order. `OrderServiceTest.linesAreReservedInProductIdOrder` checks this without a database (TDD log, "ORDER-01 lines are reserved in productId order, so two orders can't lock each other"). Orders racing on a real database are ORDER-02's test.
- **Evidence:** [red run](https://github.com/GKB-Ninja/TechOne/actions/runs/50135011404), [green run](https://github.com/GKB-Ninja/TechOne/actions/runs/50135644926).

### D-06 (defect): the image build depended on Maven Central every time

- **Category and severity:** configuration, minor. No app behaviour changed and the next run passed. It is still worth analysing because it happened twice, and on `main` a failed image build also means no deploy.
- **Symptom:** **Build image** failed while downloading `org.junit:junit-bom:5.14.4`. Run #100 said "Could not find artifact"; run #105 got 429 Too Many Requests.
- **How found:** CI on [PR #53](https://github.com/GKB-Ninja/TechOne/pull/53) and [PR #54](https://github.com/GKB-Ninja/TechOne/pull/54).
- **Affected:** the image build of SETUP-04 ([#27](https://github.com/GKB-Ninja/TechOne/issues/27)).
- **Root cause:** every image build downloaded all Maven dependencies again, with no cache, so one failed download failed the build.
- **Fix and regression test:** **Build image** reuses the image layers of earlier runs (`ci.yml`, PR #54). There is no separate test: the image build is the check.
- **Is the fix shown to work?** Yes. [Run #106](https://github.com/GKB-Ninja/TechOne/actions/runs/50838086699) was the first with the cache, so it only filled it: it downloaded everything and passed because Maven Central answered. In [run #107](https://github.com/GKB-Ninja/TechOne/actions/runs/52167723257) the download step (`dependency:go-offline`) says `CACHED`. That commit changed no code, so the other build steps were cached too; when `src` changes, `package` runs again.
- **Limits:** the dependencies are downloaded again when `pom.xml` or the base image changes, or the cache expires. The first `main` run after the merge also starts without this cache, because a PR's cache isn't shared with `main`.
- **Evidence:** [run #100](https://github.com/GKB-Ninja/TechOne/actions/runs/50639097662), [run #105](https://github.com/GKB-Ninja/TechOne/actions/runs/50836829236), [run #107 with the cache](https://github.com/GKB-Ninja/TechOne/actions/runs/52167723257).

### D-07 (exercise): fault injection in the quantity rule

- **Category and severity:** boundary, n/a (exercise).
- **Symptom:** `mvn verify` failed on two tests, `OrderServiceTest.quantity0IsRejected` and `OrderHandlerTest.quantity0Gets400`.
- **How found:** planned exercise, in a separate working copy of `main`. Nothing was committed or pushed, so there is no PR and the evidence is the saved output.
- **Affected:** ORDER-01 ([#8](https://github.com/GKB-Ninja/TechOne/issues/8)), "a quantity of 0 or less is rejected, no order is created, and stock stays the same". An off-by-one at a boundary is easy to make and hard to see in review.
- **Root cause:** the fault we put in, `quantity() < 0` instead of `quantity() <= 0`.
- **Fix and regression test:** the code was restored and all 50 tests passed. The same two tests are the regression tests, one for the service and one for the HTTP answer.
- **What we learned:** the tests catch the fault in both layers. In the real app the database would also refuse the order, but with a 503 instead of a clear 400.
- **Evidence:** [fault](evidence/fault-injection/2026-12-21-quantity-boundary/fault.diff), [fault output](evidence/fault-injection/2026-12-21-quantity-boundary/1-fault-mvn-verify.txt), [restored output](evidence/fault-injection/2026-12-21-quantity-boundary/2-restored-mvn-verify.txt).

### Lessons that changed something

| Lesson | From | Change | Kind of change |
|---|---|---|---|
| An API must give what later cards need from it, not only what the user sees | D-02 | `/products` includes the id, its test expects it and the README mentions it. CATALOG-01's criteria were not changed | test |
| Every endpoint that uses the database needs a database-down test | D-04 | `SignInHandlerTest.databaseDownGets503AndIsLogged`; all four endpoints are covered | test |
| A fix in one place must be checked in the places like it | D-04 and the same gap in `/orders` | New line under "Pull requests and reviews" in the [working agreement](working-agreement.md) | policy |
| Two orders must lock products in the same order | D-05 | Products are reserved in productId order, checked by `linesAreReservedInProductIdOrder` | test |
| A failure that repeats isn't a one-off: fix the cause | D-06 | **Build image** reuses cached layers | pipeline |

D-03 changed nothing new. It tested the **Check line endings** step, which came from the week 3 decision about PRs #23 and #28.
