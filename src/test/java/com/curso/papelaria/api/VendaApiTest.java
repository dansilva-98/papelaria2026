package com.curso.papelaria.api;

import com.curso.papelaria.support.DadosDeTeste;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Aula 10: fluxo HTTP completo de venda com preço histórico e baixa de estoque. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class VendaApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    private String bearer;
    private long clienteId;
    private long vendedorId;
    private long materialId;

    @BeforeEach
    void prepararCenario() throws Exception {
        bearer = "Bearer " + DadosDeTeste.emitirToken(jwtEncoder, "operador.venda", "OPERADOR");
        long semente = System.nanoTime();

        long pessoaCliente = criar("/api/pessoas", """
                {"nome":"Cliente Venda","email":"cliente%d@venda-api.example.com","cpf":"%s"}
                """.formatted(semente, DadosDeTeste.gerarCpf(semente)));
        long pessoaVendedor = criar("/api/pessoas", """
                {"nome":"Vendedor Venda","email":"vendedor%d@venda-api.example.com","cpf":"%s"}
                """.formatted(semente, DadosDeTeste.gerarCpf(semente + 7919)));
        clienteId = criar("/api/clientes", """
                {"pessoaId":%d,"telefone":"11999990000"}
                """.formatted(pessoaCliente));
        vendedorId = criar("/api/colaboradores", """
                {"pessoaId":%d,"matricula":"VEN-%d","funcao":"VENDEDOR","dataAdmissao":"2026-01-10"}
                """.formatted(pessoaVendedor, semente));
        long categoriaId = criar("/api/categorias", """
                {"nome":"Categoria venda %d"}
                """.formatted(semente));
        materialId = criar("/api/materiais", """
                {"codigo":"VND-%d","descricao":"Caderno venda","quantidadeEstoque":10.000,
                 "precoUnitario":20.00,"estoqueMinimo":1.000,"dataCadastro":"2026-01-10",
                 "categoriaId":%d}
                """.formatted(semente, categoriaId));
    }

    @Test
    void deveFinalizarVendaMantendoPrecoHistoricoEBaixandoEstoque() throws Exception {
        long vendaId = criar("/api/vendas", """
                {"clienteId":%d,"vendedorId":%d}
                """.formatted(clienteId, vendedorId));

        mockMvc.perform(autenticado(post("/api/vendas/{id}/itens", vendaId))
                        .content("""
                                {"materialId":%d,"quantidade":3.000}
                                """.formatted(materialId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].precoUnitario").value(20.0))
                .andExpect(jsonPath("$.total").value(60.0));

        // O preço do cadastro muda depois da inclusão do item: a venda preserva o preço praticado.
        mockMvc.perform(autenticado(put("/api/materiais/{id}", materialId))
                        .content("""
                                {"descricao":"Caderno venda","precoUnitario":99.00,
                                 "estoqueMinimo":1.000,"categoriaId":%d}
                                """.formatted(categoriaDoMaterial())))
                .andExpect(status().isOk());

        mockMvc.perform(autenticado(post("/api/vendas/{id}/finalizacao", vendaId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FINALIZADA"))
                .andExpect(jsonPath("$.itens[0].precoUnitario").value(20.0))
                .andExpect(jsonPath("$.total").value(60.0));

        mockMvc.perform(autenticado(get("/api/materiais/{id}", materialId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeEstoque").value(7.0));

        // A exclusão de material é restrita ao ADMINISTRADOR (o operador recebe 403).
        mockMvc.perform(delete("/api/materiais/{id}", materialId)
                        .header(HttpHeaders.AUTHORIZATION, bearer))
                .andExpect(status().isForbidden());
    }

    @Test
    void naoDeveFinalizarVendaAcimaDoEstoqueENemAlterarSaldo() throws Exception {
        long vendaId = criar("/api/vendas", """
                {"clienteId":%d,"vendedorId":%d}
                """.formatted(clienteId, vendedorId));
        mockMvc.perform(autenticado(post("/api/vendas/{id}/itens", vendaId))
                        .content("""
                                {"materialId":%d,"quantidade":10.001}
                                """.formatted(materialId)))
                .andExpect(status().isOk());

        mockMvc.perform(autenticado(post("/api/vendas/{id}/finalizacao", vendaId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Quantidade em estoque insuficiente"));

        mockMvc.perform(autenticado(get("/api/vendas/{id}", vendaId)))
                .andExpect(jsonPath("$.status").value("ABERTA"));
    }

    @Test
    void naoDeveFinalizarVendaSemItensNemAlterarVendaFinalizada() throws Exception {
        long vendaId = criar("/api/vendas", """
                {"clienteId":%d,"vendedorId":%d}
                """.formatted(clienteId, vendedorId));

        mockMvc.perform(autenticado(post("/api/vendas/{id}/finalizacao", vendaId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Venda deve possuir ao menos um item"));

        mockMvc.perform(autenticado(post("/api/vendas/{id}/cancelamento", vendaId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADA"));

        mockMvc.perform(autenticado(post("/api/vendas/{id}/itens", vendaId))
                        .content("""
                                {"materialId":%d,"quantidade":1.000}
                                """.formatted(materialId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Somente vendas abertas podem ser alteradas"));
    }

    @Test
    void naoDeveIncluirMesmoMaterialDuasVezesNemMaterialInativo() throws Exception {
        long vendaId = criar("/api/vendas", """
                {"clienteId":%d,"vendedorId":%d}
                """.formatted(clienteId, vendedorId));
        String item = """
                {"materialId":%d,"quantidade":1.000}
                """.formatted(materialId);
        mockMvc.perform(autenticado(post("/api/vendas/{id}/itens", vendaId)).content(item))
                .andExpect(status().isOk());
        mockMvc.perform(autenticado(post("/api/vendas/{id}/itens", vendaId)).content(item))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Material já incluído na venda"));

        mockMvc.perform(autenticado(put("/api/materiais/{id}/status", materialId))
                        .content("{\"status\":\"INATIVO\"}"))
                .andExpect(status().isOk());
        long outraVenda = criar("/api/vendas", """
                {"clienteId":%d,"vendedorId":%d}
                """.formatted(clienteId, vendedorId));
        mockMvc.perform(autenticado(post("/api/vendas/{id}/itens", outraVenda)).content(item))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Material deve estar ativo"));
    }

    @Test
    void deveRetornar404ParaVendaInexistente() throws Exception {
        mockMvc.perform(autenticado(get("/api/vendas/{id}", Long.MAX_VALUE)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Venda não encontrada"));
    }

    private long categoriaDoMaterial() throws Exception {
        String corpo = mockMvc.perform(autenticado(get("/api/materiais/{id}", materialId)))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(corpo, "$.categoriaId")).longValue();
    }

    private long criar(String url, String json) throws Exception {
        String corpo = mockMvc.perform(autenticado(post(url)).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(corpo, "$.id")).longValue();
    }

    private MockHttpServletRequestBuilder autenticado(MockHttpServletRequestBuilder builder) {
        return builder
                .header(HttpHeaders.AUTHORIZATION, bearer)
                .contentType(MediaType.APPLICATION_JSON);
    }
}