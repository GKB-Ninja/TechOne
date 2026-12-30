// UI-01: the customer pages. Every action is one call to the JSON API; the page decides nothing
// itself (architecture note D2). When the API refuses, the page shows its reason and doesn't show
// the action as done. What it shares with the staff page is in common.js.
"use strict";

let products = [];

function productName(id) {
  const product = products.find((p) => p.id === id);
  return product ? product.name : "Product " + id;
}

async function loadProducts() {
  const answer = await api("GET", "/products");
  if (answer.status !== 200) { refused(answer, "The products couldn't be loaded"); return; }
  products = answer.body;
  // The quantities the customer has typed stay, so after a refusal they can order fewer.
  const typed = new Map([...document.querySelectorAll("#products input[type=number]")]
    .map((input) => [input.dataset.productId, input.value]));
  const rows = $("products").tBodies[0];
  rows.replaceChildren();
  products.forEach((p) => {
    const row = element("tr");
    row.append(element("td", p.name), element("td", p.category), element("td", p.price.toFixed(2), "number"));
    row.append(element("td", p.outOfStock ? "out of stock" : String(p.availableStock), p.outOfStock ? "number out" : "number"));
    const cell = element("td", null, "number");
    const quantity = element("input");
    quantity.type = "number";
    quantity.min = "0";
    quantity.value = typed.get(String(p.id)) || "0";
    quantity.dataset.productId = p.id;
    quantity.setAttribute("aria-label", "Quantity of " + p.name);
    cell.append(quantity);
    row.append(cell);
    rows.append(row);
  });
}

async function placeOrder() {
  const lines = [...document.querySelectorAll("#products input[type=number]")]
    .map((input) => ({ productId: Number(input.dataset.productId), quantity: Number(input.value) }))
    .filter((line) => line.quantity !== 0);
  if (lines.length === 0) { show("refused", "Choose at least one product first."); return; }
  const answer = await api("POST", "/orders", { lines });
  if (answer.status === 201) {
    show("ok", "Order " + answer.body.id + " is placed and paid.");
    document.querySelectorAll("#products input[type=number]").forEach((input) => { input.value = "0"; });
  } else if (answer.status === 409 && answer.body && answer.body.shortProducts) {
    // CR-12: the API names every short product and how many are left; nothing was ordered.
    show("refused", "The order wasn't placed, and nothing was taken. Not enough stock of:",
      answer.body.shortProducts.map((p) => (p.name || "Product " + p.productId) + ": " + p.availableStock + " left"));
  } else {
    refused(answer, "The order wasn't placed");
  }
  await loadProducts();
  await loadOrders();
}

async function loadOrders() {
  const answer = await api("GET", "/orders");
  const box = $("orders");
  if (answer.status !== 200) { box.replaceChildren(element("p", answer.body ? answer.body.error : "")); return; }
  box.replaceChildren();
  if (answer.body.length === 0) box.append(element("p", "No orders yet.", "hint"));
  answer.body.forEach((order) => {
    const card = element("div", null, "order");
    let title = "Order " + order.id + ": " + order.status.toLowerCase();
    if (order.deliveredAt) title += ", delivered on " + new Date(order.deliveredAt).toLocaleDateString();
    card.append(element("h3", title));
    const table = element("table");
    table.append(header(["Product", "Quantity", "Price", "Last return day", ""]));
    order.lines.forEach((line) => {
      const row = element("tr");
      row.append(element("td", productName(line.productId)), element("td", String(line.quantity)),
        element("td", Number(line.unitPrice).toFixed(2)), element("td", line.lastReturnDay || "after delivery"));
      const action = element("td");
      if (order.deliveredAt) {
        // The API decides whether the return is allowed and says why not.
        const button = element("button", "Request return");
        button.type = "button";
        button.addEventListener("click", () => once(button, () => requestReturn(line.id)));
        action.append(button);
      }
      row.append(action);
      table.append(row);
    });
    card.append(table);
    box.append(card);
  });
}

async function requestReturn(orderLineId) {
  const answer = await api("POST", "/returns", { orderLineId });
  if (answer.status === 201) {
    show("ok", "Your return request is saved. Staff will decide it.");
  } else {
    refused(answer, "The return wasn't requested");
  }
  await loadReturns();
}

async function loadReturns() {
  const answer = await api("GET", "/returns");
  const box = $("returns");
  if (answer.status !== 200) { box.replaceChildren(element("p", answer.body ? answer.body.error : "")); return; }
  box.replaceChildren();
  if (answer.body.length === 0) box.append(element("p", "No returns yet.", "hint"));
  answer.body.forEach((r) => {
    const card = element("div", null, "return");
    card.append(element("h3", r.productName + " (" + r.quantity + "), order " + r.orderId + ": " + r.status.toLowerCase()));
    const steps = element("ul");
    r.changes.forEach((c) => steps.append(element("li", c.status.toLowerCase() + " on " + new Date(c.at).toLocaleString())));
    card.append(steps);
    if (r.reason) card.append(element("p", "Reason: " + r.reason));
    if (r.nextStep) card.append(element("p", "Next step: " + r.nextStep));
    box.append(card);
  });
}

async function signIn(event) {
  event.preventDefault();
  const answer = await api("POST", "/sign-in", { email: $("email").value, password: $("password").value });
  if (answer.status !== 200) { refused(answer, "You weren't signed in"); return; }
  if (answer.body.role !== "CUSTOMER") {
    show("refused", "These pages are for customers. Staff use the staff page, /staff.html.");
    return;
  }
  saveSession(answer.body);
  $("message").hidden = true;
  await showAccount();
}

function signOut() {
  forgetSession();
  $("message").hidden = true;
  showAccount();
}

async function showAccount() {
  const signedIn = Boolean(token);
  showWhoIsSignedIn();
  $("place-order").disabled = !signedIn;
  $("orders-section").hidden = !signedIn;
  $("returns-section").hidden = !signedIn;
  if (signedIn) {
    await loadOrders();
    await loadReturns();
  }
}

function whenSessionEnds() {
  return showAccount();
}

useSession("");
$("sign-in").addEventListener("submit", signIn);
$("sign-out").addEventListener("click", signOut);
$("place-order").addEventListener("click", async () => {
  await once($("place-order"), placeOrder);
  $("place-order").disabled = !token; // the session may have ended meanwhile
});
loadProducts().then(showAccount);
