#!/usr/bin/env python3
"""Testes para harness_confidence.py — níveis de confiança 🟢🟡🔴 por afirmação (G-001).

Cobre TC-HARNESS-OWL-001 e task T-021:
- classificar_afirmacao: CONFIRMED (arquivo+linha), INFERRED (apenas conteúdo), GAP (nenhum)
- gerar_relatorio: gera docs/coverage/confidence-report.md com distribuição
- registrar_gap_open_questions: registra GAP como OQ-XXX em docs/open_questions.md

Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
"""

import json
import logging
import sys
import tempfile
import unittest
from pathlib import Path
from unittest import mock

# Garante import direto do módulo em src/main/python/owl/harness_estrutura/
SRC_DIR = Path(__file__).resolve().parents[5] / "src" / "main" / "python" / "owl" / "harness_estrutura"
sys.path.insert(0, str(SRC_DIR))

import harness_confidence as hc  # noqa: E402
from harness_confidence import (  # noqa: E402
    CONFIRMED,
    GAP,
    INFERRED,
    SKILL_AIUP,
    classificar_afirmacao,
    gerar_relatorio,
    processar_afirmacoes,
    proximo_oq_id,
    registrar_gap_open_questions,
)

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)


class TestClassificarAfirmacao(unittest.TestCase):
    """Testes da função classificar_afirmacao."""

    def test_confirmed_requer_arquivo_e_linha(self):
        """CONFIRMED só quando arquivo E linha estão preenchidos."""
        nivel, evidence = classificar_afirmacao(
            "src/main/python/owl/harness_estrutura/harness_confidence.py", 42, None
        )
        self.assertEqual(nivel, CONFIRMED)
        self.assertIn("src/main/python/owl/harness_estrutura/harness_confidence.py", evidence)
        self.assertIn("Linha: 42", evidence)

    def test_confirmed_sem_linha_nao_valida(self):
        """Apenas arquivo, sem linha, não é CONFIRMED."""
        nivel, _ = classificar_afirmacao(
            "src/qualquer/arquivo.py", None, "conteudo extraido"
        )
        self.assertEqual(nivel, INFERRED)

    def test_inferred_apenas_conteudo_extraido(self):
        """Apenas conteudo_extraido → INFERRED."""
        nivel, evidence = classificar_afirmacao(None, None, "deduzido do padrão")
        self.assertEqual(nivel, INFERRED)
        self.assertIn("Deduzido de padrões", evidence)

    def test_gap_sem_nada(self):
        """Sem arquivo, linha nem conteúdo → GAP."""
        nivel, evidence = classificar_afirmacao(None, None, None)
        self.assertEqual(nivel, GAP)
        self.assertIn("Não determinável", evidence)

    def test_gap_linha_zero_invalida(self):
        """Linha 0 não conta como linha válida → não é CONFIRMED."""
        nivel, _ = classificar_afirmacao("arquivo.py", 0, None)
        self.assertNotEqual(nivel, CONFIRMED)


class TestGerarRelatorio(unittest.TestCase):
    """Testes da função gerar_relatorio."""

    def _apontar_caminhos_tmp(self):
        tmp = Path(tempfile.mkdtemp())
        report_path = tmp / "confidence-report.md"
        self.addCleanup(self._limpar, tmp)
        return tmp, report_path

    @staticmethod
    def _limpar(tmp):
        import shutil

        shutil.rmtree(tmp, ignore_errors=True)

    def test_gera_arquivo_e_distribuicao(self):
        """Gera docs/coverage/confidence-report.md com as contagens."""
        tmp, report_path = self._apontar_caminhos_tmp()
        with mock.patch.object(hc, "CONFIDENCE_REPORT", report_path), mock.patch.object(
            hc, "COVERAGE_DIR", tmp
        ):
            afirmacoes = [
                {"id": "AF-001", "descricao": "A", "arquivo": "a.py", "linha": 1, "conteudo_extraido": None},
                {"id": "AF-002", "descricao": "B", "arquivo": None, "linha": None, "conteudo_extraido": "padrão"},
                {"id": "AF-003", "descricao": "C", "arquivo": None, "linha": None, "conteudo_extraido": None},
            ]
            processar_afirmacoes(afirmacoes)
            gerar_relatorio(afirmacoes)

        self.assertTrue(report_path.exists())
        conteudo = report_path.read_text(encoding="utf-8")
        self.assertIn("# Confidence Report", conteudo)
        self.assertIn("🟢 CONFIRMED: 1 (33.3%)", conteudo)
        self.assertIn("🟡 INFERRED: 1 (33.3%)", conteudo)
        self.assertIn("🔴 GAP: 1 (33.3%)", conteudo)
        self.assertIn(SKILL_AIUP, conteudo)
        self.assertIn("STATUS: PENDING", conteudo)

    def test_relatorio_sem_gap_status_done(self):
        """Sem GAPs o STATUS é DONE."""
        tmp, report_path = self._apontar_caminhos_tmp()
        with mock.patch.object(hc, "CONFIDENCE_REPORT", report_path), mock.patch.object(
            hc, "COVERAGE_DIR", tmp
        ):
            afirmacoes = [
                {"id": "AF-001", "descricao": "A", "arquivo": "a.py", "linha": 1, "conteudo_extraido": None},
            ]
            processar_afirmacoes(afirmacoes)
            gerar_relatorio(afirmacoes)

        conteudo = report_path.read_text(encoding="utf-8")
        self.assertIn("STATUS: DONE", conteudo)
        self.assertIn("Nenhum GAP pendente.", conteudo)


class TestRegistroGapOpenQuestions(unittest.TestCase):
    """Testes de registro de GAP em docs/open_questions.md."""

    def test_registra_oq_sequencial(self):
        """Cada GAP recebe o próximo OQ-XXX disponível."""
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(self._limpar, tmp)
        oq_path = tmp / "open_questions.md"
        oq_path.write_text(
            "# Questões em Aberto\n\n"
            "## Questões Pendentes\n\n"
            "| ID | Questão | Relacionado a | Status |\n"
            "|----|---------|---------------|--------|\n"
            "| OQ-001 | Existente | X | Em Aberto |\n\n"
            "## Como Adicionar uma Questão\n\n"
            "1. Crie uma nova entrada\n",
            encoding="utf-8",
        )

        with mock.patch.object(hc, "OPEN_QUESTIONS", oq_path):
            afirmacao = {"id": "AF-003", "descricao": "Afirmação sem evidência de código"}
            registrar_gap_open_questions(afirmacao, proximo_oq_id())

        conteudo = oq_path.read_text(encoding="utf-8")
        self.assertIn("| OQ-002 |", conteudo)
        self.assertIn("Afirmação sem evidência de código", conteudo)

        # Segundo GAP deve ser OQ-003
        with mock.patch.object(hc, "OPEN_QUESTIONS", oq_path):
            registrar_gap_open_questions(afirmacao, proximo_oq_id())
        conteudo = oq_path.read_text(encoding="utf-8")
        self.assertIn("| OQ-003 |", conteudo)

    @staticmethod
    def _limpar(tmp):
        import shutil

        shutil.rmtree(tmp, ignore_errors=True)

    def test_proximo_oq_id_a_partir_do_atual(self):
        """proximo_oq_id usa o maior OQ presente no arquivo real."""
        oq_id = proximo_oq_id()
        self.assertTrue(oq_id.startswith("OQ-"))
        numero = int(oq_id.split("-")[1])
        self.assertGreater(numero, 0)


if __name__ == "__main__":
    unittest.main()
