# Aula 17 — Auditoria e proteção da autenticação

Referência: [17aula.md](https://github.com/jeffersonarpasserini/suporteos2026/blob/5625f85/docs/17aula/17aula.md) (`suporteos2026` @ `5625f85`).

Matriz de ameaças: [`17aula-matriz-de-ameacas.md`](17aula-matriz-de-ameacas.md).

## Proteção do login

- **Chave de correlação:** `SHA-256(login normalizado: trim + minúsculas)` em hexadecimal (64 caracteres). O login **em texto aberto não é persistido** na proteção nem na auditoria.
- **Política** (propriedades tipadas, `ProtecaoAutenticacaoProperties`): `AUTH_MAX_FAILED_ATTEMPTS=5`, `AUTH_FAILURE_WINDOW=PT15M`, `AUTH_LOCK_DURATION=PT15M`. A janela reinicia quando vence; ao atingir o limite define `bloqueada_ate`; um login bem-sucedido zera falhas, janela e bloqueio.
- **Resposta genérica:** login inexistente, senha errada, conta bloqueada e *bloqueio temporário* retornam o mesmo `401 {"erro":"Login ou senha inválidos"}`. Enquanto bloqueado, nem a senha correta autentica (`ProtecaoAutenticacaoApiTest`).
- **Funciona para logins inexistentes** (a chave é o hash do texto informado), o que reduz enumeração por diferença de comportamento.
- **Concorrência no contador:** `INSERT ... ON CONFLICT DO NOTHING` (específico do PostgreSQL) garante a linha e `SELECT ... FOR UPDATE` serializa as atualizações.
- **Fronteira transacional:** `AutenticacaoService` não é transacional; cada chamada de proteção/auditoria confirma a própria transação, portanto o registro da falha **não é desfeito** quando a requisição termina em `401`.

## Auditoria

`EventoSeguranca` (tabela `evento_seguranca`) guarda: `tipo`, `ocorrido_em`, `ator_conta_id`, `alvo_conta_id`, `identificador_hash`, `endereco_origem` (IPv4/IPv6, até 45 caracteres).

Tipos: `LOGIN_SUCESSO`, `LOGIN_FALHA`, `LOGIN_RECUSADO_BLOQUEIO`, `BLOQUEIO_TEMPORARIO_ATIVADO`, `CONTA_CRIADA`, `SENHA_ALTERADA`, `PERFIS_ALTERADOS`, `STATUS_ALTERADO`, `REFRESH_SUCESSO`, `REFRESH_FALHA`, `LOGOUT`, `LOGOUT_GLOBAL`.

**Nunca registrados:** senhas, hashes de senha, access/refresh tokens, login em claro. Eventos de ação administrativa (`CONTA_CRIADA`, `PERFIS_ALTERADOS`, `STATUS_ALTERADO`, `SENHA_ALTERADA`) são gravados **na mesma transação** da mudança.

Origem: `HttpServletRequest.getRemoteAddr()`. Cabeçalhos como `X-Forwarded-For` **não** são confiados (seriam falsificáveis); atrás de proxy reverso, configure o suporte a *forwarded headers* do servidor de forma explícita.

## Consulta administrativa

`GET /api/auditoria-seguranca?tipo=&page=&size=` — **somente `ADMINISTRADOR`** (regra HTTP em `SecurityConfig` + `@PreAuthorize` no service). Resposta paginada no contrato `PaginaResponse` (`conteudo`, `pagina`, `tamanho`, `totalElementos`, `totalPaginas`, `primeira`, `ultima`), ordenada do evento mais recente para o mais antigo; `size` máximo 100. O DTO (`EventoSegurancaResponse`) não expõe o hash do identificador. `OPERADOR` recebe `403`; sem token, `401`.

## Migração Liquibase — `008-auditoria-protecao-autenticacao.yaml`

| Changeset | Conteúdo |
|---|---|
| 008-01 | `protecao_autenticacao` (`chave_login` único de 64 caracteres, `falhas_consecutivas`, `janela_iniciada_em`, `bloqueada_ate`; `ck_protecao_autenticacao_falhas`) |
| 008-02 | `evento_seguranca` e `ck_evento_seguranca_tipo` |
| 008-03 | índices por tipo, ator e alvo, ordenados por data decrescente |

## Testes

- `ProtecaoAutenticacaoTest` (domínio, tempo explícito): janela, bloqueio, expiração do bloqueio, sucesso limpa estado.
- `ProtecaoAutenticacaoApiTest`: resposta genérica para login desconhecido; bloqueio após 5 falhas; sucesso limpa falhas; o evento guarda hash (não contém o login); apenas administrador consulta a auditoria e o JSON não traz `identificadorHash`.
- `AutorizacaoRotasApiTest`: `GET /api/auditoria-seguranca` → 401 sem token, 403 para operador, 200 para administrador.

Riscos residuais (ver matriz): *password spraying*, ataque distribuído, crescimento das tabelas, múltiplas instâncias (o bloqueio é por banco, portanto compartilhado), IP atrás de proxy e retenção/privacidade dos eventos.