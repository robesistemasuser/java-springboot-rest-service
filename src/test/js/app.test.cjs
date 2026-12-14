const assert = require("node:assert/strict");
const { readFileSync } = require("node:fs");
const path = require("node:path");
const { test } = require("node:test");
const vm = require("node:vm");

const source = readFileSync(path.join(__dirname, "../../main/resources/static/js/app.js"), "utf8");

function setup(fetch, valid = true) {
  const classes = new Set();
  const status = {
    textContent: "",
    classList: { add: value => classes.add(value), remove: value => classes.delete(value) }
  };
  const results = { replaceChildren() { this.cleared = true; } };
  const button = { disabled: false };
  const attributes = new Map();
  const section = {
    querySelector: selector => selector === ".status" ? status : results,
    setAttribute: (name, value) => attributes.set(name, value)
  };
  let submit;
  const form = {
    closest: () => section,
    querySelector: () => button,
    reportValidity: () => valid,
    addEventListener: (event, handler) => { if (event === "submit") submit = handler; }
  };
  const calls = [];
  const context = vm.createContext({
    document: { querySelectorAll: () => [], getElementById: () => form },
    fetch: async (...args) => { calls.push(args); return fetch(...args); },
    AbortSignal: { timeout: milliseconds => ({ milliseconds }) },
    TypeError,
    URLSearchParams
  });
  vm.runInContext(source, context, { filename: "app.js" });
  const rendered = [];
  context.connectForm("test-form", "/example", () => new URLSearchParams({ name: "Ana Maria" }),
    (container, data) => rendered.push({ container, data }));
  return {
    status, results, button, attributes, classes, calls, rendered,
    submit: () => submit({ preventDefault() {} })
  };
}

function assertFinished(ui) {
  assert.equal(ui.button.disabled, false);
  assert.equal(ui.attributes.get("aria-busy"), "false");
}

test("renders a successful response and restores the form", async () => {
  const data = { content: "Hello, Ana Maria!" };
  const ui = setup(async () => ({ ok: true, json: async () => data }));
  await ui.submit();
  assert.equal(ui.calls[0][0], "/example?name=Ana+Maria");
  assert.equal(ui.calls[0][1].signal.milliseconds, 10000);
  assert.equal(ui.rendered[0].data, data);
  assert.equal(ui.results.cleared, true);
  assert.equal(ui.status.textContent, "Consulta completada.");
  assert.equal(ui.classes.has("error"), false);
  assertFinished(ui);
});

for (const [name, body, expected] of [
  ["Problem Details", { detail: "layers debe ser positivo." }, "layers debe ser positivo."],
  ["message", { message: "Parámetro inválido." }, "Parámetro inválido."],
  ["null body", null, "La solicitud falló (HTTP 400)."]
]) {
  test(`shows HTTP errors with ${name} without rendering results`, async () => {
    const ui = setup(async () => ({ ok: false, status: 400, json: async () => body }));
    await ui.submit();
    assert.equal(ui.status.textContent, expected);
    assert.equal(ui.classes.has("error"), true);
    assert.equal(ui.rendered.length, 0);
    assertFinished(ui);
  });
}

test("shows HTTP status when the error response is not JSON", async () => {
  const ui = setup(async () => ({
    ok: false, status: 502, json: async () => { throw new SyntaxError("Unexpected token <"); }
  }));
  await ui.submit();
  assert.equal(ui.status.textContent, "La solicitud falló (HTTP 502).");
  assert.equal(ui.rendered.length, 0);
  assertFinished(ui);
});

test("shows connection failures and restores the form", async () => {
  const ui = setup(async () => { throw new TypeError("Failed to fetch"); });
  await ui.submit();
  assert.equal(ui.status.textContent, "No se pudo conectar con el servidor.");
  assert.equal(ui.classes.has("error"), true);
  assertFinished(ui);
});

test("shows timeouts and restores the form", async () => {
  const ui = setup(async () => {
    const error = new Error("Timeout");
    error.name = "TimeoutError";
    throw error;
  });
  await ui.submit();
  assert.equal(ui.status.textContent, "El servidor tardó demasiado. Intenta de nuevo.");
  assert.equal(ui.classes.has("error"), true);
  assertFinished(ui);
});

test("handles invalid JSON in a successful HTTP response", async () => {
  const ui = setup(async () => ({
    ok: true, json: async () => { throw new SyntaxError("JSON inválido"); }
  }));
  await ui.submit();
  assert.equal(ui.status.textContent, "JSON inválido");
  assert.equal(ui.rendered.length, 0);
  assertFinished(ui);
});

test("does not send a request when form validation fails", async () => {
  const ui = setup(async () => assert.fail("Unexpected fetch"), false);
  await ui.submit();
  assert.equal(ui.calls.length, 0);
  assert.equal(ui.button.disabled, false);
});

test("keeps loading state while the request is pending", async () => {
  let complete;
  const ui = setup(() => new Promise(resolve => { complete = resolve; }));
  const pending = ui.submit();
  assert.equal(ui.button.disabled, true);
  assert.equal(ui.attributes.get("aria-busy"), "true");
  assert.equal(ui.status.textContent, "Consultando el laboratorio…");
  complete({ ok: true, json: async () => ({}) });
  await pending;
  assertFinished(ui);
});
