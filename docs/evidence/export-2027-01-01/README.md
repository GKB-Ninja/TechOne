# Export of the board and key evidence, 2027-01-01

A copy of what GitHub holds outside the repository's files, so the evidence can still be read without GitHub (assignment section 15). It was read with GitHub's command-line tool on 2027-01-01, just before REPORT-02 was finished. The texts are as they were on GitHub, except that relative links are now full addresses.

| File | What it holds | Rows |
|---|---|---|
| [board.csv](board.csv) | every card with its column, assignees, labels, dates, cycle time, ticked boxes and pull requests | 31 cards |
| [card-moves.csv](card-moves.csv) | every move of a card between columns, with the time and who moved it | 202 moves |
| [cards.md](cards.md) | the text and all comments of every card, also the two that were closed as not planned | 33 cards, 103 comments |
| [pull-requests.csv](pull-requests.csv) | author, times, hours to the first review, approvals and size of every pull request | 39 pull requests |
| [pull-requests.md](pull-requests.md) | the description, reviews and comments of every pull request | 71 reviews, 47 comments |
| [ci-runs.csv](ci-runs.csv) | every run in GitHub Actions with its trigger, commit and result | 245 runs |
| [release-tests.csv](release-tests.csv) | the test results of `v1.0.0` for each test class, from the log of [run #240](https://github.com/GKB-Ninja/TechOne/actions/runs/52801482121) | 41 classes, 652 test runs |

**How to read it**

- Times are Turkey time (UTC+3).
- `github-project-automation` in the card moves is the board's own automation, for example when a merged pull request closes a card.
- The accounts in the texts, such as `customer1@techone.test`, are the synthetic test accounts.

The flow numbers in the [final report](../../final-report.md) were counted from these files. The code, the documents and their history are in the repository itself. Raw test reports are in the [saved CI reports](../ci-reports/README.md) and in the artifacts of each run.
