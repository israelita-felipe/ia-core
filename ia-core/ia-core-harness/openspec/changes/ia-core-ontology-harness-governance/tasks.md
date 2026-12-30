
> Refinamento 2026-12-21: stack faseado (Fase 1 OWL API+Openllet; Fase 2 Jena/SHACL); SHACL complementar; named graph padrão `urn:ia-core:{tenant}:{domínio}:{grafo}`. Paths e pacotes atualizados neste arquivo.
# Tasks: Ontologia de Governança do Harness ia-core

## Fase 1: Ontologia e Modelo Base

- [ ] T-010 Criar ontologia `harness-governance.owl` em `ia-core-service/src/main/resources/ontology/harness-governance.owl` com: [P0]
  - Classes: `:Module`, `:ServiceModule`, `:ViewModule`, `:ModelModule`, `:RestModule`, `:SecurityModule`, `:LlmModule`, `:QuartzModule`, `:FlywayModule`, `:HarnessModule`
  - Propriedades: `dependsOn`, `optionalDependency`, `exposesContract`, `consumesContract`, `hasVersion`, `startupOrder`, `supportsMultiTenancy`, `tenantIsolationLevel`, `ownerTeam`, `criticalityLevel`
  - Vocabulário controlado: `:TenantIsolationLevel` (NONE, SCHEMA, NAMED_GRAPH, DATABASE), `:CriticalityLevel` (LOW, MEDIUM, HIGH, CRITICAL), `:Team` (SecurityTeam, PlatformTeam, DataTeam), `:Contract` (AuditContract, SecurityContract, LlmContract, QuartzContract, CommunicationContract)
  - Versionamento: `owl:versionInfo`, `owl:priorVersion`, `owl:backwardCompatibleWith`
  - SHACL shapes: NoCyclicDependencies, ModuleVersion, ModuleCriticality, MultiTenancyConsistency, KnownTeam, CriticalModuleHasHealthCheck [CDU-GOV-001] [RN-GOV-001] [TC-GOV-001]
- [ ] T-011 Criar indivíduos OWL para todos os módulos existentes do ecossistema ia-core-* (30+ módulos) [CDU-GOV-001] [RN-GOV-001] [TC-GOV-001] [P0]
- [ ] T-012 Criar entidade JPA `HarnessGovernanceSync` (moduleName, syncStatus, owlIndividualIri, syncAttempts, lastSyncAt, lastError) [CDU-GOV-002] [RN-GOV-002] [TC-GOV-002] [P0]
- [ ] T-013 Criar repositório `HarnessGovernanceSyncRepository` extends `BaseEntityRepository` [CDU-GOV-002] [RN-GOV-002] [TC-GOV-002] [P0]
- [ ] T-014 Criar Flyway migration `V20261215001__create_harness_governance_sync_table.sql` [CDU-GOV-002] [RN-GOV-002] [TC-GOV-002] [P0]

**Gate 1:** Ontologia de governança carregada no TDB, indivíduos de módulo persistidos, repositórios funcionais.

## Fase 2: Serviços de Governança

- [ ] T-020 Criar `HarnessGovernanceOntologyLoader` em `ia-core-service/src/main/java/com/ia/core/service/governance/loader/HarnessGovernanceOntologyLoader.java`: [P1]
  - Carrega `harness-governance.owl` para Jena TDB na inicialização
  - Cria named graph `urn:ia-core:{tenant}:harness:governance`
  - Métricas de carregamento (indivíduos, axiomas) [CDU-GOV-003] [RN-GOV-003] [TC-GOV-003]
- [ ] T-021 Criar `ModuleDependencyValidator` em `ia-core-service/src/main/java/com/ia/core/service/governance/validation/ModuleDependencyValidator.java`: [P1]
  - Valida dependências contra SHACL shapes (não cíclicas, versões compatíveis)
  - Retorna `ValidationResult` com violações
  - Executável no build ou via actuator endpoint [CDU-GOV-004] [RN-GOV-004] [TC-GOV-004]
- [ ] T-022 Criar `DeployOrderCalculator` em `ia-core-service/src/main/java/com/ia/core/service/governance/deploy/DeployOrderCalculator.java`: [P1]
  - Lê `dependsOn` e `startupOrder` da ontologia
  - Calcula ordem topológica de inicialização
  - Retorna lista ordenada de módulos [CDU-GOV-005] [RN-GOV-005] [TC-GOV-005]
- [ ] T-023 Criar `GovernanceSparqlService` em `ia-core-service/src/main/java/com/ia/core/service/governance/query/GovernanceSparqlService.java`: [P1]
  - Consultas SPARQL pré-definidas (módulos por dependência, deploy order, critical sem health check, multi-tenancy, contract providers, deprecated) [CDU-GOV-006] [RN-GOV-006] [TC-GOV-006]

**Gate 2:** Serviços de governança funcionais, validação SHACL operacional, consultas SPARQL retornando resultados corretos.

## Fase 3: Configuração e Integração Spring Boot

- [ ] T-030 Criar `HarnessGovernanceConfig` em `ia-core-service/src/main/java/com/ia/core/service/governance/config/HarnessGovernanceConfig.java`: [P2]
  - `@ConfigurationProperties(prefix = "ia-core.harness.governance")`
  - Beans para OntologyLoader, DependencyValidator, DeployOrderCalculator, SparqlService [CDU-GOV-007] [RN-GOV-007] [TC-GOV-007]
- [ ] T-031 Criar `HarnessGovernanceProperties` (classe de propriedades tipadas) [CDU-GOV-007] [RN-GOV-007] [TC-GOV-007] [P2]
- [ ] T-032 Criar property `ia-core.harness.governance.enabled` (default: false) [CDU-GOV-007] [RN-GOV-007] [TC-GOV-007] [P2]
- [ ] T-033 Criar property `ia-core.harness.governance.validate-on-startup` (default: true) [CDU-GOV-007] [RN-GOV-007] [TC-GOV-007] [P2]
- [ ] T-034 Criar property `ia-core.harness.governance.sparql-endpoint-enabled` (default: true) [CDU-GOV-007] [RN-GOV-007] [TC-GOV-007] [P2]
- [ ] T-035 Criar endpoint actuator `/actuator/harness/governance` (opcional, via flag) [CDU-GOV-008] [RN-GOV-008] [TC-GOV-008] [P2]

**Gate 3:** Configuração Spring Boot funcional, feature flags granulares, endpoint actuator disponível.

## Fase 4: ModuleRegistry e Runtime

- [ ] T-040 Criar `ModuleRegistry` em `ia-core-service/src/main/java/com/ia/core/service/governance/registry/ModuleRegistry.java`: [P2]
  - Registro de módulos ativos no runtime
  - Sincroniza indivíduos OWL com estado real dos beans Spring
  - Consulta de módulos UP/DOWN [CDU-GOV-009] [RN-GOV-009] [TC-GOV-009]
- [ ] T-041 Implementar sincronização automática de módulos Spring com ontologia (pós-inicialização) [CDU-GOV-009] [RN-GOV-009] [TC-GOV-009] [P2]

**Gate 4:** ModuleRegistry funcionando, módulos Spring sincronizados com ontologia.

## Fase 5: Observabilidade e Testes

- [ ] T-050 Métricas Prometheus: [P2]
  - `harness_governance_modules_total{status,criticality}` (counter)
  - `harness_governance_validation_violations_total{shape}` (counter)
  - `harness_governance_ontology_load_duration_seconds` (histogram)
  - `harness_governance_sparql_query_duration_seconds{query}` (histogram) [CDU-GOV-010] [RN-GOV-010] [TC-GOV-010]
- [ ] T-051 Health check: conectividade triple store + SHACL engine [CDU-GOV-010] [RN-GOV-010] [TC-GOV-010] [P2]
- [ ] T-052 Documentação endpoints REST, consultas SPARQL, multi-tenancy no README [CDU-GOV-010] [RN-GOV-010] [TC-GOV-010] [P2]
- [ ] T-053 Unit tests: `HarnessGovernanceOntologyLoaderTest` — carregamento de ontologia, named graph [CDU-GOV-003] [RN-GOV-003] [TC-GOV-003] [P2]
- [ ] T-054 Unit tests: `ModuleDependencyValidatorTest` — detecção de ciclo, versão ausente, criticalidade ausente [CDU-GOV-004] [RN-GOV-004] [TC-GOV-004] [P2]
- [ ] T-055 Unit tests: `DeployOrderCalculatorTest` — ordem topológica correta [CDU-GOV-005] [RN-GOV-005] [TC-GOV-005] [P2]
- [ ] T-056 Integration tests: `GovernanceSparqlServiceIntegrationTest` — todas as consultas pré-definidas [CDU-GOV-006] [RN-GOV-006] [TC-GOV-006] [P2]
- [ ] T-057 Integration test: `ModuleRegistryTest` — registro e consulta de módulos UP/DOWN [CDU-GOV-009] [RN-GOV-009] [TC-GOV-009] [P2]
- [ ] T-058 Performance test: validação de 30+ módulos em < 5s [CDU-GOV-004] [RN-GOV-004] [TC-GOV-004] [P2]
- [ ] T-059 Teste SHACL: dependência cíclica detectada e relatada [CDU-GOV-004] [RN-GOV-004] [TC-GOV-004] [P2]
- [ ] T-060 Teste multi-tenancy: consulta retorna apenas módulos com tenantIsolationLevel=:NAMED_GRAPH [CDU-GOV-006] [RN-GOV-006] [TC-GOV-006] [P2]

**Gate 7:** Todos os testes passando, cobertura > 80%, performance aceitável, documentação completa.

---

## Workflow de Execução

1. **Validar readiness:** `python3 scripts/validate_change_readiness.py ia-core-ontology-harness-governance`
2. **Sincronizar tasks:** `scripts/update_change_task.py` a cada task concluída
3. **Ao concluir Fase 7:** Declarar change desbloqueadora para futuras mudanças
4. **Arquivar:** Somente com consentimento explícito via `scripts/archive_change.py`

---

## Referências CDU/RN/TC

| CDU | Descrição |
|-----|-----------|
| CDU-GOV-001 | Ontologia de governança base (classes, props, SHACL shapes, indivíduos de módulo) |
| CDU-GOV-002 | Entidade e persistência de sync |
| CDU-GOV-003 | Carregador de ontologia no Jena TDB |
| CDU-GOV-004 | Validador de dependências SHACL |
| CDU-GOV-005 | Calculador de ordem de deploy |
| CDU-GOV-006 | Serviço SPARQL de governança |
| CDU-GOV-007 | Configuração Spring Boot + feature flags |
| CDU-GOV-008 | Endpoint actuator de governança |
| CDU-GOV-009 | ModuleRegistry e sincronização runtime |
| CDU-GOV-010 | Observabilidade + documentação + testes |

| RN | Descrição |
|----|-----------|
| RN-GOV-001 | Ontologia de governança obrigatória com SHACL shapes e indivíduos de módulo |
| RN-GOV-002 | Sync status persistido obrigatório |
| RN-GOV-003 | Carregador de ontologia na inicialização |
| RN-GOV-004 | Validação SHACL obrigatória (não cíclico, versões compatíveis) |
| RN-GOV-005 | Ordem de deploy baseada em dependsOn + startupOrder |
| RN-GOV-006 | Consultas SPARQL pré-definidas obrigatórias |
| RN-GOV-007 | Configuração Spring Boot + feature flags granulares |
| RN-GOV-008 | Endpoint actuator opcional via flag |
| RN-GOV-009 | ModuleRegistry com sincronização runtime |
| RN-GOV-010 | Métricas + health check + documentação |

| TC | Descrição |
|----|-----------|
| TC-GOV-001 | Ontologia de governança carregada e válida no TDB |
| TC-GOV-002 | Indivíduos de módulo persistidos e recuperados |
| TC-GOV-003 | Ontologia carregada no TDB com named graph correto |
| TC-GOV-004 | Validação SHACL detecta ciclo, versão ausente, criticalidade ausente |
| TC-GOV-005 | Ordem de deploy topológica correta |
| TC-GOV-006 | Consultas SPARQL retornam resultados corretos |
| TC-GOV-007 | Feature flags funcionais (enabled, validate-on-startup, sparql-endpoint-enabled) |
| TC-GOV-008 | Endpoint actuator responde corretamente |
| TC-GOV-009 | ModuleRegistry registra e consulta módulos UP/DOWN |
| TC-GOV-010 | Métricas expostas; health check; documentação |


## Comparação com código atual

Verificação por grep no codebase `ia-core` (artefatos relevantes):

- `OntologyHarness`: 0 arquivo(s) encontrado(s) (não encontrado)
- `HarnessGovernance`: 6 arquivo(s) encontrado(s) — ex.: ia-core-harness/openspec/changes/ia-core-ontology-harness-governance/specs/ontology-harness-governance/spec.md
