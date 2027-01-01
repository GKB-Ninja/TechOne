# Quick-start guide

Card: REPORT-02. Version 1, 2027-01-01, for `v1.0.0`.

For customers and staff of the store, using the browser pages. To start the app first, follow [Install a release](../README.md#install-a-release). It takes about 10 minutes.

| | Customer | Staff |
|---|---|---|
| Page | http://localhost:4567/ | http://localhost:4567/staff.html |
| Test account | `customer1@techone.test` or `customer2@techone.test` | `staff1@techone.test` |
| Password | the value of `SEED_PASSWORD` in your `.env` file | the same |

Both pages can be open at the same time, in two tabs. That is the easiest way to try the whole workflow.

## For customers

You can look at the products without signing in. To order, sign in at the top of the page.

**Place an order**

1. Type how many you want next to each product. One order can hold several products.
2. Press **Place order**. The page says "Order 1 is placed and paid." Payment is simulated, so no money moves.
3. Find the order under **My orders**. Its status goes from paid to shipped to delivered.

You get the whole order or nothing. If something is short, the page names each short product and how many are left. Your quantities stay, so you can change them and try again:

![The customer page after a refused order: nothing was taken, and the wireless mouse has 0 left](images/quick-start-order-refused.png)

**Return an item**

1. When an order is delivered, each item shows its **last return day**: day 14 after the delivery, or day 30 for a laptop. The delivery day counts as day 0, and you have until midnight.
2. Press **Request return** next to the item. You return everything you ordered of it, not a part.
3. Follow it under **My returns**. You see each change with its time, the reason if it was rejected or closed, and what to do next.

| Status | What it means for you |
|---|---|
| requested | staff haven't decided yet |
| approved | send the item to the store or bring it in. If it doesn't arrive, the return is closed |
| rejected | staff refused it, and the reason is shown. This is final for that item |
| restocked | the store got the item back in good condition. The return is finished |
| closed | the item was damaged, incomplete or never arrived. The reason is shown |

You can ask only once for each item, whatever the answer was. The store pays refunds by hand, outside this page.

![The customer page: the products, two orders with the last return day of each item, and two returns with their history](images/quick-start-customer-page.png)

## For staff

Sign in with a staff account. A customer account is refused here. Staff accounts can't order.

**Ship and deliver an order**

1. Under **Ship and deliver orders**, type the order number.
2. Press **Mark as shipped** when you hand the order to the delivery service, and **Mark as delivered** when the service says it has arrived. The customer's return window starts at that moment.

The page doesn't list orders that wait to be shipped, so ask for the order number or note it.

**Decide a return**

1. The requests are at the top, under **Returns waiting for a decision**, the oldest first.
2. Press **Approve**. **Note the return number and the date:** approved returns aren't listed afterwards.
3. Reject only when the customer says that the request was a mistake. First tell them that a rejection is final for that item. Then write the reason, which the customer sees, and press **Reject**.

**Record a returned item**

1. When the parcel arrives, open it and check the item.
2. Under **Record a returned item**, type the return number, choose what you found, and press **Record item**.

| What you found | What happens |
|---|---|
| Good | the item goes back in stock, once |
| Damaged or incomplete | the return is closed and the stock stays the same |
| Never received | the return is closed and the stock stays the same. Wait at least 14 days after the approval |

**Change stock**

Under **Change stock**, type the units and press **Add** for a delivery, or **Subtract** right after a sale at the counter. Type the number of units that came or went, not the new total. The stock can't go below zero.

![The staff page: two returns waiting for a decision, recording a returned item, shipping and delivering orders, and changing stock](images/quick-start-staff-page.png)

## When something is refused

The page always says why. The most common messages:

| Message | What to do |
|---|---|
| "Wrong email or password" | check the password in `.env`. It is saved on the first start, so changing it later needs a [reset](../README.md#reset-the-database-to-the-seed-data) |
| "Not enough stock of: …" | order fewer, or order without that product |
| "This item already has a return request" | look under **My returns**: each item can be requested only once |
| "The return window ended on …" | the last return day has passed. There are no exceptions |
| "Return 1 can't move to RESTOCKED now" | the return isn't approved yet, or was already recorded |
| "Order 2 can't move to DELIVERED now" | mark it as shipped first, or it is already delivered |
| "Your session has ended. Please sign in again." | the app was restarted. Your orders are still there |
| "No answer from the store. Check whether it was done before you try again." | the app may be stopped. Load the page again and look at your orders or the stock first |

What the version can't do yet is in the [known limitations](releases.md#known-limitations-of-v100). Everything the pages do is also possible through the JSON API ([README](../README.md#sign-in)).

## Version history

| Version | Date | Change |
|---|---|---|
| 1 | 2027-01-01 | First version (REPORT-02) |
