# Proposal (v5 — Desarquivamento + Incremento: Integração LGPD + LogOperation no fluxo de CRUD seguro): Reconciliação LGPD com LogOperation

## Why

`LogOperation` (stack genérica de auditoria técnica de CRUDs seguros) e `LgpdAuditAccess` (registro de conformidade LGPD, Art. 37/ROPA) **não têm a mesma finalidade**:

- `LogOperation` = trilha técnica: quem criou/editou/excluiu qual registro, com payload JSON antes/depois (`oldValue/newValue`), disparada por listeners de `CrudSecuredBaseService` via `LogOperationService.logInsert/logUpdate/logDelete`. Operações: `CREATE/READ/UPDATE/DELETE` (`OperationEnum`).
- `LgpdAuditAccess` = trilha de conformidade: qual **tratamento de dado pessoal** ocorreu, sob qual **base legal**, contexto e IP. Operações incluem `EXPORT` e `ANONYMIZE`, inexistentes no enum genérico. Sem payload de CRUD.

É sobreposição parcial, não especialização (`is-a` falha). A implementação anterior tentou herança JPA (`LgpdAuditAccess extends LogOperation`, sem `@Inheritance` explícito) e quebrou em cinco pontos verificáveis no código (typo na tabela `LGBP_AUDIT_ACCESS`, `getOperation()` vs `getOperacao()`, derived query `findByOperation(OperationType)` inválida, campos `nullable=false` da pai nunca preenchidos, `user_id` redundante).

**Adicional:** a conformidade LGPD exige marcação de dados pessoais via anotações (`@LgpdPersonalData`, `@LgpdConsentAnnotation`, `@LgpdLegalBasis`, etc.). Atualmente, apenas `LgpdConsent` carrega anotações LGPD. Entidades como `User` e DTOs como `LogOperationDTO`, `LogOperationDetailsDTO`, `ConsentRequestDTO` não possuem marcação, dificultando a detecção automática de tratamento de dados pessoais pelo `LgpdAuditHandler`/`LgpdAuditSinkDecorator`.

## Integração no fluxo de CRUD seguro (problema)

`CrudSecuredBaseService` (e subclasses `SaveSecuredBaseService`, `DeleteSecuredBaseService`) chama `LogOperationService.logBeforeSave/logAfterSave/logBeforeDelete/logAfterDelete` diretamente, que dispara listeners `AFTER_PERSIST/AFTER_UPDATE/AFTER_DELETE` → `logInsert/logUpdate/logDelete` → grava `LogOperation`.

O `LgpdAuditService` já existe e consome a porta `AuditSink`, mas **não participa hoje desse fluxo de CRUD**. O objetivo desta change é fazer o `LgpdAuditService` participar do fluxo de CRUD seguro **sem substituir** o `LogOperationService` — os dois devem coexistir: a trilha técnica genérica continua sendo gravada por `LogOperationService` (intocada), e o registro de conformidade LGPD (`LgpdAuditAccess`) é gravado adicionalmente quando o dado envolvido for pessoal (detectado por anotações LGPD).

## What Changes

**Princípio:** desacoplar os dois agregados. `LogOperation` permanece intocada em contrato público; o LGPD ganha escrita coordenada pela porta `AuditSink` + decorador LGPD (`LgpdAuditSinkDecorator`). **Anotações LGPD** são aplicadas preferencialmente nos DTOs/Records de entrada/saída (camada de serviço) para desacoplar conformidade do modelo de domínio; entidades JPA recebem anotações apenas como fallback quando o dado pessoal só existe na persistência.

### Modelo (composição, não herança)
- `LgpdAuditAccess` estende `BaseEntity` diretamente (deixa de estender `LogOperation`), com `@Table` própria `LGPD_AUDIT_ACCESS` (typo `LGBP` corrigido).
- Correlação fraca 1:1 com o log genérico via `logOperationId` (FK lógica, nullable): nem todo tratamento LGPD nasce de um CRUD logado (ex.: exportação avulsa), e a retenção LGPD não deve apagar a trilha técnica.
- `operation`/`operacao`: enum LGPD (`OperationType`, coluna `operation`, `nullable=false`) vive só na filha. `OperationEnum` genérico permanece só no pai.
- Ator: `userId` permanece na filha (domínio LGPD); campos genéricos `userName/userCode` deixam de ser exigidos dela.

### Serviço (integração ao fluxo de CRUD sem substituir LogOperationService)
- Porta `AuditSink` (interface) com método único de escrita de `AuditRecord` (DTO interno de escrita, não entidade).
- `JdbcLogOperationAuditSink implements AuditSink`: implementação genérica sobre `LogOperationRepository` — comportamento idêntico ao `LogOperationService` atual para a trilha genérica.
- `LgpdAuditSinkDecorator implements AuditSink`: decora o sink genérico; delega sempre, e quando o registro é tratamento de dado pessoal (detectado via anotações LGPD no DTO/entidade) persiste também o `LgpdAuditAccess` via `LgpdAuditAccessRepository`, com `logOperationId` = id retornado pelo delegate.
- `LgpdAuditService` depende de `AuditSink` (bean decorado) para suas escritas de conformidade; consultas/ROPA inalteradas em assinatura pública.
- Coexistência: `CrudSecuredBaseService` continua chamando `LogOperationService` para a trilha genérica; o `LgpdAuditService` participa via `AuditSink` decorado quando houver tratamento de dado pessoal. Nenhum arquivo `.java` do projeto é modificado nesta change — a integração é especificada, não implementada em código Java nesta fase.

### Anotações LGPD (detecção de dados pessoais)
- **Prioridade 1 (DTOs/Records de serviço):** aplicar anotações LGPD (`@LgpdPersonalData`, `@LgpdLegalBasis`, `@LgpdConsentAnnotation`, `@LgpdErasable`, `@LgpdRetention`, `@LgpdDataSubjects`, `@LgpdInternationalTransfer`, `@LgpdAutomatedDecision`) nos DTOs/Records de entrada/saída da camada de serviço (`ia-core-security-service-model`), preferencialmente em campos que representam dados pessoais expostos via API.
- **Prioridade 2 (Entidades JPA — fallback):** apenas quando o dado pessoal crítico **não é exposto por DTO** (ex.: `LgpdAuditAccess.operacao`, `LgpdAuditAccess.legalBasis`, `LgpdForgettablePayload.personalDataJson`, `LgpdConsent.personalData`). Manter anotações existentes em `LgpdConsent` (`@LgpdConsentAnnotation`, `@LgpdLegalBasis`).
- `LgpdAuditHandler`/`LgpdAuditSinkDecorator` usam reflexão nas anotações dos DTOs para decidir se o registro é `personalDataProcessing=true` e qual `LgpdAuditAccess.OperationType` mapear.

## Capabilities

### New Capabilities
- `security/lgpd-logoperation-reconciliacao`: contrato de reconciliação por composição + decorator — modelo LGPD independente correlacionado por `logOperationId`, porta `AuditSink` com implementação genérica e decorator LGPD, enums separados por domínio, persistência LGPD sem tocar a stack genérica.
- `security/lgpd-annotations-mapping`: mapeamento de campos de entidade/DTO → anotação LGPD existente, estratégia DTOs-primeiro/entidades-fallback, detecção automática de `personalDataProcessing` via reflexão em DTOs de serviço.

### Modified Capabilities
- (nenhum requirement existente de `ia-core-security-*` é alterado)

## Impact
- **Código afetado (especificado, não implementado em Java nesta change):** `ia-core-security-model/.../lgpd/LgpdAuditAccess.java` (desacoplar da pai), novo `AuditSink` + `AuditRecord` (service, pacote `.../log/operation/` ou `.../lgpd/`), `JdbcLogOperationAuditSink` (adaptador sobre repositório atual), `LgpdAuditSinkDecorator`, `LgpdAuditService`, `LgpdAuditAccessRepository` (derived query `findByOperacao`), Flyway aditivo (`LGPD_AUDIT_ACCESS`).
- **Não afetado:** `LogOperation`, `OperationEnum`, `LogOperationService`, `CrudSecuredBaseService`, `SaveSecuredBaseService`, `DeleteSecuredBaseService`, DTOs, mappers, views — nenhum arquivo `.java` do projeto é modificado por esta change.
- **Banco de dados:** criação de `LGPD_AUDIT_ACCESS` independente (sem JOIN de herança); nenhuma alteração em `LOG_OPERATION`.
- **Risco residual:** baixo — remoção da herança elimina os cinco pontos de quebra por construção; decorator é aditivo e reversível (basta não registrar o bean).
- **Anotações LGPD:** documentadas nesta change; implementação em código Java **não** está no escopo desta change (apenas documentação da estratégia e mapeamento campo → anotação).

## Levantamento de Entidades e DTOs com Dados Pessoais

### Entidades JPA (ia-core-security-model)
| Entidade | Caminho | Campos Pessoais | Anotações LGPD Aplicáveis |
|----------|---------|-----------------|---------------------------|
| `User` | `ia-core-security-model/src/main/java/com/ia/core/security/model/user/User.java` | `userName` (IDENTIFICATION), `userCode` (IDENTIFICATION), `password` (CREDENTIAL - sensível) | `@LgpdPersonalData(category=IDENTIFICATION, storage=HASHED)` em `password`; `@LgpdPersonalData(category=IDENTIFICATION)` em `userName`, `userCode`; `@LgpdLegalBasis(LawfulBasis.LEGAL_OBLIGATION)` na entidade |
| `Role` | `ia-core-security-model/src/main/java/com/ia/core/security/model/role/Role.java` | `name` (não pessoal) | Nenhuma (dado não pessoal) |
| `Privilege` | `ia-core-security-model/src/main/java/com/ia/core/security/model/privilege/Privilege.java` | `name`, `context` (não pessoais) | Nenhuma |
| `JwtToken` | `ia-core-security-model/src/main/java/com/ia/core/security/model/authentication/JwtToken.java` | `value` (token JWT - credencial) | `@LgpdPersonalData(category=IDENTIFICATION, storage=ENCRYPTED, pseudonymized=true)` no campo `value` |
| `LgpdAuditAccess` | `ia-core-security-model/src/main/java/com/ia/core/security/model/lgpd/LgpdAuditAccess.java` | `userId` (IDENTIFICATION), `operacao`, `dataAffected`, `legalBasis`, `executionContext`, `sourceIp`, `operationTimestamp`, `logOperationId` | Manter: `@LgpdPersonalData(category=IDENTIFICATION)` em `userId`; `@LgpdLegalBasis` na entidade; `@LgpdErasable(strategy=FORGETTABLE)` em campos de payload |
| `LgpdConsent` | `ia-core-security-model/src/main/java/com/ia/core/security/model/lgpd/LgpdConsent.java` | `dataSubjectId`, `dataController`, `dataProcessor`, `purpose`, `legalBasis`, `personalData`, `indicationMethod`, `indicationAtTime`, `termsVersion`, `storageCondition`, `storageDurationDays` | **Já possui**: `@LgpdConsentAnnotation`, `@LgpdLegalBasis(CONSENT)`; adicionar `@LgpdPersonalData(category=IDENTIFICATION)` em `dataSubjectId`; `@LgpdRetention(period=2555)` (7 anos) |
| `LgpdForgettablePayload` | `ia-core-security-model/src/main/java/com/ia/core/security/model/lgpd/LgpdForgettablePayload.java` | `dataSubjectId`, `sourceEntity`, `sourceEntityId`, `personalDataJson` | `@LgpdPersonalData(category=UNCATEGORISED, storage=SEPARATE)` em `personalDataJson`; `@LgpdErasable(strategy=FORGETTABLE)` na entidade |
| `LgpdSubjectKey` | `ia-core-security-model/src/main/java/com/ia/core/security/model/lgpd/LgpdSubjectKey.java` | `dataSubjectId`, `encryptionAlgorithm`, `keyId` | `@LgpdErasable(strategy=CRYPTO_SHRED)` na entidade; `@LgpdPersonalData(category=IDENTIFICATION)` em `dataSubjectId` |
| `LogOperation` | `ia-core-security-model/src/main/java/com/ia/core/security/model/log/operation/LogOperation.java` | `userName`, `userCode`, `type`, `valueId`, `oldValue`, `newValue`, `dateTimeOperation`, `operation` | `@LgpdPersonalData(category=IDENTIFICATION)` em `userName`, `userCode`; `@LgpdPersonalData(category=COMMERCIAL)` em `oldValue`, `newValue` |

### DTOs/Records (ia-core-security-service-model)
| DTO/Record | Caminho | Campos Pessoais | Anotações LGPD Aplicáveis |
|------------|---------|-----------------|---------------------------|
| `LogOperationDTO` | `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/log/operation/LogOperationDTO.java` | `userName`, `userCode`, `type`, `valueId`, `oldValue`, `newValue`, `dateTimeOperation`, `operation` | `@LgpdPersonalData(category=IDENTIFICATION)` em `userName`, `userCode`; `@LgpdPersonalData(category=COMMERCIAL)` em `oldValue`, `newValue` |
| `LogOperationDetailsDTO` | `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/log/operation/LogOperationDetailsDTO.java` | `logOperation`, `oldValue`, `newValue`, `diffOldValue`, `diffNewValue`, `itens` | `@LgpdPersonalData(category=COMMERCIAL)` em `oldValue`, `newValue`, `diffOldValue`, `diffNewValue` |
| `LogOperationDetailsDTO.OperationItemDetailsDTO` | `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/log/operation/LogOperationDetailsDTO.java` (classe interna) | `property`, `oldValue`, `newValue` | `@LgpdPersonalData(category=COMMERCIAL)` em `oldValue`, `newValue` |
| `ConsentRequestDTO` | `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/lgpd/ConsentRequestDTO.java` | `dataSubjectId`, `dataController`, `purpose`, `legalBasis`, `indicationMethod` | `@LgpdPersonalData(category=IDENTIFICATION)` em `dataSubjectId`; `@LgpdLegalBasis` na classe; `@LgpdConsentAnnotation` na classe |
| `ConsentResponseDTO` | `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/lgpd/ConsentResponseDTO.java` | `dataSubjectId`, `dataController`, `purpose`, `legalBasis`, `consentStatus`, `indicationMethod`, `indicationAtTime`, `termsVersion` | `@LgpdPersonalData(category=IDENTIFICATION)` em `dataSubjectId`; `@LgpdLegalBasis` na classe; `@LgpdConsentAnnotation` na classe |
| `ErasureRequestDTO` | `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/lgpd/ErasureRequestDTO.java` | `dataSubjectId`, `legalReason`, `strategy` | `@LgpdPersonalData(category=IDENTIFICATION)` em `dataSubjectId`; `@LgpdErasable(strategy=FORGETTABLE)` na classe |
| `TransferRequestDTO` | `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/lgpd/TransferRequestDTO.java` | `dataSubjectId`, `destinationCountry`, `hypothesis`, `hasSafeguards`, `safeguards` | `@LgpdPersonalData(category=IDENTIFICATION)` em `dataSubjectId`; `@LgpdInternationalTransfer` na classe |
| `AccessRequestDTO` | `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/lgpd/AccessRequestDTO.java` | `dataSubjectId` | `@LgpdPersonalData(category=IDENTIFICATION)` em `dataSubjectId` |
| `ConsentSearchRequestDTO` | `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/lgpd/ConsentSearchRequestDTO.java` | `dataSubjectId` | `@LgpdPersonalData(category=IDENTIFICATION)` em `dataSubjectId` |

### LGPD Annotations já existentes (apenas `LgpdConsent`):
| Entidade | Anotações Atuais |
|----------|------------------|
| `LgpdConsent` | `@LgpdConsentAnnotation(purpose="", version="1.0")`, `@LgpdLegalBasis(LawfulBasis.CONSENT)` |

---

## Estratégia de Aplicação das Anotações LGPD

### Prioridade 1: DTOs/Records de Serviço (Preferido)
- Manter anotações LGPD **exclusivamente nos DTOs/Records de entrada/saída** da camada de serviço (`ia-core-security-service-model`).
- Justificativa: desacopla o modelo de domínio das preocupações de conformidade; facilita versionamento de API; evita poluir entidades JPA com metadados de auditoria; permite versionamento independente de anotações por versão de API.
- O `LgpdAuditHandler`/`LgpdAuditSinkDecorator` usam reflexão nos DTOs de serviço para detectar `personalDataProcessing=true` e mapear para `LgpdAuditAccess.OperationType`.

### Prioridade 2: Entidades JPA (Fallback)
- Aplicar anotações nas entidades JPA **apenas** quando o dado pessoal **não é exposto por DTO** (ex.: `LgpdAuditAccess.operacao`, `LgpdAuditAccess.legalBasis`, `LgpdForgettablePayload.personalDataJson`, `LgpdConsent.personalData`).
- Justificativa: manter a entidade limpa quando o DTO já carrega a semântica de conformidade; evitar duplicação de metadados.
- Manter anotações existentes em `LgpdConsent` (`@LgpdConsentAnnotation`, `@LgpdLegalBasis`) pois são parte da identidade da entidade.

### Estratégia de Verificação (LgpdAuditHandler / LgpdAuditSinkDecorator)
1. Ao receber `AuditRecord`, verificar se `personalDataProcessing=true` (explícito no record) OU se o DTO correspondente carrega `@LgpdPersonalData` em algum campo.
2. Se positivo, `personalDataProcessing=true` e mapear `operacao` (LGPD) + `legalBasis` para `LgpdAuditAccess`.
3. Usar reflexão (`field.getAnnotation(LgpdPersonalData.class)`) nos DTOs de serviço para detecção automática.

---

## Impacto em Código Java
**Esta change NÃO modifica nenhum arquivo `.java`**. Apenas documenta:
- O inventário completo de entidades/DTOs com dados pessoais
- A estratégia de aplicação (DTOs primeiro, entidades fallback)
- O mapeamento campo → anotação LGPD
- A estratégia de verificação via reflexão em DTOs de serviço
- A decisão de integração do `LgpdAuditService` ao fluxo de CRUD (coexistência com `LogOperationService`)

A implementação das anotações e da integração em código Java será feita em change(s) separada(s) posterior(es), usando esta change como referência documental.

---

**Referências UC/RN/TC:** UC-077 (Gerenciar Auditoria Acesso) / RN-LGPD-002 (Auditoria Acesso) / TC-LGPD-002 (Auditoria Acesso) — `docs/use_cases/UC-077-gerenciar-auditoria-acesso.md`, `docs/business-rules/RN-LGPD-002-auditoria-acesso.md`, `docs/test_cases/TC-LGPD-002-auditoria-acesso.md`
