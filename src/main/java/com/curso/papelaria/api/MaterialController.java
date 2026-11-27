package com.curso.papelaria.api;

import com.curso.papelaria.api.dto.ApiError;
import com.curso.papelaria.api.dto.MaterialAtualizacaoRequest;
import com.curso.papelaria.api.dto.MaterialRequest;
import com.curso.papelaria.api.dto.MaterialResponse;
import com.curso.papelaria.api.dto.MovimentacaoEstoqueRequest;
import com.curso.papelaria.api.dto.PaginaResponse;
import com.curso.papelaria.api.dto.StatusRequest;
import com.curso.papelaria.api.mapper.MaterialMapper;
import com.curso.papelaria.application.MaterialService;
import com.curso.papelaria.domain.Material;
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

@Tag(name = "Materiais", description = "Cadastro, consulta e movimentação de estoque")
@RestController
@RequestMapping("/api/materiais")
public class MaterialController {

    private final MaterialService service;

    public MaterialController(MaterialService service) {
        this.service = service;
    }

    @Operation(summary = "Cadastrar material",
            description = "Cria um material ativo associado a uma categoria e, opcionalmente, a um fornecedor.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Material cadastrado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Categoria ou fornecedor não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Código já utilizado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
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

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(MaterialMapper.toResponse(material));
    }

    @Operation(summary = "Consultar material por ID",
            description = "Retorna a representação completa usada na visualização e na tela de alteração.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Material encontrado"),
            @ApiResponse(responseCode = "404", description = "Material não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<MaterialResponse> buscarPorId(
            @Parameter(description = "Identificador do material", example = "1")
            @PathVariable Long id) {

        Material material = service.buscarPorId(id);

        return ResponseEntity.ok(
                MaterialMapper.toResponse(material)
        );
    }

    @Operation(summary = "Pesquisar materiais",
            description = "Combina filtros opcionais e executa paginação e ordenação no banco.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pesquisa executada"),
            @ApiResponse(responseCode = "400", description = "Paginação ou ordenação inválida",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping
    public PaginaResponse<MaterialResponse> pesquisar(
            @Parameter(description = "Trecho da descrição", example = "caneta")
            @RequestParam(required = false) String descricao,
            @Parameter(description = "Status exato", example = "ATIVO")
            @RequestParam(required = false) Status status,
            @Parameter(description = "Identificador da categoria", example = "1")
            @RequestParam(required = false) Long categoriaId,
            @Parameter(description = "Identificador do fornecedor", example = "1")
            @RequestParam(required = false) Long fornecedorId,
            @Parameter(description = "Quando verdadeiro, retorna materiais abaixo do estoque mínimo",
                    example = "true")
            @RequestParam(required = false) Boolean abaixoEstoqueMinimo,
            @Parameter(description = "Parâmetros page, size e sort. A página começa em zero.")
            @PageableDefault(
                    size = 20,
                    sort = "id",
                    direction = Sort.Direction.ASC)
            Pageable pageable) {

        return PaginaResponse.de(
                service.pesquisar(
                        descricao,
                        status,
                        categoriaId,
                        fornecedorId,
                        abaixoEstoqueMinimo,
                        pageable
                ),
                MaterialMapper::toResponse
        );
    }

    @Operation(summary = "Alterar material",
            description = "Substitui descrição, preço, estoque mínimo, categoria e fornecedor. "
                    + "Código, quantidade e status possuem fluxos próprios.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Material alterado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Material, categoria ou fornecedor não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PutMapping("/{id}")
    public MaterialResponse alterar(
            @Parameter(description = "Identificador do material", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody MaterialAtualizacaoRequest request) {

        return MaterialMapper.toResponse(service.alterar(
                id,
                request.descricao(),
                request.precoUnitario(),
                request.estoqueMinimo(),
                request.categoriaId(),
                request.fornecedorId()
        ));
    }

    @Operation(summary = "Ativar ou inativar material",
            description = "Transição explícita de status sem alterar os demais campos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status alterado"),
            @ApiResponse(responseCode = "400", description = "Status inválido",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Material não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PutMapping("/{id}/status")
    public MaterialResponse alterarStatus(
            @Parameter(description = "Identificador do material", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request) {

        return MaterialMapper.toResponse(
                service.alterarStatus(id, request.status())
        );
    }

    @Operation(summary = "Receber estoque",
            description = "Soma uma quantidade positiva ao saldo. Repetir a chamada repete o efeito.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrada registrada"),
            @ApiResponse(responseCode = "400", description = "Quantidade inválida",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Material não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping("/{id}/estoque/entradas")
    public MaterialResponse receberEstoque(
            @Parameter(description = "Identificador do material", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody MovimentacaoEstoqueRequest request) {

        return MaterialMapper.toResponse(
                service.receberEstoque(id, request.quantidade())
        );
    }

    @Operation(summary = "Retirar estoque",
            description = "Subtrai quantidade positiva sem permitir saldo negativo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Saída registrada"),
            @ApiResponse(responseCode = "400", description = "Quantidade inválida ou saldo insuficiente",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Material não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping("/{id}/estoque/saidas")
    public MaterialResponse retirarEstoque(
            @Parameter(description = "Identificador do material", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody MovimentacaoEstoqueRequest request) {

        return MaterialMapper.toResponse(
                service.retirarEstoque(id, request.quantidade())
        );
    }

    @Operation(summary = "Excluir material",
            description = "Exclui fisicamente o material informado.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Material excluído"),
            @ApiResponse(responseCode = "404", description = "Material não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @Parameter(description = "Identificador do material", example = "1")
            @PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
