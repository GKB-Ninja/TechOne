# Scenarios

Card: REQUIREMENTS-03 (#19). Version 7, 2026-12-30.

Detailed scenarios from the client sessions. Each one gives the initial state, the normal flow, the exceptions, concurrent activity where it matters, and the final state. They use the seed products and accounts, and the dates are examples. REQUIREMENTS-02 turned them into requirements ([srs.md](srs.md)), and since TEST-01 each one is an acceptance test that runs in CI ([test report](test-report.md#acceptance-scenarios)). Their sources are the findings in the [client log](client-log.md).

## SC-1 Two customers order the last item

Source: S2-2, S2-3 (F-14, F-17); CR-5, CR-13. Cards: ORDER-01, ORDER-02. Acceptance test: AT-6.

**Initial state**
- The 27-inch monitor has an available stock of 1.
- customer1 and customer2 are signed in. Both see the monitor in the catalogue with stock 1.

**Normal flow**
1. customer1 orders 1 monitor. customer2 orders 1 monitor at the same moment.
2. The system processes customer1's order first. It takes the monitor out of stock (1 → 0) and creates the order. Placing an order also pays it, so its status is Paid (SR-11, ORDER-03).
3. The system processes customer2's order. There is no stock left, so it rejects the whole order and creates nothing.
4. customer2 sees that the order was not created, which product is sold out and that nothing was taken. The answer names the product and how many are left, 0 (SR-7, change CH-2). They may order again without it.
5. The catalogue shows the monitor as out of stock for everyone.

**Exceptions**
- customer2's order also had a USB-C cable: the cable is not ordered either, because there are no part-orders (CR-5).
- Which order is "first" is the one the system processes first, not the one clicked first (S2-3).

**Concurrent activity**
- The two orders run at the same time. Exactly one of them gets the monitor; the stock never goes below 0 and the monitor is never sold twice. ORDER-02's `LastUnitTest` shows this against a real database, 100 times in each CI run.
- A counter sale at the same time: staff subtract what was sold (S2-4), in one conditional UPDATE like the order's, so neither change overwrites the other and the stock never goes below 0 ([srs.md](srs.md), K-2, SR-10; INVENTORY-01).

**Final state**
- One order (customer1) with status Paid and one line for the monitor. Stock 0, shown as out of stock.
- No order for customer2, and no stock change from it.

## SC-2 An order with a short product

Source: S1-3, S2-1, S2-3 (F-3, F-14, F-15); CR-5, CR-12. Cards: ORDER-01, UI-01. Acceptance test: AT-5.

**Initial state**
- Mechanical keyboard: stock 8. Wireless mouse: stock 0 (shown as out of stock). USB-C cable: stock 25.
- customer1 is signed in.

**Normal flow**
1. customer1 orders 2 keyboards and 1 wireless mouse in one order.
2. The system checks every line in one transaction. The mouse is short.
3. The system rejects the whole order: no order is created and no stock changes; the keyboards stay at 8.
4. customer1 sees which product is short: the answer names it ("Wireless mouse") and how many are left (0) ([srs.md](srs.md), SR-7, change CH-2).
5. customer1 orders again without the mouse: 2 keyboards. The order is created, and the keyboards go from 8 to 6.

**Exceptions**
- A quantity of 0 or less, or an empty order, is rejected before any stock is touched (ORDER-01).
- A staff account can't order and gets a refusal (S2-4, CR-4).

**Concurrent activity**
- If another order takes the last keyboards while this order runs, this order is rejected whole, as in SC-1.

**Final state**
- After step 3: no order, all stock unchanged.
- After step 5: one order with one line (2 keyboards), keyboard stock 6, mouse and cable unchanged.

## SC-3 A return requested after the window

Source: S1-6, S2-7, S2-8, S2-9 (F-6, F-22, F-23, F-24); A-01, A-09, A-12; CR-6, CR-14, CR-15. Cards: RETURN-01, RETURN-05. Acceptance test: AT-4.

**Initial state**
- customer1's order with one 24-inch monitor was delivered on 1 March (day 0), Turkey time.
- The API gives the monitor's line its last return day, 15 March (SR-14, CR-14). Since change CH-1 the day is on each line, because a laptop in the same order would have 31 March. The customer's order page shows it on the line (UI-01).
- The monitor has no return request yet.

**Normal flow**
1. On 16 March customer1 opens the delivered order and asks to return the monitor, boxed and undamaged.
2. The system checks the window: day 14 ended at midnight at the end of 15 March, store time. 16 March is outside it.
3. The system rejects the request and creates no return. The customer sees why: "The return window ended on 15 March".
4. There is no way for staff to accept it anyway (S2-7, CR-15).

**Exceptions**
- The same request at 23:30 on 15 March is in time: a return is created with status Requested (S1-6, A-09).
- The monitor already had a request (approved, rejected or closed as never received): any new request is rejected, inside or outside the window (A-02, A-12, S2-9).
- The order is someone else's, or not delivered yet: the request is rejected.
- The item's condition is not checked at the request; it is checked when the parcel is opened (S2-10).

**Concurrent activity**
- None that changes the result: the window depends only on the delivery date and the time of the request.

**Final state**
- No return request for the monitor. The order stays Delivered and stock doesn't change. The API gives the day the window ended, 15 March (SR-14).

## Version history

| Version | Date | Change |
|---|---|---|
| 1 | 2026-12-19 | First version: SC-1 to SC-3 from session 2 (REQUIREMENTS-03) |
| 2 | 2026-12-27 | SC-1 and SC-2: CR-12 is deferred, so they say what the customer sees in this version. SC-1: the counter sale is settled by K-2, and a placed order is Paid. SC-3: the API gives the last return day, because the order page is deferred (REQUIREMENTS-02, review of PR #56) |
| 3 | 2026-12-29 | SC-1 names ORDER-02's test (ORDER-02) |
| 4 | 2026-12-29 | Each scenario names its acceptance test (TEST-01) |
| 5 | 2026-12-30 | SC-3: the last return day is on the monitor's line, change CH-1 (RETURN-06). A monitor keeps 14 days, so the scenario stays valid |
| 6 | 2026-12-30 | SC-1 and SC-2: the refusal names the short product and how many are left, change CH-2 (UI-01) |
| 7 | 2026-12-30 | SC-3: the order page shows the line's last return day (UI-01, change CH-3) |
