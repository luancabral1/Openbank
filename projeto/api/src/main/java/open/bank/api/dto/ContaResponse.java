package open.bank.api.dto;

import open.bank.api.model.Conta;
import open.bank.api.model.EstadoConta;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContaResponse(
        Integer id,
        String numeroConta,
        BigDecimal saldo,
        EstadoConta estado,
        LocalDate dataCriacao,
        Integer clienteId,
        String clienteNome,
        Integer tipoContaId,
        String tipoContaNome
) {
    public static ContaResponse fromEntity(Conta conta) {
        return new ContaResponse(
                conta.getId(),
                conta.getNumeroConta(),
                conta.getSaldo(),
                conta.getEstado(),
                conta.getDataCriacao(),
                conta.getCliente().getId(),
                conta.getCliente().getNome(),
                conta.getTipoConta().getId(),
                conta.getTipoConta().getNomeTipo()
        );
    }
}
