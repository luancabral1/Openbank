function getClienteNome() {
  return sessionStorage.getItem("openbankName") || "Cliente";
}

function preencherTabelaContasCliente(contas) {
  const body = getEl("contasClienteTabela");
  if (!body) return;

  limparElemento(body);

  contas.forEach((conta) => {
    adicionarLinhaTabela(body, [
      conta.id,
      conta.numeroConta || "",
      conta.tipoContaNome || "",
      formatMoney(conta.saldo),
      conta.estado || ""
    ]);
  });
}

function preencherSelectContas(selectId, contas) {
  const select = getEl(selectId);
  if (!select) return;

  limparElemento(select);

  contas.forEach((conta) => {
    const option = document.createElement("option");
    option.value = conta.id;
    option.textContent = `${conta.numeroConta} - ${formatMoney(conta.saldo)}`;
    select.appendChild(option);
  });
}

function preencherTabelaHistoricoCliente(transacoes) {
  const body = getEl("historicoClienteTabela");
  if (!body) return;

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

async function carregarMinhasContasBase() {
  const contas = await apiRequest("/api/clientes/me/contas");
  preencherTabelaContasCliente(contas);
  preencherSelectContas("contaOperacaoId", contas);
  preencherSelectContas("contaOrigemId", contas);
  preencherSelectContas("contaHistoricoId", contas);
  preencherSelectContas("contaSaldoId", contas);
  return contas;
}

async function carregarPainelCliente() {
  if (!requireRole(["CLIENTE"])) return;

  try {
    const cliente = await apiRequest("/api/clientes/me");
    const contas = await carregarMinhasContasBase();
    const saldoTotal = contas.reduce((total, conta) => total + Number(conta.saldo || 0), 0);

    getEl("clienteNome").textContent = cliente.nome || getClienteNome();
    getEl("metricContasCliente").textContent = contas.length;
    getEl("metricSaldoCliente").textContent = formatMoney(saldoTotal);
    setMessage("Dados do cliente carregados.", "ok");
  } catch (error) {
    setMessage(error.message, "error");
  }
}

async function carregarMinhasContasPagina() {
  if (!requireRole(["CLIENTE"])) return;

  await runAction("Minhas contas carregadas.", carregarMinhasContasBase);
}

async function carregarOperacoesCliente() {
  if (!requireRole(["CLIENTE"])) return;

  await runAction("Contas carregadas para operacoes.", carregarMinhasContasBase);
}

async function carregarHistoricoClientePagina() {
  if (!requireRole(["CLIENTE"])) return;

  await runAction("Contas carregadas para consulta.", carregarMinhasContasBase);
}

function consultarMeuSaldo() {
  runAction("Saldo consultado.", () =>
    apiRequest(`/api/clientes/me/contas/${getValue("contaSaldoId")}/saldo`),
  (saldo) => {
    getEl("saldoSelecionado").textContent = formatMoney(saldo.saldo);
    getEl("estadoSelecionado").textContent = saldo.estado || "-";
  });
}

function depositarCliente() {
  runAction("Deposito efetuado na sua conta.", () => apiRequest(
    `/api/clientes/me/contas/${getValue("contaOperacaoId")}/depositos`,
    {
      method: "POST",
      body: JSON.stringify({
        valor: getNumber("valorOperacaoCliente"),
        descricao: getValue("descricaoOperacaoCliente")
      })
    }
  ), carregarMinhasContasBase);
}

function levantarCliente() {
  runAction("Levantamento efetuado na sua conta.", () => apiRequest(
    `/api/clientes/me/contas/${getValue("contaOperacaoId")}/levantamentos`,
    {
      method: "POST",
      body: JSON.stringify({
        valor: getNumber("valorOperacaoCliente"),
        descricao: getValue("descricaoOperacaoCliente")
      })
    }
  ), carregarMinhasContasBase);
}

function transferirCliente() {
  runAction("Transferencia efetuada.", () => apiRequest("/api/clientes/me/transferencias", {
    method: "POST",
    body: JSON.stringify({
      contaOrigemId: getNumber("contaOrigemId"),
      contaDestinoId: getNumber("contaDestinoId"),
      valor: getNumber("valorTransferenciaCliente"),
      descricao: getValue("descricaoTransferenciaCliente")
    })
  }), carregarMinhasContasBase);
}

function consultarHistoricoCliente() {
  runAction("Historico carregado.", () =>
    apiRequest(`/api/clientes/me/contas/${getValue("contaHistoricoId")}/transacoes`),
  preencherTabelaHistoricoCliente);
}

function consultarHistoricoClienteComDatas() {
  const inicio = getValue("dataInicio");
  const fim = getValue("dataFim");
  runAction("Historico filtrado carregado.", () =>
    apiRequest(`/api/clientes/me/contas/${getValue("contaHistoricoId")}/transacoes?dataInicio=${inicio}&dataFim=${fim}`),
  preencherTabelaHistoricoCliente);
}
