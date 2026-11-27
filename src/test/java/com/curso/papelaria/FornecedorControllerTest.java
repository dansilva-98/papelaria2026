package com.curso.papelaria;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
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
@WithMockUser(roles = "ADMINISTRADOR")
@Transactional
class FornecedorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveCadastrarFornecedor() throws Exception {

        String json = """
                {
                    "razaoSocial": "Distribuidora Escolar Ltda",
                    "cnpj": "12345678000195"
                }
                """;

        mockMvc.perform(
                        post("/api/fornecedores")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(
                        jsonPath("$.razaoSocial")
                                .value("Distribuidora Escolar Ltda")
                )
                .andExpect(
                        jsonPath("$.cnpj")
                                .value("12345678000195")
                )
                .andExpect(
                        jsonPath("$.status")
                                .value("ATIVO")
                );
    }

    @Test
    void naoDeveCadastrarFornecedorComCnpjInvalido()
            throws Exception {

        String json = """
                {
                    "razaoSocial": "Fornecedor Teste",
                    "cnpj": "123"
                }
                """;

        mockMvc.perform(
                        post("/api/fornecedores")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.cnpj")
                                .value("CNPJ inválido")
                );
    }

    @Test
    void deveRetornar404QuandoFornecedorNaoExiste()
            throws Exception {

        mockMvc.perform(
                        get("/api/fornecedores/999999")
                )
                .andExpect(status().isNotFound())
                .andExpect(
                        jsonPath("$.erro")
                                .value("Fornecedor não encontrado")
                );
    }

    @Test
    void deveRetornar409QuandoCnpjForDuplicado()
            throws Exception {

        String json = """
                {
                    "razaoSocial": "Fornecedor A",
                    "cnpj": "11111111000191"
                }
                """;

        mockMvc.perform(
                        post("/api/fornecedores")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isCreated());

        String jsonDuplicado = """
                {
                    "razaoSocial": "Fornecedor B",
                    "cnpj": "11111111000191"
                }
                """;

        mockMvc.perform(
                        post("/api/fornecedores")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonDuplicado)
                )
                .andExpect(status().isConflict())
                .andExpect(
                        jsonPath("$.erro")
                                .value("CNPJ já cadastrado")
                );
    }
}