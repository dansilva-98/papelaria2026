package com.curso.papelaria.api.dto;

import com.curso.papelaria.domain.Status;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MaterialResponse(
        Long id,
        String codigo,
        String descricao,
        BigDecimal quantidadeEstoque,
        BigDecimal precoUnitario,
        BigDecimal estoqueMinimo,
        LocalDate dataCadastro,
        Status status,
        Long categoriaId,
        String categoriaNome,
        Long fornecedorId,
        String fornecedorRazaoSocial
) {
}