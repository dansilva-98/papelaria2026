package com.curso.papelaria.api;

import com.curso.papelaria.api.dto.ApiError;
import com.curso.papelaria.api.dto.CategoriaMaterialAtualizacaoRequest;
import com.curso.papelaria.api.dto.CategoriaMaterialRequest;
import com.curso.papelaria.api.dto.CategoriaMaterialResponse;
import com.curso.papelaria.api.dto.PaginaResponse;
import com.curso.papelaria.api.dto.StatusRequest;
import com.curso.papelaria.api.mapper.CategoriaMaterialMapper;
import com.curso.papelaria.application.CategoriaMaterialService;
import com.curso.papelaria.domain.CategoriaMaterial;
import com.curso.papelaria.domain.Status;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Categorias", description = "Classificação, consulta e situação dos materiais")
@RestController
@RequestMapping("/api/categorias")
public class CategoriaMaterialController {

    private final CategoriaMaterialService service;

    public CategoriaMaterialController(
            CategoriaMaterialService service) {
        this.service = service;
    }

    @Operation(summary = "Cadastrar categoria",
            description = "Cria uma categoria ativa.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Categoria cadastrada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Nome já cadastrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping
    public ResponseEntity<CategoriaMaterialResponse> cadastrar(
            @Valid @RequestBody CategoriaMaterialRequest request) {

        CategoriaMaterial categoria =
                service.cadastrar(request.nome());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(CategoriaMaterialMapper.toResponse(categoria));
    }

    @Operation(summary = "Consultar categoria por ID",
            description = "Retorna os dados usados na visualização e na tela de alteração.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoria encontrada"),
            @ApiResponse(responseCode = "404", description = "Categoria não encontrada",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaMaterialResponse> buscarPorId(
            @Parameter(description = "Identificador da categoria", example = "1")
            @PathVariable Long id) {

        CategoriaMaterial categoria = service.buscarPorId(id);

        return ResponseEntity.ok(
                CategoriaMaterialMapper.toResponse(categoria)
        );
    }

    @Operation(summary = "Pesquisar categorias",
            description = "Combina filtros opcionais e devolve uma página ordenável.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pesquisa executada"),
            @ApiResponse(responseCode = "400", description = "Paginação ou ordenação inválida",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping
    public PaginaResponse<CategoriaMaterialResponse> pesquisar(
            @Parameter(description = "Trecho do nome, sem diferenciar maiúsculas",
                    example = "canet")
            @RequestParam(required = false) String nome,
            @Parameter(description = "Status exato", example = "ATIVO")
            @RequestParam(required = false) Status status,
            @Parameter(description = "Parâmetros page, size e sort. A página começa em zero.")
            @PageableDefault(
                    size = 20,
                    sort = "id",
                    direction = Sort.Direction.ASC)
            Pageable pageable) {

        return PaginaResponse.de(
                service.pesquisar(nome, status, pageable),
                CategoriaMaterialMapper::toResponse
        );
    }

    @Operation(summary = "Alterar categoria",
            description = "Substitui o nome editável. O status possui operação própria.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoria alterada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Categoria não encontrada",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Nome já utilizado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PutMapping("/{id}")
    public CategoriaMaterialResponse alterar(
            @Parameter(description = "Identificador da categoria", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody CategoriaMaterialAtualizacaoRequest request) {

        return CategoriaMaterialMapper.toResponse(
                service.alterar(id, request.nome())
        );
    }

    @Operation(summary = "Ativar ou inativar categoria",
            description = "Transição explícita de status.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status alterado"),
            @ApiResponse(responseCode = "400", description = "Status inválido",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Categoria não encontrada",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PutMapping("/{id}/status")
    public CategoriaMaterialResponse alterarStatus(
            @Parameter(description = "Identificador da categoria", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request) {

        return CategoriaMaterialMapper.toResponse(
                service.alterarStatus(id, request.status())
        );
    }

    @Operation(summary = "Excluir categoria",
            description = "Remove fisicamente a categoria se não houver materiais.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Categoria excluída"),
            @ApiResponse(responseCode = "404", description = "Categoria não encontrada",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Categoria possui materiais",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @Parameter(description = "Identificador da categoria", example = "1")
            @PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
