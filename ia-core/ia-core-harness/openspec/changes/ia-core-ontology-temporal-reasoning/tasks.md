
> Refinamento 2026-12-21: stack faseado (Fase 1 OWL API+Openllet; Fase 2 Jena/SHACL); SHACL complementar; named graph padrão `urn:ia-core:{tenant}:{domínio}:{grafo}`. Paths e pacotes atualizados neste arquivo.
# Tasks: Ontologia de Raciocínio Temporal para Auditoria

## Fase 1: Ontologia e Modelo Base

- [ ] T-010 Criar ontologia `temporal-audit.owl` em `ia-core-security-service/src/main/resources/ontology/temporal-audit.owl` com: [P0]
  - Classes: `:IntervaloTemporal`, `:InstanteTemporal`, `:EventoTemporal`, `:SequenciaEventos`, `:Duracao`, `:TipoEvento`
  - Tipos de evento: `:CRIACAO`, `:ATUALIZACAO`, `:EXCLUSAO`, `:CONSULTA`, `:ACESSO_LGPD`, `:REVOGACAO_CONSENTIMENTO`, `:SOLICITACAO_TITULAR`
  - Relacionamentos de Allen's Algebra (13 propriedades): `:antesDe`, `:depoisDe`, `:encontra`, `:encontradoPor`, `:sobrepoe`, `:sobrepostoPor`, `:inicia`, `:iniciadoPor`, `:termina`, `:terminadoPor`, `:contem`, `:contidoEm`, `:igualA`
  - Propriedades de tempo: `:ocorreEm`, `:temInicio`, `:temFim`, `:temDuracao`, `:precede`, `:sucedidoPor`, `:temIntervalo`, `:temTipo`
  - Versionamento: `owl:versionInfo`, `owl:priorVersion`, `owl:backwardCompatibleWith`
  - SHACL shapes: IntervaloValido, PrecedenciaNaoCiclica, EventoTemporal [CDU-TEMP-001] [RN-TEMP-001] [TC-TEMP-001]
- [ ] T-011 Criar entidade JPA `TemporalAuditSync` (eventId, syncStatus, owlIndividualIri, syncAttempts, lastSyncAt, lastError) [CDU-TEMP-002] [RN-TEMP-002] [TC-TEMP-002] [P0]
- [ ] T-012 Criar repositório `TemporalAuditSyncRepository` extends `BaseEntityRepository` [CDU-TEMP-002] [RN-TEMP-002] [TC-TEMP-002] [P0]
- [ ] T-013 Criar Flyway migration `V20261215003__create_temporal_audit_sync_table.sql` [CDU-TEMP-002] [RN-TEMP-002] [TC-TEMP-002] [P0]

**Gate 1:** Ontologia temporal carregada no TDB, eventos temporais gerados a partir de LogOperation/LgpdAuditAccess, repositórios funcionais.

## Fase 2: Serviços de Raciocínio Temporal

- [ ] T-020 Criar `TemporalAuditOntologyLoader` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/temporal/loader/TemporalAuditOntologyLoader.java`: [P1]
  - Carrega `temporal-audit.owl` para Jena TDB na inicialização
  - Cria named graph `urn:ia-core:{tenant}:audit:temporal`
  - Métricas de carregamento [CDU-TEMP-003] [RN-TEMP-003] [TC-TEMP-003]
- [ ] T-021 Criar `TemporalEventGenerator` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/temporal/generator/TemporalEventGenerator.java`: [P1]
  - Escuta eventos de persistência de `LogOperation` e `LgpdAuditAccess`
  - Cria indivíduos `:EventoTemporal` com `:ocorreEm` e `:temTipo`
  - Link via `prov:wasDerivedFrom` para o evento de origem [CDU-TEMP-004] [RN-TEMP-004] [TC-TEMP-004]
- [ ] T-022 Criar `AllenAlgebraReasoner` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/temporal/reasoning/AllenAlgebraReasoner.java`: [P1]
  - Aplica os 13 relacionamentos de Allen entre eventos temporais
  - Infere `:antesDe`, `:depoisDe`, `:encontra`, `:sobrepoe`, `:contem`, etc. baseado em timestamps
  - Usa `OpenlletReasonerService` para raciocínio [CDU-TEMP-005] [RN-TEMP-005] [TC-TEMP-005]
- [ ] T-023 Criar `TemporalQueryService` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/temporal/query/TemporalQueryService.java`: [P1]
  - Consultas SPARQL pré-definidas (eventos em intervalo, sequência, duração, precedência/sucessão, sobreposição, linha do tempo) [CDU-TEMP-006] [RN-TEMP-006] [TC-TEMP-006]

**Gate 2:** Serviços de raciocínio temporal funcionais, geração de eventos, Allen's Algebra, consultas SPARQL temporais.

## Fase 3: Validação de Compliance Temporal

- [ ] T-030 Criar `TemporalComplianceValidator` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/temporal/compliance/TemporalComplianceValidator.java`: [P2]
  - Valida prazos de compliance: ROPA a cada 12 meses, consentimento a cada 24 meses, retenção de dados
  - Retorna `ComplianceReport` com violações e prazos próximos [CDU-TEMP-007] [RN-TEMP-007] [TC-TEMP-007]
- [ ] T-031 Criar `TimelineGenerator` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/temporal/timeline/TimelineGenerator.java`: [P2]
  - Gera linha do tempo de eventos para uma entidade dada
  - Ordena eventos por `:ocorreEm`, inclui tipos e relacionamentos de Allen [CDU-TEMP-008] [RN-TEMP-008] [TC-TEMP-008]

**Gate 3:** Validação de compliance temporal e geração de linha do tempo funcionais.

## Fase 4: Configuração Spring Boot

- [ ] T-040 Criar `TemporalReasoningConfig` em `ia-core-security-service/src/main/java/com/ia/core/security/service/audit/temporal/config/TemporalReasoningConfig.java`: [P2]
  - `@ConfigurationProperties(prefix = "ia-core.audit.temporal")`
  - Beans para todos os componentes [CDU-TEMP-009] [RN-TEMP-009] [TC-TEMP-009]
- [ ] T-041 Criar `TemporalReasoningProperties` [CDU-TEMP-009] [RN-TEMP-009] [TC-TEMP-009] [P2]
- [ ] T-042 Feature flags: `enabled`, `event-generation-enabled`, `allen-algebra-enabled`, `compliance-validation-enabled` [CDU-TEMP-009] [RN-TEMP-009] [TC-TEMP-009] [P2]

**Gate 4:** Configuração Spring Boot funcional, feature flags granulares.

## Fase 5: Observabilidade e Testes

- [ ] T-050 Métricas Prometheus: [P2]
  - `audit_temporal_events_total{type}` (counter)
  - `audit_temporal_allen_relationships_inferred_total{relation}` (counter)
  - `audit_temporal_compliance_violations_total{rule}` (counter)
  - `audit_temporal_timeline_generation_duration_seconds` (histogram)
  - `audit_temporal_query_duration_seconds{query}` (histogram) [CDU-TEMP-010] [RN-TEMP-010] [TC-TEMP-010]
- [ ] T-051 Health check: conectividade triple store + Openllet reasoner [CDU-TEMP-010] [RN-TEMP-010] [TC-TEMP-010] [P2]
- [ ] T-052 Documentação consultas SPARQL temporais, Allen's Algebra, compliance no README [CDU-TEMP-010] [RN-TEMP-010] [TC-TEMP-010] [P2]
- [ ] T-053 Unit tests: `TemporalAuditOntologyLoaderTest` — carregamento de ontologia, named graph [CDU-TEMP-003] [RN-TEMP-003] [TC-TEMP-003] [P2]
- [ ] T-054 Unit tests: `TemporalEventGeneratorTest` — geração de eventos a partir de LogOperation/LgpdAuditAccess [CDU-TEMP-004] [RN-TEMP-004] [TC-TEMP-004] [P2]
- [ ] T-055 Unit tests: `AllenAlgebraReasonerTest` — inferência de relacionamentos de Allen [CDU-TEMP-005] [RN-TEMP-005] [TC-TEMP-005] [P2]
- [ ] T-056 Integration tests: `TemporalQueryServiceIntegrationTest` — consultas temporais (intervalo, sequência, duração, linha do tempo) [CDU-TEMP-006] [RN-TEMP-006] [TC-TEMP-006] [P2]
- [ ] T-057 Unit tests: `TemporalComplianceValidatorTest` — validação de prazos ROPA, consentimento, retenção [CDU-TEMP-007] [RN-TEMP-007] [TC-TEMP-007] [P2]
- [ ] T-058 Unit tests: `TimelineGeneratorTest` — geração de linha do tempo ordenada [CDU-TEMP-008] [RN-TEMP-008] [TC-TEMP-008] [P2]
- [ ] T-059 Performance test: geração de 10.000 eventos temporais em < 30s [CDU-TEMP-004] [RN-TEMP-004] [TC-TEMP-004] [P2]
- [ ] T-060 Teste SHACL: intervalo com fim antes do início é rejeitado [CDU-TEMP-001] [RN-TEMP-001] [TC-TEMP-001] [P2]
- [ ] T-061 Teste Allen: evento A ocorre antes de evento B → `:antesDe` inferido [CDU-TEMP-005] [RN-TEMP-005] [TC-TEMP-005] [P2]
- [ ] T-062 Teste compliance: ROPA não gerado há 13 meses → violação detectada [CDU-TEMP-007] [RN-TEMP-007] [TC-TEMP-007] [P2]

**Gate 7:** Todos os testes passando, cobertura > 80%, performance aceitável, documentação completa.

---

## Workflow de Execução

1. **Validar readiness:** `python3 scripts/validate_change_readiness.py ia-core-ontology-temporal-reasoning`
2. **Sincronizar tasks:** `scripts/update_change_task.py` a cada task concluída
3. **Ao concluir Fase 7:** Declarar change desbloqueadora para futuras mudanças
4. **Arquivar:** Somente com consentimento explícito via `scripts/archive_change.py`

---

## Referências CDU/RN/TC

| CDU | Descrição |
|-----|-----------|
| CDU-TEMP-001 | Ontologia temporal base (classes, props, Allen's Algebra, SHACL shapes) |
| CDU-TEMP-002 | Entidade e persistência de sync |
| CDU-TEMP-003 | Carregador de ontologia no Jena TDB |
| CDU-TEMP-004 | Geração de eventos temporais a partir de LogOperation/LgpdAuditAccess |
| CDU-TEMP-005 | Reasoner de Allen's Algebra |
| CDU-TEMP-006 | Serviço de consultas SPARQL temporais |
| CDU-TEMP-007 | Validador de compliance temporal |
| CDU-TEMP-008 | Gerador de linha do tempo |
| CDU-TEMP-009 | Configuração Spring Boot + feature flags |
| CDU-TEMP-010 | Observabilidade + documentação + testes |

| RN | Descrição |
|----|-----------|
| RN-TEMP-001 | Ontologia temporal obrigatória com Allen's Algebra e SHACL shapes |
| RN-TEMP-002 | Sync status persistido obrigatório |
| RN-TEMP-003 | Carregador de ontologia na inicialização |
| RN-TEMP-004 | Geração automática de eventos temporais |
| RN-TEMP-005 | Inferência de relacionamentos de Allen's Algebra |
| RN-TEMP-006 | Consultas SPARQL temporais obrigatórias |
| RN-TEMP-007 | Validação de prazos de compliance obrigatória |
| RN-TEMP-008 | Geração de linha do tempo de eventos |
| RN-TEMP-009 | Configuração Spring Boot + feature flags granulares |
| RN-TEMP-010 | Métricas + health check + documentação |

| TC | Descrição |
|----|-----------|
| TC-TEMP-001 | Ontologia temporal carregada e válida no TDB |
| TC-TEMP-002 | Eventos temporais persistidos e recuperados |
| TC-TEMP-003 | Ontologia carregada no TDB com named graph correto |
| TC-TEMP-004 | Eventos gerados a partir de LogOperation/LgpdAuditAccess |
| TC-TEMP-005 | Relacionamentos de Allen inferidos corretamente |
| TC-TEMP-006 | Consultas SPARQL temporais retornam resultados corretos |
| TC-TEMP-007 | Violações de compliance detectadas (ROPA, consentimento, retenção) |
| TC-TEMP-008 | Linha do tempo gerada ordenada por timestamp |
| TC-TEMP-009 | Feature flags funcionais |
| TC-TEMP-010 | Métricas expostas; health check; documentação |


## Comparação com código atual

Verificação por grep no codebase `ia-core` (artefatos relevantes):

- `TemporalReason`: 4 arquivo(s) encontrado(s) — ex.: ia-core-harness/openspec/changes/ia-core-ontology-temporal-reasoning/tasks.md
- `TemporalAudit`: 4 arquivo(s) encontrado(s) — ex.: ia-core-harness/openspec/changes/ia-core-ontology-temporal-reasoning/tasks.md
- `TemporalEvent`: 6 arquivo(s) encontrado(s) — ex.: ia-core-harness/openspec/changes/ia-core-ontology-temporal-reasoning/specs/ontology-temporal-reasoning/spec.md
