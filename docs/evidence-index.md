# Evidence index

Card: [REPORT-02 (#33)](https://github.com/GKB-Ninja/TechOne/issues/33). Version 1, 2027-01-01.

One place that links to all evidence of the project, in the order of assignment section 10.

## What to grade

| | |
|---|---|
| Release tag | [`v1.0.0`](https://github.com/GKB-Ninja/TechOne/tree/v1.0.0) |
| Source revision | [`a4275c653c18e75318bcb5c2e07cc15df4be5530`](https://github.com/GKB-Ninja/TechOne/commit/a4275c653c18e75318bcb5c2e07cc15df4be5530) |
| Its CI run on `main` | [#240](https://github.com/GKB-Ninja/TechOne/actions/runs/52801482121): 652 tests, 0 failures, 96.8 % line coverage |
| Docker image | `ghcr.io/gkb-ninja/techone:a4275c653c18e75318bcb5c2e07cc15df4be5530` |
| Documents | the latest version on `main`. Only documents changed after the release: [compare](https://github.com/GKB-Ninja/TechOne/compare/v1.0.0...main) |
| Final report | [final-report.md](final-report.md) |

## All evidence

| Evidence | Where | What it shows |
|---|---|---|
| **Repository** | [GKB-Ninja/TechOne](https://github.com/GKB-Ninja/TechOne), [README](../README.md) | code, tests, pipeline and documents, with how to run them |
| **Board** | [project board](https://github.com/users/GKB-Ninja/projects/1), [working agreement](working-agreement.md) | all 31 cards, and the rules for the workflow, the WIP limits, Ready and Done |
| | [weekly notes](weekly-notes.md) | the five weekly checks with flow numbers, problems, decisions and their results |
| | [dependency map](dependency-map.md) | which card blocked which, and the critical path |
| **SRS** | [srs.md](srs.md), [review](srs-review.md), tag [`requirements-baseline-1`](https://github.com/GKB-Ninja/TechOne/tree/requirements-baseline-1) | the requirements with source and classification, both forms, the decision table, the conflicts |
| | [traceability matrix](traceability.md), [scenarios](scenarios.md) | each requirement with its card, code and tests |
| **Diagrams** | [architecture note](design/architecture-note.md#diagrams), [draw.io source](design/DESIGN-01-diagrams.drawio) | six UML diagrams, the requirements each one explains, and how they changed |
| **Decision records** | [technical decisions](design/architecture-note.md#decisions), [scope](scope.md), [proposal](proposal.md) | each decision with its reason and trade-off |
| | [instructor decisions](scope.md#instructor-decisions-that-affect-the-scope), [scope approval](evidence/instructor/2026-12-16-scope-approval.md) | what the instructor allowed or changed |
| | [risk register](risks.md) | eight risks with owner, mitigation and review dates |
| **Client feedback** | [client log](client-log.md), [client profile](client.md) | every session with questions, answers, findings and decisions. The client is simulated |
| | [try-out of `v1.0.0`](client-log.md#try-out-of-v100-during-release-01) | the acceptance |
| **Changes** | [change log](change-log.md) | three requirement changes with their impact, decision and tests |
| **TDD examples** | [TDD log](tdd-log.md) | all 42 cycles with their commits and CI runs |
| | Beytullah: [an unpaid order leaves nothing behind](tdd-log.md#order-03-an-order-that-cant-be-paid-leaves-nothing-behind)<br>Gökhan: [a good item is restocked once](tdd-log.md#return-04-a-good-item-is-added-to-the-stock-in-postgresql-once)<br>Kerem: [30 days for a laptop](tdd-log.md#return-06-a-laptop-can-be-returned-until-the-end-of-day-30-other-categories-until-day-14) | one example from each member |
| **Test reports** | [test report](test-report.md) | acceptance scenarios, integration tests, non-functional checks, known limits |
| | [run #240](https://github.com/GKB-Ninja/TechOne/actions/runs/52801482121), artifacts `test-reports-…` and `coverage-report-…` | the raw reports of the release, kept until 2027-03-30 |
| | [saved reports of early runs](evidence/ci-reports/README.md) | test reports that GitHub would have deleted |
| **CI history** | [pipeline](../.github/workflows/ci.yml), [all runs](https://github.com/GKB-Ninja/TechOne/actions) | 245 runs up to 30 December |
| | [CI evidence log](ci.md#ci-evidence-log), [controlled failure](ci.md#controlled-failure-exercise) | the cause and fix of every failed run |
| | [how our tools connect](design/architecture-note.md#how-our-tools-connect) | what the board, Git, CI, the image registry and the test environment pass to each other |
| **Deployment instructions** | [install a release](../README.md#install-a-release), [releases](releases.md) | installing, backing up, going back, and what happens to the data |
| | [independent install](releases.md#independent-install-of-v100), [rollback rehearsal](releases.md#results-on-2026-12-30) | both were tried, with times and problems |
| | [quick-start guide](quick-start.md) | how customers and staff use the pages |
| **Defect learning** | [defect log](defect-log.md), [analysis](defect-log.md#analysis-test-02), [lessons](defect-log.md#lessons-that-changed-something) | 13 defects and 3 exercises, the pattern, and what we changed |
| | [fault injection output](evidence/fault-injection/2026-12-21-quantity-boundary/) | the tests failing on a fault we put in, and passing after the repair |
| **Contribution records** | [contribution table](final-report.md#who-contributed-what) | requirements, tests, code and reviews of each member |
| | [pull requests](https://github.com/GKB-Ninja/TechOne/pulls?q=is%3Apr) | author, reviewer and discussion of every change |
| | [AI usage log](ai-usage.md) | what AI was used for, and what we checked or corrected |
| **Dependencies** | [third-party licences](licences.md) | libraries, images and tools with their licences |

## Five good places to start

1. **A requirement from its source to the release:** [the return window](final-report.md#one-requirement-from-its-source-to-the-release).
2. **A TDD cycle with a real race:** [Red](https://github.com/GKB-Ninja/TechOne/commit/2f97f5407e6cfef87a0cfd8705f1532870e0c5c9) with its [failed run](https://github.com/GKB-Ninja/TechOne/actions/runs/52526800226), [Green](https://github.com/GKB-Ninja/TechOne/commit/33087eb4fd69378f7dbd33b55a14f89edec6030d), [Refactor](https://github.com/GKB-Ninja/TechOne/commit/e7575d01f5f5b406c34933db30fe3e8a55f5b3d8).
3. **A change after implementation:** [CH-1](change-log.md#ch-1-in-detail).
4. **A review that found a major defect:** [PR #55](https://github.com/GKB-Ninja/TechOne/pull/55), logged as [D-08](defect-log.md).
5. **A real CI failure:** [the failed run](https://github.com/GKB-Ninja/TechOne/actions/runs/50836829236), its [analysis (D-06)](defect-log.md#analysis-test-02), and the [run after the fix](https://github.com/GKB-Ninja/TechOne/actions/runs/52167723257).

## Access

Everything is public, so no invitation is needed. The instructor has also had access to the repository and the board since 2026-12-05 ([check on SETUP-01](https://github.com/GKB-Ninja/TechOne/issues/1#issuecomment-7530950812)).

| Evidence | Who can open it | Checked on 2026-12-31, without signing in |
|---|---|---|
| Repository, documents, tags, issues, pull requests | anyone | opens |
| Board | anyone | opens |
| List of CI runs | anyone | opens |
| Logs and artifacts of a CI run | anyone with a GitHub account | not visible without an account |
| Docker images of both releases | anyone | can be downloaded |

**If GitHub isn't available,** the [export of 2027-01-01](evidence/export-2027-01-01/README.md) has the board, the card moves, the card texts and comments, the pull requests with their reviews, all CI runs, and the test summary of the release. It is part of the repository, so every clone or ZIP download has it.

## Version history

| Version | Date | Change |
|---|---|---|
| 1 | 2027-01-01 | First version (REPORT-02) |
