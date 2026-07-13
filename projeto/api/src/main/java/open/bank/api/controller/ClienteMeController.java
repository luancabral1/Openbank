package open.bank.api.controller;

import jakarta.validation.Valid;
import open.bank.api.dto.ClienteResponse;
import open.bank.api.dto.ContaResponse;
import open.bank.api.dto.OperacaoRequest;
import open.bank.api.dto.SaldoResponse;
import open.bank.api.dto.TransacaoResponse;
import open.bank.api.dto.TransferenciaRequest;
import open.bank.api.security.JwtUser;
import open.bank.api.service.ClienteService;
import open.bank.api.service.ContaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/clientes/me")
public class ClienteMeController {

    private final ClienteService clienteService;
    private final ContaService contaService;

    public ClienteMeController(ClienteService clienteService, ContaService contaService) {
        this.clienteService = clienteService;
        this.contaService = contaService;
    }

    @GetMapping
    public ClienteResponse consultarMeusDados(@AuthenticationPrincipal JwtUser user) {
        return clienteService.procurarPorId(user.id());
    }

    @GetMapping("/contas")
    public List<ContaResponse> listarMinhasContas(@AuthenticationPrincipal JwtUser user) {
        return contaService.listarPorCliente(user.id());
    }

    @GetMapping("/contas/{contaId}")
    public ContaResponse consultarMinhaConta(
            @PathVariable Integer contaId,
            @AuthenticationPrincipal JwtUser user
    ) {
        return contaService.procurarPorIdDoCliente(contaId, user.id());
    }

    @GetMapping("/contas/{contaId}/saldo")
    public SaldoResponse consultarMeuSaldo(
            @PathVariable Integer contaId,
            @AuthenticationPrincipal JwtUser user
    ) {
        return contaService.consultarSaldoDoCliente(contaId, user.id());
    }

    @PostMapping("/contas/{contaId}/depositos")
    public ContaResponse depositarNaMinhaConta(
            @PathVariable Integer contaId,
            @AuthenticationPrincipal JwtUser user,
            @Valid @RequestBody OperacaoRequest request
    ) {
        return contaService.depositarDoCliente(contaId, user.id(), request);
    }

    @PostMapping("/contas/{contaId}/levantamentos")
    public ContaResponse levantarDaMinhaConta(
            @PathVariable Integer contaId,
            @AuthenticationPrincipal JwtUser user,
            @Valid @RequestBody OperacaoRequest request
    ) {
        return contaService.levantarDoCliente(contaId, user.id(), request);
    }

    @PostMapping("/transferencias")
    public TransacaoResponse transferirDaMinhaConta(
            @AuthenticationPrincipal JwtUser user,
            @Valid @RequestBody TransferenciaRequest request
    ) {
        return contaService.transferirDoCliente(user.id(), request);
    }

    @GetMapping("/contas/{contaId}/transacoes")
    public List<TransacaoResponse> consultarMeuHistorico(
            @PathVariable Integer contaId,
            @AuthenticationPrincipal JwtUser user,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim
    ) {
        return contaService.consultarHistoricoDoCliente(contaId, user.id(), dataInicio, dataFim);
    }
}
