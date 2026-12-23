# Spec: Ontologia de Orquestração de Agentes Autônomos

## Resumo Executivo

Cria `agent-orchestration.owl` com classes semânticas para agentes, capacidades, ferramentas, tarefas, decisões e planos, permitindo descoberta de capacidades, planejamento ontológico, roteamento de tarefas e validação de transições de estado via SHACL + Openllet reasoner.

## Escopo

### Incluído
- Ontologia `agent-orchestration.owl` com classes: `Agente`, `AgenteAutonomo`, `AgenteHumano`, `AgenteHibrido`, `WorkerAgente`, `CoordenadorAgente`
- Classes de capacidade: `Capacidade`, `CapacidadeLeitura`, `CapacidadeEscrita`, `CapacidadeExecucao`, `CapacidadeDecisao`, `CapacidadeConsulta`
- Classes de ferramenta: `Ferramenta`, `FerramentaOWL`, `FerramentaREST`, `FerramentaSQL`, `FerramentaArquivo`, `FerramentaLlm`
- Classes de tarefa: `Tarefa`, `TarefaCRUD`, `TarefaConsulta`, `TarefaTransformacao`, `TarefaDecisao`, `TarefaRelatorio`
- Classes de decisão: `Decisao`, `DecisaoAutomatica`, `DecisaoHumana`, `RegraTransicao`
- Classes de plano: `PlanoExecucao`, `PassoPlano`, `CondicaoPlano`
- Estados de agente: `IDLE`, `BUSY`, `ERROR`, `OFFLINE`
- Prioridades: `BAIXA`, `MEDIA`, `ALTA`, `CRITICA`
- Propriedades: `temCapacidade`, `usaFerramenta`, `executarTarefa`, `delegarPara`, `estadoAtual`, `temPrioridade`, `requerCapacidade`, `dependeDe`, etc.
- SHACL shapes para validação: agente não executa tarefa sem capacidade, estado obrigatório, delegação entre agentes ativos
- Consultas SPARQL pré-definidas: agentes disponíveis, agentes que podem executar tarefa, ferramentas usadas

### Não Incluído
- Interface visual de orquestração
- Agendamento com cron (usa Quartz separado)
- Persistência JPA de agentes (apenas ontologia)

## Arquitetura

```
Agente (@temCapacidade, @usaFerramenta)
    │
    ▼
AgentCapabilityMatcher ← match tarefa com agente baseado em capacidades
    │
    ▼
TaskPlanner → gera PlanoExecucao ontológico
    │
    ▼
AgentRouter → decide qual agente executa cada tarefa
    │
    ▼
StateTransitionValidator → SHACL + reasoner valida transições (IDLE→BUSY→...)
    │
    ▼
DelegationRuleEngine → regras de delegação entre agentes
```

## Regras de Negócio

| ID | Descrição |
|----|-----------|
| AGT-001 | Agente só pode executar tarefa se possuir a capacidade requerida |
| AGT-002 | Agente deve ter estado atual definido (IDLE/BUSY/ERROR/OFFLINE) |
| AGT-003 | Delegação apenas entre agentes com estado não-OFFLINE |
| AGT-004 | Tarefa requer ao menos uma capacidade definida |
| AGT-005 | Plano de execução requer ao menos um passo |
| AGT-006 | Decisão gerada por agente deve ter resultado associado |

## Componentes

| Componente | Responsabilidade |
|------------|------------------|
| `AgentOntologyLoader` | Carrega `agent-orchestration.owl` no Jena TDB |
| `AgentCapabilityMatcher` | Matche agentes com tarefas baseado em capacidades e ferramentas |
| `TaskPlanner` | Gera plano de execução ontológico para uma tarefa |
| `AgentRouter` | Decide qual agente deve executar uma tarefa |
| `StateTransitionValidator` | Valida transições de estado (SHACL + reasoner) |
| `DelegationRuleEngine` | Engine de regras de delegação entre agentes |
| `AgentOrchestrationConfig` | Configuração Spring Boot (`ia-core.agent.ontology.*`) |

## Dependências

- Jena TDB Local (armazenamento de triplas)
- OWL API + Openllet Reasoner (OWL 2 DL)
- SHACL (validação de constraints)
- SPARQL 1.1 (consultas semânticas)

## Recursos

- **Arquivo ontologia**: `ia-core-llm-service/src/main/resources/ontology/agent-orchestration.owl`
- **Pacote Java**: `com.ia.core.llm.service.agente.ontology.*`
- **Named graph**: `urn:ia-core:{tenant}:agent:orchestration`
- **Configuração**: `ia-core.agent.ontology.*`

## Referências

- **OWL 2 DL** — Web Ontology Language
- **SHACL** — Shapes Constraint Language (W3C)
- **SPARQL 1.1** — Query Language for RDF
- **PROV-O** — Provenance Ontology (W3C)
- **Openllet** — OWL 2 DL Reasoner
- **Alethe** — Orquestração de workers

## Notas de refinamento (2026-12-21)

- **Stack faseado:** a Fase 1 usa OWL API + Openllet (já presentes no projeto); Jena TDB, SPARQL e SHACL entram na Fase 2.
- **SHACL é complementar:** a semântica normativa é da ontologia OWL 2 DL; SHACL valida dados (ABox) e não substitui o reasoner.
- **Estados e prioridades são indivíduos:** `IDLE/BUSY/ERROR/OFFLINE` e `BAIXA/MEDIA/ALTA/CRITICA` devem ser indivíduos de `EstadoAgente`/`Prioridade` (não classes).
- **Concorrência:** a reserva de um agente (IDLE→BUSY) precisa ser atômica; dois planos não podem reservar o mesmo agente.
