package com.curso.papelaria.api.dto;

import com.curso.papelaria.api.validation.CnpjValido;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastrar um fornecedor")
public record FornecedorRequest(

        @Schema(description = "Razão social do fornecedor", example = "Distribuidora de Papéis Ltda.")
        @NotBlank(message = "Razão social é obrigatória")
        @Size(
                max = 150,
                message = "Razão social deve possuir no máximo 150 caracteres"
        )
        String razaoSocial,

        @Schema(description = "CNPJ com 14 dígitos e dígitos verificadores válidos", example = "11222333000181")
        @NotBlank(message = "CNPJ é obrigatório")
        @CnpjValido
        String cnpj

) {
}