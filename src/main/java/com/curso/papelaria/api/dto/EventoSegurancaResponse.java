package com.curso.papelaria.api.dto;

import com.curso.papelaria.domain.TipoEventoSeguranca;

import java.time.Instant;

public record EventoSegurancaResponse(
        Long id,
        TipoEventoSeguranca tipo,
        Instant ocorridoEm,
        Long atorContaId,
        Long alvoContaId,
        String enderecoOrigem) {
}
