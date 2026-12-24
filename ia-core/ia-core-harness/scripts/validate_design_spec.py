#!/usr/bin/env python3
"""
Validador da design spec legível por máquina do ia-core-view.

<description>
Confere a consistência entre:
  - a especificação legível por máquina (docs/design-system/spec/tokens.json
    no formato W3C DTCG e docs/design-system/spec/components.yaml);
  - a documentação em prosa (docs/design-system/tokens.md e components.md);
  - a fonte executável de tokens (themes/core/ia-tokens.css);
  - o código Java dos módulos view (componentes instanciados).

tokens.json:
  - estrutura DTCG (grupos, tokens, $type/$value, aliases {grupo.token});
  - cada token mapeia para a custom property --ia-<caminho com hífens>;
  - o conjunto e os valores conferem com o bloco :root de ia-tokens.css
    (aliases DTCG correspondem a var(--ia-*) no CSS).

components.yaml:
  - metadados obrigatórios por componente (id, categoria, tier, fábrica,
    acessibilidade, alternativa gratuita para Pro);
  - nomes equivalentes às tabelas das seções 3 e 4 de components.md;
  - nenhum componente Pro aprovado;
  - todo componente instanciado no código está no catálogo gratuito.

Sai com 0 quando está tudo consistente, 1 quando há divergência e 2 quando
um arquivo está ausente, ilegível ou estruturalmente inválido.
</description>

Uso:
    python3 validate_design_spec.py [--tokens-json ARQUIVO]
                                    [--components-yaml ARQUIVO]
                                    [--components-md ARQUIVO]
                                    [--tokens-css ARQUIVO] [--code-root DIR]
                                    [--quiet]

Argumentos:
    --tokens-json      Tokens em JSON no formato W3C DTCG.
    --components-yaml Catálogo de componentes com metadados.
    --components-md   Catálogo em prosa (components.md).
    --tokens-css      Camada semântica --ia-* (ia-tokens.css).
    --code-root       Diretório que contém os módulos ia-core-*-view.
    --quiet           Mostra apenas erros, inválidos, avisos e o resultado.
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from dataclasses import dataclass, field
from pathlib import Path

try:
    import yaml
except ImportError:  # pragma: no cover - ambiente sem PyYAML
    yaml = None  # type: ignore[assignment]

# --- Expressões regulares -------------------------------------------------

DECLARATION = re.compile(r"(--[a-z0-9-]+)\s*:\s*([^;]+);")
ROOT_BLOCK = r"^\s*:root\s*\{"
ALIAS = re.compile(r"^\{([^{}]+)\}$")
VAR_VALUE = re.compile(r"^var\(")
PURE_IA_VAR = re.compile(r"^var\(\s*(--ia-[a-z0-9-]+)\s*\)$")
HEX_COLOR = re.compile(r"#(?:[0-9a-fA-F]{8}|[0-9a-fA-F]{6}|[0-9a-fA-F]{3,4})\b")
COLOR_FUNCTION = re.compile(r"^(?:rgba?|hsla?|color-mix)\(")
NUMERIC_LENGTH = re.compile(r"^-?\d+(?:\.\d+)?(?:px|rem|em|%|vh|vw|ch|ex)$")
DURATION = re.compile(r"^\d+(?:\.\d+)?m?s$")
CUBIC_BEZIER = re.compile(r"^cubic-bezier\(\s*[-\d.]+(\s*,\s*[-\d.]+){3}\s*\)$")
FONT_WEIGHT_KEYWORD = re.compile(r"^(?:normal|bold|bolder|lighter)$")
TOKEN_NAME = re.compile(r"^[a-z0-9][a-z0-9-]*$")
COMPONENT_ID = re.compile(r"^[a-z][a-z0-9-]*$")
JAVA_IMPORT = re.compile(r"^\s*import\s+(static\s+)?([\w.]+)\s*;", re.MULTILINE)
JAVA_NEW = re.compile(r"\bnew\s+([A-Z][A-Za-z0-9_]*)\s*(?:<[^;()]*>)?\s*\(")
JAVA_BLOCK_COMMENT = re.compile(r"/\*.*?\*/", re.DOTALL)
JAVA_LINE_COMMENT = re.compile(r"//[^\n]*")

# Tipos DTCG aceitos (https://www.designtokens.org/tr/2025.10/format/).
DTCG_TYPES = {
    "boolean",
    "border",
    "cubicBezier",
    "color",
    "dimension",
    "duration",
    "fontFamily",
    "fontWeight",
    "gradient",
    "link",
    "number",
    "shadow",
    "string",
    "strokeStyle",
    "transition",
    "typography",
}

CATEGORIES = {
    "data-entry",
    "actions-feedback",
    "data-display",
    "navigation",
    "dialogs-overlays",
    "authentication",
    "layout",
    "content-html",
}

FACTORY_STATUS = {"E", "P", "B", "N", "D"}

FREE_REQUIRED_FIELDS = (
    "id",
    "name",
    "category",
    "tier",
    "approved",
    "types",
    "factory_status",
    "factory",
    "purpose",
    "accessibility",
    "avoid_when",
)

PRO_REQUIRED_FIELDS = ("id", "name", "tier", "approved", "offers")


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
        """Registra uma divergência entre arquivos."""
        self.errors.append(message)

    def warning(self, message: str) -> None:
        """Registra um aviso que não altera o código de saída."""
        self.warnings.append(message)

    def ok(self, message: str) -> None:
        """Registra uma verificação aprovada."""
        self.passed.append(message)

    @property
    def exit_code(self) -> int:
        """Código de saída: 2 inválido, 1 divergência, 0 consistente."""
        if self.invalid:
            return 2
        return 1 if self.errors else 0


# --- Leitura de arquivos ---------------------------------------------------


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


# --- Tokens DTCG ----------------------------------------------------------


@dataclass
class Token:
    """Token DTCG resolvido: caminho, tipo herdado e valor."""

    path: str
    css_name: str
    type: str
    value: object


def is_token(node: dict) -> bool:
    """Um nó é token quando possui $value."""
    return "$value" in node


def collect_tokens(node: object, path: tuple[str, ...], inherited: str | None,
                   report: Report, tokens: dict[str, Token], origin: str) -> None:
    """Percorre a árvore DTCG validando estrutura e coletando os tokens."""
    if not isinstance(node, dict):
        report.structural(f"{origin}: {'/'.join(path) or 'raiz'} não é um objeto")
        return

    token = is_token(node)
    allowed = {"$type", "$description", "$extensions", "$deprecated"}
    if token:
        allowed.add("$value")
    for key in node:
        if key.startswith("$") and key not in allowed:
            report.structural(
                f"{origin}: chave DTCG desconhecida {key!r} em {'/'.join(path) or 'raiz'}"
            )

    own_type = node.get("$type")
    if own_type is not None:
        if not isinstance(own_type, str) or own_type not in DTCG_TYPES:
            report.structural(
                f"{origin}: $type inválido {own_type!r} em {'/'.join(path) or 'raiz'}"
            )
            own_type = None
    resolved_type = own_type or inherited

    description = node.get("$description")
    if description is not None and not isinstance(description, str):
        report.structural(f"{origin}: $description não é texto em {'/'.join(path) or 'raiz'}")

    children = [key for key in node if not key.startswith("$")]
    for key in children:
        if not isinstance(key, str) or not TOKEN_NAME.match(key):
            report.structural(
                f"{origin}: nome de token/grupo inválido {key!r} em {'/'.join(path) or 'raiz'} "
                "(use minúsculas, dígitos e hífens)"
            )

    if token:
        if children:
            report.structural(
                f"{origin}: {'/'.join(path)} mistura $value com filhos {children}"
            )
        if resolved_type is None:
            report.structural(f"{origin}: {'/'.join(path)} não declara $type")
            return
        value = node["$value"]
        if isinstance(value, (dict, list)):
            report.structural(
                f"{origin}: {'/'.join(path)} usa $value composto; esta spec preserva "
                "a expressão CSS como texto"
            )
            return
        full_path = ".".join(path)
        css_name = "--ia-" + "-".join(path)
        tokens[full_path] = Token(full_path, css_name, resolved_type, value)
        return

    if not children:
        report.structural(f"{origin}: grupo vazio em {'/'.join(path) or 'raiz'}")
        return
    for key in children:
        collect_tokens(node[key], path + (key,), resolved_type, report, tokens, origin)


def value_text(value: object) -> str:
    """Representação textual de um $value simples (texto ou número)."""
    return str(value)


def type_problem(token: Token) -> str | None:
    """Descreve por que o valor não casa com o $type, ou None quando casa."""
    value = value_text(token.value).strip()
    if not value:
        return "valor vazio"
    if ALIAS.match(value) or VAR_VALUE.match(value):
        return None
    checks = {
        "color": lambda v: bool(HEX_COLOR.search(v) or COLOR_FUNCTION.match(v)),
        "dimension": lambda v: bool(NUMERIC_LENGTH.match(v)),
        "fontWeight": lambda v: bool(
            v.isdigit() or FONT_WEIGHT_KEYWORD.match(v)
        ),
        "number": lambda v: bool(re.match(r"^-?\d+(?:\.\d+)?$", v)),
        "fontFamily": lambda v: True,
        "shadow": lambda v: v == "none",
        "duration": lambda v: bool(DURATION.match(v)),
        "cubicBezier": lambda v: bool(CUBIC_BEZIER.match(v)),
        "border": lambda v: True,
        "string": lambda v: True,
    }
    check = checks.get(token.type)
    if check is None:
        return None
    return None if check(value) else f"valor {value!r} não é válido para $type {token.type}"


def extract_block(text: str, selector_pattern: str) -> str:
    """Retorna o corpo do primeiro bloco cujo seletor casa com o padrão."""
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
    return [
        (match.group(1), match.group(2).strip())
        for match in DECLARATION.finditer(without_comments)
    ]


def css_root_tokens(css_text: str, report: Report) -> dict[str, str]:
    """Declarações --ia-* do bloco :root de ia-tokens.css."""
    try:
        body = extract_block(css_text, ROOT_BLOCK)
    except ValueError as error:
        report.structural(f"ia-tokens.css: {error}")
        return {}
    declarations = parse_declarations(body)
    names = [name for name, _ in declarations]
    duplicates = sorted({name for name in names if names.count(name) > 1})
    for name in duplicates:
        report.error(f"ia-tokens.css declara {name} mais de uma vez no :root")
    others = sorted({name for name in names if not name.startswith("--ia-")})
    for name in others:
        report.warning(f"ia-tokens.css: {name} no :root não pertence à camada --ia-*")
    return {name: value for name, value in declarations if name.startswith("--ia-")}


def check_tokens_against_css(report: Report, tokens: dict[str, Token],
                             css: dict[str, str]) -> None:
    """tokens.json e ia-tokens.css têm o mesmo conjunto e os mesmos valores."""
    errors_before = len(report.errors)
    invalid_before = len(report.invalid)
    spec_names = {token.css_name for token in tokens.values()}
    css_names = set(css)

    for name in sorted(css_names - spec_names):
        report.error(f"ia-tokens.css declara {name}, ausente de tokens.json")
    for name in sorted(spec_names - css_names):
        report.error(f"tokens.json declara {name}, ausente de ia-tokens.css")

    by_css = {token.css_name: token for token in tokens.values()}
    for name in sorted(spec_names & css_names):
        token = by_css[name]
        css_value = css[name].strip()
        text = value_text(token.value).strip()
        alias = ALIAS.match(text)
        if alias:
            target = tokens.get(alias.group(1))
            if target is None:
                report.error(
                    f"tokens.json: alias {text} de {token.path} aponta para token inexistente"
                )
                continue
            if target.type != token.type:
                report.error(
                    f"tokens.json: alias {text} de {token.path} ($type {token.type}) "
                    f"aponta para {target.path} ($type {target.type})"
                )
            pure = PURE_IA_VAR.match(css_value)
            if not pure or pure.group(1) != target.css_name:
                report.error(
                    f"ia-tokens.css: {name} deveria ser var({target.css_name}) "
                    f"para espelhar o alias {text}, mas é {css_value!r}"
                )
            continue
        if text != css_value:
            report.error(
                f"valor divergente em {name}: tokens.json tem {text!r}, "
                f"ia-tokens.css tem {css_value!r}"
            )

    for token in tokens.values():
        problem = type_problem(token)
        if problem:
            report.structural(f"tokens.json: {token.path} ($type {token.type}): {problem}")

    if (spec_names == css_names and len(report.errors) == errors_before
            and len(report.invalid) == invalid_before):
        report.ok(f"tokens.json <-> ia-tokens.css: {len(spec_names)} tokens em ambos")


# --- Componentes ----------------------------------------------------------

Component = dict


def entries(data: dict, key: str, report: Report) -> list[Component]:
    """Lista de entradas do catálogo YAML, validando o tipo."""
    value = data.get(key)
    if not isinstance(value, list):
        report.structural(f"components.yaml: {key} deve ser uma lista")
        return []
    result = []
    for index, entry in enumerate(value):
        if not isinstance(entry, dict):
            report.structural(f"components.yaml: {key}[{index}] não é um mapa")
            continue
        result.append(entry)
    return result


def required(entry: Component, fields: tuple[str, ...], section: str,
             report: Report) -> bool:
    """Confere os campos obrigatórios de uma entrada."""
    missing = [name for name in fields if name not in entry]
    ident = entry.get("id", f"<{section} sem id>")
    for name in missing:
        report.structural(f"components.yaml: {section} {ident} sem o campo {name}")
    return not missing


def is_text(value: object) -> bool:
    """Texto não vazio."""
    return isinstance(value, str) and bool(value.strip())


def check_components_structure(report: Report, data: dict) -> None:
    """Valida a estrutura e os metadados obrigatórios do catálogo YAML."""
    invalid_before = len(report.invalid)
    for key in ("version", "source"):
        if not is_text(data.get(key)):
            report.structural(f"components.yaml: campo raiz {key} ausente ou vazio")

    free = entries(data, "components", report)
    pro = entries(data, "pro_components", report)
    non_components = data.get("non_components")
    if not isinstance(non_components, list) or not all(isinstance(n, str) for n in non_components):
        report.structural("components.yaml: non_components deve ser uma lista de textos")
        non_components = []

    seen_ids: dict[str, str] = {}
    seen_names: dict[str, str] = {}
    seen_types: dict[str, str] = {}
    for section, items in (("components", free), ("pro_components", pro)):
        for entry in items:
            is_free = section == "components"
            if not required(entry, FREE_REQUIRED_FIELDS if is_free else PRO_REQUIRED_FIELDS,
                            section, report):
                continue
            ident = entry["id"]
            if not is_text(ident) or not COMPONENT_ID.match(ident):
                report.structural(f"components.yaml: id inválido {ident!r} em {section}")
                continue
            if ident in seen_ids:
                report.structural(
                    f"components.yaml: id {ident} repetido em {section} e {seen_ids[ident]}"
                )
            seen_ids[ident] = section
            name = entry["name"]
            if not is_text(name):
                report.structural(f"components.yaml: {ident} tem name vazio")
            elif name in seen_names:
                report.structural(
                    f"components.yaml: nome {name!r} repetido em {ident} e {seen_names[name]}"
                )
            else:
                seen_names[name] = ident
            types = entry["types"]
            if not isinstance(types, list) or not all(is_text(t) for t in types):
                report.structural(f"components.yaml: {ident} tem types inválido")
                types = []
            for type_name in types:
                if type_name in seen_types:
                    report.structural(
                        f"components.yaml: tipo {type_name} em {ident} e {seen_types[type_name]}"
                    )
                seen_types[type_name] = ident
            if is_free:
                if entry["category"] not in CATEGORIES:
                    report.structural(
                        f"components.yaml: {ident} tem categoria inválida {entry['category']!r}"
                    )
                if entry["factory_status"] not in FACTORY_STATUS:
                    report.structural(
                        f"components.yaml: {ident} tem factory_status inválido "
                        f"{entry['factory_status']!r}"
                    )
                for name in ("factory", "purpose", "accessibility", "avoid_when"):
                    if not is_text(entry[name]):
                        report.structural(f"components.yaml: {ident} tem {name} vazio")

    for type_name in non_components:
        if type_name in seen_types:
            report.structural(
                f"components.yaml: {type_name} é non_component e também pertence a "
                f"{seen_types[type_name]}"
            )

    # Regras semânticas (divergência, não estrutura).
    for entry in free:
        if entry.get("tier") != "free":
            report.error(
                f"components.yaml: {entry.get('id')} está no catálogo gratuito com "
                f"tier {entry.get('tier')!r}"
            )
        if entry.get("approved") is not True:
            report.error(f"components.yaml: {entry.get('id')} gratuito não está aprovado")
    for entry in pro:
        ident = entry.get("id")
        if entry.get("tier") != "pro":
            report.error(f"components.yaml: {ident} está em pro_components com tier {entry.get('tier')!r}")
        if entry.get("approved") is not False:
            report.error(f"components.yaml: componente Pro {ident} está aprovado (deve ser false)")
        if not is_text(entry.get("alternative")):
            report.error(f"components.yaml: componente Pro {ident} sem alternativa gratuita")

    if len(report.invalid) == invalid_before:
        report.ok(
            f"components.yaml: {len(free)} componentes gratuitos, "
            f"{len(pro)} Pro, {len(non_components)} tipos não-componentes"
        )


def markdown_catalog_names(markdown: str) -> tuple[list[str], list[str]]:
    """Nomes da primeira coluna das tabelas das seções 3 e 4 de components.md."""
    free: list[str] = []
    pro: list[str] = []
    section = None
    for line in markdown.splitlines():
        if line.startswith("## 3."):
            section = 3
            continue
        if line.startswith("## 4."):
            section = 4
            continue
        if line.startswith("## 5."):
            section = None
            continue
        if section is None:
            continue
        match = re.match(r"^\|\s*([^|]+?)\s*\|", line)
        if not match:
            continue
        first = match.group(1).strip()
        if first in ("Componente", "Componente Pro") or set(first) <= set("-: "):
            continue
        (free if section == 3 else pro).append(first)
    return free, pro


def check_components_against_markdown(report: Report, data: dict,
                                     markdown_path: Path) -> None:
    """O catálogo YAML e as tabelas de components.md listam os mesmos nomes."""
    errors_before = len(report.errors)
    text = read_text(markdown_path, report)
    if text is None:
        return
    md_free, md_pro = markdown_catalog_names(text)
    if not md_free or not md_pro:
        report.structural(
            f"{markdown_path}: não foi possível ler as tabelas das seções 3 e 4"
        )
        return
    yaml_free = [entry.get("name") for entry in entries(data, "components", report)]
    yaml_pro = [entry.get("name") for entry in entries(data, "pro_components", report)]

    for label, yaml_names, md_names in (
        ("components", yaml_free, md_free),
        ("pro_components", yaml_pro, md_pro),
    ):
        for name in sorted(set(yaml_names) - set(md_names)):
            report.error(f"components.yaml lista {name!r} em {label}, ausente de components.md")
        for name in sorted(set(md_names) - set(yaml_names)):
            report.error(f"components.md lista {name!r}, ausente de {label} em components.yaml")
        duplicates = sorted({name for name in md_names if md_names.count(name) > 1})
        for name in duplicates:
            report.error(f"components.md repete {name!r}")
    if len(report.errors) == errors_before:
        report.ok(
            f"components.yaml <-> components.md: {len(md_free)} gratuitos e {len(md_pro)} Pro"
        )


def strip_java_comments(source: str) -> str:
    """Remove comentários Java preservando as quebras de linha e as posições."""
    without_block = JAVA_BLOCK_COMMENT.sub(
        lambda match: re.sub(r"[^\n]", " ", match.group(0)), source
    )
    return JAVA_LINE_COMMENT.sub(lambda match: " " * len(match.group(0)), without_block)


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


def check_component_usage(report: Report, data: dict, code_root: Path) -> None:
    """Todo componente instanciado no código resolve para o catálogo gratuito."""
    if not code_root.is_dir():
        report.structural(f"diretório de código ausente: {code_root}")
        return
    modules = sorted(path for path in code_root.glob("ia-core-*view*/src") if path.is_dir())
    if not modules:
        report.structural(f"nenhum módulo ia-core-*view encontrado em {code_root}")
        return

    errors_before = len(report.errors)
    type_owner: dict[str, Component] = {}
    for entry in entries(data, "components", report) + entries(data, "pro_components", report):
        types = entry.get("types")
        if not isinstance(types, list):
            continue
        for type_name in types:
            type_owner[type_name] = entry
    declared_non_components = data.get("non_components")
    non_components = set(declared_non_components) if isinstance(declared_non_components, list) else set()

    files = 0
    instantiations = 0
    for module in modules:
        for java_file in sorted(module.rglob("*.java")):
            files += 1
            source = strip_java_comments(java_file.read_text(encoding="utf-8"))
            imports = {}
            for match in JAVA_IMPORT.finditer(source):
                full = match.group(2)
                imports[full.split(".")[-1]] = full
            for match in JAVA_NEW.finditer(source):
                type_name = match.group(1)
                import_path = imports.get(type_name)
                if import_path is None:
                    continue
                if not import_path.startswith(("com.vaadin.flow.component", "com.ia.core")):
                    continue
                # Imports do Vaadin são estritos: todo tipo precisa resolver no
                # catálogo ou em non_components. Imports do ia-core são
                # verificados apenas quando o tipo é um componente do catálogo
                # (as demais classes internas não são componentes de UI).
                strict = import_path.startswith("com.vaadin.flow.component")
                line = source.count("\n", 0, match.start()) + 1
                entry = None
                ignored = False
                for candidate in enclosing_types(import_path):
                    if candidate in type_owner:
                        entry = type_owner[candidate]
                        break
                    if candidate in non_components:
                        ignored = True
                        break
                location = f"{java_file}:{line}"
                if entry is None and not ignored:
                    if strict:
                        report.error(
                            f"{location}: componente {type_name} ({import_path}) "
                            "não está no catálogo"
                        )
                elif entry is not None and entry.get("tier") == "pro":
                    report.error(
                        f"{location}: componente Pro {entry.get('name')} é proibido "
                        f"(alternativa: {entry.get('alternative')})"
                    )
                else:
                    instantiations += 1
    if len(report.errors) == errors_before:
        report.ok(
            f"código: {instantiations} instanciações de componentes do catálogo em "
            f"{files} arquivos Java"
        )


# --- Ponto de entrada -----------------------------------------------------


def default_paths() -> dict[str, Path]:
    """Caminhos padrão derivados da localização do script."""
    harness = Path(__file__).resolve().parent.parent
    view = harness.parent / "ia-core-view"
    theme = view / "src/main/resources/META-INF/resources/themes/core"
    spec = harness / "docs/design-system/spec"
    return {
        "tokens_json": spec / "tokens.json",
        "components_yaml": spec / "components.yaml",
        "components_md": harness / "docs/design-system/components.md",
        "tokens_css": theme / "ia-tokens.css",
        "code_root": harness.parent,
    }


def parse_args(argv: list[str] | None) -> argparse.Namespace:
    """Lê os argumentos de linha de comando."""
    defaults = default_paths()
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[1])
    parser.add_argument("--tokens-json", type=Path, default=defaults["tokens_json"])
    parser.add_argument("--components-yaml", type=Path, default=defaults["components_yaml"])
    parser.add_argument("--components-md", type=Path, default=defaults["components_md"])
    parser.add_argument("--tokens-css", type=Path, default=defaults["tokens_css"])
    parser.add_argument("--code-root", type=Path, default=defaults["code_root"])
    parser.add_argument("--quiet", action="store_true")
    return parser.parse_args(argv)


def run(args: argparse.Namespace) -> int:
    """Executa todas as verificações e imprime o relatório."""
    report = Report()
    inputs = {
        "tokens-json": args.tokens_json,
        "components-yaml": args.components_yaml,
        "components-md": args.components_md,
        "tokens-css": args.tokens_css,
        "code-root": args.code_root,
    }

    if yaml is None:
        print("ERRO: PyYAML não está instalado (pip install pyyaml)", file=sys.stderr)
        return 2

    tokens_data = load_json(args.tokens_json, report)
    components_data = load_yaml(args.components_yaml, report)
    css_text = read_text(args.tokens_css, report)

    tokens: dict[str, Token] = {}
    if tokens_data is not None:
        if not isinstance(tokens_data, dict):
            report.structural(f"{args.tokens_json}: a raiz do JSON deve ser um objeto")
        else:
            collect_tokens(tokens_data, (), None, report, tokens, args.tokens_json.name)

    css: dict[str, str] = {}
    if css_text is not None:
        css = css_root_tokens(css_text, report)

    if tokens and css:
        check_tokens_against_css(report, tokens, css)

    if isinstance(components_data, dict):
        check_components_structure(report, components_data)
        check_components_against_markdown(report, components_data, args.components_md)
        check_component_usage(report, components_data, args.code_root)
    elif components_data is not None:
        report.structural(f"{args.components_yaml}: a raiz do YAML deve ser um mapa")

    if not args.quiet:
        print("validate_design_spec.py - design spec legível por máquina\n")
        for label, path in inputs.items():
            print(f"  {label:16} {path}")
        print()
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
              f"{len(report.errors)} divergência(s))")
    elif report.exit_code == 1:
        print(f"RESULTADO: FALHOU ({len(report.errors)} divergência(s), "
              f"{len(report.warnings)} aviso(s))")
    else:
        print(f"RESULTADO: OK (0 erros, {len(report.warnings)} aviso(s))")
    return report.exit_code


def main(argv: list[str] | None = None) -> int:
    """Entrada do script."""
    return run(parse_args(argv))


if __name__ == "__main__":
    sys.exit(main())
