# Final report

Card: [REPORT-02 (#33)](https://github.com/GKB-Ninja/TechOne/issues/33). Version 1, 2027-01-01.

| | |
|---|---|
| Project | TechOne, for the topic "Online Technology Store" (assignment section 13) |
| Team | Beytullah Arslan (240315007), Gökhan Koray Bülbül (240315006), Kerem Özakça (220315059) |
| Method | Kanban, with practices from XP |
| Project time | 24 November 2026 to 1 January 2027 |
| Built with | Java 21 without a web framework, PostgreSQL 17, plain HTML, CSS and JavaScript. Tested with JUnit 5, built with Maven, delivered with Docker and GitHub Actions |
| **Release to grade** | **tag [`v1.0.0`](https://github.com/GKB-Ninja/TechOne/tree/v1.0.0), commit [a4275c6](https://github.com/GKB-Ninja/TechOne/commit/a4275c653c18e75318bcb5c2e07cc15df4be5530)** |
| Documents | the latest version on `main`. After the release only documents changed |
| All evidence | [evidence index](evidence-index.md) |
| Try it | [install a release](../README.md#install-a-release), then the [quick-start guide](quick-start.md) |

Times are Turkey time (UTC+3). The figures were counted from GitHub's data on 1 January 2027, before this report was merged. The [export](evidence/export-2027-01-01/README.md) has a copy of that data.

## 1. Summary

TechOne is a small online store for a technology retailer. A customer orders within the available stock, follows the order until it is delivered, and asks to return an item. Staff decide the return and put a good item back in stock. Release `v1.0.0` does this whole workflow, in the browser and through a JSON API. The client is simulated: we took turns playing the store's owner.

| Question | Answer |
|---|---|
| Is the scope delivered? | Yes, all six core capabilities. The simulated owner accepted `v1.0.0` without conditions |
| Do the rules hold? | 652 test runs pass, with 96.8 % line coverage. Two orders raced for the last unit 100 times, and it was never sold twice |
| Were the tests written first? | 42 recorded Red–Green–Refactor cycles, at least one for each of the 13 Feature cards and from every member |
| Are the non-functional requirements met? | All four, under the conditions in the SRS |
| Did requirements change? | Three changes after the baseline. Two of them replaced behaviour that was already built |
| Can someone else run it? | Kerem, who didn't build the release, installed it in 10 minutes. Going back to an older version was rehearsed twice and kept all data |

**What stands out.** Reviews found 10 of our 13 defects, no CI run on `main` ever failed, and the median wait for a review fell from 27.3 hours to 1.1.

**Where to find what the rubric asks for:**

| Category (assignment section 12) | Weight | Sections | Main evidence |
|---|---|---|---|
| Method and process management | 25 % | [3](#3-how-we-worked-kanban), [15](#15-process-learning) | [board](https://github.com/users/GKB-Ninja/projects/1), [working agreement](working-agreement.md), [weekly notes](weekly-notes.md), [client log](client-log.md) |
| TDD and testing | 25 % | [7](#7-testing-outcomes) | [TDD log](tdd-log.md), [test report](test-report.md) |
| Requirements engineering and modelling | 15 % | [4](#4-requirements-and-models), [5](#5-requirement-changes) | [SRS](srs.md), [change log](change-log.md), [traceability matrix](traceability.md), [architecture note](design/architecture-note.md) |
| Continuous integration | 15 % | [8](#8-continuous-integration) | [pipeline](../.github/workflows/ci.yml), [run history](https://github.com/GKB-Ninja/TechOne/actions), [CI evidence log](ci.md#ci-evidence-log) |
| Git collaboration and reviews | 10 % | [9](#9-git-reviews-and-contributions) | [pull requests](https://github.com/GKB-Ninja/TechOne/pulls?q=is%3Apr) |
| Reproducible delivery and operation | 5 % | [10](#10-delivery-and-operation) | [releases](releases.md) |
| Product behaviour and client acceptance | 5 % | [2](#2-product-scope), [12](#12-client-acceptance-and-usability) | [test report](test-report.md#acceptance-scenarios), [client log](client-log.md#try-out-of-v100-during-release-01) |

## 2. Product scope

**The problem.** The simulated client is a small retailer with about 40 products and three staff. Its stock is in a spreadsheet and its returns have no written rule. So it once sold its last 27-inch monitor twice, at the counter and by phone, and two customers with the same case can get different answers ([client profile](client.md)). The stakeholders are the owner, who sets the rules but doesn't use the app, the staff who operate it, and the customers. When they disagree about a store rule, the owner decides.

**The solution** is one workflow, from the order to the restock:

| # | Core capability | What works in `v1.0.0` | Cards |
|---|---|---|---|
| 1 | Product catalogue | name, category, price and stock; sold-out products are marked | CATALOG-01 |
| 2 | Inventory | staff add what arrived and subtract what was sold at the counter; stock never goes below zero | INVENTORY-01 |
| 3 | Orders within stock | several products in one order, all or nothing; a refused order names every short product; no order step can be skipped | ORDER-01, ORDER-02, ORDER-03, UI-01 |
| 4 | Return requests | until the end of day 14, or day 30 for a laptop; one request per item | RETURN-01, RETURN-06 |
| 5 | Decision and restock | only staff decide, and a rejection needs a reason; a good item goes back in stock exactly once, a damaged one never | RETURN-03, RETURN-04 |
| 6 | Return tracking | every change is saved with its time and user; customers see the status and what to do next | RETURN-05, UI-01 |

Accounts with two roles (USER-01), a customer page (UI-01) and a staff page (UI-02) support them.

**Left for later**, with the reasons in [scope.md](scope.md#deferred-features): order cancellation, refunds, returning part of an order line, a reason written by the customer, staff ordering for a phone customer, and three lists for staff and the owner (CR-18 to CR-20).

**Out of scope:** real payment, marketplaces and warranty repair, as the topic says; also real couriers, real customer data, self-registration, notifications and a public launch. Payment and delivery are simulated. The [scope](scope.md#feasibility) also checks whether all this was feasible.

## 3. How we worked: Kanban

Kanban is the method the course offers a team of three, and its flow measures show where work waits. Inside it we used practices from XP: TDD, continuous integration, and small changes that another member reviews. There are no fixed roles: each of us did requirements work, tests, code and reviews.

### Our rules

The [working agreement](working-agreement.md) has all of them, with a dated list of changes. The main ones:

| | Rule |
|---|---|
| Work item | a card (a GitHub issue) of about 1–2 days of work, with acceptance criteria. A Feature is something a customer or staff member can see; everything else is a Task |
| Workflow | starts in Backlog, then Ready, In Progress and Review, and ends in Done |
| Into Ready | the card has criteria, is small enough, and every card that blocks it is Done |
| Into Review | the pull request is open and CI is green |
| Into Done | the Definition of Done is met: criteria ticked, tests passing, reviewed, merged, CI green on `main`, documents updated. Done doesn't mean released: [release readiness](working-agreement.md#release-ready) has its own list |
| WIP limits | Ready 5, In Progress 3 with one card per person, Review 2 |
| Blocked work | stays out of Ready until its blockers are Done ([dependency map](dependency-map.md)). A card that gets stuck later keeps its column and gets the `blocked` label and a comment |
| Cycle time | from the day a card enters In Progress to the day it enters Done, in calendar days; a card finished on the same day counts as 0 |

**The WIP limits held.** In 202 card moves no column stayed over its limit.

### What the flow looked like

![Cards in each column at the end of each day, from 24 November to 30 December. In Progress and Review stay small, and Done grows to 30 of the 31 cards](images/report-flow-by-day.png)

| Check on | Throughput: cards done since the last check | Average cycle time | WIP at the check | Age of the oldest card in progress |
|---|---|---|---|---|
| 1 December | 3 | 1.7 days | 1 | 5 days |
| 8 December | 3 | 9.0 days | 2 | 6 days |
| 15 December | 4 | 6.8 days | 2 | 6 days |
| 22 December | 5 | 1.4 days | 3 | 2 days |
| 29 December | 10 | 3.3 days | 2 | 0 days |

The average of 8 December includes two setup cards that stayed open until their last criterion was met.

All 31 cards are Done: after the check of 29 December, five were finished on 30 December and the last one, this report, on 1 January. Almost two thirds took 2 days or less, the size we aim for, and the median is 2 days. Each step left something usable: the catalogue on 12 December, ordering on 17 December, the whole workflow through the API in `v0.9.0`, and the browser pages in `v1.0.0`.

### Two bottlenecks and what we did

**Requirements waited in Ready while design waited in Review (week 3).** On 8 December SCOPE-01 had been in Ready for 7 days, and CATALOG-01 and DESIGN-01 were 6 days old.

- *Action:* every decision got an owner, SCOPE-01 was pulled next, and the open review of DESIGN-01 came before new code ([Week 3 notes](weekly-notes.md#week-3-2026-12-08)).
- *Result:* DESIGN-01 and SCOPE-01 were Done within 5 days, and the first interview followed on 15 December.

**Three pulled cards filled In Progress, so the critical path had to wait (week 5).**

- *Action:* on 27 December we put the critical path first and used the [fallback we had agreed on 15 December](scope.md#if-we-run-out-of-time): the browser pages moved to the end.
- *Result:* the next six cards took 0 or 1 day each, ten cards were finished by the next check, and the pages still made it into `v1.0.0`.

### Four process improvements, with numbers from before and after

| What we saw | Change | Before | After |
|---|---|---|---|
| **Approvals didn't say what was checked** | 8 December: an approval only counts with a comment on what was checked | 1 of 5 merged pull requests had one | 31 of 31. Since then reviewers have asked for changes in 17 pull requests; before, in one |
| **Reviews took long** | 15 December: reviews within one working day | median wait 27.3 hours (12 pull requests) | median wait 1.1 hours (25 pull requests) |
| **Small edits looked like rewrites** because of Windows line endings | 16 December: Git stores one kind of line ending and CI rejects the other (SETUP-04, proven in exercise D-03) | one new table row changed 21 lines (PR #23) | the same file never lost more than 2 lines in a pull request |
| **Cards moved to Ready while a blocker was open** | 29 December: whoever moves a card first checks its "Blocked by" list | 5 cards on two occasions | 4 of 4 cards moved after their blockers were Done |

![Hours until the first review of each merged pull request. Before 15 December the median was 27.3 hours, after it 1.1 hours](images/report-review-wait.png)

The effect came at once: in the first week after the decision the median was 1.6 hours.

### Weekly checks and risks

- **Weekly checks.** The team met every Tuesday from 1 December, five times in all. We looked at the flow numbers, the problems and whether the last decisions worked, and decided what to change ([weekly notes](weekly-notes.md)). Where we broke one of our own rules, the notes say so and what we changed.
- **Between the checks** we stayed in touch in the team's WhatsApp group, and wrote what we decided on the cards and in the notes.
- **Risks.** The [register](risks.md) has eight, each with an owner, a mitigation and a date to check it. The biggest, that the work wouldn't fit in the time (R-01), was met with the fallback above. All eight are closed.

## 4. Requirements and models

### How we found the requirements

We used an interview and a walkthrough of the running app, and added written questions, scenarios and a review of the SRS. The [client log](client-log.md) has all nine client sessions. Each of us played the owner at least twice.

| Date | Session | Owner played by | What came out of it |
|---|---|---|---|
| 15 December | [First interview](client-log.md#session-1-first-interview), 12 questions | Kerem | ten assumptions confirmed and one changed; the priorities; 8 requirement candidates |
| 16 December | [Question during ORDER-01](client-log.md#question-during-order-01-can-staff-order) | Kerem | staff can't order. Confirmed on 19 December, when Gökhan played the owner |
| 19 December | [Walkthrough of the running app](client-log.md#session-2-prototype-walkthrough), 10 questions | Gökhan | no exceptions to the return window; no reason field; a refused order should name its products; 6 candidates |
| 27 December | [Questions on the draft baseline](client-log.md#question-round-during-requirements-02) | Beytullah | priorities and measurement conditions agreed; staff add or subtract stock |
| 29 December | [Question during RETURN-03](client-log.md#question-during-return-03-when-do-staff-reject-a-return) | Gökhan | staff reject a request only when the customer says it was a mistake |
| 29 December | [Review of the SRS](srs-review.md) | Gökhan | seven issues, all handled; three lists deferred |
| 29 December | [Change request during RETURN-06](client-log.md#change-request-during-return-06-a-longer-return-window-for-laptops) | Gökhan | 30 days for a laptop (change CH-1) |
| 30 December | [Questions during UI-01](client-log.md#questions-during-ui-01-cr-12-and-the-browser-pages) | Beytullah | a refused order names every short product (CH-2), and the browser pages come back (CH-3) |
| 30 December | [Try-out of `v1.0.0`](client-log.md#try-out-of-v100-during-release-01) | Gökhan | accepted without conditions |

### A conflict we resolved

INVENTORY-01 first said that staff *set* a product's stock to a new total. In the review of PR #53 Gökhan, as the owner, corrected the record: at the counter staff *subtract* what was sold. That showed a mistake in the requirement. Say the stock is 2. Staff sell one at the counter, and before they type the new total, a customer orders the other one. Staff type 1, nothing is left on the shelf, and the next order sells an item the store doesn't have.

We changed the requirement before it was built (conflict K-2): staff add or subtract an amount, in one step that can't take the stock below zero. `StockChangeDatabaseTest` now runs a counter sale and an order for the last unit at the same moment, 100 times. The other five conflicts are in the [SRS](srs.md#conflicts-ambiguities-and-how-they-were-resolved).

### What the SRS holds

The [SRS](srs.md) has 8 user requirements, 18 system requirements, 4 measurable non-functional requirements and 6 organisational ones. Each has its classification, source, rationale, priority, dependencies, status, version and verification. Two forms, a decision table and three [scenarios](scenarios.md) cover the rules with many conditions. The reviewed version is tagged `requirements-baseline-1`.

### One requirement, from its source to the release

| Step | For the return window (SR-13) |
|---|---|
| Source | the owner in session 1 (S1-6): "Fourteen days, and the day it arrives doesn't count." For laptops, the [change request](client-log.md#change-request-during-return-06-a-longer-return-window-for-laptops) of 29 December |
| Current statement | [SR-13](srs.md#returns), version 2: until midnight at the end of day 14, or day 30 for a laptop, in store time |
| All its conditions | form FS-1 and [decision table DT-1](srs.md#dt-1-return-eligibility-sr-13-fs-1) |
| Code | [`ReturnEligibility`](../src/main/java/com/techone/returns/ReturnEligibility.java) is the decision table, [`ReturnPolicy`](../src/main/java/com/techone/returns/ReturnPolicy.java) has the number of days |
| Unit tests | `ReturnWindowTest`, `LaptopWindowTest`, `ReturnEligibilityTest`, `OneRequestPerLineTest` |
| Acceptance tests | AT-4 and AT-7 in `MainWorkflowTest` |
| Pull requests | [#57](https://github.com/GKB-Ninja/TechOne/pull/57) (14 days), [#66](https://github.com/GKB-Ninja/TechOne/pull/66) (30 days for a laptop) |
| Release | `v0.9.0` has the 14 days, `v1.0.0` also the laptop rule |

The [traceability matrix](traceability.md) has the same chain for every requirement.

### Models

The [architecture note](design/architecture-note.md) has six diagrams: use case, class, two sequences, the states of a return, and an overview. Each one names the requirements it explains. They changed with the design:

- The sequence for requesting a return now checks in the order of the decision table, and answers 404 or 409. The first version checked for an earlier request first.
- The sequence for placing an order now pays before the commit, because a review showed that a failed payment left the stock taken (D-08).
- The class diagram lost fields that the code never needed. Who decided a return, and why, moved to its history. The laptop change added `ReturnPolicy`.
- The overview shows the delivery gateway as not built: staff send the delivery service's message instead.

On 31 December all six were compared with the code of `v1.0.0` once more. The differences that are left are small, and the [note explains them](design/architecture-note.md#check-against-v100).

## 5. Requirement changes

Before the baseline, requirements changed with the cards. After it, every change went through the [change log](change-log.md), with its impact and the owner's decision.

| Change, asked for on | What changed, and why | Requirements | Built in |
|---|---|---|---|
| **CH-1**, 29 December | A laptop can be returned for 30 days instead of 14. "A laptop is the most expensive thing I sell, and customers can't try it before they buy it online." This is the topic's change challenge | UR-5, UR-7, SR-13, SR-14, form FS-1 and decision table DT-1 | RETURN-06, [PR #66](https://github.com/GKB-Ninja/TechOne/pull/66) |
| **CH-2**, 30 December | A refused order names every short product and how many are left. It gave only the number of the first one, which the owner had noticed in the walkthrough on 19 December | SR-7 | UI-01, [PR #68](https://github.com/GKB-Ninja/TechOne/pull/68) |
| **CH-3**, 30 December | The browser pages, deferred on 27 December, came back | UR-8 | UI-01 and UI-02, [PR #69](https://github.com/GKB-Ninja/TechOne/pull/69), [PR #70](https://github.com/GKB-Ninja/TechOne/pull/70) |

CH-1 and CH-2 changed rules that were already implemented. Here is CH-1 through its tests ([all details](change-log.md#ch-1-in-detail)):

1. **Original criterion** (RETURN-01): for an order delivered on 1 March, a request at 23:59 on 15 March is accepted and one at 00:00 on 16 March is refused.
2. **Approved change:** for a laptop the last day is 31 March. Each line of an order has its own last day, because an order can mix categories.
3. **Tests:** `LaptopWindowTest` and acceptance test AT-7 are new. One test was replaced on purpose, `OrderHandlerTest.deliveredOrderGivesItsLastReturnDay`: it expected one last day for the whole order, which no longer exists. The 14-day tests stayed as they were, for the other categories.
4. **Implementation:** `ReturnPolicy` gives the days for a category. Both steps started with a failing run ([5 failures](https://github.com/GKB-Ninja/TechOne/actions/runs/52647832000), then [3](https://github.com/GKB-Ninja/TechOne/actions/runs/52649609556)).
5. **Regression:** the [full run](https://github.com/GKB-Ninja/TechOne/actions/runs/52650738645) passed with 633 tests.

## 6. Important decisions

The [architecture note](design/architecture-note.md#decisions) has eleven technical decisions with their trade-offs. These shaped the product most:

| Decision | What it gives us | What it costs |
|---|---|---|
| **The database guards the stock** (D1). One UPDATE takes the units only if enough are left | two orders for the last unit can't both succeed, because the database decides and not the app | the rule can only be tested on a real database, so CI got one |
| **All rules are in the services** (D2). Pages and HTTP handlers decide nothing | the rules are tested without a server, and the pages could be deferred and brought back without touching a rule | more classes |
| **What belongs together is one transaction** (D10, D11). An order takes stock, is saved and is paid; a return changes its status, history and stock | an error leaves nothing half done, so a customer can safely try again | a real payment can't be rolled back with the database, so it would need its own step |
| **The time comes from outside** (D3), through an injected clock | tests can stand at 23:59 on day 14 or at 00:00 on day 31 | every service that needs the time takes a clock |
| **The laptop rule is code, not a setting** (D4) | changing a return window goes through a change request, a review and tests | the owner can't change it without a new release |
| **No web framework:** Java's built-in HTTP server | only three libraries in the app (Flyway, the PostgreSQL driver and Gson) | one request is handled at a time, and routing and errors are our own code |
| **Rules before pages** (scope, 15 and 27 December) | the part the owner cares about most was finished first | the pages came last, on 30 December |

## 7. Testing outcomes

### Test-driven development

The [TDD log](tdd-log.md) has 42 cycles. Each names the requirement, the test, the Red commit with its failure, why that failure shows the missing behaviour, the Green commit, and the Refactor commit or why none was needed.

| Member | Cycles | Rules |
|---|---|---|
| Kerem | 23 | sign-in and roles, ordering within stock, the last unit, return requests, the laptop window, the refused order |
| Beytullah | 12 | catalogue, order steps and payment, return statuses and history, staff decisions |
| Gökhan | 7 | changing stock, recording a returned item, the staff page |

One cycle from each member:

| | Beytullah: ORDER-03 | Gökhan: RETURN-04 | Kerem: RETURN-06 |
|---|---|---|---|
| Rule | an order that can't be paid leaves nothing behind | a good item goes back in stock, once | a laptop can be returned until day 30 |
| Test | `OrderServiceTest`, `failedPaidStepLeavesNothingBehind` | `ReturnStepsDatabaseTest`, with 8 staff recording one return at the same moment | `LaptopWindowTest`, at 23:59 on day 30 and 00:00 on day 31 |
| Red | [3a4e8e7](https://github.com/GKB-Ninja/TechOne/commit/3a4e8e75337b2f5917de18e69f46ef62f9651c24), [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52347434787): 1 of 65 failed, `expected: <5> but was: <2>` | [2f97f54](https://github.com/GKB-Ninja/TechOne/commit/2f97f5407e6cfef87a0cfd8705f1532870e0c5c9), [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52526800226): 127 of 590 failed, `expected: <4> but was: <3>` | [40c2140](https://github.com/GKB-Ninja/TechOne/commit/40c2140cc7dbc023fb17c5e526b53da29dcba293), [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52647832000): 5 of 631 failed, "The return window ended on 2027-03-15" |
| Why it shows missing behaviour | everything else passed; the failed order for 3 kept the stock it had taken | the return became Restocked, but the saved stock didn't change | everything else passed; the laptop still had the 14 days |
| Green | [6f035f3](https://github.com/GKB-Ninja/TechOne/commit/6f035f3715e6fd7b457cc698ca1c324a826b40f5), [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52348028825) | [33087eb](https://github.com/GKB-Ninja/TechOne/commit/33087eb4fd69378f7dbd33b55a14f89edec6030d), [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52528170019) | [fafc433](https://github.com/GKB-Ninja/TechOne/commit/fafc43307c10fa3446ff831c234463628cbf6f6b), [run](https://github.com/GKB-Ninja/TechOne/actions/runs/52648458939) |
| Refactor | none: one transaction instead of two made the method shorter | [e7575d0](https://github.com/GKB-Ninja/TechOne/commit/e7575d01f5f5b406c34933db30fe3e8a55f5b3d8): two tests now share the code that starts things at the same moment | in the next cycle, [1423f19](https://github.com/GKB-Ninja/TechOne/commit/1423f19f237dc13c3ed960273b31b5247aeb75d8): the old 14-day method is gone |

**Checked in Git and CI:** in all 42 cycles the Red commit is older than the Green one and has the same author. In 41 of them CI failed on the Red commit and passed on the Green one. The first cycle was committed before its pull request was opened, so its output is saved in the log. 13 cycles have a Refactor commit; for the others the log says why none was needed.

### Test levels and coverage

| Level | Test runs | What it checks |
|---|---|---|
| Unit and handler tests | 229 | each rule with its boundaries, invalid input, roles and status steps, without a database |
| Integration tests, 7 classes | 404 | the real SQL, constraints and transactions on PostgreSQL 17 |
| Acceptance tests, 3 classes | 19 | the whole running app: seven scenarios from order to restock, access to every staff-only address, and both pages |

All 652 pass on the release commit ([run #240](https://github.com/GKB-Ninja/TechOne/actions/runs/52801482121)). They come from 211 test methods. 375 of the runs are repeats of six race tests, because a race shows up only now and then.

**Coverage** of the release is 96.8 % of lines (948 of 979), and 84.3 % of branches in a local run of the same tests (225 of 267). Every Java class counts except `App`, which only wires the parts together at start-up ([why](ci.md#coverage)). The database classes count as well: ORDER-02 wrote integration tests for them instead of leaving them out. The JavaScript of the pages isn't measured.

### Do the tests notice a fault?

We put faults into separate copies of the code, or into a Red commit, and looked at what failed:

| Fault | Result |
|---|---|
| A quantity of 0 is allowed ([D-07](defect-log.md), a labelled exercise with saved output) | 2 of 50 tests failed, one for the rule and one for the HTTP answer. After the repair all 50 passed |
| An order doesn't check the stock (ORDER-02's Red commit takes the check out) | all 100 races failed |
| A stock change reads the stock and writes back a new total | 78 of 129 test runs failed |
| Recording a return doesn't check its old status | 125 of 155 failed: all 8 staff could restock the same item |
| A 15-day window; a good item that isn't restocked; a wrong reason; a waiting list open to everyone; weak password hashes | each one was caught by the [acceptance tests](test-report.md#acceptance-scenarios). The last two passed all 608 older tests, so these new tests closed a real gap |

### Non-functional checks

| Requirement | Threshold | Result |
|---|---|---|
| NFR-1 response time | 20 customers at once; 95 % of requests within 2 seconds; no 5xx error | **met:** 52,696 requests, the slowest took 0.39 seconds, no 5xx error |
| NFR-2 usability | a new staff member finishes a first return within 5 minutes, without help | **met:** at most 2:52 and 2:36 |
| NFR-3 no oversell | 0 failures in 100 races for the last unit | **met:** 0 of 100, again on every pull request |
| NFR-4 security | strong password hashes; every staff-only address refuses others; no password in the repository | **met:** 600,000 iterations with a 16-byte salt, 8 of 8 addresses, none found |

The [test report](test-report.md#non-functional-requirements) has the conditions and all numbers.

## 8. Continuous integration

Every pull request and every merge runs the [same pipeline](../.github/workflows/ci.yml):

1. **Build and test** compiles the code and runs all tests with a PostgreSQL database of its own. It publishes the results also when tests fail, reports the coverage, and rejects Windows line endings.
2. **Build image** starts only after step 1 passed. On `main` it stores the Docker image under the commit's hash.
3. **Deploy to test** starts only on `main` and only after step 2 passed. It starts that image with an empty database, waits for `/health`, and shows the logs either way.

**The gates are reliable.** The repository's rules stop a merge unless **Build and test** is green on the up-to-date branch and another member has approved, and nobody can bypass them. Two labelled exercises showed that they work: a failing test (D-01) and a file with the wrong line endings (D-03). A run also fails if no tests are found or if the test database is missing, so green always means that everything ran.

**Run history.** CI ran in every project week, from 28 November to 30 December:

| Started by | Runs | Passed | Failed |
|---|---|---|---|
| Pull requests | 207 | 161 | 46 |
| Merges to `main`, all but the first two, which came before the pipeline | 35 | 35 | 0 |
| Hand (response time, two rollback rehearsals) | 3 | 3 | 0 |

Of the 46 failures, 42 are the Red steps of TDD, 2 are the exercises and 2 are real. All 46 have a row with cause and fix in the [CI evidence log](ci.md#ci-evidence-log).

**The real failure (D-06).** On 20 December **Build image** couldn't download a library from Maven Central. The next run passed, so it looked like a one-off. A day later it failed again, with "429 Too Many Requests". The cause: every image build downloaded all libraries again. Since PR #54 the build reuses its earlier layers. The download step says `CACHED` in [run #107](https://github.com/GKB-Ninja/TechOne/actions/runs/52167723257), and no image build has failed since.

## 9. Git, reviews and contributions

### How changes reach `main`

Each card gets its own short branch and pull request, both named after the card. The branches are merged with a merge commit and kept, so every Red commit can still be opened. 37 pull requests were merged. Two more were exercises and were closed on purpose.

Another member approved every merged pull request. In 18 of the 37 the reviewer asked for changes first. One find from each of us:

- **Gökhan, [PR #41](https://github.com/GKB-Ninja/TechOne/pull/41):** the catalogue didn't return product ids, so nobody could have ordered anything (D-02).
- **Beytullah, [PR #51](https://github.com/GKB-Ninja/TechOne/pull/51):** two orders for the same products in opposite order could block each other (D-05). Products are now always taken in the same order.
- **Kerem, [PR #55](https://github.com/GKB-Ninja/TechOne/pull/55):** if the payment step failed, the customer got an error but the order and the stock stayed (D-08). It is one transaction now.

### Who contributed what

The table shows the main contributions and their effect, not the number of commits.

| | Beytullah Arslan | Gökhan Koray Bülbül | Kerem Özakça |
|---|---|---|---|
| **Requirements** | the walkthrough session and the three scenarios (REQUIREMENTS-03); asked the questions in four client sessions and recorded three; played the owner twice | client profile and first interview record (REQUIREMENTS-01); scope, proposal and risks (SCOPE-01); asked the questions in one session; played the owner five times | baseline, SRS, change log and traceability (REQUIREMENTS-02, REQUIREMENTS-04); asked the questions in three client sessions and recorded four; played the owner twice |
| **Tests** | 12 TDD cycles; the fault injection, the defect analysis and its lessons (TEST-02); line coverage in CI, with what it counts (SETUP-04) | 7 TDD cycles; acceptance scenarios AT-1 to AT-6, staff-only check and response time check (TEST-01); race tests for stock and restocking | 23 TDD cycles; the race for the last unit and the integration tests of all four repositories (ORDER-02); the laptop scenario AT-7 |
| **Code** | the catalogue (CATALOG-01); order steps, simulated payment and order history (ORDER-03); return steps, approving and rejecting (RETURN-05, RETURN-03) | adding and subtracting stock without overselling (INVENTORY-01); recording a returned item and restocking it only once (RETURN-04); the staff page (UI-02) | sign-in and roles (USER-01); ordering (ORDER-01); return requests and the laptop window (RETURN-01, RETURN-06); refused orders and the customer page (UI-01) |
| **Design, delivery and process** | the diagrams and first design decisions (DESIGN-01); the working agreement and dependency map (KANBAN-01, KANBAN-02); Docker, image and test deployment (SETUP-03 to SETUP-05); release and rollback rehearsal (RELEASE-01) | the CI pipeline and controlled failure (SETUP-02); the reworked board and rules (KANBAN-03); the weekly notes and the record of rule breaches; contact with the instructor; the final report and evidence index (REPORT-02) | the design of sign-in, sessions and roles (D7 to D9); the test database in CI (ORDER-02); diagram updates for the baseline and the changes; both independent installs, and the README fixes after the first one (SETUP-03) |
| **Found in reviews** | orders that could block each other (D-05), a wrong status for a wrong method (D-10), a misleading message after a session ended (D-13), a wrong stock number (D-15), a double click that ordered twice (D-16) | missing product ids (D-02), no answer when the database is down (D-04), the hidden oversell in "set the stock" (K-2), a fix that only passed by chance (D-06), three diagrams that didn't match the code (PR #62) | stock lost by a failed payment (D-08), wrong addresses that answer 200 (D-09), a misleading error for too much stock (D-11), a rollback rehearsal without older migrations and a missing backup step (PR #71) |
| **An example to look at** | one transaction for an order and its payment, [PR #55](https://github.com/GKB-Ninja/TechOne/pull/55) | a returned item goes back in stock only once, [PR #63](https://github.com/GKB-Ninja/TechOne/pull/63) | a laptop can be returned for 30 days, not 14, [PR #66](https://github.com/GKB-Ninja/TechOne/pull/66) |

SETUP-01, the repository and board access, was done by Beytullah and Gökhan together. We looked at the balance of work at the weekly checks (risk [R-05](risks.md)).

## 10. Delivery and operation

**Release.** A release is a tag on `main`. `v1.0.0` is commit a4275c6, which [run #240](https://github.com/GKB-Ninja/TechOne/actions/runs/52801482121) tested, packaged as `ghcr.io/gkb-ninja/techone:a4275c6…` and deployed to the test environment. So the tag, the tests and the image belong to one source revision. The [release page](releases.md) lists both releases.

**Installed by someone else.** Kerem followed only the README, twice:

| Date | Version | Time | What we improved in the README afterwards |
|---|---|---|---|
| 13 December | `main` at 4ae8d5a | about 42 minutes | it explains `.env`, keeps developer steps apart from the setup, and runs the tests without Java ([PR #45](https://github.com/GKB-Ninja/TechOne/pull/45)) |
| 30 December | `v1.0.0` | 10 minutes | each version gets a folder of its own, so it never meets an old database; `.env` comes first, because stopping needs it too; Git's message is explained ([PR #72](https://github.com/GKB-Ninja/TechOne/pull/72)) |

**Health and logs.** `/health` answers 200 only when the app reaches its database. Every deployment waits up to two minutes for it. Database errors are logged as warnings, and a test checks that no e-mail address or password is in them.

**Going back to an older version** was rehearsed in GitHub Actions on 30 December, on one database ([results](releases.md#results-on-2026-12-30)):

| From `v1.0.0` back to | Database changes between them | Time | Data |
|---|---|---|---|
| `v0.9.0`, the previous release | none | 3 seconds | all kept |
| dd0deae, an older commit | four migrations | 3 seconds | all kept |

**Data compatibility.** Replacing the app doesn't undo a database change. Going back works because our migrations only add things. A migration that removes something would need two releases. The [release page](releases.md#back-up-the-database-first) also has the backup and restore steps.

**Test data** is synthetic and is loaded on the first start. `docker compose down -v` and a new start reset it. The repository holds no password: each installation sets its own in `.env`.

## 11. Defects and what they taught us

The [defect log](defect-log.md) has 13 defects and 3 labelled exercises.

| Found by | Defects |
|---|---|
| Code review | 10 (D-02, D-04, D-05, D-08 to D-11, D-13, D-15, D-16) |
| Trying the product | 2 (D-12, D-14) |
| CI | 1 (D-06) |

Six are logic errors, three are integration problems, two are configuration, one is concurrency and one is a boundary. Nine are fixed. Four minor ones are known limitations ([section 13](#13-unresolved-limitations)).

**The pattern:** the same gap appears in the places next to the one we fixed. `/orders` gave no answer when the database was down. We fixed it there, and on the same day a review found the same gap in `/sign-in` (D-04). Handlers that don't check the whole address or the method are the same kind of gap (D-09, D-10).

**What we changed because of defects:**

| Defect | Lesson | Change |
|---|---|---|
| D-02 | an API must give what the next card needs, not only what the user sees | a **test** expects the product id |
| D-04 | a fix in one place must be checked in every place like it | a new line in the **working agreement**. The five handlers with a database that were written after it all have a test for a database that is down |
| D-05 | two orders must take products in the same order | a **test** checks the order |
| D-06 | a failure that comes back has a cause | the **pipeline** reuses the libraries it already has |

The log analyses six of the entries in full ([analysis](defect-log.md#analysis-test-02)).

## 12. Client acceptance and usability

**Acceptance.** On 30 December the owner, played by Gökhan, ordered a laptop and a keyboard in `v1.0.0`, had them shipped and delivered, and returned the laptop. The answer: "I accept v1.0.0 without conditions." ([record](client-log.md#try-out-of-v100-during-release-01))

**What the owner's feedback changed:** the last return day on every item ("Most calls are 'can I still return this?'"), a refused order that names its products, and the longer window for laptops.

**Usability.** Beytullah and Kerem, who hadn't seen the staff page, each finished a first return without help with the page. Kerem first tried to record the item before approving the return. The page's message explained what was missing ([NFR-2](test-report.md#nfr-2-a-new-staff-member-finishes-a-first-return)).

**Guides.** The [quick-start guide](quick-start.md) shows customers and staff the normal steps and the most common refusals.

## 13. Unresolved limitations

| Limitation | What it means in practice |
|---|---|
| The client is simulated | no real retailer has confirmed the requirements |
| Staff can't list the orders to ship (CR-18) or the approved returns (CR-19) | they note order and return numbers, and the date of each approval |
| The owner can't see in the app who decided a return (CR-20) | it is saved, but only in the database |
| No refunds, cancellation or part returns | refunds are done by hand, and a customer who wants to return one of three cables has to return all three |
| Payment and delivery are simulated | the return window starts when staff mark the order as delivered, not when a courier confirms it |
| One request at a time, one app, sessions in memory | a slow request holds up the others, and everyone signs in again after a restart |
| The pages have no automated browser tests | a change to a page has to be checked by hand |
| NFR-1 was measured with 20 customers on a shared CI machine, NFR-2 with two team members | the results show the order of magnitude. Another server, or staff who are new to returns, can differ |
| Four minor defects are open (D-09, D-10, D-11, D-14) | some wrong addresses answer 200 instead of 404 and one wrong method gets 400 instead of 405; restocking above 2,147,483,647 units gives a misleading error; on a very slow disk the first start may have to be repeated. None of them loses data |

## 14. Deviations from the plan

The plan was the weekly checkpoints in assignment section 10 and our own [scope](scope.md). Where we left it:

| Plan | What happened | Why, and what it meant |
|---|---|---|
| Requirements baseline in week 2 | tagged on 29 December | it rests on three rounds with the owner, from 15 to 27 December. Until then the cards used the confirmed answers in the client log. The baseline changed the criteria of four cards, and none of them was built yet |
| A changed rule in week 4 | built on 30 December (CH-1) | it changes the return window, so returns had to be built first |
| Acceptance and non-functional checks, and the recovery rehearsal, in week 5 | done on 29 and 30 December | they need the finished workflow and a release |
| Browser pages in the first version | deferred on 27 December, back on 30 December (CH-3) | our agreed fallback, and then time was left. The owner agreed both times |
| A client from another team | team members in turns | the instructor allowed it on 9 December |
| A report after week 3 | none | the instructor said on 9 December that none is needed. The week's evidence is in the [Week 3 notes](weekly-notes.md#week-3-2026-12-08) |
| RETURN-02 for repeated requests | merged into RETURN-01 on 7 December | both are one decision, in one table |

## 15. Process learning

1. **Watch the age of a card, not only the WIP limit.** A limit counts cards; the age shows whether they move. *Next time:* we look at it every day, and put a card back when nobody has worked on it for two days.
2. **Start with the client.** Almost every client session changed a rule or a priority. *Next time:* the first interview comes in the first week, before any design.
3. **A review is worth what it says.** Since an approval has to say what was checked, reviews have found ten defects, such as an order that took stock without being paid. This is the change that helped most.
4. **One fix is a question about every place like it.** We learned it from `/orders` and `/sign-in`, and it is now a rule in the working agreement.
5. **Test what enforces the rule.** The table's own check would have stopped an oversell even without our condition, but with the wrong answer to the customer. So the test for the last unit also checks what the second customer is told.
6. **Release early.** Both installs by someone else made the README better. *Next time:* the first release tag comes in the middle of the project, so there are more such tries.

## 16. Use of AI

We used Claude, by Anthropic, throughout the project. The [AI usage log](ai-usage.md) has a row for each day and person: what it was used for, and what we checked or changed.

- **Purpose:** drafts of most tests and code, the documents, the pull request texts and parts of our reviews. Some of the owner's answers were drafted too; the member playing the owner read and confirmed them. Each entry in the TDD log says who wrote the test and the code.
- **Checks:** every Red commit had to fail on its own assertion in CI before the code was written, and another member reviewed every pull request. Each of us made our own commits.
- **Corrections,** for example: a review draft gave the keyboard the wrong id, which our own run showed (20 December). The first plan for ORDER-02's test would have passed even without the rule, so it was changed (29 December). Errors in the first use case and class diagrams were found and fixed (2 December).

## 17. Checks before submission

The list is from assignment section 15.

| Check | Result |
|---|---|
| The release revision is identified | `v1.0.0`, commit a4275c6 |
| The product can be started with the guide | yes: [installed by Kerem](releases.md#independent-install-of-v100) on 30 December |
| The board reflects the actual work | yes: all [31 cards](https://github.com/users/GKB-Ninja/projects/1) are Done, with their criteria ticked |
| Requirements and diagrams are current | yes: [SRS](srs.md#version-history) version 9; the diagrams were [compared with the code](design/architecture-note.md#check-against-v100) |
| Behaviour links to acceptance tests | yes: [traceability matrix](traceability.md#acceptance-scenarios) |
| TDD cycles are attributable | yes: 42 cycles, each with its author and commits |
| CI results and failures are accessible | yes: public [run history](https://github.com/GKB-Ninja/TechOne/actions); every failure is explained |
| Changes and improvements have evidence | yes: sections [3](#four-process-improvements-with-numbers-from-before-and-after) and [5](#5-requirement-changes) |
| Client feedback is recorded | yes, and marked as simulated: [client log](client-log.md) |
| Test data is synthetic | yes: [seed data](../src/main/resources/db/migration/R__seed_data.sql) |
| Licences and dependencies are documented | yes: [licences](licences.md) |
| Contributions are documented | yes: [section 9](#who-contributed-what) |
| Limitations are stated | yes: [section 13](#13-unresolved-limitations) |
| An export of the evidence is saved | yes: [export of 1 January](evidence/export-2027-01-01/README.md) |

## Version history

| Version | Date | Change |
|---|---|---|
| 1 | 2027-01-01 | First version (REPORT-02) |
