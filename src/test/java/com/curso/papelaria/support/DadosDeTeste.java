package com.curso.papelaria.support;

import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import java.time.Instant;
import java.util.List;

/** Utilitários de teste: documentos fiscais válidos e JWT assinado com a chave de teste. */
public final class DadosDeTeste {

    private DadosDeTeste() {
    }

    public static String gerarCpf(long semente) {
        String base = "%09d".formatted(Math.floorMod(semente, 1_000_000_000L));
        if (base.chars().distinct().count() == 1) {
            base = "123456789";
        }
        int primeiro = digitoCpf(base, 10);
        int segundo = digitoCpf(base + primeiro, 11);
        return base + primeiro + segundo;
    }

    public static String gerarCnpj(long semente) {
        String base = "%08d0001".formatted(Math.floorMod(semente, 100_000_000L));
        if (base.chars().distinct().count() == 1) {
            base = "123456780001";
        }
        int primeiro = digitoCnpj(base);
        int segundo = digitoCnpj(base + primeiro);
        return base + primeiro + segundo;
    }

    /** Emite um access token com os perfis informados, sem passar pelo login. */
    public static String emitirToken(JwtEncoder encoder, String login, String... perfis) {
        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("https://papelaria2026.local")
                .subject(login)
                .issuedAt(agora)
                .expiresAt(agora.plusSeconds(600))
                .claim("perfis", List.of(perfis))
                .build();
        return encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    private static int digitoCpf(String numeros, int pesoInicial) {
        int soma = 0;
        for (int i = 0; i < numeros.length(); i++) {
            soma += Character.getNumericValue(numeros.charAt(i)) * (pesoInicial - i);
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private static int digitoCnpj(String base) {
        int peso = base.length() - 7;
        int soma = 0;
        for (int i = 0; i < base.length(); i++) {
            soma += Character.getNumericValue(base.charAt(i)) * peso;
            peso--;
            if (peso == 1) {
                peso = 9;
            }
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}