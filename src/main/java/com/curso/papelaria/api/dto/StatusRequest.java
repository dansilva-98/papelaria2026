package com.curso.papelaria.api.dto;

import com.curso.papelaria.domain.Status;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(

        @NotNull(message = "Status é obrigatório")
        Status status

) {
}
