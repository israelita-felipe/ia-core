#!/usr/bin/env python3
"""
Harness Config Generator - gera configurações globais do harness a partir da
ontologia ``harness-estrutura.owl`` (OWL 2 DL) como fonte canônica (D-16, D-17).

Inverte a direção do ``harness_loader.py``: em vez de ler MD/JSON/TOML e
popular OWL, este script lê a ontologia OWL e emite:

1. ``config.toml`` — seções [personas], [roteamento], [fluxo], [validacao],
   [paths], [ferramentas] derivadas de :Persona, :ClienteAgente, :FaseFluxo,
   :ClassificacaoTarefa, :ClassificacaoBlastRadius.
2. ``.agents/skills/<nome>/SKILL.md`` — um por indivíduo :Skill, com
   frontmatter YAML (name, description, when_to_use, schema_version, protocol,
   category, fase).
3. ``.agents/rules/<nome>.md`` — um por indivíduo :Regra, com frontmatter YAML
   (name, description, category, schema_version, protocol).

A ontologia OWL é a fonte de verdade; os arquivos emitidos são artefatos
derivados. Não edite manualmente os arquivos gerados; modifique a ontologia e
reexecute este script.

Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
Design: docs/architecture/decisions/ (D-16, D-17).
"""

from __future__ import annotations

import argparse
import logging
import re
import sys
from pathlib import Path
from typing import Any

try:
    from harness_loader import (  # type: ignore[import-not-found]
        HARNESS_ROOT,
        carregar_ontologia,
        NAMESPACE,
        _normalizar_nome,
        _sanitizar_iri,
    )
except ImportError:  # pragma: no cover - permite execucao como modulo
    from .harness_loader import (  # type: ignore[import-not-found]
        HARNESS_ROOT,
        carregar_ontologia,
        NAMESPACE,
        _normalizar_nome,
        _sanitizar_iri,
    )

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

# Diretorios de saida (raiz do harness ia-core-harness).
CONFIG_TOML_PATH = HARNESS_ROOT / "config.toml"
SKILLS_DIR = HARNESS_ROOT / ".agents" / "skills"
RULES_DIR = HARNESS_ROOT / ".agents" / "rules"

# Mapeamento de nome PascalCase -> chave snake_case para [personas].
_ALIAS_CHAVE_PERSONA = {
    "Orquestrador": "orquestrador",
    "Explorador": "explorador",
    "ExtratorConhecimento": "extrator_conhecimento",
    "ValidadorConfianca": "validador_confianca",
    "AnalistaRequisitos": "analista",
    "GeradorOpenSpec": "gerador_openspec",
    "Codificador": "codificador",
    "CodeReview": "codereview",
    "Arquiteto": "arquiteto",
    "SincronizadorRastreabilidade": "sincronizador_rastreabilidade",
}

# Ordem canonica das fases do fluxo (config.toml [fluxo].fases).
_FASES_CANONICAS = [
    "descricao",
    "extracao_conhecimento",
    "validacao_confianca",
    "especificar_aup",
    "gerar_openspec",
    "implementar",
    "code_review",
    "sincronizar_rastreabilidade",
    "aprovado",
]


def _nomes_classes(individuo: Any) -> set[str]:
    nomes: set[str] = set()
    try:
        tipos = individuo.is_a
    except Exception:
        return nomes
    if not isinstance(tipos, (list, tuple, set)):
        tipos = [tipos]
    for tipo in tipos:
        nome = getattr(tipo, "name", None)
        if nome:
            nomes.add(str(nome))
    return nomes


def _valores(individuo: Any, propriedade: str) -> list[Any]:
    try:
        valor = getattr(individuo, propriedade, None)
    except Exception:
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


def _escapar_toml(valor: str) -> str:
    return valor.replace("\\", "\\\\").replace('"', '\\"')


def _chave_persona(nome_pascal: str) -> str:
    if nome_pascal in _ALIAS_CHAVE_PERSONA:
        return _ALIAS_CHAVE_PERSONA[nome_pascal]
    return _normalizar_nome(nome_pascal)


def _nome_arquivo_skill(nome_skill: str) -> str:
    """Nome do diretorio da skill em kebab-case."""
    partes = re.split(r"[-_\s]+", nome_skill.strip())
    return "-".join(p.lower() for p in partes if p)


def _nome_arquivo_regra(nome_regra: str) -> str:
    """Nome do arquivo da regra em kebab-case."""
    partes = re.split(r"[-_\s]+", nome_regra.strip())
    return "-".join(p.lower() for p in partes if p)


def _coletar_personas(ontology: Any) -> list[dict[str, Any]]:
    personas: list[dict[str, Any]] = []
    vistos: set[str] = set()
    for ind in ontology.individuals():
        if "Persona" not in _nomes_classes(ind):
            continue
        if ind.name in vistos:
            continue
        vistos.add(ind.name)
        personas.append(
            {
                "nome": str(ind.name),
                "chave": _chave_persona(str(ind.name)),
                "papel": _texto_unico(ind, "temCategoria") or str(ind.name),
                "fase": _texto_unico(ind, "temFaseAtiva"),
                "provedor": _texto_unico(ind, "temProvedor"),
                "modelo": _texto_unico(ind, "temModelo"),
                "quando_usar": _texto_unico(ind, "temQuandoUsar"),
            }
        )
    personas.sort(key=lambda p: p["chave"])
    return personas


def _coletar_clientes(ontology: Any) -> list[dict[str, Any]]:
    clientes: list[dict[str, Any]] = []
    vistos: set[str] = set()
    for ind in ontology.individuals():
        if "ClienteAgente" not in _nomes_classes(ind):
            continue
        if ind.name in vistos:
            continue
        vistos.add(ind.name)
        clientes.append(
            {
                "nome": str(ind.name),
                "adapter": _texto_unico(ind, "temTipoCliente"),
                "modelo": _texto_unico(ind, "temModeloDefault"),
                "endpoint": _texto_unico(ind, "temEndpoint"),
            }
        )
    clientes.sort(key=lambda c: c["nome"])
    return clientes


def _coletar_skills(ontology: Any) -> list[dict[str, Any]]:
    _NAMES_SKILL = {
        "Skill",
        "SkillReversa",
        "SkillAIUP",
        "SkillOpenSpec",
        "SkillAlethe",
        "SkillTDD",
    }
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
                "descricao": _texto_unico(ind, "temDescricao"),
                "quando_usar": _texto_unico(ind, "temQuandoUsar"),
                "categoria": _texto_unico(ind, "temCategoria"),
                "protocolo": _texto_unico(ind, "temProtocolo"),
                "schema_version": _texto_unico(ind, "temSchemaVersion") or "1",
                "fase": _texto_unico(ind, "temFase"),
                "scripts": sorted(set(scripts)),
            }
        )
    skills.sort(key=lambda s: s["nome"].lower())
    return skills


def _coletar_regras(ontology: Any) -> list[dict[str, Any]]:
    _NAMES_REGRA = {"Regra", "RegraNegocio", "RegraGovernanca", "RegraSeguranca"}
    regras: list[dict[str, Any]] = []
    vistos: set[str] = set()
    for ind in ontology.individuals():
        nomes = _nomes_classes(ind)
        if not (nomes & _NAMES_REGRA):
            continue
        if ind.name in vistos:
            continue
        vistos.add(ind.name)
        regras.append(
            {
                "nome": str(ind.name),
                "descricao": _texto_unico(ind, "temDescricao"),
                "categoria": _texto_unico(ind, "temCategoria") or "governanca",
                "schema_version": _texto_unico(ind, "temSchemaVersion") or "1",
                "protocolo": _texto_unico(ind, "temProtocolo") or "rules",
                "severidade": _texto_unico(ind, "temSeveridade") or "HIGH",
            }
        )
    regras.sort(key=lambda r: r["nome"].lower())
    return regras


def _coletar_fases(ontology: Any) -> list[str]:
    fases: list[str] = []
    vistos: set[str] = set()
    for ind in ontology.individuals():
        if "FaseFluxo" not in _nomes_classes(ind):
            continue
        if ind.name in vistos:
            continue
        vistos.add(ind.name)
        fases.append(str(ind.name))
    # Ordenar por ordem canonica quando possivel.
    def ordem(nome: str) -> int:
        lower = nome.lower()
        for i, canon in enumerate(_FASES_CANONICAS):
            if lower == canon or lower == "".join(p.capitalize() for p in canon.split("_")):
                return i
        return 999
    fases.sort(key=ordem)
    return fases


def gerar_config_toml(
    ontology: Any,
    caminho_saida: Path | str | None = None,
) -> Path:
    """Gera config.toml a partir da ontologia OWL."""
    destino = Path(caminho_saida) if caminho_saida else CONFIG_TOML_PATH
    personas = _coletar_personas(ontology)
    clientes = _coletar_clientes(ontology)
    fases = _coletar_fases(ontology)

    linhas: list[str] = []
    linhas.append("# Configuracao gerada a partir da ontologia harness-estrutura.owl")
    linhas.append("# Fonte de verdade: OWL 2 DL (harness-estrutura.owl)")
    linhas.append("# Arquivo derivado - nao edite manualmente. Modifique a ontologia e reexecute.")
    linhas.append("")

    # [projeto]
    linhas.append("[projeto]")
    linhas.append('nome = "ia-core"')
    linhas.append('versao = "1.0.0"')
    linhas.append('descricao = "Framework base para agentes LLM, orquestracao Alethe, OpenSpec e AIUP"')
    linhas.append('raiz = "/home/israel/git/ia-core-apps/ia-core/ia-core-harness"')
    linhas.append('linguagem_principal = "Java"')
    linhas.append('versao_java = "25"')
    linhas.append('framework_principal = "Spring Boot 4.x"')
    linhas.append('build_tool = "Maven"')
    linhas.append("")

    # [extracao]
    linhas.append("[extracao]")
    linhas.append('modo = "nao_destrutivo"')
    linhas.append("pastas_permitidas_escrita = [")
    for p in ["docs/", "openspec/", "rastreabilidade/", "state.json", "status.json", "config.toml", "plan.md"]:
        linhas.append(f'  "{p}",')
    linhas.append("]")
    linhas.append("")
    linhas.append("modulos_alvo = [")
    for m in ["ia-core-harness", "ia-core-llm-service", "ia-core-test", "ia-core-model", "ia-core-service"]:
        linhas.append(f'  "{m}",')
    linhas.append("]")
    linhas.append("")
    linhas.append('profundidade_maxima = 10')
    linhas.append('extensoes_analise = [".java", ".md", ".xml", ".yml", ".yaml", ".toml", ".sh", ".py", ".js", ".ts"]')
    linhas.append("")

    # [personas]
    linhas.append("[personas]")
    linhas.append("# Configuracao das personas do fluxo (fonte: ontologia OWL :Persona)")
    for p in personas:
        linhas.append(
            f'{p["chave"]} = {{ papel = "{_escapar_toml(p["papel"])}", fase = "{_escapar_toml(p["fase"])}" }}'
        )
    linhas.append("")

    # [roteamento]
    linhas.append("[roteamento]")
    linhas.append("# Todas as tarefas usam Alethe global")
    linhas.append('alethe_config_xdg = "${XDG_CONFIG_HOME}/alethe"')
    linhas.append('alethe_config_padrao = "~/.config/alethe"')
    linhas.append('alethe_skill_global = "~/.agents/skills/alethe"')
    linhas.append('dispatcher = "alethe"')
    linhas.append('falhar_se_global_ausente = true')
    linhas.append('classificacao_obrigatoria_antes_de_cada_despacho = true')
    linhas.append('classificacoes_permitidas = ["baixa", "media", "alta", "critica"]')
    linhas.append("destinos_permitidos = [")
    for c in clientes:
        linhas.append(
            f'  {{ adapter = "{_escapar_toml(c["adapter"])}", model = "{_escapar_toml(c["modelo"])}" }},'
        )
    linhas.append("]")
    linhas.append('max_niveis_delegacao_aninhada = 1')
    linhas.append('aguardar_resultado_subtarefa = true')
    linhas.append('subtarefas_via_alethe = true')
    linhas.append('subagentes_diretos_de_provedor = false')
    linhas.append("")

    # [fluxo]
    linhas.append("[fluxo]")
    linhas.append("# Fases do fluxo de extracao (ordem obrigatoria, fonte: ontologia OWL :FaseFluxo)")
    linhas.append("fases = [")
    for f in fases:
        linhas.append(f'  "{f}",')
    linhas.append("]")
    linhas.append("")
    linhas.append('# Controle de sessao (RN-ENG-006)')
    linhas.append('aguardar_continuar_entre_fases = true')
    linhas.append('# Dry-run obrigatorio (RN-ENG-007)')
    linhas.append('dry_run_obrigatorio = true')
    linhas.append('# Proibicao de commit por workers (RN-ENG-008)')
    linhas.append('workers_nao_commitam = true')
    linhas.append("")

    # [rastreabilidade]
    linhas.append("[rastreabilidade]")
    linhas.append('arquivo_spec_impact = "rastreabilidade/spec-impact-matrix.md"')
    linhas.append('arquivo_code_spec = "rastreabilidade/code-spec-matrix.md"')
    linhas.append('colunas_spec_impact = ["Spec ID", "Arquivo de Codigo", "Linha", "Nivel de Confianca"]')
    linhas.append('colunas_code_spec = ["Arquivo de Codigo", "Spec ID", "Nivel de Confianca"]')
    linhas.append('atualizacao_automatica = true')
    linhas.append('validar_consistencia = true')
    linhas.append("")

    # [confianca]
    linhas.append("[confianca]")
    linhas.append('niveis = [')
    linhas.append('  { codigo = "confirmado", emoji = "🟢", label = "CONFIRMED", descricao = "Extraida diretamente do codigo com arquivo e linha" },')
    linhas.append('  { codigo = "inferido", emoji = "🟡", label = "INFERRED", descricao = "Deduzida de padroes, pode estar incorreta" },')
    linhas.append('  { codigo = "gap", emoji = "🔴", label = "GAP", descricao = "Nao determinavel do codigo, requer validacao humana" },')
    linhas.append("]")
    linhas.append('gap_requer_validacao_humana = true')
    linhas.append('inferido_requer_revisao = true')
    linhas.append('confirmado_auto_aprovado = true')
    linhas.append('minimo_confirmado_pct = 70')
    linhas.append("")

    # [validacao]
    linhas.append("[validacao]")
    linhas.append("health_checks = [")
    for h in [
        "configuracao", "skills", "links", "segredos", "state_json_existe",
        "state_json_valido", "rastreabilidade_existe", "matrizes_validas",
        "vision_md_existe", "retroativos_dir_existe", "config_toml_existe",
        "metodologia_implementacao", "status_json_valido",
        "prontidao_openspec_aiup", "alethe_global_disponivel",
        "plan_md_existe", "validate_rastreabilidade_existe",
    ]:
        linhas.append(f'  "{h}",')
    linhas.append("]")
    linhas.append("")

    # [paths]
    linhas.append("[paths]")
    linhas.append('state_json = "state.json"')
    linhas.append('status_json = "status.json"')
    linhas.append('config_toml = "config.toml"')
    linhas.append('plan_md = "plan.md"')
    linhas.append('vision_md = "docs/vision.md"')
    linhas.append('retroativos_dir = "docs/architecture/decisions/retroativos/"')
    linhas.append('use_cases_dir = "docs/use_cases/"')
    linhas.append('test_cases_dir = "docs/test_cases/"')
    linhas.append('openspec_changes_dir = "openspec/changes/"')
    linhas.append('openspec_specs_dir = "openspec/specs/"')
    linhas.append('scripts_dir = "scripts/"')
    linhas.append('harness_health_sh = "scripts/harness-health.sh"')
    linhas.append('validate_rastreabilidade_py = "scripts/validate-rastreabilidade.py"')
    linhas.append('validate_engineering_governance_py = "scripts/validate_engineering_governance.py"')
    linhas.append('validate_change_readiness_py = "scripts/validate_change_readiness.py"')
    linhas.append('update_change_task_py = "scripts/update_change_task.py"')
    linhas.append('validate_alethe_py = "scripts/validate_alethe.py"')
    linhas.append("")

    # [ferramentas]
    linhas.append("[ferramentas]")
    linhas.append('openspec_cli = true')
    linhas.append('opencode_cli = true')
    linhas.append('aiup_marketplace = "~/.aiup/marketplace"')
    linhas.append('java_version = "25"')
    linhas.append('maven_version = "3.9+"')
    linhas.append('docker = true')
    linhas.append("")

    destino.write_text("\n".join(linhas), encoding="utf-8")
    logger.info("config.toml gerado: %s (%d personas, %d clientes, %d fases)", destino, len(personas), len(clientes), len(fases))
    return destino


def gerar_skills_md(
    ontology: Any,
    output_dir: Path | str | None = None,
) -> list[Path]:
    """Gera um SKILL.md por indivíduo :Skill a partir da ontologia."""
    destino = Path(output_dir) if output_dir else SKILLS_DIR
    skills = _coletar_skills(ontology)
    caminhos: list[Path] = []

    for s in skills:
        dir_skill = destino / _nome_arquivo_skill(s["nome"])
        dir_skill.mkdir(parents=True, exist_ok=True)
        caminho = dir_skill / "SKILL.md"

        linhas: list[str] = []
        linhas.append("---")
        linhas.append(f'name: {_escapar_toml(s["nome"])}')
        desc = s["descricao"] or s["nome"]
        linhas.append(f"description: >-")
        linhas.append(f"  {desc}")
        linhas.append(f"when_to_use: {_escapar_toml(s['quando_usar'] or s['descricao'] or '')}")
        linhas.append(f"schema_version: \"{s['schema_version']}\"")
        linhas.append(f"protocol: {s['protocolo']}")
        linhas.append(f"category: {s['categoria']}")
        linhas.append(f"fase: {s['fase']}")
        linhas.append("readonly: false")
        linhas.append("metadata:")
        linhas.append(f'  version: "{s["schema_version"]}"')
        linhas.append(f'  name: "{s["nome"]}"')
        linhas.append(f'  fase: "{s["fase"]}"')
        linhas.append("  rede: " + "ia-core-harness")
        linhas.append("---")
        linhas.append("")
        linhas.append(f"# {s['nome']}")
        linhas.append("")
        linhas.append(f"## Papel")
        linhas.append("")
        linhas.append(f"{desc}")
        linhas.append("")
        linhas.append("## Entradas")
        linhas.append("")
        linhas.append("- Ontologia harness-estrutura.owl (fonte canônica)")
        linhas.append("")
        linhas.append("## Saídas")
        linhas.append("")
        linhas.append("- Artefato derivado da ontologia OWL")
        linhas.append("")
        linhas.append("## Regras")
        linhas.append("")
        linhas.append("- Gerado a partir da ontologia; não editar manualmente")
        linhas.append("")

        caminho.write_text("\n".join(linhas), encoding="utf-8")
        caminhos.append(caminho)
        logger.info("SKILL.md gerado: %s", caminho)

    logger.info("Skills convertidas em SKILL.md: %d (%s)", len(caminhos), destino)
    return sorted(caminhos)


def gerar_regras_md(
    ontology: Any,
    output_dir: Path | str | None = None,
) -> list[Path]:
    """Gera um .md por indivíduo :Regra a partir da ontologia."""
    destino = Path(output_dir) if output_dir else RULES_DIR
    regras = _coletar_regras(ontology)
    caminhos: list[Path] = []

    for r in regras:
        caminho = destino / f"{_nome_arquivo_regra(r['nome'])}.md"

        linhas: list[str] = []
        linhas.append("---")
        linhas.append(f'name: {_escapar_toml(r["nome"])}')
        desc = r["descricao"] or r["nome"]
        linhas.append(f"description: >-")
        linhas.append(f"  {desc}")
        linhas.append(f"when_to_use: {_escapar_toml(r['descricao'] or '')}")
        linhas.append(f"schema_version: \"{r['schema_version']}\"")
        linhas.append(f"protocol: {r['protocolo']}")
        linhas.append(f"category: {r['categoria']}")
        linhas.append("---")
        linhas.append("")
        linhas.append(f"# {r['nome']}")
        linhas.append("")
        linhas.append(f"## Visao Geral")
        linhas.append("")
        linhas.append(f"{desc}")
        linhas.append("")
        linhas.append(f"## Categoria")
        linhas.append("")
        linhas.append(f"{r['categoria']}")
        linhas.append("")
        linhas.append(f"## Severidade")
        linhas.append("")
        linhas.append(f"{r['severidade']}")
        linhas.append("")
        linhas.append("## Referencias")
        linhas.append("")
        linhas.append("- Ontologia harness-estrutura.owl (fonte canônica)")
        linhas.append("")

        caminho.write_text("\n".join(linhas), encoding="utf-8")
        caminhos.append(caminho)
        logger.info("Regra gerada: %s", caminho)

    logger.info("Regras convertidas em .md: %d (%s)", len(caminhos), destino)
    return sorted(caminhos)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(
        description="Gera configuracoes globais do harness a partir da ontologia OWL (D-16, D-17)."
    )
    parser.add_argument(
        "--config-toml",
        action="store_true",
        help="Gera config.toml a partir da ontologia",
    )
    parser.add_argument(
        "--skills",
        action="store_true",
        help="Gera SKILL.md para cada :Skill na ontologia",
    )
    parser.add_argument(
        "--regras",
        action="store_true",
        help="Gera .md para cada :Regra na ontologia",
    )
    parser.add_argument(
        "--all",
        action="store_true",
        help="Gera tudo (config.toml, skills, regras)",
    )
    parser.add_argument(
        "--output-dir",
        type=Path,
        default=None,
        help="Diretorio de saida (sobrescreve padroes)",
    )
    args = parser.parse_args(argv)

    if not (args.config_toml or args.skills or args.regras or args.all):
        args.all = True

    onto, _world = carregar_ontologia()

    if args.all or args.config_toml:
        gerar_config_toml(onto, args.output_dir or CONFIG_TOML_PATH)
    if args.all or args.skills:
        gerar_skills_md(onto, args.output_dir or SKILLS_DIR)
    if args.all or args.regras:
        gerar_regras_md(onto, args.output_dir or RULES_DIR)

    logger.info("Geracao a partir da ontologia concluida.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
