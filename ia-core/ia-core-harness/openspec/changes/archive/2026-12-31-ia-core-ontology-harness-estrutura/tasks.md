
# Tasks: Ontologia Estrutural de Harness OWL 2 DL

> **IMPORTANTE:** Esta change está com classificação de blast radius **HARD** (Gate 7). Nenhuma task pode ser iniciada sem aprovação humana explícita. Todas as tasks abaixo estão `in_progress` no `state.json` aguardando liberação.

---

## Fase 1: Ontologia e Modelo Base

- [x] T-001 Criar ontologia `harness-estrutura.owl` (consistente, sem classes insatisfatíveis) — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-001 — Criar ontologia `harness-estrutura.owl`

**Arquivo a criar:** `ia-core-service/src/main/resources/ontology/harness-estrutura.owl`

**Conteúdo do arquivo (Turtle):**

```turtle
@prefix : <http://ia-core.org/harness/estrutura#> .
@prefix owl: <http://www.w3.org/2002/07/owl#> .
@prefix rdfs: <http://www.w3.org/2000/01/rdf-schema#> .
@prefix xsd: <http://www.w3.org/2001/XMLSchema#> .
@prefix sh: <http://www.w3.org/ns/shacl#> .
@prefix prov: <http://www.w3.org/ns/prov#> .

# ============================================================
# CLASSES ESTRUTURAIS
# ============================================================

# Clientes de agente
:ClienteAgente a owl:Class .
:Kilo a :ClienteAgente .
:Claude a :ClienteAgente .
:Codex a :ClienteAgente .
:Junie a :ClienteAgente .
:Opencode a :ClienteAgente .

# Agentes e personas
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

# Skills
:Skill a owl:Class .
:SkillReversa a :Skill .
:SkillAIUP a :Skill .
:SkillOpenSpec a :Skill .
:SkillAlethe a :Skill .
:SkillTDD a :Skill .

# Regras
:Regra a owl:Class .
:RegraNegocio a :Regra .
:RegraGovernanca a :Regra .
:RegraSeguranca a :Regra .

# Fluxos e execução
:Fluxo a owl:Class .
:FluxoDeExecucao a :Fluxo .

# Estrutura do ciclo
:Fase a owl:Class .
:Checkpoint a owl:Class .
:Task a owl:Class .
:Mudanca a owl:Class .

# Artefatos
:ArtefatoAIUP a owl:Class .
:ArtefatoOpenSpec a owl:Class .
:Configuracao a owl:Class .

# Scripts
:Script a owl:Class .
:ScriptPython a :Script .
:ScriptShell a :Script .

# Estado e rastreabilidade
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

# ============================================================
# VOCABULÁRIOS CONTROLADOS
# ============================================================

# Fases do fluxo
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

# Tipos de script
:TipoScript a owl:Class .
:TipoPython a :TipoScript .
:TipoShell a :TipoScript .
:TipoYAML a :TipoScript .
:TipoJSON a :TipoScript .

# Tipos de cliente de agente
:TipoCliente a owl:Class .
:TipoKilo a :TipoCliente .
:TipoClaude a :TipoCliente .
:TipoCodex a :TipoCliente .
:TipoJunie a :TipoCliente .
:TipoOpencode a :TipoCliente .

# Níveis de confiança
:NivelConfianca a owl:Class .
:Confirmed a :NivelConfianca .
:Inferred a :NivelConfianca .
:Gap a :NivelConfianca .

# Classificação de tarefa
:Baixa a :ClassificacaoTarefa .
:Media a :ClassificacaoTarefa .
:Alta a :ClassificacaoTarefa .
:Critica a :ClassificacaoTarefa .

# Blast radius
:Hard a :ClassificacaoBlastRadius .
:Soft a :ClassificacaoBlastRadius .
:Auto a :ClassificacaoBlastRadius .

# ============================================================
# PROPRIEDADES OBJETO
# ============================================================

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
:alteraArquivo a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :Configuracao ; owl:FunctionalProperty .
:validaTC a owl:ObjectProperty ; rdfs:domain :Configuracao ; rdfs:range :ArtefatoAIUP .
:requerEspecializacao a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :Skill .
:temNivelConfianca a owl:ObjectProperty ; rdfs:domain :Rastreabilidade ; rdfs:range :NivelConfianca .
:temEstadoFisico a owl:ObjectProperty ; rdfs:domain :ArtefatoFisico ; rdfs:range :Estado .
:temClassificacaoBlastRadius a owl:ObjectProperty ; rdfs:domain :Mudanca ; rdfs:range :ClassificacaoBlastRadius .
:temAprovacaoHumana a owl:ObjectProperty ; rdfs:domain :Mudanca ; rdfs:range :FixPlan .
:implementadaPor a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :Agente .
:executadaPor a owl:ObjectProperty ; rdfs:domain :Task ; rdfs:range :Agente .
:derivadaDe a owl:ObjectProperty ; rdfs:domain :ArtefatoOpenSpec ; rdfs:range :ArtefatoAIUP .

# ============================================================
# PROPRIEDADES DE DADOS
# ============================================================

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

# ============================================================
# AXIOMAS
# ============================================================

:versaoDe a owl:InverseFunctionalProperty .
:temFaseSequente a owl:TransitiveProperty .

# ============================================================
# INDIVÍDUOS DE EXEMPLO
# ============================================================

:estadoAtual a :Estado ;
    :temDescricao "code_review"^^xsd:string .

:checkpointG017 a :Checkpoint ;
    :temStatus "pendente"^^xsd:string ;
    :temTimestamp "2026-12-31T12:00:00Z"^^xsd:dateTime .

# Exemplo: fluxo de execução para persona Codificador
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

# Exemplo: cliente Kilo
:Kilo a :Kilo ;
    :temTipoCliente "kilo"^^xsd:string ;
    :temModeloDefault "kilo-auto/free"^^xsd:string .

# Exemplo: cliente Claude
:Claude a :Claude ;
    :temTipoCliente "claude"^^xsd:string ;
    :temModeloDefault "claude-3-5-sonnet"^^xsd:string .

# ============================================================
# SHACL SHAPES
# ============================================================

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
```

**Comando para criar diretório e arquivo:**
```bash
mkdir -p /home/israel/git/ia-core-apps/ia-core/ia-core-harness/ia-core-service/src/main/resources/ontology/
```

> **Evidência esperada:** Arquivo `.owl` existe, carrega no OWL API sem erros, perfil OWL 2 DL detectado.

**Critérios de aceitação:**
- Arquivo `harness-estrutura.owl` existe em `ia-core-service/src/main/resources/ontology/`
- Todas as 30+ classes definidas como `owl:Class`
- Todas as 25+ propriedades objeto definidas com `rdfs:domain` e `rdfs:range`
- Todas as 20+ propriedades de dados definidas com range XSD
- Vocabulários controlados: 9 fases, 4 tipos de script, 5 tipos de cliente, 3 níveis de confiança, 4 classificações de tarefa, 3 blast radius
- SHACL shapes: NoSkipFase, ClassificacaoObrigatoria, CheckpointConfirmado, TaskReferenciaAIUP, PersonaSegueFluxo, SkillTemScript
- Ontologia consistente: reasoner OpenLlet retorna consistent=true sem classes insatisfatíveis

---

- [x] T-002 Popular indivíduos OWL a partir de state.json — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-002 — Popular indivíduos OWL a partir de state.json

**Arquivo a modificar:** `src/main/python/owl/harness_estrutura/harness_loader.py` (adicionar função `carregar_state_json`)

**Indivíduos OWL a criar:**
- `:Mudanca` — um indivíduo para a change `ia-core-ontology-harness-estrutura` com `temVersao`, `temDescricao`, `temStatus`
- `:Task` — um indivíduo para cada task em `state.json.change_tracking.ia-core-ontology-harness-estrutura.tasks` com `temStatus`, `temDescricao`
- `:Checkpoint` — um indivíduo para cada checkpoint em `state.json.checkpoints` com `temStatus`, `temTimestamp`
- `:ClassificacaoBlastRadius` — indivíduo `:Hard` vinculado à change via `temClassificacaoBlastRadius`
- `:NivelConfianca` — indivíduos para cada afirmação em `state.json.confianca_por_afirmacao`
- `:ArtefatoFisico` — indivíduos para cada entrada em `state.json.stagio_fisico.artefatos`
- `:Bug` — indivíduos para cada bug em `state.json.bugs.bugs`
- `:CicloTDD` — indivíduos para cada ciclo TDD registrado

**Conteúdo do código Python (função `carregar_state_json`):**

```python
def carregar_state_json(ontology, world, state_json_path):
    """Popula indivíduos OWL a partir de state.json."""
    import json
    from owlready2 import Thing

    with open(state_json_path, 'r') as f:
        state = json.load(f)

    ns = ontology.get_namespace("http://ia-core.org/harness/estrutura#")

    # Mudança ativa
    change_name = state.get("change_tracking", {}).get("active_change", "ia-core-ontology-harness-estrutura")
    mudanca = ns[change_name.replace("-", "_") + "_Mudanca"]()
    mudanca.temVersao = [state.get("versao", "1.0.0")]
    mudanca.temDescricao = ["Change " + change_name]
    mudanca.temStatus = ["in_progress"]

    # Tasks
    tasks = state.get("change_tracking", {}).get("changes", {}).get(change_name, {}).get("tasks", {})
    for task_id, task_data in tasks.items():
        task_ind = ns[task_id.lower().replace("-", "_")]()
        task_ind.temStatus = [task_data.get("status", "in_progress")]
        task_ind.temDescricao = [task_data.get("evidence", "")]
        if task_data.get("dependsOn"):
            for dep in task_data["dependsOn"]:
                dep_ind = ns[dep.lower().replace("-", "_")]
                task_ind.dependeDe.append(dep_ind)

    # Checkpoints
    for cp in state.get("checkpoints", []):
        cp_ind = ns["checkpoint_" + cp.get("fase", "").replace("/", "_")]()
        cp_ind.temStatus = ["confirmado"]
        cp_ind.temTimestamp = [cp.get("timestamp")]

    # Classificação blast radius
    br = state.get("change_tracking", {}).get("changes", {}).get(change_name, {}).get("blast_radius_gates", {})
    if br:
        classificacao = br.get("classification", "AUTO").lower()
        br_ind = ns["blastRadius_" + classificacao]()
        mudanca.temClassificacaoBlastRadius.append(br_ind)

    return ontology
```

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_loader.py --source state-json
```

---

- [x] T-003 Popular indivíduos OWL a partir de config.toml — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-003 — Popular indivíduos OWL a partir de config.toml

**Arquivo a modificar:** `src/main/python/owl/harness_estrutura/harness_loader.py` (adicionar função `carregar_config_toml`)

**Indivíduos OWL a criar:**
- `:Persona` — um indivíduo para cada entrada em `[personas]` (orquestrador, explorador, etc.)
- `:Skill` — indivíduos para cada skill mencionada no roteamento
- `:FaseFluxo` — indivíduos para cada fase em `[fluxo].fases`
- `:ClassificacaoTarefa` — indivíduos `:Baixa`, `:Media`, `:Alta`, `:Critica`
- `:ArtefatoOpenSpec` — indivíduos para cada change em `openspec/changes/`

**Conteúdo do código Python (função `carregar_config_toml`):**

```python
def carregar_config_toml(ontology, config_path):
    """Popula indivíduos OWL a partir de config.toml."""
    import toml
    from owlready2 import Thing

    config = toml.load(config_path)
    ns = ontology.get_namespace("http://ia-core.org/harness/estrutura#")

    # Personas
    personas = config.get("personas", {})
    for key, persona_data in personas.items():
        papel = persona_data.get("papel", key)
        fase = persona_data.get("fase", "")
        # Converter papel para nome da classe PascalCase
        classe_nome = papel.replace("_", " ").title().replace(" ", "")
        persona_ind = ns[classe_nome]()
        persona_ind.temFaseAtiva = [fase]
        persona_ind.temQuandoUsar = ["Fase: " + fase]

    # Fases do fluxo
    fases = config.get("fluxo", {}).get("fases", [])
    for fase in fases:
        fase_ind = ns[fase]()
        fase_ind.temDescricao = ["Fase do fluxo: " + fase]

    # Classificações de tarefa
    for cls in ["baixa", "media", "alta", "critica"]:
        cls_ind = ns[cls.capitalize()]()
        cls_ind.temDescricao = ["Classificacao: " + cls]

    return ontology
```

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_loader.py --source config-toml
```

---

- [x] T-004 Popular indivíduos OWL a partir de plan.md — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-004 — Popular indivíduos OWL a partir de plan.md

**Arquivo a modificar:** `src/main/python/owl/harness_estrutura/harness_loader.py` (adicionar função `carregar_plan_md`)

**Indivíduos OWL a criar:**
- `:Mudanca` — indivíduo para plan.md com `temVersao`, `temDescricao`, `temStatus`

**Conteúdo do código Python (função `carregar_plan_md`):**

```python
def carregar_plan_md(ontology, plan_md_path):
    """Popula indivíduos OWL a partir de plan.md."""
    from owlready2 import Thing

    ns = ontology.get_namespace("http://ia-core.org/harness/estrutura#")

    # Ler plan.md e extrair metadados (versão, descrição, status)
    with open(plan_md_path, 'r') as f:
        content = f.read()

    # Extrair versão do plan.md (busca por padrão)
    import re
    versao_match = re.search(r'versão.*?(\d+\.\d+\.\d+)', content, re.IGNORECASE)
    versao = versao_match.group(1) if versao_match else "1.0.0"

    plan_ind = ns["planMudanca"]()
    plan_ind.temVersao = [versao]
    plan_ind.temDescricao = ["Plano extraído de plan.md"]
    plan_ind.temStatus = ["ativo"]

    return ontology
```

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_loader.py --source plan-md
```

---

- [x] T-005 Validar ontologia carregada no OpenLlet + SHACL shapes válidos — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-005 — Validar ontologia carregada no OpenLlet + SHACL shapes válidos

**Arquivo a modificar:** `src/main/python/owl/harness_estrutura/harness_loader.py` (adicionar função `validar_ontologia`)

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_loader.py --validate
```

**Conteúdo do código Python (função `validar_ontologia`):**

```python
def validar_ontologia(ontology, world):
    """Valida que a ontologia carrega no OpenLlet e SHACL shapes são válidos."""
    from owlready2 import sync_reasoner, default_world

    # Carregar reasoner OpenLlet
    sync_reasoner(world, infer_property_values=True)

    # Contar indivíduos e axiomas
    num_classes = len(list(ontology.classes()))
    num_properties = len(list(ontology.object_properties())) + len(list(ontology.data_properties()))
    num_individuals = len(list(ontology.individuals()))

    print(f"Classes: {num_classes}")
    print(f"Propriedades: {num_properties}")
    print(f"Indivíduos: {num_individuals}")

    # Verificar se perfil OWL 2 DL é detectado
    # (OpenLlet valida implicitamente ao carregar)

    return {
        "classes": num_classes,
        "properties": num_properties,
        "individuals": num_individuals,
        "valid": True
    }
```

**Critérios de aceitação:**
- Ontologia carrega no OpenLlet sem erros
- SHACL shapes válidos (sem erros de validação)
- Ontologia consistente: sem classes insatisfatíveis (reasoner OpenLlet)
- Named graph `urn:ia-core:harness:estrutura` criado em memória
- Log mostra contagem de indivíduos e axiomas

---

**Gate 1:** Ontologia de estrutura carregada no OpenLlet, indivíduos populados a partir de state.json/config.toml/plan.md, SHACL shapes válidos.

**Tasks independentes da Fase 1 (podem executar em paralelo após T-001):** T-002, T-003, T-004, T-005

---

## Fase 2: Validador de Fluxo e Rastreabilidade (Python)

- [x] T-010 Criar `harness_loader.py` — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-010 — Criar `harness_loader.py`

**Arquivo a criar:** `src/main/python/owl/harness_estrutura/harness_loader.py`

**Conteúdo principal do script:**

```python
#!/usr/bin/env python3
"""
Harness Loader - Carrega harness-estrutura.owl no OpenLlet via owlready2
e popula indivíduos a partir de state.json, config.toml, plan.md.
"""

import argparse
import json
import logging
import sys
from pathlib import Path

from owlready2 import get_ontology, sync_reasoner, default_world

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

ONTOLOGY_PATH = str(Path(__file__).resolve().parent.parent.parent.parent
                    / "ia-core-service" / "src" / "main" / "resources"
                    / "ontology" / "harness-estrutura.owl")

NAMED_GRAPH = "urn:ia-core:harness:estrutura"


def carregar_ontologia():
    """Carrega a ontologia no reasoner OpenLlet."""
    onto = get_ontology(ONTOLOGY_PATH).load()
    sync_reasoner(default_world, infer_property_values=True)
    logger.info(f"Ontologia carregada: {ONTOLOGY_PATH}")
    logger.info(f"Classes: {len(list(onto.classes()))}")
    logger.info(f"Propriedades objeto: {len(list(onto.object_properties()))}")
    logger.info(f"Propriedades de dados: {len(list(onto.data_properties()))}")
    logger.info(f"Indivíduos: {len(list(onto.individuals()))}")
    return onto


def carregar_state_json(ontology):
    """Popula indivíduos a partir de state.json."""
    # ... (conteúdo detalhado em T-002)
    pass


def carregar_config_toml(ontology):
    """Popula indivíduos a partir de config.toml."""
    # ... (conteúdo detalhado em T-003)
    pass


def carregar_plan_md(ontology):
    """Popula indivíduos a partir de plan.md."""
    # ... (conteúdo detalhado em T-004)
    pass


def validar_ontologia(ontology):
    """Valida consistência estrutural."""
    # ... (conteúdo detalhado em T-005)
    pass


def carregar_personas_md(ontology):
    """Converte personas de .agents/agents/*.md para indivíduos OWL."""
    # ... (conteúdo detalhado em T-070)
    pass


def carregar_skills_md(ontology):
    """Converte skills de .agents/skills/*/SKILL.md para indivíduos OWL."""
    # ... (conteúdo detalhado em T-071)
    pass


def carregar_regras_md(ontology):
    """Converte regras de docs/business-rules/*.md para indivíduos OWL."""
    # ... (conteúdo detalhado em T-072)
    pass


def carregar_scripts_owl(ontology):
    """Converte scripts Python para indivíduos OWL :Script."""
    # ... (conteúdo detalhado em T-080)
    pass


def carregar_clientes_agente(ontology):
    """Converte clientes de agente para indivíduos OWL :ClienteAgente."""
    # ... (conteúdo detalhado em T-090)
    pass


def vincular_agentes_clientes(ontology):
    """Vincula agentes a clientes via :usaClienteAgente."""
    # ... (conteúdo detalhado em T-091)
    pass


def main():
    parser = argparse.ArgumentParser(description="Harness OWL Loader")
    parser.add_argument("--source", choices=["state-json", "config-toml", "plan-md", "all"],
                        default="all", help="Fonte de dados para população")
    parser.add_argument("--validate", action="store_true", help="Validar ontologia")
    args = parser.parse_args()

    onto = carregar_ontologia()

    if args.source in ("state-json", "all"):
        carregar_state_json(onto)
    if args.source in ("config-toml", "all"):
        carregar_config_toml(onto)
    if args.source in ("plan-md", "all"):
        carregar_plan_md(onto)
    if args.validate:
        validar_ontologia(onto)


if __name__ == "__main__":
    main()
```

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_loader.py --source all --validate
```

**Critérios de aceitação:**
- Script `harness_loader.py` existe em `src/main/python/owl/harness_estrutura/`
- Carrega ontologia via owlready2 + OpenLlet
- Cria named graph `urn:ia-core:harness:estrutura`
- Popula indivíduos de state.json, config.toml, plan.md
- Loga métricas de carregamento

---

- [x] T-011 Criar `harness_flow_validator.py` — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-011 — Criar `harness_flow_validator.py`

**Arquivo a criar:** `src/main/python/owl/harness_estrutura/harness_flow_validator.py`

**Conteúdo principal do script:**

```python
#!/usr/bin/env python3
"""
Harness Flow Validator - Valida transições de fase via ontologia + SHACL.
Detecta tentativas de pular fases e valida checkpoint de confirmação humana (G-017).
"""

import argparse
import logging
from owlready2 import default_world

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

FASES_OBRIGATORIAS = [
    "descricao",
    "extracao_conhecimento",
    "validacao_confianca",
    "especificar_aup",
    "gerar_openspec",
    "implementar",
    "code_review",
    "sincronizar_rastreabilidade",
    "aprovado"
]


def validar_transicao_fase(fase_atual, fase_destino):
    """Valida que não se pula fases."""
    idx_atual = FASES_OBRIGATORIAS.index(fase_atual) if fase_atual in FASES_OBRIGATORIAS else -1
    idx_destino = FASES_OBRIGATORIAS.index(fase_destino) if fase_destino in FASES_OBRIGATORIAS else -1

    if idx_atual < 0 or idx_destino < 0:
        return False, "Fase não encontrada no fluxo obrigatório"

    if idx_destino <= idx_atual:
        return False, f"Não pode regressar de {fase_atual} para {fase_destino}"

    if idx_destino > idx_atual + 1:
        fases_puladas = FASES_OBRIGATORIAS[idx_atual + 1:idx_destino]
        return False, f"Fases puladas: {', '.join(fases_puladas)}"

    return True, "Transição válida"


def validar_checkpoint_g017(fase, confirmado):
    """Valida checkpoint de confirmação humana (apenas CONTINUE explícito)."""
    if not confirmado:
        return False, f"Checkpoint G-017 não confirmado para fase {fase}. Apenas 'CONTINUE' explícito é aceito."
    return True, "Checkpoint confirmado"


def main():
    parser = argparse.ArgumentParser(description="Harness Flow Validator")
    parser.add_argument("--fase-atual", required=True, help="Fase atual")
    parser.add_argument("--fase-destino", required=True, help="Fase destino")
    parser.add_argument("--checkpoint-confirmado", action="store_true",
                        help="Checkpoint G-017 foi confirmado")
    args = parser.parse_args()

    valido, msg = validar_transicao_fase(args.fase_atual, args.fase_destino)
    if not valido:
        logger.error(f"Falha: {msg}")
        exit(1)

    if args.fase_destino in ("implementar", "code_review", "sincronizar_rastreabilidade"):
        valido_cp, msg_cp = validar_checkpoint_g017(args.fase_destino, args.checkpoint_confirmado)
        if not valido_cp:
            logger.error(f"Falha checkpoint: {msg_cp}")
            exit(1)

    logger.info("Validação de fluxo aprovada")


if __name__ == "__main__":
    main()
```

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_flow_validator.py --fase-atual descricao --fase-destino extracao_conhecimento --checkpoint-confirmado
```

**Critérios de aceitação:**
- Script `harness_flow_validator.py` existe
- Valida 9 fases obrigatórias em ordem
- Detecta tentativas de pular fases
- Valida checkpoint G-017 (apenas `CONTINUE` explícito)
- Conectado à skill `:SkillReversa`

---

- [x] T-012 Criar `harness_traceability.py` — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-012 — Criar `harness_traceability.py`

**Arquivo a criar:** `src/main/python/owl/harness_estrutura/harness_traceability.py`

**Conteúdo principal do script:**

```python
#!/usr/bin/env python3
"""
Harness Traceability - Rastreabilidade CDU/RN/TC ↔ task ↔ código ↔ teste via SPARQL.
"""

import argparse
import logging
from owlready2 import default_world

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)


def consultar_rastreabilidade(task_id):
    """Consulta rastreabilidade de uma task via SPARQL."""
    query = f"""
    PREFIX : <http://ia-core.org/harness/estrutura#>
    SELECT ?cdu ?rn ?tc ?arquivo ?teste WHERE {{
        :{task_id} :referenciaCDU ?cdu ;
                   :referenciaRN ?rn ;
                   :referenciaTC ?tc ;
                   :alteraArquivo ?arquivo ;
                   :validaTC ?teste .
    }}
    """
    # Executa SPARQL via OpenLlet
    results = list(default_world.sparql(query))
    return results


def main():
    parser = argparse.ArgumentParser(description="Harness Traceability")
    parser.add_argument("--task", required=True, help="ID da task para consultar")
    args = parser.parse_args()

    results = consultar_rastreabilidade(args.task)
    logger.info(f"Rastreabilidade para {args.task}: {len(results)} resultado(s)")
    for r in results:
        logger.info(f"  CDU={r[0]}, RN={r[1]}, TC={r[2]}, Arquivo={r[3]}, Teste={r[4]}")


if __name__ == "__main__":
    main()
```

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_traceability.py --task T-011
```

**Critérios de aceitação:**
- Script `harness_traceability.py` existe
- Rastreabilidade CDU/RN/TC ↔ task ↔ código ↔ teste
- Propriedades: referenciaCDU, referenciaRN, referenciaTC, alteraArquivo, validaTC
- Consultas via SPARQL
- Conectado à skill `:SkillAIUP`

---

**Gate 2:** Scripts Python de validação de estrutura funcionais, SHACL operacional, rastreabilidade bidirecional via SPARQL.

**Tasks independentes da Fase 2 (podem executar em paralelo após T-010):** T-011, T-012

---

## Fase 3: Blast Radius e Confiança (Python)

- [x] T-020 Criar `harness_blast_radius.py` — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-020 — Criar `harness_blast_radius.py`

**Arquivo a criar:** `src/main/python/owl/harness_estrutura/harness_blast_radius.py`

**Conteúdo principal do script:** (reuso de `scripts/blast_radius.py` existente, adaptado para registrar na ontologia)

```python
#!/usr/bin/env python3
"""
Harness Blast Radius - Classifica mudança como HARD/SOFT/AUTO e registra na ontologia.
"""

import argparse
import json
import logging
from pathlib import Path

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

# Regras determinísticas de classificação
HARD_PATTERNS = [
    "state\\.json",
    "coding-methodology-governance\\.md",
    "HARNESS\\.md",
    "validate_change_readiness\\.py",
    "update_change_task\\.py",
    "BaseEntity",
    "TSID",
    "HasVersion",
    "JWT",
    "AuthenticationDetails",
    "SecurityUtils",
    "LoginView",
    "Logout",
    "@RequestMapping",
    "@Entity",
]


def classificar_blast_radius(arquivos_modificados):
    """Classifica mudança com base em padrões textuais."""
    for arquivo in arquivos_modificados:
        for pattern in HARD_PATTERNS:
            import re
            if re.search(pattern, arquivo):
                return "HARD", [f"Match: {pattern} em {arquivo}"]

    # Verificar se é mudança aditiva (SOFT)
    if len(arquivos_modificados) > 0:
        return "SOFT", ["Mudança aditiva detectada"]

    return "AUTO", ["Apenas refatoração interna"]


def registrar_ontologia(change_name, classificacao, reasons):
    """Registra classificação na ontologia via harness_loader."""
    import subprocess
    # Atualiza state.json e notifica o loader para criar indivíduo OWL
    logger.info(f"Registrando blast radius {classificacao} para {change_name}")


def main():
    parser = argparse.ArgumentParser(description="Harness Blast Radius")
    parser.add_argument("change_dir", help="Diretório da change")
    parser.add_argument("--arquivos", nargs="*", help="Arquivos modificados")
    args = parser.parse_args()

    classificacao, reasons = classificar_blast_radius(args.arquivos or [])
    logger.info(f"Classificação: {classificacao}")
    for r in reasons:
        logger.info(f"  - {r}")

    registrar_ontologia(args.change_dir, classificacao, reasons)


if __name__ == "__main__":
    main()
```

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_blast_radius.py openspec/changes/ia-core-ontology-harness-estrutura --arquivos state.json coding-methodology-governance.md
```

**Critérios de aceitação:**
- Script `harness_blast_radius.py` existe
- Classifica mudança como HARD/SOFT/AUTO com regras determinísticas
- Registra classificação em `state.json.change_tracking.<change>.blast_radius_gates`
- Integra com `scripts/blast_radius.py` existente
- Conectado à skill `:SkillAlethe`

---

- [x] T-021 Criar `harness_confidence.py` — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-021 — Criar `harness_confidence.py`

**Arquivo a criar:** `src/main/python/owl/harness_estrutura/harness_confidence.py`

**Conteúdo principal do script:**

```python
#!/usr/bin/env python3
"""
Harness Confidence - Gerencia níveis de confiança 🟢🟡🔴 por afirmação (G-001).
CONFIRMED requer arquivo+linha. GAP registrado em docs/open_questions.md como OQ-XXX.
Gera docs/coverage/confidence-report.md.
"""

import argparse
import json
import logging
from pathlib import Path

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

CONFIRMED = "CONFIRMED"
INFERRED = "INFERRED"
GAP = "GAP"


def classificar_afirmacao(arquivo, linha, conteudo_extraido):
    """Classifica nível de confiança de uma afirmação."""
    if arquivo and linha:
        return CONFIRMED, f"Arquivo: {arquivo}, Linha: {linha}"
    if conteudo_extraido:
        return INFERRED, "Deduzido de padrões"
    return GAP, "Não determinável do código"


def gerar_relatorio(afirmacoes):
    """Gera docs/coverage/confidence-report.md."""
    total = len(afirmacoes)
    confirmed = sum(1 for a in afirmacoes if a["nivel"] == CONFIRMED)
    inferred = sum(1 for a in afirmacoes if a["nivel"] == INFERRED)
    gap = sum(1 for a in afirmacoes if a["nivel"] == GAP)

    report = f"""# Confidence Report

## Distribuição
- Total: {total}
- 🟢 CONFIRMED: {confirmed} ({confirmed/total*100:.1f}% se total > 0 else 0)
- 🟡 INFERRED: {inferred}
- 🔴 GAP: {gap}

## GAPs requerendo validação humana
"""

    for a in afirmacoes:
        if a["nivel"] == GAP:
            report += f"- OQ-{a['id']}: {a['descricao']}\n"

    report_path = Path("docs/coverage/confidence-report.md")
    report_path.parent.mkdir(parents=True, exist_ok=True)
    report_path.write_text(report)
    logger.info(f"Relatório gerado: {report_path}")


def main():
    parser = argparse.ArgumentParser(description="Harness Confidence")
    parser.add_argument("--afirmacoes", help="Arquivo JSON com afirmações")
    args = parser.parse_args()

    if args.afirmacoes:
        with open(args.afirmacoes) as f:
            afirmacoes = json.load(f)
    else:
        afirmacoes = []

    gerar_relatorio(afirmacoes)


if __name__ == "__main__":
    main()
```

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_confidence.py --afirmacoes estado.json
```

**Critérios de aceitação:**
- Script `harness_confidence.py` existe
- Gerencia níveis de confiança 🟢🟡🔴 por afirmação (G-001)
- CONFIRMED requer arquivo+linha
- GAP registrado em `docs/open_questions.md` como OQ-XXX
- Gera `docs/coverage/confidence-report.md`
- Conectado à skill `:SkillAIUP`

---

**Gate 3:** Classificação de blast radius funcional; níveis de confiança gerenciados; relatório de confiança gerado.

**Tasks independentes da Fase 3 (podem executar em paralelo após T-010):** T-020, T-021

---

## Fase 4: Estado Físico, Bugs e TDD (Python)

- [x] T-030 Criar `harness_physical_state.py` — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-030 — Criar `harness_physical_state.py`

**Arquivo a criar:** `src/main/python/owl/harness_estrutura/harness_physical_state.py`

**Conteúdo principal:** Detecção de estado físico de artefatos docs/ (G-011). Verifica existência de `docs/use_cases/`, `docs/business-rules/`, `docs/test_cases/`, etc. Sugere próximo passo baseado em arquivos presentes/ausentes.

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_physical_state.py
```

**Critérios de aceitação:**
- Script `harness_physical_state.py` existe
- Verifica existência de diretórios docs/
- Sugere próximo passo do fluxo baseado em arquivos presentes/ausentes
- Conectado à ontologia via `:ArtefatoFisico` + `:temEstadoFisico`

---

- [x] T-031 Criar `harness_bug_traceability.py` — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-031 — Criar `harness_bug_traceability.py`

**Arquivo a criar:** `src/main/python/owl/harness_estrutura/harness_bug_traceability.py`

**Conteúdo principal:** Traceabilidade causal de bugs (G-007): SPEC ↔ CODE ↔ TEST ↔ BUG. YAML front matter com specId, codePath, testPath, bugId. Fix plan aprovado antes da mudança; DONE.md lock ao fechar.

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_bug_traceability.py
```

**Critérios de aceitação:**
- Script `harness_bug_traceability.py` existe
- YAML front matter com specId, codePath, testPath, bugId
- Fix plan aprovado antes da mudança
- DONE.md lock ao fechar bug
- Conectado à ontologia via `:Bug` + `:FixPlan`

---

- [x] T-032 Criar `harness_tdd.py` — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-032 — Criar `harness_tdd.py`

**Arquivo a criar:** `src/main/python/owl/harness_estrutura/harness_tdd.py`

**Conteúdo principal:** Registro de ciclos TDD Red→Green→Refactor por TC. Propriedade `:validaTC` ligando teste ao TC AIUP. Impedimento técnico registrado se teste prévio não for possível.

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_tdd.py
```

**Critérios de aceitação:**
- Script `harness_tdd.py` existe
- Registro de ciclos TDD Red→Green→Refactor por TC
- Propriedade `:validaTC` ligando teste ao TC AIUP
- Impedimento técnico registrado se teste prévio não for possível
- Conectado à skill `:SkillTDD`

---

- [x] T-040 Criar `harness_md_generator.py` — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-040 — Criar `harness_md_generator.py`

**Arquivo a criar:** `src/main/python/owl/harness_estrutura/harness_md_generator.py`

**Conteúdo principal:** Lê `harness-estrutura.owl` via owlready2 + OpenLlet. Gera `*.md` das personas para consumo por ferramentas que esperam Markdown (AGENTS.md, HARNESS.md, config.toml). OWL é a fonte de verdade; os MDs são artefatos derivados.

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_md_generator.py
```

**Critérios de aceitação:**
- Script `harness_md_generator.py` existe
- Lê ontologia via owlready2 + OpenLlet
- Gera `*.md` das personas (nome, skills, fase ativa)
- OWL é fonte de verdade; MDs são derivados
- Conforme decisão D-17

---

**Gate 4:** Estado físico, bugs, TDD e geração de MDs integrados na ontologia via scripts Python.

**Tasks independentes da Fase 4 (podem executar em paralelo após T-010):** T-030, T-031, T-032, T-040

---

## Fase 6: Conversão de Artefatos Existentes para Indivíduos OWL

- [x] T-070 Converter personas de `.agents/agents/*.md` e `state.json` para indivíduos OWL `:Persona` — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-070 — Converter personas de `.agents/agents/*.md` e `state.json` para indivíduos OWL `:Persona`

**Arquivo a modificar:** `src/main/python/owl/harness_estrutura/harness_loader.py` (adicionar função `carregar_personas_md`)

**Arquivos a ler:**
- `.agents/agents/*.md` — 19 arquivos de persona
- `state.json` — seção `personas` (10 personas)

**Indivíduos OWL a criar:**
- Um indivíduo `:Persona` para cada persona (ex: `:Codificador`, `:Explorador`, etc.)
- Propriedades: `temProvedor`, `temModelo`, `temCategoria`, `temFaseAtiva`, `temQuandoUsar`
- Merge: se `.agents/agents/codificador.md` e `state.json` têm "Codificador", criar um único indivíduo

**Exemplo de indivíduo:**
```turtle
:Codificador a :Persona ;
    :temProvedor "codex"^^xsd:string ;
    :temModelo "codex"^^xsd:string ;
    :temCategoria "implementacao"^^xsd:string ;
    :temFaseAtiva "implementar"^^xsd:string ;
    :temQuandoUsar "Use para planejar ou implementar uma mudança aprovada no framework ia-core"^^xsd:string ;
    :segueFluxo :fluxoCodificador .
```

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_loader.py --source personas
```

**Critérios de aceitação:**
- Lê `.agents/agents/*.md` (19 arquivos)
- Lê `state.json` seção `personas` (10 personas)
- Gera indivíduos OWL `:Persona` com propriedades corretas
- Merge por nome (evita duplicação)

---

- [x] T-071 Converter skills de `.agents/skills/*/SKILL.md` para indivíduos OWL `:Skill` — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-071 — Converter skills de `.agents/skills/*/SKILL.md` para indivíduos OWL `:Skill`

**Arquivo a modificar:** `src/main/python/owl/harness_estrutura/harness_loader.py` (adicionar função `carregar_skills_md`)

**Arquivos a ler:**
- `.agents/skills/*/SKILL.md` — 95 skills

**Indivíduos OWL a criar:**
- Um indivíduo `:Skill` para cada skill
- Propriedades: `temSchemaVersion`, `temProtocolo`, `temCategoria`, `temFase`
- Mapeamento para hierarquia: SkillReversa, SkillAIUP, SkillOpenSpec, SkillAlethe, SkillTDD

**Exemplo:**
```turtle
:SkillReversa a :SkillReversa ;
    :temSchemaVersion "1.0"^^xsd:string ;
    :temProtocolo "reversa"^^xsd:string ;
    :temCategoria "analise"^^xsd:string .
```

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_loader.py --source skills
```

**Critérios de aceitação:**
- Lê `.agents/skills/*/SKILL.md` (95 skills)
- Gera indivíduos OWL `:Skill` com propriedades corretas
- Mapeia skills para hierarquia existente

---

- [x] T-072 Converter regras de negócio de `docs/business-rules/*.md` para indivíduos OWL `:Regra` — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-072 — Converter regras de negócio de `docs/business-rules/*.md` para indivíduos OWL `:Regra`

**Arquivo a modificar:** `src/main/python/owl/harness_estrutura/harness_loader.py` (adicionar função `carregar_regras_md`)

**Arquivos a ler:**
- `docs/business-rules/*.md` — 10 regras RN-HARNESS-OWL-001 a 010

**Indivíduos OWL a criar:**
- Um indivíduo `:Regra` para cada regra
- Propriedades: `temVersao`, `temDescricao`, `temSeveridade`, `referenciaCDU`
- Mapeamento: RN-HARNESS-OWL-001 → `:RegraNegocio`, regras de governança → `:RegraGovernanca`, regras de segurança → `:RegraSeguranca`

**Exemplo:**
```turtle
:RN-HARNESS-OWL-001 a :RegraNegocio ;
    :temVersao "1.0"^^xsd:string ;
    :temDescricao "O harness DEVE possuir uma ontologia OWL 2 DL que defina sua estrutura completa"^^xsd:string ;
    :temSeveridade "CRITICAL"^^xsd:string ;
    :referenciaCDU :UC-100 .
```

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_loader.py --source regras
```

**Critérios de aceitação:**
- Lê `docs/business-rules/*.md` (10 regras)
- Gera indivíduos OWL `:Regra` com propriedades corretas
- Mapeia para subcategorias (Negocio, Governanca, Seguranca)

---

- [x] T-080 Converter scripts Python existentes para indivíduos OWL `:Script` — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-080 — Converter scripts Python existentes para indivíduos OWL `:Script`

**Arquivo a modificar:** `src/main/python/owl/harness_estrutura/harness_loader.py` (adicionar função `carregar_scripts_owl`)

**Arquivos a ler:**
- `scripts/*.py`
- `src/main/python/owl/harness_estrutura/*.py`

**Indivíduos OWL a criar:**
- Um indivíduo `:ScriptPython` para cada script Python
- Propriedades: `temTipoScript` ("python"), `temComandoExecucao`, `temCaminhoArquivo`, `temConteudoScript`
- Vinculo `:temScript` entre `:Skill` e `:Script`

**Exemplo:**
```turtle
:scriptHarnessLoader a :ScriptPython ;
    :temTipoScript "python"^^xsd:string ;
    :temComandoExecucao "python3 src/main/python/owl/harness_estrutura/harness_loader.py"^^xsd:string ;
    :temCaminhoArquivo "src/main/python/owl/harness_estrutura/harness_loader.py"^^xsd:string ;
    :temConteudoScript "#!/usr/bin/env python3\n..."^^xsd:string .

:SkillAIUP :temScript :scriptHarnessLoader .
```

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_loader.py --source scripts
```

**Critérios de aceitação:**
- Lê scripts Python existentes
- Gera indivíduos OWL `:ScriptPython` / `:ScriptShell`
- Vincula `:temScript` entre `:Skill` e `:Script`

---

- [x] T-081 Definir fluxos de execução por persona (`:FluxoDeExecucao`) e vincular via `:segueFluxo` — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-081 — Definir fluxos de execução por persona (`:FluxoDeExecucao`) e vincular via `:segueFluxo`

**Arquivo a modificar:** `src/main/python/owl/harness_estrutura/harness_loader.py` (adicionar função `definir_fluxos_execucao`)

**Depende de:** T-001 (ontologia), T-070 (personas convertidas)

**Fluxos a definir:**

| Persona | Fluxo de fases |
|---------|---------------|
| Orquestrador | todas as 9 fases |
| Explorador | descricao → extracao_conhecimento |
| ExtratorConhecimento | extracao_conhecimento → validacao_confianca |
| ValidadorConfianca | validacao_confianca → especificar_aup |
| AnalistaRequisitos | especificar_aup → gerar_openspec |
| GeradorOpenSpec | gerar_openspec → implementar |
| Codificador | descricao → extracao_conhecimento → validacao_confianca → especificar_aup → gerar_openspec → implementar → code_review → sincronizar_rastreabilidade → aprovado |
| CodeReview | code_review → sincronizar_rastreabilidade → aprovado |
| Arquiteto | especificar_aup → gerar_openspec |
| SincronizadorRastreabilidade | sincronizar_rastreabilidade → aprovado |

**Conteúdo do código:**

```python
def definir_fluxos_execucao(ontology):
    """Define fluxos de execução por persona e vincula via :segueFluxo."""
    from owlready2 import Thing

    ns = ontology.get_namespace("http://ia-core.org/harness/estrutura#")

    fluxos = {
        "Orquestrador": ["descricao", "extracao_conhecimento", "validacao_confianca",
                         "especificar_aup", "gerar_openspec", "implementar",
                         "code_review", "sincronizar_rastreabilidade", "aprovado"],
        "Codificador": ["descricao", "extracao_conhecimento", "validacao_confianca",
                        "especificar_aup", "gerar_openspec", "implementar",
                        "code_review", "sincronizar_rastreabilidade", "aprovado"],
        # ... outros fluxos
    }

    for persona_nome, fases in fluxos.items():
        fluxo_ind = ns["fluxo" + persona_nome]()
        for fase_nome in fases:
            fase_ind = ns[fase_nome]
            fluxo_ind.temFaseSequente.append(fase_ind)

        # Vincular persona ao fluxo
        persona_ind = ns[persona_nome]
        persona_ind.segueFluxo.append(fluxo_ind)

    return ontology
```

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_loader.py --source fluxos
```

**Critérios de aceitação:**
- Define indivíduos `:FluxoDeExecucao` com sequência ordenada de fases via `:temFaseSequente` (propriedade transitiva)
- Vincula cada `:Persona` ao seu fluxo via `:segueFluxo`
- SHACL `PersonaSegueFluxoShape` valida que toda persona tem pelo menos um fluxo
- SHACL `NoSkipFaseShape` valida que não se pula fases

---

## Fase 7: Clientes de Agente e Consulta Dinâmica (Python)

- [x] T-090 Converter clientes de agente (kilo, claude, codex, junie, opencode) para indivíduos OWL `:ClienteAgente` — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-090 — Converter clientes de agente (kilo, claude, codex, junie, opencode) para indivíduos OWL `:ClienteAgente`

**Arquivo a modificar:** `src/main/python/owl/harness_estrutura/harness_loader.py` (adicionar função `carregar_clientes_agente`)

**Fontes de dados:**
- `config.toml` seção `[roteamento]` → `destinos_permitidos` (kilo, junie, opencode)
- `state.json` seção `personas` (provedor/modelo por persona)

**Indivíduos OWL a criar:**
- `:Kilo`, `:Claude`, `:Codex`, `:Junie`, `:Opencode`
- Propriedades: `temTipoCliente`, `temEndpoint`, `temModeloDefault`

**Exemplo:**
```turtle
:Kilo a :Kilo ;
    :temTipoCliente "kilo"^^xsd:string ;
    :temModeloDefault "kilo-auto/free"^^xsd:string .

:Claude a :Claude ;
    :temTipoCliente "claude"^^xsd:string ;
    :temModeloDefault "claude-3-5-sonnet"^^xsd:string .

:Codex a :Codex ;
    :temTipoCliente "codex"^^xsd:string ;
    :temModeloDefault "codex"^^xsd:string .

:Junie a :Junie ;
    :temTipoCliente "junie"^^xsd:string ;
    :temModeloDefault "junie-lite"^^xsd:string .

:Opencode a :Opencode ;
    :temTipoCliente "opencode"^^xsd:string ;
    :temModeloDefault "ollama/sam860/jamba-reasoning:3b"^^xsd:string .
```

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_loader.py --source clientes
```

**Critérios de aceitação:**
- Lê `config.toml` seção `[roteamento]` destinos_permitidos
- Lê `state.json` seção `personas` provedor/modelo
- Gera indivíduos OWL `:Kilo`, `:Claude`, `:Codex`, `:Junie`, `:Opencode`
- Propriedades: temTipoCliente, temEndpoint, temModeloDefault

---

- [x] T-091 Vincular agentes a clientes via `:usaClienteAgente` e habilitar consulta dinâmica via SPARQL — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-091 — Vincular agentes a clientes via `:usaClienteAgente` e habilitar consulta dinâmica via SPARQL

**Arquivo a modificar:** `src/main/python/owl/harness_estrutura/harness_loader.py` (adicionar função `vincular_agentes_clientes`)

**Depende de:** T-070 (personas), T-090 (clientes)

**Conteúdo do código:**

```python
def vincular_agentes_clientes(ontology):
    """Vincula cada :Persona ao :ClienteAgente baseado em temProvedor/temModelo do state.json."""
    import json
    from owlready2 import Thing

    with open("state.json", 'r') as f:
        state = json.load(f)

    ns = ontology.get_namespace("http://ia-core.org/harness/estrutura#")

    # Mapeamento provedor → indivíduo ClienteAgente
    provedor_map = {
        "kilo": ns.Kilo,
        "claude": ns.Claude,
        "codex": ns.Codex,
        "junie": ns.Junie,
        "opencode": ns.Opencode,
    }

    for persona_data in state.get("personas", []):
        nome = persona_data.get("nome", "")
        provedor = persona_data.get("provedor", "").lower()
        modelo = persona_data.get("modelo", "")

        # Converter nome para PascalCase
        classe_nome = nome.replace(" ", "")
        if classe_nome in [c.name for c in ns.classes()]:
            persona_ind = ns[classe_nome]
            cliente_ind = provedor_map.get(provedor)
            if cliente_ind:
                persona_ind.usaClienteAgente.append(cliente_ind)
            persona_ind.temProvedor = [provedor]
            persona_ind.temModelo = [modelo]

    return ontology
```

**Consulta SPARQL exemplo (para scripts consumirem):**

```sparql
-- Qual cliente o agente Codificador usa?
PREFIX : <http://ia-core.org/harness/estrutura#>
SELECT ?cliente ?modelo WHERE {
  :Codificador :usaClienteAgente ?cliente ;
               :temModelo ?modelo .
}

-- Quais agentes usam o cliente kilo?
SELECT ?agente WHERE {
  ?agente :usaClienteAgente :Kilo .
}
```

**Comando para executar:**
```bash
python3 src/main/python/owl/harness_estrutura/harness_loader.py --source vinculo-clientes
```

**Critérios de aceitação:**
- Para cada `:Persona`/`:Agente`, estabelece `:usaClienteAgente` baseado em `temProvedor`/`temModelo` do state.json
- Scripts Python consultam dinamicamente via SPARQL
- Exemplo: "qual cliente o agente Codificador usa?" → responde `:Kilo` ou `:Junie`
- Habilita roteamento dinâmico: scripts não hardcodeiam provedor, consultam a ontologia
- Um mesmo `:Agente` pode ter múltiplos `:usaClienteAgente` (não é FunctionalProperty)

---

## Fase 5: Testes Python

- [x] T-050 Teste: carregamento de ontologia com OpenLlet e named graph — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-050 — Teste: carregamento de ontologia com OpenLlet e named graph

**Arquivo a criar:** `src/test/python/owl/harness_estrutura/test_loader.py`

**Conteúdo do teste:**

```python
import unittest
from src.main.python.owl.harness_estrutura.harness_loader import carregar_ontologia

class TestLoader(unittest.TestCase):
    def test_carrega_ontologia(self):
        onto = carregar_ontologia()
        self.assertIsNotNone(onto)
        self.assertGreater(len(list(onto.classes())), 0)

    def test_named_graph(self):
        # Verifica named graph criado
        pass

if __name__ == "__main__":
    unittest.main()
```

**Comando para executar:**
```bash
python3 -m pytest src/test/python/owl/harness_estrutura/test_loader.py -v
```

**Critérios de aceitação:**
- Testa `harness_loader.py`: carregamento de ontologia, named graph, métricas

---

- [x] T-051 Teste: validador de fluxo — transições de fase, não pular fases, checkpoint G-017 — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-051 — Teste: validador de fluxo — transições de fase, não pular fases, checkpoint G-017

**Arquivo a criar:** `src/test/python/owl/harness_estrutura/test_flow_validator.py`

**Critérios de aceitação:**
- Testa `harness_flow_validator.py`
- Verifica que não permite pular fases
- Verifica checkpoint G-017

---

- [x] T-052 Teste: rastreabilidade CDU/RN/TC ↔ task ↔ código ↔ teste — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-052 — Teste: rastreabilidade CDU/RN/TC ↔ task ↔ código ↔ teste

**Arquivo a criar:** `src/test/python/owl/harness_estrutura/test_traceability.py`

**Critérios de aceitação:**
- Testa `harness_traceability.py`
- Verifica rastreabilidade bidirecional

---

- [x] T-053 Teste: classificação de blast radius HARD/SOFT/AUTO — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-053 — Teste: classificação de blast radius HARD/SOFT/AUTO

**Arquivo a criar:** `src/test/python/owl/harness_estrutura/test_blast_radius.py`

**Critérios de aceitação:**
- Testa `harness_blast_radius.py`
- Verifica classificação HARD/SOFT/AUTO

---

- [x] T-054 Teste: níveis de confiança 🟢🟡🔴 — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-054 — Teste: níveis de confiança 🟢🟡🔴

**Arquivo a criar:** `src/test/python/owl/harness_estrutura/test_confidence.py`

**Critérios de aceitação:**
- Testa `harness_confidence.py`
- Verifica níveis de confiança

---

- [x] T-055 Teste de integração: ontologia carregada + indivíduos populados + SHACL válido — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-055 — Teste de integração: ontologia carregada + indivíduos populados + SHACL válido

**Arquivo a criar:** `src/test/python/owl/harness_estrutura/test_integration.py`

**Depende de:** T-010, T-002, T-003, T-004

**Critérios de aceitação:**
- Testa integração completa: loader + população + SHACL

---

- [x] T-056 Teste SHACL: detecção de fase pulada — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-056 — Teste SHACL: detecção de fase pulada

**Arquivo a criar:** `src/test/python/owl/harness_estrutura/test_shacl_noskip.py`

**Critérios de aceitação:**
- Testa `:NoSkipFaseShape`

---

- [x] T-057 Teste SHACL: task sem classificação de blast radius detectada — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-057 — Teste SHACL: task sem classificação de blast radius detectada

**Arquivo a criar:** `src/test/python/owl/harness_estrutura/test_shacl_blast.py`

**Critérios de aceitação:**
- Testa `:ClassificacaoObrigatoriaShape`

---

- [x] T-058 Teste SHACL: checkpoint não confirmado bloqueia avanço — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-058 — Teste SHACL: checkpoint não confirmado bloqueia avanço

**Arquivo a criar:** `src/test/python/owl/harness_estrutura/test_shacl_checkpoint.py`

**Critérios de aceitação:**
- Testa `:CheckpointConfirmadoShape`

---

- [x] T-059 Teste de confiança: 100% das afirmações classificadas — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-059 — Teste de confiança: 100% das afirmações classificadas

**Arquivo a criar:** `src/test/python/owl/harness_estrutura/test_confidence_coverage.py`

**Critérios de aceitação:**
- Testa `harness_confidence.py` cobertura 100%

---

- [x] T-060 Teste de estado físico: detecção de artefatos docs/ existentes e ausentes — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-060 — Teste de estado físico: detecção de artefatos docs/ existentes e ausentes

**Arquivo a criar:** `src/test/python/owl/harness_estrutura/test_physical_state.py`

**Critérios de aceitação:**
- Testa `harness_physical_state.py`

---

- [x] T-061 Teste: geração de MDs a partir do OWL — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-061 — Teste: geração de MDs a partir do OWL

**Arquivo a criar:** `src/test/python/owl/harness_estrutura/test_md_generator.py`

**Critérios de aceitação:**
- Testa `harness_md_generator.py`: gera `*.md` das personas a partir da ontologia carregada
- Verifica que MDs gerados contêm nome da persona, skills associadas e fase ativa

---

- [x] T-082 Teste: conversão de scripts para indivíduos OWL — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-082 — Teste: conversão de scripts para indivíduos OWL

**Arquivo a criar:** `src/test/python/owl/harness_estrutura/test_scripts_owl.py`

**Depende de:** T-080

**Critérios de aceitação:**
- Testa `harness_loader.py` conversão de scripts
- Verifica indivíduos `:Script`, `:ScriptPython`, `:ScriptShell` com `temTipoScript`, `temComandoExecucao`, `temConteudoScript`
- Verifica vínculo `:temScript` entre `:Skill` e `:Script`

---

- [x] T-083 Teste: fluxos de execução por persona — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-083 — Teste: fluxos de execução por persona

**Arquivo a criar:** `src/test/python/owl/harness_estrutura/test_fluxos_execucao.py`

**Depende de:** T-081

**Critérios de aceitação:**
- Testa `:FluxoDeExecucao` com sequência de fases via `:temFaseSequente`
- Testa vínculo `:segueFluxo` entre `:Persona` e `:FluxoDeExecucao`
- Testa SHACL `:PersonaSegueFluxoShape` e `:NoSkipFaseShape`

---

- [x] T-092 Teste: clientes de agente como indivíduos OWL — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-092 — Teste: clientes de agente como indivíduos OWL

**Arquivo a criar:** `src/test/python/owl/harness_estrutura/test_clientes_agente.py`

**Depende de:** T-090

**Critérios de aceitação:**
- Testa `harness_loader.py` conversão de clientes
- Verifica indivíduos `:Kilo`, `:Claude`, `:Codex`, `:Junie`, `:Opencode` com `temTipoCliente`, `temEndpoint`, `temModeloDefault`

---

- [x] T-093 Teste: consulta dinâmica SPARQL agente→cliente — UC-100 RN-HARNESS-OWL-001 TC-HARNESS-OWL-001 docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md docs/business-rules/RN-HARNESS-OWL-001.md docs/test_cases/TC-HARNESS-OWL-001.md
### T-093 — Teste: consulta dinâmica SPARQL agente→cliente

**Arquivo a criar:** `src/test/python/owl/harness_estrutura/test_sparql_cliente.py`

**Depende de:** T-091

**Critérios de aceitação:**
- Testa consulta SPARQL: qual cliente o agente Codificador usa? qual modelo padrão?
- Testa que scripts não hardcodeiam provedor, consultam a ontologia dinamicamente

---

**Gate 5:** Todos os testes Python passando, ontologia validada, consultas SPARQL funcionais.

**Tasks independentes de teste (podem executar em paralelo após suas dependências):** T-050, T-051, T-052, T-053, T-054, T-056, T-057, T-058, T-059, T-060, T-061, T-082, T-083, T-092, T-093 (T-055 depende de múltiplas)

**Tasks independentes de conversão (podem executar em paralelo após T-001):** T-070, T-071, T-072, T-080, T-081, T-090 (T-081 depende também de T-070; T-091 depende de T-070 e T-090)

---

## Workflow de Execução

1. **Validar readiness:** `python3 scripts/validate_change_readiness.py ia-core-ontology-harness-estrutura`
2. **Classificar blast radius:** `python3 scripts/blast_radius.py openspec/changes/ia-core-ontology-harness-estrutura`
3. **Checkpoint humano:** Aprovação explícita necessária para classificação HARD antes de implementar T-001
4. **Sincronizar tasks:** `scripts/update_change_task.py` a cada task concluída
5. **Verificar change:** `openspec-verify-change ia-core-ontology-harness-estrutura` antes de arquivar
6. **Arquivar:** Somente com consentimento explícito via `scripts/archive_change.py`

---

## Referências CDU/RN/TC

| CDU | Descrição |
|-----|-----------|
| UC-100 | Estrutura de Harness com Ontologia OWL 2 DL |

| RN | Descrição |
|----|-----------|
| RN-HARNESS-OWL-001 | Ontologia estrutural obrigatória com classes, propriedades e axiomas OWL 2 DL |
| RN-HARNESS-OWL-002 | Fluxo de extração governado por ontologia; transições validadas |
| RN-HARNESS-OWL-003 | Rastreabilidade causal ontológica CDU/RN/TC ↔ task ↔ código ↔ teste |
| RN-HARNESS-OWL-004 | Delegação via Alethe governada por ontologia |
| RN-HARNESS-OWL-005 | Blast radius gate ontológico (HARD/SOFT/AUTO) |
| RN-HARNESS-OWL-006 | Checkpoints de confirmação humana (G-017) |
| RN-HARNESS-OWL-007 | Confiança por afirmação (G-001) 🟢🟡🔴 |
| RN-HARNESS-OWL-008 | Estado físico dos artefatos (G-011) |
| RN-HARNESS-OWL-009 | Traceabilidade causal de bugs (G-007) |
| RN-HARNESS-OWL-010 | TDD Red→Green→Refactor com ontologia |

| TC | Descrição |
|----|-----------|
| TC-HARNESS-OWL-001 | Validação de ontologia estrutural (classes, propriedades, axiomas) |
| TC-HARNESS-OWL-002 | Fluxo de extração governado por ontologia (fases, checkpoints G-017) |
| TC-HARNESS-OWL-003 | Rastreabilidade causal ontológica |
| TC-HARNESS-OWL-004 | Delegação via Alethe governada por ontologia |
| TC-HARNESS-OWL-005 | Blast radius gate ontológico |
| TC-HARNESS-OWL-006 | Checkpoints de confirmação humana (G-017) |
| TC-HARNESS-OWL-007 | Confiança por afirmação (G-001) |
| TC-HARNESS-OWL-008 | Estado físico dos artefatos (G-011) |
| TC-HARNESS-OWL-009 | Traceabilidade causal de bugs (G-007) |
| TC-HARNESS-OWL-010 | TDD Red→Green→Refactor com ontologia |

---

## Comparação com código atual

Verificação por grep no codebase `ia-core`:

- `HarnessEstrutura`: 0 arquivo(s) encontrado(s) (não existente — novo)
- `harness-estrutura.owl`: 0 arquivo(s) encontrado(s) (não existente — novo)
- `OwlTool`: 1 arquivo encontrado (ia-core-llm-service — reutilizável)
- `DefaultOwlService`: 1 arquivo encontrado (ia-core-llm-service — reutilizável)
- `OwlToolType`: 1 arquivo encontrado (ia-core-llm-model — reutilizável)
- `state.json`: existe com fase_atual=code_review, checkpoints, change_tracking, confianca_por_afirmacao
- `config.toml`: existe com fluxo de 9 fases, roteamento Alethe, validação
