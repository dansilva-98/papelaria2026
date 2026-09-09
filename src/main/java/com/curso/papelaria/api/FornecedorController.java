package com.curso.papelaria.api;

import com.curso.papelaria.api.dto.FornecedorRequest;
import com.curso.papelaria.api.dto.FornecedorResponse;
import com.curso.papelaria.api.mapper.FornecedorMapper;
import com.curso.papelaria.application.FornecedorService;
import com.curso.papelaria.domain.Fornecedor;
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

@RestController
@RequestMapping("/api/fornecedores")
public class FornecedorController {

    private final FornecedorService service;

    public FornecedorController(
            FornecedorService service) {
        this.service = service;
    }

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

    @GetMapping("/{id}")
    public ResponseEntity<FornecedorResponse> buscarPorId(
            @PathVariable Long id) {

        Fornecedor fornecedor =
                service.buscarPorId(id);

        return ResponseEntity.ok(
                FornecedorMapper.toResponse(fornecedor)
        );
    }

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