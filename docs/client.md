# Client and stakeholders

Card: REQUIREMENTS-01 (#4). Version 8, 2026-12-30.

**The client is simulated.** No real company or real customer is behind this project. The team wrote this profile for the role-play, and team members take turns playing the store's owner. What the client says in the sessions is in the [client log](client-log.md).

## The client

| | |
|---|---|
| Business | A small technology retailer with a small range of laptops, displays and accessories |
| Represented by | The store's owner |
| Played by | A member of our team, in turns: Kerem Özakça in session 1 and the question during ORDER-01, Gökhan Koray Bülbül in session 2, the question during RETURN-03, the review of the SRS in REQUIREMENTS-04, the change request during RETURN-06 and the try-out of v1.0.0, Beytullah Arslan in the question round during REQUIREMENTS-02 and the questions during UI-01. Each session record in the [client log](client-log.md) names who played the owner. The instructor allowed a team member in this role on 2026-12-09 ([scope.md](scope.md#instructor-decisions-that-affect-the-scope)); the team decided on 2026-12-19 that members take turns. |

TechOne is the name of our product, not of the store.

The member playing the owner answers in the client sessions, and when we ask a question as the client. Another team member asks the questions and writes the record, and the role-player checks it.

## Goals

The owner wants to sell online without losing control of stock and returns:

1. Never sell an item the store doesn't have.
2. Treat every return by the same rule, with a clear time limit: 14 days, or 30 days for a laptop since change CH-1 (2026-12-30, [change log](change-log.md)).
3. Let only staff decide returns and put items back in stock. A damaged item never goes back on sale, and no return adds stock twice.
4. Let customers follow their orders and returns themselves, without calling the store.

In session 1 the owner put goal 1 first and goal 2 second. Goal 4 matters least to him (S1-12).

## How the store works today

This was the starting point for the role-play. The owner confirmed it in session 1 (S1-1).

- **Sales:** customers buy at the counter, or order by phone or message. There is no online store.
- **Stock:** it is kept in one spreadsheet, which staff update when they have time. The counter and the phone can both sell the same last unit.
- **Returns:** whoever is at the counter decides. There is no written rule, so two customers with the same case can get different answers, and customers have to call to ask what is happening.
- **Returned items:** they go back on the shelf by hand. Sometimes the spreadsheet isn't corrected, or is corrected twice, and nobody writes down who decided.
- **Size:** about 40 products, three staff besides the owner, and 10 to 15 orders on a normal day, most of them by phone.

## Stakeholders

| Role | Uses TechOne? | Goals | Conflicts | Decision authority | Contact |
|---|---|---|---|---|---|
| **Store owner** (the client) | No. Affected by it: wrong stock or a wrong return costs the store money. | Goals 1–4 above | Wants strict return limits, while customers want generous ones. Wants control over who decides returns, while staff want to decide quickly. | Sets the rules: the return window, who may decide returns, and which features matter most. Accepts the release. | The member playing the owner, in turns: a session about once a week, arranged in the team's group chat |
| **Store staff** | Yes, they operate it: add or subtract stock, decide returns, restock items. | Correct stock numbers, one list of returns waiting for a decision, and clear rules to point to | Need time to check a returned item, while the customer wants a quick answer. | Decide each return and the condition of the returned item, within the owner's rules. Can't change the rules. | Through the client role-player |
| **Customer** | Yes: browses, orders, requests returns and follows them. | Get what they ordered, know whether an item can still be returned, and see where the return is | Want more time and fewer conditions than the owner may allow. | None over the rules. Decide only what they order and whether they ask for a return. | Through the client role-player |

### When they disagree

- The owner's word is final on store rules. We write the decision and the reason in the client log.
- The team decides technical questions. A technical decision that changes what customers or staff can do goes to the owner first.
- If the owner asks for something outside the [scope](scope.md), we don't promise it in the session. It goes on the board as a scope change. Once the requirements baseline is tagged, it is also a requirement change and goes into `docs/change-log.md` ([Changing the scope](scope.md#changing-the-scope)).
- If the owner hasn't answered, we use the numbered assumption in the [client log](client-log.md#assumptions) and keep the question open.

### Questions between sessions

We ask them in the team's group chat, marked as a question to the client, and copy the question, the answer and the date into the client log.

## Version history

| Version | Date | Change |
|---|---|---|
| 1 | 2026-12-16 | First version (REQUIREMENTS-01) |
| 2 | 2026-12-19 | REQUIREMENTS-03: team members take turns playing the owner (Kerem in session 1, Gökhan Koray in session 2) |
| 3 | 2026-12-28 | REQUIREMENTS-02: staff add or subtract stock instead of setting it (K-2); who played the owner now includes the question during ORDER-01 and Beytullah's question round (review of PR #56) |
| 4 | 2026-12-29 | RETURN-03: who played the owner now includes the question during RETURN-03 (review of PR #61) |
| 5 | 2026-12-29 | REQUIREMENTS-04: Gökhan Koray plays the owner in the review of the SRS. The header said version 3 since version 4 (review of PR #61) |
| 6 | 2026-12-30 | RETURN-06: goal 2 gives laptops 30 days, the owner's change request CH-1 |
| 7 | 2026-12-30 | UI-01: who played the owner now includes Beytullah Arslan in the questions during UI-01, and Gökhan Koray Bülbül in the change request during RETURN-06, which version 6 left out |
| 8 | 2026-12-30 | RELEASE-01: Gökhan Koray Bülbül plays the owner in the try-out of v1.0.0 |
