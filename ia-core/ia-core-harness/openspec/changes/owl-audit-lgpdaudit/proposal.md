# Proposal: Auditoria LGPD (LgpdAuditAccess) Baseada em Ontologia (OWL 2 DL)

## Why

### Problema Atual
- `LgpdAuditAccess` persistido apenas em tabela relacional (`LGPD_AUDIT_ACCESS`) com campos em strings livres
- Campos críticos sem validação semântica: `dataAffected` (descrição livre), `legalBasis` (string livre), `executionContext` (string livre)
- **ROPA (Art. 30 LGPD)**: relatório manual via SQL complexo, propenso a erros, sem validação de consistência
- **Validação de base legal**: código imperativo, não declarativo; impossível detectar conflitos (ex: dado sensível com `LEGITIMATE_INTEREST` sem consentimento explícito)
- **Consentimento**: vigência/escopo validados em código, não rastreáveis semanticamente; não há validação de sobreposição entre consentimento e operação
- **Linhagem**: `logOperationId` nullable FK → proveniência frágil, sem rastreabilidade completa
- **Princípios LGPD** (Art. 6, 7, 11): finalidade, minimização, consentimento explícito para sensíveis — validados em código, não auditáveis semanticamente
- **Revogação de consentimento**: não há mecanismo automático de invalidação de operações anteriores com base em consentimento revogado
- **Transferência Internacional**: não há rastreamento de mecanismos de adequação (SCC, CRC-Shredding, etc.)
- **Direitos do Titular**: não há mecanismo automático para acesso, eliminação, portabilidade ou retificação de dados pessoais

### Oportunidade
O ia-core já possui infraestrutura ontológica completa:
- **Jena TDB Local** (arquivo) para armazenamento triplas
- **OWL 2 DL** + **Openllet Reasoner** para raciocínio
- **SPARQL 1.1** para queries semânticas nativas
- **PROV-O** (Provenance Ontology) para linhagem nativa
- **SHACL** para validação de constraints
- **Allen's Algebra** via propriedade `:occurredAt` + reasoner

### Solução: LgpdAuditAccess como Axiomas OWL 2 DL

Cada evento LGPD → Indivíduo OWL + axiomas representando o tratamento:

```turtle
:LgpdEvent_12345 a :LgpdAuditEvent ;
    :hasController :Org_Example ;
    :hasDataSubject :User_42 ;
    :hasLegalBasis :EXPLICIT_CONSENT ;
    :concernsDataCategory :HEALTH_DATA ;
    :hasPurpose :MedicalTreatment ;
    :hasConsent :Consent_9876 ;
    :occurredAt "2026-12-14T10:30:00Z"^^xsd:dateTime ;
    :hasRetentionPeriod "P5Y"^^xsd:duration ;
    :hasInternationalTransfer :Transfer_CrossBorder_1 ;
    prov:wasDerivedFrom :LogOp_12345 .  # Linhagem com LogOperation
```

## What Changes

### Novos Componentes

| Componente | Responsabilidade |
|------------|------------------|
| `LgpdOwlGenerator` | Gera axiomas OWL a partir de `LgpdAuditAccess` / `AuditContext` |
| `LgpdOwlRepository` | SPARQL CRUD + queries LGPD (ROPA, base legal, consentimento) |
| `LgpdOwlSyncService` | Sync assíncrono relacional → ontológico |
| `LgpdShaclValidator` | Validação SHACL shapes LGPD (base legal, consentimento, sensíveis, finalidade) |
| `RopaGenerator` | Gera relatório ROPA (Art. 30) via SPARQL |
| `ConsentOwlSync` | Sincroniza `LgpdConsent` → ontologia (vigência, escopo, revogação) |
| `LgpdDataSubjectRightsService` | Implementa direitos do titular (acesso, eliminação, portabilidade, retificação) |
| `LgpdInternationalTransferValidator` | Valida transferências internacionais (mecanismos de adequação) |

### Ontologia (`lgpd-core.owl`)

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

# SHACL Shapes (Validação LGPD)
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

# Finalidade declarada vs executada (Finalidade Legítima)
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
```

### ROPA Automático (Art. 30) via SPARQL

```sparql
# Query base para ROPA Art. 30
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

### Validação de Consentimento (Sincronização)

```turtle
# Sincronização LgpdConsent → Ontologia
:Consent_9876 a :Consent ;
    :hasScope :HEALTH_DATA, :IDENTIFICATION_DATA ;
    :hasExpiry "2027-12-31T23:59:59Z"^^xsd:dateTime ;
    :isRevoked false ;
    :grantedAt "2026-01-15T10:00:00Z"^^xsd:dateTime ;
    :hasDataSubject :User_42 ;
    :hasLegalBasis :EXPLICIT_CONSENT .
```

### Revogação de Consentimento

```turtle
# Revogação de consentimento
:Consent_9876 a :Consent ;
    :isRevoked true ;
    :revokedAt "2026-12-14T15:00:00Z"^^xsd:dateTime ;
    :revocationReason "Usuário solicitou exclusão via portal de privacidade" .
```

### Transferência Internacional

```turtle
# Transferência internacional com mecanismo de adequação
:Transfer_123 a :InternationalTransfer ;
    :hasTransferMechanism :SCC_Contract_2021 ;
    :hasAdequacyDecision :AdequacyDecision_US_2023 ;
    :hasDataSubject :User_42 ;
    :hasPurpose :MedicalTreatment ;
    :hasLegalBasis :CONSENT .
```

### Direitos do Titular

```turtle
# Solicitação de eliminação (Art. 17 LGPD)
:ErasureRequest_456 a :ErasureRequest ;
    :hasDataSubject :User_42 ;
    :hasRightType :RightToErasure ;
    :hasStatus :InProgress ;
    :hasRequestDate "2026-12-14T14:00:00Z"^^xsd:dateTime ;
    :hasLegalBasis :EXPLICIT_CONSENT ;
    :hasDataSubjectConfirmation "true"^^xsd:boolean .

# Solicitação de portabilidade (Art. 20 LGPD)
:PortabilityRequest_789 a :DataSubjectRequest ;
    :hasRightType :RightToPortability ;
    :hasStatus :Completed ;
    :hasRequestDate "2026-12-13T09:00:00Z"^^xsd:dateTime ;
    :hasCompletionDate "2026-12-13T14:30:00Z"^^xsd:dateTime ;
    :hasDataSubject :User_42 ;
    :exportFormat :JSON .
```

## What Changes (Resumo)

| Camada | Atual (Relacional) | Nova (Ontológica) |
|--------|-------------------|-------------------|
| **Armazenamento** | Tabela `LGPD_AUDIT_ACCESS` | Triple Store + Named Graph `<lgpd:events>` |
| **Base Legal** | String livre | Vocabulário controlado (`:LegalBasis` enum) |
| **Dado Afetado** | String livre | Taxonomia `:PersonalDataCategory` → `:SensitiveData` |
| **ROPA** | SQL manual | SPARQL automático (Art. 30) |
| **Base Legal vs Dado** | Código imperativo | Axiomas + SHACL (reasoner) |
| **Consentimento** | Tabela separada | Indivíduo OWL com vigência/escopo/revogação |
| **Linhagem** | FK nullable | `prov:wasDerivedFrom` (PROV-O) |
| **Compliance** | Código | Axiomas + SHACL + Reasoner |
| **Direitos do Titular** | Código imperativo | `DataSubjectRequest` + eventos SPARQL |
| **Transferência Internacional** | Não registrado | `InternationalTransfer` com mecanismo de adequação |

## Capabilities

### New Capabilities
- `audit/lgpd-ontology`: Persistência ontológica LGPD
- `audit/lgpd-shacl`: Validação SHACL shapes LGPD
- `audit/lgpd-ropa`: Geração automática ROPA (Art. 30)
- `audit/lgpd-consent-sync`: Sincronização consentimento → ontologia
- `audit/lgpd-sparql`: Queries SPARQL especializadas LGPD
- `audit/lgpd-data-subject-rights`: Gestão de direitos do titular (acesso, eliminação, portabilidade, retificação)
- `audit/lgpd-international-transfer`: Gestão de transferência internacional com mecanismos de adequação

### Modified Capabilities
- `audit/lgpd-reconciliation`: Complementado por persistência ontológica
- `audit/chain-of-responsibility`: Handler `LgpdOwlAuditHandler`
- `validation/dl-business-rules`: Regras LGPD como axiomas

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-security-service` | Novos services, validators, SHACL shapes, serviços de direitos do titular |
| `ia-core-security-model` | Entidades JPA para sync status |
| `ia-core-harness` | Documentação, ADRs, shapes SHACL |

### Banco de Dados
- **Novas tabelas**: `LGD_AUDIT_OWL_SYNC` (status sincronização)
- **Triple Store**: Named graph `<lgpd:events>`
- **SHACL Shapes**: Arquivos `.ttl` carregados no triple store
- **Migração**: Flyway para tabelas sync + script inicial ontologia + shapes

## Referências
- **LGPD (Lei 13.709/2018)** — Arts. 6, 7, 9, 11, 15-20, 30, 33-34, 37
- **PROV-O** (W3C) — Provenance Ontology
- **SHACL** (W3C) — Shapes Constraint Language
- **OWL 2 DL + Openllet** — Raciocínio semântico
- **SPARQL 1.1** — Queries nativas