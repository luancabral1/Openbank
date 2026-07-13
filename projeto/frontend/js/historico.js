function preencherTabelaHistorico(transacoes) {
  const body = getEl("historicoTabela");
  limparElemento(body);

  transacoes.forEach((transacao) => {
    adicionarLinhaTabela(body, [
      transacao.id,
      transacao.tipoTransacao || "",
      formatMoney(transacao.valor),
      transacao.dataTransacao || "",
      transacao.contaOrigemId || "-",
      transacao.contaDestinoId || "-",
      transacao.descricao || ""
    ]);
  });
}

function consultarHistorico() {
  runAction("Historico carregado.", () => apiRequest(`/api/contas/${getValue("contaId")}/transacoes`), preencherTabelaHistorico);
}

function consultarHistoricoComDatas() {
  const inicio = getValue("dataInicio");
  const fim = getValue("dataFim");
  runAction("Historico filtrado carregado.", () =>
    apiRequest(`/api/contas/${getValue("contaId")}/transacoes?dataInicio=${inicio}&dataFim=${fim}`),
  preencherTabelaHistorico);
}

document.addEventListener("DOMContentLoaded", () => {
  requireRole(["FUNCIONARIO", "ADMINISTRADOR"]);
});
