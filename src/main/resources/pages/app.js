// UI-01: the customer pages. Every action is one call to the JSON API; the page decides nothing
// itself (architecture note D2). When the API refuses, the page shows its reason and doesn't show
// the action as done.
"use strict";

let token = sessionStorage.getItem("token");
let email = sessionStorage.getItem("email");
let products = [];

const $ = (id) => document.getElementById(id);

/**
 * Calls the API and returns the status and the JSON body, or null for a body that isn't JSON. The
 * status is 0 when no answer came. When a signed-in request gets 401, the session has ended (for
 * example after a restart of the app), so the page signs out and says so.
 */
async function api(method, path, body) {
  const headers = {};
  const sentToken = token;
  if (sentToken) headers["Authorization"] = "Bearer " + sentToken;
  if (body !== undefined) headers["Content-Type"] = "application/json";
  let response;
  try {
    response = await fetch(path, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) });
  } catch (e) {
    return { status: 0, body: null };
  }
  let json = null;
  try { json = await response.json(); } catch (e) { json = null; }
  const sessionEnded = response.status === 401 && Boolean(sentToken);
  if (sessionEnded) {
    forgetSession();
    await showAccount();
    show("refused", "Your session has ended. Please sign in again.");
  }
  return { status: response.status, body: json, sessionEnded };
}

/**
 * Runs one action at a time: the button is disabled until the API has answered, so a double click
 * can't send the same order or return request twice.
 */
async function once(button, action) {
  if (button.disabled) return;
  button.disabled = true;
  try {
    await action();
  } finally {
    button.disabled = button.isConnected && button.id === "place-order" ? !token : false;
  }
}

function element(tag, text, className) {
  const e = document.createElement(tag);
  if (text !== undefined && text !== null) e.textContent = text;
  if (className) e.className = className;
  return e;
}

/** Shows a message: "ok" for an action that was done, "refused" with the API's reason otherwise. */
function show(kind, text, items) {
  const box = $("message");
  box.className = kind;
  box.replaceChildren(element("span", text));
  if (items && items.length) {
    const list = element("ul");
    items.forEach((item) => list.append(element("li", item)));
    box.append(list);
  }
  box.hidden = false;
}

function refused(answer, what) {
  if (answer.sessionEnded) return; // the page has already said so
  if (answer.status === 0) {
    show("refused", "No answer from the store. Check whether it was done before you try again.");
    return;
  }
  const reason = answer.body && answer.body.error ? answer.body.error : "The store answered " + answer.status;
  show("refused", what + ": " + reason);
}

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

function header(names) {
  const row = element("tr");
  names.forEach((name) => row.append(element("th", name)));
  const head = element("thead");
  head.append(row);
  return head;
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
    token = null;
    show("refused", "These pages are for customers. Staff use the staff page, /staff.html.");
    return;
  }
  token = answer.body.token;
  email = answer.body.email;
  sessionStorage.setItem("token", token);
  sessionStorage.setItem("email", email);
  $("message").hidden = true;
  await showAccount();
}

function forgetSession() {
  token = null;
  email = null;
  sessionStorage.clear();
}

function signOut() {
  forgetSession();
  $("message").hidden = true;
  showAccount();
}

async function showAccount() {
  const signedIn = Boolean(token);
  $("sign-in").hidden = signedIn;
  $("signed-in").hidden = !signedIn;
  $("who").textContent = email || "";
  $("place-order").disabled = !signedIn;
  $("orders-section").hidden = !signedIn;
  $("returns-section").hidden = !signedIn;
  if (signedIn) {
    await loadOrders();
    await loadReturns();
  }
}

$("sign-in").addEventListener("submit", signIn);
$("sign-out").addEventListener("click", signOut);
$("place-order").addEventListener("click", () => once($("place-order"), placeOrder));
loadProducts().then(showAccount);
