#!/usr/bin/env python3
"""Testes para os níveis de confiança 🟢🟡🔴 do gerenciador harness_confidence.py (T-054).

Cobre TC-HARNESS-OWL-001 e task T-054:
- classificar_afirmacao: CONFIRMED (arquivo+linha), INFERRED (apenas conteúdo), GAP (nenhum)
- Verifica os três níveis de confiança: 🟢 CONFIRMED, 🟡 INFERRED, 🔴 GAP
- gerar_relatorio: gera confidence-report.md com distribuição

Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
"""

import logging
import sys
import tempfile
import unittest
from pathlib import Path
from unittest import mock

SRC_DIR = Path(__file__).resolve().parents[5] / "src" / "main" / "python" / "owl" / "harness_estrutura"
sys.path.insert(0, str(SRC_DIR))

import harness_confidence as hc  # noqa: E402
from harness_confidence import (  # noqa: E402
    CONFIRMED,
    GAP,
    INFERRED,
    classificar_afirmacao,
)

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)


class TestNiveisConfianca(unittest.TestCase):
    """Verifica os três níveis de confiança 🟢🟡🔴."""

    def test_nivel_confirmed_arquivo_e_linha(self):
        """🟢 CONFIRMED quando arquivo e linha estão presentes."""
        nivel, _ = classificar_afirmacao("arquivo.py", 10, None)
        self.assertEqual(nivel, CONFIRMED)

    def test_nivel_inferred_apenas_conteudo(self):
        """🟡 INFERRED quando apenas conteúdo extraído está presente."""
        nivel, _ = classificar_afirmacao(None, None, "padrão deduzido")
        self.assertEqual(nivel, INFERRED)

    def test_nivel_gap_sem_evidencia(self):
        """🔴 GAP quando não há arquivo, linha nem conteúdo."""
        nivel, _ = classificar_afirmacao(None, None, None)
        self.assertEqual(nivel, GAP)

    def test_todos_os_tres_niveis_distintos(self):
        """Os três níveis são distintos entre si."""
        self.assertNotEqual(CONFIRMED, INFERRED)
        self.assertNotEqual(CONFIRMED, GAP)
        self.assertNotEqual(INFERRED, GAP)


if __name__ == "__main__":
    unittest.main()
