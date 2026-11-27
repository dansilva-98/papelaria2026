package com.curso.papelaria;

import com.curso.papelaria.application.MaterialService;
import com.curso.papelaria.application.RecursoNaoEncontradoException;
import com.curso.papelaria.domain.CategoriaMaterial;
import com.curso.papelaria.domain.Material;
import com.curso.papelaria.repository.CategoriaMaterialRepository;
import com.curso.papelaria.repository.MaterialRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import com.curso.papelaria.application.FornecedorService;
import com.curso.papelaria.domain.Fornecedor;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MaterialServiceTest {

    @Autowired
    private MaterialService materialService;

    @Autowired
    private FornecedorService fornecedorService;

    @Autowired
    private CategoriaMaterialRepository categoriaRepository;

    @Autowired
    private MaterialRepository materialRepository;

    @Test
    void deveCadastrarMaterialComCategoria() {

        CategoriaMaterial categoria =
                categoriaRepository.save(
                        new CategoriaMaterial("Cadernos")
                );

        Material cadastrado =
                materialService.cadastrar(
                        "TESTE-001",
                        "Caderno universitário",
                        new BigDecimal("10.000"),
                        new BigDecimal("25.00"),
                        new BigDecimal("5.000"),
                        LocalDate.of(2026, 9, 3),
                        categoria.getId(),
                        null
                );

        assertNotNull(cadastrado.getId());

        assertEquals(
                categoria.getId(),
                cadastrado.getCategoria().getId()
        );

        assertEquals(
                0,
                new BigDecimal("5.000")
                        .compareTo(cadastrado.getEstoqueMinimo())
        );
    }

    @Test
    void naoDeveCadastrarMaterialQuandoCategoriaNaoExiste() {

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> materialService.cadastrar(
                        "TESTE-002",
                        "Caneta azul",
                        new BigDecimal("10.000"),
                        new BigDecimal("3.50"),
                        new BigDecimal("2.000"),
                        LocalDate.of(2026, 9, 3),
                        999999L,
                        null
                )
        );

        assertFalse(
                materialRepository.existsByCodigo("TESTE-002")
        );
    }

    @Test
    void deveListarMateriaisDaCategoria() {

        CategoriaMaterial categoria =
                categoriaRepository.save(
                        new CategoriaMaterial("Canetas")
                );

        materialService.cadastrar(
                "CAN-101",
                "Caneta azul",
                new BigDecimal("10.000"),
                new BigDecimal("3.50"),
                new BigDecimal("3.000"),
                LocalDate.of(2026, 9, 3),
                categoria.getId(),
                null
        );

        materialService.cadastrar(
                "CAN-102",
                "Caneta preta",
                new BigDecimal("8.000"),
                new BigDecimal("3.80"),
                new BigDecimal("2.000"),
                LocalDate.of(2026, 9, 3),
                categoria.getId(),
                null
        );

        var materiais =
                materialRepository.findByCategoriaId(
                        categoria.getId()
                );

        assertEquals(2, materiais.size());
    }
    @Test
    void deveCadastrarMaterialComFornecedor() {

        CategoriaMaterial categoria =
                categoriaRepository.save(
                        new CategoriaMaterial("Papéis")
                );

        Fornecedor fornecedor =
                fornecedorService.cadastrar(
                        "Distribuidora de Papéis Ltda",
                        "33333333000191"
                );

        Material cadastrado =
                materialService.cadastrar(
                        "PAP-001",
                        "Papel sulfite A4",
                        new BigDecimal("20.000"),
                        new BigDecimal("32.00"),
                        new BigDecimal("5.000"),
                        LocalDate.of(2026, 9, 8),
                        categoria.getId(),
                        fornecedor.getId()
                );

        assertNotNull(cadastrado.getFornecedor());

        assertEquals(
                fornecedor.getId(),
                cadastrado.getFornecedor().getId()
        );

        assertEquals(
                "Distribuidora de Papéis Ltda",
                cadastrado.getFornecedor().getRazaoSocial()
        );
    }
}