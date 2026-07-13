function depositar() {
  runAction("Deposito efetuado.", () => apiRequest(`/api/contas/${getValue("contaId")}/depositos`, {
    method: "POST",
    body: JSON.stringify({
      valor: getNumber("valorOperacao"),
      descricao: getValue("descricaoOperacao")
    })
  }));
}

function levantar() {
  runAction("Levantamento efetuado.", () => apiRequest(`/api/contas/${getValue("contaId")}/levantamentos`, {
    method: "POST",
    body: JSON.stringify({
      valor: getNumber("valorOperacao"),
      descricao: getValue("descricaoOperacao")
    })
  }));
}

function transferir() {
  runAction("Transferencia efetuada.", () => apiRequest("/api/transferencias", {
    method: "POST",
    body: JSON.stringify({
      contaOrigemId: getNumber("contaOrigemId"),
      contaDestinoId: getNumber("contaDestinoId"),
      valor: getNumber("valorOperacao"),
      descricao: getValue("descricaoOperacao")
    })
  }));
}

document.addEventListener("DOMContentLoaded", () => {
  requireRole(["FUNCIONARIO", "ADMINISTRADOR"]);
});
