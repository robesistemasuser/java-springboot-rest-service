"use strict";

document.querySelectorAll("[data-panel]").forEach(button => {
  button.addEventListener("click", () => {
    document.querySelectorAll("[data-panel]").forEach(item => {
      const active = item === button;
      item.setAttribute("aria-pressed", String(active));
      document.getElementById(item.dataset.panel).hidden = !active;
    });
  });
});

function card(label, value, className = "") {
  const container = document.createElement("div");
  container.className = "card";
  const heading = document.createElement("p");
  heading.className = "result-label";
  heading.textContent = label;
  const result = document.createElement("p");
  result.className = "result-value " + className;
  result.textContent = value;
  container.append(heading, result);
  return container;
}

function connectForm(id, endpoint, parameters, render) {
  const form = document.getElementById(id);
  const section = form.closest("section");
  const status = section.querySelector(".status");
  const results = section.querySelector(".results");
  const button = form.querySelector("button[type=submit]");
  form.addEventListener("submit", async event => {
    event.preventDefault();
    if (!form.reportValidity()) return;
    button.disabled = true;
    section.setAttribute("aria-busy", "true");
    status.classList.remove("error");
    status.textContent = "Consultando el laboratorio…";
    results.replaceChildren();
    try {
      const response = await fetch(endpoint + "?" + parameters(form).toString(), {
        headers: { Accept: "application/json, application/problem+json" },
        signal: AbortSignal.timeout(10000)
      });
      if (!response.ok) {
        const problem = await response.json().catch(() => ({}));
        status.classList.add("error");
        status.textContent = problem?.detail || problem?.message
          || `La solicitud falló (HTTP ${response.status}).`;
        return;
      }
      const data = await response.json();
      render(results, data);
      status.textContent = "Consulta completada.";
    } catch (error) {
      status.classList.add("error");
      status.textContent = error.name === "TimeoutError"
        ? "El servidor tardó demasiado. Intenta de nuevo."
        : error instanceof TypeError ? "No se pudo conectar con el servidor." : error.message;
    } finally {
      button.disabled = false;
      section.setAttribute("aria-busy", "false");
    }
  });
}

connectForm("hello-form", "/greeting",
  form => new URLSearchParams({ name: form.elements.name.value }),
  (results, data) => {
    const greeting = document.createElement("p");
    greeting.className = "greeting";
    greeting.textContent = data.content;
    results.append(greeting);
  });

connectForm("lasagna-form", "/api/exercises/lasagna",
  form => new URLSearchParams(new FormData(form)),
  (results, data) => {
    [["Cocción esperada", "expectedMinutesInOven"], ["Cocción restante", "remainingMinutesInOven"],
      ["Preparación", "preparationTimeInMinutes"], ["Total transcurrido", "totalTimeInMinutes"]]
      .forEach(([label, key]) => results.append(card(label, data[key] + " min")));
  });

connectForm("annalyn-form", "/api/exercises/annalyn",
  form => {
    const parameters = new URLSearchParams();
    ["knight", "archer", "prisoner", "dog"].forEach(name => {
      parameters.set(name, String(form.elements[name].checked));
    });
    return parameters;
  },
  (results, data) => {
    [["Ataque rápido", "canFastAttack"], ["Espiar", "canSpy"],
      ["Enviar señal", "canSignalPrisoner"], ["Liberar prisionero", "canFreePrisoner"]]
      .forEach(([label, key]) => results.append(card(label,
        data[key] ? "Permitido" : "No permitido", data[key] ? "allowed" : "denied")));
  });
