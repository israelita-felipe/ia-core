#!/usr/bin/env python3
"""Testes de cobertura de confiança — 100% das afirmações classificadas (T-059).

Cobre TC-HARNESS-OWL-001, UC-100 e RN-ENG-002:
- Toda afirmação processada recebe um nível de confiança (CONFIRMED/INFERRED/GAP)
- A distribuição do relatório soma 100% e cobre todas as afirmações
- Relatório lista todas as afirmações com nível

Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
"""

import logging
import shutil
import sys
import tempfile
import unittest
from pathlib import Path
from unittest import mock

sys.path.insert(
    0, str(Path(__file__).resolve().parents[4] / "main" / "python" / "owl" / "harness_estrutura")
)

import harness_confidence as hc  # noqa: E402

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

NIVEIS_VALIDOS = {hc.CONFIRMED, hc.INFERRED, hc.GAP}


class TestCoberturaClassificacao(unittest.TestCase):
    """100% das afirmações recebem nível de confiança."""

    def test_todas_afirmacoes_classificadas(self):
        afirmacoes = [
            {
                "id": "AF-001",
                "descricao": "Arquivo e linha",
                "arquivo": "servico.py",
                "linha": 12,
                "conteudo_extraido": None,
            },
            {
                "id": "AF-002",
                "descricao": "Apenas conteúdo",
                "arquivo": None,
                "linha": None,
                "conteudo_extraido": "padrão detectado",
            },
            {
                "id": "AF-003",
                "descricao": "Gap",
                "arquivo": None,
                "linha": None,
                "conteudo_extraido": None,
            },
        ]

        with mock.patch.object(hc, "registrar_gap_open_questions") as registrar_mock:
            resultado = hc.processar_afirmacoes(afirmacoes)
            self.assertEqual(registrar_mock.call_count, 1)

        total = len(resultado)
        classificadas = [a for a in resultado if a.get("nivel") in NIVEIS_VALIDOS]
        self.assertEqual(len(classificadas), total, "100% das afirmações devem ter nível")
        self.assertEqual(
            [a["nivel"] for a in resultado],
            [hc.CONFIRMED, hc.INFERRED, hc.GAP],
        )
        for afirmacao in resultado:
            self.assertTrue(afirmacao.get("evidence"))

    def test_relatorio_cobre_100_por_cento(self):
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, tmp, ignore_errors=True)
        report_path = tmp / "confidence-report.md"
        afirmacoes = [
            {
                "id": "AF-001",
                "descricao": "Confirmada",
                "arquivo": "a.py",
                "linha": 1,
                "conteudo_extraido": None,
            },
            {
                "id": "AF-002",
                "descricao": "Inferida",
                "arquivo": None,
                "linha": None,
                "conteudo_extraido": "x",
            },
            {
                "id": "AF-003",
                "descricao": "Confirmada 2",
                "arquivo": "b.py",
                "linha": 5,
                "conteudo_extraido": None,
            },
        ]
        with mock.patch.object(hc, "CONFIDENCE_REPORT", report_path), mock.patch.object(
            hc, "COVERAGE_DIR", tmp
        ):
            hc.processar_afirmacoes(afirmacoes)
            hc.gerar_relatorio(afirmacoes)

        conteudo = report_path.read_text(encoding="utf-8")
        self.assertIn("Total: 3", conteudo)
        self.assertIn("🟢 CONFIRMED: 2 (66.7%)", conteudo)
        self.assertIn("🟡 INFERRED: 1 (33.3%)", conteudo)
        self.assertIn("🔴 GAP: 0 (0.0%)", conteudo)
        for afirmacao in afirmacoes:
            self.assertIn(afirmacao["id"], conteudo)
            self.assertIn(afirmacao["nivel"], conteudo)

    def test_lista_vazia_relatorio_coerente(self):
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, tmp, ignore_errors=True)
        report_path = tmp / "confidence-report.md"
        with mock.patch.object(hc, "CONFIDENCE_REPORT", report_path), mock.patch.object(
            hc, "COVERAGE_DIR", tmp
        ):
            hc.gerar_relatorio([])
        conteudo = report_path.read_text(encoding="utf-8")
        self.assertIn("Total: 0", conteudo)
        self.assertIn("Nenhuma afirmação informada.", conteudo)


if __name__ == "__main__":
    unittest.main()
