package open.bank.api.dto;

import jakarta.validation.constraints.NotNull;
import open.bank.api.model.EstadoConta;

public record AtualizarEstadoContaRequest(
        @NotNull(message = "O estado da conta e obrigatorio.")
        EstadoConta estado
) {
}
