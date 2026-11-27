package com.curso.papelaria.api;

import com.curso.papelaria.domain.ContaAcesso;
import com.curso.papelaria.domain.Pessoa;
import com.curso.papelaria.repository.ContaAcessoRepository;
import com.curso.papelaria.repository.PessoaRepository;
import com.curso.papelaria.support.DadosDeTeste;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Aula 12 — evidência executável do marco transitório HTTP Basic.
 *
 * <p>No estado final da aplicação (Aula 13 em diante) o HTTP Basic <b>não</b> autentica as rotas
 * da API: elas aceitam apenas Bearer JWT. Este teste recria o marco da Aula 12 em uma cadeia de
 * segurança isolada, restrita a {@code /marco-aula-12/**} e existente somente no teste, usando
 * as mesmas peças da aula: {@code ContaAcessoUserDetailsService}, hash BCrypt e stateless.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Import(HttpBasicMarcoTransitorioTest.MarcoAula12.class)
class HttpBasicMarcoTransitorioTest {

    private static final String SENHA = "senha-do-marco-aula-12";

    @TestConfiguration
    static class MarcoAula12 {

        @Bean
        @Order(0)
        SecurityFilterChain cadeiaHttpBasicDaAula12(HttpSecurity http) throws Exception {
            return http
                    .securityMatcher("/marco-aula-12/**")
                    .csrf(AbstractHttpConfigurer::disable)
                    .sessionManagement(sessao -> sessao
                            .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .authorizeHttpRequests(regras -> regras.anyRequest().authenticated())
                    .httpBasic(Customizer.withDefaults())
                    .build();
        }

        @Bean
        MarcoController marcoController() {
            return new MarcoController();
        }
    }

    @RestController
    static class MarcoController {
        @GetMapping("/marco-aula-12/ping")
        String ping() {
            return "autenticado-com-http-basic";
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PessoaRepository pessoaRepository;

    @Autowired
    private ContaAcessoRepository contaRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void httpBasicDeveAutenticarContaComSenhaBcryptNoMarcoTransitorio() throws Exception {
        long semente = System.nanoTime();
        Pessoa pessoa = pessoaRepository.saveAndFlush(new Pessoa(
                "Pessoa Marco 12", "marco12." + semente + "@example.com",
                DadosDeTeste.gerarCpf(semente), LocalDate.of(2026, 10, 1)));
        ContaAcesso conta = contaRepository.saveAndFlush(new ContaAcesso(
                pessoa, "marco.aula12", passwordEncoder.encode(SENHA)));

        mockMvc.perform(get("/marco-aula-12/ping"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE,
                        org.hamcrest.Matchers.startsWith("Basic")));

        mockMvc.perform(get("/marco-aula-12/ping").with(httpBasic("marco.aula12", "senha-errada")))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/marco-aula-12/ping").with(httpBasic("MARCO.AULA12", SENHA)))
                .andExpect(status().isOk())
                .andExpect(content().string("autenticado-com-http-basic"));

        // Conta bloqueada não autentica nem com a senha correta.
        conta.bloquear();
        contaRepository.saveAndFlush(conta);
        mockMvc.perform(get("/marco-aula-12/ping").with(httpBasic("marco.aula12", SENHA)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void naCadeiaFinalDaApiOHttpBasicNaoAutenticaMais() throws Exception {
        long semente = System.nanoTime();
        Pessoa pessoa = pessoaRepository.saveAndFlush(new Pessoa(
                "Pessoa Final", "final." + semente + "@example.com",
                DadosDeTeste.gerarCpf(semente), LocalDate.of(2026, 10, 1)));
        contaRepository.saveAndFlush(new ContaAcesso(
                pessoa, "conta.final12", passwordEncoder.encode(SENHA)));

        mockMvc.perform(get("/api/materiais").with(httpBasic("conta.final12", SENHA)))
                .andExpect(status().isUnauthorized());
    }
}