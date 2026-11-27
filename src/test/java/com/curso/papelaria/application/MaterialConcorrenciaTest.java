package com.curso.papelaria.application;

import com.curso.papelaria.domain.CategoriaMaterial;
import com.curso.papelaria.domain.Cliente;
import com.curso.papelaria.domain.Colaborador;
import com.curso.papelaria.domain.FuncaoColaborador;
import com.curso.papelaria.domain.Material;
import com.curso.papelaria.domain.Pessoa;
import com.curso.papelaria.domain.StatusVenda;
import com.curso.papelaria.domain.Venda;
import com.curso.papelaria.repository.CategoriaMaterialRepository;
import com.curso.papelaria.repository.ClienteRepository;
import com.curso.papelaria.repository.ColaboradorRepository;
import com.curso.papelaria.repository.MaterialRepository;
import com.curso.papelaria.repository.PessoaRepository;
import com.curso.papelaria.support.DadosDeTeste;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Aula 11: duas ou mais transações reais competindo pelo mesmo saldo.
 * Estes testes NÃO usam @Transactional: cada chamada ao service abre e confirma a própria transação.
 */
@SpringBootTest
@ActiveProfiles("test")
class MaterialConcorrenciaTest {

    private static final String PREFIXO = "CONC-";
    private static final String EMAIL = "@concorrencia-test.example.com";

    @Autowired MaterialService materialService;
    @Autowired VendaService vendaService;
    @Autowired MaterialRepository materialRepository;
    @Autowired CategoriaMaterialRepository categoriaRepository;
    @Autowired PessoaRepository pessoaRepository;
    @Autowired ClienteRepository clienteRepository;
    @Autowired ColaboradorRepository colaboradorRepository;
    @Autowired JdbcTemplate jdbcTemplate;

    @AfterEach
    void limpar() {
        String pessoas = "SELECT id FROM pessoa WHERE email LIKE '%" + EMAIL + "'";
        jdbcTemplate.update("DELETE FROM item_venda WHERE venda_id IN (SELECT v.id FROM venda v "
                + "JOIN cliente c ON c.id = v.cliente_id WHERE c.pessoa_id IN (" + pessoas + "))");
        jdbcTemplate.update("DELETE FROM venda WHERE cliente_id IN (SELECT id FROM cliente "
                + "WHERE pessoa_id IN (" + pessoas + "))");
        jdbcTemplate.update("DELETE FROM cliente WHERE pessoa_id IN (" + pessoas + ")");
        jdbcTemplate.update("DELETE FROM colaborador WHERE pessoa_id IN (" + pessoas + ")");
        jdbcTemplate.update("DELETE FROM pessoa WHERE email LIKE '%" + EMAIL + "'");
        jdbcTemplate.update("DELETE FROM material WHERE codigo LIKE '" + PREFIXO + "%'");
        jdbcTemplate.update("DELETE FROM categoria_material WHERE nome LIKE 'Categoria " + PREFIXO + "%'");
    }

    @Test
    void entradasConcorrentesNaoDevemPerderAtualizacoes() throws Exception {
        Material material = criarMaterial("ENTRADAS", "0.000");
        int tarefas = 8;

        List<Resultado> resultados = executarEmParalelo(tarefas, indice ->
                () -> {
                    materialService.receberEstoque(material.getId(), new BigDecimal("1.000"));
                    return new Resultado(true, null);
                });

        assertEquals(tarefas, resultados.stream().filter(Resultado::sucesso).count());
        assertEquals(0, new BigDecimal("8.000")
                .compareTo(saldo(material)), "Nenhuma entrada pode ser sobrescrita");
    }

    @Test
    void saidasConcorrentesNaoDevemDeixarSaldoNegativo() throws Exception {
        Material material = criarMaterial("SAIDAS", "5.000");

        List<Resultado> resultados = executarEmParalelo(2, indice ->
                () -> {
                    try {
                        materialService.retirarEstoque(material.getId(), new BigDecimal("4.000"));
                        return new Resultado(true, null);
                    } catch (IllegalArgumentException exception) {
                        return new Resultado(false, exception.getMessage());
                    }
                });

        assertEquals(1, resultados.stream().filter(Resultado::sucesso).count());
        assertTrue(resultados.stream().filter(r -> !r.sucesso())
                .allMatch(r -> "Quantidade em estoque insuficiente".equals(r.mensagem())));
        assertEquals(0, new BigDecimal("1.000").compareTo(saldo(material)));
    }

    @Test
    void vendasComMateriaisEmOrdensOpostasNaoDevemGerarDeadlock() throws Exception {
        Participantes participantes = criarParticipantes();
        Material a = criarMaterial("ORDEM-A", "10.000");
        Material b = criarMaterial("ORDEM-B", "10.000");

        // Uma venda inclui A e depois B; a outra inclui B e depois A. A finalização ordena por ID.
        Venda primeira = vendaService.cadastrar(participantes.cliente().getId(), participantes.vendedor().getId());
        vendaService.adicionarItem(primeira.getId(), a.getId(), new BigDecimal("1.000"));
        vendaService.adicionarItem(primeira.getId(), b.getId(), new BigDecimal("1.000"));
        Venda segunda = vendaService.cadastrar(participantes.cliente().getId(), participantes.vendedor().getId());
        vendaService.adicionarItem(segunda.getId(), b.getId(), new BigDecimal("2.000"));
        vendaService.adicionarItem(segunda.getId(), a.getId(), new BigDecimal("2.000"));

        Long[] vendas = {primeira.getId(), segunda.getId()};
        List<Resultado> resultados = executarEmParalelo(2, indice ->
                () -> {
                    vendaService.finalizar(vendas[indice]);
                    return new Resultado(true, null);
                });

        assertEquals(2, resultados.stream().filter(Resultado::sucesso).count());
        assertEquals(StatusVenda.FINALIZADA, vendaService.buscarPorId(primeira.getId()).getStatus());
        assertEquals(StatusVenda.FINALIZADA, vendaService.buscarPorId(segunda.getId()).getStatus());
        assertEquals(0, new BigDecimal("7.000").compareTo(saldo(a)));
        assertEquals(0, new BigDecimal("7.000").compareTo(saldo(b)));
    }

    private BigDecimal saldo(Material material) {
        return materialRepository.findById(material.getId()).orElseThrow().getQuantidadeEstoque();
    }

    private interface FabricaDeTarefa {
        Callable<Resultado> criar(int indice);
    }

    private List<Resultado> executarEmParalelo(int quantidade, FabricaDeTarefa fabrica) throws Exception {
        CountDownLatch largada = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(quantidade)) {
            List<Future<Resultado>> futuros = new ArrayList<>();
            for (int i = 0; i < quantidade; i++) {
                Callable<Resultado> tarefa = fabrica.criar(i);
                futuros.add(executor.submit(() -> {
                    largada.await();
                    return tarefa.call();
                }));
            }
            largada.countDown();
            List<Resultado> resultados = new ArrayList<>();
            for (Future<Resultado> futuro : futuros) {
                resultados.add(futuro.get(15, TimeUnit.SECONDS));
            }
            return resultados;
        }
    }

    private Material criarMaterial(String nome, String saldo) {
        String codigo = PREFIXO + nome + "-" + System.nanoTime();
        CategoriaMaterial categoria = categoriaRepository.save(new CategoriaMaterial("Categoria " + codigo));
        Material material = new Material(codigo, "Material de concorrência", new BigDecimal(saldo),
                new BigDecimal("10.00"), LocalDate.now());
        categoria.adicionarMaterial(material);
        return materialRepository.save(material);
    }

    private Participantes criarParticipantes() {
        long semente = System.nanoTime();
        Pessoa pc = pessoaRepository.save(new Pessoa("Cliente", "c" + semente + EMAIL,
                DadosDeTeste.gerarCpf(semente), LocalDate.now()));
        Pessoa pv = pessoaRepository.save(new Pessoa("Vendedor", "v" + semente + EMAIL,
                DadosDeTeste.gerarCpf(semente + 7919), LocalDate.now()));
        Cliente cliente = clienteRepository.save(new Cliente(pc, null));
        Colaborador vendedor = colaboradorRepository.save(new Colaborador(
                pv, "CONC-" + semente, FuncaoColaborador.VENDEDOR, LocalDate.now()));
        return new Participantes(cliente, vendedor);
    }

    private record Participantes(Cliente cliente, Colaborador vendedor) { }

    private record Resultado(boolean sucesso, String mensagem) { }
}