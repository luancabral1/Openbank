package open.bank.api.dto;

import open.bank.api.model.Relatorio;

import java.time.LocalDateTime;

public record RelatorioResponse(
        Integer id,
        String tipoRelatorio,
        LocalDateTime dataGeracao,
        Integer funcionarioId,
        String funcionarioNome
) {
    public static RelatorioResponse fromEntity(Relatorio relatorio) {
        return new RelatorioResponse(
                relatorio.getId(),
                relatorio.getTipoRelatorio(),
                relatorio.getDataGeracao(),
                relatorio.getFuncionario().getId(),
                relatorio.getFuncionario().getNome()
        );
    }
}
