async function carregarPainel() {
  if (!requireSession()) return;

  const nome = sessionStorage.getItem("openbankName") || "Utilizador";
  const role = getSessionRole() || "ACESSO";
  getEl("welcomeName").textContent = nome;
  getEl("welcomeRole").textContent = role;

  try {
    const clientes = await apiRequest("/api/clientes");
    getEl("metricClientes").textContent = Array.isArray(clientes) ? clientes.length : 0;
  } catch {
    getEl("metricClientes").textContent = "-";
  }

  try {
    const tipos = await apiRequest("/api/tipos-conta");
    getEl("metricTipos").textContent = Array.isArray(tipos) ? tipos.length : 0;
  } catch {
    getEl("metricTipos").textContent = "-";
  }
}

document.addEventListener("DOMContentLoaded", carregarPainel);
