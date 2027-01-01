# Cards on 2027-01-01

All issues of the repository with their text and comments, as they were on GitHub. Times are Turkey time (UTC+3). The current state is on the [board](https://github.com/users/GKB-Ninja/projects/1).

## #1 SETUP-01 Repo, branch protection and board access

[Issue](https://github.com/GKB-Ninja/TechOne/issues/1) · Done · assigned to beytullaharslannn, GKB-Ninja · started 2026-11-26, done 2026-12-05

> Set up where we keep our code and track our work, and give the instructor access to both.
>
> Done when:
> - [x] GitHub repo is created and all team members are collaborators
> - [x] main is protected, changes only go in through a PR approved by someone else
> - [x] Kanban board is created with Backlog, Ready, In Progress, Review and Done columns and WIP limits
> - [x] instructor has access to the repo
> - [x] instructor has access to the board

**beytullaharslannn, 2026-11-29 15:56** ([comment](https://github.com/GKB-Ninja/TechOne/issues/1#issuecomment-7256178481))

> Waiting for the instructor to accept the repo and board invite. No PR needed, the other criteria are done.

**beytullaharslannn, 2026-11-29 15:57** ([comment](https://github.com/GKB-Ninja/TechOne/issues/1#issuecomment-7256182428))

> Waiting for the instructor to accept the repo and board invite. No PR needed, the other criteria are done.

**GKB-Ninja, 2026-12-08 00:21** ([comment](https://github.com/GKB-Ninja/TechOne/issues/1#issuecomment-7496511549))

> **KANBAN-03 (#30)**
>
> Rule breach recorded: this card was closed on 2026-12-03 while "instructor has access to the repo" was still unmet (invite pending), which broke our Definition of Done. The Week 2 decision had been to keep it blocked, but nobody applied it, and the blocked label our working agreement relies on had never been created. The instructor accepted the repo invite on 2026-12-05 around 16:00 (board access was accepted earlier), so the card is Done from 12-05. The title promised a PR template this card never delivered; KANBAN-03 is adding it (PR #31), so the title no longer mentions it. This was pair work (Beytullah, Gökhan) with no third-member review; Kerem will add a follow-up review here.

**keremmozakca, 2026-12-08 23:54** ([comment](https://github.com/GKB-Ninja/TechOne/issues/1#issuecomment-7530950812))

> Follow-up review of SETUP-01, 2026-12-08. This card was pair work (Beytullah, Gökhan) and was closed without a third member's review, which section 6 of the assignment asks for. I checked:
>
> - all three of us are collaborators: yes
> - main ruleset requires a PR, 1 approval and the "Build and test" check, with no bypass (Rules page, and on PR #29): yes
> - the board has Backlog, Ready, In Progress, Review and - Done, with WIP limits 5 / 3 / 2: yes
> - the instructor has repo and board access (accepted 2026-12-05): yes
>
> Result: all OK

## #2 SETUP-02 CI pipeline: build + test on every PR

[Issue](https://github.com/GKB-Ninja/TechOne/issues/2) · Done · assigned to GKB-Ninja · started 2026-11-28, done 2026-11-29

> Every PR should build and run the tests automatically.
>
> Done when:
> - [x] the pipeline file is in the repo
> - [x] it runs on every PR and on main
> - [x] it builds the project and runs all tests
> - [x] we can see test results even when a test fails
> - [x] a failing test blocks the merge
> - [x] main is set to require CI to pass before merging

**GKB-Ninja, 2026-11-28 02:30** ([comment](https://github.com/GKB-Ninja/TechOne/issues/2#issuecomment-7230200099))

> Controlled failure test are being tested at branch [SETUP-02-controlled-failure](https://github.com/GKB-Ninja/TechOne/tree/SETUP-02-controlled-failure) at PR #24

**GKB-Ninja, 2026-11-28 02:44** ([comment](https://github.com/GKB-Ninja/TechOne/issues/2#issuecomment-7230369121))

> Controlled failure test is completed at branch [SETUP-02-controlled-failure](https://github.com/GKB-Ninja/TechOne/tree/SETUP-02-controlled-failure) at PR #24. It is verified that the current CI pipeline is able to react to faulty code and take restrictive actions accordingly.

**GKB-Ninja, 2026-11-28 03:23** ([comment](https://github.com/GKB-Ninja/TechOne/issues/2#issuecomment-7230868545))

> Controlled failure test results are entered to the CI evidence log.

**GKB-Ninja, 2026-12-08 00:42** ([comment](https://github.com/GKB-Ninja/TechOne/issues/2#issuecomment-7497035964))

> **KANBAN-03 (#30)**
>
> Rule breach recorded: this card was closed on 2026-11-29 at 15:21, before PR #23 was approved (15:28) and merged, so it was Done before the Definition of Done allowed. Cards now close only when their PR is approved and merged.

## #3 SETUP-03 Run the app and database with Docker Compose

[Issue](https://github.com/GKB-Ninja/TechOne/issues/3) · Done · assigned to beytullaharslannn · started 2026-11-29, done 2026-12-01

> Anyone should be able to start the app with one command.
>
> Done when:
> - [x] docker compose up starts the app and the database
> - [x] database migrations run automatically on first start, with a seed data file ready for later cards to fill
> - [x] README says how to reset the database back to the seed data
> - [x] there's a health endpoint that returns 200 when the app and DB are up
> - [x] someone who didn't write the README follows it and gets it running

**beytullaharslannn, 2026-11-29 15:52** ([comment](https://github.com/GKB-Ninja/TechOne/issues/3#issuecomment-7256121520))

> Seed data criterion changed: SETUP-03 only adds the migrations and an empty seed file, the fake data comes with CATALOG-01 and USER-01. Added a reset step, section 8 asks for one.

**GKB-Ninja, 2026-12-08 01:15** ([comment](https://github.com/GKB-Ninja/TechOne/issues/3#issuecomment-7497838276))

> **KANBAN-03 (#30)**
>
> Rule breaches recorded:
> (1) closed on 2026-12-01 a minute before PR #25 was approved and merged;
> (2) AC5 "someone who didn't write the README follows it and gets it running" is ticked, but PR #25 asked for a confirming comment and got none.

**keremmozakca, 2026-12-13 23:58** ([comment](https://github.com/GKB-Ninja/TechOne/issues/3#issuecomment-7680234860))

> **Independent setup (last acceptance criterion)**
>
> I didn't write the README or the Docker setup. On 2026-12-13 I followed only the README on my own machine, which had never run the project before. This closes the rule breach in the Week 3 notes ("AC5 ticked with no record"). The notes planned it for 2026-12-11; I did it two days late.
>
> - Machine: Windows 11, Docker Desktop (Docker Engine 29.10.1), Docker Compose v5.8.1
> - Commit tested: `4ae8d5a` on `main`
> - Time: 31 min 53 s on my stopwatch, which I paused at times; about 42 minutes in total (23:02 to 23:44). The first `docker compose up --build` took about 7 minutes of that, mostly downloading images and Maven dependencies.
>
> **Steps and results**
>
> 1. Copied `.env.example` to `.env`: unclear, see problem 1.
> 2. `docker compose up --build`: built and started. Flyway applied 3 migrations (baseline, catalog, seed data) and the app listened on port 4567.
> 3. http://localhost:4567/health returned `{"status":"UP"}`.
> 4. http://localhost:4567/products returned the 6 seed products in 3 categories as JSON. Wireless mouse had stock 0 and `"outOfStock":true`.
> 5. Reset with `docker compose down -v` and `docker compose up --build`: the volume was removed, and on the next start Flyway applied the same 3 migrations to an empty schema. A normal restart without `-v` kept the data: "Schema "public" is up to date. No migration necessary."
> 6. Tests: `mvn verify` failed because Java and Maven aren't installed on my machine, see problem 3. I ran the tests in a Docker container instead: `BUILD SUCCESS`, 10 tests, 0 failures.
>
> **Problems and suggested fixes**
>
> 1. Step 1 was unclear: the README doesn't say what `.env` is for, or how to copy the file on Windows. I used `Copy-Item .env.example .env` in PowerShell. Fix: explain that `.env` holds local settings and is not committed, and give the copy command for Windows (PowerShell) and macOS/Linux.
> 2. The "Database changes" section sits between the setup steps (run and reset), and it wasn't clear whether I had to do anything there. It is a rule for developers, not a setup step. Fix: move it under a "For developers" heading, after the setup sections.
> 3. After the Docker-only setup it wasn't obvious that `mvn verify` needs Java and Maven installed. Fix: add a Docker alternative: `docker run --rm -v "${PWD}:/app" -w /app maven:3.9-eclipse-temurin-21 mvn verify`
>
> (2026-12-15 edit: removed the AI usage statement to keep AI usage only in docs/ai-usage.md)
> README fixes: #45

**keremmozakca, 2026-12-15 00:28** ([comment](https://github.com/GKB-Ninja/TechOne/issues/3#issuecomment-7714483379))

> Follow-up to my setup record above, as asked in the PR #45 review: output lines from that run at `4ae8d5a`.
>
> `docker compose up --build`:
> ```
> app-1  | INFO: Successfully applied 3 migrations to schema "public", now at version v2 (execution time 00:00.029s)
> ```
>
> Tests in Docker (`docker run --rm -v "${PWD}:/app" -w /app maven:3.9-eclipse-temurin-21 mvn verify`):
> ```
> [INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
> [INFO] BUILD SUCCESS
> ```

## #4 REQUIREMENTS-01 Client profile, stakeholders and first interview

[Issue](https://github.com/GKB-Ninja/TechOne/issues/4) · Done · assigned to GKB-Ninja · started 2026-12-15, done 2026-12-17

> We describe the simulated client and the people the system affects, and hold the first interview with the client role-player.
>
> Done when:
> - [x] `docs/client.md` describes the simulated client, a small technology retailer: its goals, how it works today, and who plays the client role. Nothing is presented as a real company.
> - [x] at least 3 stakeholder roles are listed with goals, conflicts, decision authority and how to contact them. At least one operates the system (store staff) and at least one is affected without using it.
> - [x] the first interview is held, and `docs/client-log.md` records the date, participants, questions, findings and decisions
> - [x] open questions are logged in `docs/client-log.md` as numbered assumptions, starting from Q1–Q8 in the architecture note (A-01 = Q1 … A-08 = Q8), each with the value we use until the client answers and the cards that depend on it

**GKB-Ninja, 2026-12-08 16:41** ([comment](https://github.com/GKB-Ninja/TechOne/issues/4#issuecomment-7518796664))

> **KANBAN-03 (#30)**
>
> The criteria now ask for a client profile file; stakeholder goals, conflicts, authority and contact; an operator and a non-user stakeholder; and a full interview record. Open questions become numbered assumptions A-01 to A-08, taken from Q1–Q8 in the DESIGN-01 architecture note (PR #29), each with the cards that depend on it. Assignment section 2 asks us to log an unresolved question with its assumption rather than invent an answer.
>
> (Corrected 2026-12-08: additionally, the description changed; the client profile must say who plays the client and present nothing as a real company; and the three named stakeholder roles (customer, staff, owner) were replaced by "at least one operator and one person affected without using the system", as assignment section 2 asks.)

**GKB-Ninja, 2026-12-30 03:47** ([comment](https://github.com/GKB-Ninja/TechOne/issues/4#issuecomment-8205214129))

> Rule breach, noted 2026-12-29: this card was closed by the merge of its PR while its boxes were still unticked. They were ticked a few minutes later. The work was reviewed and approved before the merge, so nothing has to be undone. It is under "Rule breaches" in the Week 6 notes.

## #5 REQUIREMENTS-02 First requirements baseline

[Issue](https://github.com/GKB-Ninja/TechOne/issues/5) · Done · assigned to keremmozakca · started 2026-12-20, done 2026-12-29

> The first version of the requirements, which every feature card and test traces back to.
>
> Done when:
> - [x] there are at least 6 user requirements, 12 system requirements and 4 measurable non-functional requirements
> - [x] each requirement has an ID, statement, classification (user or system, functional or non-functional, domain source), source, rationale, priority, dependencies, status, version and verification method
> - [x] each NFR has a measure, a threshold and the conditions it is measured under
> - [x] there are 2 form-based specifications for rule-heavy operations, and a decision table for return eligibility
> - [x] organisational requirements (review, CI) are listed separately from product behaviour
> - [x] conflicts and dependencies are noted, and priorities are agreed
> - [x] Feature cards affected by the baseline have their "Done when" lists updated to the explicit values, each with a comment linking the requirement and its source

**GKB-Ninja, 2026-12-08 18:59** ([comment](https://github.com/GKB-Ninja/TechOne/issues/5#issuecomment-7522687669))

> **KANBAN-03 (#30)**
>
> Changed to match assignment section 3. The description no longer says "so we can start coding" (coding has already started); the baseline is now what Feature cards and tests trace back to. Each requirement now also needs a statement, classification, rationale and dependencies, and "how we'll test it" is now "verification method". New criteria: each NFR has a measure, threshold and measurement conditions; 2 form-based specifications next to the decision table; organisational requirements (review, CI) listed separately; conflicts, dependencies and priorities recorded; and Feature cards updated to the agreed values with a comment. A teammate's review still happens through this card's PR; the review from outside the team that the assignment asks for moved to REQUIREMENTS-04 #34.

**GKB-Ninja, 2026-12-29 22:00** ([comment](https://github.com/GKB-Ninja/TechOne/issues/5#issuecomment-8196523947))

> Rule breach, noted 2026-12-29: this card moved to Ready at the 2026-12-15 check while a card blocking it was still open. Work only started after its blockers were Done, so nothing has to be undone. It is under "Rule breaches" in the Week 6 notes.

## #6 CATALOG-01 Customer views product catalogue

[Issue](https://github.com/GKB-Ninja/TechOne/issues/6) · Done · assigned to beytullaharslannn · started 2026-12-02, done 2026-12-12

> As a customer, I want to see the products and how many are available, so I can choose what to buy.
>
> Done when:
> - [x] the catalogue shows each product's name, category, price and available stock
> - [x] products with no stock are shown as out of stock
> - [x] the seed data has a small set of synthetic products in more than one category
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`

**GKB-Ninja, 2026-12-08 04:31** ([comment](https://github.com/GKB-Ninja/TechOne/issues/6#issuecomment-7502020336))

> **KANBAN-03 (#30)**
>
> "Can't be ordered" removed: ordering belongs to ORDER-01 #8. Seed products must cover more than one category, because RETURN-06 needs a second category. Added the TDD log criterion; `docs/tdd-log.md` arrives with the KANBAN-03 PR (#31). These changed while the card is In Progress, so @beytullaharslannn please check they fit what you're building and say here if not.

**beytullaharslannn, 2026-12-09 15:59** ([comment](https://github.com/GKB-Ninja/TechOne/issues/6#issuecomment-7551807912))

> Yes, the new criteria fit what I built:
>
> - Ordering is left to ORDER-01 (#8). The catalogue only shows `outOfStock`; it doesn't block anything.
> - The seed has three categories (Accessories, Displays, Laptops), so RETURN-06 has a second category to work with.
> - The Red–Green–Refactor cycle is in `docs/tdd-log.md` (PR #41).

## #7 INVENTORY-01 Staff updates product stock

[Issue](https://github.com/GKB-Ninja/TechOne/issues/7) · Done · assigned to GKB-Ninja · started 2026-12-20, done 2026-12-29

> As staff, I want to add the goods that arrived to a product's stock, or subtract what was sold at the counter, so the catalogue matches what is in the store.
>
> Done when:
> - [x] staff can add a whole number of units of 1 or more to a product's stock, or subtract one, and the catalogue shows the new stock at once
> - [x] an amount of 0, a negative amount, a fraction or an unknown product is rejected, and no stock changes
> - [x] a subtraction that would take the stock below 0 is rejected, and the stock stays the same: with stock 3, subtracting 3 leaves 0 and subtracting 4 is rejected
> - [x] the change is one conditional UPDATE, so an order placed at the same moment is never overwritten (architecture note D1)
> - [x] customers and anonymous users can't change stock (`StaffOnly`: 403 and 401)
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`

**GKB-Ninja, 2026-12-08 19:07** ([comment](https://github.com/GKB-Ninja/TechOne/issues/7#issuecomment-7522925059))

> **KANBAN-03 (#30)**
>
> Invalid values (not just negative ones) are rejected too, the catalogue must show the new value, and the TDD log criterion is added.

**keremmozakca, 2026-12-28 21:24** ([comment](https://github.com/GKB-Ninja/TechOne/issues/7#issuecomment-8160043537))

> **REQUIREMENTS-02 (#5)**
>
> Changed to match SR-9 and SR-10 in [`docs/srs.md`](https://github.com/GKB-Ninja/TechOne/blob/main/docs/srs.md) (decision K-2, confirmed by Gökhan on PR #56). Staff now add or subtract an amount instead of setting a new total. Why: in session 2 the owner said that for counter sales staff subtract what was sold, not type a new total (S2-4, corrected on 2026-12-20, [client log](https://github.com/GKB-Ninja/TechOne/blob/main/docs/client-log.md#session-2-prototype-walkthrough)). A typed total can also overwrite an order placed at the same moment and oversell (staff read 2, an order takes 1, staff type 1). New criteria: the below-0 boundary and the conditional UPDATE. `scope.md` capability 2 is changed with it (version 8).
>
> _Link updated on 2026-12-29: `docs/requirements.md` became `docs/srs.md` in REQUIREMENTS-04 (PR #62). The text above is unchanged._

**GKB-Ninja, 2026-12-29 01:00** ([comment](https://github.com/GKB-Ninja/TechOne/issues/7#issuecomment-8165660369))

> Added the unknown product to the rejected cases, from SR-9 in `docs/requirements.md`.
>
> This card's PR will also carry one small follow-up from the review of PR #56, in its own commit: a 401 and a 403 test for `/orders/<id>/deliver` (NFR-4). The behaviour already exists, so this is added coverage, not a TDD cycle.

**GKB-Ninja, 2026-12-29 03:51** ([comment](https://github.com/GKB-Ninja/TechOne/issues/7#issuecomment-8169660283))

> **One case added to SR-9** (`docs/requirements.md`, PR #60)
>
> An addition that would take the stock above 2,147,483,647 gets 400, and the stock stays the same.
>
> - Why: that is the largest number the stock column holds. SR-9 didn't say what happens above it. Without a rule, staff would have got a 503, as if the database were down.
> - Where it came from: noticed while planning the tests. I decided it on 2026-12-29 as a team proposal, like SR-9's other status codes.
>
> The criteria of this card don't change.

## #8 ORDER-01 Customer places an order within available stock

[Issue](https://github.com/GKB-Ninja/TechOne/issues/8) · Done · assigned to keremmozakca · started 2026-12-17, done 2026-12-17

> As a customer, I want to order one or more products that are in stock
>
> Done when (examples use a product with stock 5):
> - [x] ordering 3 creates the order, and stock becomes 2
> - [x] ordering 5 creates the order, and stock becomes 0
> - [x] ordering 6 is rejected as "not enough stock": no order is created and stock stays 5
> - [x] ordering any quantity of a product with stock 0 is rejected the same way
> - [x] a quantity of 0 or less is rejected, no order is created, and stock stays the same
> - [x] one order can contain several products: ordering 2 of product A (stock 5) and 1 of product B (stock 3) creates one order, and the stocks become 3 and 2
> - [x] if one product is short, the whole order is rejected and the answer says which product is short: ordering 2 of product A (stock 5) and 1 of product B (stock 0) creates no order, and the stocks stay 5 and 0
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`

**GKB-Ninja, 2026-12-08 19:13** ([comment](https://github.com/GKB-Ninja/TechOne/issues/8#issuecomment-7523090188))

> **KANBAN-03 (#30)**
>
> Kept the concrete values (stock 5: orders of 3, 5 and 6), which test below, at and above the stock. Added the out-of-stock product case, which moved here from CATALOG-01 #6, "no order is created" for invalid quantities, and the TDD log criterion.

**GKB-Ninja, 2026-12-16 18:53** ([comment](https://github.com/GKB-Ninja/TechOne/issues/8#issuecomment-7776896120))

> **REQUIREMENTS-01 (#4)**
>
> Added two criteria for orders with several products. The class diagram and sequence diagram 1 already allow them, but the criteria only covered one product. In client session 1 (S1-3, simulated client) the owner confirmed A-10 in `docs/client-log.md`: no part-orders, and the customer is told what is missing.

**GKB-Ninja, 2026-12-30 03:47** ([comment](https://github.com/GKB-Ninja/TechOne/issues/8#issuecomment-8205219823))

> Rule breach, noted 2026-12-29: this card was closed by the merge of its PR while its boxes were still unticked. They were ticked a few minutes later. The work was reviewed and approved before the merge, so nothing has to be undone. It is under "Rule breaches" in the Week 6 notes.

**keremmozakca, 2026-12-30 06:47** ([comment](https://github.com/GKB-Ninja/TechOne/issues/8#issuecomment-8209050603))

> **Criterion revised after the baseline: change CH-2**
>
> This card's criterion "if one product is short, the whole order is rejected and the answer says which product is short" is extended by change [CH-2](https://github.com/GKB-Ninja/TechOne/blob/UI-01-short-products/docs/change-log.md#ch-2-in-detail) (CR-12, UI-01 #42, PR #68), which the store owner accepted on 2026-12-30. The answer now names every short product with its name and how many are left, instead of only the first one's id. The order is still refused whole and nothing changes.
>
> This card is Done, so its list isn't edited; this comment records the change, as the working agreement asks. The tests that checked the old answer, `OrderServiceTest.shortProductRejectsTheWholeOrder` and `OrderHandlerTest.notEnoughStockGets409`, are replaced in PR #68.

## #9 ORDER-02 Two customers order the last item at the same time

[Issue](https://github.com/GKB-Ninja/TechOne/issues/9) · Done · assigned to keremmozakca · started 2026-12-29, done 2026-12-29

> As the store owner, I want the store never to sell more than it has, even when customers order at the same moment.
>
> Done when:
> - [x] when two customers order the last unit at the same time, exactly one order is created, the other customer gets an insufficient-stock error, and the stock ends at zero
> - [x] this is checked by an automated integration test against the real database, which CI runs with its own database
> - [x] the test runs the two concurrent orders 100 times in one test run, with 0 failures (NFR-3)
> - [x] the failing test is recorded before the fix, as a Red–Green–Refactor cycle in `docs/tdd-log.md`
> - [x] the Jdbc* classes are no longer excluded from coverage in `pom.xml`, and `docs/ci.md` says so

**GKB-Ninja, 2026-12-08 19:19** ([comment](https://github.com/GKB-Ninja/TechOne/issues/9#issuecomment-7523247218))

> **KANBAN-03 (#30)**
>
> Now a user story. CI has to provide a real database for this test, the test must pass reliably over repeated runs, and the Red run is recorded before the fix.

**beytullaharslannn, 2026-12-16 19:38** ([comment](https://github.com/GKB-Ninja/TechOne/issues/9#issuecomment-7778249243))

> From SETUP-04 (#27): coverage excludes the Jdbc* classes because CI has no database yet (docs/ci.md, "Coverage"). When this card adds a database to CI, remove that exclusion from pom.xml so they count again.

**keremmozakca, 2026-12-28 21:25** ([comment](https://github.com/GKB-Ninja/TechOne/issues/9#issuecomment-8160075111))

> **REQUIREMENTS-02 (#5)**
>
> "Passes reliably over repeated runs" now has its value from NFR-3 in [`docs/srs.md`](https://github.com/GKB-Ninja/TechOne/blob/main/docs/srs.md): 100 runs of the two concurrent orders in one test run, 0 failures. The client accepted this measurement condition on 2026-12-27 ([client log](https://github.com/GKB-Ninja/TechOne/blob/main/docs/client-log.md#question-round-during-requirements-02), R2-4). Source: S2-2, S2-3, CR-13.
>
> _Link updated on 2026-12-29: `docs/requirements.md` became `docs/srs.md` in REQUIREMENTS-04 (PR #62). The text above is unchanged._

**keremmozakca, 2026-12-29 03:14** ([comment](https://github.com/GKB-Ninja/TechOne/issues/9#issuecomment-8168852864))

> Two team decisions on ORDER-02, recorded here as the working agreement asks. The criteria didn't change.
>
> **1. How the Red is recorded (2026-12-29, Gökhan Koray and Beytullah: option A).** The rule this card tests (D1, the conditional UPDATE) was already in the code from ORDER-01, so the integration test passed at once. The Red commit removes `AND available_stock >= ?`, and the Green commit puts it back unchanged.
>
> Gökhan Koray corrected the first plan: the `CHECK (available_stock >= 0)` in `V2__catalog.sql` still stops the stock at 0. So the test also requires that the second customer gets the insufficient-stock answer. In the Red run all 100 runs failed on that (771d107, [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52411750405)). The Green run passed 100 of 100 (ad47790, [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52412203632)).
>
> **2. Coverage after counting the Jdbc* classes again (2026-12-29, Beytullah and Gökhan Koray: option A).** Counting them took line coverage from 98.8 % to 72.7 %, below the 80 % target in `docs/ci.md`. Instead of accepting the drop and opening a new card, ORDER-02 adds an integration test class for each repository. These test behaviour that already existed, so they are not TDD cycles; their CI run is the evidence. Coverage is now 96.6 % ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52414323385)).
>
> The tests also count toward TEST-01's "at least 3 integration tests" (#38): five integration test classes now run in CI.

## #10 ORDER-03 Simulated payment, delivery and order history

[Issue](https://github.com/GKB-Ninja/TechOne/issues/10) · Done · assigned to beytullaharslannn · started 2026-12-22, done 2026-12-28

> As a customer, I want to follow my order until it is delivered. Payment and delivery are simulated.
>
> Done when:
> - [x] an order moves Created → Paid → Shipped → Delivered, and who or what triggers each step is documented
> - [x] skipping or reversing a step is rejected, and the status stays the same
> - [x] the delivery date is saved when the order is delivered
> - [x] a customer sees their own orders and statuses, and never another customer's
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`

**GKB-Ninja, 2026-12-08 19:45** ([comment](https://github.com/GKB-Ninja/TechOne/issues/10#issuecomment-7523990986))

> **KANBAN-03 (#30)**
>
> Now a user story. Changed title and added the customer's own order list, which RETURN-01 #11 needs, and who triggers each step. For now, payment always succeeds and the simulated delivery service sets Delivered (Q4 and Q6 in the DESIGN-01 architecture note, PR #29); REQUIREMENTS-01 #4 will log them as assumptions A-04 and A-06. A rejected step leaves the status unchanged. Order cancellation stays deferred (SCOPE-01 #26).

**GKB-Ninja, 2026-12-29 01:10** ([comment](https://github.com/GKB-Ninja/TechOne/issues/10#issuecomment-8165916153))

> Found in the review of PR #56: `onlyStaffMoveAnOrder` checks 401 and 403 only for `/ship`, not for `/deliver`, and NFR-4 asks for both on every staff-only endpoint. Both paths go through the same `StaffOnly` check, so `/deliver` is protected and this card's criteria still hold. The missing test comes with INVENTORY-01's PR (#7).

## #11 RETURN-01 Customer requests a return

[Issue](https://github.com/GKB-Ninja/TechOne/issues/11) · Done · assigned to keremmozakca · started 2026-12-28, done 2026-12-29

> As a customer, I want to request a return for an item I received, within the return window.
>
> Done when (the window is 14 days from the delivery date, assumptions A-01 and A-09):
> - [x] for an order delivered on 1 March, a request on 15 March (day 14) is accepted and saved as Requested
> - [x] day 14 ends at midnight store time (Turkey, UTC+3): a request at 23:59 on 15 March is accepted, one at 00:00 on 16 March is rejected
> - [x] a request on 16 March (day 15) is rejected, and no return is created. No user, customer or staff, can accept it
> - [x] a request for an order that isn't delivered yet, or that belongs to another customer, is rejected
> - [x] a request for an item whose earlier return was Restocked or Closed is rejected too (assumption A-12 for a return closed because the item never arrived)
> - [x] a second request for the same item is rejected while the first one is Requested or Approved
> - [x] a request for an item whose earlier return was Rejected is rejected too (assumption A-02)
> - [x] the API gives each delivered order's last return day (15 March for a delivery on 1 March)
> - [x] the eligibility rules are kept in one place (decision table DT-1), and date tests use a controlled clock
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`

**GKB-Ninja, 2026-12-08 19:54** ([comment](https://github.com/GKB-Ninja/TechOne/issues/11#issuecomment-7524237184))

> **KANBAN-03 (#30)**
>
> The title no longer hard-codes 14 days. Edited the description of the card. The window and the retry-after-rejection rule are open client questions (Q1 and Q2 in the DESIGN-01 architecture note, PR #29); REQUIREMENTS-01 #4 will log them in `docs/client-log.md` as assumptions A-01 and A-02, and the criteria use those values until the client answers. RETURN-02 #12's repeated-request rule is merged in. Only the customer's own delivered order can be returned.
>
> (Corrected 2026-12-08: tdd-log criterion was added too.)

**GKB-Ninja, 2026-12-16 18:59** ([comment](https://github.com/GKB-Ninja/TechOne/issues/11#issuecomment-7777071414))

> **REQUIREMENTS-01 (#4)**
>
> Added a criterion for items whose earlier return was Restocked or Closed. The criteria only covered Requested, Approved and Rejected, so a finished return could have been requested again and added stock twice. The architecture note (D5) and the state diagram already allow only one request per item. A-01, A-02 and A-09 in `docs/client-log.md` are now confirmed (S1-6, S1-7). One case still waits for the client: a return closed because the item never arrived (A-12). Until session 2 we use "no new request". CR-2 in the proposal has the same gap; REQUIREMENTS-02 uses the new wording.

**keremmozakca, 2026-12-28 21:26** ([comment](https://github.com/GKB-Ninja/TechOne/issues/11#issuecomment-8160106897))

> **REQUIREMENTS-02 (#5)**
>
> Changed to match SR-13, SR-14 and decision table DT-1 in [`docs/srs.md`](https://github.com/GKB-Ninja/TechOne/blob/main/docs/srs.md). Added: the midnight boundary of day 14 in store time (A-09, S1-6); "no user can accept a request outside the window" (CR-15, S2-7); and the last return day for each delivered order (CR-14, S2-8). The last return day is computed here so the window rule stays in one place, and the API gives it; showing it on a page is deferred with UI-01. Sources: [client log](https://github.com/GKB-Ninja/TechOne/blob/main/docs/client-log.md), sessions 1 and 2; scenario SC-3.
>
> _Link updated on 2026-12-29: `docs/requirements.md` became `docs/srs.md` in REQUIREMENTS-04 (PR #62). The text above is unchanged._

**GKB-Ninja, 2026-12-29 00:44** ([comment](https://github.com/GKB-Ninja/TechOne/issues/11#issuecomment-8165258413))

> Rule breach, noted 2026-12-29: this card went to Ready on 2026-12-20 and In Progress on 2026-12-28 while #5 and #10 were still open. A card needs every blocker Done before Ready. Both are Done now (#10 on 2026-12-28, #5 on 2026-12-29), so the card stays In Progress and work can start. Goes under "Rule breaches" in the weekly notes.

**keremmozakca, 2026-12-30 04:14** ([comment](https://github.com/GKB-Ninja/TechOne/issues/11#issuecomment-8205826309))

> **Criterion revised after the baseline: change CH-1**
>
> The last criterion of this card, "the API gives each delivered order's last return day (15 March for a delivery on 1 March)", is revised by change [CH-1](https://github.com/GKB-Ninja/TechOne/blob/RETURN-06-laptop-window/docs/change-log.md#ch-1-in-detail) (RETURN-06, #36, PR #66). The store owner accepted it on 2026-12-30.
>
> Since CH-1, each line of a delivered order gives its own last return day: 15 March for a display or an accessory, and 31 March for a laptop, which now has 30 days. The day-14 criteria above stay for every category except laptops.
>
> This card is Done, so its list isn't edited. This comment records the change, as the working agreement asks. The test that checked the old criterion, `OrderHandlerTest.deliveredOrderGivesItsLastReturnDay`, is replaced by `eachLineGivesItsLastReturnDay`.

## #12 RETURN-02 Reject repeated return request for same item

[Issue](https://github.com/GKB-Ninja/TechOne/issues/12) · not on the board, closed as not planned · assigned to nobody

> Done when:
> - [ ] if there's already an open or approved return for an item, a second one is rejected
> - [ ] we decide with the client whether you can try again after a rejected return, and test that

**GKB-Ninja, 2026-12-07 23:50** ([comment](https://github.com/GKB-Ninja/TechOne/issues/12#issuecomment-7495714720))

> **KANBAN-03 (#30)**
>
> Merged into RETURN-01 (#11): rejecting a repeated return request is part of return eligibility. Whether a customer can try again after a rejection is still an open client question: it is Q2 in the DESIGN-01 architecture note (PR #29, assumed "no" for now), and REQUIREMENTS-01 (#4) will log it in `docs/client-log.md` as assumption A-02.
>
> (Corrected 2026-12-08: the first version said this was already logged in `docs/client-log.md`, which doesn't exist yet.)

## #13 RETURN-03 Only staff can approve or reject returns

[Issue](https://github.com/GKB-Ninja/TechOne/issues/13) · Done · assigned to beytullaharslannn · started 2026-12-29, done 2026-12-29

> As staff, I want to approve or reject return requests, so only eligible items come back.
>
> Done when:
> - [x] staff can approve a Requested return
> - [x] staff can reject a Requested return with a reason, and the customer can see the reason. A rejection without a reason is refused.
> - [x] customers and anonymous users can't approve or reject a return (403 and 401)
> - [x] deciding a return that is not Requested is rejected, and nothing changes
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`

**GKB-Ninja, 2026-12-08 20:11** ([comment](https://github.com/GKB-Ninja/TechOne/issues/13#issuecomment-7524713737))

> **KANBAN-03 (#30)**
>
> A rejection needs a reason the customer can see, and deciding a return that isn't Requested is refused. "Who and when" is now saved by RETURN-05 #15's status history. Changed the description to better fit the card.
>
> (Corrected 2026-12-08: tdd-log criterion was added too.)

**GKB-Ninja, 2026-12-29 01:04** ([comment](https://github.com/GKB-Ninja/TechOne/issues/13#issuecomment-8165783855))

> Criteria refined to match `docs/requirements.md` (REQUIREMENTS-02, PR #56). A staff-only action answers 403 to a customer and 401 without a valid session (SR-2, NFR-4). On RETURN-04, "damaged" is now "damaged or incomplete" (SR-16, S1-10). The rules themselves don't change.

**beytullaharslannn, 2026-12-29 14:02** ([comment](https://github.com/GKB-Ninja/TechOne/issues/13#issuecomment-8183300751))

> A-13 is answered (Gökhan Koray as the client, 2026-12-29): staff reject a return only when the customer says the request was a mistake, and approve everything else. The answer is in docs/client-log.md, "Question during RETURN-03" (PR #61). The criteria don't change.

## #14 RETURN-04 Approved return restores item to stock

[Issue](https://github.com/GKB-Ninja/TechOne/issues/14) · Done · assigned to GKB-Ninja · started 2026-12-29, done 2026-12-29

> As staff, I want an approved item that comes back in good condition to go back into stock.
>
> Done when:
> - [x] when staff record an approved return of 1 unit as received in good condition and the stock is 3, the stock becomes 4 and the return becomes Restocked
> - [x] when staff record it as damaged or incomplete instead, the stock stays at 3 and the return becomes Closed
> - [x] when staff record an approved return as never received, the stock stays at 3 and the return becomes Closed
> - [x] recording the same return again leaves the stock at 4: a return can never add stock twice
> - [x] customers and anonymous users can't restock or close returns (403 and 401)
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`

**GKB-Ninja, 2026-12-08 20:17** ([comment](https://github.com/GKB-Ninja/TechOne/issues/14#issuecomment-7524891235))

> **KANBAN-03 (#30)**
>
> Added a description. Kept the original concrete example (stock 3, one returned unit) as boundary checks. "Marks it received and OK" is now staff recording the item's condition, with no separate Received state (Q8 in the DESIGN-01 architecture note, PR #29; REQUIREMENTS-01 #4 will log it as assumption A-08). Customers can't restock or close returns. Added the TDD log criterion.

**GKB-Ninja, 2026-12-16 18:36** ([comment](https://github.com/GKB-Ninja/TechOne/issues/14#issuecomment-7776363175))

> **REQUIREMENTS-01 (#4)**
>
> Added the "never received" criterion. In client session 1 (S1-10, simulated client) the owner said an approved return shouldn't stay open forever if the item never arrives. Assumption A-11 in `docs/client-log.md` changed from "it stays Approved" to "staff can close it by hand".

**GKB-Ninja, 2026-12-29 01:03** ([comment](https://github.com/GKB-Ninja/TechOne/issues/14#issuecomment-8165736331))

> Criteria refined to match `docs/requirements.md` (REQUIREMENTS-02, PR #56). A staff-only action answers 403 to a customer and 401 without a valid session (SR-2, NFR-4). On RETURN-04, "damaged" is now "damaged or incomplete" (SR-16, S1-10). The rules themselves don't change.

## #15 RETURN-05 Return status lifecycle and tracking

[Issue](https://github.com/GKB-Ninja/TechOne/issues/15) · Done · assigned to beytullaharslannn · started 2026-12-29, done 2026-12-29

> As a customer, I want to see where my return is. As staff, I want to see the returns waiting for a decision.
>
> Done when:
> - [x] only the transitions in the state diagram are allowed (Requested → Approved or Rejected, Approved → Restocked or Closed). Any other change is rejected, and the status stays the same.
> - [x] every status change is saved with the time and the user who made it
> - [x] a customer sees their own returns only, each with the order and item, the current status with the date of every change, the reason if it was rejected, what to do after approval (send or bring the item; the return is closed if it doesn't arrive) and why it was closed (damaged or never received)
> - [x] a customer doesn't see which member of staff decided
> - [x] only staff see the list of returns waiting for a decision (customers get 403, anonymous users 401)
> - [x] the code and the state diagram agree, and a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`

**GKB-Ninja, 2026-12-08 20:02** ([comment](https://github.com/GKB-Ninja/TechOne/issues/15#issuecomment-7524468057))

> **KANBAN-03 (#30)**
>
> Now built before RETURN-03 #13 and RETURN-04 #14. It owns the allowed transitions, the status history and both status views; the other two add who may make each change and what the change does. There is no separate Received state (Q8 in the DESIGN-01 architecture note, PR #29; REQUIREMENTS-01 will log it as assumption A-08). Changed the title and description to better fit the card.
>
> (Corrected 2026-12-08: tdd-log criterion was added too.)

**GKB-Ninja, 2026-12-16 18:37** ([comment](https://github.com/GKB-Ninja/TechOne/issues/15#issuecomment-7776409552))

> **REQUIREMENTS-01 (#4)**
>
> A-11 in `docs/client-log.md` changed (S1-10). Staff can close an Approved return whose item never arrived.
> It uses the existing Approved → Closed step, so the criteria and the state diagram stay the same.

**keremmozakca, 2026-12-28 21:29** ([comment](https://github.com/GKB-Ninja/TechOne/issues/15#issuecomment-8160181506))

> **REQUIREMENTS-02 (#5)**
>
> Changed to match SR-17 and SR-18 in [`docs/srs.md`](https://github.com/GKB-Ninja/TechOne/blob/main/docs/srs.md). The customer's view of a return now lists what the owner asked for in session 2 (S2-8, S2-9; candidates CR-16 and CR-17, [client log](https://github.com/GKB-Ninja/TechOne/blob/main/docs/client-log.md#session-2-prototype-walkthrough)), and says that the customer doesn't see who decided; that stays recorded for the owner (CR-7).
>
> _Link updated on 2026-12-29: `docs/requirements.md` became `docs/srs.md` in REQUIREMENTS-04 (PR #62). The text above is unchanged._

**GKB-Ninja, 2026-12-29 00:51** ([comment](https://github.com/GKB-Ninja/TechOne/issues/15#issuecomment-8165452120))

> Rule breach, noted 2026-12-29: this card has been in Ready since 2026-12-20 while its blocker RETURN-01 (#11) is open. Moved back to Backlog until #11 is Done. Goes under "Rule breaches" in the weekly notes.

**GKB-Ninja, 2026-12-29 01:02** ([comment](https://github.com/GKB-Ninja/TechOne/issues/15#issuecomment-8165718637))

> Criteria refined to match `docs/requirements.md` (REQUIREMENTS-02, PR #56). A staff-only action answers 403 to a customer and 401 without a valid session (SR-2, NFR-4). On RETURN-04, "damaged" is now "damaged or incomplete" (SR-16, S1-10). The rules themselves don't change.

## #16 KANBAN-01 Board rules, Definition of Done and flow tracking

[Issue](https://github.com/GKB-Ninja/TechOne/issues/16) · Done · assigned to beytullaharslannn · started 2026-11-24, done 2026-12-08

> We need written rules for how our board works and a way to track our flow.
>
> Done when:
> - [x] README links to the working agreement: what a card is, when it can move, WIP limits and what we do when one is full
> - [x] blocked cards get a blocked label and a comment with the reason
> - [x] Definition of Done is written and everyone agreed to it
> - [x] cards have Start date and Done date fields, cycle time counts from In Progress to Done
> - [x] we picked a day for our weekly 45 minute check on Tuesday and made a notes file in the repo for it

**GKB-Ninja, 2026-12-08 02:11** ([comment](https://github.com/GKB-Ninja/TechOne/issues/16#issuecomment-7499107579))

> **KANBAN-03 (#30)**
>
> Rule breach recorded: this card was closed on 2026-11-24 before all its criteria were true, which broke our Definition of Done ("all acceptance criteria are checked"). AC5's notes file (`docs/weekly-notes.md`) only arrived with KANBAN-02 (PR #22) on 2026-11-27, and AC2's `blocked` label was never created, so blocked cards couldn't get it (see #1). The label was created on 2026-12-08 in KANBAN-03, so every criterion is true from that date and the Done date moves from 11-24 to 12-08.
> AC1 is also reworded from "README has a working agreement" to "README links to the working agreement": the agreement lives in `docs/working-agreement.md` and the README links it.
> AC3 ("everyone agreed" to the Definition of Done) has no written record from Kerem; the KANBAN-03 PR asks all three of us to approve the updated Definition of Done.

## #17 USER-01 Customer and staff accounts

[Issue](https://github.com/GKB-Ninja/TechOne/issues/17) · Done · assigned to keremmozakca · started 2026-12-09, done 2026-12-15

> As the store owner, I want only staff to change stock and decide returns, so customers can't change store data.
>
> Done when:
> - [x] the seed data has synthetic customer and staff accounts, and no real personal data or plain-text passwords are in the repo
> - [x] a user signs in, and the app knows whether they are a customer or staff
> - [x] staff-only actions are refused for customers and anonymous users, and nothing changes
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`

**GKB-Ninja, 2026-12-08 17:02** ([comment](https://github.com/GKB-Ninja/TechOne/issues/17#issuecomment-7519367940))

> **KANBAN-03 (#30)**
>
> Now a user story. Covers how a user signs in, no real personal data or plain-text passwords, and refusing anonymous users. Added the TDD log criterion.

**keremmozakca, 2026-12-13 22:43** ([comment](https://github.com/GKB-Ninja/TechOne/issues/17#issuecomment-7679101140))

> Rule note: I started work on 2026-12-09 but only moved the card to In Progress on 2026-12-12. The Start date shows the day work actually started (12-09). It goes under "Rule breaches" in the Week 4 notes.

**keremmozakca, 2026-12-14 00:57** ([comment](https://github.com/GKB-Ninja/TechOne/issues/17#issuecomment-7681153378))

> Approach agreed with the team on 2026-12-14 (group chat):
> - Criterion 3: no staff-only action exists yet (INVENTORY-01, RETURN-03). USER-01 adds a reusable staff-only check and proves it with a stand-in action: an anonymous user gets 401, a customer gets 403, and the action never runs. INVENTORY-01 and RETURN-03 will use the same check.
> - JSON: we add the Gson library to read the sign-in request. The decision goes into the architecture note as D6 in the USER-01 PR.

**beytullaharslannn, 2026-12-16 18:44** ([comment](https://github.com/GKB-Ninja/TechOne/issues/17#issuecomment-7776637943))

> Rule breach: closed on 2026-12-15 before PR #46 was approved and merged (same day). After the merge it stayed in Review, so I ticked the criteria (checked in my PR #46 review) and moved it to Done to free the Review column. Goes under Rule breaches in the Week 4 notes.

## #18 DESIGN-01 UML diagrams and architecture

[Issue](https://github.com/GKB-Ninja/TechOne/issues/18) · Done · assigned to beytullaharslannn · started 2026-12-02, done 2026-12-09

> Draw the diagrams the course asks for and the architecture behind them.
>
> Done when:
> - [x] use case diagram with the system boundary and actors
> - [x] class diagram for the core domain with the relationships and multiplicities that matter
> - [x] 2 sequence diagrams, at least one with a failure or alternative path
> - [x] state diagram for the return request with every allowed transition
> - [x] architecture note with responsibilities, interfaces, at least 2 decisions with trade-offs, and a table of how our tools connect
> - [x] names in the diagrams match the cards (order and return states, card IDs)

**GKB-Ninja, 2026-12-08 05:35** ([comment](https://github.com/GKB-Ninja/TechOne/issues/18#issuecomment-7503670332))

> **KANBAN-03 (#30)**
>
> Criteria rewritten to match what PR #29 delivers. "Keep them matching the code" moved to REPORT-02 #33 as a final check, and replacing card IDs with requirement IDs moved to REQUIREMENTS-04 #34. New: a table of how our tools connect, and names that match the cards. Q1–Q8 in the architecture note will be logged as assumptions A-01 to A-08 by REQUIREMENTS-01 (#4). @beytullaharslannn the PR #29 review will check against these criteria.

**beytullaharslannn, 2026-12-09 00:16** ([comment](https://github.com/GKB-Ninja/TechOne/issues/18#issuecomment-7531503453))

> Updated PR #29 to the new criteria; evidence for each box is in the PR description. Ready for re-review.

## #19 REQUIREMENTS-03 Scenarios and second elicitation round

[Issue](https://github.com/GKB-Ninja/TechOne/issues/19) · Done · assigned to beytullaharslannn · started 2026-12-18, done 2026-12-20

> One interview isn't enough. We use a second technique and turn what we learn into detailed scenarios.
>
> Done when:
> - [x] a second technique is used, such as analysing real store return policies or walking the client role-player through a prototype, and what we looked at is recorded
> - [x] the findings are written as requirement candidates, each with its source
> - [x] at least 3 detailed scenarios are written, each with the initial state, normal flow, exceptions, concurrent activity where relevant, and the final state (for example: a normal order, an order with insufficient stock, a return after the deadline)
> - [x] at least one ambiguous or conflicting expectation is resolved, and the decision is recorded

**GKB-Ninja, 2026-12-08 18:43** ([comment](https://github.com/GKB-Ninja/TechOne/issues/19#issuecomment-7522248708))

> **KANBAN-03 (#30)**
>
> Scenarios now need the structure the assignment asks for (initial state, flow, exceptions, concurrency, final state), plus at least one recorded decision on an ambiguous or conflicting expectation.

**GKB-Ninja, 2026-12-29 22:01** ([comment](https://github.com/GKB-Ninja/TechOne/issues/19#issuecomment-8196547070))

> Rule breach, noted 2026-12-29: this card moved to Ready at the 2026-12-15 check while a card blocking it was still open. Work only started after its blockers were Done, so nothing has to be undone. It is under "Rule breaches" in the Week 6 notes.

**GKB-Ninja, 2026-12-30 03:48** ([comment](https://github.com/GKB-Ninja/TechOne/issues/19#issuecomment-8205230371))

> Rule breach, noted 2026-12-29: this card was closed by the merge of its PR while its boxes were still unticked. They were ticked a few minutes later. The work was reviewed and approved before the merge, so nothing has to be undone. It is under "Rule breaches" in the Week 6 notes.

## #21 KANBAN-02 Add AI usage log, weekly notes and dependency map to the repo

[Issue](https://github.com/GKB-Ninja/TechOne/issues/21) · Done · assigned to beytullaharslannn · started 2026-11-25, done 2026-11-27

> The assignment asks us to record AI use and to keep evidence of our weekly improvement talks.
>
> Done when:
> - [x] docs/ai-usage.md is in the repo with everything we used AI for so far
> - [x] docs/weekly-notes.md is in the repo with the template
> - [x] docs/dependency-map.md is in the repo
> - [x] everyone knows to add a row to ai-usage.md whenever AI output ends up in our work

**GKB-Ninja, 2026-12-08 02:25** ([comment](https://github.com/GKB-Ninja/TechOne/issues/21#issuecomment-7499402481))

> **KANBAN-03 (#30)**
>
> Done date corrected from 2026-11-25 to 2026-11-27: PR #22 merged on 11-27, and a card is Done only after its PR merges (Definition of Done).

## #26 SCOPE-01 Scope, MVP, feasibility, risk register and proposal

[Issue](https://github.com/GKB-Ninja/TechOne/issues/26) · Done · assigned to GKB-Ninja · started 2026-12-09, done 2026-12-13

> We write down what the system does and doesn't do, check that it fits in six weeks, list what could go wrong, and write the project proposal.
>
> Done when:
> - [x] `docs/scope.md` has the problem, the intended outcome, the system boundary and the interfaces (browser pages, JSON API, simulated payment, delivery, etc.)
> - [x] the MVP lists the core capabilities (catalogue, inventory, orders, return requests, return approval and restock, return status) and 2–3 deferred features
> - [x] the out-of-scope list includes payment gateways, external marketplace integration, warranty repair and real couriers
> - [x] the feasibility check covers technology, team skills, data, infrastructure, time and access to external systems
> - [x] `docs/risks.md` gives an owner, likelihood, impact and mitigation for each risk
> - [x] `docs/proposal.md` covers team and method, client profile, problem, expected value, system boundary, core capabilities, deferred features, stakeholders, initial risks, stack and toolchain, three candidate requirements, one preliminary scenario, one testable rule, and how we get feedback and independent review
> - [x] after review, the proposal is submitted for scope approval, and a comment on this card says so
> - [x] the scope decisions made in this card are on the board: the browser page cards (UI-01, UI-02) exist, and the dependency map shows them
> - [x] the proposal, `scope.md` and the README agree on scope and stack, and the README links the proposal, `scope.md` and `risks.md`

**GKB-Ninja, 2026-12-08 16:54** ([comment](https://github.com/GKB-Ninja/TechOne/issues/26#issuecomment-7519152810))

> **KANBAN-03 (#30)**
>
> Added a description. Risks go in `docs/risks.md`. "Top risks reviewed at every weekly check" moves to the working agreement (KANBAN-03 PR #31), because it never finishes. Added a check that the proposal, scope.md and README agree. REPORT-01 (#32) is now blocked by this card.
>
> (Corrected 2026-12-08: additionally, the MVP now also includes restocking, and the scope must name 2–3 deferred features (assignment section 2)

**GKB-Ninja, 2026-12-12 15:18** ([comment](https://github.com/GKB-Ninja/TechOne/issues/26#issuecomment-7651443321))

> REPORT-01 #32 was closed as not planned (no mid-project report, instructor 2026-12-09), so this card no longer blocks it.

**GKB-Ninja, 2026-12-13 19:13** ([comment](https://github.com/GKB-Ninja/TechOne/issues/26#issuecomment-7675719096))

> Criteria changed while In Progress (2026-12-13). This is before the requirements baseline, so it is normal refinement (working agreement, "Changing a card's criteria").
>
> - **Proposal.** The last criterion referenced "the proposal," so `docs/proposal.md` (submitted after review) is now included in this card. The title now ends with "and proposal."
> - **Browser pages.** We decided that the MVP gets minimal browser pages. Assignment section 2 says scope changes must appear in the backlog, so this card now also creates UI-01 #42 and UI-02 #43 and adds them to the dependency map. The interfaces criterion now names the pages and the JSON API.
> - **Size.** These additions make the card bigger than 1–2 days of work. This goes in the Week 4 notes.

**GKB-Ninja, 2026-12-13 19:15** ([comment](https://github.com/GKB-Ninja/TechOne/issues/26#issuecomment-7675748794))

> Rule breach recorded: this card moved to In Progress on 2026-12-09 (Start date 12-09) but had no assignee (forgot to add) until 2026-12-12, although the working agreement says to assign yourself when you pull a card. The assignee is set now. It goes under "Rule breaches" in the Week 4 notes.

**GKB-Ninja, 2026-12-13 21:26** ([comment](https://github.com/GKB-Ninja/TechOne/issues/26#issuecomment-7677789570))

> Proposal submitted for scope approval via MS Teams. When reply comes, we save it in `docs/evidence/instructor/`, add it to the "Instructor decisions" table in `docs/scope.md`, and post a comment here linking to it.

**GKB-Ninja, 2026-12-16 21:31** ([comment](https://github.com/GKB-Ninja/TechOne/issues/26#issuecomment-7781460693))

> The instructor answered with a like (👍) on our MS Teams message, with no written reply. We take the scope as approved. Saved in `docs/evidence/instructor/2026-12-16-scope-approval.md` and added to "Instructor decisions" in `docs/scope.md` (PR #50).

## #27 SETUP-04 CI reports coverage and builds a versioned image

[Issue](https://github.com/GKB-Ninja/TechOne/issues/27) · Done · assigned to beytullaharslannn · started 2026-12-15, done 2026-12-16

> CI should show how much of the business logic is tested, package every good build, and keep its evidence readable and available until final delivery.
>
> Done when:
> - [x] CI reports line coverage for the business logic, and `docs/ci.md` says what is counted, what is excluded, and the 80% target
> - [x] CI builds a Docker image tagged with the commit hash and stores it in a registry
> - [x] no image is built when the build or a test fails
> - [x] CI keeps raw test reports for 90 days, and `docs/ci.md` says so
> - [x] a `.gitattributes` file makes Git store text files with LF line endings, and the existing files are renormalized in a separate commit, so diffs only show real changes
> - [x] CI fails when a committed file is stored with CRLF line endings, shown once with a labelled controlled exercise that has its own defect-log row and CI evidence log rows
> - [x] the test reports of the evidence runs from before this change (the runs linked in the CI evidence log) are downloaded before they expire and kept in `docs/evidence/ci-reports/`, linked from the CI evidence log
> - [x] `docs/ci.md` describes the new steps (coverage report, image build, where the image is stored and how to pull it), and its "Not in this pipeline yet" table no longer lists what this card delivers

**GKB-Ninja, 2026-12-08 18:29** ([comment](https://github.com/GKB-Ninja/TechOne/issues/27#issuecomment-7521823236))

> **KANBAN-03 (#30)**
>
> Renamed from CI-01, whose title was a sentence fragment, and added a description. Deployment moved to SETUP-05 #35. This card now keeps coverage and the versioned image, and adds 90-day test report retention and a .gitattributes line-ending rule with a CI check that fails on CRLF line endings, proven once with a labelled controlled exercise (PRs #23 and #28 showed whole files rewritten by line endings). The retention change doesn't extend earlier runs, so this card also preserves the test reports from our evidence runs before they expire at the end of their 30-day lifespan. The docs criterion now says what docs/ci.md must cover.

**beytullaharslannn, 2026-12-16 20:41** ([comment](https://github.com/GKB-Ninja/TechOne/issues/27#issuecomment-7780071415))

> Done. PR #47 merged; the main run pushed ghcr.io/gkb-ninja/techone:c994cde1d42a5563ccf778c9e8f7b8d9ec618a29, and it can be pulled without logging in: https://github.com/GKB-Ninja/TechOne/actions/runs/49851745108

## #30 KANBAN-03 Review and fix the board and repo docs against the project document

[Issue](https://github.com/GKB-Ninja/TechOne/issues/30) · Done · assigned to GKB-Ninja · started 2026-12-04, done 2026-12-08

> We go through every card and the repo files so they are consistent with each other and the board covers everything the project document asks for.
>
> Done when:
> - [x] every existing card is checked against the project document and is rewritten, split, merged or closed with a comment saying why
> - [x] every deliverable in the project document has a card, or a recurring rule in the working agreement
> - [x] all cards use the same format: the title starts with the card ID; the body has the description and "Done when"; issue type, label and blocked-by are set in the sidebar, and the repo's labels are exactly the ones in the working agreement
> - [x] the repo docs match the new board: working agreement, dependency map, docs/ci.md and README
> - [x] the templates the new rules point to are in the repo: PR template, docs/tdd-log.md, docs/defect-log.md
> - [x] Done cards with unmet or reworded criteria, or wrong dates, are fixed, and each change is commented on the card

**GKB-Ninja, 2026-12-08 03:57** ([comment](https://github.com/GKB-Ninja/TechOne/issues/30#issuecomment-7501286307))

> Rule breach recorded: this card was created and moved straight to In Progress on 2026-12-04, when our rules only allowed pulling from Ready. We did it because the board didn't cover the assignment and we didn't want more cards pulled from it while it was wrong. The expedite rule was written afterwards in this card's PR; the expedite label is applied now to show how it would be treated under that rule. The work also turned out larger than our 1–2 day card size.

**GKB-Ninja, 2026-12-08 21:43** ([comment](https://github.com/GKB-Ninja/TechOne/issues/30#issuecomment-7527299260))

> Board rework:
>
> - New cards: REQUIREMENTS-04 #34, REPORT-01 #32, SETUP-05 #35, RETURN-06 #36, TEST-02 #37, TEST-01 #38, RELEASE-01 #39, REPORT-02 #33
> - Rewritten: #4 #5 #6 #7 #8 #9 #10 #11 #13 #14 #15 #17 #18 #19 #26 #30
> - Renamed: CI-01 → SETUP-04 #27; its deployment part was split out into SETUP-05 (#35)
> - Closed: RETURN-02 (#12), merged into RETURN-01 (#11)
> - Done-card fixes: SETUP-01 #1, SETUP-02 #2, SETUP-03 #3, KANBAN-01 #16, KANBAN-02 #21
> - This card itself, changed on 2026-12-08 from its original version: the title and description now cover the repo docs as well as the cards; recurring practices count as rules in the working agreement instead of needing cards (AC2); the format criterion uses the sidebar fields (AC3); the dependency map moved into a new criterion with the other repo docs (AC4); and criteria were added for the templates (AC5) and for fixing Done cards (AC6). "Small enough for 1–2 days" moved to the working agreement, which now checks card size when a card moves to Ready, so the Backlog cards haven't all been sized yet.
> - Repo changes: PR #31

**GKB-Ninja, 2026-12-08 22:55** ([comment](https://github.com/GKB-Ninja/TechOne/issues/30#issuecomment-7529346320))

> All criteria met. PR #31 merged on 2026-12-08, reviewed by @beytullaharslannn, @keremmozakca's review still open, see Week 3 notes. Board changes are listed in the summary comment above. Closed by hand because the PR only refs this card (working agreement).

**GKB-Ninja, 2026-12-09 01:10** ([comment](https://github.com/GKB-Ninja/TechOne/issues/30#issuecomment-7532841445))

> Kerem reviewed the PR after the merge on 2026-12-08 (comment on PR #31) and agrees with the working agreement changes, so the changes are now agreed by all three of us.

## #32 REPORT-01 Week 3 integrated progress report

[Issue](https://github.com/GKB-Ninja/TechOne/issues/32) · not on the board, closed as not planned · assigned to nobody

> The integrated progress report, due at the end of project week 3.
>
> Done when:
> - [ ] it covers the updated feasibility, requirements and design, the working increment, the TDD and CI history, the first checks of the NFRs that the current increment allows (or which ones can't be checked yet and why), a forecast of the remaining scope, and the approved requirement change
> - [ ] it gives flow numbers from the board (WIP, throughput, cycle time, card age), one bottleneck we saw, and the action we took
> - [ ] the top risks are reviewed
> - [ ] it links to versioned artifacts instead of pasting screenshots, and it is submitted on time

**GKB-Ninja, 2026-12-08 05:23** ([comment](https://github.com/GKB-Ninja/TechOne/issues/32#issuecomment-7503309567))

> **KANBAN-03 (#30)**
>
> Covers assignment section 10 (week 3 integrated progress report).

**GKB-Ninja, 2026-12-12 15:12** ([comment](https://github.com/GKB-Ninja/TechOne/issues/32#issuecomment-7651353250))

> Closed as not planned: the instructor confirmed on 2026-12-09 in person on campus that there is no mid-project report to hand in, although assignment section 10 lists one for week 3. Its process content is in the weekly notes (Week 3: flow numbers, bottleneck and action, risk review).

## #33 REPORT-02 Final report and evidence index

[Issue](https://github.com/GKB-Ninja/TechOne/issues/33) · In Progress · assigned to GKB-Ninja · started 2026-12-30, done -

> The final delivery: everything the instructor needs to grade us, in one place, due at the end of project week 6.
>
> Done when:
> - [ ] `docs/evidence-index.md` links the repo, board, SRS, diagrams, decisions, client log, change log, TDD log, test and coverage reports, CI history, deployment guide, defect log and contribution records. It names the release tag and commit used for grading, and we have checked that the instructor can open everything.
> - [ ] the final report covers scope, decisions, deviations from the plan, requirement changes, test results, unresolved limitations, process learning, and 2 process improvements with before-and-after evidence
> - [ ] the change log shows at least 2 real changes (if there is only one, the report says so), and the diagrams are checked against the code, with the changes explained
> - [ ] a contribution table shows each member's requirements, tests, code and review work. The TDD log has at least max(5, team size) cycles, with every member in at least one.
> - [ ] a short quick-start guide for customers and staff is in the repo
> - [ ] an export of the board and key evidence is saved, and the other project documents are up to date with `v1.0.0`, with the fixes listed in the pull request

**GKB-Ninja, 2026-12-08 05:27** ([comment](https://github.com/GKB-Ninja/TechOne/issues/33#issuecomment-7503434276))

> **KANBAN-03 (#30)**
>
> Covers assignment sections 6 (contributions), 9 (process improvements), 10 (evidence index, final report) and 11 (demo).

**GKB-Ninja, 2026-12-12 15:17** ([comment](https://github.com/GKB-Ninja/TechOne/issues/33#issuecomment-7651425159))

> REPORT-01 #32 was closed as not planned (no mid-project report, instructor 2026-12-09), so it no longer blocks this card.

**GKB-Ninja, 2027-01-01 02:21** ([comment](https://github.com/GKB-Ninja/TechOne/issues/33#issuecomment-8267881710))

> Criteria changed: the rehearsal of the demo is gone, and "demo" is out of the title. The instructor said in class that there is no final presentation, for any team. This card's pull request adds that to the Instructor decisions in docs/scope.md. The export stays. The other project documents are brought up to date. While writing the report we found entries that were missing or out of date, such as D-15 and D-16 in the defect log, so fixing them became part of this card.

## #34 REQUIREMENTS-04 SRS, independent review and change log

[Issue](https://github.com/GKB-Ninja/TechOne/issues/34) · Done · assigned to keremmozakca · started 2026-12-29, done 2026-12-29

> We put the requirements and models into one SRS, have someone outside the team review it, and start tracking changes from that baseline.
>
> Done when:
> - [x] `docs/srs.md` follows the Chapter 4 structure: introduction, scope, stakeholders, glossary, user and system requirements, interfaces, models, non-functional requirements, assumptions and change history. The diagrams name the requirement IDs they relate to, replacing the card IDs used in DESIGN-01.
> - [x] an independent reviewer (the instructor, another team or a role-player) checks it for validity, consistency, completeness, realism, verifiability, comprehensibility and traceability, and the issues and decisions are recorded
> - [x] the reviewed version is tagged as the requirements baseline
> - [x] `docs/change-log.md` is started, with columns for request ID, requester, reason, affected requirements, impact, decision and status
> - [x] `docs/traceability.md` links each requirement to its card and its tests

**GKB-Ninja, 2026-12-08 05:33** ([comment](https://github.com/GKB-Ninja/TechOne/issues/34#issuecomment-7503603594))

> **KANBAN-03 (#30)**
>
> Covers assignment sections 3 (validation, change log) and 4 (SRS).

**GKB-Ninja, 2026-12-29 03:54** ([comment](https://github.com/GKB-Ninja/TechOne/issues/34#issuecomment-8169739592))

> PR #60 (INVENTORY-01) changes `docs/requirements.md`: new statuses and tests, and a new case in SR-9. Please use the version on `main` for the SRS once it's merged.
>
> This card also updates the diagrams, so these could go with it:
> - Sequence diagram, request return: it looks for an earlier request first, and answers "422 Unprocessable" when the return isn't eligible. DT-1 and the code look for an earlier request last, and FS-1 says 409.
> - Class diagram: `Product` has `description: String`. The code and `V2__catalog.sql` don't have it.
> - Architecture overview: the legend says "Blue: planned", but most of the blue classes are in the code now.
> - `docs/requirements.md` says "Status: proposed, for team review", but PR #56 is merged.

**keremmozakca, 2026-12-29 14:57** ([comment](https://github.com/GKB-Ninja/TechOne/issues/34#issuecomment-8184693349))

> Decisions for REQUIREMENTS-04, agreed on 2026-12-29. The criteria don't change.
>
> **Independent review.** Gökhan Koray Bülbül reviews the SRS in role, as the client role-player, as the [proposal](https://github.com/GKB-Ninja/TechOne/blob/main/docs/proposal.md#feedback-and-independent-review) plans. No other team reviews it. The assignment allows "an agreed role-player" (section 2). Gökhan is also a team member, so the SRS and the final report say so, and the review record lists his issues and our decisions, as section 3 asks.
>
> **How `docs/srs.md` is made.** `docs/requirements.md` becomes `docs/srs.md`, so the user and system requirements are inside the SRS, as section 4 and this card ask.
> - The move waits until PR #61 (RETURN-03) is merged, because #61 also changes `docs/requirements.md`. It is done from the `main` of that moment.
> - The move is its own commit with only `git mv`, so Git keeps the file's history. The links and the new sections come in later commits.
> - Text that is already in another file isn't copied: the SRS gives a short summary and a link. Scope and interfaces link to `scope.md`, stakeholders to `client.md`, assumptions to `client-log.md` and the diagrams to `architecture-note.md`. The glossary is the only new section written from scratch.
> - Links to the old name are updated in 7 documents and in `ReturnEligibility.java`. The 2026-12-27 row of `docs/ai-usage.md` keeps the old name, because it records that day. Once the move is on `main`, the comments on #7, #9, #11, #15, #42 and #43 that link the file are updated too.
>
> **Wording to fix with the move.** `docs/requirements.md` says the baseline is "reviewed from outside the team". That changes to the role-player review above.

**keremmozakca, 2026-12-29 17:18** ([comment](https://github.com/GKB-Ninja/TechOne/issues/34#issuecomment-8188480400))

> **Baseline tagged.** `requirements-baseline-1` points to b7912f8, the merge of PR #62, whose CI run on `main` is green ([run 52537629859](https://github.com/GKB-Ninja/TechOne/actions/runs/52537629859), 422 tests, deploy to test passed). It is `docs/srs.md` as Gökhan Koray reviewed it in role as the owner, with the fixes from his reviews ([`docs/srs-review.md`](https://github.com/GKB-Ninja/TechOne/blob/main/docs/srs-review.md)). From now on, a requirement changes only through [`docs/change-log.md`](https://github.com/GKB-Ninja/TechOne/blob/main/docs/change-log.md).
>
> All five criteria are met, so the card is closed by hand: PR #62 used "Refs #34" because the tag could only be set after the merge.

## #35 SETUP-05 Deploy to the test environment

[Issue](https://github.com/GKB-Ninja/TechOne/issues/35) · Done · assigned to beytullaharslannn · started 2026-12-16, done 2026-12-18

> A good build from main gets deployed to a test environment without hand-copying anything.
>
> Done when:
> - [x] an image from main is deployed to the test environment, either automatically or after a documented manual approval
> - [x] after each deploy, a smoke test calls `/health`, and the run fails if it doesn't get 200
> - [x] the deploy never runs when an earlier step failed
> - [x] errors are logged with enough detail to diagnose them, without passwords or personal data
> - [x] `docs/ci.md` says where the test environment is and how to deploy

**GKB-Ninja, 2026-12-08 17:45** ([comment](https://github.com/GKB-Ninja/TechOne/issues/35#issuecomment-7520586668))

> **KANBAN-03 (#30)**
>
> Covers assignment section 8 (test deployment, health check, logs).

**beytullaharslannn, 2026-12-18 00:34** ([comment](https://github.com/GKB-Ninja/TechOne/issues/35#issuecomment-7821729336))

> All five criteria are met. PR #52 was approved and merged (dd0deae). The first main run after the merge, [run #96](https://github.com/GKB-Ninja/TechOne/actions/runs/50161948075), deployed the image to the test environment and the smoke test got `/health` 200. The PR only refs this card, so I'm closing it by hand.

**GKB-Ninja, 2026-12-29 22:03** ([comment](https://github.com/GKB-Ninja/TechOne/issues/35#issuecomment-8196591518))

> Rule breach, noted 2026-12-29: this card moved to Ready at the 2026-12-15 check while a card blocking it was still open. Work only started after its blockers were Done, so nothing has to be undone. It is under "Rule breaches" in the Week 6 notes.

## #36 RETURN-06 Category-specific return rules (requirement change)

[Issue](https://github.com/GKB-Ninja/TechOne/issues/36) · Done · assigned to keremmozakca · started 2026-12-29, done 2026-12-30

> An approved change: one product category gets its own return eligibility rule. It is the topic's change challenge, unless the instructor issues a different one. It changes a rule we have already built.
>
> Done when:
> - [x] the change is in `docs/change-log.md` with the requester, reason, affected requirements, impact and decision, and the SRS, decision table and traceability are updated
> - [x] the original acceptance criterion and the revised one are both recorded
> - [x] tests for old behaviour that no longer applies are replaced, and the PR names them
> - [x] the changed category follows the new rule at its boundaries, and other categories keep the old rule
> - [x] the whole test suite passes after the change, and the regression run is linked
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`

**GKB-Ninja, 2026-12-08 20:45** ([comment](https://github.com/GKB-Ninja/TechOne/issues/36#issuecomment-7525726548))

> **KANBAN-03 (#30)**
>
> Covers assignment sections 3 (requirement change), 7 (change through tests) and 13 (the topic's change challenge).

**keremmozakca, 2026-12-29 17:23** ([comment](https://github.com/GKB-Ninja/TechOne/issues/36#issuecomment-8188630555))

> @GKB-Ninja, a change request for the requirements baseline (`requirements-baseline-1`), in role as the store owner. RETURN-06 gives one product category its own return rule. Before we write it as **CH-1** in `docs/change-log.md`, please tell us, as the owner:
>
> 1. **Which category** gets its own rule: Accessories, Displays or Laptops?
> 2. **The new window:** how many days, counted the same way as now (the delivery day is day 0, the window ends at midnight store time at the end of the last day)?
> 3. **Why** the store wants it. This goes into the change log as the reason.
> 4. **An order with products from two categories:** today each delivered order has one last return day (SR-14). Should each line show its own last day?
> 5. **Orders delivered before the change:** do they keep the old 14 days, or does the new rule apply to every request made after it?
> 6. Does anything else change for that category, for example one request per item (A-02, A-12) or the staff decisions? If not, only the window changes.
>
> After your answer, we write CH-1 with its impact (UR-5, SR-13, SR-14, DT-1 and the tests that change), you decide it as the owner, and RETURN-06 builds it with a Red–Green–Refactor cycle.

**GKB-Ninja, 2026-12-29 17:35** ([comment](https://github.com/GKB-Ninja/TechOne/issues/36#issuecomment-8188974641))

> **Change request, in role as the store owner (RETURN-06)**
>
> 1. **Category:** Laptops. Displays and Accessories keep their 14 days.
> 2. **New window:** 30 days, counted the same way. A laptop delivered on 1 March can be returned until the end of 31 March; a request at 00:00 on 1 April is refused.
> 3. **Why:** a laptop is the most expensive thing I sell, and customers can't try it before they buy it online. Two weeks is short to find out whether it suits their work. I'd rather give them more time than lose the sale.
> 4. **An order with two categories:** yes, each line shows its own last day. One date for the whole order would be wrong for one of the items.
> 5. **Orders delivered before the change:** the new rule applies to every request made after the change, whenever the order was delivered. A customer whose 14 days are over can still ask until day 30, even if they were refused before for being late.
> 6. **Anything else:** no, only the window changes. It is still one request per item, for the whole line, and staff decide and restock as before. The 14 days staff wait for an approved item to arrive (BR-1) stay the same too.
>
> This changes what I said in S2-7, "14 days is 14 days for everyone". The rest of that answer stays: the rule is the same for every customer, and nobody can get around it, not even me.
>
> ---
>
> **As a teammate, for CH-1:**
> - Please say in the reason that this is the topic's change challenge (assignment section 13) and that the owner is simulated.
> - The impact also includes UR-7, FS-1, K-4, the SRS introduction and glossary ("Return window", "Last return day"), goal 2 in `client.md`, architecture note D4 with diagram pages 2, 4 and 5, `scope.md` (capability 4) and the README. `lastReturnDay` in `GET /orders` moves from the order to each line. SC-3 uses a monitor, so it stays valid.
> - These answers also need a record in `client-log.md`, and CH-1 replaces the line "No changes yet: the baseline isn't tagged" in the change log.

**keremmozakca, 2026-12-30 04:13** ([comment](https://github.com/GKB-Ninja/TechOne/issues/36#issuecomment-8205791584))

> **Criteria and change CH-1**
>
> This card builds change [CH-1](https://github.com/GKB-Ninja/TechOne/blob/RETURN-06-laptop-window/docs/change-log.md#ch-1-in-detail), which the store owner (Gökhan Koray Bülbül, in role) requested on this card and accepted on [PR #66](https://github.com/GKB-Ninja/TechOne/pull/66#issuecomment-8204980746).
>
> - **Original criterion** (RETURN-01, #11): a return can be requested until midnight at the end of day 14, store time. For a delivery on 1 March, 15 March 23:59 is accepted and 16 March 00:00 is rejected. The API gives each delivered order its last return day.
> - **Revised criterion:** a laptop has until the end of day 30 (31 March 23:59 accepted, 1 April 00:00 rejected). Every other category keeps day 14. The API gives each line of a delivered order its own last return day; the order no longer has one.
>
> The "Done when" list above doesn't change: it already asks for both criteria to be recorded. They are in the change log and in the SRS ([version 1 next to version 2](https://github.com/GKB-Ninja/TechOne/blob/RETURN-06-laptop-window/docs/srs.md#ch-1-version-1-and-version-2)). The replaced test, `OrderHandlerTest.deliveredOrderGivesItsLastReturnDay`, is named in the PR.

## #37 TEST-02 Defect analysis and fault-injection check

[Issue](https://github.com/GKB-Ninja/TechOne/issues/37) · Done · assigned to beytullaharslannn · started 2026-12-20, done 2026-12-28

> We learn from our defects, and show that our tests catch a broken rule.
>
> Done when:
> - [x] at least 3 significant defects or clearly labelled exercises are analysed in the Analysis section of `docs/defect-log.md`: symptom, how it was found, affected behaviour, root cause, category, severity, fix and regression test, with links to the requirement, PR and CI run or saved output
> - [x] fault injection: a small fault is put into an important rule on a separate branch or working copy, a test catches it, and the code is restored. It has its own exercise row with the failing and passing CI runs or saved output. If it runs in CI, it runs on a PR that already has an approval, so the failing check is the only thing blocking the merge
> - [x] at least one lesson leads to a change in a test, a policy, a requirement or the pipeline
> - [x] the CI evidence log and the defect log are up to date, and every CI row about a defect or exercise links to its defect-log row too

**GKB-Ninja, 2026-12-08 20:50** ([comment](https://github.com/GKB-Ninja/TechOne/issues/37#issuecomment-7525847680))

> **KANBAN-03 (#30)**
>
> Covers assignment sections 7 (fault injection) and 9 (defect learning).

## #38 TEST-01 Acceptance, integration and NFR checks

[Issue](https://github.com/GKB-Ninja/TechOne/issues/38) · Done · assigned to GKB-Ninja · started 2026-12-29, done 2026-12-30

> We check the whole workflow end to end and measure the non-functional requirements.
>
> Done when:
> - [x] at least 3 acceptance scenarios for the main workflow (order → delivery → return → decision → restock) run automatically at API level in CI
> - [x] at least 3 integration tests for interfaces or persistence run in CI. ORDER-02's test counts as one.
> - [x] each NFR is checked under its stated conditions, and the results are recorded. For any NFR we can't check, the reason is written down.
> - [x] the results are linked from `docs/traceability.md`

**GKB-Ninja, 2026-12-08 21:01** ([comment](https://github.com/GKB-Ninja/TechOne/issues/38#issuecomment-7526146030))

> **KANBAN-03 (#30)**
>
> Covers assignment sections 3 (NFR checks) and 7 (integration and acceptance tests).

## #39 RELEASE-01 Release, rollback and independent setup

[Issue](https://github.com/GKB-Ninja/TechOne/issues/39) · Done · assigned to beytullaharslannn · started 2026-12-30, done 2026-12-30

> We ship a tagged release that someone else can install, and show we can go back to the previous one.
>
> Done when:
> - [x] releases are tagged on main, at least two so there is a previous version, and each tag is linked to its CI run, its image and the cards it completes
> - [x] a rollback to the previous release (or recovery from a failed deploy) is rehearsed and recorded, including what happens to database migrations
> - [x] someone who didn't build the release installs it from the setup guide, and the problems they hit are fixed in the guide
> - [x] the seed data and the reset procedure work on the release
> - [x] third-party dependencies and their licences are listed
> - [x] the client role-player tries the release, and their acceptance or feedback is recorded

**GKB-Ninja, 2026-12-08 21:04** ([comment](https://github.com/GKB-Ninja/TechOne/issues/39#issuecomment-7526232640))

> **KANBAN-03 (#30)**
>
> Covers assignment sections 6 (release tags), 8 (rollback, independent setup) and 15 (licences).

**keremmozakca, 2026-12-28 21:34** ([comment](https://github.com/GKB-Ninja/TechOne/issues/39#issuecomment-8160331440))

> **REQUIREMENTS-02 (#5)**
>
> No longer blocked by UI-02: the browser pages are deferred (`scope.md` version 9, `docs/dependency-map.md`). RELEASE-01 now waits for TEST-01 and RETURN-06.

**GKB-Ninja, 2026-12-30 20:45** ([comment](https://github.com/GKB-Ninja/TechOne/issues/39#issuecomment-8229468434))

> As the store owner, I tested v1.0.0 (30 December 2026, 20:34).
>
> What I did: I placed an order for a laptop and a mechanical keyboard, marked it as shipped and delivered, requested a return for the laptop, and approved the return as staff. All steps worked successfully. Stock quantities, return deadlines, and return statuses were displayed correctly.
>
> Decision: I accept v1.0.0 without conditions.

**keremmozakca, 2026-12-30 20:49** ([comment](https://github.com/GKB-Ninja/TechOne/issues/39#issuecomment-8229583195))

> ## Independent install of v1.0.0 (RELEASE-01)
>
> | | |
> |---|---|
> | Who | Kerem Özakça (didn't build this release) |
> | Date | 2026-12-30 |
> | Machine | Windows 11, PowerShell, Docker Desktop |
> | Started / finished | 20:35 / 20:45 (Turkey): clone at 20:35, app up at 20:37, reset done at 20:41, checks in the browser after that |
> | Total time | 10 minutes, of which 2 min 20 s was the first image build (Maven downloading the dependencies took 113 s) |
> | Followed | README at `v1.0.0`: "Install a release", then "Run the app with Docker", then "Reset the database to the seed data" |
>
> | Step in the README | Worked? | Where I got stuck or what wasn't clear |
> |---|---|---|
> | Install a release (clone, `git checkout v1.0.0`) | yes | Git printed its "detached HEAD" message; harmless, but the README could say it is expected. |
> | 1. `.env` from `.env.example` | yes | Before this step I ran `docker compose down` in the new folder, to stop the other TechOne first as I was asked. It failed with "required variable DB_PASSWORD is missing a value: Copy .env.example to .env first". The message says what to do, so I copied `.env` and it worked. |
> | 2. `docker compose up --build` | yes, but on the old database | **Problem:** my other clone is also in a folder called `TechOne`, so Docker Compose gave both the same project name, `techone`. So `docker compose down` in the new folder stopped the other clone's containers, and `up` in the new folder used the same database volume, `techone_db-data`, with the old data: "PostgreSQL Database directory appears to contain a database; Skipping initialization", migrations already at 8, no seed passwords set. A real "fresh install" next to an older one isn't fresh. The README doesn't say this. |
> | 3. `/health` | yes | `{"status":"UP"}` |
> | 4. `/products` | yes | the seed products as JSON |
> | 5. The customer pages at `/` | yes | the products and the sign-in form |
> | Reset the database to the seed data (`down -v`, `up --build`) | yes | `down -v` removed `techone_db-data`; on the next start the database was created again, Flyway applied V1 to V8 and the seed data, and the app set the password of the 3 seed accounts. Only the second build was quick (8 s, all cached). |
>
> **Suggested fix for the guide:** in "Install a release", say that Docker Compose names the project and the database after the folder. If another TechOne folder with the same name is running or has a database, stop it with `docker compose down` **in that folder** first, and clone the release into a folder with another name (for example `git clone https://github.com/GKB-Ninja/TechOne.git TechOne-v1.0.0`) so the release gets its own database.

## #42 UI-01 Customer pages

[Issue](https://github.com/GKB-Ninja/TechOne/issues/42) · Done · assigned to keremmozakca · started 2026-12-30, done 2026-12-30

> As a customer, I want simple web pages for shopping and returns, so I can use the store without an API tool.
>
> Done when:
> - [x] when an order is refused for lack of stock, the answer names every short product and how many of it are left; no order is created and no stock changes (CR-12, SR-7). The PR names the tests it replaces and links a full regression run
> - [x] the app serves pages where a customer can browse the catalogue, sign in, order one or more products in one order, see their orders, request a return and follow the status of their returns
> - [x] the pages show the last return day of each delivered line, and name every short product with its stock when an order is refused
> - [x] the pages only call the JSON API, and every rule stays in the services (architecture note D2)
> - [x] when the API refuses a request (for example not enough stock, or the return window has passed), the page shows the reason and doesn't show the action as done
> - [x] the app only serves files from the pages folder: a request for any other path, such as `/../pom.xml`, gets 404
> - [x] the README says how to open the pages, and the architecture note and overview diagram show them
> - [x] CR-12 and the customer pages are in `docs/change-log.md`, and the SRS, `scope.md`, traceability and dependency map match
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`

**GKB-Ninja, 2026-12-13 18:29** ([comment](https://github.com/GKB-Ninja/TechOne/issues/42#issuecomment-7675030498))

> **SCOPE-01 (#26)**
>
> The MVP includes minimal browser pages (`docs/scope.md`). Under the fallback cut proposed in `scope.md` ("If we run out of time"), this card moves to the deferred features if RETURN-05 #15 isn't Done at the 2026-12-22 weekly check.

**GKB-Ninja, 2026-12-16 18:56** ([comment](https://github.com/GKB-Ninja/TechOne/issues/42#issuecomment-7776999526))

> **REQUIREMENTS-01 (#4)**
>
> One order can contain several products (A-10 in `docs/client-log.md`, S1-3), so the customer page has to allow that too.

**keremmozakca, 2026-12-28 21:31** ([comment](https://github.com/GKB-Ninja/TechOne/issues/42#issuecomment-8160245428))

> **REQUIREMENTS-02 (#5)**
>
> Deferred on 2026-12-27. RETURN-05 wasn't Done at the 2026-12-22 check, so the fallback in [`scope.md`, "If we run out of time"](https://github.com/GKB-Ninja/TechOne/blob/main/docs/scope.md#if-we-run-out-of-time) applies: the MVP is used through the JSON API, and the acceptance tests stay at API level (TEST-01). Agreed by the team in the WhatsApp group and confirmed by Gökhan on PR #56; recorded in `scope.md` version 9 and in the [requirements](https://github.com/GKB-Ninja/TechOne/blob/main/docs/srs.md) (UR-8 deferred; NFR-2 can't be measured without the staff pages). CR-12 (naming each short product and its stock), which was going to come with UI-01, is deferred too.
>
> _Link updated on 2026-12-29: `docs/requirements.md` became `docs/srs.md` in REQUIREMENTS-04 (PR #62). The text above is unchanged._

**GKB-Ninja, 2026-12-30 05:34** ([comment](https://github.com/GKB-Ninja/TechOne/issues/42#issuecomment-8207515398))

> Back from the deferred features (team, 2026-12-30, Week 6 notes). New criteria: CR-12, the last return day of each line, and the change log.
>
> Two questions for the store owner (simulated client, played by whoever is available), before any code:
>
> 1. CR-12: on 2026-12-19 the owner asked that a refused order names each short product and how many are left (S2-1, S2-3). On 2026-12-27 the owner agreed it could wait (R2-3). Do you want it in this version, and why?
> 2. The team wants to bring the customer and staff pages back, because there is time for them now. On 2026-12-29 the owner accepted a version without them. Do you agree, and what must they show first?
>
> Please answer Accepted, Rejected or Deferred for each.

**beytullaharslannn, 2026-12-30 06:17** ([comment](https://github.com/GKB-Ninja/TechOne/issues/42#issuecomment-8208407782))

> **Answers in role as the store owner (simulated client), 2026-12-30**
>
> I play the store owner for these two questions.
>
> 1. **CR-12, naming every short product and how many are left in a refused order: Accepted.**
>    Why: On 27 December I said it could wait, because the rules came first. The rules work now. My customers don't know product numbers, so a number tells them nothing. If they see the name and how many are left, they can order fewer or choose something else instead of calling me. If two products are short, name both, so they don't get refused twice. A refused order still changes nothing.
>
> 2. **The customer and staff pages come back: Accepted.**
>    Why: I accepted a version without pages because time was short, not because I didn't want them. My customers and my staff can't use the store without pages. They can be plain. The rules still come first: if a page isn't ready in time, leave it for later and don't hold up the delivery.
>    What they must show first: for customers, the products with price and stock, and ordering, with a clear reason when an order is refused. After that, their orders with the last return day of each item, and their returns. For staff, the returns waiting for a decision, then recording the item when it arrives, marking orders as shipped and delivered, and changing stock.
>
> Nothing else.

## #43 UI-02 Staff pages

[Issue](https://github.com/GKB-Ninja/TechOne/issues/43) · Done · assigned to GKB-Ninja · started 2026-12-30, done 2026-12-30

> As staff, I want simple web pages to update stock and decide returns, so I can run the store without an API tool.
>
> Done when:
> - [x] the app serves pages where staff can sign in, add or subtract a product's stock, mark an order as shipped and delivered by its number, see the returns waiting for a decision, approve or reject a return with a reason, and record an approved return, found by its number, as good, damaged or incomplete, or never received
> - [x] a customer or anonymous user who opens a staff page can't change anything: the API refuses, and the page says so
> - [x] the pages only call the JSON API, and every rule stays in the services
> - [x] when the API refuses a request, the page shows the reason and doesn't show the action as done
> - [x] NFR-2 is measured with at least 2 people who haven't used the staff pages and didn't build them, and the result is in `docs/test-report.md`
> - [x] the staff pages are in `docs/change-log.md`, and the SRS, `scope.md`, traceability and dependency map match
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`

**GKB-Ninja, 2026-12-13 18:36** ([comment](https://github.com/GKB-Ninja/TechOne/issues/43#issuecomment-7675141018))

> **SCOPE-01 (#26)**
>
> The MVP includes minimal browser pages (`docs/scope.md`). It reuses the page serving from UI-01 #42. Under the fallback cut proposed in `scope.md`, it moves to the deferred features together with UI-01.

**GKB-Ninja, 2026-12-16 18:50** ([comment](https://github.com/GKB-Ninja/TechOne/issues/43#issuecomment-7776810987))

> **REQUIREMENTS-01 (#4)**
>
> Staff can now also record an approved return as never received (A-11 in `docs/client-log.md`, S1-10), so the staff page needs that choice too.

**keremmozakca, 2026-12-28 21:31** ([comment](https://github.com/GKB-Ninja/TechOne/issues/43#issuecomment-8160250756))

> **REQUIREMENTS-02 (#5)**
>
> Deferred on 2026-12-27. RETURN-05 wasn't Done at the 2026-12-22 check, so the fallback in [`scope.md`, "If we run out of time"](https://github.com/GKB-Ninja/TechOne/blob/main/docs/scope.md#if-we-run-out-of-time) applies: the MVP is used through the JSON API, and the acceptance tests stay at API level (TEST-01). Agreed by the team in the WhatsApp group and confirmed by Gökhan on PR #56; recorded in `scope.md` version 9 and in the [requirements](https://github.com/GKB-Ninja/TechOne/blob/main/docs/srs.md) (UR-8 deferred; NFR-2 can't be measured without the staff pages). CR-12 (naming each short product and its stock), which was going to come with UI-01, is deferred too.
>
> _Link updated on 2026-12-29: `docs/requirements.md` became `docs/srs.md` in REQUIREMENTS-04 (PR #62). The text above is unchanged._

**GKB-Ninja, 2026-12-30 05:36** ([comment](https://github.com/GKB-Ninja/TechOne/issues/43#issuecomment-8207550019))

> Back from the deferred features (team, 2026-12-30, Week 6 notes). The criteria now match the SRS:
> - Stock: staff add or subtract an amount (SR-9, K-2). The card still said "set".
> - Orders: staff can mark an order as shipped and delivered (SR-11). Without this, staff would still need an API tool (UR-8), and no order could reach a return through the pages.
> - Returns: "damaged" is "damaged or incomplete" (SR-16). Staff can't list approved returns in this version (CR-19), so they find one by its number.
> - NFR-2 was waiting for these pages, so it is measured here.
