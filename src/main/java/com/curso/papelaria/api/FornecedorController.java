package com.curso.papelaria.api;

import com.curso.papelaria.api.dto.ApiError;
import com.curso.papelaria.api.dto.FornecedorRequest;
import com.curso.papelaria.api.dto.FornecedorResponse;
import com.curso.papelaria.api.mapper.FornecedorMapper;
import com.curso.papelaria.application.FornecedorService;
import com.curso.papelaria.domain.Fornecedor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Fornecedores", description = "Cadastro e consulta de fornecedores")
@RestController
@RequestMapping("/api/fornecedores")
public class FornecedorController {

    private final FornecedorService service;

    public FornecedorController(
            FornecedorService service) {
        this.service = service;
    }

    @Operation(summary = "Cadastrar fornecedor")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Fornecedor cadastrado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "CNPJ já cadastrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping
    public ResponseEntity<FornecedorResponse> cadastrar(
            @Valid @RequestBody FornecedorRequest request) {

        Fornecedor fornecedor =
                service.cadastrar(
                        request.razaoSocial(),
                        request.cnpj()
                );

        FornecedorResponse response =
                FornecedorMapper.toResponse(fornecedor);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @Operation(summary = "Consultar fornecedor por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Fornecedor encontrado"),
            @ApiResponse(responseCode = "404", description = "Fornecedor não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<FornecedorResponse> buscarPorId(
            @Parameter(description = "Identificador do fornecedor", example = "1")
            @PathVariable Long id) {

        Fornecedor fornecedor =
                service.buscarPorId(id);

        return ResponseEntity.ok(
                FornecedorMapper.toResponse(fornecedor)
        );
    }

    @Operation(summary = "Listar fornecedores")
    @ApiResponse(responseCode = "200", description = "Listagem concluída")
    @GetMapping
    public ResponseEntity<List<FornecedorResponse>> listar() {

        List<FornecedorResponse> response =
                service.listar()
                        .stream()
                        .map(FornecedorMapper::toResponse)
                        .toList();

        return ResponseEntity.ok(response);
    }
}
