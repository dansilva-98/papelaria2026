# Aula 13 — JWT, Bearer Token e OAuth2 Resource Server

Referência: [13aula.md](https://github.com/jeffersonarpasserini/suporteos2026/blob/5625f85/docs/13aula/13aula.md) (`suporteos2026` @ `5625f85`).

## Substituição do HTTP Basic

| Antes (Aula 12) | Depois (Aula 13+) |
|---|---|
| `httpBasic()` em todas as rotas | `oauth2ResourceServer().jwt()` — somente `Authorization: Bearer` |
| credenciais em toda requisição | credenciais só em `POST /api/autenticacao/login` |

## Implementação

- `POST /api/autenticacao/login` (`AutenticacaoController`) autentica via `AuthenticationManager` e emite o token (`TokenService`).
- **HS256** (`NimbusJwtEncoder/Decoder`, `JwtConfig`). A chave vem de `JWT_SECRET` (Base64, ≥ 32 bytes); a aplicação **não sobe** com chave ausente, não-Base64 ou curta (`IllegalStateException`). O profile `test` usa uma chave exclusiva dos testes.
- Claims: `iss = https://papelaria2026.local`, `sub = login`, `iat`, `exp`, `jti`, `sid` (família da sessão, Aula 16) e `perfis`. Expiração **`PT30M`** (`app.security.jwt.expiration`), como no professor. O decoder valida assinatura, expiração e emissor.
- Resposta: `accessToken`, `tokenType = Bearer`, `expiresIn = 1800`, `expiresAt` (+ refresh token, Aula 16).
- `JwtAuthenticationConverter` converte o claim `perfis` em `ROLE_*`.
- Esta aplicação é **Resource Server** e emite o próprio token; não é um Authorization Server OAuth2 completo.
- Swagger: `OpenApiConfig` declara o esquema `bearerAuth` (HTTP bearer, JWT) como requisito global; o login/refresh/logout o dispensam (`@SecurityRequirements`).

## Evidências (`ContaAcessoSecurityTest`)

- token com emissor, subject, `jti` e perfis corretos; `exp > iat`;
- Bearer válido consulta `/api/contas-acesso/me`;
- token adulterado/inválido → `401`; JWT **expirado** com assinatura válida → `401`;
- login inválido → `401` com `erro = Login ou senha inválidos`; conta bloqueada não autentica.

## Limitação consciente

O JWT é *stateless*: um access token já emitido continua válido até expirar mesmo se a conta for bloqueada ou perder perfil. Mitigação adotada: vida curta (30 min) e refresh token revogável (Aula 16).