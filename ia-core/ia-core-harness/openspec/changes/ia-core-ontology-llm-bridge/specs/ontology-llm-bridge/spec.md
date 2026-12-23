# Spec Delta

## Purpose

Ponte bidirecional entre LLMs e as ontologias OWL 2 DL do ia-core: traduz perguntas em linguagem natural para SPARQL validado, formata resultados para o LLM, valida a saída do LLM contra a ontologia via reasoner, orquestra Chain-of-Thought com validação por passo, executa loop de auto-correção e mapeia axiomas OWL para representação neuro-simbólica fatorada.

## ADDED Requirements

### Requirement: Tradução NL → SPARQL com validação sintática
O `LlmToSparqlTranslator` MUST traduzir perguntas em linguagem natural para SPARQL usando templates pré-definidos preenchidos pelo LLM, e MUST validar a sintaxe com Jena antes de retornar a consulta (BRIDGE-001); a geração livre de SPARQL pelo LLM MUST NOT ser executada sem essa validação. A tradução MUST suportar SELECT, ASK, CONSTRUCT e DESCRIBE.

#### Scenario: Pergunta traduzida para template válido
- **WHEN** uma pergunta em linguagem natural é recebida com contexto ontológico de classes e propriedades
- **THEN** o translator seleciona o template apropriado, preenche os parâmetros e retorna a consulta validada por Jena

#### Scenario: SPARQL sintaticamente inválido
- **WHEN** a consulta gerada falha na validação sintática do Jena
- **THEN** a consulta não é executada
- **AND** o erro é devolvido para correção

### Requirement: Resultado SPARQL formatado para o LLM
O `SparqlToLlmFormatter` MUST formatar `ResultSet`, triplas e indivíduos como texto natural ou JSON estruturado consumível pelo LLM, incluindo metadados (número de resultados e tempo de execução), e MUST resumir grandes resultados com limite top-N e paginação.

#### Scenario: Resultado grande
- **WHEN** a consulta retorna mais resultados que o limite configurado
- **THEN** o formatter retorna o top-N com paginação
- **AND** inclui o número total de resultados

### Requirement: Saída do LLM validada contra a ontologia
O `OntologyGuardrail` MUST validar o texto e os axiomas gerados pelo LLM contra a ontologia OWL com o `OpenlletReasonerService.isConsistent()` antes de qualquer persistência ou execução (BRIDGE-002), verificando se as entidades mencionadas existem na ontologia e se as relações afirmadas respeitam domínio e range, e MUST retornar `ValidationResult` com consistência e lista de violações.

#### Scenario: Saída consistente
- **WHEN** o LLM gera conteúdo cujas entidades e relações existem na ontologia
- **THEN** o guardrail retorna consistência com lista de violações vazia

#### Scenario: Axioma inconsistente
- **WHEN** o LLM afirma uma relação que viola domínio ou range, ou uma classe insatisfatível
- **THEN** o guardrail retorna inconsistência com as violações identificadas
- **AND** o conteúdo não é persistido nem executado

### Requirement: Chain-of-Thought validado por passo com auto-correção limitada
O `ChainOfThoughtOrchestrator` MUST decompor a pergunta em passos de raciocínio, validando cada passo como indivíduo OWL temporário contra a ontologia antes de prosseguir (BRIDGE-003), e o `LlmReasonerLoop` MUST notificar o LLM com o feedback do reasoner para auto-correção (BRIDGE-004), limitado a 3 tentativas antes de retornar erro ao usuário.

#### Scenario: Passo inválido interrompe a cadeia
- **WHEN** um passo do CoT viola axiomas da ontologia (por exemplo, deduz instância de classes disjuntas)
- **THEN** o passo é inválido e o orquestrador solicita correção antes do próximo passo

#### Scenario: Correção bem-sucedida
- **WHEN** a primeira resposta do LLM é inválida e ele corrige na segunda iteração
- **THEN** a resposta final validada é retornada

#### Scenario: Árvore de raciocínio
- **WHEN** o orquestrador encontra uma hipótese alternativa durante a cadeia
- **THEN** ele ramifica a cadeia e valida cada ramificação separadamente
- **AND** retorna a cadeia válida com a conclusão final

#### Scenario: Limite de tentativas esgotado
- **WHEN** o LLM falha a validação em 3 iterações consecutivas
- **THEN** o loop retorna erro ao usuário
- **AND** não executa nova tentativa

### Requirement: Prompts enriquecidos com contexto ontológico
O `OntologyAugmentedPrompt` MUST recuperar classes, propriedades e indivíduos relevantes da ontologia para a pergunta e MUST montar o prompt com esse contexto e exemplos de consultas válidas para few-shot prompting (BRIDGE-005), controlando o tamanho do prompt com máximo de entidades e truncamento.

#### Scenario: Contexto relevante incluído
- **WHEN** uma pergunta menciona entidades de uma ontologia carregada
- **THEN** o prompt inclui as classes, propriedades e indivíduos relevantes, truncados ao limite configurado

### Requirement: Mapeamento neuro-simbólico e configuração da ponte
O `NeuroSymbolicMapper` MUST converter axiomas OWL em `Node[g,a,t,c]` reutilizando o `OwlAxiomToFatoradoMapper`, com conversão bidirecional e métricas de similaridade entre nós, e o `LlmOntologyBridgeConfig` MUST expor as feature flags sob `ia-core.llm.ontology-bridge.*` e registrar os beans da ponte sobre o Jena TDB existente.

#### Scenario: Axioma convertido em nó
- **WHEN** o axioma `:LgpdEvent_123 :hasLegalBasis :EXPLICIT_CONSENT` é mapeado
- **THEN** o resultado é `Node[lgpd-ontology, LgpdEvent_123, hasLegalBasis, EXPLICIT_CONSENT]`

#### Scenario: Conversão bidirecional
- **WHEN** um nó fatorado é convertido de volta
- **THEN** o axioma OWL original é recuperado

#### Scenario: Feature desabilitada
- **WHEN** `ia-core.llm.ontology-bridge.chain-of-thought-enabled=false`
- **THEN** o bean do `ChainOfThoughtOrchestrator` não é registrado
- **AND** o fluxo usa apenas a tradução e a formatação
