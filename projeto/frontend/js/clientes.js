function preencherTabelaClientes(clientes) {
  const body = getEl("clientesTabela");
  limparElemento(body);

  clientes.forEach((cliente) => {
    adicionarLinhaTabela(body, [
      cliente.id,
      cliente.nome || "",
      cliente.email || "",
      cliente.telefone || "",
      cliente.nif || ""
    ]);
  });
}

function criarCliente() {
  runAction("Cliente criado com sucesso.", () => apiRequest("/api/clientes", {
    method: "POST",
    body: JSON.stringify({
      nome: getValue("clienteNome"),
      email: getValue("clienteEmail"),
      telefone: getValue("clienteTelefone"),
      nif: getValue("clienteNif"),
      password: getValue("clientePassword")
    })
  }), (cliente) => {
    getEl("clienteId").value = cliente.id;
    listarClientes();
  });
}

function listarClientes() {
  runAction("Clientes carregados.", () => apiRequest("/api/clientes"), preencherTabelaClientes);
}

function pesquisarClientes() {
  const termo = encodeURIComponent(getValue("clientePesquisa"));
  runAction("Pesquisa concluida.", () => apiRequest(`/api/clientes?pesquisa=${termo}`), preencherTabelaClientes);
}

function buscarClientePorId() {
  runAction("Cliente encontrado.", () => apiRequest(`/api/clientes/${getValue("clienteId")}`), (cliente) => {
    getEl("clienteNome").value = cliente.nome || "";
    getEl("clienteEmail").value = cliente.email || "";
    getEl("clienteTelefone").value = cliente.telefone || "";
    getEl("clienteNif").value = cliente.nif || "";
    preencherTabelaClientes([cliente]);
  });
}

function atualizarCliente() {
  runAction("Cliente atualizado com sucesso.", () => apiRequest(`/api/clientes/${getValue("clienteId")}`, {
    method: "PUT",
    body: JSON.stringify({
      nome: getValue("clienteNome"),
      email: getValue("clienteEmail"),
      telefone: getValue("clienteTelefone"),
      nif: getValue("clienteNif")
    })
  }), (cliente) => {
    preencherTabelaClientes([cliente]);
  });
}

function eliminarCliente() {
  const clienteId = getValue("clienteId");
  if (!clienteId) {
    setMessage("Indique o ID do cliente a eliminar.", "error");
    return;
  }

  if (!confirm(`Eliminar o cliente ${clienteId}? Esta acao so e permitida quando nao existem contas associadas.`)) return;

  runAction("Cliente eliminado.", () => apiRequest(`/api/clientes/${clienteId}`, {
    method: "DELETE"
  }), () => {
    limparElemento(getEl("clientesTabela"));
    getEl("clienteId").value = "";
    getEl("clienteNome").value = "";
    getEl("clienteEmail").value = "";
    getEl("clienteTelefone").value = "";
    getEl("clienteNif").value = "";
    getEl("clientePassword").value = "";
  });
}

document.addEventListener("DOMContentLoaded", () => {
  if (!requireRole(["FUNCIONARIO", "ADMINISTRADOR"])) return;
  listarClientes();
});
