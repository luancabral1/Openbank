package open.bank.api.controller;

import jakarta.validation.Valid;
import open.bank.api.dto.AuthResponse;
import open.bank.api.dto.LoginRequest;
import open.bank.api.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login-cliente")
    public AuthResponse loginCliente(@Valid @RequestBody LoginRequest request) {
        return authService.loginCliente(request);
    }

    @PostMapping("/login-funcionario")
    public AuthResponse loginFuncionario(@Valid @RequestBody LoginRequest request) {
        return authService.loginFuncionario(request);
    }
}
