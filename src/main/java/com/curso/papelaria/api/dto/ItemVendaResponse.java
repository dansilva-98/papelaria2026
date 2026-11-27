package com.curso.papelaria.api.dto;

import java.math.BigDecimal;

public record ItemVendaResponse(Long id, Long materialId, String materialDescricao,
                                BigDecimal quantidade, BigDecimal precoUnitario,
                                BigDecimal subtotal) { }
