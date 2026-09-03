package com.curso.papelaria.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

public class Material {

    private final String codigo;
    private String descricao;
    private BigDecimal quantidadeEstoque;
    private BigDecimal precoUnitario;
    private final LocalDate dataCadastro;
    private Status status;
    private CategoriaMaterial categoria;

    public Material(
            String codigo,
            String descricao,
            BigDecimal quantidadeEstoque,
            BigDecimal precoUnitario,
            LocalDate dataCadastro) {

        this.codigo = validarTextoObrigatorio(
                codigo,
                "Código é obrigatório"
        );

        this.descricao = validarTextoObrigatorio(
                descricao,
                "Descrição é obrigatória"
        );

        this.quantidadeEstoque = validarNaoNegativo(
                quantidadeEstoque,
                "Quantidade em estoque não pode ser negativa"
        );

        this.precoUnitario = validarNaoNegativo(
                precoUnitario,
                "Preço unitário não pode ser negativo"
        );

        this.dataCadastro = Objects.requireNonNull(
                dataCadastro,
                "Data de cadastro é obrigatória"
        );

        this.status = Status.ATIVO;
    }

    public BigDecimal calcularValorEstoque() {
        return quantidadeEstoque
                .multiply(precoUnitario)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public void adicionarEstoque(BigDecimal quantidade) {
        validarPositivo(
                quantidade,
                "Quantidade adicionada deve ser maior que zero"
        );

        this.quantidadeEstoque =
                quantidadeEstoque.add(quantidade);
    }

    public void retirarEstoque(BigDecimal quantidade) {
        validarPositivo(
                quantidade,
                "Quantidade retirada deve ser maior que zero"
        );

        if (quantidadeEstoque.compareTo(quantidade) < 0) {
            throw new IllegalArgumentException(
                    "Quantidade em estoque insuficiente"
            );
        }

        this.quantidadeEstoque =
                quantidadeEstoque.subtract(quantidade);
    }

    public void alterarDescricao(String novaDescricao) {
        this.descricao = validarTextoObrigatorio(
                novaDescricao,
                "Descrição é obrigatória"
        );
    }

    public void alterarPrecoUnitario(BigDecimal novoPreco) {
        this.precoUnitario = validarNaoNegativo(
                novoPreco,
                "Preço unitário não pode ser negativo"
        );
    }

    public void ativar() {
        this.status = Status.ATIVO;
    }

    public void inativar() {
        this.status = Status.INATIVO;
    }

    void associarA(CategoriaMaterial categoria) {
        Objects.requireNonNull(
                categoria,
                "Categoria é obrigatória"
        );

        if (this.categoria != null && this.categoria != categoria) {
            throw new IllegalStateException(
                    "Material já pertence a outra categoria"
            );
        }

        this.categoria = categoria;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public Status getStatus() {
        return status;
    }

    public CategoriaMaterial getCategoria() {
        return categoria;
    }

    private static String validarTextoObrigatorio(
            String texto,
            String mensagem) {

        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }

        return texto.trim();
    }

    private static BigDecimal validarNaoNegativo(
            BigDecimal valor,
            String mensagem) {

        Objects.requireNonNull(valor, mensagem);

        if (valor.signum() < 0) {
            throw new IllegalArgumentException(mensagem);
        }

        return valor;
    }

    private static void validarPositivo(
            BigDecimal valor,
            String mensagem) {

        Objects.requireNonNull(valor, mensagem);

        if (valor.signum() <= 0) {
            throw new IllegalArgumentException(mensagem);
        }
    }
}