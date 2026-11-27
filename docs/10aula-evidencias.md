# Aula 10 — Pessoas, clientes, colaboradores, fornecedores e vendas

Referência: [10aula.md](https://github.com/jeffersonarpasserini/suporteos2026/blob/5625f85/docs/10aula/10aula.md) (`suporteos2026` @ `5625f85`).

## Adaptação de domínio

| Professor | Papelaria |
|---|---|
| `Produto` | `Material` (`precoUnitario`, `quantidadeEstoque`, `codigo`) |
| `ItemVenda.produto` / `valorUnitario` | `ItemVenda.material` / `precoUnitario` |
| `itens.produto_id` | `item_venda.material_id` (`uk_item_venda_material`, `fk_item_venda_material`) |
| `/api/produtos` | `/api/materiais` (rotas existentes preservadas) |

## Decisões

- **Composição, sem herança.** `Cliente` e `Colaborador` apontam para `Pessoa` (`pessoa_id` único em cada tabela). Uma pessoa pode ser cliente, colaboradora, ou ambos, sem `@Inheritance`.
- **Identidade ≠ papel ≠ função ≠ permissão.** `Pessoa` = identidade civil; `Cliente`/`Colaborador` = papel comercial; `FuncaoColaborador` = função profissional; `PerfilAcesso` (Aula 12) = permissão.
- **Preço histórico.** `Venda.adicionarItem` copia `material.getPrecoUnitario()` para `ItemVenda.precoUnitario`. Alterar o preço do material depois não muda vendas existentes (`VendaApiTest.deveFinalizarVendaMantendoPrecoHistoricoEBaixandoEstoque`).
- **Baixa atômica.** `VendaService.finalizar` baixa todos os itens na mesma transação; se um item não tiver saldo, nada é baixado e a venda continua `ABERTA` (`VendaServiceTest.deveDesfazerTodasAsBaixas...`). Os locks são tratados na Aula 11.
- **Regras da venda:** cliente e vendedor ativos; só `VENDEDOR`/`GERENTE` vendem; material ativo; sem material repetido; só vendas `ABERTA` mudam; finalizar exige ao menos um item.
- **Exclusão de material vendido** falha por FK `RESTRICT` (`409`); o histórico da venda não é perdido (`VendaServiceTest.naoDeveExcluirMaterialJaVendido...`).

## CPF e CNPJ com dígitos verificadores

`DocumentoFiscal.cpfValido/cnpjValido` (domínio puro) rejeita formato incorreto, sequências repetidas e dígitos verificadores inválidos. `@CpfValido` / `@CnpjValido` reutilizam a regra no Bean Validation (`400`). `Pessoa` e **`Fornecedor`** também validam no construtor (defesa em profundidade).

### Endurecimento de `Fornecedor` — revisão e migração

| Item | Situação |
|---|---|
| Tabela `fornecedor` (changeset 003) | **inalterada**: `cnpj VARCHAR(14) NOT NULL`, `uk_fornecedor_cnpj`, `ck_fornecedor_status` |
| Nova regra | somente na aplicação (`Fornecedor` + `FornecedorRequest`), mensagem `CNPJ inválido` |
| Por que não há `CHECK` no banco | o dígito verificador não é expresso de forma simples em `CHECK`; uma restrição nova **falharia a migração** se houvesse linha legada inválida e não é reversível sem perda |
| Linhas legadas inválidas | permanecem legíveis; nenhuma migração altera ou apaga dados. Não existe API de alteração de CNPJ, então só seriam corrigidas manualmente |

Os testes antigos usavam CNPJs fictícios (`44444444000144`, `12345678000199`, ...). Foram trocados por CNPJs válidos (`44444444000191`, `12345678000195`, ...), e a mensagem do `400` passou de `CNPJ deve possuir 14 dígitos` para `CNPJ inválido`.

**Diagnóstico antes de publicar** (lista fornecedores legados inválidos; a consulta é exercitada por `DiagnosticoCnpjLegadoTest`):

```sql
SELECT f.id, f.cnpj FROM fornecedor f
WHERE f.cnpj !~ '^[0-9]{14}$'
   OR f.cnpj ~ '^([0-9])\1{13}$'
   OR CASE WHEN f.cnpj ~ '^[0-9]{14}$' THEN
        (SELECT CASE WHEN s % 11 < 2 THEN 0 ELSE 11 - s % 11 END
           FROM (SELECT sum(substr(f.cnpj, t.i::int, 1)::int * t.w) AS s
                   FROM unnest(ARRAY[5,4,3,2,9,8,7,6,5,4,3,2]) WITH ORDINALITY AS t(w, i)) x)
        <> substr(f.cnpj, 13, 1)::int
        OR
        (SELECT CASE WHEN s % 11 < 2 THEN 0 ELSE 11 - s % 11 END
           FROM (SELECT sum(substr(f.cnpj, t.i::int, 1)::int * t.w) AS s
                   FROM unnest(ARRAY[6,5,4,3,2,9,8,7,6,5,4,3,2]) WITH ORDINALITY AS t(w, i)) x)
        <> substr(f.cnpj, 14, 1)::int
      ELSE false END;
```

Se a consulta retornar linhas em `dev`/`prod`, corrija-as manualmente (ou inative o fornecedor) antes de aceitar novos cadastros pela API.

## Migração Liquibase 005 — `005-pessoas-clientes-vendas.yaml`

| Changeset | Conteúdo |
|---|---|
| 005-01 | `pessoa` |
| 005-02 | índice único `uk_pessoa_email_lower` em `LOWER(BTRIM(email))` |
| 005-03 | `uk_pessoa_cpf` |
| 005-04 | `ck_pessoa_status`, `ck_pessoa_cpf_formato` |
| 005-05 / 005-06 | `cliente` e `fk_cliente_pessoa` (`RESTRICT`) |
| 005-07 / 005-08 | `colaborador`, `fk_colaborador_pessoa`, `ck_colaborador_funcao` |
| 005-09 / 005-10 | `venda`, `fk_venda_cliente`, `fk_venda_colaborador`, `ck_venda_status` |
| 005-11 / 005-12 / 005-13 | `item_venda` (único `venda_id, material_id`), `fk_item_venda_venda` (`CASCADE`), `fk_item_venda_material` (`RESTRICT`), `ck_item_venda_quantidade`, `ck_item_venda_preco_unitario` |

Os changesets 001–004 não foram tocados. A migração incremental foi exercitada sobre um banco de testes que já possuía os 17 changesets anteriores.

## Arquivos

- Domínio: `DocumentoFiscal`, `Pessoa`, `Cliente`, `Colaborador`, `FuncaoColaborador`, `Venda`, `ItemVenda`, `StatusVenda`; `Fornecedor` (CNPJ).
- API: `PessoaController`, `ClienteController`, `ColaboradorController`, `VendaController`, DTOs `Pessoa*`, `Cliente*`, `Colaborador*`, `Venda*`, `ItemVenda*`, mappers, `CpfValido`/`CnpjValido` (+ validators).
- Application/repository: `PessoaService`, `ClienteService`, `ColaboradorService`, `VendaService`; repositórios correspondentes e `MaterialRepository.buscarPorIdComRelacionamentos`.
- Testes: `PessoaTest`, `VendaTest`, `DocumentoFiscalTest`, `DocumentoFiscalApiTest`, `VendaServiceTest`, `VendaApiTest`, `DiagnosticoCnpjLegadoTest`.