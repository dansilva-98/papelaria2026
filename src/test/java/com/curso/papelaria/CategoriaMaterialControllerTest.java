package com.curso.papelaria;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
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
class CategoriaMaterialControllerTest {

    @Autowired
    private MockMvc mockMvc;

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
}