package open.bank.api.dto;

import jakarta.validation.constraints.NotNull;

public record ContaRequest(
        @NotNull(message = "O cliente e obrigatorio.")
        Integer clienteId,

        @NotNull(message = "O tipo de conta e obrigatorio.")
        Integer tipoContaId
) {
}
