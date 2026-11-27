package com.curso.papelaria;

import com.curso.papelaria.application.CategoriaMaterialService;
import com.curso.papelaria.application.FornecedorService;
import com.curso.papelaria.application.MaterialService;
import com.curso.papelaria.domain.CategoriaMaterial;
import com.curso.papelaria.domain.Fornecedor;
import com.curso.papelaria.domain.Material;
import com.curso.papelaria.repository.MaterialRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(roles = "ADMINISTRADOR")
@Transactional
class MaterialControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoriaMaterialService categoriaService;

    @Autowired
    private FornecedorService fornecedorService;

    @Autowired
    private MaterialService materialService;

    @Autowired
    private MaterialRepository materialRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void deveCadastrarMaterialComCategoriaEFornecedor()
            throws Exception {

        CategoriaMaterial categoria =
                categoriaService.cadastrar("Cadernos API");

        Fornecedor fornecedor =
                fornecedorService.cadastrar(
                        "Distribuidora API Ltda",
                        "44444444000191"
                );

        String json = """
                {
                    "codigo": "API-001",
                    "descricao": "Caderno universitário",
                    "quantidadeEstoque": 20.000,
                    "precoUnitario": 25.00,
                    "estoqueMinimo": 5.000,
                    "dataCadastro": "2026-09-08",
                    "categoriaId": %d,
                    "fornecedorId": %d
                }
                """.formatted(
                categoria.getId(),
                fornecedor.getId()
        );

        mockMvc.perform(
                        post("/api/materiais")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(
                        jsonPath("$.codigo")
                                .value("API-001")
                )
                .andExpect(
                        jsonPath("$.descricao")
                                .value("Caderno universitário")
                )
                .andExpect(
                        jsonPath("$.categoriaId")
                                .value(categoria.getId())
                )
                .andExpect(
                        jsonPath("$.categoriaNome")
                                .value("Cadernos API")
                )
                .andExpect(
                        jsonPath("$.fornecedorId")
                                .value(fornecedor.getId())
                )
                .andExpect(
                        jsonPath("$.fornecedorRazaoSocial")
                                .value("Distribuidora API Ltda")
                )
                .andExpect(
                        jsonPath("$.status")
                                .value("ATIVO")
                );
    }

    @Test
    void naoDeveCadastrarMaterialComQuantidadeNegativa()
            throws Exception {

        CategoriaMaterial categoria =
                categoriaService.cadastrar("Canetas API");

        String json = """
                {
                    "codigo": "API-002",
                    "descricao": "Caneta azul",
                    "quantidadeEstoque": -1.000,
                    "precoUnitario": 3.50,
                    "estoqueMinimo": 5.000,
                    "dataCadastro": "2026-09-08",
                    "categoriaId": %d,
                    "fornecedorId": null
                }
                """.formatted(categoria.getId());

        mockMvc.perform(
                        post("/api/materiais")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.quantidadeEstoque")
                                .value(
                                        "Quantidade em estoque não pode ser negativa"
                                )
                );
    }

    @Test
    void deveRetornar404QuandoMaterialNaoExiste()
            throws Exception {

        mockMvc.perform(
                        get("/api/materiais/999999")
                )
                .andExpect(status().isNotFound())
                .andExpect(
                        jsonPath("$.erro")
                                .value("Material não encontrado")
                );
    }

    @Test
    void deveRetornar404QuandoCategoriaNaoExiste()
            throws Exception {

        String json = """
                {
                    "codigo": "API-003",
                    "descricao": "Papel sulfite A4",
                    "quantidadeEstoque": 15.000,
                    "precoUnitario": 32.00,
                    "estoqueMinimo": 5.000,
                    "dataCadastro": "2026-09-08",
                    "categoriaId": 999999,
                    "fornecedorId": null
                }
                """;

        mockMvc.perform(
                        post("/api/materiais")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isNotFound())
                .andExpect(
                        jsonPath("$.erro")
                                .value(
                                        "Categoria de material não encontrada"
                                )
                );
    }

    @Test
    void deveAlterarStatusEPesquisarComPaginacao() throws Exception {
        CategoriaMaterial categoria =
                categoriaService.cadastrar("Filtro Materiais");

        Material material = materialService.cadastrar(
                "MOUSE-001",
                "Mouse ergonômico",
                new BigDecimal("10.000"),
                new BigDecimal("89.90"),
                new BigDecimal("2.000"),
                LocalDate.of(2026, 9, 29),
                categoria.getId(),
                null
        );

        materialService.cadastrar(
                "TECLADO-001",
                "Teclado mecânico",
                new BigDecimal("5.000"),
                new BigDecimal("199.90"),
                new BigDecimal("1.000"),
                LocalDate.of(2026, 9, 29),
                categoria.getId(),
                null
        );

        mockMvc.perform(get("/api/materiais")
                        .param("descricao", "mouse")
                        .param("page", "0")
                        .param("size", "5")
                        .param("sort", "descricao,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo.length()").value(1))
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(5));

        String jsonAlteracao = """
                {
                  "descricao": "Produto alterado",
                  "precoUnitario": 59.90,
                  "estoqueMinimo": 4.000,
                  "categoriaId": %d,
                  "fornecedorId": null
                }
                """.formatted(categoria.getId());

        mockMvc.perform(put("/api/materiais/{id}", material.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonAlteracao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("Produto alterado"));

        mockMvc.perform(put("/api/materiais/{id}/status", material.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"INATIVO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INATIVO"));
    }

    @Test
    void naoDeveRetirarMaisDoQueOSaldoENaoDeveAlterarEstoque()
            throws Exception {

        CategoriaMaterial categoria =
                categoriaService.cadastrar("Estoque API");

        Material material = materialService.cadastrar(
                "EST-001",
                "Material de estoque",
                new BigDecimal("10.000"),
                new BigDecimal("10.00"),
                new BigDecimal("2.000"),
                LocalDate.of(2026, 9, 29),
                categoria.getId(),
                null
        );

        mockMvc.perform(post(
                        "/api/materiais/{id}/estoque/entradas",
                        material.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\":5.000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeEstoque").value(15.000));

        // O teste compartilha uma única transação; o service relê o saldo sob lock.
        entityManager.flush();

        mockMvc.perform(post(
                        "/api/materiais/{id}/estoque/saidas",
                        material.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\":20.001}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro")
                        .value("Quantidade em estoque insuficiente"));

        Material recarregado = materialRepository.findById(material.getId())
                .orElseThrow();
        assertEquals(
                0,
                new BigDecimal("15.000")
                        .compareTo(recarregado.getQuantidadeEstoque())
        );
    }

    @Test
    void deveExcluirMaterialERetornar204() throws Exception {
        CategoriaMaterial categoria =
                categoriaService.cadastrar("Exclusão Material");

        Material material = materialService.cadastrar(
                "EXC-001",
                "Material excluível",
                new BigDecimal("1.000"),
                new BigDecimal("1.00"),
                new BigDecimal("0.000"),
                LocalDate.of(2026, 9, 29),
                categoria.getId(),
                null
        );

        mockMvc.perform(delete("/api/materiais/{id}", material.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/materiais/{id}", material.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRetornar400QuandoOrdenacaoForInvalida() throws Exception {
        mockMvc.perform(get("/api/materiais")
                        .param("sort", "fornecedor.razaoSocial,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro")
                        .value("Campo de ordenação inválido: fornecedor.razaoSocial"));
    }

    @Test
    void deveRetornar404QuandoAlterarMaterialInexistente() throws Exception {
        String json = """
                {
                  "descricao": "Inexistente",
                  "precoUnitario": 10.00,
                  "estoqueMinimo": 1.000,
                  "categoriaId": 1,
                  "fornecedorId": null
                }
                """;

        mockMvc.perform(put("/api/materiais/{id}", 999999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Material não encontrado"));
    }
}