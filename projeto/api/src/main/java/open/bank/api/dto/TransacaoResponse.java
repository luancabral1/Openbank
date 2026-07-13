package open.bank.api.dto;

import open.bank.api.model.TipoTransacao;
import open.bank.api.model.Transacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransacaoResponse(
        Integer id,
        TipoTransacao tipoTransacao,
        BigDecimal valor,
        LocalDateTime dataTransacao,
        String descricao,
        Integer contaOrigemId,
        Integer contaDestinoId
) {
    public static TransacaoResponse fromEntity(Transacao transacao) {
        Integer origemId = transacao.getContaOrigem() == null ? null : transacao.getContaOrigem().getId();
        Integer destinoId = transacao.getContaDestino() == null ? null : transacao.getContaDestino().getId();

        return new TransacaoResponse(
                transacao.getId(),
                transacao.getTipoTransacao(),
                transacao.getValor(),
                transacao.getDataTransacao(),
                transacao.getDescricao(),
                origemId,
                destinoId
        );
    }
}
