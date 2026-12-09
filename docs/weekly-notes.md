# Weekly notes

Every Tuesday. Newest week on top. Copy the template at the bottom of this file for each new week.

## Week 3, 2026-12-08

Attendees: Beytullah Arslan, Gökhan Koray Bülbül
Absent: Kerem Özakça, was not available at that time. After the meeting, the same day, he reviewed the KANBAN-03 PR and posted his follow-up review on SETUP-01 (#1).

What each of us did this week (card IDs):
- Beytullah: CATALOG-01 (#6), In Progress since 12-02, no PR yet; DESIGN-01 (#18), PR #29 opened 12-02, changes requested on 12-03 and not yet addressed; approved and merged the KANBAN-03 PR #31 (12-08)
- Gökhan: KANBAN-03 (#30), board, repo, and rule rework, PR #31 merged on 2026-12-08; review of PR #29 (changes requested, 12-03)
- Kerem: review of the KANBAN-03 PR #31 (comment after the merge, 12-08); follow-up review of SETUP-01 (#1, 12-08)

Numbers (2026-12-01 to 2026-12-08):
- cards done this week (card IDs): 3. KANBAN-03 (#30) is new work. SETUP-01 (#1, Done 12-05) and KANBAN-01 (#16, Done 12-08) are Done-date corrections: each now has the date its criteria actually became true (see Rule breaches).
- average cycle time: 9 days (KANBAN-03 4, SETUP-01 9, KANBAN-01 14). Only KANBAN-03 is work finished this week, at 4 days; the other two were closed early and corrected. SETUP-01's 9 days are mostly waiting for the instructor.
- WIP at the meeting (In Progress + Review): 2 (CATALOG-01, DESIGN-01)
- oldest card in In Progress or Review, and how many days: CATALOG-01 (#6) and DESIGN-01 (#18), 6 days each.
- did we go over a WIP limit, and why: no: every column stayed within its limit.
- counting: Done date minus Start date in calendar days, weekends included; a card started and finished on the same day counts as 0. Card age counts the same way up to the meeting day.

Blocked cards and what they wait for: none marked. The `blocked` label only exists since 2026-12-08.

Rule breaches noticed (card or PR, which rule, action):
- KANBAN-03 (#30): created and moved straight to In Progress on 2026-12-04, when only pulling from Ready was allowed, and about 4 days of work against our 1–2 day card size. Action: expedite rule added; `expedite` label and comment on #30.
- KANBAN-01 (#16): closed on 2026-11-24 with two criteria unmet: the weekly notes file only came with KANBAN-02 on 11-27, and the `blocked` label was never created. Action: label created, Done date moved to 2026-12-08, comment on #16.
- SETUP-01 (#1): the Week 2 decision to keep it blocked was never applied (no owner, and no `blocked` label existed), and the card was closed on 2026-12-03 while "instructor has access to the repo" was unmet. The instructor accepted on 2026-12-05, so the card is Done from that date. Action: Done date 12-05, comment on #1.
- SETUP-01 (#1): pair work closed without a third member's review. Action: pairing rule and no-PR review rule; Kerem posted his follow-up review on #1 on 2026-12-08.
- SETUP-02 (#2), SETUP-03 (#3): closed by hand before their PRs were approved and merged. Action: a card never closes before its PR is approved and merged.
- SETUP-03 (#3): AC5 (independent setup) ticked with no record. Action: Kerem records his setup attempt on #3, or the criterion is reopened. Still open.
- KANBAN-02 (#21): board Done date 11-25, merged 11-27. Action: date corrected, comment on #21.
- PR #28: no card or task ID in its branch, title or description, which assignment section 6 requires. Action: NOTES-<date> prefix for recurring updates.
- KANBAN-03 PR #31: merged on 2026-12-08 with Beytullah's approval before Kerem had reviewed it, although it changes the Definition of Done everyone agreed to. Kerem reviewed it after the merge the same day and agreed with the changes. Action: the new rules count as agreed by all three from his review

Top risks (from docs/risks.md, which SCOPE-01 still has to write):
- the week 3 checkpoint is at risk (see below); REPORT-01 waits on SCOPE-01
- Kerem's participation: missed the meeting; his first reviews came later that day, but he still has no card
- the instructor hasn't confirmed the change challenge (the topic's category rule, or another one)
- no test environment yet for SETUP-05
- CI test reports expire 30 days after their run; the PR #24 evidence runs lose theirs on 2026-12-27

Client feedback: no client session yet. REQUIREMENTS-01 is in Ready; the client role-player is "Arda Kınıklı" from a different assignment team, first interview planned for 2026-12-11.

Next checkpoint and what it still needs: week 3 integrated progress review; the report (REPORT-01) is due at the end of project week 3 (assignment section 10), exact date to confirm with the instructor. It needs updated feasibility, requirements and design, a working increment, TDD and CI history, first NFR checks, a forecast of the remaining scope and an approved requirement change. Now: requirements not started (REQUIREMENTS-01 and SCOPE-01 in Ready), design in review (PR #29), the increment is the health endpoint only, no TDD cycle yet, CI history has one controlled exercise (D-01), no NFRs to check yet, no approved change. REPORT-01 reports these gaps honestly.

Last week's decision(s), owner, carried out?, did it work:
- "Mark SETUP-01 as blocked" (no owner): not carried out; the card was closed instead. It failed because nobody owned applying it to the board, and the `blocked` label didn't exist.

Problem(s) this week:
- Reviews: PRs #20, #22, #25 and #28 were approved without a comment saying what was checked (#28 within 61 seconds); only #23 had one. Our old Definition of Done only asked for an approval, but assignment section 6 calls unexplained approvals weak evidence.
- Bottleneck: work waits upstream while downstream cards age. SCOPE-01 has sat in Ready for 7 days and REQUIREMENTS-01 at least as long, with nobody pulling them; CATALOG-01 and DESIGN-01, both Beytullah's, have aged 6 days in In Progress and Review. Causes: design and catalogue work started before the requirements cards, one person holds two cards, and one member has no card.
- Line endings: files committed with Windows line endings next to LF files make small edits show as whole-file rewrites (PR #23: ai-usage.md +11/−10 for one row; PR #28: weekly-notes.md +34/−28), which makes reviews harder.
- Participation: Kerem has no card, and missed the meeting; his first reviews came the same day (KANBAN-03 PR, SETUP-01). Assignment section 6 requires every member to contribute requirements work, tests, implementation and reviews.

Decision(s), owner, and how we check it next week:
1. Every decision gets owner(s) who make sure it is carried out. Next week we check whether it was carried out on the board. Before: 0 of 1 Week 2 decisions carried out. Owner: Gökhan.
2. Reviews: An approval needs a comment saying what was checked (working agreement, from the KANBAN-03 merge). Before: 1 of 5 merged PRs (#23) had one. Next week we count PRs merged since this meeting. Owner: Beytullah.
3. Bottleneck: Gökhan pulls SCOPE-01 on 2026-12-09 and finishes it by 2026-12-10, because REPORT-01 waits on it; then he pulls REQUIREMENTS-01 before the 2026-12-11 interview. Beytullah handles PR #29's requested changes before more CATALOG-01 work. Before: SCOPE-01 7 days in Ready; CATALOG-01 and DESIGN-01 6 days old. Next week: their ages. Owner: Gökhan and Beytullah respectively
4. Line endings: Add criteria that cover .gitattributes line-ending rule, renormalize the repo, and add a CI check that fails on CRLF, proven with a labelled exercise (SETUP-04). Before: PRs #23 and #28, and the KANBAN-03 PR, show whole-file diffs. Next weeks: check that new PRs show only the lines that changed. Owner: Gökhan.
5. Gökhan contacted Kerem; he reviewed the KANBAN-03 PR and SETUP-01 later that day. His remaining first items: setup record on SETUP-03 (#3), review of PR #29, and to pull USER-01. Owner: Kerem; by 2026-12-11
6. Gökhan asks the instructor by 2026-12-10 whether the topic's category return rule is our change challenge, and the exact due date of the week 3 report. Owner: Gökhan.

Moved to Ready:
- none: no Backlog card has all its blockers Done

Board during the meeting, after KANBAN-03 #30 changed the board:

![TechOne Kanban board on 2026-12-08](meeting-2026-12-08.jpeg)

## Week 2, 2026-12-01

Attendees: Beytullah Arslan, Gökhan Koray Bülbül, Kerem Özakça

What each of us did this week:
- Beytullah: added cards to the Backlog and Ready columns on the GitHub board
- Gökhan: reorganized the project tasks
- Kerem: tested the current system

Numbers:
- cards done this week: 3 (KANBAN-02, SETUP-02, SETUP-03)
- average cycle time: 1 day
- oldest card in In Progress or Review: SETUP-01, 5 days
- did we go over a WIP limit: no

Last week's decision, did it work: first entry, nothing to check yet

Problem this week: SETUP-01 is stuck because the instructor doesn't have repo access yet.

Decision: mark SETUP-01 as blocked until the instructor has access.

Moved to Ready:
- SCOPE-01 Scope, MVP, feasibility and risk register
- CATALOG-01 Customer views product catalogue
- USER-01 Customer and staff accounts
- DESIGN-01 UML diagrams and architecture

Board during the meeting, before the new cards were moved to Ready:

![TechOne Kanban board on 2026-12-01](meeting-2026-12-01.jpeg)

Correction (2026-12-08): KANBAN-02's board Done date (11-25) was earlier than its merge (11-27), so its cycle time was 2 days, not 0. Corrected average cycle time for these 3 cards: 1.67 days.

Correction (2026-12-08): CI-01 (#27) was also created and moved to Ready in this meeting.

<!-- Template: copy everything between the lines below for a new week, newest week on top.

## Week N, YYYY-MM-DD

Attendees:
Absent:

What each of us did this week (card IDs):
- Beytullah:
- Gökhan:
- Kerem:

Numbers:
- cards done this week (card IDs):
- average cycle time:
- WIP at the meeting (In Progress + Review):
- oldest card in In Progress or Review, and how many days:
- did we go over a WIP limit, and why:

Blocked cards and what they wait for:

Rule breaches noticed (card or PR, which rule, action):

Top risks (from docs/risks.md), anything changed:

Client feedback this week (link to docs/client-log.md), open questions still waiting:

Next checkpoint and what it still needs:

Last week's decision(s), owner, carried out?, did it work:

Problem(s) this week:

Decision(s), owner, and how we check it next week:

Moved to Ready:
-->