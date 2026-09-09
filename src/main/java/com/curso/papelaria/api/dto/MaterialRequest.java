package com.curso.papelaria.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MaterialRequest(

        @NotBlank(message = "Código é obrigatório")
        @Size(
                max = 50,
                message = "Código deve possuir no máximo 50 caracteres"
        )
        String codigo,

        @NotBlank(message = "Descrição é obrigatória")
        @Size(
                max = 150,
                message = "Descrição deve possuir no máximo 150 caracteres"
        )
        String descricao,

        @NotNull(message = "Quantidade em estoque é obrigatória")
        @DecimalMin(
                value = "0.0",
                inclusive = true,
                message = "Quantidade em estoque não pode ser negativa"
        )
        BigDecimal quantidadeEstoque,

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

        @NotNull(message = "Data de cadastro é obrigatória")
        LocalDate dataCadastro,

        @NotNull(message = "Categoria é obrigatória")
        Long categoriaId,

        Long fornecedorId

) {
}