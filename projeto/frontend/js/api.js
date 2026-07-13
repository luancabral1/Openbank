const API_BASE_URL = "http://localhost:8080";

function getProjectRootPrefix() {
  const path = window.location.pathname.replaceAll("\\", "/");

  if (path.includes("/pages/cliente/")) {
    return "../../";
  }

  if (path.includes("/pages/")) {
    return "../";
  }

  return "";
}

function projectUrl(path) {
  return `${getProjectRootPrefix()}${path}`;
}


function limparElemento(element) {
  if (element) element.replaceChildren();
}

function adicionarLinhaTabela(body, valores) {
  if (!body) return;

  const row = document.createElement("tr");
  valores.forEach((valor) => {
    const cell = document.createElement("td");
    cell.textContent = valor === null || valor === undefined || valor === "" ? "" : String(valor);
    row.appendChild(cell);
  });
  body.appendChild(row);
}

function getEl(id) {
  return document.getElementById(id);
}

function getValue(id) {
  const element = getEl(id);
  return element ? element.value : "";
}

function getNumber(id) {
  return Number(getValue(id));
}

function setMessage(text, type = "") {
  const box = getEl("pageMessage");
  if (!box) return;
  box.textContent = text;
  box.className = `message ${type}`.trim();
}

function setApiState(text, type = "") {
  const box = getEl("apiState");
  if (!box) return;
  box.textContent = text;
  box.className = `api-state ${type}`.trim();
}

function normalizarPerfil(role) {
  return String(role || "").trim().toUpperCase();
}

function getAuthToken() {
  return sessionStorage.getItem("openbankToken");
}

async function apiRequest(endpoint, options = {}) {
  const token = getAuthToken();

  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...(options.headers || {})
    },
    ...options
  });

  const text = await response.text();
  let data = {};

  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = { resposta: text };
    }
  }

  if (!response.ok) {
    throw new Error(data.erro || data.message || "Nao foi possivel concluir a operacao.");
  }

  return data;
}

async function runAction(successMessage, action, afterSuccess) {
  try {
    setMessage("A processar...");
    const data = await action();
    setMessage(successMessage, "ok");
    if (afterSuccess) afterSuccess(data);
    return data;
  } catch (error) {
    setMessage(error.message, "error");
    return null;
  }
}

async function checkApiStatus() {
  try {
    const role = getSessionRole();
    const endpoint = role === "CLIENTE" ? "/api/clientes/me" : "/api/tipos-conta";
    await apiRequest(endpoint);
    setApiState("API ligada", "ok");
  } catch {
    setApiState("API desligada", "error");
  }
}

function saveSession(authData) {
  sessionStorage.setItem("openbankToken", authData.token);
  sessionStorage.setItem("openbankRole", normalizarPerfil(authData.role));
  sessionStorage.setItem("openbankName", authData.nome || "Utilizador");
  sessionStorage.setItem("openbankUserId", authData.id || "");
}

function getSessionRole() {
  return normalizarPerfil(sessionStorage.getItem("openbankRole"));
}

function requireSession() {
  const token = getAuthToken();
  const role = getSessionRole();

  if (!token || !role) {
    window.location.href = projectUrl("index.html");
    return false;
  }

  return true;
}

function requireRole(allowedRoles) {
  if (!requireSession()) return false;

  const role = getSessionRole();
  const roles = allowedRoles.map(normalizarPerfil);

  if (!roles.includes(role)) {
    window.location.href = getHomePage();
    return false;
  }

  return true;
}

function protectCurrentPage() {
  const requiredRoles = document.body.dataset.requiredRoles;
  if (!requiredRoles) return;

  const roles = requiredRoles.split(",").map((role) => role.trim());
  requireRole(roles);
}

function updateNavigationByRole() {
  const role = getSessionRole();
  if (!role) return;

  document.querySelectorAll("[data-roles]").forEach((item) => {
    const allowedRoles = item.dataset.roles.split(",").map(normalizarPerfil);
    item.hidden = !allowedRoles.includes(role);
  });
}

function logout() {
  sessionStorage.removeItem("openbankToken");
  sessionStorage.removeItem("openbankRole");
  sessionStorage.removeItem("openbankName");
  sessionStorage.removeItem("openbankUserId");
  window.location.href = projectUrl("index.html");
}

function getHomePage() {
  const role = getSessionRole();

  if (role === "CLIENTE") {
    return projectUrl("pages/cliente/painel-cliente.html");
  }

  return projectUrl("pages/painel.html");
}

function formatMoney(value) {
  return Number(value || 0).toLocaleString("pt-PT", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  });
}

document.addEventListener("DOMContentLoaded", () => {
  protectCurrentPage();
  updateNavigationByRole();

  if (getEl("apiState")) {
    checkApiStatus();
  }
});
