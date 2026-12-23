# Design: Auditoria LogOperation Baseada em Ontologia (OWL 2 DL)

## Context (Estado Atual)

| Componente | Estado |
|------------|--------|
| **LogOperation** | Entidade JPA @Table(LOG_OPERATION), JSON LOB em oldValue/newValue |
| **LogOperationService** | CRUD + listeners ThreadLocal + logBeforeSave/logAfterSave |
| **LogOperationRepository** | JPA + BaseEntityRepository |
| **Chain of Responsibility** | LogOperationHandler → LgpdAuditHandler (Order HIGHEST_PRECEDENCE/+1) |
| **Ontologia base** | `audit-core.owl` (change `owl-audit-model`) |
| **SPARQL Client** | Jena TDB Local (change `sparql-client-integration`) |

## Goals / Non-Goals

**Goals:**
1. Gerar axiomas OWL 2 DL (Manchester) para cada LogOperation
2. Persistir em Triple Store (Named Graph `urn:ia-core:{tenant}:logoperation:events`)
3. Queries SPARQL: linhagem, temporal (Allen), anomalias, agregações
4. Sync assíncrono relacional → ontológico (event-driven)
5. PROV-O nativo para proveniência (prov:wasDerivedFrom)
6. Allen's Algebra via reasoner para queries temporais
7. Multi-tenancy via named graphs por tenant
8. Soft delete via propriedade `:deletedAt`
9. Versionamento de ontologia (owl:versionInfo, owl:priorVersion)

**Non-Goals:**
- Substituir tabela relacional (fonte de verdade continua relacional)
- Substituir LogOperationService (coexistência)
- Interface visual de queries (apenas API REST + SPARQL endpoint)

## Decisions

### D-01: Representação do Evento
**Decisão:** Cada LogOperation → Indivíduo `:LogOp_{id}` com axiomas completos.

```manchester
Individual: :LogOp_12345
  Types: :LogOperation, :UpdateOperation
  Facts: 
    :hasActor :User_joao,
    :affectedEntity :User_42,
    :hasOperation :UpdateOperation,
    :occurredAt "2026-12-14T10:30:00Z"^^xsd:dateTime,
    :hasOldState :UserState_12344,
    :hasNewState :UserState_12345,
    prov:wasDerivedFrom :LogOp_12344 .
```

### D-02: Estados da Entidade (EntityState)
**Decisão:** Snapshots como indivíduos `:EntityState` com atributos tipados e versionamento.

```manchester
Individual: :UserState_12345
  Types: :EntityState
  Facts:
    :stateOf :User_42,
    :stateVersion 5,
    :validFrom "2026-12-14T10:30:00Z"^^xsd:dateTime ,
    :validTo "2026-12-14T10:35:00Z"^^xsd:dateTime ,
    :hasAttribute [ :attributeName "email" ; :attributeValue "joao@novo.com" ; :attributeType "xsd:string" ],
    :hasAttribute [ :attributeName "status" ; :attributeValue "ACTIVE" ; :attributeType "xsd:string" ] .
```

### D-03: Linhagem PROV-O Nativa
**Decisão:** Usar `prov:wasDerivedFrom` entre LogOperations consecutivos na mesma entidade.

```sparql
# Auto-link na geração: novo LogOp prov:wasDerivedFrom último LogOp da mesma entidade
INSERT {
    :LogOp_NEW prov:wasDerivedFrom ?lastOp .
} WHERE {
    ?lastOp a :LogOperation ;
            :affectedEntity ?entity ;
            :occurredAt ?time .
    FILTER (?entity = :User_42)
    ORDER BY DESC(?time) LIMIT 1
}
```

### D-04: Allen's Algebra Temporal
**Decisão:** Propriedade `:occurredAt` (xsd:dateTime) + reasoner para relações temporais.

```sparql
# Allen: during (operação durante janela)
SELECT ?op WHERE {
    ?op :occurredAt ?t .
    FILTER (allen:during(?t, :MaintenanceWindow_20261214))
}

# Allen: meets (operação imediatamente após outra)
SELECT ?op1 ?op2 WHERE {
    ?op1 :occurredAt ?t1 .
    ?op2 :occurredAt ?t2 .
    FILTER (allen:meets(?t1, ?t2))
}
```

### D-05: Named Graph por Tenant e Domínio
**Decisão:** Named Graphs por tenant e domínio para isolamento e performance.

| Graph URI | Conteúdo |
|-----------|----------|
| `<tenant:{id}:logoperation:base>` | TBox compartilhada (classes, propriedades) |
| `urn:ia-core:{tenant}:logoperation:events` | Todos os eventos LogOperation |
| `<tenant:{id}:logoperation:states>` | EntityStates (snapshots) |
| `<tenant:{id}:logoperation:lineage>` | Edges prov:wasDerivedFrom |

### D-06: Sync Assíncrono Relacional → Ontológico
**Decisão:** Event-driven via `ApplicationEventPublisher` + `@Async` com idempotência por hash de axioma.

```
SaveSecuredBaseService.performSave()
    → LogOperationService.logAfterSave() (relacional commitado)
    → Publica LogOperationPersistedEvent
    → LogOperationOwlSyncService.onEvent() (@Async)
        → LogOperationOwlGenerator.generate(event)
        → Hash do axioma → verifica idempotência
        → Triple Store INSERT DATA (batch)
        → Atualiza LOG_OPERATION_OWL_SYNC (status=SYNCED, owl_axiom_hash)
```

### D-07: Soft Delete via Propriedade Ontológica
**Decisão:** Soft delete via propriedade `:deletedAt` + FILTER SPARQL.

```sparql
# Filtro padrão exclui soft-deleted
SELECT ?op WHERE {
    ?op a :LogOperation .
    FILTER NOT EXISTS { ?op :deletedAt ?d }
}
```

### D-08: Versionamento de Ontologia
**Decisão:** Versionamento semântico via `owl:versionInfo`, `owl:priorVersion`, `owl:backwardCompatibleWith`/`owl:incompatibleWith`. Migração via SPARQL UPDATE.

```turtle
:LogOperation a owl:Class ;
    owl:versionInfo "1.0.0" ;
    owl:priorVersion :LogOperation_v0.9.0 ;
    owl:backwardCompatibleWith :LogOperation_v0.9.0 .
```

### D-09: Multi-tenancy via Named Graphs
**Decisão:** Named Graphs particionados por `tenantId`.

| Graph URI | Conteúdo |
|-----------|----------|
| `<tenant:{id}:logoperation:base>` | TBox compartilhada (classes, propriedades) |
| `urn:ia-core:{tenant}:logoperation:events` | Todos os eventos LogOperation |
| `<tenant:{id}:logoperation:states>` | EntityStates (snapshots) |
| `<tenant:{id}:logoperation:lineage>` | Edges prov:wasDerivedFrom |

### D-10: Soft Delete via Propriedade Ontológica
**Decisão:** Soft delete via propriedade `:deletedAt` + FILTER SPARQL padrão.

```sparql
# Filtro padrão exclui soft-deleted
SELECT ?op WHERE {
    ?op a :LogOperation .
    FILTER NOT EXISTS { ?op :deletedAt ?d }
}
```

### D-11: Sync Assíncrono com Idempotência por Hash
**Decisão:** Sync assíncrono com idempotência baseada em hash do axioma (não apenas ID).

```
SaveSecuredBaseService.performSave()
    → LogOperationService.logAfterSave() (relacional commitado)
    → Publica LogOperationPersistedEvent
    → LogOperationOwlSyncService.onEvent() (@Async)
        → LogOperationOwlGenerator.generate(event)
        → Hash do axioma (SHA-256) → verifica idempotência vs LOG_OPERATION_OWL_SYNC.owl_axiom_hash
        → Triple Store INSERT DATA (batch)
        → Atualiza LOG_OPERATION_OWL_SYNC (status=SYNCED, owl_axiom_hash, owl_individual_iri)
```

### D-12: Bootstrap Histórico e Disaster Recovery
**Decisão:** Script de bootstrap para carga de dados legados + runbook de disaster recovery.

```bash
# bootstrap-historical-audit.sh
# Processa LOG_OPERATION e LGPD_AUDIT_ACCESS histórico → Triple Store
# Gera axiomas para todos os registros existentes
# Popula tabelas de sync com status=SYNCED
```

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
                        LOGOPERATION ONTOLOGY LAYER
└─────────────────────────────────────────────────────────────────┘

┌──────────────┐    ┌──────────────────────┐    ┌──────────────────────┐
│ LogOperation │───▶│ LogOperationOwlGen   │───▶│ Triple Store (TDB)   │
│ (relacional) │    │ (AuditContext →      │    │ Named Graphs:        │
│ LOG_OPERATION│    │  Manchester axioms)  │    │ - base (TBox)        │
└──────────────┘    └──────────────────────┘    │ - events (ABox)      │
                                                │ - states (snapshots) │
                                                │ - lineage (PROV-O)   │
                                                └──────────┬───────────┘
                                                         │
                              ┌──────────────────────────┘
                              ▼
                    ┌──────────────────────┐
                    │   SPARQL Query API   │
                    │ - Lineage queries    │
                    │ - Temporal (Allen)   │
                    │ - Anomaly detection  │
                    │ - Aggregations       │
                    └──────────┬───────────┘
                               │
                    ┌──────────▼───────────┐
                    │  Openllet Reasoner   │
                    │ - Temporal reasoning │
                    │ - Consistency check  │
                    │ - Inference          │
                    └──────────────────────┘
```

---

## Data Model

### Entidades de Sync (Relacional)

```sql
-- Status de sincronização LogOperation → Ontologia
CREATE TABLE log_operation_owl_sync (
    log_operation_id BIGINT PRIMARY KEY REFERENCES LOG_OPERATION(id),
    sync_status VARCHAR(20) NOT NULL,  -- PENDING, SYNCED, FAILED
    owl_individual_iri VARCHAR(500),   -- :LogOp_12345
    owl_axiom_hash VARCHAR(64),        -- SHA-256 do axioma para idempotência
    sync_attempts INTEGER DEFAULT 0,
    last_sync_at TIMESTAMP,
    last_error TEXT,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_log_op_owl_sync_status ON log_operation_owl_sync(sync_status);
CREATE INDEX idx_log_op_owl_sync_attempts ON log_operation_owl_sync(sync_attempts);
CREATE INDEX idx_log_op_owl_sync_hash ON log_operation_owl_sync(owl_axiom_hash);
```

### Ontologia (`logoperation-core.owl`)

```turtle
@prefix : <http://ia-core.org/audit/logoperation#> .
@prefix prov: <http://www.w3.org/ns/prov#> .
@prefix xsd: <http://www.w3.org/2001/XMLSchema#> .
@prefix allen: <http://www.w3.org/2006/time#> .
@prefix owl: <http://www.w3.org/2002/07/owl#> .

:LogOperation a owl:Class ;
    rdfs:subClassOf prov:Activity ;
    rdfs:label "Operação de log de auditoria" ;
    owl:versionInfo "1.0.0" ;
    owl:priorVersion :LogOperation_v0.9.0 ;
    owl:backwardCompatibleWith :LogOperation_v0.9.0 .

:WriteOperation a owl:Class ; rdfs:subClassOf :LogOperation .
:CreateOperation a owl:Class ; rdfs:subClassOf :WriteOperation .
:UpdateOperation a owl:Class ; rdfs:subClassOf :WriteOperation .
:DeleteOperation a owl:Class ; rdfs:subClassOf :WriteOperation .
:ReadOperation a owl:Class ; rdfs:subClassOf :LogOperation .

:WriteOperation a owl:Class ; rdfs:subClassOf :LogOperation .

:hasActor a owl:ObjectProperty ; rdfs:domain :LogOperation ; rdfs:range :Actor .
:hasOperation a owl:ObjectProperty ; rdfs:domain :LogOperation ; rdfs:range :LogOperationType .
:affectedEntity a owl:ObjectProperty ; rdfs:domain :LogOperation .
:hasOldState a owl:ObjectProperty ; rdfs:domain :LogOperation ; rdfs:range :EntityState .
:hasNewState a owl:ObjectProperty ; rdfs:domain :LogOperation ; rdfs:range :EntityState .
:occurredAt a owl:DatatypeProperty ; rdfs:domain :LogOperation ; rdfs:range xsd:dateTime .
prov:wasDerivedFrom a owl:ObjectProperty ; rdfs:domain :LogOperation ; rdfs:range :LogOperation .
prov:wasGeneratedBy a owl:ObjectProperty ; rdfs:domain :EntityState ; rdfs:range :LogOperation .

:EntityState a owl:Class .
:hasAttribute a owl:ObjectProperty ; rdfs:domain :EntityState .
:attributeName a owl:DatatypeProperty ; rdfs:domain :EntityState ; rdfs:range xsd:string .
:attributeValue a owl:DatatypeProperty ; rdfs:domain :EntityState ; rdfs:range xsd:string .
:attributeType a owl:DatatypeProperty ; rdfs:domain :EntityState ; rdfs:range xsd:string .
:stateVersion a owl:DatatypeProperty ; rdfs:domain :EntityState ; rdfs:range xsd:integer .
:validFrom a owl:DatatypeProperty ; rdfs:domain :EntityState ; rdfs:range xsd:dateTime .
:validTo a owl:DatatypeProperty ; rdfs:domain :EntityState ; rdfs:range xsd:dateTime .
:deletedAt a owl:DatatypeProperty ; rdfs:domain :EntityState ; rdfs:range xsd:dateTime .
:deletionReason a owl:DatatypeProperty ; rdfs:domain :EntityState ; rdfs:range xsd:string .

# Allen's Algebra properties (para reasoner temporal)
allen:before a owl:ObjectProperty ; owl:transitiveProperty true .
allen:meets a owl:ObjectProperty .
allen:overlaps a owl:ObjectProperty .
allen:during a owl:ObjectProperty .
allen:starts a owl:ObjectProperty .
allen:finishes a owl:ObjectProperty .
allen:equals a owl:ObjectProperty .

# Versionamento de ontologia
:LogOperation a owl:Class ;
    owl:versionInfo "1.0.0" ;
    owl:priorVersion :LogOperation_v0.9.0 ;
    owl:backwardCompatibleWith :LogOperation_v0.9.0 .
```

---

## API REST (SPARQL Query Service)

### Endpoints Principais

```yaml
# Linhagem completa de entidade
GET /audit/owl/logoperation/lineage?entityId={id}&entityType={type}&tenantId={id}
Response: { operations: [ { id, type, timestamp, actor, oldState, newState } ] }

# Queries temporais (Allen's Algebra)
GET /audit/owl/logoperation/temporal?relation=during&window=MaintenanceWindow_20261214&tenantId={id}
GET /audit/owl/logoperation/temporal?relation=before&referenceOp=LogOp_12345&tenantId={id}

# Anomalias
GET /audit/owl/logoperation/anomalies?type=update_without_create&tenantId={id}
GET /audit/owl/logoperation/anomalies?type=delete_without_create&tenantId={id}

# Agregações
GET /audit/owl/logoperation/stats?actor=User_joao&from=2026-12-01&to=2026-12-31&tenantId={id}
GET /audit/owl/logoperation/stats?entityType=User&groupBy=operationType&tenantId={id}

# SPARQL livre (protegido, RBAC)
POST /audit/owl/sparql
Body: { "query": "SELECT ...", "limit": 1000 }
Headers: { "X-Tenant-ID": "{id}" }
```

---

## Sync Service (Assíncrono com Idempotência)

```java
@Service
@RequiredArgsConstructor
class LogOperationOwlSyncService {
    
    private final LogOperationOwlGenerator generator;
    private final SparqlClient sparqlClient;
    private final LogOperationOwlSyncRepository syncRepo;
    private final Resilience4jCircuitBreaker circuitBreaker;
    
    @EventListener
    @Async("owlSyncExecutor")
    public void onLogOperationPersisted(LogOperationPersistedEvent event) {
        Long logOpId = event.getLogOperationId();
        String tenantId = event.getTenantId();
        
        // Idempotência: verifica se já sincronizado com mesmo hash
        var sync = syncRepo.findById(logOpId);
        if (sync != null && sync.getSyncStatus() == SYNCED) {
            String currentHash = generator.computeHash(event.getAuditContext());
            if (currentHash.equals(sync.getOwlAxiomHash())) {
                return; // Já sincronizado com mesmo conteúdo
            }
        }
        
        try {
            // Gera axiomas
            Set<OWLAxiom> axioms = generator.generate(event.getAuditContext(), logOpId);
            String axiomHash = Hashing.sha256().hashString(axioms.toString(), StandardCharsets.UTF_8).toString();
            
            // Converte para INSERT DATA SPARQL (batch)
            String insertData = toInsertData(axioms, tenantId);
            
            // Executa no triple store
            sparqlClient.update(insertData);
            
            // Atualiza status com hash
            syncRepo.updateStatus(logOpId, SYNCED, ":LogOp_" + logOpId, axiomHash);
            
        } catch (Exception e) {
            syncRepo.incrementAttempts(logOpId, e.getMessage());
            // Circuit breaker + alerta se tentativas > 3
        }
    }
    
    // Job de reconciliação noturno
    @Scheduled(cron = "0 2 * * *")
    public void reconcile() {
        List<Long> pending = syncRepo.findPendingOrFailed(MAX_ATTEMPTS);
        pending.forEach(id -> onLogOperationPersisted(new LogOperationPersistedEvent(id)));
    }
    
    // Bootstrap histórico
    @Transactional
    public void bootstrapHistorical() {
        // Processa LOG_OPERATION histórico em lotes
        // Gera axiomas para todos os registros existentes
        // Popula tabelas de sync com status=SYNCED
    }
}
```

---

## Queries SPARQL Especializadas

### 1. Linhagem Completa
```sparql
PREFIX : <http://ia-core.org/audit/logoperation#>
PREFIX prov: <http://www.w3.org/ns/prov#>

SELECT ?op ?type ?timestamp ?actor ?oldState ?newState WHERE {
    ?op a :LogOperation ;
        :affectedEntity ?entity ;
        :occurredAt ?timestamp ;
        :hasActor ?actor ;
        :hasOperation ?type ;
        :hasOldState ?oldState ;
        :hasNewState ?newState .
    FILTER (?entity = :User_42)
    FILTER NOT EXISTS { ?op :deletedAt ?d }
} ORDER BY ?timestamp
```

### 2. Allen's Algebra - Durante Janela
```sparql
PREFIX allen: <http://www.w3.org/2006/time#>

SELECT ?op ?timestamp WHERE {
    ?op a :LogOperation ;
        :occurredAt ?timestamp .
    FILTER (allen:during(?timestamp, :MaintenanceWindow_20261214))
    FILTER NOT EXISTS { ?op :deletedAt ?d }
}
```

### 3. Anomalia: UPDATE sem CREATE prévio
```sparql
SELECT ?updateOp ?entity WHERE {
    ?updateOp a :UpdateOperation ;
              :affectedEntity ?entity ;
              :occurredAt ?updateTime .
    FILTER NOT EXISTS {
        ?createOp a :CreateOperation ;
                  :affectedEntity ?entity ;
                  :occurredAt ?createTime .
        FILTER (?createTime < ?updateTime)
    }
    FILTER NOT EXISTS { ?updateOp :deletedAt ?d }
}
```

### 4. Entidades Modificadas por Usuário
```sparql
SELECT DISTINCT ?entity ?count WHERE {
    ?op a :WriteOperation ;
        :hasActor :User_joao ;
        :affectedEntity ?entity ;
        :occurredAt ?time .
    FILTER (?time >= "2026-12-01"^^xsd:dateTime && ?time <= "2026-12-31"^^xsd:dateTime)
    FILTER NOT EXISTS { ?op :deletedAt ?d }
} GROUP BY ?entity ORDER BY DESC(?count)
```

### 5. Linhagem PROV-O (Grafo Completo)
```sparql
CONSTRUCT { 
    ?op prov:wasDerivedFrom ?prev ;
        :affectedEntity ?entity ;
        :hasActor ?actor .
} WHERE {
    ?op a :LogOperation ;
        prov:wasDerivedFrom ?prev ;
        :affectedEntity ?entity ;
        :hasActor ?actor .
    FILTER NOT EXISTS { ?op :deletedAt ?d }
}
```

### 6. Soft Delete Filter
```sparql
# Filtro padrão exclui soft-deleted
SELECT ?op WHERE {
    ?op a :LogOperation .
    FILTER NOT EXISTS { ?op :deletedAt ?d }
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
    
    <!-- Openllet (já em owl-audit-model) -->
    <dependency>
        <groupId>com.github.openllet</groupId>
        <artifactId>openllet-owlapi</artifactId>
    </dependency>
    
    <!-- PROV-O vocabulary -->
    <dependency>
        <groupId>org.eclipse.rdf4j</groupId>
        <artifactId>rdf4j-model</artifactId>
    </dependency>
    
    <!-- Resilience4j para circuit breaker/bulkhead -->
    <dependency>
        <groupId>io.github.resilience4j</groupId>
        <artifactId>resilience4j-spring-boot3</artifactId>
    </dependency>
    
    <!-- Guava para hash -->
    <dependency>
        <groupId>com.google.guava</groupId>
        <artifactId>guava</artifactId>
    </dependency>
</dependencies>
```

---

## Module Structure

```
ia-core-security-service/
├── src/main/java/com/ia/core/security/service/audit/owl/
│   ├── generator/
│   │   └── LogOperationOwlGenerator.java
│   ├── repository/
│   │   ├── LogOperationOwlRepository.java
│   │   └── LogOperationOwlSyncRepository.java
│   ├── service/
│   │   ├── LogOperationOwlSyncService.java
│   │   └── LogOperationOwlQueryService.java
│   ├── handler/
│   │   └── LogOperationOwlAuditHandler.java
│   ├── config/
│   │   └── LogOperationOwlConfiguration.java
│   └── event/
│       └── LogOperationPersistedEvent.java
└── src/main/resources/db/migration/
    └── V20261214005__create_log_operation_owl_sync_table.sql
```

---

## Tasks (Resumo)

| Fase | Tasks |
|------|-------|
| **1. Ontologia & Modelo** | T-010: `logoperation-core.owl` (classes, props, PROV-O, Allen, versionamento, multi-tenancy)<br>T-011: Entidade JPA `LogOperationOwlSync` (logOperationId, syncStatus, owlIndividualIri, owlAxiomHash, syncAttempts, lastSyncAt, lastError)<br>T-012: Flyway migration sync table com índice em owl_axiom_hash<br>T-013: Repository `LogOperationOwlSyncRepository` com `findBySyncStatus`, `findPendingOrFailed`, `findByOwlAxiomHash` |
| **2. Generator** | T-020: `LogOperationOwlGenerator` (AuditContext → Manchester axioms)<br>T-021: Suporte a EntityState (snapshots old/new com versionamento, validFrom/validTo)<br>T-022: Auto-link PROV-O (prov:wasDerivedFrom) último LogOperation da mesma entidade<br>T-023: Mapeamento `AuditContext` → axiomas (ator, operação, entidade, timestamp, old/new state, tenantId) |
| **3. Sync Service** | T-030: `LogOperationOwlSyncService` (@Async, @EventListener, idempotência por hash)<br>T-031: Job reconciliação noturno `@Scheduled(cron="0 2 * * *")`<br>T-033: Retry exponencial + circuit breaker (Resilience4j)<br>T-034: Batch INSERT SPARQL para performance<br>T-035: Bootstrap histórico `bootstrap-historical-audit.sh` |
| **4. Query Service** | T-040: `LogOperationOwlQueryService` (SPARQL endpoints)<br>T-041: Linhagem completa<br>T-042: Allen's Algebra temporal<br>T-043: Anomalias (update sem create, delete duplicado)<br>T-044: Agregações por ator/entidade/período<br>T-045: Endpoint SPARQL livre (protegido, RBAC por tenant) |
| **5. Handler Chain** | T-050: `LogOperationOwlAuditHandler` (@Order HIGHEST_PRECEDENCE + 2)<br>T-051: Registro na chain via `CoreSecurityServiceConfiguration`<br>T-052: Handler executa APÓS `LgpdAuditHandler` (ordem: LogOp → LGPD → OwlLogOp)<br>T-053: Handler não quebra chain em erro (try/catch + log + métrica) |
| **6. Observabilidade e Configuração** | T-060: Métricas Prometheus (sync latency, failures, queue size, axiom hash collisions)<br>T-061: Health check: conectividade triple store + SPARQL endpoint + SHACL engine<br>T-062: Property `ia-core.owl.logoperation.enabled` (default: false)<br>T-063: Multi-tenancy config `ia-core.owl.multi-tenancy.enabled`<br>T-064: Documentação endpoints REST no README |
| **7. Testes** | T-070: Unit tests generator<br>T-071: Integration tests sync + queries<br>T-072: Testes Allen's Algebra<br>T-073: Testes anomalias<br>T-074: Testes multi-tenancy (isolamento named graphs)<br>T-075: Testes soft delete (filtro padrão exclui deletedAt)<br>T-076: Testes reconciliação (job noturno 0 divergências)<br>T-077: Testes bootstrap histórico (carga dados legados) |
| **8. Disaster Recovery & Bootstrap** | T-080: Script `bootstrap-historical-audit.sh` (carga dados legados)<br>T-081: Runbook disaster recovery (RPO/RTO, restore triple store)<br>T-082: Script `rollback-ontology.sh` (owl:priorVersion) |

---

## Riscos e Mitigação

| Risco | Mitigação |
|-------|-----------|
| **Sync lag** | Métrica `owl_sync_lag_seconds`; alerta > 30s; job reconciliação |
| **Triple store indisponível** | Circuit breaker + fila persistente (Outbox pattern via tabela sync) |
| **Performance SPARQL** | Índices TDB compostos (`affectedEntity,occurredAt`, `hasActor,occurredAt`); named graphs particionados por tenant; cache Redis para queries frequentes |
| **Evolução ontologia** | Versionamento `owl:versionInfo`; migração SPARQL UPDATE; `owl:backwardCompatibleWith` |
| **Consistência relacional/ontológica** | Job noturno de reconciliação compara hash dos axiomas; alerta divergência |
| **Multi-tenancy vazamento** | Named graphs particionados por tenantId; RBAC no SPARQL endpoint |
| **Bootstrap histórico** | Script idempotente processa em lotes; resume em caso de falha |
| **Disaster recovery** | Runbook documentado; RPO < 1h, RTO < 4h; backup triple store automatizado |

---

## Critérios de Aceitação

| Critério | Verificação |
|----------|-------------|
| **Sync < 5s** | Métrica `owl_sync_latency_p95 < 5s` |
| **Linhagem correta** | Teste: CREATE → UPDATE → DELETE → linhagem SPARQL retorna 3 ops em ordem |
| **Allen's Algebra** | Teste: operação durante janela → retornada por query `during` |
| **Anomalias detectadas** | UPDATE sem CREATE → retornado por endpoint anomalies |
| **Reconciliação** | Job noturno reporta 0 divergências após 24h |
| **Multi-tenancy isolamento** | Teste: tenant A não vê eventos do tenant B |
| **Soft delete** | Entidade com deletedAt não aparece em queries padrão |
| **Idempotência hash** | Mesmo evento processado 2x → apenas 1 INSERT no triple store |
| **Bootstrap histórico** | Script processa 100k ops em < 30min, idempotente |
| **Rollback ontologia** | Script rollback restaura versão anterior em < 5min |

---

## Workflow de Execução

1. **Validar readiness:** `python3 scripts/validate_change_readiness.py owl-audit-logoperation`
2. **Sincronizar tasks:** `scripts/update_change_task.py` a cada task concluída
3. **Ao concluir Fase 8:** Declarar change desbloqueadora para `owl-audit-lgpdaudit` (dependência)
4. **Arquivar:** Somente com consentimento explícito via `scripts/archive_change.py`

---

## Referências CDU/RN/TC

| CDU | Descrição |
|-----|-----------|
| CDU-LOG-001 | Ontologia base LogOperation (classes, props, PROV-O, Allen, versionamento, multi-tenancy) |
| CDU-LOG-002 | Entidade e persistência de sync com hash de axioma |
| CDU-LOG-003 | Generator de axiomas OWL com suporte a EntityState versionado |
| CDU-LOG-004 | PROV-O auto-link + Allen's Algebra + multi-tenancy |
| CDU-LOG-005 | Sync assíncrono + idempotência por hash + retry + circuit breaker + reconciliação |
| CDU-LOG-006 | Query service SPARQL especializado (linhagem, temporal, anomalias, agregações) |
| CDU-LOG-007 | Handler na chain of responsibility |
| CDU-LOG-008 | Observabilidade + feature flag + multi-tenancy + disaster recovery |

| RN | Descrição |
|----|-----------|
| RN-LOG-001 | Ontologia base obrigatória com versionamento e multi-tenancy |
| RN-LOG-002 | Sync status + hash de axioma persistidos obrigatórios |
| RN-LOG-003 | Generator deve mapear todos campos do AuditContext + tenantId |
| RN-LOG-004 | PROV-O auto-link obrigatório; Allen's Algebra via reasoner; versionamento ontologia |
| RN-LOG-005 | Sync assíncrono obrigatório; idempotência por hash; retry + circuit breaker; reconciliação diária; bootstrap histórico |
| RN-LOG-006 | Queries SPARQL especializadas obrigatórias (linhagem, temporal, anomalias, agregações) |
| RN-LOG-007 | Handler na chain após LGPD; erro não quebra chain; multi-tenancy via header |
| RN-LOG-008 | Métricas + health check + feature flag + multi-tenancy + disaster recovery obrigatórios |

| TC | Descrição |
|----|-----------|
| TC-LOG-001 | Ontologia carregada e válida no TDB com versionamento |
| TC-LOG-002 | Sync entity com hash persistida e recuperada |
| TC-LOG-003 | Generator produz axiomas válidos para todas operações + multi-tenancy |
| TC-LOG-004 | PROV-O link correto; Allen's Algebra funcional; versionamento ontologia |
| TC-LOG-005 | Sync assíncrono < 5s; reconciliação 0 divergências; bootstrap histórico |
| TC-LOG-006 | Endpoints retornam resultados corretos com isolamento por tenant |
| TC-LOG-007 | Handler na ordem correta; erro não propaga; multi-tenancy isolado |
| TC-LOG-008 | Métricas expostas; health check; feature flag; disaster recovery funcional |

## Refinamento 2026-12-21 (ontologia)

- **Stack faseado:** Fase 1 usa OWL API + Openllet (já no projeto); Jena TDB, SPARQL e SHACL entram na Fase 2.
- **SHACL é complementar:** a semântica normativa é OWL 2 DL; SHACL valida a ABox.
- **Núcleo OWL:** permanece em `ia-core-llm-service` (decisão de 2026-12-21); este módulo de segurança depende dele ou duplica a infraestrutura - risco registrado.
- **Temporal compartilhado:** reusar `temporal-audit.owl` (change `ia-core-ontology-temporal-reasoning`); não redefinir Allen.

## Fluxo completo (panorama)

**Entrada:** gravação de `LogOperation` (relacional + JSON LOB).
1. **Evento** - `LogOperationOwlSyncService` consome a gravação (assíncrono, idempotente).
2. **Geração** - `LogOperationOwlGenerator` cria ABox: operação, ator, tipo, entidade, estados antigo/novo, timestamps.
3. **Proveniência** - liga `prov:Activity`, `prov:Entity`, `prov:Agent`, `prov:wasGeneratedBy`, `prov:wasDerivedFrom`.
4. **Estados** - `EntityState` com versão, `validFrom`/`validTo`, soft delete e motivo.
5. **Allen** - relações temporais entre operações (ver 4.4 para o conflito de vocabulário).
6. **Consultas** - `LogOperationOwlQueryService`: linhagem, janela, anomalia UPDATE sem CREATE, entidades por usuário, soft delete.
7. **Axiomas** - `LogOperationOwlAxiomGenerator` gera axiomas Manchester a partir do `AuditContext`.
8. **Multi-tenant** - `<tenant:{id}:logoperation:events>`.
**Saída:** grafo auditável consultável por SPARQL.
**Pontos a fechar:** pacote, schema do JSON LOB → triplas, volume e retenção.
