# TDD log

Every Feature card records at least one Red–Green–Refactor cycle here (working agreement, "TDD evidence"). The assignment asks for at least max(5, team size) cycles across the project, with every member in at least one. These are examples of the process, not a limit on testing.

How to record a cycle:

1. Write the test for the missing behaviour and commit it. Run it and copy the failure output. This is the **Red** commit. Leave it on the card's branch, and don't delete that branch after merging, so the commit stays available as evidence. Each merge leaves `main` green.
2. Write the code that makes the test pass, commit, run the tests and copy the result. This is the **Green** commit.
3. Clean up if it helps and commit, keeping the tests green. This is the **Refactor** commit. If no refactoring was useful, say why.
4. Add a section below.

The Red failure has to come from the missing behaviour, not from the environment. A compile error from a class that doesn't exist yet is acceptable only if the next run fails on the assertion.

<!-- Copy this block for each cycle, newest at the top.

## <CARD-ID> <short test description>

- Who: (if paired, both names and who wrote the test and who wrote the code)
- Requirement / card:
- Test: <test class and method>
- Red: <commit link>
  ```
  <failure output>
  ```
  Why this failure shows the behaviour was missing:
- Green: <commit link>
  ```
  <passing output>
  ```
- Refactor: <commit link, or "none needed because …">
-->

## UI-02 the staff page is served, with a part for each staff task in the owner's order

- Who: Gökhan Koray Bülbül. Test and code drafted by AI at Gökhan Koray's request (see the AI usage log); Gökhan Koray made each commit.
- Requirement / card: UI-02 (#43), "the app serves pages where staff can sign in, ..."; UR-8, change CH-3, which gives the order of the tasks.
- Test: `PagesTest` (3 test runs), against the running app with the real pages
- Red: [28d6d02](https://github.com/GKB-Ninja/TechOne/commit/28d6d02f594d2b7b524b07f3c14d1c329f780ed8), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52759057568)
  ```
  [ERROR]   PagesTest.pageIsServedWithItsFiles:48 /staff.html ==> expected: <200> but was: <404>
  [ERROR]   PagesTest.staffPageHasEveryTaskInTheOwnersOrder:61 expected: <[Returns waiting for a decision, Record a returned item, Ship and deliver orders, Change stock]> but was: <[]>
  [ERROR] Tests run: 652, Failures: 2, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 650 tests passed. There was no staff page, so `/staff.html` got 404 and had no parts. The same check passed for the customer page `/`, which already existed.
- Green: [51868cf](https://github.com/GKB-Ninja/TechOne/commit/51868cfe1f63a2a0204d12bcef906e592fccf23d), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52761033287)
  ```
  [INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.acceptance.PagesTest
  [INFO] Tests run: 652, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: [24ff9d3](https://github.com/GKB-Ninja/TechOne/commit/24ff9d3871354010bb7385821d2e4b49b9bbdd8b), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52763409989), 652 tests green. `staff.js` had copied the session, the API calls and the messages from `app.js`; both pages now load them from `common.js`. `PagesTest` also checks that the new file is served. The fix for D-12 came just before it, in its own commit [8c76500](https://github.com/GKB-Ninja/TechOne/commit/8c76500902dc2d6e57fce401233978409e0ae73c) ([defect log](defect-log.md)).
- What the page does with the API's answers has no automated test: the rules behind them are tested in the services and at API level. It was checked by hand in a browser (PR #70).

## UI-01 the app serves the pages from one folder, and nothing else

- Who: Kerem Özakça. Tests and code drafted by AI at Kerem's request (see the AI usage log); Kerem made each commit and push.
- Requirement / card: UI-01 (#42), "the app only serves files from the pages folder: a request for any other path, such as `/../pom.xml`, gets 404"; UR-8, change CH-3.
- Test: `PageHandlerTest` (11 tests, with its own folder of small pages in `src/test/resources/test-pages`)
- Red: [235eb19](https://github.com/GKB-Ninja/TechOne/commit/235eb1922a5b7577ff6849bd88de7a9c6c8aea72), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52679774169)
  ```
  [ERROR]   PageHandlerTest.otherMethodsGet405:78 expected: <405> but was: <404>
  [ERROR]   PageHandlerTest.scriptAndStyleAreServed:63 expected: <200> but was: <404>
  [ERROR]   PageHandlerTest.startPageIsServed:52 expected: <200> but was: <404>
  [ERROR] Tests run: 649, Failures: 3, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 646 tests passed. The `PageHandler` skeleton answered 404 to everything, so no page was served and POST got 404 instead of 405. The 8 tests for paths outside the folder (`/../pom.xml`, encoded dots and slashes, `/com/techone/App.class`) and for a missing page passed already, as they should: they guard that nothing else is ever served.
- Green: [1e4d2d1](https://github.com/GKB-Ninja/TechOne/commit/1e4d2d1c8e68a91ca36b5848be32555f4c79782a), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52680195496)
  ```
  [INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.PageHandlerTest
  [INFO] Tests run: 649, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed. The handler is small and does one thing. The pages themselves came in the next commit, [b5a6c1d](https://github.com/GKB-Ninja/TechOne/commit/b5a6c1dfde8a3856f96564e547431a495af264ef) ([CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52681022092), 649 passed); they only call the JSON API, so their rules are tested where they live, in the services. They were checked in a browser against the running app (PR #69).

## UI-01 a product on two lines is named once, with the stock it had before the order (CR-12, review of PR #68)

- Who: Kerem Özakça. Tests and code drafted by AI at Kerem's request (see the AI usage log); Kerem made each commit and push. The case was found by Beytullah Arslan in his [review](https://github.com/GKB-Ninja/TechOne/pull/68#pullrequestreview-6555133497), against PostgreSQL 17.
- Requirement / card: UI-01 (#42), first box; change CH-2; SR-7 version 2 ("each short product with its available stock").
- Test: `OrderServiceTest.productOnTwoLinesIsNamedOnceWithItsStockBeforeTheOrder`, `productShortOnTwoLinesIsNamedOnce`; `JdbcOrderRepositoryTest.productOnTwoLinesIsReadOnceWithItsStockBeforeTheOrder`
- Red: [b6c7f0d](https://github.com/GKB-Ninja/TechOne/commit/b6c7f0d33eef0704b01ee38c89069e68320124c2), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52675685880)
  ```
  [ERROR]   JdbcOrderRepositoryTest.productOnTwoLinesIsReadOnceWithItsStockBeforeTheOrder:119 expected: <[ShortProduct[productId=..., name=Test product ..., availableStock=5]]> but was: <[ShortProduct[productId=..., name=Test product ..., availableStock=1]]>
  [ERROR]   OrderServiceTest.productOnTwoLinesIsNamedOnceWithItsStockBeforeTheOrder:171 expected: <[ShortProduct[productId=1, name=Product 1, availableStock=5]]> but was: <[ShortProduct[productId=1, name=Product 1, availableStock=1]]>
  [ERROR]   OrderServiceTest.productShortOnTwoLinesIsNamedOnce:183 expected: <[ShortProduct[productId=1, name=Product 1, availableStock=5]]> but was: <[ShortProduct[productId=1, name=Product 1, availableStock=5], ShortProduct[productId=1, name=Product 1, availableStock=5]]>
  [ERROR] Tests run: 638, Failures: 3, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the other 635 tests passed. With stock 5 and lines of 4 and 4, the first line had already taken 4 when the stock was read in the same transaction, so the answer said 1, although 5 are left after the rollback. With lines of 6 and 7, both lines were short and the product was listed twice.
- Green: [c3a3f79](https://github.com/GKB-Ninja/TechOne/commit/c3a3f79af992a4d70f720d1ecb93a87ffbb4a27a), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52676138053)
  ```
  [INFO] Tests run: 100, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.LastUnitTest
  [INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.JdbcOrderRepositoryTest
  [INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.OrderServiceTest
  [INFO] Tests run: 638, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed. The change is in one place, `OrderService`, and reads clearly as it is. This Green run is the change's full regression run.

## UI-01 a refused order names every short product with its name and how many are left (CR-12)

- Who: Kerem Özakça. Tests and code drafted by AI at Kerem's request (see the AI usage log); Kerem made each commit and push.
- Requirement / card: UI-01 (#42), first box; change CH-2; SR-7 version 2, SR-6. "The PR names the tests it replaces": `OrderServiceTest.shortProductRejectsTheWholeOrder` and `OrderHandlerTest.notEnoughStockGets409` are replaced, AT-5 is changed.
- Test: `OrderServiceTest.everyShortProductIsNamedWithItsStock`, `unknownProductIsListedWithoutNameOrStock`; `OrderHandlerTest.notEnoughStockGets409NamingEveryShortProduct`; `JdbcOrderRepositoryTest.shortProductsAreReadWithTheirNameAndStock`; AT-5 `MainWorkflowTest.shortProductRefusesTheWholeOrder`
- Red: [755a59f](https://github.com/GKB-Ninja/TechOne/commit/755a59f8331a5f1c8d9382a530e37725fc2d8a61), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52671475032)
  ```
  [ERROR]   MainWorkflowTest.shortProductRefusesTheWholeOrder:197 expected: <[{"productId":138,"name":"Test product e03639a2-24ea-45d6-9e3a-0dab4610c35f","availableStock":0}]> but was: <null>
  [ERROR]   JdbcOrderRepositoryTest.shortProductsAreReadWithTheirNameAndStock:105 expected: <[ShortProduct[productId=..., name=Test product ..., availableStock=1], ShortProduct[...availableStock=0]]> but was: <[ShortProduct[productId=..., name=null, availableStock=0]]>
  [ERROR]   OrderHandlerTest.notEnoughStockGets409NamingEveryShortProduct:146 expected: <[{"productId":1,"name":"Product 1","availableStock":5},{"productId":3,"name":"Product 3","availableStock":0}]> but was: <null>
  [ERROR]   OrderServiceTest.everyShortProductIsNamedWithItsStock:153 expected: <[ShortProduct[productId=1, name=Product 1, availableStock=5], ShortProduct[productId=3, name=Product 3, availableStock=0]]> but was: <[ShortProduct[productId=1, name=null, availableStock=0]]>
  [ERROR]   OrderServiceTest.unknownProductIsListedWithoutNameOrStock:167 expected: <[ShortProduct[productId=1, name=Product 1, availableStock=5], ShortProduct[productId=999, name=null, availableStock=0]]> but was: <[ShortProduct[productId=1, name=null, availableStock=0]]>
  [ERROR] Tests run: 635, Failures: 5, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 630 tests passed. `InsufficientStockException` had a list of short products, but `OrderService` still stopped at the first short line and the list held only that product's id, with no name and no stock; `JdbcOrderRepository.shortProduct` didn't read the database yet; and the 409 answer still gave one `productId`, so it had no `shortProducts`.
- Green: [2364650](https://github.com/GKB-Ninja/TechOne/commit/2364650c5c6749fcadfc01883ad16e90da2ef452), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52671897689)
  ```
  [INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.OrderHandlerTest
  [INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.JdbcOrderRepositoryTest
  [INFO] Tests run: 100, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.LastUnitTest
  [INFO] Tests run: 14, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.OrderServiceTest
  [INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.acceptance.MainWorkflowTest
  [INFO] Tests run: 635, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: [74346b9](https://github.com/GKB-Ninja/TechOne/commit/74346b995b4f111c8ddec4cc2c84daeec70c2a75), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52672641141). After Green the exception still had the single-product constructor and `productId()` that ORDER-01 used; nothing needed them any more except three tests, which now read the id from the list. `OrderHandler`'s description says what the 409 answer gives now. The tests stayed green (635). The full regression run of the change is the Green of the next cycle, above.

## RETURN-06 each line of a delivered order gives its own last return day

- Who: Kerem Özakça. Tests and code drafted by AI at Kerem's request (see the AI usage log); Kerem made each commit and push.
- Requirement / card: RETURN-06 (#36), change CH-1; SR-14 version 2, UR-7. "Tests for old behaviour that no longer applies are replaced, and the PR names them": `OrderHandlerTest.deliveredOrderGivesItsLastReturnDay` is replaced by `eachLineGivesItsLastReturnDay`.
- Test: `OrderHandlerTest.eachLineGivesItsLastReturnDay`, `JdbcOrderRepositoryTest.linesAreReadWithTheirCategory`, acceptance test AT-7 `MainWorkflowTest.laptopCanBeReturnedUntilDay30`
- Red: [29459fe](https://github.com/GKB-Ninja/TechOne/commit/29459fea40e688f250417714e64a5f29603eccca), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52649609556)
  ```
  [ERROR]   MainWorkflowTest.laptopCanBeReturnedUntilDay30:173 expected: <2027-03-31> but was: <null>
  [ERROR]   JdbcOrderRepositoryTest.linesAreReadWithTheirCategory:75 expected: <[Laptops, Accessories]> but was: <[null, null]>
  [ERROR]   OrderHandlerTest.eachLineGivesItsLastReturnDay:246 expected: <2027-03-31> but was: <null>
  [ERROR] Tests run: 633, Failures: 3, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 630 tests passed. An order line had a `category` field, but `JdbcOrderRepository` still filled it with null, and `GET /orders` gave `lastReturnDay` on the order only, so no line had one. AT-1 still passed: it checks only the value of `lastReturnDay`, wherever it is.
- Green: [18c73a6](https://github.com/GKB-Ninja/TechOne/commit/18c73a6f4670e3a09794fbebeac3388d50c82b9c), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52650110150)
  ```
  [INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.OrderHandlerTest
  [INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.JdbcOrderRepositoryTest
  [INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.acceptance.MainWorkflowTest
  [INFO] Tests run: 633, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: [1423f19](https://github.com/GKB-Ninja/TechOne/commit/1423f19f237dc13c3ed960273b31b5247aeb75d8), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52650738645). After Green nothing used the category-less `ReturnEligibility.lastReturnDay(Instant)` or its 14-day constant, so both are gone and the number of days is only in `ReturnPolicy`. The tests stayed green (633); this run is the change's full regression run.

## RETURN-06 a laptop can be returned until the end of day 30, other categories until day 14

- Who: Kerem Özakça. Tests and code drafted by AI at Kerem's request (see the AI usage log); Kerem made each commit and push.
- Requirement / card: RETURN-06 (#36), change CH-1; SR-13 version 2, DT-1 R3 and R6, FS-1. "The changed category follows the new rule at its boundaries, and other categories keep the old rule."
- Test: `LaptopWindowTest` (4 tests), `JdbcReturnRepositoryTest.lineIsReadWithItsProductsCategory`; `JdbcReturnRepositoryTest.lineIsReadWithItsOrder` changed to expect the category
- Red: [40c2140](https://github.com/GKB-Ninja/TechOne/commit/40c2140cc7dbc023fb17c5e526b53da29dcba293), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52647832000)
  ```
  [ERROR]   JdbcReturnRepositoryTest.lineIsReadWithItsOrder:78 expected: <Optional[ReturnableLine[... category=Accessories]]> but was: <Optional[ReturnableLine[... category=null]]>
  [ERROR]   JdbcReturnRepositoryTest.lineIsReadWithItsProductsCategory:90 expected: <Laptops> but was: <null>
  [ERROR]   LaptopWindowTest.laptopIsAcceptedOnDay15:78 Unexpected exception thrown: com.techone.returns.ReturnRefusedException: The return window ended on 2027-03-15
  [ERROR]   LaptopWindowTest.laptopIsAcceptedUntilTheEndOfDay30:55 Unexpected exception thrown: com.techone.returns.ReturnRefusedException: The return window ended on 2027-03-15
  [ERROR]   LaptopWindowTest.laptopIsRefusedFromMidnightOfDay31:69 expected: <The return window ended on 2027-03-31> but was: <The return window ended on 2027-03-15>
  [ERROR] Tests run: 631, Failures: 5, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 626 tests passed. The line read for a request had a `category` field, but `JdbcReturnRepository` filled it with null and the window was 14 days for every line, so a laptop was refused after 15 March. `otherCategoriesKeep14Days` passed already, as it should: it guards the old rule for displays.
- Green: [fafc433](https://github.com/GKB-Ninja/TechOne/commit/fafc43307c10fa3446ff831c234463628cbf6f6b), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52648458939)
  ```
  [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.returns.LaptopWindowTest
  [INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.returns.JdbcReturnRepositoryTest
  [INFO] Tests run: 631, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none in this cycle. The rule was added in one place, `ReturnPolicy`; the old category-less method was still used by `OrderHandler` until cycle 2, so it was removed in cycle 2's Refactor.

## RETURN-04 staff record a returned item at /returns/<id>/record, and everyone else is refused

- Who: Gökhan Koray Bülbül. Test and code drafted by AI (see the AI usage log); Gökhan Koray made each commit and push.
- Requirement / card: RETURN-04 (#14), all outcomes through the API and "customers and anonymous users can't restock or close returns (403 and 401)"; SR-16, form FS-2, NFR-4. The 400 for an unknown outcome is in FS-2, not on the card.
- Test: `RecordItemHandlerTest` (18 tests)
- Red: [82f6248](https://github.com/GKB-Ninja/TechOne/commit/82f624859ad22601f415311369ade4ae8e83b731), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52529440810)
  ```
  [ERROR]   RecordItemHandlerTest.databaseDownGets503:201 expected: <503> but was: <404>
  [ERROR]   RecordItemHandlerTest.getGets405:189 expected: <405> but was: <404>
  [ERROR]   RecordItemHandlerTest.goodItemIsRestocked:113 expected: <200> but was: <404>
  [ERROR]   RecordItemHandlerTest.onlyStaffRecordTheItem:170 expected: <200> but was: <404>
  [ERROR]   RecordItemHandlerTest.otherOutcomesCloseTheReturn:131 expected: <200> but was: <404>
  (the same failure for both outcomes)
  [ERROR]   RecordItemHandlerTest.recordingAgainGets409:142 expected: <200> but was: <404>
  (the same failure for each of the 3 outcomes)
  [ERROR]   RecordItemHandlerTest.unknownOutcomeGets400:156 expected: <400> but was: <404>
  (the same failure for each of its 8 bodies)
  [ERROR]   RecordItemHandlerTest.unknownReturnGets404:179 expected: <No return 999> but was: <Not found>
  [ERROR] Tests run: 608, Failures: 18, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 590 tests passed. `ReturnDecisionHandler` only knew `/approve` and `/reject`, so `/record` got its 404 for an unknown path. In `onlyStaffRecordTheItem` the 403 and 401 already passed, because `StaffOnly` wraps everything under `/returns/`; it failed where staff record the item.
- Green: [41268a8](https://github.com/GKB-Ninja/TechOne/commit/41268a876c2fe54952deaef3788e745cc3da3872), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52531409398)
  ```
  [INFO] Tests run: 18, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.120 s -- in com.techone.returns.RecordItemHandlerTest
  [INFO] Tests run: 608, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: [0a14036](https://github.com/GKB-Ninja/TechOne/commit/0a1403612cf05a798e50c5e5ba7324ccfca16807), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52531989391). Reading the reason and reading the outcome were two copies of the same code. Both now use one method, `readBody`. The tests stayed green (608).
  After it, also checked once with the built app and a temporary PostgreSQL 17: every answer above, and 20 requests at once to record one return as good. One got 200 and 19 got 409, and the stock went from 3 to 4.

## RETURN-04 a good item is added to the stock in PostgreSQL, once

- Who: Gökhan Koray Bülbül. Test and code drafted by AI (see the AI usage log); Gökhan Koray made each commit and push.
- Requirement / card: RETURN-04 (#14), "the stock becomes 4 and the return becomes Restocked" and "a return can never add stock twice", in the real database (SR-16, SR-10). The review of PR #61 asked for an automated test of staff acting on one return at the same moment.
- Test: `ReturnStepsDatabaseTest` (155 test runs), an integration test on the CI database: `goodItemIsAddedToTheStock`, `onlyTheReturnedProductChanges`, `stockIsAddedOnceWhenRecordedAtOnce` (8 staff at once, 100 times) and `restockAndOrderAtOnceBothCount` (25 times).
- Red: [2f97f54](https://github.com/GKB-Ninja/TechOne/commit/2f97f5407e6cfef87a0cfd8705f1532870e0c5c9), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52526800226)
  ```
  [ERROR]   ReturnStepsDatabaseTest.goodItemIsAddedToTheStock:117 expected: <4> but was: <3>
  [ERROR]   ReturnStepsDatabaseTest.onlyTheReturnedProductChanges:129 expected: <5> but was: <3>
  [ERROR]   ReturnStepsDatabaseTest.restockAndOrderAtOnceBothCount:188 expected: <1> but was: <0>
  (the same failure in all 25 runs)
  [ERROR]   ReturnStepsDatabaseTest.stockIsAddedOnceWhenRecordedAtOnce:173 expected: <4> but was: <3>
  (the same failure in all 100 runs)
  [ERROR] Tests run: 590, Failures: 127, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 463 tests passed. `JdbcReturnRepository.addToStock` was an empty skeleton, so the return became Restocked but the saved stock didn't change.
  28 of the new test runs passed already, because they check what was there before: the other outcomes leave the stock, a failure rolls everything back, and 4 staff approving and 4 rejecting one return at once save only one decision (`onlyOneDecisionIsSaved`, RETURN-03, 25 times).
- Green: [33087eb](https://github.com/GKB-Ninja/TechOne/commit/33087eb4fd69378f7dbd33b55a14f89edec6030d), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52528170019)
  ```
  [INFO] Tests run: 155, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 12.98 s -- in com.techone.returns.ReturnStepsDatabaseTest
  [INFO] Tests run: 590, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
  To see that the test catches stock added twice, it also ran once on a copy of the code without the condition on the old status: all 8 staff succeeded instead of 1, and 125 of the 155 test runs failed.
- Refactor: [e7575d0](https://github.com/GKB-Ninja/TechOne/commit/e7575d01f5f5b406c34933db30fe3e8a55f5b3d8), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52528628658). `StockChangeDatabaseTest` (INVENTORY-01) and the new test had the same code for starting changes at the same moment. Both now use one helper, `AtOnce`. The tests stayed green (590).

## RETURN-04 a good item goes back in stock once, and any other outcome closes the return

- Who: Gökhan Koray Bülbül. Test and code drafted by AI (see the AI usage log); Gökhan Koray made each commit and push.
- Requirement / card: RETURN-04 (#14), the rule for each outcome: good condition, damaged or incomplete, never received, and "recording the same return again leaves the stock at 4" (SR-16, form FS-2)
- Test: `RecordItemTest` (13 tests)
- Red: [46dd3bb](https://github.com/GKB-Ninja/TechOne/commit/46dd3bbee0793634a856e7547586df73323a91de), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52521408889)
  ```
  [ERROR]   RecordItemTest.goodItemGoesBackInStock:54 expected: <4> but was: <3>
  [ERROR]   RecordItemTest.onlyAnApprovedReturnCanBeRecorded:108 Expected com.techone.returns.InvalidReturnStepException to be thrown, but nothing was thrown.
  (the same failure for each of the 4 other statuses)
  [ERROR]   RecordItemTest.otherOutcomesCloseTheReturn:81 expected: <CLOSED> but was: <APPROVED>
  (the same failure for both outcomes)
  [ERROR]   RecordItemTest.stockIsAddedOnlyOnce:94 Expected com.techone.returns.InvalidReturnStepException to be thrown, but nothing was thrown.
  (the same failure for each of the 3 outcomes)
  [ERROR]   RecordItemTest.stockStaysWhenTheHistoryFails:122 Expected java.lang.IllegalStateException to be thrown, but nothing was thrown.
  [ERROR]   RecordItemTest.unknownReturnIsNotFound:131 Expected com.techone.returns.ReturnNotFoundException to be thrown, but nothing was thrown.
  [ERROR]   RecordItemTest.wholeLineGoesBackInStock:67 expected: <5> but was: <3>
  [ERROR] Tests run: 435, Failures: 13, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 422 tests passed. `ReturnService.recordItem` was an empty skeleton, so no item was recorded and nothing was refused.
- Green: [c402fd0](https://github.com/GKB-Ninja/TechOne/commit/c402fd0fe3b75e1e197f2fb87fcbcd3d4dd9e7bd), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52525067052)
  ```
  [INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.061 s -- in com.techone.returns.RecordItemTest
  [INFO] Tests run: 435, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because approve, reject and record already share one method, `ReturnService.moveTo`, and the status and reason of each outcome are only in `ItemOutcome`.

## RETURN-03 staff decide a return at /returns/<id>/approve and /reject, and everyone else is refused

- Who: Beytullah Arslan. Test and code drafted by AI (see the AI usage log); Beytullah made each commit and push.
- Requirement / card: RETURN-03 (#13), staff approve or reject, the customer can see the reason, "customers and anonymous users can't approve or reject a return (403 and 401)", and a return that is not Requested can't be decided; SR-15, NFR-4.
- Test: `ReturnDecisionHandlerTest` (13 tests). The review of PR #61 added `unknownAddressIsStaffOnly`: the staff check now covers every address under `/returns/`. For the same reason `ReturnListsTest.otherPathsAndMethodsAreRefused` now uses `/returnsabc` instead of `/returns/abc`.
- Red: [1a979a0](https://github.com/GKB-Ninja/TechOne/commit/1a979a066acdf6620b740765abcea7a59d8dc316), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52496914229)
  ```
  [ERROR]   ReturnDecisionHandlerTest.customerSeesTheReason:113 expected: <200> but was: <501>
  [ERROR]   ReturnDecisionHandlerTest.databaseDownGets503:184 expected: <503> but was: <501>
  [ERROR]   ReturnDecisionHandlerTest.decidedReturnGets409:146 expected: <200> but was: <501>
  [ERROR]   ReturnDecisionHandlerTest.getGets405:172 expected: <405> but was: <501>
  [ERROR]   ReturnDecisionHandlerTest.onlyStaffDecide:140 expected: <200> but was: <501>
  [ERROR]   ReturnDecisionHandlerTest.rejectionWithoutAReasonGets400:126 expected: <400> but was: <501>
  (the same failure for each of its 6 bodies)
  [ERROR]   ReturnDecisionHandlerTest.staffApprove:100 expected: <200> but was: <501>
  [ERROR]   ReturnDecisionHandlerTest.unknownReturnGets404:158 expected: <404> but was: <501>
  [ERROR] Tests run: 274, Failures: 13, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 261 tests passed. The `ReturnDecisionHandler` skeleton answered 501 to every request. In `onlyStaffDecide` the 403 and 401 already passed, because `StaffOnly` from USER-01 wraps the skeleton; it failed where staff decide.
- Green: [9c4a332](https://github.com/GKB-Ninja/TechOne/commit/9c4a332919148856497b22c97e81ef18e32fe9c1), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52505469394)
  ```
  [INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.149 s -- in com.techone.returns.ReturnDecisionHandlerTest
  [INFO] Tests run: 421, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
  CI tests the branch merged with `main`, and INVENTORY-01 was merged in between. That is why the total grew.
  Also checked once with the built app and a temporary PostgreSQL 17: every answer above, and 20 decisions on one return sent at once: one got 200 and 19 got 409.
- Refactor: none needed because the handler has the same shape as `OrderStepHandler` and `StockHandler`.

## RETURN-03 only a Requested return can be decided, and a rejection needs a reason

- Who: Beytullah Arslan. Test and code drafted by AI (see the AI usage log); Beytullah made each commit and push.
- Requirement / card: RETURN-03 (#13), "staff can approve a Requested return", "staff can reject a Requested return with a reason", "a rejection without a reason is refused" and "deciding a return that is not Requested is rejected, and nothing changes" (SR-15). A reason only on Rejected and Closed comes from the review of PR #58.
- Test: `ReturnDecisionTest` (16 tests)
- Red: [fc02ed4](https://github.com/GKB-Ninja/TechOne/commit/fc02ed471094c839d484df090dc235fe966b1700), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52495618694)
  ```
  [ERROR]   ReturnDecisionTest.onlyRequestedCanBeApproved:89 Expected com.techone.returns.InvalidReturnStepException to be thrown, but nothing was thrown.
  [ERROR]   ReturnDecisionTest.onlyRequestedCanBeRejected:100 Expected com.techone.returns.InvalidReturnStepException to be thrown, but nothing was thrown.
  (each of these two for the 4 other statuses)
  [ERROR]   ReturnDecisionTest.otherStepsHaveNoReason:118 Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.
  [ERROR]   ReturnDecisionTest.rejectionNeedsAReason:78 Expected com.techone.returns.MissingReasonException to be thrown, but nothing was thrown.
  (the same failure for each of its 4 reasons)
  [ERROR]   ReturnDecisionTest.staffApprove:53 expected: <APPROVED> but was: <REQUESTED>
  [ERROR]   ReturnDecisionTest.staffReject:65 expected: <REJECTED> but was: <REQUESTED>
  [ERROR]   ReturnDecisionTest.unknownReturnIsNotFound:108 Expected com.techone.returns.ReturnNotFoundException to be thrown, but nothing was thrown.
  [ERROR] Tests run: 261, Failures: 16, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 245 tests passed. The `approve` and `reject` skeletons decided nothing, and `moveTo` accepted a reason on an approval.
- Green: [d23c0cf](https://github.com/GKB-Ninja/TechOne/commit/d23c0cf8604e6fbf128ae8fd333ad296c6c8c54e), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52495906144)
  ```
  [INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.085 s -- in com.techone.returns.ReturnDecisionTest
  [INFO] Tests run: 261, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because both methods use the existing `moveTo` and add only the rule about the reason.

## INVENTORY-01 staff change a product's stock with POST /stock, and everyone else is refused

- Who: Gökhan Koray Bülbül. Test and code drafted by AI (see the AI usage log); Gökhan Koray made each commit and push.
- Requirement / card: INVENTORY-01 (#7), staff add or subtract stock and "the catalogue shows the new stock at once", and "customers and anonymous users can't change stock"; SR-9 with its status codes, NFR-4.
- Test: `StockHandlerTest` (9 tests)
- Red: [4bb1ef9](https://github.com/GKB-Ninja/TechOne/commit/4bb1ef969cd38644b35ea40c167431fe6f3265d7), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52412186169)
  ```
  [ERROR]   StockHandlerTest.addingTooMuchGets400:138 expected: <400> but was: <501>
  [ERROR]   StockHandlerTest.databaseDownGets503:192 expected: <503> but was: <501>
  [ERROR]   StockHandlerTest.getGets405:171 expected: <405> but was: <501>
  [ERROR]   StockHandlerTest.invalidAmountGets400:128 adding {"amount":0} ==> expected: <400> but was: <501>
  [ERROR]   StockHandlerTest.staffAddStock:92 expected: <200> but was: <501>
  [ERROR]   StockHandlerTest.staffSubtractStock:105 expected: <200> but was: <501>
  [ERROR]   StockHandlerTest.subtractingBelow0Gets409:115 expected: <409> but was: <501>
  [ERROR]   StockHandlerTest.unknownProductGets404:149 /stock/999/add ==> expected: <404> but was: <501>
  [ERROR] Tests run: 145, Failures: 8, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 137 tests passed. The `StockHandler` skeleton answered 501 to every request. `onlyStaffChangeStock` already passed, because `StaffOnly` from USER-01 wraps the skeleton.
- Green: [32f45b2](https://github.com/GKB-Ninja/TechOne/commit/32f45b262f015ba33aea9c455f4208079d3f33d0), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52413698896)
  ```
  [INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.684 s -- in com.techone.catalog.StockHandlerTest
  [INFO] Tests run: 145, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
  The database step after it ([8a83116](https://github.com/GKB-Ninja/TechOne/commit/8a83116ad621c1a09a37e3231ad3b1bc46d0b238), not a TDD cycle) saves the changes in PostgreSQL and serves `/stock` in the app. It was checked once with the built app and a temporary PostgreSQL 17: every answer above, the largest stock that fits, and 503 after the database was stopped.
  `StockChangeDatabaseTest` (not a TDD cycle either, because the behaviour was already there) checks the UPDATE against CI's database in every run, also while customers order the same product (SR-10). To see that it catches a lost change, it also ran once on a copy of the code that reads the stock and writes back a new total: 78 of its 129 tests failed.
- Refactor: none needed because the handler has the same shape as `OrderStepHandler`. Four handlers now read a JSON body in a similar way, but one shared helper would change the handlers of three other cards.

## INVENTORY-01 an impossible amount, stock or product is refused, and the stock stays the same

- Who: Gökhan Koray Bülbül. Test and code drafted by AI (see the AI usage log); Gökhan Koray made each commit and push.
- Requirement / card: INVENTORY-01 (#7), "an amount of 0, a negative amount, a fraction or an unknown product is rejected" and "a subtraction that would take the stock below 0 is rejected" (SR-9). The fraction is in the cycle above, because the handler refuses it. SR-9 didn't say what happens to an addition that is too large to store, so this card added it.
- Test: `InventoryServiceTest`: `subtractingMoreThanTheStockIsRejected`, `amount0IsRejected`, `negativeAmountIsRejected`, `addingTooMuchIsRejected`, `unknownProductIsRejected`
- Red: [95a24b1](https://github.com/GKB-Ninja/TechOne/commit/95a24b1888d4f5e1bb3254d1db04d78a8c26832e), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52411002240)
  ```
  [ERROR]   InventoryServiceTest.addingTooMuchIsRejected:86 Unexpected exception type thrown, expected: <com.techone.catalog.InvalidAmountException> but was: <java.util.NoSuchElementException>
  [ERROR]   InventoryServiceTest.amount0IsRejected:68 Expected com.techone.catalog.InvalidAmountException to be thrown, but nothing was thrown.
  [ERROR]   InventoryServiceTest.negativeAmountIsRejected:77 Expected com.techone.catalog.InvalidAmountException to be thrown, but nothing was thrown.
  [ERROR]   InventoryServiceTest.subtractingMoreThanTheStockIsRejected:60 Unexpected exception type thrown, expected: <com.techone.catalog.NotEnoughStockException> but was: <java.util.NoSuchElementException>
  [ERROR]   InventoryServiceTest.unknownProductIsRejected:94 Unexpected exception type thrown, expected: <com.techone.catalog.ProductNotFoundException> but was: <java.util.NoSuchElementException>
  [ERROR] Tests run: 136, Failures: 5, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 131 tests passed. An amount of 0 or less was accepted. The other three changes were refused without a reason: the service failed with `NoSuchElementException`.
- Green: [0b805b7](https://github.com/GKB-Ninja/TechOne/commit/0b805b775074b851a9a6baaa8bf270bde773450e), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52411792951)
  ```
  [INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.035 s -- in com.techone.catalog.InventoryServiceTest
  [INFO] Tests run: 136, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because both methods already share their rules, in `requireAtLeast1` and `change`.

## INVENTORY-01 staff add units to a product's stock and subtract them

- Who: Gökhan Koray Bülbül. Test and code drafted by AI (see the AI usage log); Gökhan Koray made each commit and push.
- Requirement / card: INVENTORY-01 (#7), "staff can add a whole number of units of 1 or more to a product's stock, or subtract one, and the catalogue shows the new stock at once", and "with stock 3, subtracting 3 leaves 0" (SR-9).
- Test: `InventoryServiceTest`: `addingRaisesTheStock`, `subtractingLowersTheStock`, `subtractingTheWholeStockLeaves0`
- Red: [736c4ce](https://github.com/GKB-Ninja/TechOne/commit/736c4ce8f06f185b2dedc8e4e930cf863222de40), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52409095991)
  ```
  [ERROR]   InventoryServiceTest.addingRaisesTheStock:34 expected: <13> but was: <3>
  [ERROR]   InventoryServiceTest.subtractingLowersTheStock:43 expected: <2> but was: <3>
  [ERROR]   InventoryServiceTest.subtractingTheWholeStockLeaves0:52 expected: <0> but was: <3>
  [ERROR] Tests run: 90, Failures: 3, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 87 tests passed. The `InventoryService` skeleton changed nothing, so the catalogue still showed the old stock.
- Green: [6106828](https://github.com/GKB-Ninja/TechOne/commit/6106828929526dc42270cc7b5b0eb0856baea61d), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52410425064)
  ```
  [INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in com.techone.catalog.InventoryServiceTest
  [INFO] Tests run: 131, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
  CI tests the branch merged with `main`, and RETURN-05 was merged in between. That is why the total grew by more than this cycle's tests.
- Refactor: none needed because both methods are one line and use the same `StockRepository.change`.

## ORDER-02 two orders for the last unit at once: one is placed, the other gets not enough stock

- Who: Kerem Özakça. Test and code drafted by AI (Claude), checked by Kerem; Kerem made each commit and push. How to record the Red was agreed in the team (Gökhan Koray, Beytullah), see below.
- Requirement / card: ORDER-02 (#9), SR-8 and NFR-3: two customers order the last unit at the same time, exactly one order is created, the other gets the insufficient-stock answer and the stock ends at 0, over 100 runs in one test run against a real PostgreSQL in CI.
- Test: `LastUnitTest.twoOrdersForTheLastUnit`, repeated 100 times (`@RepeatedTest`). Each run makes a new product with one unit, and both orders wait at a barrier so they are sent together. It uses `OrderService` with `JdbcOrderRepository` on the CI database (`TestDatabase`, added in [445d74b](https://github.com/GKB-Ninja/TechOne/commit/445d74b8c153b1e2b20be569f96182d4a06d5205)).
- Why the Red removes code: the rule the test guards (architecture note D1, `... WHERE id = ? AND available_stock >= ?`) was already written in ORDER-01, so the test passed at once against the existing code. To show that it catches an oversell, the Red commit removed that condition, and the Green commit put it back unchanged. The team chose this on 2026-12-29. Gökhan Koray pointed out that the table's `CHECK (available_stock >= 0)` (`V2__catalog.sql`) still stops the stock at 0 without the condition, so a test that only counted orders and stock would have passed; the test therefore also requires that the other customer gets the insufficient-stock answer.
- Red: [771d107](https://github.com/GKB-Ninja/TechOne/commit/771d107369473e581c21b6a7c2016a2408ac01e2), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52411750405)
  ```
  [ERROR]   LastUnitTest.twoOrdersForTheLastUnit:72 expected: <[not enough stock, placed]> but was: <[IllegalStateException: Could not reserve product 106: ERROR: new row for relation "product" violates check constraint "product_available_stock_check"
    Detail: Failing row contains (106, ORDER-02 last unit, run 100, ..., 1, 10.00, -1)., placed]>
  (the same failure in each of the 100 runs)
  [ERROR] Tests run: 229, Failures: 100, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 129 tests passed. Without the condition, the second order tried to take the stock to -1. The CHECK constraint refused that and the order was rolled back, so there was still one order and stock 0, but the second customer got a database error (503 at the API) instead of the insufficient-stock answer. This happened in all 100 runs.
- Green: [ad47790](https://github.com/GKB-Ninja/TechOne/commit/ad47790a2ce803321c5b18141190f8b0369c86cd), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52412203632)
  ```
  [INFO] Tests run: 100, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 3.745 s -- in com.techone.order.LastUnitTest
  [INFO] Tests run: 229, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
  Before the push, the Green version also passed three times in a row against a local PostgreSQL (229 tests each time). After the Green commit, `src/main` is the same as on `main`.
- Refactor: none needed because the Green commit only restores the code from ORDER-01; there is no new code to clean up.

## RETURN-05 customers see their own returns, and staff see the ones waiting for a decision

- Who: Beytullah Arslan. Test and code drafted by AI (see the AI usage log); Beytullah made each commit and push.
- Requirement / card: RETURN-05 (#15), what a customer sees on a return and that they don't see who decided (SR-18), and "only staff see the list of returns waiting for a decision" (SR-17, NFR-4).
- Test: `ReturnListsTest` (9 tests). In `ReturnHandlerTest`, `badRequestsAreRefused` now uses DELETE for the 405, because `GET /returns` has an answer, and `databaseDownGets503` also asks for both lists.
- Red: [82b8a9d](https://github.com/GKB-Ninja/TechOne/commit/82b8a9d6a142df6a0850148f6fd1a27c9320d941), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52407488098)
  ```
  [ERROR]   ReturnHandlerTest.badRequestsAreRefused:158 expected: <Optional[GET, POST]> but was: <Optional[POST]>
  [ERROR]   ReturnHandlerTest.databaseDownGets503:198 expected: <503> but was: <405>
  [ERROR]   ReturnListsTest.approvedReturnSaysWhatToDoNext:128->onlyReturn:93->list:87 expected: <200> but was: <405>
  [ERROR]   ReturnListsTest.closedReturnSaysWhy:157->onlyReturn:93->list:87 expected: <200> but was: <405>
  [ERROR]   ReturnListsTest.customerDoesNotSeeWhoDecided:170->onlyReturn:93->list:87 expected: <200> but was: <405>
  [ERROR]   ReturnListsTest.customerSeesOnlyTheirOwnReturns:105->list:87 expected: <200> but was: <405>
  [ERROR]   ReturnListsTest.onlyCustomersHaveTheirOwnList:181 expected: <401> but was: <405>
  [ERROR]   ReturnListsTest.otherPathsAndMethodsAreRefused:216 expected: <404> but was: <201>
  [ERROR]   ReturnListsTest.rejectedReturnGivesTheReason:143->onlyReturn:93->list:87 expected: <200> but was: <405>
  [ERROR]   ReturnListsTest.staffSeeTheReturnsWaitingForADecision:192->list:87 expected: <200> but was: <501>
  [ERROR] Tests run: 128, Failures: 10, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 118 tests passed. `GET /returns` was still refused with 405, the `WaitingReturnsHandler` skeleton answered 501, and `POST /returns/abc` was handled like `POST /returns`. `onlyStaffSeeTheWaitingList` already passed, because `StaffOnly` from USER-01 wraps the skeleton.
- Green: [d8db440](https://github.com/GKB-Ninja/TechOne/commit/d8db440b6c1fdb54e7d22065079dacc27b734d15), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52408068578)
  ```
  [INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.returns.ReturnListsTest
  [INFO] Tests run: 128, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
  Also checked once with the built app and a temporary PostgreSQL 17: both lists, every refusal above, and 503 from both lists after the database was stopped.
- Refactor: none needed because both handlers have the same shape as `OrderHandler`, and the two lists share one query.

## RETURN-05 every status change is saved with its time and the user who made it

- Who: Beytullah Arslan. Test and code drafted by AI (see the AI usage log); Beytullah made each commit and push.
- Requirement / card: RETURN-05 (#15), "every status change is saved with the time and the user who made it", SR-17. The status and its history change in one transaction, so one can't be saved without the other.
- Test: `ReturnHistoryTest` (6 tests)
- Red: [e55af90](https://github.com/GKB-Ninja/TechOne/commit/e55af90f2326277a741eba21966a9801efc1fbd8), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52406592076)
  ```
  [ERROR]   ReturnHistoryTest.eachStepIsSavedWithItsTimeAndUser:59 expected: <[ReturnStatusChange[from=Optional[REQUESTED], to=APPROVED, changedAt=2027-03-05T09:00:00Z, changedBy=2, reason=Optional.empty], ReturnStatusChange[from=Optional[APPROVED], to=RESTOCKED, changedAt=2027-03-06T10:30:00Z, changedBy=3, reason=Optional.empty]]> but was: <[]>
  [ERROR]   ReturnHistoryTest.noRequestWhenTheHistoryFails:107 Expected java.lang.IllegalStateException to be thrown, but nothing was thrown.
  [ERROR]   ReturnHistoryTest.reasonIsSavedWithTheChange:74 expected: <[ReturnStatusChange[from=Optional[REQUESTED], to=REJECTED, changedAt=2027-03-05T09:00:00Z, changedBy=2, reason=Optional[Requested by mistake]]]> but was: <[]>
  [ERROR]   ReturnHistoryTest.requestIsTheFirstChange:45 expected: <[ReturnStatusChange[from=Optional.empty, to=REQUESTED, changedAt=2027-03-05T09:00:00Z, changedBy=7, reason=Optional.empty]]> but was: <[]>
  [ERROR]   ReturnHistoryTest.statusStaysWhenTheHistoryFails:96 Expected java.lang.IllegalStateException to be thrown, but nothing was thrown.
  [ERROR] Tests run: 119, Failures: 5, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 114 tests passed. The service changed the status but never saved the change, so the history was empty and a failing history stopped nothing. `rejectedStepAddsNothing` already passed: it keeps a refused step out of the history later.
- Green: [bfce637](https://github.com/GKB-Ninja/TechOne/commit/bfce6373eded04c8f9da6c8653907ffb5b397168), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52407074794)
  ```
  [INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.returns.ReturnHistoryTest
  [INFO] Tests run: 119, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
  Also checked once with a temporary PostgreSQL 17: a request saved before `V8__return_status_history.sql` got its first change, ten approvals of one return at once saved exactly one, and when the change couldn't be saved the status stayed the same.
- Refactor: none needed because the Green change is one call in each of the two methods, inside the transaction the Red commit already had.

## RETURN-05 a return's status only changes along the state diagram

- Who: Beytullah Arslan. Test and code drafted by AI (see the AI usage log); Beytullah made each commit and push.
- Requirement / card: RETURN-05 (#15), "only the transitions in the state diagram are allowed" and "any other change is rejected, and the status stays the same", SR-17.
- Test: `ReturnStepsTest`: `stepInTheDiagramChangesTheStatus` (the 4 arrows), `anyOtherStepIsRejected` (the other 21 pairs of statuses) and `unknownReturnIsNotFound`
- Red: [44b0588](https://github.com/GKB-Ninja/TechOne/commit/44b05883d7532649890e306d49a4dbafbb110bc3), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52405728196)
  ```
  [ERROR]   ReturnStepsTest.anyOtherStepIsRejected:77 Expected com.techone.returns.InvalidReturnStepException to be thrown, but nothing was thrown.
  (the same line for each of the 21 pairs)
  [ERROR]   ReturnStepsTest.stepInTheDiagramChangesTheStatus:68 expected: <APPROVED> but was: <REQUESTED>
  [ERROR]   ReturnStepsTest.stepInTheDiagramChangesTheStatus:68 expected: <REJECTED> but was: <REQUESTED>
  [ERROR]   ReturnStepsTest.stepInTheDiagramChangesTheStatus:68 expected: <RESTOCKED> but was: <APPROVED>
  [ERROR]   ReturnStepsTest.stepInTheDiagramChangesTheStatus:68 expected: <CLOSED> but was: <APPROVED>
  [ERROR]   ReturnStepsTest.unknownReturnIsNotFound:85 Expected com.techone.returns.ReturnNotFoundException to be thrown, but nothing was thrown.
  [ERROR] Tests run: 113, Failures: 26, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 87 tests passed. The `ReturnService.moveTo` skeleton did nothing, so no step was made and none was refused.
- Green: [d40e9e6](https://github.com/GKB-Ninja/TechOne/commit/d40e9e6f6e980193b802d22c5725c5a47845f21e), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52406099485)
  ```
  [INFO] Tests run: 26, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.returns.ReturnStepsTest
  [INFO] Tests run: 113, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because the steps are in one place, `ReturnStatus.previous()`, like `OrderStatus`.

## RETURN-01 POST /returns requests a return and answers as form FS-1 says

- Who: Kerem Özakça. Test and code drafted by AI (Claude), checked by Kerem; Kerem made each commit and push.
- Requirement / card: RETURN-01 (#11), SR-13 and form FS-1 in `docs/srs.md`: 201 with the request, 401 without signing in, 403 for staff, 404 for a line that doesn't exist or isn't the customer's, 409 with the reason for the other refusals, 400 for a body that isn't the expected JSON, 405 for another method, and 503 when the database can't be reached.
- Test: `ReturnHandlerTest` (8 tests). The database-down test follows the working agreement line that every handler checks the same failure.
- Red: [450e2ee](https://github.com/GKB-Ninja/TechOne/commit/450e2eebf89301c1d5c67a9a0b1450f9f8a8193a), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52400167921)
  ```
  [ERROR]   ReturnHandlerTest.badRequestsAreRefused:151 expected: <400> but was: <501>
  [ERROR]   ReturnHandlerTest.customerGets201WithTheRequest:85 expected: <201> but was: <501>
  [ERROR]   ReturnHandlerTest.databaseDownGets503:183 expected: <503> but was: <501>
  [ERROR]   ReturnHandlerTest.onlyCustomersRequestReturns:97 expected: <401> but was: <501>
  [ERROR]   ReturnHandlerTest.otherCustomersLineGets404:107 expected: <404> but was: <501>
  [ERROR]   ReturnHandlerTest.secondRequestGets409:141 expected: <409> but was: <501>
  [ERROR]   ReturnHandlerTest.undeliveredOrderGets409:117 expected: <409> but was: <501>
  [ERROR]   ReturnHandlerTest.windowEndedGets409WithTheLastDay:128 expected: <409> but was: <501>
  [ERROR] Tests run: 87, Failures: 8, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 79 tests passed. The `ReturnHandler` skeleton answered every request with 501, so each test failed on its status code.
- Green: [def8c04](https://github.com/GKB-Ninja/TechOne/commit/def8c04b92f650433a46e556611ef632e1044ad5), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52400597773)
  ```
  [INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.returns.ReturnHandlerTest
  [INFO] Tests run: 87, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
  The database step after it ([70574c8](https://github.com/GKB-Ninja/TechOne/commit/70574c88bb04478c1857c69465c4fb600ddb7d7a), not a TDD cycle) was checked once with the built app and a temporary PostgreSQL 17: every answer above, the last return day in store time, and 10 requests for the same line sent at once, of which exactly one was saved and nine got 409 (the UNIQUE constraint, architecture note D5).
- Refactor: none needed because the handler has the same shape as `OrderHandler` (method, access, body, then the service's answer), with nothing repeated inside it.

## RETURN-01 a delivered order in the list gives its last return day

- Who: Kerem Özakça. Test and code drafted by AI (Claude), checked by Kerem; Kerem made each commit and push.
- Requirement / card: RETURN-01 (#11), "the API gives each delivered order's last return day (15 March for a delivery on 1 March)", SR-14.
- Test: `OrderHandlerTest.deliveredOrderGivesItsLastReturnDay`
- Red: [333feb6](https://github.com/GKB-Ninja/TechOne/commit/333feb6a466d4f0a374cccf53c26b6df64cf7473), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52399182722)
  ```
  [ERROR]   OrderHandlerTest.deliveredOrderGivesItsLastReturnDay:232 expected: <2027-03-15> but was: <null>
  [ERROR] Tests run: 79, Failures: 1, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 78 tests passed. The Red commit gave `OrderHandler` the rule (`ReturnEligibility::lastReturnDay`) but didn't use it yet, so the list had no `lastReturnDay`.
- Green: [003bdc1](https://github.com/GKB-Ninja/TechOne/commit/003bdc177d875bdf6d9099d33916a52bf61b5418), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52399555446)
  ```
  [INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.OrderHandlerTest
  [INFO] Tests run: 79, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because the Green change adds one field to the order list, computed by the rule that already exists.

## RETURN-01 an order line can have only one return request, whatever happened to it

- Who: Kerem Özakça. Test and code drafted by AI (Claude), checked by Kerem; Kerem made each commit and push.
- Requirement / card: RETURN-01 (#11), the three criteria on earlier requests (Requested or Approved; Rejected, A-02; Restocked or Closed, A-12), decision table DT-1 rules R4 and R5.
- Test: `OneRequestPerLineTest.earlierRequestInAnyStatusIsRefused` (one run for each of the five statuses), `OneRequestPerLineTest.windowIsCheckedBeforeTheEarlierRequest`
- Red: [8b75734](https://github.com/GKB-Ninja/TechOne/commit/8b75734ea50bd162de7652c60aca85927837c46f), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52396700521)
  ```
  [ERROR]   OneRequestPerLineTest.earlierRequestInAnyStatusIsRefused:42 Expected com.techone.returns.ReturnRefusedException to be thrown, but nothing was thrown.
  (the same line for each of the five statuses)
  [ERROR] Tests run: 78, Failures: 5, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 73 tests passed. The service didn't look for an earlier request, so a second one was saved for each status. `windowIsCheckedBeforeTheEarlierRequest` already passed: it keeps DT-1's order (the window before the earlier request) from changing later.
- Green: [7130f0b](https://github.com/GKB-Ninja/TechOne/commit/7130f0b592d58e8c1d8bf8a681f2734bbae9efd0), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52397299151)
  ```
  [INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.returns.OneRequestPerLineTest
  [INFO] Tests run: 78, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: [1c4048b](https://github.com/GKB-Ninja/TechOne/commit/1c4048bd38fa934cc1124370ed048adf1b272b09), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52398504401), 78 tests green. The four rules had grown inside `ReturnService.requestReturn`; they now live in `ReturnEligibility`, in DT-1's order, so the card's "kept in one place (decision table DT-1)" is one class. `ReturnService` only reads the time, asks the rule and saves.

## RETURN-01 only a line of the customer's own delivered order can be returned

- Who: Kerem Özakça. Test and code drafted by AI (Claude), checked by Kerem; Kerem made each commit and push.
- Requirement / card: RETURN-01 (#11), "a request for an order that isn't delivered yet, or that belongs to another customer, is rejected", DT-1 rules R1 and R2. Another customer's line is answered like a missing one, so the answer doesn't tell whether it exists (FS-1).
- Test: `ReturnEligibilityTest.unknownLineIsNotFound`, `otherCustomersLineIsNotFound`, `undeliveredOrderIsRefused`, `otherCustomersUndeliveredOrderIsNotFound`
- Red: [c04e1da](https://github.com/GKB-Ninja/TechOne/commit/c04e1dad9e28af675fe1befbd3663ad408a42717), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52395692070)
  ```
  [ERROR]   ReturnEligibilityTest.otherCustomersLineIsNotFound:51->refusal:34 Expected com.techone.returns.ReturnRefusedException to be thrown, but nothing was thrown.
  [ERROR]   ReturnEligibilityTest.otherCustomersUndeliveredOrderIsNotFound:67->refusal:34 Unexpected exception type thrown, expected: <com.techone.returns.ReturnRefusedException> but was: <java.util.NoSuchElementException>
  [ERROR]   ReturnEligibilityTest.undeliveredOrderIsRefused:59->refusal:34 Unexpected exception type thrown, expected: <com.techone.returns.ReturnRefusedException> but was: <java.util.NoSuchElementException>
  [ERROR]   ReturnEligibilityTest.unknownLineIsNotFound:43->refusal:34 Unexpected exception type thrown, expected: <com.techone.returns.ReturnRefusedException> but was: <java.util.NoSuchElementException>
  [ERROR] Tests run: 72, Failures: 4, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 68 tests passed. The service only checked the window, so another customer's line was saved, and a missing line or a missing delivery time failed with a general `NoSuchElementException` instead of a refusal with its reason.
- Green: [4e20adb](https://github.com/GKB-Ninja/TechOne/commit/4e20adbb9907c55c7517d17b69341a0226b38801), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52396040459)
  ```
  [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.returns.ReturnEligibilityTest
  [INFO] Tests run: 72, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed here; the rules were moved together into `ReturnEligibility` after cycle 3, once all four were in.

## RETURN-01 a return can be requested until midnight at the end of day 14, store time

- Who: Kerem Özakça. Test and code drafted by AI (Claude), checked by Kerem; Kerem made each commit and push.
- Requirement / card: RETURN-01 (#11), "for an order delivered on 1 March, a request on 15 March (day 14) is accepted and saved as Requested" and "day 14 ends at midnight store time (Turkey, UTC+3)", assumptions A-01 and A-09, DT-1 rules R3 and R6. The delivery time is saved in UTC (ORDER-03), so the days must be counted in store time.
- Test: `ReturnWindowTest.requestAtTheEndOfDay14IsAccepted`, `requestFromMidnightOfDay15IsRefused`, `daysAreCountedInStoreTime`. The clock is fixed (architecture note D3).
- Red: [2d17cfe](https://github.com/GKB-Ninja/TechOne/commit/2d17cfe0001de584a638f9732867de7e0e7cb6a2), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52393263470)
  ```
  [ERROR]   ReturnWindowTest.daysAreCountedInStoreTime:74 expected: <[ReturnRequest[id=0, orderLineId=11, customerId=7, status=REQUESTED, requestedAt=2027-03-15T20:59:00Z]]> but was: <[]>
  [ERROR]   ReturnWindowTest.requestAtTheEndOfDay14IsAccepted:52 expected: <[ReturnRequest[id=0, orderLineId=11, customerId=7, status=REQUESTED, requestedAt=2027-03-15T20:59:00Z]]> but was: <[]>
  [ERROR]   ReturnWindowTest.requestFromMidnightOfDay15IsRefused:60 Expected com.techone.returns.ReturnRefusedException to be thrown, but nothing was thrown.
  [ERROR] Tests run: 68, Failures: 3, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 65 tests passed. The `ReturnService` skeleton returned a request without saving it and refused nothing, so each test failed on its assertion. Before the Red push, a version of the Green code that counted days in UTC was also run: `daysAreCountedInStoreTime` failed with "The return window ended on 2027-03-14", so the test does guard the time zone.
- Green: [79c52b2](https://github.com/GKB-Ninja/TechOne/commit/79c52b2ca8b07c82c3cf537323bf9f05c7343c1a), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52393613386)
  ```
  [INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.returns.ReturnWindowTest
  [INFO] Tests run: 68, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because the Green change is one check and one helper for the last day.

## ORDER-03 an order that can't be paid leaves nothing behind

- Who: Beytullah Arslan. Found by Kerem in the review of PR #55. Test and code drafted by AI (see the AI usage log); Beytullah made each commit and push.
- Requirement / card: ORDER-03 (#10), the Paid step, and ORDER-01's rule that a refused order changes nothing. The order was saved in one transaction and marked Paid in a second one. If the second one failed, the customer got 503, but the order and the taken stock stayed.
- Test: `OrderServiceTest.failedPaidStepLeavesNothingBehind`
- Red: [3a4e8e7](https://github.com/GKB-Ninja/TechOne/commit/3a4e8e75337b2f5917de18e69f46ef62f9651c24), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52347434787)
  ```
  [ERROR]   OrderServiceTest.failedPaidStepLeavesNothingBehind:84 expected: <5> but was: <2>
  [ERROR] Tests run: 65, Failures: 1, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 64 tests passed. The order for 3 failed at the Paid step, but the stock stayed at 2 instead of going back to 5.
- Green: [6f035f3](https://github.com/GKB-Ninja/TechOne/commit/6f035f3715e6fd7b457cc698ca1c324a826b40f5), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52348028825)
  ```
  [INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.OrderServiceTest
  [INFO] Tests run: 65, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
  Also checked once with the built app and a temporary PostgreSQL 17, where a trigger made the Paid step fail: the answer was 503, and there was no order and no stock change.
- Refactor: none needed because the change made `placeOrder` shorter: one transaction instead of two.

## ORDER-03 staff ship and deliver an order, and customers see only their own orders

- Who: Beytullah Arslan. Test and code drafted by AI (see the AI usage log); Beytullah made each commit and push.
- Requirement / card: ORDER-03 (#10), "a customer sees their own orders and statuses, and never another customer's", and who triggers Shipped and Delivered (architecture note D10).
- Test: `OrderStepHandlerTest` (6 tests), and in `OrderHandlerTest` `customerSeesOnlyTheirOwnOrders`, `onlyCustomersHaveAnOrderList`, `putGets405` and `databaseDownGets503`. `putGets405` replaces ORDER-01's `getGets405`, because `GET /orders` now has an answer.
- Red: [38027ab](https://github.com/GKB-Ninja/TechOne/commit/38027aba0adda13dd883a69b55d442b97115eef0), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52170949798)
  ```
  [ERROR]   OrderHandlerTest.customerSeesOnlyTheirOwnOrders:202 expected: <200> but was: <405>
  [ERROR]   OrderHandlerTest.databaseDownGets503:239 expected: <503> but was: <405>
  [ERROR]   OrderHandlerTest.onlyCustomersHaveAnOrderList:222 expected: <401> but was: <405>
  [ERROR]   OrderHandlerTest.putGets405:186 expected: <GET, POST> but was: <POST>
  [ERROR]   OrderStepHandlerTest.databaseDownGets503:130 expected: <503> but was: <501>
  [ERROR]   OrderStepHandlerTest.getGets405:119 expected: <405> but was: <501>
  [ERROR]   OrderStepHandlerTest.paidOrderIsShippedThenDelivered:73 expected: <200> but was: <501>
  [ERROR]   OrderStepHandlerTest.skippingAStepGets409:87 expected: <409> but was: <501>
  [ERROR]   OrderStepHandlerTest.unknownOrderGets404:96 expected: <404> but was: <501>
  [ERROR] Tests run: 64, Failures: 9, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 55 tests passed. `GET /orders` still answered 405, and the `OrderStepHandler` skeleton answered 501 to everything. `onlyStaffMoveAnOrder` passed already, because `StaffOnly` (USER-01) refuses the request before the handler runs.
- Green: [e19a4de](https://github.com/GKB-Ninja/TechOne/commit/e19a4def7536aa434ce48a3a4f70625895376668), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52171437870)
  ```
  [INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.OrderHandlerTest
  [INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.OrderStepHandlerTest
  [INFO] Tests run: 64, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
  The SQL has no automated test yet (ORDER-02 brings a database to CI), so the built app was also run once against a temporary PostgreSQL 17: order, ship, deliver, both customers' lists, the refusals, and 503 with the database stopped.
- Refactor: none needed because `OrderHandler` was already split into `listOrders` and `placeOrder` in the Green commit.

## ORDER-03 placing an order pays it, and the delivery time is saved

- Who: Beytullah Arslan. Test and code drafted by AI (see the AI usage log); Beytullah made each commit and push.
- Requirement / card: ORDER-03 (#10), "the delivery date is saved when the order is delivered", and the Paid step. The simulated payment always succeeds (A-04), and the return window starts on the day of delivery (A-06).
- Test: `OrderServiceTest.placedOrderIsPaid`, `OrderServiceTest.rejectedOrderIsNotCharged`, `OrderStepsTest.deliveryTimeIsSavedOnDelivery`. `OrderHandlerTest.customerGets201WithTheOrder` now expects `PAID` instead of ORDER-01's `CREATED`, and `OrderServiceTest.ordering3Of5LeavesStock2` no longer checks the status.
- Red: [aad7131](https://github.com/GKB-Ninja/TechOne/commit/aad7131cf730bff083ae0d56dfce3a23805016af), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52170121656)
  ```
  [ERROR]   OrderHandlerTest.customerGets201WithTheOrder:96 expected: <PAID> but was: <CREATED>
  [ERROR]   OrderServiceTest.placedOrderIsPaid:62 expected: <[58.90]> but was: <[]>
  [ERROR]   OrderStepsTest.deliveryTimeIsSavedOnDelivery:68 expected: <Optional[2027-03-01T09:00:00Z]> but was: <Optional.empty>
  [ERROR] Tests run: 56, Failures: 3, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 53 tests passed. `OrderService` had the payment service and the clock but used neither. `rejectedOrderIsNotCharged` passed already, because nothing was charged at all; it guards the Green code.
- Green: [487d4a6](https://github.com/GKB-Ninja/TechOne/commit/487d4a60a3df3e19dcda64f082e63590552b8dc5), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52170638963)
  ```
  [INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.OrderServiceTest
  [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.OrderStepsTest
  [INFO] Tests run: 56, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because the Green change reuses `moveTo` for the Paid step, with no duplication to remove.

## ORDER-03 an order moves one step at a time

- Who: Beytullah Arslan. Test and code drafted by AI (see the AI usage log); Beytullah made each commit and push.
- Requirement / card: ORDER-03 (#10), "an order moves Created → Paid → Shipped → Delivered" and "skipping or reversing a step is rejected, and the status stays the same".
- Test: `OrderStepsTest.orderMovesThroughEveryStep`, `OrderStepsTest.skippingAStepIsRejected`, `OrderStepsTest.reversingAStepIsRejected`
- Red: [537ad92](https://github.com/GKB-Ninja/TechOne/commit/537ad9207bebac40e5e5104e8398f50bcf11c2bc), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52168971777)
  ```
  [ERROR]   OrderStepsTest.orderMovesThroughEveryStep:27 expected: <PAID> but was: <CREATED>
  [ERROR]   OrderStepsTest.reversingAStepIsRejected:47->assertRejected:56 Expected com.techone.order.InvalidOrderStepException to be thrown, but nothing was thrown.
  [ERROR]   OrderStepsTest.skippingAStepIsRejected:39->assertRejected:56 Expected com.techone.order.InvalidOrderStepException to be thrown, but nothing was thrown.
  [ERROR] Tests run: 53, Failures: 3, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 50 tests passed. `OrderService.moveTo` was an empty skeleton, so no order moved and no wrong step was refused.
- Green: [86b390f](https://github.com/GKB-Ninja/TechOne/commit/86b390ff347e65ab32cd8ffc4f78c23dad858a25), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52169484159)
  ```
  [INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.OrderStepsTest
  [INFO] Tests run: 53, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because the rule is one conditional update and `OrderStatus.previous()`, with no duplication to remove.

## SETUP-05 POST /sign-in answers 503 and logs a warning when the database is down

- Who: Beytullah Arslan. Test and code drafted by AI (Claude), checked by Beytullah; Beytullah made each commit and push.
- Requirement / card: SETUP-05 (#35), "errors are logged with enough detail to diagnose them, without passwords or personal data". Gökhan Koray's review of PR #52 found that a database error during `/sign-in` closed the connection with no answer and logged nothing. `/products` and `/orders` already answer 503 and log a warning.
- Test: `SignInHandlerTest.databaseDownGets503AndIsLogged`. The account lookup throws as the database would, and the test checks the 503, one warning, and that the warning has neither the email nor the password in it.
- Red: [f7b43bd](https://github.com/GKB-Ninja/TechOne/commit/f7b43bd0030ea064fdbad7b1b41d0957804c705e), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/50147043362)
  ```
  [ERROR]   SignInHandlerTest.databaseDownGets503AndIsLogged:129 expected: <503> but was: <501>
  [ERROR] Tests run: 32, Failures: 1, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 31 tests passed. The Red commit made a database error answer 501, so the test failed on its status code instead of on a closed connection.
- Green: [a4e49d6](https://github.com/GKB-Ninja/TechOne/commit/a4e49d6daa7b11694d79ff4c0c1c7849bd7f3df1), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/50149071636)
  ```
  [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.user.SignInHandlerTest
  [INFO] Tests run: 32, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because the Green change is a log line and a status code in the catch the Red added, the same shape as `CatalogHandler` and `OrderHandler`.

## ORDER-01 lines are reserved in productId order, so two orders can't lock each other

- Who: Kerem Özakça. Test and code drafted by AI (Claude), checked by Kerem; Kerem made each commit and push.
- Requirement / card: ORDER-01 (#8), Beytullah's requested change in the review of PR #51. In PostgreSQL each reserved product stays locked until the order's transaction ends. An order that locks A then B and another that locks B then A can wait for each other; PostgreSQL then cancels one of them, and the customer gets 503 although the stock was there.
- Test: `OrderServiceTest.linesAreReservedInProductIdOrder`. `FakeOrderRepository` records the order of the reservations, so the test runs without a database. Two orders racing against a real database are ORDER-02's integration test. A local race of 40 such pairs against PostgreSQL found no lock even before the change, because each order is short, so the lock is shown by reasoning, not by a failing run.
- Red: [3176261](https://github.com/GKB-Ninja/TechOne/commit/3176261ffe904753bec45fe39bd75374163a7e8b), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/50135011404)
  ```
  [ERROR]   OrderServiceTest.linesAreReservedInProductIdOrder:83 expected: <[1, 2]> but was: <[2, 1]>
  [ERROR] Tests run: 49, Failures: 1, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 48 tests passed. `placeOrder` reserved the lines in the order the customer sent them, so product 2 was reserved before product 1.
- Green: [2422dc3](https://github.com/GKB-Ninja/TechOne/commit/2422dc3b8b62cfb0e33c29abcd488ed0c2e48a53), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/50135644926)
  ```
  [INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.OrderServiceTest
  [INFO] Tests run: 49, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because the Green change is one sorting step before the existing loop, with no duplication to remove.

## ORDER-01 POST /orders answers 405 to other methods and 503 when the database is down

- Who: Kerem Özakça. Test and code drafted by AI (Claude), checked by Kerem; Kerem made each commit and push.
- Requirement / card: ORDER-01 (#8). Found in an end-to-end run against PostgreSQL after cycle 4: `GET /orders` got 400, and with the database stopped the connection closed with no answer. `/products` answers 405 and 503 in the same cases.
- Test: `OrderHandlerTest.getGets405`, `OrderHandlerTest.databaseDownGets503`
- Red: [135ef67](https://github.com/GKB-Ninja/TechOne/commit/135ef678bc8835e927e7d8957652bdd04c3b8e4d), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49938840650)
  ```
  [ERROR]   OrderHandlerTest.databaseDownGets503:195 expected: <503> but was: <501>
  [ERROR]   OrderHandlerTest.getGets405:173 expected: <405> but was: <400>
  [ERROR] Tests run: 48, Failures: 2, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 46 tests passed. The handler didn't check the method, so a GET went on to read an empty body and got 400. The Red commit made any other error answer 501, so the database test failed on its status code instead of on a closed connection.
- Green: [adfa71a](https://github.com/GKB-Ninja/TechOne/commit/adfa71a00c168b8b4e0d3a0dd53a93ef6662d003), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49939236779)
  ```
  [INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.OrderHandlerTest
  [INFO] Tests run: 48, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: [ff7564f](https://github.com/GKB-Ninja/TechOne/commit/ff7564f85d5cdb4875c0752f5a6b1ce8a9127b5b), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49939749337), 48 tests green. The handler checked the customer role itself, against architecture note D2. The rule is now `Access.requireCustomer`, next to `requireStaff`, and the handler only turns its answer into 401 or 403.

## ORDER-01 POST /orders places the customer's order and refuses everyone else

- Who: Kerem Özakça. Test and code drafted by AI (Claude), checked by Kerem; Kerem made each commit and push. Kerem, as the client, decided that staff accounts cannot order (2026-12-16).
- Requirement / card: ORDER-01 (#8), and candidate CR-4, "Only a signed-in customer shall be able to order", with the client's answer for staff in the [client log](client-log.md) ("Question during ORDER-01"). A staff member who wants to buy uses a separate customer account with another e-mail address.
- Test: `OrderHandlerTest.customerGets201WithTheOrder`, `OrderHandlerTest.anonymousUserGets401`, `OrderHandlerTest.staffGets403`, `OrderHandlerTest.notEnoughStockGets409`, `OrderHandlerTest.quantity0Gets400`, `OrderHandlerTest.badJsonGets400`
- Red: [7e3c714](https://github.com/GKB-Ninja/TechOne/commit/7e3c71449f4dafbd3cebb09e1ad8fd168928ca0f), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49936541595)
  ```
  [ERROR]   OrderHandlerTest.anonymousUserGets401:102 expected: <401> but was: <501>
  [ERROR]   OrderHandlerTest.badJsonGets400:151 expected: <400> but was: <501>
  [ERROR]   OrderHandlerTest.customerGets201WithTheOrder:85 expected: <201> but was: <501>
  [ERROR]   OrderHandlerTest.notEnoughStockGets409:126 expected: <409> but was: <501>
  [ERROR]   OrderHandlerTest.quantity0Gets400:140 expected: <400> but was: <501>
  [ERROR]   OrderHandlerTest.staffGets403:114 expected: <403> but was: <501>
  [ERROR] Tests run: 46, Failures: 6, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 40 tests passed. The `OrderHandler` skeleton answered every request with 501, so each test failed on its status code.
- Green: [3906a88](https://github.com/GKB-Ninja/TechOne/commit/3906a884ce9d4079d94235e00ffeb9a2470e3356), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49937141778)
  ```
  [INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.OrderHandlerTest
  [INFO] Tests run: 46, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: [6d49616](https://github.com/GKB-Ninja/TechOne/commit/6d496162164e4b6200a4cb2930ac0a2425a152df), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49937721918), 46 tests green. `StaffOnly` and `OrderHandler` each read the `Authorization: Bearer` header; `Sessions.signedInUser` now does it for both.

## ORDER-01 a quantity below 1 or an empty order is rejected before any stock is touched

- Who: Kerem Özakça. Test and code drafted by AI (Claude), checked by Kerem; Kerem made each commit and push.
- Requirement / card: ORDER-01 (#8), "a quantity of 0 or less is rejected, no order is created, and stock stays the same". An empty order is rejected the same way.
- Test: `OrderServiceTest.quantity0IsRejected`, `OrderServiceTest.negativeQuantityIsRejected`, `OrderServiceTest.emptyOrderIsRejected`
- Red: [da36964](https://github.com/GKB-Ninja/TechOne/commit/da36964ec49d35d4f3245de9da3d94cbd8e6ca6b), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49934296497)
  ```
  [ERROR]   OrderServiceTest.emptyOrderIsRejected:134 Expected com.techone.order.InvalidOrderException to be thrown, but nothing was thrown.
  [ERROR]   OrderServiceTest.negativeQuantityIsRejected:122 Expected com.techone.order.InvalidOrderException to be thrown, but nothing was thrown.
  [ERROR]   OrderServiceTest.quantity0IsRejected:112 Expected com.techone.order.InvalidOrderException to be thrown, but nothing was thrown.
  [ERROR] Tests run: 40, Failures: 3, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 37 tests passed. `placeOrder` didn't check the quantities, so a quantity of 0 or -1 was reserved and an empty order was saved, and nothing was thrown.
- Green: [88bbda7](https://github.com/GKB-Ninja/TechOne/commit/88bbda7fd5b9b5e20bc5c3b3e3dd571907aa0efe), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49934619121)
  ```
  [INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.OrderServiceTest
  [INFO] Tests run: 40, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: [c962f97](https://github.com/GKB-Ninja/TechOne/commit/c962f97ca9497739f323130fcebaa28e55b92a46), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49935187691), 40 tests green. Six rejection tests repeated the "no order, stock unchanged" checks; one `assertNothingChanged` helper now checks every product's stock in all six.

## ORDER-01 a short product rejects the whole order and is named

- Who: Kerem Özakça. Test and code drafted by AI (Claude), checked by Kerem; Kerem made each commit and push.
- Requirement / card: ORDER-01 (#8), "ordering 6 is rejected as "not enough stock": no order is created and stock stays 5", the same for a product with stock 0, and "if one product is short, the whole order is rejected and the answer says which product is short"
- Test: `OrderServiceTest.ordering6Of5IsRejected`, `OrderServiceTest.productWithNoStockIsRejected`, `OrderServiceTest.shortProductRejectsTheWholeOrder`
- Red: [b744e2a](https://github.com/GKB-Ninja/TechOne/commit/b744e2a5dc176038390f0d1e272566b65346db92), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49933278058)
  ```
  [ERROR]   OrderServiceTest.ordering6Of5IsRejected:76 Unexpected exception type thrown, expected: <com.techone.order.InsufficientStockException> but was: <java.util.NoSuchElementException>
  [ERROR]   OrderServiceTest.productWithNoStockIsRejected:87 Unexpected exception type thrown, expected: <com.techone.order.InsufficientStockException> but was: <java.util.NoSuchElementException>
  [ERROR]   OrderServiceTest.shortProductRejectsTheWholeOrder:98 Unexpected exception type thrown, expected: <com.techone.order.InsufficientStockException> but was: <java.util.NoSuchElementException>
  [ERROR] Tests run: 37, Failures: 3, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 34 tests passed. A short product made `reserve` return nothing, and `placeOrder` failed with a general `NoSuchElementException` that doesn't say which product is short, so the tests failed on the exception type.
- Green: [079e2b4](https://github.com/GKB-Ninja/TechOne/commit/079e2b4c36e22b67cf5869f92aed3725a1144b27), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49933636832)
  ```
  [INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.OrderServiceTest
  [INFO] Tests run: 37, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because the Green change is one line, and the rollback already belongs to the transaction, so there is no duplication to remove.

## ORDER-01 an order takes its stock, and several products make one order

- Who: Kerem Özakça. Test and code drafted by AI (Claude), checked by Kerem; Kerem made each commit and push.
- Requirement / card: ORDER-01 (#8), "ordering 3 creates the order, and stock becomes 2" (stock 5), ordering all 5, and "one order can contain several products"
- Test: `OrderServiceTest.ordering3Of5LeavesStock2`, `OrderServiceTest.ordering5Of5LeavesStock0`, `OrderServiceTest.severalProductsMakeOneOrder`
- Red: [744ce37](https://github.com/GKB-Ninja/TechOne/commit/744ce378a81460ff463fedc951aa64da46d64085), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49932135679)
  ```
  [ERROR]   OrderServiceTest.ordering3Of5LeavesStock2:39 expected: <[PlacedOrder[id=0, customerId=7, status=CREATED, lines=[]]]> but was: <[]>
  [ERROR]   OrderServiceTest.ordering5Of5LeavesStock0:51 expected: <1> but was: <0>
  [ERROR]   OrderServiceTest.severalProductsMakeOneOrder:62 expected: <[PlacedOrder[id=0, customerId=7, status=CREATED, lines=[]]]> but was: <[]>
  [ERROR] Tests run: 34, Failures: 3, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 31 tests passed. The `OrderService` skeleton returned an empty order without saving it or touching the stock, so each test failed on its assertion.
- Green: [6dbbde3](https://github.com/GKB-Ninja/TechOne/commit/6dbbde3d31688d98f014e6470c246afcc93d8a21), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49932739429)
  ```
  [INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.order.OrderServiceTest
  [INFO] Tests run: 34, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because `placeOrder` is one loop that reserves each line and one save, all inside one transaction, with no duplication to remove.

## USER-01 POST /sign-in answers with a token and the role

- Who: Kerem Özakça. Test written by Kerem with step-by-step AI guidance; code drafted by AI; Kerem ran the tests and made each commit.
- Requirement / card: USER-01 (#17), "a user signs in, and the app knows whether they are a customer or staff"
- Test: `SignInHandlerTest.staffSignsInAndGetsATokenAndRole`, `SignInHandlerTest.wrongPasswordGets401`, `SignInHandlerTest.notJsonGets400`
- Red: [751c463](https://github.com/GKB-Ninja/TechOne/commit/751c463f831df34cc80431b39d3bc523bf3d8724), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49309894010)
  ```
  [ERROR]   SignInHandlerTest.notJsonGets400:85 expected: <400> but was: <501>
  [ERROR]   SignInHandlerTest.staffSignsInAndGetsATokenAndRole:65 expected: <200> but was: <501>
  [ERROR]   SignInHandlerTest.wrongPasswordGets401:77 expected: <401> but was: <501>
  [ERROR] Tests run: 31, Failures: 3, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 28 tests passed. The `SignInHandler` skeleton answered every request with 501, so each test failed on its status code. The Red commit also added Gson to `pom.xml` (architecture note D6), so the test could read the JSON answer.
- Green: [5e7b6bf](https://github.com/GKB-Ninja/TechOne/commit/5e7b6bf9ece343d0f965de4e5ffd0a86048e51ce), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49310882051)
  ```
  [INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.user.SignInHandlerTest
  [INFO] Tests run: 31, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: [411d976](https://github.com/GKB-Ninja/TechOne/commit/411d976f5d1f5f5d73f034039cb83476c5d89cd2), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49311778374), 31 tests green. The error answers of `SignInHandler` and `StaffOnly` now come from one `JsonResponse.error`, which writes `{"error": ...}` with Gson.

## USER-01 staff-only actions refuse anonymous users and customers, and nothing runs

- Who: Kerem Özakça. Test drafted by AI (Claude) at Kerem's request and checked by Kerem; code drafted by AI; Kerem ran the tests and made each commit.
- Requirement / card: USER-01 (#17), "staff-only actions are refused for customers and anonymous users, and nothing changes". Tested with a stand-in action, so INVENTORY-01 and RETURN-03 can wrap their real actions in the same `StaffOnly` (team decision on #17, 2026-12-14).
- Test: `StaffOnlyTest.anonymousUserGets401AndNothingRuns`, `StaffOnlyTest.unknownTokenGets401AndNothingRuns`, `StaffOnlyTest.customerGets403AndNothingRuns`, `StaffOnlyTest.staffRunsTheAction`
- Red: [d837bb0](https://github.com/GKB-Ninja/TechOne/commit/d837bb0eb7d82a4bbffd7b5b607b32ca4ed489b1), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49305839879)
  ```
  [ERROR]   StaffOnlyTest.anonymousUserGets401AndNothingRuns:66 expected: <401> but was: <204>
  [ERROR]   StaffOnlyTest.customerGets403AndNothingRuns:82 expected: <403> but was: <204>
  [ERROR]   StaffOnlyTest.unknownTokenGets401AndNothingRuns:73 expected: <401> but was: <204>
  [ERROR] Tests run: 28, Failures: 3, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 25 tests passed. The `StaffOnly` skeleton ran the action for everyone, so the stand-in action answered 204 where 401 or 403 was expected. `staffRunsTheAction` already passed, because the skeleton never refused anyone.
- Green: [1f554f9](https://github.com/GKB-Ninja/TechOne/commit/1f554f91337bc1fb629eb34862ceba26fcf59e62), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49306737554)
  ```
  [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.user.StaffOnlyTest
  [INFO] Tests run: 28, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: [12936cc](https://github.com/GKB-Ninja/TechOne/commit/12936cca6f38d97260247a6720262a7d85e62dbb), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49307960882), 28 tests green. `CatalogHandler` and `StaffOnly` wrote JSON answers the same way, so both now use one `JsonResponse.send`.

## USER-01 a session token says who is signed in

- Who: Kerem Özakça. Test written by Kerem with step-by-step AI guidance; code drafted by AI; Kerem ran the tests and made each commit.
- Requirement / card: USER-01 (#17), "the app knows whether they are a customer or staff" on the requests after sign-in
- Test: `SessionsTest.tokenFindsItsUser`, `SessionsTest.unknownTokenFindsNobody`, `SessionsTest.eachSessionGetsItsOwnToken`
- Red: [e848c2d](https://github.com/GKB-Ninja/TechOne/commit/e848c2da42485e1d22e36529db3ad9fc2e1b0e38), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49301876983)
  ```
  [ERROR]   SessionsTest.eachSessionGetsItsOwnToken:39 expected: not equal but was: <>
  [ERROR]   SessionsTest.tokenFindsItsUser:24 expected: <Optional[User[id=1, email=customer@techone.test, role=CUSTOMER]]> but was: <Optional.empty>
  [ERROR] Tests run: 24, Failures: 2, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 22 tests passed. The `Sessions` skeleton returned an empty token and found nobody, so both tests failed on their assertions. `unknownTokenFindsNobody` already passed, because the skeleton found nobody for any token.
- Green: [3bcde71](https://github.com/GKB-Ninja/TechOne/commit/3bcde71b0368567337eca91173874111ddfd601d), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49303355446)
  ```
  [INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.user.SessionsTest
  [INFO] Tests run: 24, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because `start` makes a random token and stores it in five lines and `find` is one lookup, with no duplication to remove.

## USER-01 sign-in returns the user with their role

- Who: Kerem Özakça. Test written by Kerem with step-by-step AI guidance; code drafted by AI; Kerem ran the tests and made each commit.
- Requirement / card: USER-01 (#17), "a user signs in, and the app knows whether they are a customer or staff"
- Test: `SignInServiceTest.customerSignsIn`, `SignInServiceTest.staffSignsIn`, `SignInServiceTest.wrongPasswordDoesNotSignIn`, `SignInServiceTest.unknownEmailDoesNotSignIn`
- Red: [1f2ee9f](https://github.com/GKB-Ninja/TechOne/commit/1f2ee9fabe3aaf740dc1df7203da960b3851fcc8), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49177955441)
  ```
  [ERROR]   SignInServiceTest.customerSignsIn:30 expected: <Optional[User[id=1, email=customer@techone.test, role=CUSTOMER]]> but was: <Optional.empty>
  [ERROR]   SignInServiceTest.staffSignsIn:37 expected: <Optional[User[id=2, email=staff@techone.test, role=STAFF]]> but was: <Optional.empty>
  [ERROR] Tests run: 21, Failures: 2, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 19 tests passed. The `SignInService` skeleton signed nobody in, so both tests failed on their assertions. The two "does not sign in" tests already passed, because the skeleton refused everyone.
- Green: [c86bd3b](https://github.com/GKB-Ninja/TechOne/commit/c86bd3b9b7564265f11a2d7589b36a4f98c763de), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49178964035)
  ```
  [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.user.SignInServiceTest
  [INFO] Tests run: 21, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: [a48030a](https://github.com/GKB-Ninja/TechOne/commit/a48030a78d3941e8ac9642fe78ea73d1b53b7fad), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49179469693), 21 tests green. Only indentation and blank lines were tidied: `signIn` is one find, one password check and one mapping, so no structural change was useful.

## USER-01 passwords are stored as salted hashes

- Who: Kerem Özakça. Test written by Kerem with step-by-step AI guidance; code drafted by AI; Kerem ran the tests and made each commit.
- Requirement / card: USER-01 (#17), "no ... plain-text passwords are in the repo"
- Test: `PasswordHasherTest.hashDoesNotContainThePassword`, `PasswordHasherTest.rightPasswordMatches`, `PasswordHasherTest.wrongPasswordDoesNotMatch`, `PasswordHasherTest.samePasswordGivesDifferentHashes`
- Red: [d39aa28](https://github.com/GKB-Ninja/TechOne/commit/d39aa28bd7228d7cbe6646c159291bcadb112020), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49174966218)
  ```
  [ERROR]   PasswordHasherTest.hashDoesNotContainThePassword:22 expected: <false> but was: <true>
  [ERROR]   PasswordHasherTest.rightPasswordMatches:30 expected: <true> but was: <false>
  [ERROR]   PasswordHasherTest.samePasswordGivesDifferentHashes:47 expected: not equal but was: <correct horse>
  [ERROR] Tests run: 17, Failures: 3, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 14 tests passed. The `PasswordHasher` skeleton returned the password itself as the "hash" and matched nothing, so the three tests failed on their assertions. `wrongPasswordDoesNotMatch` already passed, because the skeleton matched nothing.
- Green: [7d2313c](https://github.com/GKB-Ninja/TechOne/commit/7d2313c2bfef7ad7c1cecf2cde4488af46dc86ae), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49176075217)
  ```
  [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.user.PasswordHasherTest
  [INFO] Tests run: 17, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: [3b51fe7](https://github.com/GKB-Ninja/TechOne/commit/3b51fe7d92067aea3018454fa3f707af952c29b2), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49176838112), 17 tests green. Writing and reading the stored text `pbkdf2-sha256$<iterations>$<salt>$<hash>` were spread over `hash` and `matches`; one private `StoredHash` record now owns that format.

## USER-01 only signed-in staff pass the staff-only check

- Who: Kerem Özakça. Test written by Kerem with step-by-step AI guidance (the first test was shown as an example); code drafted by AI; Kerem ran the tests and made each commit.
- Requirement / card: USER-01 (#17), "staff-only actions are refused for customers and anonymous users"
- Test: `AccessTest.anonymousUserIsRefused`, `AccessTest.customerIsRefused`, `AccessTest.staffIsAllowed`
- Red: [719d7a2](https://github.com/GKB-Ninja/TechOne/commit/719d7a2483395c6eb0e3157eb4294b51b7e33028), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49172533944)
  ```
  [ERROR]   AccessTest.anonymousUserIsRefused:19 Expected com.techone.user.AccessDeniedException to be thrown, but nothing was thrown.
  [ERROR]   AccessTest.customerIsRefused:30 Expected com.techone.user.AccessDeniedException to be thrown, but nothing was thrown.
  [ERROR] Tests run: 13, Failures: 2, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other 11 tests passed. `Access.requireStaff` was still empty, so it let everyone through and both tests failed on their assertions. `staffIsAllowed` already passed, because the empty method refused nobody.
- Green: [0d41b45](https://github.com/GKB-Ninja/TechOne/commit/0d41b4535da4137c433ac0f50068524258874fc4), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49173332107)
  ```
  [INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.user.AccessTest
  [INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because `requireStaff` is two guard clauses, one per reason, with no duplication to remove.

## CATALOG-01 /products includes the product id

- Who: Beytullah Arslan
- Requirement / card: CATALOG-01 (#6), review of PR #41: ORDER-01 and the customer pages need the id to say which product is ordered
- Test: `CatalogHandlerTest.returnsCatalogueAsJson`
- Red: [3f64504](https://github.com/GKB-Ninja/TechOne/commit/3f6450452c14736cd65e4606a0d3a9e9356ceca6), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49016270364)
  ```
  [ERROR]   CatalogHandlerTest.returnsCatalogueAsJson:46 expected: <[{"id":1,"name":"USB-C cable","category":"Accessories","price":9.90,"availableStock":12,"outOfStock":false},{"id":2,"name":"Wireless\"Pro\" mouse","category":"Accessories","price":24.50,"availableStock":0,"outOfStock":true}]> but was: <[{"name":"USB-C cable","category":"Accessories","price":9.90,"availableStock":12,"outOfStock":false},{"name":"Wireless \"Pro\" mouse","category":"Accessories","price":24.50,"availableStock":0,"outOfStock":true}]>
  [ERROR] Tests run: 10, Failures: 1, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other nine tests passed. The expected JSON starts with `{"id":1`, but the handler still wrote `{"name"` first, so the test failed on its assertion.

  The Red edit also dropped a space from the expected JSON by mistake (`Wireless\"Pro\"`), found when the Green code still failed locally. [4596144](https://github.com/GKB-Ninja/TechOne/commit/45961444cd53d04b19a57586de9184f95c67d52a) put the space back before the Green commit; CI on it still failed only on the missing id ([CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49016786022)):
  ```
  [ERROR]   CatalogHandlerTest.returnsCatalogueAsJson:46 expected: <[{"id":1,"name":"USB-C cable","category":"Accessories","price":9.90,"availableStock":12,"outOfStock":false},{"id":2,"name":"Wireless \"Pro\" mouse","category":"Accessories","price":24.50,"availableStock":0,"outOfStock":true}]> but was: <[{"name":"USB-C cable","category":"Accessories","price":9.90,"availableStock":12,"outOfStock":false},{"name":"Wireless \"Pro\" mouse","category":"Accessories","price":24.50,"availableStock":0,"outOfStock":true}]>
  [ERROR] Tests run: 10, Failures: 1, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
- Green: [809e686](https://github.com/GKB-Ninja/TechOne/commit/809e6866f5b792088cd73725df8bac88501774bc), [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/49016892671)
  ```
  [INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.catalog.CatalogHandlerTest
  [INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because the Green change only adds one field to `CatalogItem` and passes it through the service and the JSON, with no duplication to remove.

## CATALOG-01 catalogue lists products and marks no stock as out of stock

- Who: Beytullah Arslan
- Requirement / card: CATALOG-01 (#6)
- Test: `CatalogServiceTest.productWithNoStockIsOutOfStock` and `CatalogServiceTest.showsNameCategoryPriceAndStock`
- Red: [72e0919](https://github.com/GKB-Ninja/TechOne/commit/72e091961accf11d5efa6e4aa0872cf17fde6c7a)
  ```
  [ERROR] CatalogServiceTest.productWithNoStockIsOutOfStock:45 expected: <3> but was: <0>
  [ERROR] CatalogServiceTest.showsNameCategoryPriceAndStock:32 expected: <3> but was: <0>
  [ERROR] Tests run: 6, Failures: 2, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```
  Why this failure shows the behaviour was missing: the code compiled and the other four tests passed. `CatalogService.catalogue()` still returned an empty list, so both tests failed on their assertions, not on the build or the environment.
- Green: [0d644ad](https://github.com/GKB-Ninja/TechOne/commit/0d644ad1af8fd259a179ea8e13e4a732635f791e)
  ```
  [INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0 -- in com.techone.catalog.CatalogServiceTest
  [INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- Refactor: none needed because the Green change is one short mapping from `Product` to `CatalogItem` with a single rule (stock 0 means out of stock), and there is no duplication to remove yet.
