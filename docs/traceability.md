# Traceability matrix

Card: REQUIREMENTS-04 (#34). Version 8, 2027-01-01.

Each requirement in the [SRS](srs.md), with the card that implements it, the tests that check it and its status. It is updated in the same pull request as the SRS and the code (OR-5): a card adds its tests here when it is merged, and after the baseline a change in the [change log](change-log.md) updates its rows.

**Tests.** Unit tests replace the database with a fake. Integration tests (`LastUnitTest`, `StockChangeDatabaseTest`, `ReturnStepsDatabaseTest` and the `Jdbc*Test` classes) run against the CI job's own PostgreSQL 17 ([docs/ci.md](ci.md#test-database)). Acceptance tests (`MainWorkflowTest`, `AccessProtectionTest`) use the API of the whole running app with the same database, and `PagesTest` opens its browser pages. The results of the acceptance, integration and NFR checks are in the [test report](test-report.md) (TEST-01). Every test runs on every pull request and on `main`; the Red and Green runs of each Feature card are in the [TDD log](tdd-log.md). A test class named without a method means all its tests.

## User requirements

| ID | Refined by | Cards | Status |
|---|---|---|---|
| UR-1 | SR-1, NFR-1 | CATALOG-01 (#6) | Implemented |
| UR-2 | SR-3 to SR-8, SR-10, NFR-1, NFR-3; scenarios SC-1, SC-2 | ORDER-01 (#8), ORDER-02 (#9), UI-01 (#42, CH-2) | Implemented |
| UR-3 | SR-2, SR-9, SR-10 | INVENTORY-01 (#7) | Implemented |
| UR-4 | SR-11, SR-12 | ORDER-03 (#10) | Implemented |
| UR-5 | SR-13, DT-1; scenario SC-3 | RETURN-01 (#11), RETURN-06 (#36, CH-1) | Implemented |
| UR-6 | SR-2, SR-15, SR-16, SR-17, NFR-2, NFR-4, FS-2 | RETURN-03 (#13), RETURN-04 (#14) | Implemented |
| UR-7 | SR-14, SR-17, SR-18 | RETURN-01 (#11), RETURN-05 (#15), RETURN-06 (#36, CH-1), UI-01 (#42) | Implemented |
| UR-8 | SR-7, NFR-2 | UI-01 (#42), UI-02 (#43), CH-3 | Implemented: `PageHandlerTest`, `PagesTest`; both pages checked in a browser (PR #69, PR #70). The staff page uses SR-9, SR-11 and SR-15 to SR-17. NFR-2 is met |

## System requirements

| ID | Card | Tests | Status |
|---|---|---|---|
| SR-1 | CATALOG-01 (#6) | `CatalogServiceTest`, `CatalogHandlerTest`; integration `JdbcProductRepositoryTest` | Implemented |
| SR-2 | USER-01 (#17) | `SignInServiceTest`, `SignInHandlerTest`, `AccessTest`, `StaffOnlyTest`; integration `JdbcUserRepositoryTest` | Implemented |
| SR-3 | ORDER-01 (#8) | `OrderHandlerTest.anonymousUserGets401`, `OrderHandlerTest.staffGets403` | Implemented |
| SR-4 | ORDER-01 (#8) | `OrderServiceTest.quantity0IsRejected`, `negativeQuantityIsRejected`, `emptyOrderIsRejected`; `OrderHandlerTest.quantity0Gets400`, `badJsonGets400` | Implemented |
| SR-5 | ORDER-01 (#8) | `OrderServiceTest.ordering3Of5LeavesStock2`, `ordering5Of5LeavesStock0`, `severalProductsMakeOneOrder`; `OrderHandlerTest.customerGets201WithTheOrder`; integration `JdbcOrderRepositoryTest.placedOrderIsSaved` | Implemented |
| SR-6 | ORDER-01 (#8) | `OrderServiceTest.ordering6Of5IsRejected`, `productWithNoStockIsRejected`, `everyShortProductIsNamedWithItsStock`; `OrderHandlerTest.notEnoughStockGets409NamingEveryShortProduct` (both replaced their ORDER-01 tests in CH-2); integration `JdbcOrderRepositoryTest.shortOrderIsRolledBack` | Implemented |
| SR-7 | UI-01 (#42, CH-2; the page in PR #69) | `OrderServiceTest.everyShortProductIsNamedWithItsStock`, `unknownProductIsListedWithoutNameOrStock`, `productOnTwoLinesIsNamedOnceWithItsStockBeforeTheOrder`, `productShortOnTwoLinesIsNamedOnce`; `OrderHandlerTest.notEnoughStockGets409NamingEveryShortProduct`; integration `JdbcOrderRepositoryTest.shortProductsAreReadWithTheirNameAndStock`, `productOnTwoLinesIsReadOnceWithItsStockBeforeTheOrder`; acceptance AT-5 | Implemented |
| SR-8 | ORDER-01 (#8), ORDER-02 (#9) | `OrderServiceTest.linesAreReservedInProductIdOrder`; integration `LastUnitTest` (100 runs) | Implemented |
| SR-9 | INVENTORY-01 (#7) | `InventoryServiceTest`, `StockHandlerTest`; integration `StockChangeDatabaseTest` | Implemented |
| SR-10 | INVENTORY-01 (#7) | integration `StockChangeDatabaseTest`, `ReturnStepsDatabaseTest.restockAndOrderAtOnceBothCount` | Implemented |
| SR-11 | ORDER-03 (#10) | `OrderStepsTest`, `OrderStepHandlerTest`, `OrderServiceTest.placedOrderIsPaid`, `rejectedOrderIsNotCharged`, `failedPaidStepLeavesNothingBehind`; integration `JdbcOrderRepositoryTest.stepsAreSaved` | Implemented |
| SR-12 | ORDER-03 (#10) | `OrderHandlerTest.customerSeesOnlyTheirOwnOrders`, `onlyCustomersHaveAnOrderList`; integration `JdbcOrderRepositoryTest.placedOrderIsSaved` | Implemented |
| SR-13 | RETURN-01 (#11), RETURN-06 (#36, CH-1) | `ReturnWindowTest`, `LaptopWindowTest`, `ReturnEligibilityTest`, `OneRequestPerLineTest`, `ReturnHandlerTest`; integration `JdbcReturnRepositoryTest` | Implemented |
| SR-14 | RETURN-01 (#11), RETURN-06 (#36, CH-1), UI-01 (#42, on the page) | `OrderHandlerTest.eachLineGivesItsLastReturnDay` (replaced `deliveredOrderGivesItsLastReturnDay` in CH-1); integration `JdbcOrderRepositoryTest.linesAreReadWithTheirCategory` | Implemented |
| SR-15 | RETURN-03 (#13) | `ReturnDecisionTest`, `ReturnDecisionHandlerTest`; integration `ReturnStepsDatabaseTest.onlyOneDecisionIsSaved` | Implemented |
| SR-16 | RETURN-04 (#14) | `RecordItemTest`, `RecordItemHandlerTest`; integration `ReturnStepsDatabaseTest` | Implemented |
| SR-17 | RETURN-05 (#15) | `ReturnStepsTest`, `ReturnHistoryTest`, `ReturnListsTest`; integration `JdbcReturnRepositoryTest.stepsAreSavedInTheHistory`, `wrongStepChangesNothing` | Implemented |
| SR-18 | RETURN-05 (#15), UI-01 (#42, on the page) | `ReturnListsTest`; integration `JdbcReturnRepositoryTest.requestIsSavedWithItsFirstChange` | Implemented |

## Acceptance scenarios

`MainWorkflowTest` runs them through the API on every pull request and on `main`. Each one is written out in the [test report](test-report.md#acceptance-scenarios).

| ID | Scenario | Requirements | Test |
|---|---|---|---|
| AT-1 | the main workflow, from the order to the restock | SR-1, SR-2, SR-5, SR-11, SR-12, SR-13 to SR-18 | `goodItemGoesBackInStock` |
| AT-2 | a rejected return | SR-13, SR-15, SR-17, SR-18 | `rejectedReturnIsFinal` |
| AT-3 | a damaged item | SR-16, SR-17, SR-18 | `damagedItemIsNotRestocked` |
| AT-4 | SC-3, a return requested after the window | SR-13, DT-1 (R3, R6) | `returnWindowEndsAfterDay14` |
| AT-5 | SC-2, an order with a short product | SR-4 to SR-7 | `shortProductRefusesTheWholeOrder` |
| AT-6 | SC-1, two customers order the last item | SR-1, SR-6, SR-8 | `lastItemIsSoldOnce` |
| AT-7 | CH-1, an order with a laptop and a cable | SR-13, SR-14, DT-1 (R3, R6) | `laptopCanBeReturnedUntilDay30` |

## Non-functional requirements

| ID | Card | How it is checked | Result | Status |
|---|---|---|---|---|
| NFR-1 | TEST-01 (#38) | `ResponseTimeCheck` in the test environment, under the conditions in the SRS | [met](test-report.md#nfr-1-response-time-on-the-busiest-day), 100 % within 2 seconds, no 5xx error | Implemented |
| NFR-2 | TEST-01 (#38), UI-02 (#43) | a usability check on the staff page, with at least 2 people | [met](test-report.md#nfr-2-a-new-staff-member-finishes-a-first-return), 2 of 2 within 5 minutes | Implemented (CH-3) |
| NFR-3 | ORDER-02 (#9) | integration `LastUnitTest`: 100 runs on every pull request and on `main` | [met](test-report.md#nfr-3-no-oversell-under-concurrent-orders), 0 failed | Implemented |
| NFR-4 | USER-01 (#17), TEST-01 (#38) and every staff-only card | `AccessProtectionTest` for the whole app; `PasswordHasherTest`, `StaffOnlyTest`, `OrderStepHandlerTest.onlyStaffMoveAnOrder`, `onlyStaffRecordADelivery`, `ReturnListsTest.onlyStaffSeeTheWaitingList`, `StockHandlerTest.onlyStaffChangeStock`, `ReturnDecisionHandlerTest.onlyStaffDecide`, `RecordItemHandlerTest.onlyStaffRecordTheItem`; review of seed data and configuration (R-08) | [met](test-report.md#nfr-4-credentials-and-staff-only-actions) | Implemented |

## Organisational requirements

| ID | Card | Evidence | Status |
|---|---|---|---|
| OR-1 | SETUP-01 (#1), KANBAN-03 (#30) | the `main` ruleset and the pull request history | Implemented |
| OR-2 | SETUP-02 (#2) | `.github/workflows/ci.yml`, the ruleset, [docs/ci.md](ci.md) | Implemented |
| OR-3 | KANBAN-03 (#30), the working agreement | [docs/tdd-log.md](tdd-log.md) | Implemented |
| OR-4 | SETUP-04 (#27), SETUP-05 (#35) | the **Build image** and **Deploy to test** jobs ([docs/ci.md](ci.md)) | Implemented |
| OR-5 | REQUIREMENTS-04 (#34) | this file, and the requirement IDs in each pull request | Implemented (REQUIREMENTS-04) |
| OR-6 | KANBAN-02 (#21) | [docs/ai-usage.md](ai-usage.md) | Implemented |

## Forms, decision table and staff rules

| ID | For | Card | How it is checked |
|---|---|---|---|
| FS-1 | SR-13 | RETURN-01 (#11), RETURN-06 (#36, CH-1) | `ReturnHandlerTest` (every answer in the form), `LaptopWindowTest` (the laptop's last day) |
| FS-2 | SR-16 | RETURN-04 (#14) | `RecordItemTest`, `RecordItemHandlerTest` |
| DT-1 | SR-13 | RETURN-01 (#11), RETURN-06 (#36, CH-1) | `ReturnEligibility` is the table in code, with `ReturnPolicy` for the last day; `ReturnWindowTest` and `LaptopWindowTest` (R3, R6), `ReturnEligibilityTest` (R1, R2), `OneRequestPerLineTest` (R4, R5) |
| BR-1 | SR-16, SR-17 | none: a rule for staff | not tested; the approval date is saved (SR-17), but staff can't list approved returns until CR-19 |
| BR-2 | SR-9 | none: a rule for staff | not tested |
| BR-3 | SR-15 | none: a rule for staff | not tested; the client's answer is in the [client log](client-log.md#question-during-return-03-when-do-staff-reject-a-return) |
| BR-4 | SR-16 | none: a rule for staff | not tested: refunds are outside TechOne |

## Version history

| Version | Date | Change |
|---|---|---|
| 1 | 2026-12-29 | First version, for the first baseline (REQUIREMENTS-04). After the SRS review: the user requirements' lists, the cards and status of OR-1 to OR-6, BR-4 |
| 2 | 2026-12-29 | TEST-01: the acceptance scenarios, and the results of the NFR checks |
| 3 | 2026-12-30 | TEST-01: NFR-1 is measured and met, so NFR-1, UR-1 and UR-2 no longer wait for it |
| 4 | 2026-12-30 | RETURN-06, change [CH-1](change-log.md): RETURN-06 and its tests for UR-5, UR-7, SR-13, SR-14, FS-1 and DT-1; the replaced SR-14 test; AT-7 |
| 5 | 2026-12-30 | UI-01, change [CH-2](change-log.md): SR-7's card and tests, the replaced SR-6 tests, AT-5 also checks SR-7 |
| 6 | 2026-12-30 | UI-01, change [CH-3](change-log.md): the customer pages for UR-7 and UR-8, `PageHandlerTest`; NFR-2 is agreed and waits for UI-02 (its row and UR-6 after the review of PR #69) |
| 7 | 2026-12-30 | UI-02, change [CH-3](change-log.md): the staff page and `PagesTest` for UR-8; NFR-2 is measured and met. SR-14 and SR-18 are on the customer page since UI-01, as the SRS already said |
| 8 | 2027-01-01 | REPORT-02: NFR-4 is Implemented, because every staff-only card is Done |
