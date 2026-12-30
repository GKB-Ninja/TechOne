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
| CH-1 | 2026-12-29 | Gökhan Koray Bülbül, in role as the store's owner (simulated client), on [RETURN-06 (#36)](https://github.com/GKB-Ninja/TechOne/issues/36#issuecomment-8188974641); record in the [client log](client-log.md#change-request-during-return-06-a-longer-return-window-for-laptops) | A laptop is the most expensive item the store sells and can't be tried before an online purchase; two weeks is short to find out whether it suits the customer's work, and the owner would rather give more time than lose the sale. This is the topic's change challenge (assignment section 13), from a simulated owner. It changes what the owner said in S2-7 ("14 days is 14 days for everyone"); the rest of S2-7 stays: one rule for every customer, with no override. | UR-5, UR-7, SR-13, SR-14, FS-1, DT-1, K-4 | **Rule:** a return can be requested until the end of day 30 for a line whose product is a Laptop, and day 14 for every other category; counted as now (day 0 is the delivery day, store time). It applies to every request after the change, whenever the order was delivered, also to a line whose earlier late request was refused (that request saved nothing). One request per line, whole lines, staff decisions, restocking and BR-1 don't change. **Code:** the window depends on the line's category (`ReturnEligibility`, with a `ReturnPolicy` for the category as architecture note D4 planned); the line is read with its category; `GET /orders` gives `lastReturnDay` on each line instead of each order, an API change. **Tests:** `OrderHandlerTest.deliveredOrderGivesItsLastReturnDay` is replaced by a per-line test; new boundary tests for a laptop (day 30 accepted, day 31 refused) and for an order with a laptop and an accessory; the 14-day tests stay, for the other categories, and so does acceptance test AT-4 (SC-3, an accessory); acceptance test AT-1 reads `lastReturnDay` on the line instead of the order; the full suite is run after the change. **Docs:** the SRS (the requirements above, the introduction and the glossary's "Return window" and "Last return day"), the traceability matrix, the test report, `client.md` goal 2, `scope.md` capability 4 and its paragraph on the v1 assumptions, architecture note D4 and Q1 and diagram pages 2, 4 and 5, the README, `scenarios.md` SC-3 (its initial state names the order's last return day, which now belongs to the line), and A-01 in the client log (the original answers stay, with a note that CH-1 changes them for laptops). Scenario SC-3 (a monitor) stays valid. **Risk:** clients that read `lastReturnDay` on the order must read it on the line. | **Accepted** by the store owner (Gökhan Koray Bülbül, in role), 2026-12-30, [on PR #66](https://github.com/GKB-Ninja/TechOne/pull/66#issuecomment-8204980746), including that `lastReturnDay` moves from the order to its lines | Accepted; built in RETURN-06 (PR #66) |
