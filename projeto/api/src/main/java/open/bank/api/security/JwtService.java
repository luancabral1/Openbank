package open.bank.api.security;

import open.bank.api.exception.RegraNegocioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class JwtService {

    @Value("${openbank.security.jwt.secret}")
    private String secret;

    @Value("${openbank.security.jwt.expiration-minutes:120}")
    private long expirationMinutes;

    public String gerarToken(Integer id, String nome, String email, String role) {
        Instant agora = Instant.now();
        Instant expiraEm = agora.plus(expirationMinutes, ChronoUnit.MINUTES);

        Map<String, Object> header = new LinkedHashMap<>();
        header.put("alg", "HS256");
        header.put("typ", "JWT");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", email);
        payload.put("id", id);
        payload.put("nome", nome);
        payload.put("role", normalizarRole(role));
        payload.put("iat", agora.getEpochSecond());
        payload.put("exp", expiraEm.getEpochSecond());

        String conteudo = codificarJson(header) + "." + codificarJson(payload);
        return conteudo + "." + assinar(conteudo);
    }

    public JwtUser validarToken(String token) {
        String[] partes = token.split("\\.");

        if (partes.length != 3) {
            throw new RegraNegocioException("Token invalido.");
        }

        String conteudo = partes[0] + "." + partes[1];
        String assinaturaEsperada = assinar(conteudo);

        if (!assinaturasIguais(assinaturaEsperada, partes[2])) {
            throw new RegraNegocioException("Token invalido.");
        }

        String payload = lerPayload(partes[1]);
        long exp = obterLong(payload, "exp");

        if (Instant.now().getEpochSecond() > exp) {
            throw new RegraNegocioException("Sessao expirada.");
        }

        return new JwtUser(
                obterInteger(payload, "id"),
                obterString(payload, "nome"),
                obterString(payload, "sub"),
                normalizarRole(obterString(payload, "role"))
        );
    }

    private String codificarJson(Map<String, Object> dados) {
        StringBuilder json = new StringBuilder("{");
        int posicao = 0;

        for (Map.Entry<String, Object> entrada : dados.entrySet()) {
            if (posicao > 0) {
                json.append(",");
            }

            json.append("\"").append(escaparJson(entrada.getKey())).append("\":");

            Object valor = entrada.getValue();

            if (valor instanceof Number || valor instanceof Boolean) {
                json.append(valor);
            } else {
                json.append("\"").append(escaparJson(String.valueOf(valor))).append("\"");
            }

            posicao++;
        }

        json.append("}");

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(json.toString().getBytes(StandardCharsets.UTF_8));
    }

    private String lerPayload(String payloadBase64) {
        try {
            byte[] json = Base64.getUrlDecoder().decode(payloadBase64);
            return new String(json, StandardCharsets.UTF_8);
        } catch (Exception exception) {
            throw new RegraNegocioException("Token invalido.");
        }
    }

    private String assinar(String conteudo) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec chave = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(chave);
            byte[] assinatura = mac.doFinal(conteudo.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(assinatura);
        } catch (Exception exception) {
            throw new IllegalStateException("Nao foi possivel assinar o token.", exception);
        }
    }

    private boolean assinaturasIguais(String assinaturaEsperada, String assinaturaRecebida) {
        return MessageDigest.isEqual(
                assinaturaEsperada.getBytes(StandardCharsets.UTF_8),
                assinaturaRecebida.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String obterString(String payload, String campo) {
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(campo) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher matcher = pattern.matcher(payload);

        if (!matcher.find()) {
            throw new RegraNegocioException("Token invalido.");
        }

        return desescaparJson(matcher.group(1));
    }

    private Integer obterInteger(String payload, String campo) {
        return Math.toIntExact(obterLong(payload, campo));
    }

    private long obterLong(String payload, String campo) {
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(campo) + "\"\\s*:\\s*(\\d+)");
        Matcher matcher = pattern.matcher(payload);

        if (!matcher.find()) {
            throw new RegraNegocioException("Token invalido.");
        }

        return Long.parseLong(matcher.group(1));
    }

    private String normalizarRole(String role) {
        return role == null ? "" : role.trim().toUpperCase();
    }

    private String escaparJson(String valor) {
        StringBuilder texto = new StringBuilder();

        for (int i = 0; i < valor.length(); i++) {
            char caractere = valor.charAt(i);

            switch (caractere) {
                case '"' -> texto.append("\\\"");
                case '\\' -> texto.append("\\\\");
                case '\b' -> texto.append("\\b");
                case '\f' -> texto.append("\\f");
                case '\n' -> texto.append("\\n");
                case '\r' -> texto.append("\\r");
                case '\t' -> texto.append("\\t");
                default -> texto.append(caractere);
            }
        }

        return texto.toString();
    }

    private String desescaparJson(String valor) {
        StringBuilder texto = new StringBuilder();

        for (int i = 0; i < valor.length(); i++) {
            char caractere = valor.charAt(i);

            if (caractere != '\\' || i + 1 >= valor.length()) {
                texto.append(caractere);
                continue;
            }

            char proximo = valor.charAt(++i);

            switch (proximo) {
                case '"' -> texto.append('"');
                case '\\' -> texto.append('\\');
                case '/' -> texto.append('/');
                case 'b' -> texto.append('\b');
                case 'f' -> texto.append('\f');
                case 'n' -> texto.append('\n');
                case 'r' -> texto.append('\r');
                case 't' -> texto.append('\t');
                default -> texto.append(proximo);
            }
        }

        return texto.toString();
    }
}
