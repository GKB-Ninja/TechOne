# Review of the SRS before the first baseline

Card: REQUIREMENTS-04 (#34). 2026-12-29.

The independent requirements review that assignment sections 2 and 3 ask for, of [`docs/srs.md`](srs.md) at commit fdeb3d1 on PR #62.

| | |
|---|---|
| Reviewer | Gökhan Koray Bülbül, in role as the store's owner (the client role-player), as the [proposal](proposal.md#feedback-and-independent-review) plans. He is also a member of the team; the instructor allowed a team member in the client role on 2026-12-09 ([scope.md](scope.md#instructor-decisions-that-affect-the-scope)). |
| Author of the SRS | Kerem Özakça |
| How | In writing, on PR #62: a review in role against the seven criteria and seven questions on the decisions the SRS rests on, and a separate code-review of the PR as a team member |
| Criteria | validity, consistency, completeness, realism, verifiability, comprehensibility, traceability |
| Result | The owner accepts the SRS as the baseline once issues O2 and O4 to O7 are fixed in the text and the views in O1 to O3 are listed as deferred. All of that is done in PR #62 before the tag. |

## Result per criterion

| Criterion | What the owner found |
|---|---|
| Validity | The rules are the ones he gave. O3 is something he asked for and can't see yet. |
| Consistency | O2, O5 |
| Completeness | O1, O2, O4 |
| Realism | No issue: the pages, and the check that needs them, are marked Deferred. |
| Verifiability | O6 |
| Comprehensibility | O5 |
| Traceability | O7. Each requirement names its source. |

## Issues found by the owner, and what we decided

| # | Requirements | Criterion | Issue | The owner wants | Decision | Done in |
|---|---|---|---|---|---|---|
| O1 | SR-11, SR-12 | Completeness | Staff mark orders Shipped, but nothing lets them see which orders are waiting; only customers have an order list. | Staff can see the orders to ship. It can wait, as a deferred feature. | Accepted, deferred as CR-18. | SRS candidates; `scope.md` deferred features (version 12); `proposal.md` (version 9) |
| O2 | SR-16, SR-17, BR-1, K-6 | Consistency, completeness | K-6 said "the API gives the approval date, so staff can apply it". Only the customer's list gives it; staff see only Requested returns, so they can't look up an approved one when the parcel arrives, or count BR-1's 14 days. | Staff can see approved returns with the approval date. It can wait, but correct BR-1 and K-6 now. | Accepted: BR-1 and K-6 corrected; the view deferred as CR-19. | SRS BR-1, K-6, candidates; `scope.md` |
| O3 | SR-17, SR-18 | Validity | The owner wanted a name and a time next to every decision (S1-9). They are saved, but nobody can see who decided without opening the database. | Fine for this version, listed as deferred. | Accepted, deferred as CR-20. | SRS candidates; `scope.md` |
| O4 | rules for staff | Completeness | Refunds are done by hand for now (S2-5), but the SRS never said so. | A rule for staff. | Accepted: BR-4. | SRS "Rules for staff", traceability |
| O5 | UR-1, SR-1, glossary | Consistency, comprehensibility | SR-1 said "out of stock", UR-1 and the glossary "sold out"; "available stock" left out the changes staff make (SR-9). | One term and a complete definition. | Accepted: "out of stock", as in SR-1 and the code (`outOfStock`); "available stock" names SR-9. | SRS UR-1, glossary |
| O6 | SR-11, SR-12, SR-17, SR-18 | Verifiability | "Interfaces" says the error codes are in the requirements, but these four had none. | What the user gets when a step or a list is refused. | Accepted: an Errors line for each, as in the code and the README. | SRS |
| O7 | UR-1, UR-2, UR-3, UR-5, UR-6, UR-8 | Traceability | The user requirements' lists of system requirements didn't match the "Refines" lines: NFR-1 (UR-1, UR-2), SR-10 (UR-2), SR-2 (UR-3, UR-6), SR-17, NFR-2 and NFR-4 (UR-6), SR-7 (UR-8) were missing, and UR-5 listed SR-14, which only refines UR-7. | Both directions agree. | Accepted: both directions agree, in the SRS and the traceability matrix. | SRS user requirements; `traceability.md` |

## The owner's answers to the questions

| # | Question, in short | Answer | What follows |
|---|---|---|---|
| Q1 | Delivered on 1 March at 22:30 store time: a return until the end of 15 March, refused at 00:00 on 16 March? | Yes (S1-6). | SR-13 and A-01, A-09 stand. |
| Q2 | One return request per order line, ever? | Yes, whatever its result (S1-7, S2-9). | SR-13, DT-1 R4 and R5, A-02, A-12 stand. |
| Q3 | A return covers a whole order line? | Yes, for this version; single units later (S1-8). | A-05 stands; partial-line returns stay a deferred feature. |
| Q4 | Who decided is saved but not shown to the owner: enough? | Enough for this version, if listed as deferred. | CR-20 (O3). |
| Q5 | No pages, CR-12 deferred, NFR-2 not measurable: accepted? | Yes to all three (S1-12, R2-3). NFR-2's five-minute goal stays and is checked once the staff pages exist. | UR-8, SR-7, NFR-2 stay deferred, unchanged. |
| Q6 | BR-1 to BR-3 are applied by staff, not by the system? | Yes (S2-9). For BR-1 staff also need O2. | BR-1 corrected (O2). |
| Q7 | NFR-1 measured on a shared CI machine? | Yes, if the result says so. | NFR-1's verification already states it; TEST-01 writes it with the result. |

## Points from the code-review of the PR

Gökhan's review as a team member (changes requested at fdeb3d1), and what was changed:

| # | Point | Done |
|---|---|---|
| R1 | Add this review record, link it from the SRS and the README, and change the SRS status before the tag; the tag is on the reviewed version with its fixes. | This file; the SRS status and "Baseline" paragraph; README |
| R2 | The class diagram still had `ReturnRequest.reason`, `decidedAt`, `decisionNote`, "decided by" and `Order.placedAt`; the reason belongs on `ReturnStatusChange`. | Class diagram; architecture note |
| R3 | Sequence diagram 1 committed before `charge` and `markPaid`; the code and D10 do all of it in one transaction. | Sequence diagram 1; architecture note |
| R4 | The use case diagram had no "Mark order shipped" for staff, and "Deliver order" wasn't linked to staff (SR-11). | Use case diagram |
| R5 | The architecture note's "Responsibilities" still said the overview would change "at its next update". | Architecture note |
| R6 | RETURN-06's impact named only SR-13 and DT-1; it also affects UR-5 and SR-14. | SRS "Dependencies", change log |
| R7 | The introduction should say that the reviewer is a team member, and link the instructor's decision. | SRS introduction |
| R8 | "Cards updated by this baseline" said the cards are edited "before merging"; that was done on 2026-12-28. | SRS |
| R9 | The traceability matrix gave no card or status for OR-1 to OR-6. | `traceability.md` |

Gökhan's second review (changes requested at 2a8b54e) found O1 to O7 and R1 to R9 fixed, and four small points: OR-5's status differed between the SRS and the matrix; OR-1 and OR-3 come with KANBAN-03 (#30); `proposal.md`'s deferred list was missing CR-18 to CR-20; a full stop in the SRS version history. All four are fixed.

## What the review didn't change

No requirement's rule changed: every fix is in wording (UR-1 now says "out of stock"), traceability, errors that the code already gives, or deferred views. So each requirement is still version 1 at the baseline. The first change after the baseline goes through the [change log](change-log.md).
