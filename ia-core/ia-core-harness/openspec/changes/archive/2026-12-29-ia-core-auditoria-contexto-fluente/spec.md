# Spec: ContextBuilder fluente, builder novo por contexto e auditoria em handlers

## Objetivo

Registrar o comportamento resultante: os serviços seguros apenas montam `AuditContext` com `ContextBuilder` fluente (builder novo por contexto) e executam a `AuditHandlerChain`; a decisão de auditar e o conteúdo dos registros pertencem aos handlers. Em leituras, a cadeia executa duas vezes (trilha técnica `LogOperation` com payload e conformidade LGPD sem payload).

## Contrato Resultante

### `ContextBuilder` / `DefaultContextBuilder`

- `ContextBuilder.create()` retorna um builder fluente genérico `<D extends Serializable>` sem configuração.
- `copy()` retorna um builder novo e limpo (sem estado de construção) preservando a configuração do builder de origem, incluindo o `UserDetailsConsumer`.
- Métodos encadeáveis: `oldValue(D)`, `newValue(D)`, `entityType(String)`, `entityId(Long)`, `operation(OperationType)`, `legalBasis(String)`, `executionContext(String)`, `sourceIp(String)`, `build()`.
- `setUserDetails(UserDetailsConsumer)` registra o resolvedor de detalhes do usuário; `hasPersonalDataAnnotations(Object)` delega a `LgpdAnnotationScanner`.
- `build()` sempre retorna um `AuditContext<D>` preenchido: copia os valores definidos, define `entityType` (informado, ou `getSimpleName()` do valor de referência, ou `"Unknown"`), `timestamp` atual, popula `userDetails` via `UserDetailsConsumer` e deriva `userName`/`userCode` do mapa. Sem consumidor, `userName`/`userCode` ficam nulos.
- Não existem `newContext(...)`, `resolveUserName()`, `resolveUserCode()`, `readScope`, `affectedIds` nem `dataAffected` no builder ou no `AuditContext`.
- `build()` não aplica guardas de domínio: anotações LGPD, tipo desconhecido, exclusões e deduplicação NÃO são decididos pelo builder.

### `AuditContext`

- Carrega `oldValue`, `newValue`, `entityType`, `entityId`, `operationType`, `userName`, `userCode`, `userDetails`, `logOperationId`, `legalBasis`, `executionContext`, `sourceIp`, `timestamp` e flags `personalDataProcessing`/`lgpdProcessed`.
- `resolveAuditClass()` resolve `newValue`, depois `oldValue`, depois `entityType` como canonical name (com fallback para classes aninhadas e cache); tipo desconhecido retorna `null`.

### Serviços seguros

- `BaseSecuredService` expõe `getAuditHandlerChain()`, `getContextBuilder()` (protótipo configurado), `newContextBuilder()` (novo builder via `copy()`, ou `create()` sem configuração) e `audit(AuditContext<?>)`.
- `audit(context)` executa a cadeia e, em caso de `RuntimeException`, registra o erro em log e permite que a operação continue; `context == null` é ignorado.
- `FindSecuredBaseService`, `ListSecuredBaseService`, `SaveSecuredBaseService` e `DeleteSecuredBaseService` não contêm guardas de anotação LGPD, `ReadAuditScope`, `isExcludedReadType`, formatação de ids/tipos afetados nem deduplicação.
- Save/Update/Delete constroem um contexto com builder novo, `operation` correspondente, `entityType` = canonical name do DTO, `entityId`, `oldValue`/`newValue` e `executionContext = getFunctionalityTypeName()`, e executam a cadeia.
- `find` executa a cadeia duas vezes com builders novos:
  1. contexto técnico com `newValue = dto`, `entityType = canonical name do DTO`, `entityId = id`, `operation = READ`;
  2. contexto LGPD com `newValue = null`, `oldValue = null`, mesmo `entityType`, mesmo `entityId`, `operation = READ` e `logOperationId` propagado do contexto técnico.
- `findAll` executa a cadeia duas vezes com builders novos:
  1. contexto técnico com `newValue = página`, `entityType = canonical name do DTO da página`, `operation = READ`;
  2. contexto LGPD com `newValue = null`, mesmo `entityType`, `operation = READ` e `logOperationId` propagado.
  O DTO da página é obtido do primeiro item ou, em página vazia, do argumento genérico do DTO do serviço; se não resolvível, usa-se a classe da página.
- `find` sem resultado e `findAll` com página nula não executam a cadeia.

### Handlers

- `LogOperationReadHandler`/`LogOperationListHandler`: processam `READ` quando a classe resolvida é `DTO`/`Page`, respectivamente; gravam `LogOperation` via `logRead` somente quando `newValue != null`; com `newValue == null` retornam sem gravar e a cadeia continua.
- `LgpdAuditReadHandler`: processa apenas `READ` com `newValue == null`; constrói o registro LGPD e persiste via `LgpdReadAuditService.logRead` (`REQUIRES_NEW`).
- `LgpdAuditSaveHandler`: processa apenas operações que não são `READ`.
- `AbstractLgpdAuditHandler.buildRecord(context)`: aplica a guarda de anotações LGPD (sem anotações, retorna `null` e nada é persistido), infere `legalBasis` da anotação (default `LEGITIMATE_INTEREST`), define `dataAffected = context.getEntityType()` (fallback `auditClass.getSimpleName()`), `executionContext = context.getExecutionContext()` (fallback `CrudSecuredBaseService`), `userId = userCode ou código do mapa userDetails`, `operationTimestamp = timestamp ou now` e preserva `logOperationId`.
- Leituras de DTO não anotado: o contexto LGPD executa a cadeia mas o handler retorna sem persistir; o contexto técnico grava `LogOperation` normalmente.
- Falha na auditoria não altera o resultado da leitura nem da escrita (modo LOG).

## Rastreabilidade AIUP

- UC: `docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md`
- RN: `docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md`
- TC: `docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md`
- UC: `docs/use_cases/UC-111-Auditar-Leituras-LogOperation.md`
- RN: `docs/business-rules/RN-LOGOP-READ-001.md`
- RN: `docs/business-rules/RN-READ-AUDIT-EXIBICAO-Exibicao-Leituras-Auditoria.md`
- TC: `docs/test_cases/TC-LOGOP-READ-001.md`

## Referências

- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/ContextBuilder.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/DefaultContextBuilder.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/AuditContext.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/BaseSecuredService.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/FindSecuredBaseService.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/ListSecuredBaseService.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/SaveSecuredBaseService.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/DeleteSecuredBaseService.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/AbstractLgpdAuditHandler.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/LgpdAuditReadHandler.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/LgpdAuditSaveHandler.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/LogOperationReadHandler.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/LogOperationListHandler.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/LgpdReadAuditService.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/AuditHandlerChain.java`
