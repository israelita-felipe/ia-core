# Spec Delta

## Purpose

Persistência ontológica OWL 2 DL das operações de auditoria registradas em `LogOperation`: geração de axiomas a partir de `LogOperation`/`AuditContext`, sincronização assíncrona idempotente relacional → ontológica, consultas SPARQL semânticas (linhagem PROV-O, relações temporais de Allen, anomalias e agregações), isolamento multi-tenant por named graph, versionamento da ontologia, bootstrap histórico e disaster recovery.

## ADDED Requirements

### Requirement: Ontologia LogOperation em OWL 2 DL

A ontologia `logoperation-core.owl` MUST definir `:LogOperation` como subclasse de `prov:Activity`, as subclasses de operação, as classes `:EntityState`, `:Actor` e `:LogOperationType`, e as propriedades de evento, estado, PROV-O e Allen com domínio e range.

#### Scenario: TBox carregada no triple store
- **WHEN** a ontologia `logoperation-core.owl` é carregada no named graph `<tenant:{id}:logoperation:base>`
- **THEN** as classes `:LogOperation`, `:WriteOperation`, `:CreateOperation`, `:UpdateOperation`, `:DeleteOperation`, `:ReadOperation`, `:EntityState`, `:Actor` e `:LogOperationType` estão disponíveis para consulta SPARQL
- **AND** as propriedades `:hasActor`, `:hasOperation`, `:affectedEntity`, `:hasOldState`, `:hasNewState`, `:occurredAt`, `prov:wasDerivedFrom` e `prov:wasGeneratedBy` estão tipadas
- **AND** `:LogOperation` é inferida como subclasse de `prov:Activity`

#### Scenario: Estado da entidade versionado
- **WHEN** um `:EntityState` é gerado a partir de um snapshot de `LogOperation`
- **THEN** o indivíduo contém `:stateVersion`, `:validFrom` e `:validTo`
- **AND** cada atributo é representado por `:hasAttribute` com nome, valor e tipo

### Requirement: Geração de axiomas OWL a partir de LogOperation e AuditContext

O `LogOperationOwlGenerator` MUST converter cada `LogOperation` em um indivíduo `:LogOp_{id}` tipado pela classe da operação, mapeando ator, tipo de operação, entidade afetada, timestamp de ocorrência, estados antigo e novo e tenant. Toda operação gerada MUST conter ator (`:hasActor`), tipo de operação (`:hasOperation`), entidade afetada (`:affectedEntity`) e timestamp (`:occurredAt`), conforme as regras LOG-001 a LOG-004.

#### Scenario: Operação de atualização com estados
- **WHEN** uma `LogOperation` de atualização é gerada
- **THEN** o indivíduo é tipado como `:LogOperation` e `:UpdateOperation`
- **AND** contém `:hasOldState` e `:hasNewState` com os respectivos snapshots

#### Scenario: Campos obrigatórios presentes
- **WHEN** um axioma de operação é gerado a partir do `AuditContext`
- **THEN** `:hasActor`, `:hasOperation`, `:affectedEntity` e `:occurredAt` estão presentes

### Requirement: Sincronização assíncrona idempotente relacional → ontológico

O `LogOperationOwlSyncService` MUST consumir `LogOperationPersistedEvent` de forma assíncrona, gerar os axiomas, calcular o hash SHA-256 e verificar a idempotência contra `LOG_OPERATION_OWL_SYNC.owl_axiom_hash` antes do `INSERT DATA` em lote. Ao concluir, MUST atualizar o registro para `SYNCED`; em falha, MUST incrementar tentativas, registrar o erro e aplicar retry com circuit breaker, com reconciliação noturna de `PENDING`/`FAILED`.

#### Scenario: Evento processado duas vezes
- **WHEN** o mesmo evento é processado novamente com o mesmo hash de axioma
- **THEN** nenhum novo `INSERT` é executado no triple store
- **AND** o registro permanece `SYNCED` com o IRI do indivíduo e o hash persistidos

#### Scenario: Falha no triple store
- **WHEN** o `INSERT DATA` falha
- **THEN** o status do registro fica `FAILED` com a mensagem de erro e a tentativa incrementada
- **AND** o job de reconciliação noturno volta a processá-lo

### Requirement: Consultas SPARQL semânticas de auditoria

O `LogOperationOwlQueryService` MUST oferecer consultas SPARQL para linhagem completa de uma entidade, operações dentro de uma janela temporal (relações de Allen), detecção de anomalia de `UPDATE` sem `CREATE` prévio, entidades modificadas por usuário, linhagem PROV-O e filtro padrão de soft delete. As consultas MUST ser expostas por endpoints REST por tenant, e o endpoint SPARQL livre MUST exigir autenticação com RBAC.

#### Scenario: Anomalia de UPDATE sem CREATE
- **WHEN** uma entidade possui `:UpdateOperation` sem `:CreateOperation` anterior
- **THEN** a consulta de anomalias retorna a operação de atualização e a entidade

#### Scenario: Soft delete no filtro padrão
- **WHEN** uma operação possui `:deletedAt`
- **THEN** ela não é retornada pelas consultas padrão de linhagem e agregação

### Requirement: Isolamento multi-tenant e versionamento da ontologia

Os dados ontológicos MUST ser particionados por tenant em named graphs distintos (`base`, `events`, `states`, `lineage`), de forma que consultas de um tenant nunca retornem indivíduos de outro. A ontologia MUST ser versionada com `owl:versionInfo`, `owl:priorVersion` e `owl:backwardCompatibleWith`, e a migração entre versões MUST ocorrer por `SPARQL UPDATE`.

#### Scenario: Isolamento entre tenants
- **WHEN** um tenant executa uma consulta SPARQL
- **THEN** apenas os named graphs do próprio tenant são considerados

#### Scenario: Rollback de versão da ontologia
- **WHEN** a versão da ontologia é atualizada
- **THEN** `owl:priorVersion` referencia a versão anterior
- **AND** o script de rollback restaura a versão anterior

### Requirement: Bootstrap histórico e disaster recovery

Um script de bootstrap MUST carregar os registros históricos de `LOG_OPERATION` no triple store de forma idempotente e em lotes, populando a tabela de sincronização com status `SYNCED`. Um runbook de disaster recovery MUST documentar RPO e RTO, o procedimento de restauração do triple store e o rollback da ontologia.

#### Scenario: Carga histórica em lotes
- **WHEN** o bootstrap processa 100 mil operações históricas
- **THEN** os axiomas são gerados e persistidos em lotes
- **AND** uma nova execução não duplica indivíduos já carregados

#### Scenario: Restauração documentada
- **WHEN** o triple store precisa ser restaurado
- **THEN** o runbook define RPO < 1h e RTO < 4h
- **AND** o rollback da ontologia é executado via versão anterior
