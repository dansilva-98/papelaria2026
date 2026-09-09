package com.curso.papelaria.api.dto;

import com.curso.papelaria.domain.Status;

public record CategoriaMaterialResponse(
        Long id,
        String nome,
        Status status
) {
}