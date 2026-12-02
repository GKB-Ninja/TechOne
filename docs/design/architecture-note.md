# DESIGN-01 Architecture note

Card: DESIGN-01. Status: v1, draft for team review.

## Diagrams and cards

| Page | Diagram | Cards |
|---|---|---|
| 1 | Use case | all product cards |
| 2 | Class | ORDER-01 to ORDER-03, RETURN-01 to RETURN-05 |
| 3 | Sequence: place order, insufficient stock path | ORDER-01, ORDER-02, ORDER-03 |
| 4 | Sequence: request return, repeated request and deadline paths | RETURN-01, RETURN-02 |
| 5 | State: ReturnRequest | RETURN-01 to RETURN-05 |
| 6 | Architecture overview | all |

Card IDs will be replaced with requirement IDs after REQUIREMENTS-02.

## Diagrams

### Use case
![Use case diagram](use-case.png)

### Class
![Class diagram](class.png)

### Sequence: place order
![Sequence diagram, place order](sequence-place-order.png)

### Sequence: request return
![Sequence diagram, request return](sequence-request-return.png)

### State: ReturnRequest
![State diagram, ReturnRequest](state-return-request.png)

### Architecture overview
![Architecture overview](architecture.png)

The source of all six diagrams is `DESIGN-01-diagrams.drawio`. Edit that file, then export the PNG files again.

## Responsibilities

| Layer | Responsibility |
|---|---|
| HTTP handlers | Read the request, call one service method, return a status code and JSON. No business rules. |
| Services | Stock, return eligibility, staff authorization, state changes. Tested without HTTP or a database. |
| Repositories | SQL and transactions on PostgreSQL. |

Services use three interfaces: `PaymentGateway`, `DeliveryGateway` and `Clock`. Payment and delivery have simulated implementations.

## Decisions

**D1. Stock is reserved with one conditional UPDATE.**
The UPDATE only lowers the stock when enough stock is left. If no row changes, the order fails and the transaction is rolled back. Two orders for the last item cannot both succeed.
Trade-off: this test needs a real database, so it is an integration test.

**D2. Business rules live in services, handlers stay thin.**
Rules can be tested with TDD without starting a server. A new endpoint cannot skip the staff check.
Trade-off: more classes.

**D3. Time comes from an injected Clock.**
Day 14 and day 15 can be tested with a fixed clock.

**D4. One 14-day return rule in v1.**
Different rules per category come with the change challenge in week 3. Then a `ReturnPolicy` linked to `Category` is added, and pages 2, 4 and 5 are updated.
Trade-off: a small refactor later instead of an unused structure now.

**D5. Unique constraint on the order line in the return table.**
If two return requests for the same item arrive at the same time, only one is saved.

## Open questions

Each answer must come from the client or the instructor. Until then, the v1 assumption is used.

| ID | Question | v1 assumption |
|---|---|---|
| Q1 | Is day 14 still allowed, and how are days counted? | Allowed up to 14 full days after delivery |
| Q2 | After a rejection, can the customer request again for the same item? | No |
| Q3 | Can every staff account approve and restock? | Yes |
| Q4 | If payment fails, is the order cancelled and the stock released? | Payment always succeeds |
| Q5 | Can part of an order line be returned? | No, the whole line |
| Q6 | When does an order become DELIVERED? | The simulated delivery service sets it |
| Q7 | Can visitors browse the catalogue without logging in? | Yes |
| Q8 | Who decides that a returned item is fit for stock? | Staff, when restocking |

## Change history

| Version | Date | Change |
|---|---|---|
| v1 | 2026-12-02 | First version of all six pages |
