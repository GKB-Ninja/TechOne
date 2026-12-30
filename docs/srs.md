# Software requirements specification (SRS)

Cards: REQUIREMENTS-02 (#5), REQUIREMENTS-04 (#34). Version 9, 2026-12-30. Status: baseline 1 (`requirements-baseline-1`): reviewed in role by the client role-player on 2026-12-29, with the review's fixes ([review record](srs-review.md)). Since version 2, only statuses and tests changed, change CH-1 in version 6, change CH-2 in version 7 and change CH-3 in versions 8 and 9, from the [change log](change-log.md) ([version history](#version-history)).

## Introduction

This is the software requirements specification of TechOne, an online store for a small technology retailer. Customers order laptops, displays and accessories and can return an item within 14 days, or 30 days for a laptop (change CH-1); staff keep the stock right and decide the returns. Every Feature card and test traces back to an ID here.

The requirements are built from the two client sessions and the questions during ORDER-01 and RETURN-03 in the [client log](client-log.md), the [scenarios](scenarios.md), the [scope](scope.md) and the candidates CR-1 to CR-17 (REQUIREMENTS-02). The structure follows Chapter 4 (Sommerville), adapted to the project, as the assignment asks in section 4; ISO/IEC/IEEE 29148 was a reference for the principles, not a checklist.

**Who it is for:** the store owner (the client), who checks that it says what the store needs; the team, who build and test against it; and the client role-player, who reviews it in role before the baseline. For this baseline that is Gökhan Koray Bülbül, as the [proposal](proposal.md#feedback-and-independent-review) plans. He is also a member of the team: the instructor allowed a team member in the client role on 2026-12-09 ([scope.md](scope.md#instructor-decisions-that-affect-the-scope)). So the review is independent of the SRS's author, not of the team. His issues and our decisions are in the [review record](srs-review.md).

**What is where.** The SRS holds the requirements. Where another document already holds the rest, the SRS gives a short summary and links it, so nothing is written twice:

| Chapter 4 part | Where |
|---|---|
| Introduction, how to read it | here |
| Scope | [Scope](#scope), with [scope.md](scope.md) |
| Stakeholders | [Stakeholders](#stakeholders), with [client.md](client.md) |
| Glossary | [Glossary](#glossary) |
| User and system requirements | [User requirements](#user-requirements), [System requirements](#system-requirements) |
| Interfaces | [Interfaces](#interfaces), with [scope.md](scope.md#interfaces) |
| Models | [Models](#models), with the [architecture note](design/architecture-note.md) |
| Non-functional requirements | [Non-functional requirements](#non-functional-requirements), and the [organisational requirements](#organisational-requirements) |
| Assumptions | [Assumptions](#assumptions), with the [client log](client-log.md#assumptions) |
| Change history | [Change history](#change-history), with the [change log](change-log.md) |

**Baseline.** The version the client role-player reviewed, with the fixes from that review ([review record](srs-review.md)), is tagged `requirements-baseline-1` in Git. From then on, a change goes through the [change log](change-log.md). Until then, a change is made here and on the card (working agreement, "Changing a card's criteria"). Which card and which tests cover each requirement is in the [traceability matrix](traceability.md).

## How to read it

**IDs.** `UR-n` user requirements, `SR-n` system requirements, `NFR-n` non-functional requirements, `OR-n` organisational requirements. IDs are never reused.

**Classification** has two separate dimensions, as assignment section 3 asks:

- level: **user** (what a person needs, in their words) or **system** (what the software shall do, precise enough to test);
- nature: **functional** (behaviour) or **non-functional** (a measurable quality).

A requirement whose rule comes from the store's trade, not from one person's wish, is also marked **domain**, with its source. Organisational requirements (review, CI, TDD) are about how we build TechOne, not what it does, so they have their own section.

**Source.** A client session question (`S1-6`, `S2-3`), a finding (`F-n`), an assumption (`A-n`), a candidate (`CR-n`), the assignment, or the team.

**Priority**, from the owner's ranking in session 1 (S1-12): goal 1 (never sell what the store doesn't have) first, then goal 2 (one return rule with a time limit), then goal 3 (only staff decide and restock), and goal 4 (customers follow orders and returns themselves) last.

- **Must**: the MVP fails the owner without it. Goals 1–3, and the order steps with the delivery date (SR-11) and the return status changes (SR-17), because the return rule depends on them.
- **Should**: expected in this version; if time runs out it is the first to go, as in the [fallback](scope.md#if-we-run-out-of-time). The customer's own views of goal 4: their order list, the last return day, what they see on a return.
- **Could**: only if time is left.

The client agreed these priorities on 2026-12-27 ([client log](client-log.md#question-round-during-requirements-02)).

**Team proposals.** Where a value comes from the team, not from the client (measurement conditions, error codes), its source says "team proposal". The client accepted the team proposals in this version on 2026-12-27.

**Status.** `Implemented` (merged, with tests), `Agreed` (accepted, not built yet), `Deferred` (accepted, but not in this version: see [Deferred features](scope.md#deferred-features)), `Open` (waiting for an answer). **Version** is the requirement's own version: 1 for all in the first baseline, and one higher for each change in the change log. CH-1 made UR-5, UR-7, SR-13, SR-14, FS-1, DT-1 and K-4 version 2 ([what changed](#ch-1-version-1-and-version-2)), and CH-2 made SR-7 and K-3 version 2 ([what changed](#ch-2-version-1-and-version-2)).

**Mandatory language.** "shall" is a requirement, "should" in a statement is a wish, "may" is allowed but not required. Times are store time, Turkey (UTC+3, A-09).

## Scope

TechOne covers products and stock, customer and staff accounts, orders from placing to delivery, and returns from the request to the staff decision and restocking. Payment and delivery are simulated inside the app. Customers and staff use it through browser pages (UI-01 and UI-02, change CH-3). The problem, the intended outcome, the system boundary, the MVP's core capabilities, the deferred features and the feasibility are in [scope.md](scope.md).

## Stakeholders

The store owner is the client: they don't use TechOne, but wrong stock or a wrong return costs the store money. Store staff operate it: they change stock, move orders on and decide returns. Customers use it to order, return and follow their orders and returns. The client is simulated: a team member plays the owner, in turns. Each role's goals, conflicts, decision authority and contact arrangements are in [client.md](client.md#stakeholders).

## Glossary

| Term | Meaning in TechOne |
|---|---|
| **Available stock** | How many units of a product can still be ordered. A placed order takes its units at once (SR-5); staff add units that arrive and subtract units sold at the counter (SR-9); a restocked return gives its units back (SR-16). It never goes below 0 (SR-8, SR-10). |
| **Out of stock** | A product whose available stock is 0. It is still shown in the catalogue, marked out of stock (UR-1, SR-1). |
| **Customer** | A person with a customer account. Customers order and return; they can't change stock or decide returns. |
| **Staff** | A person with a staff account who works in the store: changes stock, marks orders Shipped and Delivered, and decides and restocks returns. Staff accounts can't order (the question during ORDER-01, architecture note D9). |
| **Store owner** | The client. Decides the rules, but doesn't use the system day to day. |
| **Order** | One purchase by one customer, with one or more order lines. Its status goes Created → Paid → Shipped → Delivered, never back and never skipping a step (SR-11). |
| **Order line** | One product and its quantity within an order, with the price it had when ordered. A return always covers one whole order line (A-05). |
| **Delivered** | The last order status. The time it is saved starts the return window (A-06). |
| **Store time** | The time in Turkey, UTC+3 (A-09). Days are counted in store time, although times are stored in UTC. |
| **Return window** | The time in which a return can be requested for an order line: from the delivery until midnight store time at the end of day 14, or day 30 when the line's product is a laptop, where the delivery day is day 0 (A-01, SR-13, CH-1). |
| **Last return day** | The last calendar day a request is accepted for an order line: day 14, or day 30 for a laptop (SR-14, CH-1). Each line has its own, because an order can mix categories. |
| **Return request** | A customer's request to return one order line. Each order line can have only one, whatever happened to it (A-02, A-12). |
| **Return status** | Requested → Approved or Rejected; Approved → Restocked or Closed (SR-17). Each change is saved with its time and the user who made it. |
| **Decision** | A member of staff approving or rejecting a Requested return. A rejection needs a reason, which the customer sees (SR-15, BR-3). |
| **Restock** | Putting a returned item back into available stock, once, when it arrives in good condition (SR-16, FS-2). |
| **Closed** | An approved return that ends without restocking: the item arrived damaged or incomplete, or never arrived (SR-16, BR-1). |
| **Seed data** | The synthetic products, categories and accounts loaded into an empty database. No real customer data is used. |
| **Simulated payment** | The payment service inside the app; in this version every payment succeeds (A-04). |
| **Assumption (A-n)** | A value the requirements use until the client answers the question, listed in the client log. |
| **Baseline** | The reviewed version of this SRS, tagged in Git. Changes after it go through the change log. |

## User requirements

| ID | Statement | Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|---|---|---|---|---|---|---|---|---|---|
| UR-1 | Anyone shall be able to see the products with their category, price and stock, and see which ones are out of stock, without signing in. | user, functional | S1-2, F-2, A-07, CR-4 | Customers decide before they make an account; the owner wants no barrier to looking. | Must | none | Implemented (CATALOG-01) | 1 | SR-1, NFR-1 |
| UR-2 | A customer shall be able to order one or more products in one order, and never get more than the store has. | user, functional, domain (stock can't be sold twice) | S1-3, S2-1, S2-2, S2-3, F-3, F-14, F-17, CR-1, CR-5, CR-13 | Goal 1. The store once sold its last 27-inch monitor twice and lost the customer (S2-2). | Must | UR-1 | Implemented (ORDER-01, ORDER-02; SR-7 by UI-01, CH-2) | 1 | SR-3 to SR-8, SR-10, NFR-1, NFR-3, SC-1, SC-2 |
| UR-3 | Staff shall be able to correct a product's stock when goods arrive or are sold at the counter, without breaking orders placed at the same time. | user, functional | S2-4 (corrected 2026-12-20), F-18 | Counter sales and deliveries happen outside TechOne; if the stock isn't corrected, goal 1 fails. | Must | UR-2 | Implemented (INVENTORY-01) | 1 | SR-2, SR-9, SR-10 |
| UR-4 | A customer shall be able to follow each order until it is delivered, and see only their own orders. | user, functional | S1-4, S1-5, S2-1, F-5, F-16, A-04, A-06 | Goal 4, and returns can't start before delivery (F-16). | Must for the steps (returns need them), Should for the list | UR-2 | Implemented (ORDER-03) | 1 | SR-11, SR-12 |
| UR-5 | A customer shall be able to ask to return an item from their own delivered order within 14 days, or 30 days for a laptop, with the same rules for everyone. | user, functional, domain (Turkey's Distance Contracts Regulation gives buyers 14 days to withdraw from an online purchase; the store gives laptops more) | S1-5 to S1-8, S2-5, S2-7, S2-9, F-6, F-7, F-22, F-24, A-01, A-02, A-05, A-09, A-12, CR-2, CR-6, CR-15, CH-1 | Goal 2. The owner wants no exceptions: "If I make one exception, everyone wants one" (S2-7). CH-1: a laptop is the most expensive item and can't be tried before an online purchase, so it gets 30 days; the rule is still the same for every customer. | Must | UR-4 | Implemented (RETURN-01, RETURN-06) | 2 | SR-13, decision table DT-1, SC-3 |
| UR-6 | Only staff shall decide a return and put a returned item back in stock. A damaged item shall never go back on sale, and a return shall never add stock twice. | user, functional | S1-9, S1-10, S2-5, S2-6, S2-10, F-9, F-10, F-11, F-19, F-21, A-03, A-08, A-11, CR-3, CR-8, CR-9 | Goal 3. | Must | UR-5 | Implemented (RETURN-03, RETURN-04) | 1 | SR-2, SR-15, SR-16, SR-17, NFR-2, NFR-4, form FS-2 |
| UR-7 | A customer shall be able to see where each of their returns is, and until when each item can still be returned, without calling the store. | user, functional | S2-8, F-23, CR-14, CR-16, CR-17, CH-1 | Goal 4. "Most calls are 'can I still return this?'" (S2-8). | Should | UR-5, UR-6 | Implemented (RETURN-01, RETURN-05, RETURN-06; on the customer page by UI-01) | 2 | SR-14, SR-17, SR-18 |
| UR-8 | Staff shall be able to run the store from simple pages, and customers shall be able to shop and return from them, without an API tool. | user, functional | Scope (SCOPE-01); F-13 (the rules come before the pages) | The owner and staff don't use API tools. | Could | UR-1 to UR-7 | Implemented (customer page UI-01, staff page UI-02; NFR-2 is met). Deferred on 2026-12-27 by the scope's fallback, back on 2026-12-30 (CH-3) | 1 | SR-7, NFR-2, UI-01 and UI-02 criteria |

## System requirements

Each system requirement refines one or more user requirements. Exceptions, boundaries and error outcomes are part of the requirement. Error answers are JSON `{"error": ...}` with the HTTP status named.

### Catalogue and accounts

**SR-1 Catalogue.** The system shall list every product with its id, name, category, price and available stock to anyone, signed in or not. A product with available stock 0 shall be marked out of stock.
- Classification: system, functional. Refines UR-1. Source: S1-2, F-2, A-07, CR-4.
- Rationale: one public list is all the owner asked for; the id lets an order say which product it means.
- Priority: Must. Depends on: none. Status: Implemented (CATALOG-01, #6). Version: 1.
- Boundaries and errors: available stock 1 is in stock, 0 is out of stock. Another method than GET gets 405. If the database can't be reached, the answer is 503.
- Verification: test, `CatalogServiceTest`, `CatalogHandlerTest`.

**SR-2 Sign-in and roles.** The system shall sign a user in with their e-mail and password and know whether they are a customer or staff. Every account shall have exactly one role, CUSTOMER or STAFF. A staff-only action shall answer 401 without a valid session and 403 to a customer, and shall change nothing.
- Classification: system, functional. Refines UR-3, UR-6. Source: A-03, S1-9, team (USER-01).
- Rationale: goal 3 needs to know who is staff; every staff member may decide and restock (A-03), so two roles are enough.
- Priority: Must. Depends on: none. Status: Implemented (USER-01, #17). Version: 1.
- Boundaries and errors: a wrong e-mail or password gets 401 and doesn't say which one was wrong. A body that isn't the expected JSON gets 400. Accounts come from the seed data; there is no self-registration (scope).
- Verification: test, `SignInServiceTest`, `SignInHandlerTest`, `AccessTest`, `StaffOnlyTest`.

### Orders

**SR-3 Only customers order.** Only a signed-in customer shall be able to place an order. Without a valid session the answer shall be 401, and to a staff account 403. Nothing shall change in either case.
- Classification: system, functional. Refines UR-2. Source: CR-4; the question during ORDER-01 (2026-12-16), confirmed in S2-4 (F-18).
- Rationale: ordering is the customer's action; staff who want to buy use a customer account with another e-mail address.
- Priority: Must. Depends on: SR-2. Status: Implemented (ORDER-01, #8). Version: 1.
- Verification: test, `OrderHandlerTest.anonymousUserGets401`, `OrderHandlerTest.staffGets403`.

**SR-4 Order contents.** An order shall have one or more lines, each with a product and a whole quantity of 1 or more. An empty order, or a line with quantity 0 or less, shall be rejected with 400, and nothing shall change.
- Classification: system, functional. Refines UR-2. Source: S1-3, F-3, A-10, ORDER-01's card.
- Rationale: an order for nothing or for minus one item has no meaning in the store.
- Priority: Must. Depends on: SR-3. Status: Implemented (ORDER-01). Version: 1.
- Boundaries: quantity 1 is accepted, 0 and -1 are rejected. A body that isn't the expected JSON gets 400.
- Verification: test, `OrderServiceTest.quantity0IsRejected`, `negativeQuantityIsRejected`, `emptyOrderIsRejected`, `OrderHandlerTest.quantity0Gets400`, `badJsonGets400`.

**SR-5 Stock is taken when the order is placed.** When an order is accepted, the system shall lower each product's available stock by the line's quantity in the same transaction that saves the order, and save each line's price at that moment. The order then goes through the steps in SR-11.
- Classification: system, functional, domain (inventory). Refines UR-2. Source: S2-2 ("stock must go down the moment the order is placed"), F-14, CR-1.
- Rationale: the store's oversell came from updating stock later (S2-2).
- Priority: Must. Depends on: SR-4. Status: Implemented (ORDER-01; architecture note D1). Version: 1.
- Boundaries: for a product with stock 5, ordering 3 leaves 2 and ordering 5 leaves 0.
- Verification: test, `OrderServiceTest.ordering3Of5LeavesStock2`, `ordering5Of5LeavesStock0`, `severalProductsMakeOneOrder`, `OrderHandlerTest.customerGets201WithTheOrder`.

**SR-6 All or nothing.** If any line asks for more than the product's available stock, or for a product that doesn't exist, the system shall reject the whole order with 409: no order shall be created and no product's stock shall change.
- Classification: system, functional. Refines UR-2. Source: S1-3, S2-3, F-3, F-17, A-10, CR-1, CR-5.
- Rationale: "I don't want half orders" (S2-3).
- Priority: Must. Depends on: SR-5. Status: Implemented (ORDER-01). Version: 1.
- Boundaries: stock 5, ordering 6 is rejected and stock stays 5. Stock 0, any quantity is rejected. Two lines (2 of A with stock 5, 1 of B with stock 0): no order, the stocks stay 5 and 0.
- Verification: test, `OrderServiceTest.ordering6Of5IsRejected`, `productWithNoStockIsRejected`, `everyShortProductIsNamedWithItsStock`, `OrderHandlerTest.notEnoughStockGets409NamingEveryShortProduct` (the last two replaced `shortProductRejectsTheWholeOrder` and `notEnoughStockGets409` in CH-2); scenario SC-2.

**SR-7 The customer is told what is short.** When an order is rejected for lack of stock, the answer shall list every short product with its name and its available stock, and the customer pages shall show them.
- Classification: system, functional. Refines UR-2, UR-8. Source: S2-1, S2-3, F-15, CR-12, CH-2.
- Rationale: the customer doesn't know product ids, and wants to know how many are left so they can order again without waiting (S2-3).
- Priority: Could. Depends on: SR-6. Status: Implemented (UI-01, CH-2: the 409 answer of `POST /orders` lists `shortProducts`, and the customer page shows them). Version: 2 (CH-2).
- Exceptions: a product that doesn't exist is listed by its id, with no name and stock 0 (team decision in CH-2); the order is still refused whole (SR-6).
- Boundaries: a product on two lines is listed once, with the stock it had before the order: stock 5, lines of 4 and 4, the answer lists it once with 5 (review of PR #68).
- Verification: test, `OrderServiceTest.everyShortProductIsNamedWithItsStock`, `unknownProductIsListedWithoutNameOrStock`, `productOnTwoLinesIsNamedOnceWithItsStockBeforeTheOrder`, `productShortOnTwoLinesIsNamedOnce`, `OrderHandlerTest.notEnoughStockGets409NamingEveryShortProduct`; integration `JdbcOrderRepositoryTest.shortProductsAreReadWithTheirNameAndStock`, `productOnTwoLinesIsReadOnceWithItsStockBeforeTheOrder`; scenario SC-2; acceptance test AT-5.

**SR-8 Two orders at once.** When orders need the last units of a product at the same time, the order processed first shall be accepted and the other rejected as in SR-6. Available stock shall never go below 0 and a unit shall never be sold twice. Lines shall be reserved in product id order, so two orders for the same products can't block each other.
- Classification: system, functional, domain (inventory). Refines UR-2. Source: S2-3, F-17, CR-13; review of PR #51.
- Rationale: goal 1, also on the busiest day (F-12). "I don't care who clicked first" (S2-3).
- Priority: Must. Depends on: SR-5, SR-6. Status: Implemented (one conditional UPDATE, architecture note D1, ORDER-01; integration test ORDER-02, #9). Version: 1.
- Verification: test, `OrderServiceTest.linesAreReservedInProductIdOrder`; integration test `LastUnitTest` against PostgreSQL in CI; NFR-3; scenario SC-1.

### Stock

**SR-9 Staff change stock by an amount.** A signed-in staff member shall be able to add a whole number of units to a product's available stock (goods arrived) or subtract a whole number of units (sold at the counter). The catalogue shall show the new stock at once.
- Classification: system, functional. Refines UR-3. Source: S2-4 as corrected on 2026-12-20 ("subtracting what was sold, not typing a new total"), F-18; decision K-2 below.
- Rationale: a change by an amount can't overwrite an order placed at the same moment; typing a new total can (staff read 2, an order takes 1, staff type 1, and the store has sold one it doesn't have).
- Priority: Must. Depends on: SR-2, SR-5. Status: Implemented (INVENTORY-01, #7). Version: 1.
- Boundaries and errors (the status codes are a team proposal): the amount shall be a whole number of 1 or more; 0, a negative amount or a fraction gets 400. A subtraction that would take the stock below 0 gets 409 and the stock stays the same (stock 3, subtracting 3 leaves 0, subtracting 4 is rejected). An addition that would take the stock above 2,147,483,647, the largest number the stock column holds, gets 400 and the stock stays the same (team proposal, added by INVENTORY-01 on 2026-12-29). An unknown product gets 404. Customers get 403 and anonymous users 401, as in SR-2.
- Verification: test, `InventoryServiceTest`, `StockHandlerTest`; integration test `StockChangeDatabaseTest` against PostgreSQL in CI.

**SR-10 Stock changes are safe at the same time as orders.** A stock change by staff and an order for the same product at the same moment shall both be applied, or the one that would take stock below 0 shall be rejected. Available stock shall never go below 0.
- Classification: system, functional. Refines UR-2, UR-3. Source: decision K-2; SR-8.
- Rationale: same as SR-8, for the second way stock changes.
- Priority: Must. Depends on: SR-9. Status: Implemented (INVENTORY-01, #7: one conditional UPDATE, architecture note D1). Version: 1.
- Verification: integration test `StockChangeDatabaseTest` against PostgreSQL in CI: a counter sale and an order for the last unit at the same moment (100 runs), and deliveries, counter sales and orders together (25 runs). `ReturnStepsDatabaseTest` does the same for a returned item and an order (25 runs). NFR-3 covers two orders at once.

### Order status

**SR-11 Order steps.** An order shall move only Created → Paid → Shipped → Delivered. The simulated payment, which always succeeds (A-04), marks it Paid when it is placed; staff mark it Shipped; the simulated delivery service marks it Delivered (A-06), and in this version staff send that message for it. ORDER-03 (PR #55) documents who triggers each step. A step that skips or reverses shall be rejected, and the status shall stay the same. When the order becomes Delivered, the system shall save the delivery date and time.
- Classification: system, functional. Refines UR-4. Source: S1-4, S1-5, S2-1, F-5, F-16, A-04, A-06; ORDER-03's card; the state diagram.
- Rationale: returns start from the delivery date (F-5); payment always succeeds in this version (A-04).
- Priority: Must. Depends on: SR-5. Status: Implemented (ORDER-03, #10). Version: 1.
- Errors (the status codes are a team proposal): a step that skips, repeats or reverses gets 409 and the status stays the same, and an order that doesn't exist 404. Customers get 403 and anonymous users 401, as in SR-2. If the database can't be reached, the answer is 503.
- Verification: test, `OrderStepsTest`, `OrderStepHandlerTest`, `OrderServiceTest.placedOrderIsPaid`, `rejectedOrderIsNotCharged`, `failedPaidStepLeavesNothingBehind`.

**SR-12 Own orders.** A signed-in customer shall see their own orders with their status and lines, and never another customer's.
- Classification: system, functional. Refines UR-4. Source: S2-1, F-16.
- Rationale: customers want to see their orders later without calling the store (goal 4), and an order list must never show someone else's orders.
- Priority: Should ("that matters least", S2-1). Depends on: SR-11. Status: Implemented (ORDER-03). Version: 1.
- Errors (the status codes are a team proposal): without a valid session the order list answers 401, and to a staff account 403. If the database can't be reached, the answer is 503.
- Verification: test, `OrderHandlerTest.customerSeesOnlyTheirOwnOrders` (customer2 gets none of customer1's orders), `OrderHandlerTest.onlyCustomersHaveAnOrderList`.

### Returns

**SR-13 Return request.** A signed-in customer shall be able to request a return of one whole line of their own delivered order, from the delivery until midnight at the end of day 14, or day 30 when the line's product is in the category Laptops (the delivery day is day 0), store time. A request shall be accepted only if that line has never had a return request, whatever happened to it. An accepted request is saved with status Requested. No user, customer or staff, shall be able to accept a request outside these rules. The full rule is form FS-1 and decision table DT-1.
- Classification: system, functional, domain (Turkey's Distance Contracts Regulation, 14 days to withdraw from an online purchase; the store gives laptops more). Refines UR-5. Source: S1-5 to S1-8, S2-5, S2-7, S2-9, F-6, F-7, F-22, F-24, A-01, A-02, A-05, A-09, A-12, CR-2, CR-6, CR-15, CH-1; architecture note D4, D5.
- Rationale: goal 2; one request per item, "or every closed return opens again" (S2-9).
- Priority: Must. Depends on: SR-11. Status: Implemented (RETURN-01, #11; the laptop window RETURN-06, #36). Version: 2 (CH-1).
- Boundaries: delivered on 1 March: 15 March 23:59 is accepted, 16 March 00:00 is rejected; for a laptop, 31 March 23:59 is accepted, 1 April 00:00 is rejected. Part of a line can't be returned (A-05, deferred). The item's condition isn't asked or checked at the request (S2-10).
- Verification: test with a fixed clock, `ReturnWindowTest`, `LaptopWindowTest`, `ReturnEligibilityTest`, `OneRequestPerLineTest`, `ReturnHandlerTest`; the rule is `ReturnEligibility`, and the number of days per category is `ReturnPolicy`; scenario SC-3; acceptance tests AT-4 and AT-7.

**SR-14 Last return day.** For each line of a delivered order, the system shall give the last day a return can be requested for it, and after that day, the day the window ended.
- Classification: system, functional. Refines UR-7. Source: S2-7, S2-8, F-23, CR-14, CH-1.
- Rationale: "Most calls are 'can I still return this?'" (S2-8), and the customer should understand a refusal (S2-7).
- Priority: Should. Depends on: SR-11, SR-13. Status: Implemented (RETURN-01 computes it with the window rule, so the rule stays in one place; since RETURN-06, `GET /orders` gives it as `lastReturnDay` on each line, no longer on the order). The customer page shows it on each line (UI-01). Version: 2 (CH-1).
- Boundaries: delivered on 1 March, the day is 15 March for a display or an accessory and 31 March for a laptop, before and after it; an order with both gives each line its own day.
- Verification: test, `OrderHandlerTest.eachLineGivesItsLastReturnDay` (replaced `deliveredOrderGivesItsLastReturnDay` in CH-1), integration `JdbcOrderRepositoryTest.linesAreReadWithTheirCategory`; scenario SC-3; acceptance tests AT-1 and AT-7.

**SR-15 Staff decide.** Only staff shall approve or reject a return, and only while it is Requested. A rejection shall have a reason, which the customer sees; a rejection without a reason shall be refused. Deciding a return in another status shall be rejected, and nothing shall change. Every decision shall save who made it and when.
- Classification: system, functional. Refines UR-6. Source: S1-7, S1-9, S2-5, S2-6, F-7, F-9, F-21, A-03, CR-3, CR-7.
- Rationale: goal 3; "every refusal needs a reason the customer sees" (S2-6).
- Priority: Must. Depends on: SR-2, SR-13, SR-17. Status: Implemented (RETURN-03, #13: `POST /returns/<id>/approve` and `/reject`). When staff reject is their own rule, BR-3. Version: 1.
- Errors (the status codes are a team proposal): a rejection without a reason gets 400, a return that doesn't exist 404, and a return that is not Requested 409. Customers get 403 and anonymous users 401, as in SR-2.
- Verification: test, `ReturnDecisionTest`, `ReturnDecisionHandlerTest`; integration test `ReturnStepsDatabaseTest.onlyOneDecisionIsSaved` against PostgreSQL in CI (4 staff approve and 4 reject at the same moment, 25 runs).

**SR-16 Record the returned item.** For an Approved return, staff shall record the item as received in good condition, received damaged or incomplete, or never received. Good condition adds the line's quantity to the available stock and makes the return Restocked. Damaged or never received makes it Closed and leaves the stock unchanged. A return shall add stock at most once. The full rule is form FS-2.
- Classification: system, functional. Refines UR-6. Source: S1-10, S2-5, S2-9, F-10, F-11, F-19, F-24, A-08, A-11, CR-8, CR-9.
- Rationale: goal 3: a damaged item never goes back on sale, and no return adds stock twice.
- Priority: Must. Depends on: SR-15. Status: Implemented (RETURN-04, #14: `POST /returns/<id>/record`). Version: 1.
- Boundaries: stock 3, one unit received in good condition: stock 4, Restocked; recording it again leaves 4.
- Verification: test, `RecordItemTest`, `RecordItemHandlerTest`; integration test `ReturnStepsDatabaseTest` against PostgreSQL in CI: 8 staff record the same return at the same moment (100 runs), and the stock is added once.

**SR-17 Return status and history.** A return's status shall change only Requested → Approved or Rejected, and Approved → Restocked or Closed. Any other change shall be rejected and the status shall stay the same. Every change shall be saved with its time and the user who made it. Staff shall see the list of returns waiting for a decision.
- Classification: system, functional. Refines UR-6, UR-7. Source: S1-9, F-9, CR-7; the state diagram; RETURN-05's card.
- Rationale: the owner wants a name and a time on every decision (S1-9), and a return that could jump or go back between states could add stock twice or reopen a closed request (goal 3). Staff need the waiting list to decide at all.
- Priority: Must. Depends on: SR-13. Status: Implemented (RETURN-05, #15); staff approve and reject since RETURN-03, and restock or close since RETURN-04. Version: 1.
- Errors (the status codes are a team proposal): a change that isn't in the state diagram gets 409 and the status stays the same (the decisions: SR-15). The waiting list answers 401 without a valid session and 403 to customers. If the database can't be reached, the answer is 503.
- Verification: test, `ReturnStepsTest`, `ReturnHistoryTest`, `ReturnListsTest`; the steps are in `ReturnStatus.previous()`, and they agree with the state diagram (review).

**SR-18 What the customer sees on a return.** For each of their own returns, a customer shall see the order and the item, the current status with the date of every change, the reason if it was rejected, what to do after approval (send or bring the item, and that the return is closed if it doesn't arrive), and why it was closed (damaged or never received). The customer shall not see which member of staff decided; that is saved for the owner (SR-17). A customer shall never see another customer's returns.
- Classification: system, functional. Refines UR-7. Source: S2-8, S2-9, F-23, F-24, CR-16, CR-17.
- Rationale: what the customer sees answers the questions they would otherwise call the store about (S2-8, goal 4); who decided is kept for the owner only, as he asked (S2-8).
- Priority: Should. Depends on: SR-17. Status: Implemented (RETURN-05, `GET /returns`; the customer page shows it, UI-01). Version: 1.
- Errors (the status codes are a team proposal): the customer's list of returns answers 401 without a valid session and 403 to staff. If the database can't be reached, the answer is 503.
- Verification: test, `ReturnListsTest`.

### Rules for staff that the system doesn't enforce

These are the owner's rules for people. They are written here so they aren't lost, but no test checks them:

- **BR-1.** Before closing an Approved return as never received, staff wait at least 14 days after the approval (S2-9, F-24). The owner doesn't want the system to do it automatically. The approval date is saved with the status change (SR-17), and the customer's list of returns shows it. In this version staff can't list approved returns, so they keep track of them outside TechOne until CR-19 is built (SRS review, issue O2).
- **BR-2.** For a counter sale, staff subtract what was sold right after the sale (S2-4), so the online stock stays right.
- **BR-3.** Staff reject a Requested return only when the customer says, before the decision, that the request was a mistake. They first tell the customer that a rejection is final for that item. They approve every other request; damage is checked when the parcel is opened ([client log](client-log.md#question-during-return-03-when-do-staff-reject-a-return), A-13).
- **BR-4.** Refunds are made by hand, outside TechOne; the system moves no money back (S2-5, F-19, and the [deferred features](scope.md#deferred-features)).

## Interfaces

TechOne is used through its HTTP/JSON API; the answers and error codes of each request are in the system requirements, FS-1 and FS-2, and the [README](../README.md) shows how to call each one. Behind it are PostgreSQL 17 (all data, schema changes through Flyway), the simulated payment service, the delivery message that staff send for the simulated delivery service, the clock, and `/health` for Docker and the CI smoke test. The customer page (`/`, UI-01) and the staff page (`/staff.html`, UI-02) are served by the app and only call the API (UR-8). The full table, with what is exchanged and in which form: [scope.md](scope.md#interfaces).

## Models

Six diagrams model the requirements: a use case diagram with the system boundary and actors, a class diagram of the core domain, two sequence diagrams (placing an order, with the insufficient-stock path, and requesting a return, with the refused and repeated request paths), a state diagram of a return request, and an architecture overview. Each diagram names the requirement IDs it relates to. The diagrams, which requirements each covers, how they differ from the code and how they changed are in the [architecture note](design/architecture-note.md#diagrams-and-requirements).

## Non-functional requirements

Each NFR names what is measured, the threshold and the conditions. TEST-01 (#38) runs the checks and records the results in the [test report](test-report.md); for one it can't run, it writes down why.

**NFR-1 Response time on the busiest day.** With 20 customers using the store at the same time, at least 95% of `GET /products` and `POST /orders` requests shall be answered within 2 seconds, and none with a 5xx error.
- Classification: system, non-functional (performance). Refines UR-1, UR-2. Source: S1-1, S1-11, F-1, F-12, CR-10.
- Rationale: "If a page takes more than two seconds, they leave" (S1-11), on a campaign day with about 20 people at once (F-12).
- Measure: the response time of each request, from sending it to the last byte, and the 95th percentile per endpoint.
- Conditions (team proposal): workload 20 virtual customers, each repeating "view the catalogue, then order 1 unit of a random product" with no pause, for 5 minutes after a 30-second warm-up. Data: 40 products (the store's size, F-1), each with a stock of 100,000, so no order fails for lack of stock. TEST-01 loads them into the test environment's fresh database before the run; the seed data isn't enough (6 products, 46 units in all, so almost every order would get 409 within seconds). Environment: the test environment, the **Deploy to test** runner with the app and PostgreSQL 17 in Docker Compose (`docs/ci.md`, "Test environment"); the load tool runs on the same machine, and the runner's type is recorded with the result.
- Priority: Should. Depends on: SR-1, SR-5. Status: Implemented: measured and met in TEST-01 on 2026-12-30. Version: 1.
- Verification: measurement in TEST-01, with `ResponseTimeCheck` ([how](ci.md#response-time-check-nfr-1), [result](test-report.md#nfr-1-response-time-on-the-busiest-day)). Known limitation: a shared CI runner is not the store's server, so the result shows the order of magnitude, not a promise for production.

**NFR-2 A new staff member finishes a first return.** A member of staff who has never used TechOne shall be able to approve a waiting return and record the item as received in good condition within 5 minutes, without help.
- Classification: system, non-functional (usability). Refines UR-6, UR-8. Source: S1-11, F-12, CR-11.
- Rationale: the store has three staff besides the owner (F-1) and new staff must be able to handle returns without training (S1-11).
- Measure: time from opening the staff sign-in page to seeing the return as Restocked; whether the person asked for help.
- Conditions (team proposal): participants are at least 2 people who haven't used TechOne's staff pages and didn't build them (for example classmates), each given a staff account and one Requested return. The task is given in one sentence ("approve the return of the 24-inch monitor and put it back in stock"); nobody explains the pages. Desktop browser, the app running locally from the README.
- Threshold: every participant finishes within 5 minutes without help.
- Priority: Should. Depends on: SR-15, SR-16, UI-02. Status: Implemented: measured on 2026-12-30 on the staff page (UI-02) and met ([result](test-report.md#nfr-2-a-new-staff-member-finishes-a-first-return)). Version: 1.
- Verification: usability check, with each participant's time recorded ([how and result](test-report.md#nfr-2-a-new-staff-member-finishes-a-first-return)). Known limitation: both participants are team members who know the return rules.

**NFR-3 No oversell under concurrent orders.** Over 100 repeated runs of two orders for the last unit of a product sent at the same time, exactly one order shall be created each time, the other shall get the insufficient-stock answer, and the available stock shall end at 0. No run may end with stock below 0 or with two orders.
- Classification: system, non-functional (reliability, data integrity), domain (inventory). Refines UR-2. Source: S2-2, S2-3, F-14, F-17, CR-13.
- Rationale: goal 1. A race shows up rarely, so one passing run proves little; many repeated runs without a failure are the evidence that two orders can't both take the last unit.
- Measure: per run, the number of orders created and the final stock; over all runs, the number of failed runs.
- Conditions (team proposal): the integration test against a real PostgreSQL 17 database in CI, both orders started together from separate threads, repeated 100 times in one test run.
- Threshold: 0 failed runs out of 100.
- Priority: Must. Depends on: SR-8. Status: Implemented (ORDER-02, #9): 0 failed runs out of 100 in CI. Version: 1.
- Verification: the integration test `LastUnitTest` (100 runs), on every PR and on `main` against the CI job's own PostgreSQL 17.

**NFR-4 Credentials and staff-only actions are protected.** No password shall be stored or kept in the repository in plain text: each password shall be stored as a PBKDF2-HMAC-SHA256 hash with at least 600,000 iterations and its own random salt of at least 16 bytes. Every staff-only endpoint shall answer 401 without a valid session and 403 to a customer.
- Classification: system, non-functional (security). Refines UR-6, SR-2. Source: team, risk R-08, USER-01 (architecture note D8).
- Rationale: goal 3 only holds if a customer can't act as staff, and a leaked password or hash in a public repository would let anyone sign in as staff.
- Measure: the stored hash format and its parameters; the share of staff-only endpoints with an automated test for the 401 and the 403 answer; plain passwords or hashes found in the repository.
- Conditions: the code on `main` and the seed data; the check is repeated for each new staff-only endpoint: changing stock (INVENTORY-01, `POST /stock/<id>/add` and `/subtract`), marking an order shipped or delivered (ORDER-03, `POST /orders/<id>/ship` and `/deliver`, PR #55), deciding a return (RETURN-03, `POST /returns/<id>/approve` and `/reject`), recording a returned item (RETURN-04, `POST /returns/<id>/record`) and the list of returns waiting for a decision (RETURN-05).
- Threshold: 600,000 iterations or more and 16-byte salts; 100% of staff-only endpoints tested for both answers; 0 real passwords or hashes in the repository. The placeholder `change-me` in `.env.example` and the README isn't a real password and doesn't count (risk R-08).
- Priority: Must. Depends on: SR-2. Status: Implemented for USER-01 (`PasswordHasherTest`, `StaffOnlyTest`), ORDER-03 (`OrderStepHandlerTest.onlyStaffMoveAnOrder`, `onlyStaffRecordADelivery`), RETURN-05 (`ReturnListsTest.onlyStaffSeeTheWaitingList`), INVENTORY-01 (`StockHandlerTest.onlyStaffChangeStock`), RETURN-03 (`ReturnDecisionHandlerTest.onlyStaffDecide`) and RETURN-04 (`RecordItemHandlerTest.onlyStaffRecordTheItem`); each staff-only card adds its endpoint's tests. TEST-01's `AccessProtectionTest` checks the stored hashes and every staff-only endpoint in the running app. Version: 1.
- Verification: test and review (the reviewer of every PR that touches seed data or configuration checks it, R-08).

## Organisational requirements

How the team builds and checks TechOne. These are not product behaviour. Each is set out in the [working agreement](working-agreement.md) or [`docs/ci.md`](ci.md), which stay the place where the rule is kept.

| ID | Statement | Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|---|---|---|---|---|---|---|---|---|---|
| OR-1 | Every change to `main` shall come through a pull request approved by another team member, with a comment saying what was checked (behaviour, requirements, tests or maintainability). | organisational | Assignment section 6; working agreement | A second person catches what the author misses (D-02 was found this way), and the comment shows what was checked. | Must | none | Implemented (`main` ruleset) | 1 | The `main` ruleset; PR history |
| OR-2 | Every pull request and every push to `main` shall be built and tested automatically; a pull request shall not be merged unless **Build and test** is green. | organisational | Assignment section 8; SETUP-02 | A broken build or a failing test never reaches `main`, so `main` always works. | Must | none | Implemented (SETUP-02) | 1 | `.github/workflows/ci.yml`, the ruleset, `docs/ci.md` |
| OR-3 | Every Feature card shall record at least one Red–Green–Refactor cycle, with the Red commit kept on a retained branch. | organisational | Assignment section 7; working agreement | The failing test written first shows the behaviour was missing, and keeps it covered afterwards. | Must | OR-2 | Implemented (working agreement) | 1 | `docs/tdd-log.md` |
| OR-4 | Every good build of `main` shall be packaged as a versioned image and deployed to the test environment, with a `/health` smoke test. | organisational | Assignment section 8; SETUP-04, SETUP-05 | Each `main` build is known to start and reach its database in a clean environment, not only on one laptop. | Must | OR-2 | Implemented (SETUP-04, SETUP-05) | 1 | The **Build image** and **Deploy to test** jobs |
| OR-5 | Each PR shall name the requirement IDs it implements once the baseline is tagged, and every requirement shall trace to its card and tests. | organisational | Assignment sections 3 and 4; PR template | Every requirement can be followed to the code and the tests that check it, and back. | Must | REQUIREMENTS-04 | Implemented (REQUIREMENTS-04, `docs/traceability.md`) | 1 | `docs/traceability.md` (REQUIREMENTS-04) |
| OR-6 | AI output used in the project shall be recorded each day, with what was checked or changed. | organisational | Assignment; working agreement | The assignment asks for it, and it shows what the team checked or changed in the AI output. | Must | none | Implemented (KANBAN-02) | 1 | `docs/ai-usage.md` |

## Form-based specifications

### FS-1 Request a return (SR-13)

Version 2 (CH-1): the window depends on the category of the line's product.

| Field | Value |
|---|---|
| Function | Request a return of one order line |
| Description | A customer asks to return one whole line of a delivered order. |
| Inputs | The customer's session; the order line's id |
| Source | The customer, through the API or the customer pages (UI-01) |
| Outputs | The new return request with status Requested and the time it was made; or a refusal with its reason |
| Destination | The customer; the list of returns waiting for a decision (SR-17) |
| Requires | The order and its delivery time (SR-11); the category of the line's product; the return requests for that line; the current time from the controlled clock (architecture note D3) |
| Pre-condition | The customer is signed in. |
| Action | Check, in this order: the line belongs to an order of this customer; the order is Delivered; the current store time is before midnight at the end of the line's last day after delivery: day 14, or day 30 for a laptop; the line has no return request in any status. If all hold, save a request with status Requested. If one fails, save nothing and answer with the first reason that failed (DT-1). |
| Post-condition | Accepted: exactly one return request exists for the line, status Requested, with its time and the customer as the user who made it (SR-17). Refused: nothing has changed. |
| Side effects | None on stock or on the order. |
| Errors (status codes are a team proposal) | Not signed in: 401. Staff account: 403. Not their order, or no such line: 404 (it doesn't say whether the line exists). Not delivered yet: 409 "The order isn't delivered yet". Window over: 409 "The return window ended on <date>". Already requested: 409 "This item already has a return request". |

### FS-2 Record a returned item (SR-16)

| Field | Value |
|---|---|
| Function | Record what happened to the item of an approved return |
| Description | A member of staff records the item as received in good condition, received damaged or incomplete, or never received. |
| Inputs | The staff member's session; the return's id; the outcome: GOOD, DAMAGED or NEVER_RECEIVED |
| Source | Staff, through the API or the staff pages (UI-02) |
| Outputs | The return with its new status; or a refusal with its reason |
| Destination | The staff member; the customer's view of the return (SR-18) |
| Requires | The return and its order line (product and quantity); the product's available stock |
| Pre-condition | The user is signed in as staff. The return is Approved. |
| Action | GOOD: in one transaction, add the line's quantity to the product's available stock and set the return to Restocked. DAMAGED or NEVER_RECEIVED: set the return to Closed with that outcome, stock unchanged. Save the change with the time and the staff member (SR-17). |
| Post-condition | GOOD: stock is higher by the line's quantity, once; the return is Restocked. DAMAGED, NEVER_RECEIVED: stock unchanged; the return is Closed and the customer sees why. |
| Side effects | GOOD changes the catalogue's stock (SR-1). |
| Errors (status codes are a team proposal) | Not signed in: 401. Customer: 403. Unknown return: 404. Return not Approved (Requested, Rejected, Restocked or Closed): 409, nothing changes, so a second GOOD never adds stock again. Unknown outcome: 400. |

## Decision table

### DT-1 Return eligibility (SR-13, FS-1)

Version 2 (CH-1): the last day depends on the category of the line's product.

Conditions are checked from top to bottom; "–" means the condition doesn't matter because an earlier one already decided. "Day" counts from the delivery day (day 0), store time. The line's last day is day 14, or day 30 when its product is a laptop, and it ends at midnight.

| Condition | R1 | R2 | R3 | R4 | R5 | R6 |
|---|---|---|---|---|---|---|
| The line belongs to the customer's own order | No | Yes | Yes | Yes | Yes | Yes |
| The order is Delivered | – | No | Yes | Yes | Yes | Yes |
| The request is on day 0 to the line's last day | – | – | No | Yes | Yes | Yes |
| The line already has a return request | – | – | – | Requested or Approved | Rejected, Restocked or Closed | None |
| **Outcome** | Refused, 404 | Refused, not delivered | Refused, window ended on the last day's date | Refused, already requested | Refused, already requested | **Accepted, Requested** |
| Source | ORDER-03, RETURN-01 | A-06, F-5 | A-01, A-09, F-22, CR-15, CH-1 | CR-2 | A-02, A-12, F-24 | CR-2, CR-6 |

Examples for R3 and R6 with a delivery on 1 March: 15 March at 23:59 is R6, 16 March at 00:00 is R3; for a laptop, 31 March at 23:59 is R6 and 1 April at 00:00 is R3. A request after the line's last day is refused even for staff: there is no override (S2-7).

## Assumptions

Where the client hasn't answered yet, or a value comes from the team, a requirement uses a numbered assumption (A-n) and names it in its Source. Each assumption's question, the value we use, the cards that depend on it and its status are in the [client log](client-log.md#assumptions). The rules depend most on A-01 (the 14-day window), A-02 and A-12 (one request per order line), A-05 (a return covers a whole line), A-06 (the window starts at delivery) and A-09 (store time).

## Candidates and what became of them

A candidate isn't a requirement until it is decided here (assignment section 3).

| Candidate | Decision | Requirement |
|---|---|---|
| CR-1 | Accepted, merged into the all-or-nothing rule | SR-6 |
| CR-2 | Accepted; "a line with an earlier rejected request" widened to any earlier request by A-12 (S2-9) | SR-13, DT-1 |
| CR-3 | Accepted | SR-15 |
| CR-4 | Accepted, split into the public catalogue and "only customers order" | SR-1, SR-3 |
| CR-5 | Accepted | SR-6 |
| CR-6 | Accepted | SR-13, DT-1 |
| CR-7 | Accepted | SR-15, SR-17 |
| CR-8 | Accepted | SR-16 |
| CR-9 | Accepted | SR-16 |
| CR-10 | Accepted with measurement conditions | NFR-1 |
| CR-11 | Accepted with participants and a task | NFR-2 |
| CR-12 | Accepted, deferred (K-3), then built after the baseline (CH-2, UI-01) | SR-7 |
| CR-13 | Accepted | SR-8, NFR-3 |
| CR-14 | Accepted as Should | SR-14 |
| CR-15 | Accepted, merged into the return rule | SR-13 |
| CR-16 | Accepted as Should | SR-18 |
| CR-17 | Accepted as Should, merged into what the customer sees | SR-18 |
| CR-18 | Staff see the orders waiting to be shipped (SRS review, issue O1). Accepted, deferred to a later version | none yet |
| CR-19 | Staff see the approved returns with their approval date, to find a parcel and count BR-1's 14 days (SRS review, issue O2). Accepted, deferred to a later version | none yet |
| CR-20 | The owner sees who decided each return and when, without opening the database (SRS review, issue O3; S1-9). Accepted, deferred to a later version | none yet |

## Conflicts, ambiguities and how they were resolved

| ID | Conflict or ambiguity | Resolution | Decided by | Requirements |
|---|---|---|---|---|
| K-1 | The owner wanted an optional return reason (S2-5) and to refuse a return when the customer says they broke the item (S2-6). Without a reason field the refusal is impossible. | Follow-up question S2-10: no reason field; the item's condition is judged once, when the parcel is opened. The reason field is deferred. | Store owner (simulated), 2026-12-19 | SR-13, SR-16 |
| K-2 | INVENTORY-01 sets stock to a new total, but the owner subtracts what was sold (S2-4, corrected 2026-12-20). A new total typed by staff can overwrite an order placed at the same moment and oversell. | Staff add or subtract an amount, in one conditional UPDATE that never takes stock below 0. This follows the owner's own way of working and removes the oversell. No "set a new total" in this version. | Kerem, REQUIREMENTS-02, from the owner's answer in S2-4; the client agreed on 2026-12-27. Gökhan, who has INVENTORY-01, confirmed it on 2026-12-28 (review of PR #56). | SR-9, SR-10; INVENTORY-01 |
| K-3 | The owner wants a refused order to name each short product and how many are left (CR-12), but ORDER-01 (Done) names only the first one, by id. | Deferred to a later version: the customer pages are deferred, and the rules come first (S1-12). CR-12 was the backup for the change to an implemented rule, in case RETURN-06 didn't fit before the delivery. Version 2 (CH-2): the owner asked for it again once the rules were built (2026-12-30), so the answer now names every short product with how many are left. | Client (Beytullah in role), 2026-12-27 | SR-7 |
| K-4 | The owner wants strict return limits; customers want generous ones (stakeholder conflict, [client.md](client.md)). | The owner sets the rules: 14 days with no exceptions (S2-7); since CH-1 (version 2), 30 days for a laptop, still with no exceptions. To be fair to customers, they see the last return day on every line of a delivered order (CR-14) and the reason for any refusal. | Store owner (simulated), S2-7, S2-8 | SR-13, SR-14, SR-18 |
| K-5 | After S2-10, it isn't clear when staff would reject a Requested return at all: the other refusal cases are blocked by the system (F-21), yet RETURN-03 and F-7 expect rejections with a reason. | Keep the rejection with a required reason (SR-15), because the owner wants every refusal to have one. When staff use it was new assumption A-13. The owner answered it on 2026-12-29: only when the customer says the request was a mistake (BR-3). | Kerem, REQUIREMENTS-02; the client (Gökhan Koray in role), 2026-12-29 | SR-15, BR-3 |
| K-6 | F-24's staff rule (wait 14 days after approval before closing as never received) has no place yet. | Written down as a rule for staff (BR-1), not enforced by the system, as the owner asked. The approval date is saved (SR-17) and shown in the customer's list; staff can't list approved returns in this version (CR-19, deferred), so they keep track of them outside TechOne. | Kerem, REQUIREMENTS-02, from S2-9 | SR-16, BR-1 |

**New assumption A-13** (in the [client log](client-log.md#assumptions)): staff reject a Requested return only in cases the system can't check, such as a request the owner knows is a mistake, and always with a reason the customer sees. Cards: RETURN-03. If the answer is different: if staff never reject, the Rejected status and RETURN-03's rejection criteria can go; the state diagram changes. Answered on 2026-12-29: only the customer's own mistake counts (BR-3). The Rejected status and the criteria stay.

## Dependencies

- The order chain: SR-3 → SR-4 → SR-5 → SR-6 → SR-7, with SR-8 and SR-10 keeping stock correct when things happen at once.
- Returns need delivery: SR-11 (ORDER-03) → SR-13 (RETURN-01) → SR-17 (RETURN-05) → SR-15 (RETURN-03) → SR-16 (RETURN-04), the order of the critical path in the [dependency map](dependency-map.md). The status rules (SR-17) come first, so the decisions and the restock use them.
- The pages (UR-8): the customer page (UI-01) shows SR-7, SR-14 and SR-18 from the API. The staff page (UI-02) uses SR-9, SR-11 and SR-15 to SR-17, and NFR-2 needs it. Both were deferred on 2026-12-27 and came back with CH-3.
- NFR-1 needs the test environment (SETUP-05, done); NFR-3 needs ORDER-02's integration test, and TEST-01 needs both.
- RETURN-06, the change challenge, changed UR-5, UR-7, SR-13, SR-14, FS-1, DT-1 and K-4 for laptops after the baseline was tagged (CH-1): UR-5 had one rule for everyone, and SR-14 gave one last return day per order, which no longer works when an order has products from two categories. It needed RETURN-01 and REQUIREMENTS-04.

## Cards updated by this baseline

The working agreement asks that a card's criteria change with a comment saying what changed and why. On 2026-12-28, before PR #56 was merged, the "Done when" lists below were edited on the board, each with a comment that links this file and the source. UI-01 and UI-02 aren't changed: they are deferred ([scope](scope.md#deferred-features)).

| Card | Change | Requirements | Source |
|---|---|---|---|
| INVENTORY-01 (#7) | Staff add or subtract an amount instead of setting a total; a subtraction below 0 is rejected; the change is one conditional UPDATE | SR-9, SR-10, NFR-4 | S2-4, K-2 |
| RETURN-01 (#11) | Day 14 ends at midnight store time (15 March 23:59 accepted, 16 March 00:00 rejected); no user can accept a request outside the window; the API gives each delivered order's last return day | SR-13, SR-14 | A-09, CR-14, CR-15 |
| ORDER-02 (#9) | "The test passes reliably over repeated runs" gets its value: 100 runs in one test run, 0 failures | SR-8, NFR-3 | CR-13, R2-4 |
| RETURN-05 (#15) | What the customer sees on a return: dates of every change, the rejection reason, what to do after approval, the reason it was closed; not who decided | SR-17, SR-18 | CR-16, CR-17 |

After the baseline, CH-1 revised RETURN-01's last criterion: the API gives each line of a delivered order its own last return day, no longer one per order. RETURN-01 is Done, so its list isn't edited; a comment on the card links CH-1, and the original and revised criteria are in the [change log](change-log.md#ch-1-in-detail).

## Change history

**Before the baseline**, the requirements changed with the cards, as the working agreement says. Those changes are in the version history below and in the card comments.

**From the baseline on** (`requirements-baseline-1`), every change is a row in the [change log](change-log.md), with its request ID, requester, reason, affected requirements, impact, decision and status, and the requirement's own version goes up by one. The [traceability matrix](traceability.md) and this file change in the same pull request. The first change, CH-1, is the change challenge: 30 days for laptops (RETURN-06).

### CH-1: version 1 and version 2

What CH-1 changed in each requirement. The reason, the decision and the tests are in the [change log](change-log.md#ch-1-in-detail).

| Requirement | Version 1 (baseline) | Version 2 (CH-1) |
|---|---|---|
| UR-5 | return an item within 14 days, with the same rule for everyone | within 14 days, or 30 days for a laptop, with the same rules for everyone |
| UR-7 | until when an item can still be returned | until when each item can still be returned |
| SR-13 | until midnight at the end of day 14 | until midnight at the end of day 14, or day 30 when the line's product is a laptop |
| SR-14 | for each delivered order, the last day a return can be requested | for each line of a delivered order, its last day |
| FS-1 | the current store time is before midnight at the end of day 14 | before midnight at the end of the line's last day: day 14, or day 30 for a laptop; requires the product's category |
| DT-1 | the request is on day 0 to 14; refused with day 14's date | on day 0 to the line's last day; refused with the last day's date |
| K-4 | 14 days with no exceptions; the last return day on every delivered order | 30 days for a laptop as well, still with no exceptions; the last return day on every line |

### CH-2: version 1 and version 2

What CH-2 changed. The reason, the decision and the tests are in the [change log](change-log.md#ch-2-in-detail).

| Requirement | Version 1 (baseline) | Version 2 (CH-2) |
|---|---|---|
| SR-7 | Deferred; in this version the answer names only the first short product, by id | Implemented in the API: the answer lists every short product once, with its id, name and the stock it had before the order; a product that doesn't exist has no name and stock 0 |
| K-3 | CR-12 deferred; ORDER-01 names only the first short product | the owner asked for CR-12 again, and it is built (UI-01) |

### Version history

| Version | Date | Change |
|---|---|---|
| 1 | 2026-12-27 | First version: UR-1 to UR-8, SR-1 to SR-18, NFR-1 to NFR-4, OR-1 to OR-6, FS-1, FS-2, DT-1, the candidates, conflicts K-1 to K-6 and the card changes (REQUIREMENTS-02). Priorities and team proposals agreed with the client on 2026-12-27; the pages and CR-12 deferred. UR-4, SR-11 and SR-12 marked Implemented after ORDER-03 merged (review of PR #56); UR-5, SR-13 and SR-14 after RETURN-01, UR-7, SR-17 and SR-18 after RETURN-05, UR-2, SR-8 and NFR-3 after ORDER-02, UR-3, SR-9 and SR-10 after INVENTORY-01, and SR-15 after RETURN-03 (2026-12-29). INVENTORY-01 also added to SR-9 what happens to an addition that is too large to store, and RETURN-03 added SR-15's status codes and BR-3 (A-13) |
| 2 | 2026-12-29 | REQUIREMENTS-04: `requirements.md` becomes this SRS. New sections: introduction, scope, stakeholders, glossary, interfaces, models, assumptions and change history; no requirement's rule changed, so each is still version 1. The baseline is reviewed by the client role-player, not from outside the team. After the client role-player's review ([review record](srs-review.md)): the user requirements' lists of system requirements agree with the Refines lines, errors for SR-11, SR-12, SR-17 and SR-18, one term "out of stock", BR-4, BR-1 and K-6 corrected, CR-18 to CR-20 deferred, RETURN-06's impact on UR-5 and SR-14 |
| 3 | 2026-12-29 | RETURN-04: UR-6 and SR-16 marked Implemented; the new tests added to SR-10, SR-15, SR-16 and NFR-4. No requirement changed, so each is still version 1 and the change log has no row for it |
| 4 | 2026-12-29 | TEST-01: links to the [test report](test-report.md) with the results of the NFR checks; `AccessProtectionTest` added to NFR-4. No requirement changed, so each is still version 1 and the change log has no row for it |
| 5 | 2026-12-30 | TEST-01: NFR-1 is measured and met, so its status is Implemented. No requirement changed, so each is still version 1 |
| 6 | 2026-12-30 | RETURN-06, change [CH-1](change-log.md): a laptop can be returned until the end of day 30, everything else until day 14, and the last return day belongs to each order line. UR-5, UR-7, SR-13, SR-14, FS-1, DT-1 and K-4 are version 2; the introduction and the glossary's "Return window" and "Last return day" follow. Version 1 of each is [kept above](#ch-1-version-1-and-version-2). After the review of PR #66: DT-1's example says "after the line's last day" instead of "day 15", and K-3 no longer names CR-12 as RETURN-06's backup |
| 7 | 2026-12-30 | UI-01, change [CH-2](change-log.md): a refused order names every short product with how many are left (CR-12). SR-7 and K-3 are version 2; SR-6, UR-2 and CR-12 name the change. Version 1 is [kept above](#ch-2-version-1-and-version-2). After the review of PR #68: a product on two lines is listed once, with the stock it had before the order |
| 8 | 2026-12-30 | UI-01, change [CH-3](change-log.md): the customer pages exist, so UR-8 is partly implemented and SR-7, SR-14 and SR-18 are shown on a page; NFR-2 is agreed and waits for the staff pages (UI-02). No requirement's text changed, so each keeps its version |
| 9 | 2026-12-30 | UI-02, change [CH-3](change-log.md): the staff page exists, so UR-8 is implemented, and NFR-2 is measured and met. UR-7 is implemented on the customer page too; its status still said the pages were deferred. No requirement's text changed, so each keeps its version |
