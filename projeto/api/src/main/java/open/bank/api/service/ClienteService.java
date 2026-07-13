package open.bank.api.service;

import open.bank.api.dto.ClienteAtualizarRequest;
import open.bank.api.dto.ClienteRequest;
import open.bank.api.dto.ClienteResponse;
import open.bank.api.exception.RecursoNaoEncontradoException;
import open.bank.api.exception.RegraNegocioException;
import open.bank.api.model.Cliente;
import open.bank.api.repository.ClienteRepository;
import open.bank.api.repository.ContaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;
    private final ContaRepository contaRepository;

    public ClienteService(
            ClienteRepository clienteRepository,
            PasswordEncoder passwordEncoder,
            ContaRepository contaRepository
    ) {
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
        this.contaRepository = contaRepository;
    }

    @Transactional
    public ClienteResponse criar(ClienteRequest request) {
        validarEmailNovo(request.email());
        validarNifNovo(request.nif());

        Cliente cliente = new Cliente();
        cliente.setNome(request.nome().trim());
        cliente.setEmail(request.email().trim().toLowerCase());
        cliente.setTelefone(normalizarTextoOpcional(request.telefone()));
        cliente.setNif(normalizarTextoOpcional(request.nif()));
        cliente.setPasswordHash(passwordEncoder.encode(request.password()));

        return ClienteResponse.fromEntity(clienteRepository.save(cliente));
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar(String pesquisa) {
        List<Cliente> clientes;

        if (temTexto(pesquisa)) {
            String termo = pesquisa.trim();
            clientes = clienteRepository.findByNomeContainingIgnoreCaseOrEmailContainingIgnoreCaseOrNifContainingIgnoreCase(
                    termo,
                    termo,
                    termo
            );
        } else {
            clientes = clienteRepository.findAll();
        }

        return clientes.stream()
                .map(ClienteResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse procurarPorId(Integer id) {
        return ClienteResponse.fromEntity(procurarEntidadePorId(id));
    }

    @Transactional
    public ClienteResponse atualizar(Integer id, ClienteAtualizarRequest request) {
        Cliente cliente = procurarEntidadePorId(id);

        String emailNormalizado = request.email().trim().toLowerCase();
        String nifNormalizado = normalizarTextoOpcional(request.nif());

        if (clienteRepository.existsByEmailAndIdNot(emailNormalizado, id)) {
            throw new RegraNegocioException("Ja existe outro cliente com este email.");
        }

        if (temTexto(nifNormalizado) && clienteRepository.existsByNifAndIdNot(nifNormalizado, id)) {
            throw new RegraNegocioException("Ja existe outro cliente com este NIF.");
        }

        cliente.setNome(request.nome().trim());
        cliente.setEmail(emailNormalizado);
        cliente.setTelefone(normalizarTextoOpcional(request.telefone()));
        cliente.setNif(nifNormalizado);

        return ClienteResponse.fromEntity(clienteRepository.save(cliente));
    }

    @Transactional
    public void eliminar(Integer id) {
        Cliente cliente = procurarEntidadePorId(id);

        if (contaRepository.existsByClienteId(id)) {
            throw new RegraNegocioException(
                    "Nao e possivel eliminar o cliente porque existem contas associadas. Encerre ou elimine as contas primeiro."
            );
        }

        clienteRepository.delete(cliente);
    }

    public Cliente procurarEntidadePorId(Integer id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente nao encontrado."));
    }

    private void validarEmailNovo(String email) {
        if (clienteRepository.existsByEmail(email.trim().toLowerCase())) {
            throw new RegraNegocioException("Ja existe um cliente com este email.");
        }
    }

    private void validarNifNovo(String nif) {
        String nifNormalizado = normalizarTextoOpcional(nif);

        if (temTexto(nifNormalizado) && clienteRepository.existsByNif(nifNormalizado)) {
            throw new RegraNegocioException("Ja existe um cliente com este NIF.");
        }
    }

    private String normalizarTextoOpcional(String texto) {
        return temTexto(texto) ? texto.trim() : null;
    }

    private boolean temTexto(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }
}
