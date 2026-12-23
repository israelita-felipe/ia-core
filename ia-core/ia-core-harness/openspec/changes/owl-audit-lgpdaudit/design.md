# Design: Auditoria LGPD (LgpdAuditAccess) Baseada em Ontologia (OWL 2 DL)

## Context (Estado Atual)

| Componente | Estado |
|------------|--------|
| **LgpdAuditAccess** | Entidade JPA @Table(LGPD_AUDIT_ACCESS), campos strings livres |
| **LgpdAuditService** | CRUD + consultas + ROPA manual via SQL |
| **LgpdAuditHandler** | Na chain of responsibility (Order HIGHEST_PRECEDENCE+1) |
| **LgpdConsent** | Entidade JPA para consentimentos |
| **Ontologia base** | `audit-core.owl` + `lgpd-core.owl` (change `dl-business-rules-validation`) |
| **SPARQL Client** | Jena TDB Local |
| **SHACL** | Shapes LGPD definidos em `lgpd-core.owl` |

## Goals / Non-Goals

**Goals:**
1. Persistir eventos LGPD como axiomas OWL 2 DL (Manchester) em Triple Store
2. ROPA (Art. 30) automático via SPARQL
3. Validação semântica: base legal vs categoria de dado (SHACL + Reasoner)
4. Consentimento como indivíduo OWL com vigência/escopo/revogação
5. Linhagem PROV-O integrada com LogOperation ontológico
6. SHACL shapes para validação LGPD (base legal, sensíveis, consentimento)
7. Multi-tenancy via named graphs por `<tenant:{id}:lgpd:events>`
8. Direitos do titular (acesso, eliminação, portabilidade, retificação)
9. Transferência internacional com mecanismos de adequação

**Non-Goals:**
- Substituir tabela relacional `LGPD_AUDIT_ACCESS` (fonte de verdade)
- Substituir `LgpdAuditService` (coexistência)
- Interface visual de compliance (apenas API REST + relatórios)

## Decisions

### D-01: Representação do Evento LGPD
**Decisão:** Cada evento LGPD → Indivíduo `:LgpdEvent_{id}` com axiomas completos.

```manchester
Individual: :LgpdEvent_12345
  Types: :LgpdAuditEvent
  Facts:
    :hasController :Org_Example,
    :hasDataSubject :User_42,
    :hasLegalBasis :EXPLICIT_CONSENT,
    :concernsDataCategory :HEALTH_DATA,
    :hasPurpose :MedicalTreatment,
    :hasConsent :Consent_9876,
    :occurredAt "2026-12-14T10:30:00Z"^^xsd:dateTime,
    :hasRetentionPeriod "P5Y"^^xsd:duration,
    :hasInternationalTransfer :Transfer_123,
    prov:wasDerivedFrom :LogOp_12345 .
```

### D-02: Vocabulário Controlado (TBox LGPD)
**Decisão:** Taxonomias fixas como classes OWL (não strings livres).

| Taxonomia | Classes OWL |
|-----------|-------------|
| **Base Legal** (Art. 7º) | `:CONSENT`, `:EXPLICIT_CONSENT`, `:LEGITIMATE_INTEREST`, `:LEGAL_OBLIGATION`, `:VITAL_INTEREST`, `:PUBLIC_TASK`, `:CONTRACT` |
| **Categoria Dado** | `:IDENTIFICATION_DATA`, `:CONTACT_DATA`, `:FINANCIAL_DATA`, `:HEALTH_DATA` (⊑ `:SensitiveData`), `:BIOMETRIC_DATA` (⊑ `:SensitiveData`), etc. |
| **Finalidade** | `:MedicalTreatment`, `:Marketing`, `:FraudPrevention`, `:LegalCompliance` |
| **Consentimento** | Classe `:Consent` com `:hasExpiry`, `:hasScope`, `:isRevoked`, `:revokedAt`, `:grantedAt` |
| **Mechanismo de Adequação** | `:SCCClaim`, `:BCRMechanism`, `:AdequacyDecision` |

### D-03: SHACL Shapes para Validação LGPD
**Decisão:** Shapes SHACL carregados no triple store, validados via reasoner.

```turtle
# Base legal obrigatória (Art. 7º)
:LgpdAuditEventShape a sh:NodeShape ;
    sh:targetClass :LgpdAuditEvent ;
    sh:property [
        sh:path :hasLegalBasis ;
        sh:minCount 1 ;
        sh:in (:CONSENT :EXPLICIT_CONSENT :LEGITIMATE_INTEREST :LEGAL_OBLIGATION :VITAL_INTEREST :PUBLIC_TASK :CONTRACT) ;
        sh:message "Base legal deve ser uma das bases válidas do Art. 7º LGPD" ;
    ] ;
    sh:property [
        sh:path :concernsDataCategory ;
        sh:minCount 1 ;
        sh:class :PersonalDataCategory ;
    ] .

# Dado sensível → requer consentimento explícito ou interesse vital (Art. 11)
:SensitiveDataProcessingShape a sh:NodeShape ;
    sh:targetClass :LgpdAuditEvent ;
    sh:property [
        sh:path :concernsDataCategory ;
        sh:hasValue :SensitiveData ;
    ] ;
    sh:property [
        sh:path :hasLegalBasis ;
        sh:in (:EXPLICIT_CONSENT :VITAL_INTEREST) ;
        sh:message "Dados sensíveis (Art. 11) requerem consentimento explícito ou interesse vital" ;
    ] .

# Consentimento vigente e não revogado
:ValidConsentShape a sh:NodeShape ;
    sh:targetClass :Consent ;
    sh:property [
        sh:path :hasExpiry ;
        sh:lessThanOrEquals "now()"^^xsd:dateTime ;
        sh:message "Consentimento expirado" ;
    ] ;
    sh:property [
        sh:path :isRevoked ;
        sh:hasValue false ;
        sh:message "Consentimento revogado" ;
    ] .

# Finalidade declarada vs executada
:PurposeLimitationShape a sh:NodeShape ;
    sh:targetClass :LgpdAuditEvent ;
    sh:property [
        sh:path :hasPurpose ;
        sh:message "Finalidade deve estar declarada no consentimento/registro" ;
    ] .

# Transferência Internacional
:InternationalTransferShape a sh:NodeShape ;
    sh:targetClass :LgpdAuditEvent ;
    sh:property [
        sh:path :hasInternationalTransfer ;
        sh:message "Transferência internacional deve ter mecanismo de adequação definido" ;
    ] .

# Minimização de Dados
:DataMinimizationShape a sh:NodeShape ;
    sh:targetClass :LgpdAuditEvent ;
    sh:property [
        sh:path :dataAffected ;
        sh:message "Dados afetados devem ser descritos explicitamente (minimização de dados)" ;
    ] .

# Revogação de Consentimento
:RevocationShape a sh:NodeShape ;
    sh:targetClass :Consent ;
    sh:property [
        sh:path :isRevoked ;
        sh:hasValue true ;
    ] ;
    sh:property [
        sh:path :revokedAt ;
        sh:message "Revogação deve ter timestamp" ;
    ] .
```

### D-04: ROPA Automático (Art. 30) via SPARQL
**Decisão:** Query SPARQL parametrizada gera relatório completo.

```sparql
PREFIX : <http://ia-core.org/audit/lgpd#>
PREFIX prov: <http://www.w3.org/ns/prov#>

SELECT ?controller ?purpose ?legalBasis ?dataCategory ?recipient ?retention ?transfer ?dataSubjectCategory
WHERE {
    ?event a :LgpdAuditEvent ;
           :hasController ?controller ;
           :hasPurpose ?purpose ;
           :hasLegalBasis ?legalBasis ;
           :concernsDataCategory ?dataCategory ;
           :hasRetentionPeriod ?retention ;
           :hasDataSubject ?dataSubject .
    ?dataSubject a ?dataSubjectCategory .
    OPTIONAL { ?event :hasRecipient ?recipient }
    OPTIONAL { ?event :hasInternationalTransfer ?transfer }
}
ORDER BY ?controller ?purpose
```

**Parâmetros da query:**
- `?controller` — filtro por controlador
- `?periodStart` / `?periodEnd` — filtro temporal
- `?dataCategory` — filtro por categoria

### D-05: Consentimento como Indivíduo OWL
**Decisão:** `LgpdConsent` sincronizado como indivíduo OWL com vigência/escopo/revogação.

```manchester
Individual: :Consent_9876
  Types: :Consent
  Facts:
    :hasDataSubject :User_42,
    :hasScope :HEALTH_DATA, :IDENTIFICATION_DATA,
    :hasExpiry "2027-12-31T23:59:59Z"^^xsd:dateTime,
    :isRevoked false,
    :grantedAt "2026-01-15T10:00:00Z"^^xsd:dateTime,
    :hasLegalBasis :EXPLICIT_CONSENT .
```

**Sync Service:** Event-driven `LgpdConsentPersistedEvent` → sincroniza indivíduo OWL.

### D-05: Linhagem PROV-O Integrada
**Decisão:** `prov:wasDerivedFrom` entre evento LGPD e LogOperation ontológico.

```manchester
Individual: :LgpdEvent_12345
  Facts:
    prov:wasDerivedFrom :LogOp_12345 .
```

**Query integrada:**
```sparql
SELECT ?lgpdEvent ?logOp ?entity ?timestamp WHERE {
    ?lgpdEvent a :LgpdAuditEvent ;
               prov:wasDerivedFrom ?logOp ;
               :occurredAt ?timestamp .
    ?logOp a :LogOperation ;
           :affectedEntity ?entity .
}
```

### D-06: Named Graphs por Domínio e Tenant
**Decisão:** Isolamento via Named Graphs por tenant.

| Graph URI | Conteúdo |
|-----------|----------|
| `<tenant:{id}:lgpd:base>` | TBox LGPD (classes, propriedades, SHACL shapes) |
| `<tenant:{id}:lgpd:events>` | Eventos LGPD (ABox) |
| `<tenant:{id}:lgpd:consents>` | Consentimentos sincronizados |
| `<tenant:{id}:lgpd:lineage>` | Edges `prov:wasDerivedFrom` (LGPD ↔ LogOperation) |

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
                        LGPD ONTOLOGY LAYER
└─────────────────────────────────────────────────────────────────┘

┌──────────────────┐    ┌──────────────────┐    ┌──────────────────────┐
│ LgpdAuditAccess  │───▶│ LgpdOwlGenerator │───▶│ Triple Store (TDB)   │
│ (relacional)     │    │ (AuditContext →   │    │ Named Graphs:        │
│ LGPD_AUDIT_      │    │  Manchester)       │    │ - base (TBox+SHACL)  │
└──────────────────┘    └──────────────────┘    │ - events (ABox)      │
                                                 │ - consents           │
┌──────────────────┐                              │ - lineage (PROV-O)   │
│ LgpdConsent      │─────────────────────────────▶└──────────┬───────────┘
│ (relacional)     │     ConsentOwlSyncService                │
└──────────────────┘                                         │
                                                             ▼
                    ┌──────────────────────────────────────────────────┐
                    │              SPARQL Query API                    │
                    │ - ROPA (Art. 30) automático                      │
                    │ - Validação base legal vs dado sensível          │
                    │ - Consentimento vigência/escopo                  │
                    │ - Linhagem LGPD ↔ LogOperation                   │
                    │ - Direitos do titular (acesso, eliminação, etc)  │
                    │ - Transferência internacional                    │
                    └──────────────────────┬───────────────────────────┘
                                           │
                              ┌────────────▼────────────┐
                              │   Openllet + SHACL      │
                              │ - Consistency check     │
                              │ - SHACL validation      │
                              │ - Explanation           │
                              └─────────────────────────┘
```

---

## Data Model

### Entidades de Sync (Relacional)

```sql
-- Status de sincronização LGPD → Ontologia
CREATE TABLE lgpd_audit_owl_sync (
    lgpd_audit_id BIGINT PRIMARY KEY REFERENCES LGPD_AUDIT_ACCESS(id),
    sync_status VARCHAR(20) NOT NULL,  -- PENDING, SYNCED, FAILED
    owl_individual_iri VARCHAR(500),   -- :LgpdEvent_12345
    owl_axiom_hash VARCHAR(64),        -- SHA-256 do axioma para idempotência
    sync_attempts INTEGER DEFAULT 0,
    last_sync_at TIMESTAMP,
    last_error TEXT,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_lgpd_owl_sync_status ON lgpd_audit_owl_sync(sync_status);
CREATE INDEX idx_lgpd_owl_sync_hash ON lgpd_audit_owl_sync(owl_axiom_hash);

-- Status de sincronização Consentimento → Ontologia
CREATE TABLE lgpd_consent_owl_sync (
    consent_id BIGINT PRIMARY KEY REFERENCES LGPD_CONSENT(id),
    sync_status VARCHAR(20) NOT NULL,
    owl_individual_iri VARCHAR(500),
    sync_attempts INTEGER DEFAULT 0,
    last_sync_at TIMESTAMP,
    last_error TEXT
);
```

### Ontologia (`lgpd-core.owl`) - Excerpt

```turtle
@prefix : <http://ia-core.org/audit/lgpd#> .
@prefix prov: <http://www.w3.org/ns/prov#> .
@prefix sh: <http://www.w3.org/ns/shacl#> .
@prefix xsd: <http://www.w3.org/2001/XMLSchema#> .

# Evento LGPD
:LgpdAuditEvent a owl:Class ;
    rdfs:subClassOf :AuditEvent ;
    rdfs:subClassOf [
        owl:onProperty :hasLegalBasis ;
        owl:someValuesFrom :LegalBasis
    ] ;
    rdfs:subClassOf [
        owl:onProperty :concernsDataCategory ;
        owl:someValuesFrom :PersonalDataCategory
    ] .

# Base Legal (Art. 7º LGPD) - vocabulário controlado
:LegalBasis a owl:Class .
:CONSENT a :LegalBasis ; rdfs:label "Consentimento (Art. 7º I)" .
:EXPLICIT_CONSENT a :LegalBasis ; rdfs:label "Consentimento Explícito (Art. 11)" .
:LEGITIMATE_INTEREST a :LegalBasis ; rdfs:label "Interesse Legítimo (Art. 7º IX)" .
:LEGAL_OBLIGATION a :LegalBasis ; rdfs:label "Obrigação Legal (Art. 7º II)" .
:VITAL_INTEREST a :LegalBasis ; rdfs:label "Interesse Vital (Art. 7º VII)" .
:PUBLIC_TASK a :LegalBasis ; rdfs:label "Tarefa Pública (Art. 7º III)" .
:CONTRACT a :LegalBasis ; rdfs:label "Execução de Contrato (Art. 7º V)" .

# Categoria de Dado Pessoal
:PersonalDataCategory a owl:Class .
:IDENTIFICATION_DATA a :PersonalDataCategory .
:CONTACT_DATA a :PersonalDataCategory .
:FINANCIAL_DATA a :PersonalDataCategory .
:HEALTH_DATA a :PersonalDataCategory ; rdfs:subClassOf :SensitiveData .
:BIOMETRIC_DATA a :PersonalDataCategory ; rdfs:subClassOf :SensitiveData .
:GENETIC_DATA a :PersonalDataCategory ; rdfs:subClassOf :SensitiveData .
:SEXUAL_DATA a :PersonalDataCategory ; rdfs:subClassOf :SensitiveData .
:RELIGIOUS_DATA a :PersonalDataCategory ; rdfs:subClassOf :SensitiveData .
:POLITICAL_DATA a :PersonalDataCategory ; rdfs:subClassOf :SensitiveData .

:SensitiveData a owl:Class ; rdfs:subClassOf :PersonalDataCategory .

# Finalidade (Propósito)
:Purpose a owl:Class .
:MedicalTreatment a :Purpose .
:Marketing a :Purpose .
:FraudPrevention a :Purpose .
:LegalCompliance a :Purpose .

# Consentimento
:Consent a owl:Class ;
    rdfs:subClassOf [
        owl:onProperty :hasExpiry ;
        owl:maxCardinality "1"^^xsd:nonNegativeInteger
    ] ;
    rdfs:subClassOf [
        owl:onProperty :hasScope ;
        owl:someValuesFrom :PersonalDataCategory
    ] ;
    rdfs:subClassOf [
        owl:onProperty :hasLegalBasis ;
        owl:someValuesFrom :LegalBasis
    ] .

:hasExpiry a owl:DatatypeProperty ; rdfs:domain :Consent ; rdfs:range xsd:dateTime .
:hasScope a owl:ObjectProperty ; rdfs:domain :Consent ; rdfs:range :PersonalDataCategory .
:isRevoked a owl:DatatypeProperty ; rdfs:domain :Consent ; rdfs:range xsd:boolean .
:revokedAt a owl:DatatypeProperty ; rdfs:domain :Consent ; rdfs:range xsd:dateTime .
:grantedAt a owl:DatatypeProperty ; rdfs:domain :Consent ; rdfs:range xsd:dateTime .
:hasLegalBasis a owl:ObjectProperty ; rdfs:domain :Consent ; rdfs:range :LegalBasis .

# Propriedades do evento LGPD
:hasController a owl:ObjectProperty ; rdfs:domain :LgpdAuditEvent ; rdfs:range :Controller .
:hasDataSubject a owl:ObjectProperty ; rdfs:domain :LgpdAuditEvent ; rdfs:range :DataSubject .
:hasLegalBasis a owl:ObjectProperty ; rdfs:domain :LgpdAuditEvent ; rdfs:range :LegalBasis .
:concernsDataCategory a owl:ObjectProperty ; rdfs:domain :LgpdAuditEvent ; rdfs:range :PersonalDataCategory .
:hasPurpose a owl:ObjectProperty ; rdfs:domain :LgpdAuditEvent ; rdfs:range :Purpose .
:hasConsent a owl:ObjectProperty ; rdfs:domain :LgpdAuditEvent ; rdfs:range :Consent .
:hasRetentionPeriod a owl:DatatypeProperty ; rdfs:domain :LgpdAuditEvent ; rdfs:range xsd:duration .
:hasInternationalTransfer a owl:ObjectProperty ; rdfs:domain :LgpdAuditEvent ; rdfs:range :InternationalTransfer .

# Transferência Internacional
:InternationalTransfer a owl:Class .
:MechanismAdequacy a owl:Class .
:SCCClaim a :MechanismAdequacy .
:BCRMechanism a :MechanismAdequacy .
:AdequacyDecision a :MechanismAdequacy .

:hasTransferMechanism a owl:ObjectProperty ; rdfs:domain :InternationalTransfer ; rdfs:range :MechanismAdequacy .
:hasAdequacyDecision a owl:ObjectProperty ; rdfs:domain :InternationalTransfer ; rdfs:range :AdequacyDecision .

# Direitos do Titular
:DataSubjectRight a owl:Class .
:RightToAccess a :DataSubjectRight .
:RightToErasure a :DataSubjectRight .
:RightToPortability a :DataSubjectRight .
:RightToRectification a :DataSubjectRight .

:DataSubjectRequest a owl:Class ;
    rdfs:subClassOf [
        owl:onProperty :hasRightType ;
        owl:someValuesFrom :DataSubjectRight
    ] ;
    rdfs:subClassOf [
        owl:onProperty :hasStatus ;
        owl:someValuesFrom :RequestStatus
    ] .

:RequestStatus a owl:Class .
:Pending a :RequestStatus .
:InProgress a :RequestStatus .
:Completed a :RequestStatus .
:Rejected a :RequestStatus .

:hasRightType a owl:ObjectProperty ; rdfs:domain :DataSubjectRequest ; rdfs:range :DataSubjectRight .
:hasStatus a owl:ObjectProperty ; rdfs:domain :DataSubjectRequest ; rdfs:range :RequestStatus .
:hasRequestDate a owl:DatatypeProperty ; rdfs:domain :DataSubjectRequest ; rdfs:range xsd:dateTime .
:hasCompletionDate a owl:DatatypeProperty ; rdfs:domain :DataSubjectRequest ; rdfs:range xsd:dateTime .

# SHACL Shapes (já definidos na proposta)
```

---

## API REST

### Endpoints Principais

```yaml
# ROPA (Art. 30) - Geração automática
GET /audit/owl/lgpd/ropa?controller={id}&from={date}&to={date}
Response: { 
  report: [ 
    { controller, purpose, legalBasis, dataCategory, recipient, retention, transfer, dataSubjectCategory } 
  ],
  generatedAt: "2026-12-14T10:30:00Z"
}

# Validação de base legal vs dado
POST /audit/owl/lgpd/validate
Body: { 
  "contextId": "cadastro",
  "dto": { "dataNascimento": "2010-01-01", "cpf": "123.456.789-00" },
  "dtoType": "PessoaDTO"
}
Response: { 
  "valid": false, 
  "violations": [
    { "shape": "SensitiveDataProcessingShape", "message": "Dados sensíveis requerem consentimento explícito" }
  ]
}

# Consentimento
GET /audit/owl/lgpd/consents?dataSubject={userId}&validOnly=true
GET /audit/owl/lgpd/consents/{id}/status
Response: { "valid": true, "expiresAt": "2027-12-31", "scope": ["HEALTH_DATA"], "revoked": false }

# Linhagem LGPD ↔ LogOperation
GET /audit/owl/lgpd/lineage?entityId={id}&entityType={type}
Response: { 
  lgpdEvents: [...],
  logOperations: [...],
  provenance: [ { lgpdEvent, logOperation, derivedFrom } ]
}

# Consentimento sync
POST /audit/owl/lgpd/consents/sync/{consentId}
POST /audit/owl/lgpd/consents/sync/all

# SHACL Validation
POST /audit/owl/lgpd/shacl/validate
Body: { "contextId": "cadastro", "axiom": "..." }

# Direitos do Titular
GET /audit/owl/lgpd/data-subject-requests?dataSubject={userId}&type={type}
GET /audit/owl/lgpd/data-subject-requests/{id}
POST /audit/owl/lgpd/data-subject-requests
Body: { "dataSubjectId": "...", "rightType": "ERASURE", "legalBasis": "EXPLICIT_CONSENT" }

# Transferência Internacional
POST /audit/owl/lgpd/international-transfer
Body: { "dataSubjectId": "...", "provenance": "...", "mechanism": "SCCClaim", "adequacyDecision": "AdequacyDecision_US_2023" }

# SHACL Validation
POST /audit/owl/lgpd/shacl/validate
Body: { "contextId": "cadastro", "axiom": "..." }
```

---

## Sync Services (Assíncronos)

### 1. LgpdAuditOwlSyncService
```java
@Service
@RequiredArgsConstructor
class LgpdAuditOwlSyncService {
    
    @EventListener
    @Async("owlSyncExecutor")
    public void onLgpdAuditPersisted(LgpdAuditPersistedEvent event) {
        // Gera axiomas Manchester → INSERT DATA no triple store
        // Atualiza lgpd_audit_owl_sync
    }
    
    @Scheduled(cron = "0 3 * * *")  // 03:00 diário
    public void reconcile() { ... }
}
```

### 2. ConsentOwlSyncService
```java
@Service
@RequiredArgsConstructor
class ConsentOwlSyncService {
    
    @EventListener
    @Async("owlSyncExecutor")
    public void onConsentChanged(ConsentChangedEvent event) {
        // Sincroniza indivíduo :Consent_{id} com vigência, escopo, revogação
    }
    
    @Scheduled(cron = "0 4 * * *")
    public void reconcileConsents() {
        // Verifica consentimentos expirados/revogados → atualiza :isRevoked, :hasExpiry
    }
}
```

---

## Queries SPARQL Especializadas

### 1. ROPA (Art. 30) Completo
```sparql
PREFIX : <http://ia-core.org/audit/lgpd#>
PREFIX prov: <http://www.w3.org/ns/prov#>

SELECT ?controller ?purpose ?legalBasis ?dataCategory ?recipient ?retention ?transfer ?dataSubjectCategory
WHERE {
    ?event a :LgpdAuditEvent ;
           :hasController ?controller ;
           :hasPurpose ?purpose ;
           :hasLegalBasis ?legalBasis ;
           :concernsDataCategory ?dataCategory ;
           :hasRetentionPeriod ?retention ;
           :hasDataSubject ?dataSubject .
    ?dataSubject a ?dataSubjectCategory .
    OPTIONAL { ?event :hasRecipient ?recipient }
    OPTIONAL { ?event :hasInternationalTransfer ?transfer }
}
ORDER BY ?controller ?purpose
```

### 2. Validação Base Legal vs Dado Sensível
```sparql
SELECT ?event ?legalBasis ?dataCategory WHERE {
    ?event a :LgpdAuditEvent ;
           :hasLegalBasis ?legalBasis ;
           :concernsDataCategory ?dataCategory .
    ?dataCategory rdfs:subClassOf* :SensitiveData .
    FILTER (?legalBasis NOT IN (:EXPLICIT_CONSENT, :VITAL_INTEREST))
}
```

### 3. Consentimentos Válidos por Titular
```sparql
SELECT ?consent ?scope ?expiry ?revoked WHERE {
    ?consent a :Consent ;
             :hasDataSubject :User_42 ;
             :hasScope ?scope ;
             :hasExpiry ?expiry ;
             :isRevoked ?revoked .
    FILTER (?expiry > now() && ?revoked = false)
}
```

### 4. Linhagem LGPD ↔ LogOperation
```sparql
SELECT ?lgpdEvent ?logOp ?entity ?timestamp ?operation WHERE {
    ?lgpdEvent a :LgpdAuditEvent ;
               prov:wasDerivedFrom ?logOp ;
               :occurredAt ?timestamp .
    ?logOp a :LogOperation ;
           :affectedEntity ?entity ;
           :hasOperation ?operation .
    FILTER (?entity = :User_42)
} ORDER BY ?timestamp
```

### 5. Consentimentos Expirados/Revogados (para limpeza)
```sparql
SELECT ?consent WHERE {
    ?consent a :Consent .
    { ?consent :hasExpiry ?expiry . FILTER (?expiry < now()) }
    UNION
    { ?consent :isRevoked true }
}
```

### 6. Direitos do Titular Pendentes
```sparql
SELECT ?request ?rightType ?status ?requestDate WHERE {
    ?request a :DataSubjectRequest ;
             :hasDataSubject ?dataSubject ;
             :hasRightType ?rightType ;
             :hasStatus ?status ;
             :hasRequestDate ?requestDate .
    FILTER (?dataSubject = :User_42)
}
```

---

## Dependencies

```xml
<dependencies>
    <!-- Jena + TDB (já em sparql-client-integration) -->
    <dependency>
        <groupId>org.apache.jena</groupId>
        <artifactId>jena-tdb</artifactId>
    </dependency>
    
    <!-- Openllet + SHACL (já em dl-business-rules-validation) -->
    <dependency>
        <groupId>com.github.openllet</groupId>
        <artifactId>openllet-owlapi</artifactId>
    </dependency>
    <dependency>
        <groupId>org.apache.jena</groupId>
        <artifactId>jena-shacl</artifactId>
    </dependency>
    
    <!-- PROV-O vocabulary -->
    <dependency>
        <groupId>org.eclipse.rdf4j</groupId>
        <artifactId>rdf4j-model</artifactId>
    </dependency>
</dependencies>
```

---

## Module Structure

```
ia-core-security-service/
├── src/main/java/com/ia/core/security/service/audit/owl/lgpd/
│   ├── generator/
│   │   └── LgpdOwlGenerator.java
│   ├── repository/
│   │   ├── LgpdAuditOwlRepository.java
│   │   ├── LgpdAuditOwlSyncRepository.java
│   │   └── ConsentOwlSyncRepository.java
│   ├── service/
│   │   ├── LgpdAuditOwlSyncService.java
│   │   ├── ConsentOwlSyncService.java
│   │   ├── LgpdOwlQueryService.java
│   │   └── RopaGenerator.java
│   ├── validation/
│   │   └── LgpdShaclValidator.java
│   ├── handler/
│   │   └── LgpdOwlAuditHandler.java
│   ├── config/
│   │   └── LgpdOwlConfiguration.java
│   └── event/
│       ├── LgpdAuditPersistedEvent.java
│       └── ConsentChangedEvent.java
└── src/main/resources/db/migration/
    ├── V20261214005__create_lgpd_audit_owl_sync_table.sql
    └── V20261214006__create_lgpd_consent_owl_sync_table.sql
```

---

## Tasks (Resumo)

| Fase | Tasks |
|------|-------|
| **1. Ontologia & Modelo** | T-010: `lgpd-core.owl` (classes, props, SHACL shapes completos)<br>T-011: Entidades JPA `LgpdAuditOwlSync`, `LgpdConsentOwlSync`<br>T-012: Flyway migrations (2 tabelas sync)<br>T-013: Repositories |
| **2. Generators** | T-020: `LgpdOwlGenerator` (AuditContext → Manchester axioms)<br>T-021: `ConsentOwlGenerator` (LgpdConsent → indivíduo OWL)<br>T-022: Auto-link PROV-O (LGPD ↔ LogOperation)<br>T-023: InternationalTransfer generator |
| **3. Sync Services** | T-030: `LgpdAuditOwlSyncService` (@Async, @EventListener)<br>T-031: `ConsentOwlSyncService` (vigência, revogação)<br>T-032: Jobs reconciliação noturnos |
| **4. Query Service** | T-040: `RopaGenerator` (SPARQL → relatório Art. 30)<br>T-041: `LgpdShaclValidator` (validação shapes LGPD)<br>T-042: `LgpdOwlQueryService` (endpoints REST)<br>T-043: `DataSubjectRightsService` (direitos do titular)<br>T-044: `InternationalTransferService` (transferência internacional) |
| **5. Handler Chain** | T-050: `LgpdOwlAuditHandler` (@Order HIGHEST_PRECEDENCE+3)<br>T-051: Registro na chain via `CoreSecurityServiceConfiguration` |
| **6. Observabilidade** | T-060: Métricas Prometheus (sync, SHACL violations, ROPA generation)<br>T-061: Health check triple store + SHACL engine |
| **6. Testes** | T-070: Testes SHACL (base legal inválida, sensível sem consentimento)<br>T-071: ROPA geração correta<br>T-072: Consentimento vigência/escopo/revogação<br>T-073: Linhagem LGPD ↔ LogOperation<br>T-074: Direitos do titular (acesso, eliminação, portabilidade, retificação)<br>T-075: Transferência internacional (mecanismo de adequação) |

---

## Riscos e Mitigação

| Risco | Mitigação |
|-------|-----------|
| **SHACL validation lenta** | Cache de shapes compilados; validação assíncrona; engine SHACL nativa Jena |
| **ROPA performance** | Query SPARQL otimizada; cache de relatório por período; paginação |
| **Consentimento expirado não detectado** | Job noturno atualiza `:isRevoked`/`:hasExpiry`; SHACL valida em tempo real |
| **Divergência relacional/ontológica** | Job reconciliação noturno; alerta em divergência |
| **Evolução ontologia LGPD** | Versionamento `owl:versionInfo`; migração SPARQL UPDATE |
| **Multi-tenancy vazamento** | Named graphs particionados por tenantId; RBAC no SPARQL endpoint |
| **Transferência Internacional não rastreada** | Entidade `InternationalTransfer` com mecanismo de adequação |
| **Direitos do Titular não atendidos** | Serviço `DataSubjectRightsService` com endpoints REST |
| **Transferência Internacional não auditada** | Entidade `InternationalTransfer` com mecanismo de adequação e decisão de adequação |

---

## Critérios de Aceitação

| Critério | Verificação |
|----------|-------------|
| **ROPA válido** | Relatório gerado passa validação jurídica (amostragem 100 eventos) |
| **SHACL bloqueia** | Teste: dado sensível + LEGITIMATE_INTEREST → violação SHACL detectada |
| **Consentimento vigência** | Consentimento expirado → `:isRevoked=true` atualizado pelo job noturno |
| **Linhagem integrada** | Query `prov:wasDerivedFrom` retorna LGPD + LogOperation correlacionados |
| **Sync < 10s** | Métrica `lgpd_owl_sync_latency_p95 < 10s` |
| **Reconciliação** | Job noturno reporta 0 divergências após 24h |
| **Direitos do titular** | Solicitação de eliminação cria `ErasureRequest` com status `PENDING` |
| **Transferência internacional** | Entidade `InternationalTransfer` com mecanismo de adequação registrado |
| **Multi-tenancy isolado** | Teste: tenant A não vê eventos de tenant B |
| **Bootstrap histórico** | Script processa 100k ops em < 30min, idempotente |
| **Rollback ontologia** | Script rollback restaura versão anterior em < 5min |
| **Disaster recovery** | Restore triple store em < 4h (RTO) |

---

## Workflow de Execução

1. **Validar readiness:** `python3 scripts/validate_change_readiness.py owl-audit-lgpdaudit`
2. **Sincronizar tasks:** `scripts/update_change_task.py` a cada task concluída
3. **Ao concluir Fase 7:** Declarar change desbloqueadora para futuras mudanças (ex: `dl-temporal-reasoning`, `dl-shacl-integration`)
4. **Arquivar:** Somente com consentimento explícito via `scripts/archive_change.py`

---

## Referências CDU/RN/TC

| CDU | Descrição |
|-----|-----------|
| CDU-LGPD-001 | Ontologia LGPD base (classes, props, SHACL shapes) |
| CDU-LGPD-002 | Entidades e persistência de sync (LGPD + Consentimento) |
| CDU-LGPD-003 | Generators de axiomas (LGPD + Consentimento) |
| CDU-LGPD-004 | PROV-O auto-link LGPD ↔ LogOperation |
| CDU-LGPD-005 | Sync assíncrono + reconciliação (LGPD + Consentimento) |
| CDU-LGPD-006 | Query service (ROPA, validação, consentimentos, linhagem, direitos do titular, transferência internacional) |
| CDU-LGPD-007 | SHACL validation (base legal, sensíveis, consentimento) |
| CDU-LGPD-008 | Handler na chain of responsibility |
| CDU-LGPD-009 | Observabilidade + feature flag + documentação |

| RN | Descrição |
|----|-----------|
| RN-LGPD-001 | Ontologia LGPD base obrigatória com SHACL shapes |
| RN-LGPD-002 | Sync status persistido obrigatório (LGPD + Consentimento) |
| RN-LGPD-003 | Generators devem usar vocabulário controlado |
| RN-LGPD-004 | PROV-O link LGPD ↔ LogOperation obrigatório |
| RN-LGPD-005 | Sync assíncrono + retry + circuit breaker + bulkhead + rate limiter; reconciliação diária |
| RN-LGPD-006 | ROPA + validação base legal + consentimentos + linhagem + direitos do titular + transferência internacional obrigatórios |
| RN-LGPD-007 | SHACL validation obrigatória (base legal, sensíveis, consentimento, transferência internacional) |
| RN-LGPD-008 | Handler na chain após OwlLogOp; erro não quebra chain |
| RN-LGPD-009 | Métricas + health check + feature flag + documentação |

| TC | Descrição |
|----|-----------|
| TC-LGPD-001 | Ontologia LGPD + SHACL carregada e válida no TDB |
| TC-LGPD-002 | Entidades sync persistidas e recuperadas |
| TC-LGPD-003 | Generators produzem axiomas válidos com vocabulário controlado |
| TC-LGPD-004 | PROV-O link LGPD ↔ LogOperation funcional |
| TC-LGPD-005 | Sync assíncrono < 10s; reconciliação 0 divergências |
| TC-LGPD-006 | ROPA + validação base legal + consentimentos + linhagem + direitos do titular + transferência internacional funcionais |
| TC-LGPD-007 | SHACL validation bloqueia base legal inválida, sensível sem consentimento |
| TC-LGPD-008 | Handler na ordem correta; erro não propaga |
| TC-LGPD-009 | Métricas expostas; health check; feature flag; documentação |
| TC-LGPD-010 | Direitos do titular: solicitação de eliminação cria `ErasureRequest` com status `PENDING` |
| TC-LGPD-011 | Transferência internacional: entidade `InternationalTransfer` com mecanismo de adequação registrado |
| TC-LGPD-012 | Multi-tenancy isolado: tenant A não vê eventos de tenant B |
| TC-LGPD-013 | Bootstrap histórico: script processa 100k ops em < 30min, idempotente |
| TC-LGPD-014 | Rollback ontologia: script rollback restaura versão anterior em < 5min |
| TC-LGPD-015 | Disaster recovery: restore triple store em < 4h (RTO) |

## Refinamento 2026-12-21 (ontologia)

- **Stack faseado:** Fase 1 usa OWL API + Openllet (já no projeto); Jena TDB, SPARQL e SHACL entram na Fase 2.
- **SHACL é complementar:** a semântica normativa é OWL 2 DL; SHACL valida a ABox.
- **Núcleo OWL:** permanece em `ia-core-llm-service` (decisão de 2026-12-21); este módulo de segurança depende dele ou duplica a infraestrutura - risco registrado.

## Fluxo completo (panorama)

**Entrada:** gravação de `LgpdAuditAccess`/`LgpdConsent` no relacional.
1. **Evento** - `LgpdOwlSyncService` recebe o evento de gravação.
2. **Geração** - `LgpdOwlGenerator` cria axiomas (evento, controller, titular, base legal, categorias, finalidade, consentimento, retenção, escopo).
3. **Persistência** - `LgpdOwlRepository` grava no named graph; status em `LGPD_AUDIT_OWL_SYNC`.
4. **Validação** - `LgpdShaclValidator`: base legal do Art. 7º, sensível exige consentimento explícito ou interesse vital (art. 11), consentimento vigente, finalidade, transferência com adequação, minimização.
5. **Consentimento** - `ConsentOwlSync` reflete concessão, revogação, expiração e escopo.
6. **ROPA** - `RopaGenerator` gera o relatório do Art. 30 via SPARQL.
7. **Direitos do titular** - `LgpdDataSubjectRightsService` registra pedido (acesso, eliminação, portabilidade, retificação) e status; eliminação propaga ao triple store preservando linhagem PROV-O.
8. **Transferência internacional** - `LgpdInternationalTransferValidator` verifica mecanismo de adequação.
9. **Falha** - violação SHACL marca a sincronização como falha e alerta; retry idempotente.
**Saída:** grafo LGPD validado, ROPA e atendimento de direitos.
**Pontos a fechar:** typo da tabela, pacote, retenção/minimização no triple store, PII.
