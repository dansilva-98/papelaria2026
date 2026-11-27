# Aula 14 — Autorização, perfis e controle de acesso

Referência: [14aula.md](https://github.com/jeffersonarpasserini/suporteos2026/blob/5625f85/docs/14aula/14aula.md) (`suporteos2026` @ `5625f85`).

## 401 × 403

- **401** — a requisição não tem identidade válida (sem token, token inválido/expirado). Resposta com `WWW-Authenticate: Bearer` e corpo `{"erro":"Autenticação necessária"}`.
- **403** — identidade válida, mas sem o perfil exigido. Corpo `{"erro":"Acesso negado"}`.

Ambas as respostas usam o campo `erro`, o mesmo contrato da API (Aula 07).

## Política (menor privilégio, negar por padrão)

Definida em `SecurityConfig` (a ordem importa; a primeira regra que casa vence) e reforçada por `@PreAuthorize("hasRole('ADMINISTRADOR')")` nos services administrativos (`ContaAcessoService`, `AuditoriaSegurancaService`) — autorização em duas camadas.

| Rota | Perfil |
|---|---|
| `/api/health`, `/v3/api-docs/**`, `/swagger-ui/**` | público |
| `POST /api/autenticacao/{login,refresh,logout}` | público |
| `POST /api/contas-acesso`, `PUT /api/contas-acesso/*/perfis`, `PUT /api/contas-acesso/*/status`, `/api/auditoria-seguranca/**` | `ADMINISTRADOR` |
| qualquer `DELETE /api/**` | `ADMINISTRADOR` |
| demais `/api/**` | `OPERADOR` ou `ADMINISTRADOR` |
| qualquer outra rota | `denyAll()` |

## Administrador inicial

`AdministradorInicialRunner` (`@ConditionalOnProperty initial-admin.enabled=true`) chama `AdministradorInicialService`, que **só cria** a conta se **não existir administrador ativo**, exige todos os campos `INITIAL_ADMIN_*`, senha com 12+ caracteres e unicidade de login/CPF/e-mail. **Desabilitado por padrão** (`INITIAL_ADMIN_ENABLED=false`). Cobertura: `AdministradorInicialServiceTest`. A senha jamais é registrada em log (apenas o login).

## Proteção do último administrador ativo

| Regra | Onde |
|---|---|
| administrador não bloqueia a própria conta | `ContaAcessoService.alterarStatus` |
| administrador não remove o próprio perfil | `ContaAcessoService.alterarPerfis` |
| não bloquear / remover perfil do **último** administrador apto | `ContaAcessoService` |
| não **inativar a pessoa** do último administrador (inativar a pessoa impede o login) | `PessoaService.alterarStatus` |
| concorrência: dois administradores não se bloqueiam ao mesmo tempo | `ContaAcessoRepository.bloquearAdministradoresAptos` (`PESSIMISTIC_WRITE`) |

"Administrador apto" = conta `ATIVA` **e** pessoa `ATIVO` com perfil `ADMINISTRADOR`. Sem novo changelog Liquibase (a aula não altera esquema).

## Testes

`AutorizacaoRotasApiTest` (matriz parametrizada): 401 sem token em 10 rotas; 403 para `OPERADOR` em 6 rotas administrativas; leitura permitida ao operador; administrador passa na autorização (404 do recurso, não 403); rota desconhecida fora de `/api/**` → 401/403; token sem perfil → 403. `ContaAcessoSecurityTest` e `ProtecaoUltimoAdministradorTest` cobrem as invariantes administrativas.

Limite conhecido: perfis estão no token; alterar perfis não afeta tokens já emitidos até expirarem (30 min) ou serem renovados.