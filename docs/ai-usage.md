# AI usage log

The assignment asks us to record when we use generative AI, what we used it for and what we changed. One row per day.

Tool: Claude, an AI assistant by Anthropic.

| Date | Who | What we used it for | What we changed or checked |
|---|---|---|---|
| 2026-11-24 | Beytullah | First drafts of board setup texts | Rewrote them as a team and checked against the assignment |
| 2026-11-27 | Gökhan Koray | SETUP-02: drafted the CI pipeline (`.github/workflows/ci.yml`), `pom.xml`, the build smoke test `BuildSetupTest`, `docs/ci.md`, and the README's build and CI sections | We chose the stack (Java 21, Maven, JUnit 5, GitHub Actions). Checked the files against the SETUP-02 acceptance criteria and section 8 of the assignment. The first real build check is the CI run on the SETUP-02 PR, followed by the controlled failure exercise in `docs/ci.md` |
| 2026-11-29 | Beytullah | SETUP-03: first drafts of the Docker setup and the health endpoint | Chose no framework and port 4567, tested everything locally before the PR |
| 2026-12-04 | Gökhan Koray | KANBAN-03: first draft of the reworked board (cards, criteria, dependencies) and of the repo doc changes | Checked the cards against the assignment; questioned the generic criteria and confirmed from section 3 and the topic text that rule cards need explicit values |
| 2026-12-05 | Gökhan Koray | KANBAN-03: explanations of the assignment's rules on TDD evidence, assumptions, defects and CI evidence; drafts of explicit ORDER-01 and RETURN-01 criteria and the card-change rules; a warning that early CI test reports expire before grading | Kept our Week 2 entry instead of the draft's version; proposed logging all exercises in the defect log; set report retention to 90 days under SETUP-04 |
| 2026-12-06 | Gökhan Koray | KANBAN-03: reviews of our own edits to the working agreement, CI log, defect log and PR template; a procedure for recording rule breaches | Rewrote the files ourselves over several review rounds; added the expedite rule; chose retained branches over tags for Red commits |
| 2026-12-07 | Gökhan Koray | KANBAN-03: cross-check of the board against exported GitHub issues, board data and PRs; a step-by-step guide for the board and PR changes; plans for line endings and web-page commits | The exports corrected three earlier AI suggestions (SETUP-02 dates were local time, Kerem already had access, PR #23 had a real review); we added facts the AI lacked (instructor accepted on 12-05, CI-01 was created in the meeting); folded DESIGN-02 back into DESIGN-01; dropped target weeks for GitHub issue types; proposed the `.gitattributes` fix and put it on SETUP-04; edited the final files ourselves |