package open.bank.api.dto;

public record AuthResponse(
        String token,
        String role,
        String nome,
        Integer id
) {
}
