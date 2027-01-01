# Weekly notes

Every Tuesday. Newest week on top. Copy the template at the bottom of this file for each new week.

## Week 6, 2026-12-29

*Prepared before the check by Gökhan Koray Bülbül, from running notes, the team's WhatsApp group, and the board and pull requests as of 2026-12-29, 21:00. The results of the check were added on 2026-12-30.*

Attendees: Beytullah Arslan, Gökhan Koray Bülbül, Kerem Özakça (left before the picture was taken)
Absent: nobody

What each of us did this week (card IDs):
- Beytullah: TEST-02 (#37, PR #54), ORDER-03 (#10, PR #55), RETURN-05 (#15, PR #58), RETURN-03 (#13, PR #61); reviews of PRs #56, #57, #59 and #60; played the client in the question round of 12-27
- Gökhan: INVENTORY-01 (#7, PR #60), RETURN-04 (#14, PR #63), TEST-01 (#38, PR #64, in Review); reviews of PRs #54, #56, #61 and #62; played the client on 12-29 (question during RETURN-03, review of the SRS, change request for RETURN-06)
- Kerem: REQUIREMENTS-02 (#5, PR #56), RETURN-01 (#11, PR #57), ORDER-02 (#9, PR #59), REQUIREMENTS-04 (#34, PR #62, tag `requirements-baseline-1`), RETURN-06 (#36, In Progress); reviews of PRs #54, #55, #58 and #63

Numbers (2026-12-23 to 2026-12-29):
- cards done this week (card IDs): 10. TEST-02 and ORDER-03 on 12-28; REQUIREMENTS-02, RETURN-01, RETURN-05, ORDER-02, INVENTORY-01, RETURN-03, REQUIREMENTS-04 and RETURN-04 on 12-29.
- average cycle time: 3.3 days. The four cards pulled from 12-20 to 12-22 took 6 to 9 days (ORDER-03 6, TEST-02 8, REQUIREMENTS-02 9, INVENTORY-01 9). The six pulled since 12-28 took 0 or 1 day.
- WIP at the meeting (In Progress + Review): 2 (RETURN-06, TEST-01)
- oldest card in In Progress or Review, and how many days: both were started today, 0 days
- did we go over a WIP limit, and why: no. Review was full (2 of 2) on 12-28, so ORDER-03 had to wait in In Progress (see Rule breaches).

Blocked cards and what they wait for: none marked. RELEASE-01 (#39) waits in Backlog for TEST-01 and RETURN-06, and REPORT-02 (#33) waits for RELEASE-01.

Rule breaches noticed (card or PR, which rule, action):
- Weekly notes: the notes for 2026-12-15 and 2026-12-22 weren't written after those checks, although the working agreement asks for them every week. Those weeks were busy. Action: both were written on 2026-12-29 and say so.
- RETURN-01 (#11): in Ready since 12-20 and in In Progress since 12-28 while its blockers ORDER-03 and REQUIREMENTS-02 were open. Action: both are Done now, so the card stayed where it was ([comment](https://github.com/GKB-Ninja/TechOne/issues/11#issuecomment-8165258413)).
- RETURN-05 (#15): in Ready since 12-20 while its blocker RETURN-01 was open. Action: moved back to Backlog on 12-29 until RETURN-01 was Done ([comment](https://github.com/GKB-Ninja/TechOne/issues/15#issuecomment-8165452120)).
- REQUIREMENTS-02 (#5), REQUIREMENTS-03 (#19) and SETUP-05 (#35): moved to Ready at the 2026-12-15 check while their blockers were open. Found on 2026-12-29 while writing these notes. Nobody started one before its blockers were Done. With the two above, this happened on two occasions (12-15 and 12-20), so the working agreement asks for a changed rule or a new check; see decision 4.
- REQUIREMENTS-01 (#4), ORDER-01 (#8) and REQUIREMENTS-03 (#19): closed by the merge of their PRs on 12-17 and 12-20 while the boxes on the card were still unticked. They were ticked 2 to 7 minutes later. Whoever closes a card should check first that every box is ticked. On REQUIREMENTS-03, Gökhan had confirmed that the work was finished and merged the PR, and Beytullah ticked the boxes right after, while the two were in contact. The work was reviewed and approved before each merge, so nothing has to be undone. In the ten cards closed since then, every box was ticked first; see decision 5.
- PR #55: reviewed on 12-28 while ORDER-03 was still in In Progress, because Review was full. Action: the review stands, and the card moved to Review once there was room ([Kerem's comment](https://github.com/GKB-Ninja/TechOne/pull/55#issuecomment-8159529223)).

Top risks (from docs/risks.md), anything changed:
- R-01 (the open work doesn't fit by 2027-01-01): still high and high. 25 cards are Done; four are open besides the deferred pages, and three of them can only finish one after another.
- R-04 (rollback not rehearsed in time): its check date, 12-29, is reached and RELEASE-01 hasn't started.
- Closed: R-02 (the requirements cards are Done) and R-07 (the pages are deferred). R-03 and R-05 went from medium to low likelihood.
- ratings agreed: all, by all three of us. R-04 gets a new check date, 12-31.

Client feedback this week (link to docs/client-log.md), open questions still waiting:
- [Question round, 12-27](client-log.md#question-round-during-requirements-02): priorities, adding or subtracting stock, the measurement conditions; CR-12 can wait.
- [Question during RETURN-03, 12-29](client-log.md#question-during-return-03-when-do-staff-reject-a-return): A-13 is answered.
- [Review of the SRS, 12-29](srs-review.md): seven issues, all handled; three views are deferred (CR-18 to CR-20).
- [Change request for RETURN-06, 12-29](https://github.com/GKB-Ninja/TechOne/issues/36#issuecomment-8188974641): laptops get 30 days, other categories keep 14. PR #66 adds it to `docs/change-log.md` as CH-1 and to the client log.
- No open question in the client log.

Next checkpoint and what it still needs: week 6, final delivery, due on 2027-01-01. Missing: the implemented rule change (RETURN-06, already due at the week 4 checkpoint), NFR-1's result on `main` (TEST-01), two release tags, a rehearsed rollback, an install by someone who didn't build the release and the client's acceptance (RELEASE-01), the evidence index and the final report (REPORT-02). Also open: D-09 and D-10 (point 6) and a second requirement change (point 7); assignment section 3 asks for at least two.

Last week's decision(s), owner, carried out?, did it work:
- Taking turns as the client (2026-12-22): carried out. Beytullah played the client on 12-27 and Gökhan on 12-29.
- Fallback for the browser pages (2026-12-15): carried out, five days late. RETURN-05 wasn't Done on 12-22; UI-01 and UI-02 were deferred on 12-27, in the WhatsApp group ([scope.md](scope.md#if-we-run-out-of-time)). Since then RETURN-05, RETURN-03 and RETURN-04 were finished, all on 12-29.
- Reviews within one working day (2026-12-15): it worked. The median wait for a first review was 23 hours in Week 4, 1.6 hours in Week 5 and 1.1 hours this week (9 PRs, the longest 20 hours).
- Approvals say what was checked (2026-12-08): it worked. 1 of 5 merged PRs before the decision, 22 of 22 since 12-09.
- Line endings (2026-12-08): it worked. Before, one new row in `docs/ai-usage.md` changed 21 lines (PR #23). Each of the 16 merged PRs from SETUP-04 on removed at most one line from that file, and CI fails on a file with Windows line endings.
- The last three have numbers from before and after, so REPORT-02 can use them as process improvements (assignment section 9 asks for two).

Problem(s) this week:
- Bottleneck: pulled cards stood still. REQUIREMENTS-02, INVENTORY-01 and ORDER-03 were pulled from 12-20 to 12-22, but their first commits came on 12-27 and 12-29. No branch has a commit from 12-22 to 12-26. These cards held all three In Progress places, so the board looked busy while the critical path waited. The reason was the same for all three of us: other projects took up our time.
- Eight cards were finished on one day, 12-29. That leaves three days for the release, the rollback and the final report, which can't be done at the same time.

Agreed during the week, outside the check:
- 2026-12-27, WhatsApp group. Kerem asked and Beytullah answered the same day; Gökhan confirmed the pages and the stock rule on 12-28 ([PR #56](https://github.com/GKB-Ninja/TechOne/pull/56#issuecomment-8159728550)). The client's answers from the same message are in the [client log](client-log.md#question-round-during-requirements-02).
  - Pages: UI-01 and UI-02 are deferred, and RELEASE-01 no longer waits for UI-02. ORDER-02 stays because TEST-01 and NFR-3 need it, and INVENTORY-01 stays because it is Gökhan's TDD card.
  - Card order: the critical path first. Beytullah has ORDER-03 and Kerem takes RETURN-01. ORDER-02 was suggested for Gökhan; Kerem took it in the end.
  - Requirement change: RETURN-06 comes right after RETURN-01, with CR-12 as the backup. INVENTORY-01's change doesn't count as a second one, because it came before the baseline.
  - Requirements: the error codes stay as Kerem proposed them, and the 14 days name the Distance Contracts Regulation as their source.
  - Reviews: Beytullah reviews PR #56. Someone from another team reviews the SRS (changed on 12-29, see below).
  - Notes: Beytullah offered to write Weeks 4 and 5. Gökhan wrote them on 12-29.
  - Every member needs a TDD cycle. Gökhan's was missing, and came with INVENTORY-01 on 12-29.
- 2026-12-29: how ORDER-02's Red is recorded, and integration tests for every repository instead of a lower coverage ([comment on #9](https://github.com/GKB-Ninja/TechOne/issues/9#issuecomment-8168852864)).
- 2026-12-29: Gökhan reviews the SRS in role as the owner, instead of someone from another team, and `docs/requirements.md` becomes `docs/srs.md` ([comment on #34](https://github.com/GKB-Ninja/TechOne/issues/34#issuecomment-8184693349)).

Decision(s), owner, and how we check it next week. The next Tuesday is after the delivery, so these are checked on 2026-12-31:
1. PR #64 is reviewed first, then RETURN-06. TEST-01 and RETURN-06 are Done by 12-30 and RELEASE-01 by 12-31. Before: 4 open cards. Owner: Beytullah
2. RELEASE-01 and REPORT-02 are not split, and the blocking relations stay as they are. Check: RELEASE-01 starts as soon as RETURN-06 is Done. (Changed on 12-30: it also waits for UI-02, see "After the check".)
3. No fixed note writer for each check: this was the last weekly check before the delivery.
4. Whoever moves a card to Ready first checks that everything in its "Blocked by" list is Done. Before: 5 cards moved too early, on two occasions. The rule itself is already in the [working agreement](working-agreement.md#when-a-card-can-move); this adds the check. Owner: Gökhan
5. No new rule about closing cards. The PR template already says to write "Refs" when a card has to stay open after the merge, and we do that (PR #64). Check: no card is closed with an unticked box.
6. D-09 and D-10: not settled at the check, see below.
7. The second requirement change: not settled at the check, see below. Bringing the browser pages back was considered.

Moved to Ready: none. RELEASE-01 and REPORT-02 still wait for other cards. UI-01 has no open blocker, but it is deferred.

Board during the meeting, at 23:59, after Kerem had left the call:

![TechOne Kanban board on 2026-12-29](meeting-2026-12-29.jpeg)

After the check:
- TEST-01 is Done. Beytullah approved PR #64 at 23:50, and PR #65 with NFR-1's result at 01:03 on 12-30.
- RETURN-06: the owner accepted the change (CH-1) on 12-30 ([decision](https://github.com/GKB-Ninja/TechOne/pull/66#issuecomment-8204980746)). PR #66 was merged the same day at 05:08.
- Agreed on 2026-12-30 at 04:44, in the WhatsApp group: the last four cards are done one after another, UI-01 → UI-02 → RELEASE-01 → REPORT-02. So RELEASE-01 waits for UI-02 again, on the board and in the [dependency map](dependency-map.md) ([Kerem's review](https://github.com/GKB-Ninja/TechOne/pull/67#pullrequestreview-6554550486)).
- Proposed on 2026-12-30 for points 6 and 7. They count once Beytullah and Kerem have agreed, in the review of these notes or on the cards:
  - D-09 (longer paths answer 200) and D-10 (`GET /sign-in` answers 400 instead of 405) become a criterion of RELEASE-01, not part of RETURN-06: each one is fixed, or listed as a known limitation like D-11. A fix is merged with its tests before the last release tag. RETURN-06's PR stays about the requirement change and the tests it replaces. Owner: whoever takes RELEASE-01
  - The second requirement change is CR-12: a refused order names each short product and how many are left. The owner asked for it on 12-19 after seeing the prototype ([S2-1 and S2-3](client-log.md#session-2-prototype-walkthrough)), and it changes an answer that ORDER-01 already gives. It is built in UI-01, because SR-7 asks for the answer and for the page that shows it. It gets its own PR before the pages, so the change counts even if the pages aren't finished. It goes through the change log and needs the decision of the store owner, played by whoever is available. If it isn't finished in time, the final report says there was one change.
  - The browser pages come back: UI-01 and then UI-02. The team asks for this, not the client, because there is time for them now; on 12-29 the owner had accepted a version without them ([review of the SRS](srs-review.md)). UI-01 comes after RETURN-06, because both change `OrderHandler` and the page shows each line's last return day. The release waits for both pages; what we do if one is late is in [R-07](risks.md). Both go through the change log, and `scope.md` and the SRS change in the same PRs. Whoever is free takes the cards.

Check of these decisions on 2026-12-31:
1. It worked, a day early. TEST-01 was Done on 12-30 at 01:04, RETURN-06 at 05:08 and RELEASE-01 at 21:22. Only REPORT-02 was left.
2. Carried out, as changed on 12-30: RELEASE-01 was pulled a minute after UI-02 was Done.
3. Nothing to check.
4. It worked. The 4 cards moved to Ready since then (UI-01, UI-02, RELEASE-01, REPORT-02) had no open blocker.
5. It worked. The 5 cards closed since then had every box ticked first. (Added on 2027-01-01: the last card didn't. REPORT-02 (#33) was closed by the merge of PR #73 at 04:15 while its boxes were still unticked, the same breach as on #4, #8 and #19. Action: all six were ticked afterwards ([comment](https://github.com/GKB-Ninja/TechOne/issues/33#issuecomment-8270347908)). The work was reviewed and approved before the merge, so nothing has to be undone. The project ends with this card, so there is no new check.)
6. Settled in RELEASE-01: D-09 and D-10 are [known limitations](releases.md#known-limitations-of-v100).
7. Settled: CR-12 became change [CH-2](change-log.md#ch-2-in-detail), merged on 12-30 (PR #68).

Flow since the check: 5 cards done on 12-30 (TEST-01, RETURN-06, UI-01, UI-02, RELEASE-01), average cycle time 0.4 days.

## Week 5, 2026-12-22

*Written on 2026-12-29 by Gökhan Koray Bülbül, because nobody wrote the notes after the check. It is based on running notes, the team's WhatsApp group, the board, the pull requests and the card comments. The picture shows who attended. "Problem(s)" is what the history shows now, not a record of what was said.*

Attendees: Beytullah Arslan, Gökhan Koray Bülbül, Kerem Özakça
Absent: nobody

What each of us did this week (card IDs):
- Beytullah: SETUP-04 (#27, PR #47, with the line-ending exercise in PR #48), SETUP-05 (#35, PR #52), REQUIREMENTS-03 (#19, PR #53), TEST-02 (#37, PR #54, in Review); reviews of PRs #49, #50 and #51
- Gökhan: REQUIREMENTS-01 (#4, PR #49), the instructor's answer to the proposal (PR #50), INVENTORY-01 (#7, pulled 12-20, no commits yet); reviews of PRs #47, #52 and #53; played the client in session 2
- Kerem: ORDER-01 (#8, PR #51), REQUIREMENTS-02 (#5, pulled 12-20, no commits yet); review of PR #49, as the client

Numbers (2026-12-16 to 2026-12-22):
- cards done this week (card IDs): 5. SETUP-04 (#27, 12-16), REQUIREMENTS-01 (#4, 12-17), ORDER-01 (#8, 12-17), SETUP-05 (#35, 12-18), REQUIREMENTS-03 (#19, 12-20)
- average cycle time: 1.4 days (SETUP-04 1, REQUIREMENTS-01 2, ORDER-01 0, SETUP-05 2, REQUIREMENTS-03 2), down from 6.75
- WIP at the meeting (In Progress + Review): 3 (REQUIREMENTS-02, INVENTORY-01, TEST-02), and 4 once ORDER-03 was pulled during the check, at 21:29
- oldest card in In Progress or Review, and how many days: REQUIREMENTS-02, INVENTORY-01 and TEST-02, 2 days each
- did we go over a WIP limit, and why: no. In Progress was full (3 of 3) after ORDER-03 was pulled.
- counting: as in Week 3

Blocked cards and what they wait for: none marked. RETURN-01 and RETURN-05 were in Ready although their blockers weren't Done (see Week 6, Rule breaches).

Rule breaches noticed (card or PR, which rule, action): none noticed at the time. Those noticed on 12-29 are in Week 6.

Top risks (from docs/risks.md), anything changed:
- R-01 (the open work doesn't fit by 2027-01-01): unchanged, high and high
- R-02 (the requirements cards hold up the critical path): unchanged, high and high. Both client sessions are done; REQUIREMENTS-02 is left.
- R-04: likelihood medium to low. Each `main` build is deployed to a test environment since SETUP-05; the rollback rehearsal is left.
- R-06: closed. SETUP-04 saved the early CI reports and keeps new ones for 90 days.

Client feedback this week (link to docs/client-log.md), open questions still waiting:
- [Question during ORDER-01, 12-16](client-log.md#question-during-order-01-can-staff-order): staff accounts can't order.
- [Session 2, 12-19](client-log.md#session-2-prototype-walkthrough): the owner saw the running app and answered ten questions. A-12 is confirmed: one return request per item.
- Still open: whether staff set the stock or subtract from it, and when staff reject a return.
- The instructor liked our message asking for scope approval (seen by 12-16). We read it as approved ([copy](evidence/instructor/2026-12-16-scope-approval.md)).

Next checkpoint and what it still needs: week 5, release preparation. Done: test deployment (SETUP-05), independent setup (SETUP-03), client feedback. Missing: acceptance and NFR checks (TEST-01), the rollback rehearsal (RELEASE-01) and a draft evidence index (REPORT-02), all in Backlog. Also still missing from the week 4 checkpoint: the implemented rule change (RETURN-06).

Last week's decision(s), owner, carried out?, did it work:
- Critical-path cards first: partly. ORDER-01 was Done on 12-17, but ORDER-03, the next card, was only pulled on 12-22.
- Reviews within one working day: mostly. The median wait for a first review fell from 23 hours to 1.6 (7 PRs opened this week). PR #54 waited 33 hours, until 12-23.
- Fallback if RETURN-05 isn't Done by 12-22: it wasn't, so the condition was met. The pages were only deferred on 12-27 (see Week 6).
- Risk owners and ratings confirmed: the actions for R-06 and most of R-04 were done, in SETUP-04 and SETUP-05.
- Line endings (from Week 3): done. SETUP-04 added `.gitattributes` and a CI check that fails on CRLF, proven with the exercise in PR #48 (D-03).
- Approvals say what was checked (from Week 3): 6 of 6 merged PRs.

Problem(s) this week:
- Bottleneck: the critical path stood still for five days. After ORDER-01 (12-17), ORDER-03 waited in Backlog until 12-20 and in Ready until 12-22. On 12-22, 2 of the 10 critical-path cards were Done, with 10 days left.
- **Build image** failed twice (runs #100 and #105) because Maven Central didn't answer. Beytullah added an image cache in PR #54 (D-06).

Decision(s), owner, and how we check it next week:
1. Team members take turns playing the client, instead of Kerem every time. It started with session 2 on 12-19 ([client.md](client.md)); this check records it, from Gökhan's running notes. Next week: has someone else played the client? Owner: whoever arranges the next session.

During the check Beytullah pulled ORDER-03, the next critical-path card.

Moved to Ready:
- none at the check
- on 12-20, when Ready was empty: ORDER-02, ORDER-03, TEST-02, RETURN-01, RETURN-05

Board during the meeting:

![TechOne Kanban board on 2026-12-22](meeting-2026-12-22.jpeg)

## Week 4, 2026-12-15

*Written on 2026-12-29 by Gökhan Koray Bülbül, because nobody wrote the notes after the check. It is based on running notes, the team's WhatsApp group, the board, the pull requests and the card comments. The picture shows who attended. "Problem(s)" is what the history shows now, not a record of what was said.*

Attendees: Beytullah Arslan, Gökhan Koray Bülbül, Kerem Özakça
Absent: nobody

What each of us did this week (card IDs):
- Beytullah: DESIGN-01 (#18, PR #29), CATALOG-01 (#6, PR #41); reviews of PRs #40, #44 and #46; asked the questions in client session 1
- Gökhan: SCOPE-01 (#26, PR #44) and the proposal, sent to the instructor on 12-13; Week 3 notes (PR #40); REQUIREMENTS-01 (#4, pulled 12-15); reviews of PRs #29, #41 and #45
- Kerem: USER-01 (#17, PR #46), the independent setup for SETUP-03 (#3, 12-13) and its README fixes (PR #45); reviews of PRs #29 and #44; played the client in session 1

Numbers (2026-12-09 to 2026-12-15):
- cards done this week (card IDs): 4. DESIGN-01 (#18, 12-09), CATALOG-01 (#6, 12-12), SCOPE-01 (#26, 12-13), USER-01 (#17, 12-15)
- average cycle time: 6.75 days (DESIGN-01 7, CATALOG-01 10, SCOPE-01 4, USER-01 6)
- WIP at the meeting (In Progress + Review): 2 (REQUIREMENTS-01, USER-01), and 3 once SETUP-04 was pulled at 22:32
- oldest card in In Progress or Review, and how many days: USER-01, 6 days. Its PR was merged that evening, but the card stayed in Review until 12-16.
- did we go over a WIP limit, and why: no. Ready was full (5 of 5) after the check.
- counting: as in Week 3

Blocked cards and what they wait for: none marked.

Rule breaches noticed (card or PR, which rule, action):
- SCOPE-01 (#26): in In Progress from 12-09 with no assignee until 12-12. Action: assignee set ([comment](https://github.com/GKB-Ninja/TechOne/issues/26#issuecomment-7675748794)).
- SCOPE-01 (#26): the proposal and the page cards were added while it was In Progress, which made it bigger than 1–2 days (it took 4). Action: noted on the card ([comment](https://github.com/GKB-Ninja/TechOne/issues/26#issuecomment-7675719096)).
- USER-01 (#17): work started on 12-09, but the card only moved to In Progress on 12-12. Action: the Start date shows the real day ([comment](https://github.com/GKB-Ninja/TechOne/issues/17#issuecomment-7679101140)).
- USER-01 (#17): closed on 12-15 at 01:07, before PR #46 was approved and merged at 19:18. SETUP-02 and SETUP-03 had the same breach. Action: Beytullah checked the criteria and moved the card to Done on 12-16 ([comment](https://github.com/GKB-Ninja/TechOne/issues/17#issuecomment-7776637943)). It hasn't happened again up to 2026-12-29.
- SETUP-03 (#3), open since Week 3: closed. Kerem recorded the independent setup on 12-13, two days after the agreed date ([comment](https://github.com/GKB-Ninja/TechOne/issues/3#issuecomment-7680234860)).

Top risks (from docs/risks.md), anything changed:
- The register exists since SCOPE-01 (R-01 to R-08). We confirmed its owners and ratings at this check.
- Highest: R-01 (the open work doesn't fit by 2027-01-01) and R-02 (the requirements cards hold up the critical path), both high and high, both Gökhan's

Client feedback this week (link to docs/client-log.md), open questions still waiting:
- [Session 1, 12-15](client-log.md#session-1-first-interview), in the same MS Teams call: A-01 to A-10 confirmed, A-11 changed (staff can close a return whose item never arrives).
- Still open: A-12, a new request after a return was closed because the item never arrived

Next checkpoint and what it still needs: week 4, second increment and change review. Missing: the implemented rule change (RETURN-06, which waits for RETURN-01 and REQUIREMENTS-04), traceability, and the first test deployment (SETUP-05). Process improvement evidence: approvals with a comment, below.

Last week's decision(s), owner, carried out?, did it work:
1. Every decision has an owner (Gökhan): yes. Before, 0 of 1 decisions was carried out. Of these six, 2 and 6 were done on time, 3 and 5 partly late, and 4 was still open.
2. Approvals say what was checked (Beytullah): yes, 6 of 6 merged PRs (#29, #40, #41, #44, #45, #46). Before: 1 of 5.
3. Bottleneck (Gökhan, Beytullah): partly. SCOPE-01 was pulled on 12-09 as planned but Done on 12-13 instead of 12-10. REQUIREMENTS-01 was pulled on 12-15, not before 12-11, after 21 days in Ready, so the interview moved from 12-11 to 12-15. Beytullah fixed PR #29 first, and DESIGN-01 was Done on 12-09.
4. Line endings (Gökhan): the criteria are on SETUP-04 (#27), but the card was still in Ready. Beytullah pulled it at this check.
5. Kerem's first items: all done. PR #29 reviewed on 12-09, USER-01 started on 12-09, the setup record on 12-13, two days late.
6. Questions to the instructor (Gökhan): answered in person on 12-09. There is no week 3 report to hand in, no other change challenge, and a team member may play the client ([scope.md](scope.md#instructor-decisions-that-affect-the-scope)). REPORT-01 (#32) was closed. We also said that our notes start at Week 2, and were told to add what we did in the first week: see [Week 1](#week-1-2026-11-24).

Problem(s) this week:
- Time: on 12-13, 23 cards were open with 19 days left, which needs nearly three times our pace so far ([scope.md](scope.md#feasibility)).
- Reviews were slow: the median wait for a first review was 23 hours (PRs opened 12-09 to 12-15), and PR #41 waited 78 hours.
- Bottleneck: the requirements cards started late. REQUIREMENTS-02 and REQUIREMENTS-03 couldn't start before REQUIREMENTS-01.

Decision(s), owner, and how we check it next week:
1. The plan in case we run out of time ([scope.md](scope.md#if-we-run-out-of-time)): critical-path cards come first and their PRs are reviewed within one working day; if RETURN-05 isn't Done by 2026-12-22, UI-01 and UI-02 are deferred; any further cut is a scope change. Next week: is RETURN-05 Done? Owner: Gökhan, as owner of R-01.
2. The owners and ratings in `docs/risks.md` are confirmed. Owner: each risk's owner.

Agreed during the week, outside the check:
- 2026-12-14, group chat: USER-01 proves its staff-only check with a stand-in action, and we use Gson to read JSON ([comment on #17](https://github.com/GKB-Ninja/TechOne/issues/17#issuecomment-7681153378)).

Moved to Ready:
- ORDER-01, INVENTORY-01, REQUIREMENTS-02, REQUIREMENTS-03, SETUP-05

The meeting, with the repository on the shared screen:

![Weekly check on MS Teams on 2026-12-15, showing the TechOne repository](meeting-2026-12-15.jpeg)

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

Correction (2026-12-30): "tested the current system" means that Kerem downloaded the repository and read through the code. Kerem didn't have Docker Desktop yet, so the app wasn't run. The first run on that computer was the independent setup on 2026-12-13 ([record on SETUP-03](https://github.com/GKB-Ninja/TechOne/issues/3#issuecomment-7680234860)).

## Week 1, 2026-11-24

*Added on 2026-12-29 by Gökhan Koray Bülbül. Our notes started at Week 2, and on 2026-12-09 the instructor told us to add what we did in the first week. This is what GitHub shows for 2026-11-24 to 2026-11-30; there are no notes or picture of a check from this week.*

What each of us did this week (card IDs):
- Beytullah: wrote 19 of the first 20 cards; the working agreement with WIP limits and the Definition of Done (KANBAN-01, PR #20); the AI usage log, the weekly notes template and the dependency map (KANBAN-02, PR #22); started the Docker setup (SETUP-03, PR #25); review of PR #23
- Gökhan: the CI pipeline with build and tests on every PR (SETUP-02, PR #23), and a controlled failure to show that a failing test blocks the merge (PR #24, D-01); approved PRs #20 and #22
- Beytullah and Gökhan: SETUP-01 (repository, branch protection and board access), still open at the end of the week because the instructor hadn't accepted the invitation
- Kerem: nothing recorded on GitHub this week

Numbers: the cards finished this week are counted in Week 2 and, for KANBAN-01, in Week 3.

Week 1 checkpoint (assignment section 10): in place were the team, the method, the stack, the shared tools, cards with acceptance criteria and a basic CI check. Missing were the client, the bounded MVP, the risks and the first elicitation. They came with SCOPE-01 (12-13) and REQUIREMENTS-01 (12-17).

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