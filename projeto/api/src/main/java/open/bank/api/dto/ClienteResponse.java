package open.bank.api.dto;

import open.bank.api.model.Cliente;

public record ClienteResponse(
        Integer id,
        String nome,
        String email,
        String telefone,
        String nif
) {
    public static ClienteResponse fromEntity(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getEmail(),
                cliente.getTelefone(),
                cliente.getNif()
        );
    }
}
