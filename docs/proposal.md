# Project proposal: TechOne

Card: SCOPE-01 (#26). Version 12, 2026-12-30.

Assignment asks each team to submit a concise proposal for scope approval. When the instructor replies, we record it in [scope.md](scope.md#instructor-decisions-that-affect-the-scope) and keep a copy of the messages in `docs/evidence/instructor/`. To keep this file short, the details live in the linked documents.

Topic: Online Technology Store (assignment section 13, topic 14).

## Team and method

| Member | Student number | GitHub |
|---|---|---|
| Beytullah Arslan | 240315007 | `beytullaharslannn` |
| Gökhan Koray Bülbül | 240315006 | `GKB-Ninja` |
| Kerem Özakça | 220315059 | `keremmozakca` |

We registered the topic, method and members in the course's project list, an Excel file shared shortly after the project was introduced: "Online Technology Store", Kanban, with the three members above. The list uses the topic name; TechOne is our name for the product.

**Method: Kanban.** The course allows Kanban for 3–5 students, Scrum for 5–7 and XP for 4–6, so with three members Kanban is the method that fits. Its flow measures also show us where work waits: the Week 3 notes found requirements cards sitting in Ready while design and catalogue cards aged. Inside Kanban we use XP engineering practices: TDD on every Feature card, CI on every pull request, and pairing when it helps. Board columns, WIP limits, policies and the Definition of Done are in the [working agreement](working-agreement.md).

Kanban has no fixed roles. Every member does requirements work, tests, implementation and reviews (assignment section 6). Members also take turns playing the client.

## Client

A small technology retailer selling a small range of products, such as laptops, displays and accessories. The client is simulated: no real company is behind it. Team members take turns playing the retailer's owner (Kerem Özakça in session 1 and the question during ORDER-01, Gökhan Koray Bülbül in session 2, the question during RETURN-03 and the review of the SRS in REQUIREMENTS-04, Beytullah Arslan in the question round during REQUIREMENTS-02). On 2026-12-09 the instructor told us in person that a team member may play the client ([scope.md, Instructor decisions](scope.md#instructor-decisions-that-affect-the-scope)). REQUIREMENTS-01 (#4) records the full client profile in `docs/client.md`.

## Problem and expected value

**Problem.** Stock is limited, and two customers ordering the last unit at the same moment can both succeed. Returns need one clear rule with a time limit, applied the same way every time. Only staff should decide returns and put items back in stock, and a damaged item must never go back on sale. ([scope.md, Problem](scope.md#problem))

**Expected value.**

- The owner never sells stock the store doesn't have, and every return follows the same rule.
- Customers can see whether, and until when, an item can be returned, and can follow their order and return status.
- Staff have one list of returns waiting for a decision, and stock is corrected exactly once for each return.

## System boundary

Inside: products and stock, accounts and roles, orders and their statuses, return requests with decisions, restocking and status history, the business rules, and minimal browser pages (deferred on 2026-12-27, back on 2026-12-30). Outside: customers and staff (using the pages or the JSON API), the store owner, and the payment and delivery services, which are simulated inside the app so no real outside system is called. Full boundary and interface table: [scope.md](scope.md#system-boundary).

## Core capabilities (the MVP)

1. Product catalogue (CATALOG-01)
2. Inventory: staff add or subtract stock (INVENTORY-01)
3. Orders within stock, also under simultaneous orders, with simulated payment and delivery (ORDER-01, ORDER-02, ORDER-03)
4. Return requests within the return window (RETURN-01)
5. Return approval by staff and restocking (RETURN-03, RETURN-04)
6. Return status tracking (RETURN-05)

Supporting work: accounts and roles (USER-01) and minimal browser pages for customers and staff (UI-01, UI-02), deferred on 2026-12-27 by the scope's fallback and back on 2026-12-30 (change CH-3). Workflow and key rules: [scope.md, MVP](scope.md#mvp).

## Deferred features and out of scope

**Deferred** (could come later): order cancellation with stock release, refunds for approved returns, partial-line returns, a return reason written by the customer, staff ordering for a phone customer, and three views found in the review of the SRS: the orders waiting to be shipped for staff (CR-18), the approved returns with their approval date for staff (CR-19), and who decided each return for the owner (CR-20).

**Out of scope:** production payment gateways, external marketplace integration, warranty repair workflows, real couriers, real customer data, self-registration, notifications, and a public launch. Reasons: [scope.md](scope.md#deferred-features).

## Stakeholders

| Role | Uses the system? | Main goal | Possible conflict | Decision authority | Contact |
|---|---|---|---|---|---|
| Store owner (the client) | No: affected by stock accuracy and returns | Sell without overselling and keep returns under control | Customers want generous returns | Sets the rules: return window, category rules, who is staff | A team member in role, in turns, about one client session a week |
| Store staff | Yes: operates it | Update stock and decide returns quickly and correctly | Whether every staff account may approve and restock (Q3, confirmed in session 1, S1-9) | Decides individual returns and restocking | Through the client role-player |
| Customer | Yes | Order what is in stock, return items without hassle, see the status | The owner's return limits | None over the rules | Through the client role-player |

REQUIREMENTS-01 refines this table in `docs/client.md`.

## Initial risks

The five highest risks from the [risk register](risks.md):

- R-01: the open work doesn't fit by 2027-01-01
- R-02: the requirements cards hold up the critical path
- R-03: the concurrency test can't run in CI, or fails at random
- R-05: not every member covers requirements, a TDD cycle, implementation and reviews
- R-04: the rollback isn't rehearsed in time for the release

## Stack and toolchain

| Part | Choice |
|---|---|
| Language | Java 21 |
| Build | Maven 3.9 or newer |
| Tests | JUnit 5 |
| Database | PostgreSQL 17, schema changes with Flyway |
| Web server | Java built-in HTTP server, no framework |
| Browser pages | Plain HTML, CSS and JavaScript served by the app, no framework (UI-01, UI-02) |
| Packaging and local run | Docker and Docker Compose |
| Continuous integration | GitHub Actions: build, test and line coverage on every pull request and on `main`; a Docker image tagged with the commit hash in GitHub Container Registry; each `main` build deployed to a test environment and checked with `/health` |
| Version control and board | Git, GitHub, and a GitHub Projects Kanban board |
| Documentation and diagrams | Markdown files in the repository; draw.io diagrams |

How the tools connect: [architecture note](design/architecture-note.md#how-our-tools-connect).

## Three candidate requirements

These are candidates, not approved requirements. The requirements baseline (REQUIREMENTS-02) decides their final wording.

- **CR-1.** The system shall reject an order whose quantity is more than the product's available stock. It shall create no order and leave the stock unchanged. (ORDER-01)
- **CR-2.** The system shall accept a return request only for an order line of the customer's own delivered order, no later than 14 days after delivery (Q1), and only when no earlier request for the same line is Requested or Approved, or was Rejected (Q2). (RETURN-01)
- **CR-3.** Only staff shall approve or reject a return request, and only while it is Requested. A rejection shall include a reason that the customer can see. (RETURN-03)

## Preliminary scenario: a return after delivery

- **Initial state:** customer C has an order delivered on 1 March with one order line, 1 unit of product P. P's stock is 3.
- **Normal flow:** on 10 March, C requests a return for the line and it is saved as Requested. Staff member S approves it, and it becomes Approved. S records the item as received in good condition: P's stock becomes 4, and the return becomes Restocked. C can see each status and when it changed.
- **Exceptions:** a request on 16 March (day 15) is rejected and no return is created. A second request for the same line while the first is Requested or Approved is rejected. If S records the item as damaged, the stock stays at 3 and the return becomes Closed. If C tries to approve the return, the system refuses and nothing changes.
- **Concurrent activity:** C sends the same request twice at the same moment; only one return is saved (architecture note D5).
- **Final state:** one return with its full status history; P's stock is 4 (or 3 if the item was damaged); the order stays Delivered.

## Example of a testable rule

*An order is created only if its quantity is positive and not more than the available stock.* For a product with stock 5:

| Ordered quantity | Expected result |
|---|---|
| 3 | order created, stock becomes 2 |
| 5 | order created, stock becomes 0 |
| 6 | rejected as "not enough stock": no order, stock stays 5 |
| 0 or less | rejected: no order, stock stays 5 |

When two customers order the last unit at the same time, exactly one order is created and the stock ends at 0 (ORDER-02).

## Feedback and independent review

- **Client sessions:** a team member in the client role, in turns, about once a week, starting with the first interview (REQUIREMENTS-01). Each session is recorded in `docs/client-log.md`. Unanswered questions become numbered assumptions.
- **A second elicitation technique:** a walkthrough of the running app with the client role-player (REQUIREMENTS-03, session 2).
- **Independent review:** the client role-player reviews the SRS in role (REQUIREMENTS-04): Gökhan Koray Bülbül, as the owner.

## Change challenge

The topic's change challenge: a different return eligibility rule for one product category (RETURN-06). On 2026-12-09 the instructor said in person that no other change challenge will be given to the class mid-project.

## How the topic meets the proposal rules (assignment section 14)

| Section 14 asks the topic to have | TechOne |
|---|---|
| an identifiable client | the simulated technology retailer, played by team members in turns |
| at least three stakeholder roles | store owner, store staff, customer |
| at least three nontrivial rules | orders can't exceed stock (ORDER-01, ORDER-02); return eligibility with a time limit and no repeated requests (RETURN-01); only staff decide returns, and a return adds stock at most once (RETURN-03, RETURN-04) |
| a stateful entity | the return request: Requested → Approved or Rejected, Approved → Restocked or Closed (RETURN-05); the order also has statuses (ORDER-03) |
| exceptions | not enough stock, a return after the deadline, a repeated request, a decision by someone who isn't staff, a damaged item |
| a plausible change challenge | a different return rule for one product category (RETURN-06) |
| at least one rule about timing, concurrency, permissions or resource limits | all four: the 14-day return window, two orders for the last unit at once, staff-only actions, limited stock |

## Version history

| Version | Date | Change |
|---|---|---|
| 1 | 2026-12-13 | First version (SCOPE-01) |
| 2 | 2026-12-13 | Better clarified the "How the topic meets the proposal rules" header and the topic name |
| 3 | 2026-12-16 | SETUP-04: coverage and the versioned image are no longer planned; the toolchain lists them |
| 4 | 2026-12-17 | SETUP-05: the test deploy is no longer planned; the toolchain lists it. R-04 is now only the rollback rehearsal, retitled and listed after R-05 |
| 5 | 2026-12-19 | REQUIREMENTS-03: team members take turns playing the client. The second elicitation technique is the walkthrough of the running app; Q3 is marked as confirmed in S1-9 |
| 6 | 2026-12-27 | REQUIREMENTS-02: the browser pages are deferred by the scope's fallback; staff add or subtract stock; the deferred list matches `scope.md` (it was missing the return reason and staff ordering for a phone customer from REQUIREMENTS-03, and now has the pages and CR-12); Beytullah is named among the team members who played the client |
| 7 | 2026-12-29 | RETURN-03: Gökhan Koray also played the client in the question during RETURN-03 (review of PR #61) |
| 8 | 2026-12-29 | REQUIREMENTS-04: Gökhan Koray plays the owner in the review of the SRS. The header said version 6 since version 7 (review of PR #61) |
| 9 | 2026-12-29 | REQUIREMENTS-04: the deferred list matches `scope.md` again, with CR-18 to CR-20 from the review of the SRS (review of PR #62) |
| 10 | 2026-12-30 | UI-01: CR-12 leaves the deferred list, because it is built as change CH-2, as in `scope.md` |
| 11 | 2026-12-30 | UI-01: the browser pages leave the deferred list (change CH-3), as in `scope.md` |
| 12 | 2026-12-30 | UI-02: both browser pages are built |
