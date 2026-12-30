// UI-02: the staff page. Every action is one call to the JSON API; the page decides nothing itself
// (architecture note D2), not even who is staff: the API refuses everyone else. When the API
// refuses, the page shows its reason and doesn't show the action as done.
"use strict";

// Not the names the customer page uses, so the two pages never share a session.
const TOKEN = "staff-token";
const EMAIL = "staff-email";

let token = sessionStorage.getItem(TOKEN);
let email = sessionStorage.getItem(EMAIL);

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
    showAccount();
    closeTasks("Sign in with a staff account.");
    show("refused", "Your session has ended. Please sign in again.");
  }
  return { status: response.status, body: json, sessionEnded };
}

/**
 * Runs one action at a time: the button is disabled until the API has answered, so a double click
 * can't add the same delivery to the stock twice.
 */
async function once(button, action) {
  if (button.disabled) return;
  button.disabled = true;
  try {
    await action();
  } finally {
    button.disabled = false;
  }
}

function element(tag, text, className) {
  const e = document.createElement(tag);
  if (text !== undefined && text !== null) e.textContent = text;
  if (className) e.className = className;
  return e;
}

function header(names) {
  const row = element("tr");
  names.forEach((name) => row.append(element("th", name)));
  const head = element("thead");
  head.append(row);
  return head;
}

/** Shows a message: "ok" for an action that was done, "refused" with the API's reason otherwise. */
function show(kind, text) {
  const box = $("message");
  box.className = kind;
  box.replaceChildren(element("span", text));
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

/** A button that runs the action when every field of its form is filled in. */
function formButton(form, text, action) {
  const button = element("button", text);
  button.type = "button";
  onClick(form, button, action);
  return button;
}

function onClick(form, button, action) {
  button.addEventListener("click", () => {
    if (form.reportValidity()) once(button, action);
  });
}

/** What staff have typed in these fields, by return or product id, so it stays when a list is loaded again. */
function typedIn(listId) {
  return new Map([...$(listId).querySelectorAll("input")].map((input) => [input.dataset.id, input.value]));
}

// Returns

async function loadWaiting() {
  const answer = await api("GET", "/returns/waiting");
  if (answer.status !== 200) return answer;
  const typed = typedIn("waiting");
  const box = $("waiting");
  box.replaceChildren();
  if (answer.body.length === 0) {
    box.append(element("p", "No returns are waiting."));
    return answer;
  }
  const table = element("table");
  table.append(header(["Return", "Product", "Quantity", "Order", "Customer", "Requested on", "Decision"]));
  const rows = element("tbody");
  answer.body.forEach((r) => {
    const row = element("tr");
    row.append(element("td", String(r.id)), element("td", r.productName), element("td", String(r.quantity)),
      element("td", String(r.orderId)), element("td", String(r.customerId)),
      element("td", new Date(r.requestedAt).toLocaleString()));

    const approve = element("button", "Approve");
    approve.type = "button";
    approve.addEventListener("click", () => once(approve, () => approveReturn(r)));

    const form = element("form", null, "inline");
    const reason = element("input");
    reason.required = true;
    reason.placeholder = "Reason for the customer";
    reason.value = typed.get(String(r.id)) || "";
    reason.dataset.id = r.id;
    reason.setAttribute("aria-label", "Reason to reject return " + r.id);
    form.append(reason, formButton(form, "Reject", () => rejectReturn(r, reason.value)));
    form.addEventListener("submit", (event) => event.preventDefault());

    const decision = element("td", null, "decision");
    decision.append(approve, form);
    row.append(decision);
    rows.append(row);
  });
  table.append(rows);
  box.append(table);
  return answer;
}

/** Shows the list again after a decision. If that fails, the message says so instead. */
async function reloadWaiting() {
  const answer = await loadWaiting();
  if (answer.status !== 200) refused(answer, "The waiting returns couldn't be loaded again");
}

async function approveReturn(r) {
  const answer = await api("POST", "/returns/" + r.id + "/approve");
  if (answer.status === 200) {
    show("ok", "Return " + r.id + " (" + r.productName + ") is " + answer.body.status.toLowerCase()
      + ". When the item arrives, record it below with return number " + r.id + ".");
    $("return-number").value = r.id;
  } else {
    refused(answer, "Return " + r.id + " wasn't approved");
  }
  await reloadWaiting();
}

async function rejectReturn(r, reason) {
  const answer = await api("POST", "/returns/" + r.id + "/reject", { reason });
  if (answer.status === 200) {
    show("ok", "Return " + r.id + " (" + r.productName + ") is " + answer.body.status.toLowerCase()
      + ". The customer sees your reason.");
  } else {
    refused(answer, "Return " + r.id + " wasn't rejected");
  }
  await reloadWaiting();
}

async function recordItem() {
  const id = $("return-number").value;
  const outcome = document.querySelector("input[name=outcome]:checked").value;
  const answer = await api("POST", "/returns/" + id + "/record", { outcome });
  if (answer.status !== 200) {
    refused(answer, "The item of return " + id + " wasn't recorded");
    return;
  }
  show("ok", "Return " + answer.body.id + " is " + answer.body.status.toLowerCase() + ".");
  $("record").reset();
  await loadStock();
}

// Orders

async function moveOrder(step, what) {
  const id = $("order-number").value;
  const answer = await api("POST", "/orders/" + id + "/" + step);
  if (answer.status === 200) {
    show("ok", "Order " + answer.body.id + " is " + answer.body.status.toLowerCase() + ".");
  } else {
    refused(answer, "Order " + id + " wasn't marked as " + what);
  }
}

// Stock

async function loadStock() {
  const answer = await api("GET", "/products");
  if (answer.status !== 200) { refused(answer, "The products couldn't be loaded"); return; }
  const typed = typedIn("stock");
  const rows = $("stock").tBodies[0];
  rows.replaceChildren();
  answer.body.forEach((p) => {
    const row = element("tr");
    row.append(element("td", p.name), element("td", p.category),
      element("td", String(p.availableStock), p.outOfStock ? "number out" : "number"));
    const form = element("form", null, "inline");
    const amount = element("input");
    amount.type = "number";
    amount.required = true;
    amount.value = typed.get(String(p.id)) || "";
    amount.dataset.id = p.id;
    amount.setAttribute("aria-label", "Units of " + p.name);
    form.append(amount, formButton(form, "Add", () => changeStock(p, "add", amount)),
      formButton(form, "Subtract", () => changeStock(p, "subtract", amount)));
    form.addEventListener("submit", (event) => event.preventDefault());
    const cell = element("td");
    cell.append(form);
    row.append(cell);
    rows.append(row);
  });
}

async function changeStock(product, change, amount) {
  const answer = await api("POST", "/stock/" + product.id + "/" + change, { amount: Number(amount.value) });
  if (answer.status === 200) {
    show("ok", product.name + ": " + answer.body.availableStock + " in stock now.");
    amount.value = "";
  } else {
    refused(answer, "The stock of " + product.name + " wasn't changed");
  }
  await loadStock();
}

// Signing in

async function signIn(event) {
  event.preventDefault();
  const answer = await api("POST", "/sign-in", { email: $("email").value, password: $("password").value });
  if (answer.status !== 200) { refused(answer, "You weren't signed in"); return; }
  token = answer.body.token;
  email = answer.body.email;
  sessionStorage.setItem(TOKEN, token);
  sessionStorage.setItem(EMAIL, email);
  $("password").value = "";
  $("message").hidden = true;
  await openTasks();
}

function forgetSession() {
  token = null;
  email = null;
  sessionStorage.removeItem(TOKEN);
  sessionStorage.removeItem(EMAIL);
}

async function signOut() {
  forgetSession();
  $("message").hidden = true;
  await openTasks();
}

function showAccount() {
  const signedIn = Boolean(token);
  $("sign-in").hidden = signedIn;
  $("signed-in").hidden = !signedIn;
  $("who").textContent = email || "";
}

function closeTasks(why) {
  $("tasks").hidden = true;
  $("no-access").textContent = why;
  $("no-access").hidden = false;
}

/** Opens the tasks if the API gives this user the waiting returns; otherwise shows why it refused. */
async function openTasks() {
  const answer = await loadWaiting();
  if (answer.sessionEnded) return; // the page has already closed the tasks and said so
  if (answer.status === 403) {
    forgetSession();
    refused(answer, "This page is for staff");
  }
  showAccount();
  if (answer.status === 401 || answer.status === 403) {
    closeTasks(answer.status === 401 ? "This page is for staff: " + answer.body.error + "." : "Sign in with a staff account.");
    return;
  }
  $("no-access").hidden = true;
  $("tasks").hidden = false;
  if (answer.status !== 200) refused(answer, "The waiting returns couldn't be loaded");
  await loadStock();
}

$("sign-in").addEventListener("submit", signIn);
$("sign-out").addEventListener("click", signOut);
$("record").addEventListener("submit", (event) => {
  event.preventDefault();
  once(event.submitter || $("record").querySelector("button"), recordItem);
});
$("order-step").addEventListener("submit", (event) => event.preventDefault());
onClick($("order-step"), $("ship"), () => moveOrder("ship", "shipped"));
onClick($("order-step"), $("deliver"), () => moveOrder("deliver", "delivered"));
openTasks();
