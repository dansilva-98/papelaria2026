package com.curso.papelaria.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CategoriaMaterialTest {

    @Test
    void deveAdicionarMaterialEManterOsDoisLadosDaAssociacao() {
        CategoriaMaterial categoria = new CategoriaMaterial("Canetas");
        Material material = novoMaterial("CAN001");

        categoria.adicionarMaterial(material);

        assertEquals(1, categoria.getMateriais().size());
        assertSame(material, categoria.getMateriais().getFirst());
        assertSame(categoria, material.getCategoria());
    }

    @Test
    void naoDeveAdicionarMaterialNulo() {
        CategoriaMaterial categoria = new CategoriaMaterial("Canetas");

        assertThrows(
                NullPointerException.class,
                () -> categoria.adicionarMaterial(null)
        );
    }

    @Test
    void naoDeveAdicionarDoisMateriaisComOMesmoCodigo() {
        CategoriaMaterial categoria = new CategoriaMaterial("Canetas");

        categoria.adicionarMaterial(novoMaterial("CAN001"));

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> categoria.adicionarMaterial(novoMaterial("CAN001"))
        );

        assertEquals(
                "Código já utilizado na categoria",
                excecao.getMessage()
        );
    }

    @Test
    void naoDevePermitirQueMaterialPertencaADuasCategorias() {
        CategoriaMaterial canetas = new CategoriaMaterial("Canetas");
        CategoriaMaterial escritorio = new CategoriaMaterial("Escritório");

        Material material = novoMaterial("CAN001");

        canetas.adicionarMaterial(material);

        IllegalStateException excecao = assertThrows(
                IllegalStateException.class,
                () -> escritorio.adicionarMaterial(material)
        );

        assertEquals(
                "Material já pertence a outra categoria",
                excecao.getMessage()
        );
    }

    @Test
    void naoDeveExporUmaListaInternaModificavel() {
        CategoriaMaterial categoria = new CategoriaMaterial("Canetas");
        Material material = novoMaterial("CAN001");

        categoria.adicionarMaterial(material);

        assertThrows(
                UnsupportedOperationException.class,
                () -> categoria.getMateriais().add(
                        novoMaterial("CAN002")
                )
        );
    }

    @Test
    void deveAlterarNomeDaCategoria() {
        CategoriaMaterial categoria = new CategoriaMaterial("Canetas");

        categoria.alterarNome("Canetas e marcadores");

        assertEquals("Canetas e marcadores", categoria.getNome());
    }

    @Test
    void naoDeveAlterarNomeEmBranco() {
        CategoriaMaterial categoria = new CategoriaMaterial("Canetas");

        assertThrows(
                IllegalArgumentException.class,
                () -> categoria.alterarNome(" ")
        );
    }

    private Material novoMaterial(String codigo) {
        return new Material(
                codigo,
                "Caneta azul",
                new BigDecimal("10.000"),
                new BigDecimal("3.50"),
                LocalDate.of(2026, 8, 20)
        );
    }
}