package com.curso.papelaria.api.mapper;

import com.curso.papelaria.api.dto.MaterialResponse;
import com.curso.papelaria.domain.Fornecedor;
import com.curso.papelaria.domain.Material;

public class MaterialMapper {

    private MaterialMapper() {
    }

    public static MaterialResponse toResponse(
            Material material) {

        Fornecedor fornecedor =
                material.getFornecedor();

        return new MaterialResponse(
                material.getId(),
                material.getCodigo(),
                material.getDescricao(),
                material.getQuantidadeEstoque(),
                material.getPrecoUnitario(),
                material.getEstoqueMinimo(),
                material.getDataCadastro(),
                material.getStatus(),
                material.getCategoria().getId(),
                material.getCategoria().getNome(),
                fornecedor != null
                        ? fornecedor.getId()
                        : null,
                fornecedor != null
                        ? fornecedor.getRazaoSocial()
                        : null
        );
    }
}