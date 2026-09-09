package com.curso.papelaria;

import com.curso.papelaria.domain.CategoriaMaterial;
import com.curso.papelaria.domain.Material;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.Query;
import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.persistence.PersistenceException;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("test")
class PersistenciaJpaTest {

    @Autowired
    private EntityManager entityManager;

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
    void deveTerDezesseisChangeSetsExecutados() {

        Query query = entityManager.createNativeQuery(
                "SELECT COUNT(*) FROM databasechangelog"
        );

        Number quantidade = (Number) query.getSingleResult();

        assertEquals(16, quantidade.intValue());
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