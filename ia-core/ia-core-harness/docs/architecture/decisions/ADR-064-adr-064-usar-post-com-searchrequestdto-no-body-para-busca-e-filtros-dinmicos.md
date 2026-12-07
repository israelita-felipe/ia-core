---
adr: ADR-064
title: adr-064:-usar-post-com-searchrequestdto-no-body-para-busca-e-filtros-dinâmicos
status: Aceito
deciders: Equipe de Arquitetura
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-064
title: "ADR-064: Usar POST com SearchRequestDTO no Body para Busca e Filtros Dinâmicos"
status: Aceito
deciders: Equipe de Arquitetura
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-064: Usar POST com SearchRequestDTO no Body para Busca e Filtros Dinâmicos

## Status

✅ Aceito

## Contexto

A documentação oficial de design de APIs REST recomenda `GET` para operações de busca e leitura, por serem seguras e idempotentes. Entretanto, no contexto do `ia-core` e dos projetos baseados nele, os endpoints de busca e filtros dinâmicos recebem um `SearchRequestDTO` no corpo da requisição (`@RequestBody`), utilizando `POST` ao invés de `GET`.

Essa particularidade precisa ser documentada explicitamente para:
- Justificar a divergência em relação à convenção GET-para-busca;
- Garantir que novos controladores sigam o mesmo padrão;
- Fornecer base normativa para a decisão.

## Decisão

Usar `POST` com `SearchRequestDTO` no corpo da requisição para endpoints de busca, filtragem e paginação dinâmica no `ia-core`.

Especificamente:
- Endpoints de busca paginada MUST usar `@PostMapping` com `@RequestBody SearchRequestDTO`.
- O path do endpoint DEVE usar `/all` ou `/search` conforme o contrato de `ListBaseController`.
- `GET` com query parameters NÃO DEVE ser usado para buscas complexas com múltiplos filtros, ordenação e paginação no mesmo endpoint.

## Detalhes

### Por que POST ao invés de GET?

A RFC 9110 — HTTP Semantics, Seção 9.3.6, estabelece:

> "A payload within a GET request message has no defined semantics; sending a payload body on a GET request might cause some existing implementations to reject the request."

Portanto, enviar um corpo de requisição estruturado em `GET` é semanticamente indefinido e pode ser rejeitado por proxies, gateways ou clientes HTTP.

Além disso, buscas complexas com múltiplos filtros, ordenação dinâmica e paginação frequentemente excedem os limites de URL de navegadores e servidores. O uso de `POST` com body JSON resolve essas limitações de forma padronizada.

### Implementação no ListBaseController

```java
@PostMapping("/all")
default ResponseEntity<Page<D>> findAll(@Valid @RequestBody SearchRequestDTO request,
                                        HttpServletRequest httpRequest) {
    Page<D> page = ((ListBaseService<?, D>) getService()).findAll(request);
    return ResponseEntity.status(HttpStatus.OK).body(page);
}
```

### SearchRequestDTO no Body

```json
{
  "page": 0,
  "size": 20,
  "sorts": [
    { "field": "dataEvento", "direction": "DESC" }
  ],
  "filters": [
    { "field": "nome", "operator": "LIKE", "value": "%culto%" },
    { "field": "status", "operator": "EQUAL", "value": "AGENDADO" },
    { "field": "dataEvento", "operator": "GREATER_THAN_OR_EQUAL_TO", "value": "2024-01-01" }
  ],
  "disjunction": false
}
```

### Quando GET ainda é apropriado

`GET` com query parameters permanece adequado para buscas simples com um ou dois parâmetros fixos, quando:
- Os parâmetros são conhecidos e limitados;
- Não há risco de exceder limites de URL;
- A operação é puramente de leitura e não requer body estruturado.

Exemplos no projeto:
- `GET /api/evento/calendar?startDate=...&endDate=...`
- `GET /api/escala/periodo?inicio=...&fim=...`

Esses casos são exceções pontuais, não a regra para busca dinâmica.

## Consequências

### Positivas

- ✅ Conformidade com RFC 9110, que desaconselha body em GET.
- ✅ Suporte a critérios de busca complexos sem limitação de URL.
- ✅ Validação estruturada via Jakarta Validation (`@Valid @RequestBody`).
- ✅ Documentação OpenAPI/Swagger clara com schema do SearchRequestDTO.
- ✅ Padronização em todos os módulos que usam `ListBaseController`.
- ✅ Facilita evolução dos critérios de busca sem quebra de contratos de query string.

### Negativas

- ❌ Desvio da convenção visual GET-para-busca, o que pode gerar questionamentos em revisões de API.
- ❌ Caches HTTP convencionais não armazenam automaticamente respostas de POST (embora o endpoint possa ser explicitamente cacheado via headers).
- ❌ Ferramentas de teste/simulação podem precisar de configuração adicional para POST com body.

## Confirmação de Implementação

- Todos os controladores que estendem `ListBaseController` MUST usar `POST /all` ou `POST /search`.
- O `SearchRequestDTO` DEVE ser recebido via `@RequestBody`.
- Endpoints com `@GetMapping` para busca NÃO DEVE receber `SearchRequestDTO` completo no body.
- Testes de integração DEVEM verificar o método HTTP correto para cada endpoint de busca.

## Referências

1. **RFC 9110 — HTTP Semantics, Seção 9.3.6 (POST)**
   - URL: https://www.rfc-editor.org/rfc/rfc9110
   - Estabelece que GET com payload não tem semântica definida e pode ser rejeitado.

2. **RFC 9110 — HTTP Semantics, Seção 9.3.3 (GET)**
   - URL: https://www.rfc-editor.org/rfc/rfc9110
   - Define GET como método seguro e idempotente, mas sem suporte a body estruturado.

3. **RFC 9110 — HTTP Semantics, Seção 9.3.6 (POST)**
   - URL: https://www.rfc-editor.org/rfc/rfc9110
   - Define POST como apropriado para processar uma representação no corpo da requisição.

4. **Google Cloud API Design Guide — Pagination and Filters**
   - URL: https://cloud.google.com/apis/design/design_patterns#list_standard_methods
   - Recomenda POST para busca quando os filtros são complexos ou excedem limites de URL.

5. **JSON:API — Fetching Data and Filtering**
   - URL: https://jsonapi.org/format/#fetching-filtering
   - Reconhece POST como alternativa para consultas complexas que não cabem em query parameters.

6. **ADR-009 — Paginação com ListBaseController e SearchRequestDTO**
   - Arquivo: [`009-pagination-with-listbasecontroller.md`](009-pagination-with-listbasecontroller.md)
   - Define o padrão de paginação e filtros com SearchRequestDTO.

7. **ADR-051 — Usar Semântica HTTP RFC 9110 para APIs REST**
   - Arquivo: [`051-use-http-semantics-rfc9110.md`](051-use-http-semantics-rfc9110.md)
   - Define a semântica HTTP como referência para APIs REST do ia-core.

## Data

2026-08-05

## Revisores

- Team Lead
- Architect
- Senior Developers
