# Spec: LLM-Ontology Bridge para ia-core

## Resumo Executivo

Cria ponte bidirecional entre LLMs e ontologias OWL 2 DL: LLM → SPARQL (pergunta NL para consulta), SPARQL → Resultado, validação de saída via reasoner, Chain-of-Thought ontológico, loop auto-correção LLM-reasoner-LLM, mapeamento neuro-simbólico OWL → matriz fatorada.

## Escopo

### Incluído
- `LlmToSparqlTranslator`: traduz pergunta em linguagem natural para SPARQL válido
- `SparqlToLlmFormatter`: formata resultados SPARQL para consumo por LLM
- `OntologyGuardrail`: valida saída do LLM contra ontologia OWL via reasoner
- `ChainOfThoughtOrchestrator`: orquestra CoT com validação ontológica a cada passo
- `LlmReasonerLoop`: loop LLM → reasoner → LLM para auto-correção
- `NeuroSymbolicMapper`: mapeia axiomas OWL para representação matricial fatorada
- `OntologyAugmentedPrompt`: constrói prompts enriquecidos com contexto da ontologia
- `LlmOntologyBridgeConfig`: configuração Spring Boot (`ia-core.llm.ontology-bridge.*`)

### Ontologias Reutilizadas
- `harness-governance.owl` — contexto de módulos e governança
- `lgpd-core.owl` — auditoria LGPD, consentimentos, ROPA
- `audit-core.owl` — auditoria genérica (LogOperation)
- `negocio.owl` (futura) — regras de negócio DL

### Consultas SPARQL Pré-definidas para LLM
- Q1: Buscar entidade por atributo
- Q2: Validar se operação é permitida (LGPD)
- Q3: Módulos do harness com dependências

### Não Incluído
- Fine-tuning de LLM para SPARQL
- Interface visual de consulta
- SHACL como validação primária (complementar apenas)

## Arquitetura

```
Pergunta NL (Usuário)
    │
    ▼
LlmToSparqlTranslator → SPARQL válido
    │
    ▼
Jena TDB → executa SPARQL → resultado
    │
    ▼
SparqlToLlmFormatter → formata para LLM
    │
    ▼
OntologyGuardrail → valida contra ontologia (reasoner)
    │
    ▼
Resposta LLM validada (ou loop auto-correção)
    
Chain-of-Thought:
LLM Passo N → OntologyGuardrail → próximo passo ou correção
```

## Regras de Negócio

| ID | Descrição |
|----|-----------|
| BRIDGE-001 | SPARQL gerado por LLM deve ser validado antes da execução |
| BRIDGE-002 | Saída do LLM deve ser validada contra ontologia OWL |
| BRIDGE-003 | Cada passo do CoT deve ser validado contra axiomas antes de prosseguir |
| BRIDGE-004 | Inconsistência detectada → notificar LLM para auto-correção |
| BRIDGE-005 | Prompts devem ser enriquecidos com contexto da ontologia relevante |

## Componentes

| Componente | Responsabilidade |
|------------|------------------|
| `LlmToSparqlTranslator` | Traduz NL → SPARQL válido |
| `SparqlToLlmFormatter` | Formata resultados SPARQL para LLM |
| `OntologyGuardrail` | Valida saída LLM contra ontologia OWL (reasoner) |
| `ChainOfThoughtOrchestrator` | Orquestra CoT com validação ontológica a cada passo |
| `LlmReasonerLoop` | Loop LLM → reasoner → LLM para auto-correção |
| `NeuroSymbolicMapper` | Mapeia axiomas OWL → matriz fatorada |
| `OntologyAugmentedPrompt` | Constrói prompts enriquecidos com contexto ontológico |
| `LlmOntologyBridgeConfig` | Configuração Spring Boot |

## Dependências

- Jena TDB Local (armazenamento de triplas)
- OWL API + Openllet Reasoner (OWL 2 DL)
- Spring AI (integração LLM)
- SPARQL 1.1 (consultas semânticas)

## Recursos

- **Pacote Java**: `com.ia.core.llm.service.bridge.*`
- **Ontologias**: Reusa `lgpd-core.owl`, `harness-governance.owl`, `audit-core.owl`
- **Configuração**: `ia-core.llm.ontology-bridge.*`

## Referências

- Garcez et al. (2019) — "Neural-symbolic learning and reasoning: A survey and interpretation." arXiv:1903.00341
- Pan et al. (2023) — "Large Language Models and Knowledge Graphs: Opportunities and Challenges." arXiv:2308.06174
- Wei et al. (2022) — "Chain-of-Thought Prompting Elicits Reasoning in Large Language Models." NeurIPS 2022
- **OWL 2 DL** — Web Ontology Language
- **SPARQL 1.1** — Query Language for RDF
- **Openllet** — OWL 2 DL Reasoner

## Notas de refinamento (2026-12-21)

- **Stack faseado:** a Fase 1 usa OWL API + Openllet (já presentes no projeto); Jena TDB, SPARQL e SHACL entram na Fase 2.
- **SHACL é complementar:** a semântica normativa é da ontologia OWL 2 DL; SHACL valida dados (ABox) e não substitui o reasoner.
- **Reuso obrigatório:** `NeuroSymbolicMapper` deve reusar `com.ia.core.owl.map.OwlAxiomToFatoradoMapper` e `AxiomVectorPair` (ia-core-llm-service) em vez de redefinir "matriz fatorada".
- **Padrão neuro-simbólico declarado:** validação LLM→reasoner→LLM = `Neuro;Symbolic` (survey 2302.07200); a recuperação por ontologia pode evoluir para OG-RAG (2412.15235).
- **Segurança SPARQL:** a consulta gerada deve ser somente-leitura (sem `SERVICE`, `LOAD`, `INSERT`) antes de executar.
