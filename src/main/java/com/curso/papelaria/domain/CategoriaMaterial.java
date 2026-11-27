package com.curso.papelaria.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "categoria_material")
public class CategoriaMaterial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @OneToMany(mappedBy = "categoria", fetch = FetchType.LAZY)
    private List<Material> materiais = new ArrayList<>();

    protected CategoriaMaterial() {
    }

    public CategoriaMaterial(String nome) {
        this.nome = validarTextoObrigatorio(
                nome,
                "Nome da categoria é obrigatório"
        );
        this.status = Status.ATIVO;
    }

    public void adicionarMaterial(Material material) {
        Objects.requireNonNull(
                material,
                "Material é obrigatório"
        );

        validarInclusao(material);
        material.associarA(this);
        adicionarInternamente(material);
    }

    public void alterarNome(String novoNome) {
        this.nome = validarTextoObrigatorio(
                novoNome,
                "Nome da categoria é obrigatório"
        );
    }

    public void ativar() {
        this.status = Status.ATIVO;
    }

    public void inativar() {
        this.status = Status.INATIVO;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Status getStatus() {
        return status;
    }

    public List<Material> getMateriais() {
        return List.copyOf(materiais);
    }

    void validarInclusao(Material material) {
        boolean codigoJaUtilizado = materiais.stream()
                .anyMatch(item -> item != material
                        && item.getCodigo().equals(material.getCodigo()));

        if (codigoJaUtilizado) {
            throw new IllegalArgumentException(
                    "Código já utilizado na categoria"
            );
        }
    }

    void adicionarInternamente(Material material) {
        if (!materiais.contains(material)) {
            materiais.add(material);
        }
    }

    void removerInternamente(Material material) {
        materiais.remove(material);
    }

    private static String validarTextoObrigatorio(
            String texto,
            String mensagem) {

        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }

        return texto.trim();
    }
}
