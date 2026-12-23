#!/usr/bin/env python3
"""Analisa qualidade de código Java do ia-core (change ia-core-clean-code-javadoc-review).

Conta, por módulo `ia-core-*`:
- classes públicas sem Javadoc (JD-001)
- métodos públicos sem Javadoc (JD-002)
- métodos com mais de 30 linhas (CC-002)
- números mágicos (CC-004)
- imports com wildcard (CC-007) e imports não utilizados (CC-008)
- blocos de código comentado (CC-006)
- `catch` genérico de Exception/Throwable/RuntimeException (CC-009)

Uso:
    python3 scripts/analyze-code-quality.py [raiz] [--module NOME] [--json] [--top N]

A raiz padrão é o repositório ia-core (dois níveis acima de scripts/).
O relatório é impresso em texto (ou JSON com --json). Não altera arquivos.
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from dataclasses import dataclass, field
from pathlib import Path

METHOD_DECL_RE = re.compile(
    r"^\s*(?:@\w+(?:\([^)]*\))?\s+)*"
    r"(?:public|protected)\s+"
    r"(?:static\s+|final\s+|abstract\s+|synchronized\s+|default\s+)*"
    r"(?:<[^>]+>\s+)?"
    r"[\w<>\[\], .?]+?\s+"
    r"(\w+)\s*\("
)
TYPE_DECL_RE = re.compile(
    r"^\s*(?:public\s+)?(?:abstract\s+|final\s+|sealed\s+|non-sealed\s+)*"
    r"(class|interface|enum|record)\s+(\w+)"
)
IMPORT_RE = re.compile(r"^\s*import\s+(static\s+)?([\w.]+)(\.\*)?;")
MAGIC_RE = re.compile(r"(?<![\w.])(\d{2,})(?![\w.])")
COMMENTED_CODE_RE = re.compile(
    r"^\s*//\s*(?:[a-zA-Z_<>\[\]]+\s+[a-zA-Z_]\w*\s*[=(]|if\s*\(|for\s*\(|while\s*\(|return\s+[\w.\"']|[\w.]+\s*\([^)]*\)\s*;|[{}]\s*$)"
)
CATCH_RE = re.compile(r"catch\s*\(\s*(Exception|Throwable|RuntimeException)\b")
STRING_RE = re.compile(r'"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'')
IGNORED_BRACES = re.compile(r"//.*$")


@dataclass
class ModuleStats:
    module: str
    files: int = 0
    classes_without_javadoc: int = 0
    public_methods_without_javadoc: int = 0
    long_methods: int = 0
    magic_numbers: int = 0
    wildcard_imports: int = 0
    unused_imports: int = 0
    commented_code: int = 0
    generic_catches: int = 0
    worst_files: list[tuple[str, int]] = field(default_factory=list)

    def violations(self) -> int:
        return (
            self.classes_without_javadoc
            + self.public_methods_without_javadoc
            + self.long_methods
            + self.magic_numbers
            + self.wildcard_imports
            + self.unused_imports
            + self.commented_code
            + self.generic_catches
        )


def has_javadoc_before(lines: list[str], index: int) -> bool:
    """Indica se a declaração na linha `index` é precedida por bloco Javadoc.

    Percorre para trás tolerando anotações de várias linhas (ex.: @Table com
    @Index aninhados) até encontrar o Javadoc ou o limite do membro anterior.
    """
    i = index - 1
    while i >= 0:
        stripped = lines[i].strip()
        if not stripped:
            i -= 1
            continue
        if stripped.endswith("*/"):
            return True
        if stripped.startswith("@"):
            i -= 1
            continue
        if stripped.endswith(";") or stripped.endswith("}") or re.match(
            r"^(public|private|protected|static|final|abstract|class|interface|enum|record)\b",
            stripped,
        ):
            return False
        # continuação de anotação multi-linha
        i -= 1
    return False


def has_override_before(lines: list[str], index: int) -> bool:
    """Indica se a declaração na linha `index` é precedida por @Override.

    Alinhado ao Checkstyle (JavadocMethod allowedAnnotations=Override): métodos
    que sobrescrevem herdam o Javadoc e não contam como ausentes. Percorre todo
    o bloco de anotações (inclusive as de várias linhas) até o Javadoc ou o
    membro anterior.
    """
    i = index - 1
    while i >= 0:
        stripped = lines[i].strip()
        if not stripped:
            i -= 1
            continue
        if stripped.startswith("@"):
            if stripped.startswith("@Override"):
                return True
            i -= 1
            continue
        if stripped.endswith(("*/", ";", "}", "{")):
            return False
        # continuação de anotação multi-linha
        i -= 1
    return False


def strip_strings_and_comments(line: str) -> str:
    line = IGNORED_BRACES.sub("", line)
    return STRING_RE.sub('""', line)


def analyze_file(path: Path) -> dict[str, int]:
    text = path.read_text(encoding="utf-8", errors="ignore")
    lines = text.splitlines()
    result = {
        "classes_without_javadoc": 0,
        "public_methods_without_javadoc": 0,
        "long_methods": 0,
        "magic_numbers": 0,
        "wildcard_imports": 0,
        "unused_imports": 0,
        "commented_code": 0,
        "generic_catches": 0,
    }

    # imports
    imports = []
    for line in lines:
        m = IMPORT_RE.match(line)
        if m:
            if m.group(3):
                result["wildcard_imports"] += 1
            elif not m.group(1):
                imports.append((m.group(2), line))
    body_without_imports = "\n".join(
        line for line in lines if not line.lstrip().startswith("import ")
    )
    for fqcn, _ in imports:
        simple = fqcn.rsplit(".", 1)[-1]
        if not re.search(rf"\b{re.escape(simple)}\b", body_without_imports):
            result["unused_imports"] += 1

    # classes
    for i, line in enumerate(lines):
        m = TYPE_DECL_RE.match(line)
        if m and (line.strip().startswith("public") or " public " in f" {line.strip()} "):
            if not has_javadoc_before(lines, i):
                result["classes_without_javadoc"] += 1

    # métodos: javadoc, tamanho e catches
    for i, line in enumerate(lines):
        stripped = line.strip()
        if CATCH_RE.search(stripped):
            result["generic_catches"] += 1
        m = METHOD_DECL_RE.match(line)
        if m and not stripped.endswith(";"):
            if not has_override_before(lines, i) and not has_javadoc_before(lines, i):
                result["public_methods_without_javadoc"] += 1
            # tamanho: conta chaves a partir da declaração
            depth = 0
            started = False
            length = 0
            for j in range(i, len(lines)):
                code = strip_strings_and_comments(lines[j])
                depth += code.count("{") - code.count("}")
                if "{" in code:
                    started = True
                length += 1
                if started and depth <= 0:
                    break
            if length > 30:
                result["long_methods"] += 1

    # números mágicos e código comentado
    for line in lines:
        stripped = line.strip()
        if stripped.startswith("//"):
            if COMMENTED_CODE_RE.match(line):
                result["commented_code"] += 1
            continue
        if stripped.startswith("*") or stripped.startswith("/*") or stripped.startswith("import "):
            continue
        code = strip_strings_and_comments(line)
        for m in MAGIC_RE.finditer(code):
            if m.group(1) not in {"0", "1", "2"}:
                result["magic_numbers"] += 1

    return result


def discover_modules(root: Path) -> list[Path]:
    return sorted(
        p for p in root.glob("ia-core-*")
        if p.is_dir() and (p / "src" / "main" / "java").is_dir()
    )


def analyze(root: Path, module_filter: str | None) -> list[ModuleStats]:
    stats: list[ModuleStats] = []
    for module in discover_modules(root):
        if module_filter and module_filter not in module.name:
            continue
        mstats = ModuleStats(module=module.name)
        for java in sorted((module / "src" / "main" / "java").rglob("*.java")):
            mstats.files += 1
            file_result = analyze_file(java)
            file_total = sum(file_result.values())
            for key, value in file_result.items():
                setattr(mstats, key, getattr(mstats, key) + value)
            if file_total:
                mstats.worst_files.append(
                    (str(java.relative_to(root)), file_total)
                )
        mstats.worst_files.sort(key=lambda item: item[1], reverse=True)
        stats.append(mstats)
    return stats


def print_text(stats: list[ModuleStats], top: int) -> None:
    header = (
        f"{'Módulo':38} {'Arq':>4} {'ClsJD':>6} {'MtdJD':>6} {'Mtd30':>6} "
        f"{'Mág':>5} {'Imp*':>5} {'Imp!':>5} {'Cmt':>5} {'Catch':>6}"
    )
    print(header)
    print("-" * len(header))
    for s in stats:
        print(
            f"{s.module:38} {s.files:4} {s.classes_without_javadoc:6} "
            f"{s.public_methods_without_javadoc:6} {s.long_methods:6} "
            f"{s.magic_numbers:5} {s.wildcard_imports:5} {s.unused_imports:5} "
            f"{s.commented_code:5} {s.generic_catches:6}"
        )
    total = sum(s.violations() for s in stats)
    print("-" * len(header))
    print(f"TOTAL de violações: {total}")
    if top:
        worst = sorted(
            (entry for s in stats for entry in s.worst_files),
            key=lambda item: item[1],
            reverse=True,
        )[:top]
        print(f"\nTop {top} arquivos:")
        for path, count in worst:
            print(f"  {count:4}  {path}")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("root", nargs="?", type=Path,
                        default=Path(__file__).resolve().parents[2])
    parser.add_argument("--module", help="filtra por prefixo do nome do módulo")
    parser.add_argument("--json", action="store_true")
    parser.add_argument("--top", type=int, default=10)
    args = parser.parse_args()
    root = args.root.resolve()
    if not root.is_dir():
        print(f"[ERRO] raiz não encontrada: {root}", file=sys.stderr)
        return 1
    stats = analyze(root, args.module)
    if args.json:
        print(json.dumps(
            [
                {
                    "module": s.module,
                    "files": s.files,
                    "violations": s.violations(),
                    "classes_without_javadoc": s.classes_without_javadoc,
                    "public_methods_without_javadoc": s.public_methods_without_javadoc,
                    "long_methods": s.long_methods,
                    "magic_numbers": s.magic_numbers,
                    "wildcard_imports": s.wildcard_imports,
                    "unused_imports": s.unused_imports,
                    "commented_code": s.commented_code,
                    "generic_catches": s.generic_catches,
                }
                for s in stats
            ],
            indent=2,
            ensure_ascii=False,
        ))
    else:
        print_text(stats, args.top)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
