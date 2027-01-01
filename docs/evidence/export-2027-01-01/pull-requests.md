# Pull requests on 2027-01-01

All pull requests with their description, reviews and comments, as they were on GitHub. Times are Turkey time (UTC+3).

## #20 KANBAN-01 Add working agreement

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/20) · by beytullaharslannn · opened 2026-11-24 21:46 · merged 2026-11-24 22:31 by GKB-Ninja

> Board rules, WIP limits, blocked cards, Definition of Done and flow metrics.
> Closes #16

**GKB-Ninja, 2026-11-24 22:30: approved**

## #22 KANBAN-02 Add AI usage log, weekly notes and dependency map

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/22) · by beytullaharslannn · opened 2026-11-25 19:05 · merged 2026-11-27 20:52 by GKB-Ninja

> Adds the AI usage log, the weekly notes template and the card dependency map.
>
> Closes #21

**GKB-Ninja, 2026-11-27 20:51: approved**

## #23 SETUP-02 CI pipeline: build + test on every PR

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/23) · by GKB-Ninja · opened 2026-11-28 01:19 · merged 2026-11-29 15:28 by beytullaharslannn

> Addition of CI pipeline, its build setup test and a walk-through document containing brand new CI evidence log table.
> > covers build and test only. (packaging a versioned artifact or Docker image etc. are to be implemented)
>
> Closes #2

**beytullaharslannn, 2026-11-29 15:23: reviewed, comment only**

> Checked against the SETUP-02 card:
> - AC1: the pipeline is in .github/workflows/ci.yml
> - AC2: it runs on PRs, on pushes to main and by hand
> - AC3: mvn verify builds and runs the tests, and failIfNoTests stops an empty run from passing
> - AC4: test results are published even when the build fails, the controlled run on PR #24 shows the failing test by name
> - AC5 and AC6: the red run on PR #24 blocked the merge

**beytullaharslannn, 2026-11-29 15:25: reviewed, comment only**

> Approving, details in my comment above

**beytullaharslannn, 2026-11-29 15:28: approved**

## #24 SETUP-02: controlled failure exercise (do not merge)

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/24) · by GKB-Ninja · opened 2026-11-28 02:11 · closed without merging 2026-11-28 02:39

> Created this PR for testing the PR build & tests via CI pipeline.

**GKB-Ninja, 2026-11-28 02:39: commented**

> Previously failed CI, after fixing the faulty code, now passes. Finalizing the controlled failure.

## #25 SETUP-03 Run the app and database with Docker Compose

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/25) · by beytullaharslannn · opened 2026-11-29 17:20 · merged 2026-12-01 19:45 by GKB-Ninja

> docker compose up starts the app and PostgreSQL. Flyway runs the migrations on start, the seed data file is empty for CATALOG-01 and USER-01 to fill. GET /health returns 200 when the database is reachable and 503 when it isn't.
>
> Tested locally: mvn verify passes, health returns 200, stopping the database gives 503, and the reset steps in the README work.
>
> Someone who didn't write this, please follow the README "Run the app with Docker" section and comment here if it worked. That's the last criterion on the card.
>
> Closes #3

**GKB-Ninja, 2026-12-01 19:45: approved**

## #28 update weekly-notes and add appropriate image to docs

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/28) · by GKB-Ninja · opened 2026-12-01 22:23 · merged 2026-12-01 22:24 by beytullaharslannn

>

**beytullaharslannn, 2026-12-01 22:24: approved**

## #29 DESIGN-01: add UML diagrams and architecture note

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/29) · by beytullaharslannn · opened 2026-12-02 18:59 · merged 2026-12-09 18:17 by keremmozakca

> <!-- The PR title starts with the card ID. -->
>
> ## Card
>
> Closes #18 DESIGN-01
>
> ### Requirement IDs
> - (baseline not yet tagged; card IDs are used until REQUIREMENTS-04)
>
> ## What changed
>
> Use case, class, two sequence, state and architecture diagrams, their draw.io source, and the architecture note. After the KANBAN-03 criteria change and the first review: all diagrams have a white background, the names match the cards (RETURN-02 removed, order states Created → Paid → Shipped → Delivered, return status history, "View my orders" and "View returns waiting for a decision"), and the note has a table of how our tools connect. `main` was merged in to resolve the conflict in `docs/ai-usage.md`.
>
> ## Acceptance criteria
>
> - [x] use case diagram with the system boundary and actors — `docs/design/use-case.png`
> - [x] class diagram for the core domain with the relationships and multiplicities that matter — `docs/design/class.png`
> - [x] 2 sequence diagrams, at least one with a failure or alternative path — `sequence-place-order.png` (insufficient stock), `sequence-request-return.png` (repeated request, not eligible)
> - [x] state diagram for the return request with every allowed transition — `docs/design/state-return-request.png`, same transitions as RETURN-05
> - [x] architecture note with responsibilities, interfaces, at least 2 decisions with trade-offs, and a table of how our tools connect — `docs/design/architecture-note.md` (D1–D5, "How our tools connect")
> - [x] names in the diagrams match the cards (order and return states, card IDs)
>
> ## Tests
>
> - [ ] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commit: `SHA`)
> - [ ] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> Task card that only changes documents: no test needed (working agreement).
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**GKB-Ninja, 2026-12-04 02:12: asked for changes (since dismissed)**

> It would be great to convert diagrams out of the dark mode via pressing the dark mode switch on the style tab, located at the right tab of the screen on draw.io. Since usually diagrams are placed on white background for increasing document/presentation readability in professional settings.
>
> <img width="317" height="221" alt="resim" src="https://github.com/user-attachments/assets/9fef7256-94a4-4fe8-9321-ef025901d927" />

**beytullaharslannn, 2026-12-09 00:11: commented**

> Switched all six diagrams to a white background (exported in the light theme) in 776df61. In the same commit the diagrams and the note follow the KANBAN-03 criteria for #18. Could you take another look?

**GKB-Ninja, 2026-12-09 17:10: reviewed, comment only**

> Re-checked after 776df61: all six PNGs now have a white background, which was my 12-03 request. Approving.

**keremmozakca, 2026-12-09 18:16: approved**

> ```
> Reviewed at cca0628 against DESIGN-01's criteria (#18):
> - Use case, class, both sequence diagrams (with the 409/422 failure paths) and the return state diagram match the cards; no RETURN-02 left.
> - Architecture note has D1–D5 with trade-offs, the tools table and Q1–Q8 → A-01 to A-08; the README links it.
> - Opened all six PNGs: white background, same as the draw.io pages.
> - CI green on cca0628.
> Approve.
> ```

## #31 KANBAN-03 Rework the board and repo docs against the project document

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/31) · by GKB-Ninja · opened 2026-12-08 04:27 · merged 2026-12-08 22:49 by beytullaharslannn

> Refs #30 KANBAN-03
>
> The board's other criteria (card edits on GitHub) are outside this PR, so merging must not close the card.
>
> ## What changed
> Reworked the board against the project document and updated the repo docs to match.
>
> Repo:
> - docs/working-agreement.md: card layout (issue types Feature and Task, sidebar fields), expedite rule, review comments, reviews for work with no PR, closing cards only after merge, NOTES- prefix, pairing, Red commits on retained branches, release readiness, recurring practices, "When a rule is broken"
> - docs/dependency-map.md: rewritten for the 30-card board
> - docs/ci.md: CI log rows link to the defect log; honest note on how PR #24 actually ran; which card adds coverage, image, deploy and releases
> - README: doc descriptions; product description no longer lists category return rules (that is the change challenge, RETURN-06)
> - new: .github/pull_request_template.md, docs/tdd-log.md, docs/defect-log.md (with D-01, the SETUP-02 controlled exercise)
> - not covered by an acceptance criterion: pom.xml description (same wording as README), weekly-notes template (rule breaches, risks, client feedback, decision follow-up), docs/ai-usage.md rows for 2026-12-04 to 2026-12-08
>
> Board (done on GitHub, see the summary comment on #30):
> - new cards: REQUIREMENTS-04 #34, REPORT-01 #32, SETUP-05 #35, RETURN-06 #36, TEST-02 #37, TEST-01 #38, RELEASE-01 #39, REPORT-02 #33
> - rewritten: #4 #5 #6 #7 #8 #9 #10 #11 #13 #14 #15 #17 #18 #19 #26 #30
> - renamed: CI-01 → SETUP-04 (#27)
> - closed: RETURN-02 (#12), merged into RETURN-01 (#11)
> - Done-card fixes: SETUP-01 #1, SETUP-02 #2, SETUP-03 #3, KANBAN-01 #16, KANBAN-02 #21
>
> ## Acceptance criteria (KANBAN-03)
> - [x] every existing card is checked against the project document and is rewritten, split, merged or closed with a comment saying why
> - [x] every deliverable in the project document has a card, or a recurring rule in the working agreement
> - [x] all cards use the same format: the title starts with the card ID; the body has the description and "Done when"; issue type, label and blocked-by are set in the sidebar, and the repo's labels are exactly the ones in the working agreement
> - [x] the repo docs match the new board: working agreement, dependency map, docs/ci.md and README
> - [x] the templates the new rules point to are in the repo: PR template, docs/tdd-log.md, docs/defect-log.md
> - [x] Done cards with unmet or reworded criteria, or wrong dates, are fixed, and each change is commented on the card
>
> ## Docs
> - [x] AI output used in this PR has rows in docs/ai-usage.md
>
> > Note: Some files have line-ending mismatches originating from earlier merges, so their diffs show the whole file. Use "Hide whitespace" in the diff settings to see the real changes. The repo-wide fix is the new .gitattributes criterion on SETUP-04.
>
> > Reviewers: please approve with a comment saying what you checked. This PR changes the Definition of Done, so it needs both of you.

**beytullaharslannn, 2026-12-08 22:47: approved**

> Reviewed the KANBAN-03 PR against the card's criteria (#30).
> - Working agreement: read in full. I agree with the changes
> - Dependency map: matches the board for all cards
> - docs/ci.md and docs/defect-log.md: D-01 links work: yes
> - Templates present (PR template, tdd-log, defect-log): yes
> - README links: ok
> - Board spot-check: card amount and format matches; sidebar fields are properly filled
> Result: approve

**keremmozakca, 2026-12-08 23:51: commented**

> Reviewed (after the merge on 2026-12-08) the KANBAN-03 PR against the card's criteria (#30).
> - Working agreement: read in full. I agree with the changes
> - Dependency map: matches the board for all cards
> - docs/ci.md and docs/defect-log.md: D-01 links work: yes
> - Templates present (PR template, tdd-log, defect-log): yes
> - README links: ok
> - Board spot-check: card amount and format matches; sidebar fields are properly filled
> Result: approve

## #40 NOTES-2026-12-08 Weekly notes, week 3

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/40) · by GKB-Ninja · opened 2026-12-09 06:44 · merged 2026-12-09 13:21 by beytullaharslannn

> <!-- The PR title starts with the card ID. -->
>
> ## Card
>
> No card: recurring weekly-notes update (branch and title prefix `NOTES-2026-12-08`, as the working agreement asks for recurring updates).
>
> ### Requirement IDs
>
> N/A
>
> ## What changed
>
> Week 3 notes from the 2026-12-08 weekly check: flow numbers with the counting rule, the rule breaches found in KANBAN-03, top risks, client and checkpoint status, last week's decision, problems, and six decisions with owners. Kerem was absent; his reviews later that day are recorded. Also two correction lines under Week 2 (KANBAN-02 cycle time, CI-01 moved to Ready), the board picture from the meeting, and new template lines (Absent, WIP, Next checkpoint).
>
> ## Acceptance criteria
>
> No card. Checks instead:
> - [x] the numbers match the board's Start and Done dates
> - [x] each rule breach names the right card or PR, and its comment exists there
> - [x] the decisions, owners and dates are what was agreed
> - [x] the picture shows in the preview
>
> ## Tests
>
> N/A
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**beytullaharslannn, 2026-12-09 13:21: approved**

> - Flow numbers: compared them with the Start/Done dates on the board, they match.
> - Rule breaches: each one names the right card/PR (KANBAN-03 etc.) and the comment exists there.
> - Decisions: the six decisions, owners and dates match what we agreed in the 2026-12-08 meeting.
> - Week 2 corrections (KANBAN-02 cycle time, CI-01 → Ready) are correct.
> - Board picture renders in the preview.
> - docs/ai-usage.md has the AI usage rows.
> approving

## #41 CATALOG-01: product catalogue with stock and out of stock

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/41) · by beytullaharslannn · opened 2026-12-09 15:57 · merged 2026-12-12 23:35 by GKB-Ninja

> ## Card
>
> Closes #6 CATALOG-01
>
> ### Requirement IDs
> -
>
> ## What changed
>
> Customers (no login needed, assumption Q7) can see the catalogue at `GET /products`: each product's id, name, category, price and available stock, with `outOfStock: true` when the stock is 0. Migration `V2__catalog.sql` adds the `category` and `product` tables; stock can't go below 0. The seed adds six synthetic products in three categories, one of them out of stock. The rule lives in `CatalogService`; the handler only turns the result into JSON.
>
> ## Acceptance criteria
>
> - [x] the catalogue shows each product's name, category, price and available stock
> - [x] products with no stock are shown as out of stock
> - [x] the seed data has a small set of synthetic products in more than one category
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`
>
> ## Tests
>
> - [x] Feature card: the Red–Green–Refactor cycles are logged in `docs/tdd-log.md` (Red commits: `72e0919` for the catalogue, `3f64504` for the product id)
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
> - `CatalogServiceTest`: shows name, category, price and stock; no stock is out of stock (the first TDD cycle); `productWithOneLeftIsNotOutOfStock`: stock 1 is not out of stock (boundary, added in review)
> - `CatalogHandlerTest`: GET /products returns JSON; 503 when products can't be read; only GET is answered. `returnsCatalogueAsJson` now also expects each product's `id` (the second TDD cycle)
> - No old tests replaced.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**GKB-Ninja, 2026-12-12 22:14: asked for changes**

> Reviewed at 03b2b85 against CATALOG-01's criteria (#6). Requesting changes.
>
> **What I checked**
> - requirements: the four ticked criteria are true. `GET /products` gives name, category, price and availableStock; stock 0 gives `outOfStock: true`; the seed has 6 synthetic products in 3 categories; the cycle is in `docs/tdd-log.md`.
> - behaviour: the handler only turns the result into JSON, and the rule is in `CatalogService` (architecture note D2). Other methods get 405; a database failure gives 503 and logs no secrets. `V2__catalog.sql` stops stock from going below 0, and the seed can run again without resetting stock.
> - tests: `CatalogServiceTest` and `CatalogHandlerTest` (JSON escaping, 503, 405). The Red output in the TDD log belongs to 72e0919: the failures are on lines 32 and 45, and the 6 tests are the 4 existing ones plus the 2 new ones.
> - maintainability: class names match the architecture overview, open access to the catalogue cites Q7, and the AI usage row is there.
>
> **Changes requested**
> 1. Merge conflict with `main` in `docs/ai-usage.md`: PR #29 merged after this branch was made. Keep both rows in date order, then wait for CI to pass on the new commit.
> 2. Boundary: add a product with stock 1 that is not out of stock. Today a wrong rule like `availableStock <= 1` would still pass every test. Assignment section 7 asks for boundary cases, and TEST-02's fault injection depends on tests like this.
> 3. Product id: `/products` has no id, but ORDER-01 and the customer pages need to say which product is ordered. Please add `id` to the JSON and the tests, or reply here if you'd rather we put it in ORDER-01's criteria.
>
> **Notes, no change needed in this PR**
> - The class diagram's `Product` has `description: String`, which the table and code don't have.
> - `JdbcProductRepository` has no test yet because CI has no database. SETUP-04 should say whether repositories count toward coverage.

**beytullaharslannn, 2026-12-12 22:42: commented**

> thanks for the review. All three changes are done:
>
> Resolved the ai-usage conflict.
> Added a stock-1 test (one left is not out of stock).
> Added id to /products as a Red–Green cycle, one push at a time. Details and CI links are in docs/tdd-log.md.
>
> Notes: I'll remove description from the class diagram in a separate PR. Coverage is for SETUP-04.

**beytullaharslannn, 2026-12-12 23:01: commented**

> (Edit 2026-12-12: also recorded this fix in `docs/defect-log.md` as D-02.)

**beytullaharslannn, 2026-12-12 23:27: commented**

> (Edit 2026-12-12: also added rows to `docs/ci.md` linking the CI runs to D-02.)

**GKB-Ninja, 2026-12-12 23:35: approved**

> Re-reviewed at 8da95ac after my review on 03b2b85. Approving.
>
> **What I checked**
> - requested changes:
>   1. Conflict: `main` was merged in at fc86c6b. `docs/ai-usage.md` keeps every row in date order, and the PR now merges cleanly.
>   2. Boundary: `productWithOneLeftIsNotOutOfStock` (8b40af1) checks that stock 1 is not out of stock, so a wrong rule like `availableStock <= 1` now fails a test.
>   3. Product id: the Red commit 3f64504 failed in CI on the missing id (run 23). 4596144 put back the space dropped from the expected JSON and still failed only on the id (run 24). The Green commit 809e686 passed (run 25). The TDD log records the cycle with its commits, CI runs and output, and explains the typo. README step 4 mentions the id.
> - defect log: D-02 (015fe3a) records the missing id as a defect found in review, with its root cause, fix, regression test, and the red and green runs. The CI evidence log in `docs/ci.md` (8da95ac) points back to D-02 from all three runs, and its diff shows only the new rows.
> - requirements: the four criteria are still true.
> - tests: all 10 tests pass on the head commit (run 28).

## #44 SCOPE-01 Scope, MVP, feasibility, risk register and proposal

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/44) · by GKB-Ninja · opened 2026-12-13 19:53 · merged 2026-12-13 21:09 by keremmozakca

> <!-- The PR title starts with the card ID. -->
>
> ## Card
>
> Refs #26 SCOPE-01
>
> Not "Closes": one criterion (submitting the proposal) only happens after this PR is reviewed and merged, so the card is closed by hand (working agreement).
>
> ### Requirement IDs
> -
>
> ## What changed
>
> Adds `docs/scope.md`, `docs/risks.md` and `docs/proposal.md`.
>
> - Scope: the MVP with minimal browser pages (UI-01 #42, UI-02 #43), three deferred features, the instructor's decisions, and a time check that finds the plan at risk (fallback cut to agree on 2026-12-15).
> - README links the three files; the dependency map drops REPORT-01 and adds the UI cards.
> - Working agreement: a `ui` label, scope changes go into the `scope.md` change history, and instructor decisions become a recurring practice.
>
> ## Acceptance criteria
>
> - [x] `docs/scope.md` has the problem, the intended outcome, the system boundary and the interfaces (browser pages, JSON API, simulated payment, delivery, etc.)
> - [x] the MVP lists the core capabilities (catalogue, inventory, orders, return requests, return approval and restock, return status) and 2–3 deferred features
> - [x] the out-of-scope list includes payment gateways, external marketplace integration, warranty repair and real couriers
> - [x] the feasibility check covers technology, team skills, data, infrastructure, time and access to external systems
> - [x] `docs/risks.md` gives an owner, likelihood, impact and mitigation for each risk (owners and ratings to confirm at the 2026-12-15 weekly check)
> - [x] `docs/proposal.md` covers team and method, client profile, problem, expected value, system boundary, core capabilities, deferred features, stakeholders, initial risks, stack and toolchain, three candidate requirements, one preliminary scenario, one testable rule, and how we get feedback and independent review
> - [ ] after review, the proposal is submitted for scope approval, and a comment on #26 says so (after the merge)
> - [x] the browser page cards exist (UI-01 #42, UI-02 #43), and the dependency map shows them
> - [x] the proposal, scope.md and the README agree on scope and stack, and the README links the proposal, scope.md and risks.md
>
> ## Tests
>
> - [ ] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commit: `SHA`)
> - [ ] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> Task card that only changes documents: no test needed (working agreement).
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`
>
> These working agreement changes take effect only with every member's approval, so @beytullaharslannn and @keremmozakca both need to approve.
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**beytullaharslannn, 2026-12-13 20:03: commented**

> Commenting, not approving: Kerem gives the final approval, since the working agreement changes need every member. Checked requirements and maintainability.
>
> - Went through each criterion of #26 against scope.md, risks.md and proposal.md. The ticked ones hold; the submission criterion is left for after the merge, as the PR says.
> - Checked the time numbers in the Feasibility table against the board: 8 Done, 23 open, and the last three Done cards took 10 (CATALOG-01), 7 (DESIGN-01) and 4 (KANBAN-03) days. They match.
> - My student number and GitHub name in the proposal are correct.
> - I'm fine owning R-03 and R-04, to confirm at the 2026-12-15 check.
> - I agree with the working agreement changes (ui label, scope change rows, instructor decisions).
>
> Small things, not blocking:
> - ai-usage.md, 2026-12-12 row: "it's message" should be "its message".
> - proposal.md says the topic is in assignment section 13, but the last heading says "section 14".
> - The SCOPE-01 card is still In Progress on the board; with the PR open and CI green it should be in Review.

**beytullaharslannn, 2026-12-13 20:05: reviewed, comment only**

> See my comment above: checked requirements and maintainability. Kerem gives the final approval.

**GKB-Ninja, 2026-12-13 20:37: commented**

> @beytullaharslannn
>
> Thanks for the review.
>
> - `ai-usage.md`: "it's message" → "its message" (9706e91).
> - Section 13 vs 14: both are right, which is what makes it confusing. The topic list is in section 13, where our topic happens to be numbered 14, and the rules a proposed topic must meet (client, stakeholders, rules, stateful entity…) are in section 14. I renamed the heading to "How the topic meets the proposal rules (assignment section 14)" and topic to "Online Technology Store (assignment section 13, topic 14)".
> - Card: moved SCOPE-01 to Review.
>
> R-03 and R-04 owners noted for the 2026-12-15 check, and thanks for confirming the working agreement changes. @keremmozakca, over to you for the final review.

**beytullaharslannn, 2026-12-13 20:52: reviewed, comment only**

> Re-reviewed at 9706e91: the AI log typo and the proposal heading are fixed, SCOPE-01 is in Review, and CI is green. My earlier review still holds. Approving as a comment, still waiting for Kerem.

**keremmozakca, 2026-12-13 21:08: approved**

> Checked requirements and maintainability 9706e91. Approving.
>
> - The MVP, deferred features and UI-01/UI-02 in scope.md match the cards on the board.
> - My student number, GitHub name and client role-player part in the proposal are correct.
> - I'm fine owning R-06, R-07 and R-08, to confirm at the 2026-12-15 check.
> - I agree with the working agreement changes.

## #45 SETUP-03: README fixes from the independent setup, AI usage row

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/45) · by keremmozakca · opened 2026-12-14 00:12 · merged 2026-12-15 00:49 by GKB-Ninja

> ## Card
>
> Refs #3 SETUP-03 (the card stays closed; these are the improvements from its independent setup record)
>
> ### Requirement IDs
> -
>
> ## What changed
>
> Fixes for the three problems found in the independent setup on #3 (https://github.com/GKB-Ninja/TechOne/issues/3#issuecomment-7680234860):
> 1. Step 1 now says what `.env` is for and gives the copy command for Windows (PowerShell) and macOS/Linux.
> 2. "Build and run the tests" and "Database changes" moved under a new "For developers" heading after the setup sections, so readers can see they are not setup steps.
> 3. Added a Docker command to run the tests without Java or Maven, in the README and in `docs/ci.md`. I ran it on Windows 11: `BUILD SUCCESS`, 10 tests.
>
> ## Acceptance criteria
>
> - [x] someone who didn't write the README follows it and gets it running (record on #3; this PR adds the improvements it produced)
>
> ## Tests
>
> - [ ] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commit: `SHA`)
> - [ ] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> No code or test changes; documentation only.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**GKB-Ninja, 2026-12-14 23:35: asked for changes**

> **Checked:** requirements (SETUP-03's last criterion, assignment section 8), behaviour of the new commands, maintainability of the docs. Requesting changes.
>
> **What's right**
> - Your setup record on #3 matches the code at 4ae8d5a (the PR #44 merge, `main` at the time): 3 migrations, 6 seed products in 3 categories, wireless mouse at 0 stock, port 4567, `/health` returns `{"status":"UP"}`, 10 tests. The ticked criterion is backed by that record.
> - Each problem on #3 has a matching fix here, which is what section 8 asks for. `${PWD}` with braces works in PowerShell and on macOS/Linux.
> - You said openly that it was late, the AI use is logged, CI is green, and the diffs show only the changed lines.
>
> **Things to address**
> 1. `--rm` deletes the container after every run, Maven cache included, so *every* run downloads the dependencies, not only the first. A named volume keeps them:
>    `docker run --rm -v "${PWD}:/app" -v techone-m2:/root/.m2 -w /app maven:3.9-eclipse-temurin-21 mvn verify`
> 2. This PR is on the board, in Backlog. PRs aren't tracked on our board. Please remove it from the board.
> 3. The Week 2 notes (12-01) say "Kerem: tested the current system", but your record says your machine had never run the project before. What did the Week 2 line mean? A dated correction under Week 2 would make the two match. (Outside this PR[^1])
> 4. The command is now in both the README and `docs/ci.md`. Keep it in the README and link to it from `ci.md`, so item 1 is fixed in one place.
> 5. ORDER-02 (#9) adds an integration test that needs PostgreSQL. After that, neither this command nor a plain `mvn verify` will have a database. Suggest adding to ORDER-02's "Done when": "the README's local test commands still pass". (Outside this PR[^1])
> 6. The #3 comment says the AI only explained problems 1–3. The `ai-usage.md` row says it also drafted the record, the Docker command and these fixes. Please leave any form of AI usage log strictly to `ai-usage.md`. You can edit your comment on #3, removing that statement with an edit line below the same comment such as (2026-12-14 edit: removed ai usage statement to unify them in `ai-usage.md`).
> 7. Add the `devops` label, like the other card PRs.
> 8. If you kept the output, add Flyway's "Successfully applied 3 migrations" line and Maven's "Tests run: 10, Failures: 0" line to #3 in a follow-up comment, so the record shows real output.
>
> [^1]: May open a new KANBAN card for these and other stuff later. Leave them for now.

**keremmozakca, 2026-12-15 00:33: commented**

> @GKB-Ninja thanks, done in a0cb5aa:
> 1. Added the `techone-m2` volume to the Docker test command; the second run on my machine reused the cache.
> 2. Removed the PR from the board.
> 4. The command is now only in the README; `docs/ci.md` links to it.
> 6. Edited my comment on #3 with an edit line; AI usage is only in `docs/ai-usage.md` now.
> 7. Added the `devops` label.
> 8. Added the output lines to #3: https://github.com/GKB-Ninja/TechOne/issues/3#issuecomment-7714483379
>
> 3 and 5 are left for the later KANBAN card, as you suggested.

**GKB-Ninja, 2026-12-15 00:49: approved**

> **Checked:** behaviour, requirements, maintainability at a0cb5aa. Approving.
>
> 1: the test command uses the `techone-m2` volume; the README says later runs reuse it and how to delete it.
> 2: the PR is off the board.
> 4: the command is only in the README; `docs/ci.md` links to the right section.
> 6: the AI statement is removed from #3 with a dated edit line; AI use is only in `docs/ai-usage.md`.
> 7, 8: `devops` label added; output lines are on #3.

## #46 USER-01 Sign-in and roles

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/46) · by keremmozakca · opened 2026-12-14 01:27 · merged 2026-12-15 19:18 by beytullaharslannn

> ## Card
>
> Closes #17 USER-01
>
> ### Requirement IDs
> -
>
> ## What changed
>
> - Customers and staff sign in with `POST /sign-in` (JSON with email and password). The answer has a session token and the role; later requests send `Authorization: Bearer <token>`. A wrong email or password gets 401, a body that isn't the expected JSON gets 400.
> - Passwords are stored as PBKDF2 hashes with a salt per account (`PasswordHasher`). `V3__users.sql` adds the `app_user` table. `R__seed_data.sql` adds `customer1@techone.test`, `customer2@techone.test` and `staff1@techone.test`, with no password or hash. On start the app saves a hash of `SEED_PASSWORD` from `.env` for each account that has none (architecture note D8).
> - `StaffOnly` wraps a staff-only handler: 401 without a valid session, 403 for a customer, and the action never runs. It is tested with a stand-in action; INVENTORY-01 and RETURN-03 wrap their real actions in it (team decision on #17).
> - Gson reads and writes JSON (architecture note D6). Sessions are kept in memory and end when the app restarts (D7).
> - The cycle 5 refactor also changed `CatalogHandler` (CATALOG-01): it now sends its JSON through the shared `JsonResponse.send`. Its behaviour and tests are unchanged.
> - `main` was merged in after PR #45, keeping one AI usage row per day.
>
> **For the reviewer:** `.env.example` and the README use `change-me` as the seed password placeholder, the same way as `DB_PASSWORD`. The real value is only in `.env`, which Git ignores. Changing `SEED_PASSWORD` later needs a database reset (`docker compose down -v`), as the README says.
>
> **Not part of a TDD cycle:** the users table, the seed accounts, `JdbcUserRepository` and the `/sign-in` wiring in `App` (b75694f). Like `JdbcProductRepository`, they have no unit test; database tests come with ORDER-02. I checked them end to end with Docker Compose on my machine after `docker compose down -v`: Flyway applied `3 - users`, the app logged `Set the password of 3 seed account(s) from SEED_PASSWORD`, `staff1@techone.test` signed in as `STAFF`, `customer1@techone.test` as `CUSTOMER`, and a wrong password got 401.
>
> ## Acceptance criteria
>
> - [x] the seed data has synthetic customer and staff accounts, and no real personal data or plain-text passwords are in the repo: `R__seed_data.sql` and `V3__users.sql` (b75694f); the repository holds no password or hash, only the `change-me` placeholder in `.env.example`
> - [x] a user signs in, and the app knows whether they are a customer or staff: `SignInServiceTest`, `SessionsTest`, `SignInHandlerTest`, and the end-to-end check above
> - [x] staff-only actions are refused for customers and anonymous users, and nothing changes: `AccessTest`, `StaffOnlyTest` (the stand-in action never runs when refused). The first real staff-only actions come with INVENTORY-01 and RETURN-03
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`: six cycles
>
> ## Tests
>
> - [x] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commits: `719d7a2`, `d39aa28`, `1f2ee9f`, `e848c2d`, `d837bb0`, `751c463`)
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> New: `AccessTest` (3), `PasswordHasherTest` (4), `SignInServiceTest` (4), `SessionsTest` (3), `StaffOnlyTest` (4), `SignInHandlerTest` (3). 31 tests in total. No test was replaced; `CatalogHandlerTest` is unchanged and green after the `JsonResponse` refactor.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating: README (sign-in section, `.env` sentence), `.env.example`, architecture note (D6–D8, USER-01's names until the diagrams are redrawn), `docs/risks.md` (R-08), `docs/scope.md` (Data row), `docs/tdd-log.md`
> - [x] AI output used in this PR has a row in `docs/ai-usage.md` (2026-12-14 and 2026-12-15)
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**beytullaharslannn, 2026-12-15 19:15: reviewed, comment only**

> Checked behaviour, tests and requirements.
>
> - Each criterion of #17 holds: synthetic .test accounts with no password or hash in the repo (only the change-me placeholder in .env.example); sign-in returns the role; StaffOnly answers 401/403 and the stand-in action never runs.
> - The six TDD cycles in tdd-log.md match the commits, and each Red fails on its assertion in its own CI run.
> - CI is green on e49e681 (run 49403953282, 31 tests), and mvn verify passed locally too.
> - CatalogHandler: only the response writing moved to JsonResponse.send; same headers and body, and CatalogHandlerTest is unchanged and green.
>
> Not blocking:
> - #17 was closed on 2026-12-14 before this PR was approved and merged. Could you reopen it and note it under "Rule breaches"? "Closes #17" will close it on merge.
> - GET /sign-in answers 400, while /products answers 405 to other methods. Fine for now.
> - The diagram names can go into the next DESIGN-01 update, together with removing Product.description.

**beytullaharslannn, 2026-12-15 19:16: approved**

> Approving, see my review above.

## #47 SETUP-04: CI reports coverage and builds a versioned image

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/47) · by beytullaharslannn · opened 2026-12-16 18:17 · merged 2026-12-16 19:52 by GKB-Ninja

> ## Card
>
> refs #27 SETUP-04
>
> ### Requirement IDs
> -
>
> ## What changed
>
> CI now reports line coverage (JaCoCo) on every run's Summary page and keeps the HTML report and the raw test reports for 90 days. A second job, **Build image**, starts only when **Build and test** is green: it builds the Docker image tagged with the commit hash, and on `main` pushes it to `ghcr.io/gkb-ninja/techone:<commit hash>`. `.gitattributes` stores text files with LF, the one CRLF file (`docs/ci.md`) is renormalized in its own commit, and a new step fails the job if a committed file has CRLF line endings. The test reports of the five evidence runs are saved in `docs/evidence/ci-reports/` before they expire.
>
> ## Acceptance criteria
>
> - [x] CI reports line coverage for the business logic, and `docs/ci.md` says what is counted, what is excluded, and the 80% target
> - [ ] CI builds a Docker image tagged with the commit hash and stores it in a registry (the build runs on this PR; the push to GHCR only happens from `main`, so it is checked after the merge)
> - [x] no image is built when the build or a test fails (`needs: build-and-test`; shown in PR #48, where **Build image** was skipped
> - [x] CI keeps raw test reports for 90 days, and `docs/ci.md` says so
> - [x] a `.gitattributes` file makes Git store text files with LF line endings, and the existing files are renormalized in a separate commit (e71f917), so diffs only show real changes
> - [x] CI fails when a committed file is stored with CRLF line endings, shown once with a labelled controlled exercise that has its own defect-log row and CI evidence log rows (exercise PR: #48  ; rows added in a later commit)
> - [x] the test reports of the evidence runs from before this change are downloaded before they expire and kept in `docs/evidence/ci-reports/`, linked from the CI evidence log
> - [x] `docs/ci.md` describes the new steps (coverage report, image build, where the image is stored and how to pull it), and its "Not in this pipeline yet" table no longer lists what this card delivers
>
> ## Tests
>
> - [ ] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commit: `SHA`) — not needed, SETUP-04 is a Task
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
> No test changed. `mvn verify` passes locally in Docker (31 tests, line coverage 97.2 %), and the Docker image builds locally.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**GKB-Ninja, 2026-12-16 19:51: approved**

> **Checked:** behaviour, requirements and maintainability at 633c5d1. Approving.
>
> - Seven of the eight criteria on #27 are met, and CI is green.
> - Line-ending check: it now also catches files with mixed CRLF and LF. PR #48 shows that a failed check skips **Build image**.
> - Evidence: the reports of all five older runs in the CI evidence log are saved.
> - Docs: `ci.md`, `scope.md`, `proposal.md` and `risks.md` match the change.
>
> Still open: the push to the registry only runs from `main`, so #27 stays open until we've checked the image there after the merge.

## #48 SETUP-04: line-ending check exercise (do not merge)

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/48) · by beytullaharslannn · opened 2026-12-16 18:23 · closed without merging 2026-12-16 18:31

> Controlled exercise for SETUP-04 (#27), as described in `docs/ci.md`, "Line-ending exercise". **Do not merge.**
>
> `docs/crlf-exercise.md` is stored with CRLF line endings on purpose. Expected: **Build and test** fails at **Check line endings**, which names the file; **Build image** doesn't run; merging is blocked. The next commit deletes the file and the checks turn green. Then this PR is closed without merging, and the branch is kept as evidence.
>
> Refs #27 SETUP-04

**beytullaharslannn, 2026-12-16 18:31: commented**

> Exercise done. The run on baa083b failed at **Check line endings**, which named `docs/crlf-exercise.md`, and **Build image** was skipped: https://github.com/GKB-Ninja/TechOne/actions/runs/49831964943
>
> After the file was deleted in 0e94610, everything passed: https://github.com/GKB-Ninja/TechOne/actions/runs/49832663014
>
> Recorded as D-03 in `docs/defect-log.md` and in the CI evidence log (PR #47). Closing without merging; the branch stays as evidence.

## #49 REQUIREMENTS-01 Client profile, stakeholders and first interview

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/49) · by GKB-Ninja · opened 2026-12-16 18:29 · merged 2026-12-17 20:53 by beytullaharslannn

> ## Card
>
> Closes #4 REQUIREMENTS-01
>
> ### Requirement IDs
> -
>
> ## What changed
>
> - `docs/client.md` describes the simulated client, how the store works today, and the three stakeholder roles.
> - `docs/client-log.md` holds assumptions A-01 to A-12 and the record of client session 1.
> - A-01 to A-10 are confirmed. A-11 changed: staff can close an Approved return whose item never arrived. A-12 is new and open: we ask it in session 2.
> - The return window is now worded the same way everywhere: the delivery day is day 0 and day 14 is the last day. `docs/scope.md` and the architecture note said "14 full days after delivery", which could also be read as 14 × 24 hours. The rule is the same.
> - `docs/scope.md` now also says that one order can contain several products, all or nothing (A-10), and that an item can only have one return request, as the diagrams already show.
> - `docs/scope.md` gets the version 2 row that PR #46 (USER-01) left out.
> - `docs/risks.md` (R-02: the interview is done), the architecture note and the README match the new files.
>
> **For Kerem, as the client:** please read the 12 answers in session 1 and confirm them in your review.
>
> ## Acceptance criteria
>
> - [x] `docs/client.md` describes the simulated client, a small technology retailer: its goals, how it works today, and who plays the client role. Nothing is presented as a real company
> - [x] at least 3 stakeholder roles are listed with goals, conflicts, decision authority and how to contact them. At least one operates the system (store staff) and at least one is affected without using it
> - [x] the first interview is held, and `docs/client-log.md` records the date, participants, questions, findings and decisions; will be ticked when Kerem confirms the answers in his review
> - [x] open questions are logged in `docs/client-log.md` as numbered assumptions, starting from Q1–Q8 in the architecture note (A-01 = Q1 … A-08 = Q8), each with the value we use until the client answers and the cards that depend on it
>
> ## Tests
>
> Documents only, no tests needed.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (README, `docs/scope.md`, `docs/risks.md`, architecture note)
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`
>
>
> <!-- ## Pairing -->
> <!-- If you paired, uncomment the 'Pairing' header and name your partner, such as "Pairs: @name and @name2". A third member reviews the PR. -->
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**beytullaharslannn, 2026-12-16 19:00: reviewed, comment only**

> Checked requirements: client.md and client-log.md meet all four criteria, links work, CI green. The Q&A in session 1 matches what was said (I asked the questions). The cards that depend on A-10 and A-11 (ORDER-01, UI-01, UI-02, RETURN-04, RETURN-05) are updated and commented.

**keremmozakca, 2026-12-17 02:13: reviewed, comment only**

> **Checked:** requirements (as the simulated client, the session 1 record) and consistency of the changed docs with `main`.
>
> **Session 1 (as the client):** I read the 12 questions and answers. They match what I said on 2026-12-15 (MS Teams, 22:05, 32 minutes, Beytullah asking, Gökhan taking notes). The findings F-1 to F-13 and the decisions follow from my answers. I confirm A-01 to A-10 and the change to A-11, so the third criterion can be ticked.
>
> **Before merging**
> 1. The branch conflicts with `main` in `docs/ai-usage.md`, `docs/risks.md` and `docs/scope.md`: SETUP-04 (#47) and NOTES-2026-12-16 (#50) were merged after it started.
> 2. `docs/scope.md` version numbers: `main` already has version 2 = SETUP-04 (2026-12-16), and this PR adds 2 = USER-01 and 3 = REQUIREMENTS-01. After the merge they need one sequence, for example 3 = USER-01's Data row (changed on 2026-12-15, row added on 2026-12-16) and 4 = REQUIREMENTS-01, with the header `Version 4, 2026-12-16`.
>
> **Not blocking**
> - The Return requests row in `scope.md` cites A-12, which is still open. Adding "(A-12, still open)" would keep readers from taking it as confirmed.
> - Thanks for adding the version row for USER-01's scope change; I missed it in PR #46.
>
> I'll approve once the conflicts are resolved.

**GKB-Ninja, 2026-12-17 12:05: commented**

> Thanks for checking. The conflicts with main are resolved. `scope.md` now has one sequence in date order:
> 2 = USER-01 (2026-12-15),
> 3 = SETUP-04 (2026-12-16),
> 4 = REQUIREMENTS-01 (2026-12-16).
> This differs a little from your example, because our working agreement dates a change by when it was written. The return row says A-12 is still open, and the third criterion is ticked based on your review. Ready for another look.

**beytullaharslannn, 2026-12-17 20:51: approved**

> Checked requirements and the conflict fix (37978bb): no rows from main were lost in ai-usage.md, risks.md or scope.md, the scope versions run 2 to 4 in date order, and A-12 is marked as still open. Kerem confirmed session 1 as the client. CI green.

**beytullaharslannn, 2026-12-17 20:52: commented**

> Merging: approved, CI green, no conflicts. @GKB-Ninja the card closes with the merge; please check the Done date on #4. @keremmozakca #51 will need main merged in (ai-usage.md and architecture-note.md).

## #50 NOTES-2026-12-16 Instructor's answer to the proposal

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/50) · by GKB-Ninja · opened 2026-12-16 21:30 · merged 2026-12-16 21:37 by beytullaharslannn

> <!-- The PR title starts with the card ID. -->
> ## Card
>
> No card: recurring instructor-decision update.
> Refs #26 SCOPE-01.
>
> ### Requirement IDs
>
> -
>
> ## What changed
>
> The instructor answered our scope approval request with a like (👍) and no text. This PR saves our message, its English translation and a screenshot of the reaction in `docs/evidence/instructor/`, and adds a row to "Instructor decisions" in `docs/scope.md`.
>
> ## Acceptance criteria
>
> No card.
>
> ## Tests
>
> Documents only: no test needed.
>
> ## Docs
>
> - [x] Docs touched by this change are updated
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`
>
> <!-- ## Pairing -->
> <!-- If you paired, uncomment the 'Pairing' header and name your partner, such as "Pairs: @name and @name2". A third member reviews the PR. -->
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**beytullaharslannn, 2026-12-16 21:33: approved**

> Checked requirements: the evidence file has our message, its translation and the screenshot of the like; the scope.md row links to it, and the note on proposal version 3 is right (only the toolchain changed). ai-usage row present, CI green.

## #51 ORDER-01 Customer places an order within available stock

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/51) · by keremmozakca · opened 2026-12-17 02:30 · merged 2026-12-17 23:25 by beytullaharslannn

> ## Card
>
> Closes #8 ORDER-01
>
> **Client decision (2026-12-16): staff accounts cannot order.** As the client, I decided that only customers place orders; `POST /orders` answers 403 to staff. A staff member who wants to buy uses a separate customer account with another e-mail address (accounts come from the seed data, so such an account is added in `R__seed_data.sql`). A real customer never becomes staff. It makes candidate CR-4, "Only a signed-in customer shall be able to order", exact for staff. It is recorded in `docs/client-log.md` ("Question during ORDER-01", also on the list to confirm in session 2) and as architecture note D9.
>
> ### Requirement IDs
> - No baseline yet. Related candidates in `docs/client-log.md`: CR-4 (only a signed-in customer orders) and CR-5 (a short product rejects the whole order and leaves all stock unchanged).
>
> ## What changed
>
> - A signed-in customer places an order with `POST /orders`, JSON `{"lines":[{"productId":1,"quantity":2}]}`. The answer is 201 with the order: `id`, `customerId`, `status` (`CREATED`) and the lines with the price at the time of the order. Every product's stock goes down.
> - The order is all or nothing (architecture note D1): `JdbcOrderRepository` lowers each product's stock with `UPDATE ... WHERE available_stock >= ? RETURNING price` and saves the order, all in one transaction. If any product is short, the answer is 409 with that product's `productId`, and nothing changes.
> - The lines are reserved in productId order (cycle 6, from Beytullah's review), so two orders with the same products in opposite order can't lock each other.
> - 400 for a quantity below 1, an empty order or a body that isn't this JSON; 401 without a valid token; 403 for staff; 405 for other methods than POST; 503 when the database can't be reached (the same as `/products`).
> - The CI evidence log in `docs/ci.md` was missing USER-01's six TDD Red runs (PR #46), although it records every genuine failure on a PR. They are added with ORDER-01's five.
> - `main` was merged in after PR #49, keeping one AI usage row per person per day; the architecture note's REQUIREMENTS-01 change is v4 and ORDER-01's is v5.
> - `V4__orders.sql` adds the `customer_order` and `order_line` tables. Each line keeps its price, and RETURN-01 can point a return request at one line (D5).
> - Role rules live in `Access`: `requireCustomer` next to `requireStaff` (D9). `Sessions.signedInUser` reads the `Authorization: Bearer` header for `StaffOnly` and `OrderHandler` (D7). `/sign-in` and `/orders` now share one `Sessions`, so a token from sign-in works for ordering.
>
> **For the reviewer:**
> - An unknown `productId` gets 409 "Not enough stock for product N", because the UPDATE finds no row in both cases. The card doesn't ask for a separate answer; a later card can add one if the client wants it.
>
> **Not part of a TDD cycle:** `V4__orders.sql`, `JdbcOrderRepository` and the `/orders` wiring in `App` (5a7bc9d). Like the other JDBC repositories, they have no unit test; database tests come with ORDER-02. I checked them end to end with Docker Compose on my machine: Flyway applied `4 - orders`, a customer's order got 201 and `/products` showed the lower stock, an order with one product out of stock got 409 and no stock changed, staff got 403, and without a token the answer was 401.
>
> ## Acceptance criteria
>
> - [x] ordering 3 creates the order, and stock becomes 2: `OrderServiceTest.ordering3Of5LeavesStock2`, `OrderHandlerTest.customerGets201WithTheOrder`
> - [x] ordering 5 creates the order, and stock becomes 0: `OrderServiceTest.ordering5Of5LeavesStock0`
> - [x] ordering 6 is rejected as "not enough stock": no order is created and stock stays 5: `OrderServiceTest.ordering6Of5IsRejected`
> - [x] ordering any quantity of a product with stock 0 is rejected the same way: `OrderServiceTest.productWithNoStockIsRejected`
> - [x] a quantity of 0 or less is rejected, no order is created, and stock stays the same: `OrderServiceTest.quantity0IsRejected`, `OrderServiceTest.negativeQuantityIsRejected`, `OrderHandlerTest.quantity0Gets400`
> - [x] one order can contain several products: ordering 2 of product A (stock 5) and 1 of product B (stock 3) creates one order, and the stocks become 3 and 2: `OrderServiceTest.severalProductsMakeOneOrder`
> - [x] if one product is short, the whole order is rejected and the answer says which product is short: ordering 2 of product A (stock 5) and 1 of product B (stock 0) creates no order, and the stocks stay 5 and 0: `OrderServiceTest.shortProductRejectsTheWholeOrder`, `OrderHandlerTest.notEnoughStockGets409`
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`: six cycles
>
> ## Tests
>
> - [x] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commits: `744ce37`, `b744e2a`, `da36964`, `7e3c714`, `135ef67`, `3176261`)
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> New: `OrderServiceTest` (10), `OrderHandlerTest` (8), with `FakeOrderRepository`, an in-memory stand-in that commits only when the work doesn't throw and records the order of the reservations. 49 tests in total. No test was replaced; `StaffOnlyTest` and `AccessTest` are unchanged and green after the `Sessions` and `Access` refactors.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating: README ("Place an order"), architecture note v5 (D1 in the code with the productId order, D7, D9, ORDER-01's names until the diagrams are redrawn), `docs/client-log.md` (the staff decision), `docs/tdd-log.md`, `docs/ci.md` (ORDER-01's six and USER-01's six Red runs in the CI evidence log). `docs/scope.md` and `docs/risks.md` needed no change.
> - [x] AI output used in this PR has a row in `docs/ai-usage.md` (2026-12-16 and 2026-12-17)
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**beytullaharslannn, 2026-12-17 21:02: reviewed, comment only**

> Checked requirements, tests and behaviour: each criterion has a test, five TDD cycles in the log, CI green (48 tests, 97.7 % coverage). All-or-nothing is one transaction with rollback, so a short product changes nothing.
>
> Not blocking: reserving the lines sorted by productId would avoid the lock between two orders with the same products in opposite order.
>
> Before merging: main needs to be merged in (conflicts in ai-usage.md and architecture-note.md after #49).

**beytullaharslannn, 2026-12-17 21:30: asked for changes**

> Requesting one change: reserve the lines sorted by productId, so two orders with the same products in opposite order can't lock each other (one of them gets 503 today). Please add a test for it. Also merge main in to fix the conflicts in ai-usage.md and architecture-note.md.

**keremmozakca, 2026-12-17 22:34: commented**

> Thanks for the review, both changes are done:
>
> - **Lines reserved in productId order:** cycle 6. The Red commit 3176261 failed on its assertion ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/50135011404): `expected: <[1, 2]> but was: <[2, 1]>`), and the Green commit 2422dc3 sorts the lines before reserving them ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/50135644926), 49 tests green). The test is `OrderServiceTest.linesAreReservedInProductIdOrder`; `FakeOrderRepository` records the order of the reservations. Two orders racing against a real database stay ORDER-02's integration test, so ORDER-02's criteria don't change.
> - **`main` merged in** after #49 (8c3b783): the conflicts in `ai-usage.md` and `architecture-note.md` are resolved. REQUIREMENTS-01's architecture note change stays v4, and ORDER-01's is now v5.
>
> Docs updated with it: the TDD log (cycle 6), the CI evidence log, architecture note D1, and my staff decision now also in `docs/client-log.md`. The PR description is updated too.
>
> Could you take another look?

**beytullaharslannn, 2026-12-17 23:06: approved**

> Checked the requested change at 8644aca: OrderService now reserves the lines sorted by productId, and linesAreReservedInProductIdOrder checks the reservation order through FakeOrderRepository. The TDD log shows the Red failing on its assertion ([2, 1]) and the Green passing as cycle 6. main is merged in, the conflicts are resolved and CI is green (49 tests). Approving.

## #52 SETUP-05: Deploy each main build to the test environment

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/52) · by beytullaharslannn · opened 2026-12-17 21:16 · merged 2026-12-18 00:28 by GKB-Ninja

> ## Card
>
> Refs #35 SETUP-05
>
> The first deploy only happens on `main`, so the card is closed by hand after the merge, once that run is green.
>
> ### Requirement IDs
> - No baseline yet (REQUIREMENTS-04). Covers assignment section 8: test deployment, health check and logs.
>
> ## What changed
>
> A third CI job, **Deploy to test**, runs on `main` after **Build image**. The test environment is the job's own GitHub Actions runner: Docker Compose starts the image CI pushed for that commit (`docker-compose.test.yml`) with a fresh PostgreSQL database, and a smoke test asks `/health` until it gets 200, for up to 2 minutes. Each try gives up after 5 seconds, so the step also ends when the app never answers. The database password and `SEED_PASSWORD` are new random values for every deploy and are masked in the log. The logs of the app and the database are printed whether the deploy worked or not. PR runs skip the job, because only `main` is deployed.
>
> After Gökhan Koray's review:
> - `/sign-in` now answers 503 and logs a warning without the email or password when the database fails. Before, the connection closed with no answer and nothing was logged (defect D-04). TDD cycle: Red f7b43bd (run #90), Green a4e49d6 (run #91).
> - Each run on `main` gets its own concurrency group, so no merge is dropped from the queue and every merge is deployed.
> - `docs/ci.md` has a new "Test environment" section. Scope, risks (R-04 is now only the rollback rehearsal, below R-05), proposal, architecture note (v6), README, TDD log, defect log (D-04) and CI evidence log are updated.
>
> ## Acceptance criteria
>
> - [x] an image from main is deployed to the test environment, either automatically or after a documented manual approval ([main run #96](https://github.com/GKB-Ninja/TechOne/actions/runs/50161948075) deployed `dd0deae`)
> - [x] after each deploy, a smoke test calls `/health`, and the run fails if it doesn't get 200 (run #96: `/health answered 200 after 3 attempt(s): {"status":"UP"}`)
> - [x] the deploy never runs when an earlier step failed (`needs: image`, and **Build image** needs **Build and test**)
> - [x] errors are logged with enough detail to diagnose them, without passwords or personal data (the logs step always runs; passwords are random and masked; `/sign-in`, `/products` and `/orders` log a warning and answer 503 when the database fails, without the email or password: `SignInHandlerTest.databaseDownGets503AndIsLogged`, D-04)
> - [x] `docs/ci.md` says where the test environment is and how to deploy
>
> ## Tests
>
> - [x] Red–Green–Refactor cycle logged in `docs/tdd-log.md` (Red commit: `f7b43bd`). SETUP-05 is a Task, but the `/sign-in` fix changes behaviour, so it went test first.
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> New: `SignInHandlerTest.databaseDownGets503AndIsLogged`. No test was replaced. 50 tests, all green (run #94). The deploy job itself is checked by its own smoke test on `main`.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**GKB-Ninja, 2026-12-17 22:00: asked for changes**

> **Checked:** behaviour, requirements and maintainability at cad7047. Requesting changes.
>
> The deploy job is well built. A healthy app passes. An app that answers 503, one that crashes and a missing image each fail the job, and the logs step still runs. No password showed up in the output.
>
> Run #85 skipped the job, so the real image hasn't been deployed yet. The first two criteria stay open until the first `main` run.
>
> **Fix before merging**
>
> 1. **Criterion 4 (errors are logged) is only partly true.** `SignInHandler` doesn't catch database errors, so if the database fails during `/sign-in`, the connection closes with no answer and nothing is logged. PR #51 fixed the same problem for `/orders` with a logged warning and a 503. Please do the same here, failing test first, or untick the box and open a card for it.
> 2. **`docs/scope.md`, Infrastructure row:** the quoted sentence isn't the assignment's wording (it says "sufficient", not "enough"). A GitHub Actions runner is also neither local nor university-hosted. Please drop the quote and say plainly what the environment is.
> 3. **Risk R-04:** the title still says there is no registry or test environment, but what's left is the rollback rehearsal. At low likelihood it also belongs below R-05. `docs/proposal.md` still lists it under the old title in its five highest risks.
> 4. Smoke test: add `--max-time 5` to `curl`. With an app that never answers, the step ran past its 2-minute limit.
> 5. `docs/ci.md` says runs on `main` are never cancelled. This was already there before this PR, but by default GitHub keeps only one waiting run per concurrency group, so with three quick merges the middle commit might never be deployed ([docs](https://docs.github.com/en/actions/how-tos/write-workflows/choose-when-workflows-run/control-workflow-concurrency)). One way to fix it: `group: ci-${{ github.event_name == 'pull_request' && github.ref || github.run_id }}`
> 6. `docs/design/architecture-note.md` changed without a new version row.

**beytullaharslannn, 2026-12-17 23:43: commented**

> Fixed everything from the review:
>
> 1. /sign-in now answers 503 and logs a warning without the email or password when the database fails. TDD: Red f7b43bd (run #90, failed on the assertion), Green a4e49d6 (run #91). Recorded in tdd-log.md and the CI evidence log.
> 2. scope.md: the quote is gone; the row now says plainly that the environment is a GitHub Actions runner, neither local nor university-hosted.
> 3. R-04 retitled to the rollback rehearsal and moved below R-05; proposal.md updated.
> 4. curl has --max-time 5, and the loop stops after 2 minutes by time, not by attempts.
> 5. Concurrency group as you suggested; ci.md updated.
> 6. architecture-note.md has a version row (v6, after ORDER-01's v5).
> 7. ai-usage.md row rewritten after the runs, saying what I checked.
>
> main is merged in (after #51), mvn verify passes with 50 tests, run #94 is green.

**GKB-Ninja, 2026-12-18 00:15: asked for changes**

> **Checked:** behaviour, requirements, tests and maintainability at f6e7ca2. All six points are handled, and the Red and Green runs match the TDD log. Three small things before I approve:
>
> 1. **PR description:** it still says "No test changed", but this PR adds `databaseDownGets503AndIsLogged`. Please list the test, fill in the Red commit (f7b43bd) and mention the `/sign-in` fix under criterion 4.
> 2. **`docs/defect-log.md`:** the `/sign-in` problem was a real defect on `main`, so it needs a row (D-04), like D-02. Please link it from the PR #52 row in the CI evidence log too.
> 3. **`docs/design/architecture-note.md`:** the v6 row is there, but the status line at the top still says v5.

**beytullaharslannn, 2026-12-18 00:23: commented**

> Added D-04 to the defect log and linked it from the CI evidence log, set the architecture note status to v6, and updated the PR description (new test, Red commit, the /sign-in fix under criterion 4).

**GKB-Ninja, 2026-12-18 00:28: approved**

> **Checked:** behaviour, requirements, tests and maintainability at 252ab47. All points from my review are handled: the /sign-in 503 with its TDD cycle, scope, R-04, the smoke-test timeout, the concurrency group, the architecture note, the D-04 defect row and the PR description. CI is green. Approving.

## #53 REQUIREMENTS-03: Scenarios and second elicitation round

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/53) · by beytullaharslannn · opened 2026-12-19 23:21 · merged 2026-12-20 17:59 by GKB-Ninja

> ## Card
>
> Closes #19 REQUIREMENTS-03
>
> ### Requirement IDs
> - No baseline yet (REQUIREMENTS-04). New candidates CR-12 to CR-17 go to REQUIREMENTS-02.
>
> ## What changed
>
> Session 2 with the simulated client, using a second technique: a prototype walkthrough. The owner, played by Gökhan Koray this time, saw the running app (catalogue, an order taking stock, a rejected order, staff refused) and answered nine questions about it and about returns (`docs/client-log.md`, "Session 2"). Team members now take turns playing the client; `client.md`, `scope.md` and `proposal.md` say so.
>
> The answers are written as findings F-14 to F-24 and candidates CR-12 to CR-17, each with its source. Three detailed scenarios are in the new `docs/scenarios.md`: two customers ordering the last item, an order with a short product, and a return requested after the window.
>
> One conflicting expectation is resolved: the owner wanted an optional return reason (S2-5) and to refuse a return when the customer says they broke the item (S2-6). In S2-10 he chose no reason field, with the item's condition checked only when the parcel is opened, and withdrew the S2-6 refusal. The reason field and staff ordering for phone customers are deferred features in `scope.md`. A-12 is confirmed.
>
> ## Acceptance criteria
>
> - [x] a second technique is used, such as analysing real store return policies or walking the client role-player through a prototype, and what we looked at is recorded (prototype walkthrough, session 2 in `docs/client-log.md`)
> - [x] the findings are written as requirement candidates, each with its source (F-14 to F-24, CR-12 to CR-17)
> - [x] at least 3 detailed scenarios are written, each with the initial state, normal flow, exceptions, concurrent activity where relevant, and the final state (SC-1 to SC-3 in `docs/scenarios.md`)
> - [x] at least one ambiguous or conflicting expectation is resolved, and the decision is recorded (S2-10, "Decisions" in session 2)
>
> ## Tests
>
> - [ ] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commit: `SHA`)
> - [ ] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> Task card with documents only, so no test.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**GKB-Ninja, 2026-12-20 17:15: asked for changes**

> Checked: requirements (as the client role-player for session 2, which is the check client.md asks of the role-player) and consistency with the other docs. Requesting changes.
>
> As the client: S2-1 to S2-10 are recorded correctly, and the S2-10 decision with the "Changed by" notes matches what I meant. Two corrections to my own answers:
> - S2-4 / F-18 / SC-1: by "staff lower the stock by hand" I meant subtracting what was sold, not typing a new total. INVENTORY-01 sets an absolute value, which can overwrite an order's reservation and oversell (staff read 2, an order takes 1, staff type 1). Please drop the counter-sale bullet from SC-1's concurrent activity, or mark it as open, and add "set vs. subtract" to the open questions for INVENTORY-01 / REQUIREMENTS-02.
> - CR-15: the owner doesn't use TechOne (client.md). Please reword as "No user, customer or staff, shall be able to accept a return request after the return window."
>
> Things to fix:
> - ai-usage.md: I added my two rows (2026-12-19 and 2026-12-20) on this branch in commit 0705059; that commit only adds my own rows. Please also say in your row what the AI produced (translation, findings, scenarios?) and what you changed/checked.
> - client.md lines 44–46: the stakeholder contact column still says Kerem.
> - scope.md line 74: "A-12, still open" -> confirmed in S2-9.
> - proposal.md line 127: the second technique was the prototype walkthrough of the running app, not the browser pages (UI-01 isn't built yet).
> - risks.md: R-02 still says REQUIREMENTS-03 is to do; add a history row. R-05's "Kerem's own project work" should cover every member who plays the client.
> - client-log.md session 2: add "Still open after this session": INVENTORY-01 set vs. subtract; after S2-10 it's unclear when staff would reject a Requested return at all, although F-7 and RETURN-03 expect rejections with a reason (ask in the next session); where the staff rule from F-24 (wait 14 days after approval) is written down.
> - Session 2: "Prepared with" names PR #51 but no commit. On 2026-12-19 main was at dd0deae (merge of #52, CI run #96), which is what I ran. Please write that commit. Give S2-10 its own time, since it was a follow-up question.
> - The stock message's product number depends on the database: the record quotes "product 4" for the keyboard, but on my fresh run the keyboard is id 1 (/products), because the seed doesn't fix the ids. In the record and SC-2, please write the message as "Not enough stock for product <id>", or say that the number came from your database.
> - proposal.md line 63: the Store staff conflict still calls Q3 an open question; it was confirmed in S1-9.
> - CR-12 says "each short product". Fine by me, but note for REQUIREMENTS-02 that OrderService stops at the first short line today.

**beytullaharslannn, 2026-12-20 17:30: commented**

> Fixed everything from the review:
> - S2-4: your correction is recorded (subtract, not set); F-18 updated; SC-1's counter sale is marked open.
> - CR-15 now says "customer or staff".
> - "Still open after this session" added: set vs. subtract for INVENTORY-01, when staff reject a Requested return, where the F-24 staff rule is written down, and the CR-12 note about OrderService.
> - "Prepared with" names main at dd0deae (run #96); S2-10 has its own timing.
> - The stock message is written as "product <id>" in the record and SC-2, noting the number came from my database.
> - client.md contacts, scope.md A-12, proposal.md lines 63 and 127, risks.md R-02/R-05 with a history row, and my ai-usage row are updated.

**beytullaharslannn, 2026-12-20 17:43: commented**

> Fixed: SC-3 step 4 says only "staff"; my ai-usage row is split into 2026-12-19 (session 2) and 2026-12-20 (review fixes); proposal v5 and scope v6 rows list the line 63/127 fixes and A-12; R-02 typo.

**GKB-Ninja, 2026-12-20 17:59: approved**

> Checked: requirements and consistency with the other docs, against my review. All requested changes are in: d1249e1 (my S2-4 correction with F-18, SC-1 and "Still open"; CR-15; "Still open after this session"; the dd0deae commit and S2-10's timing; "product <id>"; client.md contacts, scope.md A-12, proposal.md lines 63 and 127, risks.md R-02/R-05 with a history row) and 7e9f1fc/3896c61 (SC-3 says staff only, ai-usage rows by day and in date order, the proposal v5 and scope v6 rows, the R-02 typo). Also checked the ci.md row for run #100: only Build image failed, on a Maven Central download, and run #101 passed with no pom.xml change. CI is green on fd81de5. Approving.

## #54 TEST-02: Defect analysis and fault-injection check

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/54) · by beytullaharslannn · opened 2026-12-21 18:41 · merged 2026-12-28 22:47 by GKB-Ninja

> ## Card
>
> Closes #37 TEST-02
>
> ### Requirement IDs
> - No baseline yet (REQUIREMENTS-04).
>
> ## What changed
>
> **Fault injection (exercise D-07):** in a separate working copy of `main`, `OrderService` was changed to accept a quantity of 0. Two tests caught it (`OrderServiceTest.quantity0IsRejected`, `OrderHandlerTest.quantity0Gets400`); with the code restored all 50 tests passed. It ran locally, so the evidence is the saved output in `docs/evidence/fault-injection/`. The message of commit 67aedd6 still calls it D-05; it is D-07 now.
>
> **Defect log:** D-02 to D-07 are analysed, with a table of the lessons that changed something. New row D-05: the lock order between two orders, found in the review of PR #51.
>
> **Pipeline (`ci.yml`):** **Build image** failed on this PR (run #105, Maven Central answered 429), after a similar failure on PR #53 (run #100). It now reuses the image layers of earlier runs (`cache-from`/`cache-to: type=gha`), so the Maven dependencies are only downloaded again when `pom.xml` or the base image changes, or the cache expires. Recorded as D-06.
>
> **Working agreement:** one new line, suggested by Kerem: when you fix a failure in one handler, check every handler for the same case. It needs every member's approval.
>
> ## Acceptance criteria
>
> - [x] at least 3 significant defects or clearly labelled exercises are analysed in the Analysis section of `docs/defect-log.md`: symptom, how it was found, affected behaviour, root cause, category, severity, fix and regression test, with links to the requirement, PR and CI run or saved output (D-02 to D-07)
> - [x] fault injection: a small fault is put into an important rule on a separate branch or working copy, a test catches it, and the code is restored. It has its own exercise row with the failing and passing CI runs or saved output. If it runs in CI, it runs on a PR that already has an approval, so the failing check is the only thing blocking the merge (D-07, run locally with saved output)
> - [x] at least one lesson leads to a change in a test, a policy, a requirement or the pipeline ("Lessons that changed something")
> - [x] the CI evidence log and the defect log are up to date, and every CI row about a defect or exercise links to its defect-log row too
>
> ## Tests
>
> - [ ] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commit: `SHA`)
> - [ ] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> Task card; no test changed. The fault injection used the existing tests.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**beytullaharslannn, 2026-12-21 18:50: commented**

> Build image failed on the first run because Maven Central answered 429. It was the second time (after run #100 on PR #53), so Build image now reuses cached image layers (type=gha), and run #106 is green. Recorded in D-06 and the CI evidence log.

**GKB-Ninja, 2026-12-23 03:50: asked for changes**

> **Checked:** requirements, tests, behaviour and maintainability at 233e9a2. Requesting changes.
>
> The fault injection (D-05) is good: the right two tests catch the fault, and all 50 pass with the code restored. D-04 is a clear lesson that led to a new test.
>
> **Fix before merging**
>
> 1. **D-06, the fix isn't shown to work yet.** Run #106 has no `CACHED` step, and `dependency:go-offline` ran in full (24.7 s), so it only passed because Maven Central answered. After your next push, check that this step says `CACHED`, then link that run in D-06 and in its row in the CI evidence log. The first `main` run after the merge starts without this cache, because PR caches aren't shared with `main`.
> 2. **Criterion 1 of the card:** it asks for the category, severity, and links to the requirement and PR in the Analysis section. D-02 and D-04 have none of these there. D-05 needs its category and a link to the requirement; it has no PR, and its severity is n/a. D-02 and D-04 are "minor", but the assignment asks for "significant defects or controlled diagnostic exercises". Please check D-02 against our scale: without the id nobody could order, which may be "critical (blocks the main workflow)", although the review caught it before ORDER-01 was built. Say which rating you chose and why. If either one stays minor, say why it's still worth analysing.
> 3. **Lessons table, two rows aren't accurate:**
>    - D-02 says a requirement changed, but CATALOG-01's criteria were never edited to include the id. The code, its test and the README changed.
>    - D-03 didn't lead to the line-ending check. That came from the Week 3 decision about PRs #23 and #28, and D-03 tested it.
> 4. **Defect log, one missing row:** the card asks for the defect log to be up to date, but the lock order between two orders (concurrency), which you found in the review of PR #51, has no row. The code is already fixed, so only the log needs changes:
>    - Add it as D-05, after D-04, because it's from 2026-12-17. The details are in the TDD log, "ORDER-01 lines are reserved in productId order". Link it from the row of run 50135011404 in the CI evidence log too.
>    - Rename the fault injection from D-05 to D-07: its row and analysis heading, the AI usage row and the PR description. D-06 stays, and the log is then in date order. Commit 67aedd6 still says D-05, so please note the new number in the PR description.
>    - Add a sentence to the D-04 analysis that `/orders` had the same problem while ORDER-01 was being built (TDD log, "ORDER-01 POST /orders answers 405 to other methods and 503 when the database is down"). Section 9 of the assignment says "Explain the pattern and prevention action", and that is the pattern.
>    - Please analyse it in the Analysis section too, and rate it by our scale. A customer could get 503 although the item was in stock, so it may be "major (a rule is wrong)". Say that it was found by reasoning in review: the TDD log notes that a local race of 40 pairs never triggered it.
> 5. **`docs/ci.md`, "Not in this pipeline yet":** remove the TEST-02 row, because this PR delivers it.
> 6. D-06 root cause: only run #105 got a 429. Run #100 says "Could not find artifact".
> 7. "All three handlers": four endpoints use the database, and `/health` has a database-down test too.
> 8. `fault.diff` isn't a valid patch (`git apply` rejects it). Please replace it with real `git diff` output.
> 9. "Only downloaded again when `pom.xml` changes": also when the base image changes or the cache expires.
> 10. The PR description doesn't mention the `ci.yml` change or the failure on this PR. If AI helped with the cache change, add it to the AI usage row.
> 11. Please tick the boxes on #37 once each criterion is met.
> 12. also analyse D-06, because it happened twice and changed the pipeline, and D-03, labelled as an exercise, because the lessons table uses it.

**GKB-Ninja, 2026-12-23 03:55: commented**

> Two additions to my review:
>
> - **Point 4:** "analyse it" means the lock order (the new D-05), not `/orders`. For `/orders`, one sentence in the D-04 analysis is enough.
> - **One more small fix, in the fault injection row (D-05 now, D-07 after the renaming):** the 201 comes from the fake repository in the tests. With the same fault in the real app, `CHECK (quantity > 0)` in `V4__orders.sql` would still refuse the order, so nothing would be saved and the customer would get 503 instead of 400. Please say that in the row. The exercise itself is still valid.

**keremmozakca, 2026-12-27 23:24: reviewed, comment only**

> Checked: requirements, tests and behaviour at 233e9a2, against TEST-02's criteria and section 9 of the assignment.
>
> Fault injection (D-05): the saved outputs match the description: 50 tests with 2 failures (OrderServiceTest.quantity0IsRejected, OrderHandlerTest.quantity0Gets400), then 50 with 0 failures. The changed line is the real one, OrderService.requireValid line 52. negativeQuantityIsRejected still passes with the fault, which is right: < 0 still refuses -1, so only the boundary at 0 is broken, and the two boundary tests catch it. Good choice of rule.
> ci.yml cache: the change is small and only touches Build image; Build and test and the deploy are unchanged.
> I agree with all twelve points in Gökhan's review and have nothing to add to them, except one lesson:
>
> One more lesson for the table (section 9, "pattern and prevention action"): the same gap was found twice on the same day. On 2026-12-17, ORDER-01's cycle 5 found that /orders gave no answer when the database was down (TDD log, "ORDER-01 POST /orders answers 405 to other methods and 503 when the database is down"). Nobody then checked the other handlers, and /sign-in had the same gap, found later that day in the review of PR [#52](https://github.com/GKB-Ninja/TechOne/pull/52) (D-04). I built both handlers, so this is my miss too. The pattern isn't only "a handler lacks a test"; it's "a fix in one place wasn't checked in the places like it". A prevention action could be a policy line in the working agreement or a reviewer check in the PR template: "When you fix a failure in one handler, check every handler for the same case." If you add it, the lessons table gets a "policy" row next to the test and pipeline ones.
>
> I'll approve once Gökhan's points are fixed.

**beytullaharslannn, 2026-12-27 23:41: commented**

> All points from both reviews are handled:
>
> - Cache (1): run #107 shows `dependency:go-offline` as CACHED. Linked in D-06 and in the CI evidence log.
> - Analysis (2, 12): D-02 to D-07 each have category, severity, and links to the requirement and the PR where there is one. D-02 is now critical. D-04 and D-06 stay minor, with the reason.
> - Lessons (3): the D-02 row says test, not requirement. D-03 is out of the table, with a note that it only tested the check.
> - Defect log (4): the lock order is D-05 (major) and linked from its CI row. The fault injection is D-07. The D-04 analysis mentions /orders.
> - Small fixes (5-9): the TEST-02 row is removed from ci.md, the two Maven errors are separated, "four endpoints", a real git diff that applies, and when the cache is not used.
> - PR description, AI usage rows and the boxes on #37 are updated (10, 11).
> - The D-07 row says the real app would answer 503 and save nothing.
> - Kerem's lesson is a new line in the working agreement. It needs approval from both of you.

**keremmozakca, 2026-12-28 00:40: approved**

> **Checked:** requirements, tests, behaviour and maintainability at 0ace929, against TEST-02's criteria, section 9 of the assignment, Gökhan's twelve points and my lesson.
>
> - **Gökhan's points:** each one is handled. I checked the ones that can be checked against the runs and the code: run #107's **Build image** log shows `dependency:go-offline` as `CACHED` (point 1); `fault.diff` now applies cleanly to e39cc98 with `git apply --check` (point 8); the TEST-02 row is gone from "Not in this pipeline yet" (point 5); D-02 to D-07 each have category, severity and links in the Analysis section (points 2 and 12).
> - **"All four endpoints have a database-down test":** true. `HealthHandlerTest.returnsDownWhenDatabaseIsNotReachable`, `CatalogHandlerTest.returns503WhenProductsCannotBeRead`, `OrderHandlerTest.databaseDownGets503` and `SignInHandlerTest.databaseDownGets503AndIsLogged`. ORDER-03's new step handler in PR #55 already has one too (`OrderStepHandlerTest.databaseDownGets503`), so it follows the new rule.
> - **D-05 (lock order):** matches what happened on PR #51: found by reasoning in Beytullah's review, the 40-pair race that never triggered it, the test and the runs. Rating it major is right, since an order within stock could be refused.
> - **D-07:** the note about `CHECK (quantity > 0)` and the 503 is accurate.
> - **Working agreement:** the new line is the lesson I suggested, worded as a rule a reviewer can check. I agree with it, and its row in "Changes to this agreement" names where it came from.
> - **Card #37:** all four boxes are ticked, and each is true.
> - The PR removes no line from `main` except the intended edits (the D-02 rating, the replaced Analysis intro, the CI rows that now link D-05 and D-06, and the TEST-02 row in `docs/ci.md`).
>
> Approving.

**GKB-Ninja, 2026-12-28 22:46: approved**

> **Checked:** requirements, tests, behaviour and maintainability at 0ace929. All 12 points and my follow-up comment are handled.
>
> - D-06: `dependency:go-offline` says `CACHED` in runs #107 and #108.
> - D-07: `fault.diff` applies to e39cc98, and the row explains the 503 in the real app.
> - D-02 to D-07 have category, severity and links. The ratings for D-02 (critical) and D-05 (major) fit our scale.
> - The four ticked boxes on #37 are true.
> - I agree with the new working agreement line about checking every handler.
>
> Approving.

## #55 ORDER-03: Simulated payment, delivery and order history

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/55) · by beytullaharslannn · opened 2026-12-27 23:45 · merged 2026-12-28 23:40 by beytullaharslannn

> ## Card
>
> Closes #10 ORDER-03
>
> ### Requirement IDs
> - No baseline yet (REQUIREMENTS-04).
>
> ## What changed
>
> - An order moves Created → Paid → Shipped → Delivered, one step at a time. Skipping, repeating or reversing a step gets 409 and changes nothing.
> - Placing an order also pays it, with a simulated payment that always succeeds (A-04). `POST /orders` now answers with status `PAID`.
> - Staff mark an order as shipped with `POST /orders/<id>/ship`. The delivery service is simulated and has no account, so staff send its message with `POST /orders/<id>/deliver`. The time of delivery is saved.
> - `GET /orders` lists the signed-in customer's own orders with their status and delivery time.
> - Two new migrations: `V5__order_steps.sql` and `V6__order_delivery_time.sql`.
>
> Who triggers each step, and the trade-offs, are in the architecture note, D10.
>
> ## Acceptance criteria
>
> - [x] an order moves Created → Paid → Shipped → Delivered, and who or what triggers each step is documented
> - [x] skipping or reversing a step is rejected, and the status stays the same
> - [x] the delivery date is saved when the order is delivered
> - [x] a customer sees their own orders and statuses, and never another customer's
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`
>
> ## Tests
> - [x] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commits: 537ad92, aad7131, 38027ab, 3a4e8e7)
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> New: `OrderStepsTest` (4), `OrderStepHandlerTest` (6), `placedOrderIsPaid`, `rejectedOrderIsNotCharged` and `failedPaidStepLeavesNothingBehind` in `OrderServiceTest`, `customerSeesOnlyTheirOwnOrders` and `onlyCustomersHaveAnOrderList` in `OrderHandlerTest`.
>
> Changed ORDER-01 tests, because the behaviour changed:
> - `customerGets201WithTheOrder` expects `PAID` instead of `CREATED`.
> - `ordering3Of5LeavesStock2` no longer checks the status.
> - `getGets405` is replaced by `putGets405`, because `GET /orders` now has an answer.
> - `databaseDownGets503` also checks `GET /orders`.
>
> The new SQL has no automated test yet; ORDER-02 brings a database to CI. The built app was run once against a temporary PostgreSQL 17: order, ship, deliver, both customers' lists, the refusals, and 503 with the database stopped.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`
>
> The architecture overview diagram still shows a `DeliveryGateway`, which the code doesn't have. The note says so until the diagram's next update.

**keremmozakca, 2026-12-28 20:06: asked for changes**

> **Checked:** behaviour, requirements, tests and maintainability at 2d4c709, against ORDER-03's criteria, SR-11 and SR-12 in the draft baseline (PR #56), and D10.
>
> - All 64 tests pass in my own checkout. `OrderStepsTest` covers a skipped, a reversed and a repeated step, and the delivery time only on delivery; `OrderStepHandlerTest` covers 404, 403/401, 405 and 503. The new step handler has its database-down test, as the new working agreement line in PR #54 asks.
> - `moveTo` is one conditional UPDATE, so two requests can't both make the same step. Good that it follows D1.
> - The four boxes on #10 are true, and D10 documents who triggers each step.
> - The PR removes no line from `main` except the intended edits (the `CREATED` → `PAID` answer in the README, the `DeliveryGateway` lines in `scope.md` and the architecture note, and the version lines).
>
> **Fix before merging**
>
> 1. **An order that was saved can be answered as failed.** `placeOrder` saves the order in one transaction and marks it Paid in a second one (`moveTo`). If the second one fails, for example the database drops between the two, the stock is already taken and the order exists as Created, but `OrderHandler` answers 503 "Ordering is not available right now". The customer then believes nothing happened and orders again, so the stock is taken twice (goal 1). D10's trade-off mentions the order staying Created, but not that the customer is told it failed.
>    A small fix: charge and move Created → Paid inside the same `inTransaction` as the save (`transaction.changeStatus(id, CREATED, PAID)` after `save`). The payment is simulated and always succeeds (A-04), so nothing outside can be half done, and a short order is still never charged, because `reserve` throws before. A test with a transaction that fails at `changeStatus` would show that no order and no stock change are left behind. Then the trade-off sentence in D10 can go.
>
> **Notes, no change needed**
>
> - `deliveredAt` is saved and shown in UTC. RETURN-01 (my next card) will count the 14 days in store time (A-09), so I'll convert there; nothing to change here.
> - **Merge order:** this PR, PR #54 and PR #56 touch the same files. `scope.md` gets a version 7 here and versions 7 and 8 in #56; `ai-usage.md` gets a new last row in all three; `ci.md` has rows that #54 also edits. Whichever merges later has to renumber and resolve. If #56 goes first, I'll take care of #56's side.

**keremmozakca, 2026-12-28 21:05: commented**

> **Rule breach, 2026-12-28 (noted by Kerem):** I reviewed this PR and requested changes while the ORDER-03 card was still in In Progress, not in Review.
>
> - **Rule:** working agreement, "When a card can move": a card is in Review when its PR is open, CI is green and it is waiting for another member's review. The review should come once the card is there.
> - **Why the card isn't in Review:** the Review column is at its WIP limit of 2, with TEST-02 (#54) and REQUIREMENTS-02 (#56). Moving ORDER-03 there would have broken the limit, so the card stayed in In Progress, as it should.
> - **What happened:** the PR was open, not a draft, with CI green and me as the requested reviewer, so I reviewed it straight away, before a place opened in Review.
> - **Put right:** the card stays where it is. It moves to Review once #54 or #56 is merged, and my review stands.
>
> @GKB-Ninja, could you please record this under "Rule breaches" in the weekly notes, with this comment as the link (working agreement, "When a rule is broken", step 4)?

**beytullaharslannn, 2026-12-28 23:19: commented**

> Point 1 is fixed. You were right: the order and the taken stock stayed when the Paid step failed.
>
> - Red 3a4e8e7: a test where the Paid step fails. The stock stayed at 2 instead of going back to 5.
> - Green 6f035f3: taking the stock, saving, marking Paid and charging are now one transaction. The charge comes last, so an order that can't be marked Paid isn't charged.
> - I also made the Paid step fail on a real PostgreSQL 17: 503, no order, no stock change.
> - The trade-off sentence in D10 is gone, and the note says where sequence diagram 1 differs.
> - #54 is merged, so main is merged into this branch, and the defect is recorded as D-08.

**keremmozakca, 2026-12-28 23:39: approved**

> **Checked:** behaviour, tests and maintainability at 36166ce: the fix for my review point, its TDD cycle, and the merge of `main`.
>
> - **The fix:** `placeOrder` now takes the stock, saves the order, marks it Paid and charges it in one `inTransaction`, with the charge last. So a failure anywhere leaves no order, no stock change and no charge, and the customer can safely order again.
> - **Red and Green:** the Red commit 3a4e8e7 failed in CI on its assertion only (65 tests, 1 failure), and the Green commit 6f035f3 passed (65 of 65). `failedPaidStepLeavesNothingBehind` checks all three: stock back to 5, no saved order, nothing charged.
> - **Same case elsewhere** (the new working agreement line): the only other multi-step write is `moveTo`, and it already saves the delivery time in the same transaction as Delivered, so nothing else has this gap.
> - **Merge of `main`:** all 65 tests pass in my own checkout too. The PR removes no line from `main` except intended ORDER-01 lines that ORDER-03 changes on purpose (the `CREATED` answer, `GET /orders` no longer being 405, the new `OrderService` constructor), and the replaced tests are named in the PR description.
> - D10 no longer has the trade-off sentence, and D-08 records the defect.
>
> Approving.

**keremmozakca, 2026-12-28 23:43: commented**

> A small follow-up, found when I ran this PR against a real PostgreSQL after approving it: a staff account that asks for the order list (`GET /orders`) gets 403 with the message "Only customers can order". The 403 is right, but the message is about ordering, while the request only asked for the list.
>
> - **Where:** `OrderHandler`, the `Access.requireCustomer` branch, which answers the same text for GET and POST.
> - **Suggestion:** for GET, answer "Only customers have an order list", and keep "Only customers can order" for POST. `OrderHandlerTest.onlyCustomersHaveAnOrderList` could also check the message, so it stays right.
> - **Not urgent:** the behaviour is correct and nothing else changes. It's a code change, so it needs a PR with a card ID (working agreement); could it go into your next PR that touches `OrderHandler`, for example ORDER-02?
>
> Everything else worked on the real database: an order is Paid at once, skipping or repeating a step gets 409, customers and anonymous users can't ship (403, 401), the delivery time is saved, each customer sees only their own orders, and with the Paid step forced to fail the answer is 503 with no order and no stock change.

## #56 REQUIREMENTS-02 First requirements baseline

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/56) · by keremmozakca · opened 2026-12-28 00:05 · merged 2026-12-29 00:37 by beytullaharslannn

> ## Card
>
> Closes #5 REQUIREMENTS-02
>
> ### Requirement IDs
> - This PR creates them: UR-1 to UR-8, SR-1 to SR-18, NFR-1 to NFR-4, OR-1 to OR-6 in `docs/requirements.md`.
>
> ## What changed
>
> - New `docs/requirements.md`, the first requirements version: 8 user requirements, 18 system requirements, 4 measurable non-functional requirements and 6 organisational requirements, each with ID, statement, classification (user or system, functional or non-functional, domain source where it applies), source, rationale, priority, dependencies, status, version and verification method.
> - Two form-based specifications for the rule-heavy return operations (FS-1 request a return, FS-2 record a returned item) and a decision table for return eligibility (DT-1).
> - What became of each candidate CR-1 to CR-17, the conflicts and ambiguities with how each was resolved (K-1 to K-6), the dependencies, and two rules for staff that the system doesn't enforce (BR-1, BR-2).
> - Decisions from the question round of 2026-12-27 (Beytullah as the client, recorded in `docs/client-log.md`, "Question round during REQUIREMENTS-02"):
>   - priorities: Must for goals 1–3 and for the order steps and return status changes the return rule needs; Should for the customer's own views;
>   - **K-2:** staff add or subtract an amount of stock instead of setting a new total. The owner subtracts what was sold (S2-4, corrected), and a typed total can overwrite an order placed at the same moment. This changes INVENTORY-01 (Gökhan has the final say on how it is built) and `scope.md` capability 2;
>   - **K-3:** CR-12 (name each short product and its stock) is deferred; it is the backup for the change to an implemented rule if RETURN-06 doesn't fit;
>   - the team's measurement conditions are accepted; NFR-1's test loads 40 products with enough stock, because the seed's 46 units would run out at once.
> - The scope's fallback is applied (team decision, 2026-12-27): RETURN-05 wasn't Done on 2026-12-22, so the browser pages (UI-01, UI-02) are deferred. `scope.md` (version 9), `docs/dependency-map.md` (RELEASE-01 no longer waits for UI-02), `docs/risks.md` (R-07 closed), `docs/scenarios.md` (SC-2, version 2) and the README follow. NFR-2 can't be measured without the staff pages, which TEST-01 records as a limitation.
> - `docs/client-log.md`: new assumption A-13 (when staff reject a Requested return), for the next client session; the four items left open by REQUIREMENTS-03 now say where they were decided.
> - SR-5 and SR-11 follow ORDER-03 (PR #55): an order is paid when it is placed, staff mark it shipped and send the delivery message for the simulated delivery service.
> - README links the requirements.
>
> **For the reviewer:** Gökhan, please confirm K-2 for INVENTORY-01 and the deferral of the pages. The card changes (INVENTORY-01, ORDER-02, RETURN-01, RETURN-05; UI-01 and UI-02 to Backlog; RELEASE-01's relationship) are made on the board after the review agrees, before merging.
>
> ## Acceptance criteria
>
> - [x] there are at least 6 user requirements, 12 system requirements and 4 measurable non-functional requirements: UR-1 to UR-8, SR-1 to SR-18, NFR-1 to NFR-4
> - [x] each requirement has an ID, statement, classification (user or system, functional or non-functional, domain source), source, rationale, priority, dependencies, status, version and verification method
> - [x] each NFR has a measure, a threshold and the conditions it is measured under
> - [x] there are 2 form-based specifications for rule-heavy operations, and a decision table for return eligibility: FS-1, FS-2, DT-1
> - [x] organisational requirements (review, CI) are listed separately from product behaviour: OR-1 to OR-6
> - [x] conflicts and dependencies are noted, and priorities are agreed: K-1 to K-6, "Dependencies"; priorities agreed with the client on 2026-12-27 (client log, R2-1)
> - [x] Feature cards affected by the baseline have their "Done when" lists updated to the explicit values, each with a comment linking the requirement and its source: INVENTORY-01, ORDER-02, RETURN-01 and RETURN-05, after this review agrees
>
> ## Tests
>
> - [ ] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commit: `SHA`): not a Feature card, documents only
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> No code or test changes. CI still runs (65 tests after #54 and #55 were merged).
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating: `docs/requirements.md` (new), `docs/client-log.md` (question round, A-13, open items), `docs/scope.md` (capability 2, deferred pages and CR-12, versions 8 and 9), `docs/dependency-map.md`, `docs/risks.md` (R-07), `docs/scenarios.md` (SC-2), `docs/proposal.md` (version 6: the pages deferred, stock added or subtracted, the deferred list now matches `scope.md`), README. The SRS, traceability and change log come with REQUIREMENTS-04.
> - [x] AI output used in this PR has a row in `docs/ai-usage.md` (2026-12-27)
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**beytullaharslannn, 2026-12-28 00:12: asked for changes**

> Reviewed for requirements and maintainability: `requirements.md` against the card's criteria, the client log and the cards. The counts are right, the test names exist, FS-1 and DT-1 agree with each other, and R2-1 to R2-4 match the answers I gave as the client.
>
> Please fix before the merge:
>
> 1. **Rationale is missing** in SR-12, SR-17, SR-18, NFR-2, NFR-3 and NFR-4. The card asks for one on every requirement, so criterion 2 isn't met yet.
> 2. **ORDER-02 is missing from "Cards updated by this baseline".** Its card says "passes reliably over repeated runs"; NFR-3 now gives the value: 100 runs, 0 failures.
> 3. **NFR-2's status** is Agreed, but it can't be measured without UI-02. By your own definition ("accepted, but not in this version") it is Deferred.
> 4. **NFR-4's list of staff-only endpoints** leaves out ORDER-03 (`/orders/<id>/ship` and `/deliver`, PR #55) and RETURN-05 (the list of waiting returns).
> 5. **Old text:**
>    - `client-log.md`, "Still open after this session": CR-12 is "built in UI-01", but K-3 defers it.
>    - `requirements.md`: A-13 is "to add to the client log", but it is already there.
>    - `proposal.md` (lines 39, 50 and 87) still has the browser pages in this version. Your AI usage row says the proposal was changed, but it isn't in this PR.
>
> Then the last criterion: update INVENTORY-01, RETURN-01, RETURN-05 and ORDER-02, each with a comment. Gökhan's OK on K-2 is needed first, because it changes INVENTORY-01.

**keremmozakca, 2026-12-28 00:21: commented**

> Thanks, all five are fixed:
>
> 1. **Rationale** added to SR-12, SR-17, SR-18, NFR-2, NFR-3 and NFR-4. I also checked every other requirement for all ten attributes: the organisational requirements (OR-1 to OR-6) had only four columns, so they now have classification, rationale, priority, dependencies, status and version too.
> 2. **ORDER-02** is in "Cards updated by this baseline": "passes reliably over repeated runs" becomes 100 runs, 0 failures (NFR-3).
> 3. **NFR-2** is now Deferred.
> 4. **NFR-4** lists every staff-only endpoint: INVENTORY-01, ORDER-03's `/ship` and `/deliver` (PR #55), RETURN-03, RETURN-04 and RETURN-05's waiting list.
> 5. **Old text:** the client log's CR-12 line now says deferred (R2-3); A-13 now says it is in the client log. `proposal.md` (version 6) has the pages deferred and stock added or subtracted. Its deferred list was also missing REQUIREMENTS-03's two deferred features (the return reason and staff ordering for a phone customer), so it now matches `scope.md`.
>
> One more change, from your PR #55: SR-5 and SR-11 now say that an order is paid when it is placed, and that staff mark it shipped and send the delivery message, so the baseline stays true after #55 merges.
>
> The card changes, now including ORDER-02, wait for Gökhan's OK on K-2.

**beytullaharslannn, 2026-12-28 00:25: review, since dismissed**

> Re-checked for requirements and maintainability: all five points are fixed. Every SR and NFR now has a rationale, ORDER-02 is in the card list, NFR-2 is Deferred, NFR-4 names every staff-only endpoint, and the old text is gone. SR-5 and SR-11 match what PR #55 does. The six ticked criteria are true.
>
> The last criterion is still open. Please merge only after Gökhan confirms K-2 and INVENTORY-01, ORDER-02, RETURN-01 and RETURN-05 are updated with their comments, because merging closes #5.

**GKB-Ninja, 2026-12-28 21:12: commented**

> Checked for requirements and maintainability: K-2, SR-9, SR-10 and the deferral of the pages, against the client log, the scope, INVENTORY-01 and PR #55.
>
> K-2: confirmed. INVENTORY-01 will add or subtract an amount, with one conditional UPDATE as in D1. There will be no "set a new total". This matches S2-4 as corrected on 2026-12-20.
>
> Pages: agreed. RETURN-05 wasn't Done on 2026-12-22, so UI-01 and UI-02 are deferred, as the fallback in `scope.md` says.
>
> Needs fix before merging (old text):
> 1. `scope.md` line 24 still says "staff can set stock", and so does `client.md` line 45 ("set stock"). Both should say that staff add or subtract stock.
> 2. `scenarios.md` line 28 (SC-1) still calls the counter sale "Open" and says INVENTORY-01 sets an absolute value. K-2 and SR-10 settle this.
> 3. SC-1's final state says customer1's order has status Created. With PR #55 it is Paid, as SR-5 and SR-11 already say.
>
> You can update the #7 card now.
> Please merge only after the four cards are updated and the last box on #5 is ticked.

**keremmozakca, 2026-12-28 21:37: commented**

> Thanks, the three points are fixed:
>
> 1. `scope.md` line 24 and `client.md` line 45 now say that staff add or subtract stock (`client.md` is version 3).
> 2. SC-1's counter sale is no longer "Open": staff subtract what was sold in one conditional UPDATE, so neither change overwrites the other (K-2, SR-10).
> 3. SC-1's final state has the order as Paid, and step 2 says that placing an order also pays it (SR-11).
>
> One more of the same kind: SC-1 step 4 said customer2 sees the sold-out product "by name", which is CR-12 and deferred. It now says the product is given by its id in this version, as SC-2 already does.
>
> The four cards (INVENTORY-01, ORDER-02, RETURN-01, RETURN-05) are updated with their comments, UI-01 and UI-02 are in Backlog, and RELEASE-01 no longer waits for UI-02. The last box on #5 is ticked. The push dismissed Beytullah's approval, so the PR needs one approval again before I merge.

**GKB-Ninja, 2026-12-28 22:15: commented**

> Full re-check at 1842eaa for requirements and maintainability. My three earlier points are fixed, and the cards are updated as described. Please fix these before I approve:
>
> 1. **Dependencies are reversed for returns** (`requirements.md` lines 157, 163, 170 and 331). SR-17 (RETURN-05) depends on SR-15 and SR-16, but the board and `dependency-map.md` build RETURN-05 before RETURN-03 and RETURN-04. SR-17 should depend on SR-13 only, and SR-15 should also depend on SR-17. Line 331 should follow the map: SR-11 → SR-13 → SR-17 → SR-15 → SR-16.
> 2. **Client rotation:** Beytullah played the client on 2026-12-27, but `client.md` line 13, `scope.md` line 11 and `proposal.md` line 25 name only you and me.
> 3. **`scope.md` line 131** still says "Proposed, to be agreed at the weekly check on 2026-12-15". We agreed to it at that check, so it should say "Agreed at the weekly check on 2026-12-15:". The weekly notes for that meeting are still being written and will record it too.
> 4. **Deferred pages:** SC-3 still says "The order page says…" (`scenarios.md` lines 66 and 85); in this version the API gives the date (SR-14). UR-7's status still lists UI-01, which is deferred.
> 5. **Quotes:** "they leave after two seconds of waiting" (NFR-1) and "the rules come before the pages" (UR-8) are our findings F-12 and F-13, not the owner's words in S1-11 and S1-12. Please quote the answers or cite the findings.
> 6. **NFR-4's threshold** is "0 passwords" in the repository, but `.env.example` and the README contain the placeholder `change-me`. Please say that the placeholder doesn't count, as R-08 does.
> 7. **Card #5:** all seven boxes are still open on the card; only the PR description is ticked. Please tick them there, because merging closes it.
>
> Correction to my earlier comment: only SR-11 says that a placed order is Paid, not SR-5.

**keremmozakca, 2026-12-29 00:08: commented**

> Thanks for the full re-check. All seven points are fixed, and `main` is merged in after #54 and #55 (`ai-usage.md` and `scope.md` conflicted):
>
> 1. **Dependencies:** SR-17 (RETURN-05) depends on SR-13 only, SR-15 also depends on SR-17, and the dependencies list follows the map: SR-11 → SR-13 → SR-17 → SR-15 → SR-16.
> 2. **Client rotation:** `client.md`, `scope.md` and `proposal.md` now name all three: me in session 1 and the question during ORDER-01, you in session 2, Beytullah in the question round during REQUIREMENTS-02.
> 3. **`scope.md`:** the fallback now says "Agreed at the weekly check on 2026-12-15:".
> 4. **Deferred pages:** SC-3 says the API gives the last return day (SR-14), not an order page; UR-7's status says the pages are deferred with UI-01.
> 5. **Quotes:** NFR-1 now quotes S1-11 ("If a page takes more than two seconds, they leave") and cites F-12; UR-8 cites F-13 instead of quoting S1-12.
> 6. **NFR-4:** the threshold is 0 real passwords or hashes; the `change-me` placeholder doesn't count, as R-08 says.
> 7. **Card #5:** all seven boxes are ticked there now.
>
> While merging:
>
> - **`scope.md` versions:** ORDER-03 took version 7, so this PR's two rows are now versions 8 and 9 (dated 2026-12-28, when their final wording was written). `risks.md` and the card comments on #7, #39, #42 and #43 now name the new numbers.
> - **AI usage:** I split my row by Turkey date: the review fixes and the card texts are on 2026-12-28, not 2026-12-27.
> - **K-2:** its "Decided by" now records your confirmation on this PR.
>
> All 65 tests pass on the merge, and it drops no line from `main` except the intended edits. Every line #55 added is still there.

**beytullaharslannn, 2026-12-29 00:23: asked for changes**

> **Checked:** requirements and maintainability at 9c28c60: Gökhan's seven points, the merge of `main`, and the updated cards.
>
> - **Gökhan's points:** all seven are fixed. The order SR-13 → SR-17 → SR-15 → SR-16 now matches the dependency map, the S1-11 quote matches the client log, and the seven boxes on #5 are ticked.
> - **Client:** I played the client in the question round of 2026-12-27, and it is now recorded in all three documents.
> - **Merge of `main`:** no code or test differs from `main`, and scope versions 7, 8 and 9 are in the right order.
> - **Links:** every relative link and anchor in the docs works.
> - **Cards:** #7, #9, #11 and #15 match the requirements, each with a comment that gives the source.
>
> **Please fix before merging**
>
> 1. **ORDER-03 is merged, but its requirements still say "Agreed".** By the definition in `requirements.md`, "Agreed" means not built yet. UR-4 (line 41), SR-11 (line 129) and SR-12 (line 135) should say "Implemented (ORDER-03)". The verification lines of SR-11 and SR-12 can then name the tests: `OrderStepsTest`, `OrderStepHandlerTest` and `OrderHandlerTest.customerSeesOnlyTheirOwnOrders`.
>
> Also, the PR description still says "49 tests"; it is 65 now.
>
> I'll approve as soon as this is in.

**GKB-Ninja, 2026-12-29 00:30: commented**

> I agree with Beytullah's point: UR-4, SR-11 and SR-12 should say Implemented before this merges. My seven points are fixed at 9c28c60, and I have no other changes for this PR.
>
> Not for this PR, I'll do these myself:
> - In INVENTORY-01's PR: a 401 and a 403 test for `/orders/<id>/deliver`. NFR-4 asks for both on every staff-only endpoint, and only `/ship` has them.
> - On the cards: RETURN-03, RETURN-04 and RETURN-05 get the 401/403 wording from SR-2 and NFR-4.

**keremmozakca, 2026-12-29 00:33: commented**

> Thanks, fixed:
>
> - **UR-4, SR-11 and SR-12** now say "Implemented (ORDER-03)". SR-11's verification names `OrderStepsTest`, `OrderStepHandlerTest` and the three Paid tests in `OrderServiceTest` (`placedOrderIsPaid`, `rejectedOrderIsNotCharged`, `failedPaidStepLeavesNothingBehind`); SR-12's names `OrderHandlerTest.customerSeesOnlyTheirOwnOrders` and `onlyCustomersHaveAnOrderList`.
> - **NFR-4** had the same kind of gap: its status now also counts ORDER-03's staff-only steps (`OrderStepHandlerTest.onlyStaffMoveAnOrder`).
> - I checked every test name in `requirements.md` against `main`: all of them exist.
> - The PR description says 65 tests now.

**beytullaharslannn, 2026-12-29 00:37: approved**

> **Checked:** requirements and maintainability at fdb2e86.
>
> - UR-4, SR-11 and SR-12 now say "Implemented (ORDER-03)", and their verification lines name the tests.
> - Every test named in `requirements.md` exists in the code.
> - No code or test differs from `main`, and CI is green.
>
> Approving.

## #57 RETURN-01 Customer requests a return

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/57) · by keremmozakca · opened 2026-12-29 00:51 · merged 2026-12-29 01:57 by beytullaharslannn

> ## Card
>
> Closes #11 RETURN-01
>
> ### Requirement IDs
> - SR-13 (return request, form FS-1, decision table DT-1), SR-14 (last return day), UR-5 in `docs/requirements.md`
>
> ## What changed
>
> - A signed-in customer requests a return of one whole line of a delivered order with `POST /returns`, JSON `{"orderLineId": 1}`. The answer is 201 with the request, saved as Requested.
> - A request is accepted from the delivery until midnight at the end of day 14, **store time** (Turkey, A-09): for a delivery on 1 March, until the end of 15 March. ORDER-03 saves the delivery time in UTC, so the days are counted in `Europe/Istanbul`; a test fails if they are counted in UTC.
> - One request per order line, whatever happened to it (A-02, A-12): a UNIQUE constraint on `return_request.order_line_id` (architecture note D5), and the repository turns a broken constraint into the same 409 as an earlier request.
> - The rule is one class, `ReturnEligibility`, which is decision table DT-1: R1 another customer's or a missing line (404, without saying which), R2 not delivered (409), R3 window ended (409, names the last day), R4/R5 earlier request (409). Nobody, customer or staff, can accept a request outside it: staff get 403 on `POST /returns`.
> - `GET /orders` gives each delivered order's `lastReturnDay` (SR-14), from the same rule.
> - Other answers, as in FS-1: 401 without signing in, 400 for a body that isn't the expected JSON, 405 for another method, 503 when the database can't be reached.
> - `V7__return_requests.sql` adds the `return_request` table.
>
> **Same case in every handler** (working agreement): `ReturnHandler` has its database-down test (503), like the other handlers.
>
> **For the reviewer:** `OrderHandler` now takes the last-return-day rule as a function (`ReturnEligibility::lastReturnDay`), so the order package doesn't depend on the return package and the rule stays in one place. Its constructor changed, and `App` and `OrderHandlerTest` pass the rule.
>
> **Not part of a TDD cycle:** `V7__return_requests.sql`, `JdbcReturnRepository` and the `/returns` wiring in `App` (70574c8). Like the other JDBC repositories, they have no unit test; database tests come with ORDER-02. Checked end to end with the built app and a temporary PostgreSQL 17: every answer above; an order delivered at 22:39 UTC on 28 December (29 December store time) has 12 January as its last return day; an order delivered 20 days earlier got 409 "The return window ended on 2026-12-23"; and 10 requests for the same line sent at once saved exactly one request, the other nine got 409.
>
> ## Acceptance criteria
>
> - [x] for an order delivered on 1 March, a request on 15 March (day 14) is accepted and saved as Requested: `ReturnWindowTest.requestAtTheEndOfDay14IsAccepted`
> - [x] day 14 ends at midnight store time (Turkey, UTC+3): a request at 23:59 on 15 March is accepted, one at 00:00 on 16 March is rejected: `ReturnWindowTest`, all three tests
> - [x] a request on 16 March (day 15) is rejected, and no return is created. No user, customer or staff, can accept it: `requestFromMidnightOfDay15IsRefused`; staff get 403 (`ReturnHandlerTest.onlyCustomersRequestReturns`), and there is no other way to create a request
> - [x] a request for an order that isn't delivered yet, or that belongs to another customer, is rejected: `ReturnEligibilityTest`, `ReturnHandlerTest.otherCustomersLineGets404`, `undeliveredOrderGets409`
> - [x] a request for an item whose earlier return was Restocked or Closed is rejected too (assumption A-12 for a return closed because the item never arrived): `OneRequestPerLineTest.earlierRequestInAnyStatusIsRefused`
> - [x] a second request for the same item is rejected while the first one is Requested or Approved: the same test, and `ReturnHandlerTest.secondRequestGets409`
> - [x] a request for an item whose earlier return was Rejected is rejected too (assumption A-02): the same test
> - [x] the API gives each delivered order's last return day (15 March for a delivery on 1 March): `OrderHandlerTest.deliveredOrderGivesItsLastReturnDay`
> - [x] the eligibility rules are kept in one place (decision table DT-1), and date tests use a controlled clock: `ReturnEligibility`; every return test uses `Clock.fixed`
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`: five cycles
>
> ## Tests
>
> - [x] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commits: `2d17cfe`, `c04e1da`, `8b75734`, `333feb6`, `450e2ee`)
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> New: `ReturnWindowTest` (3), `ReturnEligibilityTest` (4), `OneRequestPerLineTest` (6), `ReturnHandlerTest` (8), `OrderHandlerTest.deliveredOrderGivesItsLastReturnDay`, with `FakeReturnRepository`. 87 tests in total. No test was replaced; `OrderHandlerTest` only passes the new constructor argument.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating: README ("Request a return", `lastReturnDay`), architecture note v8 (RETURN-01's names, D3 and D5 in the code), `docs/requirements.md` (UR-5, SR-13, SR-14 Implemented, with their tests), `docs/tdd-log.md`, `docs/ci.md` (the five Red runs)
> - [x] AI output used in this PR has a row in `docs/ai-usage.md` (2026-12-29)
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**beytullaharslannn, 2026-12-29 01:57: approved**

> **Checked:** behaviour, requirements, tests and maintainability at 67d852c.
>
> - **Behaviour:** tried with the built app and a temporary PostgreSQL 17. `POST /returns` gave 201, 400, 401, 403, 404, 409 and 503 as FS-1 and the PR text say, and GET gave 405. A delivery at 00:30 store time 14 days ago was accepted; one at 23:59 the day before was refused with the right last day. Ten requests at once for one line saved exactly one.
> - **Requirements:** `ReturnEligibility` checks the rules in DT-1's order, and all 10 criteria on the card are covered.
> - **Tests:** all 87 pass. The five Red runs failed on the missing behaviour, and each Green run passed.
> - **Maintainability:** the window rule is in one class, and `GET /orders` uses the same rule for `lastReturnDay`.
>
> One note, no change needed here: `POST /returns/abc` is answered like `POST /returns`. Worth remembering when RETURN-03 to RETURN-05 add paths under `/returns/`.
>
> Approving.

## #58 RETURN-05 Return status lifecycle and tracking

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/58) · by beytullaharslannn · opened 2026-12-29 02:10 · merged 2026-12-29 02:41 by keremmozakca

> ## Card
>
> Closes #15 RETURN-05
>
> ### Requirement IDs
> - SR-17 (return status and history), SR-18 (what the customer sees on a return), UR-7, and NFR-4 for the new staff-only endpoint, in `docs/requirements.md`
>
> ## What changed
>
> - A return only moves along the state diagram: Requested → Approved or Rejected, Approved → Restocked or Closed. Any other step is refused and the status stays the same, also when two requests arrive at once.
> - Every change is saved with its time, the user who made it and, when there is one, the reason. The status and its history change in one transaction, so one is never saved without the other. The request itself is the first change.
> - `GET /returns`: a customer sees their own returns, each with its order and item, the status, the date of every change, the reason if it was rejected or closed, and what to do after approval. It doesn't say who decided.
> - `GET /returns/waiting`: staff see the returns waiting for a decision, oldest first. Customers get 403, anonymous users 401.
> - `V8__return_status_history.sql` adds the history table and gives requests saved before it their first change.
>
> **Not in this PR:** no endpoint makes a decision yet. RETURN-03 and RETURN-04 add them on top of `ReturnService.moveTo`, which already takes the reason. That a rejection needs a reason is RETURN-03's criterion.
>
> **Same case in every handler** (working agreement): `POST /returns/abc` was handled like `POST /returns` (my note on PR #57). Both return handlers now answer 404 for longer paths. `/orders/...` already does. `/health`, `/products` and `/sign-in` still accept longer paths; they aren't changed here.
>
> **Checked end to end** with the built app and a temporary PostgreSQL 17: both lists and their refusals, 503 when the database is down, a request saved before V8, and ten approvals of one return at once (one saved, nine refused). The decisions were made by calling `ReturnService` directly.
>
> ## Acceptance criteria
>
> - [x] only the transitions in the state diagram are allowed, any other change is rejected and the status stays the same: `ReturnStepsTest` (all 25 pairs of statuses)
> - [x] every status change is saved with the time and the user who made it: `ReturnHistoryTest`
> - [x] a customer sees their own returns only, with the order and item, the status with the date of every change, the rejection reason, what to do after approval and why it was closed: `ReturnListsTest`
> - [x] a customer doesn't see which member of staff decided: `ReturnListsTest.customerDoesNotSeeWhoDecided`
> - [x] only staff see the list of returns waiting for a decision: `ReturnListsTest.onlyStaffSeeTheWaitingList`, `staffSeeTheReturnsWaitingForADecision`
> - [x] the code and the state diagram agree, and a Red–Green–Refactor cycle is recorded: `ReturnStatus.previous()`, three cycles in `docs/tdd-log.md`
>
> ## Tests
>
> - [x] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commits: `44b0588`, `e55af90`, `82b8a9d`)
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> New: `ReturnStepsTest` (26), `ReturnHistoryTest` (6), `ReturnListsTest` (9). 128 tests in total.
> Changed in `ReturnHandlerTest`: `badRequestsAreRefused` uses DELETE for the 405, because `GET /returns` now has an answer; `databaseDownGets503` also asks for both lists.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating: README ("Follow a return"), requirement statuses, architecture note v9 (D11), `docs/tdd-log.md`, `docs/ci.md`
> - [x] AI output used in this PR has a row in `docs/ai-usage.md` (2026-12-29)
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**keremmozakca, 2026-12-29 02:40: approved**

> **Checked:** behaviour, requirements, tests and maintainability at 708cfb7.
>
> - **Behaviour:** I ran the built app on a temporary PostgreSQL 17. First I placed and delivered three orders with `main`'s app and requested one return. Then I started this branch on the same database. V8 gave that request its first change, by the customer, at its request time.
>   - `GET /returns` showed each customer only their own returns, with the order, item, status and the date of every change. An approved return had `nextStep`, a rejected one its reason and a closed one "Never received". No list said who decided.
>   - `GET /returns/waiting` listed the waiting returns oldest first, and was empty once all three were decided.
>   - Refusals: 401 without a token, 403 for staff on `/returns` and for a customer on `/returns/waiting`, 404 for `POST /returns/abc` and `/returns/waiting/abc`, 405 for DELETE and for POST on the waiting list, and 503 from both lists after I stopped the database.
>   - Through `ReturnService.moveTo`: ten approvals of one return sent at once moved it once and refused nine. Approved → Rejected was refused, and an unknown return got `ReturnNotFoundException`. Every change in the history has its time, the staff member and the reason.
> - **Requirements:** SR-17, SR-18 and UR-7 match the code, and the steps in `ReturnStatus.previous()` are the arrows of the state diagram. I checked the six ticks on the card and in the PR against the tests named next to them, and each holds.
> - **Tests:** all 128 pass. The three Red runs failed on their assertions (26, 5 and 10 failures, no errors) and each Green run passed, as `docs/tdd-log.md` says. The two changes to `ReturnHandlerTest` are listed in the PR, and the 405 is still tested.
> - **Maintainability:** the steps are in one place, and the status and its history are saved in one transaction (D11). I compared every changed file with `main`, and the only `main` lines replaced are the ones this card changes on purpose.
>
> Three notes, none blocking:
>
> 1. The PR is still a draft. It needs **Ready for review** before it can be merged. It also has no label; the card has `returns`.
> 2. `/health`, `/products` and `/sign-in` still answer longer paths, as the PR says. Could you add a row to `docs/defect-log.md`, or a card, so it isn't lost before the release? The release rule asks for open defects to be fixed or written down as known limitations.
> 3. For RETURN-03: `moveTo` takes a reason on any step, and the customer's list shows the last change's reason. If an approval were saved with a reason, the customer would see it as the reason. RETURN-03 could allow a reason only for Rejected and Closed.
>
> Approving.

## #59 ORDER-02 Two customers order the last item at the same time

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/59) · by keremmozakca · opened 2026-12-29 02:19 · merged 2026-12-29 03:25 by beytullaharslannn

> ## Card
>
> Closes #9 ORDER-02
>
> ### Requirement IDs
> - SR-8 (two orders at once), NFR-3 (no oversell under concurrent orders), UR-2 in `docs/requirements.md`
>
> ## What changed
>
> - CI's **Build and test** job has its own PostgreSQL 17 database. It starts empty in every run and is thrown away after it, and the tests bring it to the app's schema with Flyway. Without a test database (a plain `mvn verify` on your own computer) the integration tests are skipped. In CI a missing database fails the run, so a green run always means they ran (`docs/ci.md`, "Test database").
> - `LastUnitTest`: two customers order the last unit at the same time, 100 times in one test run, against that database. Each time exactly one order is placed, the other customer gets not enough stock, and the stock ends at 0. CI: 100 of 100 runs passed (NFR-3).
> - The `Jdbc*` classes are counted in coverage again (`pom.xml`). Counting them took line coverage from 98.8 % to 72.7 %, below our 80 % target. So each repository now has an integration test class: `JdbcProductRepositoryTest`, `JdbcUserRepositoryTest`, `JdbcOrderRepositoryTest` and `JdbcReturnRepositoryTest`. Coverage is now 96.6 % (735 of 761 lines) in CI.
>
> **How the Red was made (team decision, 2026-12-29):** the rule this card tests (architecture note D1, `... WHERE id = ? AND available_stock >= ?`) was already written in ORDER-01, so the test passed at once. To show that it catches an oversell, the Red commit removed that condition and the Green commit put it back unchanged. After the Green commit, `src/main` is the same as on `main`. Gökhan Koray noticed that the table's `CHECK (available_stock >= 0)` still stops the stock at 0, so the test also requires the insufficient-stock answer. In the Red run all 100 runs failed on that: the second customer got a database error instead.
>
> **Not TDD:** the four `Jdbc*Test` classes test behaviour that was already there (CATALOG-01, USER-01, ORDER-01, ORDER-03, RETURN-01, RETURN-05). Their unit tests use fakes; these check the SQL, the constraints and the transactions on a real database. Their evidence is the CI run, not a Red–Green cycle (team decision, 2026-12-29).
>
> **Same case in every handler** (working agreement): no handler changed. Each repository's test checks that an unreachable database gives `IllegalStateException`, which the handlers answer with 503.
>
> ## Acceptance criteria
>
> - [x] when two customers order the last unit at the same time, exactly one order is created, the other customer gets an insufficient-stock error, and the stock ends at zero: `LastUnitTest.twoOrdersForTheLastUnit`
> - [x] this is checked by an automated integration test against the real database, which CI runs with its own database: the `postgres:17` service in `ci.yml`, `TestDatabase`, `TestDatabaseTest`
> - [x] the test runs the two concurrent orders 100 times in one test run, with 0 failures (NFR-3): `@RepeatedTest(100)`, [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52414323385): 100 of 100 passed
> - [x] the failing test is recorded before the fix, as a Red–Green–Refactor cycle in `docs/tdd-log.md`: Red 771d107 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52411750405), 100 failures, 0 errors), Green ad47790 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52412203632)), no Refactor needed
> - [x] the Jdbc* classes are no longer excluded from coverage in `pom.xml`, and `docs/ci.md` says so: `pom.xml`, the coverage summary in `ci.yml`, `docs/ci.md` "Coverage"
>
> ## Tests
>
> - [x] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commit: `771d107`)
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> New: `LastUnitTest` (100 runs), `TestDatabaseTest` (1), `JdbcReturnRepositoryTest` (8), `JdbcOrderRepositoryTest` (4), `JdbcUserRepositoryTest` (2), `JdbcProductRepositoryTest` (2), with the helper `TestDatabase`. 245 tests in total. No test was changed or replaced.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating: `docs/ci.md` (test database, coverage, the Red run), README (running the integration tests), `docs/requirements.md` (UR-2, SR-8, NFR-3 Implemented), architecture note v10 (D1 and the CHECK as a second guard), `docs/risks.md` (R-03 mitigated, likelihood low), `docs/scenarios.md` v3 (SC-1), `docs/scope.md` (the CI database exists), `docs/tdd-log.md`
> - [x] AI output used in this PR has a row in `docs/ai-usage.md` (2026-12-29)
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**beytullaharslannn, 2026-12-29 03:24: approved**

> **Checked:** behaviour, requirements, tests and maintainability at 6e7cd40.
>
> - **Behaviour:** `src/main` is the same as on `main`. All 245 tests also pass on my computer against an empty PostgreSQL 17. `LastUnitTest` passed 100 of 100, and its 100 products ended with a total stock of 0.
> - **Requirements:** the 5 criteria on the card hold, and SR-8, NFR-3 and UR-2 match the tests.
> - **Tests:** the Red run (771d107) failed 100 of 100 on the assertion: the second customer got the CHECK constraint error instead of not enough stock. The Green commit puts the condition back unchanged, and its run passed. The four `Jdbc*Test` classes check the SQL, the UNIQUE constraint and the rollbacks, and the PR says they aren't TDD.
> - **Maintainability:** without a database the integration tests are skipped, and with `TEST_DB_REQUIRED=true` a missing one fails the run; I tried both. Coverage is 96.6 % (735 of 761 lines), the same as in CI, and `Jdbc*` is no longer excluded.
> - **R-03 (my risk):** I agree with likelihood low and keeping it open. The check on `LastUnitTest` on `main` is the right one.
>
> One note, no change needed here: the README shows the test database command only for macOS and Linux. A PowerShell version would help, like in the other sections.
>
> Approving.

## #60 INVENTORY-01 Staff updates product stock

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/60) · by GKB-Ninja · opened 2026-12-29 02:32 · merged 2026-12-29 13:54 by beytullaharslannn

> ## Card
>
> Closes #7 INVENTORY-01
>
> ### Requirement IDs
> - UR-3, SR-9 (staff change stock by an amount), SR-10 (safe at the same time as orders) and NFR-4 (staff-only answers) in `docs/requirements.md`
>
> ## What changed
>
> - Staff add the goods that arrived with `POST /stock/<id>/add`, or subtract what was sold at the counter with `POST /stock/<id>/subtract`. The body is `{"amount": 10}`. The answer is 200 with the new stock, and `/products` shows it at once.
> - An amount that isn't a whole number of 1 or more gets 400, an unknown product 404, and a subtraction that would take the stock below 0 gets 409. Customers get 403 and anonymous users 401. The stock stays the same in all these cases.
> - The change is one conditional UPDATE (architecture note D1), so an order placed at the same moment still counts.
>
> **New in SR-9:** an addition that would take the stock above 2,147,483,647, the largest number the stock column holds, gets 400. SR-9 didn't say what happens then (team proposal, see my comment on #7).
>
> **Not TDD:**
> - The database step (8a83116) saves the changes in PostgreSQL and serves `/stock` in the app.
> - `StockChangeDatabaseTest` (0ebdeb6) checks the UPDATE against CI's database, also while customers order the same product. The behaviour was already there, so its evidence is the [CI run](https://github.com/GKB-Ninja/TechOne/actions/runs/52417901452), not a Red–Green cycle.
> - `OrderStepHandlerTest.onlyStaffRecordADelivery` (ba37a8a) is the 401 and 403 test for `/orders/<id>/deliver` from the review of PR #56 (NFR-4).
>
> **Same case in every handler** (working agreement): no existing handler changed. `StockHandler` answers 503 when the database is down, like the others.
>
> **Known limits:** sending a request twice changes the stock twice, and the app doesn't save who changed the stock. No requirement asks for either.
>
> ## Acceptance criteria
>
> - [x] staff can add a whole number of units of 1 or more to a product's stock, or subtract one, and the catalogue shows the new stock at once: `StockHandlerTest.staffAddStock`, `staffSubtractStock`, `StockChangeDatabaseTest.changesAreSaved`
> - [x] an amount of 0, a negative amount, a fraction or an unknown product is rejected, and no stock changes: `StockHandlerTest.invalidAmountGets400`, `unknownProductGets404`, `InventoryServiceTest.amount0IsRejected`, `negativeAmountIsRejected`, `unknownProductIsRejected`
> - [x] a subtraction that would take the stock below 0 is rejected, and the stock stays the same (with stock 3, subtracting 3 leaves 0 and subtracting 4 is rejected): `StockHandlerTest.subtractingBelow0Gets409`, `InventoryServiceTest.subtractingMoreThanTheStockIsRejected`, `subtractingTheWholeStockLeaves0`
> - [x] the change is one conditional UPDATE, so an order placed at the same moment is never overwritten (architecture note D1): `JdbcProductRepository`, `StockChangeDatabaseTest.onlyOneGetsTheLastUnit` (100 runs), `noChangeIsLost` (25 runs)
> - [x] customers and anonymous users can't change stock (`StaffOnly`: 403 and 401): `StockHandlerTest.onlyStaffChangeStock`
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`: three cycles, Red 736c4ce, 95a24b1 and 4bb1ef9
>
> ## Tests
>
> - [x] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commits: `736c4ce`, `95a24b1`, `4bb1ef9`)
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> New: `InventoryServiceTest` (8), `StockHandlerTest` (9), `StockChangeDatabaseTest` (129 with its repeated runs) and `OrderStepHandlerTest.onlyStaffRecordADelivery`, with the helper `FakeProductRepository`. 392 tests in total, line coverage 96.9 % (815 of 841 lines) in CI. No test was replaced. In `StaffOnlyTest` only an outdated comment changed.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating: README (changing stock), `docs/requirements.md` (UR-3, SR-9 and SR-10 Implemented, SR-9's new case, NFR-4's tests), architecture note v11 (D1, D7, names), `docs/ci.md` (the three Red runs), `docs/risks.md` (R-05), `docs/tdd-log.md`
> - [x] AI output used in this PR has a row in `docs/ai-usage.md` (2026-12-29)
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**beytullaharslannn, 2026-12-29 13:54: approved**

> **Checked:** behaviour, requirements, tests and maintainability at 74b1a27.
>
> - **Behaviour:** I ran the app on an empty PostgreSQL 17. Adding and subtracting show in `/products` at once. 0, -1, 1.5, text, an empty body and an addition that is too large get 400, one more than the stock gets 409, and an unknown product 404. A customer gets 403, an anonymous user 401. The stock stayed the same after all of them. 40 additions of 1, sent 20 at a time, added exactly 40.
> - **Requirements:** the 6 criteria on the card hold. SR-9's new case (too large to store gets 400) is in `requirements.md` and in a comment on #7.
> - **Tests:** all 392 tests also pass on my computer with a real database. The three Red runs (736c4ce, 95a24b1, 4bb1ef9) failed on the missing behaviour, as the TDD log says. `StockChangeDatabaseTest` covers a counter sale and an order for the last unit at once.
> - **Maintainability:** one conditional UPDATE as in D1, and `/stock/` is its own address, so `StaffOnly` wraps everything under it. The 401 and 403 tests for `/orders/<id>/deliver` from PR #56 are here too.
>
> Approving.

## #61 RETURN-03: Only staff can approve or reject returns

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/61) · by beytullaharslannn · opened 2026-12-29 12:54 · merged 2026-12-29 15:03 by GKB-Ninja

> ## Card
>
> Closes #13 RETURN-03
>
> ### Requirement IDs
> - SR-15 (staff decide), UR-6 and NFR-4 (staff-only answers) in `docs/requirements.md`
>
> ## What changed
>
> - Staff approve a Requested return with `POST /returns/<id>/approve`, or reject it with `POST /returns/<id>/reject` and the body `{"reason": "..."}`. The answer is 200 with the new status, and the customer sees the reason in `GET /returns`.
> - A rejection without a reason gets 400, an unknown return 404, and a return that is not Requested 409. Customers get 403 and anonymous users 401. Nothing changes in any of these cases.
> - Only Rejected and Closed can have a reason (review of PR #58).
> - A-13 is answered: staff reject only when the customer says the request was a mistake. It is in `docs/client-log.md`, and as staff rule BR-3 in `docs/requirements.md`.
> - D-09 (longer paths, review of PR #58) and D-10 (`GET /sign-in`, review of PR #46) are in `docs/defect-log.md`. Both are minor and not fixed yet.
>
> **Same case in every handler** (working agreement): `StaffOnly` now wraps everything under `/returns/`, so an unknown address there gets 401 or 403 before 404, as under `/orders/`.
>
> ## Acceptance criteria
>
> - [x] staff can approve a Requested return: `ReturnDecisionHandlerTest.staffApprove`
> - [x] staff can reject a Requested return with a reason, and the customer can see the reason. A rejection without a reason is refused: `customerSeesTheReason`, `rejectionWithoutAReasonGets400`
> - [x] customers and anonymous users can't approve or reject a return (403 and 401): `onlyStaffDecide`
> - [x] deciding a return that is not Requested is rejected, and nothing changes: `decidedReturnGets409`, `ReturnDecisionTest.onlyRequestedCanBeApproved`, `onlyRequestedCanBeRejected`
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`: two cycles, Red fc02ed4 and 1a979a0
>
> ## Tests
>
> - [x] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commits: `fc02ed4`, `1a979a0`)
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> New: `ReturnDecisionTest` (16) and `ReturnDecisionHandlerTest` (14, with `unknownAddressIsStaffOnly` added after the review). Changed: `ReturnListsTest.otherPathsAndMethodsAreRefused` uses `/returnsabc` instead of `/returns/abc`, because everything under `/returns/` is now staff-only. 422 tests in total. Also checked with the built app and PostgreSQL 17: of 20 decisions on one return sent at once, one got 200 and 19 got 409.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating: README, `docs/requirements.md`, `docs/client-log.md`, architecture note v12 (D11), `docs/ci.md`, `docs/defect-log.md`, `docs/tdd-log.md` , and `docs/client.md`, `docs/proposal.md` and `docs/scope.md` (who played the client)
> - [x] AI output used in this PR has a row in `docs/ai-usage.md` (2026-12-29)

**GKB-Ninja, 2026-12-29 14:18: asked for changes**

> **Checked:** behaviour, requirements, tests and maintainability at 2bbedff.
>
> - **Behaviour:** checked with the built app on a temporary PostgreSQL 17. Staff approve and reject, and the customer sees the reason. Customers get 403, anonymous users 401, a rejection without a reason 400, an unknown return 404 and a decided return 409, and nothing changes. Of 20 decisions sent at once, one got 200 and 19 got 409, on each of 6 returns.
> - **Requirements:** the code matches SR-15, and the five ticks on the card hold. I played the owner, and the quote in `docs/client-log.md` ("Question during RETURN-03") is what I wrote. BR-3 and A-13 match it.
> - **Tests:** all 421 pass, in CI and locally. Both Red runs failed on their assertions (16 and 13 failures, no errors) and both Green runs passed.
> - **Maintainability:** the handler has the same shape as `OrderStepHandler`, and both decisions go through `moveTo`.
>
> The code is good. Please fix these before the merge:
>
> 1. `ReturnListsTest.otherPathsAndMethodsAreRefused` expects 404 for a customer's `POST /returns/abc`, but the app now answers 403, because `StaffOnly` wraps `/returns/`. The test's server doesn't have that address. Could you use `/returnsabc` there, add the 401 and 403 for `/returns/abc` to `ReturnDecisionHandlerTest`, and list the changed test in the PR? The Javadoc of `ReturnHandler` also still says 404 for another path under `/returns`.
> 2. The AI usage row no longer says what the AI was used for (assignment section 14). The version in f95378c was fine.
> 3. `docs/client.md`, `docs/proposal.md` and `docs/scope.md` list who played the client. The question during RETURN-03 is missing there.
>
> Not blocking: the decisions at once are only checked by hand. An automated database test for this would help in RETURN-04, where a return may add stock only once.

**beytullaharslannn, 2026-12-29 14:59: commented**

> Thanks, all three are fixed in the latest commit:
>
> 1. `ReturnListsTest.otherPathsAndMethodsAreRefused` now uses `/returnsabc`. The new `ReturnDecisionHandlerTest.unknownAddressIsStaffOnly` checks `/returns/abc`: customer 403, anonymous 401, staff 404. The changed test is listed in the PR, and the Javadoc of `ReturnHandler` is corrected.
> 2. The AI usage row says again what the AI was used for.
> 3. `docs/client.md`, `docs/proposal.md` and `docs/scope.md` now name the question during RETURN-03. I also added it to the introduction of `docs/requirements.md`.
>
> The automated database test for decisions sent at once fits RETURN-04, as you suggest.

**GKB-Ninja, 2026-12-29 15:03: approved**

> **Checked:** the changes since my review (a9736c6): behaviour, requirements, tests and maintainability.
>
> - **Tests:** `ReturnListsTest` now uses `/returnsabc`, and `unknownAddressIsStaffOnly` checks `/returns/abc`: customer 403, anonymous 401, staff 404. All 422 tests pass, in CI and locally with PostgreSQL 17.
> - **Behaviour:** the only change in the app's code is the Javadoc of `ReturnHandler`, so my check of the running app at 2bbedff still holds.
> - **Requirements and docs:** the AI usage row says again what the AI was used for, and the documents name who played the client in the question during RETURN-03. The five ticks on the card hold.
>
> Not blocking: the headers of `docs/client.md`, `docs/proposal.md` and `docs/scope.md` still say version 3, 6 and 9, but their change histories now end at 4, 7 and 10. This can go into the next PR that touches them.
>
> Approving.

## #62 REQUIREMENTS-04 SRS, independent review and change log

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/62) · by keremmozakca · opened 2026-12-29 15:16 · merged 2026-12-29 17:07 by GKB-Ninja

> ## Card
>
> Refs #34 REQUIREMENTS-04
>
> This PR doesn't close the card: its third criterion, the baseline tag, can only be set on `main` after the merge. The card is closed by hand once the tag is there (working agreement, Definition of Done).
>
> ### Requirement IDs
> - All of them: the SRS gets the Chapter 4 structure, and the diagrams name the requirement IDs. No requirement's rule changes, so each is still version 1. The wording changes after the review (`docs/srs-review.md`): UR-1 says "out of stock", the user requirements list all the system requirements that refine them, SR-11, SR-12, SR-17 and SR-18 name their errors, BR-1 and K-6 are corrected, and BR-4 and CR-18 to CR-20 (deferred) are new.
>
> ## What changed
>
> - **`docs/requirements.md` is now `docs/srs.md`.** The move is its own commit (0d29c4a, `git mv` only), so Git keeps the file's history; the new sections and the links come in later commits.
> - **The SRS follows Chapter 4** (assignment section 4): introduction, scope, stakeholders, glossary, user and system requirements, interfaces, models, non-functional requirements, assumptions and change history. Where another document already holds the text, the SRS gives a short summary and links it: scope and interfaces `scope.md`, stakeholders `client.md`, assumptions `client-log.md`, models the architecture note. The glossary is the only new text. The introduction has a table of where each Chapter 4 part is.
> - **The diagrams name requirement IDs instead of card IDs.** The use cases have their UR and SR IDs, and every diagram's title names the requirements it relates to. Gökhan's notes on #34 are fixed: the request-return sequence diagram now follows the code and DT-1 (the earlier request is checked last, the answers are 404 or 409 as in FS-1, not 422, and `ReturnRepository` reads the line), `Product` has no `description`, and the overview no longer calls built classes "planned". The PNG files are exported again from `DESIGN-01-diagrams.drawio`. Architecture note v13.
> - **`docs/traceability.md`**: each UR, SR, NFR, OR, form, decision table and staff rule with its card, its tests and its status.
> - **`docs/change-log.md`**, with the columns the card asks for. It has no rows yet: changes start after the baseline. The first planned change is RETURN-06.
> - **Independent review:** Gökhan reviewed the SRS in role as the owner, as the proposal plans (comment on this PR). His issues, his answers and our decisions are recorded in `docs/srs-review.md`, with the fixes from his two reviews of this PR. Three views he wants later are deferred (CR-18 to CR-20, `scope.md` and `proposal.md`).
> - Links to the old name are updated in six documents and in `ReturnEligibility.java`; the 2026-12-27 row of `docs/ai-usage.md` keeps the old name, because it records that day. The version headers of `client.md`, `proposal.md` and `scope.md` match their change histories again (note on PR #61).
>
> **Same case in every handler** (working agreement): no handler changed; the only code change is a Javadoc link in `ReturnEligibility`.
>
> ## Acceptance criteria
>
> - [x] `docs/srs.md` follows the Chapter 4 structure: introduction, scope, stakeholders, glossary, user and system requirements, interfaces, models, non-functional requirements, assumptions and change history. The diagrams name the requirement IDs they relate to, replacing the card IDs used in DESIGN-01: `docs/srs.md`, the six diagrams, architecture note "Diagrams and requirements"
> - [x] an independent reviewer (the instructor, another team or a role-player) checks it for validity, consistency, completeness, realism, verifiability, comprehensibility and traceability, and the issues and decisions are recorded: Gökhan in role, `docs/srs-review.md`
> - [x] the reviewed version is tagged as the requirements baseline: `requirements-baseline-1`, on `main` after the merge
> - [x] `docs/change-log.md` is started, with columns for request ID, requester, reason, affected requirements, impact, decision and status
> - [x] `docs/traceability.md` links each requirement to its card and its tests
>
> ## Tests
>
> - [ ] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commit: `SHA`): not a Feature card
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> No test is new or changed. All tests pass in CI.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating: the SRS, traceability, change log, the review record `srs-review.md`, architecture note, README document list, `client.md`, `proposal.md`, `scope.md`, `client-log.md`, `scenarios.md`, `tdd-log.md`
> - [x] AI output used in this PR has a row in `docs/ai-usage.md` (2026-12-29)
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**keremmozakca, 2026-12-29 15:30: commented**

> @GKB-Ninja, please review the SRS for REQUIREMENTS-04 **in role, as the store owner (the client role-player)**. This is the independent review planned in the proposal ("the client role-player reviews the SRS in role"). The file is `docs/srs.md` in this PR.
>
> The assignment (section 3) asks that the review checks seven criteria and that **the issues found and the decisions are recorded**: a report saying that all requirements are complete is not enough. Please write everything you find in one review comment on this PR. We will record your issues and our decisions in `docs/srs-review.md`.
>
> **When:** if possible by noon on 30 December. The delivery is on 1 January, and the fixes, the merge and the baseline tag come after your review.
>
> ---
>
> **Requirements review, in role as the store owner (REQUIREMENTS-04)**
>
> Please read `docs/srs.md` as the owner of the store and check it against what the store needs. For each criterion, write what you found: a problem, a question or "no issue".
>
> | # | Criterion | What to check |
> |---|---|---|
> | 1 | Validity | Does each requirement say what the store really needs? Is anything there that the owner never asked for? |
> | 2 | Consistency | Do any two requirements, rules or assumptions contradict each other? |
> | 3 | Completeness | Is a rule or case missing (for example a return, stock or order situation)? |
> | 4 | Realism | Can each requirement be built and checked with this team, this stack and the time left? |
> | 5 | Verifiability | Could you tell, by a test or a check, whether each requirement is met? Which ones are vague? |
> | 6 | Comprehensibility | Would a member of staff or a customer understand each user requirement? Is any term unclear (see the glossary)? |
> | 7 | Traceability | Can each requirement be followed to its source (`docs/client-log.md`) and to its card and tests (`docs/traceability.md`)? |
>
> For each issue, please give:
>
> | # | Requirement(s) | Criterion | Issue | What you want, as the owner |
> |---|---|---|---|---|
>
> **Questions for you as the owner.** These are the decisions the SRS rests on. Please answer each one: yes, or what you want instead. A "no" is a review issue.
>
> | # | Question | In the SRS |
> |---|---|---|
> | Q1 | An order delivered on 1 March at 22:30 store time can be returned until the end of 15 March; a request at 00:00 on 16 March is refused. Is that your rule? | SR-13, glossary "Return window", A-01, A-09 |
> | Q2 | Each order line can have only one return request, ever: after a rejection, or after a return closed as never received, the customer can't ask again for that item. Do you still want that? | SR-13, DT-1 (R4, R5), A-02, A-12 |
> | Q3 | A return covers a whole order line: a customer who bought 2 mice returns both or none. Is that acceptable in this version? | glossary "Order line", A-05 |
> | Q4 | The customer doesn't see which member of staff decided; the system saves it "for the owner" (SR-17). But in this version no screen or request shows it to you: it is only in the database. Is that enough, or do you need to see it? | SR-17, SR-18 |
> | Q5 | In this version there are no browser pages (UR-8), a refused order names only the first short product (CR-12, SR-7), and NFR-2 can't be measured without the staff pages. Do you accept the SRS with these deferred? | UR-8, SR-7, NFR-2, Deferred features in `scope.md` |
> | Q6 | BR-1 to BR-3 are rules for your staff that the system doesn't check, for example waiting 14 days before closing a return as never received. Is it acceptable that only staff apply them? | Rules for staff that the system doesn't enforce |
> | Q7 | The busiest-day check (NFR-1: 20 customers at once, 95% of answers within 2 seconds) runs on a shared CI machine, not on a real store server, so it shows the order of magnitude, not a promise. Is that acceptable as the check? | NFR-1 |
>
> At the end, please say whether the SRS can become the baseline once the issues you marked as needed are fixed.

**GKB-Ninja, 2026-12-29 16:02: commented**

> **Requirements review, in role as the store owner (REQUIREMENTS-04)**, `docs/srs.md` at fdeb3d1
>
> | # | Criterion | Result |
> |---|---|---|
> | 1 | Validity | The rules are the ones I gave. Issue 3 is something I asked for and can't see yet. |
> | 2 | Consistency | Issues 2 and 5 |
> | 3 | Completeness | Issues 1, 2 and 4 |
> | 4 | Realism | No issue: the pages, and the check that needs them, are marked Deferred. |
> | 5 | Verifiability | Issue 6 |
> | 6 | Comprehensibility | Issue 5 |
> | 7 | Traceability | Issue 7. Each requirement names its source. |
>
> | # | Requirement(s) | Criterion | Issue | What I want, as the owner |
> |---|---|---|---|---|
> | 1 | SR-11, SR-12 | Completeness | Staff mark orders Shipped, but nothing lets them see which orders are waiting. Only customers have an order list. | Staff can see the orders to ship. It can wait, but list it as deferred. |
> | 2 | SR-16, SR-17, BR-1, K-6 | Consistency, completeness | K-6 says "The API gives the approval date (SR-17), so staff can apply it". Only the customer's list gives it. Staff see only Requested returns, so an approved one disappears from their list: they can't look it up when the parcel arrives, or count the 14 days. | Staff can see approved returns with the approval date. It can wait, but correct BR-1 and K-6 now and list it as deferred. |
> | 3 | SR-17, SR-18 | Validity | I wanted a name and a time next to every decision (S1-9). They are saved, but nobody can see who decided without opening the database. | Fine for this version, but list it as deferred. |
> | 4 | Rules for staff | Completeness | I said refunds are done by hand for now (S2-5). The SRS never mentions refunds. | Add it as a rule for staff. |
> | 5 | SR-1, glossary | Consistency, comprehensibility | SR-1 says "out of stock", the glossary says "Sold out". "Available stock" leaves out the changes staff make (SR-9). | One term, and a complete definition. |
> | 6 | SR-11, SR-12, SR-17, SR-18 | Verifiability | "Interfaces" says the error codes of each request are in the requirements, but these four have none. | Say what the user gets when a step or a list is refused. |
> | 7 | UR-1, UR-2, UR-3, UR-5, UR-6, UR-8 | Traceability | The UR tables (SRS and matrix) don't match the "Refines" lines. Missing: NFR-1 (UR-1, UR-2), SR-10 (UR-2), SR-2 (UR-3, UR-6), SR-17, NFR-2 and NFR-4 (UR-6), SR-7 (UR-8). UR-5 lists SR-14, but SR-14 only refines UR-7. | Both directions agree. |
>
> | # | Answer |
> |---|---|
> | Q1 | Yes, that is my rule (S1-6). |
> | Q2 | Yes, one request per item, whatever its result (S1-7, S2-9). |
> | Q3 | Yes, for this version. I'd still like to take back single units later (S1-8). |
> | Q4 | Enough for this version, if it is listed as deferred (issue 3). |
> | Q5 | Yes to all three. The rules come before the pages (S1-12), and CR-12 can wait (R2-3). The five-minute goal in NFR-2 stays, and is checked once the staff pages exist. |
> | Q6 | Yes. I don't want the system to close returns by itself (S2-9), and it can't know about a counter sale or a customer's mistake. For BR-1, staff also need issue 2. |
> | Q7 | Yes, if the result says it was measured on a shared CI machine. |
>
> **Baseline:** yes, once issues 2 and 4 to 7 are fixed in the text, and the missing views in issues 1 to 3 are listed as deferred.

**GKB-Ninja, 2026-12-29 16:02: asked for changes**

> **Checked:** requirements and maintainability at fdeb3d1, against assignment sections 3 and 4, the client log and the code. The move is a pure rename, no requirement's wording changed, all named tests exist and all relative links work. The ticked criteria for the SRS structure and the change log are true; for traceability, see point 9. My review in role is in a separate comment.
>
> Please fix before merging:
>
> 1. **Review record:** now that my review in role is posted, please add `docs/srs-review.md` to this PR and link it from the SRS and the README. Before the tag, the SRS status ("draft of the first baseline") has to change, and the "Baseline" paragraph should say that the tag is on the reviewed version with its fixes.
> 2. **Class diagram:** `ReturnRequest` still has `reason`, `decidedAt`, `decisionNote` and "decided by", and `Order` has `placedAt`. The architecture note says the code has none of them, and the owner dropped the reason field (S2-10, K-1). In the code, `ReturnStatusChange` holds the reason, but the diagram doesn't show it there. Please correct the diagram, as you did for `Product.description`.
> 3. **Sequence diagram 1** commits before `charge` and `markPaid`. The note admits this too, but the code and D10 do all of it in one transaction, and assignment section 4 asks for diagrams and rules that agree.
> 4. **Use case diagram:** staff have no "Mark order shipped", and "Deliver order" isn't linked to staff, who send that message (SR-11).
> 5. **Architecture note, "Responsibilities":** "The overview diagram still shows one, until its next update" is old text. v13 is that update, and it marks the gateway as not built.
> 6. **Impact of RETURN-06** (change log and SRS "Dependencies"): only SR-13 and DT-1 are named. It also affects UR-5 ("within 14 days, with the same rule for everyone") and SR-14: one last return day per order doesn't work when an order has products from two categories.
> 7. **Introduction:** say openly that I'm a team member, as your comment on #34 says the SRS does, and link the instructor's decision of 2026-12-09.
> 8. **"Cards updated by this baseline"** says the cards are edited "before merging". That was done on 2026-12-28.
> 9. **Traceability matrix:** OR-1 to OR-6 have no card or status. The criterion asks for each requirement's card, and the PR description says they are there.

**keremmozakca, 2026-12-29 16:29: commented**

> Thanks, all points are fixed in the latest commit. Your issues, answers and our decisions are recorded in [`docs/srs-review.md`](https://github.com/GKB-Ninja/TechOne/blob/REQUIREMENTS-04-srs/docs/srs-review.md), which the SRS and the README now link.
>
> **Your review in role (O1 to O7):**
> - O1 to O3: deferred as CR-18 (staff list of orders to ship), CR-19 (staff list of approved returns with the approval date) and CR-20 (who decided, for the owner): SRS candidates and `scope.md` deferred features (version 12). BR-1 and K-6 no longer say staff can see the approval date: they keep track outside TechOne until CR-19.
> - O4: BR-4, refunds are made by hand outside TechOne.
> - O5: one term, "out of stock", as in SR-1 and the code (`outOfStock`); "available stock" names SR-9.
> - O6: Errors lines for SR-11, SR-12, SR-17 and SR-18, as the code and the README answer.
> - O7: the user requirements' lists agree with the Refines lines in both directions, in the SRS and the traceability matrix; SR-14 is only under UR-7.
> - Q1 to Q7 are recorded with what follows from each.
>
> **Your review of the PR (R1 to R9):**
> 1. `docs/srs-review.md` added and linked; the SRS status is now "baseline 1, reviewed in role ... with the review's fixes", and the Baseline paragraph says the tag is on the reviewed version with its fixes.
> 2. Class diagram: `ReturnRequest` has only `id`, `status` and `requestedAt`, the "decided by" association is gone, `ReturnStatusChange` has `reason [0..1]`, and `Order` has no `placedAt`.
> 3. Sequence diagram 1: `save`, `markPaid` and `charge`, then `commit`, all in one transaction (D10).
> 4. Use case diagram: "Mark order shipped" for staff, and staff linked to "Deliver order" (SR-11).
> 5. Architecture note "Responsibilities" updated.
> 6. RETURN-06's impact names UR-5, SR-13, SR-14 and DT-1, in the SRS "Dependencies" and the change log.
> 7. The introduction says you are a team member and links the instructor's decision of 2026-12-09.
> 8. "Cards updated by this baseline" says the cards were edited on 2026-12-28, before PR #56 was merged.
> 9. The traceability matrix gives OR-1 to OR-6 their card and status.
>
> No requirement's rule changed, so each is still version 1 at the baseline.

**GKB-Ninja, 2026-12-29 16:41: asked for changes**

> **Re-checked** requirements and maintainability at 2a8b54e: O1 to O7 and R1 to R9 are all fixed. The user requirements' lists match the "Refines" lines in both directions, the new error lines match the code, all relative links and named tests exist, and the three diagrams agree with SR-11, D10 and D11. The review record matches what I wrote.
>
> Four small things before I approve, so they don't end up in the baseline:
>
> 1. **OR-5's status:** the SRS says "Agreed (REQUIREMENTS-04)", the traceability matrix says "Implemented with this file".
> 2. **Cards of OR-1 and OR-3** in the matrix: recording the TDD cycle and keeping the Red commit (OR-3) came with KANBAN-03 (#30), not KANBAN-01. The review comment in OR-1 came with KANBAN-03 too, so please add it next to SETUP-01.
> 3. **`proposal.md`, "Deferred":** CR-18 to CR-20 are missing. Version 6 says this list matches `scope.md`.
> 4. **SRS version history, row 2:** a full stop is missing in "not from outside the team After the client role-player's review".
>
> The PR description also still says that no requirement's wording changes, but UR-1 now says "out of stock".

**keremmozakca, 2026-12-29 16:57: commented**

> Thanks, all four are fixed in the latest commit:
>
> 1. OR-5 is "Implemented (REQUIREMENTS-04)" in both the SRS and the traceability matrix.
> 2. OR-1 is SETUP-01 (#1) and KANBAN-03 (#30); OR-3 is KANBAN-03 (#30) and the working agreement.
> 3. `proposal.md`'s deferred list has CR-18 to CR-20 and matches `scope.md` again (version 9).
> 4. The full stop in the SRS version history is there, and the row now says that no requirement's rule changed.
>
> The PR description now says what wording changed (UR-1 "out of stock", the user requirements' lists, the error lines, BR-1, K-6, BR-4, CR-18 to CR-20) and that no rule changed, so each requirement is still version 1. Your second review and these four points are added to `docs/srs-review.md`.

**GKB-Ninja, 2026-12-29 17:04: approved**

> **Checked:** requirements and maintainability at d36b4d8. The four points from my second review are fixed: OR-5 has the same status in the SRS and the matrix, OR-1 and OR-3 name KANBAN-03, the deferred list in `proposal.md` matches `scope.md`, and the version history reads correctly.
>
> All relative links and named tests exist, and CI is green. The four ticked criteria are true. The baseline tag is the only one left, and it comes after the merge.
>
> In role as the store owner: the issues I marked as needed are fixed and the three missing views are deferred, so I accept this version as the baseline.
>
> After the merge, please also update the links in your comments on #7, #9, #11, #15, #42 and #43, as you planned on #34.

## #63 RETURN-04: Approved return restores item to stock

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/63) · by GKB-Ninja · opened 2026-12-29 15:33 · merged 2026-12-29 17:30 by keremmozakca

> ## Card
>
> Closes #14 RETURN-04
>
> ### Requirement IDs
> - SR-16 and form FS-2 (record the returned item), UR-6, SR-17 (the last two steps), SR-10 (stock changes at the same time) and NFR-4 (staff-only answers) in `docs/srs.md`
>
> ## What changed
>
> - Staff record what happened to the item of an Approved return with `POST /returns/<id>/record` and `{"outcome": "GOOD"}`, `"DAMAGED"` or `"NEVER_RECEIVED"`.
> - `GOOD` adds the line's quantity to the stock and makes the return Restocked. The other two make it Closed, leave the stock unchanged, and the customer sees why in `GET /returns`.
> - The status, the stock and the history change in one transaction, so a return can't add stock twice, also when several staff record it at the same moment.
> - An unknown outcome gets 400, an unknown return 404, and a return that is not Approved 409. Customers get 403 and anonymous users 401. Nothing changes in any of these cases.
>
> ## Acceptance criteria
>
> - [x] when staff record an approved return of 1 unit as received in good condition and the stock is 3, the stock becomes 4 and the return becomes Restocked: `RecordItemHandlerTest.goodItemIsRestocked`, `ReturnStepsDatabaseTest.goodItemIsAddedToTheStock`
> - [x] when staff record it as damaged or incomplete instead, the stock stays at 3 and the return becomes Closed: `otherOutcomesCloseTheReturn`
> - [x] when staff record an approved return as never received, the stock stays at 3 and the return becomes Closed: `otherOutcomesCloseTheReturn`
> - [x] recording the same return again leaves the stock at 4: a return can never add stock twice: `recordingAgainGets409`, `ReturnStepsDatabaseTest.stockIsAddedOnceWhenRecordedAtOnce`
> - [x] customers and anonymous users can't restock or close returns (403 and 401): `onlyStaffRecordTheItem`
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`: three cycles
>
> ## Tests
>
> - [x] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commits: `46dd3bb`, `2f97f54`, `82f6248`)
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> New: `RecordItemTest` (13), `RecordItemHandlerTest` (18) and `ReturnStepsDatabaseTest` (155 test runs against PostgreSQL). The last one also has the test that the review of PR #61 asked for: 8 staff record the same return at once, 100 times. Changed: `StockChangeDatabaseTest` uses the new shared helper `AtOnce`; what it checks is the same. 608 tests in total.
>
> Also checked with the built app and PostgreSQL 17: of 20 `GOOD` requests for one return sent at once, one got 200 and 19 got 409, and the stock went from 3 to 4.
>
> ## Docs
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating: README, `docs/srs.md` (version 3), `docs/traceability.md`, architecture note v14 (D1, D11), `docs/ci.md`, `docs/tdd-log.md`
> - [x] AI output used in this PR has a row in `docs/ai-usage.md` (2026-12-29)

**keremmozakca, 2026-12-29 17:29: approved**

> **Checked:** behaviour, requirements, tests and maintainability at ada6eb4.
>
> - **Behaviour:** I ran the built app on a temporary PostgreSQL 17. Four orders of 1 unit took the stock from 8 to 4; I delivered them, requested four returns and approved them.
>   - `POST /returns/<id>/record` with `GOOD` made the return Restocked and the stock 5. `DAMAGED` and `NEVER_RECEIVED` made their returns Closed and left the stock at 5. The customer's list shows "The item was damaged or incomplete" and "The item was never received", and the history saves the staff member for each step.
>   - Of 20 `GOOD` requests for one return sent at once, one got 200 and 19 got 409, and the stock went up by exactly 1.
>   - Refusals: 409 for a return that is still Requested, for `GOOD` on a Closed return and for approving a Restocked one; 400 for `BROKEN`, a lower-case `good` and no body; 404 for an unknown return; 403 for a customer, 401 without a token, and 503 after I stopped the database. Nothing changed in any of them.
> - **Requirements:** the code matches SR-16 and form FS-2, and the last two steps of SR-17. I checked the six ticks on the card and in the PR against the tests named next to them, and each holds. `docs/srs.md` (version 3) and `docs/traceability.md` mark UR-6, SR-16 and FS-2 as Implemented with these tests. Only statuses and tests changed since the baseline, so no change-log row is needed, as the version history says.
> - **Tests:** all 608 pass on my computer against PostgreSQL 17, and coverage is 96.9 %. The three Red runs failed on their assertions (13, 127 and 18 failures, no errors): in the second one the stock stayed at 3 instead of 4, so the missing behaviour is what failed. Every Green and Refactor run passed.
> - **Maintainability:** the stock is added in the same transaction as the status change, and only after `changeStatus` made the step, so the status is what stops a second restock (D11). `ItemOutcome` keeps the status and the customer's reason together. `AtOnce` replaces the copy of the same code in `StockChangeDatabaseTest`. I compared every changed file with `main`: the lines of REQUIREMENTS-04 that changed are the statuses, tests and version lines this card updates, and nothing else is lost.
>
> One note, not blocking: a restock that would take the stock above 2,147,483,647 gets 503, while SR-9 answers 400 for the same case when staff add stock. No real stock gets near that number; it could be a known limitation in the defect log.
>
> Approving.

## #64 TEST-01 Acceptance, integration and NFR checks

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/64) · by GKB-Ninja · opened 2026-12-29 19:51 · merged 2026-12-29 23:51 by beytullaharslannn

> ## Card
>
> Refs #38 TEST-01
>
> This PR doesn't close the card: NFR-1 is measured in the test environment, and only `main` is deployed there. After the merge the check is run by hand on `main`, and a second PR records the result and closes the card.
>
> ### Requirement IDs
> - NFR-1 to NFR-4. The acceptance scenarios cover SR-1, SR-2, SR-4 to SR-6, SR-8, SR-11 to SR-18 and DT-1 (`docs/traceability.md`). No requirement changed, so each is still version 1.
>
> ## What changed
>
> - Six acceptance scenarios start the whole app with PostgreSQL 17 and use only its API: the main workflow to each of its ends (restocked, rejected, closed), and SC-1 to SC-3.
> - `AccessProtectionTest` checks in the running app that all 8 staff-only endpoints answer 401 and 403, and that the seed passwords are stored as NFR-4 asks. The handler tests couldn't notice if `App` forgot the staff check.
> - `App.main` now calls `App.start`, which takes the settings and the clock. The app behaves the same.
> - CI can measure NFR-1: Run workflow on `main` with the new box ticked. Other runs don't change.
> - `docs/test-report.md` has the scenarios, the integration tests and the NFR results. NFR-2 can't be checked in this version, because the staff pages are deferred.
>
> ## Acceptance criteria
>
> - [x] at least 3 acceptance scenarios for the main workflow (order → delivery → return → decision → restock) run automatically at API level in CI: `MainWorkflowTest`, AT-1 to AT-6
> - [x] at least 3 integration tests for interfaces or persistence run in CI. ORDER-02's test counts as one: 7 classes, listed in `docs/test-report.md`
> - [ ] each NFR is checked under its stated conditions, and the results are recorded. For any NFR we can't check, the reason is written down: NFR-2 to NFR-4 are done, NFR-1 follows after the merge
> - [ ] the results are linked from `docs/traceability.md`: done except for NFR-1's result
>
> ## Tests
>
> - [ ] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commit: `SHA`): not a Feature card
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> New: `MainWorkflowTest` (6), `AccessProtectionTest` (9) and `ResponseTimeCheckTest` (3). No old test changed. 626 tests in total, all passing locally against PostgreSQL 17; coverage is still 96.9 %.
>
> Five faults put in on purpose, in a copy that was never committed, each made at least one new test fail (`docs/test-report.md`).
>
> The new CI steps for NFR-1 haven't run in GitHub Actions yet. Their main commands were tried locally with the project's `docker-compose.yml`.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating: new `docs/test-report.md`; SRS v4, traceability v2, scenarios v4, scope v13, architecture note v15, `docs/ci.md`, README, `docs/risks.md`, `docs/defect-log.md` (D-11, from the review of PR 63)
> - [x] AI output used in this PR has a row in `docs/ai-usage.md` (2026-12-29)
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**beytullaharslannn, 2026-12-29 23:50: approved**

> **Checked:** behaviour, requirements, tests and maintainability at 332daee.
>
> - **Behaviour:** `App.main` only passes its settings and the system clock to `App.start`, so the app runs as before. `AccessProtectionTest` covers all 8 staff-only addresses that `App` wraps.
> - **Requirements:** `ResponseTimeCheck` follows NFR-1's conditions in the SRS: 20 customers, 40 products with a stock of 100,000, a 30-second warm-up and 5 minutes. The reasons for NFR-2 and NFR-1 being open are written down, and the two ticks on the card hold.
> - **Tests:** all 626 pass in CI. In a copy I took the staff check off `/stock/`, stopped the restock from adding stock, and made the return window 15 days. The new tests failed each time. The test counts in the report match the `main` run at 7c08466.
> - **Maintainability:** the scenarios are easy to follow, the links in the docs work, and repeating the password search found no real password.
>
> I read the CI steps for NFR-1, but they haven't run in GitHub Actions yet. The card stays open until that result is recorded.
>
> Approving.

## #65 TEST-01 NFR-1 result

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/65) · by GKB-Ninja · opened 2026-12-30 00:51 · merged 2026-12-30 01:04 by beytullaharslannn

> ## Card
>
> Closes #38 TEST-01
>
> ### Requirement IDs
> - NFR-1 (refines UR-1 and UR-2). The requirement didn't change, so it is still version 1.
>
> ## What changed
>
> - NFR-1 is measured in the test environment and met: with 20 customers at the same time, all 52,696 requests were answered within 2 seconds, and none got a 5xx error. The 95th percentile is 152 ms for `GET /products` and 197 ms for `POST /orders`.
> - The result comes from a [run started by hand on `main`](https://github.com/GKB-Ninja/TechOne/actions/runs/52614371316) at aa7c882. It was the first run of the new CI steps from PR #64, and all of them passed.
> - `docs/test-report.md` has the result, the machine and what the result doesn't show. NFR-1 is Implemented in the SRS and the traceability matrix.
>
> ## Acceptance criteria
>
> - [x] at least 3 acceptance scenarios for the main workflow (order → delivery → return → decision → restock) run automatically at API level in CI: PR #64
> - [x] at least 3 integration tests for interfaces or persistence run in CI. ORDER-02's test counts as one: PR #64
> - [x] each NFR is checked under its stated conditions, and the results are recorded. For any NFR we can't check, the reason is written down: NFR-1, NFR-3 and NFR-4 are met; NFR-2 can't be checked, because the staff pages are deferred (`docs/test-report.md`)
> - [x] the results are linked from `docs/traceability.md`
>
> ## Tests
>
> - [ ] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commit: `SHA`): not a Feature card
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> No test is new or changed; this PR only changes documents.
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating: `docs/test-report.md` v2, traceability v3, SRS v5
> - [x] AI output used in this PR has a row in `docs/ai-usage.md` (2026-12-30)
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**beytullaharslannn, 2026-12-30 01:03: approved**

> Requirements: NFR-1's result in the test report matches the log of run 52614371316 on main at aa7c882: 26,343 and 26,353 requests, 100 % within 2 seconds, no 5xx. The conditions match the SRS: 20 customers, 40 products, 5 minutes after a 30-second warm-up. The SRS and the traceability matrix agree with the report.
>
> Tests: the same run has 626 tests, none failed or skipped. This PR changes only documents.
>
> Maintainability: one note for Known limits, it can go into a later PR. App doesn't set an executor on HttpServer, so requests are handled one at a time. AT-6's two orders therefore don't really race in the app; LastUnitTest covers that with two threads.

## #66 RETURN-06 Category-specific return rules (requirement change)

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/66) · by keremmozakca · opened 2026-12-30 03:18 · merged 2026-12-30 05:08 by GKB-Ninja

> <!-- The PR title starts with the card ID. -->
>
> ## Card
>
> Closes #36 RETURN-06
>
> ### Requirement IDs
> - Change [CH-1](https://github.com/GKB-Ninja/TechOne/blob/main/docs/change-log.md#ch-1-in-detail), requested and accepted by the store owner (Gökhan Koray Bülbül, in role)
> - UR-5, UR-7, SR-13, SR-14, FS-1, DT-1, K-4: each now version 2
>
> ## What changed
>
> A laptop can now be returned until the end of day 30 after delivery; every other category keeps day 14, counted the same way (store time, the delivery day is day 0). This is the topic's change challenge, and it changes a rule RETURN-01 had already built. The number of days per category lives only in `ReturnPolicy`. `GET /orders` now gives `lastReturnDay` on each line and no longer on the order, because an order can mix a laptop and an accessory. That is an API change (CH-1's risk). Nothing else changes: one request per line, whole lines, staff decisions, restocking and BR-1 stay as they were.
>
> Handlers: only `OrderHandler` gives the last return day, and `ReturnHandler` refuses through `ReturnEligibility`, so it got the laptop's day without a change. I checked every handler; no other one reads or shows the window.
>
> ## Acceptance criteria
>
> - [x] the change is in `docs/change-log.md` with the requester, reason, affected requirements, impact and decision, and the SRS, decision table and traceability are updated: [CH-1](https://github.com/GKB-Ninja/TechOne/blob/main/docs/change-log.md); the SRS's version 6, DT-1 and FS-1 version 2; traceability version 4
> - [x] the original acceptance criterion and the revised one are both recorded: [CH-1 in detail](https://github.com/GKB-Ninja/TechOne/blob/main/docs/change-log.md#ch-1-in-detail) (RETURN-01's criteria and the revised ones), and [version 1 next to version 2](https://github.com/GKB-Ninja/TechOne/blob/main/docs/srs.md#ch-1-version-1-and-version-2) of each requirement in the SRS
> - [x] tests for old behaviour that no longer applies are replaced, and the PR names them: see Tests below
> - [x] the changed category follows the new rule at its boundaries, and other categories keep the old rule: `LaptopWindowTest` (31 March 23:59 accepted, 1 April 00:00 refused with "ended on 2027-03-31", day 15 accepted, a display still ends on 15 March); AT-7; `ReturnWindowTest` and AT-4 unchanged and passing
> - [x] the whole test suite passes after the change, and the regression run is linked: [run 52650738645](https://github.com/GKB-Ninja/TechOne/actions/runs/52650738645) at 1423f19, the last code commit: 633 tests with PostgreSQL 17, 0 failures, 0 errors, 0 skipped; coverage 96.9 %
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`: two cycles
>
> ## Tests
>
> - [x] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commits: `40c2140`, `29459fe`)
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> **Replaced on purpose** (the old behaviour no longer applies):
> - `OrderHandlerTest.deliveredOrderGivesItsLastReturnDay` is replaced by `eachLineGivesItsLastReturnDay`. The old test expected one `lastReturnDay` on the order; the new one orders a laptop and an accessory together and expects 31 March and 15 March on the lines, none on the order, and none on a line that isn't delivered.
>
> **Changed:**
> - `JdbcReturnRepositoryTest.lineIsReadWithItsOrder` also expects the line's category (`Accessories`).
>
> **New:**
> - `LaptopWindowTest` (4 tests)
> - `JdbcReturnRepositoryTest.lineIsReadWithItsProductsCategory` and `JdbcOrderRepositoryTest.linesAreReadWithTheirCategory` (integration, PostgreSQL)
> - AT-7, `MainWorkflowTest.laptopCanBeReturnedUntilDay30`: an order with a laptop and a cable; on day 20 the laptop is accepted and the cable refused
>
> **Unchanged and still passing:** `ReturnWindowTest`, AT-1 (it checks only the value of `lastReturnDay`, wherever it is) and AT-4.
>
> | Step | Commit | CI run |
> |---|---|---|
> | Cycle 1 Red | 40c2140 | [631 tests, 5 failures, 0 errors](https://github.com/GKB-Ninja/TechOne/actions/runs/52647832000) |
> | Cycle 1 Green | fafc433 | [631 passed](https://github.com/GKB-Ninja/TechOne/actions/runs/52648458939) |
> | Cycle 2 Red | 29459fe | [633 tests, 3 failures, 0 errors](https://github.com/GKB-Ninja/TechOne/actions/runs/52649609556) |
> | Cycle 2 Green | 18c73a6 | [633 passed](https://github.com/GKB-Ninja/TechOne/actions/runs/52650110150) |
> | Cycle 2 Refactor | 1423f19 | [633 passed, the regression run](https://github.com/GKB-Ninja/TechOne/actions/runs/52650738645) |
>
> ## Docs
>
> - [x] Docs touched by this change are updated: SRS, change log, traceability, test report, the architecture note (D4, Q1) with diagram pages 2, 4 and 5, README, `client.md` goal 2, `scope.md`, `scenarios.md` SC-3, A-01 in the client log, TDD log, `docs/ci.md`
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`
>
> The change log's status says **Implemented** once this PR is merged.
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**keremmozakca, 2026-12-30 03:18: commented**

> @GKB-Ninja, CH-1 is written in `docs/change-log.md` on this branch, with your answers in `docs/client-log.md` ("Change request during RETURN-06"). As the store owner, please decide it here: **Accepted**, **Rejected** or **Deferred**, and anything you want changed in how it is written.
>
> In short, CH-1 says:
> - **Rule:** a laptop can be returned until the end of day 30 after delivery; every other category keeps day 14. Counted as now, store time. It applies to every request after the change, also when an earlier late request was refused. Nothing else changes (one request per line, whole lines, staff decisions, restocking, BR-1).
> - **Affected requirements:** UR-5, UR-7, SR-13, SR-14, FS-1, DT-1, K-4.
> - **Impact:** the window depends on the line's category; `GET /orders` gives `lastReturnDay` on each line instead of each order (an API change); `OrderHandlerTest.deliveredOrderGivesItsLastReturnDay` is replaced; new tests for day 30 and day 31 of a laptop and for an order with a laptop and an accessory; the docs and diagrams in your list.
>
> Once you decide, I write your decision into CH-1, and RETURN-06 builds it with Red–Green–Refactor cycles. Beytullah reviews the PR, because you requested and decide the change.

**GKB-Ninja, 2026-12-30 03:37: commented**

> **Decision on CH-1, in role as the store owner (simulated client), 2026-12-30: Accepted**
>
> CH-1 says what I asked for: laptops can be returned until the end of day 30, everything else keeps day 14, and each line shows its own last day. It applies to every request made after the change, and nothing else about returns changes. I accept that `lastReturnDay` moves from the order to its lines.
>
> ---
>
> **As a teammate:** the rule, the affected requirements and the tests in CH-1 look right to me. Please add these to the **Docs** part of the impact:
>
> - **`scenarios.md`, SC-3:** the result stays valid, but the initial state says "the order's last return day". After CH-1, that day belongs to the line.
> - **`scope.md`, the paragraph on the MVP's v1 assumptions:** it also says returns are allowed "up to and including day 14", not only capability 4.
> - **A-01 in `client-log.md` and Q1 in the architecture note:** both give day 14 as the last day for every item. Please keep the original answers and add a note that CH-1 changes them for laptops.
>
> These don't change the decision. You can record it in CH-1 and start the first Red test.

**keremmozakca, 2026-12-30 04:38: commented**

> @GKB-Ninja, a change to who reviews this PR. [My CH-1 comment above](https://github.com/GKB-Ninja/TechOne/pull/66#issuecomment-8204521040) said: "Beytullah reviews the PR, because you requested and decide the change." Beytullah isn't available now, and we deliver on 2027-01-01, so could you review it instead, as a team member?
>
> The working agreement only asks that someone other than the assignee approves, with a comment on what was checked. Your decision on CH-1 was made in role, before the code was written. The review is a separate step: it checks that the code, the tests and the docs do what CH-1 says (behaviour, requirements, tests, maintainability). Beytullah stays on the PR as a reviewer, so he can still look when he is back.
>
> The PR is ready for review. Regression run: [52650738645](https://github.com/GKB-Ninja/TechOne/actions/runs/52650738645), 633/633. The docs commit de20dca is green too.

**GKB-Ninja, 2026-12-30 04:48: asked for changes**

> I checked behaviour, requirements, tests and maintainability against CH-1.
>
> - **Behaviour:** the window comes from the line's category, in one place (`ReturnPolicy`). `GET /orders` gives `lastReturnDay` on each line and not on the order.
> - **Tests:** day 30 at 23:59 is accepted and day 31 at 00:00 is refused, and a display keeps day 14. AT-7 covers an order with both. The replaced test is named. Both Red runs failed only on their assertions, and the regression run has 633 tests with no failures.
> - **Requirements:** the SRS, change log, traceability and diagram pages 2, 4 and 5 follow CH-1, except for the points below. My three notes on the docs are in.
>
> Please fix before the merge:
>
> 1. **`srs.md`, the examples under DT-1:** "A request on day 15 is refused even for staff" is no longer true for a laptop. Suggestion: "A request after the line's last day is refused even for staff".
> 2. **`srs.md`, K-3:** it still says CR-12 is the backup if RETURN-06 doesn't fit before the delivery.
> 3. **Comments that still describe only the old rule:**
>    - `ReturnService`: "within 14 days of the delivery"
>    - `ReturnRefusedException.WINDOW_ENDED`: "after the end of day 14"
>    - `ReturnEligibility.STORE`: "The delivery day and day 14"
>    - `MainWorkflowTest`: "AT-1 to AT-6" and "The products are Accessories", but AT-7 uses a laptop
> 4. **Card #36:** please tick the criteria before the merge, because "Closes #36" closes the card.
>
> These are only wording, so I'll approve once they are in and CI is green.

**keremmozakca, 2026-12-30 04:54: commented**

> @GKB-Ninja, thanks. All four points are fixed in the new commit:
>
> 1. **DT-1's examples:** "A request after the line's last day is refused even for staff", as you suggested.
> 2. **K-3:** it no longer calls CR-12 the backup. It now says CR-12 was the backup in case RETURN-06 didn't fit; RETURN-06 made the change (CH-1), so CR-12 stays deferred. The SRS's version 6 row names both fixes.
> 3. **Comments:** `ReturnService`, `ReturnRefusedException.WINDOW_ENDED`, `ReturnEligibility.STORE` and `MainWorkflowTest` (AT-1 to AT-7, and the laptop in AT-7) now describe the rule after CH-1. I looked for the same wording elsewhere and fixed two more: `RunningApp` ("the 14 days of the return window") and architecture note D3 ("Day 14 and day 15 can be tested", now with a laptop's day 30 and day 31).
> 4. **Card #36:** all six criteria are ticked, each with its evidence in the PR description.
>
> Only comments changed in the code. The whole suite passes locally with the test database (633/633); the CI run is on this commit.

**GKB-Ninja, 2026-12-30 05:07: approved**

> I checked the fixes in 8a3949f, and all four points are done.
>
> - **Requirements:** DT-1's example now says "after the line's last day", which is true for every category. K-3 says that CR-12 was the backup and that RETURN-06 made the change.
> - **Maintainability:** the code comments describe the rule after CH-1, including the extra ones in `RunningApp` and architecture note D3. Only comments changed in the code since my last review.
> - **Tests:** CI is green on this commit, with 633 tests and no failures or skips.
> - **Card #36:** all six criteria are ticked, and the evidence in the PR supports them.
>
> Together with my first review, this covers behaviour, requirements, tests and maintainability. Approved.

## #67 NOTES-2026-12-29 Weekly notes, weeks 1 and 4 to 6

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/67) · by GKB-Ninja · opened 2026-12-30 05:28 · merged 2026-12-30 06:03 by keremmozakca

> ## Card
>
> No card: recurring update (working agreement, `NOTES-<date>`).
>
> ## What changed
>
> - Weekly notes: Week 6 with the results of the 2026-12-29 check. Weeks 1, 4 and 5 were written afterwards and say so. Week 1 was added because the instructor asked for it on 2026-12-09.
> - Week 2: a dated correction of what Kerem tested.
> - `client-log.md`: says which answers of the 2026-12-27 round are the client's and which are team decisions.
> - `risks.md`: ratings confirmed on 2026-12-15 and 2026-12-29; R-01 has today's numbers; R-04's check date is now 2026-12-31; R-07 (the browser pages) is open again.
> - `dependency-map.md`: UI-01 and UI-02 are back, and RELEASE-01 waits for UI-02 (team, 2026-12-30).
>
> ## Please check in your review
>
> - the results of the 2026-12-29 check
> - the proposals under "After the check": D-09 and D-10 as a criterion of RELEASE-01, CR-12 as the second requirement change inside UI-01, and UI-01 and UI-02 back in this version
>
> ## Docs
>
> - [x] Docs touched by this change are updated
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`

**keremmozakca, 2026-12-30 05:49: asked for changes**

> I checked the notes against GitHub (requirements and behaviour of the process), and the risk register and client log against `main` (maintainability).
>
> **What I checked**
> - **Card counts.** Every card in "cards done this week" matches the issue's close time in Turkey time: Week 4 has 4 (USER-01 on 12-15, 01:07), Week 5 has 5 (SETUP-05 on 12-18, 00:34), Week 6 has 10 (REQUIREMENTS-02, RETURN-01 and RETURN-05 after midnight on 12-29). Week 1: I have no commit or AI usage row before 12-13, so "nothing recorded on GitHub" is right.
> - **My lines.** The Week 2 correction about what I tested is correct. So are my cards and reviews in Weeks 4 to 6, the PR #55 rule breach and its action, and my attendance on 12-29.
> - **The SRS reviewer.** Week 6 records the 12-27 answer ("someone from another team") and its change on 12-29 to Gökhan in role, with the link to #34. That is what happened, and it agrees with the SRS and `srs-review.md`.
> - **Client log.** The new wording separates the client's answers (R2-1 to R2-4, confirmed by Beytullah in the review of PR #56) from the team's decisions. Good.
> - **Lines removed from `main`.** All intended: the two `ai-usage.md` rows are extended, not shortened; one sentence in `client-log.md` is reworded; in `risks.md`, the intro sentence and R-01, R-04 and R-07 are updated, and R-07 moves back among the open risks. Nothing else from `main` is lost, and RETURN-06's lines are untouched.
>
> **The proposals under "After the check"**
> - **D-09 and D-10** as a criterion of RELEASE-01, each fixed or listed as a known limitation: agreed.
> - **CR-12 as the second requirement change**, in its own PR inside UI-01 and before the pages: agreed. It is a client request that changes an answer ORDER-01 already gives, so it is a better second change than the pages alone. Two things for whoever builds it: the 409 body changes, so the tests that read `productId` from it (`OrderHandlerTest` and AT-5 `shortProductRefusesTheWholeOrder`) are replaced or changed and named in that PR, with a full regression run, as in CH-1. And since Gökhan requested and decided CH-1, I suggest Beytullah plays the owner for CR-12.
> - **The pages come back** through the change log, with `scope.md`, the SRS (UR-8, NFR-2) and the dependency map in the same PR: agreed.
>
> **Please change before the merge**
> 1. **RELEASE-01 waits for the pages.** On 2026-12-30 (WhatsApp, 04:44) the team agreed that the last four cards go one after another: UI-01 → UI-02 → RELEASE-01 → REPORT-02. The notes still say the opposite in two places:
>    - "After the check", third bullet: "RELEASE-01 doesn't wait for the pages, and a page that isn't merged before the last release tag stays deferred."
>    - R-07's mitigation: "RELEASE-01 doesn't wait for the pages: a page that isn't merged before the last release tag stays deferred."
>
>    Please record the 12-30 agreement under "After the check" and make R-07 and R-01 say the same: RELEASE-01 waits for UI-02, R-01 names the whole chain, and R-07's check covers what happens if a page is late, now that the release waits for it. RELEASE-01's "Blocked by" on the board (UI-02) and `docs/dependency-map.md` follow, here or in UI-01's change PR.
>
> I'll approve once that is in.

**GKB-Ninja, 2026-12-30 05:59: commented**

> Done:
> - "After the check" records the 12-30 agreement: UI-01 → UI-02 → RELEASE-01 → REPORT-02. Decision 2 has a note, because it said RELEASE-01 starts right after RETURN-06.
> - R-01 names the whole chain. R-07 says that RELEASE-01 waits for UI-02 and what happens if a page is late: UI-01 is due by the end of 12-30 and UI-02 by 12:00 on 12-31. What isn't merged by then is deferred again, and the release goes on without it. Please check these times, they are a proposal.
> - `docs/dependency-map.md` is updated here, and the board already had the link.

**keremmozakca, 2026-12-30 06:03: approved**

> Approved. I checked the fix commit b91647f against my review (requirements, maintainability):
>
> - **"After the check"** records the 12-30 agreement (UI-01 → UI-02 → RELEASE-01 → REPORT-02) and links my review. The pages bullet now says the release waits for both pages. Decision 2 keeps its original text and has a dated note, so nothing is rewritten after the fact.
> - **R-01** names the whole chain. **R-07** says that RELEASE-01 waits for UI-02, and what happens if a page is late: what isn't merged by its time is deferred again as a scope change, and the release goes on. The times are fine with me: UI-01 by the end of 12-30, UI-02 by 12:00 on 12-31. The review log row says the same.
> - **`dependency-map.md`:** `UI02 --> REL01` in the chart, RELEASE-01 blocked by UI-02 in the table, "(deferred)" removed, and the RETURN-04 → UI-02 → RELEASE-01 path is back beside the critical path. Every line removed from `main` is one of these updates; nothing else is lost.
> - CI is green on b91647f.
>
> Also agreed, as in my first review: D-09 and D-10 as a criterion of RELEASE-01, CR-12 as the second requirement change in its own PR inside UI-01, and the pages back through the change log.

## #68 UI-01: CR-12 - a refused order names every short product and how many are left

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/68) · by keremmozakca · opened 2026-12-30 06:24 · merged 2026-12-30 07:24 by beytullaharslannn

> <!-- The PR title starts with the card ID. -->
>
> ## Card
>
> Refs #42 UI-01. This PR is the card's first part, change CH-2 (CR-12). The pages come in the next PR, which closes the card.
>
> ### Requirement IDs
> - Change [CH-2](https://github.com/GKB-Ninja/TechOne/blob/main/docs/change-log.md#ch-2-in-detail), requested by the store owner in session 2 (S2-1, S2-3) and accepted on 2026-12-30 ([Beytullah in role](https://github.com/GKB-Ninja/TechOne/issues/42#issuecomment-8208407782))
> - SR-7 and K-3, now version 2; SR-6, UR-2, CR-12
>
> ## What changed
>
> A refused order now names every short product, by name, with how many are left, instead of only the first one's id. The order is still refused whole: no order is created and no stock changes. The 409 answer of `POST /orders` is `{"error":"Not enough stock","shortProducts":[{"productId":3,"name":"Wireless mouse","availableStock":0}]}` and no longer has `productId`, which is an API change (CH-2's risk). A product on two lines is listed once, with the stock it had before the order (from Beytullah's review). A product id that doesn't exist is listed with no name and stock 0 (a team decision; the behaviour stays the same). This changes an answer ORDER-01 already gave, so it is the second requirement change after the baseline.
>
> Handlers: only `OrderHandler` answers a refused order. I checked the other handlers, and none of them gives or reads this answer.
>
> ## Acceptance criteria
>
> From UI-01's list, the box this PR covers:
> - [x] when an order is refused for lack of stock, the answer names every short product and how many of it are left; no order is created and no stock changes (CR-12, SR-7). The PR names the tests it replaces and links a full regression run: see Tests below; the regression run is [52676138053](https://github.com/GKB-Ninja/TechOne/actions/runs/52676138053) at c3a3f79, the last code commit: 638 tests with PostgreSQL 17, 0 failures, 0 errors, 0 skipped; coverage 96.7 %
>
> Partly covered here, and finished by the pages PR: "CR-12 and the customer pages are in `docs/change-log.md`, and the SRS, `scope.md`, traceability and dependency map match". CH-2 is done; CH-3, the pages, is accepted and in the change log, and its docs come with the pages. The Red–Green–Refactor box is met here for CR-12, and the pages PR adds its own cycle.
>
> ## Tests
>
> - [x] Feature card: the Red–Green–Refactor cycles are logged in `docs/tdd-log.md` (Red commits: `755a59f`, and `b6c7f0d` for the review's case)
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> **Replaced on purpose** (the old behaviour no longer applies):
> - `OrderServiceTest.shortProductRejectsTheWholeOrder` is replaced by `everyShortProductIsNamedWithItsStock`. The old test expected the first short product's id; the new one orders two short products and one in stock, and expects both short ones with their names and stock.
> - `OrderHandlerTest.notEnoughStockGets409` is replaced by `notEnoughStockGets409NamingEveryShortProduct`. The old test read `productId` from the 409 body; the new one expects the `shortProducts` list and no `productId`.
>
> **Changed:**
> - AT-5, `MainWorkflowTest.shortProductRefusesTheWholeOrder`: the refusal names the mouse with its name from the catalogue and stock 0.
> - In the Refactor, `OrderServiceTest.ordering6Of5IsRejected`, `productWithNoStockIsRejected` and `LastUnitTest` read the short product's id from the list, because the exception's `productId()` is gone. What they check is the same.
>
> **New:**
> - `OrderServiceTest.unknownProductIsListedWithoutNameOrStock`
> - `JdbcOrderRepositoryTest.shortProductsAreReadWithTheirNameAndStock` (integration, PostgreSQL)
> - From Beytullah's review, a product on two lines: `OrderServiceTest.productOnTwoLinesIsNamedOnceWithItsStockBeforeTheOrder`, `productShortOnTwoLinesIsNamedOnce`, and `JdbcOrderRepositoryTest.productOnTwoLinesIsReadOnceWithItsStockBeforeTheOrder` (integration)
>
> | Step | Commit | CI run |
> |---|---|---|
> | Red | 755a59f | [635 tests, 5 failures, 0 errors](https://github.com/GKB-Ninja/TechOne/actions/runs/52671475032) |
> | Green | 2364650 | [635 passed](https://github.com/GKB-Ninja/TechOne/actions/runs/52671897689) |
> | Refactor | 74346b9 | [635 passed](https://github.com/GKB-Ninja/TechOne/actions/runs/52672641141) |
> | Red 2 (review) | b6c7f0d | [638 tests, 3 failures, 0 errors](https://github.com/GKB-Ninja/TechOne/actions/runs/52675685880) |
> | Green 2 | c3a3f79 | [638 passed, the regression run](https://github.com/GKB-Ninja/TechOne/actions/runs/52676138053) |
>
> ## Docs
>
> - [x] Docs touched by this change are updated: the change log (CH-2 in detail, with the original and revised criteria), the SRS (SR-7 and K-3 version 2, with version 1 kept), traceability, the test report (AT-5), the README, `scenarios.md` SC-1 and SC-2, `scope.md` and `proposal.md` (CR-12 no longer deferred), the client log (the owner's answers), `client.md`, the architecture note and diagram page 3, the TDD log and `docs/ci.md`
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`
>
> The change log's status says **Implemented** once this PR is merged.
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**keremmozakca, 2026-12-30 06:31: commented**

> @beytullaharslannn, you review this PR. You decided CR-12 in role as the store owner, before any code was written ([decision](https://github.com/GKB-Ninja/TechOne/issues/42#issuecomment-8208407782)). The review is a separate step, done as a team member: it checks that the code, the tests and the docs do what CH-2 says (behaviour, requirements, tests, maintainability). The working agreement only asks that someone other than the assignee approves, with a comment on what was checked. Gökhan reviewed RETURN-06 the same way after deciding CH-1 (PR #66).

**beytullaharslannn, 2026-12-30 06:57: asked for changes**

> Behaviour: one thing to fix. When the same product is on two lines, the answer gives the wrong stock. With stock 5 and lines of 4 and 4, the 409 says availableStock 1, but 5 are left after the rollback. The first line has already taken 4 when `shortProduct` reads the stock in the same transaction. With lines of 6 and 7, the product is listed twice. I tried both against PostgreSQL 17.
> SR-7 asks for each short product with its available stock, so please list a product once, with the stock it had before this order took anything. Please add a test for it (Red first) and a line in CH-2.
>
> The rest works: every short product is named, an unknown product is listed with stock 0, and a refused order changes nothing.
>
> Requirements: CH-2 and the client log match my answers as the owner. SR-7 version 2, traceability, scenarios and diagram page 3 agree with the code.
>
> Tests: Red fails on 5 assertions, Green and Refactor pass with 635 tests. The replaced tests are named. When I made the service stop at the first short product, three tests failed, so they do check the new rule.
>
> Maintainability: the change is small, and only OrderHandler gives this answer.

**keremmozakca, 2026-12-30 07:16: commented**

> @beytullaharslannn, thanks, you're right. Fixed with a second Red–Green cycle:
>
> - **Red** b6c7f0d ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52675685880): 638 tests, 3 failures, 0 errors): your two cases. 4 + 4 of 5 must be listed once with 5, and 6 + 7 of 5 must be listed once. There is a unit test for each, and an integration test for 4 + 4 against PostgreSQL. Each failed on its assertion: the answer said 1, or listed the product twice.
> - **Green** c3a3f79 ([run](https://github.com/GKB-Ninja/TechOne/actions/runs/52676138053): 638 passed): `OrderService` collects each short product once, and adds back what this order had already taken of it, so the stock is the one before the order. The refusal still happens inside the transaction, so nothing changes. No Refactor: the change is in one place. This run is now the regression run.
> - **Docs:** a line in CH-2 (the rule, the revised criterion, the three tests and both commits), SR-7's boundary and its CH-2 table row, traceability, the test report, the README, the TDD log (second cycle, crediting your review) and `docs/ci.md`.
>
> Only `OrderService` builds this answer, so no other handler needed the same fix.

**beytullaharslannn, 2026-12-30 07:23: approved**

> Behaviour: the fix works. With stock 5, lines of 4 and 4, 6 and 7, or 3, 4 and 2 now list the product once with 5, and the stock stays 5. I tried all three against PostgreSQL 17.
>
> Tests: Red b6c7f0d fails on the 3 new assertions, and Green c3a3f79 passes with 638 tests. CI is also green on the last commit, 14128b8.
>
> Requirements: CH-2, SR-7, traceability, the test report and the README describe the case the same way as the code.
>
> Maintainability: the fix is only in OrderService, and the comment explains why the taken stock is added back.

## #69 UI-01: customer pages

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/69) · by keremmozakca · opened 2026-12-30 07:32 · merged 2026-12-30 08:55 by beytullaharslannn

> <!-- The PR title starts with the card ID. -->
>
> ## Card
>
> Closes #42 UI-01. CR-12 (change CH-2), the first part of this card, was merged in PR #68.
>
> ### Requirement IDs
> - Change [CH-3](https://github.com/GKB-Ninja/TechOne/blob/main/docs/change-log.md): the browser pages come back, accepted by the store owner on 2026-12-30 ([Beytullah in role](https://github.com/GKB-Ninja/TechOne/issues/42#issuecomment-8208407782))
> - UR-8 (customer pages), SR-7, SR-14 and SR-18 on a page; UR-7. NFR-2 waits for the staff pages (UI-02)
>
> ## What changed
>
> The app serves plain customer pages at `/`, in the order the owner asked for:
> - the products with price and stock, and an order with one or more products; a refused order shows every short product with how many are left (CR-12);
> - the customer's orders, with each delivered line's last return day (CH-1) and a button to request its return;
> - the customer's returns, with each status change, the reason and the next step.
>
> The pages only call the JSON API and decide nothing (architecture note D2). For example, every delivered line has a "Request return" button, and when the API refuses, the page shows its reason. A staff account that signs in is told these pages are for customers.
>
> `PageHandler` serves the files from one folder, `src/main/resources/pages`, and only by plain file name (`/name.html`, `.js`, `.css`, checked on the raw path). Every other path gets 404, as before; there is no Refactor because the handler is small.
>
> Handlers: `PageHandler` is new and takes only the paths that no other context takes; no other handler changed.
>
> ## Acceptance criteria
>
> - [x] when an order is refused for lack of stock, the answer names every short product and how many of it are left; no order is created and no stock changes (CR-12, SR-7). The PR names the tests it replaces and links a full regression run: PR #68
> - [x] the app serves pages where a customer can browse the catalogue, sign in, order one or more products in one order, see their orders, request a return and follow the status of their returns: checked in a headless browser against the built app on a fresh database (screenshots below)
> - [x] the pages show the last return day of each delivered line, and name every short product with its stock when an order is refused: the keyboard's line shows 2027-01-13 and the laptop's 2027-01-29; ordering 99 keyboards and 99 mice shows "Mechanical keyboard: 8 left" and "Wireless mouse: 0 left", and the cable's stock stays 25
> - [x] the pages only call the JSON API, and every rule stays in the services (architecture note D2): `app.js` only calls `/products`, `/sign-in`, `/orders` and `/returns`, and has no rule of its own
> - [x] when the API refuses a request (for example not enough stock, or the return window has passed), the page shows the reason and doesn't show the action as done: a second return request shows "This item already has a return request"; a refused order shows the short products and "nothing was taken"
> - [x] the app only serves files from the pages folder: a request for any other path, such as `/../pom.xml`, gets 404: `PageHandlerTest`, 7 paths outside the folder, sent raw so they aren't cleaned up first
> - [x] the README says how to open the pages, and the architecture note and overview diagram show them: README step 5, D2, page 6 (`PageHandler`)
> - [x] CR-12 and the customer pages are in `docs/change-log.md`, and the SRS, `scope.md`, traceability and dependency map match: CH-2 (PR #68) and CH-3; SRS version 8, `scope.md` version 16, traceability version 6; the dependency map came with PR #67
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`: CR-12's two cycles (PR #68) and this one
>
> ## Tests
>
> - [x] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commit: `235eb19`)
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> New: `PageHandlerTest` (11): the start page as HTML, the script and the style sheet with their types, POST gets 405, a missing page 404, and 7 paths outside the folder 404, among them `/com/techone/App.class`, which exists on the classpath. No test was replaced. The acceptance tests stay at API level (TEST-01).
>
> | Step | Commit | CI run |
> |---|---|---|
> | Red | 235eb19 | [649 tests, 3 failures, 0 errors](https://github.com/GKB-Ninja/TechOne/actions/runs/52679774169) |
> | Green | 1e4d2d1 | [649 passed](https://github.com/GKB-Ninja/TechOne/actions/runs/52680195496) |
> | Pages | b5a6c1d | [649 passed](https://github.com/GKB-Ninja/TechOne/actions/runs/52681022092), coverage 96.8 % |
>
> The 8 tests for other paths passed in the Red already, because the skeleton answered 404 to everything; they guard that nothing else is ever served.
>
> **Checked in a browser** (Playwright, against the built jar and a fresh database): catalogue, staff refused, refused order with both short products, an order with a keyboard and a laptop, shipped and delivered by staff through the API, each line's last return day, a return request, the second one refused, the return in the list. Screenshots:
> <img width="2200" height="1800" alt="image" src="https://github.com/user-attachments/assets/9c41118e-7ee4-488c-b7d6-c0e4dd8396eb" />
> <img width="2200" height="2034" alt="image" src="https://github.com/user-attachments/assets/0624fa28-8f45-4e43-bcbc-6fb4d65b376f" />
>
> ## Docs
>
> - [x] Docs touched by this change are updated: README, SRS, `scope.md`, `proposal.md`, traceability, the test report (NFR-2 waits for UI-02), `scenarios.md` SC-3, the change log (CH-3), the architecture note (D2) and diagram page 6, the TDD log and `docs/ci.md`
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`
>
> For UI-02: the owner also wants "marking orders as shipped and delivered" on the staff pages ([owner's answer](https://github.com/GKB-Ninja/TechOne/issues/42#issuecomment-8208407782)); UI-02's criteria don't list it yet.
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**beytullaharslannn, 2026-12-30 08:06: asked for changes**

> Behaviour: I ran the app with a fresh PostgreSQL 17 and used the pages in a browser. Two things to fix:
> 1. A double click on "Place order" places two paid orders, and the stock goes down twice. Please disable the button until the answer comes.
> 2. The message is at the top of the page. After "Request return" on an order further down, it is outside the screen, so the customer doesn't see the API's reason. Please scroll to the message or keep it visible.
>
> Smaller points, your choice:
> - After a refused order all quantities go back to 0, so the customer has to fill in everything again to order fewer.
> - When the session has ended (for example after a restart), the page still says "Signed in as" while every action answers "Sign in first".
>
> The rest works: a wrong password, a staff account, a refused order with both short products, an order with two products, the last return day of each line (keyboard 14 days, laptop 30), a late return, a second request for the same item, and an approved and a rejected return with the next step and the reason. HTML in a reason is shown as text.
>
> Requirements: the pages match CH-3 and my answers as the owner. One mismatch: NFR-2 is Agreed in the SRS but still Deferred in the traceability matrix (its own row and UR-6).
>
> Tests: Red fails on 3 assertions, and Green and the last commit pass with 649 tests. Paths outside the pages folder also get 404 in the running app.
>
> Maintainability: PageHandler is small, and app.js only calls the API.

**keremmozakca, 2026-12-30 08:30: commented**

> @beytullaharslannn, thanks. All four are fixed in the new commit, the two you asked for and the two smaller ones:
>
> 1. **Double click:** "Place order" is disabled until the API answers, and so is each "Request return" button. In the browser, a double click on "Place order" now places one order, and the cable's stock goes from 25 to 23 for 2 cables, not 21.
> 2. **The message:** it stays at the top of the window while the page scrolls (`position: sticky`). After "Request return" on the last order, scrolled 388 px down, the refusal "This item already has a return request" is in view. Screenshot below.
> 3. **Quantities after a refusal:** the products are reloaded to show the current stock, but the typed quantities stay. After ordering 99 keyboards and 1 laptop, the fields still say 99 and 1.
> 4. **Ended session:** a signed-in request that gets 401 signs the page out and says "Your session has ended. Please sign in again." I checked it by restarting the app while signed in: the order wasn't placed, and the sign-in form was shown.
>
> **Traceability:** NFR-2's row and UR-6 now say Agreed and that NFR-2 waits for the staff pages (UI-02), as in the SRS.
>
> The full suite passes locally with the test database (649/649). The pages have no rules of their own, so there is no new unit test. A double click still sends one request only because the page waits for the answer; two separate orders through the API are still two orders, on purpose.
>
> <img width="2200" height="1400" alt="image" src="https://github.com/user-attachments/assets/975a4152-8193-4d9c-8716-b146e8eeff7f" />

**beytullaharslannn, 2026-12-30 08:55: approved**

> Behaviour: I ran 5520afe with a fresh PostgreSQL 17 and tried the fixes in a browser. A double click on "Place order" places one order (cable stock 25 to 23 for 2). Two clicks on "Request return" save one return. The API's answer stays in view when the page is scrolled down. The quantities stay after a refused order, and I could change them and order again. After a restart of the app, the page says that the session has ended and shows the sign-in form.
>
> Requirements: NFR-2 is now Agreed in the traceability matrix too, as in the SRS.
>
> Tests: CI is green on 5520afe with 649 tests. The fixes are only in the page, so I checked them by hand.
>
> Maintainability: both buttons use the same `once` function, and the comments say why.

## #70 UI-02: Staff pages

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/70) · by GKB-Ninja · opened 2026-12-30 16:23 · merged 2026-12-30 18:37 by beytullaharslannn

> ## Card
>
> Closes #43 UI-02
>
> ### Requirement IDs
> - UR-8, change [CH-3](https://github.com/GKB-Ninja/TechOne/blob/main/docs/change-log.md): staff can run the store from a page, without an API tool
> - UR-6 and SR-9, SR-11, SR-15, SR-16, SR-17: the staff page uses them; their rules didn't change
> - NFR-2: measured on the staff page and met: Beytullah at most 2:52, Kerem 2:36, limit 5 minutes ([result](https://github.com/GKB-Ninja/TechOne/blob/main/docs/test-report.md#nfr-2-a-new-staff-member-finishes-a-first-return))
> - NFR-4: the API refuses everyone who isn't staff
>
> ## What changed
>
> - **Staff page** at `/staff.html`, in the order the owner gave: returns waiting for a decision, recording a returned item, shipping and delivering orders, changing stock. It only calls the JSON API and decides nothing (architecture note D2), not even who is staff.
> - **D-12 fixed on the customer page:** a wrong password showed no message. The cause was a review fix in PR #69. Both pages now also say when the store doesn't answer.
> - **D-13 fixed on the staff page, from Beytullah's review:** after a session ended, approving or rejecting a return showed the wrong reason.
> - **Refactoring:** both pages load the session, the API calls and the messages from `common.js`. Each page keeps its own session.
> - **Known limits:** staff can't list the orders waiting to be shipped (CR-18) or the approved returns (CR-19), so they work with the order's or return's number.
>
> ## Acceptance criteria
>
> - [x] the app serves pages where staff can sign in, add or subtract a product's stock, mark an order as shipped and delivered by its number, see the returns waiting for a decision, approve or reject a return with a reason, and record an approved return, found by its number, as good, damaged or incomplete, or never received
> - [x] a customer or anonymous user who opens a staff page can't change anything: the API refuses, and the page says so
> - [x] the pages only call the JSON API, and every rule stays in the services
> - [x] when the API refuses a request, the page shows the reason and doesn't show the action as done
> - [x] NFR-2 is measured with at least 2 people who haven't used the staff pages and didn't build them, and the result is in `docs/test-report.md`
> - [x] the staff pages are in `docs/change-log.md`, and the SRS, `scope.md`, traceability and dependency map match
> - [x] a Red–Green–Refactor cycle is recorded in `docs/tdd-log.md`
>
> ## Tests
>
> - [x] Feature card: the Red–Green–Refactor cycle is logged in `docs/tdd-log.md` (Red commit: `28d6d02`)
> - [x] New or changed tests are listed below, including any old test replaced because the behaviour changed
>
> New: `PagesTest` (3 test runs): the running app serves `/` and `/staff.html` with every script and style sheet they name, and the staff page has a part for each staff task in the owner's order. No test was replaced. All 652 tests pass.
>
> **Checked by hand in a browser** (by AI, against the running app and a fresh database; the pages have no automated browser tests):
> - not signed in, a customer account and a wrong password: refused with the reason, and the tasks stay closed
> - stock: add and subtract; more than there is, 0 and a too large number are refused; a double click adds once
> - orders: ship, then deliver; delivering first, shipping twice and an unknown number are refused
> - returns: approve; reject with a reason; a blank reason is refused; good goes back in stock once; damaged and never received close the return without changing the stock; recording before approval or twice is refused
> - HTML in a reason is shown as text; an ended session (also while approving or rejecting, D-13) and an app that doesn't answer are both reported
> - the customer page after the refactoring: sign-in, a refused order with both short products, an order, a second return request refused, sign-out
>
> ## Docs
>
> - [x] Docs touched by this change are updated (SRS, traceability, README, `docs/ci.md`, etc.), or nothing needed updating
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`
>
> > <sub>**Reviewer:** Before approving, please leave at least one comment noting what you checked (`behaviour`, `requirements`, `tests`, or `maintainability`).</sub>

**beytullaharslannn, 2026-12-30 18:02: reviewed, comment only**

> i will check

**beytullaharslannn, 2026-12-30 18:14: asked for changes**

> One change, from my earlier comment. I tested it on f464566, and the page code is the same in 85af263.
>
> Behaviour: when the session has ended (for example after a restart of the app) and staff press "Approve", the page says "The waiting returns couldn't be loaded again: Sign in first" instead of "Your session has ended. Please sign in again." It sounds as if the approval was saved, but it wasn't.
>
> The cause is in staff.js: approveReturn and rejectReturn load the list again after the session has ended, and the second 401 replaces the message. Changing the last line of both should fix it:
>
> if (!answer.sessionEnded) await reloadWaiting();
>
> Requirements: the NFR-2 result is in the test report, and the SRS and the traceability matrix match it.
>
> The rest of my earlier comment still applies: the other staff tasks work, and CI is green on 85af263.

**GKB-Ninja, 2026-12-30 18:28: commented**

> Fixed as you suggested, in approveReturn and rejectReturn. I reproduced it first by restarting the app while signed in. Now both say "Your session has ended. Please sign in again.", nothing is saved, and the return stays in the list. Changing stock and the customer page don't have this problem. It's D-13 in the defect log, and all 652 tests pass.
>
> Your NFR-2 time in the test report is now "at most 2:52, by the app's records", with a note that the stopwatch was stopped late.

**beytullaharslannn, 2026-12-30 18:37: approved**

> Behaviour: I ran fb1770f with a fresh PostgreSQL 17 and tried the fix in a browser. After a restart of the app, both "Approve" and "Reject" say "Your session has ended. Please sign in again.", and the return is still waiting after signing in again. Approving, rejecting and recording a good item still work.
>
> Requirements: the NFR-2 result is in the test report, and the SRS and the traceability matrix match it. D-13 is in the defect log.
>
> Tests: CI is green on fb1770f with 652 tests. The fix is only in the page, so I checked it by hand.
>
> Maintainability: the same one-line check is in both functions.

## #71 RELEASE-01: rollback rehearsal and release docs

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/71) · by beytullaharslannn · opened 2026-12-30 19:47 · merged 2026-12-30 20:21 by keremmozakca

> ## Card
>
> Refs #39 RELEASE-01
>
> ### Requirement IDs
> - none: no requirement or behaviour changes
>
> ## What changed
>
> - **Rollback rehearsal:** a workflow started by hand deploys two releases on one database: older, newer, back to the older one, newer again, then a reset. It fails if a product, order or return changes with the release.
> - **Release docs:** `docs/releases.md` has the versions, how to go back, what happens to the migrations, and the known limitations. The README says how to install a release.
> - **Licences:** `docs/licences.md` lists the libraries, images and tools.
> - **D-09 and D-10** are now known limitations of v1.0.0 (Week 6 notes).
> - The version in `pom.xml` is 1.0.0.
>
> After the merge: tag v0.9.0 and v1.0.0, run the rehearsal, the independent install and the client's try. A second PR records the results.
>
> ## Acceptance criteria
>
> - [ ] releases are tagged on main, at least two so there is a previous version, and each tag is linked to its CI run, its image and the cards it completes
> - [ ] a rollback to the previous release (or recovery from a failed deploy) is rehearsed and recorded, including what happens to database migrations
> - [ ] someone who didn't build the release installs it from the setup guide, and the problems they hit are fixed in the guide
> - [ ] the seed data and the reset procedure work on the release
> - [x] third-party dependencies and their licences are listed
> - [ ] the client role-player tries the release, and their acceptance or feedback is recorded
>
> ## Tests
>
> No Java code or test changed. The rehearsal script was tried locally in parts, with the image of 6722653 as the newer release and 2d2ec13 and dd0deae as the older ones. A stock changed on purpose during the rollback made it fail, as it should.
>
> ## Docs
>
> - [x] Docs touched by this change are updated
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`

**keremmozakca, 2026-12-30 19:56: asked for changes**

> I checked behaviour, requirements, tests and maintainability at eb35a6d.
>
> **Behaviour: I ran the rehearsal.** I ran `scripts/rollback-rehearsal.sh` locally with Docker, on the images CI pushed to GitHub Container Registry. Pulling them needs no sign-in, so the independent install can use them too.
>
> 1. **v1.0.0's image (6722653) and v0.9.0's (2d2ec13):** all five steps passed, and the run ended with exit 0.
>
>    | Step | Ready after | Migrations in the database | Checked |
>    |---|---|---|---|
>    | 1. Older release, empty database | 22 s | 1, 2, 3, 4, 5, 6, 7, 8 | seed data loaded, a customer placed an order |
>    | 2. Upgrade to the newer release | 4 s | 1, 2, 3, 4, 5, 6, 7, 8 | all data kept; an order was placed, delivered, and its return requested |
>    | 3. **Rollback to the older release** | 3 s | 1, 2, 3, 4, 5, 6, 7, 8 | all data kept, also the return; a customer placed another order |
>    | 4. Newer release again | 2 s | 1, 2, 3, 4, 5, 6, 7, 8 | all data kept; the delivered order can't be shipped again |
>    | 5. Reset (`docker compose down -v`) | 9 s | 1, 2, 3, 4, 5, 6, 7, 8 | only the seed data is there; a customer can order |
>
>    Flyway's message during the rollback: none, because both releases have the same migrations.
>
> 2. **6722653 and dd0deae (SETUP-05, migrations V1 to V4):** a rollback to a release with fewer migrations also kept all the data, the return included. Flyway only warned: `Schema "public" has a version (8) that is newer than the latest available migration (4) !`
>
> **Requirements.** The card's "including what happens to database migrations" is only shown by run 2, because v0.9.0 and v1.0.0 have the same migrations. Please record a run with an older release that has fewer migrations next to the v0.9.0 run, as `docs/releases.md` already explains. dd0deae works, and the table above is from it.
>
> **Please change before the merge:**
> 1. **The database part of going back.** The working agreement's "Release ready" asks that "we know how to roll back, database included". `releases.md` says the database stays and migrations only add things, which is true for V1 to V8. But it has no way back if a release's data has to be undone, for example after a failed or wrong migration in a later release. Please add one short step to "Install a release" or "Go back": take a backup before deploying a new release, and say how to restore it. For example:
>    - back up: `docker compose exec -T db pg_dump -U techone techone > backup.sql`
>    - restore: `docker compose exec -T db psql -U techone techone < backup.sql`, into an empty database
> 2. **`docs/ai-usage.md`.** The box "AI output used in this PR has a row in `docs/ai-usage.md`" is ticked, but the PR doesn't change that file, and it has no row of yours for 2026-12-30. Please add the row, or untick the box if no AI was used.
>
> **Smaller point, your choice:** the README's "Install a release" builds the image from the tag's code (`docker compose up --build`), while "Go back" pulls CI's image of the same commit. A sentence saying that both are the same code would help someone who installs it for the first time.
>
> **Tests.** No Java code changed, and CI is green on eb35a6d. The script fails when a step changes the saved data: it compares products, orders, lines and returns before and after each change of release. It also cleans up after itself, and no container or volume was left after my runs.
>
> **Maintainability.** The workflow has the least permissions it needs (contents and packages read), and makes new passwords for every run, masked in the log. It uses its own Compose project, so it can't touch a normal local database. `licences.md` matches `pom.xml`, the Dockerfile and the workflows. The lines removed from `main` are only intended updates: the "Not in this pipeline yet" section of `ci.md`, the D-09 and D-10 rows, and the version in `pom.xml`.
>
> I'll approve once points 1 and 2 are in.

**beytullaharslannn, 2026-12-30 20:05: commented**

> @keremmozakca, thanks for running the whole rehearsal. Both points are in:
>
> 1. **Database:** `docs/releases.md` now says how to back up before a new release and how to restore. I used `pg_dump --file` with `docker compose cp` instead of `>` and `<`, because Windows PowerShell doesn't support `<`. I tried the commands in PowerShell: a backup made on dd0deae (V1 to V4), then 6722653 (V8), then the restore. The order, the stock and migrations V1 to V4 were back, and dd0deae started and took a new order. Backups are in `.gitignore`, because they hold the password hashes.
> 2. **AI usage:** the row is in e1f9141.
>
> The README now also says that the build from the tag and CI's image are the same code. After the merge I'll run the rehearsal in GitHub Actions with v0.9.0 and with dd0deae, and record both in the second PR.

**keremmozakca, 2026-12-30 20:20: approved**

> Approved. I checked the fixes at 138c776 against my review (behaviour, requirements, maintainability):
>
> - **Back up and restore:** I ran the commands from `docs/releases.md` as written, with the CI images:
>   1. On dd0deae (migrations V1 to V4), a customer placed an order. Then the backup: `pg_dump` and `docker compose cp`, 16 KB.
>   2. Upgrade to 6722653: another order, and migrations V1 to V8.
>   3. The restore: `stop app`, `cp`, `dropdb`, `createdb`, `pg_restore`, exit 0.
>   4. dd0deae started again: `/health` UP, one order, the cable's stock as before the upgrade, migrations V1 to V4. A new order worked.
>
>   `docker compose cp` instead of `>` and `<` is the right choice for PowerShell, and `*.dump` in `.gitignore` keeps the password hashes out of Git.
> - **AI usage:** the row is in e1f9141.
> - **README:** it now says that the build from the tag and CI's image are the same code, and links the backup step.
> - **Lines removed from `main`:** they are the same intended updates as in my first review. The fixes only add lines.
> - CI is green on 138c776.
>
> The tags, the rehearsal runs in GitHub Actions (with v0.9.0 and with dd0deae), the independent install and the client's try come in the second PR, as the description says, so `Refs #39` is right.

## #72 RELEASE-01: rehearsal results, independent install and client acceptance

[Pull request](https://github.com/GKB-Ninja/TechOne/pull/72) · by beytullaharslannn · opened 2026-12-30 21:07 · merged 2026-12-30 21:22 by keremmozakca

> ## Card
>
> Closes #39 RELEASE-01
>
> ### Requirement IDs
> - none: no requirement or behaviour changes
>
> ## What changed
>
> - **Releases:** `v0.9.0` and `v1.0.0` are tagged, each with its CI run, image and cards in `docs/releases.md`.
> - **Rollback:** both rehearsal runs passed ([v0.9.0](https://github.com/GKB-Ninja/TechOne/actions/runs/52802464286), [dd0deae, with fewer migrations](https://github.com/GKB-Ninja/TechOne/actions/runs/52802485446)). The results are recorded, and R-04 is closed.
> - **Independent install:** the README now fixes the problems from Kerem's report: a folder with its own name, stopping another copy first, `.env` first, and Git's message. It also says how to replace an installed release and keep its data.
> - **Client:** the owner's acceptance is in the client log.
> - **D-14 (new):** on a very slow disk the app can stop on the first start. It is a known limitation, and the README says to run the command again.
>
> ## Acceptance criteria
>
> - [x] releases are tagged on main, at least two so there is a previous version, and each tag is linked to its CI run, its image and the cards it completes
> - [x] a rollback to the previous release (or recovery from a failed deploy) is rehearsed and recorded, including what happens to database migrations
> - [x] someone who didn't build the release installs it from the setup guide, and the problems they hit are fixed in the guide
> - [x] the seed data and the reset procedure work on the release
> - [x] third-party dependencies and their licences are listed
> - [x] the client role-player tries the release, and their acceptance or feedback is recorded
>
> ## Tests
>
> Only docs changed. The new install steps were tried in a fresh folder: the release got its own empty database. That try used CI's image of 6722653, not the image of v1.0.0 (a4275c6). The app code is the same: PR #71 only changed docs, scripts, a workflow, `.gitignore` and the version in `pom.xml`. The first start hit D-14, and the second one worked.
>
> ## Docs
>
> - [x] Docs touched by this change are updated
> - [x] AI output used in this PR has a row in `docs/ai-usage.md`

**keremmozakca, 2026-12-30 21:12: asked for changes**

> Reviewed at 036b2c6 (one commit on a4275c6, which is `main` and `v1.0.0`).
>
> **What I checked**
>
> - **Behaviour of the new install steps:** I gave the same `docker-compose.yml` and `.env` to three folders. `TechOne` and `x/TechOne` both became project `techone` with volume `techone_db-data`, so they share one database. `TechOne-v1.0.0` became `techone-v100` with `techone-v100_db-data`, its own database. The README's new folder name fixes the problem from my install, and the reason it gives is correct.
> - **D-14's root cause:** I started `postgres:17` on an empty volume and polled both checks every few tenths of a second. The socket check (`pg_isready -U … -d …`, as in our health check) said ready while the temporary first-start server was running and TCP still refused. After the restart, TCP answered. So the cause in the defect row is right.
> - **Evidence links:**
>   - CI run #240 (52801482121) is the `main` run of a4275c6 and passed.
>   - Both rehearsal runs (52802464286, 52802485446) are workflow_dispatch runs on a4275c6 and passed.
>   - The owner's quote in the client log matches card comment 8229468434 word for word.
>   - The independent-install link goes to my report (8229583195), and the 10 minutes, the 2 min 20 s and the three problems match it.
> - **Requirements and criteria:** none of the six criteria is ticked without evidence in the PR or the linked docs. UI-02 (#43) is closed, as the dependency map says.
> - **Lost lines on `main`:** every replaced line is an intended update (release row, rehearsal results, R-01, R-04 moved and closed, dependency map, `client.md` version), except the one in point 2 below.
>
> **Please change before merging**
>
> 1. **R-07 is still open.** UI-01 and UI-02 are both merged, before their check dates, and no review found a rule in the page code. The UI-02 row in the review log says R-07 "stays open until UI-02 is merged". Its mitigation also still says "RELEASE-01 waits for UI-02". Since this PR updates the risks and adds a RELEASE-01 row to the review log, please close R-07 here, move its row to the end, and name it in that row.
> 2. **`client.md`, "Played by":** the edit dropped the "and" before "the change request during RETURN-06" without putting a comma there. It now reads "the review of the SRS in REQUIREMENTS-04 the change request during RETURN-06 and the try-out of v1.0.0". Please make it "…in REQUIREMENTS-04, the change request during RETURN-06 and the try-out of v1.0.0".
> 3. **AI usage:** the box "AI output used in this PR has a row in `docs/ai-usage.md`" is ticked, but this PR doesn't touch that file. Your 2026-12-30 row only names the rollback script, the release and licence docs and the reviews. If AI helped with this PR's texts (README, rehearsal results, D-14, the client record), please add that to your row. If it didn't, please untick the box and say so.
>
> **Not blocking**
>
> 4. **D-14 has a one-line fix:** `pg_isready -h localhost -U $${POSTGRES_USER} -d $${POSTGRES_DB}`. Over TCP the temporary server doesn't answer, as my test above shows, so Compose would wait for the real one. I'm fine with keeping it a known limitation of v1.0.0, because the tag can't change. Could you write the fix in the row's "Fix" cell, so whoever makes the next release finds it?
> 5. **Tests section:** the try of the new steps used CI's image of 6722653, not v1.0.0's (a4275c6). The app code is the same (#71 only changed docs, scripts and the version in `pom.xml`). Could you say that in the PR text, so nobody thinks a different release was tried?

**beytullaharslannn, 2026-12-30 21:18: commented**

> @keremmozakca, thanks, all five points are in:
>
> 1. **R-07** is closed, its row is at the end, and the review log's RELEASE-01 row names it.
> 2. **`client.md`:** the comma is back.
> 3. **AI usage:** my 2026-12-30 row now also names the install docs, D-14 and the client record.
> 4. **D-14:** the row has your one-line fix for the next release.
> 5. **Tests section:** it now says which image was tried and why the app code is the same.

**GKB-Ninja, 2026-12-30 21:20: commented**

> I reviewed the client acceptance entry in docs/client-log.md and confirm that it accurately reflects my original feedback and decision on RELEASE-01 (#39). My acceptance of v1.0.0 without conditions has been recorded correctly. Approved.

**keremmozakca, 2026-12-30 21:21: approved**

> Approved at eb700cd.
>
> **What I checked**
>
> I checked each of the five points from my review in eb700cd:
>
> 1. **R-07** is closed with the right reason: both pages were merged before their check dates, and no review found a rule in the page code. Its row moved to the end, and the RELEASE-01 row in the review log names it. Its mitigation now reads "would have delayed", in the past.
> 2. **`client.md`:** the comma is back, so "Played by" reads correctly.
> 3. **AI usage:** your 2026-12-30 row now names the install docs, D-14 and the client record.
> 4. **D-14:** the "Fix" cell gives the `pg_isready -h localhost` health check for the next release, and why it works.
> 5. **Tests section:** it now says the try used 6722653's image, and why the app code is the same as in v1.0.0.
>
> I also re-checked the following:
>
> - **Criteria:** the six criteria are still backed by the evidence I checked at 036b2c6. That evidence is the install steps in three folders, D-14 reproduced on `postgres:17`, CI run #240, both rehearsal runs on a4275c6, the owner's quote and my install report.
> - **Lost lines on `main`:** 14 lines are replaced, and each one is an intended update. Those are the release row, the rehearsal results, R-01, R-04 and R-07 closed and moved, the dependency map, the `client.md` version and "Played by", and your AI usage row.
> - **CI:** the build and test checks on eb700cd passed.
>
> Only docs change, so no code or tests to review.
