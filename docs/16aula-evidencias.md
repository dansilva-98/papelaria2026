# Aula 16 — Ciclo de vida dos tokens: refresh, rotação e revogação

Referência: [16aula.md](https://github.com/jeffersonarpasserini/suporteos2026/blob/5625f85/docs/16aula/16aula.md) (`suporteos2026` @ `5625f85`).

## Modelo

| Conceito | Decisão |
|---|---|
| Access token | JWT HS256, `PT30M`, stateless (não consultado no banco) |
| Refresh token | **opaco**: 32 bytes de `SecureRandom` em Base64 URL; **não** é JWT |
| Armazenamento | somente o **hash SHA-256 em hexadecimal** (`sessao_refresh_token.token_hash`, único); o valor original só existe na resposta do login/refresh |
| Relógios | `PT30M` de **inatividade** (`REFRESH_TOKEN_IDLE_TIMEOUT`) e `PT8H` **absoluto** (`REFRESH_TOKEN_ABSOLUTE_EXPIRATION`); o absoluto é herdado por toda a família e nunca se estende |
| Rotação | cada `refresh` marca o token como utilizado e emite um novo par na mesma `familia_id` |
| Reutilização | apresentar um token já utilizado **revoga a família inteira** (`REUTILIZACAO`) |
| Concorrência | consulta com `PESSIMISTIC_WRITE` (`buscarPorHashParaAtualizacao`): dois `refresh` simultâneos com o mesmo token não geram dois pares |
| Falha sem rollback | `@Transactional(noRollbackFor = RefreshTokenInvalidoException.class)` mantém a revogação e a auditoria mesmo quando a requisição é rejeitada |
| Resposta de erro | genérica: `401 {"erro":"Refresh token inválido ou expirado"}` para token inexistente, usado, expirado, revogado ou de conta inativa |

Motivos de revogação: `LOGOUT`, `LOGOUT_GLOBAL`, `INATIVIDADE`, `EXPIRACAO_ABSOLUTA`, `REUTILIZACAO`, `CONTA_INATIVA`.

## Endpoints

| Rota | Efeito |
|---|---|
| `POST /api/autenticacao/login` | cria uma nova família; devolve `accessToken` + `refreshToken` + `refreshTokenExpiresAt` |
| `POST /api/autenticacao/refresh` | rotaciona; token anterior deixa de valer |
| `POST /api/autenticacao/logout` | **logout local**: revoga a família do refresh token informado; `204` mesmo se o token for desconhecido (não revela existência) |
| `POST /api/autenticacao/logout-todos` | **logout global** (autenticado): revoga todas as sessões da conta |

Limitação consciente: o *access token* já emitido continua válido até expirar (≤ 30 min), mesmo após logout.

## Migração Liquibase — `007-sessoes-refresh-token.yaml`

| Changeset | Conteúdo |
|---|---|
| 007-01 | `sessao_refresh_token` (`token_hash` único, timestamps `WITH TIME ZONE`), `fk_sessao_refresh_token_conta` (`CASCADE`) |
| 007-02 | índices `idx_sessao_refresh_token_familia`, `idx_sessao_refresh_token_conta` |
| 007-03 | `ck_sessao_refresh_token_expiracao` (`expira_em > criada_em`), `ck_sessao_refresh_token_motivo` |

## Testes

- `SessaoRefreshTokenTest` (domínio, instantes explícitos, sem `sleep`): utilização, revogação, expiração por inatividade e absoluta, regra de fronteira.
- `CicloTokenApiTest`: rotação; reutilização revoga a família (o token novo também deixa de funcionar); logout impede renovação sem invalidar o access token já emitido; logout global encerra todas as sessões.