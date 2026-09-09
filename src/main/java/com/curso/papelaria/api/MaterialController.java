package com.curso.papelaria.api;

import com.curso.papelaria.api.dto.MaterialRequest;
import com.curso.papelaria.api.dto.MaterialResponse;
import com.curso.papelaria.api.mapper.MaterialMapper;
import com.curso.papelaria.application.MaterialService;
import com.curso.papelaria.domain.Material;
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
@RequestMapping("/api/materiais")
public class MaterialController {

    private final MaterialService service;

    public MaterialController(MaterialService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<MaterialResponse> cadastrar(
            @Valid @RequestBody MaterialRequest request) {

        Material material =
                service.cadastrar(
                        request.codigo(),
                        request.descricao(),
                        request.quantidadeEstoque(),
                        request.precoUnitario(),
                        request.estoqueMinimo(),
                        request.dataCadastro(),
                        request.categoriaId(),
                        request.fornecedorId()
                );

        MaterialResponse response =
                MaterialMapper.toResponse(material);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaterialResponse> buscarPorId(
            @PathVariable Long id) {

        Material material =
                service.buscarPorId(id);

        return ResponseEntity.ok(
                MaterialMapper.toResponse(material)
        );
    }

    @GetMapping
    public ResponseEntity<List<MaterialResponse>> listar() {

        List<MaterialResponse> response =
                service.listar()
                        .stream()
                        .map(MaterialMapper::toResponse)
                        .toList();

        return ResponseEntity.ok(response);
    }
}