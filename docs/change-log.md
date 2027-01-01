# Requirements change log

Card: REQUIREMENTS-04 (#34). Started 2026-12-29.

Every change to the requirements after the first baseline, `requirements-baseline-1`, is a row here (assignment section 3). Before the baseline, the requirements changed with the cards; those changes are in the [SRS](srs.md#version-history) and in the card comments.

## How a change is made

1. Anyone may request a change: the client, the instructor or a team member. The request gets the next ID, `CH-n`, and a row with the status **Requested**.
2. The team writes the impact: which requirements, cards, tests and documents change, and what is at risk.
3. The client decides a change to the store's rules, and the team decides a change to how we build TechOne. The decision and who made it go in the row: **Accepted**, **Rejected** or **Deferred**.
4. An accepted change is made in one pull request, which names the change ID: the SRS, where the requirement's own version goes up by one; the [traceability matrix](traceability.md); the card's criteria, with a comment that links the change; and the code and tests. If the rule is already in the code, the pull request names the tests it replaces and links a full regression run (working agreement, "Changing a card's criteria").
5. When that pull request is merged, the status becomes **Implemented**.

## Columns

| Column | What it says |
|---|---|
| Request ID | `CH-n`, never reused |
| Date | when it was requested |
| Requester | who asked, and in which role |
| Reason | why the change is needed |
| Affected requirements | the IDs in the SRS |
| Impact | the cards, tests, models and documents it changes, and the risk |
| Decision | Accepted, Rejected or Deferred, who decided and when |
| Status | Requested, Accepted, Rejected, Deferred or Implemented, with the pull request |

## Changes

| Request ID | Date | Requester | Reason | Affected requirements | Impact | Decision | Status |
|---|---|---|---|---|---|---|---|
| CH-1 | 2026-12-29 | Gökhan Koray Bülbül, in role as the store's owner (simulated client), on [RETURN-06 (#36)](https://github.com/GKB-Ninja/TechOne/issues/36#issuecomment-8188974641); record in the [client log](client-log.md#change-request-during-return-06-a-longer-return-window-for-laptops) | A laptop is the most expensive item the store sells and can't be tried before an online purchase; two weeks is short to find out whether it suits the customer's work, and the owner would rather give more time than lose the sale. This is the topic's change challenge (assignment section 13), from a simulated owner. It changes what the owner said in S2-7 ("14 days is 14 days for everyone"); the rest of S2-7 stays: one rule for every customer, with no override. | UR-5, UR-7, SR-13, SR-14, FS-1, DT-1, K-4 | **Rule:** a return can be requested until the end of day 30 for a line whose product is a Laptop, and day 14 for every other category; counted as now (day 0 is the delivery day, store time). It applies to every request after the change, whenever the order was delivered, also to a line whose earlier late request was refused (that request saved nothing). One request per line, whole lines, staff decisions, restocking and BR-1 don't change. **Code:** the window depends on the line's category (`ReturnEligibility`, with a `ReturnPolicy` for the category as architecture note D4 planned); the line is read with its category; `GET /orders` gives `lastReturnDay` on each line instead of each order, an API change. **Tests:** `OrderHandlerTest.deliveredOrderGivesItsLastReturnDay` is replaced by a per-line test; new boundary tests for a laptop (day 30 accepted, day 31 refused) and for an order with a laptop and an accessory; the 14-day tests stay, for the other categories, and so does acceptance test AT-4 (SC-3, an accessory); acceptance test AT-1 stays too, because it checks only the value of `lastReturnDay`, not where it is (TEST-01 wrote it so for this change); a new acceptance test checks an order with a laptop and a cable; the full suite is run after the change. **Docs:** the SRS (the requirements above, the introduction and the glossary's "Return window" and "Last return day"), the traceability matrix, the test report, `client.md` goal 2, `scope.md` capability 4 and its paragraph on the v1 assumptions, architecture note D4 and Q1 and diagram pages 2, 4 and 5, the README, `scenarios.md` SC-3 (its initial state names the order's last return day, which now belongs to the line), and A-01 in the client log (the original answers stay, with a note that CH-1 changes them for laptops). Scenario SC-3 (a monitor) stays valid. **Risk:** clients that read `lastReturnDay` on the order must read it on the line. | **Accepted** by the store owner (Gökhan Koray Bülbül, in role), 2026-12-30, [on PR #66](https://github.com/GKB-Ninja/TechOne/pull/66#issuecomment-8204980746), including that `lastReturnDay` moves from the order to its lines | **Implemented** in RETURN-06 ([PR #66](https://github.com/GKB-Ninja/TechOne/pull/66)), merged on 2026-12-30; [what changed](#ch-1-in-detail) |
| CH-2 | 2026-12-30 | The store owner, in session 2 on 2026-12-19 (S2-1, S2-3; Gökhan Koray Bülbül in role), asked again on card [UI-01 (#42)](https://github.com/GKB-Ninja/TechOne/issues/42#issuecomment-8207515398); record in the [client log](client-log.md#questions-during-ui-01-cr-12-and-the-browser-pages) | Customers don't know product numbers, so a refusal that gives only the first short product's id tells them nothing. With each short product's name and how many are left, they can order fewer or choose something else instead of calling, and an order with two short products isn't refused twice. The owner let it wait on 2026-12-27 (R2-3) because the rules came first; they are built now. It changes an answer ORDER-01 already gives. | SR-7, UR-2, K-3, CR-12 | **Rule:** when an order is refused for lack of stock, the answer lists every short product with its id, name and available stock; the order is still refused whole, no order is created and no stock changes. A product on two lines is listed once, with the stock it had before the order took any of it (from the review of PR #68). **Code:** `OrderService` checks every line before it refuses, `InsufficientStockException` carries the list, and the 409 answer of `POST /orders` gives the list instead of one `productId`, an API change. **Tests:** the tests that read the one short product (`OrderServiceTest.shortProductRejectsTheWholeOrder`, `OrderHandlerTest.notEnoughStockGets409`, acceptance test AT-5, and the tests that read the exception's single product id) are replaced or changed and named in the pull request; a new test refuses an order with two short products and names both; the full suite is run after the change. **Docs:** the SRS (SR-7 version 2, K-3, CR-12), the traceability matrix, the README, `scenarios.md` SC-2, the test report (AT-5) and diagram page 3. **Risk:** clients that read `productId` from the 409 answer must read the list. | **Accepted** by the store owner (Beytullah Arslan, in role), 2026-12-30, [on UI-01](https://github.com/GKB-Ninja/TechOne/issues/42#issuecomment-8208407782) | **Implemented** in UI-01's first pull request ([PR #68](https://github.com/GKB-Ninja/TechOne/pull/68)), merged on 2026-12-30; [what changed](#ch-2-in-detail) |
| CH-3 | 2026-12-30 | The team (Week 6 notes, after the check), asked on card [UI-01 (#42)](https://github.com/GKB-Ninja/TechOne/issues/42#issuecomment-8207515398); record in the [client log](client-log.md#questions-during-ui-01-cr-12-and-the-browser-pages) | The pages were deferred on 2026-12-27 by the scope's fallback, because time was short. Now there is time, and the owner says customers and staff can't use the store without them. They can be plain, the rules stay in the services, and a page that isn't ready in time is left for later without holding up the delivery. | UR-8, SR-7 (the page part), NFR-2 | **Scope:** UI-01 (customer pages) and UI-02 (staff pages) come back from the deferred features, in that order, before RELEASE-01 ([Week 6 notes](weekly-notes.md#week-6-2026-12-29), R-07). **First:** for customers, the products with price and stock and ordering, with the reason when an order is refused; then their orders with each line's last return day, and their returns. For staff, the returns waiting for a decision, then recording the item, marking orders shipped and delivered, and changing stock. **Code:** the app serves the pages from one folder; the pages only call the JSON API. **Tests:** a Red–Green–Refactor cycle for serving the pages (a path outside the folder gets 404); the acceptance tests stay at API level. **Docs:** the SRS (UR-8, NFR-2), `scope.md`, the traceability matrix, the dependency map, the README, the architecture note and the overview diagram; NFR-2 becomes measurable once the staff pages exist. **Risk:** time (R-07): a page not merged in time is deferred again. | **Accepted** by the store owner (Beytullah Arslan, in role), 2026-12-30, [on UI-01](https://github.com/GKB-Ninja/TechOne/issues/42#issuecomment-8208407782) | **Implemented**: the customer page in UI-01's pages pull request ([PR #69](https://github.com/GKB-Ninja/TechOne/pull/69)), and the staff page in UI-02 ([PR #70](https://github.com/GKB-Ninja/TechOne/pull/70)), both merged on 2026-12-30 |

## CH-1 in detail

What assignment section 7 asks for a requirement change through tests: the original criterion, the approved change, the revised tests, the implementation change and the regression results, with the tests that were intentionally replaced.

**Original criteria** (RETURN-01, [#11](https://github.com/GKB-Ninja/TechOne/issues/11), from the baseline): "for an order delivered on 1 March, a request on 15 March (day 14) is accepted"; "a request at 23:59 on 15 March is accepted, one at 00:00 on 16 March is rejected"; "a request on 16 March (day 15) is rejected, and no return is created"; "the API gives each delivered order's last return day (15 March for a delivery on 1 March)". The requirements as they were are version 1 in the [SRS](srs.md#ch-1-version-1-and-version-2).

**Approved change** (the decision above): a laptop can be returned until the end of day 30, every other category until day 14, and each line has its own last return day.

**Revised criteria** (RETURN-06, [#36](https://github.com/GKB-Ninja/TechOne/issues/36)):
- The first three criteria above stay for displays and accessories.
- A laptop delivered on 1 March: a request at 23:59 on 31 March is accepted; one at 00:00 on 1 April is refused with "The return window ended on 2027-03-31"; a request on 16 March (day 15) is accepted.
- The API gives each line of a delivered order its own last return day: 15 March for a display or an accessory, 31 March for a laptop. The order no longer has one.
- A customer refused for being late before the change can ask again until day 30: a refused request saves nothing (FS-1), so the line has no request yet (DT-1 R6).

**Tests**

| Test | What happened to it | Why |
|---|---|---|
| `OrderHandlerTest.deliveredOrderGivesItsLastReturnDay` | **Replaced** by `eachLineGivesItsLastReturnDay` | It expected one `lastReturnDay` on the order, which no longer exists. The new test orders a laptop and an accessory together: 31 March and 15 March on the lines, none on the order, none on a line that isn't delivered |
| `JdbcReturnRepositoryTest.lineIsReadWithItsOrder` | **Changed**: it also expects the category, `Accessories` | The line read for a request now carries its product's category |
| `LaptopWindowTest` (4 tests) | New | Day 30 at 23:59 accepted, day 31 at 00:00 refused with 31 March, day 15 accepted; a display still ends on day 14 |
| `JdbcReturnRepositoryTest.lineIsReadWithItsProductsCategory`, `JdbcOrderRepositoryTest.linesAreReadWithTheirCategory` | New | The SQL reads the category of each line from PostgreSQL |
| AT-7, `MainWorkflowTest.laptopCanBeReturnedUntilDay30` | New | The whole app: an order with a laptop and a cable, both lines' days, and on day 20 the laptop is accepted and the cable refused |
| `ReturnWindowTest` (3), AT-1, AT-4 | Unchanged, still pass | An accessory keeps 14 days; AT-1 checks only the value of `lastReturnDay` |

**Implementation**: `ReturnPolicy` (new: 30 days for Laptops, 14 for the rest, in code so that a change to it goes through this log); `ReturnEligibility` asks it for the line's last day; `JdbcReturnRepository` and `JdbcOrderRepository` read each line's category; `OrderHandler` gives `lastReturnDay` on each line. The TDD cycles are in the [TDD log](tdd-log.md).

| Step | Commit | CI |
|---|---|---|
| Cycle 1 Red: the laptop window | [40c2140](https://github.com/GKB-Ninja/TechOne/commit/40c2140cc7dbc023fb17c5e526b53da29dcba293) | [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52647832000): 631 tests, 5 failures, 0 errors |
| Cycle 1 Green | [fafc433](https://github.com/GKB-Ninja/TechOne/commit/fafc43307c10fa3446ff831c234463628cbf6f6b) | [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52648458939): 631 passed |
| Cycle 2 Red: a last return day on each line | [29459fe](https://github.com/GKB-Ninja/TechOne/commit/29459fea40e688f250417714e64a5f29603eccca) | [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52649609556): 633 tests, 3 failures, 0 errors |
| Cycle 2 Green | [18c73a6](https://github.com/GKB-Ninja/TechOne/commit/18c73a6f4670e3a09794fbebeac3388d50c82b9c) | [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52650110150): 633 passed |
| Cycle 2 Refactor | [1423f19](https://github.com/GKB-Ninja/TechOne/commit/1423f19f237dc13c3ed960273b31b5247aeb75d8) | [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52650738645): 633 passed |

**Regression result**: the [full run](https://github.com/GKB-Ninja/TechOne/actions/runs/52650738645) at 1423f19, the last code commit: 633 tests with the PostgreSQL 17 test database, 0 failures, 0 errors, 0 skipped; line coverage 96.9 % (901 of 930 lines). Every test that was there before CH-1 still passes, except the one replaced above.

## CH-2 in detail

**Original criterion** (ORDER-01, [#8](https://github.com/GKB-Ninja/TechOne/issues/8), and SR-7 version 1): "if one product is short, the whole order is rejected and the answer says which product is short"; in this version the answer named only the first short product, by its id.

**Approved change** (the decision above, [owner's answer](https://github.com/GKB-Ninja/TechOne/issues/42#issuecomment-8208407782)): a refused order names every short product, by name, with how many are left. A refused order still changes nothing.

**Revised criterion** (UI-01, [#42](https://github.com/GKB-Ninja/TechOne/issues/42), first box): "when an order is refused for lack of stock, the answer names every short product and how many of it are left; no order is created and no stock changes". The 409 answer of `POST /orders` is `{"error":"Not enough stock","shortProducts":[{"productId":1,"name":"...","availableStock":5}, ...]}`, by product id. A product that doesn't exist is listed by its id with no name and stock 0, so the answer still says which line was wrong (team decision; the behaviour, 409 and nothing changed, stays). A product on two lines is listed once, with the stock it had before the order took any of it: with stock 5, lines of 4 and 4 are refused and list 5 ([Beytullah's review](https://github.com/GKB-Ninja/TechOne/pull/68#pullrequestreview-6555133497), who found that the first version listed 1, and a product short on both lines twice).

**Tests**

| Test | What happened to it | Why |
|---|---|---|
| `OrderServiceTest.shortProductRejectsTheWholeOrder` | **Replaced** by `everyShortProductIsNamedWithItsStock` | It expected the first short product's id. The new test orders two short products and one that is in stock, and expects both short ones with their names and stock, and nothing changed |
| `OrderHandlerTest.notEnoughStockGets409` | **Replaced** by `notEnoughStockGets409NamingEveryShortProduct` | It read `productId` from the 409 body, which is gone. The new test expects the `shortProducts` list and no `productId` |
| AT-5, `MainWorkflowTest.shortProductRefusesTheWholeOrder` | **Changed**: the refusal names the mouse with its name from the catalogue and stock 0 | Same reason, through the whole app |
| `OrderServiceTest.ordering6Of5IsRejected`, `productWithNoStockIsRejected`, `LastUnitTest` | **Changed** in the Refactor: they read the short product's id from the list | The exception's single `productId()` was removed; what they check stays the same |
| `OrderServiceTest.unknownProductIsListedWithoutNameOrStock` | New | A product that doesn't exist is listed with no name and no stock |
| `JdbcOrderRepositoryTest.shortProductsAreReadWithTheirNameAndStock` | New | The name and stock come from PostgreSQL, and the stock taken for the line that was in stock is given back |
| `OrderServiceTest.productOnTwoLinesIsNamedOnceWithItsStockBeforeTheOrder`, `productShortOnTwoLinesIsNamedOnce`, `JdbcOrderRepositoryTest.productOnTwoLinesIsReadOnceWithItsStockBeforeTheOrder` | New, from the review of PR #68 | A product on two lines: 4 + 4 of 5 is listed once with 5, not 1; 6 + 7 of 5 is listed once, not twice |

**Implementation**: `OrderService` tries every line and collects the short products, each once, before it refuses, adding back what the order had already taken of a product to its stock, inside the transaction, so the stock taken for the other lines is given back; `OrderTransaction.shortProduct` reads a product's name and stock (`JdbcOrderRepository`: one SELECT); `InsufficientStockException` carries the list of `ShortProduct`s; `OrderHandler` gives it in the 409 answer. The TDD cycle is in the [TDD log](tdd-log.md).

| Step | Commit | CI |
|---|---|---|
| Red | [755a59f](https://github.com/GKB-Ninja/TechOne/commit/755a59f8331a5f1c8d9382a530e37725fc2d8a61) | [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52671475032): 635 tests, 5 failures, 0 errors |
| Green | [2364650](https://github.com/GKB-Ninja/TechOne/commit/2364650c5c6749fcadfc01883ad16e90da2ef452) | [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52671897689): 635 passed |
| Refactor | [74346b9](https://github.com/GKB-Ninja/TechOne/commit/74346b995b4f111c8ddec4cc2c84daeec70c2a75) | [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52672641141): 635 passed |
| Red 2, from the review | [b6c7f0d](https://github.com/GKB-Ninja/TechOne/commit/b6c7f0d33eef0704b01ee38c89069e68320124c2) | [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52675685880): 638 tests, 3 failures, 0 errors |
| Green 2 | [c3a3f79](https://github.com/GKB-Ninja/TechOne/commit/c3a3f79af992a4d70f720d1ecb93a87ffbb4a27a) | [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52676138053): 638 passed |

**Regression result**: the [full run](https://github.com/GKB-Ninja/TechOne/actions/runs/52676138053) at c3a3f79, the last code commit: 638 tests with the PostgreSQL 17 test database, 0 failures, 0 errors, 0 skipped; line coverage 96.7 % (920 of 951 lines). Every test that was there before CH-2 still passes, except the two replaced above.
