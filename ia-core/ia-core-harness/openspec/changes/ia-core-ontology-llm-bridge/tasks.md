
> Refinamento 2026-12-21: stack faseado (Fase 1 OWL API+Openllet; Fase 2 Jena/SHACL); SHACL complementar; named graph padrão `urn:ia-core:{tenant}:{domínio}:{grafo}`. Paths e pacotes atualizados neste arquivo.
# Tasks: LLM-Ontology Bridge para ia-core

## Fase 1: Tradução NL → SPARQL e Formatação

- [ ] T-010 Criar `LlmToSparqlTranslator` em `ia-core-llm-service/src/main/java/com/ia/core/llm/service/bridge/translator/LlmToSparqlTranslator.java`: [P0]
  - Templates SPARQL pré-definidos (SELECT, ASK, CONSTRUCT, DESCRIBE)
  - Validação sintática SPARQL com Jena antes de retornar
  - Suporte a parâmetros nomeados (:entidade, :atributo, :valor)
  - Retorna `SparqlQuery` com consulta + parâmetros [CDU-LLM-001] [RN-LLM-001] [TC-LLM-001]
- [ ] T-011 Criar `SparqlToLlmFormatter` em `ia-core-llm-service/src/main/java/com/ia/core/llm/service/bridge/formatter/SparqlToLlmFormatter.java`: [P0]
  - Formata ResultSet SPARQL para texto natural ou JSON
  - Resumo de grandes resultados (top N, paginação)
  - Metadados: número de resultados, tempo de execução [CDU-LLM-001] [RN-LLM-001] [TC-LLM-001]
- [ ] T-012 Criar DTOs: `SparqlQuery`, `SparqlResult`, `LlmBridgeRequest`, `LlmBridgeResponse` [CDU-LLM-001] [RN-LLM-001] [TC-LLM-001] [P0]

**Gate 1:** Tradução NL → SPARQL funcionando, formatação de resultados para LLM, DTOs criados.

## Fase 2: Validação de Saída (Guardrail)

- [ ] T-020 Criar `OntologyGuardrail` em `ia-core-llm-service/src/main/java/com/ia/core/llm/service/bridge/validation/OntologyGuardrail.java`: [P1]
  - Valida texto gerado pelo LLM contra ontologia OWL via `OpenlletReasonerService`
  - Extrai entidades mencionadas e verifica existência na ontologia
  - Verifica se relações afirmadas são válidas (domínio/range)
  - Retorna `ValidationResult` com consistência e violações [CDU-LLM-002] [RN-LLM-002] [TC-LLM-002]
- [ ] T-021 Integrar `OntologyGuardrail` com `DefaultOwlService` e `OpenlletReasonerService` existentes [CDU-LLM-002] [RN-LLM-002] [TC-LLM-002] [P1]

**Gate 2:** Guardrail de validação ontológica funcionando, integrado com reasoner Openllet.

## Fase 3: Chain-of-Thought Ontológico

- [ ] T-030 Criar `ChainOfThoughtOrchestrator` em `ia-core-llm-service/src/main/java/com/ia/core/llm/service/bridge/cot/ChainOfThoughtOrchestrator.java`: [P2]
  - Decompose pergunta em passos de raciocínio
  - Cada passo: LLM gera hipótese → validar contra ontologia → se inválido, solicitar correção
  - Suporte a árvore de raciocínio (ramificações para hipóteses alternativas)
  - Retorna cadeia válida + conclusão final [CDU-LLM-003] [RN-LLM-003] [TC-LLM-003]
- [ ] T-031 Criar `OntologyAugmentedPrompt` em `ia-core-llm-service/src/main/java/com/ia/core/llm/service/bridge/prompt/OntologyAugmentedPrompt.java`: [P2]
  - Recupera classes, propriedades, indivíduos relevantes da ontologia
  - Constrói prompt com contexto ontológico + few-shot examples
  - Controla tamanho do prompt (máximo de entidades, truncamento) [CDU-LLM-003] [RN-LLM-003] [TC-LLM-003]

**Gate 3:** Chain-of-Thought com validação ontológica a cada passo, prompts aumentados com contexto.

## Fase 4: Loop Auto-Correção

- [ ] T-040 Criar `LlmReasonerLoop` em `ia-core-llm-service/src/main/java/com/ia/core/llm/service/bridge/loop/LlmReasonerLoop.java`: [P2]
  - Loop: LLM gera resposta → reasoner valida → se inválido, retorna erro para LLM → LLM corrige
  - Máximo 3 iterações
  - Feedback específico do reasoner (qual axioma violou, qual classe insatisfatível)
  - Retorna resposta final validada ou erro após esgotar tentativas [CDU-LLM-004] [RN-LLM-004] [TC-LLM-004]

**Gate 4:** Loop auto-correção LLM-reasoner-LLM com limite de 3 tentativas.

## Fase 5: Neuro-Symbolic Mapping

- [ ] T-050 Criar `NeuroSymbolicMapper` em `ia-core-llm-service/src/main/java/com/ia/core/llm/service/bridge/neuro/NeuroSymbolicMapper.java`: [P2]
  - Reutiliza `OwlAxiomToFatoradoMapper` para converter axiomas OWL em `Node[g,a,t,c]`
  - Nó vetorizado para entrada em rede neural
  - Similaridade de cosseno entre nós
  - Conversão bidirecional (axioma ↔ nó) [CDU-LLM-005] [RN-LLM-005] [TC-LLM-005]

**Gate 5:** Mapeamento neuro-simbólico OWL → matriz fatorada funcionando.

## Fase 6: Configuração e Integração Spring Boot

- [ ] T-060 Criar `LlmOntologyBridgeConfig` em `ia-core-llm-service/src/main/java/com/ia/core/llm/service/bridge/config/LlmOntologyBridgeConfig.java`: [P2]
  - `@ConfigurationProperties(prefix = "ia-core.llm.ontology-bridge")`
  - Beans para todos os componentes da bridge [CDU-LLM-006] [RN-LLM-006] [TC-LLM-006]
- [ ] T-061 Criar `LlmOntologyBridgeProperties` (classe de propriedades tipadas) [CDU-LLM-006] [RN-LLM-006] [TC-LLM-006] [P2]
- [ ] T-062 Feature flags: `enabled`, `sparql-generation-enabled`, `output-validation-enabled`, `chain-of-thought-enabled`, `auto-correction-enabled`, `neuro-symbolic-enabled` [CDU-LLM-006] [RN-LLM-006] [TC-LLM-006] [P2]

**Gate 6:** Configuração Spring Boot funcional, feature flags granulares.

## Fase 7: Observabilidade e Testes

- [ ] T-070 Métricas Prometheus: [P2]
  - `llm_ontology_bridge_sparql_generation_total{status}` (counter)
  - `llm_ontology_bridge_validation_violations_total{rule}` (counter)
  - `llm_ontology_bridge_auto_correction_iterations` (histogram)
  - `llm_ontology_bridge_cot_steps_total` (counter)
  - `llm_ontology_bridge_response_latency_seconds` (histogram) [CDU-LLM-007] [RN-LLM-007] [TC-LLM-007]
- [ ] T-071 Health check: conectividade triple store + Openllet reasoner [CDU-LLM-007] [RN-LLM-007] [TC-LLM-007] [P2]
- [ ] T-072 Documentação endpoints REST, consultas SPARQL, neuro-symbolic no README [CDU-LLM-007] [RN-LLM-007] [TC-LLM-007] [P2]
- [ ] T-073 Unit tests: `LlmToSparqlTranslatorTest` — templates, validação sintática [CDU-LLM-001] [RN-LLM-001] [TC-LLM-001] [P2]
- [ ] T-074 Unit tests: `OntologyGuardrailTest` — detecção de entidade inexistente, relação inválida [CDU-LLM-002] [RN-LLM-002] [TC-LLM-002] [P2]
- [ ] T-075 Unit tests: `ChainOfThoughtOrchestratorTest` — decomposição, validação por passo [CDU-LLM-003] [RN-LLM-003] [TC-LLM-003] [P2]
- [ ] T-076 Integration tests: `LlmReasonerLoopIntegrationTest` — loop com auto-correção, limite de 3 tentativas [CDU-LLM-004] [RN-LLM-004] [TC-LLM-004] [P2]
- [ ] T-077 Unit tests: `NeuroSymbolicMapperTest` — conversão axioma ↔ nó, similaridade [CDU-LLM-005] [RN-LLM-005] [TC-LLM-005] [P2]
- [ ] T-078 Integration test: `OntologyAugmentedPromptTest` — recuperação de contexto, construção de prompt [CDU-LLM-003] [RN-LLM-003] [TC-LLM-003] [P2]
- [ ] T-079 Performance test: validação de saída LLM em < 2s [CDU-LLM-002] [RN-LLM-002] [TC-LLM-002] [P2]
- [ ] T-080 Teste neuro-symbolic: 1000 axiomas convertidos em nós em < 5s [CDU-LLM-005] [RN-LLM-005] [TC-LLM-005] [P2]

**Gate 7:** Todos os testes passando, cobertura > 80%, performance aceitável, documentação completa.

---

## Workflow de Execução

1. **Validar readiness:** `python3 scripts/validate_change_readiness.py ia-core-ontology-llm-bridge`
2. **Sincronizar tasks:** `scripts/update_change_task.py` a cada task concluída
3. **Ao concluir Fase 7:** Declarar change desbloqueadora para futuras mudanças
4. **Arquivar:** Somente com consentimento explícito via `scripts/archive_change.py`

---

## Referências CDU/RN/TC

| CDU | Descrição |
|-----|-----------|
| CDU-LLM-001 | Tradução NL → SPARQL e formatação de resultados |
| CDU-LLM-002 | Validação de saída LLM via OntologyGuardrail |
| CDU-LLM-003 | Chain-of-Thought ontológico + OntologyAugmentedPrompt |
| CDU-LLM-004 | Loop auto-correção LLM-reasoner-LLM |
| CDU-LLM-005 | Mapeamento neuro-simbólico OWL → matriz fatorada |
| CDU-LLM-006 | Configuração Spring Boot + feature flags |
| CDU-LLM-007 | Observabilidade + documentação + testes |

| RN | Descrição |
|----|-----------|
| RN-LLM-001 | Tradução NL → SPARQL com validação sintática Jena |
| RN-LLM-002 | Validação de saída LLM contra ontologia OWL via reasoner |
| RN-LLM-003 | Chain-of-Thought com validação ontológica a cada passo |
| RN-LLM-004 | Loop auto-correção com máximo 3 tentativas |
| RN-LLM-005 | Mapeamento neuro-simbólico via `OwlAxiomToFatoradoMapper` |
| RN-LLM-006 | Configuração Spring Boot + feature flags granulares |
| RN-LLM-007 | Métricas + health check + documentação |

| TC | Descrição |
|----|-----------|
| TC-LLM-001 | Tradução NL → SPARQL gera consultas válidas |
| TC-LLM-002 | OntologyGuardrail detecta entidade inexistente e relação inválida |
| TC-LLM-003 | Chain-of-Thought valida cada passo contra ontologia |
| TC-LLM-004 | Loop auto-correção corrige resposta inválida ou falha após 3 tentativas |
| TC-LLM-005 | Neuro-symbolic converte axiomas em nós e calcula similaridade |
| TC-LLM-006 | Feature flags funcionais |
| TC-LLM-007 | Métricas expostas; health check; documentação |


## Comparação com código atual

Verificação por grep no codebase `ia-core` (artefatos relevantes):

- `OntologyLlm`: 0 arquivo(s) encontrado(s) (não encontrado)
- `LlmBridge`: 1 arquivo(s) encontrado(s) — ex.: ia-core-harness/openspec/changes/ia-core-ontology-llm-bridge/tasks.md
