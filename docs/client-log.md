# Client log

Card: REQUIREMENTS-01 (#4).

Every session with the client, and every question the client hasn't answered yet. The client is simulated: team members take turns playing the store's owner ([client.md](client.md)), and each session record names who played it. The session records hold what was said.

## Assumptions

Until the client answers a question, the cards use the value in this table. A-01 to A-08 are questions Q1 to Q8 from the [architecture note](design/architecture-note.md#open-questions). A-09 to A-11 were found while preparing the first interview, A-12 while checking the cards after it, and A-13 while writing the requirements baseline (REQUIREMENTS-02).

REQUIREMENTS-02 depends on all of them, so it isn't repeated in each row.

| ID | Question | Value we use | Cards that depend on it | If the answer is different | Status |
|---|---|---|---|---|---|
| A-01 | Is day 14 still allowed, and how are days counted? | Yes. The delivery day is day 0 and day 14 is the last day: for a delivery on 1 March, 15 March is accepted and 16 March is rejected. | RETURN-01, RETURN-06 | RETURN-01's date examples and sequence diagram 2 change. | Confirmed, S1-6. For laptops, changed by CH-1 to day 30, counted the same way ([change request](#change-request-during-return-06-a-longer-return-window-for-laptops)); the answer stays for every other category |
| A-02 | After a rejection, can the customer request a return again for the same item? | No | RETURN-01 | The one-return-per-order-line constraint (architecture note D5) and the class, sequence and state diagrams change. | Confirmed, S1-7 |
| A-03 | Can every staff account approve and restock? | Yes | RETURN-03, RETURN-04, UI-02; USER-01 (Done) | A third role is needed. USER-01 only has customer and staff. | Confirmed, S1-9 |
| A-04 | If payment fails, is the order cancelled and the stock released? | It doesn't happen: the simulated payment always succeeds. | ORDER-03 | Order cancellation with stock release is a deferred feature, so this is a scope change. | Confirmed for the first version, S1-4 |
| A-05 | Can part of an order line be returned? | No, only the whole line | RETURN-01, RETURN-04 | Partial-line returns are a deferred feature, so this is a scope change. | Confirmed for the first version, S1-8 |
| A-06 | When does an order become Delivered? | When the simulated delivery service marks it. That date starts the return window. | ORDER-03, RETURN-01 | Who triggers the last order step changes, and with it the first day of the window. | Confirmed, S1-5 |
| A-07 | Can visitors browse the catalogue without signing in? | Yes | UI-01; CATALOG-01 (Done) | `/products` has to check the session. Today it is open to everyone. | Confirmed, S1-2 |
| A-08 | Who decides that a returned item is fit for stock? | Staff, when they restock the item or close the return | RETURN-04, RETURN-05, UI-02 | An extra status between Approved and Restocked may be needed, which changes the state diagram. | Confirmed, S1-10 |
| A-09 | At what time does day 14 end? | At midnight at the end of day 14, in the store's local time (Turkey, UTC+3) | RETURN-01, RETURN-06 | The boundary tests for the window change. | Confirmed, S1-6 |
| A-10 | Can one order contain several products, and what happens if one of them is short? | Yes, and it is all or nothing: if one product is short, the whole order is rejected and no stock changes (sequence diagram 1). | ORDER-01, ORDER-03, RETURN-01, UI-01 | ORDER-01 and sequence diagram 1 change. ORDER-01's and UI-01's criteria only cover one product so far. | Confirmed, S1-3 |
| A-11 | What happens to an Approved return if the item never comes back? | Staff can close it by hand as never received, and the stock doesn't change. There is no automatic time limit. (Before S1-10: it stays Approved.) | RETURN-04, RETURN-05, UI-02 | The existing Approved → Closed step covers it, so the state diagram stays the same. RETURN-04 needs a "never received" criterion. An automatic time limit would change the state diagram. | Changed, S1-10 |
| A-12 | If a return was closed because the item never arrived, can the customer request a return for that item again? | No. An item can only have one return request. | RETURN-01 | RETURN-01's criterion for Closed returns, the one-return-per-order-line constraint (architecture note D5) and the class, sequence and state diagrams change. | Confirmed, S2-9 |
| A-13 | When do staff reject a Requested return, now that the item's condition isn't judged at the request (S2-10)? | Only when the customer says, before the decision, that the request was a mistake, and always with a reason the customer sees. Everything else is approved. (Before the answer: only in cases the system can't check, such as a request the owner knows is a mistake.) | RETURN-03 | If staff never reject, the Rejected status and RETURN-03's rejection criteria can go, and the state diagram changes. | Changed (narrower), [question during RETURN-03](#question-during-return-03-when-do-staff-reject-a-return). Found by REQUIREMENTS-02 (conflict K-5 in [srs.md](srs.md#conflicts-ambiguities-and-how-they-were-resolved)) |

**When the client answers:** set Status to `Confirmed` or `Changed`, with the question that settled it (for example `Confirmed, S1-6`). If the value changed, write the new value in the row, update the cards that depend on it and comment on each with a link to the session (working agreement, "Changing a card's criteria").

## Sessions

Newest on top.

### Try-out of v1.0.0 during RELEASE-01

| | |
|---|---|
| Date | 2026-12-30, 20:34 |
| Where | The owner tried the release alone and answered in writing, on card RELEASE-01 (#39) |
| Client | Gökhan Koray Bülbül in role as the store's owner (simulated client) |
| Team members | Beytullah (asks and writes the record) |
| Why it was asked | RELEASE-01 needs the client's acceptance of, or feedback on, the release. |

| Question | Answer |
|---|---|
| Order as a customer, ship and deliver as staff, request a return and decide it. Does it work? | "I placed an order for a laptop and a mechanical keyboard, marked it as shipped and delivered, requested a return for the laptop, and approved the return as staff. All steps worked successfully. Stock quantities, return deadlines, and return statuses were displayed correctly." |
| Do you accept the release? Is anything missing or bad? | "I accept v1.0.0 without conditions." |

The owner named nothing missing ([card comment](https://github.com/GKB-Ninja/TechOne/issues/39#issuecomment-8229468434)). The [known limitations](releases.md#known-limitations-of-v100) stay as they are.

### Questions during UI-01: CR-12 and the browser pages

| | |
|---|---|
| Date | 2026-12-30 |
| Where | Written, on card UI-01 (#42), after the requirements baseline was tagged |
| Client | Beytullah Arslan in role as the store's owner (simulated client) |
| Team members | Gökhan (asks, [questions](https://github.com/GKB-Ninja/TechOne/issues/42#issuecomment-8207515398)), Kerem (writes the record) |
| Why it was asked | Two changes after the baseline (`requirements-baseline-1`) need the owner's decision before any code: CR-12, which the owner asked for in session 2 and let wait on 2026-12-27 (R2-3), and the browser pages, which the team deferred on 2026-12-27 and wants back because there is time now. They are CH-2 and CH-3 in the [change log](change-log.md). |

| Question | Answer |
|---|---|
| CR-12: a refused order names every short product and how many are left. Do you want it in this version, and why? | "Accepted. On 27 December I said it could wait, because the rules came first. The rules work now. My customers don't know product numbers, so a number tells them nothing. If they see the name and how many are left, they can order fewer or choose something else instead of calling me. If two products are short, name both, so they don't get refused twice. A refused order still changes nothing." |
| The customer and staff pages come back. Do you agree, and what must they show first? | "Accepted. I accepted a version without pages because time was short, not because I didn't want them. My customers and my staff can't use the store without pages. They can be plain. The rules still come first: if a page isn't ready in time, leave it for later and don't hold up the delivery." First: "for customers, the products with price and stock, and ordering, with a clear reason when an order is refused. After that, their orders with the last return day of each item, and their returns. For staff, the returns waiting for a decision, then recording the item when it arrives, marking orders as shipped and delivered, and changing stock." |

The owner added: "Nothing else." ([card comment](https://github.com/GKB-Ninja/TechOne/issues/42#issuecomment-8208407782))

The answers are CH-2 (CR-12) and CH-3 (the pages) in the [change log](change-log.md), both accepted on 2026-12-30.

### Change request during RETURN-06: a longer return window for laptops

| | |
|---|---|
| Date | 2026-12-29 |
| Where | Written, on card RETURN-06 (#36), after the requirements baseline was tagged |
| Client | Gökhan Koray Bülbül in role as the store's owner (simulated client) |
| Team members | Kerem (asks and writes the record) |
| Why it was asked | RETURN-06, the topic's change challenge (assignment section 13): one product category gets its own return rule. The baseline (`requirements-baseline-1`) has one rule for everyone, so this is the first change through the [change log](change-log.md) (CH-1). |

| Question | Answer |
|---|---|
| Which category gets its own rule? | "Laptops. Displays and Accessories keep their 14 days." |
| How long is the new window? | "30 days, counted the same way. A laptop delivered on 1 March can be returned until the end of 31 March; a request at 00:00 on 1 April is refused." |
| Why? | "A laptop is the most expensive thing I sell, and customers can't try it before they buy it online. Two weeks is short to find out whether it suits their work. I'd rather give them more time than lose the sale." |
| An order with products from two categories? | "Each line shows its own last day. One date for the whole order would be wrong for one of the items." |
| Orders delivered before the change? | "The new rule applies to every request made after the change, whenever the order was delivered. A customer whose 14 days are over can still ask until day 30, even if they were refused before for being late." |
| Does anything else change? | "No, only the window changes. It is still one request per item, for the whole line, and staff decide and restock as before. The 14 days staff wait for an approved item to arrive (BR-1) stay the same too." |

The owner added: "This changes what I said in S2-7, '14 days is 14 days for everyone'. The rest of that answer stays: the rule is the same for every customer, and nobody can get around it, not even me." ([card comment](https://github.com/GKB-Ninja/TechOne/issues/36#issuecomment-8188974641))

The request is CH-1 in the [change log](change-log.md), with its impact. The owner accepted it on 2026-12-30 ([decision](https://github.com/GKB-Ninja/TechOne/pull/66#issuecomment-8204980746)).

### Review of the SRS during REQUIREMENTS-04

| | |
|---|---|
| Date | 2026-12-29 |
| Where | Written, on PR #62 |
| Client | Gökhan Koray Bülbül in role as the store's owner (simulated client) |
| Team members | Kerem (asked the questions and records the decisions) |
| Technique | Review of the SRS against seven criteria, and seven questions on the decisions it rests on |

The owner confirmed the rules the SRS rests on (Q1 to Q7) and found seven issues. Three are views he wants later: they are deferred as CR-18 to CR-20. The issues, his answers and our decisions are in the [review record](srs-review.md).

### Question during RETURN-03: when do staff reject a return?

| | |
|---|---|
| Date | 2026-12-29 |
| Where | Written, on WhatsApp, while building RETURN-03 (#13) |
| Client | Gökhan Koray Bülbül in role as the store's owner (simulated client) |
| Team members | Beytullah (asks and writes the record) |
| Why it was asked | A-13 was still open: after S2-10 it wasn't clear when staff would reject a Requested return at all. The system already refuses a late request, an order that isn't delivered and a second request. |

| Question | Answer |
|---|---|
| In which case do staff reject a return that is waiting for a decision? | "Only when the customer tells us the request was a mistake before we've decided on it, for example they picked the wrong item or want to keep it. Staff first tell them that a rejection is final for that item, then reject it with a reason the customer sees. Staff approve everything else. Damage is checked when we open the parcel, not before." |

| Decision | Decided by | Reason | What we change |
|---|---|---|---|
| Staff reject a Requested return only when the customer says it was a mistake, and first tell them that this is final for the item. They approve every other one. | Store owner (simulated) | The system already refuses the requests that break a rule, and the item's condition is judged once, when the parcel is opened (S2-10). | A-13 is narrower now; staff rule BR-3 and conflict K-5 in [srs.md](srs.md). RETURN-03's criteria and the state diagram stay the same. |

### Question round during REQUIREMENTS-02

| | |
|---|---|
| Date | 2026-12-27 |
| Where | Written, in the team's WhatsApp group |
| Client | Beytullah Arslan in role as the store's owner (simulated client) |
| Team members | Kerem (asks and writes the record) |
| Technique | Written questions about the draft requirements baseline (then `requirements.md`, now [srs.md](srs.md)) |
| Why it was asked | The baseline needs the client's agreement on the priorities, on two conflicts left open by session 2, and on the measurement conditions the team proposed. |

Every client answer from this round is in the table below. The questions were part of one message to the whole team, and Beytullah answered it in one reply. In the review of PR #56 Beytullah confirmed that R2-1 to R2-4 are the answers given as the client ([review](https://github.com/GKB-Ninja/TechOne/pull/56#pullrequestreview-6523784622)).

The same message also asked the team about its own plan: the browser pages, error codes, card order, reviews and notes. Those are team decisions, not client answers, so they are in the [Week 6 notes](weekly-notes.md#week-6-2026-12-29) and, for the pages, in [scope.md](scope.md#if-we-run-out-of-time).

| # | Question | Answer |
|---|---|---|
| R2-1 | Are the priorities right: Must for goals 1–3 (stock and orders, the return rule, staff decisions and restock), Should for goal 4 (the customer's own views)? | Yes, but the order steps with the delivery date and the return status changes are Must too, because the return rule depends on them. Only the customer's own views are Should. |
| R2-2 | For counter sales and deliveries, may staff add or subtract an amount of stock instead of typing a new total? | Yes. How INVENTORY-01 builds it is up to the team member who has it. |
| R2-3 | Can naming each short product and its stock in a refused order (CR-12) wait for a later version? | Yes. |
| R2-4 | Do the measurement conditions for the non-functional requirements fit (20 customers and 40 products for response time, 2 new staff members for the first return, 100 repeated runs for concurrent orders, the password rules)? | Yes. For response time the test needs 40 products with plenty of stock: the seed has 6 products and 46 units, which would run out at once. |
| R2-5 | When would staff reject a Requested return (A-13)? | Not answered in this round. Answered on 2026-12-29: [question during RETURN-03](#question-during-return-03-when-do-staff-reject-a-return). Gökhan Koray played the client instead of Beytullah, who was building RETURN-03. |

| Decision | Decided by | Reason | What we change |
|---|---|---|---|
| The order steps and the return status changes are Must. | Store owner (simulated) | The return rule depends on them. | Priorities in [srs.md](srs.md) |
| Staff add or subtract an amount of stock. | Store owner (simulated) | Confirms S2-4. | SR-9, SR-10; INVENTORY-01's criteria (K-2) |
| CR-12 is deferred. | Store owner (simulated) | The rules come first (S1-12). | SR-7 deferred; [scope.md](scope.md#deferred-features) |
| The team's measurement conditions are accepted, with 40 products and enough stock for the response-time test. | Store owner (simulated) | Without enough stock the test measures refusals, not orders. | NFR-1 to NFR-4; TEST-01 loads its own test data |

### Session 2: prototype walkthrough

| | |
|---|---|
| Date and time | 2026-12-19, questions sent at 22:40; all answers, including the follow-up S2-10, received by 23:10 |
| Where | Written, on WhatsApp |
| Client | Gökhan Koray Bülbül in role as the store's owner (simulated client) |
| Team members | Beytullah (asks and writes the record) |
| Technique | Prototype walkthrough: the owner first saw the running app, then answered prepared questions about it and about returns |
| Prepared with | The questions [saved for session 2](#saved-for-session-2), the assumptions above and the running app on `main` at dd0deae (the merge of PR #52, CI run #96) |

What the owner saw: the catalogue at `/products` with stock and a sold-out product; a customer ordering 2 mechanical keyboards, with their stock going from 8 to 6; an order that was too large rejected with "Not enough stock for product <id>" (the number came from Beytullah's local database; the seed doesn't fix the ids) and nothing changed; a staff account refused with "Only customers can order". Returns are not built yet, so the return questions are about how the owner wants them to work.

Left out on purpose, as in session 1: a different return rule for one product category (RETURN-06, the topic's change challenge).

#### Questions and answers

**Orders**

**S2-1. Does the order flow you saw fit your store? Is anything missing?**
- Answer: Yes. Not selling what I don't have matters most, and the order for 999 changed nothing. The stock went down when the order was placed, with no "we'll fix the spreadsheet later". Missing: the error gives the product's number, not its name, and the customer doesn't know the number. It should name the product and say how many are left. After Created nothing happens yet (paid, shipped, delivered), and returns can't start without delivery. The customer should also see their orders later, but that matters least and the pages can come later.

**S2-2. Tell us about a time the store sold something it didn't have. What happened next?**
- Answer: On a campaign day last year we sold the last 27-inch monitor at the counter while another member of staff took a phone order for the same monitor. Both were going to enter their sale in the spreadsheet later. The phone customer paid by bank transfer, and the next day the shelf was empty. I apologised and sent the money back by hand. The supplier needed a week, the customer bought elsewhere and wrote a bad review. Saying "we don't have it" when the order is placed is always better than apologising later. Stock must go down the moment the order is placed.

**S2-3. One item is left and two customers order it at the same time. What should happen, and what should the customer who misses out see?**
- Answer: Whichever order is processed first gets it; I don't care who clicked first. The other one doesn't get it. Stock never goes below zero and the same item is never sold twice. The customer who misses out sees which product is sold out, by name, that no order was created and nothing was taken. If the order had other products, they weren't ordered either, because I don't want half orders. They can order again without it. No waiting list or "tell me when it's back" for now. The product should show as sold out in the list straight away.

**S2-4. Does "staff can't place orders" fit your decision?**
- Checks: the answer Kerem gave during ORDER-01 ([below](#question-during-order-01-can-staff-order))
- Answer: Yes. Ordering is the customer's job; staff who want to buy use a customer account with another e-mail address. Most orders come by phone today. In the first version staff don't order for a phone customer; we send the customer to the site. Ordering for a customer can come later. For counter sales, staff lower the stock by hand, as they do in the spreadsheet today.
- Corrected by the owner on 2026-12-20 (review of PR #53): "lower the stock by hand" means subtracting what was sold, not typing a new total.

**Returns**

**S2-5. A customer wants to send something back. Walk us through it, from their first message until it's finished.**
- Answer: (1) The customer signs in, opens a delivered order, picks the item and requests a return for the whole line. They could write a short reason, useful for staff, but that can wait if it's extra work. (2) The system checks that the order is theirs, that it was delivered, that 14 days haven't passed and that the item has no earlier request. Then the request is Requested. (3) Staff see it in the list of waiting requests and approve or reject it. A rejection has a reason the customer sees. Every decision saves who made it and when. (4) If approved, the customer sends the item or brings it in. (5) The member of staff who opens the parcel checks it. Complete and undamaged: back in stock, once. Damaged or incomplete: the return is closed and stock stays the same. Never arrived: closed as never received, stock stays the same. (6) It ends at Restocked or Closed. The customer sees every step. Money is refunded by hand for now.
- Changed by S2-10: no reason field in the first version.

**S2-6. The customer is still in time. When would you refuse a return anyway?**
- Answer: In time and really their item: staff don't refuse because they don't like the reason. The item's condition is checked when the parcel is opened, not at the request. I'd refuse only when the customer writes that they broke or dropped it themselves (a repair, outside this system), when the item already had a request (the system should block it), or when the request asks for something the system doesn't accept, such as one of three cables. Every refusal needs a reason the customer sees.
- Changed by S2-10: the owner withdrew the "broke it themselves" case.

**S2-7. A customer comes on day 15, with the item boxed and undamaged. What do you do? Any exceptions?**
- Answer: No exceptions; 14 days is 14 days for everyone. Delivered on 1 March, the last day is 15 March; the 16th is too late. The system shouldn't accept the request at all, and there should be no button for staff or for me to get around the rule. If I make one exception, everyone wants one. If I change the rule one day, I change it for everyone. The customer should see clearly which day was the last, so they understand the refusal.

**S2-8. While a return is open, what does the customer need to see so they don't have to call you? Should they see the last day they can return an item?**
- Answer: Which order and which item; the current status and the date of each change; the reason if it was rejected; what to do if it was approved (send the item or bring it in); why it was closed (damaged, never arrived). Not which member of staff decided: that is recorded for me. The last return day, yes: every delivered order should say "You can return until 15 March", and afterwards "The return window ended on 15 March". Most calls are "can I still return this?".

**S2-9. You closed a return because the item never arrived. A week later the customer brings it in. What do you do? Does it matter whether the 14 days are over?**
- Checks: A-12
- Answer: I don't open a new return. One request per item, whatever its result, as I said for rejections, or every closed return opens again. The 14 days don't change the answer. To be fair, two things: staff wait a reasonable time before closing a return as never received, at least 14 days after the approval. That is my rule for staff; I don't want the system to do it automatically. And at approval the customer sees that they must send the item and that the return is closed if it doesn't arrive. A parcel lost by the courier is between me and the courier, not a new return.

**Decision on a conflicting expectation**

**S2-10 (follow-up question, asked after the answers to S2-1 to S2-9, answered by 23:10). In S2-5 you said the customer could write a short reason, but it can wait if it's extra work. In S2-6 you said you'd refuse a return if the customer wrote that they broke the item themselves. Without a reason field we can't make that refusal. Which one for the first version?**
- Options: (A) an optional reason field; staff see it and may refuse, with a reason, when the customer says they broke the item. (B) No reason field; no refusal because of the item's condition at the request; the item is checked when the parcel is opened, and a damaged item closes the return with stock unchanged.
- Answer: B. This withdraws the "broke it themselves" refusal from S2-6; the two don't go together. The item's condition is judged once, in one place, by the member of staff who opens the parcel; judging from what the customer wrote means two members of staff can read the same sentence differently, and I want one rule for everyone. The result is the same: a damaged item closes the return and stock doesn't change. Correct rules come before new fields, as I said in session 1. The cost is that a customer may send an item they broke themselves for nothing; I accept that for the first version. Write the reason field down as waiting for a later version.

#### Findings

| # | Finding | From | What it affects (assumption, card or file) |
|---|---|---|---|
| F-14 | The prototype's order behaviour fits the owner: stock goes down the moment the order is placed, and a rejected order changes nothing. The store once sold its last 27-inch monitor twice (counter and phone) because the spreadsheet was updated later. | S2-1, S2-2 | Confirms ORDER-01 and CR-5; ORDER-02 |
| F-15 | A rejected order should name the short product by its name and say how many are left. ORDER-01's 409 answer gives only the product id. | S2-1, S2-3 | UI-01; ORDER-01's answer (Done, so a change goes through a new card) |
| F-16 | The order steps after Created and the customer's own order list are missing. Returns can't start without delivery. The list matters least. | S2-1 | ORDER-03 (next on the critical path) |
| F-17 | When two customers order the last item, the order processed first gets it, the other is rejected whole, stock never goes below zero, and the product shows as sold out at once. No waiting list for now. | S2-3 | ORDER-02, UI-01, scenario SC-1 |
| F-18 | Staff can't order: confirmed. Most orders come by phone today, but in the first version staff don't order for a customer; customers are sent to the site. For counter sales staff subtract what was sold from the stock by hand. | S2-4 | Confirms CR-4 and architecture note D9; ordering for a customer is deferred (`scope.md`); counter sales: INVENTORY-01 sets an absolute value, which is open (below) |
| F-19 | The owner's return flow matches the planned one: request with checks, staff decision with who and when, send or bring the item, check on unpacking, Restocked or Closed. Refunds stay manual. | S2-5 | Confirms RETURN-01 to RETURN-05 and the ReturnRequest state diagram |
| F-20 | The owner first wanted an optional reason field (S2-5) and to refuse when a customer says they broke the item (S2-6). These conflict; he chose no reason field and no refusal because of condition at the request (S2-10). | S2-5, S2-6, S2-10 | RETURN-01, RETURN-03; the reason field is deferred (`scope.md`) |
| F-21 | In time, staff don't refuse a return because they dislike the reason. The other refusal cases (a second request for the same item, part of a line) are blocked by the system. Every refusal still needs a reason the customer sees. | S2-6 | RETURN-03; F-7 |
| F-22 | No exceptions to the 14 days, and no override for staff or the owner. The system doesn't accept a request on day 15. | S2-7 | Confirms CR-6 and A-01; RETURN-01 |
| F-23 | What the customer sees on a return: order and item, status with the date of each change, the refusal reason, what to do after approval, why it was closed. Not who decided; that is recorded for the owner. Every delivered order shows the last return day, and after it the day the window ended. | S2-7, S2-8 | RETURN-05, UI-01; CR-7 stays for the owner |
| F-24 | One request per item, whatever the result and whether or not the 14 days are over. Staff wait at least 14 days after approval before closing a return as never received; this is a rule for staff, not done by the system. At approval the customer sees that the return closes if the item doesn't arrive. | S2-9 | A-12 confirmed; RETURN-04, RETURN-05 |

#### Requirement candidates

| ID | Candidate | From |
|---|---|---|
| CR-12 | When an order is rejected for lack of stock, the answer shall name each short product and say how many of it are left. | F-15, F-17 |
| CR-13 | When two orders need the last units of a product, the system shall accept the order processed first and reject the other whole. Available stock shall never go below 0. | F-14, F-17 |
| CR-14 | For every delivered order, the customer shall see the last day a return can be requested, and after that day, the day the window ended. | F-22, F-23 |
| CR-15 | No user, customer or staff, shall be able to accept a return request after the return window. | F-22 |
| CR-16 | For each return, the customer shall see the order and item, the current status with the date of every change, the reason for a rejection, what to do after approval, and why it was closed. The customer shall not see which member of staff decided. | F-23 |
| CR-17 | When a return is approved, the customer shall see that they must send or bring the item, and that the return will be closed if it doesn't arrive. | F-24 |

#### Decisions

| Decision | Decided by | Reason | What we change |
|---|---|---|---|
| No return reason field in the first version. A return isn't refused because of the item's condition at the request; the condition is checked when the parcel is opened (S2-10). The "broke it themselves" refusal in S2-6 is withdrawn. | Store owner (simulated) | One check of the item's condition, in one place, gives every customer the same rule. A damaged item still closes the return with stock unchanged. Correct rules come before new fields. | The reason field is a deferred feature in [scope.md](scope.md#deferred-features). RETURN-01's and RETURN-03's criteria stay as they are. |
| A-12 keeps its value: one request per item. | Store owner (simulated) | Otherwise every closed return could be opened again. | Status set to `Confirmed, S2-9` |
| Staff can't place orders, including for phone customers in the first version. | Store owner (simulated) | Ordering is the customer's action. | Confirms the ORDER-01 answer; ordering for a customer is a deferred feature in [scope.md](scope.md#deferred-features) |
| No exceptions to the return window. | Store owner (simulated) | One rule for everyone. | Nothing: CR-6 and RETURN-01 already reject day 15 |

#### Still open after this session

- **Set or subtract stock** (decided by REQUIREMENTS-02, K-2: staff add or subtract an amount, SR-9): for counter sales the owner subtracts what was sold (S2-4, corrected), but INVENTORY-01 set an absolute value then. A set can overwrite an order's reservation and oversell (staff read 2, an order takes 1, staff type 1). For INVENTORY-01 and REQUIREMENTS-02.
- **When staff reject a Requested return** (REQUIREMENTS-02 keeps the rejection with a reason and asks the client, A-13; answered on 2026-12-29 during RETURN-03): after S2-10 it is unclear when staff would reject one at all, although F-7 and RETURN-03 expect rejections with a reason. Ask in the next session.
- **Where the staff rule from F-24 is written down** (REQUIREMENTS-02: rule BR-1 for staff, not enforced by the system) (wait at least 14 days after approval before closing as never received): REQUIREMENTS-02 decides.
- **CR-12 names each short product** (REQUIREMENTS-02, K-3: SR-7, deferred to a later version, R2-3; built in UI-01 on 2026-12-30 after the owner asked for it again, change CH-2), but `OrderService` stopped at the first short line then. A note for REQUIREMENTS-02.

### Saved for session 2

Easier to answer once the owner has something to look at. All of them were asked in [session 2](#session-2-prototype-walkthrough) (S2-2, S2-5, S2-6, S2-8, S2-9, S2-4).

- Tell us about a time the store sold something it didn't have. What happened next?
- A customer wants to send something back. Walk us through it, from their first message until it's finished.
- The customer is still in time. When would you refuse a return anyway?
- While a return is open, what does the customer need to see so they don't have to call you? Should they see the last day they can return an item?
- You closed a return because the item never arrived. A week later the customer brings it in. What do you do? Does it matter whether the 14 days are over? (Checks A-12)
- Confirm the answer below that staff accounts can't order: Kerem gave it while also building ORDER-01.

### Question during ORDER-01: can staff order?

| | |
|---|---|
| Date | 2026-12-16 |
| Where | Written, while building ORDER-01 (#8) |
| Client | Kerem Özakça in role as the store's owner (simulated client) |
| Why it was asked | `POST /orders` needed an answer for a signed-in staff account. CR-4 says "Only a signed-in customer shall be able to order", but staff accounts were not asked about in session 1. |

| Question | Answer |
|---|---|
| May a staff account place an order? | No, only customers order. A staff member who wants to buy uses a separate customer account with another e-mail address. A real customer never becomes staff. |

| Decision | Decided by | Reason | What we change |
|---|---|---|---|
| Staff accounts can't place orders. | Store owner (simulated) | Ordering is a customer's action, and anyone can have a customer account. | ORDER-01 (PR #51): `POST /orders` answers 403 to staff; [architecture note](design/architecture-note.md) D9. CR-4 now also covers staff. Accounts come from the seed data, so a staff member's customer account is added in `R__seed_data.sql`. |


### Session 1: first interview
| | |
|---|---|
| Date, time and length | 2026-12-15, 22:05, 32 mins |
| Where | MS Teams |
| Client | Kerem Özakça in role as the store's owner (simulated client) |
| Team members | Beytullah (asks), Gökhan (takes notes) |
| Technique | Interview with prepared open questions and follow-ups |
| Prepared with | [client.md](client.md) and the assumptions above |

How we ask: the open question first. After the answer, we read out our assumption, if there is one, and ask whether it fits and why. Answers are written as the owner gave them, translated into English if needed.

Left out on purpose: a different return rule for one product category. It is the topic's change challenge (RETURN-06) and comes in after the requirements baseline. If the owner brings it up himself, we write it down as a finding.

#### Questions and answers

S1-6 means session 1, question 6.

**The store today**

**S1-1. Our profile says how the store works today. What is wrong or missing in it?**
- Follow up: roughly how many products, how many staff, and how many orders on a normal day?
- Answer: That's about right. I have around 40 products, three staff besides me, and 10 to 15 orders on a normal day, most of them by phone.

**Orders**

**S1-2. Who should be able to see your products, prices and stock?**
- Checks: A-07
- Answer: Anyone. My prices are in the shop window anyway. They only need an account to order.

**S1-3. A customer wants a laptop and a mouse in one order, but the mouse is sold out. What should happen?**
- Checks: A-10
- Answer: Don't send half an order. Tell them the mouse is gone and let them order again without it.

**S1-4. A customer's payment doesn't go through. What should happen to the order, and to the item we were holding for it?**
- Follow up, after the answer: payment is simulated and always succeeds in the first version. Can this wait until later?
- Checks: A-04
- Answer: Cancel the order and put the item back on sale straight away. If payment can't fail in the first version, that can wait.

**S1-5. How do you know that an order has reached the customer?**
- Checks: A-06
- Answer: The delivery company tells us. I go by the day they handed it over, not the day we sent it.

**Returns**

**S1-6. How long does a customer have to ask for a return, and from which day do you count?**
- Follow up: an order was delivered on 1 March at noon. What is the last day you'd accept? And at 23:30 on that day?
- Checks: A-01, A-09
- Answer: Fourteen days, and the day it arrives doesn't count. If it was delivered on 1 March, the last day is 15 March, and 23:30 that night is still in time. On the 16th it's too late.

**S1-7. You refused a return, and the same customer asks again for the same item. What do you do?**
- Checks: A-02
- Answer: The answer stays no, or they'll keep asking until someone says yes. But they have to see why we refused.

**S1-8. Someone ordered three of the same cable and wants to send one back. What do you tell them?**
- Follow up, after the answer: the first version only takes back the whole line, so all three. Can returning one of them wait until later?
- Checks: A-05
- Answer: I'd rather take the one cable back. All three or nothing is clumsy, but I can live with it in the first version.

**S1-9. Who in the store may say yes or no to a return, and who may put the item back in stock?**
- Follow up: why them?
- Checks: A-03
- Answer: Any of my staff, for both. There are only three of them and I trust them. What I want is a name and a time next to every decision.

**S1-10. A returned item arrives. Who looks at it, and what decides whether it can be sold again?**
- Follow up: what if you approved the return and the item never arrives?
- Checks: A-08, A-11
- Answer: Whichever of my staff opens the parcel checks it. If it's complete and undamaged, it goes back on sale. Anything else doesn't. If it never arrives, my staff should be able to close the return. I don't want it open forever.

**Quality and priorities**

**S1-11. On your busiest day, how many people would be ordering at the same time, and how long would they wait for a page before giving up?**
- Follow up: a new staff member handles their first return without help. How long may it take?
- Answer: On a campaign day, maybe 20 people at once. If a page takes more than two seconds, they leave. A new staff member should finish their first return in five minutes without asking me.

**S1-12. If we can't finish everything by 1 January, what must be there, and what could wait?**
- Follow up: which of your four goals ([client.md](client.md#goals)) matters most to you, and which least?
- Follow up: in the first version an approved return doesn't move any money back. Can refunds wait until later?
- Follow up: is there anything we should have asked you and didn't?
- Answer: Never selling what I don't have comes first, then one return rule for everyone. Following orders online matters least to me. The pages can be plain, and if time runs out I'd rather have the rules right and get the pages later. Refunds can wait too, we'll do those by hand. I can't think of anything you missed.

#### Findings

What we learned, in our words. One row per finding.

| # | Finding | From | What it affects (assumption, card or file) |
|---|---|---|---|
| F-1 | The store has about 40 products, three staff besides the owner, and 10 to 15 orders on a normal day. | S1-1 | `client.md`; data size for the performance requirement (REQUIREMENTS-02) |
| F-2 | Anyone may see products, prices and stock. An account is only needed to order. | S1-2 | A-07 confirmed; UI-01 |
| F-3 | The owner doesn't want part-orders. One short product stops the whole order. | S1-3 | A-10 confirmed; ORDER-01 and UI-01 need criteria for several products |
| F-4 | A failed payment should cancel the order and release the stock, but this can wait. | S1-4 | A-04 confirmed for the first version; order cancellation stays deferred |
| F-5 | The return window starts on the day of delivery, not the day of shipping. | S1-5 | A-06 confirmed; ORDER-03 |
| F-6 | Day 14 is included, until midnight. | S1-6 | A-01 and A-09 confirmed; RETURN-01 |
| F-7 | A refusal is final, but the customer must see the reason. | S1-7 | A-02 confirmed; RETURN-01, RETURN-03 |
| F-8 | The owner would rather take back single units. He accepts whole-line returns in the first version. | S1-8 | A-05 confirmed for the first version; partial-line returns stay deferred |
| F-9 | Every staff member may decide and restock. The owner wants a name and a time on every decision. | S1-9 | A-03 confirmed; RETURN-03, RETURN-04, RETURN-05 |
| F-10 | "Fit for stock" means complete and undamaged. The staff member who opens the parcel decides. | S1-10 | A-08 confirmed; RETURN-04 |
| F-11 | An approved return whose item never arrives shouldn't stay open forever. Staff should be able to close it. | S1-10 | A-11 changed; RETURN-04, RETURN-05, UI-02 |
| F-12 | On the busiest day about 20 people order at once, and they leave after two seconds of waiting. A new staff member should finish a first return in five minutes. | S1-11 | Performance and usability requirements (REQUIREMENTS-02), TEST-01 |
| F-13 | Goal 1 matters most, then goal 2. Goal 4 matters least. The rules come before the pages, and refunds can wait. | S1-12 | Priorities in REQUIREMENTS-02; the time fallback and the deferred features in `scope.md` stay as they are |

#### Requirement candidates

Candidates, not approved requirements: REQUIREMENTS-02 decides. CR-1 to CR-3 are in the [proposal](proposal.md#three-candidate-requirements).

| ID | Candidate | From |
|---|---|---|
| CR-4 | Anyone shall be able to see the products, prices and stock without signing in. Only a signed-in customer shall be able to order. | F-2 |
| CR-5 | If any product in an order is short, the system shall reject the whole order, create no order and leave all stock unchanged. | F-3 |
| CR-6 | The system shall accept a return request until midnight at the end of day 14 in the store's local time, where the delivery day is day 0. (Makes CR-2 more exact.) | F-6 |
| CR-7 | The system shall save who made each return status change, and when. | F-9 |
| CR-8 | Staff shall put a returned item back in stock only if it is complete and undamaged. | F-10 |
| CR-9 | Staff shall be able to close an Approved return whose item never arrived. The stock shall stay unchanged. | F-11 |
| CR-10 | With 20 customers using the store at the same time and 40 products in the catalogue, the system shall answer 95% of catalogue and order requests within 2 seconds. | F-1, F-12 |
| CR-11 | A staff member using TechOne for the first time shall be able to finish a return within 5 minutes, without help. | F-12 |

#### Decisions

| Decision | Decided by | Reason | What we change |
|---|---|---|---|
| A-01 to A-10 keep their values. | Store owner (simulated) | The answers fit the values we already use. | Status set to Confirmed in the assumptions table |
| Staff can close an Approved return whose item never arrived (A-11). | Store owner (simulated) | He doesn't want returns to stay open forever. | RETURN-04 gets a "never received" criterion. The state diagram stays the same. |
| Order cancellation after a failed payment, partial-line returns and refunds stay deferred. | Store owner (simulated) | He can live without them in the first version. | Nothing: [scope.md](scope.md#deferred-features) already defers all three |
| If time runs out, the rules come before the pages. | Store owner (simulated) | Correct stock and one return rule matter more to him than the pages. | Nothing: this is already the fallback in [scope.md](scope.md#if-we-run-out-of-time) |

#### Still open after this session

- A-12, which came up after the session. The question is in the list for session 2.
- The questions saved for session 2, above. The most important one for the return rules is when the owner would refuse a return that is still in time.
- The performance candidate (CR-10) needs a test environment before it can be a requirement. REQUIREMENTS-02 sets it.