
> Refinamento 2026-12-21: stack faseado (Fase 1 OWL API+Openllet; Fase 2 Jena/SHACL); SHACL complementar; named graph padrão `urn:ia-core:{tenant}:{domínio}:{grafo}`. Paths e pacotes atualizados neste arquivo.
# Tasks: Auditoria LogOperation Baseada em Ontologia (OWL 2 DL)

## Fase 1: Ontologia, Modelo e Persistência de Sync

- [ ] T-010 Criar ontologia `logoperation-core.owl` em `ia-core-security-service/src/main/resources/ontology/logoperation-core.owl` com: [P0]
  - Classes, propriedades, PROV-O, Allen's Algebra, versionamento (owl:versionInfo, owl:priorVersion, owl:backwardCompatibleWith)
  - Multi-tenancy via named graphs por tenant
  - EntityState com versionamento (stateVersion, validFrom, validTo, attributeType)
  - Soft delete via :deletedAt, :deletionReason
  - Versionamento ontologia (owl:versionInfo, owl:priorVersion, owl:backwardCompatibleWith)
  - Multi-tenancy via named graphs por tenant (<tenant:{id}:logoperation:base/events/states/lineage>) [CDU-LOG-001] [RN-LOG-001] [TC-LOG-001]
- [ ] T-011 Criar entidade JPA `LogOperationOwlSync` (logOperationId, syncStatus, owlIndividualIri, owlAxiomHash, syncAttempts, lastSyncAt, lastError) [CDU-LOG-002] [RN-LOG-002] [TC-LOG-002] [P0]
- [ ] T-012 Criar Flyway migration `V20261214005__create_log_operation_owl_sync_table.sql` com índice em owl_axiom_hash [CDU-LOG-002] [RN-LOG-002] [TC-LOG-002] [P0]
- [ ] T-013 Criar repositório `LogOperationOwlSyncRepository` extends `BaseEntityRepository<LogOperationOwlSync>` com `findBySyncStatus`, `findPendingOrFailed`, `findByOwlAxiomHash` [CDU-LOG-002] [RN-LOG-002] [TC-LOG-002] [P0]

**Gate 1:** Ontologia carregada no TDB com versionamento e multi-tenancy, entidade de sync persistindo com hash de axioma, repositório funcional.

## Fase 2: Generator de Axiomas OWL

- [ ] T-020 Criar `LogOperationOwlGenerator` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/owl/logoperation/generator/LogOperationOwlGenerator.java`: [P1]
  - `Set<OWLAxiom> generate(AuditContext ctx, Long logOperationId, String tenantId)` — gera axiomas Manchester [CDU-LOG-003] [RN-LOG-003] [TC-LOG-003]
  - Suporte a `EntityState` (snapshots old/new value como indivíduos `:EntityState` com versionamento stateVersion, validFrom, validTo, attributeType) [CDU-LOG-003] [RN-LOG-003] [TC-LOG-003]
  - Auto-link PROV-O: `prov:wasDerivedFrom` último LogOperation da mesma entidade no mesmo tenant [CDU-LOG-004] [RN-LOG-004] [TC-LOG-004]
  - Mapeamento `AuditContext` → axiomas (ator, operação, entidade, timestamp, old/new state, tenantId) [CDU-LOG-003] [RN-LOG-003] [TC-LOG-003]
  - Computação de hash SHA-256 do axioma para idempotência [CDU-LOG-003] [RN-LOG-003] [TC-LOG-003]

**Gate 2:** Generator produz axiomas válidos para CREATE/UPDATE/DELETE, PROV-O auto-link funcional, hash de axioma para idempotência, multi-tenancy via tenantId.

## Fase 3: Sync Service Assíncrono com Idempotência e Resilience4j

- [ ] T-030 Criar evento `LogOperationPersistedEvent` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/owl/logoperation/event/LogOperationPersistedEvent.java` com campos: logOperationId, tenantId, auditContext [CDU-LOG-005] [RN-LOG-005] [TC-LOG-005] [P2]
- [ ] T-031 Criar `LogOperationOwlSyncService` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/owl/logoperation/service/LogOperationOwlSyncService.java`: [P2]
  - `@EventListener @Async onLogOperationPersisted(LogOperationPersistedEvent)` [CDU-LOG-005] [RN-LOG-005] [TC-LOG-005]
  - Gera axiomas via `LogOperationOwlGenerator` → `INSERT DATA` SPARQL no TDB (batch) [CDU-LOG-005] [RN-LOG-005] [TC-LOG-005]
  - Idempotência: compara SHA-256 do axioma gerado vs `LOG_OPERATION_OWL_SYNC.owl_axiom_hash` [CDU-LOG-005] [RN-LOG-005] [TC-LOG-005]
  - Atualiza `LogOperationOwlSync` (status, individual IRI, owl_axiom_hash, tentativas) [CDU-LOG-005] [RN-LOG-005] [TC-LOG-005]
  - Retry exponencial (max 5) + circuit breaker (Resilience4j) [CDU-LOG-005] [RN-LOG-005] [TC-LOG-005]
  - Bulkhead + RateLimiter no executor `owlSyncExecutor` (Resilience4j) [CDU-LOG-005] [RN-LOG-005] [TC-LOG-005]
- [ ] T-032 Criar job de reconciliação noturno `@Scheduled(cron="0 2 * * *")` — reprocessa PENDING/FAILED [CDU-LOG-005] [RN-LOG-005] [TC-LOG-005] [P2]
- [ ] T-033 Configurar executor `owlSyncExecutor` (pool dedicado) com Resilience4j Bulkhead + RateLimiter [CDU-LOG-005] [RN-LOG-005] [TC-LOG-005] [P2]
- [ ] T-034 Implementar Batch INSERT SPARQL para performance (agrupa múltiplos axiomas em um INSERT DATA) [CDU-LOG-005] [RN-LOG-005] [TC-LOG-005] [P2]
- [ ] T-035 Criar script `bootstrap-historical-audit.sh` (carga idempotente de dados legados LOG_OPERATION/LGPD_AUDIT_ACCESS) [CDU-LOG-005] [RN-LOG-005] [TC-LOG-005] [P2]

**Gate 3:** Sync assíncrono funcionando com idempotência por hash, retry + circuit breaker + bulkhead, job reconciliação rodando, métricas de latência expostas.

## Fase 4: Query Service SPARQL Especializado

- [ ] T-040 Criar `LogOperationOwlQueryService` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/owl/logoperation/service/LogOperationOwlQueryService.java` [CDU-LOG-006] [RN-LOG-006] [TC-LOG-006] [P2]
- [ ] T-041 Implementar endpoint linhagem completa: [P2]
  - `GET /audit/owl/logoperation/lineage?entityId={id}&entityType={type}&tenantId={id}` [CDU-LOG-006] [RN-LOG-006] [TC-LOG-006]
- [ ] T-042 Implementar queries temporais (Allen's Algebra): [P2]
  - `GET /audit/owl/logoperation/temporal?relation={during|before|after|meets|overlaps}&window={id}|referenceOp={id}&tenantId={id}` [CDU-LOG-006] [RN-LOG-006] [TC-LOG-006]
- [ ] T-043 Implementar detecção de anomalias: [P2]
  - `GET /audit/owl/logoperation/anomalies?type={update_without_create|delete_without_create|duplicate_delete}&tenantId={id}` [CDU-LOG-006] [RN-LOG-006] [TC-LOG-006]
- [ ] T-044 Implementar agregações: [P2]
  - `GET /audit/owl/logoperation/stats?actor={id}&entityType={type}&from={date}&to={date}&groupBy={operationType|actor|entity}&tenantId={id}` [CDU-LOG-006] [RN-LOG-006] [TC-LOG-006]
- [ ] T-045 Implementar endpoint SPARQL livre (protegido, RBAC por tenant): [P2]
  - `POST /audit/owl/sparql` com `{ "query": "...", "limit": 1000 }` + Header `X-Tenant-ID` [CDU-LOG-006] [RN-LOG-006] [TC-LOG-006]
- [ ] T-046 Implementar `LogOperationOwlRepository` para queries SPARQL genéricas com filtro por tenantId [CDU-LOG-006] [RN-LOG-006] [TC-LOG-006] [P2]
- [ ] T-047 Implementar filtro padrão de soft delete (`FILTER NOT EXISTS { ?op :deletedAt ?d }`) em todas as queries [CDU-LOG-006] [RN-LOG-006] [TC-LOG-006] [P2]

**Gate 4:** Endpoints REST funcionando com isolamento por tenantId, queries SPARQL retornando resultados corretos, soft delete filtrado automaticamente.

## Fase 5: Handler na Chain of Responsibility

- [ ] T-050 Criar `LogOperationOwlAuditHandler` implementando `AuditHandler` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/owl/logoperation/handler/LogOperationOwlAuditHandler.java` [CDU-LOG-007] [RN-LOG-007] [TC-LOG-007] [P2]
- [ ] T-051 Registrar no `CoreSecurityServiceConfiguration` com `@Order(Ordered.HIGHEST_PRECEDENCE + 2)` [CDU-LOG-007] [RN-LOG-007] [TC-LOG-007] [P2]
- [ ] T-052 Handler executa APÓS `LgpdAuditHandler` (ordem: LogOp → LGPD → OwlLogOp) [CDU-LOG-007] [RN-LOG-007] [TC-LOG-007] [P2]
- [ ] T-053 Handler não quebra chain em erro (try/catch + log + métrica) [CDU-LOG-007] [RN-LOG-007] [TC-LOG-007] [P2]
- [ ] T-054 Handler extrai tenantId do contexto (header X-Tenant-ID ou SecurityContext) [CDU-LOG-007] [RN-LOG-007] [TC-LOG-007] [P2]

**Gate 5:** Handler integrado na chain (ordem: LogOp → LGPD → OwlLogOp), erro não quebra chain, multi-tenancy via tenantId.

## Fase 6: Observabilidade, Configuração, Multi-tenancy e Disaster Recovery

- [ ] T-060 Métricas Prometheus: [P2]
  - `logoperation_owl_sync_total{status,tenant}` (counter)
  - `logoperation_owl_sync_latency_seconds{tenant}` (histogram)
  - `logoperation_owl_sync_queue_size{tenant}` (gauge)
  - `logoperation_owl_query_latency_seconds{endpoint,tenant}` (histogram)
  - `logoperation_owl_reconciliation_divergences{tenant}` (counter)
  - `logoperation_owl_axiom_hash_collisions{tenant}` (counter) [CDU-LOG-008] [RN-LOG-008] [TC-LOG-008]
- [ ] T-061 Health check: conectividade triple store + SPARQL endpoint + SHACL engine + disk space [CDU-LOG-008] [RN-LOG-008] [TC-LOG-008] [P2]
- [ ] T-062 Property `ia-core.owl.logoperation.enabled` (default: false) [CDU-LOG-008] [RN-LOG-008] [TC-LOG-008] [P2]
- [ ] T-063 Multi-tenancy config `ia-core.owl.multi-tenancy.enabled` + `ia-core.owl.multi-tenancy.tenant-header` [CDU-LOG-008] [RN-LOG-008] [TC-LOG-008] [P2]
- [ ] T-064 Feature flags granulares: `ia-core.owl.logoperation.sync.enabled`, `ia-core.owl.logoperation.query.enabled`, `ia-core.owl.logoperation.shacl.enabled` [CDU-LOG-008] [RN-LOG-008] [TC-LOG-008] [P2]
- [ ] T-065 Script `bootstrap-historical-audit.sh` (carga idempotente de dados legados LOG_OPERATION/LGPD_AUDIT_ACCESS) [CDU-LOG-008] [RN-LOG-008] [TC-LOG-008] [P2]
- [ ] T-066 Script `rollback-ontology.sh` (restaura versão anterior via owl:priorVersion) [CDU-LOG-008] [RN-LOG-008] [TC-LOG-008] [P2]
- [ ] T-067 Runbook disaster recovery (RPO < 1h, RTO < 4h, restore triple store) [CDU-LOG-008] [RN-LOG-008] [TC-LOG-008] [P2]
- [ ] T-068 Documentação endpoints REST, multi-tenancy, disaster recovery no README [CDU-LOG-008] [RN-LOG-008] [TC-LOG-008] [P2]

**Gate 6:** Métricas expostas, health check completo, feature flags granulares, multi-tenancy configurável, disaster recovery documentado.

## Fase 7: Testes

- [ ] T-070 Unit tests: `LogOperationOwlGeneratorTest` — CREATE/UPDATE/DELETE, PROV-O link, EntityState versionado, multi-tenancy [CDU-LOG-003] [RN-LOG-003] [TC-LOG-003] [P2]
- [ ] T-071 Unit tests: `LogOperationOwlSyncServiceTest` — sync, idempotência hash, retry, circuit breaker, bulkhead, reconciliação [CDU-LOG-005] [RN-LOG-005] [TC-LOG-005] [P2]
- [ ] T-072 Integration tests: `LogOperationOwlQueryServiceIntegrationTest` — linhagem, Allen's Algebra, anomalias, agregações, multi-tenancy [CDU-LOG-006] [RN-LOG-006] [TC-LOG-006] [P2]
- [ ] T-073 Integration test: `LogOperationOwlAuditHandlerIntegrationTest` — chain order, erro não quebra, multi-tenancy isolamento [CDU-LOG-007] [RN-LOG-007] [TC-LOG-007] [P2]
- [ ] T-074 Performance test: 10k ops sync, p95 latency < 5s [CDU-LOG-005] [RN-LOG-005] [TC-LOG-005] [P2]
- [ ] T-075 Teste Allen's Algebra: operação durante janela → retornada por query `during` [CDU-LOG-004] [RN-LOG-004] [TC-LOG-004] [P2]
- [ ] T-076 Teste anomalias: UPDATE sem CREATE → detectado por endpoint anomalies [CDU-LOG-006] [RN-LOG-006] [TC-LOG-006] [P2]
- [ ] T-077 Teste reconciliação: job noturno reporta 0 divergências após 24h [CDU-LOG-005] [RN-LOG-005] [TC-LOG-005] [P2]
- [ ] T-078 Teste multi-tenancy: tenant A não vê eventos do tenant B (isolamento named graphs) [CDU-LOG-001] [RN-LOG-001] [TC-LOG-001] [P2]
- [ ] T-079 Teste soft delete: entidade com deletedAt não aparece em queries padrão [CDU-LOG-006] [RN-LOG-006] [TC-LOG-006] [P2]
- [ ] T-080 Teste idempotência hash: mesmo evento processado 2x → apenas 1 INSERT no triple store [CDU-LOG-005] [RN-LOG-005] [TC-LOG-005] [P2]
- [ ] T-081 Teste bootstrap histórico: script processa 100k ops em < 30min, idempotente [CDU-LOG-008] [RN-LOG-008] [TC-LOG-008] [P2]
- [ ] T-082 Teste rollback ontologia: script rollback restaura versão anterior em < 5min [CDU-LOG-008] [RN-LOG-008] [TC-LOG-008] [P2]
- [ ] T-083 Teste disaster recovery: restore triple store em < 4h (RTO) [CDU-LOG-008] [RN-LOG-008] [TC-LOG-008] [P2]

**Gate 7:** Todos os testes passando, cobertura > 80%, performance aceitável, multi-tenancy validado, disaster recovery testado.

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
| CDU-LOG-001 | Ontologia base LogOperation (classes, props, PROV-O, Allen, versionamento, multi-tenancy, soft delete) |
| CDU-LOG-002 | Entidade e persistência de sync com hash de axioma |
| CDU-LOG-003 | Generator de axiomas OWL com suporte a EntityState versionado, multi-tenancy, hash idempotência |
| CDU-LOG-004 | PROV-O auto-link + Allen's Algebra + versionamento ontologia + multi-tenancy + soft delete |
| CDU-LOG-005 | Sync assíncrono + idempotência por hash + retry + circuit breaker + bulkhead + rate limiter + reconciliação + bootstrap histórico |
| CDU-LOG-006 | Query service SPARQL especializado (linhagem, temporal, anomalias, agregações) + multi-tenancy + soft delete |
| CDU-LOG-007 | Handler na chain of responsibility com multi-tenancy |
| CDU-LOG-008 | Observabilidade + feature flags granulares + multi-tenancy + disaster recovery + bootstrap histórico |

| RN | Descrição |
|----|-----------|
| RN-LOG-001 | Ontologia base obrigatória com versionamento, multi-tenancy, soft delete |
| RN-LOG-002 | Sync status + hash de axioma persistidos obrigatórios |
| RN-LOG-003 | Generator deve mapear todos campos do AuditContext + tenantId, hash idempotência |
| RN-LOG-004 | PROV-O auto-link obrigatório; Allen's Algebra via reasoner; versionamento ontologia; multi-tenancy; soft delete |
| RN-LOG-005 | Sync assíncrono obrigatório; idempotência por hash; retry + circuit breaker + bulkhead + rate limiter; reconciliação diária; bootstrap histórico |
| RN-LOG-006 | Queries SPARQL especializadas obrigatórias (linhagem, temporal, anomalias, agregações) + multi-tenancy + soft delete |
| RN-LOG-007 | Handler na chain após LGPD; erro não quebra chain; multi-tenancy via header |
| RN-LOG-008 | Métricas + health check completo + feature flags granulares + multi-tenancy + disaster recovery + bootstrap histórico |

| TC | Descrição |
|----|-----------|
| TC-LOG-001 | Ontologia carregada e válida no TDB com versionamento, multi-tenancy, soft delete |
| TC-LOG-002 | Sync entity com hash persistida e recuperada |
| TC-LOG-003 | Generator produz axiomas válidos para todas operações + multi-tenancy + hash |
| TC-LOG-004 | PROV-O link correto; Allen's Algebra funcional; versionamento ontologia; multi-tenancy; soft delete |
| TC-LOG-005 | Sync assíncrono < 5s; reconciliação 0 divergências; bootstrap histórico idempotente |
| TC-LOG-006 | Endpoints retornam resultados corretos com isolamento por tenant + soft delete |
| TC-LOG-007 | Handler na ordem correta; erro não propaga; multi-tenancy isolado |
| TC-LOG-008 | Métricas expostas; health check completo; feature flags granulares; multi-tenancy; disaster recovery; bootstrap histórico |


## Comparação com código atual

Verificação por grep no codebase `ia-core` (artefatos relevantes):

- `LogOperationOwl`: 6 arquivo(s) encontrado(s) — ex.: ia-core-harness/openspec/changes/owl-audit-logoperation/specs/owl-audit-logoperation/spec.md
- `LogOperationOwlSync`: 6 arquivo(s) encontrado(s) — ex.: ia-core-harness/openspec/changes/owl-audit-logoperation/specs/owl-audit-logoperation/spec.md
