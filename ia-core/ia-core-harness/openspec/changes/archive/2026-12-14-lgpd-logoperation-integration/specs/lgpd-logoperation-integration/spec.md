# Spec Delta: lgpd-logoperation-integration

## Purpose

Implementar a integração real entre LGPD e LogOperation no fluxo de CRUD seguro por Chain of Responsibility (`AuditHandlerChain`), sucedendo a especificação arquivada em `2026-12-14-reconciliacao-lgpd-logoperation`. A trilha técnica genérica (`LogOperation`) e a trilha de conformidade LGPD (`LgpdAuditAccess`) coexistem, correlacionadas por `logOperationId`.

## ADDED Requirements

### Requirement: Cadeia de responsabilidade de auditoria no CRUD seguro

O sistema SHALL executar a auditoria pós-persistência do CRUD seguro por meio de `AuditHandlerChain.execute(AuditContext)`, com handlers sequenciais `LogOperationHandler` (trilha genérica) e `LgpdAuditHandler` diretamente (trilha LGPD), substituindo os métodos legados de log do `LogOperationService` pela cadeia.

#### Scenario: Save com dado pessoal grava duas trilhas correlacionadas
- **WHEN** `SaveSecuredBaseService.performSave()` persiste com sucesso uma entidade cujo DTO carrega anotações LGPD (`@LgpdPersonalData` ou `@LgpdLegalBasis`)
- **THEN** `LogOperationHandler` grava `LogOperation` e seta `context.logOperationId`
- **AND** o handler LGPD grava `LgpdAuditAccess` com `logOperationId` correspondente

#### Scenario: Handler genérico sempre continua a cadeia
- **WHEN** `LogOperationHandler.handle(context)` grava a trilha genérica
- **THEN** retorna `true` e a cadeia prossegue para o handler LGPD

### Requirement: ContextBuilder desacoplado do mecanismo de segurança

O sistema SHALL criar `AuditContext` exclusivamente via `config.getContextBuilder().newContext(dto, entityType, entityId, operation)`, com `userName`/`userCode` resolvidos pelo `ContextBuilder` a partir do principal autenticado, sem que `SaveSecuredBaseService`/`DeleteSecuredBaseService` conheçam Spring Security/JWT.

#### Scenario: Contexto pré-preenchido a partir do principal autenticado
- **WHEN** há um `UserDetails` autenticado no `SecurityContextHolder`
- **THEN** `ContextBuilder.resolveUserName()`/`resolveUserCode()` resolvem o usuário atual no contexto criado

#### Scenario: Sem autenticação usa usuário anônimo
- **WHEN** não há autenticação válida no contexto de segurança
- **THEN** `userName`/`userCode` são resolvidos como `anonymous`, sem falha da operação CRUD

### Requirement: Correlação LGPD×LogOperation por logOperationId

O sistema SHALL correlacionar `LgpdAuditAccess.logOperationId` com o `LogOperation` gravado pelo handler genérico da mesma operação CRUD, admitindo valor nulo para tratamentos LGPD avulsos sem CRUD correspondente.

#### Scenario: LgpdAuditAccess referencia o LogOperation da operação
- **WHEN** o handler LGPD executa depois do `LogOperationHandler`
- **THEN** o `logOperationId` do contexto é o id retornado pela persistência genérica (`LogOperationRepositoryPort.save`)

#### Scenario: Tratamento avulso sem log genérico
- **WHEN** um tratamento LGPD não nasce de um CRUD seguro
- **THEN** `logOperationId` permanece nulo, sem impedimento de persistência do registro LGPD

### Requirement: Integração save/delete via AuditHandlerChain

O sistema SHALL disparar `AuditHandlerChain` a partir de `SaveSecuredBaseService.performSave()` (operação `UPDATED`/`CREATED` conforme o fluxo) e de `DeleteSecuredBaseService.delete()` (operação `DELETED`), após a persistência bem-sucedida, com beans registrados em `CoreSecurityServiceConfiguration`.

#### Scenario: performSave executa a cadeia após persistir
- **WHEN** `performSave()` conclui a persistência e há `AuditHandlerChain` configurado
- **THEN** cria o contexto via `getContextBuilder().newContext(...)` e executa `auditHandlerChain.execute(context)`

#### Scenario: delete executa a cadeia após excluir
- **WHEN** `delete()` conclui a exclusão e há `AuditHandlerChain` configurado
- **THEN** cria o contexto via `getContextBuilder().newContext(...)` com `CrudOperationType.DELETED` e executa `auditHandlerChain.execute(context)`
