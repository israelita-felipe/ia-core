#!/usr/bin/env python3
"""
Harness Confidence - Gerencia níveis de confiança 🟢🟡🔴 por afirmação (G-001).
CONFIRMED requer arquivo+linha. GAP registrado em docs/open_questions.md como OQ-XXX.
Gera docs/coverage/confidence-report.md.

Conectado à skill :SkillAIUP (CDU/RN/TC canônicos em docs/).
"""

from __future__ import annotations

import argparse
import json
import logging
import re
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

CONFIRMED = "CONFIRMED"
INFERRED = "INFERRED"
GAP = "GAP"

SKILL_AIUP = ":SkillAIUP"

# Raiz do repositório (ia-core-harness): src/main/python/owl/harness_estrutura/ -> 6 níveis acima
ROOT = Path(__file__).resolve().parent.parent.parent.parent.parent.parent
OPEN_QUESTIONS = ROOT / "docs" / "open_questions.md"
COVERAGE_DIR = ROOT / "docs" / "coverage"
CONFIDENCE_REPORT = COVERAGE_DIR / "confidence-report.md"

OQ_ID_RE = re.compile(r"OQ-(\d+)")
SECAO_COMO_ADICIONAR = "## Como Adicionar uma Questão"


def agora_iso() -> str:
    """Retorna timestamp UTC ISO 8601."""
    return datetime.now(timezone.utc).isoformat(timespec="seconds").replace("+00:00", "Z")


def proximo_oq_id() -> str:
    """Retorna o próximo id OQ-XXX disponível com base em docs/open_questions.md."""
    max_n = 0
    if OPEN_QUESTIONS.exists():
        conteudo = OPEN_QUESTIONS.read_text(encoding="utf-8")
        for m in OQ_ID_RE.finditer(conteudo):
            n = int(m.group(1))
            if n > max_n:
                max_n = n
    return f"OQ-{max_n + 1:03d}"


def classificar_afirmacao(
    arquivo: str | None, linha: int | None, conteudo_extraido: str | None
) -> tuple[str, str]:
    """Classifica o nível de confiança de uma afirmação (G-001).

    Regras:
    - CONFIRMED: requer arquivo E número de linha (extraído diretamente do código).
    - INFERRED: deduzido de padrões (conteudo_extraido preenchido).
    - GAP: não determinável do código (requer validação humana).
    """
    if arquivo and linha is not None and linha > 0:
        return CONFIRMED, f"Arquivo: {arquivo}, Linha: {linha}"
    if conteudo_extraido:
        return INFERRED, "Deduzido de padrões"
    return GAP, "Não determinável do código — requer validação humana"


def registrar_gap_open_questions(afirmacao: dict[str, Any], oq_id: str) -> None:
    """Registra uma afirmação GAP em docs/open_questions.md como OQ-XXX."""
    descricao = str(afirmacao.get("descricao", ""))
    nova_linha = (
        f"| {oq_id} | Confiança GAP na afirmação '{descricao}' "
        f"| G-001 (harness_confidence.py) | Em Aberto |\n"
    )

    texto = OPEN_QUESTIONS.read_text(encoding="utf-8")
    if SECAO_COMO_ADICIONAR in texto:
        texto = texto.replace(SECAO_COMO_ADICIONAR, nova_linha + "\n" + SECAO_COMO_ADICIONAR, 1)
    else:
        texto = texto.rstrip() + "\n\n" + nova_linha
    OPEN_QUESTIONS.write_text(texto, encoding="utf-8")
    logger.info(f"GAP registrado em docs/open_questions.md: {oq_id}")


def gerar_relatorio(afirmacoes: list[dict[str, Any]]) -> Path:
    """Gera docs/coverage/confidence-report.md com a distribuição por nível."""
    total = len(afirmacoes)
    confirmed = sum(1 for a in afirmacoes if a.get("nivel") == CONFIRMED)
    inferred = sum(1 for a in afirmacoes if a.get("nivel") == INFERRED)
    gap = sum(1 for a in afirmacoes if a.get("nivel") == GAP)

    pct_confirmed = (confirmed / total * 100) if total else 0.0
    pct_inferred = (inferred / total * 100) if total else 0.0
    pct_gap = (gap / total * 100) if total else 0.0

    linhas: list[str] = []
    linhas.append("# Confidence Report")
    linhas.append("")
    linhas.append("## Metadados")
    linhas.append("")
    linhas.append("| Campo | Valor |")
    linhas.append("|-------|-------|")
    linhas.append("| Projeto | ia-core-harness |")
    linhas.append(f"| Gerado em | {agora_iso()} |")
    linhas.append("| Fonte | state.json (seção confianca_por_afirmacao) |")
    linhas.append(f"| Skill | {SKILL_AIUP} |")
    linhas.append("")
    linhas.append("## Escala de Confiança")
    linhas.append("")
    linhas.append("| Marca | Significado |")
    linhas.append("|-------|-------------|")
    linhas.append("| 🟢 CONFIRMED | Extraído diretamente do código com referência a arquivo e linha |")
    linhas.append("| 🟡 INFERRED | Deduzido de padrões — pode estar incorreto |")
    linhas.append("| 🔴 GAP | Não determinável do código — requer validação humana |")
    linhas.append("")
    linhas.append("## Distribuição")
    linhas.append("")
    linhas.append(f"- Total: {total}")
    linhas.append(f"- 🟢 CONFIRMED: {confirmed} ({pct_confirmed:.1f}%)")
    linhas.append(f"- 🟡 INFERRED: {inferred} ({pct_inferred:.1f}%)")
    linhas.append(f"- 🔴 GAP: {gap} ({pct_gap:.1f}%)")
    linhas.append("")
    linhas.append("## Detalhe por Afirmação")
    linhas.append("")
    if afirmacoes:
        linhas.append("| ID | Nível | Arquivo | Linha | Conteúdo Extraído |")
        linhas.append("|----|-------|---------|-------|-------------------|")
        for a in afirmacoes:
            linhas.append(
                f"| {a.get('id', '-')} | {a.get('nivel', '-')} | "
                f"{a.get('arquivo', '-')} | {a.get('linha', '-')} | "
                f"{str(a.get('conteudo_extraido', ''))[:60]} |"
            )
    else:
        linhas.append("Nenhuma afirmação informada.")
    linhas.append("")
    linhas.append("## GAPs requerendo validação humana")
    linhas.append("")
    gaps = [a for a in afirmacoes if a.get("nivel") == GAP]
    if gaps:
        for a in gaps:
            linhas.append(
                f"- {a.get('oq_id', '-')}: {a.get('descricao', '')} — "
                f"{a.get('evidence', '')}"
            )
    else:
        linhas.append("Nenhum GAP pendente.")
    linhas.append("")
    linhas.append("Todos os GAPs estão consolidados em `docs/open_questions.md`.")
    linhas.append("")
    linhas.append(f"STATUS: {'DONE' if gap == 0 else 'PENDING'}")
    linhas.append("")
    linhas.append("## SUMMARY:")
    linhas.append(
        f"Relatório de confiança gerado com {confirmed} CONFIRMED, "
        f"{inferred} INFERRED e {gap} GAP."
    )
    linhas.append("")

    COVERAGE_DIR.mkdir(parents=True, exist_ok=True)
    CONFIDENCE_REPORT.write_text("\n".join(linhas), encoding="utf-8")
    logger.info(f"Relatório gerado: {CONFIDENCE_REPORT}")
    return CONFIDENCE_REPORT


def processar_afirmacoes(afirmacoes: list[dict[str, Any]]) -> list[dict[str, Any]]:
    """Classifica cada afirmação e registra GAPs em docs/open_questions.md."""
    for a in afirmacoes:
        nivel, evidence = classificar_afirmacao(
            a.get("arquivo"), a.get("linha"), a.get("conteudo_extraido")
        )
        a["nivel"] = nivel
        a["evidence"] = evidence
        if nivel == GAP:
            oq_id = proximo_oq_id()
            a["oq_id"] = oq_id
            registrar_gap_open_questions(a, oq_id)
            logger.info(f"GAP {oq_id} para afirmação {a.get('id', '-')}")
    return afirmacoes


def main() -> None:
    parser = argparse.ArgumentParser(description="Harness Confidence")
    parser.add_argument("--afirmacoes", help="Arquivo JSON com afirmações")
    args = parser.parse_args()

    if args.afirmacoes:
        with open(args.afirmacoes, encoding="utf-8") as f:
            afirmacoes = json.load(f)
    else:
        afirmacoes = []

    if not isinstance(afirmacoes, list):
        logger.error("O arquivo de afirmações deve conter uma lista JSON")
        raise SystemExit(1)

    processar_afirmacoes(afirmacoes)
    gerar_relatorio(afirmacoes)
    logger.info(f"Skill conectada: {SKILL_AIUP}")


if __name__ == "__main__":
    main()
