package com.curso.papelaria.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record MaterialAtualizacaoRequest(

        @NotBlank(message = "Descrição é obrigatória")
        @Size(
                max = 150,
                message = "Descrição deve possuir no máximo 150 caracteres"
        )
        String descricao,

        @NotNull(message = "Preço unitário é obrigatório")
        @DecimalMin(
                value = "0.0",
                inclusive = true,
                message = "Preço unitário não pode ser negativo"
        )
        BigDecimal precoUnitario,

        @NotNull(message = "Estoque mínimo é obrigatório")
        @DecimalMin(
                value = "0.0",
                inclusive = true,
                message = "Estoque mínimo não pode ser negativo"
        )
        BigDecimal estoqueMinimo,

        @NotNull(message = "Categoria é obrigatória")
        @Positive(message = "Identificador da categoria deve ser positivo")
        Long categoriaId,

        @Positive(message = "Identificador do fornecedor deve ser positivo")
        Long fornecedorId

) {
}
