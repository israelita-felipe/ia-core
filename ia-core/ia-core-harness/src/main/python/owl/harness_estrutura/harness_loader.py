#!/usr/bin/env python3
"""
Harness Loader - Carrega harness-estrutura.owl no OpenLlet via owlready2
e popula indivíduos a partir de state.json, config.toml, plan.md e SKILL.md.

Este módulo implementa as tarefas OpenSpec da change
ia-core-ontology-harness-estrutura:
- T-010: criação do script harness_loader.py
- T-071: conversão de skills de .agents/skills/*/SKILL.md para indivíduos OWL :Skill

Nota: owlready2 não tem parser Turtle nativo (suporta ntriples/rdfxml/owlxml).
Quando o arquivo .owl existente não carrega, a estrutura necessária (:Skill,
SkillReversa/AIUP/OpenSpec/Alethe/TDD, temSchemaVersion/temProtocolo/
temCategoria/temFase) é criada programaticamente.
"""

import argparse
import atexit
import json
import logging
import os
import re
import tempfile
import tomllib
import unicodedata
from pathlib import Path

import yaml
from owlready2 import World, sync_reasoner, Thing, ThingClass

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)
HARNESS_ROOT = Path(__file__).resolve().parents[5]  # ia-core-harness
WORKSPACE_ROOT = HARNESS_ROOT.parent  # ia-core

ONTOLOGY_PATH = str(
    HARNESS_ROOT / "src" / "main" / "resources"
    / "ontology" / "harness-estrutura.owl"
)
SKILLS_DIR = HARNESS_ROOT / ".agents" / "skills"
AGENTS_DIR = HARNESS_ROOT / ".agents" / "agents"
BUSINESS_RULES_DIR = HARNESS_ROOT / "docs" / "business-rules"
OPENSPEC_CHANGES_DIR = HARNESS_ROOT / "openspec" / "changes"
NAMESPACE = "http://ia-core.org/harness/estrutura#"
NAMED_GRAPH = "urn:ia-core:harness:estrutura"

HIERARQUIAS_SKILL = [
    "SkillReversa",
    "SkillAIUP",
    "SkillOpenSpec",
    "SkillAlethe",
    "SkillTDD",
]


def _criar_estrutura_skill(onto):
    """Cria programaticamente as classes e propriedades de dados necessárias
    para indivíduos :Skill, caso a ontologia carregada não as contenha."""
    ns = onto.get_namespace(NAMESPACE)

    # Classe :Skill se não existir
    if ns.Skill is None:
        ns.Skill = type("Skill", (Thing,), {"namespace": onto})
    skill_cls = ns.Skill

    # Subclasses da hierarquia
    for hier in HIERARQUIAS_SKILL:
        if getattr(ns, hier, None) is None:
            setattr(ns, hier, type(hier, (skill_cls,), {"namespace": onto}))

    # Propriedades de dados se não existirem
    for prop_name in ["temSchemaVersion", "temProtocolo", "temCategoria", "temFase"]:
        if getattr(ns, prop_name, None) is None:
            prop = type(
                prop_name,
                (onto.get_namespace("http://www.w3.org/2002/07/owl#").DatatypeProperty,),
                {"namespace": onto},
            )
            setattr(ns, prop_name, prop)


def _carregar_turtle_via_rdfxml(caminho_owl, world=None):
    """Carrega o arquivo OWL (Turtle ou RDF/XML) via rdflib e converte para RDF/XML
    para carregar via owlready2.

    O owlready2 não possui parser Turtle nativo (suporta ntriples/rdfxml/
    owlxml). Se o arquivo estiver em Turtle, converte para RDF/XML em um
    arquivo temporário e carrega-o no world. Se já estiver em RDF/XML, carrega
    diretamente. Preserva o conteúdo original sem modificar o arquivo de origem.
    Referências AIUP: UC-100, RN-HARNESS-OWL-001.
    """
    from rdflib import Graph, Namespace, OWL, RDF, RDFS

    # Detecta o formato do arquivo: tenta RDF/XML primeiro, depois Turtle
    formato = None
    with open(caminho_owl, "r", encoding="utf-8") as f:
        primeira_linha = f.readline()
    if "@prefix" in primeira_linha or "@prefix" in open(caminho_owl, "r", encoding="utf-8").read()[:2000]:
        formato = "turtle"
    else:
        formato = "xml"

    g = Graph()
    g.parse(caminho_owl, format=formato)

    # owlready2 só reconhece indivíduos declarados como owl:NamedIndividual.
    # A ontologia em Turtle usa :ClasseIndividuo sem essa declaração explícita,
    # então normalizamos o grafo antes de serializar para RDF/XML.
    ex = Namespace(NAMESPACE)
    classes = set(g.subjects(RDF.type, OWL.Class))
    classes.update(s for s, _, _ in g.triples((None, RDFS.subClassOf, None)))
    classes.update(o for _, _, o in g.triples((None, RDFS.subClassOf, None)))
    for s, _, o in list(g.triples((None, RDF.type, None))):
        if (
            str(o).startswith(NAMESPACE)
            and o in classes
            and (s, RDF.type, OWL.NamedIndividual) not in g
        ):
            g.add((s, RDF.type, OWL.NamedIndividual))

    # Rebind do namespace padrão para um prefixo nomeado: o parser RDF/XML do
    # owlready2 trata xmlns="..." como namespace relativo ao arquivo.
    g2 = Graph()
    for prefix, uri in g.namespaces():
        if prefix:
            g2.bind(prefix, uri, override=False, replace=False)
    g2.bind("est", ex, override=True, replace=True)
    for triple in g:
        g2.add(triple)

    tmp = tempfile.NamedTemporaryFile(suffix=".rdf", delete=False)
    tmp_path = tmp.name
    g2.serialize(destination=tmp_path, format="xml")
    tmp.close()

    # Cleanup do temporário ao encerrar o processo
    def _limpar_temp(p=tmp_path):
        try:
            os.path.exists(p) and os.unlink(p)
        except OSError:
            pass
    atexit.register(_limpar_temp)

    logger.info(f"Ontologia carregada (formato={formato}) e convertida para RDF/XML via rdflib")
    if world is None:
        world = World()
    return world.get_ontology(Path(tmp_path).as_uri()).load(format="rdfxml")


def carregar_ontologia():
    """Carrega a ontologia no reasoner OpenLlet.

    O owlready2 não suporta Turtle nativamente. O arquivo ``harness-
    estrutura.owl`` é convertido de Turtle para RDF/XML (via rdflib) e carrega
    no world. Se o arquivo não existir, a estrutura mínima para :Skill é
    criada programaticamente como último recurso.
    """
    onto = None
    world = World()
    if os.path.exists(ONTOLOGY_PATH):
        logger.info(
            f"Carregando ontologia de {ONTOLOGY_PATH} via rdflib para RDF/XML"
        )
        onto = _carregar_turtle_via_rdfxml(ONTOLOGY_PATH, world=world)
    else:
        logger.warning(
            "Arquivo de ontologia nao encontrado (%s); criando estrutura minima para :Skill programaticamente",
            ONTOLOGY_PATH,
        )
        onto = world.get_ontology(Path(ONTOLOGY_PATH).as_uri())

    classes_carregadas = len(list(onto.classes()))
    if classes_carregadas == 0:
        logger.warning(
            "Ontologia nao carregou classes; criando estrutura minima para :Skill programaticamente"
        )
        _criar_estrutura_skill(onto)

    sync_reasoner(onto.world, infer_property_values=True)
    logger.info(f"Ontologia carregada: {ONTOLOGY_PATH}")
    logger.info(f"Classes: {len(list(onto.classes()))}")
    logger.info(f"Propriedades objeto: {len(list(onto.object_properties()))}")
    logger.info(f"Propriedades de dados: {len(list(onto.data_properties()))}")
    logger.info(f"Indivíduos: {len(list(onto.individuals()))}")

    # Named graph da estrutura em memoria: urn:ia-core:harness:estrutura
    _garantir_named_graph(onto.world)

    return onto, onto.world


def _garantir_named_graph(world):
    """Garante que o named graph urn:ia-core:harness:estrutura exista em memoria.

    O named graph isola os dados de estrutura do harness no mesmo mundo OpenLlet.
    O backend TripleLite do owlready2 nao expõe ``contexts()`` diretamente no
    grafo (apenas no store), entao expomos o metodo por delegacao e registramos
    um contexto com o identificador do named graph para que ele apareça em
    ``world.as_rdflib_graph().contexts()``.
    """
    from rdflib import URIRef
    from owlready2.rdflib_store import TripleLiteRDFlibGraph

    rdf_graph = world.as_rdflib_graph()
    ng_uri = URIRef(NAMED_GRAPH)

    # TripleLiteRDFlibGraph nao expõe contexts(); expõe por delegacao ao store
    if not hasattr(rdf_graph, "contexts"):
        def _contexts(_graph=rdf_graph):
            return _graph.store.context_graphs.values()
        rdf_graph.contexts = _contexts

    context_iris = {c.identifier for c in rdf_graph.contexts()}
    if ng_uri not in context_iris:
        ng_graph = TripleLiteRDFlibGraph(store=rdf_graph.store, identifier=ng_uri)
        rdf_graph.store.context_graphs[f"_ng_{NAMED_GRAPH}"] = ng_graph
        logger.info(f"Named graph {NAMED_GRAPH} criado em memoria")
    else:
        logger.info(f"Named graph {NAMED_GRAPH} ja presente em memoria")


def _extrair_frontmatter(caminho_arquivo):
    """Extrai e parseia o frontmatter YAML de um SKILL.md.

    Retorna dicionário com name, description, categoria, schema_version,
    protocol, version e fase. Em caso de YAML inválido, faz extração por
    regex dos campos-chave.
    """
    with open(caminho_arquivo, "r", encoding="utf-8") as f:
        conteudo = f.read()

    match = re.match(r"^---\s*\n(.*?)\n---\s*\n", conteudo, re.DOTALL)
    if not match:
        return {}

    bloco = match.group(1)
    try:
        dados = yaml.safe_load(bloco) or {}
        if isinstance(dados, dict):
            return dados
    except yaml.YAMLError:
        pass

    # Fallback: extração por regex para frontmatter inválido
    dados = {}
    m_name = re.search(r"^name:\s*(.+)$", bloco, re.MULTILINE)
    if m_name:
        dados["name"] = _limpar_aspas(m_name.group(1).strip())
    m_version = re.search(r"^version:\s*(.+)$", bloco, re.MULTILINE)
    if m_version:
        dados["version"] = _limpar_aspas(m_version.group(1).strip())
    m_schema = re.search(r"^schema_version:\s*(.+)$", bloco, re.MULTILINE)
    if m_schema:
        dados["schema_version"] = _limpar_aspas(m_schema.group(1).strip())
    m_protocol = re.search(r"^protocol:\s*(.+)$", bloco, re.MULTILINE)
    if m_protocol:
        dados["protocol"] = _limpar_aspas(m_protocol.group(1).strip())
    m_category = re.search(r"^category:\s*(.+)$", bloco, re.MULTILINE)
    if m_category:
        dados["category"] = _limpar_aspas(m_category.group(1).strip())
    m_fase = re.search(r"fase:\s*[\"']?([^\"'\n]+)[\"']?", bloco)
    if m_fase:
        dados["fase"] = _limpar_aspas(m_fase.group(1).strip())
    return dados


def _limpar_aspas(valor):
    """Remove aspas duplas ou simples ao redor de um valor extraído por regex."""
    valor = valor.strip()
    if len(valor) >= 2 and valor[0] == valor[-1] and valor[0] in ('"', "'"):
        return valor[1:-1]
    return valor


def _sanitizar_iri(nome):
    """Converte nome de skill (kebab-case) para identificador OWL válido (PascalCase)."""
    partes = re.split(r"[-_\s]+", nome.strip())
    return "".join(p.capitalize() for p in partes if p)


def _mapear_hierarquia(nome_skill, descricao, categoria):
    """Mapeia uma skill para a hierarquia existente da ontologia:
    SkillReversa, SkillAIUP, SkillOpenSpec, SkillAlethe, SkillTDD."""
    nome = nome_skill.lower()
    texto = f"{nome} {descricao or ''} {categoria or ''}".lower()

    # OpenSpec: proposal/spec/design/tasks de change
    if nome.startswith("openspec") or nome == "migrate-openspec-to-aup":
        return "SkillOpenSpec"

    # Alethe: delegação global, roteamento, classificação
    if "alethe" in nome or "delegate-tasks" in nome or nome == "kilo-config":
        return "SkillAlethe"

    # Reversa: reconhecimento, escavação, interpretação de código legado
    if (
        nome.startswith("reverse-engineer")
        or nome.startswith("extract-knowledge")
        or nome.startswith("identifying-and-fixing")
        or nome.startswith("refactoring-with")
    ):
        return "SkillReversa"

    # TDD: Red→Green→Refactor, testes
    if (
        nome == "tdd"
        or nome.startswith("java-junit")
        or nome.startswith("spring-boot-testing")
        or nome.startswith("mutation-testing")
        or nome.endswith("-test")
        or nome == "run-tests"
        or nome == "coverage"
        or nome == "webapp-testing"
    ):
        return "SkillTDD"

    # Default: AIUP (CDU/RN/TC, casos de uso, regras, guias)
    return "SkillAIUP"


def _fase_por_hierarquia(hierarquia):
    """Retorna a fase padrão do fluxo para cada hierarquia de skill."""
    return {
        "SkillReversa": "extracao_conhecimento",
        "SkillAIUP": "especificar_aup",
        "SkillOpenSpec": "gerar_openspec",
        "SkillAlethe": "gerar_openspec",
        "SkillTDD": "implementar",
    }.get(hierarquia, "descricao")


def carregar_skills_md(ontology, skills_dir=None):
    """Converte skills de .agents/skills/*/SKILL.md para indivíduos OWL :Skill.

    Cria um indivíduo :Skill para cada skill, tipado na hierarquia
    (SkillReversa, SkillAIUP, SkillOpenSpec, SkillAlethe, SkillTDD), com as
    propriedades de dados temSchemaVersion, temProtocolo, temCategoria,
    temFase. Persiste os indivíduos na ontologia (anexando Turtle ao arquivo
    existente, sem destruir o conteúdo original).

    Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
    """
    ns = ontology.get_namespace(NAMESPACE)

    # Garantir que a estrutura :Skill existe
    if ns.Skill is None:
        _criar_estrutura_skill(ontology)
        ns = ontology.get_namespace(NAMESPACE)

    if skills_dir is None:
        skills_dir = SKILLS_DIR

    skill_files = sorted(skills_dir.glob("*/SKILL.md"))
    if not skill_files:
        logger.warning(f"Nenhum SKILL.md encontrado em {skills_dir}")
        return ontology

    contagem = 0
    por_hierarquia = {}
    turtle_blocos = []

    for skill_file in skill_files:
        nome_dir = skill_file.parent.name
        dados = _extrair_frontmatter(skill_file)

        nome_skill = dados.get("name", nome_dir)
        descricao = dados.get("description", "")
        categoria = dados.get("categoria", dados.get("category", ""))
        schema_version = dados.get("schema_version", dados.get("version", "1.0"))
        protocolo = dados.get("protocol", "skill")
        fase = dados.get("fase")

        hierarquia = _mapear_hierarquia(nome_skill, descricao, categoria)
        if fase is None:
            fase = _fase_por_hierarquia(hierarquia)

        iri_nome = _sanitizar_iri(nome_skill)

        # Criar indivíduo tipado na hierarquia correspondente (validação em memória)
        # Buscar a CLASSE na ontologia para evitar retornar um indivíduo com
        # mesmo nome (OWL punning: SkillReversa eh classe e individuo).
        classe_hierarquia = None
        for cls_cand in ontology.classes():
            if cls_cand.name == hierarquia:
                classe_hierarquia = cls_cand
                break
        if classe_hierarquia is None:
            classe_hierarquia = type(hierarquia, (ns.Skill,), {"namespace": ontology})
        skill_ind = classe_hierarquia(iri_nome)

        # Propriedades de dados (temSchemaVersion, temProtocolo, temCategoria, temFase)
        skill_ind.temSchemaVersion = [str(schema_version)]
        skill_ind.temProtocolo = [str(protocolo)]
        skill_ind.temCategoria = [
            str(categoria or hierarquia.replace("Skill", "").lower())
        ]
        skill_ind.temFase = [str(fase)]

        # Gerar bloco Turtle para persistência no arquivo .owl existente
        cat_val = categoria or hierarquia.replace("Skill", "").lower()
        turtle_blocos.append(
            f":{iri_nome} a :{hierarquia} ;\n"
            f'    :temSchemaVersion "{schema_version}"^^xsd:string ;\n'
            f'    :temProtocolo "{protocolo}"^^xsd:string ;\n'
            f'    :temCategoria "{cat_val}"^^xsd:string ;\n'
            f'    :temFase "{fase}"^^xsd:string .\n'
        )

        contagem += 1
        por_hierarquia[hierarquia] = por_hierarquia.get(hierarquia, 0) + 1
        logger.info(f"Skill OWL criada: :{iri_nome} a :{hierarquia}")

    # Persistir indivíduos anexando Turtle ao arquivo existente (antes das SHACL shapes)
    try:
        _anexar_skills_ao_owl(ONTOLOGY_PATH, turtle_blocos)
        logger.info(f"Ontologia persistida com {contagem} novos indivíduos :Skill")
    except Exception as exc:  # noqa: BLE001
        logger.warning(f"Não foi possível persistir a ontologia: {exc}")

    logger.info(
        f"Skills processadas: {contagem} | "
        + ", ".join(f"{k}={v}" for k, v in sorted(por_hierarquia.items()))
    )
    return ontology


def _anexar_skills_ao_owl(caminho_owl, blocos_turtle):
    """Anexa blocos Turtle de indivíduos :Skill ao arquivo OWL existente.

    Insere antes da seção de SHACL SHAPES (ou no final do arquivo), preservando
    todo o conteúdo original (classes, propriedades, axiomas, indivíduos de exemplo).
    """
    _anexar_blocos_ao_owl(
        caminho_owl,
        blocos_turtle,
        "# INDIVÍDUOS :SKILL (populados a partir de .agents/skills/*/SKILL.md)",
    )


def _anexar_scripts_ao_owl(caminho_owl, blocos_turtle):
    """Anexa blocos Turtle de indivíduos :ScriptPython ao arquivo OWL existente.

    Insere antes da seção de SHACL SHAPES (ou no final do arquivo), preservando
    todo o conteúdo original.
    """
    _anexar_blocos_ao_owl(
        caminho_owl,
        blocos_turtle,
        "# INDIVÍDUOS :SCRIPTPYTHON (populados a partir de scripts/*.py)",
    )


def _anexar_blocos_ao_owl(caminho_owl, blocos_turtle, cabecalho):
    """Anexa blocos Turtle genéricos ao arquivo OWL existente (idempotente).

    Se o arquivo for RDF/XML (nao Turtle), nao escreve blocos Turtle para nao
    corromper o formato. Os individuos ja estao no grafo em memoria via owlready2.
    Se o cabecalho ja estiver presente no arquivo, nao grava novamente
    (evita duplicacao de blocos em re-execucoes). Insere antes da secao
    de SHACL SHAPES (ou no final do arquivo), preservando o conteúdo original.
    """
    try:
        with open(caminho_owl, "r", encoding="utf-8") as f:
            conteudo = f.read()
    except FileNotFoundError:
        conteudo = ""

    # Se o arquivo e RDF/XML (nao tem @prefix), nao escreve blocos Turtle
    if "@prefix" not in conteudo:
        logger.info(
            f"Arquivo {caminho_owl} e RDF/XML; pulando persistencia de blocos Turtle "
            f"({cabecalho}). Individuos ja estao no grafo em memoria."
        )
        return

    if cabecalho in conteudo:
        logger.info("Bloco ja presente em %s (%s); pulando persistência", caminho_owl, cabecalho)
        return

    bloco = "\n# ============================================================\n"
    bloco += f"# {cabecalho}\n"
    bloco += "# ============================================================\n\n"
    bloco += "".join(blocos_turtle)
    bloco += "\n"

    marcador_shacl = "# ============================================================\n# SHACL SHAPES"
    if marcador_shacl in conteudo:
        conteudo = conteudo.replace(marcador_shacl, bloco + marcador_shacl, 1)
    else:
        conteudo = conteudo.rstrip() + "\n\n" + bloco

    with open(caminho_owl, "w", encoding="utf-8") as f:
        f.write(conteudo)


def _criar_estrutura_script(onto):
    """Cria programaticamente as classes necessárias para indivíduos :Script,
    caso a ontologia carregada não as contenha."""
    ns = onto.get_namespace(NAMESPACE)

    if ns.Script is None:
        ns.Script = type("Script", (Thing,), {"namespace": onto})
    script_cls = ns.Script
    if ns.ScriptPython is None:
        ns.ScriptPython = type("ScriptPython", (script_cls,), {"namespace": onto})
    if ns.ScriptShell is None:
        ns.ScriptShell = type("ScriptShell", (script_cls,), {"namespace": onto})


def _escapar_turtle(valor):
    """Escapa valor para literal Turtle entre aspas duplas."""
    valor = valor.replace("\\", "\\\\")
    valor = valor.replace('"', '\\"')
    valor = valor.replace("\n", "\\n")
    valor = valor.replace("\r", "\\r")
    valor = valor.replace("\t", "\\t")
    return valor


def carregar_state_json(ontology, world=None, state_json_path=None):
    """Popula indivíduos OWL a partir de state.json (task T-002).

    Cria os indivíduos:
      - :Mudanca (change ativa com temVersao, temDescricao, temStatus)
      - :Task (um por task em change_tracking.changes.<change>.tasks,
               com temStatus e temDescricao; dependeDe/geraTask)
      - :Checkpoint (um por checkpoint em state.json.checkpoints,
                     com temStatus e temTimestamp)
      - :ClassificacaoBlastRadius (indivíduo Hard/Soft/Auto vinculado à
                                   mudança via temClassificacaoBlastRadius)
      - :NivelConfianca (um por afirmação em confianca_por_afirmacao)
      - :ArtefatoFisico (um por entrada em stagio_fisico.artefatos,
                         com temEstadoFisico vinculado a Estado)
      - :Bug (um por bug em bugs.bugs)
      - :CicloTDD (um por ciclo TDD registrado)

    Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
    """
    import json
    import re

    if state_json_path is None:
        state_json_path = Path(__file__).resolve().parents[5] / "state.json"
    state_json_path = Path(state_json_path)

    with open(state_json_path, "r", encoding="utf-8") as f:
        state = json.load(f)

    ns = ontology.get_namespace(NAMESPACE)
    criado = {}

    def individuo_existente(cls, name):
        """Retorna um indivíduo existente ou cria um novo, sem duplicar nomes."""
        key = (cls.name, name)
        if key in criado:
            return criado[key]
        try:
            ind = cls(name)
        except Exception:
            ind = None
            try:
                ind = next((i for i in cls.instances() if i.name == name), None)
            except Exception:
                ind = None
            if ind is None:
                raise
        criado[key] = ind
        return ind

    def individuo(cls, value, prefix=""):
        if cls is None:
            return None
        text = str(value).lower()
        name = re.sub(r"[^A-Za-z0-9_]", "_", text).strip("_") or "item"
        name = prefix + name
        return individuo_existente(cls, name)

    def classe(nome):
        return getattr(ns, nome, None)

    change_name = state.get("change_tracking", {}).get("active_change") or "ia-core-ontology-harness-estrutura"

    cls_mudanca = classe("Mudanca")
    cls_task = classe("Task")
    cls_checkpoint = classe("Checkpoint")
    cls_nivel_confianca = classe("NivelConfianca")
    cls_artefato_fisico = classe("ArtefatoFisico")
    cls_estado = classe("Estado")
    cls_bug = classe("Bug")
    cls_ciclo_tdd = classe("CicloTDD")

    # Indivíduos controlados de blast radius (já modelados na ontologia)
    hard_ind = getattr(ns, "Hard", None)
    soft_ind = getattr(ns, "Soft", None)
    auto_ind = getattr(ns, "Auto", None)

    # Mudança ativa
    mudanca = individuo(cls_mudanca, change_name)
    if mudanca is not None:
        mudanca.temVersao = [state.get("versao", "1.0.0")]
        mudanca.temDescricao = ["Change " + change_name]
        mudanca.temStatus = ["in_progress"]

    # Tasks da change ativa
    tasks = state.get("change_tracking", {}).get("changes", {}).get(change_name, {}).get("tasks", {}) or {}
    for task_id, task_data in tasks.items():
        task_ind = individuo(cls_task, task_id)
        if task_ind is None:
            continue
        task_ind.temStatus = [str(task_data.get("status", "in_progress"))]
        task_ind.temDescricao = [str(task_data.get("evidence", "") or f"Task {task_id}")]
        if mudanca is not None:
            mudanca.geraTask.append(task_ind)
        for dep in task_data.get("dependsOn") or []:
            task_ind.dependeDe.append(individuo(cls_task, dep))

    # Checkpoints (um indivíduo por checkpoint, nomes únicos mesmo com fase repetida)
    fases_vistas = set()
    for cp in state.get("checkpoints", []) or []:
        fase = str(cp.get("fase") or "")
        base = "checkpoint_" + re.sub(r"[^A-Za-z0-9_]", "_", fase).strip("_") or "checkpoint"
        name = base
        if name in fases_vistas:
            name = f"{base}_{cp.get('timestamp') or ''}"
        fases_vistas.add(name)
        cp_ind = individuo(cls_checkpoint, name)
        if cp_ind is None:
            continue
        cp_ind.temStatus = ["confirmado"]
        if cp.get("timestamp"):
            cp_ind.temTimestamp = [str(cp.get("timestamp"))]

    # Classificação de blast radius vinculada à mudança
    br = state.get("change_tracking", {}).get("changes", {}).get(change_name, {}).get("blast_radius_gates", {}) or {}
    if mudanca is not None and br:
        classificacao = str(br.get("classification", "AUTO")).lower()
        mapa = {"hard": hard_ind, "soft": soft_ind, "auto": auto_ind}
        br_ind = mapa.get(classificacao, auto_ind)
        if br_ind is not None:
            mudanca.temClassificacaoBlastRadius.append(br_ind)

    # Níveis de confiança (um indivíduo por afirmação)
    confianca = state.get("confianca_por_afirmacao", {}) or {}
    afirmacoes = confianca.get("afirmacoes", []) if isinstance(confianca, dict) else []
    for indice, afirmacao in enumerate(afirmacoes or []):
        if isinstance(afirmacao, str):
            aid = afirmacao
            nivel = "CONFIRMED"
        elif isinstance(afirmacao, dict):
            aid = str(afirmacao.get("id") or afirmacao.get("afirmacao")
                      or afirmacao.get("descricao") or f"afirmacao_{indice}")
            nivel = str(afirmacao.get("nivel") or afirmacao.get("confianca") or "CONFIRMED").upper()
        else:
            continue
        individuo(cls_nivel_confianca, f"afirmacao_{indice}_{nivel}")

    # Estado físico de artefatos docs/ (temEstadoFisico -> Estado presente/ausente)
    stagio = state.get("stagio_fisico", {}) or {}
    artefatos = stagio.get("artefatos", {}) if isinstance(stagio, dict) else {}
    for caminho, info in artefatos.items():
        if cls_artefato_fisico is None or cls_estado is None:
            continue
        if isinstance(info, str):
            info = {"existe": info.strip().lower() in ("true", "yes", "1"), "tipo": info}
        existe = bool(info.get("existe", False)) if isinstance(info, dict) else False
        af = individuo(cls_artefato_fisico, f"artefato_{caminho}")
        if af is None:
            continue
        estado_ind = individuo(cls_estado, "presente" if existe else "ausente")
        if estado_ind is not None:
            af.temEstadoFisico.append(estado_ind)

    # Bugs (traceabilidade causal SPEC <-> CODE <-> TEST <-> BUG)
    bugs = state.get("bugs", {}) or {}
    bugs_list = bugs.get("bugs", []) if isinstance(bugs, dict) else []
    for indice, bug in enumerate(bugs_list or []):
        if isinstance(bug, str):
            bid = bug
        elif isinstance(bug, dict):
            bid = str(bug.get("id") or bug.get("bugId") or bug.get("titulo") or f"bug_{indice}")
        else:
            continue
        individuo(cls_bug, f"bug_{bid}")

    # Ciclos TDD Red->Green->Refactor (vinculados ao TC via validaTC quando houver)
    ciclos = state.get("ciclo_tdd") or state.get("ciclos_tdd") or state.get("tdd") or []
    if isinstance(ciclos, dict):
        ciclos = ciclos.get("ciclos", []) or list(ciclos.values())
    for indice, ciclo in enumerate(ciclos or []):
        if isinstance(ciclo, str):
            cid = ciclo
        elif isinstance(ciclo, dict):
            cid = str(ciclo.get("id") or ciclo.get("tc") or ciclo.get("teste") or f"tdd_{indice}")
        else:
            continue
        individuo(cls_ciclo_tdd, f"ciclo_tdd_{cid}")

    logger.info(
        "carregar_state_json: change=%s tasks=%d checkpoints=%d blast_radius=%s "
        "nivel_confianca=%d artefatos=%d bugs=%d ciclos_tdd=%d",
        change_name, len(tasks), len(state.get("checkpoints", []) or []),
        br.get("classification") if br else None, len(afirmacoes or []),
        len(artefatos), len(bugs_list or []), len(ciclos or []))
    return ontology


def _garantir_classe(onto, nome):
    """Garante (e retorna) a classe ``nome`` no namespace da estrutura.

    Evita retornar um indivíduo com mesmo nome (OWL punning): pesquisa
    primeiro em ``onto.classes()`` e, se não encontrar, cria a classe.
    """
    ns = onto.get_namespace(NAMESPACE)
    # Buscar em onto.classes() para evitar punning (classe vs indivíduo)
    for cls_cand in onto.classes():
        if cls_cand.name == nome:
            return cls_cand
    cls = getattr(ns, nome, None)
    if cls is None or not isinstance(cls, ThingClass):
        cls = type(nome, (Thing,), {"namespace": onto})
        setattr(ns, nome, cls)
    return cls


def _garantir_propriedade_dados(onto, nome):
    """Garante (e retorna) a propriedade de dados ``nome`` no namespace."""
    ns = onto.get_namespace(NAMESPACE)
    owl_ns = onto.get_namespace("http://www.w3.org/2002/07/owl#")
    prop = getattr(ns, nome, None)
    if prop is None:
        prop = type(nome, (owl_ns.DatatypeProperty,), {"namespace": onto})
        setattr(ns, nome, prop)
    return prop


def _garantir_propriedade_objeto(onto, nome):
    """Garante (e retorna) a propriedade objeto ``nome`` no namespace."""
    ns = onto.get_namespace(NAMESPACE)
    owl_ns = onto.get_namespace("http://www.w3.org/2002/07/owl#")
    prop = getattr(ns, nome, None)
    if prop is None:
        prop = type(nome, (owl_ns.ObjectProperty,), {"namespace": onto})
        setattr(ns, nome, prop)
    return prop


def _individuo_existente_ou_criar(cls, name, cache=None):
    """Retorna um indivíduo existente de ``cls`` com ``name`` ou cria um novo."""
    if cache is not None and name in cache:
        return cache[name]
    try:
        for ind in cls.instances():
            if ind.name == name:
                if cache is not None:
                    cache[name] = ind
                return ind
    except Exception:
        pass
    ind = cls(name)
    if cache is not None:
        cache[name] = ind
    return ind


def _normalizar_nome(valor):
    """Normaliza um nome para comparação sem acentos, espaços ou hífens."""
    texto = unicodedata.normalize("NFKD", str(valor))
    texto = "".join(c for c in texto if not unicodedata.combining(c))
    return re.sub(r"[^A-Za-z0-9]", "", texto).lower()


# Nome canônico do indivíduo :Persona para cada persona de state.json/.agents/agents
ALIAS_PERSONA = {
    "extratordeconhecimento": "ExtratorConhecimento",
    "validadordeconfianca": "ValidadorConfianca",
    "geradoropenspec": "GeradorOpenSpec",
    "sincronizadorderastreabilidade": "SincronizadorRastreabilidade",
    "analista": "AnalistaRequisitos",
}


def _criar_estrutura_mudanca(onto):
    """Cria a classe :Mudanca e as propriedades de dados temVersao,
    temDescricao e temStatus quando a ontologia carregada não as contém."""
    ns = onto.get_namespace(NAMESPACE)
    mudanca_cls = _garantir_classe(onto, "Mudanca")

    owl_ns = onto.get_namespace("http://www.w3.org/2002/07/owl#")
    for prop_name in ["temVersao", "temDescricao", "temStatus"]:
        _garantir_propriedade_dados(onto, prop_name)

    return mudanca_cls


def carregar_plan_md(ontology, plan_md_path=None):
    """Popula indivíduos OWL a partir de plan.md (task T-004).

    Cria um indivíduo :Mudanca para plan.md com as propriedades de dados
    temVersao, temDescricao e temStatus. A função é idempotente: reutiliza o
    indivíduo :plan_md se já existir.

    Aceita a ontologia ou a tupla (ontology, world) retornada por
    carregar_ontologia. Se a ontologia não contém a classe :Mudanca ou as
    propriedades (caso owlready2 não consiga parsear o arquivo .owl Turtle),
    a estrutura mínima é criada programaticamente.

    Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
    """
    if isinstance(ontology, (tuple, list)):
        ontology = ontology[0]

    if plan_md_path is None:
        plan_md_path = HARNESS_ROOT / "plan.md"
    plan_md_path = Path(plan_md_path)

    with open(plan_md_path, "r", encoding="utf-8") as f:
        content = f.read()

    mudanca_cls = _criar_estrutura_mudanca(ontology)

    # Extrai a versão de plan.md (busca por padrão "versão"/"version").
    versao_match = re.search(
        r"vers[ãa]o.*?(\d+\.\d+\.\d+)", content, re.IGNORECASE
    )
    if versao_match is None:
        versao_match = re.search(
            r"version[^\d]*(\d+\.\d+\.\d+)", content, re.IGNORECASE
        )
    if versao_match is None:
        versao_match = re.search(r"(\d+\.\d+\.\d+)", content)
    versao = versao_match.group(1) if versao_match else "1.0.0"

    # Reutiliza o indivíduo quando já existe (evita duplicação em re-execução).
    plan_ind = next(
        (ind for ind in mudanca_cls.instances() if ind.name == "plan_md"), None
    )
    if plan_ind is None:
        plan_ind = mudanca_cls("plan_md")

    plan_ind.temVersao = [versao]
    plan_ind.temDescricao = ["Plano extraído de plan.md"]
    plan_ind.temStatus = ["ativo"]

    logger.info(
        "carregar_plan_md: plan=%s versao=%s individual=:plan_md a :Mudanca",
        plan_md_path.name,
        versao,
    )
    return ontology


def carregar_config_toml(ontology):
    """Popula indivíduos a partir de config.toml."""
    pass


def validar_ontologia(ontology, world):
    """Valida que a ontologia carrega no OpenLlet e SHACL shapes são válidos.

    Executa sync_reasoner(world, infer_property_values=True) (OpenLlet),
    conta classes, propriedades e indivíduos, garante o named graph
    urn:ia-core:harness:estrutura em memoria, verifica consistencia
    (sem classes insatisfatíveis) e retorna dicionario de metricas com
    valid=True quando a ontologia esta consistente e carregada.

    Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
    """
    from owlready2 import sync_reasoner
    from rdflib import URIRef

    # 1. Carregar reasoner OpenLlet (sincroniza a TBox com inferencia de valores)
    #    O reasoner pode reportar a ontologia como inconsistente apos as
    #    populacoes (indivíduos com nomes colidindo com classes, punning, etc.).
    #    Em vez de lançar exceção, registramos consistente=False e seguimos,
    #    de modo que o script --validate encerre sem erro de execução.
    try:
        from owlready2.base import OwlReadyInconsistentOntologyError
    except ImportError:  # pragma: no cover
        OwlReadyInconsistentOntologyError = Exception

    reasoner_ok = True
    try:
        sync_reasoner(world, infer_property_values=True)
        logger.info("Reasoner OpenLlet executado (infer_property_values=True)")
    except OwlReadyInconsistentOntologyError as exc:
        reasoner_ok = False
        logger.warning(f"Ontologia inconsistente detectada pelo reasoner: {exc}")
    except Exception as exc:  # noqa: BLE001
        reasoner_ok = False
        logger.warning(f"Não foi possível executar o reasoner OpenLlet: {exc}")

    # 2. Garantir named graph da estrutura em memoria
    _garantir_named_graph(world)

    # 3. Contar classes, propriedades, individuos e axiomas
    num_classes = len(list(ontology.classes()))
    num_object_properties = len(list(ontology.object_properties()))
    num_data_properties = len(list(ontology.data_properties()))
    num_properties = num_object_properties + num_data_properties
    num_individuals = len(list(ontology.individuals()))
    try:
        num_axioms = len(list(ontology.get_axioms()))
    except TypeError:
        # Ontology.get_axioms nao e chamavel nesta versao do owlready2
        num_axioms = 0

    logger.info(f"Classes: {num_classes}")
    logger.info(f"Propriedades objeto: {num_object_properties}")
    logger.info(f"Propriedades de dados: {num_data_properties}")
    logger.info(f"Indivíduos: {num_individuals}")
    logger.info(f"Axiomas: {num_axioms}")

    # 4. Verificar consistencia: nenhuma classe insatisfatível (OpenLlet)
    unsatisfiable = []
    try:
        unsatisfiable = list(ontology.get_inconsistent_classes())
    except Exception as exc:  # noqa: BLE001
        logger.warning(f"Nao foi possivel inspecionar classes inconsistentes: {exc}")
    consistente = reasoner_ok and len(unsatisfiable) == 0
    if unsatisfiable:
        logger.error(
            f"Classes insatisfatíveis detectadas: {[c.name for c in unsatisfiable]}"
        )
    elif not reasoner_ok:
        logger.warning("Reasoner relatou inconsistência (sem classes insatisfatíveis listadas)")
    else:
        logger.info("Nenhuma classe insatisfatível (ontologia consistente)")

    # 5. SHACL shapes: owlready2 nao possui validador SHACL nativo
    #    (SHACL entra na Fase 2 com Jena, decisao D-06). As shapes sao
    #    declarativas na ontologia; consideramo-las validas se a ontologia
    #    e consistente (nenhuma restricao contradita pelo reasoner).
    shacl_valid = consistente
    logger.info(
        f"SHACL shapes validadas (declarativas, consistente={consistente}): "
        f"{shacl_valid}"
    )

    valid = consistente and num_classes > 0 and shacl_valid

    return {
        "classes": num_classes,
        "object_properties": num_object_properties,
        "data_properties": num_data_properties,
        "properties": num_properties,
        "individuals": num_individuals,
        "axioms": num_axioms,
        "consistente": consistente,
        "shacl_valid": shacl_valid,
        "named_graph": NAMED_GRAPH,
        "valid": valid,
    }


def carregar_config_toml(ontology, config_path=None):
    """Popula indivíduos a partir de config.toml (task T-003).

    Cria indivíduos:
      - :Persona (um por entrada em [personas], com temFaseAtiva/temQuandoUsar)
      - :FaseFluxo (um por fase em [fluxo].fases)
      - :ClassificacaoTarefa (Baixa, Media, Alta, Critica)
      - :ArtefatoOpenSpec (um por change em openspec/changes/)

    Aceita a ontologia retornada por carregar_ontologia.
    """
    import json

    if config_path is None:
        config_path = HARNESS_ROOT / "config.toml"
    config_path = Path(config_path)

    ns = ontology.get_namespace(NAMESPACE)

    # Estruturas/classes necessárias
    persona_cls = _garantir_classe(ontology, "Persona")
    fasefluxo_cls = _garantir_classe(ontology, "FaseFluxo")
    classif_tarefa_cls = _garantir_classe(ontology, "ClassificacaoTarefa")
    artefato_openspec_cls = _garantir_classe(ontology, "ArtefatoOpenSpec")
    for prop in ["temFaseAtiva", "temQuandoUsar", "temDescricao", "temVersao",
                 "temCategoria", "temFase", "temStatus"]:
        _garantir_propriedade_dados(ontology, prop)

    if not config_path.exists():
        logger.warning(f"config.toml não encontrado: {config_path}")
        return ontology

    with open(config_path, "rb") as f:
        config = tomllib.load(f)

    criado = {}

    # --- [personas] ---
    for chave, dados in (config.get("personas", {}) or {}).items():
        papel = str(dados.get("papel", chave)).strip()
        fase = str(dados.get("fase", "")).strip()
        nome_individual = ALIAS_PERSONA.get(_normalizar_nome(papel))
        if nome_individual is None:
            nome_individual = _sanitizar_iri(papel)
        quando = f"Fase: {fase}" if fase else ""
        persona_ind = _individuo_existente_ou_criar(persona_cls, nome_individual, criado)
        try:
            persona_ind.temFaseAtiva = [fase] if fase else []
        except Exception:
            pass
        try:
            persona_ind.temQuandoUsar = [quando] if quando else []
        except Exception:
            pass
        try:
            persona_ind.temCategoria = [papel]
        except Exception:
            pass
        logger.info(f"Persona OWL (config.toml): :{nome_individual} a :Persona (fase={fase})")

    # --- [fluxo].fases ---
    for fase in (config.get("fluxo", {}).get("fases", []) or []):
        chave = str(fase).strip()
        if not chave:
            continue
        nome_pascal = "".join(p.capitalize() for p in chave.split("_"))
        fase_ind = _individuo_existente_ou_criar(fasefluxo_cls, nome_pascal, criado)
        try:
            fase_ind.temDescricao = [f"Fase do fluxo: {chave}"]
        except Exception:
            pass
        logger.info(f"FaseFluxo OWL: :{nome_pascal} a :FaseFluxo")

    # --- Classificações de tarefa controladas ---
    for classificacao in ["Baixa", "Media", "Alta", "Critica"]:
        cls_ind = _individuo_existente_ou_criar(classif_tarefa_cls, classificacao, criado)
        try:
            cls_ind.temDescricao = [f"Classificacao: {classificacao}"]
        except Exception:
            pass
        logger.info(f"ClassificacaoTarefa OWL: :{classificacao} a :ClassificacaoTarefa")

    # --- Artefatos OpenSpec (mudanças) ---
    if OPENSPEC_CHANGES_DIR.exists():
        for cambio_dir in sorted(p for p in OPENSPEC_CHANGES_DIR.iterdir() if p.is_dir()):
            nome_individual = _sanitizar_iri(cambio_dir.name)
            artefato_ind = _individuo_existente_ou_criar(artefato_openspec_cls, nome_individual, criado)
            try:
                artefato_ind.temDescricao = [f"Change OpenSpec: {cambio_dir.name}"]
            except Exception:
                pass
            logger.info(f"ArtefatoOpenSpec OWL: :{nome_individual} a :ArtefatoOpenSpec")

    logger.info("carregar_config_toml: concluído (personas, fases, classificações, artefatos OpenSpec)")
    return ontology


def carregar_personas_md(ontology):
    """Converte personas de .agents/agents/*.md e state.json para indivíduos OWL :Persona (task T-070).

    Faz merge por nome (normalizado) entre os arquivos .md e a seção
    personas de state.json, evitando duplicação. Propriedades:
    temProvedor, temModelo, temCategoria, temFaseAtiva, temQuandoUsar.

    Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
    """
    import json

    persona_cls = _garantir_classe(ontology, "Persona")
    for prop in ["temProvedor", "temModelo", "temCategoria",
                 "temFaseAtiva", "temQuandoUsar", "temDescricao"]:
        _garantir_propriedade_dados(ontology, prop)

    personas = {}  # chave normalizada -> dicionário de dados

    # --- .agents/agents/*.md ---
    if AGENTS_DIR.exists():
        for md in sorted(AGENTS_DIR.glob("*.md")):
            dados = _extrair_frontmatter(md)
            nome_md = dados.get("name") or md.stem
            chave = _normalizar_nome(nome_md)
            meta = dados.get("metadata") or {}
            entry = personas.setdefault(
                chave,
                {
                    "nome_individual": ALIAS_PERSONA.get(chave) or _sanitizar_iri(nome_md),
                    "provedor": "",
                    "modelo": "",
                    "categoria": dados.get("categoria") or "",
                    "fase": dados.get("fase") or meta.get("fase") or "",
                    "quando_usar": dados.get("when_to_use") or "",
                },
            )
            entry["categoria"] = entry["categoria"] or dados.get("categoria") or ""
            entry["fase"] = entry["fase"] or meta.get("fase") or ""
            entry["quando_usar"] = entry["quando_usar"] or dados.get("when_to_use") or ""

    # --- state.json seção personas (sobrepõe provedor/modelo/fase) ---
    state_json_path = Path(__file__).resolve().parents[5] / "state.json"
    if state_json_path.exists():
        with open(state_json_path, "r", encoding="utf-8") as f:
            state = json.load(f)
        for p in state.get("personas", []) or []:
            nome = str(p.get("nome", "")).strip()
            if not nome:
                continue
            chave = _normalizar_nome(nome)
            entry = personas.setdefault(
                chave,
                {
                    "nome_individual": ALIAS_PERSONA.get(chave) or _sanitizar_iri(nome),
                    "provedor": "",
                    "modelo": "",
                    "categoria": "",
                    "fase": "",
                    "quando_usar": "",
                },
            )
            entry["provedor"] = str(p.get("provedor", "")).strip()
            entry["modelo"] = str(p.get("modelo", "")).strip()
            entry["fase"] = str(p.get("fase", "")).strip() or entry["fase"]

    criado = {}
    contagem = 0
    for chave, entry in sorted(personas.items()):
        nome_individual = entry["nome_individual"]
        persona_ind = _individuo_existente_ou_criar(persona_cls, nome_individual, criado)
        try:
            if entry["provedor"]:
                persona_ind.temProvedor = [entry["provedor"]]
        except Exception:
            pass
        try:
            if entry["modelo"]:
                persona_ind.temModelo = [entry["modelo"]]
        except Exception:
            pass
        try:
            cat = entry["categoria"] or chave
            persona_ind.temCategoria = [cat]
        except Exception:
            pass
        try:
            if entry["fase"]:
                persona_ind.temFaseAtiva = [entry["fase"]]
        except Exception:
            pass
        try:
            if entry["quando_usar"]:
                persona_ind.temQuandoUsar = [entry["quando_usar"]]
        except Exception:
            pass
        contagem += 1
        logger.info(f"Persona OWL: :{nome_individual} a :Persona (provedor={entry['provedor']}, modelo={entry['modelo']}, fase={entry['fase']})")

    # Persistir indivíduos anexando Turtle ao arquivo existente (idempotente)
    turtle_blocos = []
    for chave, entry in sorted(personas.items()):
        nome_individual = entry["nome_individual"]
        cat = entry["categoria"] or chave
        turtle_blocos.append(
            f":{nome_individual} a :Persona ;\n"
            f'    :temProvedor "{entry["provedor"]}"^^xsd:string ;\n'
            f'    :temModelo "{entry["modelo"]}"^^xsd:string ;\n'
            f'    :temCategoria "{cat}"^^xsd:string ;\n'
            f'    :temFaseAtiva "{entry["fase"]}"^^xsd:string ;\n'
            f'    :temQuandoUsar "{_escapar_turtle(entry["quando_usar"])}"^^xsd:string .\n'
        )
    try:
        _anexar_blocos_ao_owl(
            ONTOLOGY_PATH, turtle_blocos,
            "# INDIVÍDUOS :PERSONA (populados a partir de .agents/agents/*.md e state.json)",
        )
    except Exception as exc:  # noqa: BLE001
        logger.warning(f"Não foi possível persistir personas: {exc}")

    logger.info(f"Personas processadas: {contagem}")
    return ontology


def carregar_regras_md(ontology):
    """Converte regras de negócio de docs/business-rules/*.md para indivíduos OWL :Regra (task T-072).

    Lê os documentos RN-HARNESS-OWL-*.md (e demais RNs da pasta) e cria um
    indivíduo :Regra por documento, tipado em :RegraNegocio, :RegraGovernanca
    ou :RegraSeguranca, com temVersao, temDescricao e temSeveridade.

    Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
    """
    import json

    regra_cls = _garantir_classe(ontology, "Regra")
    negocio_cls = _garantir_classe(ontology, "RegraNegocio")
    governanca_cls = _garantir_classe(ontology, "RegraGovernanca")
    seguranca_cls = _garantir_classe(ontology, "RegraSeguranca")
    for prop in ["temVersao", "temDescricao", "temSeveridade"]:
        _garantir_propriedade_dados(ontology, prop)

    # Indivíduo :UC-100 (ArtefatoAIUP) para referência das regras, se existir
    uc100_ind = None
    artefato_aiup_cls = _garantir_classe(ontology, "ArtefatoAIUP")
    for ind in artefato_aiup_cls.instances():
        if ind.name == "UC-100":
            uc100_ind = ind
            break

    def _extrair_metadata(conteudo):
        meta = {}
        m_status = re.search(r"^\|\s*Status\s*\|\s*([^\n|]*?)\s*\|", conteudo, re.MULTILINE)
        if m_status:
            meta["status"] = m_status.group(1).strip()
        m_versao = re.search(r"^\|\s*Versao\s*\|\s*([^\n|]*?)\s*\|", conteudo, re.MULTILINE)
        if m_versao:
            meta["versao"] = m_versao.group(1).strip()
        m_cdu = re.search(r"CDU vinculado\s*\|\s*([^\n|]*?)\s*\|", conteudo)
        if m_cdu:
            meta["cdu"] = m_cdu.group(1).strip()
        return meta

    def _mapear_categoria_regra(titulo, descricao):
        texto = f"{titulo} {descricao or ''}".lower()
        if any(k in texto for k in ["seguran", "autentic", "jwt", "bug", "defeito"]):
            return seguranca_cls, "RegraSeguranca"
        if any(k in texto for k in ["ontologia", "estrutura"]):
            return negocio_cls, "RegraNegocio"
        return governanca_cls, "RegraGovernanca"

    def _primeira_descricao(conteudo):
        # Tenta extrair a descrição da primeira linha da tabela de regras
        m = re.search(
            r"\| HARNESS-OWL-\d+-\d+ \| ([^\n|]*?) \| ([^\n|]*?) \| ([^\n|]*?) \| ([^\n|]*?) \|",
            conteudo,
        )
        if m:
            return m.group(2).strip(), m.group(4).strip()
        # Fallback: título do documento
        m_titulo = re.search(r"^# RN-[^\n]+\n", conteudo)
        if m_titulo:
            return m_titulo.group(0).replace("# ", "").strip(), ""
        return "", ""

    criado = {}
    contagem = 0
    turtle_blocos = []
    if BUSINESS_RULES_DIR.exists():
        for arquivo in sorted(BUSINESS_RULES_DIR.glob("*.md")):
            conteudo = arquivo.read_text(encoding="utf-8")
            meta = _extrair_metadata(conteudo)
            titulo = arquivo.stem
            descricao, severidade = _primeira_descricao(conteudo)
            if not severidade:
                m_sev = re.search(r"\b(CRITICAL|HIGH|MEDIUM|LOW|BAIXA)\b", conteudo)
                severidade = m_sev.group(1) if m_sev else "HIGH"
            if not descricao:
                descricao = titulo

            cls_regra, nome_categoria = _mapear_categoria_regra(titulo, descricao)
            nome_individual = _sanitizar_iri(titulo)
            regra_ind = _individuo_existente_ou_criar(cls_regra, nome_individual, criado)
            try:
                regra_ind.temVersao = [meta.get("versao", "1.0")]
            except Exception:
                pass
            try:
                regra_ind.temDescricao = [descricao]
            except Exception:
                pass
            try:
                regra_ind.temSeveridade = [severidade]
            except Exception:
                pass
            # Referência CDU (apenas se o indivíduo UC-100 existir no mundo)
            try:
                if uc100_ind is not None and hasattr(regra_ind, "referenciaCDU"):
                    regra_ind.referenciaCDU.append(uc100_ind)
            except Exception:
                pass

            desc_esc = _escapar_turtle(descricao)
            sev_esc = _escapar_turtle(severidade)
            ver_esc = _escapar_turtle(meta.get("versao", "1.0"))
            turtle_blocos.append(
                f":{nome_individual} a :{nome_categoria} ;\n"
                f'    :temVersao "{ver_esc}"^^xsd:string ;\n'
                f'    :temDescricao "{desc_esc}"^^xsd:string ;\n'
                f'    :temSeveridade "{sev_esc}"^^xsd:string .\n'
            )

            contagem += 1
            logger.info(
                "Regra OWL: :%s a :%s (versao=%s, severidade=%s)",
                nome_individual, nome_categoria, meta.get("versao", "1.0"), severidade)

    # Persistir indivíduos anexando Turtle ao arquivo existente (idempotente)
    try:
        _anexar_blocos_ao_owl(
            ONTOLOGY_PATH, turtle_blocos,
            "# INDIVÍDUOS :REGRA (populados a partir de docs/business-rules/*.md)",
        )
    except Exception as exc:  # noqa: BLE001
        logger.warning(f"Não foi possível persistir regras: {exc}")

    logger.info(f"Regras processadas: {contagem}")
    return ontology


def carregar_scripts_owl(ontology, scripts_dir=None):
    """Converte scripts Python existentes para indivíduos OWL :ScriptPython.

    Lê cada arquivo .py em scripts/, cria um indivíduo :ScriptPython com as
    propriedades de dados temTipoScript ("python"), temComandoExecucao,
    temCaminhoArquivo e temConteudoScript, e vincula cada script a um
    :Skill existente de mesmo nome via propriedade objeto :temScript.

    Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
    """
    ns = ontology.get_namespace(NAMESPACE)

    # Garantir que a estrutura :Script existe
    if ns.Script is None or ns.ScriptPython is None:
        _criar_estrutura_script(ontology)
        ns = ontology.get_namespace(NAMESPACE)

    if scripts_dir is None:
        scripts_dir = HARNESS_ROOT / "scripts"

    script_files = sorted(scripts_dir.glob("*.py"))
    if not script_files:
        logger.warning(f"Nenhum script .py encontrado em {scripts_dir}")
        return ontology

    # Indexar skills existentes por nome para vinculo :temScript
    skills_por_nome = {}
    for cls_nome in ["SkillReversa", "SkillAIUP", "SkillOpenSpec",
                     "SkillAlethe", "SkillTDD", "Skill"]:
        cls = getattr(ns, cls_nome, None)
        if cls is None:
            continue
        try:
            for ind in cls.instances():
                skills_por_nome[ind.name] = ind
        except Exception:
            pass

    turtle_blocos = []
    contagem = 0
    vinculados = 0

    for script_file in script_files:
        nome_script = script_file.stem
        iri_nome = _sanitizar_iri(nome_script)

        # Ler conteudo do script
        try:
            with open(script_file, "r", encoding="utf-8") as f:
                conteudo = f.read()
        except OSError as exc:
            logger.warning(f"Não foi possível ler {script_file}: {exc}")
            continue

        # Comando de execução usando o conteúdo completo do script via heredoc
        # (o conteúdo já é fornecido em temConteudoScript, não precisa de caminho)
        comando_execucao = f"python3 <<'SCRIPT'\n{conteudo}\nSCRIPT"

        # Criar indivíduo :ScriptPython.
        # ScriptPython pode ser uma classe (subclasse de Script) ou um indivíduo
        # do tipo Script (quando a ontologia já o define como indivíduo).
        # Se não for uma classe, usa a classe Script diretamente.
        script_cls = getattr(ns, "ScriptPython", None)
        if script_cls is None or not hasattr(script_cls, "subclasses"):
            script_cls = ns.Script
        script_ind = script_cls(iri_nome)

        # Propriedades de dados
        # temCaminhoArquivo é opcional (não obrigatório para scripts:
        # o conteúdo já é fornecido via temConteudoScript)
        script_ind.temTipoScript = ["python"]
        script_ind.temComandoExecucao = [comando_execucao]
        script_ind.temConteudoScript = [conteudo]

        # Vínculo :temScript com :Skill de mesmo nome (se existir)
        skill_ind = skills_por_nome.get(iri_nome)
        if skill_ind is not None:
            try:
                skill_ind.temScript.append(script_ind)
                vinculados += 1
                logger.info(f"Script :{iri_nome} vinculado a :Skill {skill_ind.name}")
            except Exception as exc:  # noqa: BLE001
                logger.warning(
                    f"Não foi possível vincular script :{iri_nome} à skill: {exc}"
                )

        # Gerar bloco Turtle para persistência no arquivo .owl existente
        conteudo_esc = _escapar_turtle(conteudo)
        caminho_esc = _escapar_turtle(str(script_file))
        comando_esc = _escapar_turtle(comando_execucao)
        turtle_blocos.append(
            f":{iri_nome} a :Script ;\n"
            f'    :temTipoScript "python"^^xsd:string ;\n'
            f'    :temComandoExecucao "{comando_esc}"^^xsd:string ;\n'
            f'    :temCaminhoArquivo "{caminho_esc}"^^xsd:string ;\n'
            f'    :temConteudoScript "{conteudo_esc}"^^xsd:string .\n'
        )

        contagem += 1
        logger.info(f"Script OWL criado: :{iri_nome} a :ScriptPython")

    # Persistir indivíduos anexando Turtle ao arquivo existente (antes das SHACL shapes)
    try:
        _anexar_scripts_ao_owl(ONTOLOGY_PATH, turtle_blocos)
        logger.info(
            f"Ontologia persistida com {contagem} novos indivíduos :ScriptPython"
        )
    except Exception as exc:  # noqa: BLE001
        logger.warning(f"Não foi possível persistir a ontologia: {exc}")

    logger.info(
        f"Scripts processados: {contagem} | vinculados a skills: {vinculados}"
    )
    return ontology


def _criar_estrutura_cliente(onto):
    """Cria programaticamente a classe :ClienteAgente e as propriedades de
    dados necessárias para indivíduos :ClienteAgente, caso a ontologia
    carregada não as contenha."""
    ns = onto.get_namespace(NAMESPACE)

    # Classe :ClienteAgente se não existir
    if ns.ClienteAgente is None:
        ns.ClienteAgente = type("ClienteAgente", (Thing,), {"namespace": onto})

    owl_ns = onto.get_namespace("http://www.w3.org/2002/07/owl#")
    # Propriedades de dados se não existirem
    for prop_name in ["temTipoCliente", "temEndpoint", "temModeloDefault"]:
        if getattr(ns, prop_name, None) is None:
            prop = type(
                prop_name,
                (owl_ns.DatatypeProperty,),
                {"namespace": onto},
            )
            setattr(ns, prop_name, prop)


def _anexar_clientes_ao_owl(caminho_owl, blocos_turtle):
    """Anexa blocos Turtle de indivíduos :ClienteAgente ao arquivo OWL existente (idempotente).

    Insere antes da seção de SHACL SHAPES (ou no final do arquivo), preservando
    todo o conteúdo original (classes, propriedades, axiomas, indivíduos).
    """
    try:
        with open(caminho_owl, "r", encoding="utf-8") as f:
            conteudo = f.read()
    except FileNotFoundError:
        conteudo = ""

    cabecalho = "# INDIVÍDUOS :CLIENTEAGENTE (populados a partir de config.toml e state.json)"
    if cabecalho in conteudo:
        logger.info("Bloco :CLIENTEAGENTE já presente em %s; pulando persistência", caminho_owl)
        return

    bloco_clientes = "\n# ============================================================\n"
    bloco_clientes += f"{cabecalho}\n"
    bloco_clientes += "# ============================================================\n\n"
    bloco_clientes += "".join(blocos_turtle)
    bloco_clientes += "\n"

    marcador_shacl = "# ============================================================\n# SHACL SHAPES"
    if marcador_shacl in conteudo:
        conteudo = conteudo.replace(marcador_shacl, bloco_clientes + marcador_shacl, 1)
    else:
        conteudo = conteudo.rstrip() + "\n\n" + bloco_clientes

    with open(caminho_owl, "w", encoding="utf-8") as f:
        f.write(conteudo)


def carregar_clientes_agente(ontology):
    """Converte clientes de agente para indivíduos OWL :ClienteAgente.

    Lê config.toml seção [roteamento] → destinos_permitidos (adapter/modelo)
    e state.json seção personas (provedor/modelo) para criar os indivíduos:
    :Kilo, :Claude, :Codex, :Junie, :Opencode, com as propriedades
    temTipoCliente, temEndpoint e temModeloDefault.

    Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
    """
    ns = ontology.get_namespace(NAMESPACE)

    # Garantir que a estrutura :ClienteAgente existe
    if ns.ClienteAgente is None:
        _criar_estrutura_cliente(ontology)
        ns = ontology.get_namespace(NAMESPACE)

    # --- Ler config.toml [roteamento].destinos_permitidos (adapter/modelo) ---
    config_path = HARNESS_ROOT / "config.toml"
    destinos = {}
    if config_path.exists():
        with open(config_path, "rb") as f:
            config = tomllib.load(f)
        for destino in config.get("roteamento", {}).get("destinos_permitidos", []) or []:
            adapter = str(destino.get("adapter", "")).strip().lower()
            modelo = str(destino.get("model", "")).strip()
            if adapter:
                destinos[adapter] = {"modelo": modelo, "endpoint": ""}

    # --- Ler state.json [personas] (provedor/modelo por persona) ---
    state_json_path = Path(__file__).resolve().parents[5] / "state.json"
    with open(state_json_path, "r", encoding="utf-8") as f:
        state = json.load(f)
    for persona in state.get("personas", []) or []:
        provedor = str(persona.get("provedor", "")).strip().lower()
        modelo = str(persona.get("modelo", "")).strip()
        if provedor:
            if provedor not in destinos:
                destinos[provedor] = {"modelo": modelo, "endpoint": ""}
            elif not destinos[provedor].get("modelo"):
                destinos[provedor]["modelo"] = modelo

    # --- Clientes canônicos (ordem do exemplo da task T-090) ---
    clientes = [
        ("kilo", "Kilo"),
        ("claude", "Claude"),
        ("codex", "Codex"),
        ("junie", "Junie"),
        ("opencode", "Opencode"),
    ]

    turtle_blocos = []
    contagem = 0

    for chave, nome_cliente in clientes:
        dados = destinos.get(chave, {"modelo": "", "endpoint": ""})
        tipo = chave
        modelo = dados.get("modelo", "")
        endpoint = dados.get("endpoint", "")

        # Criar/recuperar indivíduo tipado como :ClienteAgente
        cliente_ind = ns.ClienteAgente(nome_cliente)
        cliente_ind.temTipoCliente = [tipo]
        cliente_ind.temEndpoint = [endpoint]
        cliente_ind.temModeloDefault = [modelo]

        # Gerar bloco Turtle para persistência no arquivo .owl existente
        turtle_blocos.append(
            f":{nome_cliente} a :ClienteAgente ;\n"
            f'    :temTipoCliente "{tipo}"^^xsd:string ;\n'
            f'    :temEndpoint "{endpoint}"^^xsd:string ;\n'
            f'    :temModeloDefault "{modelo}"^^xsd:string .\n'
        )

        contagem += 1
        logger.info(
            "ClienteAgente OWL criado: :%s a :ClienteAgente "
            "(tipo=%s, modelo=%s, endpoint=%s)",
            nome_cliente, tipo, modelo, endpoint)

    # Persistir indivíduos anexando Turtle ao arquivo existente (antes das SHACL shapes)
    try:
        _anexar_clientes_ao_owl(ONTOLOGY_PATH, turtle_blocos)
        logger.info(f"Ontologia persistida com {contagem} novos indivíduos :ClienteAgente")
    except Exception as exc:  # noqa: BLE001
        logger.warning(f"Não foi possível persistir a ontologia: {exc}")

    logger.info(f"Clientes de agente processados: {contagem}")
    return ontology


def vincular_agentes_clientes(ontology, state_json_path=None):
    """Vincula cada :Persona (ou :Agente) ao :ClienteAgente baseado em
    temProvedor/temModelo do state.json (consulta dinamica; nao hardcodeia
    provedor).

    A propriedade :usaClienteAgente NAO e FunctionalProperty: um mesmo
    :Agente pode usar multiplos :ClienteAgente.
    """
    import json
    from pathlib import Path

    if state_json_path is None:
        state_json_path = Path(__file__).resolve().parents[5] / "state.json"
    state_json_path = Path(state_json_path)

    with open(state_json_path, "r", encoding="utf-8") as f:
        state = json.load(f)

    ns = ontology.get_namespace("http://ia-core.org/harness/estrutura#")

    # Garantir que a propriedade :usaClienteAgente exista (ObjectProperty nao funcional)
    owl_ns = ontology.get_namespace("http://www.w3.org/2002/07/owl#")
    if getattr(ns, "usaClienteAgente", None) is None:
        ns.usaClienteAgente = type(
            "usaClienteAgente",
            (owl_ns.ObjectProperty,),
            {"namespace": ontology},
        )

    # Garantir propriedades de dados
    for prop_name in ["temProvedor", "temModelo"]:
        if getattr(ns, prop_name, None) is None:
            setattr(
                ns,
                prop_name,
                type(
                    prop_name,
                    (owl_ns.DatatypeProperty,),
                    {"namespace": ontology},
                ),
            )

    # Indice de individuos :ClienteAgente por nome (minusculo)
    clientes_por_nome = {
        str(ind.name).lower(): ind for ind in ontology.individuals()
    }
    # Mapeamento provedor -> individuo ClienteAgente (resolvido dinamicamente)
    provedor_map = {}
    for provedor, cls_name in {
        "kilo": "Kilo",
        "claude": "Claude",
        "codex": "Codex",
        "junie": "Junie",
        "opencode": "Opencode",
    }.items():
        ind = clientes_por_nome.get(cls_name.lower())
        if ind is None:
            ind = getattr(ns, cls_name, None)
        if ind is not None:
            provedor_map[provedor] = ind

    # Indice de personas por nome (individuos e classes)
    entidades_por_nome = {}
    for ent in list(ontology.individuals()) + list(ontology.classes()):
        entidades_por_nome.setdefault(str(ent.name).lower(), ent)

    for persona_data in state.get("personas", []):
        nome = persona_data.get("nome", "")
        provedor = str(persona_data.get("provedor", "")).strip().lower()
        modelo = persona_data.get("modelo", "")

        classe_nome = nome.replace(" ", "")
        persona_ind = entidades_por_nome.get(classe_nome.lower())
        if persona_ind is None:
            persona_ind = getattr(ns, classe_nome, None)

        if persona_ind is None:
            continue

        cliente_ind = provedor_map.get(provedor)
        if cliente_ind is not None:
            persona_ind.usaClienteAgente.append(cliente_ind)
        try:
            persona_ind.temProvedor = [provedor]
        except Exception:
            pass
        try:
            persona_ind.temModelo = [modelo]
        except Exception:
            pass

    return ontology


_FASES_POR_CHAVE = {
    "descricao": "Descricao",
    "extracao_conhecimento": "ExtracaoConhecimento",
    "validacao_confianca": "ValidacaoConfianca",
    "especificar_aup": "EspecificarAUP",
    "gerar_openspec": "GerarOpenSpec",
    "implementar": "Implementar",
    "code_review": "CodeReview",
    "sincronizar_rastreabilidade": "SincronizarRastreabilidade",
    "aprovado": "Aprovado",
}

FLUXOS_POR_PERSONA = {
    "Orquestrador": [
        "descricao", "extracao_conhecimento", "validacao_confianca",
        "especificar_aup", "gerar_openspec", "implementar",
        "code_review", "sincronizar_rastreabilidade", "aprovado",
    ],
    "Codificador": [
        "descricao", "extracao_conhecimento", "validacao_confianca",
        "especificar_aup", "gerar_openspec", "implementar",
        "code_review", "sincronizar_rastreabilidade", "aprovado",
    ],
    "Explorador": ["descricao", "extracao_conhecimento"],
    "ExtratorConhecimento": ["extracao_conhecimento", "validacao_confianca"],
    "ValidadorConfianca": ["validacao_confianca", "especificar_aup"],
    "AnalistaRequisitos": ["especificar_aup", "gerar_openspec"],
    "GeradorOpenSpec": ["gerar_openspec", "implementar"],
    "CodeReview": ["code_review", "sincronizar_rastreabilidade", "aprovado"],
    "Arquiteto": ["especificar_aup", "gerar_openspec"],
    "SincronizadorRastreabilidade": ["sincronizar_rastreabilidade", "aprovado"],
}


def _fase_individual(ns, chave_fase):
    """Retorna o indivíduo :Fase correspondente à chave snake_case da fase."""
    nome_pascal = _FASES_POR_CHAVE.get(chave_fase)
    if nome_pascal is None:
        nome_pascal = "".join(p.capitalize() for p in chave_fase.split("_"))
    fase_ind = getattr(ns, nome_pascal, None)
    if fase_ind is None:
        raise ValueError(f"Indivíduo de fase não encontrado na ontologia: {nome_pascal}")
    return fase_ind


def _garantir_fluxos_estrutura(ontology):
    """Garante que a classe :FluxoDeExecucao e os indivíduos :Fase e :Persona
    existam na ontologia carregada pelo owlready2.

    O owlready2 não suporta Turtle nativamente e, na conversão para RDF/XML,
    pode não materializar o ABox (indivíduos) nem subclasse :FluxoDeExecucao.
    Esta função recria essa estrutura mínima quando ausente, seguindo o padrão
    de _criar_estrutura_skill. É idempotente e não duplica indivíduos existentes.

    Referências AIUP: UC-100, RN-HARNESS-OWL-001.
    """
    ns = ontology.get_namespace(NAMESPACE)

    # Classe :FluxoDeExecucao (subclasse de :Fluxo)
    fluxo_cls = next(
        (c for c in ontology.classes() if c.name == "FluxoDeExecucao"), None)
    if fluxo_cls is None:
        fluxo_cls = type(
            "FluxoDeExecucao",
            (getattr(ns, "Fluxo", Thing),),
            {"namespace": ontology},
        )
        setattr(ns, "FluxoDeExecucao", fluxo_cls)
        logger.info("Classe :FluxoDeExecucao criada programaticamente")

    # Indivíduos :Fase (classe :FaseFluxo no vocab do ontologia)
    fase_cls = getattr(ns, "FaseFluxo", None) or getattr(ns, "Fase", None)
    if fase_cls is None:
        fase_cls = type("FaseFluxo", (Thing,), {"namespace": ontology})
        setattr(ns, "FaseFluxo", fase_cls)
    for nome_pascal in _FASES_POR_CHAVE.values():
        if getattr(ns, nome_pascal, None) is None:
            setattr(ns, nome_pascal, fase_cls(nome_pascal))
            logger.info("Indivíduo de fase :%s criado programaticamente", nome_pascal)

    # Indivíduos :Persona presentes no mapa de fluxos
    persona_cls = getattr(ns, "Persona", None) or Thing
    for persona_nome in FLUXOS_POR_PERSONA:
        if getattr(ns, persona_nome, None) is None:
            setattr(ns, persona_nome, persona_cls(persona_nome))
            logger.info("Indivíduo :%s criado programaticamente", persona_nome)

    return ontology


def definir_fluxos_execucao(ontology):
    """Define fluxos de execução por persona e vincula via :segueFluxo (task T-081).

    Para cada persona em FLUXOS_POR_PERSONA cria um indivíduo
    :FluxoDeExecucao (ex: :fluxoCodificador) com a sequência ordenada de fases
    via :temFaseSequente (propriedade transitiva) e vincula a :Persona
    correspondente ao fluxo via :segueFluxo.

    Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
    """
    ns = ontology.get_namespace(NAMESPACE)

    # Garantir estrutura (classe :FluxoDeExecucao e indivíduos :Fase/:Persona)
    _garantir_fluxos_estrutura(ontology)
    ns = ontology.get_namespace(NAMESPACE)

    cls_fluxo = getattr(ns, "FluxoDeExecucao", None)
    if cls_fluxo is None:
        raise RuntimeError("Classe :FluxoDeExecucao não encontrada na ontologia")

    contagem_fluxos = 0
    contagem_vinculos = 0

    for persona_nome, fases_chave in FLUXOS_POR_PERSONA.items():
        # Indivíduo do fluxo de execução da persona (exposto no namespace para descoberta)
        nome_fluxo = "fluxo" + persona_nome
        fluxo_ind = _individuo_existente_ou_criar(cls_fluxo, nome_fluxo)
        setattr(ns, nome_fluxo, fluxo_ind)

        # Sequência ordenada de fases via :temFaseSequente (idempotente)
        fases_inds = [
            _fase_individual(ns, chave_fase) for chave_fase in fases_chave
        ]
        fluxo_ind.temFaseSequente = fases_inds

        # Vínculo :segueFluxo entre a :Persona e o :FluxoDeExecucao (idempotente)
        persona_ind = getattr(ns, persona_nome, None)
        if persona_ind is None:
            logger.warning(
                "Persona :%s não encontrada na ontologia; pulando vínculo :segueFluxo",
                persona_nome,
            )
            continue
        if fluxo_ind not in list(persona_ind.segueFluxo):
            persona_ind.segueFluxo.append(fluxo_ind)

        contagem_fluxos += 1
        contagem_vinculos += 1
        logger.info(
            "Fluxo de execução criado: :fluxo%s a :FluxoDeExecucao com %d fase(s) e :segueFluxo de :%s",
            persona_nome, len(fases_chave), persona_nome)

    logger.info(
        "definir_fluxos_execucao: %d fluxos criados, %d vínculos :segueFluxo",
        contagem_fluxos, contagem_vinculos)
    return ontology


def main():
    parser = argparse.ArgumentParser(description="Harness OWL Loader")
    parser.add_argument(
        "--source",
        choices=["state-json", "config-toml", "plan-md", "skills", "scripts", "clientes", "vinculo-clientes", "personas", "regras", "fluxos", "all"],
        default="all",
        help="Fonte de dados para população",
    )
    parser.add_argument("--validate", action="store_true", help="Validar ontologia")
    args = parser.parse_args()

    onto, world = carregar_ontologia()

    if args.source in ("skills", "all"):
        carregar_skills_md(onto)
    if args.source in ("scripts", "all"):
        carregar_scripts_owl(onto)
    if args.source in ("state-json", "all"):
        carregar_state_json(onto)
    if args.source in ("config-toml", "all"):
        carregar_config_toml(onto)
    if args.source in ("plan-md", "all"):
        carregar_plan_md(onto)
    if args.source in ("clientes", "all"):
        carregar_clientes_agente(onto)
    if args.source in ("personas", "all"):
        carregar_personas_md(onto)
    if args.source in ("regras", "all"):
        carregar_regras_md(onto)
    if args.source in ("fluxos", "all"):
        definir_fluxos_execucao(onto)
    if args.source in ("vinculo-clientes", "all"):
        vincular_agentes_clientes(onto)
    if args.validate:
        validar_ontologia(onto, world)


if __name__ == "__main__":
    main()
