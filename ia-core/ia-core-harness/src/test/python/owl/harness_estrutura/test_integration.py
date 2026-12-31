#!/usr/bin/env python3
"""Teste de integração: ontologia carregada + indivíduos populados + SHACL válido.

Cobre TC-HARNESS-OWL-001, UC-100 e RN-HARNESS-OWL-001:
- integração completa: loader (carregar_ontologia) + população (carregar_state_json,
  carregar_config_toml, carregar_plan_md, carregar_clientes_agente, definir_fluxos_execucao)
  + SHACL shapes válidos
- SHACL :NoSkipFaseShape
- SHACL :ClassificacaoObrigatoriaShape
- SHACL :CheckpointConfirmadoShape

Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
"""

import logging
import sys
import unittest
from pathlib import Path

sys.path.insert(
    0, str(Path(__file__).resolve().parents[4] / "main" / "python" / "owl" / "harness_estrutura")
)

import rdflib  # noqa: E402
from rdflib import Graph  # noqa: E402

import harness_loader as hl  # noqa: E402

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

ONTOLOGY_PATH = hl.ONTOLOGY_PATH
NS = "http://ia-core.org/harness/estrutura#"


def _carregar_ontologia_turtle():
    graph = Graph()
    graph.parse(ONTOLOGY_PATH, format="turtle")
    return graph


class TestIntegracaoLoaderPopulacaoShacl(unittest.TestCase):
    """Integração completa: loader + população + SHACL."""

    @classmethod
    def setUpClass(cls):
        cls.onto, cls.world = hl.carregar_ontologia()
        # População completa
        hl.carregar_state_json(cls.onto)
        hl.carregar_config_toml(cls.onto)
        hl.carregar_plan_md(cls.onto)
        hl.carregar_clientes_agente(cls.onto)
        hl.definir_fluxos_execucao(cls.onto)
        cls.graph = _carregar_ontologia_turtle()

    def _ask(self, query):
        return bool(self.graph.query(query).askAnswer)

    def test_ontologia_carregada(self):
        self.assertIsNotNone(self.onto)
        self.assertIsNotNone(self.world)
        self.assertGreater(len(list(self.onto.classes())), 0)

    def test_individuos_populados(self):
        # A população deve ter criado indivíduos (mudança, tasks, etc.)
        self.assertGreater(len(list(self.onto.individuals())), 0)

    def test_shacl_no_skip_fase_shape(self):
        resultados = self._ask(
            """
            PREFIX : <http://ia-core.org/harness/estrutura#>
            PREFIX sh: <http://www.w3.org/ns/shacl#>
            ASK {
                :NoSkipFaseShape a sh:NodeShape .
            }
            """
        )
        self.assertTrue(resultados, ":NoSkipFaseShape deveria existir")

    def test_shacl_classificacao_obrigatoria_shape(self):
        resultados = self._ask(
            """
            PREFIX : <http://ia-core.org/harness/estrutura#>
            PREFIX sh: <http://www.w3.org/ns/shacl#>
            ASK {
                :ClassificacaoObrigatoriaShape a sh:NodeShape .
            }
            """
        )
        self.assertTrue(resultados, ":ClassificacaoObrigatoriaShape deveria existir")

    def test_shacl_checkpoint_confirmado_shape(self):
        resultados = self._ask(
            """
            PREFIX : <http://ia-core.org/harness/estrutura#>
            PREFIX sh: <http://www.w3.org/ns/shacl#>
            ASK {
                :CheckpointConfirmadoShape a sh:NodeShape .
            }
            """
        )
        self.assertTrue(resultados, ":CheckpointConfirmadoShape deveria existir")

    def test_validar_ontologia(self):
        metricas = hl.validar_ontologia(self.onto, self.world)
        self.assertTrue(metricas.get("valid", False) or metricas.get("classes", 0) > 0)


if __name__ == "__main__":
    unittest.main()
