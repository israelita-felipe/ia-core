# LGPD Compliance in ia-core-security-service - Implementation Tasks

## Phase 1: Model (Annotations + Entities + APT Processor)

### Module: ia-core-security-service (package: com.ia.core.security.lgpd)

- [ ] T-001 Add LGPD model package to `ia-core-security-service` [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - `pom.xml` already has Spring Data JPA, Hibernate, Lombok, javax.annotation-api, google-auto-service
  - Package: `com.ia.core.security.lgpd.model` (entities), `com.ia.core.security.lgpd.annotations` (annotations), `com.ia.core.security.lgpd.processor` (APT)
  - Module: `ia-core-security-service` (existing)

- [ ] T-002 Implement LGPD Annotations (10 annotations) [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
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

- [ ] T-003 Implement JPA Entities in `ia-core-security-service/model` [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - `LgpdAuditAccess` - audit log table (extends LogOperation)
  - `LgpdConsent` - consent records with versioning
  - `LgpdForgettablePayload` - external PII store
  - `LgpdSubjectKey` - crypto-shredding keys
  - `RevocationRecord` - revocation propagation to third parties
  - All with `@SuperBuilder`, `@HasVersion`, TSID IDs (ADR-015, ADR-020, ADR-026)

- [ ] T-004 Implement Spring Data JPA Repositories in `ia-core-security-service` [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - `LgpdAuditAccessRepository`, `LgpdConsentRepository`, `LgpdForgettablePayloadRepository`, `LgpdSubjectKeyRepository`, `RevocationRecordRepository`
  - Custom queries for audit search, consent history

- [ ] T-005 Create Flyway Migrations in `ia-core-security-service` [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - `V__lgpd_consent.sql`, `V__lgpd_audit_access.sql`, `V__lgpd_forgettable_payload.sql`, `V__lgpd_subject_key.sql`, `V__revocation_record.sql`
  - Follow existing Flyway naming convention `V{version}000000__description.sql`

- [ ] T-006 Implement APT Processor (`LgpdAnnotationProcessor`) in `ia-core-security-service` [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - `META-INF/services/jakarta.annotation.processing.Processor`
  - Processes all 10 LGPD annotations
  - Generates 3 artifacts to `target/generated-sources/annotations/ia/core/security/lgpd/`
  - `ropa.csv` (Art. 37), `dpia.md` (Art. 38), `data-mapping.json`

- [ ] T-007 Generate `ropa.csv` (Art. 37) [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - Columns: entity, data_subjects, legal_basis, special_basis, retention_period, retention_strategy, special_category, purpose, controller, dpo_contact

- [ ] T-008 Generate `dpia.md` (Art. 38 - RIPD) [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - Sections: Processing activities, Access points, Necessity assessment, Security measures, Residual risks

- [ ] T-009 Generate `data-mapping.json` [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - Complete inventory: entities, fields, data flows, third parties

- [ ] T-010 Validation warnings [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - Special category without Art. 11 basis
  - Missing retention/erasable on personal data entities
  - Missing @LgpdDpo on application
  - Missing @LgpdAutomatedDecision on automated processing
  - Missing @LgpdInternationalTransfer on cross-border fields

- [ ] T-011 Processor unit tests [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - Compile test sources, verify generated content/format
  - Test warning emission

- [ ] T-012 Unit tests for annotations & entities [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - Retention policies, target types, default values
  - Entity builders, equals/hashCode, TSID generation

## Phase 2: Service Layer

### Module: ia-core-security-service (package: com.ia.core.security.lgpd.service)

- [ ] T-013 Add LGPD service package to `ia-core-security-service` [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - Depends on: `ia-core-business-rule-chain`, `ia-core-service-validator`, `ia-core-translator` (already dependencies)
  - Package: `com.ia.core.security.lgpd.service`

- [ ] T-014 Implement SPIs [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - `ErasureHandler`, `SubjectDataProvider`
  - `ForgettablePayloadStore`, `SubjectKeyStore`

- [ ] T-015 Implement Core Services [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - `LgpdErasureService` - handler discovery, ordering, execution, audit
  - `LgpdRetentionScheduler` - @Scheduled, reads @LgpdRetention
  - `LgpdConsentService` - record, query, withdraw, version tracking
  - `LgpdAccessService` - assembles dossier via SubjectDataProvider
  - `LgpdAuditService` - query audit log, compliance reports
  - `LgpdTransferService` - international transfer validation (Art. 33)
  - `RevocationPropagationService` - notify third parties of revocation

- [ ] T-016 Implement Base Handlers (JDBC) [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - `JdbcErasureHandler`, `JdbcRetentionTarget`, `JdbcSubjectDataProvider`
  - `JdbcForgettablePayloadStore`, `JdbcSubjectKeyStore`

- [ ] T-017 Implement Erasure Patterns [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - `ForgettablePayloadErasureHandler` (primary - Art. 18, IV)
  - `CryptoShreddingErasureHandler` (exception)
  - `CompositeSubjectErasureHandler`

- [ ] T-018 Business Rules (ADR-018) [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - `LgpdConsentValidationRule` (LGPD_CONSENT_001)
  - `LgpdDataMinimizationRule` (LGPD_MINIM_001)
  - `LgpdSpecialCategoryRule` (LGPD_SENS_001)
  - `LgpdMinorConsentRule` (LGPD_MINOR_001)
  - `LgpdRetentionComplianceRule` (LGPD_RET_001)
  - `LgpdAutomatedDecisionRule` (LGPD_AUTO_001) - Art. 20
  - `LgpdInternationalTransferRule` (LGPD_XFER_001) - Art. 33

- [ ] T-019 Service Validator Integration (ADR-019) [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - Dynamic validator registration for LGPD contexts
  - Configuration via ServiceConfig (ADR-004)

- [ ] T-020 Translator Integration (ADR-003) [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - Message keys: `lgpd.consent.required`, `lgpd.erasure.success`, etc.
  - pt_BR and en_US bundles

- [ ] T-021 Unit + Integration Tests (Testcontainers) [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - Erasure orchestration, retention sweep, consent lifecycle
  - Audit logging, masking, SPI implementations

## Phase 3: REST Layer

### Module: ia-core-rest (existing - extend AuthenticationBaseController)

- [ ] T-022 Extend `AuthenticationBaseController` with LGPD endpoints [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - All 9 Art. 18 rights endpoints under `/lgpd/**`
  - Art. 19 formats (simplificado/completo, eletrônico/impresso)
  - Art. 20 automated decision review
  - Art. 8 consent management
  - Art. 33 international transfers
  - Art. 37, 38 compliance downloads
  - Art. 46 audit, Art. 48 breach

- [ ] T-023 OpenAPI Documentation [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - springdoc-openapi annotations
  - LGPD article tags in operation descriptions
  - DTO schemas with examples

- [ ] T-024 Security Configuration [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - `SecurityFilterChain` for `/lgpd/**` requiring `ROLE_DPO`
  - `ActorResolver` bean (Spring Security principal)
  - Startup WARN if endpoints unsecured

- [ ] T-025 REST Integration Tests [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - All endpoints with Testcontainers
  - Security tests (403 without DPO role)
  - Masking verification (masked vs unmasked by role)

## Phase 4: View (Optional Vaadin DPO Dashboard)

### Module: ia-core-view (existing - optional)

- [ ] T-026 Implement DPO Dashboard Views (MVVM per ADR-008) - OPTIONAL [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - `DpoDashboardView` + `DpoDashboardViewModel`
  - `ConsentManagementView` + ViewModel
  - `AuditLogView` + ViewModel
  - `DataMappingView` + ViewModel
  - `ErasureManagementView` + ViewModel
  - `RetentionPolicyView` + ViewModel
  - `BreachNotificationView` + ViewModel

- [ ] T-027 Vaadin Components & Grids [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - Filterable, paginated grids (ListBaseController pattern ADR-009)
  - Translator integration for all labels (ADR-003)
  - CAMPOS constants for field binding (ADR-040)

- [ ] T-028 View Integration Tests [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - SpringUIUnitTest for ViewModels
  - E2E with TestBench for critical flows (ADR-039)

## Phase 5: Melhorias Baseadas em Literatura Review (Gaps G-001 a G-006)

### G-001: Técnicas formais de anonimização

- [ ] T-029 Especificar técnicas formais para cada estratégia de anonimização [UC-078] [RN-LGPD-003] [TC-LGPD-003] docs/use_cases/UC-078-eliminacao-anonimizacao-dados.md docs/business-rules/RN-LGPD-003-eliminacao-dados.md docs/test_cases/TC-LGPD-003-eliminacao-dados.md
  - ANONYMIZE: k-anonimato, generalização, perturbação (arXiv:2507.18360)
  - CRYPTO_SHRED: destruição de chave de criptografia, irreversibilidade
  - BLOCK: bloqueio reversível com metadata de retenção legal
  - DELETE: exclusão física com verificação de obrigações legais
  - Documentar em `docs/architecture/decisions/` como ADR específico de anonimização LGPD

- [ ] T-030 Implementar `AnonymizationStrategy` interface com implementações [UC-078] [RN-LGPD-003] [TC-LGPD-003] docs/use_cases/UC-078-eliminacao-anonimizacao-dados.md docs/business-rules/RN-LGPD-003-eliminacao-dados.md docs/test_cases/TC-LGPD-003-eliminacao-dados.md
  - `KAnonymityAnonymizationStrategy` (agregação, generalização)
  - `PerturbationAnonymizationStrategy` (ruído estatístico controlado)
  - `CryptoShreddingStrategy` (destruição de chave, irreversível)
  - `LegalRetentionBlockStrategy` (bloqueio reversível)

### G-002: Modelo de consentimento ISO/IEC TS 27560:2023

- [ ] T-031 Expandir entidade `LgpdConsent` com campos do padrão ISO/IEC TS 27560:2023 [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - `legalBasis` (base legal conforme Art. 7º LGPD)
  - `jurisdiction` (jurisdição aplicável)
  - `storageCondition` (condições de armazenamento, duração)
  - `consentStatus` (CONSENTIDO, REVOGADO, EXPIRADO)
  - `indicationMethod` (método de manifestação)
  - `indicationAtTime` (timestamp da manifestação)
  - `dataProcessor` (processador de dados, se houver)
  - `storageDuration` (duração de armazenamento)

- [ ] T-032 Implementar `ConsentRecordDTO` seguindo estrutura ISO/IEC TS 27560:2023 [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - Campos obrigatórios: dataSubject, dataController, applicableLaw, legalBasis, process, purpose, personalData
  - Campos opcionais: dataProcessor, jurisdiction, storageCondition, notice, impactAssessment

### G-003: Propagação de revogação a terceiros (gap crítico)

- [ ] T-033 Implementar `RevocationPropagationService` [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - Notificar terceiros/processadores quando consentimento é revogado
  - Registro imutável de revogação em `RevocationRecord`
  - Endpoint REST para webhook de revogação (terceiros se inscrevem)
  - Retry com backoff exponencial para notificações falhas

- [ ] T-034 Integrar revogação no fluxo de consentimento (UC-076) [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - Ao revogar consentimento, disparar propagação automática a terceiros
  - Log de auditoria da revogação com indicação de terceiros notificados
  - Falha na propagação não impede a revogação local (é registrada para retry posterior)

### G-004: Integração com módulo de segurança existente

- [ ] T-035 Estender `LogOperationService` (ia-core-security-service) para auditoria LGPD [UC-077] [RN-LGPD-002] [TC-LGPD-002] docs/use_cases/UC-077-gerenciar-auditoria-acesso.md docs/business-rules/RN-LGPD-002-auditoria-acesso.md docs/test_cases/TC-LGPD-002-auditoria-acesso.md
  - `LgpdAuditAccess` herda ou envolve `LogOperation`
  - Reutilizar infraestrutura de auditoria existente
  - Não duplicar infraestrutura de log

- [ ] T-036 Integrar `ContextRegistry` para contexto de consentimento [UC-077] [RN-LGPD-002] [TC-LGPD-002] docs/use_cases/UC-077-gerenciar-auditoria-acesso.md docs/business-rules/RN-LGPD-002-auditoria-acesso.md docs/test_cases/TC-LGPD-002-auditoria-acesso.md
  - `LgpdConsentContextProvider` implementa `ContextProvider`
  - Disponibilizar dados de consentimento no contexto de segurança
  - Disponível para filtros de auditoria e validação de acesso

### G-005: Privacy Decision Records

- [ ] T-037 Implementar `PrivacyDecisionRecord` para seleção de estratégias de privacidade [UC-078] [RN-LGPD-003] [TC-LGPD-003] docs/use_cases/UC-078-eliminacao-anonimizacao-dados.md docs/business-rules/RN-LGPD-003-eliminacao-dados.md docs/test_cases/TC-LGPD-003-eliminacao-dados.md
  - Registro de decisão: estratégia escolhida, tipo de dado, base legal, trade-off utilidade/privacidade
  - Armazenamento imutável para auditoria perante ANPD
  - Endpoint para consulta de decision records por entidade/campo

### G-006: RAG/LLM para derivação de requisitos LGPD

- [ ] T-038 Avaliar viabilidade de RAG para derivação automática de CDU/RN/TC a partir da Lei 13.709/2018 [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
  - Prototipo: carregar texto da LGPD em vetor store
  - Gerar CDUs, RNs, TCs a partir de artigos específicos da lei
  - Validar com especialistas em LGPD (gap requer validação humana)
  - Documentar como ferramenta de suporte, não substituição de especificação manual

## Definition of Done per Task

- [ ] T-039 Code compiles (`mvn compile -pl ia-core-security-service`) [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
- [ ] T-040 Unit tests pass (`mvn test -pl ia-core-security-service`) [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
- [ ] T-041 Integration tests pass (`mvn verify -pl ia-core-security-service`) [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
- [ ] T-042 Coverage ≥ 85% (`mvn jacoco:report -pl ia-core-security-service`) [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
- [ ] T-043 Javadoc complete (no missing public API docs) [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
- [ ] T-044 Spotless formatting applied [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md
- [ ] T-045 ADR updated if architectural decision changed [UC-076] [RN-LGPD-001] [TC-LGPD-001] docs/use_cases/UC-076-gerenciar-consentimento-titular.md docs/business-rules/RN-LGPD-001-consentimento-titular.md docs/test_cases/TC-LGPD-001-consentimento-titular.md

## Dependencies Between Tasks

```
T-001..012 (model + annotations + processor)
    → T-013..021 (service layer)
    → T-022..025 (REST layer)
    → T-026..028 (view layer - optional)

T-029..030 (G-001: anonimização formal) → depende de T-003 (entidades)
T-031..032 (G-002: consentimento ISO 27560) → depende de T-003 (entidades)
T-033..034 (G-003: propagação de revogação) → depende de T-015 (serviços)
T-035..036 (G-004: integração segurança) → depende de T-015 (serviços)
T-037 (G-005: decision records) → depende de T-021 (testes)
T-038 (G-006: RAG/LLM) → independente, avaliação de viabilidade

Definition of Done after all implementation complete