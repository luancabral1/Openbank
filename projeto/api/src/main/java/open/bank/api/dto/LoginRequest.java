package open.bank.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "O email e obrigatorio.")
        @Email(message = "O email deve ser valido.")
        String email,

        @NotBlank(message = "A palavra-passe e obrigatoria.")
        String password
) {
}
