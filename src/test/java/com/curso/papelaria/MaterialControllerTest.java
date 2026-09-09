package com.curso.papelaria;

import com.curso.papelaria.application.CategoriaMaterialService;
import com.curso.papelaria.application.FornecedorService;
import com.curso.papelaria.domain.CategoriaMaterial;
import com.curso.papelaria.domain.Fornecedor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MaterialControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoriaMaterialService categoriaService;

    @Autowired
    private FornecedorService fornecedorService;

    @Test
    void deveCadastrarMaterialComCategoriaEFornecedor()
            throws Exception {

        CategoriaMaterial categoria =
                categoriaService.cadastrar("Cadernos API");

        Fornecedor fornecedor =
                fornecedorService.cadastrar(
                        "Distribuidora API Ltda",
                        "44444444000144"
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
}