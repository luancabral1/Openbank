function preencherTabelaContas(contas) {
  const body = getEl("contasTabela");
  limparElemento(body);

  contas.forEach((conta) => {
    adicionarLinhaTabela(body, [
      conta.id,
      conta.numeroConta || "",
      formatMoney(conta.saldo),
      conta.estado || "",
      conta.clienteNome || conta.clienteId || "",
      conta.tipoContaNome || conta.tipoContaId || ""
    ]);
  });
}

function criarTipoConta() {
  runAction("Tipo de conta criado.", () => apiRequest("/api/tipos-conta", {
    method: "POST",
    body: JSON.stringify({
      nomeTipo: getValue("tipoNome"),
      descricao: getValue("tipoDescricao")
    })
  }), (tipo) => {
    getEl("tipoContaId").value = tipo.id;
  });
}

function listarTiposConta() {
  runAction("Tipos de conta carregados.", () => apiRequest("/api/tipos-conta"), (tipos) => {
    const body = getEl("tiposTabela");
    limparElemento(body);
    tipos.forEach((tipo) => {
      adicionarLinhaTabela(body, [tipo.id, tipo.nomeTipo || "", tipo.descricao || ""]);
    });
  });
}

function criarConta() {
  runAction("Conta criada com sucesso.", () => apiRequest("/api/contas", {
    method: "POST",
    body: JSON.stringify({
      clienteId: getNumber("clienteId"),
      tipoContaId: getNumber("tipoContaId")
    })
  }), (conta) => {
    getEl("contaId").value = conta.id;
    preencherTabelaContas([conta]);
  });
}

function buscarContaPorId() {
  runAction("Conta encontrada.", () => apiRequest(`/api/contas/${getValue("contaId")}`), (conta) => {
    preencherTabelaContas([conta]);
  });
}

function listarContasDoCliente() {
  runAction("Contas do cliente carregadas.", () => apiRequest(`/api/clientes/${getValue("clienteId")}/contas`), preencherTabelaContas);
}

function consultarSaldo() {
  runAction("Saldo consultado.", () => apiRequest(`/api/contas/${getValue("contaId")}/saldo`), (saldo) => {
    const body = getEl("contasTabela");
    limparElemento(body);
    adicionarLinhaTabela(body, [
      saldo.contaId,
      saldo.numeroConta || "",
      formatMoney(saldo.saldo),
      saldo.estado || "",
      "-",
      "-"
    ]);
  });
}

function atualizarEstadoConta() {
  runAction("Estado da conta atualizado.", () => apiRequest(`/api/contas/${getValue("contaId")}/estado`, {
    method: "PATCH",
    body: JSON.stringify({
      estado: getValue("estadoConta")
    })
  }), (conta) => {
    preencherTabelaContas([conta]);
  });
}

function eliminarConta() {
  const contaId = getValue("contaId");
  if (!confirm(`Eliminar a conta ${contaId}? Esta acao remove tambem o historico ligado a ela.`)) return;

  runAction("Conta eliminada.", () => apiRequest(`/api/contas/${contaId}`, {
    method: "DELETE"
  }), () => {
    limparElemento(getEl("contasTabela"));
  });
}

document.addEventListener("DOMContentLoaded", () => {
  if (!requireRole(["FUNCIONARIO", "ADMINISTRADOR"])) return;
  if (getEl("tiposTabela")) listarTiposConta();
});
