# DESIGN-01 Architecture note

Card: DESIGN-01. Status: v20, for team review.

## Diagrams and requirements

| Page | Diagram | Requirements |
|---|---|---|
| 1 | Use case | UR-1 to UR-7; each use case names its system requirements |
| 2 | Class | SR-1 to SR-18 |
| 3 | Sequence: place order, insufficient stock path | SR-3 to SR-8, SR-11, NFR-3 |
| 4 | Sequence: request return, refused and repeated request paths | SR-13, FS-1, DT-1 |
| 5 | State: ReturnRequest | SR-13, SR-15 to SR-17 |
| 6 | Architecture overview | the rules of SR-1 to SR-18 in the service layer, NFR-4 at the HTTP layer |

Until REQUIREMENTS-04 the diagrams named the cards; since then they name the requirement IDs from the [SRS](../srs.md). Which card and which tests cover each requirement is in the [traceability matrix](../traceability.md). RETURN-02 was merged into RETURN-01, so it no longer appears.

State names follow the requirements:

- Order (SR-11): Created → Paid → Shipped → Delivered
- Return request (SR-17): Requested → Approved or Rejected, Approved → Restocked or Closed. Every change is saved as a `ReturnStatusChange` with its time and the user who made it.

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

The source of all six diagrams is `DESIGN-01-diagrams.drawio`. Edit that file, then export the PNG files again with a white background (draw.io light theme).

USER-01's names are in the overview diagram since REQUIREMENTS-04: `SignInHandler` for `/sign-in`, and `SignInService`, with the staff rule in `Access`. `StaffOnly`, which wraps every staff-only handler (D7), isn't drawn. `User` has no `name`: an account only needs an e-mail and a role (risk R-08), so the class diagram no longer shows one.

ORDER-01's names aren't in the diagrams yet. `Order` is `PlacedOrder`. It has no `placedAt`, because ORDER-03's order list doesn't need it, so the class diagram no longer shows one. The sequence diagram's `reserveStock` and `save(order)` are `OrderTransaction.reserve` and `OrderTransaction.save`, which `OrderRepository.inTransaction` runs in one database transaction (D1). Since REQUIREMENTS-04 the diagram shows what ORDER-03 does: `save`, `markPaid` and `charge` all happen before the commit, in one transaction (D10), and `markPaid` is `OrderTransaction.changeStatus`. The customer-only check is `Access.requireCustomer` (D9).

RETURN-01's names match the diagrams: `ReturnHandler`, `ReturnService` and `ReturnRequest`. The eligibility rule is one class, `ReturnEligibility`, which is decision table DT-1 in the [SRS](../srs.md); RETURN-06's `ReturnPolicy` (D4) changes it for one category. `ReturnableLine` is what the rule needs to know about an order line. Since REQUIREMENTS-04 the request-return sequence diagram follows the code: the time first, then `ReturnRepository.findLine`, DT-1's rules R1 to R3, and the earlier request (R4, R5) last, with 404 or 409 as in FS-1 instead of 422. The diagram had the earlier request first and `OrderRepository` reading the line.

RETURN-05 follows the state diagram, and `ReturnStatusChange` is the class in the class diagram. The diagram's `approve`, `reject`, `restock` and `closeWithoutRestock` are steps of one method, `ReturnService.moveTo` (D11). RETURN-03 adds `approve` and `reject` on top of it, for `ReturnDecisionHandler`. RETURN-04 adds `recordItem` for the other two: `ItemOutcome.GOOD` is `restock`, and `DAMAGED` and `NEVER_RECEIVED` are `closeWithoutRestock`. `ReturnRequest` has no `reason`, `decidedAt`, `decisionNote` or "decided by": they are in the history, where each change has its time, its user and the reason the customer sees. Since REQUIREMENTS-04 the class diagram shows it that way: the reason is on `ReturnStatusChange`, and who decided is its "changed by". `TrackedReturn` is a return with its item (`ReturnedItem`) and its history, for the two lists.

INVENTORY-01's `StockHandler` and `InventoryService` have the names in the overview diagram. The diagram's `ProductRepository` is two interfaces in the code: `ProductRepository` only reads, for the public catalogue, and `StockRepository` changes the stock. `JdbcProductRepository` implements both.

REQUIREMENTS-04 also took out what the code never had: `Product` has no `description` (`V2__catalog.sql`), and there is no `DeliveryGateway`. Staff send the delivery service's message instead (D10), so the overview shows the delivery gateway as not built. Every other class in the overview is in the code. The overview doesn't draw every handler: the order steps are in D10, and the waiting list and the staff decisions in D11.

### Check against v1.0.0

On 2026-12-31 all six diagrams were compared with the code of `v1.0.0` (REPORT-02). The use case diagram, the request-return sequence and the state diagram match it. In the other three these differences are left. They don't change what the diagrams explain, so they are written down here instead of drawn again:

| Diagram | It shows | The code |
|---|---|---|
| Class | `Payment` and `Delivery` as simulated classes | has neither as a class or a table. A payment is one call, `PaymentGateway.charge`, and the delivery time is `delivered_at` on the order |
| Class | `totalAmount` on `Order` | doesn't save a total. `OrderService` adds up the lines when it charges the order |
| Class | `markPaid`, `markShipped` and `markDelivered` on `Order` | changes the status in one place, `OrderTransaction.changeStatus` (D10), like the steps of a return |
| Class | `Category` as a class | has a `category` table, but only the category's name on `Product`. `ReturnPolicy` goes by that name (D4) |
| Place order | `reserveStock` answers with the updated rows, and `charge` with a receipt | `reserve` answers with the price, or with nothing when there isn't enough stock. `charge` answers nothing |
| Place order | the name and stock of a short product noted inside the loop | reads them after the loop, so a product on two lines is named once, with the stock it had before the order (review of PR #68) |
| Overview | only `ReturnService` using the `Clock` | `OrderService` uses it too, for the delivery time |

## Responsibilities

| Layer | Responsibility |
|---|---|
| HTTP handlers | Read the request, call one service method, return a status code and JSON. No business rules. |
| Services | Stock, return eligibility, staff authorization, state changes. Tested without HTTP or a database. |
| Repositories | SQL and transactions on PostgreSQL. |

Services use two interfaces for the world outside: `PaymentGateway`, with a simulated implementation, and `Clock`. There is no `DeliveryGateway` in the code: the app never calls the delivery service, it only receives its message (D10). The overview diagram shows it as not built (REQUIREMENTS-04).

## Decisions

**D1. Stock is reserved with one conditional UPDATE.**
The UPDATE only lowers the stock when enough stock is left. If no row changes, the order fails and the transaction is rolled back. Two orders for the last item cannot both succeed.
In the code (ORDER-01): `JdbcOrderRepository` runs `UPDATE product SET available_stock = available_stock - ? WHERE id = ? AND available_stock >= ? RETURNING price` for each line, then saves the order in `customer_order` and `order_line`, all in one transaction. Each line keeps the price it was ordered at. `OrderService` reserves the lines in productId order: each reserved product stays locked until the transaction ends, so two orders for the same products lock them in the same order and can't wait for each other (review of PR #51).
The table's `CHECK (available_stock >= 0)` (`V2__catalog.sql`) is a second guard: even without the condition, the stock can't go below 0. But then the second order fails with a database error instead of the insufficient-stock answer, so the condition is what gives the customer the right answer.
In the test (ORDER-02): `LastUnitTest` sends two orders for the last unit together, 100 times in one test run, against the CI job's own PostgreSQL (`docs/ci.md`, "Test database").
In the code (INVENTORY-01): staff change the stock with the same kind of UPDATE. `JdbcProductRepository` runs `UPDATE product SET available_stock = available_stock + ? WHERE id = ? AND available_stock + CAST(? AS BIGINT) BETWEEN 0 AND 2147483647 RETURNING available_stock`, with a negative number for a counter sale. The database changes the stock it has at that moment, so an order and a stock change at the same time both count, and neither overwrites the other (SR-10). 2147483647 is the largest number the column holds. Without that limit, an addition that is too large would fail with a database error.
In the test (INVENTORY-01): `StockChangeDatabaseTest` uses the same database. It runs a counter sale and an order for the last unit at the same moment, 100 times, and deliveries, counter sales and orders together, 25 times.
In the code (RETURN-04): a returned item goes back in stock in the same way. `JdbcReturnRepository` runs `UPDATE product SET available_stock = available_stock + <the line's quantity>`, so an order at the same moment still counts. What stops a return from adding stock twice is the status (D11), not this UPDATE.
In the test (RETURN-04): `ReturnStepsDatabaseTest`, also on that database. 8 staff record the same return at the same moment, 100 times, and a returned item and an order for the same product come together, 25 times.
Trade-off: these tests need a real database, so they are integration tests.

**D2. Business rules live in services, handlers stay thin.**
Rules can be tested with TDD without starting a server. A new endpoint cannot skip the staff check.
The browser pages follow it too (UI-01): `PageHandler` serves plain files from `src/main/resources/pages`, by plain file name only, and the pages only call the JSON API. They decide nothing: a page shows what the API answers, and its reason when it refuses.
The staff page (UI-02, `/staff.html`) is public like every page, because it holds no data. It opens its tasks only when the API gives it the waiting returns, so `StaffOnly` (D7) decides who is staff, not the page. What the two pages share (the session, the API calls, the messages) is in `common.js`. Each page keeps its session token in the browser tab under its own name, so a customer's session is never used on the staff page.
Trade-off: more classes.

**D3. Time comes from an injected Clock.**
Day 14 and day 15, and a laptop's day 30 and day 31 (CH-1), can be tested with a fixed clock.
In the code (RETURN-01): `ReturnService` takes a `Clock`, and the window is counted in store time, `Europe/Istanbul` (A-09), because ORDER-03 saves the delivery time in UTC.
In the test (TEST-01): `App.start` takes the clock too, so the acceptance tests start the whole app and move its time from the delivery to day 15.
Trade-off: every service that needs the time takes a `Clock` in its constructor.

**D4. One 14-day return rule in v1.**
Different rules per category come with the change challenge (RETURN-06). Then a `ReturnPolicy` linked to `Category` is added, and pages 2, 4 and 5 are updated.
In the code (RETURN-06, change CH-1): `ReturnPolicy` gives the last day by the category's name, day 30 for Laptops and day 14 for the rest. It is in the code, not a database column, so changing a window takes a code change with tests and goes through the change log. The line is read with its category, and `GET /orders` gives `lastReturnDay` on each line, because an order can mix categories. Pages 2, 4 and 5 show it.
Trade-off: a small refactor later instead of an unused structure now.

**D5. Unique constraint on the order line in the return table.**
If two return requests for the same item arrive at the same time, only one is saved.
In the code (RETURN-01): `return_request.order_line_id` is UNIQUE (`V7__return_requests.sql`). `JdbcReturnRepository` turns the broken constraint into the same refusal as an earlier request, so the customer gets 409 either way. Ten requests for the same line sent at once saved exactly one.
Trade-off: the second request fails in the database, and the repository has to turn that error into the same "already requested" answer.

**D6. Gson reads and writes JSON.**
Chosen by the team on USER-01 (#17), 2026-12-14. `/sign-in` is the first endpoint that reads a JSON body, and reading JSON by hand gets escapes and missing fields wrong. Answers written with Gson are escaped correctly too.
Trade-off: one more dependency (Gson 2.15.0, Apache-2.0, which brings only `error_prone_annotations`). `CatalogHandler` still writes its JSON by hand until a card changes it.

**D7. Sessions are kept in memory, behind a random token.**
`/sign-in` answers with a random 32-byte token, and later requests send it as `Authorization: Bearer <token>`. `Sessions.signedInUser` reads that header for every handler. `StaffOnly` wraps every staff-only handler: it answers 401 or 403 and never runs the action unless `Access.requireStaff` lets the user through. The rule itself is in `Access`, tested without HTTP (D2). `AccessProtectionTest` (TEST-01) checks in the running app that `App` wraps every staff-only address. Changing stock has its own address, `/stock/`, apart from the public `/products`, so `StaffOnly` can wrap everything under it.
Trade-off: sessions end when the app restarts, never expire and only work with one app instance. That is enough for the MVP, which runs one container.

**D8. The seed accounts get their password from `.env`.**
The repository holds no password or password hash (risk R-08). On start, the app saves a hash of `SEED_PASSWORD` for each account that has none yet: PBKDF2 with HMAC-SHA256, 600,000 iterations, its own random salt per account. Each environment can choose its own password.
Trade-off: changing `SEED_PASSWORD` later needs a database reset (`docker compose down -v`).

**D9. Role rules live in `Access`, and only customers order.**
`Access.requireStaff` and `Access.requireCustomer` decide by role; handlers only turn their answer into 401 or 403 (D2). The client decided on 2026-12-16 that staff accounts cannot order ([client log](../client-log.md), "Question during ORDER-01"; it makes candidate CR-4, "Only a signed-in customer shall be able to order", exact for staff): `POST /orders` answers 403 to staff.
Trade-off: a staff member who wants to buy needs a separate customer account with another e-mail address. Accounts come from the seed data (no self-registration in the MVP), so that account is added in `R__seed_data.sql`.

**D10. Who triggers each order step, and how a step can't be skipped.**

| Step | Triggered by | How |
|---|---|---|
| Created | the customer | `POST /orders` |
| Paid | the simulated payment service | in the same transaction that saves the order; it always succeeds (A-04) |
| Shipped | staff, when they hand the order to the delivery service | `POST /orders/<id>/ship` |
| Delivered | the simulated delivery service (A-06) | `POST /orders/<id>/deliver`. The service has no account, so staff send its message |

Placing an order takes the stock, saves the order, marks it Paid and charges it in one transaction. If any of these fails, there is no order and no stock change, so a customer who gets an error can order again. Every later step goes through `OrderService.moveTo`. Each step is one conditional UPDATE (`... SET status = <next> WHERE id = ? AND status = <the step before it>`), like D1: a skipped, repeated or reversed step changes no row and is refused, also when two requests arrive at once. The delivery time comes from the injected `Clock` (D3) and is saved in the same transaction as Delivered; RETURN-01's window starts there. `GET /orders` includes each line's id, because RETURN-01 needs it to say which item comes back.
Trade-off: staff could record a delivery that didn't happen. A real delivery service would get its own account and call the same address. The payment runs inside the database transaction, which only works because it is simulated: a real payment can't be rolled back with the database, so it would need its own step after the order is saved.

**D11. A return's status and its history change in one transaction.**
Every change goes through `ReturnService.moveTo`. `ReturnStatus.previous()` holds the arrows of the state diagram: each status has exactly one status before it. The step is one conditional UPDATE (`... SET status = <next> WHERE id = ? AND status = <the one before it>`), like D10, so any other step changes no row and is refused, also when two requests arrive at once. In the same transaction the change is saved in `return_status_change` (`V8__return_status_history.sql`) with its time, its user and its reason. The request itself is the first change. If the history can't be saved, the status stays the same, so there is never a decision without a name and a time (SR-17).
The history has the user's id, but `GET /returns` leaves it out: a customer doesn't see who decided (SR-18). Staff read the waiting list at `GET /returns/waiting`, wrapped by `StaffOnly` (D7).
Staff decide with `POST /returns/<id>/approve` and `/reject` (RETURN-03). `StaffOnly` wraps everything under `/returns/` (D7), and `ReturnDecisionHandler` reads the session again to save who decided. `ReturnService.reject` refuses a missing or blank reason. `moveTo` refuses a reason on any step other than Rejected and Closed, because the customer sees the last change's reason.
Staff record what happened to the item with `POST /returns/<id>/record` and an outcome (RETURN-04, form FS-2). `ItemOutcome` holds the status and the reason of each outcome, so the customer reads the same sentence every time. For a good item, `moveTo` changes the status first and then adds the stock, in the same transaction. A second request finds the return no longer Approved, changes no row and never reaches the stock. If the stock or the history can't be saved, all of it is rolled back and staff get 503. The same happens if the new stock is larger than the column can hold (D1).
Trade-off: the current status is saved twice, in `return_request` and as the last change in the history. The transaction keeps them equal.

## How our tools connect

| Tool | What we use it for | How it connects |
|---|---|---|
| Git and GitHub | Source code, branches named after card IDs, pull requests, reviews | Every PR and every push to `main` starts GitHub Actions. `Closes #N` in a merged PR closes the card |
| GitHub Projects board | Cards, columns, WIP limits, start and done dates | Each card is a GitHub issue; PRs link to their card |
| GitHub Actions | CI: build and test on every PR and on `main`, line coverage, Docker image | Runs `mvn verify`; the `main` ruleset blocks a merge until **Build and test** is green. After a green build of `main` it pushes the image to GitHub Container Registry, tagged with the commit hash (SETUP-04), then deploys that image to the test environment and checks `/health` (SETUP-05) |
| Maven 3.9 | Build, dependencies, test runs, packaging | Runs JUnit 5 through Surefire; builds the jar that the Docker image runs |
| JUnit 5 | Unit tests, integration tests against PostgreSQL, acceptance tests through the API ([test report](../test-report.md)) | Run by Maven locally and in CI; CI publishes the reports |
| Java 21 (built-in `HttpServer`) | The application | Talks to PostgreSQL through JDBC; runs Flyway on start |
| Flyway | Database schema changes | Applies `src/main/resources/db/migration` to PostgreSQL when the app starts |
| PostgreSQL 17 | Store data | Runs as the `db` container in Docker Compose |
| Docker and Docker Compose | Local run of the app and the database; the image CI builds; the test environment | The Dockerfile builds the app with Maven; settings come from `.env` |
| draw.io | These diagrams | Source in `docs/design/DESIGN-01-diagrams.drawio`, exported to the PNG files |
| JaCoCo | Line coverage of the business logic | Runs inside `mvn verify`; CI shows the number on each run's Summary page (SETUP-04, `docs/ci.md`) |

The test environment is the GitHub Actions runner of the **Deploy to test** job: Docker Compose runs the image from the registry with a fresh database (`docker-compose.test.yml`, SETUP-05, `docs/ci.md`).

## Open questions

Each answer must come from the client or the instructor. The simulated client confirmed all eight v1 assumptions in session 1 (2026-12-15); Q4 and Q5 only for the first version. They are A-01 to A-08 in the [client log](../client-log.md#assumptions) (A-01 = Q1 … A-08 = Q8).

| ID | Question | v1 assumption |
|---|---|---|
| Q1 | Is day 14 still allowed, and how are days counted? | Yes. The delivery day is day 0 and day 14 is the last day. Since change CH-1 (2026-12-30), day 30 for a laptop, counted the same way |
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
| v2 | 2026-12-08 | Light background (PR #29 review); names aligned with the cards after KANBAN-03: RETURN-02 removed, order states Created → Paid → Shipped → Delivered, return status history, "View my orders" and "View returns waiting for a decision" use cases; tools table; trade-offs for D3 and D5 |
| v3 | 2026-12-15 | D6 to D8 from USER-01: Gson, in-memory sessions and the staff-only wrapper, seed account passwords; USER-01's class names and `User` without `name`, until the diagrams are updated |
| v4 | 2026-12-16 | REQUIREMENTS-01: Q1–Q8 confirmed by the simulated client. Q1's assumption reworded to match A-01 in the client log and RETURN-01's dates; the rule is the same. |
| v5 | 2026-12-17 | ORDER-01: how `JdbcOrderRepository` and `OrderService` do D1, with the lines reserved in productId order; `Sessions.signedInUser` in D7; D9, role rules in `Access` and the client's decision that only customers order; ORDER-01's class names until the diagrams are updated |
| v6 | 2026-12-17 | SETUP-05: the tools table adds the deploy to the test environment; the test environment is the runner of the **Deploy to test** job |
| v7 | 2026-12-28 | ORDER-03: D10, who triggers each order step and how skipping a step is refused; an order is saved and paid in one transaction, unlike sequence diagram 1; `DeliveryGateway` is not in the code, because the app only receives the delivery service's message |
| v8 | 2026-12-29 | RETURN-01: its names against the diagrams and `ReturnEligibility` as DT-1; D3 and D5 in the code (store time for the window, the UNIQUE constraint and its 409) |
| v9 | 2026-12-29 | RETURN-05: D11, a return's status and its history change in one transaction; its names against the class diagram |
| v10 | 2026-12-29 | ORDER-02: D1's test against a real database, and the CHECK constraint as a second guard |
| v11 | 2026-12-29 | INVENTORY-01: how staff change the stock in D1, with its test; `/stock/` as its own address in D7; its names against the overview diagram |
| v12 | 2026-12-29 | RETURN-03: how staff approve and reject in D11, and which steps can have a reason |
| v13 | 2026-12-29 | REQUIREMENTS-04: requirement IDs on the diagrams instead of card IDs; the request-return sequence diagram in DT-1's order with FS-1's answers; `Product.description`, `User.name` and the planned colours taken out; USER-01's names in the overview; the reject step needs a reason (SR-15). After the SRS review: `Order.placedAt` and `ReturnRequest`'s decision fields taken out and the reason on `ReturnStatusChange`; the place-order sequence commits after `charge`; staff mark orders shipped and send the delivery message in the use case diagram |
| v14 | 2026-12-29 | RETURN-04: how a returned item goes back in stock once, in D1 and D11, with its test; `recordItem` against the class diagram |
| v15 | 2026-12-29 | TEST-01: the clock in `App.start` in D3; the test that checks the staff-only wrapping in D7; integration and acceptance tests in the tools table |
| v16 | 2026-12-30 | RETURN-06, change CH-1: a laptop's days in D3; `ReturnPolicy` in D4 and on page 2, the line's category on page 4, the laptop's window on page 5; Q1's note |
| v17 | 2026-12-30 | UI-01, change CH-2: page 3 notes every short line in the loop and the 409 names each short product with its stock (SR-7) |
| v18 | 2026-12-30 | UI-01, change CH-3: the pages in D2, and `PageHandler` on page 6 |
| v19 | 2026-12-30 | UI-02, change CH-3: the staff page in D2, and both pages on page 6 |
| v20 | 2027-01-01 | REPORT-02: all six diagrams compared with the code of `v1.0.0`, and the small differences that are left explained under [Check against v1.0.0](#check-against-v100) |
