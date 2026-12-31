#!/usr/bin/env python3
"""Testes para harness_blast_radius.py — classificação HARD/SOFT/AUTO (T-053).

Cobre TC-HARNESS-OWL-001, UC-100 e RN-HARNESS-OWL-001:
- Classificação determinística HARD/SOFT/AUTO
- Prioridade HARD > SOFT > AUTO
- Registro em state.json.change_tracking.<change>.blast_radius_gates
- Confiança e metadados do gate

Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
"""

import json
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

import harness_blast_radius as hbr  # noqa: E402

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)


class TestClassificacaoBlastRadius(unittest.TestCase):
    """Classificação HARD/SOFT/AUTO."""

    def test_sem_arquivos_e_auto(self):
        classificacao, reasons = hbr.classificar_blast_radius([])
        self.assertEqual(classificacao, "AUTO")
        self.assertEqual(len(reasons), 1)

    def test_state_json_e_hard(self):
        classificacao, reasons = hbr.classificar_blast_radius(["state.json"])
        self.assertEqual(classificacao, "HARD")
        self.assertTrue(any("state.json" in r for r in reasons))

    def test_padroes_hard_seguranca_e_contrato(self):
        casos = [
            "HARNESS.md",
            "coding-methodology-governance.md",
            "src/main/java/com/ia/core/JWT.java",
            "src/main/java/com/ia/core/Foo.java:@RequestMapping",
            "src/main/java/com/ia/core/BaseEntity.java",
        ]
        for arquivo in casos:
            with self.subTest(arquivo=arquivo):
                classificacao, _ = hbr.classificar_blast_radius([arquivo])
                self.assertEqual(classificacao, "HARD")

    def test_novo_componente_e_soft(self):
        classificacao, reasons = hbr.classificar_blast_radius(["src/novo_modulo.py"])
        self.assertEqual(classificacao, "SOFT")
        self.assertTrue(any("SOFT" in r for r in reasons))

    def test_internal_file_e_auto(self):
        classificacao, reasons = hbr.classificar_blast_radius(
            ["src/main/java/com/ia/core/FooService.java"]
        )
        self.assertEqual(classificacao, "AUTO")
        self.assertTrue(reasons)

    def test_hard_tem_prioridade_sobre_soft(self):
        classificacao, _ = hbr.classificar_blast_radius(
            ["src/novo_modulo.py", "state.json"]
        )
        self.assertEqual(classificacao, "HARD")

    def test_confianca_por_classificacao(self):
        self.assertEqual(hbr.CONFIDENCE_HARD, 0.95)
        self.assertEqual(hbr.CONFIDENCE_SOFT, 0.85)
        self.assertEqual(hbr.CONFIDENCE_AUTO, 0.70)


class TestRegistroBlastRadius(unittest.TestCase):
    """Registro do gate de blast radius em state.json."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp, ignore_errors=True)
        self.state_path = self.tmp / "state.json"
        self.state_path.write_text(
            json.dumps(
                {
                    "change_tracking": {
                        "active_change": "change-teste",
                        "updated_at": "2026-01-01T00:00:00Z",
                        "changes": {"change-teste": {"tasks": {}}},
                    }
                },
                indent=2,
            ),
            encoding="utf-8",
        )

    def test_registrar_gate_hard(self):
        with mock.patch.object(hbr, "STATE_PATH", self.state_path):
            gate = hbr.registrar_ontologia(
                change_name="change-teste",
                classificacao="HARD",
                reasons=["Match HARD: state.json"],
                arquivos_modificados=["state.json"],
            )

        self.assertEqual(gate["classification"], "HARD")
        self.assertEqual(gate["confidence"], 0.95)
        self.assertEqual(gate["classified_by"], "harness_blast_radius.py")
        self.assertEqual(gate["affected_files"], ["state.json"])
        self.assertTrue(gate["classified_at"].endswith("Z"))

        state = json.loads(self.state_path.read_text(encoding="utf-8"))
        gravado = state["change_tracking"]["changes"]["change-teste"]["blast_radius_gates"]
        self.assertEqual(gravado["classification"], "HARD")
        self.assertEqual(gravado["reasons"], ["Match HARD: state.json"])

    def test_registrar_change_ausente_usa_ativa(self):
        with mock.patch.object(hbr, "STATE_PATH", self.state_path):
            gate = hbr.registrar_ontologia(
                change_name="change-inexistente",
                classificacao="AUTO",
                reasons=[],
                arquivos_modificados=[],
            )
        self.assertEqual(gate["classification"], "AUTO")
        state = json.loads(self.state_path.read_text(encoding="utf-8"))
        self.assertIn(
            "blast_radius_gates",
            state["change_tracking"]["changes"]["change-teste"],
        )

    def test_main_json_classifica_e_registra(self):
        change_dir = self.tmp / "change-teste"
        change_dir.mkdir()
        saida = self.tmp / "saida.txt"
        with mock.patch.object(hbr, "STATE_PATH", self.state_path):
            with open(saida, "w", encoding="utf-8") as stream:
                with mock.patch("sys.stdout", stream):
                    rc = hbr.main(
                        [str(change_dir), "--arquivos", "state.json", "--json"]
                    )
        self.assertEqual(rc, 0)
        payload = json.loads(saida.read_text(encoding="utf-8"))
        self.assertEqual(payload["classification"], "HARD")
        self.assertEqual(payload["change"], "change-teste")


if __name__ == "__main__":
    unittest.main()
