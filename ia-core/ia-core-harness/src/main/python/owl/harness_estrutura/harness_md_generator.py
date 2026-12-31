#!/usr/bin/env python3
"""Harness MD Generator - gera arquivos Markdown das personas a partir do OWL (D-17).

A ontologia ``harness-estrutura.owl`` é a fonte de verdade semântica; os
arquivos ``*.md`` das personas são artefatos derivados gerados por este script
para consumo por ferramentas que esperam Markdown (AGENTS.md, HARNESS.md,
config.toml).

Cada Markdown gerado contém:
- nome da persona;
- fase ativa (``:temFaseAtiva``);
- skills associadas (``:temSkill`` explícito ou, na ausência deste, skills
  cujo ``:temFase`` corresponde à fase ativa da persona);
- scripts vinculados às skills via ``:temScript`` (quando presentes);
- fluxo de execução (``:segueFluxo``) quando definido.

Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
Docs: docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md,
      docs/business-rules/RN-HARNESS-OWL-001.md,
      docs/test_cases/TC-HARNESS-OWL-001.md
"""

from __future__ import annotations

import argparse
import logging
import re
import sys
from pathlib import Path
from typing import Any

from rdflib import Graph  # noqa: F401  (disponibilidade verificada indiretamente)

try:
    from harness_loader import HARNESS_ROOT, carregar_ontologia
except ImportError:  # pragma: no cover - permite import quando executado como módulo
    from .harness_loader import HARNESS_ROOT, carregar_ontologia

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

# Skill conectada a este gerador (documentação derivada da ontologia).
SKILL_CONECTADA = ":SkillAIUP"

# Diretório padrão de saída dos Markdown derivados.
DEFAULT_OUTPUT_DIR = HARNESS_ROOT / "generated" / "personas"

_NAMES_SKILL = {
    "Skill",
    "SkillReversa",
    "SkillAIUP",
    "SkillOpenSpec",
    "SkillAlethe",
    "SkillTDD",
}


def _nomes_classes(individuo: Any) -> set[str]:
    """Retorna os nomes das classes das quais o indivíduo é instância."""
    nomes: set[str] = set()
    try:
        tipos = individuo.is_a
    except Exception:  # pragma: no cover - defensivo
        return nomes
    if not isinstance(tipos, (list, tuple, set)):
        tipos = [tipos]
    for tipo in tipos:
        nome = getattr(tipo, "name", None)
        if nome:
            nomes.add(str(nome))
    return nomes


def _valores(individuo: Any, propriedade: str) -> list[Any]:
    """Lê uma propriedade owlready2 de forma tolerante a ausência."""
    try:
        valor = getattr(individuo, propriedade, None)
    except Exception:  # pragma: no cover - defensivo
        return []
    if valor is None:
        return []
    if isinstance(valor, (list, tuple, set)):
        return list(valor)
    return [valor]


def _texto_unico(individuo: Any, propriedade: str) -> str:
    valores = _valores(individuo, propriedade)
    if not valores:
        return ""
    return str(valores[0])


def _slug(valor: str) -> str:
    """Converte o nome da persona em nome de arquivo seguro."""
    limpo = re.sub(r"[^A-Za-z0-9_-]+", "_", valor.strip()).strip("_")
    return limpo or "persona"


def _coletar_skills(ontology: Any) -> list[dict[str, Any]]:
    """Coleta os indivíduos :Skill (e subclasses) da ontologia."""
    skills: list[dict[str, Any]] = []
    vistos: set[str] = set()
    for ind in ontology.individuals():
        nomes = _nomes_classes(ind)
        if not (nomes & _NAMES_SKILL):
            continue
        if ind.name in vistos:
            continue
        vistos.add(ind.name)
        scripts = [
            str(s.name) for s in _valores(ind, "temScript") if getattr(s, "name", None)
        ]
        skills.append(
            {
                "nome": str(ind.name),
                "fase": _texto_unico(ind, "temFase"),
                "categoria": _texto_unico(ind, "temCategoria"),
                "protocolo": _texto_unico(ind, "temProtocolo"),
                "scripts": sorted(set(scripts)),
            }
        )
    skills.sort(key=lambda s: s["nome"].lower())
    return skills


def _resolver_skills_persona(
    persona_ind: Any, fase_ativa: str, skills: list[dict[str, Any]]
) -> list[dict[str, Any]]:
    """Resolve skills associadas à persona.

    Prioriza o vínculo explícito ``:temSkill``. Quando a persona ainda não
    possui vínculo explícito (ontologias legadas), deriva pela fase ativa
    comparando com o ``:temFase`` de cada skill.
    """
    explicitas = [
        str(s.name)
        for s in _valores(persona_ind, "temSkill")
        if getattr(s, "name", None)
    ]
    if explicitas:
        nomes = set(explicitas)
        return [s for s in skills if s["nome"] in nomes]

    fases = [f.strip() for f in re.split(r"\|", fase_ativa or "") if f.strip()]
    if not fases:
        return []
    if "todas" in [f.lower() for f in fases]:
        return list(skills)
    fases_set = set(fases)
    return [s for s in skills if s["fase"] in fases_set]


def _resolver_fluxo(persona_ind: Any) -> dict[str, Any]:
    """Retorna o fluxo de execução seguido pela persona, quando existir."""
    fluxos = _valores(persona_ind, "segueFluxo")
    if not fluxos:
        return {"nome": "", "fases": []}
    fluxo = fluxos[0]
    fases = []
    for fase in _valores(fluxo, "temFaseSequente"):
        nome = getattr(fase, "name", None)
        if nome:
            fases.append(str(nome))
    return {"nome": str(getattr(fluxo, "name", "")), "fases": fases}


def listar_personas(ontology: Any) -> list[dict[str, Any]]:
    """Extrai as personas e seus dados derivados da ontologia carregada."""
    skills = _coletar_skills(ontology)
    personas: list[dict[str, Any]] = []
    vistos: set[str] = set()
    for ind in ontology.individuals():
        if "Persona" not in _nomes_classes(ind):
            continue
        if ind.name in vistos:
            continue
        vistos.add(ind.name)
        fase_ativa = _texto_unico(ind, "temFaseAtiva")
        skills_persona = _resolver_skills_persona(ind, fase_ativa, skills)
        scripts: set[str] = set()
        for skill in skills_persona:
            scripts.update(skill["scripts"])
        personas.append(
            {
                "nome": str(ind.name),
                "fase_ativa": fase_ativa,
                "categoria": _texto_unico(ind, "temCategoria"),
                "provedor": _texto_unico(ind, "temProvedor"),
                "modelo": _texto_unico(ind, "temModelo"),
                "quando_usar": _texto_unico(ind, "temQuandoUsar"),
                "skills": skills_persona,
                "scripts": sorted(scripts),
                "fluxo": _resolver_fluxo(ind),
            }
        )
    personas.sort(key=lambda p: p["nome"].lower())
    return personas


def gerar_markdown_persona(persona: dict[str, Any]) -> str:
    """Gera o conteúdo Markdown de uma persona a partir dos dados OWL."""
    linhas: list[str] = []
    linhas.append(f"# Persona: {persona['nome']}")
    linhas.append("")
    linhas.append(
        "> Arquivo derivado gerado por `harness_md_generator.py` a partir de "
        "`harness-estrutura.owl` (D-17). A ontologia OWL é a fonte de verdade; "
        "não edite manualmente."
    )
    linhas.append("")
    linhas.append("## Identidade")
    linhas.append("")
    linhas.append(f"- **Nome:** {persona['nome']}")
    linhas.append(f"- **Fase ativa:** {persona.get('fase_ativa') or '-'}")
    if persona.get("categoria"):
        linhas.append(f"- **Categoria:** {persona['categoria']}")
    if persona.get("provedor"):
        linhas.append(f"- **Provedor:** {persona['provedor']}")
    if persona.get("modelo"):
        linhas.append(f"- **Modelo:** {persona['modelo']}")
    linhas.append("")

    if persona.get("quando_usar"):
        linhas.append("## Quando Usar")
        linhas.append("")
        linhas.append(str(persona["quando_usar"]))
        linhas.append("")

    linhas.append("## Skills Associadas")
    linhas.append("")
    skills = persona.get("skills") or []
    if skills:
        for skill in skills:
            fase = f" (fase: {skill['fase']})" if skill.get("fase") else ""
            linhas.append(f"- **{skill['nome']}**{fase}")
    else:
        linhas.append("- Nenhuma skill associada na ontologia.")
    linhas.append("")

    scripts = persona.get("scripts") or []
    if scripts:
        linhas.append("## Scripts")
        linhas.append("")
        for script in scripts:
            linhas.append(f"- `{script}`")
        linhas.append("")

    fluxo = persona.get("fluxo") or {}
    if fluxo.get("nome"):
        linhas.append("## Fluxo de Execução")
        linhas.append("")
        linhas.append(f"- **Fluxo:** `{fluxo['nome']}`")
        if fluxo.get("fases"):
            linhas.append(f"- **Fases:** {' → '.join(fluxo['fases'])}")
        linhas.append("")

    return "\n".join(linhas).rstrip() + "\n"


def gerar_mds_personas(
    ontology: Any, output_dir: Path | str | None = None
) -> list[Path]:
    """Gera um arquivo ``.md`` por persona a partir da ontologia.

    Retorna a lista de caminhos gerados, ordenada.
    """
    destino = Path(output_dir) if output_dir is not None else DEFAULT_OUTPUT_DIR
    destino.mkdir(parents=True, exist_ok=True)

    caminhos: list[Path] = []
    personas = listar_personas(ontology)
    for persona in personas:
        caminho = destino / f"{_slug(persona['nome'])}.md"
        caminho.write_text(gerar_markdown_persona(persona), encoding="utf-8")
        caminhos.append(caminho)
        logger.info("Markdown da persona gerado: %s", caminho)
    logger.info("Personas convertidas em Markdown: %d (%s)", len(caminhos), destino)
    return sorted(caminhos)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(
        description="Gera Markdown das personas a partir da ontologia OWL (D-17)."
    )
    parser.add_argument(
        "--output-dir",
        type=Path,
        default=DEFAULT_OUTPUT_DIR,
        help="Diretório de saída dos arquivos .md das personas",
    )
    parser.add_argument(
        "--persona",
        default=None,
        help="Gera somente a persona informada (nome do indivíduo OWL)",
    )
    args = parser.parse_args(argv)

    onto, _world = carregar_ontologia()
    if args.persona:
        personas = [p for p in listar_personas(onto) if p["nome"] == args.persona]
        if not personas:
            logger.error("Persona não encontrada na ontologia: %s", args.persona)
            return 1
        args.output_dir.mkdir(parents=True, exist_ok=True)
        for persona in personas:
            caminho = args.output_dir / f"{_slug(persona['nome'])}.md"
            caminho.write_text(gerar_markdown_persona(persona), encoding="utf-8")
            logger.info("Markdown gerado: %s", caminho)
    else:
        gerar_mds_personas(onto, args.output_dir)
    logger.info("Skill conectada: %s", SKILL_CONECTADA)
    return 0


if __name__ == "__main__":
    sys.exit(main())
