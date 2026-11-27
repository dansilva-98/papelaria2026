# Aula 15 — Testes, estratégia de testes e cobertura com JaCoCo

Referência: [15aula.md](https://github.com/jeffersonarpasserini/suporteos2026/blob/5625f85/docs/15aula/15aula.md) (`suporteos2026` @ `5625f85`).

## Plugin

`jacoco-maven-plugin` 0.8.16 no `pom.xml`:

- `prepare-agent` instrumenta a execução dos testes;
- no `verify`: `report` + `check` com regra `BUNDLE`: **LINE ≥ 70 %** (`jacoco.minimum.line.coverage=0.70`) e **BRANCH ≥ 40 %** (`jacoco.minimum.branch.coverage=0.40`). Abaixo disso o build **falha**.

```powershell
.\mvnw.cmd clean verify
# relatório: target/site/jacoco/index.html (target/ não é versionado)
```

## Medição (`clean verify`, PostgreSQL real, 143 testes, 0 falhas)

| Contador | Cobertos / total | Resultado | Mínimo |
|---|---|---|---|
| Linhas | 1331 / 1541 | **86,4 %** | 70 % |
| Branches | 272 / 440 | **61,8 %** | 40 % |

Por pacote (linhas): `domain` 91 %, `api.mapper` 95 %, `api.dto` 89 %, `api` 86 %, `config` 84 %, `application` 83 %, `security` 100 %, `api.validation` 100 %. (`com.curso.papelaria` — somente a classe `main` — 33 %.)

## Testes orientados a risco

| Risco | Testes |
|---|---|
| Segurança / autorização | `AutorizacaoRotasApiTest` (matriz 401/403), `ContaAcessoSecurityTest`, `HttpBasicMarcoTransitorioTest`, `ContaAcessoTest` (domínio, parametrizado), `AdministradorInicialServiceTest`, `ProtecaoUltimoAdministradorTest` |
| Tokens / sessão | `CicloTokenApiTest`, `SessaoRefreshTokenTest` |
| Proteção do login e auditoria | `ProtecaoAutenticacaoApiTest`, `ProtecaoAutenticacaoTest` |
| Concorrência (PostgreSQL, sem `@Transactional`) | `MaterialConcorrenciaTest`, `VendaServiceTest` |
| Vendas | `VendaTest` (domínio), `VendaServiceTest`, `VendaApiTest` |
| Documentos fiscais | `DocumentoFiscalTest`, `DocumentoFiscalApiTest`, `PessoaTest`, `DiagnosticoCnpjLegadoTest` |
| Contrato | `OpenApiDocumentationTest` (rotas, `bearerAuth`, schemas) |
| Persistência / migrações | `PersistenciaJpaTest` (38 changesets, 005–008 presentes) |
| Pré-existentes (Aulas 05–09) | `*ControllerTest`, `*ServiceTest`, `domain/*Test` |

Convenções: Arrange–Act–Assert, nomes como especificação, sem `Thread.sleep` (tempo controlado com `Clock`/instantes explícitos nos testes de domínio), dados independentes por teste (`@Transactional` com *rollback* ou limpeza dirigida por prefixo/e-mail nos testes de concorrência).

Alterações em testes pré-existentes por causa das aulas seguintes:

- `*ControllerTest` (categorias, materiais, fornecedores): `@WithMockUser(roles = "ADMINISTRADOR")` (dependência `spring-boot-starter-security-test`), mantendo os filtros de segurança ativos;
- CNPJs fictícios substituídos por CNPJs válidos;
- `PersistenciaJpaTest`: contagem de changesets 17 → 38.

Cobertura mede execução, não qualidade: os testes acima verificam efeitos observáveis (status, corpo, saldo, estado persistido), não apenas linhas percorridas.