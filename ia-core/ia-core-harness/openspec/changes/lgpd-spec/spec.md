# LGPD Compliance Module for ia-core Framework

## Change Proposal

**Change ID**: lgpd-spec
**Status**: Proposed
**Date**: 2026-10-09
**Author**: israel

## Problem Statement

The **ia-core framework** currently lacks built-in support for LGPD (Lei Geral de Proteção de Dados - Brazil's General Data Protection Law) compliance. Applications built on top of ia-core must implement LGPD requirements manually, leading to:
- Inconsistent compliance implementations across applications
- Duplicated effort in building data protection features
- Risk of non-compliance with Brazilian data protection law
- No standardized patterns for data subject rights, consent management, data retention, and audit logging

**Context**: ia-core is a modular Java framework that provides reusable components for enterprise applications. This change adds LGPD compliance capabilities as a new set of framework modules that applications can depend on.

## Context & Research Summary

Based on analysis of:
- **Lei 13.709/2018 (LGPD)** - Texto compilado oficial do Planalto (incluindo alterações da Lei 13.853/2019 e Lei 15.352/2026)
- **8 arXiv papers** (2020-2026) covering LGPD, anonymization, data minimization, cross-border compliance
- **Spring GDPR libraries** (spring-gdpr, smartmask-spring-boot-starter)
- **LGPD Checklist for Developers** (community best practices)
- **ANPD (Autoridade Nacional de Proteção de Dados)** technical guidelines

Key findings from **official LGPD text**:
1. **LGPD ≠ GDPR**: Solutions for GDPR cannot be directly adapted for LGPD (Elger & Santander, 2023 - 65 studies analyzed)
2. **Fundamentos (Art. 2)**: Privacidade, autodeterminação informativa, liberdade de expressão, inviolabilidade da intimidade, desenvolvimento econômico, livre iniciativa, direitos humanos
3. **Princípios (Art. 6)**: Finalidade, adequação, necessidade, livre acesso, qualidade dos dados, transparência, segurança, prevenção, não discriminação, responsabilização
4. **Bases Legais (Art. 7)**: 10 hipóteses - Consentimento, Obrigação legal, Políticas públicas, Pesquisa, Contrato, Exercício regular de direitos, Proteção da vida, Tutela da saúde, Legítimo interesse, **Proteção do crédito (Art. 7, X - único no LGPD)**
5. **Dados Sensíveis (Art. 11)**: Origem racial/étnica, convicção religiosa, opinião política, filiação sindical, saúde, vida sexual, genético, biométrico - com bases específicas no Art. 11
6. **Crianças/Adolescentes (Art. 14)**: Melhor interesse, consentimento específico dos pais/responsável, não condicionamento, verificação de idade
7. **Término do Tratamento (Art. 15-16)**: Eliminação após término, exceções para conservação (obrigação legal, pesquisa, transferência, uso exclusivo anonimizado)
8. **Direitos do Titular (Art. 18)**: 9 direitos - Confirmação, Acesso, Correção, **Anonimização/Bloqueio/Eliminação (Art. 18, IV - único no LGPD)**, Portabilidade, Eliminação (consentimento), Informação compartilhamento, Informação não consentimento, Revogação
9. **Decisões Automatizadas (Art. 20)**: Direito à revisão, explicação de critérios, auditoria pela ANPD
10. **Tratamento pelo Poder Público (Cap. IV)**: Finalidade pública, transparência, encarregado obrigatório, uso compartilhado restrito
11. **Transferência Internacional (Art. 33)**: 9 hipóteses - adequação, garantias (cláusulas, BCR, selos), cooperação jurídica, proteção da vida, autorização ANPD, acordo internacional, política pública, consentimento específico, bases legais Art. 7
12. **Agentes (Art. 37-41)**: Registro de operações, RIPD (Art. 38), instruções controlador→operador, **Encarregado/DPO obrigatório (Art. 41)**
13. **Responsabilidade (Art. 42-45)**: Responsabilidade solidária, ônus da prova, resposta a incidentes (Art. 48), sanções (Art. 52 - até 2% faturamento, máx R$ 50M)
14. **ANPD (Art. 55-59)**: Competências, fiscalização, processo administrativo, sanções, conselho nacional

## Proposed Solution

Create an **LGPD Compliance Module** for the **ia-core framework** following the **ia-core 5-layer domain pattern** (`ia-core-lgpd-{model,service-model,service,rest,view}`) with build-time capabilities integrated. This module will be part of the ia-core framework, allowing any application built on top of ia-core to use LGPD compliance features by simply adding the appropriate dependencies.

### Module Structure (5 Modules)

```
ia-core-lgpd/
├── ia-core-lgpd-model/              # JPA entities + 10 LGPD annotations + APT processor + tests (framework module)
├── ia-core-lgpd-service-model/      # DTOs + Maven Plugin (lgpd:ropa, lgpd:dpia, lgpd:datamap, lgpd:verify) + tests (framework module)
├── ia-core-lgpd-service/            # Business logic, rules (ADR-018), validators (ADR-019) + tests (framework module)
├── ia-core-lgpd-rest/               # REST controllers (20+ endpoints), OpenAPI, security + tests (framework module)
└── ia-core-lgpd-view/               # Vaadin views (DPO dashboard), MVVM + tests (framework module)
```

**Framework Integration**: Applications (e.g., Biblia) will add these modules as dependencies and implement SPIs (`ErasureHandler`, `SubjectDataProvider`) to customize LGPD behavior for their domain entities.

### 1. ia-core-lgpd-model (Annotations + Entities + APT Processor)
- **10 LGPD Annotations**: `@LgpdPersonalData`, `@LgpdDataSubjects`, `@LgpdLegalBasis`, `@LgpdRetention`, `@LgpdErasable`, `@LgpdConsent`, `@LgpdDpo`, `@LgpdAutomatedDecision`, `@LgpdInternationalTransfer`
- **JPA Entities**: `LgpdAuditAccess`, `LgpdConsent`, `LgpdForgettablePayload`, `LgpdSubjectKey`
- **Flyway Migrations**: Reference SQL for all tables
- **Repositories**: Spring Data JPA interfaces
- **APT Processor**: Generates `ropa.csv` (Art. 37), `dpia.md` (Art. 38), `data-mapping.json` during `mvn compile`

### 2. ia-core-lgpd-service-model (DTOs + Maven Plugin)
- **DTO Records**: 20+ records for all REST payloads
- **Maven Plugin**: Goals `lgpd:ropa`, `lgpd:dpia`, `lgpd:datamap`, `lgpd:verify` (CI gate)

### 3. ia-core-lgpd-service (Business Logic)
- **Services**: `LgpdErasureService`, `LgpdRetentionScheduler`, `LgpdConsentService`, `LgpdAccessService`, `LgpdAuditService`
- **SPIs**: `ErasureHandler`, `SubjectDataProvider`, `ForgettablePayloadStore`, `SubjectKeyStore` - Applications implement these to customize LGPD behavior for their domain entities
- **Business Rules (ADR-018)**: 7 LGPD-specific rules that applications can extend
- **Service Validators (ADR-019)**: Dynamic LGPD validation registration
- **Translator (ADR-003)**: All messages via `lgpd.*` keys (pt_BR/en_US) - Applications can override translations

### 4. ia-core-lgpd-rest (REST Endpoints)
- **20+ Endpoints**: All 9 Art. 18 rights + Art. 19, 20, 33, 37, 38, 46, 48
- **Security**: `ROLE_DPO` required, startup WARN if unsecured
- **OpenAPI**: Full documentation with LGPD article tags
- **Masking**: Logback + Jackson with Brazilian types (CPF, CNPJ, CNS, Título, CNH, PIS)

### 5. ia-core-lgpd-view (Vaadin DPO Dashboard)
- **7 Views**: Dashboard, Consent, Audit, Data Mapping, Erasure, Retention, Breach
- **Pattern**: MVVM (ADR-008) with ViewModels, Translator, CAMPOS (ADR-040)
- **Integration**: Applications can extend views or create custom DPO dashboards using framework components

## Scope

### In Scope
- **ia-core-lgpd-model**: Framework module with LGPD annotations, JPA entities, APT processor, and tests
- **ia-core-lgpd-service-model**: Framework module with DTOs and Maven Plugin for compliance verification
- **ia-core-lgpd-service**: Framework module with business logic, SPIs for application customization
- **ia-core-lgpd-rest**: Framework module with REST endpoints and security
- **ia-core-lgpd-view**: Framework module with Vaadin DPO dashboard components
- Integration with existing ia-core patterns (Business Rule Chain ADR-018, Service Validator ADR-019, Translator ADR-003)
- Support for Spring Boot 3.x and Java 21 (per ADR-022)
- SPIs for applications to customize LGPD behavior for their domain entities

### Out of Scope
- Legal advice or certification
- ANPD direct API integration (scaffolding only)
- Article 7 consent full workflow (deferred to future minor)
- Article 20 automated decision review (deferred)
- Cross-border transfer mechanisms (scaffolding only)
- LGPD-specific sanctions calculation
- Application-specific LGPD implementations (these are the responsibility of applications using the framework)

## Success Criteria

1. **Build-time**: `mvn compile` generates ROPA-equivalent CSV and DPIA-equivalent Markdown
2. **Runtime**: Audit log captures every access to `@LgpdPersonalData` fields
3. **Erasure**: `DELETE /lgpd/erasure/{subjectId}` orchestrates handlers with audit trail
4. **Export**: `GET /lgpd/access/export?subjectId=` returns Art. 18 dossier
5. **Retention**: `@Scheduled` sweep applies configured strategy after retention period
6. **Coverage**: 85%+ test coverage (per ADR-012)
7. **Documentation**: Complete Javadoc (per ADR-014) + Portuguese translations

## Dependencies

- ia-core-translator (ADR-003) for i18n
- ia-core-business-rule-chain (ADR-018) for validation rules
- ia-core-service-validator (ADR-019) for dynamic validation
- ia-core-llm-service for AI-assisted DPIA generation (optional)
- Spring Boot 3.x, Java 21, Spring AOP, Spring Security

## References

### arXiv Papers (in `../references/arxiv`)
- 2009.14313: General Law Principles for Protection of Personal Data (LGPD overview)
- 2410.03621: Global Medical Data Security and Privacy Preserving (LGPD in healthcare)
- 2505.18627: Anonymity-washing (LGPD anonymization challenges)
- 2507.18360: Conformidade com Requisitos Legais de Privacidade (Anonymization techniques for LGPD)
- 2508.10836: Data Minimization in Machine Learning (LGPD Art. 6 data minimization)
- 2605.27801: Local Privacy Laws in a Globalized World (LGPD comparative analysis)
- 2606.19242: Runtime Compliance Verification for AI Agents (LGPD runtime verification)
- 2607.22270: Comparing Data Protection Requirements Worldwide (LGPD vs GDPR vs others)

### Reference Implementations
- spring-gdpr (github.com/iambilotta/spring-gdpr): GDPR annotations, APT, runtime starter
- smartmask-spring-boot-starter (github.com/christianklisch/smartmask-spring-boot-starter): Data masking
- lgpd-checklist-for-devs (github.com/eRodrigoVanini/lgpd-checklist-for-devs): Developer checklist

### Standards & Guidelines
- Lei 13.709/2018 (LGPD)
- ANPD Resoluções CD/ANPD
- ISO 27001 / ISO 27701
- EDPB Guidelines (for comparative analysis)# Literature Review: LGPD Compliance for Software Frameworks

## Executive Summary

This literature review synthesizes findings from 8 arXiv papers (2020-2026), reference implementations (spring-gdpr, smartmask, LGPD checklist), and Brazilian regulatory guidance to inform the design of an LGPD compliance module for the ia-core framework.

---

## 1. LGPD Fundamentals & Legal Context

### 1.1 Primary Sources

**arXiv:2009.14313** - "The General Law Principles for Protection the Personal Data and their Importance" (2020)
- Comprehensive overview of LGPD (Lei 13.709/2018)
- Effective August 2020 (postponed from original date via MP 959/2020)
- Creates ANPD (Autoridade Nacional de Proteção de Dados) via Lei 13.853/2019
- Purpose: Guidelines for collection/processing, security and integrity of data holder
- Key principles (Art. 6): Purpose limitation, adequacy, necessity, free access, data quality, transparency, security, prevention, non-discrimination, accountability

**Lei 13.709/2018 (LGPD) - Primary Legal Text**
- Art. 5: Definitions (personal data, sensitive data, controller, operator, DPO)
- Art. 6: Principles
- Art. 7: Legal bases (10 bases including unique credit protection)
- Art. 8: Consent requirements (free, informed, unambiguous, specific)
- Art. 11: Sensitive data (health, biometric, genetic, racial, religious, political, union, sexual)
- Art. 14: Children/adolescents data
- Art. 16: Retention/deletion
- Art. 18: Data subject rights (9 rights including unique blocking/anonymization)
- Art. 33: International transfer
- Art. 37: Records of processing activities (ROPA equivalent)
- Art. 38: Data Protection Impact Assessment (DPIA equivalent)
- Art. 41: DPO mandatory for certain controllers
- Art. 46: Security measures
- Art. 48: Breach notification
- Art. 52: Sanctions (up to 2% revenue, max R$ 50M)

---

## 2. Comparative Analysis: LGPD vs GDPR

### 2.1 Key Differences (Critical for Implementation)

**arXiv:2607.22270** - "Comparing and Conceptualizing Data Protection Requirements Worldwide" (2026)
- **Finding**: Solutions for GDPR cannot be simply adapted for LGPD
- Elger & Santander (2023): 65 studies analyzed, LGPD requires specific artifacts
- **LGPD Unique Requirements**:
  - Art. 7, X: Credit protection as legal basis (no GDPR equivalent)
  - Art. 18, III: Right to anonymization/blocking/deletion of excessive data
  - Art. 14: Specific regime for children/adolescents
  - Art. 41: DPO mandatory for broader range of controllers
  - Art. 48: Breach notification without strict 72-hour deadline (but "reasonable time")
  - Art. 52: Sanctions in Brazilian Reais, not Euros

**arXiv:2605.27801** - "Local Privacy Laws in a Globalized World" (2026)
- Comparative table of 7 major privacy laws
- LGPD: Applies to businesses processing Brazilian residents' data (extraterritorial)
- Sensitive data: Biometrics, religious belief, specific identity, medical health, financial accounts, whereabouts
- Consent: Opt-in, Art. 5(9) - free, informed, unambiguous
- International transfer: Adequate protection (Art. 33), explicit consent for transfer
- Breach notification: Fine-grained info to users AND regulators (not just regulator)

### 2.2 Implementation Implications

| Aspect | GDPR Approach | LGPD Approach | Implementation Impact |
|--------|---------------|---------------|----------------------|
| Legal Basis | 6 bases (Art. 6) | 10 bases (Art. 7) | Annotation enum must include CREDIT_PROTECTION |
| Sensitive Data | Art. 9 (special categories) | Art. 11 (similar but different list) | Category enum needs Brazilian specifics |
| Data Subject Rights | 8 rights (Art. 15-22) | 9 rights (Art. 18) | Must implement blocking/anonymization endpoint |
| DPO | Mandatory for public auth + large scale | Broader mandatory requirement | @LgpdDpo annotation on application |
| Retention | Art. 5(1)(e) | Art. 16 | Similar but LGPD more explicit on deletion |
| International Transfer | Adequacy, SCC, BCR | Adequacy, SCC, specific consent | Data mapping must track transfer mechanisms |

---

## 3. Technical Implementation Patterns

### 3.1 Annotation-Based Compliance (spring-gdpr Pattern)

**spring-gdpr** (github.com/iambilotta/spring-gdpr) - Reference Implementation
- **Architecture**: Two halves - build-time APT + runtime starter
- **Annotations**: `@GdprPersonalData`, `@GdprLegalBasis`, `@GdprRetention`, `@GdprErasable`, `@GdprDataSubjects`
- **Build-time**: Generates ROPA CSV (Art. 30) + DPIA Markdown (Art. 35)
- **Runtime**: AOP audit, erasure orchestration, retention sweep, REST endpoints
- **Key ADRs**:
  - CORE-0001: Annotations as single source of truth
  - CORE-0002: Async audit sink with bounded queue
  - CORE-0003: Build-time and runtime as two products
  - CORE-0004: Erasure handler orchestration
  - CORE-0010: Forgettable payload as primary erasure pattern

**Adaptation for LGPD**:
- Replace GDPR article references with LGPD articles
- Add LGPD-specific legal bases, categories, rights
- Generate Portuguese artifacts by default
- Include ANPD-specific requirements

### 3.2 Data Masking (smartmask Pattern)

**smartmask-spring-boot-starter** (github.com/christianklisch/smartmask-spring-boot-starter)
- Annotation-based: `@Sensitive` with mask types (EMAIL, CREDIT_CARD, PHONE, IBAN)
- Role-based unmasking via Spring Security roles
- Dual protection: JSON responses + log masking
- Customizable: showFirst, showLast, maskChar

**LGPD Adaptation**:
- Add Brazilian mask types: CPF, CNPJ, CNS (Cartão SUS), TÍTULO_ELEITORAL, CNH, PIS_PASEP
- Integrate with `@LgpdPersonalData` for automatic masking
- Logback converter for structured log redaction

### 3.3 Developer Checklist (LGPD Checklist)

**lgpd-checklist-for-devs** (github.com/eRodrigoVanini/lgpd-checklist-for-devs)
- 5 categories: Collection, Storage, Transmission, User Rights, Access Control
- Practical items: HTTPS, encryption, consent, export, anonymization, least privilege, log masking

**Integration**: Transform checklist items into automated validation rules (Business Rule Chain)

---

## 4. Advanced Topics from Research

### 4.1 Anonymization & Pseudonymization

**arXiv:2505.18627** - "Anonymity-washing" (2025)
- **Key Finding**: Approaches to anonymization lack uniformity internationally
- Brazil's ANPD set to clarify anonymization measures per LGPD (2024-2025 agenda)
- **Implication**: Framework must support multiple anonymization strategies, not prescribe one
- **EDPB Guidelines 01/2025**: Crypto-shredding = pseudonymization, NOT anonymization
- **spring-gdpr CORE-0010**: Forgettable payload (external store + DELETE) = true anonymization

**arXiv:2507.18360** - "Conformidade com Requisitos Legais de Privacidade: Anonimização" (2025)
- Computational approach to anonymization techniques
- Techniques evaluated: k-anonymity, l-diversity, t-closeness, differential privacy
- **Recommendation**: Framework should provide hooks for pluggable anonymization algorithms
- LGPD Art. 18, III explicitly mentions "anonimização, bloqueio ou eliminação"

### 4.2 Data Minimization

**arXiv:2508.10836** - "SoK: Data Minimization in Machine Learning" (2026)
- Data minimization is core principle in LGPD (Art. 6, III), GDPR (Art. 5(1)(c)), CPRA
- "Adequate, relevant, and limited to what is necessary"
- **Implementation**: Validation rules checking field necessity per purpose
- **Framework Feature**: `@LgpdPersonalData` with purpose binding, data minimization rule

### 4.3 Runtime Compliance Verification

**arXiv:2606.19242** - "Runtime Compliance Verification for AI Agents" (2026)
- Treats compliance as runtime property of event stream
- GDPR principles (consent, purpose limitation, minimization, erasure) as first-order predicates
- **Application to LGPD**: Runtime verification of LGPD principles via audit log analysis
- **Framework Feature**: Audit log structure enables post-hoc compliance verification

### 4.4 Healthcare & Sensitive Data

**arXiv:2410.03621** - "Global Medical Data Security and Privacy Preserving" (2024)
- LGPD analyzed alongside HIPAA, GDPR, DPDPA, NIST
- Healthcare data requires special handling (Art. 11 LGPD)
- **Framework Feature**: Category.HEALTH, Category.BIOMETRIC, Category.GENETIC with special handling

---

## 5. Brazilian Regulatory Guidance (ANPD)

### 5.1 Key ANPD Documents

**Guia de Boas Práticas - LGPD** (ANPD)
- Data mapping (mapeamento de dados) as first step
- DPIA (RIPD - Relatório de Impacto à Proteção de Dados) for high-risk processing
- Security measures: organizational + technical
- Data subject rights procedures

**Resolução CD/ANPD nº 15/2024** - Regulamento de Dosimetria de Sanções
- Sanction calculation methodology
- Mitigating factors: good faith, cooperation, compliance program

**Resolução CD/ANPD nº 19/2024** - Transferência Internacional
- Standard contractual clauses model
- Adequacy assessment criteria

**Nota Técnica LGPD 1/2024** - Tratamento para fins acadêmicos
- Special regime for research (Art. 4, II, b)
- Partial LGPD application

### 5.2 Implementation Requirements from ANPD

1. **Inventário de Dados Pessoais** → Data Mapping JSON generator
2. **RIPD (DPIA)** → DPIA Markdown generator (Art. 38)
3. **Registro de Atividades** → ROPA CSV generator (Art. 37)
4. **Canal de Atendimento ao Titular** → REST endpoints for Art. 18 rights
5. **Política de Retenção** → Retention scheduler + annotations
6. **Medidas de Segurança** → Encryption, masking, audit logging
7. **DPO Designação** → @LgpdDpo annotation
8. **Notificação de Incidentes** → Breach notification endpoint scaffolding

---

## 6. Synthesis: Framework Design Requirements

### 6.1 Must-Have Features (Derived from Literature)

| Requirement | Source | Implementation |
|-------------|--------|----------------|
| Annotation-based metadata | spring-gdpr, LGPD Art. 37/38 | 7 LGPD annotations |
| Build-time ROPA generation | LGPD Art. 37, spring-gdpr | APT → ropa.csv |
| Build-time DPIA generation | LGPD Art. 38, spring-gdpr | APT → dpia.md |
| Data mapping inventory | ANPD Guia, LGPD Art. 37 | APT → data-mapping.json |
| Runtime audit logging | LGPD Art. 46, spring-gdpr | AOP + async sink |
| Erasure orchestration | LGPD Art. 18, VI, spring-gdpr | Handler SPI + REST |
| Retention enforcement | LGPD Art. 16, spring-gdpr | @Scheduled + SPI |
| Access/portability export | LGPD Art. 18, I/IV, spring-gdpr | SubjectDataProvider + REST |
| Consent management | LGPD Art. 8, spring-gdpr deferred | ConsentService + REST |
| Blocking/anonymization | LGPD Art. 18, III (unique) | Strategy.BLOCK + endpoint |
| Log/JSON masking | LGPD Art. 46, smartmask | Logback + Jackson |
| Brazilian data categories | LGPD Art. 5, 11 | Category enum extensions |
| Credit protection basis | LGPD Art. 7, X (unique) | LawfulBasis.CREDIT_PROTECTION |
| DPO designation | LGPD Art. 41 | @LgpdDpo annotation |
| Minor data protection | LGPD Art. 14 | Category.MINOR_DATA + rule |
| International transfer tracking | LGPD Art. 33 | Data mapping third parties |

### 6.2 Architecture Principles (from Research)

1. **Evidence-as-Code**: Annotations = source of truth, generated artifacts = evidence (spring-gdpr CORE-0001)
2. **No SaaS, No Data Egress**: All compliance evidence stays on-premise (spring-gdpr principle)
3. **Async-by-Default**: Audit never blocks request (spring-gdpr CORE-0002)
4. **Forgettable Payload Primary**: External mutable store for sensitive data (spring-gdpr CORE-0010)
5. **Fail-Fast Erasure**: Exception propagates, no partial status (spring-gdpr CORE-0004)
6. **LGPD-Native, Not GDPR-Adapted**: Direct LGPD article mapping (arXiv:2607.22270 finding)
7. **Portuguese by Default**: ANPD expects Portuguese documentation
8. **Integration with ia-core Patterns**: Business Rules, Service Validator, Translator

### 6.3 Gaps in Existing Solutions

| Gap | Current State | Our Solution |
|-----|---------------|--------------|
| LGPD-specific legal bases | spring-gdpr only GDPR Art. 6 | LawfulBasis.CREDIT_PROTECTION, HEALTH_PROTECTION |
| Blocking/anonymization right | Not in GDPR/spring-gdpr | Strategy.BLOCK + /anonymize endpoint |
| Brazilian identifiers | Not in smartmask | CPF, CNPJ, CNS, Título, CNH, PIS mask types |
| Portuguese artifacts | spring-gdpr English only | Default pt_BR, configurable en_US |
| ANPD-specific DPIA format | Generic GDPR DPIA | Art. 38 structure with ANPD guidance |
| Minor data regime | GDPR Art. 8 only | Category.MINOR_DATA + parental consent rule |
| Credit protection basis | No equivalent | Unique LGPD Art. 7, X implementation |

---

## 7. Recommendations for ia-core LGPD Module

### 7.1 Module Structure (3 + 1 + 1)

Following spring-gdpr proven pattern:
1. `ia-core-lgpd-annotations` - Zero-dep, source of truth
2. `ia-core-lgpd-processor` - Build-time APT, generates 3 artifacts
3. `ia-core-lgpd-starter` - Runtime, 7 auto-configurations
4. `ia-core-lgpd-maven-plugin` - CI verification goals
5. `ia-core-lgpd-test` - Test fixtures, base classes

### 7.2 Integration Points with ia-core

| ia-core Pattern | LGPD Integration |
|-----------------|------------------|
| ADR-002 Specification | Data mapping queries, filter personal data |
| ADR-003 Translator | All messages in pt_BR/en_US bundles |
| ADR-004 ServiceConfig | Module auto-configuration |
| ADR-010 Naming | Consistent annotation/class naming |
| ADR-011 Exceptions | LgpdComplianceException hierarchy |
| ADR-012 Testing | 85% coverage, unit/integration/contract |
| ADR-014 Javadoc | Complete public API docs with LGPD refs |
| ADR-015 TSID | Subject IDs as TSID |
| ADR-018 Business Rule Chain | Consent, minimization, sensitive data rules |
| ADR-019 Service Validator | Dynamic LGPD validation registration |
| ADR-020 SuperBuilder | Entity builders with LGPD fields |
| ADR-021 Lombok | Reduce boilerplate in annotations |
| ADR-022 Java 21 | Target Java 21, use modern features |
| ADR-026 HasVersion | Optimistic locking on consent/erasure |
| ADR-040 CAMPOS | Field name constants for binding |

### 7.3 Phased Delivery

**Phase 1 (MVP - 4 weeks)**: Annotations + Processor + Basic Starter (audit, erasure, retention)
**Phase 2 (Rights - 3 weeks)**: Access, Rectification, Portability, Consent, Blocking
**Phase 3 (Integration - 2 weeks)**: ia-core patterns, example app, security
**Phase 4 (Polish - 2 weeks)**: Docs, benchmarks, migration guide, 85% coverage

---

## 8. References

### arXiv Papers (Downloaded to `../references/arxiv`)

1. **2009.14313** - General Law Principles for Protection of Personal Data (2020)
2. **2410.03621** - Global Medical Data Security and Privacy Preserving (2024)
3. **2505.18627** - Anonymity-washing (2025)
4. **2507.18360** - Conformidade com Requisitos Legais: Anonimização (2025)
5. **2508.10836** - SoK: Data Minimization in Machine Learning (2026)
6. **2605.27801** - Local Privacy Laws in a Globalized World (2026)
7. **2606.19242** - Runtime Compliance Verification for AI Agents (2026)
8. **2607.22270** - Comparing Data Protection Requirements Worldwide (2026)

### Reference Implementations

- **spring-gdpr** - github.com/iambilotta/spring-gdpr (Apache 2.0)
- **smartmask-spring-boot-starter** - github.com/christianklisch/smartmask-spring-boot-starter (Apache 2.0)
- **lgpd-checklist-for-devs** - github.com/eRodrigoVanini/lgpd-checklist-for-devs

### Regulatory Sources

- Lei 13.709/2018 (LGPD)
- Lei 13.853/2019 (ANPD creation)
- ANPD Resoluções CD/ANPD 2023-2025
- ANPD Guias Orientativos
- ISO 27001 / ISO 27701

---

## 9. Conclusion

The literature confirms that:

1. **LGPD requires native implementation** - GDPR libraries cannot be adapted (arXiv:2607.22270)
2. **Annotation-based evidence-as-code works** - spring-gdpr proves the pattern at scale
3. **Build-time + Runtime duality is essential** - Generated artifacts never drift from code
4. **Brazilian specifics are numerous** - Credit protection, blocking right, ANPD formats, Portuguese
5. **ia-core patterns align perfectly** - Business Rules, Service Validator, Translator map directly to LGPD needs

The proposed ia-core-lgpd module addresses all identified requirements with a proven architecture, LGPD-native design, and seamless ia-core integration.