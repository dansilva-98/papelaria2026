package com.curso.papelaria.api.mapper;

import com.curso.papelaria.api.dto.CategoriaMaterialResponse;
import com.curso.papelaria.domain.CategoriaMaterial;

public class CategoriaMaterialMapper {

    private CategoriaMaterialMapper() {
    }

    public static CategoriaMaterialResponse toResponse(
            CategoriaMaterial categoria) {

        return new CategoriaMaterialResponse(
                categoria.getId(),
                categoria.getNome(),
                categoria.getStatus()
        );
    }
}