package com.curso.papelaria;

import com.curso.papelaria.application.MaterialService;
import com.curso.papelaria.domain.CategoriaMaterial;
import com.curso.papelaria.domain.Material;
import com.curso.papelaria.repository.CategoriaMaterialRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import com.curso.papelaria.application.RecursoNaoEncontradoException;
import com.curso.papelaria.repository.MaterialRepository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MaterialServiceTest {

    @Autowired
    private MaterialService materialService;

    @Autowired
    private MaterialRepository materialRepository;

    @Autowired
    private CategoriaMaterialRepository categoriaRepository;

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
                        LocalDate.of(2026, 9, 3),
                        categoria.getId()
                );

        assertNotNull(cadastrado.getId());

        assertEquals(
                categoria.getId(),
                cadastrado.getCategoria().getId()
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
                        LocalDate.of(2026, 9, 3),
                        999999L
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
                LocalDate.of(2026, 9, 3),
                categoria.getId()
        );

        materialService.cadastrar(
                "CAN-102",
                "Caneta preta",
                new BigDecimal("8.000"),
                new BigDecimal("3.80"),
                LocalDate.of(2026, 9, 3),
                categoria.getId()
        );

        var materiais =
                materialRepository.findByCategoriaId(
                        categoria.getId()
                );

        assertEquals(2, materiais.size());
    }
}