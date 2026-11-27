package com.curso.papelaria;

import com.curso.papelaria.application.CategoriaMaterialService;
import com.curso.papelaria.application.MaterialService;
import com.curso.papelaria.domain.CategoriaMaterial;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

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
class CategoriaMaterialControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoriaMaterialService categoriaService;

    @Autowired
    private MaterialService materialService;

    @Test
    void deveCadastrarCategoria() throws Exception {

        String json = """
                {
                    "nome": "Mochilas"
                }
                """;

        mockMvc.perform(
                        post("/api/categorias")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("Mochilas"))
                .andExpect(jsonPath("$.status").value("ATIVO"));
    }

    @Test
    void naoDeveCadastrarCategoriaSemNome() throws Exception {

        String json = """
                {
                    "nome": ""
                }
                """;

        mockMvc.perform(
                        post("/api/categorias")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.nome")
                                .value("Nome da categoria é obrigatório")
                );
    }

    @Test
    void deveRetornar404QuandoCategoriaNaoExiste()
            throws Exception {

        mockMvc.perform(
                        get("/api/categorias/999999")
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
    void deveRetornar409QuandoNomeForDuplicado()
            throws Exception {

        String json = """
                {
                    "nome": "Estojos"
                }
                """;

        mockMvc.perform(
                        post("/api/categorias")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isCreated());

        mockMvc.perform(
                        post("/api/categorias")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isConflict())
                .andExpect(
                        jsonPath("$.erro")
                                .value(
                                        "Nome da categoria já cadastrado"
                                )
                );
    }

    @Test
    void deveAlterarEInativarCategoriaComPaginacao() throws Exception {
        CategoriaMaterial categoria =
                categoriaService.cadastrar("Periféricos");

        mockMvc.perform(put("/api/categorias/{id}", categoria.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Periféricos e acessórios\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome")
                        .value("Periféricos e acessórios"));

        mockMvc.perform(put("/api/categorias/{id}/status", categoria.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"INATIVO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INATIVO"));

        mockMvc.perform(get("/api/categorias")
                        .param("nome", "perif")
                        .param("status", "INATIVO")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "nome,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo.length()").value(1))
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(10));
    }

    @Test
    void naoDeveExcluirCategoriaComMateriais() throws Exception {
        CategoriaMaterial categoria =
                categoriaService.cadastrar("Categoria em uso");

        materialService.cadastrar(
                "USO-001",
                "Material vinculado",
                new BigDecimal("1.000"),
                new BigDecimal("1.00"),
                new BigDecimal("0.000"),
                LocalDate.of(2026, 9, 29),
                categoria.getId(),
                null
        );

        mockMvc.perform(delete("/api/categorias/{id}", categoria.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value(
                        "Categoria de material não pode ser excluída porque possui materiais"
                ));
    }

    @Test
    void deveExcluirCategoriaSemMateriais() throws Exception {
        CategoriaMaterial categoria =
                categoriaService.cadastrar("Categoria livre");

        mockMvc.perform(delete("/api/categorias/{id}", categoria.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/categorias/{id}", categoria.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRetornar409QuandoRenomearParaNomeDuplicado() throws Exception {
        CategoriaMaterial existente =
                categoriaService.cadastrar("Nome Original");
        CategoriaMaterial outra =
                categoriaService.cadastrar("Outra Categoria");

        mockMvc.perform(put("/api/categorias/{id}", outra.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"nome original\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro")
                        .value("Nome da categoria já cadastrado"));

        mockMvc.perform(get("/api/categorias/{id}", existente.getId()))
                .andExpect(status().isOk());
    }
}