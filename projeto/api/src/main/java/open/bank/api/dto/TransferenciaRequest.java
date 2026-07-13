package open.bank.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record TransferenciaRequest(
        @NotNull(message = "A conta de origem e obrigatoria.")
        Integer contaOrigemId,

        @NotNull(message = "A conta de destino e obrigatoria.")
        Integer contaDestinoId,

        @NotNull(message = "O valor e obrigatorio.")
        @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero.")
        BigDecimal valor,

        @Size(max = 150, message = "A descricao deve ter no maximo 150 caracteres.")
        String descricao
) {
}
