# Proposal: LLM-Ontology Bridge para ia-core

## Why

### Problema Atual
LLMs no ia-core são usados principalmente para geração de texto, resumo e chamada de ferramentas (OwlTool), mas não há:
- **Validação semântica de saída**: o que o LLM gera não é verificado contra ontologias OWL 2 DL existentes
- **Tradução NL → SPARQL**: não há mecanismo para o LLM consultar o triple store Jena de forma controlada
- **Chain-of-Thought ontológico**: o LLM não pode raciocinar passo a passo com validação contra axiomas OWL
- **Loop LLM-reasoner-LLM**: não há auto-correção quando o LLM gera algo inconsistente com a ontologia
- **Neuro-symbolic AI**: não há integração entre representação simbólica (ontologia) e conexionista (LLM)

### Oportunidade
O `ia-core-llm-service` já possui:
- `DefaultOwlService` para manipulação de ontologias OWL
- `OpenlletReasonerService` para raciocínio OWL 2 DL
- `OwlAxiomToFatoradoMapper` para mapeamento matricial fatorado (neuro-symbolic)
- `OwlTool` para chamada de ferramentas OWL por LLMs
- Jena TDB Local para armazenamento de triplas

### Solução: LLM-Ontology Bridge

Criar uma ponte bidirecional:

1. **LLM → SPARQL**: O LLM recebe pergunta em linguagem natural e gera consulta SPARQL válida
2. **SPARQL → Resultado**: Consulta executada no Jena TDB, resultado retornado ao LLM
3. **Validação de saída**: O que o LLM gera é validado contra ontologia OWL via Openllet reasoner
4. **Chain-of-Thought ontológico**: Cada passo do raciocínio do LLM é validado contra axiomas antes de prosseguir
5. **Loop auto-correção**: Se reasoner detecta inconsistência, LLM é notificado e tenta novamente

Exemplo de fluxo:

```
Usuário: "Quais clientes podem sacar 5000 reais?"
LLM: Gera SPARQL: SELECT ?cliente WHERE { ?c a :Cliente ; :temLimite ?l . FILTER(?l >= 5000) }
Sistema: Executa SPARQL no Jena TDB → retorna [João, Maria]
Sistema: Valida se resultado é consistente com ontologia (reasoner) → OK
LLM: "João e Maria podem sacar 5000 reais."
```

Exemplo Chain-of-Thought:

```
Usuário: "Posso excluir os dados do cliente X?"
LLM Passo 1: Verificar se cliente X tem dados pessoais sensíveis → validar contra ontologia LGPD
LLM Passo 2: Verificar se há consentimento ativo → validar contra :Consent indivíduo
LLM Passo 3: Verificar obrigação de retenção legal → validar contra :RetentionPeriod
LLM Conclusão: Sim/Não com justificativa ontológica
```

## What Changes

### Novos Componentes

| Componente | Responsabilidade |
|------------|------------------|
| `LlmToSparqlTranslator` | Traduz pergunta em linguagem natural para SPARQL válido |
| `SparqlToLlmFormatter` | Formata resultados SPARQL para consumo por LLM |
| `OntologyGuardrail` | Valida saída do LLM contra ontologia OWL (reasoner) |
| `ChainOfThoughtOrchestrator` | Orquestra CoT com validação ontológica a cada passo |
| `LlmReasonerLoop` | Loop LLM → reasoner → LLM para auto-correção |
| `NeuroSymbolicMapper` | Mapeia axiomas OWL para representação matricial fatorada (entrada para rede neural) |
| `OntologyAugmentedPrompt` | Constrói prompts enriquecidos com contexto da ontologia |
| `LlmOntologyBridgeConfig` | Configuração Spring Boot (`ia-core.llm.ontology-bridge.*`) |

### Ontologias Utilizadas

| Ontologia | Uso na Bridge |
|-----------|---------------|
| `harness-governance.owl` | Contexto de módulos, dependências, governança |
| `lgpd-core.owl` | Contexto de auditoria LGPD, consentimentos, ROPA |
| `audit-core.owl` | Contexto de auditoria genérica (LogOperation) |
| `negocio.owl` (futura) | Contexto de regras de negócio DL |

### Capabilities Novas

| Capability | Descrição |
|------------|-----------|
| `llm/ontology-bridge` | Ponte bidirecional LLM ↔ Ontologia OWL |
| `llm/sparql-generation` | Geração de SPARQL a partir de linguagem natural |
| `llm/output-validation` | Validação semântica de saída LLM via reasoner |
| `llm/chain-of-thought` | CoT com validação ontológica a cada passo |
| `llm/auto-correction` | Loop LLM-reasoner-LLM para auto-correção |
| `llm/neuro-symbolic` | Mapeamento OWL → matriz fatorada para redes neurais |

## Consultas SPARQL Pré-definidas para LLM

### Q1: Buscar entidade por atributo
```sparql
PREFIX : <http://ia-core.org/audit/lgpd#>
SELECT ?subject ?predicate ?object WHERE {
    ?subject ?predicate ?object .
    FILTER(?predicate = :hasLegalBasis || ?predicate = :concernsDataCategory)
}
LIMIT 50
```

### Q2: Validar se operação é permitida (LGPD)
```sparql
PREFIX : <http://ia-core.org/audit/lgpd#>
ASK WHERE {
    :LgpdEvent_123 :concernsDataCategory :HEALTH_DATA ;
                    :hasLegalBasis :LEGITIMATE_INTEREST .
}
```

### Q3: Módulos do harness com dependências
```sparql
PREFIX : <http://ia-core.org/harness/governance#>
SELECT ?module ?dependency WHERE {
    ?module :dependsOn ?dependency .
}
```

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-llm-service` | Novo pacote `com.ia.core.llm.service.bridge` com 8 classes principais |
| `ia-core-security-service` | Reuso de ontologias LGPD e auditoria (dados apenas) |
| `ia-core-harness` | Reuso de ontologia de governança (dados apenas) |

### Recursos
- **Pacote Java**: `com.ia.core.llm.service.bridge.*`
- **Ontologias**: Reusa `lgpd-core.owl`, `harness-governance.owl`, `audit-core.owl`
- **Configuração**: `ia-core.llm.ontology-bridge.*`

### Banco de Dados
- **Triple Store**: Reusa Jena TDB existente (não cria novo)
- **Nenhuma tabela JPA necessária**

## Referências
- **Garcez, A. S., Besold, T. R., et al. (2019)** — "Neural-symbolic learning and reasoning: A survey and interpretation." arXiv:1903.00341
- **Pan, S. et al. (2023)** — "Large Language Models and Knowledge Graphs: Opportunities and Challenges." arXiv:2308.06174
- **Wei, J. et al. (2022)** — "Chain-of-Thought Prompting Elicits Reasoning in Large Language Models." NeurIPS 2022
- **OWL 2 DL** — Web Ontology Language
- **SPARQL 1.1** — Query Language for RDF
- **Jena TDB** — Triple Database for Apache Jena
- **Openllet** — OWL 2 DL Reasoner
