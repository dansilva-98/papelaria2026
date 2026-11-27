package com.curso.papelaria.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Infraestrutura", description = "Verificações técnicas da aplicação")
@RestController
public class HealthController {

    @Operation(summary = "Health check", description = "Indica se a aplicação está respondendo.")
    @ApiResponse(responseCode = "200", description = "Aplicação disponível")
    @GetMapping("/api/health")
    public String health() {
        return "OK";
    }
}
