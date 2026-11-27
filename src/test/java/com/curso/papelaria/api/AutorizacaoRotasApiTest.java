package com.curso.papelaria.api;

import com.curso.papelaria.support.DadosDeTeste;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Aula 14/15: matriz de autorização das rotas da papelaria.
 * 401 = sem identidade válida; 403 = identidade válida sem o perfil exigido.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AutorizacaoRotasApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    @ParameterizedTest(name = "{0} {1} sem token deve retornar 401")
    @CsvSource({
            "GET,/api/materiais",
            "POST,/api/materiais",
            "GET,/api/categorias",
            "GET,/api/fornecedores",
            "GET,/api/clientes",
            "POST,/api/vendas",
            "GET,/api/contas-acesso/me",
            "GET,/api/auditoria-seguranca",
            "DELETE,/api/materiais/1",
            "POST,/api/autenticacao/logout-todos"
    })
    void deveRetornar401SemToken(String metodo, String caminho) throws Exception {
        mockMvc.perform(requisicao(metodo, caminho))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(jsonPath("$.erro").value("Autenticação necessária"));
    }

    @ParameterizedTest(name = "operador não pode {0} {1}")
    @CsvSource({
            "DELETE,/api/materiais/1",
            "DELETE,/api/categorias/1",
            "GET,/api/auditoria-seguranca",
            "POST,/api/contas-acesso",
            "PUT,/api/contas-acesso/1/perfis",
            "PUT,/api/contas-acesso/1/status"
    })
    void deveRetornar403ParaOperadorEmRotasAdministrativas(String metodo, String caminho)
            throws Exception {
        String token = DadosDeTeste.emitirToken(jwtEncoder, "operador.rotas", "OPERADOR");

        mockMvc.perform(requisicao(metodo, caminho)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erro").value("Acesso negado"));
    }

    @ParameterizedTest(name = "operador pode {0} {1}")
    @CsvSource({
            "GET,/api/materiais",
            "GET,/api/categorias",
            "GET,/api/fornecedores",
            "GET,/api/clientes",
            "GET,/api/vendas"
    })
    void devePermitirLeituraAoOperador(String metodo, String caminho) throws Exception {
        String token = DadosDeTeste.emitirToken(jwtEncoder, "operador.leitura", "OPERADOR");

        mockMvc.perform(requisicao(metodo, caminho)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void administradorDeveAcessarAuditoriaEPassarPelaAutorizacaoDeDelete() throws Exception {
        String token = DadosDeTeste.emitirToken(jwtEncoder, "admin.rotas", "ADMINISTRADOR");

        mockMvc.perform(requisicao("GET", "/api/auditoria-seguranca")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());

        // Passou pela autorização: o recurso é que não existe.
        mockMvc.perform(requisicao("DELETE", "/api/materiais/" + Long.MAX_VALUE)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Material não encontrado"));
    }

    @Test
    void deveNegarPorPadraoRotasForaDaApi() throws Exception {
        String token = DadosDeTeste.emitirToken(jwtEncoder, "admin.rotas", "ADMINISTRADOR");

        mockMvc.perform(requisicao("GET", "/rota-desconhecida"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(requisicao("GET", "/rota-desconhecida")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void devePublicarSomenteHealthEDocumentacaoSemToken() throws Exception {
        mockMvc.perform(requisicao("GET", "/api/health")).andExpect(status().isOk());
        mockMvc.perform(requisicao("GET", "/v3/api-docs")).andExpect(status().isOk());
    }

    @Test
    void deveRejeitarTokenSemPerfilConhecido() throws Exception {
        String token = DadosDeTeste.emitirToken(jwtEncoder, "sem.perfil");

        mockMvc.perform(requisicao("GET", "/api/materiais")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    private MockHttpServletRequestBuilder requisicao(String metodo, String caminho) {
        return request(HttpMethod.valueOf(metodo), caminho)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}");
    }
}