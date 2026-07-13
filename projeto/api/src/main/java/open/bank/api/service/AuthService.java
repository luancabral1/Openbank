package open.bank.api.service;

import open.bank.api.dto.AuthResponse;
import open.bank.api.dto.LoginRequest;
import open.bank.api.exception.RegraNegocioException;
import open.bank.api.model.Cliente;
import open.bank.api.model.Funcionario;
import open.bank.api.repository.ClienteRepository;
import open.bank.api.repository.FuncionarioRepository;
import open.bank.api.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final ClienteRepository clienteRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            ClienteRepository clienteRepository,
            FuncionarioRepository funcionarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.clienteRepository = clienteRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public AuthResponse loginCliente(LoginRequest request) {
        Cliente cliente = clienteRepository.findByEmail(normalizarEmail(request.email()))
                .orElseThrow(this::erroLogin);

        validarPassword(request.password(), cliente.getPasswordHash());

        String role = "CLIENTE";
        String token = jwtService.gerarToken(cliente.getId(), cliente.getNome(), cliente.getEmail(), role);

        return new AuthResponse(token, role, cliente.getNome(), cliente.getId());
    }

    @Transactional(readOnly = true)
    public AuthResponse loginFuncionario(LoginRequest request) {
        Funcionario funcionario = funcionarioRepository.findByEmail(normalizarEmail(request.email()))
                .orElseThrow(this::erroLogin);

        validarPassword(request.password(), funcionario.getPasswordHash());

        String role = normalizarPerfil(funcionario.getPerfil());
        String token = jwtService.gerarToken(funcionario.getId(), funcionario.getNome(), funcionario.getEmail(), role);

        return new AuthResponse(token, role, funcionario.getNome(), funcionario.getId());
    }

    private void validarPassword(String passwordDigitada, String passwordHash) {
        if (!passwordEncoder.matches(passwordDigitada, passwordHash)) {
            throw erroLogin();
        }
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String normalizarPerfil(String perfil) {
        if (perfil == null || perfil.isBlank()) {
            return "FUNCIONARIO";
        }

        String perfilNormalizado = perfil.trim().toUpperCase();

        return switch (perfilNormalizado) {
            case "ADMIN", "ADMINISTRADOR" -> "ADMINISTRADOR";
            case "GESTOR", "FUNCIONARIO" -> "FUNCIONARIO";
            default -> "FUNCIONARIO";
        };
    }

    private RegraNegocioException erroLogin() {
        return new RegraNegocioException("Email ou palavra-passe invalidos.");
    }
}
