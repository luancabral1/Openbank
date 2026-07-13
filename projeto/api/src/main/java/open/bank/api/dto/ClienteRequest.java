package open.bank.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank(message = "O nome e obrigatorio.")
        @Size(max = 100, message = "O nome deve ter no maximo 100 caracteres.")
        String nome,

        @NotBlank(message = "O email e obrigatorio.")
        @Email(message = "O email deve ser valido.")
        @Size(max = 100, message = "O email deve ter no maximo 100 caracteres.")
        String email,

        @Size(max = 20, message = "O telefone deve ter no maximo 20 caracteres.")
        String telefone,

        @Size(max = 20, message = "O NIF deve ter no maximo 20 caracteres.")
        String nif,

        @NotBlank(message = "A palavra-passe e obrigatoria.")
        @Size(min = 6, message = "A palavra-passe deve ter pelo menos 6 caracteres.")
        String password
) {
}
