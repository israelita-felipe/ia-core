
> Refinamento 2026-12-21: stack faseado (Fase 1 OWL API+Openllet; Fase 2 Jena/SHACL); SHACL complementar; named graph padrão `urn:ia-core:{tenant}:{domínio}:{grafo}`. Paths e pacotes atualizados neste arquivo.
# Tasks: Ontologia de Orquestração de Agentes Autônomos

## Fase 1: Ontologia e Modelo Base

- [ ] T-010 Criar ontologia `agent-orchestration.owl` em `ia-core-llm-service/src/main/resources/ontology/agent-orchestration.owl` com: [P0]
  - Classes: `:Agente`, `:AgenteAutonomo`, `:AgenteHumano`, `:AgenteHibrido`, `:WorkerAgente`, `:CoordenadorAgente`
  - Classes: `:Capacidade`, `:CapacidadeLeitura`, `:CapacidadeEscrita`, `:CapacidadeExecucao`, `:CapacidadeDecisao`, `:CapacidadeConsulta`
  - Classes: `:Ferramenta`, `:FerramentaOWL`, `:FerramentaREST`, `:FerramentaSQL`, `:FerramentaArquivo`, `:FerramentaLlm`
  - Classes: `:Tarefa`, `:TarefaCRUD`, `:TarefaConsulta`, `:TarefaTransformacao`, `:TarefaDecisao`, `:TarefaRelatorio`
  - Classes: `:Decisao`, `:DecisaoAutomatica`, `:DecisaoHumana`, `:RegraTransicao`
  - Classes: `:PlanoExecucao`, `:PassoPlano`, `:CondicaoPlano`
  - Classes: `:EstadoAgente`, `:IDLE`, `:BUSY`, `:ERROR`, `:OFFLINE`
  - Classes: `:Prioridade`, `:BAIXA`, `:MEDIA`, `:ALTA`, `:CRITICA`
  - Propriedades: `temCapacidade`, `usaFerramenta`, `executarTarefa`, `delegarPara`, `estadoAtual`, `temPrioridade`, `requerCapacidade`, `dependeDe`, `temPasso`, `temCondicao`, `geraDecisao`, `temResultado`
  - Versionamento: `owl:versionInfo`, `owl:priorVersion`, `owl:backwardCompatibleWith`
  - SHACL shapes: AgenteCapacidadeTarefa, TarefaRequerCapacidade, AgenteEstado, DelegacaoValida [CDU-AGENT-001] [RN-AGENT-001] [TC-AGENT-001]
- [ ] T-011 Criar indivíduos OWL para agentes existentes do Alethe (Codex, Claude, Agy, Kimi) [CDU-AGENT-001] [RN-AGENT-001] [TC-AGENT-001] [P0]
- [ ] T-012 Criar entidade JPA `AgentOrchestrationSync` (agentName, syncStatus, owlIndividualIri, syncAttempts, lastSyncAt, lastError) [CDU-AGENT-002] [RN-AGENT-002] [TC-AGENT-002] [P0]
- [ ] T-013 Criar repositório `AgentOrchestrationSyncRepository` extends `BaseEntityRepository` [CDU-AGENT-002] [RN-AGENT-002] [TC-AGENT-002] [P0]
- [ ] T-014 Criar Flyway migration `V20261215002__create_agent_orchestration_sync_table.sql` [CDU-AGENT-002] [RN-AGENT-002] [TC-AGENT-002] [P0]

**Gate 1:** Ontologia de orquestração carregada no TDB, indivíduos de agente persistidos, repositórios funcionais.

## Fase 2: Serviços de Orquestração

- [ ] T-020 Criar `AgentOntologyLoader` em `ia-core-llm-service/src/main/java/com/ia/core/llm/service/agente/ontology/loader/AgentOntologyLoader.java`: [P1]
  - Carrega `agent-orchestration.owl` para Jena TDB na inicialização
  - Cria named graph `urn:ia-core:{tenant}:agent:orchestration`
  - Métricas de carregamento [CDU-AGENT-003] [RN-AGENT-003] [TC-AGENT-003]
- [ ] T-021 Criar `AgentCapabilityMatcher` em `ia-core-llm-service/src/main/java/com/ia/core/llm/service/agente/ontology/matching/AgentCapabilityMatcher.java`: [P1]
  - Consulta SPARQL para encontrar agentes com capacidade requerida
  - Filtra por estado (IDLE, BUSY com capacidade)
  - Retorna lista ordenada por prioridade [CDU-AGENT-004] [RN-AGENT-004] [TC-AGENT-004]
- [ ] T-022 Criar `TaskPlanner` em `ia-core-llm-service/src/main/java/com/ia/core/llm/service/agente/ontology/planning/TaskPlanner.java`: [P1]
  - Gera `PlanoExecucao` com `PassoPlano` e `CondicaoPlano`
  - Valida plano contra ontologia de negócio (DL) [CDU-AGENT-005] [RN-AGENT-005] [TC-AGENT-005]
- [ ] T-023 Criar `AgentRouter` em `ia-core-llm-service/src/main/java/com/ia/core/llm/service/agente/ontology/routing/AgentRouter.java`: [P1]
  - Combina AgentCapabilityMatcher + StateTransitionValidator
  - Considera carga de trabalho e prioridade [CDU-AGENT-006] [RN-AGENT-006] [TC-AGENT-006]

**Gate 2:** Serviços de orquestração funcionais, match de capacidade, planejamento de tarefas, roteamento de agentes.

## Fase 3: Validação de Estado e Delegação

- [ ] T-030 Criar `StateTransitionValidator` em `ia-core-llm-service/src/main/java/com/ia/core/llm/service/agente/ontology/validation/StateTransitionValidator.java`: [P2]
  - Valida transições de estado (IDLE→BUSY, ERROR→IDLE requer intervenção, etc.)
  - SHACL shapes + Openllet reasoner [CDU-AGENT-007] [RN-AGENT-007] [TC-AGENT-007]
- [ ] T-031 Criar `DelegationRuleEngine` em `ia-core-llm-service/src/main/java/com/ia/core/llm/service/agente/ontology/delegation/DelegationRuleEngine.java`: [P2]
  - Regras de quando delegar (sem capacidade, BUSY com 3+ tarefas, etc.)
  - Retorna decisão com justificativa ontológica [CDU-AGENT-008] [RN-AGENT-008] [TC-AGENT-008]

**Gate 3:** Validação de estado e engine de delegação funcionais.

## Fase 4: Configuração Spring Boot

- [ ] T-040 Criar `AgentOrchestrationConfig` em `ia-core-llm-service/src/main/java/com/ia/core/llm/service/agente/ontology/config/AgentOrchestrationConfig.java`: [P2]
  - `@ConfigurationProperties(prefix = "ia-core.agent.ontology")`
  - Beans para todos os componentes [CDU-AGENT-009] [RN-AGENT-009] [TC-AGENT-009]
- [ ] T-041 Criar `AgentOrchestrationProperties` [CDU-AGENT-009] [RN-AGENT-009] [TC-AGENT-009] [P2]
- [ ] T-042 Feature flags: `enabled`, `capability-matching-enabled`, `task-planning-enabled`, `delegation-enabled` [CDU-AGENT-009] [RN-AGENT-009] [TC-AGENT-009] [P2]

**Gate 4:** Configuração Spring Boot funcional, feature flags granulares.

## Fase 5: Observabilidade e Testes

- [ ] T-050 Métricas Prometheus: [P2]
  - `agent_orchestration_matches_total{status}` (counter)
  - `agent_orchestration_plans_generated_total` (counter)
  - `agent_orchestration_delegations_total{reason}` (counter)
  - `agent_orchestration_state_transitions_total{from,to}` (counter)
  - `agent_orchestration_routing_latency_seconds` (histogram) [CDU-AGENT-010] [RN-AGENT-010] [TC-AGENT-010]
- [ ] T-051 Health check: conectividade triple store + reasoner [CDU-AGENT-010] [RN-AGENT-010] [TC-AGENT-010] [P2]
- [ ] T-052 Documentação consultas SPARQL, regras de delegação, estados de agente no README [CDU-AGENT-010] [RN-AGENT-010] [TC-AGENT-010] [P2]
- [ ] T-053 Unit tests: `AgentOntologyLoaderTest` — carregamento de ontologia, named graph [CDU-AGENT-003] [RN-AGENT-003] [TC-AGENT-003] [P2]
- [ ] T-054 Unit tests: `AgentCapabilityMatcherTest` — match por capacidade, filtro por estado [CDU-AGENT-004] [RN-AGENT-004] [TC-AGENT-004] [P2]
- [ ] T-055 Unit tests: `TaskPlannerTest` — geração de plano, validação DL [CDU-AGENT-005] [RN-AGENT-005] [TC-AGENT-005] [P2]
- [ ] T-056 Integration tests: `AgentRouterIntegrationTest` — roteamento com match + validação de estado [CDU-AGENT-006] [RN-AGENT-006] [TC-AGENT-006] [P2]
- [ ] T-057 Unit tests: `StateTransitionValidatorTest` — transições válidas e inválidas [CDU-AGENT-007] [RN-AGENT-007] [TC-AGENT-007] [P2]
- [ ] T-058 Unit tests: `DelegationRuleEngineTest` — regras de delegação [CDU-AGENT-008] [RN-AGENT-008] [TC-AGENT-008] [P2]
- [ ] T-059 Performance test: match de 50 agentes em < 1s [CDU-AGENT-004] [RN-AGENT-004] [TC-AGENT-004] [P2]
- [ ] T-060 Teste SHACL: agente sem capacidade não pode executar tarefa [CDU-AGENT-001] [RN-AGENT-001] [TC-AGENT-001] [P2]
- [ ] T-061 Teste delegação: agente BUSY delega para agente IDLE [CDU-AGENT-008] [RN-AGENT-008] [TC-AGENT-008] [P2]

**Gate 7:** Todos os testes passando, cobertura > 80%, performance aceitável, documentação completa.

---

## Workflow de Execução

1. **Validar readiness:** `python3 scripts/validate_change_readiness.py ia-core-ontology-agent-orchestration`
2. **Sincronizar tasks:** `scripts/update_change_task.py` a cada task concluída
3. **Ao concluir Fase 7:** Declarar change desbloqueadora para futuras mudanças
4. **Arquivar:** Somente com consentimento explícito via `scripts/archive_change.py`

---

## Referências CDU/RN/TC

| CDU | Descrição |
|-----|-----------|
| CDU-AGENT-001 | Ontologia de orquestração base (classes, props, SHACL shapes, indivíduos de agente) |
| CDU-AGENT-002 | Entidade e persistência de sync |
| CDU-AGENT-003 | Carregador de ontologia no Jena TDB |
| CDU-AGENT-004 | Match de capacidade de agentes |
| CDU-AGENT-005 | Planejamento de tarefas ontológico |
| CDU-AGENT-006 | Roteamento de tarefas para agentes |
| CDU-AGENT-007 | Validador de transições de estado |
| CDU-AGENT-008 | Engine de regras de delegação |
| CDU-AGENT-009 | Configuração Spring Boot + feature flags |
| CDU-AGENT-010 | Observabilidade + documentação + testes |

| RN | Descrição |
|----|-----------|
| RN-AGENT-001 | Ontologia de orquestração obrigatória com SHACL shapes e indivíduos de agente |
| RN-AGENT-002 | Sync status persistido obrigatório |
| RN-AGENT-003 | Carregador de ontologia na inicialização |
| RN-AGENT-004 | Match de capacidade obrigatório para roteamento |
| RN-AGENT-005 | Planejamento de tarefas ontológico |
| RN-AGENT-006 | Roteamento baseado em capacidade + estado + prioridade |
| RN-AGENT-007 | Validação de transições de estado obrigatória |
| RN-AGENT-008 | Regras de delegação obrigatórias |
| RN-AGENT-009 | Configuração Spring Boot + feature flags granulares |
| RN-AGENT-010 | Métricas + health check + documentação |

| TC | Descrição |
|----|-----------|
| TC-AGENT-001 | Ontologia de orquestração carregada e válida no TDB |
| TC-AGENT-002 | Indivíduos de agente persistidos e recuperados |
| TC-AGENT-003 | Ontologia carregada no TDB com named graph correto |
| TC-AGENT-004 | Match de capacidade retorna agentes corretos |
| TC-AGENT-005 | Plano de execução gerado e validado |
| TC-AGENT-006 | Roteamento seleciona agente adequado |
| TC-AGENT-007 | Transições de estado validadas corretamente |
| TC-AGENT-008 | Regras de delegação funcionam |
| TC-AGENT-009 | Feature flags funcionais |
| TC-AGENT-010 | Métricas expostas; health check; documentação |


## Comparação com código atual

Verificação por grep no codebase `ia-core` (artefatos relevantes):

- `OntologyAgent`: 1 arquivo(s) encontrado(s) — ex.: ia-core-harness/openspec/specs/ia-core/ia-core/llm/cdu/agentes-guiados-por-ontologias.md
- `AgentOrchestr`: 77 arquivo(s) encontrado(s) — ex.: ia-core-harness/AGENTS.md
