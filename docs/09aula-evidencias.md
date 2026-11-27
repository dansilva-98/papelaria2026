# Aula 09 — OpenAPI

Referência: [09aula.md](https://github.com/jeffersonarpasserini/suporteos2026/blob/5625f85/docs/09aula/09aula.md).

## Entrega

- Dependência `springdoc-openapi-starter-webmvc-ui` 3.1.1
- `OpenApiConfig` com título `Papelaria 2026 API` e `bearerAuth` (estado final após JWT)
- Tags e `@Operation`/`@ApiResponse` em controllers principais
- `ApiError` documentado
- Profile `prod` desabilita api-docs e swagger-ui
- Teste `OpenApiDocumentationTest` cobre `/v3/api-docs` e `/v3/api-docs.yaml`

## Rotas de documentação (dev/test)

| Recurso | Endereço |
|---|---|
| JSON | `/v3/api-docs` |
| YAML | `/v3/api-docs.yaml` |
| Swagger UI | `/swagger-ui.html` |
