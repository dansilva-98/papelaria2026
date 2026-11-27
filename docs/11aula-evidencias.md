# Aula 11 — Concorrência de estoque e locking pessimista

Referência: [11aula.md](https://github.com/jeffersonarpasserini/suporteos2026/blob/5625f85/docs/11aula/11aula.md) (`suporteos2026` @ `5625f85`).

## Problema

Duas transações leem o mesmo saldo (ex.: 5), ambas subtraem 4 e a última gravação vence — ou o saldo fica negativo (condição de corrida / *lost update*). `@Transactional` garante atomicidade, **não** exclusão mútua. O isolamento padrão do PostgreSQL (`READ COMMITTED`) não impede o cenário.

## Decisão

Locking **pessimista** (`SELECT ... FOR UPDATE`) nos pontos que alteram saldo. Sem Redis, filas, locks distribuídos ou *retry* automático; sem alteração de esquema (por isso **não há changelog Liquibase** nesta aula).

| Ponto | Implementação |
|---|---|
| `MaterialService.receberEstoque` | `entityManager.refresh(material, PESSIMISTIC_WRITE)` antes de `adicionarEstoque` |
| `MaterialService.retirarEstoque` | idem antes de `retirarEstoque` |
| `VendaService.finalizar` | itens ordenados por `material.id` (`Comparator`), `refresh(..., PESSIMISTIC_WRITE)` de cada material, depois `retirarEstoque` + `venda.finalizar()` |

**Ordem consistente de locks:** se a venda 1 tem materiais A→B e a venda 2 tem B→A, ambas adquirem os locks na ordem crescente de ID, evitando *deadlock* (espera circular). O `refresh` relê o saldo **depois** do lock, de modo que a segunda transação enxerga o saldo já baixado pela primeira e recebe `Quantidade em estoque insuficiente` (`400`).

## Testes (PostgreSQL real, sem `@Transactional`)

| Teste | Garante |
|---|---|
| `VendaServiceTest.deveImpedirVendaAcimaDoSaldoEmFinalizacoesConcorrentes` | duas finalizações de 4 unidades sobre saldo 5: uma conclui, outra falha; saldo final 1 |
| `MaterialConcorrenciaTest.saidasConcorrentesNaoDevemDeixarSaldoNegativo` | duas saídas simultâneas de 4 sobre 5 |
| `MaterialConcorrenciaTest.entradasConcorrentesNaoDevemPerderAtualizacoes` | 8 entradas simultâneas de 1 → saldo exatamente 8 |
| `MaterialConcorrenciaTest.vendasComMateriaisEmOrdensOpostasNaoDevemGerarDeadlock` | vendas A→B e B→A finalizadas juntas; ambas concluem, saldos 7/7 |
| `VendaServiceTest.deveDesfazerTodasAsBaixasQuandoUmItemNaoTemEstoque` | atomicidade: falha em um item desfaz as baixas anteriores |

Cada thread usa a própria transação (via service) e um `CountDownLatch` sincroniza a largada; há *timeout* de 15 s em cada `Future` para que um deadlock apareça como falha, não como travamento.

## Observações

- Em testes com `@Transactional` de classe (que compartilham uma transação entre requisições HTTP), o `refresh` descarta alterações **ainda não enviadas** ao banco; por isso `MaterialControllerTest` executa `entityManager.flush()` entre entrada e saída. Em produção cada requisição tem a própria transação e confirma antes da próxima.
- Transações curtas e lock apenas nas linhas necessárias; nenhum detalhe interno do banco é exposto na resposta.