#!/usr/bin/env python3
"""Valida rastreabilidade bidirecional entre matrizes spec-código.

Lê rastreabilidade/spec-impact-matrix.md e rastreabilidade/code-spec-matrix.md,
verifica níveis de confiança (🟢🟡🔴) e reporta:
  - specs_sem_codigo: specs sem arquivo de código real (placeholder ou linha "-")
  - codigo_sem_spec: arquivos de código sem Spec ID válido
  - testes_sem_spec: arquivos de teste sem referência a Spec ID
  - specs_sem_teste: Spec IDs sem cobertura de teste

Retorna exit code 0 se sucesso, 1 se falha.

Uso:
    python3 scripts/validate-rastreabilidade.py [raiz_do_projeto]
"""

from __future__ import annotations

import re
import sys
from pathlib import Path

CONFIDENCE_EMOJIS = {"🟢", "🟡", "🔴"}
# Aceita IDs alfanuméricos com hífens e underscores (ex: RN-CTX_001, SPEC-001, BR_001)
SPEC_ID_RE = re.compile(r"^[A-Z][A-Z0-9_]*[_\-][A-Z0-9_]+$")
EXPECTED_IMPACT_HEADERS = ["Spec ID", "Arquivo de Código", "Linha", "Nível de Confiança"]
EXPECTED_CODE_HEADERS = ["Arquivo de Código", "Spec ID", "Nível de Confiança"]


def parse_matrix_with_headers(path: Path) -> tuple[list[str], list[dict[str, str]]]:
    """Parseia apenas o primeiro bloco contíguo de tabela do arquivo.

    Ignora tabelas secundárias (ex.: "Histórico de Atualizações") que aparecem
    após texto intercalar.
    """
    lines = path.read_text(encoding="utf-8").splitlines()
    table_lines: list[str] = []
    in_table = False
    for line in lines:
        stripped = line.strip()
        if stripped.startswith("|"):
            table_lines.append(stripped)
            in_table = True
        elif in_table:
            break

    headers: list[str] = []
    rows: list[dict[str, str]] = []
    for stripped in table_lines:
        cells = [cell.strip() for cell in stripped.strip("|").split("|")]
        if not headers:
            headers = [c for c in cells if c]
            continue
        if all(set(cell) <= set("-: ") for cell in cells):
            continue
        row = {headers[i]: cells[i] for i in range(min(len(headers), len(cells)))}
        rows.append(row)
    return headers, rows


def is_placeholder(value: str) -> bool:
    """Verifica se uma célula é um placeholder de 'aguardando extração'."""
    v = value.strip().lower()
    return (
        not v
        or v in {"-", "n/a", "na"}
        or "aguardando" in v
        or "*" in v
    )


def find_test_files(root: Path) -> list[Path]:
    """Localiza arquivos de teste (Python e Markdown de casos de teste)."""
    test_files: list[Path] = []
    patterns = ["**/*test*.py", "**/*Test*.py", "**/*_test.py", "**/test_*.py"]
    for pattern in patterns:
        test_files.extend(root.glob(pattern))
    test_cases_dir = root / "docs" / "test_cases"
    if test_cases_dir.is_dir():
        test_files.extend(test_cases_dir.glob("*.md"))
    seen: set[Path] = set()
    unique: list[Path] = []
    for f in test_files:
        if f not in seen:
            seen.add(f)
            unique.append(f)
    return unique


def references_spec_id(path: Path) -> bool:
    """Verifica se o arquivo referencia algum SPEC-ID no conteúdo."""
    try:
        text = path.read_text(encoding="utf-8")
    except (OSError, UnicodeError):
        return False
    return bool(SPEC_ID_RE.search(text))


def main() -> int:
    root = Path(sys.argv[1] if len(sys.argv) > 1 else ".").resolve()
    spec_impact = root / "rastreabilidade" / "spec-impact-matrix.md"
    code_spec = root / "rastreabilidade" / "code-spec-matrix.md"

    failures: list[str] = []

    if not spec_impact.is_file():
        print(f"[FALHA] matriz ausente: {spec_impact}")
        return 1
    if not code_spec.is_file():
        print(f"[FALHA] matriz ausente: {code_spec}")
        return 1

    impact_headers, impact_rows = parse_matrix_with_headers(spec_impact)
    code_headers, code_rows = parse_matrix_with_headers(code_spec)

    # --- Valida cabeçalhos obrigatórios ---
    if impact_headers != EXPECTED_IMPACT_HEADERS:
        failures.append(
            f"{spec_impact}: cabeçalhos inválidos {impact_headers}, "
            f"esperado {EXPECTED_IMPACT_HEADERS}"
        )
    if code_headers != EXPECTED_CODE_HEADERS:
        failures.append(
            f"{code_spec}: cabeçalhos inválidos {code_headers}, "
            f"esperado {EXPECTED_CODE_HEADERS}"
        )

    # --- Coleta Spec IDs e valida níveis de confiança ---
    spec_ids_impact: list[str] = []
    spec_ids_code: list[str] = []
    code_files: list[str] = []

    for row in impact_rows:
        spec_id = row.get("Spec ID", "").strip()
        conf = row.get("Nível de Confiança", "").strip()
        code_file = row.get("Arquivo de Código", "").strip()
        linha = row.get("Linha", "").strip()
        if spec_id:
            spec_ids_impact.append(spec_id)
        if conf:
            emoji = conf.split()[0] if conf.split() else ""
            if emoji not in CONFIDENCE_EMOJIS:
                failures.append(
                    f"{spec_impact}: nível de confiança inválido '{conf}' "
                    f"para Spec {spec_id or '(desconhecido)'}"
                )
        if is_placeholder(code_file) or is_placeholder(linha):
            failures.append(
                f"{spec_impact}: Spec {spec_id or '(desconhecido)'} "
                f"sem arquivo de código real (placeholder)"
            )

    for row in code_rows:
        code_file = row.get("Arquivo de Código", "").strip()
        spec_id = row.get("Spec ID", "").strip()
        conf = row.get("Nível de Confiança", "").strip()
        if code_file:
            code_files.append(code_file)
        if spec_id:
            spec_ids_code.append(spec_id)
        if conf:
            emoji = conf.split()[0] if conf.split() else ""
            if emoji not in CONFIDENCE_EMOJIS:
                failures.append(
                    f"{code_spec}: nível de confiança inválido '{conf}' "
                    f"para arquivo {code_file or '(desconhecido)'}"
                )
        if is_placeholder(spec_id) or not SPEC_ID_RE.match(spec_id):
            failures.append(
                f"{code_spec}: arquivo {code_file or '(desconhecido)'} sem Spec ID válido"
            )

    # --- Reportes de rastreabilidade ---
    specs_set = set(spec_ids_impact) | set(spec_ids_code)
    code_files_set = set(code_files)

    # specs_sem_codigo: specs que não aparecem em code-spec-matrix com código real
    specs_sem_codigo = sorted(
        sid
        for sid in specs_set
        if sid not in set(spec_ids_code)
        or is_placeholder(
            next(
                (
                    r.get("Arquivo de Código", "")
                    for r in impact_rows
                    if r.get("Spec ID", "").strip() == sid
                ),
                "",
            )
        )
    )

    # codigo_sem_spec: arquivos de código sem Spec ID válido
    codigo_sem_spec = sorted(
        cf
        for cf in code_files_set
        if is_placeholder(cf)
        or not any(
            r.get("Arquivo de Código", "").strip() == cf
            and SPEC_ID_RE.match(r.get("Spec ID", "").strip())
            for r in code_rows
        )
    )

    # testes_sem_spec / specs_sem_teste
    test_files = find_test_files(root)
    specs_with_teste: set[str] = set()
    testes_sem_spec: list[str] = []
    for tf in test_files:
        try:
            text = tf.read_text(encoding="utf-8", errors="ignore")
        except (OSError, UnicodeError):
            text = ""
        found = SPEC_ID_RE.findall(text)
        if found:
            specs_with_teste.update(found)
        else:
            testes_sem_spec.append(str(tf.relative_to(root)))

    specs_sem_teste = sorted(sid for sid in specs_set if sid not in specs_with_teste)

    # --- Saída do relatório ---
    print("=== RELATÓRIO DE RASTREABILIDADE ===")
    print(f"Raiz: {root}")
    print(f"Specs encontradas: {len(specs_set)} -> {sorted(specs_set) if specs_set else '(nenhuma)'}")
    print(f"Arquivos de código mapeados: {len(code_files_set)}")
    print(f"Arquivos de teste encontrados: {len(test_files)}")
    print()

    if specs_sem_codigo:
        print("[ESPECS SEM CÓDIGO]")
        for sid in specs_sem_codigo:
            print(f"  - {sid}")
    else:
        print("[OK] Todas as specs têm arquivo de código associado")

    if codigo_sem_spec:
        print("[CÓDIGO SEM SPEC]")
        for cf in codigo_sem_spec:
            print(f"  - {cf}")
    else:
        print("[OK] Todos os arquivos de código têm Spec associado")

    if testes_sem_spec:
        print("[TESTES SEM SPEC]")
        for tf in testes_sem_spec:
            print(f"  - {tf}")
    else:
        print("[OK] Todos os testes têm referência a Spec")

    if specs_sem_teste:
        print("[SPECS SEM TESTE]")
        for sid in specs_sem_teste:
            print(f"  - {sid}")
    else:
        print("[OK] Todas as specs têm cobertura de teste")

    print()

    if failures:
        print("[FALHAS DE VALIDAÇÃO]")
        for failure in failures:
            print(f"  [FALHA] {failure}")
        return 1

    if specs_sem_codigo or codigo_sem_spec or testes_sem_spec or specs_sem_teste:
        print("[AVISO] Rastreabilidade incompleta — gaps listados acima.")
        return 1

    print("[OK] Rastreabilidade bidirecional válida — sem gaps.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
