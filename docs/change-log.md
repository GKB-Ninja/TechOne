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

No changes yet: the baseline isn't tagged. The first planned change is the topic's change challenge, a different return rule for one product category (RETURN-06, #36), which changes the implemented rule in UR-5, SR-13, SR-14 and DT-1 (one last return day per order no longer works when an order has products from two categories). If it doesn't fit before the delivery, CR-12 (SR-7) is the backup ([SRS, Dependencies](srs.md#dependencies)).
