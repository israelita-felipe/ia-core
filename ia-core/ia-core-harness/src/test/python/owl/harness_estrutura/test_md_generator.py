#!/usr/bin/env python3
"""Testes para harness_md_generator.py — geração de MDs a partir do OWL (T-061).

Cobre TC-HARNESS-OWL-001, UC-100 e RN-HARNESS-OWL-001:
- Gera um arquivo *.md por persona a partir da ontologia carregada
- MDs contêm nome da persona, skills associadas e fase ativa
- OWL é a fonte de verdade; MDs são derivados (cabeçalho D-17)

Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
"""

import logging
import shutil
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(
    0, str(Path(__file__).resolve().parents[4] / "main" / "python" / "owl" / "harness_estrutura")
)

import harness_md_generator as hmg  # noqa: E402
from harness_loader import carregar_ontologia  # noqa: E402

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)


class TestMdGenerator(unittest.TestCase):
    """T-061: geração de Markdown das personas a partir da ontologia."""

    @classmethod
    def setUpClass(cls):
        cls.onto, cls.world = carregar_ontologia()

    def test_listar_personas_contem_codificador(self):
        personas = {p["nome"]: p for p in hmg.listar_personas(self.onto)}
        self.assertIn("Codificador", personas)
        self.assertTrue(personas["Codificador"]["fase_ativa"])

    def test_gera_mds_para_todas_as_personas(self):
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, tmp, ignore_errors=True)

        caminhos = hmg.gerar_mds_personas(self.onto, tmp)
        personas = hmg.listar_personas(self.onto)

        self.assertGreater(len(caminhos), 0)
        self.assertEqual(len(caminhos), len(personas))
        for caminho in caminhos:
            self.assertTrue(caminho.exists())
            self.assertEqual(caminho.suffix, ".md")

    def test_md_codificador_contem_nome_skills_e_fase(self):
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, tmp, ignore_errors=True)

        hmg.gerar_mds_personas(self.onto, tmp)
        conteudo = (tmp / "Codificador.md").read_text(encoding="utf-8")

        self.assertIn("Codificador", conteudo)
        self.assertIn("Fase ativa", conteudo)
        self.assertIn("implementar", conteudo)
        self.assertIn("Skills Associadas", conteudo)
        # Skills da fase implementar existentes na ontologia
        self.assertIn("harness_tdd", conteudo)

    def test_md_e_derivado_da_ontologia(self):
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, tmp, ignore_errors=True)

        caminhos = hmg.gerar_mds_personas(self.onto, tmp)
        conteudo = caminhos[0].read_text(encoding="utf-8")

        self.assertIn("harness-estrutura.owl", conteudo)
        self.assertIn("derivado", conteudo.lower())
        self.assertIn("D-17", conteudo)

    def test_gerar_markdown_persona_com_skill_explicita(self):
        persona = {
            "nome": "TestePersona",
            "fase_ativa": "implementar",
            "categoria": "teste",
            "provedor": "codex",
            "modelo": "codex",
            "quando_usar": "Uso de teste",
            "skills": [
                {"nome": "SkillExemplo", "fase": "implementar", "scripts": ["foo"]}
            ],
            "scripts": ["foo"],
            "fluxo": {"nome": "fluxoTeste", "fases": ["Implementar", "Aprovado"]},
        }
        md = hmg.gerar_markdown_persona(persona)
        self.assertIn("# Persona: TestePersona", md)
        self.assertIn("**Fase ativa:** implementar", md)
        self.assertIn("**SkillExemplo**", md)
        self.assertIn("fluxoTeste", md)


if __name__ == "__main__":
    unittest.main()
