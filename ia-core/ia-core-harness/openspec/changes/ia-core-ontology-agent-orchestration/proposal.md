# Proposal: Ontologia de Orquestração de Agentes Autônomos

## Why

### Problema Atual
O `ia-core` tem suporte inicial a agentes autônomos (via `Alethe` e workers Codex/Claude/Kimi), mas não há:
- **Modelo semântico de agentes**: não existe definição OWL de `Agente`, `Capacidade`, `Ferramenta`, `Tarefa`, `Decisão`, `Plano`
- **Descoberta de capacidades**: agentes não podem consultar ontologia para saber quais ferramentas estão disponíveis
- **Planejamento ontológico**: não há geração de planos de execução baseada em axiomas OWL
- **Roteamento de tarefas**: não há mecanismo para decidir qual agente deve executar uma tarefa baseado em capacidades
- **Estado de execução**: não há representação ontológica do estado de agentes (IDLE, BUSY, ERROR, OFFLINE)
- **Delegação entre agentes**: não há regras de quando um agente deve delegar para outro

### Oportunidade
O `ia-core` já possui infraestrutura para agentes:
- **Alethe skill** com workers Codex, Claude Code, Agy, Kimi, CLI customizados
- `OwlTool` para chamada de ferramentas OWL por LLMs
- `OpenlletReasonerService` para raciocínio OWL 2 DL
- Jena TDB para armazenamento de triplas
- `OwlAxiomToFatoradoMapper` para mapeamento matricial fatorado

### Solução: Ontologia de Orquestração de Agentes

Criar `agent-orchestration.owl` com:

1. **Classes de agente**: `Agente`, `AgenteAutonomo`, `AgenteHumano`, `AgenteHibrido`, `WorkerAgente`, `CoordenadorAgente`
2. **Classes de capacidade**: `Capacidade`, `CapacidadeLeitura`, `CapacidadeEscrita`, `CapacidadeExecucao`, `CapacidadeDecisao`
3. **Classes de ferramenta**: `Ferramenta`, `FerramentaOWL`, `FerramentaREST`, `FerramentaSQL`, `FerramentaArquivo`
4. **Classes de tarefa**: `Tarefa`, `TarefaCRUD`, `TarefaConsulta`, `TarefaTransformacao`, `TarefaDecisao`
5. **Classes de decisão**: `Decisao`, `DecisaoAutomatica`, `DecisaoHumana`, `RegraTransicao`
6. **Classes de plano**: `PlanoExecucao`, `PassoPlano`, `CondicaoPlano`
7. **Propriedades**: `temCapacidade`, `usaFerramenta`, `executarTarefa`, `delegarPara`, `estadoAtual`, `temPrioridade`, `dependeDe`
8. **SHACL shapes** para validar: agente não pode executar tarefa sem capacidade, tarefa não pode ser delegada para agente sem a ferramenta necessária

Exemplo de indivíduo de agente:

```turtle
:Agente_Codigo_01 a :AgenteAutonomo ;
    :temCapacidade :CapacidadeLeitura, :CapacidadeEscrita, :CapacidadeExecucao ;
    :usaFerramenta :FerramentaOWL, :FerramentaREST ;
    :estadoAtual :IDLE ;
    :temPrioridade 5 ;
    :pertenceAoTime :TimeEngenharia .
```

Exemplo de indivíduo de tarefa:

```turtle
:Tarefa_12345 a :TarefaCRUD ;
    :requerCapacidade :CapacidadeEscrita ;
    :usaFerramenta :FerramentaREST ;
    :temPrioridade :ALTA ;
    :estado :PENDENTE ;
    :delegarPara :Agente_Codigo_01 .
```

## What Changes

### Novos Componentes

| Componente | Responsabilidade |
|------------|------------------|
| `AgentOntologyLoader` | Carrega `agent-orchestration.owl` no Jena TDB |
| `AgentCapabilityMatcher` | Matche agentes com tarefas baseado em capacidades e ferramentas |
| `TaskPlanner` | Gera plano de execução ontológico para uma tarefa |
| `AgentRouter` | Decide qual agente deve executar uma tarefa |
| `StateTransitionValidator` | Valida transições de estado de agentes (SHACL + reasoner) |
| `DelegationRuleEngine` | Engine de regras de delegação entre agentes |
| `AgentOrchestrationConfig` | Configuração Spring Boot (`ia-core.agent.ontology.*`) |

### Ontologia (`agent-orchestration.owl`)

```turtle
@prefix : <http://ia-core.org/agent/orchestration#> .
@prefix prov: <http://www.w3.org/ns/prov#> .
@prefix sh: <http://www.w3.org/ns/shacl#> .
@prefix xsd: <http://www.w3.org/2001/XMLSchema#> .
@prefix owl: <http://www.w3.org/2002/07/owl#> .
@prefix rdfs: <http://www.w3.org/2000/01/rdf-schema#> .

# Classes de agente
:Agente a owl:Class .
:AgenteAutonomo a owl:Class ; rdfs:subClassOf :Agente .
:AgenteHumano a owl:Class ; rdfs:subClassOf :Agente .
:AgenteHibrido a owl:Class ; rdfs:subClassOf :Agente .
:WorkerAgente a owl:Class ; rdfs:subClassOf :AgenteAutonomo .
:CoordenadorAgente a owl:Class ; rdfs:subClassOf :AgenteAutonomo .

# Classes de capacidade
:Capacidade a owl:Class .
:CapacidadeLeitura a :Capacidade .
:CapacidadeEscrita a :Capacidade .
:CapacidadeExecucao a :Capacidade .
:CapacidadeDecisao a :Capacidade .
:CapacidadeConsulta a :Capacidade .

# Classes de ferramenta
:Ferramenta a owl:Class .
:FerramentaOWL a :Ferramenta .
:FerramentaREST a :Ferramenta .
:FerramentaSQL a :Ferramenta .
:FerramentaArquivo a :Ferramenta .
:FerramentaLlm a :Ferramenta .

# Classes de tarefa
:Tarefa a owl:Class .
:TarefaCRUD a :Tarefa .
:TarefaConsulta a :Tarefa .
:TarefaTransformacao a :Tarefa .
:TarefaDecisao a :Tarefa .
:TarefaRelatorio a :Tarefa .

# Classes de decisão
:Decisao a owl:Class .
:DecisaoAutomatica a :Decisao .
:DecisaoHumana a :Decisao .
:RegraTransicao a owl:Class .

# Classes de plano
:PlanoExecucao a owl:Class .
:PassoPlano a owl:Class .
:CondicaoPlano a owl:Class .

# Estados de agente
:EstadoAgente a owl:Class .
:IDLE a :EstadoAgente .
:BUSY a :EstadoAgente .
:ERROR a :EstadoAgente .
:OFFLINE a :EstadoAgente .

# Prioridades
:Prioridade a owl:Class .
:BAIXA a :Prioridade .
:MEDIA a :Prioridade .
:ALTA a :Prioridade .
:CRITICA a :Prioridade .

# Propriedades
:temCapacidade a owl:ObjectProperty ; rdfs:domain :Agente ; rdfs:range :Capacidade .
:usaFerramenta a owl:ObjectProperty ; rdfs:domain :Agente ; rdfs:range :Ferramenta .
:executarTarefa a owl:ObjectProperty ; rdfs:domain :Agente ; rdfs:range :Tarefa .
:delegarPara a owl:ObjectProperty ; rdfs:domain :Agente ; rdfs:range :Agente .
:estadoAtual a owl:ObjectProperty ; rdfs:domain :Agente ; rdfs:range :EstadoAgente .
:temPrioridade a owl:ObjectProperty ; rdfs:domain :Tarefa ; rdfs:range :Prioridade .
:requerCapacidade a owl:ObjectProperty ; rdfs:domain :Tarefa ; rdfs:range :Capacidade .
:dependeDe a owl:ObjectProperty ; rdfs:domain :Tarefa ; rdfs:range :Tarefa .
:temPasso a owl:ObjectProperty ; rdfs:domain :PlanoExecucao ; rdfs:range :PassoPlano .
:temCondicao a owl:ObjectProperty ; rdfs:domain :PassoPlano ; rdfs:range :CondicaoPlano .
:geraDecisao a owl:ObjectProperty ; rdfs:domain :Agente ; rdfs:range :Decisao .
:temResultado a owl:ObjectProperty ; rdfs:domain :Decisao ; rdfs:range xsd:string .

# SHACL Shapes

# Agente não pode executar tarefa sem a capacidade requerida
:AgenteCapacidadeTarefaShape a sh:NodeShape ;
    sh:targetClass :Agente ;
    sh:rule [
        sh:condition [
            sh:path :executarTarefa ;
            sh:minCount 1 ;
        ] ;
    ] .

# Tarefa requer capacidade que agente possui
:TarefaRequerCapacidadeShape a sh:NodeShape ;
    sh:targetClass :Tarefa ;
    sh:property [
        sh:path :requerCapacidade ;
        sh:minCount 1 ;
    ] .

# Estado de agente obrigatório
:AgenteEstadoShape a sh:NodeShape ;
    sh:targetClass :Agente ;
    sh:property [
        sh:path :estadoAtual ;
        sh:minCount 1 ;
        sh:in (:IDLE :BUSY :ERROR :OFFLINE) ;
    ] .

# Delegação apenas entre agentes ativos
:DelegacaoValidaShape a sh:NodeShape ;
    sh:targetClass :Agente ;
    sh:property [
        sh:path :delegarPara ;
        sh:minCount 0 ;
        sh:class :Agente ;
    ] .

# Consultas SPARQL pré-definidas

# Quais agentes podem executar uma tarefa?
# SELECT ?agente WHERE { ?agente :temCapacidade ?cap . ?tarefa :requerCapacidade ?cap }

# Qual agente está disponível (IDLE)?
# SELECT ?agente WHERE { ?agente :estadoAtual :IDLE }

# Quais ferramentas um agente usa?
# SELECT ?ferramenta WHERE { ?agente :usaFerramenta ?ferramenta }
```

## Capabilities Novas

| Capability | Descrição |
|------------|-----------|
| `agent/orchestration-ontology` | Ontologia de orquestração de agentes |
| `agent/capability-matching` | Match de agentes com tarefas baseado em capacidades |
| `agent/task-planning` | Geração de planos de execução ontológicos |
| `agent/routing` | Roteamento de tarefas para agentes |
| `agent/state-validation` | Validação de transições de estado |
| `agent/delegation-rules` | Regras de delegação entre agentes |

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-llm-service` | Novo pacote `com.ia.core.llm.service.agent.ontology` |
| `ia-core-harness` | Reuso de ontologia de governança |
| `ia-core-security-service` | Reuso de infraestrutura OWL |
| `ia-core-service` | Reuso de serviços de negócio |

### Recursos
- **Arquivo ontologia**: `ia-core-llm-service/src/main/resources/ontology/agent-orchestration.owl`
- **Pacote Java**: `com.ia.core.llm.service.agent.ontology.*`
- **Named graph**: `<http://ia-core.org/agent/orchestration>`
- **Configuração**: `ia-core.agent.ontology.*`

### Banco de Dados
- **Triple Store**: Named graph `<http://ia-core.org/agent/orchestration>` no Jena TDB
- **Nenhuma tabela JPA necessária**

## Referências
- **OWL 2 DL** — Web Ontology Language
- **SHACL** — Shapes Constraint Language (W3C)
- **SPARQL 1.1** — Query Language for RDF
- **PROV-O** — Provenance Ontology (W3C)
- **Jena TDB** — Triple Database for Apache Jena
- **Openllet** — OWL 2 DL Reasoner
- **Alethe** — Orquestração de workers (Codex, Claude, Agy, Kimi)
