# Spec: Auditoria LogOperation Baseada em Ontologia (OWL 2 DL)

## Resumo Executivo

Transforma `LogOperation` de armazenamento relacional para persistência ontológica OWL 2 DL, com consultas SPARQL nativas, linhagem PROV-O, raciocínio temporal (Álgebra de Allen) e versionamento de ontologia sem migrations SQL.

## Escopo

### Incluído
- Ontologia `logoperation-core.owl` com: `LogOperation` (subclasse de `prov:Activity`), `WriteOperation`, `CreateOperation`, `UpdateOperation`, `DeleteOperation`, `ReadOperation`, `EntityState`, `Actor`, `LogOperationType`
- Propriedades: `hasActor`, `hasOperation`, `affectedEntity`, `hasOldState`, `hasNewState`, `occurredAt`, `prov:wasDerivedFrom`, `prov:wasGeneratedBy`
- Propriedades de estado da entidade: `hasAttribute`, `attributeName`, `attributeValue`, `attributeType`, `stateVersion`, `validFrom`, `validTo`, `deletedAt`, `deletionReason`
- Propriedades de Allen: reusar a ontologia temporal canônica compartilhada (`ia-core-ontology-temporal-reasoning`, `temporal-audit.owl`), sem redefinir relações
- Consultas SPARQL: linhagem completa, operações durante janela, anomalia UPDATE sem CREATE, entidades modificadas por usuário, linhagem PROV-O, soft delete

### Não Incluído
- Substituição completa da tabela relacional `LOG_OPERATION` (coexistência)
- Interface visual de auditoria

## Arquitetura

```
LogOperation (relacional + JSON LOB)
    │
    ▼
LogOperationOwlGenerator → gera axiomas OWL a partir de LogOperation / AuditContext
    │
    ▼
LogOperationOwlRepository → SPARQL CRUD + queries semânticas
    │
    ▼
LogOperationOwlSyncService → sync assíncrono relacional → ontológico (event-driven)
    │
    ▼
LogOperationOwlQueryService → queries SPARQL (linhagem, temporal, anomalias)
    │
    ▼
LogOperationOwlAxiomGenerator → gera axiomas Manchester a partir de AuditContext
```

## Regras de Negócio

| ID | Descrição |
|----|-----------|
| LOG-001 | Toda operação de log deve ter ator (hasActor) |
| LOG-002 | Toda operação deve ter tipo de operação definido |
| LOG-003 | Toda operação deve ter entidade afetada |
| LOG-004 | Toda operação deve ter timestamp de ocorrência |
| LOG-005 | Linhagem PROV-O deve ser consistente (não cíclica) |
| LOG-006 | Estado da entidade deve ter versão e validade definidos |

## Componentes

| Componente | Responsabilidade |
|------------|------------------|
| `LogOperationOwlGenerator` | Gera axiomas OWL a partir de `LogOperation` / `AuditContext` |
| `LogOperationOwlRepository` | SPARQL CRUD + queries semânticas (linhagem, temporal, agregação) |
| `LogOperationOwlSyncService` | Sync assíncrono relacional → ontológico (event-driven) |
| `LogOperationOwlQueryService` | Queries SPARQL especializadas (linhagem, temporal, anomalias) |
| `LogOperationOwlAxiomGenerator` | Gera axiomas Manchester a partir de `AuditContext` |

## Dependências

- Jena TDB Local (armazenamento de triplas)
- OWL API + Openllet Reasoner (OWL 2 DL)
- SPARQL 1.1 (consultas semânticas)
- PROV-O (linhagem nativa)
- W3C Time Ontology (Allen's Interval Algebra)

## Recursos

- **Arquivo ontologia**: `ia-core-security-service/src/main/resources/ontology/logoperation-core.owl`
- **Pacote Java**: `com.ia.core.security.service.log.operation.*`
- **Named graph**: `urn:ia-core:{tenant}:logoperation:events`
- **Configuração**: `ia-core.audit.logoperation.*`
- **Novas tabelas**: `LOG_OPERATION_OWL_SYNC` (status sincronização)

## Referências

- **PROV-O** (W3C Provenance Ontology) — linhagem padrão
- **Allen's Interval Algebra** — raciocínio temporal
- **OWL 2 DL + Openllet** — raciocínio semântico
- **SPARQL 1.1** — queries nativas
- **W3C Time Ontology** — Allen's Interval Algebra

## Notas de refinamento (2026-12-21)

- **Stack faseado:** a Fase 1 usa OWL API + Openllet (já presentes no projeto); Jena TDB, SPARQL e SHACL entram na Fase 2.
- **SHACL é complementar:** a semântica normativa é da ontologia OWL 2 DL; SHACL valida dados (ABox) e não substitui o reasoner.
- **Pacote existente:** reusar `com.ia.core.security.service.log.operation` (já existe com port/adapter).
- **Temporal compartilhado:** não modelar Allen aqui; consumir `temporal-audit.owl`.
- **JSON LOB → triplas:** definir o schema do `oldValue`/`newValue` antes da conversão.
