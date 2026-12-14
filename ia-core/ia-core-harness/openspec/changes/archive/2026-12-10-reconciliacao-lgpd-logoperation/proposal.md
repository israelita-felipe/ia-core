# Proposal (v4 — Composição + Decorator + Anotações LGPD): Reconciliação LGPD com LogOperation

## Why

`LogOperation` (stack genérica de auditoria técnica de CRUDs seguros) e `LgpdAuditAccess` (registro de conformidade LGPD, Art. 37/ROPA) **não têm a mesma finalidade**:

- `LogOperation` = trilha técnica: quem criou/editou/excluiu qual registro, com payload JSON antes/depois (`oldValue/newValue`), disparada por listeners de `CrudSecuredBaseService`. Operações: `CREATE/READ/UPDATE/DELETE` (`OperationEnum`).
- `LgpdAuditAccess` = trilha de conformidade: qual **tratamento de dado pessoal** ocorreu, sob qual **base legal**, contexto e IP. Operações incluem `EXPORT` e `ANONYMIZE`, inexistentes no enum genérico. Sem payload.

É sobreposição parcial, não especialização (`is-a` falha). A implementação atual tentou herança JPA (`LgpdAuditAccess extends LogOperation`, sem `@Inheritance` explícito) e quebrou em cinco pontos verificáveis no código:

1. Hibernate assume `SINGLE_TABLE` por padrão → a filha declara `@Table(LGBP_AUDIT_ACCESS)` (com typo `LGBP`) mas é persistida na tabela da pai.
2. `LgpdAuditService.generateRopaReport()` chama `getOperation()` (retorna `OperationEnum` da pai) esperando `OperationType` → erro de tipo em compilação.
3. `LgpdAuditAccessRepository.findByOperation(OperationType)` é derived query inválida (atributo real é `operacao`) → falha na inicialização do Spring Data.
4. Campos `nullable=false` da pai (`userName`, `userCode`) nunca são preenchidos pelos construtores da filha → violação de constraint em runtime.
5. `user_id` da filha redundante com `user_name/user_code` da pai.

A referência `spring-gdpr` (incluída na change arquivada `lgpd-spec`, 2026-12-08) modela auditoria LGPD como **sink independente com decorator** (`AuditSink`, `AsyncAuditSinkDecorator`, `PersonalDataAccessAdvisor`), nunca como subclasse de entidade de log de CRUD.

**Adicional:** a conformidade LGPD exige marcação de dados pessoais via anotações (`@LgpdPersonalData`, `@LgpdConsentAnnotation`, `@LgpdLegalBasis`, etc.). Atualmente, apenas `LgpdConsent` carrega anotações LGPD (`@LgpdConsentAnnotation`, `@LgpdLegalBasis`). Entidades como `User` e DTOs como `LogOperationDetailsDTO`, `LogOperationDTO`, `ConsentRequestDTO` não possuem marcação, dificultando a detecção automática de tratamento de dados pessoais pelo `LgpdAuditHandler`/`LgpdAuditSinkDecorator`.

## What Changes (v4 — composição + decorator + anotações LGPD)

**Princípio:** desacoplar os dois agregados. `LogOperation` permanece intocada em contrato público; o LGPD ganha modelo próprio e escrita via decorator sobre a porta de auditoria. **Anotações LGPD** são aplicadas preferencialmente nos DTOs/Records de entrada/saída (camada de serviço) para desacoplar conformidade do modelo de domínio; entidades JPA recebem anotações apenas como fallback quando o dado pessoal só existe na persistência.

## What Changes

### Modelo (composição, não herança)
- `LgpdAuditAccess` passa a estender `BaseEntity` diretamente (deixa de estender `LogOperation`), com `@Table` própria `LGPD_AUDIT_ACCESS` (typo `LGBP` corrigido).
- Correlação fraca 1:1 com o log genérico via `logOperationId` (FK lógica, nullable): nem todo tratamento LGPD nasce de um CRUD logado (ex.: exportação avulsa), e a retenção LGPD não deve apagar a trilha técnica.
- `operation`/`operacao`: enum LGPD (`OperationType`, coluna `operation`, `nullable=false`) vive só na filha. `OperationEnum` genérico permanece só no pai. Sem renomear o atributo `operacao` nesta change (derived queries e testes passam a resolver corretamente).
- Ator: `userId` permanece na filha (domínio LGPD); campos genéricos `userName/userCode` deixam de ser exigidos dela. A correlação com o log genérico cobre a identidade técnica quando existir.

### Serviço (decorator sobre porta de auditoria)
- Nova porta `AuditSink` (interface) com método único de escrita de `AuditRecord` (DTO interno de escrita, não entidade).
- `JdbcLogOperationAuditSink`: implementação atual sobre `LogOperationRepository` — comportamento idêntico ao `LogOperationService` atual para a trilha genérica.
- `LgpdAuditSinkDecorator implements AuditSink`: decora o sink genérico; delega sempre, e quando o registro é tratamento de dado pessoal persiste também o `LgpdAuditAccess` via `LgpdAuditAccessRepository`.
- `LgpdAuditService` passa a depender de `AuditSink` (bean decorado) em vez de montar entidade herdada; consultas/ROPA inalterados em assinatura pública.
- Alternativa de encaixe equivalente e de menor risco: registrar o comportamento LGPD como **listener** (`LogOperationService.addOperationListener(AFTER_PERSIST/...)`). A porta `AuditSink` é preferida por desacoplar LGPD do `CrudBaseService` e permitir o mesmo decorator em fluxos não-CRUD (exportação, anonimização).

### Anotações LGPD (novo nesta v4)
- **Prioridade 1 (DTOs/Records de serviço):** aplicar anotações LGPD (`@LgpdPersonalData`, `@LgpdLegalBasis`, `@LgpdDataSubjects`, `@LgpdErasable`, `@LgpdRetention`, `@LgpdConsentAnnotation`, `@LgpdInternationalTransfer`, `@LgpdAutomatedDecision`) nos DTOs/Records de entrada/saída da camada de serviço (`ia-core-security-service-model`), preferencialmente em campos que representam dados pessoais expostos via API (ex.: `UserDTO`, `ConsentRequestDTO`, `LogOperationDetailsDTO`, `LogOperationDTO`).
- **Prioridade 2 (Entidades JPA — fallback):** apenas quando o dado pessoal crítico **não é exposto por DTO** (ex.: `LgpdAuditAccess.operacao`, `LgpdAuditAccess.legalBasis`, `LgpdForgettablePayload.personalDataJson`, `LgpdConsent.personalData`). Manter anotações existentes em `LgpdConsent` (`@LgpdConsentAnnotation`, `@LgpdLegalBasis`). Não poluir entidades JPA que já têm DTO correspondente cobrindo os mesmos dados.
- `LgpdAuditHandler`/`LgpdAuditSinkDecorator` usam reflexão nas anotações dos DTOs para decidir se o registro é `personalDataProcessing=true` e qual `LgpdAuditAccess.OperationType` mapear.

## Capabilities

### New Capabilities
- `security/lgpd-logoperation-reconciliacao`: contrato de reconciliação por composição + decorator — modelo LGPD independente correlacionado por `logOperationId`, porta `AuditSink` com implementação genérica e decorator LGPD, enums separados por domínio, persistência LGPD sem tocar a stack genérica.
- `security/lgpd-annotations-mapping`: mapeamento de campos de entidade/DTO → anotação LGPD existente, estratégia DTOs-primeiro/entidades-fallback, detecção automática de `personalDataProcessing` via reflexão em DTOs de serviço.

### Modified Capabilities
- (nenhum requirement existente de `ia-core-security-*` é alterado)

## Impact
- **Código afetado:** `ia-core-security-model/.../lgpd/LgpdAuditAccess.java` (desacoplar da pai), novo `AuditSink` + `AuditRecord` (service, pacote `.../log/operation/` ou `.../lgpd/`), `JdbcLogOperationAuditSink` (adaptador sobre repositório atual), `LgpdAuditSinkDecorator`, `LgpdAuditService`, `LgpdAuditAccessRepository` (derived query `findByOperacao`), Flyway aditivo (`LGPD_AUDIT_ACCESS`).
- **Não afetado:** toda a lista "fora de escopo" acima; suítes existentes de `LogOperation*` devem passar sem modificação.
- **Banco de dados:** criação de `LGPD_AUDIT_ACCESS` independente (sem JOIN de herança); nenhuma alteração em `LOG_OPERATION`.
- **Risco residual:** baixo — remoção da herança elimina os cinco pontos de quebra por construção; decorator é aditivo e reversível (basta não registrar o bean).
- **Anotações LGPD:** documentadas nesta change; implementação em código Java **não** está no escopo desta change (apenas documentação da estratégia e mapeamento campo → anotação).

## Levantamento de Entidades e DTOs com Dados Pessoais

### Entidades JPA (ia-core-security-model)
| Entidade | Caminho | Campos Pessoais | Anotações LGPD Aplicáveis |
|----------|---------|-----------------|---------------------------|
| `User` | `.../model/user/User.java` | `userName` (IDENTIFICATION), `userCode` (IDENTIFICATION), `password` (CREDENTIAL - sensível) | `@LgpdPersonalData(category=IDENTIFICATION, storage=HASHED)` em `password`; `@LgpdPersonalData(category=IDENTIFICATION)` em `userName`, `userCode`; `@LgpdLegalBasis(LawfulBasis.LEGAL_OBLIGATION)` na entidade |
| `Role` | `.../model/role/Role.java` | `name` (não pessoal) | Nenhuma (dado não pessoal) |
| `Privilege` | `.../model/privilege/Privilege.java` | `name`, `context` (não pessoais) | Nenhuma |
| `JwtToken` | `.../model/authentication/JwtToken.java` | `value` (token JWT - credencial) | `@LgpdPersonalData(category=IDENTIFICATION, storage=ENCRYPTED, pseudonymized=true)` no campo `value` |
| `LgpdAuditAccess` | `.../model/lgpd/LgpdAuditAccess.java` | `userId` (IDENTIFICATION), `operacao`, `dataAffected`, `legalBasis`, `executionContext`, `sourceIp`, `operationTimestamp`, `logOperationId` | Manter: `@LgpdPersonalData(category=IDENTIFICATION)` em `userId`; `@LgpdLegalBasis` na entidade; `@LgpdErasable(strategy=FORGETTABLE)` em campos de payload |
| `LgpdConsent` | `.../model/lgpd/LgpdConsent.java` | `dataSubjectId`, `dataController`, `dataProcessor`, `purpose`, `legalBasis`, `personalData`, `indicationMethod`, `indicationAtTime`, `termsVersion`, `storageCondition`, `storageDurationDays` | **Já possui**: `@LgpdConsentAnnotation`, `@LgpdLegalBasis(CONSENT)`; adicionar `@LgpdPersonalData(category=IDENTIFICATION)` em `dataSubjectId`; `@LgpdRetention(period=2555)` (7 anos) |
| `LgpdForgettablePayload` | `.../model/lgpd/LgpdForgettablePayload.java` | `dataSubjectId`, `sourceEntity`, `sourceEntityId`, `personalDataJson` | `@LgpdPersonalData(category=UNCATEGORISED, storage=SEPARATE)` em `personalDataJson`; `@LgpdErasable(strategy=FORGETTABLE)` na entidade |
| `LgpdSubjectKey` | `.../model/lgpd/LgpdSubjectKey.java` | `dataSubjectId`, `encryptionAlgorithm`, `keyId` | `@LgpdErasable(strategy=CRYPTO_SHRED)` na entidade; `@LgpdPersonalData(category=IDENTIFICATION)` em `dataSubjectId` |
| `LgpdSubjectKey` (chave) | chave de criptografia | `keyId` | `@LgpdErasable(strategy=CRYPTO_SHRED)` |
| `LogOperation` | `.../model/log/operation/LogOperation.java` | `userName`, `userCode`, `type`, `valueId`, `oldValue`, `newValue`, `dateTimeOperation`, `operation` | `@LgpdPersonalData(category=IDENTIFICATION)` em `userName`, `userCode`; `@LgpdPersonalData(category=COMMERCIAL)` em `oldValue`, `newValue` |

### DTOs/Records (ia-core-security-service-model)
| DTO/Record | Caminho | Campos Pessoais | Anotações LGPD Aplicáveis |
|------------|---------|-----------------|---------------------------|
| `LogOperationDTO` | `.../model/log/operation/LogOperationDTO.java` | `userName`, `userCode`, `type`, `valueId`, `oldValue`, `newValue`, `dateTimeOperation`, `operation` | `@LgpdPersonalData(category=IDENTIFICATION)` em `userName`, `userCode`; `@LgpdPersonalData(category=COMMERCIAL)` em `oldValue`, `newValue` |
| `LogOperationDetailsDTO` | `.../model/log/operation/LogOperationDetailsDTO.java` | `logOperation`, `oldValue`, `newValue`, `diffOldValue`, `diffNewValue`, `itens` | `@LgpdPersonalData(category=COMMERCIAL)` em `oldValue`, `newValue`, `diffOldValue`, `diffNewValue` |
| `LogOperationDetailsDTO.OperationItemDetailsDTO` | `.../model/log/operation/LogOperationDetailsDTO.java` | `property`, `oldValue`, `newValue` | `@LgpdPersonalData(category=COMMERCIAL)` em `oldValue`, `newValue` |
| `ConsentRequestDTO` | `.../model/lgpd/ConsentRequestDTO.java` | `dataSubjectId`, `dataController`, `purpose`, `legalBasis`, `indicationMethod` | `@LgpdPersonalData(category=IDENTIFICATION)` em `dataSubjectId`; `@LgpdLegalBasis` na classe; `@LgpdConsentAnnotation` na classe |
| `ConsentResponseDTO` | `.../model/lgpd/ConsentResponseDTO.java` | `dataSubjectId`, `dataController`, `purpose`, `legalBasis`, `consentStatus`, `indicationMethod`, `indicationAtTime`, `termsVersion` | `@LgpdPersonalData(category=IDENTIFICATION)` em `dataSubjectId`; `@LgpdLegalBasis` na classe; `@LgpdConsentAnnotation` na classe |
| `ErasureRequestDTO` | `.../model/lgpd/ErasureRequestDTO.java` | `dataSubjectId`, `legalReason`, `strategy` | `@LgpdPersonalData(category=IDENTIFICATION)` em `dataSubjectId`; `@LgpdErasable(strategy=FORGETTABLE)` na classe |
| `TransferRequestDTO` | `.../model/lgpd/TransferRequestDTO.java` | `dataSubjectId`, `destinationCountry`, `hypothesis`, `hasSafeguards`, `safeguards` | `@LgpdPersonalData(category=IDENTIFICATION)` em `dataSubjectId`; `@LgpdInternationalTransfer` na classe |
| `AccessRequestDTO` | `.../model/lgpd/AccessRequestDTO.java` | `dataSubjectId` | `@LgpdPersonalData(category=IDENTIFICATION)` em `dataSubjectId` |
| `ConsentSearchRequestDTO` | `.../model/lgpd/ConsentSearchRequestDTO.java` | `dataSubjectId` | `@LgpdPersonalData(category=IDENTIFICATION)` em `dataSubjectId` |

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
- Aplicar anotações nas entidades JPA **apenas** quando o dado pessoal **não é exposto por DTO** (ex.: `LgpdAuditAccess.operacao`, `LgpdAuditAccess.legalBasis`, `LgpdForgettablePayload.personalDataJson`, `LgpdConsent.personalData`, `LgpdForgettablePayload.personalDataJson`).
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

A implementação das anotações em código Java será feita em change(s) separada(s) posterior(es), usando esta change como referência documental.

---

**Referências UC/RN/TC:** UC-077 (Gerenciar Auditoria Acesso) / RN-LGPD-002 (Auditoria Acesso) / TC-LGPD-002 (Auditoria Acesso) — `docs/use_cases/UC-077-gerenciar-auditoria-acesso.md`, `docs/business-rules/RN-LGPD-002-auditoria-acesso.md`, `docs/test_cases/TC-LGPD-002-auditoria-acesso.md`