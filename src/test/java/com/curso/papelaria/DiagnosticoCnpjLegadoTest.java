package com.curso.papelaria;

import com.curso.papelaria.support.DadosDeTeste;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Aula 10: valida a consulta de diagnóstico documentada em docs/10aula-evidencias.md,
 * usada antes de publicar o endurecimento do CNPJ para localizar fornecedores legados inválidos.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DiagnosticoCnpjLegadoTest {

    static final String CONSULTA_CNPJ_INVALIDO = """
            SELECT f.id, f.cnpj FROM fornecedor f
            WHERE f.cnpj !~ '^[0-9]{14}$'
               OR f.cnpj ~ '^([0-9])\\1{13}$'
               OR CASE WHEN f.cnpj ~ '^[0-9]{14}$' THEN
                    (SELECT CASE WHEN s % 11 < 2 THEN 0 ELSE 11 - s % 11 END
                       FROM (SELECT sum(substr(f.cnpj, t.i::int, 1)::int * t.w) AS s
                               FROM unnest(ARRAY[5,4,3,2,9,8,7,6,5,4,3,2]) WITH ORDINALITY AS t(w, i)) x)
                    <> substr(f.cnpj, 13, 1)::int
                    OR
                    (SELECT CASE WHEN s % 11 < 2 THEN 0 ELSE 11 - s % 11 END
                       FROM (SELECT sum(substr(f.cnpj, t.i::int, 1)::int * t.w) AS s
                               FROM unnest(ARRAY[6,5,4,3,2,9,8,7,6,5,4,3,2]) WITH ORDINALITY AS t(w, i)) x)
                    <> substr(f.cnpj, 14, 1)::int
                  ELSE false END
            """;
    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void consultaDeveListarSomenteFornecedoresComCnpjInvalido() {
        String valido = DadosDeTeste.gerarCnpj(System.nanoTime());
        String digitoErrado = valido.substring(0, 13) + (valido.charAt(13) == '9' ? '0' : (char) (valido.charAt(13) + 1));
        String repetido = "11111111111111";
        String semFormato = "123";
        for (String cnpj : List.of(valido, digitoErrado, repetido, semFormato)) {
            jdbc.update("INSERT INTO fornecedor (razao_social, cnpj, status) VALUES (?, ?, 'ATIVO')",
                    "Legado " + cnpj, cnpj);
        }

        List<String> suspeitos = jdbc.queryForList(CONSULTA_CNPJ_INVALIDO).stream()
                .map(linha -> linha.get("cnpj").toString())
                .toList();

        assertTrue(suspeitos.stream().noneMatch(valido::equals));
        assertEquals(3, suspeitos.stream().filter(linha ->
                linha.equals(digitoErrado) || linha.equals(repetido) || linha.equals(semFormato)).count());
    }
}