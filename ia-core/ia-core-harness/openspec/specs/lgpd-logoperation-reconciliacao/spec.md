# lgpd-logoperation-reconciliacao Specification

## Purpose

Definir o contrato de reconciliação entre auditoria genérica (`LogOperation`) e auditoria de conformidade LGPD (`LgpdAuditAccess`) por **composição de modelo + decorator de serviço**: agregados independentes correlacionados por `logOperationId`, porta `AuditSink` com sink genérico e decorator LGPD, enums separados por domínio — preservando integralmente o contrato público de `LogOperation`, `OperationEnum`, `LogOperationService`, DTOs e views.

**Adicional (v4):** Detecção de dados pessoais via anotações LGPD existentes (`@LgpdPersonalData`, `@LgpdLegalBasis`, `@LgpdConsentAnnotation`, `@LgpdErasable`, `@LgpdRetention`, `@LgpdDataSubjects`, `@LgpdInternationalTransfer`, `@LgpdAutomatedDecision`, `@LgpdConsentAnnotation`) em DTOs/Records de serviço (preferencialmente) ou entidades JPA (fallback), usada pelo `LgpdAuditHandler`/`LgpdAuditSinkDecorator` para determinar `personalDataProcessing=true` e mapear `operacao`/`legalBasis` para `LgpdAuditAccess`.

## Requirements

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

### Requirement: Consultas LGPD sobre o agregado próprio

O sistema SHALL disponibilizar em `LgpdAuditAccessRepository` as consultas por `userId`, por `operacao`, por período (`operationTimestamp`) e por `logOperationId`, resolvendo sobre atributos reais da entidade independente.

#### Scenario: Consulta por operação e correlação
- **WHEN** o serviço busca por `OperationType.EXPORT` ou por um `logOperationId` específico
- **THEN** a derived query resolve (`findByOperacao`, `findByLogOperationId`)
- **AND** a inicialização do Spring Data não falha por propriedade inexistente

### Requirement: Validação de conformidade na escrita LGPD

O sistema SHALL rejeitar registro LGPD sem `legalBasis` nem `operacao` (colunas `nullable = false` do agregado próprio), antes ou durante a persistência, sem criar linha genérica órfã correspondente quando a escrita for transacional única.

#### Scenario: Registro inválido rejeitado
- **WHEN** um tratamento pessoal é gravado sem base legal
- **THEN** a operação falha com erro de validação/constraint
- **AND** o decorator não reporta sucesso parcial silencioso

### Requirement: Nomes de tabela e schema padronizados

O sistema SHALL usar `SecurityModel.TABLE_PREFIX + "LGPD_AUDIT_ACCESS"` como `TABLE_NAME` e `SecurityModel.SCHEMA` como `SCHEMA_NAME` em `LgpdAuditAccess`, consistente com `LogOperation`; o typo histórico `LGBP_AUDIT_ACCESS` SHALL ser removido.

#### Scenario: Nome corrigido
- **WHEN** `LgpdAuditAccess.TABLE_NAME` é avaliado
- **THEN** é igual a `SecurityModel.TABLE_PREFIX + "LGPD_AUDIT_ACCESS"` (sem `LGBP`)

### Requirement: Typo `operataion` fora de escopo

A coluna física `operataion` de `LOG_OPERATION` SHALL permanecer inalterada por esta capability; sua correção ocorrerá em follow-up com `RENAME COLUMN` via Flyway e inventário de SQL/JPQL nativo.

#### Scenario: Nenhuma migration sobre a tabela genérica
- **WHEN** esta capability é entregue
- **THEN** `LOG_OPERATION` não foi alterada (schema ou dados)
- **AND** a única migration nova é aditiva (`CREATE TABLE LGPD_AUDIT_ACCESS`)

### Requirement: Invariantes preservadas

Esta capability SHALL NOT modificar `OperationEnum`, `PrivilegeOperation`, `PrivilegeType`, `LogOperationService`, `LogOperationMapper`, DTOs de log, `LogOperationRepository`, `LogOperationJpaRepositoryAdapter`, `LogOperationRepositoryPort`, `CrudSecuredBaseService`, `SaveSecuredBaseService`, `DeleteSecuredBaseService`, views de log ou `LgpdController`, nem converter `LgpdRetentionScheduler` para Quartz.

#### Scenario: Regressão zero na stack genérica
- **WHEN** as suítes existentes de `LogOperation*` são executadas
- **THEN** passam sem qualquer alteração prévia em seus arquivos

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

### Requirement: Estratégia DTOs-primeiro (D-07)

O sistema SHALL priorizar a aplicação de anotações LGPD em DTOs/Records de entrada/saída da camada de serviço (`ia-core-security-service-model`). Justificativa: desacopla domínio de conformidade, facilita versionamento de API, evita poluir entidades JPA.

#### Scenario: DTOs-primeiro
- **WHEN** o sistema aplica anotações LGPD
- **THEN** o sistema SHALL aplicar anotações LGPD em DTOs/Records de serviço (`ia-core-security-service-model`) como primeira opção

### Requirement: Entidades JPA como Fallback (D-07b)

O sistema SHALL aplicar anotações LGPD em entidades JPA **apenas** quando o dado pessoal não é exposto por DTO (ex.: `LgpdAuditAccess.operacao`, `LgpdAuditAccess.legalBasis`, `LgpdForgettablePayload.personalDataJson`, `LgpdConsent.personalData`). Manter anotações existentes em `LgpdConsent`.

#### Scenario: Entidades-fallback
- **WHEN** o dado pessoal não é exposto por DTO
- **THEN** o sistema SHALL aplicar anotações na entidade JPA correspondente

### Requirement: Mapeamento Campo → Anotação LGPD (Documental — D-08)

A change SHALL documentar o mapeamento completo (não implementa em código Java).

#### Scenario: Mapeamento Entidades JPA
- **WHEN** a change documenta o mapeamento para entidades JPA
- **THEN** a change SHALL documentar:
  - **Entidades JPA:** `User` (userName, userCode, password), `JwtToken` (value), `LgpdAuditAccess` (userId, operacao, legalBasis, dataAffected), `LgpdConsent` (dataSubjectId, personalData), `LgpdForgettablePayload` (personalDataJson), `LgpdSubjectKey` (dataSubjectId), `LogOperation` (userName, userCode, oldValue, newValue)

#### Scenario: Mapeamento DTOs
- **WHEN** a change documenta o mapeamento para DTOs
- **THEN** a change SHALL documentar:
  - **DTOs:** `LogOperationDTO`, `LogOperationDetailsDTO`, `ConsentRequestDTO`, `ConsentResponseDTO`, `ErasureRequestDTO`, `TransferRequestDTO`, `AccessRequestDTO`, `ConsentSearchRequestDTO`

#### Scenario: Anotações já existentes
- **WHEN** a change lista anotações já existentes
- **THEN** a change SHALL documentar: `LgpdConsent` já possui `@LgpdConsentAnnotation`, `@LgpdLegalBasis(CONSENT)`

### Requirement: Estratégia de Verificação (Pseudo-código)

O sistema SHALL verificar `personalDataProcessing` via reflexão em DTOs.

#### Scenario: Verificação via reflexão
- **WHEN** `personalDataProcessing` não está explícito no `AuditRecord`
- **THEN** o handler resolve a classe do DTO via `record.type()` → `resolveDtoClass()`
- **AND** percorre `dtoClass.getDeclaredFields()` verificando `field.isAnnotationPresent(LgpdPersonalData.class)`
- **AND** se qualquer campo anotado, define `personalDataProcessing=true` e mapeia `operacao`/`legalBasis`

#### Scenario: Pseudo-código de verificação
- **WHEN** o sistema implementa a verificação
- **THEN** o código segue o padrão:
```java
boolean personalDataProcessing = record.personalDataProcessing();

if (!personalDataProcessing) {
    Class<?> dtoClass = resolveDtoClass(record.type());
    personalDataProcessing = hasLgpdPersonalDataAnnotation(dtoClass);
}

if (personalDataProcessing) {
    LgpdAuditAccess lgpdRecord = buildLgpdRecord(record, genId);
    lgpdAuditAccessRepository.save(lgpdRecord);
}

boolean hasLgpdPersonalDataAnnotation(Class<?> dtoClass) {
    return Arrays.stream(dtoClass.getDeclaredFields())
        .anyMatch(f -> f.isAnnotationPresent(LgpdPersonalData.class));
}
```

### Requirement: Integração do LgpdAuditService ao fluxo de CRUD seguro (coexistência com LogOperationService)

O sistema SHALL fazer o `LgpdAuditService` participar do fluxo de CRUD seguro **sem substituir** o `LogOperationService`: a trilha técnica continua sendo gravada por `LogOperationService.log(AuditContext)` e o `LgpdAuditHandler` delega a `LgpdAuditService.log(AuditContext)` a gravação adicional do registro LGPD quando o dado envolvido for pessoal.

#### Scenario: Duas trilhas coexistem
- **WHEN** uma operação de CRUD seguro (save/delete) é executada sobre entidade com dado pessoal
- **THEN** `LogOperationHandler`/`LogOperationService` grava a trilha genérica em `LOG_OPERATION` e produz o `logOperationId`
- **AND** `LgpdAuditHandler` delega a `LgpdAuditService`, que grava adicionalmente `LgpdAuditAccess` com `logOperationId` apontando para o `LogOperation` correspondente

#### Scenario: Operação sem dado pessoal
- **WHEN** uma operação de CRUD seguro não trata dado pessoal (sem anotação `@LgpdPersonalData` no DTO/entidade envolvido)
- **THEN** somente `LogOperation` é gravado; nenhuma linha é criada em `LGPD_AUDIT_ACCESS`

### Requirement: Ponto único de escrita da trilha técnica no LogOperationService

O `LogOperationService` SHALL expor apenas o processamento a partir do `AuditContext` (`log(AuditContext)`), que serializa `oldValue`/`newValue` e persiste o `LogOperation`. O pipeline legado de listeners (`logBeforeSave`, `logAfterSave`, `logBeforeDelete`, `logAfterDelete`, `logInsert`, `logUpdate`, `logDelete`, `setUserDetails`, `setEvaluator`, `addOperationListener`, `LogOperationEnum` e constantes de parâmetros) SHALL NOT existir.

#### Scenario: Escrita via contexto
- **WHEN** o `LogOperationHandler` chama `log(AuditContext)` com a entidade auditada
- **THEN** um `LogOperationDTO` é montado com operação, tipo, `valueId`, `oldValue`/`newValue` em JSON e usuário do contexto
- **AND** é persistido pelo fluxo padrão do serviço, retornando o DTO salvo

#### Scenario: Pipeline legado ausente
- **WHEN** se procura por `logBeforeSave`, `logAfterSave`, `logBeforeDelete`, `logAfterDelete` ou `LogOperationEnum`
- **THEN** nenhuma declaração ou chamador existe no código

### Requirement: Cobertura de anotações LGPD nos DTOs de serviço

O sistema SHALL declarar as anotações LGPD (`@LgpdPersonalData`, `@LgpdLegalBasis`, `@LgpdConsentAnnotation`, `@LgpdErasable`, `@LgpdRetention`, `@LgpdDataSubjects`, `@LgpdInternationalTransfer`, `@LgpdAutomatedDecision`, `@LgpdDpo`) nos campos dos DTOs de serviço (`ia-core-*-service-model`) que expõem dados pessoais, e SHALL usar entidades JPA apenas como fallback quando o dado não for exposto por DTO.

#### Scenario: DTO de resposta com dado pessoal
- **WHEN** um DTO de resposta expõe um dado pessoal (ex.: `ConsentResponseDTO.personalData`)
- **THEN** o campo é anotado com `@LgpdPersonalData` (e `@LgpdLegalBasis`/demais anotações aplicáveis)
- **AND** `LgpdAnnotationScanner.scan(dtoClass)` detecta a anotação

#### Scenario: DTO de requisição ou filtro com dado pessoal
- **WHEN** um DTO de entrada ou de busca carrega dado pessoal (ex.: filtro por CPF)
- **THEN** o campo correspondente é anotado
- **AND** a consulta é tratada como acesso a dado pessoal pela auditoria

#### Scenario: Fallback em entidade JPA
- **WHEN** o dado pessoal não é exposto por nenhum DTO
- **THEN** a entidade JPA correspondente é anotada
- **AND** o motivo do fallback fica documentado no inventário

#### Scenario: Sem duplicidade DTO/entidade
- **WHEN** o DTO já expõe e anota o dado pessoal
- **THEN** a entidade JPA não repete a mesma anotação
- **AND** apenas um registro LGPD é gerado por tratamento

#### Scenario: Herança de DTO
- **WHEN** o campo anotado é declarado em uma superclasse do DTO
- **THEN** `LgpdAnnotationScanner` detecta a anotação percorrendo a hierarquia
