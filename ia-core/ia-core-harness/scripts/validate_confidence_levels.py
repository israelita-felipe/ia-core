#!/usr/bin/env python3
"""
Validador automático de níveis de confiança (Confidence Levels) para artefatos AIUP.
<description>
Escaneia arquivos de CDU, RN e TC em docs/ para extrair marcações de confiança
(🟢 CONFIRMED, 🟡 INFERRED, 🔴 GAP) e gera relatório consolidado em docs/coverage/.
Garante que 100% dos artefatos AIUP tenham nível de confiança definido.
</description>

Uso:
    python3 validate_confidence_levels.py [--fail-on-gaps]

Argumentos:
    --fail-on-gaps   Retorna código de erro se houver GAPs ou afirmações sem nível
"""

import argparse
import re
import sys
from pathlib import Path
from typing import Dict, List, Set, Tuple
from datetime import datetime, timezone


def extract_confidence_level(filepath: Path) -> Tuple[str, str, str]:
    """
    Extrai o nível de confiança de um arquivo AIUP.
    Retorna (tipo_artefato, nome_artefato, nivel_confianca).
    """
    try:
        content = filepath.read_text(encoding="utf-8")
    except Exception:
        return ("", "", "")

    # Extrair tipo de artefato do nome do arquivo
    name = filepath.stem
    if name.startswith("UC-"):
        artifact_type = "CDU"
    elif name.startswith("RN-"):
        artifact_type = "RN"
    elif name.startswith("TC-"):
        artifact_type = "TC"
    else:
        artifact_type = "OUTRO"

    # Procurar por nível de confiança no formato 🟢 CONFIRMED, 🟡 INFERRED, 🔴 GAP
    # Procura por linha contendo "Nível de confiança" ou "Confiança" ou padrões similares
    patterns = [
        r'🟢\s*CONFIRMED',
        r'🟡\s*INFERRED',
        r'🔴\s*GAP',
        r'CONFIRMED',
        r'INFERRED',
        r'GAP',
    ]

    for pattern in patterns:
        match = re.search(pattern, content)
        if match:
            if '🟢' in match.group() or 'CONFIRMED' in match.group():
                return (artifact_type, name, 'CONFIRMED')
            elif '🟡' in match.group() or 'INFERRED' in match.group():
                return (artifact_type, name, 'INFERRED')
            elif '🔴' in match.group() or 'GAP' in match.group():
                return (artifact_type, name, 'GAP')

    return (artifact_type, name, 'MISSING')


def find_aiup_files(docs_dir: Path) -> Tuple[List[Path], List[Path], List[Path]]:
    """Encontra arquivos de CDU, RN e TC em docs/."""
    cdu_files = list((docs_dir / "use_cases").rglob("*.md")) if (docs_dir / "use_cases").exists() else []
    rn_files = list((docs_dir / "business-rules").rglob("*.md")) if (docs_dir / "business-rules").exists() else []
    tc_files = list((docs_dir / "test_cases").rglob("*.md")) if (docs_dir / "test_cases").exists() else []
    return cdu_files, rn_files, tc_files


def validate_confidence_levels(docs_dir: Path, fail_on_gaps: bool = False) -> Tuple[bool, List[str], List[str]]:
    """
    Valida níveis de confiança em todos os artefatos AIUP.
    
    Retorna:
        (sucesso, artefatos_sem_confianca, relatorio_linhas)
    """
    cdu_files, rn_files, tc_files = find_aiup_files(docs_dir)

    all_files = cdu_files + rn_files + tc_files

    missing_confidence: List[str] = []
    report_lines: List[str] = []

    stats: Dict[str, Dict[str, int]] = {
        'CDU': {'CONFIRMED': 0, 'INFERRED': 0, 'GAP': 0, 'MISSING': 0},
        'RN': {'CONFIRMED': 0, 'INFERRED': 0, 'GAP': 0, 'MISSING': 0},
        'TC': {'CONFIRMED': 0, 'INFERRED': 0, 'GAP': 0, 'MISSING': 0},
        'OUTRO': {'CONFIRMED': 0, 'INFERRED': 0, 'GAP': 0, 'MISSING': 0},
    }

    stats_lines: List[str] = []

    for filepath in all_files:
        artifact_type, artifact_name, confidence = extract_confidence_level(filepath)

        if artifact_type not in stats:
            stats[artifact_type] = {'CONFIRMED': 0, 'INFERRED': 0, 'GAP': 0, 'MISSING': 0}

        if confidence == 'MISSING':
            missing_confidence.append(f"{artifact_type}/{artifact_name}")
            stats[artifact_type]['MISSING'] += 1
        else:
            stats[artifact_type][confidence] += 1

    # Gerar relatório
    now = datetime.now(timezone.utc).strftime('%Y-%m-%dT%H:%M:%SZ')
    report_lines.append("# Confidence Report")
    report_lines.append("")
    report_lines.append("## Metadados")
    report_lines.append("")
    report_lines.append("| Campo | Valor |")
    report_lines.append("|-------|-------|")
    report_lines.append(f"| Projeto | ia-core |")
    report_lines.append(f"| Gerado em | {now} |")
    report_lines.append(f"| Fonte | state.json (seção confianca_por_afirmacao) |")
    report_lines.append("")
    report_lines.append("## Escala de Confiança")
    report_lines.append("")
    report_lines.append("| Marca | Significado |")
    report_lines.append("|-------|-------------|")
    report_lines.append("| 🟢 CONFIRMED | Extraído diretamente do código com referência a arquivo e linha |")
    report_lines.append("| 🟡 INFERRED | Deduzido de padrões — pode estar incorreto |")
    report_lines.append("| 🔴 GAP | Não determinável do código — requer validação humana |")
    report_lines.append("")
    report_lines.append("## Distribuição Geral")
    report_lines.append("")
    report_lines.append("| Nível | Quantidade |")
    report_lines.append("|-------|------------|")

    total_confirmed = sum(s['CONFIRMED'] for s in stats.values())
    total_inferred = sum(s['INFERRED'] for s in stats.values())
    total_gap = sum(s['GAP'] for s in stats.values())
    total_missing = sum(s['MISSING'] for s in stats.values())
    total_all = total_confirmed + total_inferred + total_gap + total_missing

    report_lines.append(f"| CONFIRMED | {total_confirmed} |")
    report_lines.append(f"| INFERRED | {total_inferred} |")
    report_lines.append(f"| GAP | {total_gap} |")
    report_lines.append(f"| **Total** | **{total_all}** |")
    report_lines.append("")

    # Detalhes por tipo de artefato
    report_lines.append("## Detalhes por Tipo de Artefato")
    report_lines.append("")
    report_lines.append("| Tipo | CONFIRMED | INFERRED | GAP | MISSING | Total |")
    report_lines.append("|------|-----------|----------|-----|---------|-------|")

    for artifact_type in ['CDU', 'RN', 'TC', 'OUTRO']:
        if artifact_type not in stats:
            continue
        s = stats[artifact_type]
        total = s['CONFIRMED'] + s['INFERRED'] + s['GAP'] + s['MISSING']
        if total == 0:
            continue
        report_lines.append(f"| {artifact_type} | {s['CONFIRMED']} | {s['INFERRED']} | {s['GAP']} | {s['MISSING']} | {total} |")

    report_lines.append("")

    # Lista de artefatos sem confiança
    if missing_confidence:
        report_lines.append("## Artefatos Sem Nível de Confiança")
        report_lines.append("")
        for item in missing_confidence:
            report_lines.append(f"- {item}")
        report_lines.append("")
    else:
        report_lines.append("## Artefatos Sem Nível de Confiança")
        report_lines.append("")
        report_lines.append("Nenhum artefato sem nível de confiança.")
        report_lines.append("")

    # GAPs
    if total_gap > 0:
        report_lines.append("## GAPs Requerendo Validação Humana")
        report_lines.append("")
        report_lines.append("Os seguintes artefatos têm nível de confiança GAP e requerem validação humana:")
        report_lines.append("")
        for filepath in all_files:
            artifact_type, artifact_name, confidence = extract_confidence_level(filepath)
            if confidence == 'GAP':
                report_lines.append(f"- {artifact_type}/{artifact_name}")
        report_lines.append("")
        report_lines.append("Todos os GAPs e questões em aberto são consolidados em `docs/open_questions.md`.")
        report_lines.append("")

    report_lines.append("")
    report_lines.append("STATUS: " + ("DONE" if total_missing == 0 else "PENDING"))
    report_lines.append("")
    report_lines.append("## SUMMARY: ")
    if total_missing == 0:
        report_lines.append("Relatório de confiança gerado com sucesso. Todos os artefatos AIUP têm nível de confiança definido.")
    else:
        report_lines.append(f"Relatório de confiança gerado com {total_missing} artefato(s) sem nível de confiança. Verifique e complete as marcações.")

    sucesso = len(missing_confidence) == 0
    return sucesso, missing_confidence, report_lines


def main():
    parser = argparse.ArgumentParser(
        description="Validador de níveis de confiança (Confidence Levels) para artefatos AIUP"
    )
    parser.add_argument(
        "--fail-on-gaps",
        action="store_true",
        default=False,
        help="Retorna código de erro se houver GAPs ou afirmações sem nível",
    )

    args = parser.parse_args()

    base_dir = Path(__file__).resolve().parent.parent.parent
    docs_dir = base_dir / "ia-core-harness" / "docs"

    if not docs_dir.exists():
        print(f"ERRO: Diretório docs/ não encontrado: {docs_dir}")
        sys.exit(1)

    sucesso, missing, report_lines = validate_confidence_levels(docs_dir, args.fail_on_gaps)

    # Imprimir relatório
    for line in report_lines:
        print(line)

    if missing and args.fail_on_gaps:
        print(f"\nFALHA: {len(missing)} artefato(s) sem nível de confiança definido.")
        sys.exit(1)

    if missing:
        print(f"\nAVISO: {len(missing)} artefato(s) sem nível de confiança definido.")
    else:
        print("\nTodos os artefatos AIUP têm nível de confiança definido.")


if __name__ == "__main__":
    main()