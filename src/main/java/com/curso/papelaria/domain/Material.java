package com.curso.papelaria.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(
        name = "material",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_material_codigo",
                columnNames = "codigo"
        )
)
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String descricao;

    @Column(
            name = "quantidade_estoque",
            nullable = false,
            precision = 18,
            scale = 3
    )
    private BigDecimal quantidadeEstoque;

    @Column(
            name = "preco_unitario",
            nullable = false,
            precision = 18,
            scale = 2
    )
    private BigDecimal precoUnitario;

    @Column(
            name = "estoque_minimo",
            nullable = false,
            precision = 18,
            scale = 3
    )
    private BigDecimal estoqueMinimo;

    @Column(name = "data_cadastro", nullable = false)
    private LocalDate dataCadastro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "categoria_material_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_material_categoria_material"
            )
    )
    private CategoriaMaterial categoria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "fornecedor_id",
            foreignKey = @ForeignKey(
                    name = "fk_material_fornecedor"
            )
    )
    private Fornecedor fornecedor;

    protected Material() {
    }

    // Construtor antigo mantido temporariamente
    public Material(
            String codigo,
            String descricao,
            BigDecimal quantidadeEstoque,
            BigDecimal precoUnitario,
            LocalDate dataCadastro) {

        this(
                codigo,
                descricao,
                quantidadeEstoque,
                precoUnitario,
                BigDecimal.ZERO,
                dataCadastro
        );
    }

    // Novo construtor com estoque mínimo
    public Material(
            String codigo,
            String descricao,
            BigDecimal quantidadeEstoque,
            BigDecimal precoUnitario,
            BigDecimal estoqueMinimo,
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

        this.estoqueMinimo = validarNaoNegativo(
                estoqueMinimo,
                "Estoque mínimo não pode ser negativo"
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

    public void alterarEstoqueMinimo(BigDecimal novoEstoqueMinimo) {
        this.estoqueMinimo = validarNaoNegativo(
                novoEstoqueMinimo,
                "Estoque mínimo não pode ser negativo"
        );
    }

    public void alterarCategoria(CategoriaMaterial novaCategoria) {
        Objects.requireNonNull(
                novaCategoria,
                "Categoria é obrigatória"
        );

        if (this.categoria == novaCategoria) {
            return;
        }

        novaCategoria.validarInclusao(this);
        if (this.categoria != null) {
            this.categoria.removerInternamente(this);
        }
        this.categoria = novaCategoria;
        novaCategoria.adicionarInternamente(this);
    }

    public void associarFornecedor(Fornecedor fornecedor) {
        this.fornecedor = Objects.requireNonNull(
                fornecedor,
                "Fornecedor é obrigatório"
        );
    }

    public void alterarFornecedor(Fornecedor fornecedor) {
        this.fornecedor = fornecedor;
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

    public Long getId() {
        return id;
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

    public BigDecimal getEstoqueMinimo() {
        return estoqueMinimo;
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

    public Fornecedor getFornecedor() {
        return fornecedor;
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
