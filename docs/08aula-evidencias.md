# Aula 08 — Evidências e justificativas

Referência: [08aula.md](https://github.com/jeffersonarpasserini/suporteos2026/blob/5625f85/docs/08aula/08aula.md) (`suporteos2026` @ `5625f85`).

## Adaptação de domínio

| Professor | Papelaria |
|---|---|
| `GrupoProduto` | `CategoriaMaterial` |
| `Produto` | `Material` |
| `saldoEstoque` / `receberEstoque` | `quantidadeEstoque` / `adicionarEstoque` |
| `valorUnitario` | `precoUnitario` |
| `codigoBarras` | `codigo` |
| `/api/grupos-produtos` | `/api/categorias` |
| `/api/produtos` | `/api/materiais` |

## Justificativa dos métodos HTTP

| Operação | Método | Por quê |
|---|---|---|
| Alterar categoria/material | `PUT` | Substitui a representação editável no endereço. Repetir o mesmo corpo deixa o recurso no mesmo estado final (**idempotente**). |
| Entrada/saída de estoque | `POST` | Cada chamada é um evento. Repetir soma ou subtrai de novo (**não idempotente**). |
| Ativar/inativar | `PUT .../status` | Transição explícita de estado, separada da edição de dados cadastrais. |
| Remover recurso | `DELETE` | Remoção física. Sucesso sem corpo → `204`. |

Campos **não** alteráveis pelo `PUT` do material: `codigo`, `quantidadeEstoque`, `dataCadastro`, `status`.

## Justificativa dos códigos de erro

| Situação | Status | Motivo |
|---|---|---|
| Corpo inválido, saldo insuficiente, ordenação ilegal | `400` | Cliente enviou dados incompatíveis com a regra. |
| ID inexistente | `404` | Recurso não encontrado. |
| Nome duplicado; categoria com materiais | `409` | Conflito com o estado atual (unicidade ou relacionamento). |
| Exclusão concluída | `204` | Sucesso sem representação de retorno. |

O contrato de erro da papelaria mantém o campo `erro` introduzido na Aula 07, para não quebrar clientes e testes já existentes.

## Quebra consciente da listagem

`GET /api/categorias` e `GET /api/materiais` passam a devolver `PaginaResponse` (`conteudo` + metadados), em vez de array.

## Migração

`004-unique-nome-categoria-material.yaml` — índice funcional `LOWER(BTRIM(nome))`.

## Validação observada

```powershell
.\mvnw.cmd test
```

Resultado: 51 testes, 0 falhas (suíte local após a Aula 08).
