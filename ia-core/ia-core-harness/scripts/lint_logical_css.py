#!/usr/bin/env python3
"""Lint de direcionalidade: proíbe propriedades físicas direcionais no CSS do tema.

<description>
Regra VIW_019 (RN-VIEW-001): o CSS da camada view usa propriedades lógicas
(margin-inline-*, padding-inline-*, border-inline-*, text-align: start/end,
inset-inline-*) e nunca propriedades físicas direcionais (margin-left,
border-right, left, text-align: right, ...). Uma propriedade física direcional
quebra ícones, alinhamento e espaçamento quando a página é renderizada com
dir="rtl".
</description>

Uso:
    python3 lint_logical_css.py [caminhos...]

Argumentos:
    caminhos   Arquivos .css ou diretórios a validar. Sem argumentos, valida todos
               os `themes/core/*.css` do projeto ia-core.

Saída:
    Uma linha por violação, no formato `arquivo:linha: propriedade`.
    Código de retorno 0 sem violações, 1 com violações e 2 quando nenhum CSS é
    encontrado.
"""

import argparse
import re
import sys
from pathlib import Path
from typing import Iterable, List, Tuple

# scripts/ -> ia-core-harness/ -> ia-core project root
PROJECT_ROOT = Path(__file__).resolve().parents[2]
DEFAULT_GLOB = "**/src/main/resources/META-INF/resources/themes/core/*.css"

# Propriedades físicas que dependem da direção da escrita. Inclui as variantes
# suffixadas (border-left-color, border-left-width, margin-right, ...) e as
# propriedades de canto de border-radius.
PHYSICAL_PROPERTY = re.compile(
    r"^(?:"
    r"(?:margin|padding|border|scroll-margin|scroll-padding)-(?:left|right)(?:-.+)?"
    r"|(?:left|right)"
    r"|inset-(?:left|right)"
    r"|border-(?:top|bottom)-(?:left|right)-radius"
    r")$"
)

# Valores físicos de propriedades que aceitam palavras-chave direcionais.
DIRECTIONAL_KEYWORDS = {"text-align", "float", "clear"}

DECLARATION = re.compile(r"(?P<prop>[-a-zA-Z]+)\s*:\s*(?P<value>[^;{}]*)")


def strip_comments(css: str) -> str:
    """Remove comentários preservando offsets e quebras de linha."""
    result: List[str] = []
    index = 0
    in_comment = False
    while index < len(css):
        if in_comment:
            if css.startswith("*/", index):
                in_comment = False
                result.append("  ")
                index += 2
            else:
                result.append("\n" if css[index] == "\n" else " ")
                index += 1
        elif css.startswith("/*", index):
            in_comment = True
            result.append("  ")
            index += 2
        else:
            result.append(css[index])
            index += 1
    return "".join(result)


def find_violations(css: str) -> List[Tuple[int, str]]:
    """Retorna (linha, declaração) de cada propriedade física direcional."""
    violations: List[Tuple[int, str]] = []
    for match in DECLARATION.finditer(strip_comments(css)):
        prop = match.group("prop").lower()
        value = match.group("value").strip().lower()

        physical_property = bool(PHYSICAL_PROPERTY.match(prop))
        physical_value = bool(
            value
            and prop in DIRECTIONAL_KEYWORDS
            and value.split()[0] in {"left", "right"}
        )
        if physical_property or physical_value:
            line = css.count("\n", 0, match.start("prop")) + 1
            violations.append((line, f"{prop}: {value}"))
    return violations


def css_files(paths: Iterable[Path]) -> List[Path]:
    """Expande arquivos e diretórios em uma lista ordenada de arquivos .css."""
    files: List[Path] = []
    for path in paths:
        if path.is_dir():
            files.extend(path.rglob("*.css"))
        elif path.suffix == ".css":
            files.append(path)
    return sorted(set(files))


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Proíbe propriedades físicas direcionais no CSS do tema (VIW_019)."
    )
    parser.add_argument(
        "paths",
        nargs="*",
        type=Path,
        help="Arquivos .css ou diretórios (default: themes/core do workspace)",
    )
    args = parser.parse_args()

    if args.paths:
        files = css_files(args.paths)
    else:
        files = sorted(PROJECT_ROOT.glob(DEFAULT_GLOB))

    if not files:
        print("ERRO: nenhum arquivo CSS encontrado para validar.", file=sys.stderr)
        return 2

    total = 0
    for css_file in files:
        text = css_file.read_text(encoding="utf-8")
        for line, declaration in find_violations(text):
            try:
                display = css_file.relative_to(PROJECT_ROOT)
            except ValueError:
                display = css_file
            print(f"{display}:{line}: {declaration}")
            total += 1

    if total:
        print(
            f"\nFALHA: {total} propriedade(s) física(s) direcional(is). "
            "Use margin-inline-*, padding-inline-*, border-inline-*, "
            "text-align: start/end ou inset-inline-*.",
            file=sys.stderr,
        )
        return 1

    print(f"OK: {len(files)} arquivo(s) CSS sem propriedades físicas direcionais.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
