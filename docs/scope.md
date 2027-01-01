# Scope

Card: SCOPE-01 (#26). Version 18, 2027-01-01.

This file says what TechOne does, what it leaves out, and whether it fits in the project's six weeks. Related documents: the [proposal](proposal.md), the [risk register](risks.md) and the [architecture note](design/architecture-note.md). The scope only changes through the board (see [Changing the scope](#changing-the-scope)).

Source: assignment section 13, topic "Online Technology Store" (the guide numbers it 14, the same number as the Grocery Delivery topic before it).

## Problem

The client is a small technology retailer. It is simulated: no real company is behind it (assignment section 2). Team members take turns playing its owner. [client.md](client.md) (REQUIREMENTS-01 #4) says who played the owner in each session, and describes the client, its goals and the stakeholders.

The retailer wants to sell a small range of technology products online. Three things go wrong if this is done carelessly:

- Stock is limited. If two customers order the last unit at the same moment, both orders can go through, and the store sells something it doesn't have.
- Returns need clear rules. A customer needs to know whether an item can still be returned, and the store needs the same rule applied every time, including the time limit and repeated requests for the same item.
- Only staff should decide returns and put items back in stock. A damaged item must not go back on sale, and no return may add stock twice.

## Intended outcome

By the final delivery on 2027-01-01, a tagged release in which:

- a customer can browse the products, order within the available stock, follow the order until it is delivered, request a return within the return window, and follow the return's status
- staff can add or subtract stock, see the returns waiting for a decision, approve or reject them, and put a returned item back in stock or close the return
- stock never goes below zero and is never oversold, even when two orders for the last unit arrive at the same time
- every change to a return's status records who made it and when
- someone who didn't build the release can start it with Docker Compose by following the setup guide, using synthetic data only

## System boundary

Inside TechOne:

- products, categories and stock
- customer and staff accounts with their roles (from seed data)
- orders and their statuses: Created → Paid → Shipped → Delivered
- return requests, staff decisions, restocking, and the history of every return status change
- the rules: stock checks, return eligibility, who may do what, and which status changes are allowed
- minimal browser pages for customers and staff (deferred on 2026-12-27, see [If we run out of time](#if-we-run-out-of-time), and back on 2026-12-30 as change CH-3)

Outside TechOne:

- customers and staff, who use it through the browser pages or the JSON API
- the store owner (the client), who decides the rules but doesn't use the system day to day
- the payment service and the delivery service. They are actors outside the boundary in the use case diagram. In the MVP both are simulated inside the app (`SimulatedPaymentGateway`; staff send the delivery service's message, architecture note D10), so no real outside system is ever called.
- real payment providers, couriers and marketplaces, which aren't connected at all (see [Out of scope](#out-of-scope))

## Interfaces

| Interface | Connects to | What is exchanged | Form in the MVP | Cards |
|---|---|---|---|---|
| Browser pages | customers and staff | pages that call the JSON API | minimal pages served by the app, with no business rules in them; the customer page is `/` (UI-01), the staff page `/staff.html` (UI-02) | UI-01, UI-02 |
| HTTP/JSON API | the browser pages and our acceptance tests | requests, JSON answers, HTTP status codes for errors | each Feature card adds the endpoints it needs | all Feature cards |
| `PaymentGateway` | payment service, simulated | payment for an order | payment always succeeds (Q4) | ORDER-03 |
| Delivery message | delivery service, simulated | that an order was delivered | staff send it for the simulated service, which has no account; the order becomes Delivered and the delivery time is saved (Q6) | ORDER-03 |
| `Clock` | the system time | the current date and time | real clock in the app, fixed clock in tests (architecture note D3) | RETURN-01 |
| Database | PostgreSQL 17 | all stored data through JDBC; schema changes through Flyway migrations | the `db` service in Docker Compose | SETUP-03 |
| `/health` | Docker, the CI smoke test, whoever runs the app | 200 `{"status":"UP"}`, or 503 when the database can't be reached | needs no sign-in; the smoke test calls it after each deploy | SETUP-03, SETUP-05 |

Qn is a question in the architecture note. It is assumption A-0n in the [client log](client-log.md#assumptions) (A-01 = Q1 … A-08 = Q8). The simulated client confirmed all eight in session 1.

## MVP

The MVP is one workflow, from order to restock:

> customer browses the catalogue → orders within stock → the order is paid and delivered (simulated) → the customer requests a return within the window → staff approve or reject it → staff restock the item or close the return → the customer sees the status at every step

### Core capabilities

| # | Capability | Key rules | Cards |
|---|---|---|---|
| 1 | Product catalogue | each product shows its name, category, price and available stock; a product with no stock shows as out of stock | CATALOG-01 |
| 2 | Inventory | only staff change stock, by adding what arrived or subtracting what was sold at the counter; stock never goes below zero; an invalid amount changes nothing | INVENTORY-01 |
| 3 | Orders within stock | one order can contain several products, and if one is short the whole order is rejected; an order never takes more than the available stock, also when two orders arrive at once; payment and delivery are simulated; order status steps can't be skipped or reversed | ORDER-01, ORDER-02, ORDER-03 |
| 4 | Return requests | only for the customer's own delivered order, up to and including day 14 (Q1), or day 30 for a laptop (change CH-1), and only one request per item, whatever happened to the first one (Q2, architecture note D5; A-12, confirmed in S2-9) | RETURN-01, changed by RETURN-06 |
| 5 | Return approval and restock | only staff decide; a rejection needs a reason the customer can see; an item in good condition goes back into stock once; a damaged one, or one that never arrives, closes the return and the stock stays the same | RETURN-03, RETURN-04 |
| 6 | Return status tracking | only the transitions in the state diagram; every change saved with its time and user; customers see their own returns, staff see the ones waiting for a decision | RETURN-05 |

Six capabilities is the top of the 4–6 range in assignment section 2.

Supporting work that the capabilities need, not counted as capabilities of its own:

- accounts and roles: USER-01
- browser pages: UI-01 for customers, UI-02 for staff. They call the same JSON API, so the rules stay in the services (architecture note D2) and the acceptance tests stay at API level (TEST-01). Deferred on 2026-12-27 by the fallback below, and back on 2026-12-30 (CH-3): the owner wants them, and there is time. Both are built.

The requirement change is part of the plan: RETURN-06 gives one product category its own return rule. This is the topic's change challenge. The owner chose laptops, with 30 days (CH-1 in the [change log](change-log.md)). On 2026-12-09 the instructor said no other change challenge will be given (see [Instructor decisions](#instructor-decisions-that-affect-the-scope)).

The MVP uses the v1 assumptions for Q1–Q8 in the architecture note, which the simulated client confirmed in session 1 ([client log](client-log.md#assumptions)): returns allowed up to and including day 14 (the delivery day is day 0; since CH-1, day 30 for a laptop), no new request after a rejection, every staff account may decide and restock, payment always succeeds, a return covers the whole order line, the simulated delivery service marks orders Delivered, visitors may browse without signing in, and staff decide an item's condition when they restock it.

## Deferred features

These are left out of the MVP but could come later. Each one would be added as a backlog card (and, after the requirements baseline, through `docs/change-log.md`).

| Feature | Why it waits | What the MVP does instead |
|---|---|---|
| Order cancellation with stock release | Not part of the topic's core scope. It adds an order status and a second way for stock to come back. | An order goes on to Delivered. Stock only comes back through an approved return (RETURN-04). |
| Refunds for approved returns | Needs a refund step in the simulated payment service and a link from a return to its payment. No card covers it. | An approved return is decided and restocked; no money is moved back. |
| Partial-line returns | Adds a quantity rule to return eligibility and to restocking. | A return covers the whole order line (Q5). |
| A reason the customer writes on a return request | The owner chose to judge an item's condition only when the parcel is opened (client log, S2-10). | No reason field; a damaged item closes the return with stock unchanged. |
| Staff ordering for a phone customer | Ordering is the customer's action (client log, S2-4). | Phone customers are sent to the site. |
| A staff list of the orders waiting to be shipped (CR-18) | Found in the review of the SRS (REQUIREMENTS-04); the owner agreed it can wait. | Staff find an order to ship by its id; customers have their own order list. |
| A staff list of approved returns with their approval date (CR-19) | Found in the review of the SRS; the owner agreed it can wait. | Staff keep track of approved returns outside TechOne (BR-1). |
| A view of who decided each return, for the owner (CR-20) | Found in the review of the SRS; the owner agreed it can wait (S1-9). | Who decided is saved with each status change (SR-17), in the database only. |

## Out of scope

Not planned in this project at all:

- production payment gateways: payment is simulated (topic text)
- external marketplace integration (topic text)
- warranty repair workflows (topic text)
- real couriers and live delivery tracking: delivery is simulated
- real customer data: all data is synthetic (assignment section 6)
- customer self-registration and password reset: accounts come from the seed data (USER-01)
- email or SMS notifications
- a public production launch and cloud hosting: a local or university-hosted test environment is enough (assignment sections 5 and 8)

## Feasibility

First checked on 2026-12-13. The rows are updated when a card changes them, except Time, which keeps the estimate from that day. The final delivery is due on 2027-01-01 (MS Teams).

| Area | What we found | Result |
|---|---|---|
| Technology | Java 21, Maven, JUnit 5, PostgreSQL 17, Flyway and Docker Compose already build, test and run (SETUP-02, SETUP-03; CI is green on `main`). The no-oversell rule uses one conditional UPDATE (architecture note D1); its test needs a real database in CI, which ORDER-02 added (a PostgreSQL 17 service in the CI job). The browser pages are plain HTML, CSS and JavaScript served by the app, so they need no new build tool. | Feasible. The CI database is risk R-03. |
| Team skills | Three members. The pipeline, the Docker setup and the health endpoint are built and reviewed, and the first two TDD cycles are merged (CATALOG-01, PR #41). CI also reports coverage, pushes an image to a registry (SETUP-04), deploys it to a test environment (SETUP-05) and runs integration tests against a real database (ORDER-02). The rollback was rehearsed on 2026-12-30 (RELEASE-01). | Feasible. The gaps were risks R-04, closed on 2026-12-30, and R-05. |
| Data | Only synthetic seed data in `R__seed_data.sql`: products from CATALOG-01, accounts from USER-01, with no password or hash in the file (the app hashes `SEED_PASSWORD` from `.env` on start, architecture note D8). No personal data is needed. | Feasible. |
| Infrastructure | The GitHub repository, board and Actions are free and in use. Images are stored in GitHub Container Registry, also free (SETUP-04). The test environment is a GitHub Actions runner, also free: each `main` build is deployed there with Docker Compose and checked with `/health` (SETUP-05). It is neither local nor university-hosted: GitHub starts a fresh machine for the job and removes it when the job ends. It needs no server or cloud account, so nothing costs money. | Feasible. The rollback was rehearsed there on 2026-12-30 (risk R-04, closed). |
| Time | 8 cards reached Done in the first 19 days (2026-11-24 to 2026-12-13). 23 cards are open, including UI-01 and UI-02, and 19 days are left: about 1.2 cards a day, nearly three times the rate so far. The 10-card critical path in the [dependency map](dependency-map.md) only fits if each of its cards goes from In Progress to Done in about 2 days, with no waiting between them. | At risk. See [If we run out of time](#if-we-run-out-of-time) and risk R-01. |
| Access to external systems | None is needed: payment and delivery are simulated. The client role-player is a team member, so client sessions are easy to arrange. | Feasible. |

### If we run out of time

Agreed at the weekly check on 2026-12-15:

1. Critical-path cards come first, and their pull requests are reviewed within one working day.
2. If every critical-path card takes 2 days, RETURN-05 is Done by 2026-12-22. If it isn't Done at the weekly check that day, UI-01 and UI-02 move to the deferred features and the MVP is used through the JSON API only. The acceptance tests are at API level either way (TEST-01).
   - **Applied on 2026-12-27:** RETURN-05 wasn't Done on 2026-12-22, so UI-01 and UI-02 are deferred (team, in the WhatsApp group). RELEASE-01 no longer waits for UI-02. ORDER-02 and INVENTORY-01 stay: TEST-01 and NFR-3 need ORDER-02, and INVENTORY-01 is a member's TDD card (assignment sections 6 and 7).
3. Any further cut is a scope change: it is decided at a weekly check and recorded on the board and in the change history below. We never leave a card unfinished without saying so (assignment section 11).

## Instructor decisions that affect the scope

| Date | Decision | How we got it | Written record | What it changes |
|---|---|---|---|---|
| 2026-12-09 | No mid-project (week 3) report to hand in, although assignment section 10 lists one | in person, on campus | none | REPORT-01 (#32) was closed as not planned. The week 3 checkpoint content is in the Week 3 weekly notes. |
| 2026-12-09 | A team member may play the client; no outside role-player is needed | in person, on campus | none | Kerem Özakça plays the client instead of the outside role-player named in the Week 3 notes. |
| 2026-12-09 | No different change challenge will be given to the class mid-project | in person, on campus | none | RETURN-06, the topic's category return rule, is our requirement change. |
| seen by 2026-12-12 | The final delivery is due on 2027-01-01 | MS Teams assignment | MS Teams | The time check above. |
| seen by 2026-12-16 | Scope approved (our reading: he liked our approval request and asked for no changes) | like (👍) on our MS Teams message, no written reply | [MS Teams, message of 2026-12-13](evidence/instructor/2026-12-16-scope-approval.md) | No change |
| by 2026-12-31 | No final presentation, for any team, although assignment section 10 lists one | in person, in class, more than once | none | REPORT-02 (#33) has no criterion for the demonstration in section 11. |

When the instructor replies, or makes another decision that affects the scope:

1. Add or update the row in the table above: the date, the decision, how we got it, and in "Written record" the channel and date of the message, linked to the copy below.
2. Keep a copy of the exchange in `docs/evidence/instructor/`, one file per exchange, named `<date>-<topic>.md`. The file contains our message and the reply exactly as written (Turkish is fine), each followed by an English translation. A screenshot can go next to it, but never on its own (assignment section 6).
3. If the decision changes the scope, follow [Changing the scope](#changing-the-scope).

## Changing the scope

- A scope change is always a board change: a card is added, changed, split or closed, with a comment saying why.
- Before the requirements baseline (REQUIREMENTS-04), the change also gets a row in the change history below.
- After the baseline, it is a requirement change: it goes into `docs/change-log.md`, the SRS and traceability (working agreement, "Changing a card's criteria").

### Change history

*Dates are when a change was written, as in the [working agreement](working-agreement.md#changes-to-this-agreement).*

| Version | Date | Card | Change |
|---|---|---|---|
| 1 | 2026-12-13 | SCOPE-01 | First version. Includes the decision to add minimal browser pages (UI-01, UI-02) and the three deferred features. |
| 2 | 2026-12-15 | USER-01 | Feasibility, Data row: the seed file holds the accounts without a password or hash, because the app hashes `SEED_PASSWORD` on start (PR #46). |
| 3 | 2026-12-16 | SETUP-04 | Feasibility: the container registry is chosen (GitHub Container Registry). No scope change. |
| 4 | 2026-12-16 | REQUIREMENTS-01 | Return window clarified as up to and including day 14 (the delivery day is day 0). Return rule added: an item that never arrives closes the return and the stock stays the same. Orders: one order can contain several products, all or nothing (A-10). Return requests: one per item, whatever happened to the first one, as architecture note D5 already says. Q1–Q8 marked as confirmed by the simulated client in session 1. Added links to client.md and the client log. Added USER-01's missing row as version 2, so SETUP-04's row moved from 2 to 3. |
| 5 | 2026-12-17 | SETUP-05 | Feasibility: the test environment is chosen (a GitHub Actions runner), described plainly without quoting the assignment. No scope change. |
| 6 | 2026-12-19 | REQUIREMENTS-03 | Client: team members take turns playing the owner instead of Kerem alone. Deferred features: a return reason written by the customer and staff ordering for a phone customer, both from session 2 (S2-10, S2-4). A-12 is marked as confirmed in S2-9. The MVP doesn't change. |
| 7 | 2026-12-28 | ORDER-03 | Interfaces: the delivery service is simulated by a message that staff send, not by a `DeliveryGateway` class. No scope change. |
| 8 | 2026-12-28 | REQUIREMENTS-02 | Inventory capability and intended outcome: staff add or subtract an amount instead of setting a total, so a stock change can't overwrite an order ([srs.md](srs.md), K-2, from S2-4). The capability stays the same. |
| 9 | 2026-12-28 | REQUIREMENTS-02 | The fallback in "If we run out of time" is applied: the browser pages (UI-01, UI-02) and CR-12 move to the deferred features; RELEASE-01 no longer waits for UI-02 (team and client, 2026-12-27). The fallback is marked as agreed at the 2026-12-15 check, and Beytullah is named among the team members who played the client. |
| 10 | 2026-12-29 | RETURN-03 | Client: Gökhan Koray also played the owner in the question during RETURN-03 (review of PR #61). No scope change. |
| 11 | 2026-12-29 | REQUIREMENTS-04 | Client: Gökhan Koray plays the owner in the review of the SRS; `requirements.md` is now `srs.md`. The header said version 9 since version 10 (review of PR #61). No scope change. |
| 12 | 2026-12-29 | REQUIREMENTS-04 | Deferred features: CR-18 to CR-20, the three views the owner found missing in the review of the SRS ([review record](srs-review.md)). He agreed they can wait. |
| 13 | 2026-12-29 | TEST-01 | Feasibility: the date line says that the rows are updated after the first check on 2026-12-13. Team skills row: integration tests against the database are done since ORDER-02, as the Technology row already said, so R-03 is no longer listed there as a gap. No scope change. |
| 14 | 2026-12-30 | RETURN-06 | Capability 4 and the v1 assumptions: day 30 for a laptop, the owner's change CH-1. The change challenge is no longer only planned. |
| 15 | 2026-12-30 | UI-01 | Deferred features: CR-12 (naming each short product and its stock) is no longer deferred. The owner asked for it again, and it is built as change CH-2. |
| 16 | 2026-12-30 | UI-01 | The browser pages leave the deferred features (change CH-3): the customer pages are built, the staff pages come with UI-02. The fallback's history stays below. |
| 17 | 2026-12-30 | UI-02 | The staff page is built (change CH-3), so both browser pages are part of this version. No scope change. |
| 18 | 2027-01-01 | REPORT-02 | Feasibility: the rollback has been rehearsed, so R-04 is closed. Who played the owner is now only in `client.md`, because the list here was behind. No scope change. |
