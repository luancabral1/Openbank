package open.bank.api.service;

import open.bank.api.dto.AtualizarEstadoContaRequest;
import open.bank.api.dto.ContaRequest;
import open.bank.api.dto.ContaResponse;
import open.bank.api.dto.OperacaoRequest;
import open.bank.api.dto.SaldoResponse;
import open.bank.api.dto.TransacaoResponse;
import open.bank.api.dto.TransferenciaRequest;
import open.bank.api.exception.RecursoNaoEncontradoException;
import open.bank.api.exception.RegraNegocioException;
import open.bank.api.model.Cliente;
import open.bank.api.model.Conta;
import open.bank.api.model.EstadoConta;
import open.bank.api.model.Funcionario;
import open.bank.api.model.TipoConta;
import open.bank.api.model.TipoTransacao;
import open.bank.api.model.Transacao;
import open.bank.api.repository.ContaRepository;
import open.bank.api.repository.FuncionarioRepository;
import open.bank.api.repository.TipoContaRepository;
import open.bank.api.repository.TransacaoRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ContaService {

    private static final DateTimeFormatter FORMATO_DATA_CONTA = DateTimeFormatter.BASIC_ISO_DATE;

    private final ContaRepository contaRepository;
    private final TipoContaRepository tipoContaRepository;
    private final TransacaoRepository transacaoRepository;
    private final ClienteService clienteService;
    private final FuncionarioRepository funcionarioRepository;

    public ContaService(
            ContaRepository contaRepository,
            TipoContaRepository tipoContaRepository,
            TransacaoRepository transacaoRepository,
            ClienteService clienteService,
            FuncionarioRepository funcionarioRepository
    ) {
        this.contaRepository = contaRepository;
        this.tipoContaRepository = tipoContaRepository;
        this.transacaoRepository = transacaoRepository;
        this.clienteService = clienteService;
        this.funcionarioRepository = funcionarioRepository;
    }

    @Transactional
    public ContaResponse criarConta(ContaRequest request) {
        Cliente cliente = clienteService.procurarEntidadePorId(request.clienteId());
        TipoConta tipoConta = tipoContaRepository.findById(request.tipoContaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tipo de conta nao encontrado."));

        Conta conta = new Conta();
        conta.setCliente(cliente);
        conta.setTipoConta(tipoConta);
        conta.setNumeroConta(gerarNumeroConta());
        conta.setSaldo(BigDecimal.ZERO);
        conta.setEstado(EstadoConta.ATIVA);
        conta.setDataCriacao(LocalDate.now());

        return ContaResponse.fromEntity(contaRepository.save(conta));
    }

    @Transactional(readOnly = true)
    public ContaResponse procurarPorId(Integer id) {
        return ContaResponse.fromEntity(procurarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public List<ContaResponse> listarPorCliente(Integer clienteId) {
        clienteService.procurarEntidadePorId(clienteId);

        return contaRepository.findByClienteId(clienteId).stream()
                .map(ContaResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ContaResponse procurarPorIdDoCliente(Integer contaId, Integer clienteId) {
        return ContaResponse.fromEntity(procurarContaDoCliente(contaId, clienteId));
    }

    @Transactional(readOnly = true)
    public SaldoResponse consultarSaldo(Integer contaId) {
        Conta conta = procurarEntidadePorId(contaId);

        return new SaldoResponse(
                conta.getId(),
                conta.getNumeroConta(),
                conta.getSaldo(),
                conta.getEstado()
        );
    }

    @Transactional(readOnly = true)
    public SaldoResponse consultarSaldoDoCliente(Integer contaId, Integer clienteId) {
        Conta conta = procurarContaDoCliente(contaId, clienteId);

        return new SaldoResponse(
                conta.getId(),
                conta.getNumeroConta(),
                conta.getSaldo(),
                conta.getEstado()
        );
    }

    @Transactional
    public ContaResponse atualizarEstado(Integer contaId, AtualizarEstadoContaRequest request) {
        Conta conta = procurarEntidadePorId(contaId);
        conta.setEstado(request.estado());

        return ContaResponse.fromEntity(contaRepository.save(conta));
    }

    @Transactional
    public void eliminarConta(Integer contaId) {
        Conta conta = procurarEntidadePorId(contaId);
        transacaoRepository.deleteByContaId(contaId);
        contaRepository.delete(conta);
    }

    @Transactional
    public ContaResponse depositar(Integer contaId, OperacaoRequest request) {
        return depositar(contaId, request, null);
    }

    @Transactional
    public ContaResponse depositar(Integer contaId, OperacaoRequest request, Integer funcionarioId) {
        Conta conta = procurarEntidadePorId(contaId);
        validarContaAtiva(conta);
        validarValorPositivo(request.valor());

        conta.setSaldo(conta.getSaldo().add(request.valor()));
        contaRepository.save(conta);

        registarTransacao(
                TipoTransacao.DEPOSITO,
                request.valor(),
                null,
                conta,
                request.descricao(),
                funcionarioId
        );

        return ContaResponse.fromEntity(conta);
    }

    @Transactional
    public ContaResponse depositarDoCliente(Integer contaId, Integer clienteId, OperacaoRequest request) {
        procurarContaDoCliente(contaId, clienteId);
        return depositar(contaId, request);
    }

    @Transactional
    public ContaResponse levantar(Integer contaId, OperacaoRequest request) {
        return levantar(contaId, request, null);
    }

    @Transactional
    public ContaResponse levantar(Integer contaId, OperacaoRequest request, Integer funcionarioId) {
        Conta conta = procurarEntidadePorId(contaId);
        validarContaAtiva(conta);
        validarValorPositivo(request.valor());
        validarSaldoSuficiente(conta, request.valor());

        conta.setSaldo(conta.getSaldo().subtract(request.valor()));
        contaRepository.save(conta);

        registarTransacao(
                TipoTransacao.LEVANTAMENTO,
                request.valor(),
                conta,
                null,
                request.descricao(),
                funcionarioId
        );

        return ContaResponse.fromEntity(conta);
    }

    @Transactional
    public ContaResponse levantarDoCliente(Integer contaId, Integer clienteId, OperacaoRequest request) {
        procurarContaDoCliente(contaId, clienteId);
        return levantar(contaId, request);
    }

    @Transactional
    public TransacaoResponse transferir(TransferenciaRequest request) {
        return transferir(request, null);
    }

    @Transactional
    public TransacaoResponse transferir(TransferenciaRequest request, Integer funcionarioId) {
        validarValorPositivo(request.valor());

        if (request.contaOrigemId().equals(request.contaDestinoId())) {
            throw new RegraNegocioException("A conta de origem nao pode ser igual a conta de destino.");
        }

        Conta origem = procurarEntidadePorId(request.contaOrigemId());
        Conta destino = procurarEntidadePorId(request.contaDestinoId());

        validarContaAtiva(origem);
        validarContaAtiva(destino);
        validarSaldoSuficiente(origem, request.valor());

        origem.setSaldo(origem.getSaldo().subtract(request.valor()));
        destino.setSaldo(destino.getSaldo().add(request.valor()));

        contaRepository.save(origem);
        contaRepository.save(destino);

        Transacao transacao = registarTransacao(
                TipoTransacao.TRANSFERENCIA,
                request.valor(),
                origem,
                destino,
                request.descricao(),
                funcionarioId
        );

        return TransacaoResponse.fromEntity(transacao);
    }

    @Transactional
    public TransacaoResponse transferirDoCliente(Integer clienteId, TransferenciaRequest request) {
        procurarContaDoCliente(request.contaOrigemId(), clienteId);
        return transferir(request);
    }

    @Transactional(readOnly = true)
    public List<TransacaoResponse> consultarHistorico(Integer contaId, LocalDate dataInicio, LocalDate dataFim) {
        procurarEntidadePorId(contaId);

        LocalDateTime inicio = dataInicio == null ? null : dataInicio.atStartOfDay();
        LocalDateTime fim = dataFim == null ? null : dataFim.atTime(23, 59, 59);

        return transacaoRepository.buscarHistoricoDaConta(contaId, inicio, fim).stream()
                .map(TransacaoResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TransacaoResponse> consultarHistoricoDoCliente(
            Integer contaId,
            Integer clienteId,
            LocalDate dataInicio,
            LocalDate dataFim
    ) {
        procurarContaDoCliente(contaId, clienteId);
        return consultarHistorico(contaId, dataInicio, dataFim);
    }

    public Conta procurarEntidadePorId(Integer id) {
        return contaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta nao encontrada."));
    }

    private Conta procurarContaDoCliente(Integer contaId, Integer clienteId) {
        Conta conta = procurarEntidadePorId(contaId);

        if (!conta.getCliente().getId().equals(clienteId)) {
            throw new AccessDeniedException("Acesso negado a esta conta.");
        }

        return conta;
    }

    private Transacao registarTransacao(
            TipoTransacao tipo,
            BigDecimal valor,
            Conta origem,
            Conta destino,
            String descricao,
            Integer funcionarioId
    ) {
        Transacao transacao = new Transacao();
        transacao.setTipoTransacao(tipo);
        transacao.setValor(valor);
        transacao.setContaOrigem(origem);
        transacao.setContaDestino(destino);
        transacao.setDescricao(descricao);
        transacao.setDataTransacao(LocalDateTime.now());

        if (funcionarioId != null) {
            Funcionario funcionario = funcionarioRepository.findById(funcionarioId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Funcionario nao encontrado."));
            transacao.setFuncionario(funcionario);
        }

        return transacaoRepository.save(transacao);
    }

    private void validarContaAtiva(Conta conta) {
        if (conta.getEstado() != EstadoConta.ATIVA) {
            throw new RegraNegocioException("A conta nao esta ativa.");
        }
    }

    private void validarSaldoSuficiente(Conta conta, BigDecimal valor) {
        if (conta.getSaldo().compareTo(valor) < 0) {
            throw new RegraNegocioException("Saldo insuficiente.");
        }
    }

    private void validarValorPositivo(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException("O valor deve ser maior que zero.");
        }
    }

    private String gerarNumeroConta() {
        String numero;

        do {
            int sufixo = ThreadLocalRandom.current().nextInt(100000, 1000000);
            numero = "OB" + LocalDate.now().format(FORMATO_DATA_CONTA) + sufixo;
        } while (contaRepository.existsByNumeroConta(numero));

        return numero;
    }
}
