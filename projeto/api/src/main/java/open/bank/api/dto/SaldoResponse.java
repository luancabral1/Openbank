package open.bank.api.dto;

import open.bank.api.model.EstadoConta;

import java.math.BigDecimal;

public record SaldoResponse(
        Integer contaId,
        String numeroConta,
        BigDecimal saldo,
        EstadoConta estado
) {
}
