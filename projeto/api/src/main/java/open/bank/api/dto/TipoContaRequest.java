package open.bank.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TipoContaRequest(
        @NotBlank(message = "O nome do tipo de conta e obrigatorio.")
        @Size(max = 50, message = "O nome do tipo de conta deve ter no maximo 50 caracteres.")
        String nomeTipo,

        @Size(max = 150, message = "A descricao deve ter no maximo 150 caracteres.")
        String descricao
) {
}
