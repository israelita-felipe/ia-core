#!/usr/bin/env python3
"""Detecta elementos do harness sem referência viva (envelhecimento/prune).

Varre skills, personas, regras, scripts e templates do `ia-core-harness` e
classifica cada elemento conforme suas referências:

- ``VIVO``: referenciado por change ativa, configuração, state.json, docs ou por
  outro elemento vivo.
- ``HISTORICO``: referenciado apenas por changes arquivadas.
- ``ORFAO_PROVAVEL``: sem referência e sem uso há mais de ``--min-age-days``.
- ``AMBIGUO``: sem referência, mas recente, protegido por nome genérico ou com
  dependência indireta não resolvida.

O script é **somente leitura**: nunca move nem apaga arquivos. A remoção de
elementos segue os guardrails de prune (aprovacao humana, dry-run, quarentena) e
os templates de gate da change ``harness-aging-prune-apply``.

Uso:
    python3 scripts/detect_harness_orphans.py [--json] [--min-age-days 90]
                                             [--root DIR] [--only TIPO]
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from dataclasses import asdict, dataclass, field
from datetime import datetime, timezone
from pathlib import Path

ELEMENT_SOURCES = {
    "skill": (".agents/skills", ("SKILL.md",)),
    "persona": (".agents/agents", ("*.md",)),
    "rule": (".agents/rules", ("*.md",)),
    "script": ("scripts", ("*.py", "*.sh")),
    "template": ("templates", ("*.md",)),
}

CORPUS_FILES = (
    "state.json",
    "config.toml",
    "AGENTS.md",
    ".agents/HARNESS.md",
)
CORPUS_DIRS = (
    "openspec/changes",
    "docs",
    "rastreabilidade",
    ".agents/rules",
)
ARCHIVE_DIR = "openspec/changes/archive"

# Elementos que nunca devem ser classificados como órfãos prováveis.
PROTECTED = {
    "harness-orchestrator",
    "coding-methodology-governance",
    "domain-artifacts-governance",
    "delegate-tasks-via-alethe",
    "harness-health",
}

TEXT_SUFFIXES = {".md", ".json", ".yaml", ".yml", ".toml", ".py", ".sh", ".txt", ".xml"}

# Relatórios gerados pelo próprio detector não entram no corpus: eles citam os
# elementos analisados e, se lidos, os tornariam "vivos" artificialmente.
EXCLUDED_CORPUS_NAMES = {"orphan-report.md"}


@dataclass
class Element:
    tipo: str
    nome: str
    caminho: str
    classificacao: str = "AMBIGUO"
    referencias: list[str] = field(default_factory=list)
    referencias_arquivadas: list[str] = field(default_factory=list)
    referenciado_por: list[str] = field(default_factory=list)
    idade_dias: int = 0

    def to_dict(self) -> dict:
        return asdict(self)


def _files_of(path: Path, patterns: tuple[str, ...]) -> list[Path]:
    if path.is_file():
        return [path]
    files: list[Path] = []
    for pattern in patterns:
        files.extend(path.rglob(pattern))
    return [f for f in files if f.is_file()]


def discover_elements(root: Path) -> list[Element]:
    elements: list[Element] = []
    for tipo, (rel, patterns) in ELEMENT_SOURCES.items():
        base = root / rel
        if not base.is_dir():
            continue
        candidates = sorted(p for p in base.iterdir() if not p.name.startswith("."))
        for candidate in candidates:
            files = _files_of(candidate, patterns)
            if not files:
                continue
            nome = candidate.name if candidate.is_dir() else candidate.stem
            mtime = max(f.stat().st_mtime for f in files)
            idade = (datetime.now(timezone.utc).timestamp() - mtime) // 86400
            elements.append(Element(
                tipo=tipo,
                nome=nome,
                caminho=str(candidate.relative_to(root)),
                idade_dias=int(idade),
            ))
    return elements


def _read(path: Path) -> str:
    try:
        return path.read_text(encoding="utf-8", errors="ignore")
    except OSError:
        return ""


def load_corpus(root: Path) -> tuple[dict[str, str], dict[str, str]]:
    """Retorna (corpus ativo, corpus arquivado) como map caminho->texto."""
    active: dict[str, str] = {}
    archived: dict[str, str] = {}
    for rel in CORPUS_FILES:
        path = root / rel
        if path.is_file():
            active[rel] = _read(path)
    for rel in CORPUS_DIRS:
        base = root / rel
        if not base.is_dir():
            continue
        for path in base.rglob("*"):
            if not path.is_file() or path.suffix not in TEXT_SUFFIXES:
                continue
            if path.name in EXCLUDED_CORPUS_NAMES:
                continue
            relpath = str(path.relative_to(root))
            if relpath.startswith(ARCHIVE_DIR):
                archived[relpath] = _read(path)
            else:
                active[relpath] = _read(path)
    return active, archived


def _pattern(nome: str) -> re.Pattern:
    return re.compile(rf"(?<![\w-]){re.escape(nome)}(?![\w-])")


def find_references(nome: str, corpus: dict[str, str], own_path: str) -> list[str]:
    pattern = _pattern(nome)
    refs: list[str] = []
    for relpath, text in corpus.items():
        if relpath == own_path:
            continue
        for numero, line in enumerate(text.splitlines(), 1):
            if pattern.search(line):
                refs.append(f"{relpath}:{numero}")
                break
    return refs


def classify(elements: list[Element], active: dict[str, str],
             archived: dict[str, str], min_age_days: int) -> None:
    for element in elements:
        element.referencias = find_references(element.nome, active, element.caminho)
        element.referencias_arquivadas = find_references(
            element.nome, archived, element.caminho)

    # Grafo de referências nominais entre elementos (uma única varredura).
    texts = {
        e.nome: "\n".join(_read(f) for f in _files_of(Path(e.caminho), ("*",)))
        for e in elements
    }
    graph = {
        e.nome: [outro.nome for outro in elements
                 if outro.nome != e.nome and _pattern(e.nome).search(texts[outro.nome])]
        for e in elements
    }

    vivos = {e.nome for e in elements if e.referencias or e.nome in PROTECTED}
    changed = True
    while changed:
        changed = False
        for element in elements:
            if element.nome in vivos:
                continue
            refs = [nome for nome in graph[element.nome] if nome in vivos]
            if refs:
                element.referenciado_por = sorted(set(element.referenciado_por) | set(refs))
                vivos.add(element.nome)
                changed = True

    for element in elements:
        if element.nome in vivos:
            element.classificacao = "VIVO"
        elif element.referencias_arquivadas:
            element.classificacao = "HISTORICO"
        elif element.idade_dias >= min_age_days:
            element.classificacao = "ORFAO_PROVAVEL"
        else:
            element.classificacao = "AMBIGUO"


def render_text(elements: list[Element]) -> str:
    header = (
        f"{'tipo':10} {'elemento':40} {'classificacao':16} {'idade(d)':>8}  referencia"
    )
    lines = ["ENVELHECIMENTO DO HARNESS", header, "-" * len(header)]
    order = {"ORFAO_PROVAVEL": 0, "AMBIGUO": 1, "HISTORICO": 2, "VIVO": 3}
    for e in sorted(elements, key=lambda x: (order.get(x.classificacao, 9), x.tipo, x.nome)):
        ref = e.referencias[0] if e.referencias else (
            e.referencias_arquivadas[0] if e.referencias_arquivadas else "-")
        lines.append(f"{e.tipo:10} {e.nome:40} {e.classificacao:16} {e.idade_dias:8}  {ref}")
    resumo: dict[str, int] = {}
    for e in elements:
        resumo[e.classificacao] = resumo.get(e.classificacao, 0) + 1
    lines.append("")
    lines.append("Resumo: " + ", ".join(f"{k}={v}" for k, v in sorted(resumo.items())))
    return "\n".join(lines)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path,
                        default=Path(__file__).resolve().parents[1])
    parser.add_argument("--json", action="store_true")
    parser.add_argument("--min-age-days", type=int, default=90)
    parser.add_argument("--only", choices=sorted(ELEMENT_SOURCES))
    args = parser.parse_args()
    root = args.root.resolve()
    if not (root / ".agents").is_dir():
        print(f"[ERRO] harness não encontrado em {root}", file=sys.stderr)
        return 1
    elements = discover_elements(root)
    if args.only:
        elements = [e for e in elements if e.tipo == args.only]
    active, archived = load_corpus(root)
    classify(elements, active, archived, args.min_age_days)
    if args.json:
        print(json.dumps([e.to_dict() for e in elements], indent=2, ensure_ascii=False))
    else:
        print(render_text(elements))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
