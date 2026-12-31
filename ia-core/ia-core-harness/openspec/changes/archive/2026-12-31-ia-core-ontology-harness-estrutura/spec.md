# Spec: Ontologia Estrutural de Harness OWL 2 DL

## Resumo Executivo

Cria `harness-estrutura.owl` com modelo semântico OWL 2 DL que governe toda a estrutura do harness ia-core-harness: personas, skills, fluxos, fases, checkpoints, tasks, estado, rastreabilidade, blast radius, checkpoints humanos (G-017), confiança por afirmação (G-001), estado físico de artefatos (G-011), traceabilidade de bugs (G-007), TDD (Red→Green→Refactor). Serve como fonte de verdade semântica conectando aiup, openspec, alethe e reversa.

## Escopo

### Incluído

- Ontologia `harness-estrutura.owl` com classes estruturais: Persona, Skill, Fluxo, Fase, Checkpoint, Task, Mudanca, ArtefatoAIUP, ArtefatoOpenSpec, Configuracao, Estado, Rastreabilidade, ClassificacaoTarefa, ClassificacaoBlastRadius, NivelConfianca, ArtefatoFisico, Bug, FixPlan, CicloTDD, ImpedimentoTecnico
- Propriedades objeto: temPersona, temSkill, pertenceAoFluxo, estaNaFase, temCheckpoint, geraTask, produzArtefato, dependeDe, versaoDe, referenciaCDU, referenciaRN, referenciaTC, alteraArquivo, validaTC, requerEspecializacao, temNivelConfianca, temEstadoFisico, temClassificacaoBlastRadius, temAprovacaoHumana
- Propriedades de dados: temVersao, temTimestamp, temCaminhoArquivo, temNumeroLinha, temDescricao, temStatus, temPrioridade
- Vocabulários controlados: FaseFluxo (9 fases), NivelConfianca (CONFIRMED/INFERRED/GAP), ClassificacaoTarefa (baixa/media/alta/critica), ClassificacaoBlastRadius (HARD/SOFT/AUTO), StatusCheckpoint (confirmado/pendente), StatusTask (in_progress/done/bloqueado)
- Axiomas OWL 2 DL: SubClassOf, EquivalentClasses, ObjectPropertyDomain/Range, HasKey, FunctionalProperty, InverseFunctionalProperty, ReflexiveProperty, IrreflexiveProperty, SymmetricProperty, TransitiveProperty, SameIndividual, DifferentIndividual, ClassAssertion, PropertyAssertion
- SHACL shapes: NoSkipFase, ClassificacaoObrigatoria, CheckpointConfirmado, TaskReferenciaAIUP
- Indivíduos populados a partir de state.json, config.toml, plan.md
- Consultas SPARQL pré-definidas para governança do harness

### Não Incluído

- Interface visual de governança do harness
- Substituir state.json ou config.toml (eles permanecem como fonte de persistência; a ontologia é a camada semântica)
- Validação automática no build Maven (opcional via flag)

## Arquitetura

```
state.json / config.toml / plan.md
    │
    ▼
HarnessStructureOntologyLoader → carrega harness-estrutura.owl no OpenLlet
    │
    ▼
HarnessFlowValidator → valida transições de fase e checkpoints (SHACL + reasoner)
    │
    ▼
HarnessTraceabilityService → rastreabilidade CDU/RN/TC ↔ task ↔ código ↔ teste
    │
    ▼
HarnessBlastRadiusService → classificação HARD/SOFT/AUTO registrada na ontologia
    │
    ▼
HarnessConfidenceService → níveis de confiança 🟢🟡🔴 por afirmação (G-001)
    │
    ▼
HarnessPhysicalStateService → detecção estado físico de artefatos docs/ (G-011)
    │
    ▼
HarnessBugTraceabilityService → traceabilidade causal de bugs (G-007)
    │
    ▼
HarnessTDDService → registro ciclos TDD Red→Green→Refactor por TC
    │
    ▼
Consultas SPARQL → governança do harness (tasks, checkpoints, blast radius)
```

## Regras de Negócio

| ID | Descrição |
|----|-----------|
| HARNESS-OWL-001 | Ontologia de estrutura obrigatória com classes, propriedades e axiomas OWL 2 DL |
| HARNESS-OWL-002 | Fluxo de extração modelado na ontologia; transições validadas por reasoner + SHACL |
| HARNESS-OWL-003 | Checkpoint de confirmação humana (G-017) modelado; apenas `CONTINUE` explícito avança |
| HARNESS-OWL-004 | Rastreabilidade bidirecional CDU/RN/TC ↔ task ↔ código ↔ teste |
| HARNESS-OWL-005 | Classificação de blast radius (HARD/SOFT/AUTO) antes de implementar; HARD requer aprovação humana |
| HARNESS-OWL-006 | Delegação via Alethe global; classificação obrigatória; workers não fazem commit |
| HARNESS-OWL-007 | Confiança por afirmação (G-001): 100% das afirmações classificadas 🟢🟡🔴 |
| HARNESS-OWL-008 | Estado físico de artefatos (G-011): detecção baseada em existência de arquivos docs/ |
| HARNESS-OWL-009 | Traceabilidade causal de bugs (G-007): YAML front matter, fix plan aprovado, DONE.md lock |
| HARNESS-OWL-010 | TDD Red→Green→Refactor com ontologia registrando qual TC é validado por qual teste |

## Componentes

| Componente | Responsabilidade |
|------------|------------------|
| `HarnessStructureOntologyLoader` | Carrega `harness-estrutura.owl` no reasoner (OpenLlet) na inicialização |
| `HarnessFlowValidator` | Valida transições de fase e checkpoints via ontologia + SHACL |
| `HarnessTraceabilityService` | Rastreabilidade bidirecional CDU/RN/TC ↔ task ↔ código ↔ teste |
| `HarnessBlastRadiusService` | Classificação de blast radius (HARD/SOFT/AUTO) registrada na ontologia |
| `HarnessConfidenceService` | Gestão de níveis de confiança por afirmação (G-001) |
| `HarnessPhysicalStateService` | Detecção de estado físico de artefatos docs/ (G-011) |
| `HarnessBugTraceabilityService` | Traceabilidade causal de bugs (G-007) com YAML front matter |
| `HarnessTDDService` | Registro de ciclos TDD Red→Green→Refactor por TC |
| `HarnessStructureConfig` | Configuração Spring Boot (`ia-core.harness.estrutura.*`) |

## Dependências

### Java (Fase 1 - já no projeto)
- OWL API 5.5.1
- OpenLlet 2.6.5
- SHACL (Fase 2 - não é dependência atual; requer aprovação se adicionar Jena)
- SPARQL 1.1 (via OWL API/OpenLlet)

### Python (padrão da change)
- **owlready2** — biblioteca Python para OWL 2 DL (parsing, edição, navegação de classes/propriedades/indivíduos, serialização Turtle/RDF/XML, consultas SPARQL)
- **JPype / JEP** — ponte Python-Java para reusar OpenLlet via OWLAPI existente em `ia-core-llm-service` (sem duplicar reasoner)

## Recursos

- **Arquivo ontologia**: `ia-core-service/src/main/resources/ontology/harness-estrutura.owl`
- **Pacote Java**: `com.ia.core.service.harness.estrutura.*`
- **Pacote Python**: `src/main/python/owl/harness_estrutura/` (scripts owlready2 para validação e consulta)
- **Named graph**: `urn:ia-core:harness:estrutura`
- **Configuração**: `ia-core.harness.estrutura.*`

## Artefatos do Harness: Simplificados, Melhorados ou Excluídos

### Simplificado na ontologia (evitar duplicação de dados)

| Artefato atual | O que a ontologia absorve | Simplificação |
|----------------|--------------------------|---------------|
| `state.json` seções `change_tracking`, `checkpoints`, `blast_radius_gates`, `confianca_por_afirmacao`, `stagio_fisico`, `bugs`, `provider_por_tarefa`, `aprovacao_code_review` | Indivíduos OWL: `Mudanca`, `Task`, `Checkpoint`, `ClassificacaoBlastRadius`, `Afirmacao`/`NivelConfianca`, `ArtefatoFisico`, `Bug`/`FixPlan`, `CicloTDD`, `ProviderPorTarefa`, `AprovacaoCodeReview` | state.json permanece como fonte de persistência; a ontologia é a camada semântica consultada via SPARQL. |
| `config.toml` seções `[personas]`, `[fluxo]`, `[roteamento]`, `[validacao]`, `[paths]` | Indivíduos OWL: `Persona`, `Skill`, `FaseFluxo`, `ClassificacaoTarefa`, `ArtefatoOpenSpec` | config.toml mantém config operacional; a ontologia modela o semântico. |
| `plan.md` | Indivíduos OWL: `Mudanca`, `Fase`, cronograma, riscos | plan.md vira indivíduo `Mudanca`. |
| Matrizes `rastreabilidade/spec-impact-matrix.md`, `rastreabilidade/code-spec-matrix.md` | Consultas SPARQL sobre `referenciaCDU`, `referenciaRN`, `referenciaTC`, `alteraArquivo`, `validaTC` | Geradas por consulta, não mantidas à mão. |

### Melhorado (substituir validação procedural por ontológica + SHACL)

| Script atual | Melhoria com ontologia |
|--------------|------------------------|
| `scripts/blast_radius.py` | `ClassificacaoBlastRadius` na ontologia + SHACL `ClassificacaoObrigatoriaShape`; via `HarnessBlastRadiusService` |
| `scripts/validate_change_readiness.py` | Validação integrada na ontologia (SHACL + reasoner) |
| `scripts/validate_confidence_levels.py` | `NivelConfianca` como indivíduos OWL com `temNivelConfianca`; relatório via SPARQL |
| `scripts/detect_estado_fisico.py` | `ArtefatoFisico` + `temEstadoFisico`; via `HarnessPhysicalStateService` |
| `scripts/validate-rastreabilidade.py` | `Rastreabilidade` com `referenciaCDU/RN/TC`, `alteraArquivo`, `validaTC`; via SPARQL |
| `scripts/closed_loop_tdd.py` | `CicloTDD` como indivíduo OWL vinculado ao `TesteExecutavel` |

### Excluído / legado (após validação e consentimento)

| Artefato | Motivo |
|----------|--------|
| `status.json` | Redundante com `state.json` |
| Matrizes `.md` de rastreabilidade | Geradas por SPARQL sob demanda |
| Scripts Python de validação procedural | Substituídos por serviços Java + SHACL |

### Não excluir (fonte de persistência)

- `state.json` — fonte de estado persistente (ontologia lê dele, não substitui)
- `config.toml` — configuração operacional do harness
- `plan.md` — documento de plano

## Referências


- **OWL 2 DL** — Web Ontology Language (W3C)
- **SHACL** — Shapes Constraint Language (W3C)
- **SPARQL 1.1** — Query Language for RDF
- **Openllet** — OWL 2 DL Reasoner
- **.agents/rules/coding-methodology-governance.md** — Gate obrigatório de engenharia (Reversa → AIUP → OpenSpec → Alethe)
- **.agents/HARNESS.md** — Inventário do harness
- **.agents/alethe-worker-config.json** — Worker specializations e roteamento Alethe
- **config.toml** — Configuração de extração, roteamento, fluxo, validação
- **state.json** — Estado persistente do harness (fase_atual, checkpoints, change_tracking, confianca_por_afirmacao, blast_radius_gates)
- **plan.md** — Plano de exploração e extração
- **docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md** — CDU
- **docs/business-rules/RN-HARNESS-OWL-001 a 010** — Regras de negócio
- **docs/test_cases/TC-HARNESS-OWL-001 a 010** — Casos de teste

## Notas de Refinamento

- **Stack faseado:** Fase 1 usa OWL API + OpenLlet (já no projeto). Jena TDB, SPARQL nativo e SHACL entram na Fase 2, exigindo aprovação de dependência (AGENTS.md "Ask first").
- **Módulo Java:** `ia-core-harness` não tem `src/`; código e recursos da ontologia ficam em `ia-core-service`.
- **Sincronização:** state.json é a fonte de persistência; a ontologia é a camada semântica derivada. Sincronização bidirecional via scripts.
- **Axiomas:** Todos os 24 tipos de axioma de `OwlToolType` são suportados pela ontologia estrutural.