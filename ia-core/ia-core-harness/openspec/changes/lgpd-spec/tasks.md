# LGPD Compliance Module - Implementation Tasks

## Phase 1: Build-Time (Annotations + Processor + Maven Plugin)

### Module: ia-core-lgpd-model (includes annotations + APT processor)

- [ ] **TASK-001**: Create Maven module `ia-core-lgpd-model`
  - `../../../../pom.xml` with Java 21, Spring Data JPA, Hibernate, Lombok, javax.annotation-api, google-auto-service
  - Package: `com.ia.core.lgpd.model` (entities), `com.ia.core.lgpd.annotations` (annotations), `com.ia.core.lgpd.processor` (APT)
  - Module name: `ia-core-lgpd-model`

- [ ] **TASK-002**: Implement LGPD Annotations (10 annotations)
  - `@LgpdPersonalData` - category, specialCategory, storage, pseudonymized
  - `@LgpdDataSubjects` - categories[]
  - `@LgpdLegalBasis` - LawfulBasis (incl. CREDIT_PROTECTION), SpecialCategoryBasis
  - `@LgpdRetention` - period, strategy (DELETE/ANONYMIZE/BLOCK), legalBasis
  - `@LgpdErasable` - strategy (incl. FORGETTABLE, CRYPTO_SHRED), order, dependsOn
  - `@LgpdConsent` - purpose, version, granular, revocable, withdrawalMethod, highlightedClause, proofBurdenOnController
  - `@LgpdDpo` - name, email, phone, address, publiclyDisclosed
  - `@LgpdAutomatedDecision` - description, criteria, affectsInterests (Art. 20)
  - `@LgpdInternationalTransfer` - destinationCountry, hypothesis (9), safeguards (Art. 33)
  - All with Javadoc referencing LGPD articles

- [ ] **TASK-003**: Implement JPA Entities
  - `LgpdAuditAccess` - audit log table
  - `LgpdConsent` - consent records with versioning
  - `LgpdForgettablePayload` - external PII store
  - `LgpdSubjectKey` - crypto-shredding keys
  - All with `@SuperBuilder`, `@HasVersion`, TSID IDs (ADR-015, ADR-020, ADR-026)

- [ ] **TASK-004**: Implement Spring Data JPA Repositories
  - `LgpdAuditAccessRepository`, `LgpdConsentRepository`, etc.
  - Custom queries for audit search, consent history

- [ ] **TASK-005**: Create Flyway Migrations (in `ia-core-lgpd-model`)
  - `V1__lgpd_audit_access.sql`
  - `V2__lgpd_consent.sql`
  - `V3__lgpd_forgettable_payload.sql`
  - `V4__lgpd_subject_key.sql`
  - Reference only - adopter copies to own sequence

- [ ] **TASK-006**: Implement APT Processor (`LgpdAnnotationProcessor`)
  - `../../../../pom.xml` with javax.annotation-api, google-auto-service (in model module)
  - `META-INF/services/javax.annotation.processing.Processor`
  - Processes all 10 LGPD annotations
  - Generates 3 artifacts to `target/generated-sources/annotations/ia/core/lgpd/`

- [ ] **TASK-007**: Generate `ropa.csv` (Art. 37)
  - Columns: entity, data_subjects, legal_basis, special_basis, retention_period, retention_strategy, special_category, purpose, controller, dpo_contact

- [ ] **TASK-008**: Generate `dpia.md` (Art. 38 - RIPD)
  - Sections: Processing activities, Access points, Necessity assessment, Security measures, Residual risks

- [ ] **TASK-009**: Generate `data-mapping.json`
  - Complete inventory: entities, fields, data flows, third parties

- [ ] **TASK-010**: Validation warnings
  - Special category without Art. 11 basis
  - Missing retention/erasable on personal data entities
  - Missing @LgpdDpo on application
  - Missing @LgpdAutomatedDecision on automated processing
  - Missing @LgpdInternationalTransfer on cross-border fields

- [ ] **TASK-011**: Processor unit tests
  - Compile test sources, verify generated content/format
  - Test warning emission

- [ ] **TASK-012**: Unit tests for annotations & entities
  - Retention policies, target types, default values
  - Entity builders, equals/hashCode, TSID generation

### Module: ia-core-lgpd-service-model (includes Maven Plugin)

- [ ] **TASK-013**: Create Maven module `ia-core-lgpd-service-model`
  - `../../../../pom.xml` with Jakarta Validation, Lombok, Jackson, maven-plugin-api, maven-plugin-annotations
  - Package: `com.ia.core.lgpd.service.model` (DTOs), `com.ia.core.lgpd.maven` (plugin)
  - Module name: `ia-core-lgpd-service-model`

- [ ] **TASK-014**: Implement DTOs (records)
  - `ErasureRequestDTO`, `ErasureReportDTO`
  - `AccessExportDTO`, `ExportedFieldDTO`, `PortabilityDTO`
  - `RectificationDTO`
  - `ConsentRecordDTO`, `ConsentHistoryDTO`
  - `AuditAccessRecordDTO`, `AuditSearchCriteria`
  - `BreachNotificationDTO`
  - `ConfirmationDTO`, `SharedEntitiesDTO`, `ConsentInfoDTO`, `AnpdPetitionDTO`, `OppositionDTO`, `FullCopyDTO`, `AutomatedDecisionReviewDTO`, `InternationalTransferDTO`, `DataMappingDTO`
  - All with `@LgpdPersonalData` on fields for masking

- [ ] **TASK-015**: Implement Maven Plugin (`LgpdMavenPlugin`)
  - Goals: `lgpd:ropa`, `lgpd:dpia`, `lgpd:datamap`, `lgpd:verify`
  - Reads annotations from `ia-core-lgpd-model` + DTOs from this module
  - `verify` fails build on validation warnings
  - Integration with `ia-core-lgpd-processor` output

- [ ] **TASK-016**: Maven Plugin unit tests
  - Test goal execution
  - Test verify goal failure on gaps

## Phase 2: Service & REST & View

### Module: ia-core-lgpd-service

- [ ] **TASK-017**: Create Maven module `ia-core-lgpd-service`
  - Depends on: `ia-core-lgpd-model`, `ia-core-lgpd-service-model`
  - `ia-core-business-rule-chain`, `ia-core-service-validator`, `ia-core-translator`
  - Package: `com.ia.core.lgpd.service`

- [ ] **TASK-018**: Implement SPIs
  - `ErasureHandler`, `SubjectDataProvider`
  - `ForgettablePayloadStore`, `SubjectKeyStore`

- [ ] **TASK-019**: Implement Core Services
  - `LgpdErasureService` - handler discovery, ordering, execution, audit
  - `LgpdRetentionScheduler` - @Scheduled, reads @LgpdRetention
  - `LgpdConsentService` - record, query, withdraw, version tracking
  - `LgpdAccessService` - assembles dossier via SubjectDataProvider
  - `LgpdAuditService` - query audit log, compliance reports

- [ ] **TASK-020**: Implement Base Handlers (JDBC)
  - `JdbcErasureHandler`, `JdbcRetentionTarget`, `JdbcSubjectDataProvider`
  - `JdbcForgettablePayloadStore`, `JdbcSubjectKeyStore`

- [ ] **TASK-021**: Implement Erasure Patterns
  - `ForgettablePayloadErasureHandler` (primary - Art. 18, IV)
  - `CryptoShreddingErasureHandler` (exception)
  - `CompositeSubjectErasureHandler`

- [ ] **TASK-022**: Business Rules (ADR-018)
  - `LgpdConsentValidationRule` (LGPD_CONSENT_001)
  - `LgpdDataMinimizationRule` (LGPD_MINIM_001)
  - `LgpdSpecialCategoryRule` (LGPD_SENS_001)
  - `LgpdMinorConsentRule` (LGPD_MINOR_001)
  - `LgpdRetentionComplianceRule` (LGPD_RET_001)
  - `LgpdAutomatedDecisionRule` (LGPD_AUTO_001) - Art. 20
  - `LgpdInternationalTransferRule` (LGPD_XFER_001) - Art. 33

- [ ] **TASK-023**: Service Validator Integration (ADR-019)
  - Dynamic validator registration for LGPD contexts
  - Configuration via ServiceConfig (ADR-004)

- [ ] **TASK-024**: Translator Integration (ADR-003)
  - Message keys: `lgpd.consent.required`, `lgpd.erasure.success`, etc.
  - pt_BR and en_US bundles

- [ ] **TASK-025**: Unit + Integration Tests (Testcontainers)
  - Erasure orchestration, retention sweep, consent lifecycle
  - Audit logging, masking, SPI implementations

### Module: ia-core-lgpd-rest

- [ ] **TASK-026**: Create Maven module `ia-core-lgpd-rest`
  - Depends on: `ia-core-lgpd-service`, `ia-core-lgpd-service-model`
  - Spring Boot Web, Security, Validation, springdoc-openapi
  - Package: `com.ia.core.lgpd.rest`

- [ ] **TASK-027**: Implement `LgpdController` (20+ endpoints)
  - All 9 Art. 18 rights endpoints
  - Art. 19 formats (simplificado/completo, eletrônico/impresso)
  - Art. 20 automated decision review
  - Art. 8 consent management
  - Art. 33 international transfers
  - Art. 37, 38 compliance downloads
  - Art. 46 audit, Art. 48 breach

- [ ] **TASK-028**: OpenAPI Documentation
  - springdoc-openapi annotations
  - LGPD article tags in operation descriptions
  - DTO schemas with examples

- [ ] **TASK-029**: Security Configuration
  - `SecurityFilterChain` for `/lgpd/**` requiring `ROLE_DPO`
  - `ActorResolver` bean (Spring Security principal)
  - Startup WARN if endpoints unsecured

- [ ] **TASK-030**: Masking Configuration
  - Logback `%lgpdmsg` converter
  - Jackson `LgpdMaskingSerializer` with role-based unmasking
  - Brazilian mask types: CPF, CNPJ, CNS, TITULO_ELEITORAL, CNH, PIS_PASEP

- [ ] **TASK-031**: REST Integration Tests
  - All endpoints with Testcontainers
  - Security tests (403 without DPO role)
  - Masking verification (masked vs unmasked by role)

### Module: ia-core-lgpd-view

- [ ] **TASK-032**: Create Maven module `ia-core-lgpd-view`
  - Depends on: `ia-core-lgpd-rest`, `ia-core-lgpd-service-model`
  - Vaadin 25.x, Spring Boot Vaadin starter
  - Package: `com.ia.core.lgpd.view`

- [ ] **TASK-033**: Implement DPO Dashboard Views (MVVM per ADR-008)
  - `DpoDashboardView` + `DpoDashboardViewModel`
  - `ConsentManagementView` + ViewModel
  - `AuditLogView` + ViewModel
  - `DataMappingView` + ViewModel
  - `ErasureManagementView` + ViewModel
  - `RetentionPolicyView` + ViewModel
  - `BreachNotificationView` + ViewModel

- [ ] **TASK-034**: Vaadin Components & Grids
  - Filterable, paginated grids (ListBaseController pattern ADR-009)
  - Translator integration for all labels (ADR-003)
  - CAMPOS constants for field binding (ADR-040)

- [ ] **TASK-035**: View Integration Tests
  - SpringUIUnitTest for ViewModels
  - E2E with TestBench for critical flows (ADR-039)

## Phase 3: Polish & Documentation

- [ ] **TASK-036**: Javadoc for all public APIs (ADR-014)
- [ ] **TASK-037**: JMH benchmarks in `ia-core-lgpd-benchmark` (optional module)
  - Audit overhead < 1µs async, < 10µs sync
  - Erasure throughput, retention sweep performance
- [ ] **TASK-038**: Migration Guide
  - From manual LGPD to ia-core-lgpd
  - Step-by-step for each module
- [ ] **TASK-039**: Module ADRs (ADR-001 through ADR-010 equivalent)
  - Annotations as source of truth
  - Async audit sink
  - Build-time/runtime separation
  - Erasure handler orchestration
  - Retention via @Scheduled
  - Forgettable payload primary pattern
  - etc.
- [ ] **TASK-040**: Verify 85%+ test coverage (JaCoCo)
- [ ] **TASK-041**: Spotless formatting, dependency convergence

## Definition of Done per Task

- [ ] Code compiles (`mvn compile`)
- [ ] Unit tests pass (`mvn test`)
- [ ] Integration tests pass (`mvn verify -Dspring-lgpd.it=true`)
- [ ] Coverage ≥ 85% (`mvn jacoco:report`)
- [ ] Javadoc complete (no missing public API docs)
- [ ] Spotless formatting applied
- [ ] ADR updated if architectural decision changed

## Dependencies Between Tasks

```
TASK-001..012 (model + annotations + processor)
    → TASK-013..016 (service-model + maven plugin)
    → TASK-017..025 (service)
    → TASK-026..031 (rest)
    → TASK-032..035 (view)
    → TASK-036..041 (polish)

TASK-042..043 (G-001: anonimização formal) → depende de TASK-003 (entidades)
TASK-044..045 (G-002: consentimento ISO 27560) → depende de TASK-003 (entidades)
TASK-046..047 (G-003: propagação de revogação) → depende de TASK-019 (serviços)
TASK-048..049 (G-004: integração segurança) → depende de TASK-019 (serviços)
TASK-050 (G-005: decision records) → depende de TASK-025 (testes)
TASK-051 (G-006: RAG/LLM) → independente, avaliação de viabilidade

TASK-036..041 (polish) after all implementation complete
TASK-042..051 (literature review gaps) after core implementation, before polish
```

## Milestones

| Milestone | Target | Deliverable |
|-----------|--------|-------------|
| M1: Model + Processor | Week 3 | `mvn compile` generates ropa.csv, dpia.md, data-mapping.json |
| M2: Service Model + Plugin | Week 4 | DTOs + `mvn lgpd:verify` working |
| M3: Service Layer | Week 6 | Erasure, Retention, Consent, Access services working |
| M4: REST Endpoints | Week 8 | All 20+ endpoints + security + masking |
| M5: Vaadin Views | Week 10 | DPO Dashboard, Consent, Audit, Data Mapping UIs |
| M6: Release Ready | Week 11 | 85% coverage, docs, benchmarks, migration guide |

## Risk Mitigation

| Risk | Likelihood | Impact | Mitigation |
|------|------------|--------|------------|
| ANPD changes regulation | Medium | High | Versioned annotations, modular design |
| Spring Boot 4.x breaking changes | Low | Medium | Test against Spring Boot 3.5+ and 4.0+ |
| Performance regression | Low | High | JMH benchmarks in CI, async-by-default |
| Adopter doesn't secure endpoints | High | Critical | Startup WARN, documentation, example security config |
| Flyway migration conflicts | Medium | Medium | Model migrations as reference only, not auto-applied |

## Phase 4: Melhorias Baseadas em Literatura Review (Gaps G-001 a G-006)

### G-001: Técnicas formais de anonimização

- [ ] **TASK-042**: Especificar técnicas formais para cada estratégia de anonimização
  - ANONYMIZE: k-anonimato, generalização, perturbação (arXiv:2507.18360)
  - CRYPTO_SHRED: destruição de chave de criptografia, irreversibilidade
  - BLOCK: bloqueio reversível com metadata de retenção legal
  - DELETE: exclusão física com verificação de obrigações legais
  - Documentar em `docs/architecture/decisions/` como ADR específico de anonimização LGPD

- [ ] **TASK-043**: Implementar `AnonymizationStrategy` interface com implementações
  - `KAnonymityAnonymizationStrategy` (agregação, generalização)
  - `PerturbationAnonymizationStrategy` (ruído estatístico controlado)
  - `CryptoShreddingStrategy` (destruição de chave, irreversível)
  - `LegalRetentionBlockStrategy` (bloqueio reversível)

### G-002: Modelo de consentimento ISO/IEC TS 27560:2023

- [ ] **TASK-044**: Expandir entidade `LgpdConsent` com campos do padrão ISO/IEC TS 27560:2023
  - `legalBasis` (base legal conforme Art. 7º LGPD)
  - `jurisdiction` (jurisdição aplicável)
  - `storageCondition` (condições de armazenamento, duração)
  - `consentStatus` (CONSENTIDO, REVOGADO, EXPIRADO)
  - `indicationMethod` (método de manifestação)
  - `indicationAtTime` (timestamp da manifestação)
  - `dataProcessor` (processador de dados, se houver)
  - `storageDuration` (duração de armazenamento)

- [ ] **TASK-045**: Implementar `ConsentRecordDTO` seguindo estrutura ISO/IEC TS 27560:2023
  - Campos obrigatórios: dataSubject, dataController, applicableLaw, legalBasis, process, purpose, personalData
  - Campos opcionais: dataProcessor, jurisdiction, storageCondition, notice, impactAssessment

### G-003: Propagação de revogação a terceiros (gap crítico)

- [ ] **TASK-046**: Implementar `RevocationPropagationService`
  - Notificar terceiros/processadores quando consentimento é revogado
  - Registro imutável de revogação em `RevocationRecord`
  - Endpoint REST para webhook de revogação (terceiros se inscrevem)
  - Retry com backoff exponencial para notificações falhas

- [ ] **TASK-047**: Integrar revogação no fluxo de consentimento (UC-LGPD-001)
  - Ao revogar consentimento, disparar propagação automática a terceiros
  - Log de auditoria da revogação com indicação de terceiros notificados
  - Falha na propagação não impede a revogação local (é registrada para retry posterior)

### G-004: Integração com módulo de segurança existente

- [ ] **TASK-048**: Estender `LogOperationService` (ia-core-security-service) para auditoria LGPD
  - `LgpdAuditAccess` herda ou envolve `LogOperation`
  - Reutilizar infraestrutura de auditoria existente
  - Não duplicar infraestrutura de log

- [ ] **TASK-049**: Integrar `ContextRegistry` para contexto de consentimento
  - `LgpdConsentContextProvider` implementa `ContextProvider`
  - Disponibilizar dados de consentimento no contexto de segurança
  - Disponível para filtros de auditoria e validação de acesso

### G-005: Privacy Decision Records

- [ ] **TASK-050**: Implementar `PrivacyDecisionRecord` para seleção de estratégias de privacidade
  - Registro de decisão: estratégia escolhida, tipo de dado, base legal, trade-off utilidade/privacidade
  - Armazenamento imutável para auditoria perante ANPD
  - Endpoint para consulta de decision records por entidade/campo

### G-006: RAG/LLM para derivação de requisitos LGPD

- [ ] **TASK-051**: Avaliar viabilidade de RAG para derivação automática de CDU/RN/TC a partir da Lei 13.709/2018
  - Prototipo: carregar texto da LGPD em vetor store
  - Gerar CDUs, RNs, TCs a partir de artigos específicos da lei
  - Validar com especialistas em LGPD (gap requer validação humana)
  - Documentar como ferramenta de suporte, não substituição de especificação manual

