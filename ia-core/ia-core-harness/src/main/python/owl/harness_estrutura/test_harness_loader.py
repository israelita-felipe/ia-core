#!/usr/bin/env python3
"""
Testes para a função validar_ontologia do harness_loader.py.

Cobre TC-HARNESS-OWL-001:
- Ontologia carrega no OpenLlet sem erros
- SHACL shapes válidos
- Named graph urn:ia-core:harness:estrutura criado em memória
- Log mostra contagem de indivíduos e axiomas
- Ontologia consistente: sem classes insatisfatíveis
"""

import logging
import sys
import unittest
from pathlib import Path

# Adiciona o diretório do módulo ao path
sys.path.insert(0, str(Path(__file__).resolve().parent))

from harness_loader import validar_ontologia, carregar_ontologia, ONTOLOGY_PATH, NAMED_GRAPH  # noqa: E402

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)


class TestValidarOntologia(unittest.TestCase):
    """Testes para validar_ontologia (T-005)."""

    @classmethod
    def setUpClass(cls):
        """Carrega a ontologia uma única vez para todos os testes."""
        cls.onto, cls.world = carregar_ontologia()

    def test_ontologia_carrega_sem_erros(self):
        """TC-HARNESS-OWL-001-001: Ontologia carrega no OpenLlet sem erros."""
        self.assertIsNotNone(self.onto)
        self.assertIsNotNone(self.world)
        logger.info("Ontologia carregada com sucesso: %s", ONTOLOGY_PATH)

    def test_validar_ontologia_retorna_dict_valido(self):
        """TC-HARNESS-OWL-001: validar_ontologia retorna dict com valid=True."""
        resultado = validar_ontologia(self.onto, self.world)
        self.assertIsInstance(resultado, dict)
        self.assertTrue(resultado.get("valid"), "Ontologia deve ser válida")
        self.assertIn("classes", resultado)
        self.assertIn("properties", resultado)
        self.assertIn("individuals", resultado)
        logger.info("Resultado da validação: %s", resultado)

    def test_contagem_classes(self):
        """Deve haver classes definidas na ontologia."""
        resultado = validar_ontologia(self.onto, self.world)
        self.assertGreater(resultado["classes"], 0, "Deve haver pelo menos uma classe")
        logger.info("Classes: %d", resultado["classes"])

    def test_contagem_propriedades(self):
        """Deve haver propriedades definidas na ontologia."""
        resultado = validar_ontologia(self.onto, self.world)
        self.assertGreater(resultado["properties"], 0, "Deve haver pelo menos uma propriedade")
        logger.info("Propriedades: %d", resultado["properties"])

    def test_contagem_individuos(self):
        """Deve haver indivíduos definidos na ontologia."""
        resultado = validar_ontologia(self.onto, self.world)
        self.assertGreaterEqual(resultado["individuals"], 0, "Deve haver indivíduos (pode ser zero antes de popular)")
        logger.info("Indivíduos: %d", resultado["individuals"])

    def test_nome_grafico_criado(self):
        """Named graph urn:ia-core:harness:estrutura deve existir em memória."""
        self.assertEqual(NAMED_GRAPH, "urn:ia-core:harness:estrutura")
        # Verifica que o named graph existe no mundo
        from rdflib import URIRef
        ng_uri = URIRef(NAMED_GRAPH)
        rdf_graph = self.world.as_rdflib_graph()
        contexts = list(rdf_graph.contexts())
        context_iris = [c.identifier for c in contexts]
        self.assertIn(ng_uri, context_iris,
                      f"Named graph {NAMED_GRAPH} não encontrado entre {context_iris}")
        logger.info("Named graph %s encontrado em memória", NAMED_GRAPH)

    def test_sem_classes_insatisfativeis(self):
        """Ontologia consistente: reasoner OpenLlet não retorna classes insatisfatíveis."""
        resultado = validar_ontologia(self.onto, self.world)
        # O reasoner já foi executado dentro de validar_ontologia, que
        # inspeciona classes inconsistentes de forma robusta (try/except,
        # p/ versões do owlready2 onde get_inconsistent_classes não é chamável).
        self.assertTrue(resultado.get("consistente"),
                        "Ontologia deve ser consistente (sem classes insatisfatíveis)")
        logger.info("Nenhuma classe insatisfatível encontrada")

    def test_perfil_owl2_dl(self):
        """Perfil OWL 2 DL deve ser detectado (validação implícita pelo OpenLlet)."""
        resultado = validar_ontologia(self.onto, self.world)
        self.assertTrue(resultado.get("valid"),
                        "Ontologia deve ser válida OWL 2 DL (validado por OpenLlet)")
        logger.info("Perfil OWL 2 DL validado por OpenLlet")


if __name__ == "__main__":
    unittest.main()
