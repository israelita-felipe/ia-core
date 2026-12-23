# Spec Delta

## Purpose

Ontologia OWL 2 DL de orquestração de agentes autônomos no ia-core: modela agentes, capacidades, ferramentas, tarefas, decisões, planos de execução e transições de estado, permitindo que agentes descubram capacidades, planejem tarefas e deleguem trabalho com validação semântica via SHACL e Openllet.

## ADDED Requirements

### Requirement: Ontologia de orquestração de agentes carregada no triple store
A change MUST criar `agent-orchestration.owl` (URI base `http://ia-core.org/agent/orchestration#`) com as classes de agente, capacidade, ferramenta, tarefa, decisão, plano, estados e prioridades, e o `AgentOntologyLoader` MUST carregá-la no named graph `<http://ia-core.org/agent/orchestration>` do Jena TDB na inicialização, registrando métricas de carregamento em log.

#### Scenario: Carga da ontologia na inicialização
- **WHEN** a aplicação inicia com `ia-core.agent.ontology.enabled=true`
- **THEN** `agent-orchestration.owl` é carregada no named graph `<http://ia-core.org/agent/orchestration>`
- **AND** as métricas de carregamento são registradas em log

#### Scenario: Vocabulário disponível após a carga
- **WHEN** a ontologia é carregada
- **THEN** as classes `:Agente`, `:Capacidade`, `:Ferramenta`, `:Tarefa`, `:Decisao` e `:PlanoExecucao` estão disponíveis para consulta
- **AND** `:IDLE`, `:BUSY`, `:ERROR` e `:OFFLINE` estão tipados como `:EstadoAgente`

#### Scenario: Inferência de subcapacidades
- **WHEN** um agente possui `:CapacidadeEscrita`
- **THEN** o reasoner infere que ele também possui `:Capacidade`

### Requirement: Agente só executa tarefa com a capacidade requerida
O sistema MUST impedir que um agente execute uma tarefa sem possuir a capacidade requerida pela tarefa (AGT-001), conforme a SHACL shape `:AgenteCapacidadeTarefaShape`.

#### Scenario: Agente com capacidade compatível
- **WHEN** uma tarefa requer uma capacidade que o agente possui
- **THEN** o agente é considerado elegível para executá-la

#### Scenario: Agente sem a capacidade requerida
- **WHEN** uma tarefa requer uma capacidade que o agente não possui
- **THEN** a validação SHACL reporta violação
- **AND** o agente não é roteado para a tarefa

### Requirement: Todo agente tem estado atual definido
Todo agente MUST ter `estadoAtual` entre `IDLE`, `BUSY`, `ERROR` e `OFFLINE` (AGT-002), conforme a SHACL shape `:AgenteEstadoShape`.

#### Scenario: Agente sem estado
- **WHEN** um agente não possui `:estadoAtual`
- **THEN** a validação SHACL reporta violação

#### Scenario: Estado inválido
- **WHEN** `:estadoAtual` aponta para um indivíduo que não é de `:EstadoAgente`
- **THEN** a validação SHACL reporta violação

### Requirement: Delegação apenas entre agentes ativos
A delegação MUST ocorrer apenas entre agentes com estado diferente de `OFFLINE` (AGT-003), conforme a SHACL shape `:DelegacaoValidaShape`.

#### Scenario: Delegação para agente offline
- **WHEN** um agente delega uma tarefa para um agente `:OFFLINE`
- **THEN** a delegação é rejeitada com violação de shape

#### Scenario: Delegação entre agentes ativos
- **WHEN** os agentes de origem e destino estão em `IDLE`, `BUSY` ou `ERROR`
- **THEN** a delegação é aceita

### Requirement: Tarefas, planos e decisões são consistentes
Toda `Tarefa` MUST requerer ao menos uma capacidade (AGT-004), todo `PlanoExecucao` MUST conter ao menos um `PassoPlano` (AGT-005) e toda `Decisao` gerada por agente MUST ter resultado associado via `temResultado` (AGT-006).

#### Scenario: Tarefa sem capacidade
- **WHEN** uma tarefa é criada sem `:requerCapacidade`
- **THEN** a validação SHACL reporta violação em `:TarefaRequerCapacidadeShape`

#### Scenario: Plano vazio
- **WHEN** um plano de execução é gerado sem passos
- **THEN** o plano é rejeitado
- **AND** o `TaskPlanner` não retorna o plano

#### Scenario: Decisão sem resultado
- **WHEN** um agente gera uma decisão sem `:temResultado`
- **THEN** a validação ontológica reporta violação

### Requirement: Serviços de orquestração e consultas SPARQL
O sistema MUST prover os serviços `AgentCapabilityMatcher`, `TaskPlanner`, `AgentRouter`, `StateTransitionValidator` e `DelegationRuleEngine`, configurados por `AgentOrchestrationConfig` sob `ia-core.agent.ontology.*`, e MUST expor consultas SPARQL pré-definidas de agentes, ferramentas e tarefas.

#### Scenario: Roteamento de tarefa
- **WHEN** uma tarefa é submetida ao `AgentRouter`
- **THEN** o agente recomendado é o que possui a capacidade requerida, está ativo e tem carga compatível com a prioridade

#### Scenario: Transição de estado inválida
- **WHEN** um agente tenta transitar de `ERROR` para `BUSY` sem intervenção
- **THEN** o `StateTransitionValidator` retorna a transição como inválida

#### Scenario: Consulta de agentes disponíveis
- **WHEN** a consulta pré-definida Q2 é executada
- **THEN** são retornados apenas agentes com `:estadoAtual :IDLE`

#### Scenario: Configuração padrão
- **WHEN** `ia-core.agent.ontology.*` não é configurado
- **THEN** `enabled=false`, `ontology-path=classpath:/ontology/agent-orchestration.owl`, `capability-matching-enabled=true`, `task-planning-enabled=true` e `delegation-enabled=true`
