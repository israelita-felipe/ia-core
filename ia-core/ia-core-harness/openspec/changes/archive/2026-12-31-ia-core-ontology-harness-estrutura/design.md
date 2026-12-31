# Design: Ontologia Estrutural de Harness OWL 2 DL

## Context (Estado Atual)

| Componente | Estado |
|------------|--------|
| **Harness ia-core-harness** | Robusto, orquestração multiagente via Alethe, OpenSpec, AIUP, Reversa, state.json, config.toml, plan.md |
| **Estrutura semântica** | Não existe modelo OWL unificado; estrutura implícita em scripts e JSON |
| **Infraestrutura OWL** | OWL API 5.5.1 + OpenLlet 2.6.5 em `ia-core-llm-service` (DefaultOwlService, OwlTool, OwlToolType) |
| **UC-009 / UC-010** | Aprovados em docs/use_cases/ (Manter OWL / Manter Ontologia) |
| **Refinamento 2026-12-21** | 6 changes de ontologia revisadas em docs/reviews/ontology-changes-refinement.md |
| **state.json** | Fase atual: code_review; 28 tasks concluídas; checkpoints registrados; change_tracking com blast_radius_gates |
| **config.toml** | Fluxo de 9 fases, roteamento Alethe, classificação obrigatória, dry-run, workers não commitem |
| **Stack Python para OWL** | Não definido (pendente de decisão) |

## Goals / Non-Goals

**Goals:**
1. Ontologia `harness-estrutura.owl` OWL 2 DL com modelo semântico completo do harness
2. Classes para personas, skills, fluxos, fases, checkpoints, tasks, mudanças, artefatos AIUP/OpenSpec, configuração, estado, rastreabilidade
3. Propriedades objeto e de dados para relacionar toda a estrutura
4. Vocabulários controlados para fases, níveis de confiança, classificação de tarefa, blast radius
5. Axiomas OWL 2 DL (SubClassOf, FunctionalProperty, InverseFunctionalProperty, etc.)
6. SHACL shapes para validação declarativa (não pular fases, classificação obrigatória, checkpoint confirmado, task referencia AIUP)
7. Indivíduos populados a partir de state.json, config.toml, plan.md
8. Serviços de validação: fluxo, rastreabilidade, blast radius, confiança, estado físico, bugs, TDD
9. Consultas SPARQL pré-definidas para governança do harness

**Non-Goals:**
- Substituir state.json ou config.toml (permanecem como persistência; ontologia é camada semântica)
- Interface visual de governança
- Jena TDB, SPARQL nativo, SHACL engine (Fase 2, requer aprovação de dependência)
- Substituir Maven para resolução de dependências

## Decisions

### D-01: URI Base da Ontologia
**Decisão:** `http://ia-core.org/harness/estrutura#`
**Justificativa:** Segue o padrão estabelecido por `http://ia-core.org/harness/governance#` na change `ia-core-ontology-harness-governance`.

### D-02: Named Graph de Estrutura
**Decisão:** `urn:ia-core:harness:estrutura`
**Justificativa:** Isola dados de estrutura dos dados de governança e auditoria no mesmo triple store.

### D-03: Indivíduos Populados a partir de state.json
**Decisão:** Cada entidade em state.json (fase_atual, checkpoints, change_tracking, confianca_por_afirmacao, blast_radius_gates) vira indivíduo OWL.
**Justificativa:** Permite consultas SPARQL sobre o estado real do harness.

### D-04: SHACL para Validação de Fluxo
**Decisão:** Usar SHACL shapes + OpenLlet reasoner para validar:
- Não pular fases no fluxo de extração
- Classificação de blast radius obrigatória antes de implementar
- Checkpoint confirmado antes de avançar de fase
- Task referencia pelo menos um CDU AIUP

**Justificativa:** Validação declarativa, reusa infraestrutura OWL existente.

### D-05: Módulo Java
**Decisão:** Código e recursos ficam em `ia-core-service` (pacote `com.ia.core.service.harness.estrutura.*`), pois `ia-core-harness` não tem `src/`.
**Justificativa:** `ia-core-harness` é um módulo pom sem código Java; `ia-core-service` é o destino natural para serviços de governança.

### D-06: Stack Faseado
**Decisão:** Fase 1: OWL API + OpenLlet (já no projeto). Fase 2: Jena TDB + SHACL (requer aprovação).
**Justificativa:** Não adicionar dependências sem aprovação (AGENTS.md "Ask first").

### D-07: Axiomas Suportados
**Decisão:** A ontologia suporta todos os 24 tipos de axioma de `OwlToolType` (SubClassOf, EquivalentClasses, ObjectPropertyDomain/Range, HasKey, ClassAssertion, PropertyAssertion, etc.).
**Justificativa:** Alinha com a ferramenta genérica `OwlTool` já implementada.

### D-08: Biblioteca Python para OWL 2 DL
**Decisão:** Usar **owlready2** como biblioteca Python padrão para manipulação de OWL 2 DL.
**Justificativa:** Suporte completo a OWL 2 DL (parsing, edição, navegação de classes/propriedades/indivíduos), serialização Turtle/RDF/XML, consultas SPARQL, e integração com tabelas SQL para persistência. É a lib Python mais madura para OWL 2 DL.

### D-09: Reasoner OWL 2 DL via Python
**Decisão:** Reusar **OpenLlet via JPype/JEP** a partir da infraestrutura Java existente em `ia-core-llm-service` (OWLAPI 5.5.1 + OpenLlet 2.6.5). Não adicionar reasoner duplicado em Python puro.
**Justificativa:** Evita duplicação de reasoner; mantém consistência de raciocínio entre Java e Python; OpenLlet já é uma dependência do projeto.

### D-10: Pacote Python
**Decisão:** Scripts Python para validação e consulta ficam em `src/main/python/owl/harness_estrutura/`.
**Justificativa:** Separa código Python do código Java; segue convenção de pacotes por domínio.

### D-11: state.json permanece como fonte de persistência
**Decisão:** A ontologia lê state.json; não o substitui. Indivíduos OWL são gerados a partir das seções `change_tracking`, `checkpoints`, `blast_radius_gates`, `confianca_por_afirmacao`, `stagio_fisico`, `bugs`.
**Justificativa:** state.json é a fonte de verdade operacional; a ontologia é a camada semântica derivada.

### D-12: Matrizes de rastreabilidade geradas por SPARQL
**Decisão:** `spec-impact-matrix.md` e `code-spec-matrix.md` são geradas por consultas SPARQL sob demanda, não mantidas como arquivos manuais.
**Justificativa:** Elimina duplicação; a ontologia é a fonte de verdade da rastreabilidade.

### D-13: Scripts Python de validação procedural enxugados
**Decisão:** `scripts/blast_radius.py`, `scripts/validate_change_readiness.py`, `scripts/validate_confidence_levels.py`, `scripts/detect_estado_fisico.py`, `scripts/validate-rastreabilidade.py`, `scripts/closed_loop_tdd.py` são substituídos por serviços Java + SHACL; mantidos como fallback até migração completa.
**Justificativa:** Validação declarativa via SHACL é mais robusta e rastreável que scripts Python procedurais.

### D-14: `status.json` marcado como legado
**Decisão:** Redundante com `state.json`; candidato a exclusão após validação de que não há uso ativo.
**Justificativa:** Reduz superfície de manutenção.

### D-15: Artefatos do Harness Simplificados / Melhorados / Excluídos

| Categoria | Artefato | Ação | Detalhe |
|-----------|----------|------|---------|
| Simplificado | `state.json` (seções change_tracking, checkpoints, blast_radius_gates, confianca_por_afirmacao, stagio_fisico, bugs) | Absorvido na ontologia | Indivíduos OWL: `Mudanca`, `Task`, `Checkpoint`, `ClassificacaoBlastRadius`, `NivelConfianca`, `ArtefatoFisico`, `Bug` |
| Simplificado | `config.toml` (seções personas, fluxo, roteamento, validacao, paths) | Absorvido na ontologia | Indivíduos OWL: `Persona`, `Skill`, `FaseFluxo`, `ClassificacaoTarefa` |
| Simplificado | `plan.md` | Absorvido na ontologia | Indivíduo `Mudanca` com temVersao, temDescricao, temStatus |
| Simplificado | Matrizes rastreabilidade (spec-impact-matrix.md, code-spec-matrix.md) | Geradas por SPARQL | Consultas sobre referenciaCDU/RN/TC, alteraArquivo, validaTC |
| Melhorado | `scripts/blast_radius.py` | Via serviço Java + SHACL | `HarnessBlastRadiusService` |
| Melhorado | `scripts/validate_change_readiness.py` | Via ontologia + reasoner | Validação declarativa |
| Melhorado | `scripts/validate_confidence_levels.py` | Via `NivelConfianca` indivíduos | Relatório via SPARQL |
| Melhorado | `scripts/detect_estado_fisico.py` | Via `ArtefatoFisico` | `HarnessPhysicalStateService` |
| Melhorado | `scripts/validate-rastreabilidade.py` | Via SPARQL | `HarnessTraceabilityService` |
| Melhorado | `scripts/closed_loop_tdd.py` | Via `CicloTDD` indivíduo | `HarnessTDDService` |
| Excluído (legado) | `status.json` | Candidato a exclusão | Redundante com state.json |

### D-16: OWL como Fonte Canônica de Personas e Agentes
**Decisão:** Personas, skills, fluxos, fases, checkpoints e agentes são modelados exclusivamente em OWL 2 DL (`harness-estrutura.owl`) como fonte canônica. Arquivos `*.md` de personas são gerados a partir do OWL na instalação/atualização do harness, não editados manualmente.
**Justificativa:** Elimina drift entre definição semântica e documentação; permite validação por reasoner (ex: persona sem skill, fase sem checkpoint, task sem classificação de blast radius); consultas SPARQL respondem "qual persona deve executar T-001?", "qual é o próximo checkpoint?".

### D-17: Geração de `*.md` a partir do OWL na Instalação
**Decisão:** Um script (Python com owlready2 ou Java com OWLAPI) lê `harness-estrutura.owl` e gera os `*.md` das personas para consumo por ferramentas que esperam Markdown (configuração de agentes LLM, prompts de sistema). O OWL é a fonte de verdade; os MDs são artefatos derivados.
**Justificativa:** Preserva compatibilidade com o ecossistema atual (AGENTS.md, HARNESS.md, config.toml que referenciam personas em MD) enquanto ganha benefícios de validação semântica.

### D-18: Consultas SPARQL com Reasoner Embarcado (Sem Servidor Externo)
**Decisão:** Consultas SPARQL são executadas com **OpenLlet embarcado** (OWLAPI 5.5.1 + OpenLlet 2.6.5) em memória, sem servidor externo (Stardog/GraphDB/Jena TDB remoto). Fase 1 não requer servidor triple store.
**Justificativa:** OpenLlet suporta consultas SPARQL sobre ontologia carregada em memória; não há necessidade de infraestrutura separada para consultas online de governança do harness. Jena TDB entra apenas na Fase 2, se houver necessidade de persistência de triplos em disco.

## Componentes: Scripts Python com OpenLlet Embarcado

Não há serviços Java nesta change. Toda a lógica de validação, população, consulta e governança é executada por scripts Python utilizando **owlready2** com **OpenLlet embarcado** (via OWLAPI 5.5.1 + OpenLlet 2.6.5 já existentes no projeto), sem servidor triple store externo.

Os scripts residem em `src/main/python/owl/harness_estrutura/`.

| Script | Responsabilidade | Conexão com Ontologia | SPARQL |
|--------|-----------------|----------------------|--------|
| `harness_loader.py` | Carrega `harness-estrutura.owl` para OpenLlet; popula indivíduos a partir de `state.json`, `config.toml`, `plan.md` | Lê TBox completa; escreve indivíduos `:Mudanca`, `:Task`, `:Checkpoint`, `:Persona`, `:Skill`, `:FaseFluxo`, `:ArtefatoOpenSpec` | Nenhuma (carregamento apenas) |
| `harness_flow_validator.py` | Valida transições de fase (9 fases); detecta pulo de fases; valida checkpoint G-017 (`CONTINUE` explícito) | Lê `:Fase`, `:Checkpoint`, `:Task` com `:estaNaFase`, `:temCheckpoint`, `:temStatus`; escreve violações como `:ImpedimentoTecnico` | — |
| `harness_traceability.py` | Rastreabilidade CDU/RN/TC ↔ task ↔ código ↔ teste; gera matrizes via SPARQL | Lê `:Task`, `:ArtefatoAIUP` com `:referenciaCDU`, `:referenciaRN`, `:referenciaTC`; escreve `:Rastreabilidade` com `:temNivelConfianca` | Q5 |
| `harness_blast_radius.py` | Classifica HARD/SOFT/AUTO; registra em `state.json.change_tracking.<change>.blast_radius_gates` | Lê indivíduos `:Mudanca`; escreve `:ClassificacaoBlastRadius` via `:temClassificacaoBlastRadius`; escreve `:FixPlan` via `:temAprovacaoHumana` | Q3 |
| `harness_confidence.py` | Gerencia níveis 🟢🟡🔴 por afirmação (G-001); CONFIRMED requer arquivo+linha; GAP → `docs/open_questions.md`; gera `docs/coverage/confidence-report.md` | Lê `:Rastreabilidade` com `:temNumeroLinha`, `:temCaminhoArquivo`; escreve `:NivelConfianca` via `:temNivelConfianca` | Q4 |
| `harness_physical_state.py` | Detecção de estado físico de artefatos `docs/` (G-011); sugere próximo passo | Escreve indivíduos `:ArtefatoFisico` com `:temEstadoFisico` vinculado a `:Estado` | — |
| `harness_bug_traceability.py` | Traceabilidade causal de bugs (G-007): SPEC ↔ CODE ↔ TEST ↔ BUG; YAML front matter; fix plan; DONE.md lock | Lê/escreve indivíduos `:Bug`, `:FixPlan` | — |
| `harness_tdd.py` | Registro de ciclos TDD Red→Green→Refactor por TC; propriedade `:validaTC` ligando teste ao TC AIUP | Lê `:Task`, `:ArtefatoAIUP` (TC); escreve `:CicloTDD` via `:validaTC` | — |
| `harness_md_generator.py` | Geração de `*.md` das personas a partir da ontologia OWL (D-17); gera arquivo Markdown por persona com nome, skills e fase ativa para consumo por ferramentas que esperam Markdown (AGENTS.md, HARNESS.md, config.toml) | Lê indivíduos `:Persona`, `:Skill`, `:Fase` via SPARQL; escreve arquivos `.md` no filesystem | Usa SPARQL para listar personas e suas skills |

### Decisões atualizadas (sem Java)

| ID | Decisão | Justificativa |
|----|---------|---------------|
| D-05 | **Sem módulo Java** | Todo o código é Python; `ia-core-harness` não tem `src/`; scripts ficam em `src/main/python/owl/harness_estrutura/` |
| D-06 | **Stack faseado removido** | Fase 1 é a única fase: OWL API + OpenLlet via owlready2 em Python. Não há Fase 2 com Jena TDB. |
| D-11 | **state.json permanece como fonte de persistência** | Os scripts Python leem `state.json` e gravam indivíduos OWL na ontologia em memória. Não há substituição. |
| D-13 | **Scripts Python são a implementação** | Não há serviços Java substituindo scripts. Todos os scripts Python consultam a ontologia via SPARQL com OpenLlet embarcado e escrevem indivíduos OWL. |
| D-14 | **`status.json` marcado como legado** | Redundante com `state.json`; candidato a exclusão após validação. |
| D-18 | **SPARQL com OpenLlet embarcado** | Consultas executadas via owlready2 + OpenLlet em memória, sem servidor externo. |

## Ontology Schema (harness-estrutura.owl)

### Classes Principais

| Classe | Descrição |
|--------|-----------|
| `:Persona` | Persona do harness (Orquestrador, Explorador, etc.) |
| `:Skill` | Skill do harness (Reversa, AIUP, OpenSpec, Alethe, TDD) |
| `:Fluxo` | Fluxo de extração do harness |
| `:Fase` | Fase do fluxo (9 fases obrigatórias) |
| `:Checkpoint` | Checkpoint entre fases (G-017) |
| `:Task` | Task OpenSpec (T-NNN) |
| `:Mudanca` | Change OpenSpec |
| `:ArtefatoAIUP` | Artefato AIUP (CDU, RN, TC) |
| `:ArtefatoOpenSpec` | Artefato OpenSpec (proposal, spec, design, tasks) |
| `:Configuracao` | Arquivo de configuração (state.json, config.toml, plan.md) |
| `:Estado` | Estado do harness |
| `:Rastreabilidade` | Link de rastreabilidade com nível de confiança |
| `:ClassificacaoTarefa` | Nível: baixa, media, alta, critica |
| `:ClassificacaoBlastRadius` | Nível: HARD, SOFT, AUTO |
| `:NivelConfianca` | Nível: CONFIRMED, INFERRED, GAP |
| `:ArtefatoFisico` | Artefato físico em docs/ |
| `:Bug` | Defeito com rastreabilidade causal |
| `:FixPlan` | Plano de correção aprovado |
| `:CicloTDD` | Ciclo Red→Green→Refactor |
| `:ImpedimentoTecnico` | Impedimento ao teste prévio |

### Propriedades Principais

| Propriedade | Domínio | Range | Descrição |
|-------------|---------|-------|-----------|
| `:temPersona` | `:Task` | `:Persona` | Persona responsável pela task |
| `:temSkill` | `:Task` | `:Skill` | Skill necessária para a task |
| `:pertenceAoFluxo` | `:Fase` | `:Fluxo` | Fase pertence a um fluxo |
| `:estaNaFase` | `:Task` | `:Fase` | Task está em uma fase |
| `:temCheckpoint` | `:Fase` | `:Checkpoint` | Fase tem checkpoint associado |
| `:geraTask` | `:Mudanca` | `:Task` | Mudança gera tasks |
| `:produzArtefato` | `:Task` | `:ArtefatoOpenSpec` | Task produz artefato OpenSpec |
| `:dependeDe` | `:Task` | `:Task` | Task depende de outra task |
| `:versaoDe` | `:ArtefatoOpenSpec` | `:ArtefatoOpenSpec` | Artefato é versão de outro |
| `:referenciaCDU` | `:Task` | `:ArtefatoAIUP` | Task referencia CDU |
| `:referenciaRN` | `:Task` | `:ArtefatoAIUP` | Task referencia RN |
| `:referenciaTC` | `:Task` | `:ArtefatoAIUP` | Task referencia TC |
| `:alteraArquivo` | `:Task` | `:Configuracao` | Task altera arquivo de configuração |
| `:validaTC` | `:Configuracao` | `:ArtefatoAIUP` | Teste valida TC AIUP |
| `:requerEspecializacao` | `:Task` | `:Skill` | Task requer especialização do worker |
| `:temNivelConfianca` | `:Rastreabilidade` | `:NivelConfianca` | Nível de confiança da afirmação |
| `:temEstadoFisico` | `:ArtefatoFisico` | `:Estado` | Estado físico do artefato |
| `:temClassificacaoBlastRadius` | `:Mudanca` | `:ClassificacaoBlastRadius` | Classificação de blast radius |
| `:temAprovacaoHumana` | `:Mudanca` | `:FixPlan` | Aprovação humana para HARD |

### Propriedades de Dados

| Propriedade | Domínio | Range | Descrição |
|-------------|---------|-------|-----------|
| `:temVersao` | `:Mudanca` | `xsd:string` | Versão da mudança |
| `:temTimestamp` | `:Checkpoint` | `xsd:dateTime` | Timestamp do checkpoint |
| `:temCaminhoArquivo` | `:Configuracao` | `xsd:string` | Caminho do arquivo |
| `:temNumeroLinha` | `:Rastreabilidade` | `xsd:int` | Número da linha no código |
| `:temDescricao` | `:Task` | `xsd:string` | Descrição da task |
| `:temStatus` | `:Task` | `xsd:string` | Status (in_progress/done/bloqueado) |
| `:temPrioridade` | `:Task` | `xsd:string` | Prioridade (baixa/media/alta/critica) |

### SHACL Shapes

| Shape | Target | Descrição |
|-------|--------|-----------|
| `:NoSkipFaseShape` | `:Fase` | Não pular fases no fluxo |
| `:ClassificacaoObrigatoriaShape` | `:Task` | Classificação de blast radius obrigatória |
| `:CheckpointConfirmadoShape` | `:Checkpoint` | Checkpoint confirmado antes de avançar |
| `:TaskReferenciaAIUPShape` | `:Task` | Task referencia pelo menos um CDU AIUP |

## Consultas SPARQL Pré-definidas

### Q1: Tasks por fase
```sparql
PREFIX : <http://ia-core.org/harness/estrutura#>
SELECT ?task ?status WHERE {
    ?task :estaNaFase :Implementar ;
           :temStatus ?status .
}
ORDER BY ?task
```

### Q2: Checkpoints pendentes
```sparql
PREFIX : <http://ia-core.org/harness/estrutura#>
SELECT ?checkpoint ?fase WHERE {
    ?checkpoint :temStatus "pendente"^^xsd:string ;
                 :temCheckpoint ?fase .
}
```

### Q3: Mudanças HARD sem aprovação humana
```sparql
PREFIX : <http://ia-core.org/harness/estrutura#>
SELECT ?mudanca WHERE {
    ?mudanca :temClassificacaoBlastRadius :Hard .
    FILTER NOT EXISTS { ?mudanca :temAprovacaoHumana ?ap }
}
```

### Q4: Afirmações GAP (confiança 🔴)
```sparql
PREFIX : <http://ia-core.org/harness/estrutura#>
SELECT ?afirmacao WHERE {
    ?afirmacao :temNivelConfianca :Gap .
}
```

### Q5: Tasks sem referência AIUP
```sparql
PREFIX : <http://ia-core.org/harness/estrutura#>
SELECT ?task WHERE {
    ?task a :Task .
    FILTER NOT EXISTS { ?task :referenciaCDU ?cdu }
}
```

### Q6: Blast radius por mudança
```sparql
PREFIX : <http://ia-core.org/harness/estrutura#>
SELECT ?mudanca ?classificacao WHERE {
    ?mudanca :temClassificacaoBlastRadius ?classificacao .
}
```

## Conexão Skills, Scripts Python e Ontologia

Esta seção detalha como cada skill, script Python e consulta SPARQL se conectam com `harness-estrutura.owl`, quais indivíduos OWL lêem/escrevem e quais consultas executam.

### 1. Skills Modeladas na Ontologia

Cada skill é um indivíduo da classe `:Skill`. Personas possuem skills via `:temSkill`. Tasks requerem skills via `:requerEspecializacao` e `:temSkill`.

| Skill | Indivíduo OWL | Descrição | Script Python conectado |
|-------|--------------|-----------|-------------------------|
| Reversa | `:SkillReversa` | Reconhecimento → escavação → interpretação antes de gerar código | `harness_flow_validator.py` valida que o fluxo não pula fases (SHACL `:NoSkipFaseShape`) |
| AIUP | `:SkillAIUP` | CDU/RN/TC canônicos em `docs/` | `harness_traceability.py`, `harness_confidence.py`, `harness_bug_traceability.py` |
| OpenSpec | `:SkillOpenSpec` | Proposal/spec/design/tasks de change | `harness_loader.py` carrega artefatos OpenSpec como indivíduos `:ArtefatoOpenSpec` |
| Alethe | `:SkillAlethe` | Delegação global de tarefas; classificação obrigatória; workers não commitem | `harness_blast_radius.py` classifica tarefa antes do despacho; registra `temAprovacaoHumana` |
| TDD | `:SkillTDD` | Ciclo Red→Green→Refactor | `harness_tdd.py` registra indivíduo `:CicloTDD` vinculado ao TC via `:validaTC` |

### 2. Matriz de Conexão: Skill → Ontologia → Script Python → SPARQL

| Skill | Indivíduo OWL | Script Python | Consultas SPARQL |
|-------|--------------|---------------|------------------|
| Reversa | `:SkillReversa` | `harness_flow_validator.py` | — |
| AIUP | `:SkillAIUP` | `harness_traceability.py`, `harness_confidence.py`, `harness_bug_traceability.py` | Q4, Q5 |
| OpenSpec | `:SkillOpenSpec` | `harness_loader.py` | — |
| Alethe | `:SkillAlethe` | `harness_blast_radius.py` | Q3 |
| TDD | `:SkillTDD` | `harness_tdd.py` | — |
| Geração MDs (D-17) | `:Persona`, `:Skill`, `:Fase` | `harness_md_generator.py` | SPARQL: lista personas, skills e fases |

### 3. Exemplos de Indivíduos OWL Gerados pelos Scripts Python

#### Exemplo: Task T-001 com skills (gerado por `harness_loader.py`)

```turtle
:T-001 a :Task ;
    :temDescricao "Criar ontologia harness-estrutura.owl"^^xsd:string ;
    :temStatus "in_progress"^^xsd:string ;
    :temPrioridade "P0"^^xsd:string ;
    :temSkill :SkillReversa ;
    :temSkill :SkillOpenSpec ;
    :temSkill :SkillAIUP ;
    :requerEspecializacao :SkillCodificador ;
    :estaNaFase :Implementar ;
    :referenciaCDU :UC-100 ;
    :referenciaRN :RN-HARNESS-OWL-001 ;
    :referenciaTC :TC-HARNESS-OWL-001 .
```

#### Exemplo: Classificação de blast radius (gerado por `harness_blast_radius.py`)

```turtle
:ia-core-ontology-harness-estrutura a :Mudanca ;
    :temClassificacaoBlastRadius :Hard ;
    :temAprovacaoHumana :FixPlan-HARD-2026-12-31 ;
    :geraTask :T-001 ;
    :geraTask :T-002 .
```

#### Exemplo: Nível de confiança (gerado por `harness_confidence.py`)

```turtle
:Afirmacao-001 a :Rastreabilidade ;
    :temNivelConfianca :Confirmed ;
    :temCaminhoArquivo "src/main/python/owl/harness_estrutura/harness_flow_validator.py"^^xsd:string ;
    :temNumeroLinha "42"^^xsd:int .
```

### 4. Scripts Python como Cliente SPARQL da Ontologia

Todos os scripts Python consultam a ontologia via **owlready2 + OpenLlet embarcado** (decisão D-18), sem servidor externo:

```python
from owlready2 import get_ontology

onto = get_ontology("src/main/resources/ontology/harness-estrutura.owl").load()

# Q3: Mudanças HARD sem aprovação humana
query = """
    PREFIX : <http://ia-core.org/harness/estrutura#>
    SELECT ?mudanca WHERE {
        ?mudanca :temClassificacaoBlastRadius :Hard .
        FILTER NOT EXISTS { ?mudanca :temAprovacaoHumana ?ap }
    }
"""
results = onto.sparql_query(query)
```

### 5. Fluxo de Execução Conectado (Python + OpenLlet)

```
state.json / config.toml / plan.md
    │
    ▼
harness_loader.py ─────────────────────────────────────────────────────┐
  (carrega harness-estrutura.owl → OpenLlet; popula indivíduos          │
   :Mudanca, :Task, :Checkpoint, :Persona, :Skill, :ArtefatoOpenSpec)   │
    │                                                                   │
    ▼                                                                   │
harness_flow_validator.py ─────────────────────────────────────────────┤
  (valida transições de fase; SHACL :NoSkipFaseShape; G-017)           │
  Skill: :SkillReversa                                                  │
    │                                                                   │
    ▼                                                                   │
harness_blast_radius.py ───────────────────────────────────────────────┤
  (classifica HARD/SOFT/AUTO; registra em state.json e OWL)             │
  Skill: :SkillAlethe │ SPARQL Q3                                       │
    │ (se HARD → aprovação humana necessária)                           │
    ▼                                                                   │
harness_traceability.py ───────────────────────────────────────────────┤
  (CDU/RN/TC ↔ task ↔ código ↔ teste)                                  │
  Skill: :SkillAIUP │ SPARQL Q5                                         │
    │                                                                   │
    ▼                                                                   │
harness_confidence.py ─────────────────────────────────────────────────┤
  (🟢🟡🔴 por afirmação) │ SPARQL Q4                                   │
  Skill: :SkillAIUP                                                     │
    │                                                                   │
    ▼                                                                   │
harness_physical_state.py ─────────────────────────────────────────────┤
  (estado físico de docs/)                                             │
                                                                        ▼
harness_bug_traceability.py ───────────────────────────────────────────┤
  (SPEC ↔ CODE ↔ TEST ↔ BUG)                                            │
  Skill: :SkillAIUP                                                     │
                                                                        ▼
harness_tdd.py ─────────────────────────────────────────────────────────┤
  (Red→Green→Refactor por TC)                                          │
  Skill: :SkillTDD                                                      │
                                                                        ▼
Consultas SPARQL (Q1-Q6) sobre OpenLlet embarcado                      │
  (sem servidor externo)                                               │
                                                                        ▼
state.json atualizado (blast_radius_gates, change_tracking, checkpoints)
```

---

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-harness` | Nova camada semântica OWL; validação de fluxo, rastreabilidade, blast radius, confiança, estado físico, bugs, TDD via scripts Python |
| `ia-core-llm-service` | Reuso de infraestrutura OWL (OWLAPI 5.5.1 + OpenLlet 2.6.5 sem alterações) |
| `ia-core-service` | **Sem alteração** (não há pacote Java `com.ia.core.service.harness.estrutura.*`) |

### Recursos
- **Arquivo ontologia**: `ia-core-service/src/main/resources/ontology/harness-estrutura.owl`
- **Pacote Python**: `src/main/python/owl/harness_estrutura/` (8 scripts owlready2 para validação e consulta SPARQL)
- **Named graph**: `urn:ia-core:harness:estrutura` (em memória, via OpenLlet)
- **Sem pacote Java**: Toda implementação é Python

### Banco de Dados
- **Triple Store**: Named graph `urn:ia-core:harness:estrutura` (apenas OpenLlet embarcado em memória; sem Jena TDB, sem servidor externo, sem Fase 2)
- **Nenhuma tabela JPA necessária**
- **Nenhum serviço Java**: Toda lógica está em scripts Python

## Fluxo completo (panorama)

**Entrada:** state.json, config.toml, plan.md, change OpenSpec em andamento.

1. **Carregamento** - `harness_loader.py` carrega `harness-estrutura.owl`; OpenLlet materializa a TBox.
2. **População** - Indivíduos OWL criados a partir de `state.json` (fase_atual, checkpoints, change_tracking, confianca_por_afirmacao, blast_radius_gates).
3. **Validação de fluxo** - `harness_flow_validator.py`: SHACL + reasoner validam transições de fase e checkpoints (G-017).
4. **Rastreabilidade** - `harness_traceability.py`: valida CDU/RN/TC ↔ task ↔ código ↔ teste.
5. **Blast radius** - `harness_blast_radius.py`: classifica HARD/SOFT/AUTO; HARD requer aprovação humana.
6. **Confiança** - `harness_confidence.py`: classifica afirmações 🟢🟡🔴 (G-001).
7. **Estado físico** - `harness_physical_state.py`: detecta existência de artefatos docs/ (G-011).
8. **Bugs** - `harness_bug_traceability.py`: YAML front matter, fix plan, DONE.md (G-007).
9. **TDD** - `harness_tdd.py`: registra ciclo Red→Green→Refactor por TC.
10. **Consultas** - SPARQL responde perguntas de governança do harness.

**Saída:** Ontologia carregada e validada; consultas SPARQL disponíveis; violações SHACL reportadas; state.json atualizado.

**Pontos a fechar:**
- Sincronização bidirecional state.json ↔ ontologia
- Parsing de state.json para geração de indivíduos OWL
- Drift entre state.json e ontologia
- Onde o código mora (apenas Python em `src/main/python/owl/harness_estrutura/`)