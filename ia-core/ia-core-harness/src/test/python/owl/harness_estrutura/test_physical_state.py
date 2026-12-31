#!/usr/bin/env python3
"""Testes para harness_physical_state.py — estado físico de artefatos docs/ (T-060).

Cobre TC-HARNESS-OWL-001, UC-100 e RN-HARNESS-OWL-001:
- Detecção de artefatos docs/ existentes e ausentes
- Sugestão de próximo passo baseada na presença física
- Atualização de state.json (stagio_fisico)
- Persistência idempotente de :ArtefatoFisico/:temEstadoFisico no OWL

Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
"""

import json
import logging
import shutil
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(
    0, str(Path(__file__).resolve().parents[4] / "main" / "python" / "owl" / "harness_estrutura")
)

import harness_physical_state as hps  # noqa: E402

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)


class TestDeteccaoEstadoFisico(unittest.TestCase):
    """Detecção de artefatos docs/ existentes e ausentes."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp, ignore_errors=True)

    def _criar_docs_parcial(self):
        docs = self.tmp / "docs"
        for sub in ["use_cases", "business-rules", "test_cases", "coverage"]:
            (docs / sub).mkdir(parents=True, exist_ok=True)
        (docs / "use_cases" / "UC-001.md").write_text("# UC", encoding="utf-8")
        (docs / "business-rules" / "RN-001.md").write_text("# RN", encoding="utf-8")
        (docs / "test_cases" / "TC-001.md").write_text("# TC", encoding="utf-8")
        (docs / "coverage" / "report.md").write_text("# Report", encoding="utf-8")
        (docs / "open_questions.md").write_text("# OQ", encoding="utf-8")
        return docs

    def test_detecta_presentes_e_ausentes(self):
        docs = self._criar_docs_parcial()
        artefatos = hps.detectar_estado_fisico(docs)

        self.assertEqual(set(artefatos), set(hps.ARTEFATOS_ESPERADOS))
        self.assertTrue(artefatos["docs/use_cases/"]["existe"])
        self.assertEqual(artefatos["docs/use_cases/"]["tipo"], "diretorio")
        self.assertEqual(artefatos["docs/use_cases/"]["quantidade_arquivos"], 1)
        self.assertIn("ultima_modificacao", artefatos["docs/use_cases/"])

        self.assertTrue(artefatos["docs/open_questions.md"]["existe"])
        self.assertEqual(artefatos["docs/open_questions.md"]["tipo"], "arquivo")
        self.assertGreater(artefatos["docs/open_questions.md"]["tamanho_bytes"], 0)

        self.assertFalse(artefatos["docs/ui/"]["existe"])
        self.assertFalse(artefatos["docs/database/"]["existe"])
        self.assertFalse(artefatos["docs/release-notes.md"]["existe"])

    def test_sugere_criar_obrigatorios_ausentes(self):
        docs = self.tmp / "docs_vazio"
        docs.mkdir()
        artefatos = hps.detectar_estado_fisico(docs)
        sugestoes = hps.sugerir_proximo_passo(artefatos)
        self.assertTrue(
            any("Criar artefatos AIUP obrigatórios ausentes" in s for s in sugestoes)
        )
        self.assertTrue(any("docs/ui/" in s for s in sugestoes))
        self.assertTrue(any("docs/database/" in s for s in sugestoes))
        self.assertTrue(any("open_questions.md" in s for s in sugestoes))
        self.assertTrue(any("docs/coverage/" in s for s in sugestoes))

    def test_sugere_prosseguir_quando_tudo_presente(self):
        docs = self._criar_docs_parcial()
        for sub in [
            "architecture/decisions",
            "ui",
            "database",
            "design-system",
            "user_guide",
        ]:
            (docs / sub).mkdir(parents=True, exist_ok=True)
        (docs / "release-notes.md").write_text("# RN", encoding="utf-8")
        artefatos = hps.detectar_estado_fisico(docs)
        sugestoes = hps.sugerir_proximo_passo(artefatos)
        self.assertEqual(len(sugestoes), 1)
        self.assertIn("Todos os artefatos docs/ estão presentes", sugestoes[0])

    def test_atualizar_state_json(self):
        docs = self._criar_docs_parcial()
        artefatos = hps.detectar_estado_fisico(docs)
        sugestoes = hps.sugerir_proximo_passo(artefatos)
        state_path = self.tmp / "state.json"
        state_path.write_text(
            json.dumps({"projeto": "ia-core", "change_tracking": {}}, indent=2),
            encoding="utf-8",
        )

        hps.atualizar_state_json(artefatos, sugestoes, state_file=state_path)

        state = json.loads(state_path.read_text(encoding="utf-8"))
        self.assertIn("stagio_fisico", state)
        self.assertIn("detectado_em", state["stagio_fisico"])
        self.assertEqual(state["stagio_fisico"]["artefatos"], artefatos)
        self.assertEqual(
            state["stagio_fisico"]["proximo_passo_sugerido"], sugestoes[0]
        )
        self.assertEqual(state["stagio_fisico"]["sugestoes"], sugestoes)
        # Dados preexistentes preservados
        self.assertEqual(state["projeto"], "ia-core")

    def test_escrever_artefatos_ontologia_idempotente(self):
        docs = self._criar_docs_parcial()
        artefatos = hps.detectar_estado_fisico(docs)
        owl_path = self.tmp / "ontologia.owl"
        owl_path.write_text(
            "@prefix : <http://ia-core.org/harness/estrutura#> .\n"
            "\n# ============================================================\n"
            "# SHACL SHAPES\n"
            "# ============================================================\n\n"
            ":NoSkipFaseShape a :NodeShape .\n",
            encoding="utf-8",
        )

        self.assertTrue(hps.escrever_artefatos_ontologia(artefatos, str(owl_path)))
        conteudo = owl_path.read_text(encoding="utf-8")
        self.assertIn(":EstadoPresente a :Estado", conteudo)
        self.assertIn(":EstadoAusente a :Estado", conteudo)
        self.assertIn(":artefato_use_cases a :ArtefatoFisico", conteudo)
        self.assertIn(":temEstadoFisico :EstadoPresente", conteudo)
        self.assertIn(":artefato_ui a :ArtefatoFisico", conteudo)
        self.assertIn(":temEstadoFisico :EstadoAusente", conteudo)
        # Bloco inserido antes das SHACL shapes
        self.assertLess(
            conteudo.index(":artefato_use_cases"), conteudo.index(":NoSkipFaseShape")
        )

        # Segunda execução é idempotente
        self.assertTrue(hps.escrever_artefatos_ontologia(artefatos, str(owl_path)))
        self.assertEqual(owl_path.read_text(encoding="utf-8"), conteudo)

    def test_sanitizar_iri_e_escapar_turtle(self):
        self.assertEqual(hps._sanitizar_iri("docs/use_cases/"), "docs_use_cases")
        self.assertEqual(hps._escapar_turtle('a"b\nc'), 'a\\"b\\nc')


if __name__ == "__main__":
    unittest.main()
