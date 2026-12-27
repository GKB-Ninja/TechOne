# Working agreement

## Our board

Columns: Backlog, Ready, In Progress, Review, Done.

A card is about 1–2 days of work for one person. If it takes longer on the calendar because the assignee is busy, that's fine, but we note it in the weekly notes. If the work itself is bigger, we split it before it moves to Ready.

## What a card looks like

Every card has this layout; the first line is the issue title. The issue type (Feature or Task), labels and "Blocked by" (under Relationships) are set in the issue's sidebar, not in the body:

```
ID Title

One-line description (a user story for Feature cards)

Done when:
- [ ] …
```

**Type**:

| Issue type | What it is | Extra rule |
|---|---|---|
| Feature | Behaviour a customer or staff member can see. The core business rules live here. | Write the failing test first and record the Red–Green–Refactor cycle in `docs/tdd-log.md` |
| Task | Pipeline, deployment, test infrastructure, requirements, design, reports | If it changes code or the pipeline, show it works with an automated check or a CI run. If it only changes documents, no test is needed. It is always reviewed: through its PR, or on the card if it changes no files. |

**Labels:** `process`, `requirements`, `design`, `devops`, `testing`, `users`, `catalog`, `orders`, `returns`, `ui`, `blocked`, `expedite`

The dependency map (`docs/dependency-map.md`) lists which cards block which. Keep it in step with the board.

## When a card can move

- **Backlog:** Anyone can add a card here. Cards are ordered by priority, the top one comes first.
- **Ready:** The card has an ID and acceptance criteria, it is about 1–2 days of work (if not, we split it first), and every card it's blocked by is Done. We choose what goes into Ready together at our weekly check. If Ready gets empty during the week, anyone can move the top card from Backlog to Ready, as long as these conditions hold, and informs the team.
- **In Progress:** You only pull cards from Ready, never from Backlog, except expedite cards (see below). After pulling a card, assign yourself and set the Start date. If the card changes files, open a branch named after the card ID. For Feature cards, write the failing test first. Task cards that only change documents don't need a test.
- **Review:** The PR is open, CI is green and the card is waiting for another member's review.
- **Done:** Everything in the Definition of Done is true. Set the Done date.
- **Expedite:** A card that removes a blocker stopping current work may skip Ready and go straight to In Progress. It still needs an ID and acceptance criteria, gets the `expedite` label, and the team is told at once. It counts toward the WIP limits, including one card per person. If that breaks a limit, or more than one expedite card is open at a time, we log it in the weekly notes with the reason.

## WIP limits

Ready 5, In Progress 3, Review 2. One card per person in `In Progress`.

If a column is full, don't pull a new card. Help finish what's already there first.

If we ever go over a limit (including `expedite` labelled cards), we write it in the weekly notes with the reason.

## Changing a card's criteria

- **Before the requirements baseline is tagged (REQUIREMENTS-04):** Edit the card and add a comment saying what changed, why, and where it came from, for example an entry in `docs/client-log.md`. This is normal backlog refinement. If the change adds, removes, splits or defers a capability, it is a scope change; also add a row to the change history in `docs/scope.md`.
- **After the baseline:** A change to an agreed rule is a requirement change. Add it to `docs/change-log.md`, update the SRS and traceability, and comment on the card with the change ID. If the rule is already in the code, the PR names the tests it replaces and links a full regression run.
- **Cards already in Done** are never edited quietly. Comment on the reworded criterion and explain why it still holds, or reopen the card.
- **Values that wait on the client** are written as numbered assumptions (A-01, A-02, …) in `docs/client-log.md`. Cards use the assumed value explicitly until the client answers.

## Blocked cards

Add the `blocked` label and a comment saying what you're waiting for. The card stays in its column. Blocked cards are the first thing we look at in the weekly check.

## Pull requests and reviews

- Branch name and PR title start with the card ID, for example `ORDER-01-stock-check`.
- Fill in the PR template. Once the requirements baseline exists, name the requirement IDs the PR implements.
- The assignee ticks each acceptance criterion when it is met, linking the evidence (PR, commit, run or comment) where it isn't obvious. The reviewer checks that the ticked boxes are true before approving and says so in the review comment. Whoever closes the card checks that every box is ticked first. Some criteria, like "CI is green on main after the merge", only become true after the PR merges, so the last tick sometimes comes at closing time.
- Someone other than the assignee(s) reviews and approves with a comment saying what they checked (behaviour, requirements, tests or maintainability). An approval with no comment doesn't count as a review. If the reviewer requests changes, the author fixes them before pulling a new card.
- When you fix a failure in one handler, check every handler for the same case, and say in the PR that you did.
- Work with no file changes, such as repository or board settings, is reviewed with a comment on the card saying what was checked.
- Emergency exceptions are written in the PR and reviewed afterwards.
- Recurring updates with no card (weekly notes, log rows) use the branch and title prefix `NOTES-<date>`, for example `NOTES-2026-12-08`, and still need a review with a comment.

## Pairing

Pairing is allowed. Both people are marked assignees and the card counts once towards the WIP limit. The pairs are also stated on the pull request. A third member reviews the PR.

## TDD evidence

For every Feature card, add a row to `docs/tdd-log.md` with the Red commit and its failure output, the Green commit and its passing output, and the Refactor commit or a note saying no refactoring was needed. Keep the Red commit on the card's branch and don't delete that branch after merging. Each merge leaves `main` green. 

## Definition of Done

- All acceptance criteria are checked
- Tests pass, for Feature cards and for Task cards that change code or the pipeline
- For Feature cards, the Red–Green–Refactor cycle is in `docs/tdd-log.md`
- Someone other than the assignee(s) reviewed the work: approved the PR with a comment, or, for work with no PR, commented on the card
- A card is never closed before its PR is approved and merged. Usually "Closes #…" closes it at the merge; if the PR only refs the card, or there is no PR, close it by hand once everything else here is true
- CI is green on main after the merge
- Docs are updated if the change affects them, like the SRS, traceability or README
- No known critical bug is left

Done means the code is finished. It doesn't mean it is released.

## Release ready

A version is ready to release when:

- It is tagged on `main` and the tag points to a green CI run
- The image for that commit is deployed to the test environment and the `/health` smoke test passes
- The setup guide works for someone who didn't build it
- We know how to go back to the previous release, including what happens to the database
- Open defects are fixed or written down as known limitations

Deploys to the test environment only use images built from `main` by CI. Nobody deploys from their own machine.

## Flow metrics

- **Cycle time:** From the day a card enters In Progress to the day it enters Done
- **Throughput:** How many cards reached Done in a week
- **Card age:** How many days a card has been sitting in In Progress or Review
- **WIP:** How many cards are in In Progress and Review

We write these down every week in `docs/weekly-notes.md`.

## Weekly check

Every Tuesday, online is fine. We look at the numbers, pick problem(s), decide what to change, and check whether last week's change worked. We also go over blocked cards, the top risks, the client's latest feedback and what the next checkpoint in the assignment needs, and choose what moves to Ready.

## Recurring practices

These run for the whole project. They aren't cards because they never finish.

| Practice | When | Where |
|---|---|---|
| Flow numbers and any WIP breach | weekly check | `docs/weekly-notes.md` |
| Review of the top risks | weekly check | `docs/risks.md` and weekly notes |
| Client feedback; unanswered questions are logged with the assumption we use meanwhile | about once a week | `docs/client-log.md` |
| Instructor decisions that affect the scope, and the instructor's replies | when they happen | "Instructor decisions" in `docs/scope.md`, with a copy of the messages in `docs/evidence/instructor/` |
| AI usage | whenever AI output ends up in our work | `docs/ai-usage.md` |
| TDD evidence | during every Feature card | `docs/tdd-log.md` |
| Defects and controlled exercises | when found or run | `docs/defect-log.md` |
| Notable CI runs | when they happen | CI evidence log in `docs/ci.md`; a row about a defect or exercise links to its `docs/defect-log.md` row too |
| Requirement changes | when approved | change log, SRS and traceability, updated together |
| Changes to a card's criteria | whenever criteria change | comment on the card; after the baseline also `docs/change-log.md` |
| Spread of work: everyone does requirements work, at least one TDD cycle, implementation and reviews | checked at the weekly check | contribution table in the final report |
| Rule breaches | when noticed | comment on the card or PR; weekly notes |

## When a rule is broken

Rules sometimes get broken. We never hide it or tidy up the history afterwards.

1. Whoever notices it comments on the card or PR straight away: which rule, what happened, and the date.
2. If it can still be put right (move the card back, get a real review, reopen the card), we do that and say so in the same comment.
3. If it can't be undone, we record what's left open, for example a follow-up review or a risk.
4. At the next weekly check it goes under "Rule breaches" in the weekly notes, with the action we take.
5. If the same kind of breach happens again, or the rule doesn't fit how we really work, we change the rule or add a check, record it in "Changes to this agreement", and check in the following weeks whether it worked.

## Changes to this agreement

*Dates are when a change was written. A change takes effect when its PR is merged with every member's approval.*

| Date | Card | Change |
|---|---|---|
| 2026-11-24 | KANBAN-01 | First version |
| 2026-12-04 | KANBAN-03 | Added card format and types, PR and pairing rules, TDD evidence rule, release readiness and recurring practices. The Definition of Done now asks for the TDD log on feature cards. |
| 2026-12-05 | KANBAN-03 | Added the rules for changing a card's criteria and for numbered client assumptions. |
| 2026-12-06 | KANBAN-03 | Added the `expedite` label and its fast-track rule. Better clarity on the approval comment rule; work with no PR is reviewed on the card. Added "When a rule is broken" and rule breaches as a recurring practice. Card size wording now separates effort from calendar time. Both pair members are assignees. Red commits stay on retained branches. Weekly check has no fixed length (was 45 minutes in KANBAN-01). Defect-related CI rows link to `docs/defect-log.md`. |
| 2026-12-07 | KANBAN-03 | Card types are now Feature and Task, set in the sidebar with labels and "Blocked by"; no target week. Branch only when a card changes files. A card never closes before its PR is approved and merged; cards without a PR are reviewed and closed on the card. Requested changes are fixed before pulling a new card. Recurring updates use the `NOTES-<date>` prefix. Weekly check also looks at the next checkpoint. |
| 2026-12-08 | KANBAN-03 | Ready now checks card size: a card bigger than 1–2 days of work is split before it moves to Ready. Checkboxes are ticked by assignee and verified by reviewers; sometimes a tick is valid after a merge |
| 2026-12-13 | SCOPE-01 | Added the `ui` label for the browser page cards (UI-01, UI-02). Instructor decisions and replies are now a recurring practice, recorded in `docs/scope.md` with a link to the copy of the messages. Updated pre-baseline criterion change rules to require logging capability changes in `docs/scope.md`. |
| 2026-12-27 | TEST-02 | A failure fixed in one handler is checked in every handler. Suggested by Kerem in the review of PR #54, after `/orders` and `/sign-in` had the same gap (D-04). |
