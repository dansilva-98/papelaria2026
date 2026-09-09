package com.curso.papelaria.api.mapper;

import com.curso.papelaria.api.dto.FornecedorResponse;
import com.curso.papelaria.domain.Fornecedor;

public class FornecedorMapper {

    private FornecedorMapper() {
    }

    public static FornecedorResponse toResponse(
            Fornecedor fornecedor) {

        return new FornecedorResponse(
                fornecedor.getId(),
                fornecedor.getRazaoSocial(),
                fornecedor.getCnpj(),
                fornecedor.getStatus()
        );
    }
}