function preencherTabelaRelatorios(relatorios) {
  const body = getEl("relatoriosTabela");
  limparElemento(body);

  relatorios.forEach((relatorio) => {
    adicionarLinhaTabela(body, [
      relatorio.id,
      relatorio.tipoRelatorio || "",
      relatorio.dataGeracao || "",
      relatorio.funcionarioId || "",
      relatorio.funcionarioNome || ""
    ]);
  });
}

function listarRelatorios() {
  runAction("Relatorios carregados.", () => apiRequest("/api/relatorios"), preencherTabelaRelatorios);
}

document.addEventListener("DOMContentLoaded", () => {
  if (!requireRole(["FUNCIONARIO", "ADMINISTRADOR"])) return;
  listarRelatorios();
});
