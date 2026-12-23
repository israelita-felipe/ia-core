# Design: Ontologia de Orquestração de Agentes Autônomos

## Context (Estado Atual)

| Componente | Estado |
|------------|--------|
| **Agentes autônomos** | Alethe skill com workers Codex, Claude Code, Agy, Kimi, CLI customizados |
| **Ferramentas OWL** | `OwlTool` permite chamada de ferramentas OWL por LLMs |
| **Raciocínio OWL** | `OpenlletReasonerService` implementado |
| **Triple Store** | Jena TDB Local |
| **Ontologias existentes** | `lgpd-core.owl`, `audit-core.owl`, `harness-governance.owl` |
| **Gap** | Nenhuma ontologia para orquestração de agentes (capacidades, ferramentas, tarefas, decisões, planos) |

## Goals / Non-Goals

**Goals:**
1. Ontologia `agent-orchestration.owl` com classes de agente, capacidade, ferramenta, tarefa, decisão, plano
2. SHACL shapes para validação (agente não executa tarefa sem capacidade, estado válido)
3. `AgentCapabilityMatcher` para matche agentes com tarefas
4. `TaskPlanner` para geração de planos de execução ontológicos
5. `AgentRouter` para roteamento de tarefas
6. `StateTransitionValidator` para validação de transições de estado
7. `DelegationRuleEngine` para regras de delegação
8. Configuração Spring Boot (`ia-core.agent.ontology.*`)

**Non-Goals:**
- Substituir Alethe skill (coexistência)
- Implementar agentes em si (apenas ontologia + serviços de orquestração)
- Interface visual de orquestração (apenas API + consultas SPARQL)
- Executor de tarefas (apenas planejamento e roteamento)

## Decisions

### D-01: URI Base da Ontologia
**Decisão:** `http://ia-core.org/agent/orchestration#`
**Justificativa:** Segue o padrão estabelecido por `http://ia-core.org/harness/governance#` e `http://ia-core.org/audit/lgpd#`.

### D-02: Named Graph de Orquestração
**Decisão:** `urn:ia-core:{tenant}:agent:orchestration`
**Justificativa:** Isola dados de orquestração de agentes no triple store Jena TDB.

### D-03: Agentes como Indivíduos OWL
**Decisão:** Cada agente é um indivíduo tipado como `:AgenteAutonomo`, `:AgenteHumano` ou `:AgenteHibrido`.
**Justificativa:** Permite consultas SPARQL como "quais agentes autônomos têm capacidade de escrita?"

### D-04: Capacidades como Classes OWL
**Decisão:** Capacidades são classes (não propriedades) para permitir hierarquia e inferência de subcapacidades.
**Justificativa:** `:CapacidadeEscrita` ⊑ `:Capacidade` permite inferir que agente com escrita também tem capacidade geral.

### D-05: Estados de Agente como Indivíduos
**Decisão:** Estados (`:IDLE`, `:BUSY`, `:ERROR`, `:OFFLINE`) são indivíduos da classe `:EstadoAgente`.
**Justificativa:** Permite transições de estado modeladas como axiomas OWL e validadas por SHACL.

### D-06: Match de Capacidade via SPARQL
**Decisão:** `AgentCapabilityMatcher` usa consulta SPARQL para encontrar agentes com a capacidade requerida por uma tarefa.
**Justificativa:** SPARQL é declarativo e aproveita o raciocínio do Openllet (herança de classes).

### D-07: Planejamento Ontológico
**Decisão:** `TaskPlanner` gera `PlanoExecucao` com `PassoPlano` e `CondicaoPlano` como indivíduos OWL.
**Justificativa:** Planos podem ser validados contra regras de negócio DL antes da execução.

### D-08: Configuração Spring Boot
**Decisão:** Propriedades com prefixo `ia-core.agent.ontology.*`:
- `ia-core.agent.ontology.enabled` (default: false)
- `ia-core.agent.ontology.ontology-path` (default: classpath:/ontology/agent-orchestration.owl)
- `ia-core.agent.ontology.capability-matching-enabled` (default: true)
- `ia-core.agent.ontology.task-planning-enabled` (default: true)
- `ia-core.agent.ontology.delegation-enabled` (default: true)

## Components

### AgentOntologyLoader
- Carrega `agent-orchestration.owl` para Jena TDB na inicialização
- Cria named graph `urn:ia-core:{tenant}:agent:orchestration`
- Registra agentes existentes como indivíduos OWL
- Loga métricas de carregamento

### AgentCapabilityMatcher
- Recebe `Tarefa` com `requerCapacidade`
- Consulta SPARQL: `SELECT ?agente WHERE { ?agente :temCapacidade ?cap . ?tarefa :requerCapacidade ?cap }`
- Filtra por estado (`:IDLE` ou `:BUSY` com capacidade disponível)
- Retorna lista de agentes compatíveis ordenada por prioridade

### TaskPlanner
- Recebe `Tarefa` e agente selecionado
- Gera `PlanoExecucao` com `PassoPlano` sequenciais
- Cada passo tem `CondicaoPlano` (pré-condição e pós-condição)
- Valida plano contra ontologia de negócio (DL) antes de retornar
- Retorna `PlanoExecucao` com passos e condições

### AgentRouter
- Recebe `Tarefa` e retorna `Agente` recomendado
- Combina `AgentCapabilityMatcher` + `StateTransitionValidator`
- Considera carga de trabalho atual (número de tarefas em andamento)
- Considera prioridade da tarefa vs. prioridade do agente

### StateTransitionValidator
- Valida transições de estado de agentes (ex: IDLE → BUSY permitido, ERROR → IDLE requer intervenção)
- Usa SHACL shapes + Openllet reasoner
- Retorna `ValidationResult` com transições válidas/inválidas

### DelegationRuleEngine
- Regras de quando um agente deve delegar para outro
- Ex: "se agente não tem CapacidadeEscrita, delegar para agente que tem"
- Ex: "se agente está BUSY com 3+ tarefas, delegar para agente IDLE"
- Retorna decisão de delegação com justificativa ontológica

### AgentOrchestrationConfig
- `@ConfigurationProperties(prefix = "ia-core.agent.ontology")`
- Beans para todos os componentes acima

## Ontology Schema (agent-orchestration.owl)

### Classes Principais

| Classe | Descrição |
|--------|-----------|
| `:Agente` | Classe base para qualquer agente |
| `:AgenteAutonomo` | Agente que opera sem intervenção humana |
| `:AgenteHumano` | Agente operado por humano |
| `:AgenteHibrido` | Agente com modo autônomo e humano |
| `:WorkerAgente` | Worker específico (Codex, Claude, etc.) |
| `:CoordenadorAgente` | Agente que coordena outros agentes |
| `:Capacidade` | Classe base para capacidades |
| `:CapacidadeLeitura` | Capacidade de ler dados |
| `:CapacidadeEscrita` | Capacidade de escrever/modificar dados |
| `:CapacidadeExecucao` | Capacidade de executar ações |
| `:CapacidadeDecisao` | Capacidade de tomar decisões |
| `:CapacidadeConsulta` | Capacidade de consultar dados |
| `:Ferramenta` | Classe base para ferramentas |
| `:FerramentaOWL` | Ferramenta de manipulação OWL |
| `:FerramentaREST` | Ferramenta de chamada REST |
| `:FerramentaSQL` | Ferramenta de consulta SQL |
| `:FerramentaArquivo` | Ferramenta de manipulação de arquivos |
| `:FerramentaLlm` | Ferramenta de chamada LLM |
| `:Tarefa` | Classe base para tarefas |
| `:TarefaCRUD` | Tarefa de CRUD |
| `:TarefaConsulta` | Tarefa de consulta |
| `:TarefaTransformacao` | Tarefa de transformação de dados |
| `:TarefaDecisao` | Tarefa que requer decisão |
| `:TarefaRelatorio` | Tarefa de geração de relatório |
| `:Decisao` | Classe base para decisões |
| `:DecisaoAutomatica` | Decisão tomada automaticamente |
| `:DecisaoHumana` | Decisão que requer aprovação humana |
| `:RegraTransicao` | Regra de transição de estado |
| `:PlanoExecucao` | Plano de execução de tarefa |
| `:PassoPlano` | Passo individual de um plano |
| `:CondicaoPlano` | Condição de um passo (pré/pós) |
| `:EstadoAgente` | Classe base para estados |
| `:IDLE` | Agente ocioso |
| `:BUSY` | Agente ocupado |
| `:ERROR` | Agente em erro |
| `:OFFLINE` | Agente offline |
| `:Prioridade` | Classe base para prioridades |
| `:BAIXA` | Prioridade baixa |
| `:MEDIA` | Prioridade média |
| `:ALTA` | Prioridade alta |
| `:CRITICA` | Prioridade crítica |

### Propriedades Principais

| Propriedade | Domínio | Range | Descrição |
|-------------|---------|-------|-----------|
| `:temCapacidade` | `:Agente` | `:Capacidade` | Agente tem capacidade |
| `:usaFerramenta` | `:Agente` | `:Ferramenta` | Agente usa ferramenta |
| `:executarTarefa` | `:Agente` | `:Tarefa` | Agente executa tarefa |
| `:delegarPara` | `:Agente` | `:Agente` | Agente delega para outro |
| `:estadoAtual` | `:Agente` | `:EstadoAgente` | Estado atual do agente |
| `:temPrioridade` | `:Tarefa` | `:Prioridade` | Prioridade da tarefa |
| `:requerCapacidade` | `:Tarefa` | `:Capacidade` | Tarefa requer capacidade |
| `:dependeDe` | `:Tarefa` | `:Tarefa` | Tarefa depende de outra |
| `:temPasso` | `:PlanoExecucao` | `:PassoPlano` | Plano tem passo |
| `:temCondicao` | `:PassoPlano` | `:CondicaoPlano` | Passo tem condição |
| `:geraDecisao` | `:Agente` | `:Decisao` | Agente gera decisão |
| `:temResultado` | `:Decisao` | `xsd:string` | Resultado da decisão |

### SHACL Shapes

| Shape | Target | Descrição |
|-------|--------|-----------|
| `:AgenteCapacidadeTarefaShape` | `:Agente` | Agente que executa tarefa deve ter a capacidade requerida |
| `:TarefaRequerCapacidadeShape` | `:Tarefa` | Tarefa deve requerer pelo menos uma capacidade |
| `:AgenteEstadoShape` | `:Agente` | Agente deve ter estado válido (IDLE, BUSY, ERROR, OFFLINE) |
| `:DelegacaoValidaShape` | `:Agente` | Delegação deve ser para um agente válido |

## Consultas SPARQL Pré-definidas

### Q1: Agentes que podem executar uma tarefa
```sparql
PREFIX : <http://ia-core.org/agent/orchestration#>
SELECT ?agente WHERE {
    ?agente :temCapacidade ?cap .
    ?tarefa :requerCapacidade ?cap .
    ?agente :estadoAtual :IDLE .
}
```

### Q2: Agentes disponíveis (IDLE)
```sparql
PREFIX : <http://ia-core.org/agent/orchestration#>
SELECT ?agente WHERE {
    ?agente :estadoAtual :IDLE .
}
```

### Q3: Ferramentas de um agente
```sparql
PREFIX : <http://ia-core.org/agent/orchestration#>
SELECT ?ferramenta WHERE {
    ?agente :usaFerramenta ?ferramenta .
}
```

### Q4: Tarefas pendentes por prioridade
```sparql
PREFIX : <http://ia-core.org/agent/orchestration#>
SELECT ?tarefa ?prioridade WHERE {
    ?tarefa a :Tarefa ;
            :temPrioridade ?prioridade .
}
ORDER BY ?prioridade
```

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-llm-service` | Novo pacote `com.ia.core.llm.service.agente.ontology.*` (7 classes) |
| `ia-core-harness` | Reuso de ontologia de governança (dados apenas) |
| `ia-core-security-service` | Reuso de infraestrutura OWL (dados apenas) |
| `ia-core-service` | Reuso de serviços de negócio (dados apenas) |

### Recursos
- **Arquivo ontologia**: `ia-core-llm-service/src/main/resources/ontology/agent-orchestration.owl`
- **Pacote Java**: `com.ia.core.llm.service.agente.ontology.*`
- **Named graph**: `urn:ia-core:{tenant}:agent:orchestration`
- **Configuração**: `ia-core.agent.ontology.*`

### Banco de Dados
- **Triple Store**: Named graph `urn:ia-core:{tenant}:agent:orchestration` no Jena TDB existente
- **Nenhuma tabela JPA necessária**

## Referências
- **OWL 2 DL** — Web Ontology Language
- **SHACL** — Shapes Constraint Language (W3C)
- **SPARQL 1.1** — Query Language for RDF
- **PROV-O** — Provenance Ontology (W3C)
- **Jena TDB** — Triple Database for Apache Jena
- **Openllet** — OWL 2 DL Reasoner
- **Alethe** — Orquestração de workers (Codex, Claude, Agy, Kimi)

## Refinamento 2026-12-21 (ontologia)

- **Stack faseado:** Fase 1 usa OWL API + Openllet (já no projeto); Jena TDB, SPARQL e SHACL entram na Fase 2.
- **SHACL é complementar:** a semântica normativa é OWL 2 DL; SHACL valida a ABox.

## Fluxo completo (panorama)

**Entrada:** configuração de agentes/workers (Alethe) + tarefa submetida.
1. **Bootstrap** - `AgentOntologyLoader` carrega `agent-orchestration.owl` no named graph; Openllet materializa a TBox.
2. **ABox de runtime** - agentes, capacidades, ferramentas, prioridades e estados são assertados a partir da configuração.
3. **Submissão** - chega uma `Tarefa` com capacidades requeridas, prioridade e condição.
4. **Match** - `AgentCapabilityMatcher` consulta (SPARQL) agentes com `requerCapacidade ⊑ temCapacidade` e ferramentas disponíveis.
5. **Planejamento** - `TaskPlanner` gera `PlanoExecucao` com `PassoPlano` e `CondicaoPlano`.
6. **Roteamento** - `AgentRouter` escolhe o agente por passo (estado, prioridade, capacidade).
7. **Delegação** - `DelegationRuleEngine` valida `delegarPara` (AGT-003: não OFFLINE).
8. **Transição** - `StateTransitionValidator` valida `IDLE→BUSY→IDLE/ERROR` com SHACL e consistência com o reasoner.
9. **Execução** - worker executa; `Decisao` com resultado é registrada.
10. **Atualização** - ABox recebe novo estado, passo concluído e evento de auditoria.
11. **Falhas** - violação SHACL rejeita a transição; agente vai a `ERROR`; replanejamento.
**Saída:** plano, roteamento por passo e linha do tempo de estados.
**Pontos a fechar:** fonte da ABox (runtime vs config), concorrência na reserva do agente (dois planos pegando o mesmo agente), identidade do agente vinda de Alethe.
