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

## Application Implementation Guide: Biblia Project

This section describes how the **Biblia** project (and similar ia-core applications) should implement LGPD compliance using the ia-core-lgpd framework modules.

### 1. Dependencies (pom.xml)

```xml
<!-- Biblia parent pom.xml -->
<dependency>
    <groupId>com.ia.core</groupId>
    <artifactId>ia-core-lgpd-model</artifactId>
</dependency>
<dependency>
    <groupId>com.ia.core</groupId>
    <artifactId>ia-core-lgpd-service-model</artifactId>
</dependency>
<dependency>
    <groupId>com.ia.core</groupId>
    <artifactId>ia-core-lgpd-service</artifactId>
</dependency>
<dependency>
    <groupId>com.ia.core</groupId>
    <artifactId>ia-core-lgpd-rest</artifactId>
</dependency>
<dependency>
    <groupId>com.ia.core</groupId>
    <artifactId>ia-core-lgpd-view</artifactId>
</dependency>
```

### 2. Domain Model Extensions (biblia-model)

Biblia extends framework entities with church-specific LGPD entities:

| Entity | Purpose | Key Fields |
|--------|---------|------------|
| `Consentimento` | Immutable consent record per purpose/legal basis | `titular`, `finalidade`, `baseLegal`, `versaoTermo`, `dataConsentimento`, `meioColeta`, `ipOrigem`, `userAgent`, `revogado`, `dataRevogacao` |
| `TitularDados` | Links `Pessoa` to LGPD subject rights, stores pseudonymized contacts | `pessoa`, `emailCriptografado`, `emailHash`, `telefoneCriptografado`, `telefoneHash`, `dataUltimaExportacao`, `anonimizado` |
| `LogAcessoDados` | Mandatory audit trail for sensitive data access | `usuario`, `entidade`, `registroId`, `dadoSensivel`, `finalidadeAcesso`, `baseLegal`, `dataAcesso`, `ipOrigem` |

**Pseudonymization Strategy** (replaces `lgpd-protecao-dados-fieis` approach):
- `Pessoa.email` / `telefone` → **not persisted in clear**
- Stored encrypted in `TitularDados` (`emailCriptografado`, `telefoneCriptografado`) — AES-GCM
- Searchable via **deterministic HMAC-SHA-256 hash** (`emailHash`, `telefoneHash`) — key per tenant via `ConfigurationProvider`
- Search uses hash lookup; decryption only when displaying to authorized user

**Enums** (extend framework `@LgpdLegalBasis`, `@LgpdSensitiveData`):
- `BaseLegal`: `CONSENTIMENTO`, `CONTRATO`, `OBRIGACAO_LEGAL`, `INTERESSE_LEGITIMO`, `PROTECAO_CREDITOS`, `OUTRO`
- `FinalidadeConsentimento`: `ATENDIMENTO_PAROQUIAL`, `FINANCEIRO_DIZIMO`, `COMUNICACAO`, `ATENDIMENTO_SACRAMENTAL`, `PESQUISA`, `PORTABILIDADE`
- `MeioColeta`: `FORMULARIO_PRESENCIAL`, `FORMULARIO_WEB`, `APLICATIVO`, `IMPORTACAO`, `ATENDIMENTO_PRESENCIAL`, `TERMO_PAPEL`
- `DadoSensivel`: includes `DADO_SENSIVEL_CRIANCA` flag for minors (Art. 14)

### 3. Service Layer (biblia-service)

**SPI Implementations** (required by framework):
- `ErasureHandler` → handles anonimização respecting fiscal retention (Art. 16)
- `SubjectDataProvider` → resolves titular from documento/email/phone **via hash** (no index break)
- `ForgettablePayloadStore` → stores forgettable payloads for erasure
- `SubjectKeyStore` → manages subject key rotation

**Biblia-Specific Services** (extend framework services):
- `ConsentimentoService` — grava/revoga consentimento por finalidade, publica Domain Events (ADR-005)
- `TitularDadosService` — resolve titular via hash, gerencia contatos criptografados
- `AuditoriaDadosService` — **interceptor/aspect** aplicado em serviços que leem dados sensíveis; registro obrigatório antes do retorno (integra com `LogAcessoDados` + `LgpdAuditAccess` do framework)
- `PortabilidadeService` — monta pacote de exportação do titular (Art. 18, VI)
- `RetencaoService` — varredura periódica de expiração por capability, respeitando prazos fiscais
- `CriptografiaService` / `HashBuscaService` — AES-GCM + HMAC-SHA-256, chave por tenant via `ConfigurationProvider`, rotação suportada por versão de chave

**Business Rules (ADR-018)** — Extend framework rules:
- `ConsentimentoTitularObrigatorioRN001`
- `ConsentimentoBaseLegalObrigatoriaRN002`
- `ConsentimentoCriancaResponsavelRN003` (Art. 14 — consentimento específico dos pais)
- `TitularEmailUnicoRN001`
- `RetencaoPrazoMinimoLegalRN001`
- `RetencaoPrazoFiscalRN002`
- `RevogacaoConservaEvidenciaRN001`
- `EliminacaoBloqueadaPorObrigacaoLegalRN001`

### 4. Service Model (biblia-service-model)

- DTOs: `ConsentimentoDTO`, `TitularDadosDTO`, `LogAcessoDadosDTO`, `SolicitacaoTitularDTO`, `PacotePortabilidadeDTO` — all with `CAMPOS` nested class (ADR-040)
- Search Requests: `ConsentimentoSearchRequest`, `LogAcessoDadosSearchRequest` with `Specification` filters (ADR-002)
- Translator keys: `lgpd.finalidade.*`, `lgpd.base-legal.*`, `lgpd.meio-coleta.*` (ADR-003)

### 5. REST API (biblia-rest)

**Extend framework endpoints with church-specific operations**:
- `ConsentimentoController` — CRUD restrito; leitura permitida ao titular autenticado
- `PrivacidadeController` — expõe `GET /privacidade/meus-dados`, `POST /privacidade/portabilidade`, `POST /privacidade/anonimizacao`
- `AuditoriaDadosController` — consulta do log de acesso, restrita a `DIOCESANO`/`DPO`
- `ConfiguracaoRetencaoController` — parametrização de prazos por capability
- `ConsentimentoObrigatorioFilter` — bloqueia operações marcadas como exigindo consentimento vigente

**OpenAPI**: Full documentation with LGPD article tags, semântica HTTP RFC 9110 (ADR-051), nota explícita sobre `422` para recusa por obrigação legal

### 6. View Layer (biblia-view)

**Extend framework DPO Dashboard with church-specific views**:
- `ConsentimentoManagerView` — consulta e revogação de consentimentos
- `PrivacidadeFielView` — o fiel consulta seus consentimentos e solicita portabilidade
- `AuditoriaDadosView` — grid de leitura de dados sensíveis, filtros por entidade e período
- `ConfiguracaoRetencaoView` — formulário de prazos por capability, com `somenteLeitura` nas chaves protegidas

### 7. Flyway Migrations (biblia-model)

Sequência prefixo `VBBL`:
1. `create_consentimento_table`
2. `create_titular_dados_table`
3. `create_log_acesso_dados_table`
4. `add_campos_pseudonimizados_pessoa`
5. `backfill_hash_contatos_pessoa` — calcula hash dos contatos existentes
6. `criar_indice_hash_buscas`
7. `configuracoes_retencao_padrao` — insere prazos padrão por capability
8. `anonimizar_historico_sem_consentimento` — marca registros herdados sem base legal registrada
9. `set_hash_not_null`

### 8. Configuration (application.yml)

```yaml
biblia:
  lgpd:
    crypto:
      algorithm: AES-GCM
      key-provider: ConfigurationProvider  # chave por tenant, rotação por versão
    hash:
      algorithm: HmacSHA256
      key-provider: ConfigurationProvider
    retention:
      default-policy: BIBLIA_DEFAULT
      capabilities:
        FINANCEIRO_DIZIMO: 10y  # prazo fiscal
        ATENDIMENTO_SACRAMENTAL: indefinite  # registros canônicos
        COMUNICACAO: 2y
        ATENDIMENTO_PAROQUIAL: 5y
    consent:
      child-age-threshold: 13  # Art. 14 - menor de 13 precisa consentimento dos pais
      require-explicit-for-sensitive: true
```

### 9. Testing (biblia-test)

- Fixtures/builders para `Consentimento`, `TitularDados`, `LogAcessoDados`
- Testes de determinismo do hash: mesmo e-mail = mesmo hash; e-mails distintos não colidem
- Testes de isolamento: usuário paroquial não registra/consulta acesso fora da própria paróquia
- Testes de irreversibilidade: anonimização remove possibilidade de reidentificação por hash
- Testes de integração SPI: `ErasureHandler` respeita bloqueio fiscal; `SubjectDataProvider` resolve via hash

### 10. ADRs to Create/Reference

- **Novo ADR**: Estratégia de pseudonimização (hash determinístico para busca vs criptografia reversível)
- **Referenciar**: ADR-002 (Specification), ADR-003 (Translator), ADR-005 (Domain Events), ADR-011 (Exceções), ADR-014 (Javadoc), ADR-015 (TSID), ADR-018 (Business Rule Chain), ADR-019 (Service Validator), ADR-020 (SuperBuilder), ADR-025 (Resilience4j), ADR-040 (CAMPOS), ADR-051 (HTTP Semântica), ADR-054 (RN)

### 11. Riscos e Mitigações

| Risco | Mitigação |
|---|---|
| Quebra da busca por e-mail após pseudonimização | Índice no hash; migration de backfill antes de `NOT NULL`; testes de equivalência busca hash vs clear |
| Perda irreversível por anonimização prematura | Bloqueio quando houver obrigação legal; `anonimizado` como estado terminal auditável |
| Custo computacional criptografia em listas grandes | Cifragem no Service (não na entidade); índices apenas sobre hash |
| Falsa sensação de conformidade | Esta change **não** cobre criptografia de banco, DLP, governança fornecedores — pendências explícitas em `design.md` |
| Vazamento por acesso indevido a dado sensível | `LogAcessoDados` obrigatório + `LgpdAuditAccess` (framework); endpoint auditoria; revisão periódica |

---

**Note**: The archived change `lgpd-protecao-dados-fieis` (Biblia-specific LGPD implementation) has been merged into this unified specification. The framework-level modules (`ia-core-lgpd-*`) provide the reusable foundation; Biblia implements application-specific extensions as described above.
