// UI-02: what the customer page (app.js) and the staff page (staff.js) share: the session, the calls
// to the JSON API and the messages. A page loads this file first, then its own script, which calls
// useSession and defines whenSessionEnds.
"use strict";

let token = null;
let email = null;
let sessionName = "";

const $ = (id) => document.getElementById(id);

/** Takes up the session this page kept under its own name, so the two pages never share one. */
function useSession(name) {
  sessionName = name;
  token = sessionStorage.getItem(name + "token");
  email = sessionStorage.getItem(name + "email");
}

/** Keeps the session that /sign-in answered with. */
function saveSession(answer) {
  token = answer.token;
  email = answer.email;
  sessionStorage.setItem(sessionName + "token", token);
  sessionStorage.setItem(sessionName + "email", email);
}

function forgetSession() {
  token = null;
  email = null;
  sessionStorage.removeItem(sessionName + "token");
  sessionStorage.removeItem(sessionName + "email");
}

/** Shows the sign-in form, or who is signed in. */
function showWhoIsSignedIn() {
  const signedIn = Boolean(token);
  $("sign-in").hidden = signedIn;
  $("signed-in").hidden = !signedIn;
  $("who").textContent = email || "";
}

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
    await whenSessionEnds();
    show("refused", "Your session has ended. Please sign in again.");
  }
  return { status: response.status, body: json, sessionEnded };
}

/**
 * Runs one action at a time: the button is disabled until the API has answered, so a double click
 * can't send the same order, return request or stock change twice.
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
