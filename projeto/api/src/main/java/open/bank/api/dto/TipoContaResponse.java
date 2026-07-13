package open.bank.api.dto;

import open.bank.api.model.TipoConta;

public record TipoContaResponse(
        Integer id,
        String nomeTipo,
        String descricao
) {
    public static TipoContaResponse fromEntity(TipoConta tipoConta) {
        return new TipoContaResponse(
                tipoConta.getId(),
                tipoConta.getNomeTipo(),
                tipoConta.getDescricao()
        );
    }
}
