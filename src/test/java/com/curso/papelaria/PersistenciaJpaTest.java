package com.curso.papelaria;

import com.curso.papelaria.domain.CategoriaMaterial;
import com.curso.papelaria.domain.Material;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.Query;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
class PersistenciaJpaTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @Transactional
    void devePersistirERelerCategoriaEMaterial() {

        CategoriaMaterial categoria =
                new CategoriaMaterial("Canetas");

        Material material = new Material(
                "CAN001",
                "Caneta azul",
                new BigDecimal("10.000"),
                new BigDecimal("3.50"),
                LocalDate.of(2026, 9, 3)
        );

        categoria.adicionarMaterial(material);

        entityManager.persist(categoria);
        entityManager.persist(material);
        entityManager.flush();

        Long materialId = material.getId();

        entityManager.clear();

        Material recuperado =
                entityManager.find(Material.class, materialId);

        assertNotNull(recuperado);
        assertEquals(
                "Caneta azul",
                recuperado.getDescricao()
        );

        assertEquals(
                "Canetas",
                recuperado.getCategoria().getNome()
        );
    }
    @Test
    @Transactional
    void deveTerTodosOsChangeSetsDasAulas04A17Executados() {

        Query query = entityManager.createNativeQuery(
                "SELECT COUNT(*) FROM databasechangelog"
        );

        Number quantidade = (Number) query.getSingleResult();

        assertEquals(38, quantidade.intValue());

        // 005 = pessoas/vendas, 006 = contas, 007 = refresh token, 008 = auditoria
        for (String prefixo : new String[] {"005-01", "006-01", "007-01", "008-01"}) {
            Number aplicados = (Number) entityManager.createNativeQuery(
                    "SELECT COUNT(*) FROM databasechangelog WHERE id LIKE ?1")
                    .setParameter(1, prefixo + "%")
                    .getSingleResult();
            assertEquals(1, aplicados.intValue(), "Changeset ausente: " + prefixo);
        }
    }

    @Test
    @Transactional
    void bancoDeveImpedirNomeDeCategoriaDuplicadoIgnorandoMaiusculas() {
        jdbcTemplate.update(
                "INSERT INTO categoria_material (nome, status) VALUES (?, 'ATIVO')",
                "Papelaria"
        );

        assertThrows(DataIntegrityViolationException.class, () ->
                jdbcTemplate.update(
                        "INSERT INTO categoria_material (nome, status) VALUES (?, 'ATIVO')",
                        "PAPELARIA"
                )
        );
    }
    @Test
    @Transactional
    void naoDevePermitirCodigoDuplicadoNoBanco() {

        CategoriaMaterial categoria =
                new CategoriaMaterial("Cadernos");

        entityManager.persist(categoria);
        entityManager.flush();

        Long categoriaId = categoria.getId();

        entityManager.createNativeQuery("""
            INSERT INTO material
            (codigo, descricao, quantidade_estoque, preco_unitario,
             data_cadastro, status, categoria_material_id)
            VALUES
            ('DUP001', 'Caderno 1', 10.000, 20.00,
             '2026-09-03', 'ATIVO', :categoriaId)
            """)
                .setParameter("categoriaId", categoriaId)
                .executeUpdate();

        assertThrows(
                PersistenceException.class,
                () -> entityManager.createNativeQuery("""
                    INSERT INTO material
                    (codigo, descricao, quantidade_estoque, preco_unitario,
                     data_cadastro, status, categoria_material_id)
                    VALUES
                    ('DUP001', 'Caderno 2', 5.000, 25.00,
                     '2026-09-03', 'ATIVO', :categoriaId)
                    """)
                        .setParameter("categoriaId", categoriaId)
                        .executeUpdate()
        );
    }
    @Test
    @Transactional
    void naoDevePermitirQuantidadeNegativaNoBanco() {

        CategoriaMaterial categoria =
                new CategoriaMaterial("Papéis");

        entityManager.persist(categoria);
        entityManager.flush();

        Long categoriaId = categoria.getId();

        assertThrows(
                PersistenceException.class,
                () -> entityManager.createNativeQuery("""
                    INSERT INTO material
                    (codigo, descricao, quantidade_estoque, preco_unitario,
                     data_cadastro, status, categoria_material_id)
                    VALUES
                    ('NEG001', 'Papel A4', -1.000, 30.00,
                     '2026-09-03', 'ATIVO', :categoriaId)
                    """)
                        .setParameter("categoriaId", categoriaId)
                        .executeUpdate()
        );
    }
}