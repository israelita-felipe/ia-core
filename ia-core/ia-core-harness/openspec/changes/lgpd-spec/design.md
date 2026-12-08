# LGPD Compliance Module - Design Specification

## Architecture Overview

LGPD compliance features integrated into the existing **ia-core-security-service** module, following ia-core domain patterns. No new framework modules are created — LGPD capabilities extend the security service layer, leveraging existing infrastructure (LogOperationService for audit, ContextRegistry for consent context).

### Integration in ia-core-security-service

```
ia-core-security-service/
├── src/main/java/com/ia/core/security/service/
│   ├── context/
│   │   ├── ContextRegistry.java (existing - extended with LgpdConsentContextProvider)
│   │   └── ...
│   ├── log/operation/
│   │   ├── LogOperationService.java (existing - extended for LGPD audit)
│   │   └── ...
│   ├── lgpd/ (NEW - LGPD compliance package)
│   │   ├── model/ (JPA entities)
│   │   ├── service/ (LgpdConsentService, LgpdErasureService, etc.)
│   │   ├── rule/ (Business Rule Chain rules)
│   │   ├── validator/ (Service Validator validators)
│   │   └── spi/ (ErasureHandler, SubjectDataProvider, etc.)
│   └── ...
├── src/main/java/com/ia/core/rest/control/
│   └── AuthenticationBaseController.java (existing - extended with /lgpd/** endpoints)
└── src/main/resources/
    └── db/migration/ (Flyway migrations for LGPD tables)
```

### Module Responsibilities

| Component | Location | Responsibility |
|-----------|----------|----------------|
| `LgpdConsent` | ia-core-security-service/model | JPA entity for consent records (ISO/IEC TS 27560:2023 fields) |
| `LgpdAuditAccess` | ia-core-security-service/model | JPA entity extending LogOperation for LGPD audit |
| `LgpdForgettablePayload` | ia-core-security-service/model | External PII store for erasure/anonymization |
| `LgpdSubjectKey` | ia-core-security-service/model | Crypto-shredding keys |
| `RevocationRecord` | ia-core-security-service/model | Revocation propagation to third parties |
| `LgpdConsentService` | ia-core-security-service/lgpd/service | Register, query, revoke consent |
| `LgpdErasureService` | ia-core-security-service/lgpd/service | Erasure, anonymization, blocking, crypto-shredding |
| `LgpdAccessService` | ia-core-security-service/lgpd/service | Data subject access requests |
| `LgpdAuditService` | ia-core-security-service/lgpd/service | Query audit log, compliance reports |
| `LgpdTransferService` | ia-core-security-service/lgpd/service | International transfer validation (Art. 33) |
| `RevocationPropagationService` | ia-core-security-service/lgpd/service | Notify third parties of revocation |
| `LogOperationService` | ia-core-security-service/log/operation | **Extended** for LGPD audit logging |
| `ContextRegistry` | ia-core-security-service/context | **Extended** with LgpdConsentContextProvider |
| `AuthenticationBaseController` | ia-core-rest/control | **Extended** with /lgpd/** endpoints |

**Framework vs Application Responsibility**:
- **Framework (ia-core-security-service)**: Provides LGPD annotations, entities, services, REST endpoints, SPIs
- **Applications (e.g., Biblia)**: Annotate domain entities, implement SPIs for custom behavior, configure application-specific settings

## Module Specifications

### 1. ia-core-lgpd-annotations

**Purpose**: Source of truth for LGPD compliance metadata. Zero runtime dependencies.

**Package**: `com.ia.core.lgpd.annotations`

**Annotations**:

#### @LgpdPersonalData
```java
@Retention(RUNTIME)
@Target({FIELD, PARAMETER, TYPE, METHOD})
public @interface LgpdPersonalData {
    String description() default "";
    
    boolean specialCategory() default false;  // Art. 11
    
    Category category() default Category.UNCATEGORISED;
    
    Storage storage() default Storage.INLINE;
    
    boolean pseudonymized() default false;
    
    enum Category {
        UNCATEGORISED,
        IDENTITY,           // CPF, RG, Nome completo, Data nascimento
        CONTACT,            // Email, telefone, endereço
        FINANCIAL,          // Conta bancária, cartão, renda
        HEALTH,             // Prontuário, CID, medicamentos
        BIOMETRIC,          // Digital, facial, íris
        GENETIC,            // DNA, testes genéticos
        LOCATION,           // GPS, endereço preciso
        BEHAVIORAL,         // Perfil de navegação, hábitos
        EMPLOYMENT,         // CTPS, PIS, cargo, salário
        EDUCATION,          // Histórico escolar, diplomas
        LEGAL,              // Processos, antecedentes
        MINOR_DATA          // Dados de menores (Art. 14)
    }
    
    enum Storage {
        INLINE,                 // Stored on entity (default)
        FORGETTABLE_PAYLOAD,    // External mutable store (primary erasure path)
        CRYPTO_SHREDDED         // Encrypted with per-subject key (exception)
    }
}
```

#### @LgpdDataSubjects
```java
@Retention(RUNTIME)
@Target(TYPE)
public @interface LgpdDataSubjects {
    String[] categories();  // cliente, funcionario, paciente, fornecedor, menor, idoso
}
```

#### @LgpdLegalBasis
```java
@Retention(RUNTIME)
@Target({TYPE, METHOD})
public @interface LgpdLegalBasis {
    LawfulBasis value();
    
    String article() default "";  // e.g., "7(I)", "7(II)", "11(I)"
    
    String note() default "";
    
    SpecialCategoryBasis specialBasis() default SpecialCategoryBasis.NONE;
    
    enum LawfulBasis {
        CONSENT,                    // Art. 7, I
        LEGAL_OBLIGATION,           // Art. 7, II
        PUBLIC_POLICY,              // Art. 7, III
        RESEARCH,                   // Art. 7, IV
        CONTRACT,                   // Art. 7, V
        VITAL_INTERESTS,            // Art. 7, VI
        LEGITIMATE_INTEREST,        // Art. 7, VII
        CREDIT_PROTECTION,          // Art. 7, X (LGPD-specific!)
        HEALTH_PROTECTION           // Art. 7, VIII
    }
    
    enum SpecialCategoryBasis {
        NONE,
        EXPLICIT_CONSENT,           // Art. 11, I
        LEGAL_OBLIGATION,           // Art. 11, II
        VITAL_INTERESTS,            // Art. 11, III
        NON_PROFIT,                 // Art. 11, IV
        PUBLICLY_DISCLOSED,         // Art. 11, V
        LEGAL_CLAIMS,               // Art. 11, VI
        PUBLIC_HEALTH,              // Art. 11, VII
        RESEARCH_ANONYMIZED         // Art. 11, VIII
    }
}
```

#### @LgpdRetention
```java
@Retention(RUNTIME)
@Target(TYPE)
public @interface LgpdRetention {
    String period();  // ISO-8601: P5Y, P30D, P12M
    
    Strategy strategy() default Strategy.ANONYMIZE;
    
    String createdAtField() default "createdAt";
    
    String legalBasis() default "";  // Art. 16 justification
    
    enum Strategy {
        DELETE,         // Hard delete
        ANONYMIZE,      // Nullify personal data fields
        PSEUDONYMIZE,   // Replace with deterministic pseudonym
        BLOCK           // LGPD Art. 18, III - block access
    }
}
```

#### @LgpdErasable
```java
@Retention(RUNTIME)
@Target(TYPE)
public @interface LgpdErasable {
    Strategy strategy() default Strategy.DELETE;
    
    String subjectIdField() default "subjectId";
    
    int order() default 100;
    
    String[] dependsOn() default {};
    
    enum Strategy {
        DELETE,
        ANONYMIZE,
        PSEUDONYMIZE,
        BLOCK,              // LGPD-specific: block instead of delete
        FORGETTABLE,        // External store delete (primary)
        CRYPTO_SHRED        // Key drop (exception)
    }
}
```

#### @LgpdConsent
```java
@Retention(RUNTIME)
@Target({TYPE, FIELD, METHOD})
public @interface LgpdConsent {
    String purpose();
    
    String version() default "1.0";
    
    String legalBasis() default "7(I)";  // Art. 7, I
    
    boolean granular() default true;     // Art. 8 - granular consent
    
    boolean revocable() default true;    // Art. 8, §5
    
    String withdrawalMethod() default "digital";  // Art. 8, §5
}
```

#### @LgpdDpo
```java
@Retention(RUNTIME)
@Target(TYPE)
public @interface LgpdDpo {
    String name();
    String email();
    String phone() default "";
    String address() default "";
}
```

### 2. ia-core-lgpd-model

**Purpose**: JPA entities for LGPD compliance data + LGPD annotations (zero runtime deps for annotations).

**Package**: `com.ia.core.lgpd.model`

**Entities** (all with `@SuperBuilder`, `@HasVersion`, TSID IDs per ADR-015, ADR-020, ADR-026):
- `LgpdAuditAccess` - Audit log table (Art. 46, 48)
- `LgpdConsent` - Consent records with versioning (Art. 8, §1-6)
- `LgpdForgettablePayload` - External PII store for anonimização/bloqueio (Art. 18, IV)
- `LgpdSubjectKey` - Crypto-shredding keys (exception pattern)

**Annotations** (in `com.ia.core.lgpd.annotations`, compiled into this module):

#### @LgpdPersonalData (Art. 5, 11, 12)
```java
@Retention(RUNTIME)
@Target({FIELD, PARAMETER, TYPE, METHOD})
public @interface LgpdPersonalData {
    String description() default "";
    boolean specialCategory() default false;  // Art. 11 - dado sensível
    
    Category category() default Category.UNCATEGORISED;
    
    Storage storage() default Storage.INLINE;
    
    boolean pseudonymized() default false;  // Art. 5, XIX - pseudonimização
    
    enum Category {
        UNCATEGORISED,
        IDENTITY,           // CPF, RG, Nome completo, Data nascimento (Art. 5, I)
        CONTACT,            // Email, telefone, endereço
        FINANCIAL,          // Conta bancária, cartão, renda (Art. 7, X - proteção crédito)
        HEALTH,             // Prontuário, CID, medicamentos (Art. 11, II - saúde)
        BIOMETRIC,          // Digital, facial, íris (Art. 11, II - biométrico)
        GENETIC,            // DNA, testes genéticos (Art. 11, II - genético)
        LOCATION,           // GPS, endereço preciso
        BEHAVIORAL,         // Perfil de navegação, hábitos (Art. 5, XVIII - perfil comportamental)
        EMPLOYMENT,         // CTPS, PIS, cargo, salário
        EDUCATION,          // Histórico escolar, diplomas
        LEGAL,              // Processos, antecedentes (Art. 7, VI)
        MINOR_DATA,         // Dados de crianças/adolescentes (Art. 14)
        HEALTH_RESEARCH,    // Pesquisa em saúde pública (Art. 13)
        PUBLICLY_AVAILABLE  // Dados manifestamente públicos (Art. 7, §4)
    }
    
    enum Storage {
        INLINE,                 // Stored on entity (default)
        FORGETTABLE_PAYLOAD,    // External mutable store - primary for Art. 18, IV anonimização
        CRYPTO_SHREDDED         // Encrypted with per-subject key (exception)
    }
}
```

#### @LgpdDataSubjects (Art. 17, 37)
```java
@Retention(RUNTIME)
@Target(TYPE)
public @interface LgpdDataSubjects {
    String[] categories();  // cliente, funcionario, paciente, fornecedor, menor, idoso, cidadao
}
```

#### @LgpdLegalBasis (Art. 7, 11, 10)
```java
@Retention(RUNTIME)
@Target({TYPE, METHOD})
public @interface LgpdLegalBasis {
    
    LawfulBasis value();
    
    String article() default "";  // e.g., "7(I)", "7(X)", "11(I)", "10"
    
    String note() default "";
    
    SpecialCategoryBasis specialBasis() default SpecialCategoryBasis.NONE;
    
    enum LawfulBasis {
        CONSENT,                    // Art. 7, I
        LEGAL_OBLIGATION,           // Art. 7, II
        PUBLIC_POLICIES,            // Art. 7, III
        RESEARCH,                   // Art. 7, IV
        CONTRACT,                   // Art. 7, V
        EXERCISE_OF_RIGHTS,         // Art. 7, VI
        PROTECTION_OF_LIFE,         // Art. 7, VII
        HEALTH_PROTECTION,          // Art. 7, VIII
        LEGITIMATE_INTEREST,        // Art. 7, IX + Art. 10
        CREDIT_PROTECTION           // Art. 7, X (LGPD-specific!)
    }
    
    enum SpecialCategoryBasis {
        NONE,
        EXPLICIT_CONSENT,           // Art. 11, I
        LEGAL_OBLIGATION,           // Art. 11, II, a
        PUBLIC_POLICIES,            // Art. 11, II, b
        RESEARCH_ANONYMIZED,        // Art. 11, II, c
        EXERCISE_OF_RIGHTS,         // Art. 11, II, d
        PROTECTION_OF_LIFE,         // Art. 11, II, e
        HEALTH_PROTECTION,          // Art. 11, II, f
        FRAUD_PREVENTION            // Art. 11, II, g
    }
}
```

#### @LgpdRetention (Art. 15, 16)
```java
@Retention(RUNTIME)
@Target(TYPE)
public @interface LgpdRetention {
    String period();  // ISO-8601: P5Y, P30D, P12M
    
    Strategy strategy() default Strategy.ANONYMIZE;
    
    String createdAtField() default "createdAt";
    
    String legalBasis() default "";  // Art. 16 justification: I-IV
    
    enum Strategy {
        DELETE,         // Art. 16 - eliminação
        ANONYMIZE,      // Art. 16, IV - anonimização para uso exclusivo controlador
        PSEUDONYMIZE,   // Art. 13 - pseudonimização pesquisa
        BLOCK           // Art. 18, IV - bloqueio (suspensão temporária)
    }
}
```

#### @LgpdErasable (Art. 18, IV, VI)
```java
@Retention(RUNTIME)
@Target(TYPE)
public @interface LgpdErasable {
    Strategy strategy() default Strategy.DELETE;
    
    String subjectIdField() default "subjectId";
    
    int order() default 100;
    
    String[] dependsOn() default {};
    
    enum Strategy {
        DELETE,              // Art. 18, VI - eliminação (consentimento)
        ANONYMIZE,           // Art. 18, IV - anonimização
        PSEUDONYMIZE,        // Art. 13 - pseudonimização
        BLOCK,               // Art. 18, IV - bloqueio (suspensão Art. 5, XIII)
        FORGETTABLE,         // External store delete (primary for Art. 18, IV)
        CRYPTO_SHRED         // Key drop (exception)
    }
}
```

#### @LgpdConsent (Art. 8)
```java
@Retention(RUNTIME)
@Target({TYPE, FIELD, METHOD})
public @interface LgpdConsent {
    String purpose();
    
    String version() default "1.0";
    
    String legalBasis() default "7(I)";
    
    boolean granular() default true;     // Art. 8, §4 - finalidades determinadas
    
    boolean revocable() default true;    // Art. 8, §5
    
    String withdrawalMethod() default "digital";  // Art. 8, §5 - gratuito e facilitado
    
    boolean highlightedClause() default true;  // Art. 8, §1 - cláusula destacada
    
    boolean proofBurdenOnController() default true;  // Art. 8, §2
}
```

#### @LgpdDpo (Art. 41)
```java
@Retention(RUNTIME)
@Target(TYPE)
public @interface LgpdDpo {
    String name();
    String email();
    String phone() default "";
    String address() default "";
    boolean publiclyDisclosed() default true;  // Art. 41, §1
}
```

#### @LgpdAutomatedDecision (Art. 20)
```java
@Retention(RUNTIME)
@Target({TYPE, METHOD})
public @interface LgpdAutomatedDecision {
    String description();
    String criteria();  // Art. 20, §1 - critérios e procedimentos
    boolean affectsInterests() default true;  // perfil pessoal, profissional, consumo, crédito
}
```

#### @LgpdInternationalTransfer (Art. 33)
```java
@Retention(RUNTIME)
@Target({TYPE, FIELD})
public @interface LgpdInternationalTransfer {
    String destinationCountry();
    
    TransferHypothesis hypothesis();
    
    String safeguards() default "";  // cláusulas, BCR, selos, certificados
    
    enum TransferHypothesis {
        ADEQUACY,           // Art. 33, I
        CONTRACTUAL_CLAUSES, // Art. 33, II, a
        STANDARD_CLAUSES,    // Art. 33, II, b
        BCR,                 // Art. 33, II, c
        CERTIFICATION,       // Art. 33, II, d
        LEGAL_COOPERATION,   // Art. 33, III
        VITAL_INTERESTS,     // Art. 33, IV
        ANPD_AUTHORIZATION,  // Art. 33, V
        INTERNATIONAL_AGREEMENT, // Art. 33, VI
        PUBLIC_POLICY,       // Art. 33, VII
        SPECIFIC_CONSENT,    // Art. 33, VIII
        LEGAL_BASIS_ART7     // Art. 33, IX (II, V, VI do Art. 7)
    }
}
```

**Repositories**: Spring Data JPA interfaces for each entity with custom queries for audit search, consent history, data mapping.

### 3. ia-core-lgpd-service-model

**Purpose**: DTOs for REST endpoints (no JPA entities exposed).

**Package**: `com.ia.core.lgpd.service.model`

**DTOs**:
```java
// Erasure
record ErasureRequestDTO(String subjectId, String reason) {}
record ErasureReportDTO(String subjectId, Map<String, Integer> affectedCounts, List<String> errors) {}

// Access & Portability (Art. 18, I/IV)
record AccessExportDTO(String subjectId, List<ExportedFieldDTO> fields) {}
record ExportedFieldDTO(String sourceType, String fieldName, String value, String description, String category) {}
record PortabilityDTO(String subjectId, String format, byte[] data) {}

// Rectification (Art. 18, II)
record RectificationDTO(String subjectId, Map<String, Object> corrections) {}

// Consent (Art. 8)
record ConsentRecordDTO(String purpose, String version, String legalBasis, boolean granted, OffsetDateTime grantedAt, OffsetDateTime withdrawnAt, String withdrawalMethod) {}
record ConsentHistoryDTO(String subjectId, List<ConsentRecordDTO> records) {}

// Audit
record AuditAccessRecordDTO(String subjectId, String entityType, String fieldName, String category, boolean specialCategory, String operation, String actor, String legalBasis, OffsetDateTime timestamp, boolean success) {}
record AuditSearchCriteria(String subjectId, String entityType, String operation, OffsetDateTime from, OffsetDateTime to, Pageable pageable) {}

// Breach (Art. 48)
record BreachNotificationDTO(String description, String severity, List<String> affectedDataCategories, Integer estimatedSubjects, String mitigationActions) {}
```

### 4. ia-core-lgpd-service

**Purpose**: Business logic, orchestration, rules, validators.

**Package**: `com.ia.core.lgpd.service`

**Services**:
- `LgpdErasureService` - Orchestrates `ErasureHandler` beans (Art. 18, VI)
- `LgpdRetentionScheduler` - `@Scheduled` sweep reading `@LgpdRetention` (Art. 16)
- `LgpdConsentService` - Record, query, withdraw consent (Art. 8)
- `LgpdAccessService` - Assemble Art. 18 dossier via `SubjectDataProvider` SPI
- `LgpdAuditService` - Query audit log, compliance reporting

**SPIs** (for adopter implementation):
```java
public interface ErasureHandler {
    Class<?> entityType();
    LgpdErasable.Strategy strategy();
    int erase(String subjectId);
    int order();
    String[] dependsOn();
}

public interface SubjectDataProvider {
    List<Object> provide(String subjectId);
}

public interface ForgettablePayloadStore {
    void put(String subjectId, String fieldKey, String value);
    Optional<String> get(String subjectId, String fieldKey);
    int deleteBySubjectId(String subjectId);
}

public interface SubjectKeyStore {
    void storeKey(String subjectId, byte[] encryptedKey);
    Optional<byte[]> getKey(String subjectId);
    void destroyKey(String subjectId);
}
```

**Business Rules (ADR-018)**:
- `LgpdConsentValidationRule` - Consent exists, valid, not withdrawn
- `LgpdDataMinimizationRule` - Only necessary data collected
- `LgpdSpecialCategoryRule` - Art. 11 basis for sensitive data
- `LgpdMinorConsentRule` - Parental consent for minors (Art. 14)
- `LgpdRetentionComplianceRule` - Retention justified per Art. 16

**Service Validators (ADR-019)**:
- Dynamic validator registration for LGPD checks in services

### 5. ia-core-lgpd-rest

**Purpose**: REST controllers for `/lgpd/**` endpoints covering all Art. 18 rights + other LGPD articles.

**Package**: `com.ia.core.lgpd.rest`

**Controllers**:
```java
@RestController
@RequestMapping("/lgpd")
@RequiredArgsConstructor
public class LgpdController {
    
    // ============ Art. 18 - Direitos do Titular (9 direitos) ============
    
    // Art. 18, I - Confirmação da existência de tratamento
    @GetMapping("/access/confirmation")
    public ConfirmationDTO confirmProcessing(@RequestParam String subjectId);
    
    // Art. 18, II - Acesso aos dados (Art. 19: imediato simplificado ou 15 dias completo)
    @GetMapping("/access/export")
    public AccessExportDTO exportAccess(@RequestParam String subjectId, 
                                         @RequestParam(defaultValue = "complete") String format);
    
    // Art. 18, III - Correção de dados incompletos, inexatos ou desatualizados
    @PatchMapping("/access/rectify")
    public void rectify(@RequestBody RectificationDTO dto);
    
    // Art. 18, IV - Anonimização, bloqueio ou eliminação de dados desnecessários/excessivos/desconformes
    @PostMapping("/anonymize/{subjectId}")
    public ErasureReportDTO anonymize(@PathVariable String subjectId, 
                                       @RequestParam(required = false) String strategy); // ANONYMIZE, BLOCK, DELETE
    
    // Art. 18, V - Portabilidade (Art. 19, §3: cópia integral se consentimento/contrato)
    @GetMapping("/portability/{subjectId}")
    public PortabilityDTO portability(@PathVariable String subjectId, 
                                       @RequestParam(defaultValue = "json") String format);
    
    // Art. 18, VI - Eliminação dos dados tratados com consentimento (exceto Art. 16)
    @DeleteMapping("/erasure/{subjectId}")
    public ErasureReportDTO erase(@PathVariable String subjectId, 
                                   @RequestParam(required = false) String reason);
    
    // Art. 18, VII - Informação das entidades com compartilhamento
    @GetMapping("/shared-entities/{subjectId}")
    public SharedEntitiesDTO getSharedEntities(@PathVariable String subjectId);
    
    // Art. 18, VIII - Informação sobre possibilidade de não consentir e consequências
    @GetMapping("/consent/info/{subjectId}")
    public ConsentInfoDTO getConsentInfo(@PathVariable String subjectId);
    
    // Art. 18, IX - Revogação do consentimento (Art. 8, §5: gratuito e facilitado)
    @PostMapping("/consent/{subjectId}/withdraw")
    public void withdrawConsent(@PathVariable String subjectId, 
                                 @RequestParam String purpose);
    
    // Art. 18, §1 - Peticionamento perante ANPD
    @PostMapping("/petition/anpd")
    public void submitAnpdPetition(@RequestBody AnpdPetitionDTO dto);
    
    // Art. 18, §2 - Oposição a tratamento sem consentimento
    @PostMapping("/oppose/{subjectId}")
    public void opposeProcessing(@PathVariable String subjectId, 
                                  @RequestBody OppositionDTO dto);
    
    // Art. 19, §3 - Cópia eletrônica integral (consentimento/contrato)
    @GetMapping("/access/full-copy/{subjectId}")
    public FullCopyDTO getFullCopy(@PathVariable String subjectId);
    
    // ============ Art. 20 - Decisões Automatizadas ============
    @GetMapping("/automated-decision/review/{subjectId}")
    public AutomatedDecisionReviewDTO reviewAutomatedDecision(@PathVariable String subjectId);
    
    // ============ Art. 8 - Consentimento ============
    @GetMapping("/consent/{subjectId}")
    public ConsentHistoryDTO consentHistory(@PathVariable String subjectId);
    
    @PostMapping("/consent/{subjectId}/withdraw")
    public void withdrawConsent(@PathVariable String subjectId, 
                                 @RequestParam String purpose);
    
    // ============ Art. 46, 48 - Auditoria e Incidentes ============
    @GetMapping("/audit/access")
    public Page<AuditAccessRecordDTO> auditAccess(AuditSearchCriteria criteria);
    
    @PostMapping("/breach/notify")
    public void notifyBreach(@RequestBody BreachNotificationDTO dto);
    
    // ============ Art. 33 - Transferência Internacional ============
    @GetMapping("/international-transfers/{subjectId}")
    public List<InternationalTransferDTO> getInternationalTransfers(@PathVariable String subjectId);
    
    // ============ Art. 37, 38 - Registro e RIPD ============
    @GetMapping("/compliance/ropa")
    public byte[] downloadRopa();  // CSV download
    
    @GetMapping("/compliance/dpia")
    public byte[] downloadDpia();  // Markdown download
    
    @GetMapping("/compliance/data-mapping")
    public DataMappingDTO getDataMapping();
}
```

**Additional DTOs for new endpoints**:
```java
record ConfirmationDTO(String subjectId, boolean hasProcessing, List<String> purposes) {}
record SharedEntitiesDTO(String subjectId, List<SharedEntityDTO> entities) {}
record SharedEntityDTO(String name, String type, String purpose, String legalBasis) {}
record ConsentInfoDTO(boolean canRefuse, List<String> consequences) {}
record AnpdPetitionDTO(String subjectId, String description, String evidence) {}
record OppositionDTO(String subjectId, String legalBasis, String justification) {}
record FullCopyDTO(String subjectId, byte[] data, String format) {}
record AutomatedDecisionReviewDTO(String subjectId, String criteria, String logic, String impact) {}
record InternationalTransferDTO(String destinationCountry, String hypothesis, String safeguards, String legalBasis) {}
record DataMappingDTO(List<EntityMapping> entities, List<DataFlow> flows, List<ThirdParty> thirdParties) {}
```

**Security**: All endpoints require `ROLE_DPO` (Spring Security). Startup WARN if unsecured.

**OpenAPI**: Full OpenAPI 3.1 documentation via springdoc with LGPD article tags.

**Response Formats** (Art. 19, §2):
- Eletrônico seguro (JSON) - default
- Impresso - via Accept header
- Simplificado (imediato) vs Completo (15 dias)

### 6. ia-core-lgpd-view

**Purpose**: Vaadin 25.x UI for DPO compliance management.

**Package**: `com.ia.core.lgpd.view`

**Views**:
- `DpoDashboardView` - Overview: pending erasures, consent stats, audit alerts
- `ConsentManagementView` - Search/manage consent records, version history
- `AuditLogView` - Filterable audit log table (subject, entity, operation, date)
- `DataMappingView` - Visual data flow diagram from `data-mapping.json`
- `ErasureManagementView` - Track erasure requests, view reports
- `RetentionPolicyView` - Configure/view retention policies per entity
- `BreachNotificationView` - Create/manage breach notifications

**Pattern**: MVVM (ADR-008) with ViewModels, Translator (ADR-003) for all labels.

### 7. Build-Time Artifacts (Integrated)

#### APT Processor (in `ia-core-lgpd-model`)
Build-time annotation processor (JSR-269) generating compliance artifacts during `mvn compile`.

**Outputs** (to `target/generated-sources/annotations/ia/core/lgpd/`):

#### ropa.csv (Art. 37 - Registro de Atividades de Tratamento)
```csv
entity,data_subjects,legal_basis,special_basis,retention_period,retention_strategy,special_category,purpose,controller,dpo_contact
com.ia.biblia.model.Membro,cliente,7(I),EXPLICIT_CONSENT,P5Y,ANONYMIZE,true,"Gestao de membros","Igreja","dpo@igreja.org"
com.ia.biblia.model.Doacao,cliente,7(V),NONE,P10Y,DELETE,false,"Gestao financeira","Igreja","dpo@igreja.org"
```

#### dpia.md (Art. 38 - Relatorio de Impacto a Protecao de Dados)
```markdown
# Relatorio de Impacto a Protecao de Dados (RIPD) - Art. 38 LGPD

## 1. Atividades de Tratamento (Art. 37)
| Entidade | Titulares | Base Legal | Base Especial | Retencao | Estrategia | Categoria Especial |
|----------|-----------|------------|---------------|----------|------------|-------------------|
| Membro | cliente | 7(I) | EXPLICIT_CONSENT | P5Y | ANONYMIZE | sim |

## 2. Pontos de Acesso a Dados Pessoais
| Tipo | Membro | Categoria | Categoria Especial |
|------|--------|-----------|-------------------|
| MembroRepository | findByCpf | IDENTITY | nao |
| MembroService | getDadosSensiveis | HEALTH | sim |

## 3. Avaliacao de Necessidade e Proporcionalidade
(Preencher conforme Art. 38, §1)

## 4. Medidas de Seguranca (Art. 46)
- Criptografia em repouso: AES-256
- Criptografia em transito: TLS 1.3
- Pseudonimizacao: Implementada
- Controle de acesso: RBAC + ABAC
```

#### data-mapping.json (Complete data flow inventory for ANPD)

#### Maven Plugin Goals (in `ia-core-lgpd-service-model`)
Maven plugin integrated in service-model module for CI verification:

- `lgpd:ropa` - Generate ROPA CSV
- `lgpd:dpia` - Generate DPIA Markdown  
- `lgpd:datamap` - Generate data mapping JSON
- `lgpd:verify` - Verify compliance (fail build if validation gaps detected)

**Usage**:
```bash
# Generate all artifacts
mvn compile lgpd:ropa lgpd:dpia lgpd:datamap

# Verify compliance (CI gate)
mvn lgpd:verify
```

## Integration with ia-core Patterns

### Business Rule Chain (ADR-018)
```java
@Component
public class LgpdConsentValidationRule 
    implements BusinessRule<LgpdConsentContext> {
    
    @Override
    public String getCode() { return "LGPD_CONSENT_001"; }
    
    @Override
    public ValidationResult validate(LgpdConsentContext context) {
        // Verify consent exists, is valid, not withdrawn
        // Check granularity per Art. 8
        // Verify version matches current policy
    }
}
```

### Service Validator (ADR-019)
```java
@Service
public class MembroService {
    
    @Autowired
    private ServiceValidator<MembroDTO> validator;
    
    public MembroDTO cadastrar(MembroDTO dto) {
        validator.validate(dto, context -> {
            context.addRule(new LgpdConsentValidationRule());
            context.addRule(new LgpdDataMinimizationRule());
            context.addRule(new LgpdSpecialCategoryRule());
        });
        // ...
    }
}
```

### Translator (ADR-003)
All user-facing messages via `Translator` with keys:
- `lgpd.consent.required`
- `lgpd.erasure.success`
- `lgpd.access.denied`
- `lgpd.retention.applied`
- `lgpd.breach.notification.sent`

## Data Model Extensions

### Audit Log Table (lgpd_audit_access)
```sql
CREATE TABLE lgpd_audit_access (
    id BIGSERIAL PRIMARY KEY,
    subject_id VARCHAR(255) NOT NULL,
    entity_type VARCHAR(255) NOT NULL,
    field_name VARCHAR(255) NOT NULL,
    field_category VARCHAR(50) NOT NULL,
    special_category BOOLEAN NOT NULL,
    operation VARCHAR(20) NOT NULL,  -- READ, WRITE, DELETE, ANONYMIZE
    actor VARCHAR(255) NOT NULL,
    legal_basis VARCHAR(50),
    consent_version VARCHAR(20),
    ip_address INET,
    user_agent TEXT,
    timestamp TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    success BOOLEAN NOT NULL,
    error_message TEXT
);

CREATE INDEX idx_lgpd_audit_subject ON lgpd_audit_access(subject_id);
CREATE INDEX idx_lgpd_audit_timestamp ON lgpd_audit_access(timestamp);
CREATE INDEX idx_lgpd_audit_entity ON lgpd_audit_access(entity_type);
```

### Consent Table (lgpd_consent)
```sql
CREATE TABLE lgpd_consent (
    id BIGSERIAL PRIMARY KEY,
    subject_id VARCHAR(255) NOT NULL,
    purpose VARCHAR(255) NOT NULL,
    version VARCHAR(20) NOT NULL,
    legal_basis VARCHAR(50) NOT NULL,
    granted BOOLEAN NOT NULL,
    granted_at TIMESTAMPTZ NOT NULL,
    withdrawn_at TIMESTAMPTZ,
    withdrawal_method VARCHAR(50),
    ip_address INET,
    user_agent TEXT,
    metadata JSONB
);

CREATE UNIQUE INDEX idx_lgpd_consent_subject_purpose_version 
    ON lgpd_consent(subject_id, purpose, version);
```

### Forgettable Payload Table (lgpd_forgettable_payload)
```sql
CREATE TABLE lgpd_forgettable_payload (
    id BIGSERIAL PRIMARY KEY,
    subject_id VARCHAR(255) NOT NULL,
    field_key VARCHAR(255) NOT NULL,
    encrypted_value BYTEA NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    erased_at TIMESTAMPTZ,
    erased_by VARCHAR(255)
);

CREATE UNIQUE INDEX idx_lgpd_fp_subject_field 
    ON lgpd_forgettable_payload(subject_id, field_key) 
    WHERE erased_at IS NULL;
```

### Subject Key Table (lgpd_subject_key) - for crypto-shredding
```sql
CREATE TABLE lgpd_subject_key (
    id BIGSERIAL PRIMARY KEY,
    subject_id VARCHAR(255) NOT NULL UNIQUE,
    encrypted_key BYTEA NOT NULL,
    algorithm VARCHAR(50) NOT NULL DEFAULT 'AES-GCM',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    destroyed_at TIMESTAMPTZ,
    destroyed_by VARCHAR(255)
);
```

## Security Considerations

1. **Endpoints MUST be secured** - Starter logs WARN if `/lgpd/**` not protected
2. **Actor Resolution** - Integrate with Spring Security for audit trail
3. **Encryption** - Use `ia-core-crypto` for field-level encryption
4. **Key Management** - External KMS integration for crypto-shredding keys
5. **Audit Integrity** - Append-only audit log, tamper-evident

## Testing Strategy

Per ADR-012:
- **Unit Tests**: Annotations, validators, rules, converters
- **Integration Tests**: AOP advisor, REST endpoints, retention sweep
- **Testcontainers**: PostgreSQL for audit/erasure/retention flows
- **Contract Tests**: Generated ROPA/DPIA format validation

## Migration Path

1. Add `ia-core-lgpd-model` + `ia-core-lgpd-service-model` dependencies
2. Annotate domain entities (in `biblia-model`) with `@LgpdPersonalData`, `@LgpdLegalBasis`, etc.
3. Run `mvn compile` → review generated `ropa.csv`, `dpia.md`, `data-mapping.json` (from `ia-core-lgpd-model` APT processor)
4. Run `mvn lgpd:verify` → verify compliance (from `ia-core-lgpd-service-model` maven plugin)
5. Add `ia-core-lgpd-service` + `ia-core-lgpd-rest` dependencies
6. Apply Flyway migrations (copy from `ia-core-lgpd-model/src/main/resources/db/migration/`)
7. Configure `application.yml` (see Configuration in service/rest modules)
8. Secure `/lgpd/**` endpoints with Spring Security (require `ROLE_DPO`)
9. Implement `ErasureHandler` beans in `biblia-service` for each entity
10. Implement `SubjectDataProvider` beans in `biblia-service` for access export
11. Add `ia-core-lgpd-view` for DPO dashboard (optional)
12. Run integration tests

## LGPD vs GDPR Mapping Table (Complete from Official Law)

| LGPD Article | Title | GDPR Equivalent | Implementation in ia-core-lgpd |
|--------------|-------|-----------------|--------------------------------|
| **Art. 1** | Objetivo | Art. 1 | Module purpose |
| **Art. 2** | Fundamentos | Recitals | Validation rules (10 principles) |
| **Art. 3** | Âmbito territorial | Art. 3 | Territorial scope config |
| **Art. 4** | Exceções | Art. 2 | Annotations/validations |
| **Art. 5** | Definições | Art. 4 | `@LgpdPersonalData` categories |
| **Art. 6** | Princípios (10) | Art. 5 | Business Rules (ADR-018) |
| **Art. 7** | Bases legais (10) | Art. 6 | `@LgpdLegalBasis.LawfulBasis` |
| **Art. 8** | Consentimento | Art. 7 | `@LgpdConsent` + ConsentService |
| **Art. 9** | Informações ao titular | Art. 13-14 | Access export includes all |
| **Art. 10** | Legítimo interesse | Art. 6(1)(f) | `@LgpdLegalBasis.LEGITIMATE_INTEREST` + validation |
| **Art. 11** | Dados sensíveis | Art. 9 | `@LgpdPersonalData(specialCategory=true)` + SpecialCategoryBasis |
| **Art. 12** | Dados anonimizados | Recital 26 | `Storage.FORGETTABLE_PAYLOAD` + ANPD padrões |
| **Art. 13** | Pesquisa saúde pública | Art. 9(2)(j) | `Category.HEALTH_RESEARCH` |
| **Art. 14** | Crianças/adolescentes | Art. 8 | `Category.MINOR_DATA` + `LgpdMinorConsentRule` |
| **Art. 15** | Término tratamento | Art. 5(1)(e) | `@LgpdRetention` triggers |
| **Art. 16** | Eliminação/conservação | Art. 5(1)(e), 17 | `@LgpdRetention.Strategy` + exceções I-IV |
| **Art. 17** | Titularidade | Art. 17 | `@LgpdDataSubjects` |
| **Art. 18** | Direitos do titular (9) | Art. 15-22 | **9 REST endpoints** |
| **Art. 19** | Prazos e formatos | Art. 12, 15 | Simplificado (imediato) / Completo (15 dias) |
| **Art. 20** | Decisões automatizadas | Art. 22 | `/automated-decision/review` + auditoria ANPD |
| **Art. 21** | Não prejuízo | - | Validation rule |
| **Art. 22** | Tutela coletiva | Art. 80 | Out of scope |
| **Art. 23** | Poder público | Art. 6(1)(e) | `LgpdPublicSectorService` |
| **Art. 24** | Empresas públicas | - | Dual regime config |
| **Art. 25** | Formato interoperável | - | Data mapping JSON |
| **Art. 26** | Uso compartilhado público | - | Shared entities endpoint |
| **Art. 27** | Público→Privado | - | Consent + ANPD notification |
| **Art. 29-30** | ANPD powers | Art. 57-58 | Compliance endpoints |
| **Art. 33** | Transferência internacional (9) | Art. 44-49 | `@LgpdInternationalTransfer` 9 hipóteses |
| **Art. 34** | Avaliação adequação | Art. 45 | ANPD integration scaffold |
| **Art. 35-36** | Cláusulas/garantias | Art. 46 | Safeguards validation |
| **Art. 37** | Registro operações | Art. 30 | APT → `ropa.csv` |
| **Art. 38** | RIPD/DPIA | Art. 35 | APT → `dpia.md` (Art. 38 §1) |
| **Art. 39** | Operador | Art. 28 | SPI instructions |
| **Art. 40** | Padrões interoperabilidade | - | Data mapping + portability |
| **Art. 41** | Encarregado/DPO | Art. 37 | `@LgpdDpo` + public disclosure |
| **Art. 42-45** | Responsabilidade | Art. 24, 82 | Solidary liability evidence |
| **Art. 46** | Segurança | Art. 32 | Audit + Masking + Crypto |
| **Art. 47** | Boas práticas | Art. 40 | Certification scaffold |
| **Art. 48** | Comunicação incidente | Art. 33-34 | `/breach/notify` |
| **Art. 49-51** | Fiscalização | Art. 58 | ANPD integration |
| **Art. 52** | Sanções | Art. 83 | Out of scope (evidence support) |
| **Art. 53-54** | Processo administrativo | - | Out of scope |
| **Art. 55-59** | ANPD estrutura | - | Out of scope |
| **Art. 60-65** | Disposições finais | - | Vigência config |

### LGPD-Unique Articles (No GDPR Equivalent)

| LGPD Article | Unique Feature | Implementation |
|--------------|----------------|----------------|
| **Art. 7, X** | Proteção do crédito | `LawfulBasis.CREDIT_PROTECTION` |
| **Art. 18, IV** | Anonimização/Bloqueio/Eliminação | `RetentionStrategy.BLOCK` + `/anonymize` |
| **Art. 11, II, g** | Prevenção à fraude | `SpecialCategoryBasis.FRAUD_PREVENTION` |
| **Art. 14** | Melhor interesse criança | `LgpdMinorConsentRule` (6 §§) |
| **Art. 16, IV** | Uso exclusivo anonimizado | `RetentionStrategy.ANONYMIZE` |
| **Art. 20** | Revisão decisão automatizada | `/automated-decision/review` + auditoria ANPD |
| **Art. 23** | Transparência ativa poder público | `LgpdPublicSectorService` |
| **Art. 33, IX** | Transferência por bases Art. 7 | `LEGAL_BASIS_ART7` hypothesis |
| **Art. 41, §3** | Dispensa DPO por porte | `@LgpdDpo` optional config |
| **Art. 48** | Prazo razoável (não 72h) | Configurable breach notification |
| **Art. 52** | Sanções em Reais (2%, máx 50M) | Evidence generation for defense |