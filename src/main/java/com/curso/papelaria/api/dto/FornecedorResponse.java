package com.curso.papelaria.api.dto;

import com.curso.papelaria.domain.Status;

public record FornecedorResponse(
        Long id,
        String razaoSocial,
        String cnpj,
        Status status
) {
}