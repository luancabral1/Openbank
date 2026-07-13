package open.bank.api.controller;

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
public class ContaController {

    private final ContaService contaService;

    public ContaController(ContaService contaService) {
        this.contaService = contaService;
    }

    @PostMapping("/contas")
    @ResponseStatus(HttpStatus.CREATED)
    public ContaResponse criarConta(@Valid @RequestBody ContaRequest request) {
        return contaService.criarConta(request);
    }

    @GetMapping("/contas/{id}")
    public ContaResponse procurarConta(@PathVariable Integer id) {
        return contaService.procurarPorId(id);
    }

    @GetMapping("/clientes/{clienteId}/contas")
    public List<ContaResponse> listarContasDoCliente(@PathVariable Integer clienteId) {
        return contaService.listarPorCliente(clienteId);
    }

    @GetMapping("/contas/{id}/saldo")
    public SaldoResponse consultarSaldo(@PathVariable Integer id) {
        return contaService.consultarSaldo(id);
    }

    @PatchMapping("/contas/{id}/estado")
    public ContaResponse atualizarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody AtualizarEstadoContaRequest request
    ) {
        return contaService.atualizarEstado(id, request);
    }

    @DeleteMapping("/contas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarConta(@PathVariable Integer id) {
        contaService.eliminarConta(id);
    }

    @PostMapping("/contas/{id}/depositos")
    public ContaResponse depositar(
            @PathVariable Integer id,
            @AuthenticationPrincipal JwtUser user,
            @Valid @RequestBody OperacaoRequest request
    ) {
        return contaService.depositar(id, request, user.id());
    }

    @PostMapping("/contas/{id}/levantamentos")
    public ContaResponse levantar(
            @PathVariable Integer id,
            @AuthenticationPrincipal JwtUser user,
            @Valid @RequestBody OperacaoRequest request
    ) {
        return contaService.levantar(id, request, user.id());
    }

    @PostMapping("/transferencias")
    public TransacaoResponse transferir(
            @AuthenticationPrincipal JwtUser user,
            @Valid @RequestBody TransferenciaRequest request
    ) {
        return contaService.transferir(request, user.id());
    }

    @GetMapping("/contas/{id}/transacoes")
    public List<TransacaoResponse> consultarHistorico(
            @PathVariable Integer id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim
    ) {
        return contaService.consultarHistorico(id, dataInicio, dataFim);
    }
}
