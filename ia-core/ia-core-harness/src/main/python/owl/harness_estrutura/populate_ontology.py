#!/usr/bin/env python3
"""
Popula a ontologia harness-estrutura.owl com indivíduos via owlready2 API.

Não escreve XML diretamente - toda manipulação é via owlready2.
Adiciona indivíduos para:
- Personas (.agents/agents/*.md)
- Regras (.agents/rules/*.md)
- Skills (.agents/skills/*/SKILL.md)
- Scripts (scripts/*.py)
- Clientes de agente (canônicos: Kilo, Claude, Codex, Junie, Opencode)

Salva de volta em RDF/XML e valida consistência + SHACL.
"""

import sys
import os
import re
import json
from pathlib import Path

# Garantir import do harness_loader
HARNESS_ROOT = Path(__file__).resolve().parents[5]  # ia-core-harness
sys.path.insert(0, str(HARNESS_ROOT / "src" / "main" / "python"))

from owl.harness_estrutura.harness_loader import (  # noqa: E402
    carregar_ontologia,
    validar_ontologia,
    NAMESPACE,
    HARNESS_ROOT as _HR,
    AGENTS_DIR,
    SKILLS_DIR,
    _extrair_frontmatter,
    _sanitizar_iri,
    _normalizar_nome,
    _garantir_classe,
    _garantir_propriedade_dados,
    _garantir_propriedade_objeto,
    _individuo_existente_ou_criar,
    ALIAS_PERSONA,
    _criar_estrutura_skill,
    _criar_estrutura_script,
    _criar_estrutura_mudanca,
    _criar_estrutura_cliente,
    _FASES_POR_CHAVE,
)
from owlready2 import Thing, ThingClass  # noqa: E402

ONTOLOGY_PATH = str(_HR / "src" / "main" / "resources" / "ontology" / "harness-estrutura.owl")
RULES_DIR = _HR / ".agents" / "rules"
SCRIPTS_DIR = _HR / "scripts"


def _existe_individuo(cls, nome):
    """Verifica se já existe um indivíduo de cls com o nome dado."""
    if cls is None:
        return None
    try:
        for ind in cls.instances():
            if ind.name == nome:
                return ind
    except Exception:
        pass
    return None


def salvar_ontologia_rdfxml(onto, caminho_saida=None):
    """Salva a ontologia de volta para RDF/XML via owlready2 + rdflib.

    Serializa para string RDF/XML e corrige rdf:nodeID inválidos
    (valores numéricos puros não são NCNames válidos em XML) prefixando
    com 'n' antes de gravar o arquivo.
    """
    import re

    if caminho_saida is None:
        caminho_saida = ONTOLOGY_PATH

    world = onto.world
    rdf_graph = world.as_rdflib_graph()

    xml_str = rdf_graph.serialize(format="xml")

    # Corrigir rdf:nodeID="1" -> rdf:nodeID="n1" (NCName não pode começar com dígito)
    xml_str = re.sub(
        r'rdf:nodeID="(\d+)"',
        lambda m: f'rdf:nodeID="n{m.group(1)}"',
        xml_str,
    )

    with open(caminho_saida, "w", encoding="utf-8") as f:
        f.write(xml_str)

    print(f"Ontologia salva em RDF/XML: {caminho_saida}")


def _mapear_classe_persona(ns, chave_normalizada):
    """Mapeia uma chave normalizada para uma subclasse de :Persona na ontologia,
    se existir. Retorna None caso contrário."""
    candidatos = [
        chave_normalizada,
        chave_normalizada.capitalize(),
        "".join(p.capitalize() for p in chave_normalizada.split("_")),
    ]
    for cand in candidatos:
        cls = getattr(ns, cand, None)
        if cls is not None:
            try:
                for sup in cls.ancestors():
                    if sup.name == "Persona":
                        return cls
            except Exception:
                pass
    return None


def _nome_individual_persona(chave_normalizada):
    """Gera um nome de indivíduo único para persona, evitando colisão com classes."""
    pascal = "".join(p.capitalize() for p in chave_normalizada.split("_"))
    return f"persona{pascal}"


def adicionar_personas(onto):
    """Adiciona indivíduos :Persona para todos os .md em .agents/agents/."""
    ns = onto.get_namespace(NAMESPACE)
    persona_cls = _garantir_classe(onto, "Persona")

    for prop in ["temQuandoUsar", "temCategoria", "temDescricao", "temProvedor",
                 "temModelo", "temFaseAtiva"]:
        _garantir_propriedade_dados(onto, prop)

    _garantir_propriedade_objeto(onto, "usaClienteAgente")

    contagem = 0

    if not AGENTS_DIR.exists():
        print(f"  AVISO: diretório não encontrado: {AGENTS_DIR}")
        return onto

    for md_file in sorted(AGENTS_DIR.glob("*.md")):
        dados = _extrair_frontmatter(md_file)
        nome_md = dados.get("name") or md_file.stem
        chave = _normalizar_nome(nome_md)

        # Nome do indivíduo: persona<PascalCase> para evitar colisão com classes
        nome_individual = _nome_individual_persona(chave)

        when_to_use = dados.get("when_to_use") or ""
        categoria = dados.get("categoria") or ""
        descricao = dados.get("description") or ""
        fase = (dados.get("metadata") or {}).get("fase") or ""

        # Determinar classe: subclasse de Persona se existir, senão :Persona
        cls_persona = _mapear_classe_persona(ns, chave)
        if cls_persona is None:
            cls_persona = persona_cls

        # Idempotente: reutiliza se já existir
        existente = _existe_individuo(cls_persona, nome_individual)
        if existente is not None:
            persona_ind = existente
        else:
            persona_ind = cls_persona(nome_individual)

        try:
            if when_to_use:
                persona_ind.temQuandoUsar = [when_to_use]
        except Exception:
            pass
        try:
            if categoria:
                persona_ind.temCategoria = [categoria]
        except Exception:
            pass
        try:
            if descricao:
                persona_ind.temDescricao = [descricao]
        except Exception:
            pass
        try:
            if fase:
                persona_ind.temFaseAtiva = [fase]
        except Exception:
            pass

        contagem += 1
        cls_name = cls_persona.name if hasattr(cls_persona, "name") else "Persona"
        print(f"  Persona: :{nome_individual} a :{cls_name} (categoria={categoria}, fase={fase})")

    print(f"  Personas processadas: {contagem}")
    return onto


def adicionar_regras(onto):
    """Adiciona indivíduos :Regra para todos os .md em .agents/rules/."""
    ns = onto.get_namespace(NAMESPACE)
    regra_cls = _garantir_classe(onto, "Regra")
    negocio_cls = _garantir_classe(onto, "RegraNegocio")
    governanca_cls = _garantir_classe(onto, "RegraGovernanca")
    seguranca_cls = _garantir_classe(onto, "RegraSeguranca")

    for prop in ["temDescricao", "temVersao", "temSeveridade"]:
        _garantir_propriedade_dados(onto, prop)

    contagem = 0

    if not RULES_DIR.exists():
        print(f"  AVISO: diretório não encontrado: {RULES_DIR}")
        return onto

    for md_file in sorted(RULES_DIR.glob("*.md")):
        conteudo = md_file.read_text(encoding="utf-8")
        nome_rule = md_file.stem
        nome_individual = _sanitizar_iri(nome_rule)

        dados = _extrair_frontmatter(md_file)
        descricao = dados.get("description", "")
        if not descricao:
            m = re.search(r"^# (.+)$", conteudo, re.MULTILINE)
            descricao = m.group(1).strip() if m else nome_rule

        texto = f"{nome_rule} {descricao}".lower()
        if any(k in texto for k in ["seguran", "jwt", "autentic", "bug", "defeito", "protecao"]):
            cls_regra = seguranca_cls
            nome_categoria = "RegraSeguranca"
        elif any(k in texto for k in ["ontologia", "estrutura", "negocio"]):
            cls_regra = negocio_cls
            nome_categoria = "RegraNegocio"
        else:
            cls_regra = governanca_cls
            nome_categoria = "RegraGovernanca"

        existente = _existe_individuo(cls_regra, nome_individual)
        if existente is not None:
            regra_ind = existente
        else:
            regra_ind = cls_regra(nome_individual)

        try:
            regra_ind.temDescricao = [descricao]
        except Exception:
            pass
        try:
            regra_ind.temVersao = [dados.get("schema_version", "1.0")]
        except Exception:
            pass
        try:
            regra_ind.temSeveridade = ["HIGH"]
        except Exception:
            pass

        contagem += 1
        print(f"  Regra: :{nome_individual} a :{nome_categoria} (descricao={descricao[:60]}...)")

    print(f"  Regras processadas: {contagem}")
    return onto


def adicionar_skills(onto):
    """Adiciona indivíduos :Skill para todas as SKILL.md em .agents/skills/."""
    ns = onto.get_namespace(NAMESPACE)

    if ns.Skill is None:
        _criar_estrutura_skill(onto)
        ns = onto.get_namespace(NAMESPACE)

    skill_cls = ns.Skill

    for prop in ["temSchemaVersion", "temProtocolo", "temCategoria",
                 "temQuandoUsar", "temDescricao"]:
        _garantir_propriedade_dados(onto, prop)

    criado = {}
    contagem = 0
    por_hierarquia = {}

    if not SKILLS_DIR.exists():
        print(f"  AVISO: diretório não encontrado: {SKILLS_DIR}")
        return onto

    for skill_file in sorted(SKILLS_DIR.glob("*/SKILL.md")):
        nome_dir = skill_file.parent.name
        dados = _extrair_frontmatter(skill_file)

        nome_skill = dados.get("name", nome_dir)
        descricao = dados.get("description", "")
        categoria = dados.get("categoria", dados.get("category", ""))
        schema_version = dados.get("schema_version", dados.get("version", "1.0"))
        protocolo = dados.get("protocol", "skill")
        when_to_use = dados.get("when_to_use", "")

        nome_lower = nome_skill.lower()
        texto = f"{nome_lower} {descricao or ''} {categoria or ''}".lower()

        if nome_lower.startswith("openspec") or nome_lower == "migrate-openspec-to-aup":
            hierarquia = "SkillOpenSpec"
        elif "alethe" in nome_lower or "delegate-tasks" in nome_lower or nome_lower == "kilo-config":
            hierarquia = "SkillAlethe"
        elif (nome_lower.startswith("reverse-engineer")
              or nome_lower.startswith("extract-knowledge")
              or nome_lower.startswith("identifying-and-fixing")
              or nome_lower.startswith("refactoring-with")):
            hierarquia = "SkillReversa"
        elif (nome_lower == "tdd" or nome_lower.startswith("java-junit")
              or nome_lower.startswith("spring-boot-testing")
              or nome_lower.startswith("mutation-testing")
              or nome_lower.endswith("-test")
              or nome_lower == "run-tests"
              or nome_lower == "coverage"
              or nome_lower == "webapp-testing"):
            hierarquia = "SkillTDD"
        else:
            hierarquia = "SkillAIUP"

        iri_nome = _sanitizar_iri(nome_skill)

        # Obter classe hierárquica
        classe_hierarquia = None
        for cls_cand in onto.classes():
            if cls_cand.name == hierarquia:
                classe_hierarquia = cls_cand
                break
        if classe_hierarquia is None:
            classe_hierarquia = type(hierarquia, (skill_cls,), {"namespace": onto})

        existente = _existe_individuo(classe_hierarquia, iri_nome)
        if existente is not None:
            skill_ind = existente
        else:
            skill_ind = classe_hierarquia(iri_nome)

        try:
            skill_ind.temSchemaVersion = [str(schema_version)]
        except Exception:
            pass
        try:
            skill_ind.temProtocolo = [str(protocolo)]
        except Exception:
            pass
        try:
            skill_ind.temCategoria = [str(categoria or hierarquia.replace("Skill", "").lower())]
        except Exception:
            pass
        try:
            if when_to_use:
                skill_ind.temQuandoUsar = [when_to_use]
        except Exception:
            pass
        try:
            if descricao:
                skill_ind.temDescricao = [descricao]
        except Exception:
            pass

        contagem += 1
        por_hierarquia[hierarquia] = por_hierarquia.get(hierarquia, 0) + 1
        print(f"  Skill: :{iri_nome} a :{hierarquia}")

    print(f"  Skills processadas: {contagem} | " +
          ", ".join(f"{k}={v}" for k, v in sorted(por_hierarquia.items())))
    return onto


def adicionar_scripts(onto):
    """Adiciona indivíduos :ScriptPython para todos os .py em scripts/."""
    ns = onto.get_namespace(NAMESPACE)

    if ns.Script is None or ns.ScriptPython is None:
        _criar_estrutura_script(onto)
        ns = onto.get_namespace(NAMESPACE)

    script_cls = getattr(ns, "ScriptPython", None)
    if script_cls is None or not hasattr(script_cls, "subclasses"):
        script_cls = ns.Script

    for prop in ["temTipoScript", "temComandoExecucao", "temConteudoScript",
                 "temCaminhoArquivo"]:
        _garantir_propriedade_dados(onto, prop)

    _garantir_propriedade_objeto(onto, "temScript")

    # Indexar skills existentes para vínculo :temScript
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

    if not SCRIPTS_DIR.exists():
        print(f"  AVISO: diretório não encontrado: {SCRIPTS_DIR}")
        return onto

    contagem = 0
    vinculados = 0

    for script_file in sorted(SCRIPTS_DIR.glob("*.py")):
        nome_script = script_file.stem
        iri_nome = _sanitizar_iri(nome_script)

        try:
            with open(script_file, "r", encoding="utf-8") as f:
                conteudo = f.read()
        except OSError as exc:
            print(f"  AVISO: não foi possível ler {script_file}: {exc}")
            continue

        comando_execucao = f"python3 <<'SCRIPT'\n{conteudo}\nSCRIPT"

        existente = _existe_individuo(script_cls, iri_nome)
        if existente is not None:
            script_ind = existente
        else:
            script_ind = script_cls(iri_nome)

        try:
            script_ind.temTipoScript = ["python"]
        except Exception:
            pass
        try:
            script_ind.temComandoExecucao = [comando_execucao]
        except Exception:
            pass
        try:
            script_ind.temConteudoScript = [conteudo]
        except Exception:
            pass
        try:
            script_ind.temCaminhoArquivo = [str(script_file)]
        except Exception:
            pass

        skill_ind = skills_por_nome.get(iri_nome)
        if skill_ind is not None:
            try:
                if script_ind not in list(skill_ind.temScript):
                    skill_ind.temScript.append(script_ind)
                    vinculados += 1
            except Exception:
                pass

        contagem += 1
        print(f"  Script: :{iri_nome} a :ScriptPython")

    print(f"  Scripts processados: {contagem} | vinculados a skills: {vinculados}")
    return onto


def adicionar_clientes(onto):
    """Adiciona indivíduos :ClienteAgente para os 5 clientes canônicos."""
    ns = onto.get_namespace(NAMESPACE)

    if ns.ClienteAgente is None:
        _criar_estrutura_cliente(onto)
        ns = onto.get_namespace(NAMESPACE)

    for prop in ["temTipoCliente", "temEndpoint", "temModeloDefault"]:
        _garantir_propriedade_dados(onto, prop)

    _garantir_propriedade_objeto(onto, "temTipoClienteAssociado")

    clientes = [
        ("kilo", "Kilo", "kilo-auto/free"),
        ("claude", "Claude", "claude-3-5-sonnet"),
        ("codex", "Codex", "codex"),
        ("junie", "Junie", "junie-lite"),
        ("opencode", "Opencode", "ollama/sam860/jamba-reasoning:3b"),
    ]

    contagem = 0
    for chave, nome_cliente, modelo in clientes:
        existente = _existe_individuo(ns.ClienteAgente, nome_cliente)
        if existente is not None:
            cliente_ind = existente
        else:
            cliente_ind = ns.ClienteAgente(nome_cliente)

        try:
            cliente_ind.temTipoCliente = [chave]
        except Exception:
            pass
        try:
            cliente_ind.temModeloDefault = [modelo]
        except Exception:
            pass
        try:
            cliente_ind.temEndpoint = [""]
        except Exception:
            pass

        tipo_ind = getattr(ns, f"Tipo{chave.capitalize()}", None)
        if tipo_ind is not None:
            try:
                cliente_ind.temTipoClienteAssociado.append(tipo_ind)
            except Exception:
                pass

        contagem += 1
        print(f"  ClienteAgente: :{nome_cliente} a :ClienteAgente (modelo={modelo})")

    print(f"  Clientes processados: {contagem}")
    return onto


def main():
    print("=== Carregando ontologia ===")
    onto, world = carregar_ontologia()

    print("\n=== Adicionando personas ===")
    onto = adicionar_personas(onto)

    print("\n=== Adicionando regras ===")
    onto = adicionar_regras(onto)

    print("\n=== Adicionando skills ===")
    onto = adicionar_skills(onto)

    print("\n=== Adicionando scripts ===")
    onto = adicionar_scripts(onto)

    print("\n=== Adicionando clientes ===")
    onto = adicionar_clientes(onto)

    print("\n=== Salvando ontologia em RDF/XML ===")
    salvar_ontologia_rdfxml(onto)

    print("\n=== Validando ontologia ===")
    resultado = validar_ontologia(onto, world)
    print(f"  Classes: {resultado['classes']}")
    print(f"  Propriedades objeto: {resultado['object_properties']}")
    print(f"  Propriedades de dados: {resultado['data_properties']}")
    print(f"  Indivíduos: {resultado['individuals']}")
    print(f"  Consistente: {resultado['consistente']}")
    print(f"  SHACL válido: {resultado['shacl_valid']}")
    print(f"  Válido: {resultado['valid']}")

    print("\n=== Concluído ===")


if __name__ == "__main__":
    main()
