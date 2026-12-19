# Client log

Card: REQUIREMENTS-01 (#4).

Every session with the client, and every question the client hasn't answered yet. The client is simulated: team members take turns playing the store's owner ([client.md](client.md)), and each session record names who played it. The session records hold what was said.

## Assumptions

Until the client answers a question, the cards use the value in this table. A-01 to A-08 are questions Q1 to Q8 from the [architecture note](design/architecture-note.md#open-questions). A-09 to A-11 were found while preparing the first interview, and A-12 while checking the cards after it.

REQUIREMENTS-02 depends on all of them, so it isn't repeated in each row.

| ID | Question | Value we use | Cards that depend on it | If the answer is different | Status |
|---|---|---|---|---|---|
| A-01 | Is day 14 still allowed, and how are days counted? | Yes. The delivery day is day 0 and day 14 is the last day: for a delivery on 1 March, 15 March is accepted and 16 March is rejected. | RETURN-01, RETURN-06 | RETURN-01's date examples and sequence diagram 2 change. | Confirmed, S1-6 |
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
| A-12 | If a return was closed because the item never arrived, can the customer request a return for that item again? | No. An item can only have one return request. | RETURN-01 | RETURN-01's criterion for Closed returns, the one-return-per-order-line constraint (architecture note D5) and the class, sequence and state diagrams change. | Open, planned for session 2 |

**When the client answers:** set Status to `Confirmed` or `Changed`, with the question that settled it (for example `Confirmed, S1-6`). If the value changed, write the new value in the row, update the cards that depend on it and comment on each with a link to the session (working agreement, "Changing a card's criteria").

## Sessions

Newest on top.

### Saved for session 2

Easier to answer once the owner has something to look at:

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