package com.curso.papelaria.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

@Schema(description = "Resposta de erro padronizada da API")
public record ApiError(

        @Schema(description = "Mensagem principal do erro", example = "Material não encontrado")
        String erro,

        @Schema(description = "Detalhes por campo, quando a falha é de validação")
        Map<String, String> campos
) {
}
