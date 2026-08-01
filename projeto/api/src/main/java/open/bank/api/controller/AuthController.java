package open.bank.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Autenticacao", description = "Login de clientes e funcionarios")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(
            summary = "Autentica um cliente",
            description = "Valida as credenciais do cliente e devolve um token JWT valido por 120 minutos."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Autenticacao bem-sucedida, token devolvido"),
            @ApiResponse(responseCode = "400", description = "Credenciais invalidas ou dados em falta")
    })

    @PostMapping("/login-cliente")
    public AuthResponse loginCliente(@Valid @RequestBody LoginRequest request) {
        return authService.loginCliente(request);
    }

    @Operation(
            summary = "Autentica um funcionario ou administrador",
            description = "Valida as credenciais e devolve um token JWT com o perfil correspondente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Autenticacao bem-sucedida, token devolvido"),
            @ApiResponse(responseCode = "400", description = "Credenciais invalidas ou dados em falta")
    })

    @PostMapping("/login-funcionario")
    public AuthResponse loginFuncionario(@Valid @RequestBody LoginRequest request) {
        return authService.loginFuncionario(request);
    }
}
