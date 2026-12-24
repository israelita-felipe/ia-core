#!/usr/bin/env python3
"""
Relatório de drift entre o design system documentado e o uso real no código.

<description>
Compara, por módulo view (ia-core-*-view), o código com a design spec:
  - componentes instanciados no Java x catálogo de componentes
    (docs/design-system/spec/components.yaml). Componente fora do catálogo
    gratuito ou componente Pro é drift que falha;
  - imports Java e dependências Maven de componentes Pro;
  - tokens --ia-* referenciados no CSS/Java x tokens documentados
    (docs/design-system/spec/tokens.json). Referência a token não documentado
    vira aviso (divergência menor);
  - tokens documentados sem uso (órfãos) em nenhum módulo. Token órfão é drift
    que falha, exceto os aceitos no baseline de ratchet
    (config/design-drift-baseline.txt).

O relatório é impresso no console e gravado em docs/coverage/design-drift.md.
Sai com 0 quando não há drift novo, 1 quando há drift e 2 quando um arquivo
está ausente, ilegível ou estruturalmente inválido.
</description>

Uso:
    python3 detect_design_drift.py [--code-root DIR] [--components-yaml ARQUIVO]
                                   [--tokens-json ARQUIVO] [--baseline ARQUIVO]
                                   [--report ARQUIVO] [--module NOME]...
                                   [--update-baseline] [--no-report] [--quiet]

Argumentos:
    --code-root       Diretório que contém os módulos ia-core-*-view.
    --components-yaml Catálogo de componentes com metadados.
    --tokens-json     Tokens em JSON no formato W3C DTCG.
    --baseline        Baseline ratchet dos tokens órfãos aceitos.
    --report          Relatório Markdown gerado (vazio desliga).
    --module          Analisa apenas o módulo indicado (pode repetir).
    --update-baseline Regrava o baseline com os tokens órfãos atuais.
    --no-report       Não grava o relatório Markdown.
    --quiet           Mostra apenas erros, avisos e o resultado.
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from dataclasses import dataclass, field
from datetime import date
from pathlib import Path

try:
    import yaml
except ImportError:  # pragma: no cover - ambiente sem PyYAML
    yaml = None  # type: ignore[assignment]

# --- Expressões regulares -------------------------------------------------

IA_TOKEN = re.compile(r"--ia-[a-z0-9-]+")
VAR_REFERENCE = re.compile(r"var\(\s*(--ia-[a-z0-9-]+)")
CSS_COMMENT = re.compile(r"/\*.*?\*/", re.DOTALL)
JAVA_IMPORT = re.compile(r"^\s*import\s+(static\s+)?([\w.]+)\s*;", re.MULTILINE)
JAVA_NEW = re.compile(r"\bnew\s+([A-Z][A-Za-z0-9_]*)\s*(?:<[^;()]*>)?\s*\(")
JAVA_BLOCK_COMMENT = re.compile(r"/\*.*?\*/", re.DOTALL)
JAVA_LINE_COMMENT = re.compile(r"//[^\n]*")
POM_ARTIFACT = re.compile(r"<artifactId>\s*([\w.-]+)\s*</artifactId>")
CSS_CLASS_USE = re.compile(r'(?:addClassName|setClassName)\(\s*"([^"]+)"')
BASELINE_FLOOR = re.compile(r"^#\s*ratchet-floor:\s*ORPHAN_TOKEN=(\d+)\s*$")
BASELINE_KIND = "ORPHAN_TOKEN"

# Arquivos que *declaram* a camada de tokens. Neles só uma referência
# var(--ia-*) conta como uso: a própria declaração não é uso.
TOKEN_DEFINITION_FILES = {"ia-tokens.css", "md3-tokens.css"}

# Pacotes Java dos componentes Pro do Vaadin (components.md §4).
PRO_PACKAGES = (
    "com.vaadin.flow.component.board",
    "com.vaadin.flow.component.charts",
    "com.vaadin.flow.component.crud",
    "com.vaadin.flow.component.dashboard",
    "com.vaadin.flow.component.gridpro",
    "com.vaadin.flow.component.map",
    "com.vaadin.flow.component.pdfviewer",
    "com.vaadin.flow.component.richtexteditor",
    "com.vaadin.flow.component.spreadsheet",
    "com.vaadin.testbench",
)

# Artefatos Maven dos produtos Pro/TestBench do Vaadin.
PRO_ARTIFACTS = {
    "vaadin-board-flow",
    "vaadin-charts-flow",
    "vaadin-crud-flow",
    "vaadin-dashboard-flow",
    "vaadin-grid-pro-flow",
    "vaadin-map-flow",
    "vaadin-pdf-viewer-flow",
    "vaadin-rich-text-editor-flow",
    "vaadin-spreadsheet-flow",
    "vaadin-testbench",
    "vaadin-testbench-core",
    "vaadin-testbench-junit5",
}

SKIPPED_PARTS = {"target", "generated", "node_modules"}


# --- Relatório ------------------------------------------------------------


@dataclass
class Report:
    """Acumula problemas estruturais, divergências, avisos e aprovações."""

    invalid: list[str] = field(default_factory=list)
    errors: list[str] = field(default_factory=list)
    warnings: list[str] = field(default_factory=list)
    passed: list[str] = field(default_factory=list)

    def structural(self, message: str) -> None:
        """Registra um arquivo ausente, ilegível ou estruturalmente inválido."""
        self.invalid.append(message)

    def error(self, message: str) -> None:
        """Registra um drift que falha o build."""
        self.errors.append(message)

    def warning(self, message: str) -> None:
        """Registra uma divergência menor, que não altera o código de saída."""
        self.warnings.append(message)

    def ok(self, message: str) -> None:
        """Registra uma verificação aprovada."""
        self.passed.append(message)

    @property
    def exit_code(self) -> int:
        """Código de saída: 2 inválido, 1 drift, 0 consistente."""
        if self.invalid:
            return 2
        return 1 if self.errors else 0


@dataclass
class ModuleScan:
    """Uso real de uma módulo view: componentes, tokens e classes CSS."""

    name: str
    path: Path
    java_main: int = 0
    java_test: int = 0
    instantiations: dict[str, int] = field(default_factory=dict)
    tokens: set[str] = field(default_factory=set)
    css_classes: set[str] = field(default_factory=set)
    errors: list[str] = field(default_factory=list)
    warnings: list[str] = field(default_factory=list)

    @property
    def component_kinds(self) -> int:
        """Quantidade de componentes distintos do catálogo instanciados."""
        return len(self.instantiations)

    @property
    def component_total(self) -> int:
        """Quantidade total de instanciações de componentes do catálogo."""
        return sum(self.instantiations.values())


# --- Leitura de arquivos --------------------------------------------------


def read_text(path: Path, report: Report) -> str | None:
    """Lê um arquivo de texto; registra o problema quando ausente/ilegível."""
    if not path.is_file():
        report.structural(f"arquivo ausente: {path}")
        return None
    try:
        return path.read_text(encoding="utf-8")
    except OSError as error:
        report.structural(f"não foi possível ler {path}: {error}")
        return None


def load_json(path: Path, report: Report) -> object | None:
    """Carrega um JSON; registra o problema quando ausente ou malformado."""
    text = read_text(path, report)
    if text is None:
        return None
    try:
        return json.loads(text)
    except json.JSONDecodeError as error:
        report.structural(f"{path}: JSON inválido ({error})")
        return None


def load_yaml(path: Path, report: Report) -> object | None:
    """Carrega um YAML; registra o problema quando ausente ou malformado."""
    text = read_text(path, report)
    if text is None or yaml is None:
        return None
    try:
        return yaml.safe_load(text)
    except yaml.YAMLError as error:
        report.structural(f"{path}: YAML inválido ({error})")
        return None


def source_files(root: Path, suffix: str):
    """Arquivos do código, ignorando target, frontend gerado e node_modules."""
    for path in sorted(root.rglob(f"*{suffix}")):
        if SKIPPED_PARTS & set(path.parts):
            continue
        yield path


# --- Design spec ----------------------------------------------------------


def collect_token_names(node: object, path: tuple[str, ...], names: set[str]) -> None:
    """Coleta os nomes CSS (--ia-*) de todos os tokens DTCG da árvore."""
    if not isinstance(node, dict):
        return
    if "$value" in node:
        names.add("--ia-" + "-".join(path))
        return
    for key, value in node.items():
        if not key.startswith("$"):
            collect_token_names(value, path + (key,), names)


def token_names(data: object, report: Report) -> set[str]:
    """Nomes CSS documentados em tokens.json."""
    names: set[str] = set()
    if not isinstance(data, dict):
        report.structural("tokens.json: a raiz do JSON deve ser um objeto")
        return names
    collect_token_names(data, (), names)
    if not names:
        report.structural("tokens.json: nenhum token encontrado")
    return names


def catalog(
    data: object, report: Report
) -> tuple[dict[str, dict], set[str]]:
    """Índice tipo -> entrada do catálogo e o conjunto de não-componentes."""
    type_owner: dict[str, dict] = {}
    non_components: set[str] = set()
    if not isinstance(data, dict):
        report.structural("components.yaml: a raiz do YAML deve ser um mapa")
        return type_owner, non_components

    declared = data.get("non_components")
    if not isinstance(declared, list) or not all(isinstance(n, str) for n in declared):
        report.structural("components.yaml: non_components deve ser uma lista de textos")
    else:
        non_components = set(declared)

    for section in ("components", "pro_components"):
        entries = data.get(section)
        if not isinstance(entries, list):
            report.structural(f"components.yaml: {section} deve ser uma lista")
            continue
        for entry in entries:
            if not isinstance(entry, dict):
                report.structural(f"components.yaml: {section} tem entrada que não é mapa")
                continue
            types = entry.get("types")
            if not isinstance(types, list):
                continue
            for type_name in types:
                if isinstance(type_name, str):
                    type_owner[type_name] = entry
    if not type_owner:
        report.structural("components.yaml: nenhum tipo de componente encontrado")
    return type_owner, non_components


# --- Varredura do código --------------------------------------------------


def strip_java_comments(source: str) -> str:
    """Remove comentários Java preservando as quebras de linha e as posições."""
    without_block = JAVA_BLOCK_COMMENT.sub(
        lambda match: re.sub(r"[^\n]", " ", match.group(0)), source
    )
    return JAVA_LINE_COMMENT.sub(lambda match: " " * len(match.group(0)), without_block)


def strip_css_comments(source: str) -> str:
    """Remove comentários CSS preservando as quebras de linha."""
    return CSS_COMMENT.sub(lambda match: re.sub(r"[^\n]", " ", match.group(0)), source)


def enclosing_types(import_path: str) -> list[str]:
    """Tipos aninhados do mais interno ao mais externo em um import.

    ``com.vaadin.flow.component.upload.UploadI18N.AddFiles`` vira
    ``[AddFiles, UploadI18N]``; ``...component.button.Button`` vira ``[Button]``.
    """
    candidates: list[str] = []
    for segment in reversed(import_path.split(".")):
        if not segment[:1].isupper():
            break
        candidates.append(segment)
    return candidates


def line_of(source: str, offset: int) -> int:
    """Número da linha (1-based) de uma posição no texto."""
    return source.count("\n", 0, offset) + 1


def scan_components(
    report: Report,
    scan: ModuleScan,
    type_owner: dict[str, dict],
    non_components: set[str],
) -> None:
    """Varre o Java do módulo: componentes, imports Pro e classes CSS."""
    for java_file in source_files(scan.path, ".java"):
        try:
            raw = java_file.read_text(encoding="utf-8")
        except OSError as error:
            scan.errors.append(f"{java_file}: não foi possível ler ({error})")
            continue
        source = strip_java_comments(raw)
        if java_file.relative_to(scan.path).parts[:2] == ("src", "test"):
            scan.java_test += 1
        else:
            scan.java_main += 1

        imports: dict[str, str] = {}
        for match in JAVA_IMPORT.finditer(source):
            full = match.group(2)
            imports[full.split(".")[-1]] = full
            if any(full == pkg or full.startswith(pkg + ".") for pkg in PRO_PACKAGES):
                scan.errors.append(
                    f"{java_file}:{line_of(source, match.start())}: import de "
                    f"componente Pro ({full})"
                )

        for match in JAVA_NEW.finditer(source):
            type_name = match.group(1)
            import_path = imports.get(type_name)
            if import_path is None:
                continue
            if not import_path.startswith(("com.vaadin.flow.component", "com.ia.core")):
                continue
            # Imports do Vaadin são estritos: todo tipo precisa resolver no
            # catálogo ou em non_components. Imports do ia-core são verificados
            # apenas quando o tipo é um componente do catálogo.
            strict = import_path.startswith("com.vaadin.flow.component")
            entry = None
            ignored = False
            for candidate in enclosing_types(import_path):
                if candidate in type_owner:
                    entry = type_owner[candidate]
                    break
                if candidate in non_components:
                    ignored = True
                    break
            location = f"{java_file}:{line_of(source, match.start())}"
            if entry is not None and entry.get("tier") == "pro":
                scan.errors.append(
                    f"{location}: componente Pro {entry.get('name')} é proibido "
                    f"(alternativa gratuita: {entry.get('alternative')})"
                )
            elif entry is not None:
                ident = str(entry.get("id", type_name))
                scan.instantiations[ident] = scan.instantiations.get(ident, 0) + 1
            elif strict and not ignored:
                scan.errors.append(
                    f"{location}: componente {type_name} ({import_path}) não está no catálogo"
                )

        for match in CSS_CLASS_USE.finditer(source):
            scan.css_classes.add(match.group(1))


def scan_pro_dependencies(scan: ModuleScan) -> None:
    """Falha quando o pom.xml do módulo declara dependência Pro/TestBench."""
    pom = scan.path / "pom.xml"
    if not pom.is_file():
        return
    for artifact in POM_ARTIFACT.findall(pom.read_text(encoding="utf-8")):
        if artifact in PRO_ARTIFACTS or "testbench" in artifact or artifact.endswith("-pro"):
            scan.errors.append(
                f"{pom}: dependência de componente Pro/TestBench ({artifact})"
            )


def scan_tokens(
    scan: ModuleScan, references: dict[str, set[str]]
) -> None:
    """Coleta os tokens --ia-* usados no CSS/Java do módulo (main e test)."""
    for path in sorted(scan.path.rglob("*")):
        if SKIPPED_PARTS & set(path.parts) or path.suffix not in (".css", ".java"):
            continue
        try:
            raw = path.read_text(encoding="utf-8")
        except OSError as error:
            scan.warnings.append(f"{path}: não foi possível ler ({error})")
            continue
        if path.suffix == ".css":
            text = strip_css_comments(raw)
            found = (
                VAR_REFERENCE.findall(text)
                if path.name in TOKEN_DEFINITION_FILES
                else IA_TOKEN.findall(text)
            )
        else:
            found = IA_TOKEN.findall(strip_java_comments(raw))
        for token in found:
            if token.endswith("-"):
                # prefixo de concatenação ("--ia-size-" + nome), não é token
                continue
            scan.tokens.add(token)
            references.setdefault(token, set()).add(scan.name)


# --- Baseline ratchet -----------------------------------------------------


@dataclass
class Baseline:
    """Tokens órfãos aceitos, com o piso do ratchet declarado no arquivo."""

    path: Path
    tokens: set[str] = field(default_factory=set)
    floor: int | None = None


def load_baseline(path: Path, report: Report, required: bool = True) -> Baseline:
    """Lê o baseline; apenas ORPHAN_TOKEN é aceito, com piso opcional.

    ``required=False`` permite a primeira geração com ``--update-baseline``.
    """
    baseline = Baseline(path)
    if not required and not path.is_file():
        return baseline
    text = read_text(path, report)
    if text is None:
        return baseline
    for number, line in enumerate(text.splitlines(), start=1):
        stripped = line.strip()
        if not stripped:
            continue
        if stripped.startswith("#"):
            floor = BASELINE_FLOOR.match(stripped)
            if floor:
                baseline.floor = int(floor.group(1))
            continue
        kind, _, token = stripped.partition(" ")
        token = token.strip()
        if kind != BASELINE_KIND:
            report.structural(
                f"{path}:{number}: a baseline aceita apenas {BASELINE_KIND}, não {kind!r}"
            )
            continue
        if not IA_TOKEN.fullmatch(token):
            report.structural(f"{path}:{number}: token inválido {token!r}")
            continue
        baseline.tokens.add(token)
    return baseline


def baseline_text(orphans: set[str]) -> str:
    """Conteúdo do baseline regravado a partir dos órfãos atuais."""
    lines = [
        "# Design drift baseline - ratchet do profile `view-drift`",
        "#",
        "# Lista os tokens --ia-* documentados em",
        "# docs/design-system/spec/tokens.json e ainda sem uso nos módulos view.",
        "# O gate falha somente em tokens órfãos NOVOS; componente Pro e",
        "# componente fora do catálogo nunca entram aqui.",
        "#",
        "# REDUÇÃO (permitida e registrada): use o token (ou remova-o da spec) e rode",
        "#   python3 ia-core-harness/scripts/detect_design_drift.py --update-baseline",
        "# O piso do ratchet desce junto e trava a redução.",
        "#",
        "# CRESCIMENTO (somente com justificativa documentada): um token órfão novo",
        "# é drift e deve falhar; aceitá-lo exige justificativa na revisão e a",
        "# atualização consciente do baseline.",
        "#",
        "# NUNCA edite entradas à mão para \"passar\": o gate roda no build.",
        "# Relatório: ia-core-harness/docs/coverage/design-drift.md",
        f"# ratchet-floor: {BASELINE_KIND}={len(orphans)}",
    ]
    lines.extend(f"{BASELINE_KIND} {token}" for token in sorted(orphans))
    return "\n".join(lines) + "\n"


# --- Módulos --------------------------------------------------------------


def discover_modules(code_root: Path, report: Report) -> list[Path]:
    """Módulos ia-core-*-view de produção (com src/main), exceto os de teste."""
    if not code_root.is_dir():
        report.structural(f"diretório de código ausente: {code_root}")
        return []
    modules = [
        path
        for path in sorted(code_root.glob("ia-core-*view"))
        if path.is_dir()
        and (path / "src/main").is_dir()
        and not path.name.endswith("-test")
    ]
    if not modules:
        report.structural(f"nenhum módulo ia-core-*view encontrado em {code_root}")
    return modules


# --- Relatório Markdown ---------------------------------------------------


def summary_table(scans: list[ModuleScan]) -> list[str]:
    """Tabela por módulo do relatório Markdown."""
    rows = [
        "| Módulo | Java (main/test) | Componentes | Tokens | Classes CSS |",
        "|---|---|---|---|---|",
    ]
    for scan in scans:
        rows.append(
            f"| `{scan.name}` | {scan.java_main}/{scan.java_test} | "
            f"{scan.component_total} ({scan.component_kinds} tipos) | "
            f"{len(scan.tokens)} | {len(scan.css_classes)} |"
        )
    return rows


def module_section(scan: ModuleScan) -> list[str]:
    """Detalhe de um módulo: contagens, erros e avisos."""
    lines = [
        f"### `{scan.name}`",
        "",
        f"- Caminho: `{scan.path}`",
        f"- Java: {scan.java_main} arquivo(s) em `src/main`, "
        f"{scan.java_test} em `src/test`",
        f"- Componentes do catálogo: {scan.component_total} instanciação(ões) de "
        f"{scan.component_kinds} tipo(s)"
        + (
            " - " + ", ".join(
                f"`{ident}` x{count}" for ident, count in sorted(scan.instantiations.items())
            )
            if scan.instantiations
            else ""
        ),
        f"- Tokens `--ia-*` referenciados: {len(scan.tokens)}",
        f"- Classes CSS usadas: {len(scan.css_classes)}",
    ]
    if scan.errors:
        lines.append("- Erros:")
        lines.extend(f"  - {message}" for message in scan.errors)
    if scan.warnings:
        lines.append("- Avisos:")
        lines.extend(f"  - {message}" for message in scan.warnings)
    lines.append("")
    return lines


def render_markdown(
    scans: list[ModuleScan],
    references: dict[str, set[str]],
    spec_total: int,
    unknown: list[str],
    orphans: list[str],
    new_orphans: list[str],
    stale: list[str],
    baseline: Baseline,
    report: Report,
    code_root: Path,
    components_yaml: Path,
    tokens_json: Path,
) -> str:
    """Monta o relatório Markdown completo."""
    lines = [
        "# Design drift report",
        "",
        "Drift entre o design system documentado e o uso real nos módulos view.",
        "Rastreabilidade: T-045, UC-085, RN-VIEW-001 (VIW_023), TC-CDU085-005, D-15.",
        "",
        f"- Data: {date.today().isoformat()}",
        f"- Código: `{code_root}`",
        f"- Catálogo: `{components_yaml}`",
        f"- Tokens: `{tokens_json}`",
        f"- Baseline: `{baseline.path}`",
        "- Comando: `python3 ia-core-harness/scripts/detect_design_drift.py` "
        "ou `./mvnw -Pview-drift validate`",
        "",
        "## Resumo por módulo",
        "",
        *summary_table(scans),
        "",
        "## Detalhe por módulo",
        "",
    ]
    for scan in scans:
        lines.extend(module_section(scan))

    lines.extend([
        "## Tokens",
        "",
        f"- Documentados em `tokens.json`: {spec_total} - "
        f"{spec_total - len(orphans)} referenciados no código e {len(orphans)} órfãos.",
        f"- Referências fora da spec (aviso): {len(unknown)}.",
        f"- Órfãos aceitos no baseline: {len(baseline.tokens) - len(stale)}",
        f"- Órfãos novos (falham): {len(new_orphans)}",
        f"- Aceitos que deixaram de ser órfãos (redução): {len(stale)}",
        "",
    ])
    if orphans:
        lines.extend([
            "### Tokens órfãos (documentados sem uso)",
            "",
            "| Token | Situação |",
            "|---|---|",
        ])
        for token in orphans:
            status = "NOVO - falha" if token in new_orphans else "aceito no baseline"
            lines.append(f"| `{token}` | {status} |")
        lines.append("")
    if stale:
        lines.extend([
            "### Baseline resolvido",
            "",
            "Estes tokens não são mais órfãos; rode `--update-baseline` para travar a redução:",
            "",
        ])
        lines.extend(f"- `{token}`" for token in stale)
        lines.append("")
    if unknown:
        lines.extend([
            "### Tokens referenciados fora da spec (aviso)",
            "",
            "| Token | Módulos |",
            "|---|---|",
        ])
        for token in unknown:
            modules = ", ".join(sorted(references[token]))
            lines.append(f"| `{token}` | {modules} |")
        lines.append("")

    lines.extend(["## Resultado", ""])
    if report.invalid:
        lines.append(f"ARQUIVO INVÁLIDO ({len(report.invalid)} problema(s))")
        lines.extend(f"- {message}" for message in report.invalid)
    elif report.errors:
        lines.append(f"FALHOU ({len(report.errors)} drift(s))")
        lines.extend(f"- {message}" for message in report.errors)
    else:
        lines.append(f"OK (0 drift, {len(report.warnings)} aviso(s))")
    lines.append("")
    return "\n".join(lines)


# --- Ponto de entrada -----------------------------------------------------


def default_paths() -> dict[str, Path]:
    """Caminhos padrão derivados da localização do script."""
    harness = Path(__file__).resolve().parent.parent
    spec = harness / "docs/design-system/spec"
    return {
        "code_root": harness.parent,
        "components_yaml": spec / "components.yaml",
        "tokens_json": spec / "tokens.json",
        "baseline": harness / "config/design-drift-baseline.txt",
        "report": harness / "docs/coverage/design-drift.md",
    }


def parse_args(argv: list[str] | None) -> argparse.Namespace:
    """Lê os argumentos de linha de comando."""
    defaults = default_paths()
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[1])
    parser.add_argument("--code-root", type=Path, default=defaults["code_root"])
    parser.add_argument("--components-yaml", type=Path, default=defaults["components_yaml"])
    parser.add_argument("--tokens-json", type=Path, default=defaults["tokens_json"])
    parser.add_argument("--baseline", type=Path, default=defaults["baseline"])
    parser.add_argument("--report", type=Path, default=defaults["report"])
    parser.add_argument("--module", action="append", metavar="NOME")
    parser.add_argument("--update-baseline", action="store_true")
    parser.add_argument("--no-report", action="store_true")
    parser.add_argument("--quiet", action="store_true")
    return parser.parse_args(argv)


def run(args: argparse.Namespace) -> int:
    """Executa a varredura, imprime o resumo e grava o relatório."""
    report = Report()
    if yaml is None:
        print("ERRO: PyYAML não está instalado (pip install pyyaml)", file=sys.stderr)
        return 2

    components_data = load_yaml(args.components_yaml, report)
    tokens_data = load_json(args.tokens_json, report)
    baseline = load_baseline(args.baseline, report, required=not args.update_baseline)
    modules = discover_modules(args.code_root, report)
    if args.module:
        wanted = set(args.module)
        found = {path.name for path in modules}
        for missing in sorted(wanted - found):
            report.structural(f"módulo não encontrado em {args.code_root}: {missing}")
        modules = [path for path in modules if path.name in wanted]

    type_owner, non_components = catalog(components_data, report)
    spec_tokens = token_names(tokens_data, report)

    if report.invalid:
        # Entradas inválidas: não há varredura confiável nem relatório a gerar.
        for message in report.invalid:
            print(f"INVALIDO {message}")
        print()
        print(f"RESULTADO: ARQUIVO INVÁLIDO ({len(report.invalid)} problema(s))")
        return 2

    scans = [ModuleScan(path.name, path) for path in modules]
    references: dict[str, set[str]] = {}
    for scan in scans:
        scan_components(report, scan, type_owner, non_components)
        scan_pro_dependencies(scan)
        scan_tokens(scan, references)
        report.errors.extend(scan.errors)
        report.warnings.extend(scan.warnings)

    orphans = sorted(spec_tokens - set(references))
    new_orphans = [token for token in orphans if token not in baseline.tokens]
    stale = sorted(baseline.tokens - set(orphans))
    unknown = sorted(set(references) - spec_tokens)

    if args.update_baseline:
        args.baseline.parent.mkdir(parents=True, exist_ok=True)
        args.baseline.write_text(baseline_text(set(orphans)), encoding="utf-8")
        baseline = load_baseline(args.baseline, report)
        new_orphans = [token for token in orphans if token not in baseline.tokens]
        stale = sorted(baseline.tokens - set(orphans))
        print(f"baseline regravado: {args.baseline} ({len(orphans)} órfão(s))")

    for token in new_orphans:
        report.error(
            f"token órfão: {token} não é referenciado por nenhum CSS/Java dos "
            "módulos view (use-o ou aceite-o no baseline com justificativa)"
        )
    for token in stale:
        report.warning(
            f"baseline: {token} deixou de ser órfão; rode --update-baseline "
            "para travar a redução"
        )
    for token in unknown:
        report.warning(
            f"token referenciado fora da spec: {token} "
            f"({', '.join(sorted(references[token]))})"
        )
    if baseline.floor is not None and baseline.floor != len(baseline.tokens):
        report.error(
            f"ratchet-floor declara {BASELINE_KIND}={baseline.floor}, mas o "
            f"baseline tem {len(baseline.tokens)} entrada(s)"
        )
    if not new_orphans and not stale:
        report.ok(
            f"tokens: {len(spec_tokens)} documentados, {len(orphans)} órfãos "
            f"aceitos no baseline, 0 novos"
        )
    for scan in scans:
        report.ok(
            f"{scan.name}: {scan.component_total} componente(s), "
            f"{len(scan.tokens)} token(s), {len(scan.css_classes)} classe(s) CSS"
        )

    return finish(
        args, report, scans, references, len(spec_tokens), unknown, orphans,
        new_orphans, stale,
    )


def finish(
    args: argparse.Namespace,
    report: Report,
    scans: list[ModuleScan],
    references: dict[str, set[str]],
    spec_total: int,
    unknown: list[str],
    orphans: list[str],
    new_orphans: list[str],
    stale: list[str],
) -> int:
    """Imprime o resumo, grava o Markdown e devolve o código de saída."""
    baseline = load_baseline(args.baseline, Report())

    if not args.quiet:
        print("detect_design_drift.py - drift entre design system e código\n")
        print(f"  {'code-root':16} {args.code_root}")
        print(f"  {'components-yaml':16} {args.components_yaml}")
        print(f"  {'tokens-json':16} {args.tokens_json}")
        print(f"  {'baseline':16} {args.baseline}")
        print(f"  {'report':16} {args.report}")
        print()
        print(f"  {'módulo':28} {'java':>7} {'comp.':>6} {'tokens':>7} {'classes':>8}")
        for scan in scans:
            java = f"{scan.java_main}+{scan.java_test}"
            print(
                f"  {scan.name:28} {java:>7} {scan.component_total:>6} "
                f"{len(scan.tokens):>7} {len(scan.css_classes):>8}"
            )
        print()
        print(
            f"  tokens: {len(orphans)} órfão(s) - {len(new_orphans)} novo(s), "
            f"{len(orphans) - len(new_orphans)} aceito(s) no baseline, "
            f"{len(stale)} resolvido(s)"
        )
        print(f"  tokens fora da spec (aviso): {len(unknown)}")
        print()

    if not args.no_report and args.report:
        markdown = render_markdown(
            scans, references, spec_total, unknown, orphans, new_orphans,
            stale, baseline, report, args.code_root, args.components_yaml,
            args.tokens_json,
        )
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(markdown, encoding="utf-8")
        if not args.quiet:
            print(f"relatório gravado em {args.report}\n")

    if not args.quiet:
        for message in report.passed:
            print(f"OK    {message}")
    for message in report.warnings:
        print(f"AVISO {message}")
    for message in report.errors:
        print(f"ERRO  {message}")
    for message in report.invalid:
        print(f"INVALIDO {message}")

    print()
    if report.exit_code == 2:
        print(f"RESULTADO: ARQUIVO INVÁLIDO ({len(report.invalid)} problema(s), "
              f"{len(report.errors)} drift(s))")
    elif report.exit_code == 1:
        print(f"RESULTADO: FALHOU ({len(report.errors)} drift(s), "
              f"{len(report.warnings)} aviso(s))")
    else:
        print(f"RESULTADO: OK (0 drift, {len(report.warnings)} aviso(s))")
    return report.exit_code


def main(argv: list[str] | None = None) -> int:
    """Entrada do script."""
    return run(parse_args(argv))


if __name__ == "__main__":
    sys.exit(main())
