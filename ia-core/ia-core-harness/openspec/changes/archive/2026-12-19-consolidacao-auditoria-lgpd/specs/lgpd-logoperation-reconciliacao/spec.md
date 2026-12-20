# Spec Delta: Consolidação da auditoria LGPD na cadeia de handlers

## REMOVED Requirements

### Requirement: Porta AuditSink com sink genérico e decorator LGPD

**Reason**: A escrita de auditoria foi consolidada na cadeia de handlers (`LgpdAuditHandler` → `LgpdAuditService`), que correlaciona a trilha técnica (`LogOperation`) e a conformidade LGPD (`LgpdAuditAccess`) pelo `logOperationId`. A porta `AuditSink`/`AuditRecord` e o decorator LGPD não têm mais consumidores.

**Migration**: Use `LgpdAuditService.log(AuditContext)` (acionado pelo `LgpdAuditHandler` na cadeia). Não há mais sink genérico separado; escritas avulsas devem montar um `AuditContext` e chamar o serviço.

## MODIFIED Requirements

### Requirement: Enums separados por domínio

O sistema SHALL manter `OperationEnum` (genérico, CREATE/READ/UPDATE/DELETE) apenas em `LogOperation` e `OperationType` (CREATE/READ/UPDATE/DELETE/EXPORT/ANONYMIZE) apenas em `LgpdAuditAccess`. O mapeamento entre a operação do contexto (`com.ia.core.model.operation.OperationType`) e o domínio LGPD SHALL ser feito por `LgpdAuditService.mapOperationType(...)`, sem tipo intermediário de escrita.

#### Scenario: Operação exclusiva LGPD
- **WHEN** uma operação `EXPORT` ou `ANONYMIZE` é registrada
- **THEN** é válida como `LgpdAuditAccess.operacao` (`@Enumerated(EnumType.STRING)`)
- **AND** `LogOperation.operation` permanece restrito a `OperationEnum`, sem novos valores

#### Scenario: Sem ambiguidade de acessores no ROPA
- **WHEN** o relatório ROPA é gerado a partir de `LgpdAuditAccess`
- **THEN** usa `getOperacao()` (enum LGPD)
- **AND** nenhum código LGPD depende de `getOperation()` herdado

### Requirement: Detecção de dados pessoais via anotação (v4)

O sistema SHALL determinar `personalDataProcessing=true` para um `AuditContext` quando o valor auditado (`newValue` ou, em exclusão, `oldValue`) corresponder a um tipo que carregue `@LgpdPersonalData` ou `@LgpdLegalBasis` em pelo menos um campo, via `LgpdAnnotationScanner`. O flag explícito antes carregado por `AuditRecord` deixa de existir com a remoção da porta.

#### Scenario: Flag explícita
- **WHEN** o contexto traz `operacao` LGPD e `legalBasis` explícitas
- **THEN** `LgpdAuditService` persiste `LgpdAuditAccess` com o `logOperationId` do contexto
- **AND** não infere base legal nem operação

#### Scenario: Detecção via anotação LGPD (v4)
- **WHEN** o valor auditado de um `AuditContext` corresponde a um tipo de DTO que carrega `@LgpdPersonalData` em algum campo
- **THEN** `LgpdAuditService.log(AuditContext)` detecta via `LgpdAnnotationScanner` e trata como `personalDataProcessing=true`
- **AND** mapeia `operacao` (LGPD) e `legalBasis` do contexto (ou da anotação) para `LgpdAuditAccessDTO`

#### Scenario: Anotações LGPD suportadas (v4)
- **WHEN** o sistema processa um registro de auditoria
- **THEN** o sistema SHALL reconhecer as seguintes anotações LGPD existentes em `com.ia.core.security.model.lgpd.annotations`:
  - `@LgpdPersonalData` — marca campo como dado pessoal (com categoria, storage, pseudonymized)
  - `@LgpdLegalBasis` — define base legal Art. 7º LGPD (com suporte a categoria especial Art. 11)
  - `@LgpdConsentAnnotation` — registra consentimento Art. 7º inc. I (purpose, version, granular, revocable)
  - `@LgpdErasable` — marca dado como eliminável Art. 18 inc. IV (strategy: FORGETTABLE/CRYPTO_SHRED/DIRECT)
  - `@LgpdRetention` — política de retenção Art. 15 (period, strategy: DELETE/ANONYMIZE/BLOCK/CRYPTO_SHRED)
  - `@LgpdDataSubjects` — categorias de titulares (CUSTOMER, EMPLOYEE, SUPPLIER, etc.)
  - `@LgpdInternationalTransfer` — transferência internacional Art. 33 (destinationCountry, hypothesis, safeguards)
  - `@LgpdAutomatedDecision` — decisão automatizada Art. 20 (description, criteria, affectsInterests)

#### Scenario: Estratégia DTOs-primeiro (Preferido)
- **WHEN** detecção via anotação é usada
- **THEN** prioriza anotações em DTOs/Records de serviço (`ia-core-security-service-model`)
- **AND** entidades JPA recebem anotações apenas como **fallback** quando o dado pessoal não é exposto por DTO

#### Scenario: Detecção via reflexão (LgpdAuditHandler / LgpdAuditSinkDecorator)
- **WHEN** `personalDataProcessing` não está explícito no contexto
- **THEN** o serviço resolve a classe do valor auditado (`newValue` ou `oldValue`)
- **AND** verifica campos anotados com `@LgpdPersonalData`/`@LgpdLegalBasis` via `LgpdAnnotationScanner`
- **AND** se qualquer campo anotado, define `personalDataProcessing=true` e mapeia `operacao`/`legalBasis`
- **AND** o `LgpdAuditSinkDecorator` citado no nome histórico não existe mais; a verificação está em `LgpdAuditService`

### Requirement: Integração do LgpdAuditService ao fluxo de CRUD seguro (coexistência com LogOperationService)

O sistema SHALL fazer o `LgpdAuditService` participar do fluxo de CRUD seguro **sem substituir** o `LogOperationService`: a trilha técnica continua sendo gravada por `LogOperationService.log(AuditContext)` e o `LgpdAuditHandler` delega a `LgpdAuditService.log(AuditContext)` a gravação adicional do registro LGPD quando o dado envolvido for pessoal.

#### Scenario: Duas trilhas coexistem
- **WHEN** uma operação de CRUD seguro (save/delete) é executada sobre entidade com dado pessoal
- **THEN** `LogOperationHandler`/`LogOperationService` grava a trilha genérica em `LOG_OPERATION` e produz o `logOperationId`
- **AND** `LgpdAuditHandler` delega a `LgpdAuditService`, que grava adicionalmente `LgpdAuditAccess` com `logOperationId` apontando para o `LogOperation` correspondente

#### Scenario: Operação sem dado pessoal
- **WHEN** uma operação de CRUD seguro não trata dado pessoal (sem anotação `@LgpdPersonalData` no DTO/entidade envolvido)
- **THEN** somente `LogOperation` é gravado; nenhuma linha é criada em `LGPD_AUDIT_ACCESS`

## ADDED Requirements

### Requirement: Ponto único de escrita da trilha técnica no LogOperationService

O `LogOperationService` SHALL expor apenas o processamento a partir do `AuditContext` (`log(AuditContext)`), que serializa `oldValue`/`newValue` e persiste o `LogOperation`. O pipeline legado de listeners (`logBeforeSave`, `logAfterSave`, `logBeforeDelete`, `logAfterDelete`, `logInsert`, `logUpdate`, `logDelete`, `setUserDetails`, `setEvaluator`, `addOperationListener`, `LogOperationEnum` e constantes de parâmetros) SHALL NOT existir.

#### Scenario: Escrita via contexto
- **WHEN** o `LogOperationHandler` chama `log(AuditContext)` com a entidade auditada
- **THEN** um `LogOperationDTO` é montado com operação, tipo, `valueId`, `oldValue`/`newValue` em JSON e usuário do contexto
- **AND** é persistido pelo fluxo padrão do serviço, retornando o DTO salvo

#### Scenario: Pipeline legado ausente
- **WHEN** se procura por `logBeforeSave`, `logAfterSave`, `logBeforeDelete`, `logAfterDelete` ou `LogOperationEnum`
- **THEN** nenhuma declaração ou chamador existe no código
