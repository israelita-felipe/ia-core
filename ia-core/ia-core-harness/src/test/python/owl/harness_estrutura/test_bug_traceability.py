#!/usr/bin/env python3
"""
Testes para harness_bug_traceability.py (T-031).

Cobre TC-HARNESS-OWL-001 e G-007:
- Script existe e é executável
- Registro de bug com YAML front matter (specId, codePath, testPath, bugId)
- Aprovação de visual fix plan antes da mudança
- Criação de lock DONE.md ao fechar o bug
- Conexão com ontologia via :Bug + :FixPlan (quando disponível)
"""

from __future__ import annotations

import logging
import os
import shutil
import sys
import tempfile
import unittest
from pathlib import Path

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

# Adiciona o diretório do módulo (main) e o de testes ao path
_here = Path(__file__).resolve().parent  # .../src/test/python/owl/harness_estrutura
_src = _here.parent.parent.parent.parent  # .../src
sys.path.insert(0, str(_here))  # testes
sys.path.insert(0, str(_src / "main" / "python" / "owl" / "harness_estrutura"))  # main

from harness_bug_traceability import (  # noqa: E402
    ROOT,
    BUGS_DIR,
    DONE_DIR,
    parse_front_matter,
    validate_front_matter,
    register_bug,
    approve_fix_plan,
    close_bug,
    connect_ontology,
    query_traceability,
    REQUIRED_FIELDS,
)

TEST_ROOT = Path(tempfile.mkdtemp(prefix="harness_bug_traceability_test_"))


def _tmp_path(rel: str) -> Path:
    return TEST_ROOT / rel


class TestBugTraceabilityRedGreen(unittest.TestCase):
    """Testes Red→Green→Refactor para T-031."""

    @classmethod
    def setUpClass(cls):
        """Cria diretórios temporários e monkeypatch caminhos."""
        cls.orig_bugs_dir = BUGS_DIR
        cls.orig_done_dir = DONE_DIR
        cls.orig_root = ROOT

    def setUp(self):
        """Isola cada teste em diretório temporário, monkeypatching caminhos."""
        self.tmp = Path(tempfile.mkdtemp(prefix="bt_"))
        self.bugs_dir = self.tmp / "rastreabilidade" / "bugs"
        self.done_dir = self.tmp / "rastreabilidade" / "done"
        self.bugs_dir.mkdir(parents=True)
        self.done_dir.mkdir(parents=True)

        import harness_bug_traceability as hbt

        self._orig_bugs_dir = hbt.BUGS_DIR
        self._orig_done_dir = hbt.DONE_DIR
        hbt.BUGS_DIR = self.bugs_dir
        hbt.DONE_DIR = self.done_dir

    def tearDown(self):
        import harness_bug_traceability as hbt

        hbt.BUGS_DIR = self._orig_bugs_dir
        hbt.DONE_DIR = self._orig_done_dir
        shutil.rmtree(self.tmp, ignore_errors=True)

    # ------------------------------------------------------------------
    # Red: script existe e campos obrigatórios do front matter
    # ------------------------------------------------------------------
    def test_script_existe(self):
        """Script harness_bug_traceability.py existe."""
        script = _src / "main" / "python" / "owl" / "harness_estrutura" / "harness_bug_traceability.py"
        self.assertTrue(script.is_file(), f"Script ausente: {script}")

    def test_campos_obrigatorios_front_matter(self):
        """YAML front matter exige specId, codePath, testPath, bugId."""
        self.assertIn("specId", REQUIRED_FIELDS)
        self.assertIn("codePath", REQUIRED_FIELDS)
        self.assertIn("testPath", REQUIRED_FIELDS)
        self.assertIn("bugId", REQUIRED_FIELDS)

    # ------------------------------------------------------------------
    # Registro de bug com front matter rastreável
    # ------------------------------------------------------------------
    def test_register_bug_cria_arquivo_com_front_matter(self):
        """register_bug cria arquivo .md com YAML front matter contendo os 4 campos."""
        bug_file = register_bug(
            bug_id="BUG-001",
            spec_id="UC-100",
            code_path="src/main/python/owl/harness_estrutura/harness_bug_traceability.py",
            test_path="docs/test_cases/TC-HARNESS-OWL-001.md",
            descricao="Bug de exemplo para T-031",
        )
        self.assertTrue(bug_file.exists())
        self.assertEqual(bug_file.name, "BUG-001.md")

        text = bug_file.read_text(encoding="utf-8")
        fm = parse_front_matter(text)
        self.assertEqual(fm.get("bugId"), "BUG-001")
        self.assertEqual(fm.get("specId"), "UC-100")
        self.assertEqual(fm.get("codePath"), "src/main/python/owl/harness_estrutura/harness_bug_traceability.py")
        self.assertEqual(fm.get("testPath"), "docs/test_cases/TC-HARNESS-OWL-001.md")
        self.assertEqual(fm.get("status"), "open")
        self.assertFalse(fm.get("fixPlanApproved"), "Fix plan não deve estar aprovado inicialmente")
        self.assertFalse(fm.get("doneMdLock"), "DONE.md lock não deve existir inicialmente")

    def test_validate_front_matter_rejeita_campos_faltantes(self):
        """validate_front_matter detecta campos obrigatórios ausentes."""
        fm_incompleto = {"bugId": "BUG-001", "specId": "UC-100"}
        erros = validate_front_matter(fm_incompleto)
        self.assertGreater(len(erros), 0)
        campos_faltantes = " ".join(erros)
        self.assertIn("codePath", campos_faltantes)
        self.assertIn("testPath", campos_faltantes)

    def test_validate_front_matter_aceita_completo(self):
        """validate_front_matter não reporta erros quando todos os campos existem."""
        fm_completo = {
            "bugId": "BUG-001",
            "specId": "UC-100",
            "codePath": "caminho/codigo.py",
            "testPath": "docs/test_cases/TC-X.md",
        }
        erros = validate_front_matter(fm_completo)
        self.assertEqual(erros, [])

    # ------------------------------------------------------------------
    # Aprovação de fix plan antes da mudança
    # ------------------------------------------------------------------
    def test_aprovar_fix_plan_marca_aprovado(self):
        """aprovar_fix_plan define fixPlanApproved=true e registra caminho/aprovador."""
        bug_file = register_bug(
            bug_id="BUG-002",
            spec_id="RN-HARNESS-OWL-001",
            code_path="scripts/validate_change_readiness.py",
            test_path="docs/test_cases/TC-HARNESS-OWL-001.md",
        )
        fix_plan = "rastreabilidade/bugs/BUG-002-fixplan.md"
        approved = approve_fix_plan("BUG-002", fix_plan, aprovador="user")

        text = approved.read_text(encoding="utf-8")
        fm = parse_front_matter(text)
        self.assertTrue(fm.get("fixPlanApproved"))
        self.assertEqual(fm.get("fixPlanPath"), fix_plan)
        self.assertEqual(fm.get("fixPlanApprovedBy"), "user")
        self.assertIsNotNone(fm.get("fixPlanApprovedAt"))

    def test_aprovar_fix_plan_erro_bug_inexistente(self):
        """aprovar_fix_plan falha se o bug não existir."""
        with self.assertRaises(FileNotFoundError):
            approve_fix_plan("BUG-INEEXISTENTE", "qualquer/plano.md")

    # ------------------------------------------------------------------
    # DONE.md lock ao fechar bug
    # ------------------------------------------------------------------
    def test_close_bug_requer_fix_plan_aprovado(self):
        """close_bug rejeita fechamento sem fix plan aprovado (G-007)."""
        bug_file = register_bug(
            bug_id="BUG-003",
            spec_id="TC-HARNESS-OWL-001",
            code_path="scripts/x.py",
            test_path="docs/test_cases/TC-X.md",
        )
        with self.assertRaises(ValueError):
            close_bug("BUG-003")

    def test_close_bug_cria_done_md_lock(self):
        """close_bug cria DONE.md lock e marca bug como fechado."""
        bug_file = register_bug(
            bug_id="BUG-004",
            spec_id="UC-100",
            code_path="scripts/x.py",
            test_path="docs/test_cases/TC-Y.md",
        )
        approve_fix_plan("BUG-004", "rastreabilidade/bugs/BUG-004-fixplan.md")
        done_file = close_bug("BUG-004")

        self.assertTrue(done_file.exists())
        self.assertEqual(done_file.name, "BUG-004.md")

        # Bug atualizado: status closed, doneMdLock true
        text = bug_file.read_text(encoding="utf-8")
        fm = parse_front_matter(text)
        self.assertEqual(fm.get("status"), "closed")
        self.assertTrue(fm.get("doneMdLock"))
        self.assertIsNotNone(fm.get("doneMdPath"))
        self.assertIsNotNone(fm.get("dateFixed"))

        # DONE.md contém lock e traceabilidade
        done_text = done_file.read_text(encoding="utf-8")
        self.assertIn("BUG-004", done_text)
        self.assertIn("fechado", done_text)
        self.assertIn("UC-100", done_text)
        self.assertIn("Lock", done_text)

    def test_close_bug_erro_bug_inexistente(self):
        """close_bug falha se o bug não existir."""
        with self.assertRaises(FileNotFoundError):
            close_bug("BUG-INEEXISTENTE")

    # ------------------------------------------------------------------
    # Consulta de traceabilidade
    # ------------------------------------------------------------------
    def test_query_traceability_lista_bugs(self):
        """query_traceability retorna bugs registrados com front matter."""
        register_bug("BUG-010", "UC-100", "c/a.py", "docs/test_cases/TC-Z.md")
        register_bug("BUG-011", "RN-HARNESS-OWL-001", "c/b.py", "docs/test_cases/TC-W.md")

        results = query_traceability()
        ids = {r["front_matter"].get("bugId") for r in results}
        self.assertIn("BUG-010", ids)
        self.assertIn("BUG-011", ids)

    def test_query_traceability_filtra_por_id(self):
        """query_traceability(--bug-id) retorna apenas o bug solicitado."""
        register_bug("BUG-020", "UC-100", "c/a.py", "docs/test_cases/TC-Z.md")
        register_bug("BUG-021", "RN-HARNESS-OWL-001", "c/b.py", "docs/test_cases/TC-W.md")

        results = query_traceability("BUG-020")
        self.assertEqual(len(results), 1)
        self.assertEqual(results[0]["front_matter"].get("bugId"), "BUG-020")

    # ------------------------------------------------------------------
    # Conexão com ontologia :Bug + :FixPlan
    # ------------------------------------------------------------------
    def test_connect_ontology_cria_individuos(self):
        """connect_ontology cria indivíduos :Bug e :FixPlan quando a ontologia existe."""
        resultado = connect_ontology(
            bug_id="BUG-030",
            spec_id="UC-100",
            code_path="scripts/x.py",
            test_path="docs/test_cases/TC-Z.md",
            fix_plan_approved=True,
        )
        # Se a ontologia não existe, retorna skipped (não falha o teste)
        if resultado.get("ontology") == "skipped":
            self.skipTest("Ontologia harness-estrutura.owl não disponível no ambiente")
        self.assertEqual(resultado.get("ontology"), "connected")
        self.assertIn("bug_individual", resultado)
        self.assertIn("fixplan_individual", resultado)
        self.assertIn("Bug_", resultado["bug_individual"])
        self.assertIn("FixPlan_", resultado["fixplan_individual"])


if __name__ == "__main__":
    unittest.main()
