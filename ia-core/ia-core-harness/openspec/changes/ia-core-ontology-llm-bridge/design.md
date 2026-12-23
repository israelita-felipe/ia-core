# Design: LLM-Ontology Bridge para ia-core

## Context (Estado Atual)

| Componente | Estado |
|------------|--------|
| **LLM Tools** | `OwlTool` permite chamada de ferramentas OWL por LLMs |
| **OWL Service** | `DefaultOwlService`, `OpenlletReasonerService` implementados |
| **Matriz Fatorada** | `OwlAxiomToFatoradoMapper` mapeia axiomas OWL para `Node[g,a,t,c]` |
| **Triple Store** | Jena TDB Local em `ia-core-llm-service` |
| **Ontologias** | `lgpd-core.owl`, `audit-core.owl`, `harness-governance.owl` (planejadas/existentes) |
| **Gap** | Nenhuma ponte entre LLM e ontologia com validação semântica |

## Goals / Non-Goals

**Goals:**
1. `LlmToSparqlTranslator`: traduz NL → SPARQL válido com templates e validação sintática
2. `SparqlToLlmFormatter`: formata resultados SPARQL para consumo por LLM
3. `OntologyGuardrail`: valida saída do LLM contra ontologia OWL via Openllet reasoner
4. `ChainOfThoughtOrchestrator`: CoT com validação ontológica a cada passo
5. `LlmReasonerLoop`: loop LLM → reasoner → LLM para auto-correção
6. `NeuroSymbolicMapper`: mapeia axiomas OWL para representação matricial fatorada
7. `OntologyAugmentedPrompt`: constrói prompts enriquecidos com contexto ontológico
8. Configuração Spring Boot (`ia-core.llm.ontology-bridge.*`)

**Non-Goals:**
- Treinar ou fine-tunar LLMs
- Substituir `OwlTool` existente (coexistência)
- Interface de chat (apenas API + serviço)
- Substituir reasoner por outro (Openllet é o padrão)

## Decisions

### D-01: Tradução NL → SPARQL via Templates + Validação
**Decisão:** Usar templates SPARQL pré-definidos + validação sintática com Jena, não geração livre de SPARQL pelo LLM.
**Justificativa:** Geração livre de SPARQL por LLM é propensa a erros sintáticos. Templates garantem consultas válidas; o LLM apenas preenche parâmetros.

### D-02: Validação de Saída com Openllet Reasoner
**Decisão:** Todo conteúdo gerado pelo LLM que afete ontologia é validado por `OpenlletReasonerService.isConsistent()` antes de ser persistido ou executado.
**Justificativa:** O reasoner detecta inconsistências, classes insatisfatíveis e violações de classes disjuntas.

### D-03: Chain-of-Thought com Validação por Passo
**Decisão:** Cada passo do CoT é um indivíduo OWL temporário validado contra a ontologia antes de prosseguir para o próximo passo.
**Justificativa:** Permite detecção precoce de raciocínio inválido (ex: deduções que violam classes disjuntas).

### D-04: Loop Auto-Correção com Limite de Tentativas
**Decisão:** Máximo de 3 tentativas de auto-correção via `LlmReasonerLoop`. Após 3 falhas, retorna erro ao usuário.
**Justificativa:** Evita loops infinitos e limita consumo de tokens.

### D-05: Representação Matricial Fatorada para Neuro-Symbolic
**Decisão:** Reutilizar `OwlAxiomToFatoradoMapper` para converter axiomas OWL em `Node[g,a,t,c]` que podem ser usados como entrada para redes neurais.
**Justificativa:** Infraestrutura já existente; não há necessidade de criar novo mapeador.

### D-06: Prompts Aumentados com Contexto Ontológico
**Decisão:** `OntologyAugmentedPrompt` recupera classes, propriedades e indivíduos relevantes da ontologia para incluir no prompt do LLM.
**Justificativa:** O LLM gera respostas mais precisas quando conhece o vocabulário da ontologia.

## Components

### LlmToSparqlTranslator
- Recebe pergunta em linguagem natural + contexto ontológico (classes, propriedades disponíveis)
- Seleciona template SPARQL apropriado ou gera consulta simples
- Valida sintaxe SPARQL com Jena antes de retornar
- Retorna `SparqlQuery` com consulta e parâmetros
- Suporta consultas: SELECT, ASK, CONSTRUCT, DESCRIBE

### SparqlToLlmFormatter
- Recebe resultado SPARQL (ResultSet, triplas, indivíduos)
- Formata como texto natural ou JSON estruturado para o LLM
- Resume grandes resultados (top N, paginação)
- Inclui metadados (número de resultados, tempo de execução)

### OntologyGuardrail
- Valida texto gerado pelo LLM contra ontologia OWL
- Extrai entidades mencionadas no texto e verifica se existem na ontologia
- Verifica se relações afirmadas são válidas (domínio/range)
- Retorna `ValidationResult` com consistência e lista de violações
- Integra com `OpenlletReasonerService`

### ChainOfThoughtOrchestrator
- Recebe pergunta + ontologia relevante
- Decompõe em passos de raciocínio
- Cada passo: LLM gera hipótese → validar contra ontologia → se inválido, solicitar correção
- Retorna cadeia de raciocínio válida + conclusão final
- Suporta árvore de raciocínio (ramificações para hipóteses alternativas)

### LlmReasonerLoop
- Loop: LLM gera resposta → reasoner valida → se inválido, retorna erro para LLM → LLM corrige
- Máximo 3 iterações
- Cada iteração inclui feedback específico do reasoner (qual axioma violou, qual classe insatisfatível)
- Retorna resposta final validada ou erro após esgotar tentativas

### NeuroSymbolicMapper
- Reutiliza `OwlAxiomToFatoradoMapper` para converter axiomas OWL em `Node[g,a,t,c]`
- `Node` pode ser usado como tensor de entrada para rede neural
- Suporta conversão bidirecional (axioma ↔ nó)
- Métricas de similaridade entre nós (para busca semântica)

### OntologyAugmentedPrompt
- Recupera classes, propriedades, indivíduos relevantes da ontologia com base na pergunta
- Constrói prompt: "Contexto ontológico: [classes, propriedades]. Pergunta: [pergunta do usuário]"
- Inclui exemplos de consultas válidas para few-shot prompting
- Controla tamanho do prompt (máximo de entidades, truncamento)

### LlmOntologyBridgeConfig
- `@ConfigurationProperties(prefix = "ia-core.llm.ontology-bridge")`
- Beans para todos os componentes acima
- Feature flags: `enabled`, `sparql-generation-enabled`, `output-validation-enabled`, `chain-of-thought-enabled`, `auto-correction-enabled`, `neuro-symbolic-enabled`

## Consultas SPARQL Pré-definidas para LLM

### Q1: Buscar entidade por tipo e atributo
```sparql
PREFIX : <http://ia-core.org/audit/lgpd#>
SELECT ?entity ?attribute ?value WHERE {
    ?entity a :LgpdAuditEvent ;
            ?attribute ?value .
    FILTER(?attribute IN (:hasLegalBasis, :concernsDataCategory, :hasPurpose))
}
LIMIT 20
```

### Q2: Validar operação contra regras de negócio (DL)
```sparql
PREFIX : <http://ia-core.org/audit/lgpd#>
ASK WHERE {
    ?event a :LgpdAuditEvent ;
           :concernsDataCategory :HEALTH_DATA ;
           :hasLegalBasis :LEGITIMATE_INTEREST .
}
```

### Q3: Módulos do harness com dependências
```sparql
PREFIX : <http://ia-core.org/harness/governance#>
SELECT ?module ?dependency WHERE {
    ?module :dependsOn ?dependency .
    ?module :criticalityLevel :CRITICAL .
}
```

### Q4: Consentimentos válidos para titular
```sparql
PREFIX : <http://ia-core.org/audit/lgpd#>
SELECT ?consent ?scope ?expiry WHERE {
    ?consent a :Consent ;
             :hasDataSubject :User_42 ;
             :isRevoked false ;
             :hasScope ?scope ;
             :hasExpiry ?expiry .
    FILTER(?expiry > NOW())
}
```

## Neuro-Symbolic Mapping

### Conversão OWL → Matriz Fatorada

Cada axioma OWL → `Node[g,a,t,c]` onde:
- `g` = grafo/contexto (ontologia de origem)
- `a` = ator/sujeito (classe ou indivíduo)
- `t` = tipo/relacionamento (propriedade)
- `c` = contexto/objeto (classe ou indivíduo alvo)

Exemplo: `:LgpdEvent_123 :hasLegalBasis :EXPLICIT_CONSENT` → `Node[lgpd-ontology, LgpdEvent_123, hasLegalBasis, EXPLICIT_CONSENT]`

Este nó pode ser:
1. Vetorizado para entrada em rede neural
2. Comparado com outros nós via similaridade de cosseno
3. Usado em aprendizado de representação neuro-simbólica

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-llm-service` | Novo pacote `com.ia.core.llm.service.bridge.*` (8 classes) |
| `ia-core-security-service` | Reuso de ontologias (dados apenas, sem alterações) |
| `ia-core-harness` | Reuso de ontologia de governança (dados apenas, sem alterações) |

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
- **Zhou, Y. et al. (2023)** — "Least-to-Most Prompting Enables Complex Reasoning in Large Language Models." ICLR 2023
- **OWL 2 DL** — Web Ontology Language
- **SPARQL 1.1** — Query Language for RDF
- **Jena TDB** — Triple Database for Apache Jena
- **Openllet** — OWL 2 DL Reasoner

## Refinamento 2026-12-21 (ontologia)

- **Stack faseado:** Fase 1 usa OWL API + Openllet (já no projeto); Jena TDB, SPARQL e SHACL entram na Fase 2.
- **SHACL é complementar:** a semântica normativa é OWL 2 DL; SHACL valida a ABox.

## Fluxo completo (panorama)

**Entrada:** pergunta em linguagem natural (usuário/sistema) + contexto de tenant.
1. **Contexto** - `OntologyAugmentedPrompt` monta o prompt com classes/propriedades relevantes e CQs.
2. **NL→SPARQL** - `LlmToSparqlTranslator` gera a consulta.
3. **Validação da consulta** - sintaxe SPARQL + vocabulário da ontologia + consulta somente-leitura (sem `SERVICE`, `LOAD`, `INSERT`) antes de executar (BRIDGE-001).
4. **Execução** - Jena TDB executa e retorna resultados.
5. **Formatação** - `SparqlToLlmFormatter` converte para o LLM.
6. **Guardrail** - `OntologyGuardrail` valida a resposta contra a ontologia com o reasoner (consistência/entailment); se inconsistente, `LlmReasonerLoop` devolve a explicação ao LLM e repete (limite de ciclos) (BRIDGE-002/004).
7. **CoT** - `ChainOfThoughtOrchestrator` valida cada passo antes do próximo (BRIDGE-003).
8. **Mapeamento** - `NeuroSymbolicMapper` produz representação vetorial/fatorada dos axiomas usados (reusar `AxiomVectorPair`).
9. **Resposta** - devolve resposta validada + consulta + axiomas/justificativas usadas.
**Falhas:** SPARQL inválido (pede correção), consulta proibida (rejeita), reasoner timeout (degrada para resposta sem validação, marcada), limite de ciclos (resposta parcial).
**Pontos a fechar:** segurança do SPARQL (allowlist), definição da "matriz fatorada", grounding via OG-RAG.
