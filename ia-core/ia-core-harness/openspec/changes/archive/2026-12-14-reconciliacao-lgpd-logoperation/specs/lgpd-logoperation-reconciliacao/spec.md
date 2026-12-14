# Spec Delta (v5 — Desarquivamento + Incremento: Integração LGPD + LogOperation no fluxo de CRUD seguro): lgpd-logoperation-reconciliacao

## Purpose

Definir o contrato de reconciliação entre auditoria genérica (`LogOperation`) e auditoria de conformidade LGPD (`LgpdAuditAccess`) por **composição de modelo + decorator de serviço**: agregados independentes correlacionados por `logOperationId`, porta `AuditSink` com sink genérico e decorator LGPD, enums separados por domínio — preservando integralmente o contrato público de `LogOperation`, `OperationEnum`, `LogOperationService`, `CrudSecuredBaseService`, `SaveSecuredBaseService`, `DeleteSecuredBaseService`, DTOs e views.

**Adicional (v5):** Integração do `LgpdAuditService` ao fluxo de CRUD seguro do `ia-core-security` **sem substituir** o `LogOperationService` — os dois coexistem. Detecção de dados pessoais via anotações LGPD existentes (`@LgpdPersonalData`, `@LgpdLegalBasis`, `@LgpdConsentAnnotation`, `@LgpdErasable`, `@LgpdRetention`, `@LgpdDataSubjects`, `@LgpdInternationalTransfer`, `@LgpdAutomatedDecision`, `@LgpdConsentAnnotation`) em DTOs/Records de serviço (preferencialmente) ou entidades JPA (fallback), usada pelo `LgpdAuditHandler`/`LgpdAuditSinkDecorator` para determinar `personalDataProcessing=true` e mapear `operacao`/`legalBasis` para `LgpdAuditAccess`.

> Nota de reconciliação do arquivamento (2026-12-14): a v4 desta change já foi arquivada em 2026-12-10 e sincronizada em `openspec/specs/lgpd-logoperation-reconciliacao/spec.md`. Esta delta v5 lista apenas o requirement novo (`ADDED`) e os requirements com wording alterado na v5 (`MODIFIED`); os demais requirements permanecem inalterados na main spec e são omitidos para não duplicar o merge (`ADDED failed ... already exists`).

## ADDED Requirements

### Requirement: Integração do LgpdAuditService ao fluxo de CRUD seguro (coexistência com LogOperationService)

O sistema SHALL fazer o `LgpdAuditService` participar do fluxo de CRUD seguro (`CrudSecuredBaseService`, `SaveSecuredBaseService`, `DeleteSecuredBaseService`) **sem substituir** o `LogOperationService`. A trilha técnica genérica continua sendo gravada por `LogOperationService.logInsert/logUpdate/logDelete` (intocada); o registro de conformidade LGPD (`LgpdAuditAccess`) é gravado adicionalmente quando o dado envolvido for pessoal.

#### Scenario: Duas trilhas coexistem
- **WHEN** uma operação de CRUD seguro (save/delete) é executada sobre entidade com dado pessoal
- **THEN** `LogOperationService` grava a trilha genérica em `LOG_OPERATION` (via `CrudSecuredBaseService` inalterado)
- **AND** `LgpdAuditService`, via `AuditSink` decorado (`LgpdAuditSinkDecorator`), grava adicionalmente `LgpdAuditAccess` com `logOperationId` apontando para o `LogOperation` correspondente

#### Scenario: Operação sem dado pessoal
- **WHEN** uma operação de CRUD seguro não trata dado pessoal (sem anotação `@LgpdPersonalData` no DTO/entidade envolvido)
- **THEN** somente `LogOperation` é gravado; nenhuma linha é criada em `LGPD_AUDIT_ACCESS`

## MODIFIED Requirements

### Requirement: Agregados independentes correlacionados

O sistema SHALL modelar `LgpdAuditAccess` como entidade independente (`extends BaseEntity`, tabela própria `LGPD_AUDIT_ACCESS`), **sem** estender `LogOperation` e sem herança JPA entre elas. A correlação SHALL ocorrer por `logOperationId` nullable (FK lógica para o log genérico correspondente, quando existir).

#### Scenario: Registro LGPD sem dependência da pai
- **WHEN** um `LgpdAuditAccess` é persistido
- **THEN** nenhuma constraint da tabela `LOG_OPERATION` (ex.: `user_name`/`user_code` obrigatórios) é exigida dele
- **AND** sua PK é a de `BaseEntity`, independente da PK genérica

#### Scenario: Correlação quando há log genérico
- **WHEN** o tratamento LGPD corresponde a uma operação já registrada genericamente
- **THEN** `logOperationId` aponta para o registro em `LOG_OPERATION`
- **AND** tratamentos avulsos (ex.: exportação sem CRUD) têm `logOperationId` nulo, sem impedimento de persistência

#### Scenario: Stack genérica preservada
- **WHEN** qualquer consulta/serviço/view existente de `LogOperation` é usado
- **THEN** comportamento e contrato permanecem inalterados
- **AND** nenhum arquivo de `LogOperationService`, mapper, DTOs, `OperationEnum`, `CrudSecuredBaseService`, `SaveSecuredBaseService`, `DeleteSecuredBaseService` ou views de log é modificado por esta capability

### Requirement: Porta AuditSink com sink genérico e decorator LGPD

O sistema SHALL expor a porta `AuditSink.record(AuditRecord)` com implementação genérica `JdbcLogOperationAuditSink` (persiste `LogOperation` via repositório atual, comportamento idêntico ao atual) e decorator `LgpdAuditSinkDecorator` que delega sempre ao sink genérico e persiste adicionalmente o `LgpdAuditAccess` quando o registro é tratamento de dado pessoal.

#### Scenario: Escrita genérica pura
- **WHEN** um `AuditRecord` sem marcação de tratamento pessoal é gravado pelo sink genérico
- **THEN** existe uma linha equivalente à atual em `LOG_OPERATION`
- **AND** nenhuma linha é criada em `LGPD_AUDIT_ACCESS`

#### Scenario: Escrita dupla via decorator
- **WHEN** um `AuditRecord` de tratamento pessoal (com `operacao`, `legalBasis`) passa pelo decorator LGPD
- **THEN** o delegate persiste a trilha genérica e retorna seu id
- **AND** o decorator persiste o `LgpdAuditAccess` com esse `logOperationId`, `operacao`, `legalBasis`, `dataAffected`, `executionContext`, `sourceIp` e `operationTimestamp`

#### Scenario: Falha sinalizada, sem perda silenciosa
- **WHEN** a persistência LGPD falha após o delegate ter persistido
- **THEN** a falha é propagada/sinalizada (rollback na TX única do decorator)
- **AND** nenhum dos dois lados é dado como concluído silenciosamente

### Requirement: Invariantes preservadas

Esta capability SHALL NOT modificar `OperationEnum`, `PrivilegeOperation`, `PrivilegeType`, `LogOperationService`, `LogOperationMapper`, DTOs de log, `LogOperationRepository`, `LogOperationJpaRepositoryAdapter`, `LogOperationRepositoryPort`, `CrudSecuredBaseService`, `SaveSecuredBaseService`, `DeleteSecuredBaseService`, views de log ou `LgpdController`, nem converter `LgpdRetentionScheduler` para Quartz.

#### Scenario: Regressão zero na stack genérica
- **WHEN** as suítes existentes de `LogOperation*` são executadas
- **THEN** passam sem qualquer alteração prévia em seus arquivos
