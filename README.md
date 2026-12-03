# papelaria2026

API didática em Spring Boot para controle de materiais de uma papelaria, desenvolvida na disciplina de Sistemas de Informação.

Referência pedagógica oficial do professor: [suporteos2026](https://github.com/jeffersonarpasserini/suporteos2026).

## Objetivo acadêmico

Acompanhar as aulas do curso adaptando o domínio de suporte a OS para o tema da papelaria, preservando a estrutura incremental, as regras de negócio e as evidências de teste.

## Tema

Materiais de papelaria organizados por categoria, com fornecedor opcional, controle de estoque, status e consultas paginadas. A partir da Aula 10 a API também registra pessoas, clientes, colaboradores e vendas; a partir da Aula 12, todo o acesso é autenticado (JWT) e autorizado por perfil.

## Tecnologias

- Java 21
- Spring Boot 4.0.7
- Maven
- Spring Web MVC
- Spring Validation
- Spring Data JPA
- PostgreSQL
- Liquibase
- Spring Security + OAuth2 Resource Server (JWT HS256)
- springdoc-openapi 3.1.1 (Swagger UI)
- JaCoCo 0.8.16 (portão de cobertura no `verify`)

## Pré-requisitos

- Java 21
- Maven Wrapper (`mvnw.cmd`)
- PostgreSQL com os bancos `papelaria2026_dev` e `papelaria2026_test`
- Arquivo `.env` local (não versionado)

## Instalação e configuração

```powershell
Copy-Item .env.example .env
```

Preencha as senhas em `.env`. Modelo em `.env.example`.

Variáveis de segurança (nenhum valor real é versionado):

| Variável | Finalidade |
|---|---|
| `JWT_SECRET` | chave HS256 em Base64 (≥ 32 bytes). **Obrigatória** para subir a aplicação em `dev`/`prod`. O profile `test` usa uma chave fixa só de testes |
| `REFRESH_TOKEN_IDLE_TIMEOUT` / `REFRESH_TOKEN_ABSOLUTE_EXPIRATION` | vencimento do refresh token por inatividade (`PT30M`) e absoluto (`PT8H`) |
| `AUTH_MAX_FAILED_ATTEMPTS` / `AUTH_FAILURE_WINDOW` / `AUTH_LOCK_DURATION` | proteção do login (`5`, `PT15M`, `PT15M`) |
| `INITIAL_ADMIN_ENABLED` | `false` por padrão; `true` cria o primeiro administrador **somente se não existir nenhum ativo** |
| `INITIAL_ADMIN_NAME/EMAIL/CPF/LOGIN/PASSWORD` | dados do administrador inicial (senha com 12+ caracteres) |

Gerar `JWT_SECRET` no PowerShell:

```powershell
[Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Maximum 256 }) -as [byte[]])
```

### Profiles

| Profile | Uso |
|---|---|
| `dev` | desenvolvimento local |
| `test` | suíte automatizada |
| `prod` | produção (sem segredos no repositório) |

Hibernate valida o esquema (`ddl-auto=validate`). O Liquibase aplica as migrações.

## Execução

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Primeira execução em banco sem administrador: defina `INITIAL_ADMIN_ENABLED=true` e as demais `INITIAL_ADMIN_*` no `.env`, suba a aplicação uma vez e **volte para `false`**.

Swagger UI: `http://localhost:8080/swagger-ui.html` (botão **Authorize** → cole o `accessToken`, sem o prefixo `Bearer`). OpenAPI: `/v3/api-docs`. Em `prod` a documentação fica desabilitada.

Health:

```text
GET /api/health
```

Resposta esperada: `OK`

## Testes

```powershell
.\mvnw.cmd test            # testes
.\mvnw.cmd clean verify    # testes + relatório e portão JaCoCo
```

A suíte exige PostgreSQL (`papelaria2026_test`) — não há H2. O relatório HTML do JaCoCo fica em `target/site/jacoco/index.html` (não versionado).

### Cobertura (Aula 15)

O plugin JaCoCo roda no `verify` e **falha o build** abaixo de **70 % de linhas** e **40 % de branches** (escopo `BUNDLE`). Os limites são propriedades do `pom.xml` (`jacoco.minimum.line.coverage`, `jacoco.minimum.branch.coverage`). Medição mais recente: ver [`docs/15aula-evidencias.md`](docs/15aula-evidencias.md).

## Modelo de domínio

```text
CategoriaMaterial 1 ─────── N Material
Fornecedor        1 ─────── N Material (opcional)

Pessoa 1 ─── 0..1 Cliente        (composição, sem herança)
Pessoa 1 ─── 0..1 Colaborador
Pessoa 1 ─── 0..1 ContaAcesso ─── N PerfilAcesso (OPERADOR | ADMINISTRADOR)
Cliente 1 ── N Venda N ── 1 Colaborador (vendedor)
Venda   1 ── N ItemVenda N ── 1 Material   (preço praticado fica no item)
ContaAcesso 1 ── N SessaoRefreshToken      (hash SHA-256, família, rotação)
EventoSeguranca / ProtecaoAutenticacao     (auditoria e bloqueio por hash do login)
```

Campos controlados pelo servidor no material: `codigo`, `quantidadeEstoque`, `dataCadastro` e `status`.
A quantidade muda apenas por entrada/saída; o status muda pela rota específica.

## Endpoints implementados (até a Aula 17)

> A partir da Aula 12 **todas** as rotas `/api/**` exigem `Authorization: Bearer <JWT>`, exceto `GET /api/health` e `POST /api/autenticacao/{login,refresh,logout}`. Sem token → `401`; token válido sem o perfil exigido → `403`. Erros usam o campo `erro`.

### Categorias — `/api/categorias`

| Método | Rota | Finalidade |
|---|---|---|
| POST | `/api/categorias` | cadastrar |
| GET | `/api/categorias/{id}` | consultar |
| GET | `/api/categorias` | pesquisar com filtros, ordenação e paginação |
| PUT | `/api/categorias/{id}` | alterar nome |
| PUT | `/api/categorias/{id}/status` | ativar/inativar |
| DELETE | `/api/categorias/{id}` | excluir (`409` se houver materiais) |

Filtros: `nome`, `status`. Ordenação permitida: `id`, `nome`, `status`.

### Materiais — `/api/materiais`

| Método | Rota | Finalidade |
|---|---|---|
| POST | `/api/materiais` | cadastrar |
| GET | `/api/materiais/{id}` | consultar |
| GET | `/api/materiais` | pesquisar com filtros, ordenação e paginação |
| PUT | `/api/materiais/{id}` | alterar dados editáveis |
| PUT | `/api/materiais/{id}/status` | ativar/inativar |
| POST | `/api/materiais/{id}/estoque/entradas` | entrada de estoque |
| POST | `/api/materiais/{id}/estoque/saidas` | saída de estoque |
| DELETE | `/api/materiais/{id}` | excluir |

Filtros: `descricao`, `status`, `categoriaId`, `fornecedorId`, `abaixoEstoqueMinimo`.
Ordenação permitida: `id`, `codigo`, `descricao`, `quantidadeEstoque`, `precoUnitario`, `estoqueMinimo`, `dataCadastro`, `status`.

### Fornecedores — `/api/fornecedores`

Cadastro, consulta por ID e listagem (contrato da Aula 07).

### Pessoas, clientes e colaboradores (Aula 10)

| Método | Rota | Finalidade |
|---|---|---|
| POST / GET / PUT | `/api/pessoas`, `/api/pessoas/{id}` | identidade civil (CPF com dígitos verificadores, e-mail único) |
| PUT | `/api/pessoas/{id}/status` | ativar/inativar (não inativa o último administrador) |
| POST / GET / PUT | `/api/clientes`, `/api/clientes/{id}` | papel de cliente sobre uma pessoa |
| POST / GET / PUT | `/api/colaboradores`, `/api/colaboradores/{id}` | papel de colaborador (`VENDEDOR`, `ESTOQUISTA`, `GERENTE`, `ADMINISTRATIVO`) |

### Vendas (Aulas 10 e 11)

| Método | Rota | Finalidade |
|---|---|---|
| POST | `/api/vendas` | abrir venda (cliente e vendedor ativos; só `VENDEDOR`/`GERENTE` vendem) |
| GET | `/api/vendas/{id}` · `/api/vendas` | consultar / pesquisar (status, cliente, vendedor, período) |
| POST | `/api/vendas/{id}/itens` | adicionar item; **grava o preço atual do material** |
| DELETE | `/api/vendas/{vendaId}/itens/{itemId}` | remover item (ADMINISTRADOR, regra geral de `DELETE`) |
| POST | `/api/vendas/{id}/finalizacao` | baixa atômica do estoque com `PESSIMISTIC_WRITE`, locks em ordem de ID |
| POST | `/api/vendas/{id}/cancelamento` | cancelar venda aberta |

### Autenticação (Aulas 12, 13, 16 e 17)

| Método | Rota | Acesso | Finalidade |
|---|---|---|---|
| POST | `/api/autenticacao/login` | público | login → `accessToken` (JWT, `PT30M`) + `refreshToken` opaco |
| POST | `/api/autenticacao/refresh` | público | rotação do refresh token; reutilização revoga a família |
| POST | `/api/autenticacao/logout` | público | encerra a sessão do refresh token informado |
| POST | `/api/autenticacao/logout-todos` | autenticado | encerra todas as sessões da conta |

### Contas de acesso e auditoria (Aulas 12, 14 e 17)

| Método | Rota | Acesso | Finalidade |
|---|---|---|---|
| POST | `/api/contas-acesso` | ADMINISTRADOR | criar conta para uma pessoa (BCrypt, senha de 12+ caracteres) |
| GET | `/api/contas-acesso/me` | autenticado | conta autenticada |
| PUT | `/api/contas-acesso/me/senha` | autenticado | alterar a própria senha |
| PUT | `/api/contas-acesso/{id}/perfis` | ADMINISTRADOR | substituir perfis |
| PUT | `/api/contas-acesso/{id}/status` | ADMINISTRADOR | `ATIVA`/`BLOQUEADA` |
| GET | `/api/auditoria-seguranca` | ADMINISTRADOR | eventos paginados (`tipo`, `page`, `size`) — sem senhas, tokens ou login em claro |

### Política de autorização (Aula 14)

| Regra | Perfil |
|---|---|
| `POST /api/contas-acesso`, `PUT /api/contas-acesso/{id}/perfis|status`, `/api/auditoria-seguranca/**` | `ADMINISTRADOR` |
| qualquer `DELETE /api/**` (materiais, categorias, itens de venda...) | `ADMINISTRADOR` |
| demais `/api/**` | `OPERADOR` ou `ADMINISTRADOR` |
| qualquer outra rota | negada (`denyAll`) |

Invariantes: o administrador não bloqueia a própria conta nem remove o próprio perfil; o sistema mantém **ao menos um administrador ativo** (conta ativa **e** pessoa ativa), com leitura sob lock para evitar corrida entre dois administradores.

### Paginação

Resposta em `PaginaResponse` com `conteudo`, `pagina`, `tamanho`, `totalElementos`, `totalPaginas`, `primeira` e `ultima`.
Tamanho padrão: 20. Máximo: 100.

## Postman

- Importe [Papelaria2026 - Principal - Aulas 00 a 17](postman/Papelaria-API.postman_collection.json) e o [ambiente TESTE LOCAL](postman/Papelaria-TESTE-LOCAL.postman_environment.json). Ajuste a variável baseUrl para o endereço do seu servidor de teste. O ambiente de demonstração usa http://127.0.0.1:18084.
- Em **00 - Comece por aqui**, verifique o servidor, preencha adminLogin e adminPassword nos valores locais do ambiente e envie o login. O Postman reutiliza o token automaticamente. Use **Preparar dados fictícios para cadastro** antes de criar os exemplos.
- Para editar materiais, categorias, pessoas, clientes ou colaboradores, busque pelo ID em **Params → Path Variables**. Na requisição de edição rápida, preencha em **Params** só os campos a alterar. Reenvie a busca para conferir. Para outros IDs, limpe os valores da edição anterior antes de preencher os novos.
- As pastas numeradas seguem as aulas do professor. As coleções em postman/collections são versões anteriores.

## Estrutura dos pacotes

```text
com.curso.papelaria
├── api          # controllers, DTOs, mappers, exception handler
│   └── validation  # @CpfValido / @CnpjValido
├── application  # services e exceções de aplicação
├── config       # SecurityConfig, JwtConfig, OpenApiConfig, propriedades tipadas
├── domain       # entidades e regras de domínio
├── repository   # Spring Data JPA
└── security     # UserDetailsService da conta de acesso
```

## Histórico de evolução

| Aula | Conteúdo |
|---|---|
| 03 | domínio Java puro |
| 04 | JPA, PostgreSQL, Liquibase e profiles |
| 05 | repositories, services e transações |
| 06 | fornecedor e estoque mínimo |
| 07 | API REST, DTOs, mapeadores e Postman |
| 08 | CRUD completo, estoque, filtros e paginação |
| 09 | OpenAPI/Swagger |
| 10 | pessoas, clientes, colaboradores, vendas, CPF/CNPJ |
| 11 | concorrência de estoque (`PESSIMISTIC_WRITE`) |
| 12 | Spring Security, BCrypt, HTTP Basic (marco transitório) |
| 13 | JWT, Bearer, OAuth2 Resource Server |
| 14 | autorização por perfil |
| 15 | JaCoCo e testes de risco |
| 16 | refresh tokens, rotação e revogação |
| 17 | auditoria e proteção da autenticação |

Evidências e justificativas: [`docs/`](docs/) (`08aula-evidencias.md` … `17aula-evidencias.md`, matriz de ameaças em `17aula-matriz-de-ameacas.md`).

## Migrações Liquibase

1. `001-create-categoria-material.yaml`
2. `002-create-material.yaml`
3. `003-evolucao-fornecedor-estoque-minimo.yaml`
4. `004-unique-nome-categoria-material.yaml` — índice funcional `LOWER(BTRIM(nome))`
5. `005-pessoas-clientes-vendas.yaml` — pessoa, cliente, colaborador, venda, item_venda (preço histórico)
6. `006-contas-acesso.yaml` — conta_acesso (login único case-insensitive, hash BCrypt) e perfis
7. `007-sessoes-refresh-token.yaml` — sessao_refresh_token (somente hash SHA-256)
8. `008-auditoria-protecao-autenticacao.yaml` — protecao_autenticacao e evento_seguranca

Os changesets 001–004 não foram alterados; as novas migrações apenas **acrescentam** objetos.
