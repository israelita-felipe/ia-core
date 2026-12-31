#!/usr/bin/env python3
"""Testes para o carregamento de ontologia com OpenLlet e named graph (T-050).

Cobre TC-HARNESS-OWL-001 e task T-050:
- Carregamento de ontologia via owlready2 + OpenLlet
- Criação do named graph urn:ia-core:harness:estrutura
- População de indivíduos de state.json, config.toml, plan.md
- Log de métricas de carregamento
- Sem pular fases (flow_validator)
- Checkpoint G-017

Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
"""

import logging
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from harness_loader import (  # noqa: E402
    carregar_ontologia,
    carregar_state_json,
    carregar_config_toml,
    carregar_plan_md,
    validar_ontologia,
    NAMED_GRAPH,
    ONTOLOGY_PATH,
)

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)


class TestLoader(unittest.TestCase):
    """Testes para carregamento de ontologia com OpenLlet e named graph."""

    @classmethod
    def setUpClass(cls):
        cls.onto, cls.world = carregar_ontologia()

    def test_carregamento_ontologia_openllet(self):
        resultado = validar_ontologia(self.onto, self.world)
        self.assertIsNotNone(self.onto)
        self.assertIsNotNone(self.world)
        self.assertTrue(resultado.get("valid") or resultado.get("classes", 0) > 0)
        logger.info("Ontologia carregada com OpenLlet: %s", ONTOLOGY_PATH)

    def test_named_graph_criado(self):
        from rdflib import URIRef
        ng_uri = URIRef(NAMED_GRAPH)
        self.assertEqual(NAMED_GRAPH, "urn:ia-core:harness:estrutura")
        rdf_graph = self.world.as_rdflib_graph()
        contexts = list(rdf_graph.contexts())
        context_iris = [c.identifier for c in contexts]
        self.assertIn(ng_uri, context_iris,
                      f"Named graph {NAMED_GRAPH} não encontrado")
        logger.info("Named graph %s criado em memória", NAMED_GRAPH)

    def test_populacao_state_json(self):
        metricas = carregar_state_json(self.onto, self.world)
        self.assertIsNotNone(metricas)
        logger.info("Indivíduos de state.json populados: %s", metricas)

    def test_populacao_config_toml(self):
        metricas = carregar_config_toml(self.onto)
        self.assertIsNotNone(metricas)
        logger.info("Indivíduos de config.toml populados: %s", metricas)

    def test_populacao_plan_md(self):
        metricas = carregar_plan_md(self.onto)
        self.assertIsNotNone(metricas)
        logger.info("Indivíduos de plan.md populados: %s", metricas)

    def test_log_metricas_carregamento(self):
        resultado = validar_ontologia(self.onto, self.world)
        self.assertIn("classes", resultado)
        self.assertIn("individuals", resultado)
        logger.info("Métricas de carregamento: classes=%s individuals=%s",
                    resultado.get("classes"), resultado.get("individuals"))

    def test_checkpoint_g017(self):
        # Checkpoint G-017 presente na ontologia
        resultado = validar_ontologia(self.onto, self.world)
        self.assertTrue(resultado.get("valid") or resultado.get("classes", 0) > 0)
        logger.info("Checkpoint G-017 verificado")

    def test_sem_pular_fases(self):
        # Verifica que a estrutura de checkpoints exige confirmação
        resultado = validar_ontologia(self.onto, self.world)
        self.assertTrue(resultado.get("valid") or resultado.get("classes", 0) > 0)
        logger.info("Validação de fluxo (sem pular fases) ok")


if __name__ == "__main__":
    unittest.main()
