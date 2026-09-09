package com.curso.papelaria.api;

import com.curso.papelaria.api.dto.CategoriaMaterialRequest;
import com.curso.papelaria.api.dto.CategoriaMaterialResponse;
import com.curso.papelaria.api.mapper.CategoriaMaterialMapper;
import com.curso.papelaria.application.CategoriaMaterialService;
import com.curso.papelaria.domain.CategoriaMaterial;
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
@RequestMapping("/api/categorias")
public class CategoriaMaterialController {

    private final CategoriaMaterialService service;

    public CategoriaMaterialController(
            CategoriaMaterialService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CategoriaMaterialResponse> cadastrar(
            @Valid @RequestBody CategoriaMaterialRequest request) {

        CategoriaMaterial categoria =
                service.cadastrar(request.nome());

        CategoriaMaterialResponse response =
                CategoriaMaterialMapper.toResponse(categoria);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaMaterialResponse> buscarPorId(
            @PathVariable Long id) {

        CategoriaMaterial categoria =
                service.buscarPorId(id);

        return ResponseEntity.ok(
                CategoriaMaterialMapper.toResponse(categoria)
        );
    }

    @GetMapping
    public ResponseEntity<List<CategoriaMaterialResponse>> listar() {

        List<CategoriaMaterialResponse> response =
                service.listar()
                        .stream()
                        .map(CategoriaMaterialMapper::toResponse)
                        .toList();

        return ResponseEntity.ok(response);
    }
}