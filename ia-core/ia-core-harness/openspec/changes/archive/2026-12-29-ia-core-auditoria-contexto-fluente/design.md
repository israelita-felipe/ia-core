# Design: ContextBuilder fluente, builder novo por contexto e fluxo de leitura em dois contextos

## Visão Geral

`ContextBuilder` é uma interface fluente genérica que apenas **monta** um `AuditContext`:

```java
ContextBuilder<Serializable> builder = ContextBuilder.create();
AuditContext<Serializable> ctx = builder
    .oldValue(null)
    .newValue(dto)
    .entityType(dto.getClass().getCanonicalName())
    .entityId(id)
    .operation(OperationEnum.READ)
    .executionContext(getFunctionalityTypeName())
    .build();
```

A decisão de auditar (anotações LGPD, tipo resolvível, presença de payload, operação) pertence aos handlers da `AuditHandlerChain`, não ao builder nem aos serviços.

### Ciclo de vida do builder

O `DefaultContextBuilder` acumula estado entre chamadas fluent até `build()` e não é thread-safe. Para evitar vazamento entre operações:

- A configuração Spring (`CoreSecurityServiceConfiguration.contextBuilder()`) fornece um **protótipo** configurado com o `UserDetailsConsumer` do mecanismo de autenticação.
- Cada contexto é construído por um **builder novo** obtido via `BaseSecuredService.newContextBuilder()` → `configured.copy()`; sem configuração, `ContextBuilder.create()`.
- `copy()` cria uma instância limpa, sem valores de construção, preservando o `UserDetailsConsumer`.

### `ContextBuilder` e `DefaultContextBuilder`

- Interface: `create()`, `copy()`, `oldValue`, `newValue`, `entityType`, `entityId`, `operation`, `legalBasis`, `executionContext`, `sourceIp`, `build()`, `setUserDetails(UserDetailsConsumer)`, `hasPersonalDataAnnotations(Object)`.
- `build()`: preenche o `AuditContext` (valores, `entityType` ou `getSimpleName()`/`Unknown`, `entityId`, `operationType`, `timestamp = now`), popula `userDetails` via `UserDetailsConsumer` e deriva `userName`/`userCode` do mapa. Sem consumidor, ambos ficam nulos. Não aplica guardas, exclusões, deduplicação nem transação.
- Não existem `resolveUserName()`/`resolveUserCode()` nem fallback em `SecurityContextHolder`.

### `AuditContext`

- Campos: valores `oldValue`/`newValue`, `entityType`, `entityId`, `operationType`, `userName`, `userCode`, `userDetails`, `logOperationId`, `legalBasis`, `executionContext`, `sourceIp`, `timestamp`, flags `personalDataProcessing`/`lgpdProcessed`.
- `resolveAuditClass()` resolve `newValue`, depois `oldValue`, depois `entityType` (canonical name via `Class.forName` com fallback de classe aninhada e cache); tipo desconhecido retorna `null` e gera um único WARN.
- Não possui `readScope`, `affectedIds` ou `dataAffected`.

### Serviços seguros

`BaseSecuredService` expõe:

- `getContextBuilder()`: protótipo configurado injetado.
- `newContextBuilder()`: `getContextBuilder().copy()` (ou `ContextBuilder.create()` se nulo).
- `audit(AuditContext<?>)`: executa `getAuditHandlerChain().execute(context)` e, em caso de `RuntimeException`, registra log de erro e deixa a operação prosseguir (failure-mode LOG).

Cada serviço:

- **Save/Update/Delete**: cria um builder novo por operação, com `entityType` = canonical name do DTO, `entityId`, `oldValue`/`newValue` conforme a semântica CRUD, `executionContext = getFunctionalityTypeName()` e `operation` correspondente; chama `audit(...)` uma vez.
- **Find**: cria dois contextos com builders novos:
  1. técnico: `newValue = dto`, `entityType = dto.getClass().getCanonicalName()`, `entityId = id`, `operation = READ`, `executionContext = getFunctionalityTypeName()`; executa a cadeia e obtém `logOperationId` (quando gravado);
  2. LGPD: `newValue = null`, `oldValue = null`, `entityType = canonical name do DTO`, `entityId = id`, `operation = READ`, `executionContext = getFunctionalityTypeName()`; recebe `logOperationId` do contexto técnico e executa a cadeia.
- **FindAll**: mesmo par de contextos, com `newValue = página` no contexto técnico e `entityType` = canonical name do DTO da página (primeiro item; em página vazia, argumento genérico `D` do serviço via `GenericTypeResolver`, com fallback para a classe da página).

Nenhum serviço contém `ReadAuditScope`, `isExcludedReadType`, formatação de `dataAffected`, guarda de anotação LGPD ou deduplicação.

### Handlers

| Handler | `supports` | Efeito |
|---------|------------|--------|
| `LogOperationSaveHandler` | operação INSERT/CREATE/CREATED/UPDATE/UPDATED | grava `LogOperation` com payload; ignora referência nula |
| `LogOperationDeleteHandler` | operação DELETE/DELETED | grava com `oldValue`; ignora `oldValue` nulo |
| `LogOperationReadHandler` | `READ` e classe resolvida é `DTO` | grava `logRead` quando `newValue != null`; `newValue == null` retorna sem gravar |
| `LogOperationListHandler` | `READ` e classe resolvida é `Page` | grava `logRead` quando `newValue != null`; `newValue == null` retorna sem gravar |
| `LgpdAuditSaveHandler` | `!isRead` | constrói registro LGPD e persiste na transação da escrita |
| `LgpdAuditReadHandler` | `READ` e `newValue == null` | constrói registro LGPD e persiste via `LgpdReadAuditService.logRead` (`REQUIRES_NEW`) |

`AbstractLgpdAuditHandler.buildRecord(context)`:

- Resolve a classe auditável e aplica a guarda de anotações LGPD: sem `@LgpdPersonalData`/`@LgpdLegalBasis`, retorna `null` (nada é gravado).
- `legalBasis`: valor do contexto ou inferido da anotação (`LEGITIMATE_INTEREST` como default).
- `dataAffected`: `context.getEntityType()`; se vazio, `auditClass.getSimpleName()`.
- `executionContext`: valor do contexto; se vazio, `CrudSecuredBaseService`.
- `userId`: `context.getUserCode()`; se vazio, código do mapa `userDetails` (`UserDetailsKeys.USER_CODE_PARAMETER`).
- `operationTimestamp`: `context.getTimestamp()` ou `now`.
- `logOperationId`: preservado para correlação com a trilha técnica.

### Fluxo de leitura (READ)

```
find/findAll
  ├─ contexto técnico (newValue = dto/page) ──► chain
  │     LogOperationRead/ListHandler grava READ e seta logOperationId
  │     LgpdAuditReadHandler não se aplica (newValue != null)
  │
  └─ contexto LGPD (newValue = null, entityType = canonical DTO) ──► chain
        LogOperation handlers não gravam (sem payload)
        LgpdAuditReadHandler: guarda de anotações → logRead (REQUIRES_NEW), grava logOperationId correlacionado
```

- DTO não anotado: o contexto LGPD executa a cadeia, mas o handler retorna sem persistir; a trilha técnica é gravada normalmente.
- `find` sem resultado e `findAll` com página nula não auditam; `findAll` com página vazia usa o tipo genérico do DTO do serviço para o contexto LGPD.
- Qualquer falha na execução da cadeia é capturada por `BaseSecuredService.audit` (log de erro) e o resultado da leitura é preservado.

### Captura de IP (`sourceIp`)

`sourceIp` não é resolvido no módulo service. O builder aceita `.sourceIp(String)` opcional; a resolução via `RequestContextHolder` fica no módulo de entrada (ex.: REST), fora do escopo desta change.

## Mudanças por Arquivo

- `ContextBuilder.java`: interface fluente com `create()`/`copy()`; removidos `newContext`, `resolveUserName`, `resolveUserCode`, `readScope`, `dataAffected`, `affectedIds`.
- `DefaultContextBuilder.java`: implementação sem guardas; `copy()` limpa estado e preserva consumer; `build()` resolve usuário apenas pelo consumer.
- `AuditContext.java`: sem `readScope`/`affectedIds`/`dataAffected`; `resolveAuditClass()` com cache e fallback de classe aninhada.
- `BaseSecuredService.java`: `getContextBuilder()`, `newContextBuilder()`, `audit(context)`.
- `FindSecuredBaseService.java` / `ListSecuredBaseService.java`: dois contextos por leitura com builders novos; `resolveAuditDtoClass(page)` para página vazia; sem guardas/deduplicação.
- `SaveSecuredBaseService.java` / `DeleteSecuredBaseService.java`: builders novos por operação.
- `LogOperationReadHandler.java` / `LogOperationListHandler.java`: `supports` seguro para `resolveAuditClass() == null`; `buildLogOperation` retorna `null` sem `newValue`.
- `AbstractLgpdAuditHandler.java` / `LgpdAuditReadHandler.java` / `LgpdAuditSaveHandler.java`: guarda LGPD na construção do registro; `LgpdAuditReadHandler.supports` exige `newValue == null`.
- `ReadAuditScope.java` e `ReadAuditScopeTest.java`: removidos.
- `CoreSecurityServiceConfiguration.java`: `ContextBuilder` bean permanece como protótipo configurado; cada serviço copia via `newContextBuilder()`.
- Testes: `SecuredBaseServiceReadAuditTest`, `LgpdReadAuditIntegrationTest`, `LgpdAuditServiceTest`, `LgpdAuditServiceReadTest`, `LgpdAuditSaveHandlerTest`, `DefaultContextBuilderTest`, `ContextBuilderDefaultsTest`, `CoreSecurityServiceConfigurationTest` alinhados.
