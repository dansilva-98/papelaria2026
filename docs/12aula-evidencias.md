# Aula 12 — Autenticação, BCrypt e Spring Security (HTTP Basic como marco transitório)

Referência: [12aula.md](https://github.com/jeffersonarpasserini/suporteos2026/blob/5625f85/docs/12aula/12aula.md) (`suporteos2026` @ `5625f85`).

## Papel desta aula no estado final

A Aula 12 introduz Spring Security com **HTTP Basic** apenas como **marco intermediário** para provar o fluxo `login + senha → UserDetailsService → BCrypt`. A Aula 13 **substitui** o HTTP Basic por JWT/Bearer. O estado final (equivalente à tag `aula-17` do professor) **não** aceita HTTP Basic nas rotas da API.

> Transparência: o repositório foi construído direto até o estado final; não existe um commit separado contendo apenas o HTTP Basic. A evidência é o código das peças da aula, a configuração transitória reproduzida abaixo e um teste executável (`HttpBasicMarcoTransitorioTest`).

## O que a aula entregou (e permanece)

| Peça | Arquivo |
|---|---|
| Conta separada da pessoa | `ContaAcesso` (`pessoa_id` único, `login`, `senha_hash`, `status`, perfis) |
| Perfis (permissão ≠ função) | `PerfilAcesso { OPERADOR, ADMINISTRADOR }`, `conta_acesso_perfil` |
| Hash de senha | `PasswordEncoderFactories.createDelegatingPasswordEncoder()` → prefixo `{bcrypt}` |
| Carga do usuário | `security/ContaAcessoUserDetailsService` (login sem diferenciar maiúsculas; `disabled` se conta bloqueada ou pessoa inativa) |
| Persistência | Liquibase `006-contas-acesso.yaml` (006-01 `conta_acesso` + `uk_conta_acesso_login_lower` + `ck_conta_acesso_status`; 006-02 `conta_acesso_perfil` + `ck_conta_acesso_perfil`) |
| Regras de senha | 12+ caracteres e no máximo 72 bytes UTF-8 (limite do BCrypt) |
| Endpoints | `POST /api/contas-acesso`, `GET /api/contas-acesso/me`, `PUT /api/contas-acesso/me/senha` |

A senha **nunca** é devolvida, nem o hash (`ContaAcessoResponse` não os possui; verificado em `ContaAcessoSecurityTest`).

## Configuração transitória (marco HTTP Basic, substituída na Aula 13)

```java
@Bean
SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                    .requestMatchers("/api/health", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                    .anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults())
            .build();
}
```

Limitações que motivam a Aula 13: a senha viaja em **toda** requisição (Base64 não é criptografia; exige TLS), não há expiração nem revogação, e o custo de BCrypt é pago a cada chamada.

## Evidências executáveis

`HttpBasicMarcoTransitorioTest` (cadeia isolada em `/marco-aula-12/**`, existente só no teste):

1. sem credencial → `401` com `WWW-Authenticate: Basic`;
2. senha errada → `401`;
3. login com caixa diferente + senha correta → `200`;
4. conta bloqueada, mesmo com a senha certa → `401`.

`ContaAcessoSecurityTest.deveEmitirJwtEConsultarAPropriaContaComBearerToken` e `HttpBasicMarcoTransitorioTest.naCadeiaFinalDaApiOHttpBasicNaoAutenticaMais` provam que, no estado final, HTTP Basic em `/api/**` retorna `401` (substituído por Bearer).