# Proposal: Auditoria LogOperation Baseada em Ontologia (OWL 2 DL)

## Why

### Problema Atual
- `LogOperation` persistido apenas em tabela relacional (`LOG_OPERATION`) com JSON em `oldValue`/`newValue` (LOB)
- Queries complexas requerem SQL + JSON_EXTRACT (lento, frágil, vendor-specific)
- Linhagem de entidades (create → update → delete) requer joins recursivos complexos
- Queries temporais (Allen's Algebra: overlap, during, before) impraticáveis em SQL
- Evolução de schema requer migrations SQL
- Impossível fazer raciocínio semântico sobre operações (ex: "todas updates em entidades que tiveram create hoje")

### Oportunidade
O ia-core já possui infraestrutura ontológica completa:
- **Jena TDB Local** (arquivo) para armazenamento triplas
- **OWL 2 DL** + **Openllet Reasoner** para raciocínio
- **SPARQL 1.1** para queries semânticas nativas
- **PROV-O** (Provenance Ontology) para linhagem nativa
- **Allen's Algebra** via propriedade `:occurredAt` + reasoner

### Solução: LogOperation como Axiomas OWL 2 DL

Cada `LogOperation` → Indivíduo OWL + axiomas representando o evento:

```turtle
:LogOp_12345 a :LogOperation ;
    :hasActor :User_joao ;
    :hasOperation :UpdateOperation ;
    :affectedEntity :User_42 ;
    :occurredAt "2026-12-14T10:30:00Z"^^xsd:dateTime ;
    :hasOldState :UserState_12344 ;
    :hasNewState :UserState_12345 ;
    prov:wasDerivedFrom :LogOp_12344 .  # Linhagem PROV-O
```

## What Changes

### Novos Componentes

| Componente | Responsabilidade |
|------------|------------------|
| `LogOperationOwlGenerator` | Gera axiomas OWL a partir de `LogOperation` / `AuditContext` |
| `LogOperationOwlRepository` | SPARQL CRUD + queries semânticas (linhagem, temporal, agregação) |
| `LogOperationOwlSyncService` | Sync assíncrono relacional → ontológico (event-driven) |
| `LogOperationOwlQueryService` | Queries SPARQL especializadas (linhagem, temporal, anomalias) |
| `LogOperationOwlAxiomGenerator` | Gera axiomas Manchester a partir de `AuditContext` |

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
owl:versionInfo "1.0.0" ;
owl:priorVersion :LogOperation_v0.9.0 ;
owl:backwardCompatibleWith :LogOperation_v0.9.0 .
```

### Queries SPARQL Poderosas (Impossíveis/Impraticáveis em SQL)

```sparql
# 1. Linhagem completa de uma entidade (create → update → delete)
SELECT ?op ?timestamp ?actor ?oldState ?newState WHERE {
    ?op a :LogOperation ;
        :affectedEntity ?entity ;
        :occurredAt ?timestamp ;
        :hasActor ?actor ;
        :hasOldState ?oldState ;
        :hasNewState ?newState .
    FILTER (?entity = :User_42)
} ORDER BY ?timestamp

# 2. Allen's Algebra: operações durante janela de manutenção
SELECT ?op ?timestamp WHERE {
    ?op a :LogOperation ;
        :occurredAt ?timestamp .
    FILTER (allen:during(?timestamp, :MaintenanceWindow_20261214))
}

# 3. Anomalia: UPDATE em entidade não criada
SELECT ?updateOp WHERE {
    ?updateOp a :UpdateOperation ;
              :affectedEntity ?entity .
    FILTER NOT EXISTS {
        ?createOp a :CreateOperation ;
                  :affectedEntity ?entity ;
                  :occurredAt ?createTime .
        FILTER (?createTime < ?updateTime)
    }
}

# 4. Entidades modificadas por usuário em período
SELECT DISTINCT ?entity WHERE {
    ?op a :WriteOperation ;
        :hasActor :User_joao ;
        :affectedEntity ?entity ;
        :occurredAt ?time .
    FILTER (?time >= "2026-12-01"^^xsd:dateTime && ?time <= "2026-12-31"^^xsd:dateTime)
}

# 5. Linhagem PROV-O completa (grafo de proveniência)
CONSTRUCT { ?op prov:wasDerivedFrom ?prev } WHERE {
    ?op a :LogOperation ;
        prov:wasDerivedFrom ?prev .
}

# 6. Soft delete filter
SELECT ?op WHERE {
    ?op a :LogOperation .
    FILTER NOT EXISTS { ?op :deletedAt ?d }
}
```

## What Changes (Resumo)

| Camada | Atual (Relacional) | Nova (Ontológica) |
|--------|-------------------|-------------------|
| **Armazenamento** | Tabela `LOG_OPERATION` + JSON LOB | Triple Store (TDB/GraphDB) + RDF |
| **Query** | SQL + JSON_EXTRACT | SPARQL 1.1 nativo |
| **Linhagem** | FK `logOperationId` + joins recursivos | `prov:wasDerivedFrom` (grafo nativo) |
| **Temporal** | SQL range + funções data | Allen's Algebra via reasoner |
| **Schema evolution** | Flyway migrations | Ontologia versionada (sem migration) |
| **Raciocínio** | Nenhum | Reasoner (consistência, inferência) |
| **Multi-tenancy** | Coluna `tenant_id` | Named graph `<tenant:{id}:logoperation:events>` |
| **Soft delete** | Coluna `deleted_at` | Propriedade `:deletedAt` + FILTER |

## Capabilities

### New Capabilities
- `audit/logoperation-ontology`: Persistência ontológica de LogOperation
- `audit/logoperation-sparql`: Queries SPARQL especializadas
- `audit/logoperation-lineage`: Linhagem PROV-O nativa
- `audit/logoperation-temporal`: Raciocínio temporal (Allen's Algebra)

### Modified Capabilities
- `audit/logoperation-reconciliation`: Complementado por persistência ontológica
- `audit/chain-of-responsibility`: Novo handler `LogOperationOwlAuditHandler`

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-security-service` | Novos services, repositories, handlers |
| `ia-core-security-model` | Novas entidades JPA para sync status |
| `ia-core-harness` | Documentação, ADRs |

### Banco de Dados
- **Novas tabelas**: `LOG_OPERATION_OWL_SYNC` (status sincronização)
- **Triple Store**: Named graph `<tenant:{id}:logoperation:events>`
- **Migração**: Flyway para tabelas de sync + script inicial de ontologia
- **Bootstrap histórico**: Script `bootstrap-historical-audit.sh` para carga de dados legados

## Referências
- **PROV-O** (W3C Provenance Ontology) — linhagem padrão
- **Allen's Interval Algebra** — raciocínio temporal
- **OWL 2 DL + Openllet** — raciocínio semântico
- **SPARQL 1.1** — queries nativas
- **W3C PROV-O** — Provenance Ontology
- **W3C Time Ontology** — Allen's Interval Algebra