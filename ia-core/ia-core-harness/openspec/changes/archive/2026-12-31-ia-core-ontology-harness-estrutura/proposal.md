# Proposal: Ontologia Estrutural de Harness OWL 2 DL

## Why

### Problema Atual

O harness `ia-core-harness` em `/home/israel/git/ia-core-apps/ia-core/ia-core-harness` é robusto e possui orquestração multiagente via Alethe, OpenSpec, AIUP, Reversa, state.json, config.toml, plan.md, habilidades (skills), personas, scripts de validação e gates de governança. No entanto, **não existe uma padronização de estrutura semântica** que governe todo esse ecossistema como um modelo unificado.

Especificamente, faltam:

- Um modelo OWL 2 DL que defina a **estrutura completa do harness**: personas, skills, fluxos, fases, checkpoints, tasks, scripts, estado, rastreabilidade, blast radius, checkpoints humanos (G-017), confiança por afirmação (G-001), estado físico de artefatos (G-011), traceabilidade de bugs (G-007), TDD (Red→Green→Refactor)
- Uma **fonte de verdade semântica** que conecte aiup (docs/use_cases/, docs/business-rules/, docs/test_cases/), openspec (openspec/changes/), alethe (config global), reversa (reconhecimento → escavação → interpretação), coding-methodology-governance.md, HARNESS.md, state.json
- Validação automática de consistência entre state.json, config.toml, plan.md e a ontologia
- Consultas SPARQL para governança do harness (ex: "quais tasks estão pendentes na fase implementar?", "qual é a classificação de blast radius da change X?", "quais checkpoints estão pendentes?", "qual fluxo a persona Codificador deve seguir?")

### Oportunidade

O projeto já possui infraestrutura OWL madura:

- **OWL API 5.5.1** + **OpenLlet 2.6.5** no pom.xml pai e em `ia-core-llm-service/pom.xml`
- `DefaultOwlService`, `OpenlletReasonerService`, `OwlTool`, `OwlToolType`, `OwlAxiomIterator`, `OwlAxiomToFatoradoMapper` já implementados em `ia-core-llm-service`
- UC-009 (Manter OWL) e UC-010 (Manter Ontologia) já aprovados em `docs/use_cases/`
- Refinamento de 6 changes de ontologia em `docs/reviews/ontology-changes-refinement.md` (2026-12-21)

### Solução: Ontologia Estrutural de Harness OWL 2 DL

Criar `harness-estrutura.owl` com:

1. **Classes estruturais**: Agente, Persona, Worker, Orquestrador, Explorador, ExtratorConhecimento, ValidadorConfianca, AnalistaRequisitos, GeradorOpenSpec, Codificador, CodeReview, Arquiteto, SincronizadorRastreabilidade, Skill, SkillReversa, SkillAIUP, SkillOpenSpec, SkillAlethe, SkillTDD, ClienteAgente, Kilo, Claude, Codex, Junie, Opencode, Regra, RegraNegocio, RegraGovernanca, RegraSeguranca, Fluxo, FluxoDeExecucao, Fase, Checkpoint, Task, Mudanca, ArtefatoAIUP, ArtefatoOpenSpec, Configuracao, Script, ScriptPython, ScriptShell, Estado, Rastreabilidade, ClassificacaoTarefa, ClassificacaoBlastRadius, NivelConfianca, ArtefatoFisico, Bug, FixPlan, CicloTDD, ImpedimentoTecnico
2. **Propriedades objeto**: temAgente, temPersona, temWorker, temSkill, temRegra, temScript, usaClienteAgente, pertenceAoFluxo, estaNaFase, segueFluxo, temFaseSequente, temCheckpoint, geraTask, produzArtefato, dependeDe, versaoDe, referenciaCDU, referenciaRN, referenciaTC, alteraArquivo, validaTC, requerEspecializacao, temNivelConfianca, temEstadoFisico, temClassificacaoBlastRadius, temAprovacaoHumana, requerRegra, implementadaPor, executadaPor, derivadaDe
3. **Propriedades de dados**: temVersao, temTimestamp, temCaminhoArquivo, temNumeroLinha, temDescricao, temStatus, temPrioridade, temProvedor, temModelo, temCategoria, temFaseAtiva, temQuandoUsar, temSchemaVersion, temProtocolo, temTipoScript, temComandoExecucao, temConteudoScript, temTipoCliente, temEndpoint, temModeloDefault
4. **Vocabulários controlados**: FaseFluxo (9 fases), NivelConfianca (CONFIRMED/INFERRED/GAP), ClassificacaoTarefa (baixa/media/alta/critica), ClassificacaoBlastRadius (HARD/SOFT/AUTO), StatusCheckpoint (confirmado/pendente), StatusTask (in_progress/done/bloqueado), CategoriaAgente (implementacao, validacao, orquestracao, analise, teste, configuracao, arquitetura), TipoScript (python, shell, yaml, json)
5. **Axiomas OWL 2 DL**: SubClassOf, EquivalentClasses, ObjectPropertyDomain/Range, HasKey, FunctionalProperty, InverseFunctionalProperty, ReflexiveProperty, IrreflexiveProperty, SymmetricProperty, TransitiveProperty, SameIndividual, DifferentIndividual, ClassAssertion, PropertyAssertion
6. **SHACL shapes** para validação: não pular fases, classificação obrigatória, checkpoint confirmado antes de avançar, task referencia CDU/RN/TC, blast radius classificado antes de implementar, persona tem pelo menos uma skill, regra tem pelo menos um CDU vinculado, persona segue fluxo de execução definido
7. **Indivíduos OWL** populados a partir de state.json, config.toml, plan.md, .agents/agents/*.md (personas), .agents/skills/*/SKILL.md (skills), docs/business-rules/*.md (regras), scripts Python existentes (scripts/*.py)

### Capabilities Novas

| Capability | Descrição |
|------------|-----------|
| `harness/estrutura-semantica` | Modelo OWL 2 DL da estrutura completa do harness |
| `harness/validacao-fluxo` | Validação de transições de fase via reasoner + SHACL |
| `harness/consulta-sparql` | Consultas SPARQL para governança de tasks, checkpoints, blast radius |
| `harness/rastreabilidade-ontologica` | Rastreabilidade CDU/RN/TC ↔ task ↔ código ↔ teste |
| `harness/blast-radius-gate` | Classificação e validação de blast radius antes de implementar |
| `harness/confianca-afirmacao` | Gestão de níveis de confiança (🟢🟡🔴) por afirmação |
| `harness/estado-fisico` | Detecção de estado físico de artefatos docs/ |

## What Changes

### Novos Componentes

| Componente | Responsabilidade |
|------------|------------------|
| `harness_loader.py` | Carrega `harness-estrutura.owl` no reasoner (OpenLlet) via owlready2; popula indivíduos a partir de state.json, config.toml, plan.md, scripts .py, personas .md, skills SKILL.md, regras business-rules |
| `harness_flow_validator.py` | Valida transições de fase e checkpoints via ontologia + SHACL |
| `harness_traceability.py` | Rastreabilidade bidirecional CDU/RN/TC ↔ task ↔ código ↔ teste |
| `harness_blast_radius.py` | Classificação de blast radius (HARD/SOFT/AUTO) registrada na ontologia |
| `harness_confidence.py` | Gestão de níveis de confiança por afirmação (G-001) |
| `harness_physical_state.py` | Detecção de estado físico de artefatos docs/ (G-011) |
| `harness_bug_traceability.py` | Traceabilidade causal de bugs (G-007) com YAML front matter |
| `harness_tdd.py` | Registro de ciclos TDD Red→Green→Refactor por TC |
| `harness_md_generator.py` | Geração de `*.md` das personas a partir da ontologia OWL (D-17); gera arquivo Markdown por persona com nome, skills, scripts e fase ativa |

### Ontologia (`harness-estrutura.owl`)

```turtle
@prefix : <http://ia-core.org/harness/estrutura#> .
@prefix owl: <http://www.w3.org/2002/07/owl#> .
@prefix rdfs: <http://www.w3.org/2000/01/rdf-schema#> .
@prefix xsd: <http://www.w3.org/2001/XMLSchema#> .
@prefix prov: <http://www.w3.org/ns/prov#> .

# Classes estruturais
:Agente a owl:Class .
:Persona a owl:Class .
:Worker a owl:Class .
:Orquestrador a :Persona .
:Explorador a :Persona .
:ExtratorConhecimento a :Persona .
:ValidadorConfianca a :Persona .
:AnalistaRequisitos a :Persona .
:GeradorOpenSpec a :Persona .
:Codificador a :Persona .
:CodeReview a :Persona .
:Arquiteto a :Persona .
:SincronizadorRastreabilidade a :Persona .
:Skill a owl:Class .
:SkillReversa a :Skill .
:SkillAIUP a :Skill .
:SkillOpenSpec a :Skill .
:SkillAlethe a :Skill .
:SkillTDD a :Skill .
:ClienteAgente a owl:Class .
:Kilo a :ClienteAgente .
:Claude a :ClienteAgente .
:Codex a :ClienteAgente .
:Junie a :ClienteAgente .
:Opencode a :ClienteAgente .
:Regra a owl:Class .
:RegraNegocio a :Regra .
:RegraGovernanca a :Regra .
:RegraSeguranca a :Regra .
:Fluxo a owl:Class .
:FluxoDeExecucao a :Fluxo .
:Fase a owl:Class .
:Checkpoint a owl:Class .
:Task a owl:Class .
:Mudanca a owl:Class .
:ArtefatoAIUP a owl:Class .
:ArtefatoOpenSpec a owl:Class .
:Configuracao a owl:Class .
:Script a owl:Class .
:ScriptPython a :Script .
:ScriptShell a :Script .
:Estado a owl:Class .
:Rastreabilidade a owl:Class .
:ClassificacaoTarefa a owl:Class .
:ClassificacaoBlastRadius a owl:Class .
:NivelConfianca a owl:Class .
:ArtefatoFisico a owl:Class .
:Bug a owl:Class .
:FixPlan a owl:Class .
:CicloTDD a owl:Class .
:ImpedimentoTecnico a owl:Class .

# Vocabulário controlado: fases
:FaseFluxo a owl:Class .
:Descricao a :FaseFluxo .
:ExtracaoConhecimento a :FaseFluxo .
:ValidacaoConfianca a :FaseFluxo .
:EspecificarAUP a :FaseFluxo .
:GerarOpenSpec a :FaseFluxo .
:Implementar a :FaseFluxo .
:CodeReview a :FaseFluxo .
:SincronizarRastreabilidade a :FaseFluxo .
:Aprovado a :FaseFluxo .

# Vocabulário controlado: tipos de script
:TipoScript a owl:Class .
:TipoPython a :TipoScript .
:TipoShell a :TipoScript .
:TipoYAML a :TipoScript .
:TipoJSON a :TipoScript .

# Vocabulário controlado: tipo de cliente de agente
:TipoCliente a owl:Class .
:TipoKilo a :TipoCliente .
:TipoClaude a :TipoCliente .
:TipoCodex a :TipoCliente .
:TipoJunie a :TipoCliente .
:TipoOpencode a :TipoCliente .

# Vocabulário controlado: níveis de confiança
:NivelConfianca a owl:Class .
:Confirmed a :NivelConfianca .
:Inferred a :NivelConfianca .
:Gap a :NivelConfianca .

# Vocabulário controlado: classificação de tarefa
:Baixa a :ClassificacaoTarefa .
:Media a :ClassificacaoTarefa .
:Alta a :ClassificacaoTarefa .
:Critica a :ClassificacaoTarefa .

# Vocabulário controlado: blast radius
:Hard a :ClassificacaoBlastRadius .
:Soft a :ClassificacaoBlastRadius .
:Auto a :ClassificacaoBlastRadius .

# Propriedades objeto
:temAgente a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :Agente .
:temPersona a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :Persona .
:temWorker a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :Worker .
:temSkill a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :Skill .
:temRegra a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :Regra .
:temScript a owl:ObjectProperty ; rdfs:domain :Skill ; rdfs:range :Script .
:usaClienteAgente a owl:ObjectProperty ; rdfs:domain :Agente ; rdfs:range :ClienteAgente .
:pertenceAoFluxo a owl:ObjectProperty ; rdfs:domain :Fase ; rdfs:range :Fluxo .
:estaNaFase a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :Fase .
:segueFluxo a owl:ObjectProperty ; rdfs:domain :Persona ; rdfs:range :FluxoDeExecucao .
:temFaseSequente a owl:ObjectProperty ; rdfs:domain :FluxoDeExecucao ; rdfs:range :Fase ; owl:TransitiveProperty .
:temCheckpoint a owl:ObjectProperty ; rdfs:domain :Fase ; rdfs:range :Checkpoint .
:geraTask a owl:ObjectProperty ; rdfs:domain :Mudanca ; rdfs:range :Task .
:produzArtefato a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :ArtefatoOpenSpec .
:dependeDe a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :Task .
:versaoDe a owl:ObjectProperty ; rdfs:domain :ArtefatoOpenSpec ; rdfs:range :ArtefatoOpenSpec .
:referenciaCDU a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :ArtefatoAIUP .
:referenciaRN a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :ArtefatoAIUP .
:referenciaTC a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :ArtefatoAIUP .
:alteraArquivo a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :Configuracao .
:validaTC a owl:ObjectProperty ; rdfs:domain :Configuracao ; rdfs:range :ArtefatoAIUP .
:requerEspecializacao a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :Skill .
:temNivelConfianca a owl:ObjectProperty ; rdfs:domain :Rastreabilidade ; rdfs:range :NivelConfianca .
:temEstadoFisico a owl:ObjectProperty ; rdfs:domain :ArtefatoFisico ; rdfs:range :Estado .
:temClassificacaoBlastRadius a owl:ObjectProperty ; rdfs:domain :Mudanca ; rdfs:range :ClassificacaoBlastRadius .
:temAprovacaoHumana a owl:ObjectProperty ; rdfs:domain :Mudanca ; rdfs:range :FixPlan .
:implementadaPor a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :Agente .
:executadaPor a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :Agente .
:derivadaDe a owl:ObjectProperty ; rdfs:domain :ArtefatoOpenSpec ; rdfs:range :ArtefatoAIUP .

# Propriedades de dados
:temVersao a owl:DatatypeProperty ; rdfs:domain :Mudanca ; rdfs:range xsd:string .
:temTimestamp a owl:DatatypeProperty ; rdfs:domain :Checkpoint ; rdfs:range xsd:dateTime .
:temCaminhoArquivo a owl:DatatypeProperty ; rdfs:domain :Configuracao ; rdfs:range xsd:string .
:temNumeroLinha a owl:DatatypeProperty ; rdfs:domain :Rastreabilidade ; rdfs:range xsd:int .
:temDescricao a owl:DatatypeProperty ; rdfs:domain :Task ; rdfs:range xsd:string .
:temStatus a owl:DatatypeProperty ; rdfs:domain :Task ; rdfs:range xsd:string .
:temPrioridade a owl:DatatypeProperty ; rdfs:domain :Task ; rdfs:range xsd:string .
:temProvedor a owl:DatatypeProperty ; rdfs:domain :Agente ; rdfs:range xsd:string .
:temModelo a owl:DatatypeProperty ; rdfs:domain :Agente ; rdfs:range xsd:string .
:temCategoria a owl:DatatypeProperty ; rdfs:domain :Agente ; rdfs:range xsd:string .
:temFaseAtiva a owl:DatatypeProperty ; rdfs:domain :Agente ; rdfs:range xsd:string .
:temQuandoUsar a owl:DatatypeProperty ; rdfs:domain :Persona ; rdfs:range xsd:string .
:temSchemaVersion a owl:DatatypeProperty ; rdfs:domain :Skill ; rdfs:range xsd:string .
:temProtocolo a owl:DatatypeProperty ; rdfs:domain :Skill ; rdfs:range xsd:string .
:temTipoScript a owl:DatatypeProperty ; rdfs:domain :Script ; rdfs:range xsd:string .
:temComandoExecucao a owl:DatatypeProperty ; rdfs:domain :Script ; rdfs:range xsd:string .
:temConteudoScript a owl:DatatypeProperty ; rdfs:domain :Script ; rdfs:range xsd:string .
:temTipoCliente a owl:DatatypeProperty ; rdfs:domain :ClienteAgente ; rdfs:range xsd:string .
:temEndpoint a owl:DatatypeProperty ; rdfs:domain :ClienteAgente ; rdfs:range xsd:string .
:temModeloDefault a owl:DatatypeProperty ; rdfs:domain :ClienteAgente ; rdfs:range xsd:string .

# Axiomas: funcionalidade e inversa
:versaoDe a owl:InverseFunctionalProperty .
:alteraArquivo a owl:FunctionalProperty .
:temFaseSequente a owl:TransitiveProperty .

# Indivíduos de exemplo (populados a partir do state.json atual)
:estadoAtual a :Estado ;
    :temDescricao "code_review"^^xsd:string .

:checkpointG017 a :Checkpoint ;
    :temStatus "pendente"^^xsd:string ;
    :temTimestamp "2026-12-31T12:00:00Z"^^xsd:dateTime .

# Exemplo de fluxo de execução para persona Codificador
:fluxoCodificador a :FluxoDeExecucao ;
    :temFaseSequente :Descricao ;
    :temFaseSequente :ExtracaoConhecimento ;
    :temFaseSequente :ValidacaoConfianca ;
    :temFaseSequente :EspecificarAUP ;
    :temFaseSequente :GerarOpenSpec ;
    :temFaseSequente :Implementar ;
    :temFaseSequente :CodeReview ;
    :temFaseSequente :SincronizarRastreabilidade ;
    :temFaseSequente :Aprovado .

# Exemplo de script Python associado a skill
:scriptHarnessLoader a :ScriptPython ;
    :temTipoScript "python"^^xsd:string ;
    :temComandoExecucao "python3 src/main/python/owl/harness_estrutura/harness_loader.py"^^xsd:string ;
    :temCaminhoArquivo "src/main/python/owl/harness_estrutura/harness_loader.py"^^xsd:string .

# SHACL Shapes (validação declarativa)
:NoSkipFaseShape a sh:NodeShape ;
    sh:targetClass :Fase ;
    sh:rule [
        sh:condition [ sh:path :pertenceAoFluxo ; sh:minCount 1 ] ;
        sh:not [ sh:path [:inversePath :estaNaFase] ; sh:hasValue :this ] ;
    ] .

:ClassificacaoObrigatoriaShape a sh:NodeShape ;
    sh:targetClass :Task ;
    sh:property [
        sh:path :temClassificacaoBlastRadius ;
        sh:minCount 1 ;
        sh:message "Task deve ter classificação de blast radius antes de implementar" ;
    ] .

:CheckpointConfirmadoShape a sh:NodeShape ;
    sh:targetClass :Checkpoint ;
    sh:property [
        sh:path :temStatus ;
        sh:hasValue "confirmado"^^xsd:string ;
        sh:message "Checkpoint deve ser confirmado antes de avançar de fase" ;
    ] .

:TaskReferenciaAIUPShape a sh:NodeShape ;
    sh:targetClass :Task ;
    sh:property [
        sh:path :referenciaCDU ;
        sh:minCount 1 ;
        sh:message "Task deve referenciar pelo menos um CDU AIUP" ;
    ] .

:PersonaSegueFluxoShape a sh:NodeShape ;
    sh:targetClass :Persona ;
    sh:property [
        sh:path :segueFluxo ;
        sh:minCount 1 ;
        sh:message "Persona deve seguir pelo menos um FluxoDeExecucao" ;
    ] .

:SkillTemScriptShape a sh:NodeShape ;
    sh:targetClass :Skill ;
    sh:property [
        sh:path :temScript ;
        sh:minCount 1 ;
        sh:message "Skill deve ter pelo menos um Script associado" ;
    ] .

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-harness` | Nova ontologia `harness-estrutura.owl`, validação de fluxo, rastreabilidade, blast radius, confiança, estado físico, bugs, TDD, scripts como indivíduos, fluxos de execução por persona |
| `ia-core-llm-service` | Reuso de infraestrutura OWL/Jena existente (sem alterações) |
| `ia-core-service` | Nenhum pacote Java; scripts Python em `src/main/python/owl/harness_estrutura/` |

### Banco de Dados / Triple Store
- **Named graph**: `urn:ia-core:harness:estrutura`
- **Nenhuma tabela JPA necessária** (estrutura é ontológica)
- Indivíduos populados a partir de state.json, config.toml, plan.md, scripts .py

### Migração
- Script inicial: carga de indivíduos a partir de state.json (fase_atual, checkpoints, change_tracking)
- Script de validação: SHACL no build (opcional via flag)
- Script de sincronização: state.json ↔ ontologia

## Referências
- **OWL 2 DL** — Web Ontology Language (W3C)
- **SHACL** — Shapes Constraint Language (W3C)
- **SPARQL 1.1** — Query Language for RDF
- **PROV-O** — Provenance Ontology (W3C)
- **Openllet** — OWL 2 DL Reasoner
- **.agents/rules/coding-methodology-governance.md** — Gate obrigatório de engenharia
- **.agents/HARNESS.md** — Inventário do harness
- **config.toml** — Configuração de extração e roteamento
- **state.json** — Estado persistente do harness

## Stack Python para Ontologia (Padrão: owlready2)

| Item | Decisão | Justificativa |
|------|---------|---------------|
| Biblioteca Python para OWL | **owlready2** | Suporte a OWL 2 DL (parsing, edição, navegação de classes/propriedades/indivíduos), serialização Turtle/RDF/XML, consultas SPARQL, integração com tabelas SQL para persistência. |
| Reasoner OWL 2 DL via Python | **OpenLlet embarcado via JPype/JEP** | Reusa a infraestrutura Java já existente em `ia-core-llm-service` (OWLAPI 5.5.1 + OpenLlet 2.6.5). Consultas SPARQL executadas em memória, sem servidor externo (não é necessário Stardog/GraphDB/Jena TDB na Fase 1). |
| rdflib | Parcial (apenas RDF/SPARQL) | Não usado como reasoner OWL 2 DL; pode ser usado para leitura/gravação de grafos RDF complementar. |
| owlrl | Parcial (OWL 2 RL apenas) | Não cobre OWL 2 DL completo; não atende ao requisito de raciocínio pleno. |


## Consistência da Ontologia (Obrigatória)

A ontologia `harness-estrutura.owl` DEVE ser **consistente** e **sem classes insatisfatíveis** (unsatisfiable classes). Isso significa:

- Nenhuma classe pode ser equivalente a `owl:Nothing` (classe vazia/inconsistente).
- O reasoner (OpenLlet) deve detectar e reportar qualquer inconsistência ao carregar a ontologia.
- Todas as restrições (SHACL shapes) devem ser satisfeitas pelos indivíduos modelados.
- Axiomas de subclasse não podem criar contradições (ex: `A ⊑ B` e `A ⊑ ¬B` simultaneamente).
- Propriedades funcionais não podem ter múltiplos valores para o mesmo indivíduo.
- O carregamento da ontologia no reasoner deve retornar `consistent: true` sem erros.

**Critério de aceitação:** `sync_reasoner(world, infer_property_values=True)` executa sem exceção e `onto.is_consistent()` retorna `True` (ou equivalente no OpenLlet).

## Artefatos do Harness: Simplificados, Melhorados ou Excluídos

### Simplificado na ontologia (evitar duplicação de dados)

| Artefato atual | O que a ontologia absorve | Simplificação |
|----------------|--------------------------|---------------|
| `state.json` seções `change_tracking`, `checkpoints`, `blast_radius_gates`, `confianca_por_afirmacao`, `stagio_fisico`, `bugs`, `provider_por_tarefa`, `aprovacao_code_review` | Indivíduos OWL: `Mudanca`, `Task`, `Checkpoint`, `ClassificacaoBlastRadius`, `Afirmacao`/`NivelConfianca`, `ArtefatoFisico`, `Bug`/`FixPlan`, `CicloTDD`, `ProviderPorTarefa`, `AprovacaoCodeReview` | state.json permanece como fonte de persistência; a ontologia é a camada semântica consultada via SPARQL. Menos campos JSON espalhados. |
| `config.toml` seções `[personas]`, `[fluxo]`, `[roteamento]`, `[validacao]`, `[paths]` | Indivíduos OWL: `Persona`, `Skill`, `FaseFluxo`, `ClassificacaoTarefa`, `ArtefatoOpenSpec` | config.toml mantém config operacional; a ontologia modela o semântico das personas, fases e roteamento. |
| `plan.md` | Indivíduos OWL: `Mudanca`, `Fase`, cronograma, riscos | plan.md vira indivíduo `Mudanca` com `temVersao`, `temDescricao`, `temStatus`. |
| Scripts Python em `scripts/*.py` e `src/main/python/owl/harness_estrutura/` | Indivíduos OWL: `Script`, `ScriptPython`, `ScriptShell` com `temTipoScript`, `temComandoExecucao`, `temConteudoScript` | Scripts são indivíduos OWL vinculados a skills via `temScript` |
| Matrizes `rastreabilidade/spec-impact-matrix.md`, `rastreabilidade/code-spec-matrix.md` | Consultas SPARQL sobre `referenciaCDU`, `referenciaRN`, `referenciaTC`, `alteraArquivo`, `validaTC` | As matrizes são geradas por consulta, não mantidas à mão. |

### Melhorado (substituir validação procedural por ontológica + SHACL)

| Script atual | Melhoria com ontologia |
|--------------|------------------------|
| `scripts/blast_radius.py` | `ClassificacaoBlastRadius` na ontologia + SHACL `ClassificacaoObrigatoriaShape`; classificação via `harness_blast_radius.py` |
| `scripts/validate_change_readiness.py` | Validação integrada na ontologia (SHACL shapes + reasoner); menos regras procedural em Python |
| `scripts/validate_confidence_levels.py` | `NivelConfianca` (CONFIRMED/INFERRED/GAP) como indivíduos OWL com `temNivelConfianca`; relatório via SPARQL |
| `scripts/detect_estado_fisico.py` | `ArtefatoFisico` + `temEstadoFisico` na ontologia; detecção via `harness_physical_state.py` |
| `scripts/validate-rastreabilidade.py` | `Rastreabilidade` com propriedades `referenciaCDU/RN/TC`, `alteraArquivo`, `validaTC`; verificação via SPARQL |
| `scripts/closed_loop_tdd.py` | `CicloTDD` (Red/Green/Refactor) como indivíduo OWL vinculado ao `TesteExecutavel` |

### Excluído / marcado como legado (após validação e consentimento)

| Artefato | Motivo | Condição de exclusão |
|----------|--------|---------------------|
| `status.json` | Redundante com `state.json`; referenciado em `config.toml` mas sem uso claro | Verificar se ainda é usado antes de excluir |
| Matrizes `.md` de rastreabilidade (`spec-impact-matrix.md`, `code-spec-matrix.md`) | Geradas por consulta SPARQL sob demanda | Manter até validar que consultas SPARQL cobrem 100% dos casos |
| Scripts Python de validação procedural | Reescritos para consultar ontologia via SPARQL + OpenLlet embarcado | Manter como scripts principais, sem serviços Java |

### Não excluir (manter como fonte de persistência)

- **`state.json`** — permanece como fonte de estado persistente (a ontologia lê dele, não substitui).
- **`config.toml`** — permanece como configuração operacional do harness.
- **`plan.md`** — permanece como documento de plano (virará indivíduo OWL).