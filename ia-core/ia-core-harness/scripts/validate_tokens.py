#!/usr/bin/env python3
"""
Validador da camada semântica de tokens do ia-core-view (--ia-*).

<description>
Confere a consistência entre:
  - a documentação do design system (docs/design-system/tokens.md e as
    tabelas legadas cores.md, tipografia.md, espacamento.md e temas.md);
  - a fonte única em CSS (themes/core/ia-tokens.css, mais md3-tokens.css
    como fonte dos tokens MD3);
  - o código Java do tema (nenhum valor de paleta do CSS repetido em
    src/main/java);
  - as referências var() do CSS do tema: cada uma resolve para um token
    definido em algum CSS do tema (tokens externos --lumo-*/--vaadin-*/
    --aura-* são permitidos, pois vêm do tema Vaadin).

Sai com código 0 quando está tudo consistente e com código 1 quando há
divergência, listando cada uma. Avisos não alteram o código de saída.
</description>

Uso:
    python3 validate_tokens.py [--docs-dir DIR] [--tokens-css ARQUIVO]
                               [--md3-css ARQUIVO] [--java-src DIR] [--quiet]

Argumentos:
    --docs-dir   Diretório da documentação do design system.
    --tokens-css CSS da camada semântica --ia-*.
    --md3-css    CSS dos tokens MD3 (fontes --md-sys-*/--md3-*).
    --java-src   Raiz do código Java de produção do ia-core-view.
    --quiet      Mostra apenas erros, avisos e o resultado final.
"""

from __future__ import annotations

import argparse
import re
import sys
from dataclasses import dataclass, field
from pathlib import Path

# --- Expressões regulares -------------------------------------------------

DECLARATION = re.compile(r"(--[a-z0-9-]+)\s*:\s*([^;]+);")
# Declaração de token em qualquer bloco do tema: o `;` final é opcional
# (última declaração antes de `}`).
THEME_DECLARATION = re.compile(r"(--[a-z0-9-]+)\s*:\s*([^;{}]*)")
VAR_REFERENCE = re.compile(r"var\(\s*(--[a-z0-9-]+)")

# Tokens definidos fora do tema, pelo Vaadin (Lumo/Aura) ou pelas style
# properties de componente (--vaadin-*): o CSS do tema não os declara.
EXTERNAL_TOKEN_PREFIXES = ("--lumo-", "--vaadin-", "--aura-")
HEX_COLOR = re.compile(r"#(?:[0-9a-fA-F]{8}|[0-9a-fA-F]{6}|[0-9a-fA-F]{3,4})\b")
RGB_COLOR = re.compile(r"rgba?\([^)]*\)")
DOC_ROW = re.compile(r"^\|\s*`(--ia-[a-z0-9-]+)`\s*\|")
# Nas tabelas legadas o token aparece sem backticks; o prefixo --ia- evita
# casar pedaços de outros nomes.
BARE_IA_TOKEN = re.compile(r"(?<![\w-])(--ia-[a-z0-9-]+)")
CELL_FIRST_TOKEN = re.compile(r"^`(--[a-z0-9-]+)`")

# Blocos procurados em ia-tokens.css. O prefixo de linha (`^`) evita as
# ocorrências do seletor citadas dentro de comentários e nas media queries.
ROOT_BLOCK = r"^\s*:root\s*\{"
MD3_BLOCK = r'^\s*:root\[data-md3-theme="active"\]\s*\{'

LEGACY_DOCS = ("cores.md", "tipografia.md", "espacamento.md", "temas.md")


# --- Relatório ------------------------------------------------------------


@dataclass
class Report:
    """Acumula erros, avisos e verificações aprovadas."""

    errors: list[str] = field(default_factory=list)
    warnings: list[str] = field(default_factory=list)
    passed: list[str] = field(default_factory=list)

    def error(self, message: str) -> None:
        """Registra uma divergência que falha a validação."""
        self.errors.append(message)

    def warning(self, message: str) -> None:
        """Registra um aviso que não falha a validação."""
        self.warnings.append(message)

    def ok(self, message: str) -> None:
        """Registra uma verificação aprovada."""
        self.passed.append(message)

    @property
    def exit_code(self) -> int:
        """Código de saída: 1 quando há erros, 0 caso contrário."""
        return 1 if self.errors else 0


# --- Leitura de CSS -------------------------------------------------------


def extract_block(text: str, selector_pattern: str) -> str:
    """Retorna o corpo do primeiro bloco cujo seletor casa com o padrão.

    A varredura do corpo respeita comentários de acordo com a especificação
    CSS (um comentário termina no primeiro ``*/``).
    """
    match = re.search(selector_pattern, text, re.MULTILINE)
    if not match:
        raise ValueError(f"bloco não encontrado: {selector_pattern}")
    open_index = match.end() - 1
    depth = 0
    index = open_index
    while index < len(text):
        if text.startswith("/*", index):
            end = text.find("*/", index + 2)
            index = len(text) if end < 0 else end + 2
            continue
        char = text[index]
        if char == "{":
            depth += 1
        elif char == "}":
            depth -= 1
            if depth == 0:
                return text[open_index + 1:index]
        index += 1
    raise ValueError(f"bloco sem fechamento: {selector_pattern}")


def parse_declarations(body: str) -> list[tuple[str, str]]:
    """Extrai as declarações ``--nome: valor;`` de um corpo CSS."""
    without_comments = re.sub(r"/\*.*?\*/", "", body, flags=re.DOTALL)
    return [(m.group(1), m.group(2).strip()) for m in DECLARATION.finditer(without_comments)]


def as_map(declarations: list[tuple[str, str]]) -> dict[str, str]:
    """Converte declarações em mapa (a última declaração vence)."""
    return dict(declarations)


def duplicate_names(declarations: list[tuple[str, str]]) -> list[str]:
    """Nomes declarados mais de uma vez no mesmo bloco."""
    seen: set[str] = set()
    duplicates: list[str] = []
    for name, _ in declarations:
        if name in seen and name not in duplicates:
            duplicates.append(name)
        seen.add(name)
    return duplicates


def normalize_hex(value: str) -> str:
    """Normaliza um hex (#abc, #abcd, #aabbcc, #aabbccdd) para minúsculas completas."""
    digits = value[1:].lower()
    if len(digits) in (3, 4):
        digits = "".join(2 * digit for digit in digits)
    return "#" + digits


def color_values(css_text: str) -> dict[str, set[str]]:
    """Mapeia cada valor de cor do CSS para os tokens que o declaram."""
    values: dict[str, set[str]] = {}
    for name, value in parse_declarations(css_text):
        for literal in HEX_COLOR.findall(value):
            values.setdefault(normalize_hex(literal), set()).add(name)
        for literal in RGB_COLOR.findall(value):
            values.setdefault(re.sub(r"\s+", "", literal).lower(), set()).add(name)
    return values


# --- Leitura da documentação ---------------------------------------------


def markdown_token_rows(path: Path) -> list[tuple[str, list[str]]]:
    """Linhas de tabela que começam com um token --ia-* em backticks."""
    rows: list[tuple[str, list[str]]] = []
    for line in path.read_text(encoding="utf-8").splitlines():
        match = DOC_ROW.match(line)
        if not match:
            continue
        cells = [cell.strip() for cell in line.split("|")[2:-1]]
        rows.append((match.group(1), cells))
    return rows


def referenced_tokens(path: Path) -> set[str]:
    """Todos os tokens --ia-* citados no documento (com ou sem backticks)."""
    return set(BARE_IA_TOKEN.findall(path.read_text(encoding="utf-8")))


def first_cell_token(cell: str) -> str | None:
    """Primeiro token em backticks quando a célula começa com ele."""
    match = CELL_FIRST_TOKEN.match(cell.strip())
    return match.group(1) if match else None


def first_reference(value: str) -> str | None:
    """Primeiro ``var(--token)`` de um valor CSS."""
    match = VAR_REFERENCE.search(value)
    return match.group(1) if match else None


# --- Verificações ---------------------------------------------------------


def check_documentation(report: Report, tokens_md: Path, css_names: set[str]) -> None:
    """tokens.md e ia-tokens.css contêm exatamente o mesmo conjunto de tokens."""
    rows = markdown_token_rows(tokens_md)
    documented = [token for token, _ in rows]
    duplicates = sorted({token for token in documented if documented.count(token) > 1})

    for token in sorted(set(documented) - css_names):
        report.error(f"tokens.md documenta {token}, ausente de ia-tokens.css")
    for token in sorted(css_names - set(documented)):
        report.error(f"ia-tokens.css declara {token}, ausente de tokens.md")
    for token in duplicates:
        report.error(f"tokens.md repete o token {token}")
    if set(documented) == css_names and not duplicates:
        report.ok(f"tokens.md <-> ia-tokens.css: {len(css_names)} tokens em ambos")


def check_blocks(report: Report, root: dict[str, str], md3: dict[str, str]) -> None:
    """O bloco MD3 sobrescreve cada token do :root, sem ciclos nem inversão."""
    for token in sorted(set(root) - set(md3)):
        report.error(f"{token} declarado no :root (Lumo) sem override no bloco MD3")
    for token in sorted(set(md3) - set(root)):
        report.error(f"{token} declarado no bloco MD3 sem declaração no :root")

    for name, value in md3.items():
        for reference in VAR_REFERENCE.findall(value):
            if reference.startswith("--ia-"):
                report.error(
                    f"bloco MD3 referencia {reference} em {name}: "
                    "a direção deve ser --ia-* -> token do tema"
                )
    for name, value in root.items():
        for reference in VAR_REFERENCE.findall(value):
            if reference.startswith(("--md-sys-", "--md3-")):
                report.error(
                    f":root (Lumo) referencia {reference} em {name}: "
                    "use o token Lumo ou um literal de fallback"
                )
    if set(root) == set(md3):
        report.ok(f":root <-> bloco MD3: {len(root)} tokens em cada bloco")


def check_references(report: Report, root: dict[str, str], md3: dict[str, str],
                     md3_css_names: set[str]) -> None:
    """Referências internas resolvem dentro do próprio bloco ou do md3-tokens.css."""
    unresolved_md3 = sorted(
        {
            reference
            for value in md3.values()
            for reference in VAR_REFERENCE.findall(value)
            if reference.startswith(("--md-sys-", "--md3-")) and reference not in md3_css_names
        }
    )
    for reference in unresolved_md3:
        report.error(f"bloco MD3 referencia {reference}, ausente de md3-tokens.css")

    unresolved_aliases = sorted(
        {
            reference
            for value in root.values()
            for reference in VAR_REFERENCE.findall(value)
            if reference.startswith("--ia-") and reference not in root
        }
    )
    for reference in unresolved_aliases:
        report.error(f":root referencia {reference}, ausente do próprio bloco")

    if not unresolved_md3 and not unresolved_aliases:
        report.ok("referências --md-sys-*/--md3-* e aliases --ia-* resolvem nos blocos")


def check_doc_mapping(report: Report, tokens_md: Path,
                      root: dict[str, str], md3: dict[str, str]) -> None:
    """As colunas Lumo/Referência e MD3 de tokens.md conferem com o CSS."""
    divergences: list[str] = []
    for token, cells in markdown_token_rows(tokens_md):
        root_cell = cells[0] if cells else ""
        md3_cell = cells[1] if len(cells) > 1 else ""

        documented = first_cell_token(root_cell)
        reference = first_reference(root.get(token, ""))
        if documented and documented.startswith(("--ia-", "--lumo-")) and documented != reference:
            divergences.append(
                f"tokens.md linha de {token}: coluna Lumo diz {documented}, "
                f"ia-tokens.css usa {reference or 'nenhuma referência'}"
            )

        documented = first_cell_token(md3_cell)
        reference = first_reference(md3.get(token, ""))
        if documented and documented.startswith(("--md-", "--md3-", "--lumo-", "--ia-")):
            if documented != reference:
                divergences.append(
                    f"tokens.md linha de {token}: coluna MD3 diz {documented}, "
                    f"bloco MD3 usa {reference or 'nenhuma referência'}"
                )

    for divergence in divergences:
        report.error(divergence)
    if not divergences:
        report.ok("mapeamento das tabelas de tokens.md confere com o CSS")


def check_legacy_docs(report: Report, docs_dir: Path, css_names: set[str],
                      documented_names: set[str]) -> None:
    """Tokens das tabelas legadas ainda existem no CSS e em tokens.md."""
    total = 0
    for name in LEGACY_DOCS:
        path = docs_dir / name
        if not path.exists():
            report.warning(f"tabela legada ausente: {path}")
            continue
        for token in sorted(referenced_tokens(path)):
            total += 1
            if token not in css_names:
                report.error(f"{name} documenta {token}, ausente de ia-tokens.css")
            if token not in documented_names:
                report.error(f"{name} documenta {token}, ausente de tokens.md")
    report.ok(f"tabelas legadas: {total} referências em {', '.join(LEGACY_DOCS)}")


def check_java_palette(report: Report, java_src: Path, palette: dict[str, list[str]]) -> None:
    """Nenhum literal de cor do Java repete um valor de paleta declarado no CSS."""
    findings = 0
    checked_files = 0
    for java_file in sorted(java_src.rglob("*.java")):
        checked_files += 1
        source = strip_java_comments(java_file.read_text(encoding="utf-8"))
        for literal, offset in color_literals(source):
            normalized = normalize_color_literal(literal)
            if normalized not in palette:
                continue
            line = source.count("\n", 0, offset) + 1
            owners = ", ".join(palette[normalized])
            report.error(
                f"{java_file}:{line}: {literal} repete valor de paleta do CSS ({owners})"
            )
            findings += 1
    if findings == 0:
        report.ok(f"Java sem valor de paleta duplicado do CSS ({checked_files} arquivos)")


def strip_java_comments(source: str) -> str:
    """Remove comentários de linha e de bloco preservando as quebras de linha."""
    without_block = re.sub(
        r"/\*.*?\*/",
        lambda match: re.sub(r"[^\n]", " ", match.group(0)),
        source,
        flags=re.DOTALL,
    )
    return re.sub(r"//[^\n]*", lambda match: " " * len(match.group(0)), without_block)


def color_literals(source: str) -> list[tuple[str, int]]:
    """Literais hex e rgb/rgba do código, com a posição de cada um."""
    literals = [(match.group(0), match.start()) for match in HEX_COLOR.finditer(source)]
    literals += [(match.group(0), match.start()) for match in RGB_COLOR.finditer(source)]
    return sorted(literals, key=lambda item: item[1])


def normalize_color_literal(literal: str) -> str:
    """Normaliza um literal de cor para comparação com os valores do CSS."""
    if literal.startswith("#"):
        return normalize_hex(literal)
    return re.sub(r"\s+", "", literal).lower()


def check_styles_import(report: Report, tokens_css: Path) -> None:
    """styles.css importa a camada semântica."""
    styles = tokens_css.parent / "styles.css"
    if not styles.exists():
        report.warning(f"styles.css não encontrado ao lado de {tokens_css.name}")
        return
    if "ia-tokens.css" in styles.read_text(encoding="utf-8"):
        report.ok("styles.css importa ia-tokens.css")
    else:
        report.error(f"{styles} não importa ia-tokens.css")


def check_comment_integrity(report: Report, tokens_css: Path, text: str) -> None:
    """O trecho imediatamente antes dos seletores principais é só comentário/whitespace.

    Um ``*/`` dentro de um comentário encerra o comentário antes do previsto
    pela especificação CSS, e o bloco seguinte deixa de ser aplicado.
    """
    for selector in (":root {", ':root[data-md3-theme="active"] {'):
        position = text.find(selector)
        if position < 0:
            continue
        segment_start = text.rfind("}", 0, position) + 1
        segment = text[segment_start:position]
        leftover = re.sub(r"/\*.*?\*/", "", segment, flags=re.DOTALL).strip()
        if leftover:
            last_line = leftover.splitlines()[-1].strip()
            report.warning(
                f"{tokens_css.name}: conteúdo fora de comentário antes de {selector!r} "
                f"({last_line[:60]}); um '*/' interno pode ter fechado o comentário "
                "antes do previsto"
            )


def strip_css_comments(text: str) -> str:
    """Remove comentários preservando offsets e quebras de linha."""
    return re.sub(
        r"/\*.*?\*/",
        lambda match: re.sub(r"[^\n]", " ", match.group(0)),
        text,
        flags=re.DOTALL,
    )


def theme_definitions_and_references(
        theme_dir: Path) -> tuple[set[str], list[tuple[str, int, str]]]:
    """Tokens definidos e referências var() de todos os CSS do tema.

    O tema é o conjunto de ``*.css`` do diretório: um token definido em um
    arquivo (por exemplo ``md3-tokens.css``) resolve a referência de outro
    (``md3-utilities.css``), pois todos são carregados juntos. Referências a
    tokens externos (Lumo/Vaadin/Aura) são descartadas.
    """
    definitions: set[str] = set()
    references: list[tuple[str, int, str]] = []
    for css_file in sorted(theme_dir.glob("*.css")):
        text = strip_css_comments(css_file.read_text(encoding="utf-8"))
        definitions.update(match.group(1) for match in THEME_DECLARATION.finditer(text))
        for match in VAR_REFERENCE.finditer(text):
            name = match.group(1)
            if name.startswith(EXTERNAL_TOKEN_PREFIXES):
                continue
            line = text.count("\n", 0, match.start()) + 1
            references.append((css_file.name, line, name))
    return definitions, references


def check_css_references(report: Report, theme_dir: Path) -> None:
    """Toda referência var() do tema resolve para um token definido no tema."""
    if not theme_dir.is_dir():
        report.warning(f"diretório do tema não encontrado: {theme_dir}")
        return
    definitions, references = theme_definitions_and_references(theme_dir)
    unresolved = [
        (css_name, line, name)
        for css_name, line, name in references
        if name not in definitions
    ]
    for css_name, line, name in unresolved:
        report.error(f"{css_name}:{line}: var({name}) não definido no CSS do tema")
    if not unresolved:
        report.ok(
            f"referências var() do tema: {len(references)} resolvidas "
            f"em {len(definitions)} tokens definidos"
        )


# --- Ponto de entrada -----------------------------------------------------


def default_paths() -> dict[str, Path]:
    """Caminhos padrão derivados da localização do script."""
    harness = Path(__file__).resolve().parent.parent
    view = harness.parent / "ia-core-view"
    theme = view / "src/main/resources/META-INF/resources/themes/core"
    return {
        "docs_dir": harness / "docs/design-system",
        "tokens_css": theme / "ia-tokens.css",
        "md3_css": theme / "md3-tokens.css",
        "java_src": view / "src/main/java",
    }


def parse_args(argv: list[str] | None) -> argparse.Namespace:
    """Lê os argumentos de linha de comando."""
    defaults = default_paths()
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[1])
    parser.add_argument("--docs-dir", type=Path, default=defaults["docs_dir"])
    parser.add_argument("--tokens-css", type=Path, default=defaults["tokens_css"])
    parser.add_argument("--md3-css", type=Path, default=defaults["md3_css"])
    parser.add_argument("--java-src", type=Path, default=defaults["java_src"])
    parser.add_argument("--quiet", action="store_true")
    return parser.parse_args(argv)


def run(args: argparse.Namespace) -> int:
    """Executa todas as verificações e imprime o relatório."""
    inputs = {
        "docs-dir": args.docs_dir,
        "tokens-css": args.tokens_css,
        "md3-css": args.md3_css,
        "java-src": args.java_src,
    }
    missing = [f"{name}: {path}" for name, path in inputs.items() if not path.exists()]
    if missing:
        print("ERRO: caminho(s) inexistente(s):", file=sys.stderr)
        for item in missing:
            print(f"  - {item}", file=sys.stderr)
        return 2

    tokens_md = args.docs_dir / "tokens.md"
    if not tokens_md.exists():
        print(f"ERRO: documentação não encontrada: {tokens_md}", file=sys.stderr)
        return 2

    report = Report()
    css_text = args.tokens_css.read_text(encoding="utf-8")
    md3_text = args.md3_css.read_text(encoding="utf-8")

    root_declarations = parse_declarations(extract_block(css_text, ROOT_BLOCK))
    md3_declarations = parse_declarations(extract_block(css_text, MD3_BLOCK))
    root = as_map(root_declarations)
    md3 = as_map(md3_declarations)
    css_names = {name for name, _ in root_declarations} | {name for name, _ in md3_declarations}
    md3_css_names = {name for name, _ in parse_declarations(md3_text)}

    for block_name, declarations in ((":root", root_declarations),
                                     ("bloco MD3", md3_declarations)):
        for token in duplicate_names(declarations):
            report.error(f"{token} declarado mais de uma vez no {block_name}")

    documented = {token for token, _ in markdown_token_rows(tokens_md)}
    check_documentation(report, tokens_md, css_names)
    check_blocks(report, root, md3)
    check_references(report, root, md3, md3_css_names)
    check_doc_mapping(report, tokens_md, root, md3)
    check_legacy_docs(report, args.docs_dir, css_names, documented)
    check_styles_import(report, args.tokens_css)
    check_comment_integrity(report, args.tokens_css, css_text)
    check_css_references(report, args.tokens_css.parent)

    palette: dict[str, list[str]] = {}
    for css_file in sorted(args.tokens_css.parent.glob("*.css")):
        for value, tokens in color_values(css_file.read_text(encoding="utf-8")).items():
            owners = palette.setdefault(value, [])
            owners.extend(f"{css_file.name}:{token}" for token in sorted(tokens))
    for owners in palette.values():
        owners.sort()
    check_java_palette(report, args.java_src, palette)

    if not args.quiet:
        print("validate_tokens.py - consistência da camada semântica --ia-*\n")
        for label, path in inputs.items():
            print(f"  {label:11} {path}")
        print()
        for message in report.passed:
            print(f"OK    {message}")
    for message in report.warnings:
        print(f"AVISO {message}")
    for message in report.errors:
        print(f"ERRO  {message}")

    print()
    if report.errors:
        print(f"RESULTADO: FALHOU ({len(report.errors)} erro(s), "
              f"{len(report.warnings)} aviso(s))")
    else:
        print(f"RESULTADO: OK (0 erros, {len(report.warnings)} aviso(s))")
    return report.exit_code


def main(argv: list[str] | None = None) -> int:
    """Entrada do script."""
    return run(parse_args(argv))


if __name__ == "__main__":
    sys.exit(main())
