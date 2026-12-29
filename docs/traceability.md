# Traceability matrix

Card: REQUIREMENTS-04 (#34). Version 1, 2026-12-29.

Each requirement in the [SRS](srs.md), with the card that implements it, the tests that check it and its status. It is updated in the same pull request as the SRS and the code (OR-5): a card adds its tests here when it is merged, and after the baseline a change in the [change log](change-log.md) updates its rows.

**Tests.** Unit tests replace the database with a fake. Integration tests (`LastUnitTest`, `StockChangeDatabaseTest` and the `Jdbc*Test` classes) run against the CI job's own PostgreSQL 17 ([docs/ci.md](ci.md#test-database)). Every test runs on every pull request and on `main`; the Red and Green runs of each Feature card are in the [TDD log](tdd-log.md). A test class named without a method means all its tests.

## User requirements

| ID | Refined by | Cards | Status |
|---|---|---|---|
| UR-1 | SR-1, NFR-1 | CATALOG-01 (#6) | Implemented; NFR-1 agreed |
| UR-2 | SR-3 to SR-8, SR-10, NFR-1, NFR-3; scenarios SC-1, SC-2 | ORDER-01 (#8), ORDER-02 (#9) | Implemented; SR-7 deferred, NFR-1 agreed |
| UR-3 | SR-2, SR-9, SR-10 | INVENTORY-01 (#7) | Implemented |
| UR-4 | SR-11, SR-12 | ORDER-03 (#10) | Implemented |
| UR-5 | SR-13, DT-1; scenario SC-3 | RETURN-01 (#11) | Implemented |
| UR-6 | SR-2, SR-15, SR-16, SR-17, NFR-2, NFR-4, FS-2 | RETURN-03 (#13), RETURN-04 (#14) | Implemented; NFR-2 deferred |
| UR-7 | SR-14, SR-17, SR-18 | RETURN-01 (#11), RETURN-05 (#15) | Implemented in the API; the pages deferred |
| UR-8 | SR-7, NFR-2 | UI-01 (#42), UI-02 (#43) | Deferred |

## System requirements

| ID | Card | Tests | Status |
|---|---|---|---|
| SR-1 | CATALOG-01 (#6) | `CatalogServiceTest`, `CatalogHandlerTest`; integration `JdbcProductRepositoryTest` | Implemented |
| SR-2 | USER-01 (#17) | `SignInServiceTest`, `SignInHandlerTest`, `AccessTest`, `StaffOnlyTest`; integration `JdbcUserRepositoryTest` | Implemented |
| SR-3 | ORDER-01 (#8) | `OrderHandlerTest.anonymousUserGets401`, `OrderHandlerTest.staffGets403` | Implemented |
| SR-4 | ORDER-01 (#8) | `OrderServiceTest.quantity0IsRejected`, `negativeQuantityIsRejected`, `emptyOrderIsRejected`; `OrderHandlerTest.quantity0Gets400`, `badJsonGets400` | Implemented |
| SR-5 | ORDER-01 (#8) | `OrderServiceTest.ordering3Of5LeavesStock2`, `ordering5Of5LeavesStock0`, `severalProductsMakeOneOrder`; `OrderHandlerTest.customerGets201WithTheOrder`; integration `JdbcOrderRepositoryTest.placedOrderIsSaved` | Implemented |
| SR-6 | ORDER-01 (#8) | `OrderServiceTest.ordering6Of5IsRejected`, `productWithNoStockIsRejected`, `shortProductRejectsTheWholeOrder`; `OrderHandlerTest.notEnoughStockGets409`; integration `JdbcOrderRepositoryTest.shortOrderIsRolledBack` | Implemented |
| SR-7 | (CR-12, after the baseline) | none yet | Deferred (K-3) |
| SR-8 | ORDER-01 (#8), ORDER-02 (#9) | `OrderServiceTest.linesAreReservedInProductIdOrder`; integration `LastUnitTest` (100 runs) | Implemented |
| SR-9 | INVENTORY-01 (#7) | `InventoryServiceTest`, `StockHandlerTest`; integration `StockChangeDatabaseTest` | Implemented |
| SR-10 | INVENTORY-01 (#7) | integration `StockChangeDatabaseTest`, `ReturnStepsDatabaseTest.restockAndOrderAtOnceBothCount` | Implemented |
| SR-11 | ORDER-03 (#10) | `OrderStepsTest`, `OrderStepHandlerTest`, `OrderServiceTest.placedOrderIsPaid`, `rejectedOrderIsNotCharged`, `failedPaidStepLeavesNothingBehind`; integration `JdbcOrderRepositoryTest.stepsAreSaved` | Implemented |
| SR-12 | ORDER-03 (#10) | `OrderHandlerTest.customerSeesOnlyTheirOwnOrders`, `onlyCustomersHaveAnOrderList`; integration `JdbcOrderRepositoryTest.placedOrderIsSaved` | Implemented |
| SR-13 | RETURN-01 (#11) | `ReturnWindowTest`, `ReturnEligibilityTest`, `OneRequestPerLineTest`, `ReturnHandlerTest`; integration `JdbcReturnRepositoryTest` | Implemented |
| SR-14 | RETURN-01 (#11) | `OrderHandlerTest.deliveredOrderGivesItsLastReturnDay` | Implemented in the API |
| SR-15 | RETURN-03 (#13) | `ReturnDecisionTest`, `ReturnDecisionHandlerTest`; integration `ReturnStepsDatabaseTest.onlyOneDecisionIsSaved` | Implemented |
| SR-16 | RETURN-04 (#14) | `RecordItemTest`, `RecordItemHandlerTest`; integration `ReturnStepsDatabaseTest` | Implemented |
| SR-17 | RETURN-05 (#15) | `ReturnStepsTest`, `ReturnHistoryTest`, `ReturnListsTest`; integration `JdbcReturnRepositoryTest.stepsAreSavedInTheHistory`, `wrongStepChangesNothing` | Implemented |
| SR-18 | RETURN-05 (#15) | `ReturnListsTest`; integration `JdbcReturnRepositoryTest.requestIsSavedWithItsFirstChange` | Implemented in the API |

## Non-functional requirements

| ID | Card | How it is checked | Status |
|---|---|---|---|
| NFR-1 | TEST-01 (#38) | a measurement under the conditions in the SRS | Agreed |
| NFR-2 | TEST-01 (#38), UI-02 (#43) | a usability check once the staff pages exist | Deferred |
| NFR-3 | ORDER-02 (#9) | integration `LastUnitTest`: 100 runs on every pull request and on `main`, 0 failed | Implemented |
| NFR-4 | USER-01 (#17) and every staff-only card | `PasswordHasherTest`, `StaffOnlyTest`, `OrderStepHandlerTest.onlyStaffMoveAnOrder`, `onlyStaffRecordADelivery`, `ReturnListsTest.onlyStaffSeeTheWaitingList`, `StockHandlerTest.onlyStaffChangeStock`, `ReturnDecisionHandlerTest.onlyStaffDecide`, `RecordItemHandlerTest.onlyStaffRecordTheItem`; review of seed data and configuration (R-08) | Implemented for the cards so far |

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
| FS-1 | SR-13 | RETURN-01 (#11) | `ReturnHandlerTest` (every answer in the form) |
| FS-2 | SR-16 | RETURN-04 (#14) | `RecordItemTest`, `RecordItemHandlerTest` |
| DT-1 | SR-13 | RETURN-01 (#11) | `ReturnEligibility` is the table in code; `ReturnWindowTest` (R3, R6), `ReturnEligibilityTest` (R1, R2), `OneRequestPerLineTest` (R4, R5) |
| BR-1 | SR-16, SR-17 | none: a rule for staff | not tested; the approval date is saved (SR-17), but staff can't list approved returns until CR-19 |
| BR-2 | SR-9 | none: a rule for staff | not tested |
| BR-3 | SR-15 | none: a rule for staff | not tested; the client's answer is in the [client log](client-log.md#question-during-return-03-when-do-staff-reject-a-return) |
| BR-4 | SR-16 | none: a rule for staff | not tested: refunds are outside TechOne |

## Version history

| Version | Date | Change |
|---|---|---|
| 1 | 2026-12-29 | First version, for the first baseline (REQUIREMENTS-04). After the SRS review: the user requirements' lists, the cards and status of OR-1 to OR-6, BR-4 |
