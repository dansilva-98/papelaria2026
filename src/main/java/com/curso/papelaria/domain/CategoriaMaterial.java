package com.curso.papelaria.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CategoriaMaterial {

    private final String nome;
    private Status status;
    private final List<Material> materiais = new ArrayList<>();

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

        boolean codigoJaUtilizado = materiais.stream()
                .anyMatch(item -> item != material
                        && item.getCodigo().equals(material.getCodigo()));

        if (codigoJaUtilizado) {
            throw new IllegalArgumentException(
                    "Código já utilizado na categoria"
            );
        }

        material.associarA(this);

        if (!materiais.contains(material)) {
            materiais.add(material);
        }
    }

    public void ativar() {
        this.status = Status.ATIVO;
    }

    public void inativar() {
        this.status = Status.INATIVO;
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

    private static String validarTextoObrigatorio(
            String texto,
            String mensagem) {

        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }

        return texto.trim();
    }
}
