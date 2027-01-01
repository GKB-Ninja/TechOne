# Test report

Card: TEST-01 (#38). Version 7, 2027-01-01.

The checks of the whole workflow: the acceptance scenarios, the integration tests and the non-functional requirements (NFRs), with their results (assignment sections 3 and 7). The unit tests of each rule are in the [traceability matrix](traceability.md) and the [TDD log](tdd-log.md).

| Check | Result |
|---|---|
| [Acceptance scenarios](#acceptance-scenarios) | **All 7 pass.** They run automatically on every pull request and on `main` (AT-1 to AT-6 in the [`main` run](https://github.com/GKB-Ninja/TechOne/actions/runs/52614371316) at aa7c882: 626 tests, none failed or skipped; AT-7, added by RETURN-06, in its [regression run](https://github.com/GKB-Ninja/TechOne/actions/runs/52650738645) at 1423f19: 633 tests, none failed or skipped). All 7 also pass on the release commit of `v1.0.0`, in [run #240](https://github.com/GKB-Ninja/TechOne/actions/runs/52801482121): 652 tests, none failed or skipped |
| [Integration tests](#integration-tests) | 7 test classes against PostgreSQL 17, run in the same CI job |
| [NFR-1](#nfr-1-response-time-on-the-busiest-day) response time | **Met:** every request was answered within 2 seconds, and none got a 5xx error |
| [NFR-2](#nfr-2-a-new-staff-member-finishes-a-first-return) first return by new staff | **Met:** both participants finished within 5 minutes, without help with the page |
| [NFR-3](#nfr-3-no-oversell-under-concurrent-orders) no oversell | **Met:** 0 failed runs out of 100 |
| [NFR-4](#nfr-4-credentials-and-staff-only-actions) credentials and staff-only actions | **Met:** all three measures |

## Acceptance scenarios

`MainWorkflowTest` starts the whole app (`App.start`, the same wiring as in production) with a real PostgreSQL 17 database, and uses only the HTTP API, as the customer and the staff do. The browser pages only call that API and hold no rules (architecture note [D2](design/architecture-note.md#decisions)), so the acceptance tests stay at API level. `PagesTest` checks that the running app serves the customer page and the staff page with every script and style sheet they name, and that the staff page has a part for each staff task. What the pages do with the API's answers was checked by hand in a browser (PR #69, PR #70). A clock that the test moves stands in for the 14 and 30 days.

AT-1 to AT-3 follow the main workflow to each of its ends: restocked, rejected and closed. AT-4 to AT-6 are the detailed [scenarios](scenarios.md) SC-3, SC-2 and SC-1. AT-7 checks change [CH-1](change-log.md): a laptop's 30 days next to a cable's 14 days in one order.

| ID | Given | When | Then | Requirements | Test |
|---|---|---|---|---|---|
| AT-1 | a product with stock 3 | a customer orders 1, staff ship and deliver it, the customer asks to return it on day 4, staff approve it and record it as good | the order is Paid, then Delivered with 15 March as the last return day of its line (delivered on 1 March); the return waits in the staff's list, then is Approved with the customer's next step, then Restocked; the stock goes 3 → 2 → 3, and recording it again is refused and leaves 3 | SR-1, SR-2, SR-5, SR-11, SR-12, SR-13 to SR-18 | `goodItemGoesBackInStock` |
| AT-2 | a requested return | staff reject it, first without a reason, then with one | without a reason it is refused and stays Requested; with one it is Rejected and the customer sees the reason; a second request, an approval and a restock are all refused, and the stock doesn't change | SR-13, SR-15, SR-17, SR-18 | `rejectedReturnIsFinal` |
| AT-3 | an approved return | staff record the item as damaged | the return is Closed, the customer sees why, the stock doesn't change, and it can't be restocked later | SR-16, SR-17, SR-18 | `damagedItemIsNotRestocked` |
| AT-4 (SC-3) | two orders delivered on 1 March | one customer asks for a return on 15 March at 23:59:59 store time, the other on 16 March at 00:00 | the first is accepted; the second is refused with "The return window ended on 2027-03-15", no return is saved, and the order stays Delivered | SR-13, DT-1 (R3, R6) | `returnWindowEndsAfterDay14` |
| AT-5 (SC-2) | keyboards with stock 8, a mouse with stock 0 | a customer orders 2 keyboards and 1 mouse, then only the 2 keyboards | the first order is refused whole and names the mouse with its name and stock 0 (CR-12): no order, stock still 8; the second is placed and the stock is 6 | SR-4 to SR-7 | `shortProductRefusesTheWholeOrder` |
| AT-6 (SC-1) | a monitor with stock 1 | two customers order it at the same moment | one order is placed, the other gets the insufficient-stock answer; the stock is 0 and the catalogue shows it as out of stock | SR-1, SR-6, SR-8 | `lastItemIsSoldOnce` |
| AT-7 (CH-1) | a laptop and a cable, each with stock 3 | a customer orders both in one order, staff ship and deliver it, and on 20 March the customer asks to return each | the laptop's line has 31 March as its last return day and the cable's 15 March, and the order has none; the laptop's request is accepted, the cable's is refused with "The return window ended on 2027-03-15", and the customer has one return | SR-13, SR-14, DT-1 (R3, R6) | `laptopCanBeReturnedUntilDay30` |

**Do the tests notice a fault?** Checked on 2026-12-29 in a separate copy of the code, never committed. Each of these faults made at least one of the new tests fail: a return window of 15 days, a good item that isn't added to the stock, another reason on a damaged item, the staff's waiting list open to everyone, and an 8-byte salt. The other 608 tests, which were there before TEST-01, all passed with the waiting list open to everyone and with weak password hashes (8-byte salts, 1,000 iterations), so [NFR-4](#nfr-4-credentials-and-staff-only-actions) needed its own tests.

## Integration tests

They run the real SQL, constraints and transactions in PostgreSQL 17, the CI job's own [test database](ci.md#test-database). CI fails if that database is missing, so a green run always means they ran. The numbers are from the [`main` run](https://github.com/GKB-Ninja/TechOne/actions/runs/52541853934) at 7c08466 (2026-12-29): 608 tests, none failed or skipped. UI-01 added two more to `JdbcOrderRepositoryTest` for CR-12 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52676138053)). RETURN-06 added one test each to `JdbcOrderRepositoryTest` and `JdbcReturnRepositoryTest` ([regression run](https://github.com/GKB-Ninja/TechOne/actions/runs/52650738645)).

| Test class | What it checks | Test runs |
|---|---|---|
| `LastUnitTest` | two orders for the last unit at the same moment (ORDER-02, SR-8, NFR-3) | 100 |
| `StockChangeDatabaseTest` | staff change the stock while customers order (INVENTORY-01, SR-9, SR-10) | 129 |
| `ReturnStepsDatabaseTest` | several staff act on one return at the same moment; restocking adds the item once (RETURN-03, RETURN-04, SR-10, SR-15, SR-16) | 155 |
| `JdbcProductRepositoryTest` | products are read with their category, price and stock (SR-1) | 2 |
| `JdbcUserRepositoryTest` | accounts are found, and a missing password is set once (SR-2) | 2 |
| `JdbcOrderRepositoryTest` | an order is saved or rolled back whole, and its steps are saved; each line is read with its product's category; a refused order names every short product once, with its name and stock (SR-5 to SR-7, SR-11, SR-14) | 7 |
| `JdbcReturnRepositoryTest` | returns and their history are saved, one line can have one request, and a line is read with its product's category (SR-13, SR-17) | 9 |

The acceptance tests above also use this database, through the API.

## Non-functional requirements

The thresholds and conditions are in the [SRS](srs.md#non-functional-requirements).

### NFR-1 Response time on the busiest day

**Met.** With 20 customers at the same time, every request was answered within 2 seconds (the threshold is 95 %), and none got a 5xx error. The slowest answer took 0.39 seconds.

| Endpoint | Requests | Within 2 s | Median | 95th percentile | Slowest | 5xx errors |
|---|---|---|---|---|---|---|
| `GET /products` | 26,343 | 100 % | 90 ms | 152 ms | 344 ms | 0 |
| `POST /orders` | 26,353 | 100 % | 137 ms | 197 ms | 388 ms | 0 |

- Result: [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52614371316) started by hand on `main` at aa7c882, 2026-12-30, 00:12 to 00:17 (Turkey time), in the step **Measure the response time (NFR-1)**.
- Environment: the test environment, a GitHub-hosted runner (`ubuntu26`, image 20261214.36.1) with 4 CPUs (AMD EPYC 7763) and 16 GB memory. The app, its database and the load ran on it together.
- **What this means:** a shared CI machine is not the store's server, so the result shows the order of magnitude, not a promise for production. The owner accepted this in the [SRS review](srs-review.md#the-owners-answers-to-the-questions) (Q7).

`ResponseTimeCheck` does what the SRS describes: 20 customers, each viewing the catalogue and then ordering 1 unit of a random product with no pause, for 5 minutes after a 30-second warm-up. `nfr-1-products.sql` makes it 40 products with a stock of 100,000 each. How to run it: [Response time check](ci.md#response-time-check-nfr-1). The check fails if less than 95 % of either endpoint's requests are answered within 2 seconds, or if any answer is a 5xx error. It also fails on any other wrong answer, such as a refused order, because then it didn't measure what NFR-1 describes. `ResponseTimeCheckTest` checks that it counts right.

### NFR-2 A new staff member finishes a first return

**Met: both participants finished within 5 minutes, without help with the page.** Measured on 2026-12-30 on the staff page (UI-02, change CH-3).

| Participant | Date and time (Turkey) | Time | Asked for help? | Where they hesitated |
|---|---|---|---|---|
| Beytullah Arslan | 2026-12-30 17:34 | at most 2:52, by the app's records | No | Nowhere |
| Kerem Özakça | 2026-12-30 17:45 | 2:36 | Not about the page. Kerem asked for the staff account's e-mail and password, which the participant should have been given at the start | First tried to record the item before approving the return. The page's message made clear that it had to be approved first |

- **Beytullah's time:** the stopwatch showed 4:42, but it was stopped late, after Beytullah had also tried the stock form. So the time comes from the app's records. Even 4:42 is within 5 minutes.
- **Version:** both used f464566. The page changed once after that, in the message when a session has ended (D-13), which isn't part of this task.

How it was measured:

- **Participants:** at least 2 people who haven't used the staff page and didn't build it. They do it before they review UI-02.
- **Start:** the app runs locally from the [README](../README.md#run-the-app-with-docker), with one Requested return of a 24-inch monitor. The participant gets the address of the staff page and the staff account.
- **Task, in one sentence:** "Approve the return of the 24-inch monitor and put it back in stock." Nobody explains the page.
- **Measured:** the time from opening the staff page until it says that the return is restocked, and whether the person asked for help.

**What this means:** someone new to the page can finish a first return without training, and a wrong first step is explained by the page.

**Limits:** two people are few, and both are team members who already know how returns work in TechOne. Real new staff could need longer.

### NFR-3 No oversell under concurrent orders

**Met: 0 failed runs out of 100.** `LastUnitTest` sends two orders for the last unit together, from two threads, 100 times in one test run against PostgreSQL 17. In every run one order was placed, the other got the insufficient-stock answer, and the stock ended at 0.

- Result: [`main` run](https://github.com/GKB-Ninja/TechOne/actions/runs/52541853934) at 7c08466, 2026-12-29: 100 test runs, 0 failures, 0 skipped.
- It is measured again on every pull request and on `main`.

### NFR-4 Credentials and staff-only actions

**Met.** The check covers the code on `main` at 7c08466 and the seed data.

| Measure | Threshold | Result |
|---|---|---|
| How passwords are stored | PBKDF2-HMAC-SHA256, at least 600,000 iterations, its own salt of at least 16 bytes | 600,000 iterations and a 16-byte salt, different for each of the 3 seed accounts. `AccessProtectionTest.seedPasswordsAreStoredAsStrongHashes` reads them from the database after the app has started |
| Staff-only endpoints tested for 401 and 403 | 100 % | 8 of 8, see below |
| Real passwords or hashes in the repository | 0 | 0, see below |

**Staff-only endpoints.** Each one has a test of its handler, and since TEST-01 `AccessProtectionTest.onlyStaffGetThrough` checks all of them in the running app. The handler tests wrap the handler in `StaffOnly` themselves, so they can't notice if `App` forgets it. A card that adds a staff-only endpoint adds it to both.

| Endpoint | Handler test |
|---|---|
| `POST /stock/<id>/add`, `POST /stock/<id>/subtract` | `StockHandlerTest.onlyStaffChangeStock` |
| `POST /orders/<id>/ship` | `OrderStepHandlerTest.onlyStaffMoveAnOrder` |
| `POST /orders/<id>/deliver` | `OrderStepHandlerTest.onlyStaffRecordADelivery` |
| `POST /returns/<id>/approve`, `POST /returns/<id>/reject` | `ReturnDecisionHandlerTest.onlyStaffDecide` |
| `POST /returns/<id>/record` | `RecordItemHandlerTest.onlyStaffRecordTheItem` |
| `GET /returns/waiting` | `ReturnListsTest.onlyStaffSeeTheWaitingList` |

**Passwords in the repository.** Searched on 2026-12-29 in the files at 7c08466 and in the history of all branches, and again on 2026-12-31 at 0f7a59f, with the same result (REPORT-02):

```
git grep -nE 'pbkdf2-sha256\$[0-9]+\$[A-Za-z0-9+/=]{8,}'
git log --all --oneline -G'pbkdf2-sha256\$[0-9]+\$[A-Za-z0-9+/=]{16,}'
git log --all --oneline -- .env
git log --all -p | grep -iE '(password|passwd|secret)["'"'"' ]*[:=]'
```

The first three find nothing: no stored hash and no `.env` was ever committed. The last one finds no real password, only these values:

- `change-me`: the placeholder in `.env.example` and the README, which NFR-4 doesn't count
- `techone-ci`: guards the CI job's own database, which is thrown away after each run ([docs/ci.md](ci.md#test-database))
- `<password>` in the README, and names of settings and variables without a value

`RunningApp` adds one more value in TEST-01, `acceptance-test`. It is the password of the accounts that the acceptance tests make in the test database.

## Known limits

- **NFR-1 was measured once, with 20 customers**, as the SRS asks. We haven't tested how the app behaves with more.
- **NFR-3 and AT-6 use one app instance.** The rule is in the database (architecture note [D1](design/architecture-note.md#decisions)), so more instances shouldn't change it, but we haven't tested that.
- **The acceptance tests move the clock**, they don't wait 14 days. The rest of the app is the one that runs in production.
- **Coverage** of the unit and integration tests, and what is excluded: [docs/ci.md](ci.md#coverage).

## Run them yourself

With a test database, `mvn verify` runs the acceptance and integration tests with all others ([README](../README.md#build-and-run-the-tests)). Without one they are skipped.

## Version history

| Version | Date | Change |
|---|---|---|
| 1 | 2026-12-29 | First version: the acceptance scenarios, the integration tests, and the results of NFR-2 to NFR-4. NFR-1 is measured after the merge (TEST-01) |
| 2 | 2026-12-30 | NFR-1 is measured and met. The acceptance scenarios name their run on `main` |
| 3 | 2026-12-30 | RETURN-06, change CH-1: AT-7, AT-1's last return day on the line, and the integration tests that read the category |
| 4 | 2026-12-30 | UI-01, change CH-2: AT-5 also checks that the refusal names the mouse and its stock; `JdbcOrderRepositoryTest` has 7 tests |
| 5 | 2026-12-30 | UI-01, change CH-3: NFR-2 waits for the staff pages (UI-02), which are back in this version |
| 6 | 2026-12-30 | UI-02, change CH-3: `PagesTest`, NFR-2 measured on the staff page and met, and why the acceptance tests stay at API level |
| 7 | 2027-01-01 | REPORT-02: the acceptance scenarios name their run on `v1.0.0`; the search for passwords was repeated |
