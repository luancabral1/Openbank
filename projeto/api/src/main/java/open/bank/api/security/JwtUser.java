package open.bank.api.security;

public record JwtUser(
        Integer id,
        String nome,
        String email,
        String role
) {
}
