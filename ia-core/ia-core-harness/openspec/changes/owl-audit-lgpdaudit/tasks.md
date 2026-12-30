
> Refinamento 2026-12-21: stack faseado (Fase 1 OWL API+Openllet; Fase 2 Jena/SHACL); SHACL complementar; named graph padrão `urn:ia-core:{tenant}:{domínio}:{grafo}`. Paths e pacotes atualizados neste arquivo.
# Tasks: Auditoria LGPD (LgpdAuditAccess) Baseada em Ontologia (OWL 2 DL)

## Fase 1: Ontologia, Modelo e Persistência de Sync

- [ ] T-010 Criar ontologia `lgpd-core.owl` em `ia-core-security-service/src/main/resources/ontology/lgpd-core.owl` com: [P0]
  - Classes, propriedades, SHACL shapes completos
  - Vocabulário controlado: Base Legal, Categoria de Dado Pessoal, Finalidade, Consentimento, Mecanismo de Adequação
  - Versionamento: `owl:versionInfo`, `owl:priorVersion`, `owl:backwardCompatibleWith`
  - Multi-tenancy: named graphs por tenant
  - Direitos do titular: `DataSubjectRequest`, `DataSubjectRight` [CDU-LGPD-001] [RN-LGPD-001] [TC-LGPD-001]
- [ ] T-011 Criar entidade JPA `LgpdAuditOwlSync` (lgpdAuditId, syncStatus, owlIndividualIri, owlAxiomHash, syncAttempts, lastSyncAt, lastError) [CDU-LGPD-002] [RN-LGPD-002] [TC-LGPD-002] [P0]
- [ ] T-012 Criar entidade JPA `LgpdConsentOwlSync` (consentId, syncStatus, owlIndividualIri, syncAttempts, lastSyncAt, lastError) [CDU-LGPD-002] [RN-LGPD-002] [TC-LGPD-002] [P0]
- [ ] T-013 Criar Flyway migration `V20261214005__create_lgpd_audit_owl_sync_table.sql` [CDU-LGPD-002] [RN-LGPD-002] [TC-LGPD-002] [P0]
- [ ] T-014 Criar Flyway migration `V20261214006__create_lgpd_consent_owl_sync_table.sql` [CDU-LGPD-002] [RN-LGPD-002] [TC-LGPD-002] [P0]
- [ ] T-015 Criar repositórios `LgpdAuditOwlSyncRepository`, `LgpdConsentOwlSyncRepository` extends `BaseEntityRepository` [CDU-LGPD-002] [RN-LGPD-002] [TC-LGPD-002] [P0]

**Gate 1:** Ontologia LGPD carregada no TDB, entidades de sync persistindo, repositórios funcionais.

## Fase 2: Generators de Axiomas OWL

- [ ] T-020 Criar `LgpdOwlGenerator` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/owl/lgpd/generator/LgpdOwlGenerator.java`: [P1]
  - `Set<OWLAxiom> generate(AuditContext ctx, Long lgpdAuditId)` — gera axiomas Manchester [CDU-LGPD-003] [RN-LGPD-003] [TC-LGPD-003]
  - Mapeamento: ator → hasController, titular → hasDataSubject, base legal → hasLegalBasis (vocabulário controlado), categoria → concernsDataCategory (taxonomia), finalidade → hasPurpose, consentimento → hasConsent [CDU-LGPD-003] [RN-LGPD-003] [TC-LGPD-003]
- [ ] T-021 Criar `ConsentOwlGenerator` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/owl/lgpd/generator/ConsentOwlGenerator.java`: [P1]
  - `Set<OWLAxiom> generate(LgpdConsent consent)` — indivíduo `:Consent_{id}` com hasScope, hasExpiry, isRevoked, revokedAt, grantedAt, hasLegalBasis [CDU-LGPD-003] [RN-LGPD-003] [TC-LGPD-003]
- [ ] T-022 Implementar auto-link PROV-O: `prov:wasDerivedFrom` entre LgpdEvent e LogOperation (mesmo logOperationId) [CDU-LGPD-004] [RN-LGPD-004] [TC-LGPD-004] [P1]
- [ ] T-023 Carregar SHACL Shapes no TDB na inicialização (arquivo `lgpd-core.owl` contém shapes) [CDU-LGPD-001] [RN-LGPD-001] [TC-LGPD-001] [P1]
- [ ] T-024 Criar `InternationalTransferGenerator` para entidades de transferência internacional [CDU-LGPD-010] [RN-LGPD-010] [TC-LGPD-010] [P1]

**Gate 2:** Generators produzem axiomas válidos, vocabulário controlado mapeado, PROV-O link funcional, SHACL shapes carregados.

## Fase 3: Sync Services Assíncronos

- [ ] T-030 Criar evento `LgpdAuditPersistedEvent` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/owl/lgpd/event/LgpdAuditPersistedEvent.java` [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005] [P2]
- [ ] T-031 Criar evento `ConsentChangedEvent` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/owl/lgpd/event/ConsentChangedEvent.java` [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005] [P2]
- [ ] T-032 Criar `LgpdAuditOwlSyncService` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/owl/lgpd/service/LgpdAuditOwlSyncService.java`: [P2]
  - `@EventListener @Async onLgpdAuditPersisted(LgpdAuditPersistedEvent)` — gera axiomas → INSERT DATA no TDB [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005]
  - Idempotência: compara SHA-256 do axioma gerado vs `LgpdAuditOwlSync.owl_axiom_hash` [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005]
  - Atualiza `LgpdAuditOwlSync` (status, individual IRI, owl_axiom_hash, tentativas) [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005]
  - Retry exponencial (max 5) + circuit breaker (Resilience4j) [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005]
  - Bulkhead + RateLimiter no executor `owlSyncExecutor` (Resilience4j) [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005]
- [ ] T-033 Criar `ConsentOwlSyncService` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/owl/lgpd/service/ConsentOwlSyncService.java`: [P2]
  - `@EventListener @Async onConsentChanged(ConsentChangedEvent)` — sincroniza indivíduo `:Consent_{id}` com vigência, escopo, revogação [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005]
  - Atualiza `:isRevoked`, `:hasExpiry`, `:revokedAt`, `:hasScope` dinamicamente [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005]
- [ ] T-034 Criar job de reconciliação LGPD `@Scheduled(cron="0 3 * * *")` — reprocessa PENDING/FAILED [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005] [P2]
- [ ] T-035 Criar job de reconciliação Consentimentos `@Scheduled(cron="0 4 * * *")` — atualiza `:isRevoked`, `:hasExpiry` baseado em vigência/revogação [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005] [P2]
- [ ] T-036 Configurar executor `owlSyncExecutor` (pool dedicado) com Resilience4j Bulkhead + RateLimiter [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005] [P2]
- [ ] T-037 Criar script `bootstrap-historical-audit.sh` (carga idempotente de dados legados LGPD_AUDIT_ACCESS/LGPD_CONSENT) [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005] [P2]

**Gate 3:** Sync assíncrono funcionando com idempotência por hash, retry + circuit breaker + bulkhead, job reconciliação rodando, métricas de latência expostas.

## Fase 4: Query Service e Validação SHACL

- [ ] T-040 Criar `RopaGenerator` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/owl/lgpd/service/RopaGenerator.java`: [P2]
  - `RopaReport generate(String controllerId, LocalDate from, LocalDate to)` — executa query SPARQL [CDU-LGPD-006] [RN-LGPD-006] [TC-LGPD-006]
  - Endpoint `GET /audit/owl/lgpd/ropa` com parâmetros controller, from, to [CDU-LGPD-006] [RN-LGPD-006] [TC-LGPD-006]
- [ ] T-041 Criar `LgpdShaclValidator` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/owl/lgpd/validation/LgpdShaclValidator.java`: [P2]
  - `ValidationResult validate(OWLOntology ontology)` — executa SHACL validation via Jena SHACL engine [CDU-LGPD-007] [RN-LGPD-007] [TC-LGPD-007]
  - Endpoint `POST /audit/owl/lgpd/shacl/validate` para validação ad-hoc [CDU-LGPD-007] [RN-LGPD-007] [TC-LGPD-007]
- [ ] T-042 Criar `LgpdOwlQueryService` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/owl/lgpd/service/LgpdOwlQueryService.java`: [P2]
  - `RopaReport generateRopa(...)` [CDU-LGPD-006] [RN-LGPD-006] [TC-LGPD-006]
  - `ValidationResult validateLegalBasisVsDataCategory(...)` — detecta dado sensível + base legal inválida [CDU-LGPD-007] [RN-LGPD-007] [TC-LGPD-007]
  - `List<ConsentStatus> getConsentStatus(String dataSubjectId)` — consentimentos válidos/expirados/revogados [CDU-LGPD-006] [RN-LGPD-006] [TC-LGPD-006]
  - `LineageReport getLineage(String entityId, String entityType)` — linhagem LGPD ↔ LogOperation [CDU-LGPD-006] [RN-LGPD-006] [TC-LGPD-006]
  - `DataSubjectRequestResult processDataSubjectRequest(...)` — processa solicitações de direitos do titular [CDU-LGPD-008] [RN-LGPD-008] [TC-LGPD-010]
  - `InternationalTransferResult processInternationalTransfer(...)` — processa transferência internacional [CDU-LGPD-010] [RN-LGPD-010] [TC-LGPD-010]
  - Endpoints REST para todos acima [CDU-LGPD-006] [RN-LGPD-006] [TC-LGPD-006]
- [ ] T-043 Implementar endpoint validação ad-hoc: `POST /audit/owl/lgpd/validate` (DTO + contexto → validação DL) [CDU-LGPD-007] [RN-LGPD-007] [TC-LGPD-007] [P2]

**Gate 4:** ROPA gerado corretamente, SHACL validation funcional, endpoints REST LGPD operacionais.

## Fase 5: Handler na Chain of Responsibility

- [ ] T-050 Criar `LgpdOwlAuditHandler` implementando `AuditHandler` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/owl/lgpd/handler/LgpdOwlAuditHandler.java` [CDU-LGPD-008] [RN-LGPD-008] [TC-LGPD-008] [P2]
- [ ] T-051 Registrar no `CoreSecurityServiceConfiguration` com `@Order(Ordered.HIGHEST_PRECEDENCE+3)` [CDU-LGPD-008] [RN-LGPD-008] [TC-LGPD-008] [P2]
- [ ] T-052 Handler executa APÓS `LgpdAuditHandler` (ordem: LogOp → LGPD → OwlLogOp → OwlLgpdAudit) [CDU-LGPD-008] [RN-LGPD-008] [TC-LGPD-008] [P2]
- [ ] T-053 Handler não quebra chain em erro (try/catch + log + métrica) [CDU-LGPD-008] [RN-LGPD-008] [TC-LGPD-008] [P2]
- [ ] T-054 Handler extrai tenantId do contexto (header X-Tenant-ID ou SecurityContext) [CDU-LGPD-007] [RN-LGPD-007] [TC-LGPD-007] [P2]

**Gate 5:** Handler integrado na chain (ordem: LogOp → LGPD → OwlLogOp → OwlLgpdAudit), erro não quebra chain, multi-tenancy via tenantId.

## Fase 6: Observabilidade, Configuração e Testes

- [ ] T-060 Métricas Prometheus: [P2]
  - `lgpd_owl_sync_total{status,tenant}` (counter)
  - `lgpd_owl_sync_latency_seconds{tenant}` (histogram)
  - `lgpd_shacl_violations_total{shape}` (counter)
  - `lgpd_ropa_generation_duration_seconds` (histogram)
  - `lgpd_consent_sync_total{status}` (counter)
  - `lgpd_reconciliation_divergences{tenant}` (counter) [CDU-LGPD-009] [RN-LGPD-009] [TC-LGPD-009]
- [ ] T-061 Health check: conectividade triple store + SHACL engine [CDU-LGPD-009] [RN-LGPD-009] [TC-LGPD-009] [P2]
- [ ] T-062 Property `ia-core.owl.lgpd.enabled` (default: false) [CDU-LGPD-009] [RN-LGPD-009] [TC-LGPD-009] [P2]
- [ ] T-063 Multi-tenancy config `ia-core.owl.multi-tenancy.enabled` + `ia-core.owl.multi-tenancy.tenant-header` [CDU-LGPD-009] [RN-LGPD-009] [TC-LGPD-009] [P2]
- [ ] T-064 Feature flags granulares: `ia-core.owl.lgpd.sync.enabled`, `ia-core.owl.lgpd.query.enabled`, `ia-core.owl.lgpd.shacl.enabled` [CDU-LGPD-008] [RN-LGPD-008] [TC-LGPD-008] [P2]
- [ ] T-065 Script `bootstrap-historical-audit.sh` (carga idempotente de dados legados LGPD_AUDIT_ACCESS/LGPD_CONSENT) [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005] [P2]
- [ ] T-066 Script `rollback-ontology.sh` (restaura versão anterior via owl:priorVersion) [CDU-LGPD-008] [RN-LGPD-008] [TC-LGPD-008] [P2]
- [ ] T-067 Runbook disaster recovery (RPO < 1h, RTO < 4h, restore triple store) [CDU-LGPD-008] [RN-LGPD-008] [TC-LGPD-008] [P2]
- [ ] T-068 Documentação endpoints REST, multi-tenancy, disaster recovery no README [CDU-LGPD-009] [RN-LGPD-009] [TC-LGPD-009] [P2]

**Gate 6:** Métricas expostas, health check completo, feature flags granulares, multi-tenancy configurável, disaster recovery documentado.

## Fase 7: Testes

- [ ] T-070 Unit tests: `LgpdOwlGeneratorTest` — axiomas completos, vocabulário controlado, PROV-O link [UC-LGPD-003] [RN-LGPD-003] [TC-LGPD-003] [P2]
- [ ] T-071 Unit tests: `ConsentOwlGeneratorTest` — vigência, escopo, revogação [CDU-LGPD-003] [RN-LGPD-003] [TC-LGPD-003] [P2]
- [ ] T-072 Unit tests: `LgpdShaclValidatorTest` — base legal inválida, sensível sem consentimento [CDU-LGPD-007] [RN-LGPD-007] [TC-LGPD-007] [P2]
- [ ] T-073 Integration tests: `LgpdAuditOwlSyncServiceTest` — sync, retry, reconciliação [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005] [P2]
- [ ] T-074 Integration tests: `LgpdOwlQueryServiceIntegrationTest` — ROPA, validação base legal, consentimentos, linhagem [CDU-LGPD-006] [RN-LGPD-006] [TC-LGPD-006] [P2]
- [ ] T-075 Integration test: `LgpdOwlAuditHandlerIntegrationTest` — chain order, erro não quebra [CDU-LGPD-008] [RN-LGPD-008] [TC-LGPD-008] [P2]
- [ ] T-076 Performance test: 1000 eventos LGPD sync, p95 latency < 10s [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005] [P2]
- [ ] T-077 Teste SHACL: dado sensível + LEGITIMATE_INTEREST → violação detectada [CDU-LGPD-007] [RN-LGPD-007] [TC-LGPD-007] [P2]
- [ ] T-078 Teste consentimento: expirado → `:isRevoked=true` atualizado pelo job noturno [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005] [P2]
- [ ] T-079 Teste linhagem: query PROV-O retorna LGPD + LogOperation correlacionados [CDU-LGPD-004] [RN-LGPD-004] [TC-LGPD-004] [P2]
- [ ] T-080 Teste ROPA: relatório gerado passa validação jurídica (amostragem) [CDU-LGPD-006] [RN-LGPD-006] [TC-LGPD-006] [P2]
- [ ] T-081 Teste reconciliação: job noturno reporta 0 divergências após 24h [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005] [P2]
- [ ] T-082 Teste direitos do titular: solicitação de eliminação cria `ErasureRequest` com status `PENDING` [CDU-LGPD-011] [RN-LGPD-011] [TC-LGPD-011] [P2]
- [ ] T-083 Teste transferência internacional: entidade `InternationalTransfer` com mecanismo de adequação registrado [CDU-LGPD-010] [RN-LGPD-010] [TC-LGPD-010] [P2]
- [ ] T-084 Teste multi-tenancy: tenant A não vê eventos de tenant B [CDU-LGPD-001] [RN-LGPD-001] [TC-LGPD-001] [P2]
- [ ] T-085 Teste bootstrap histórico: script processa 100k ops em < 30min, idempotente [CDU-LGPD-005] [RN-LGPD-005] [TC-LGPD-005] [P2]
- [ ] T-086 Teste rollback ontologia: script rollback restaura versão anterior em < 5min [CDU-LGPD-008] [RN-LGPD-008] [TC-LGPD-008] [P2]
- [ ] T-087 Teste disaster recovery: restore triple store em < 4h (RTO) [CDU-LGPD-008] [RN-LGPD-008] [TC-LGPD-008] [P2]

**Gate 7:** Todos os testes passando, cobertura > 80%, performance aceitável, multi-tenancy validado, disaster recovery testado.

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
| RN-LGPD-007 | SHACL validation obrigatória (base legal, sensíveis, consentimento) |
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

## Comparação com código atual

Verificação por grep no codebase `ia-core` (artefatos relevantes):

- `LgpdAuditOwl`: 2 arquivo(s) encontrado(s) — ex.: ia-core-harness/openspec/changes/owl-audit-lgpdaudit/tasks.md
- `LgpdOwl`: 5 arquivo(s) encontrado(s) — ex.: ia-core-harness/openspec/changes/owl-audit-lgpdaudit/tasks.md
