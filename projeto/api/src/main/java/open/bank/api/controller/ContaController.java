package open.bank.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import open.bank.api.dto.AtualizarEstadoContaRequest;
import open.bank.api.dto.ContaRequest;
import open.bank.api.dto.ContaResponse;
import open.bank.api.dto.OperacaoRequest;
import open.bank.api.dto.SaldoResponse;
import open.bank.api.dto.TransacaoResponse;
import open.bank.api.dto.TransferenciaRequest;
import open.bank.api.security.JwtUser;
import open.bank.api.service.ContaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Contas", description = "Gestao de contas e operacoes financeiras")
public class ContaController {

    private final ContaService contaService;

    public ContaController(ContaService contaService) {
        this.contaService = contaService;
    }

    @Operation(summary = "Cria uma nova conta bancaria para um cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Conta criada com saldo zero e estado ATIVA"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "404", description = "Cliente ou tipo de conta nao encontrado")
    })
    @PostMapping("/contas")
    @ResponseStatus(HttpStatus.CREATED)
    public ContaResponse criarConta(@Valid @RequestBody ContaRequest request) {
        return contaService.criarConta(request);
    }

    @Operation(summary = "Devolve os dados de uma conta pelo seu identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Conta encontrada"),
            @ApiResponse(responseCode = "404", description = "Conta nao encontrada")
    })
    @GetMapping("/contas/{id}")
    public ContaResponse procurarConta(@PathVariable Integer id) {
        return contaService.procurarPorId(id);
    }

    @Operation(summary = "Lista todas as contas de um cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de contas, possivelmente vazia"),
            @ApiResponse(responseCode = "404", description = "Cliente nao encontrado")
    })
    @GetMapping("/clientes/{clienteId}/contas")
    public List<ContaResponse> listarContasDoCliente(@PathVariable Integer clienteId) {
        return contaService.listarPorCliente(clienteId);
    }

    @Operation(summary = "Consulta o saldo atual de uma conta")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Saldo e estado da conta"),
            @ApiResponse(responseCode = "404", description = "Conta nao encontrada")
    })
    @GetMapping("/contas/{id}/saldo")
    public SaldoResponse consultarSaldo(@PathVariable Integer id) {
        return contaService.consultarSaldo(id);
    }

    @Operation(
            summary = "Altera o estado de uma conta",
            description = "Permite ativar, suspender ou encerrar uma conta. Contas que nao estejam ATIVAS nao podem movimentar dinheiro."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado atualizado"),
            @ApiResponse(responseCode = "400", description = "Estado invalido"),
            @ApiResponse(responseCode = "404", description = "Conta nao encontrada")
    })
    @PatchMapping("/contas/{id}/estado")
    public ContaResponse atualizarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody AtualizarEstadoContaRequest request
    ) {
        return contaService.atualizarEstado(id, request);
    }

    @Operation(summary = "Elimina uma conta e as respetivas transacoes")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Conta eliminada"),
            @ApiResponse(responseCode = "404", description = "Conta nao encontrada")
    })
    @DeleteMapping("/contas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarConta(@PathVariable Integer id) {
        contaService.eliminarConta(id);
    }

    @Operation(
            summary = "Deposita um montante numa conta",
            description = "Credita o valor na conta e regista a transacao, associando o funcionario que executou a operacao."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Deposito efetuado, saldo atualizado"),
            @ApiResponse(responseCode = "400", description = "Valor menor ou igual a zero, ou conta nao ativa"),
            @ApiResponse(responseCode = "404", description = "Conta nao encontrada")
    })
    @PostMapping("/contas/{id}/depositos")
    public ContaResponse depositar(
            @PathVariable Integer id,
            @AuthenticationPrincipal JwtUser user,
            @Valid @RequestBody OperacaoRequest request
    ) {
        return contaService.depositar(id, request, user.id());
    }

    @Operation(
            summary = "Levanta um montante de uma conta",
            description = "Debita o valor apos validar que existe saldo suficiente e que a conta esta ativa."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Levantamento efetuado, saldo atualizado"),
            @ApiResponse(responseCode = "400", description = "Saldo insuficiente, valor invalido ou conta nao ativa"),
            @ApiResponse(responseCode = "404", description = "Conta nao encontrada")
    })
    @PostMapping("/contas/{id}/levantamentos")
    public ContaResponse levantar(
            @PathVariable Integer id,
            @AuthenticationPrincipal JwtUser user,
            @Valid @RequestBody OperacaoRequest request
    ) {
        return contaService.levantar(id, request, user.id());
    }

    @Operation(
            summary = "Transfere um montante entre duas contas",
            description = "Debita a conta de origem e credita a de destino numa unica transacao atomica. A origem nao pode ser igual ao destino e ambas as contas tem de estar ativas."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transferencia concluida"),
            @ApiResponse(responseCode = "400", description = "Saldo insuficiente, valor invalido, contas iguais ou conta nao ativa"),
            @ApiResponse(responseCode = "404", description = "Conta de origem ou de destino nao encontrada")
    })
    @PostMapping("/transferencias")
    public TransacaoResponse transferir(
            @AuthenticationPrincipal JwtUser user,
            @Valid @RequestBody TransferenciaRequest request
    ) {
        return contaService.transferir(request, user.id());
    }

    @Operation(
            summary = "Consulta o historico de transacoes de uma conta",
            description = "Devolve as transacoes em que a conta e origem ou destino, opcionalmente filtradas por intervalo de datas."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de transacoes por ordem cronologica decrescente"),
            @ApiResponse(responseCode = "404", description = "Conta nao encontrada")
    })
    @GetMapping("/contas/{id}/transacoes")
    public List<TransacaoResponse> consultarHistorico(
            @PathVariable Integer id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim
    ) {
        return contaService.consultarHistorico(id, dataInicio, dataFim);
    }
}
