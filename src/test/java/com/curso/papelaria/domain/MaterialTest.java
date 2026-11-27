package com.curso.papelaria.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MaterialTest {

    @Test
    void deveCriarMaterialAtivoComDadosValidos() {
        Material material = novoMaterial("10.000", "3.50");

        assertEquals("CAN001", material.getCodigo());
        assertEquals("Caneta azul", material.getDescricao());
        assertEquals(Status.ATIVO, material.getStatus());
        assertEquals(LocalDate.of(2026, 8, 20), material.getDataCadastro());
    }

    @Test
    void deveCalcularValorDoEstoque() {
        Material material = novoMaterial("10.000", "3.50");

        BigDecimal valorEstoque = material.calcularValorEstoque();

        assertEquals(
                0,
                new BigDecimal("35.00").compareTo(valorEstoque)
        );
    }

    @Test
    void deveAdicionarERetirarEstoque() {
        Material material = novoMaterial("10.000", "3.50");

        material.adicionarEstoque(new BigDecimal("5.000"));
        material.retirarEstoque(new BigDecimal("3.000"));

        assertEquals(
                0,
                new BigDecimal("12.000")
                        .compareTo(material.getQuantidadeEstoque())
        );
    }

    @Test
    void naoDeveRetirarQuantidadeMaiorQueOEstoque() {
        Material material = novoMaterial("10.000", "3.50");

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> material.retirarEstoque(new BigDecimal("11.000"))
        );

        assertEquals(
                "Quantidade em estoque insuficiente",
                excecao.getMessage()
        );
    }

    @Test
    void naoDeveCriarMaterialComCodigoEmBranco() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Material(
                        " ",
                        "Caneta azul",
                        BigDecimal.ZERO,
                        new BigDecimal("3.50"),
                        LocalDate.of(2026, 8, 20)
                )
        );
    }

    @Test
    void naoDeveCriarMaterialComEstoqueNegativo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> novoMaterial("-1.000", "3.50")
        );
    }

    @Test
    void deveAlterarOStatusPorComportamentoExplicito() {
        Material material = novoMaterial("10.000", "3.50");

        material.inativar();
        assertEquals(Status.INATIVO, material.getStatus());

        material.ativar();
        assertEquals(Status.ATIVO, material.getStatus());
    }

    @Test
    void deveAlterarDadosEditaveisETrocarCategoria() {
        CategoriaMaterial categoriaOriginal = new CategoriaMaterial("Canetas");
        CategoriaMaterial novaCategoria = new CategoriaMaterial("Escritório");
        Material material = novoMaterial("10.000", "3.50");
        categoriaOriginal.adicionarMaterial(material);

        material.alterarDescricao("Descrição alterada");
        material.alterarPrecoUnitario(new BigDecimal("25.90"));
        material.alterarEstoqueMinimo(new BigDecimal("3.000"));
        material.alterarCategoria(novaCategoria);

        assertEquals("Descrição alterada", material.getDescricao());
        assertEquals(0, new BigDecimal("25.90").compareTo(material.getPrecoUnitario()));
        assertEquals(0, new BigDecimal("3.000").compareTo(material.getEstoqueMinimo()));
        assertSame(novaCategoria, material.getCategoria());
        assertTrue(novaCategoria.getMateriais().contains(material));
        assertTrue(categoriaOriginal.getMateriais().isEmpty());
    }

    @Test
    void deveRemoverFornecedorNaAlteracao() {
        Material material = novoMaterial("10.000", "3.50");
        Fornecedor fornecedor = new Fornecedor(
                "Distribuidora Local Ltda",
                "11222333000181"
        );

        material.associarFornecedor(fornecedor);
        material.alterarFornecedor(null);

        assertNull(material.getFornecedor());
    }

    private Material novoMaterial(
            String quantidade,
            String precoUnitario) {

        return new Material(
                "CAN001",
                "Caneta azul",
                new BigDecimal(quantidade),
                new BigDecimal(precoUnitario),
                LocalDate.of(2026, 8, 20)
        );
    }
}