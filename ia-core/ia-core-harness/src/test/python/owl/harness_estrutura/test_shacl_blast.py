#!/usr/bin/env python3
"""Testes para o SHACL :ClassificacaoObrigatoriaShape (T-057).

Cobre TC-HARNESS-OWL-001, UC-100 e RN-HARNESS-OWL-001:
- O shape :ClassificacaoObrigatoriaShape existe, targetiza :Task e exige
  :temClassificacaoBlastRadius com minCount 1
- As classificações :Hard, :Soft e :Auto existem como :ClassificacaoBlastRadius
- A propriedade :temClassificacaoBlastRadius está modelada com domain/range

Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
"""

import logging
import sys
import unittest
from pathlib import Path

sys.path.insert(
    0, str(Path(__file__).resolve().parents[4] / "main" / "python" / "owl" / "harness_estrutura")
)

from rdflib import Graph, Namespace  # noqa: E402

import harness_loader as hl  # noqa: E402

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

EX = Namespace("http://ia-core.org/harness/estrutura#")
SH = Namespace("http://www.w3.org/ns/shacl#")


class TestShaclClassificacaoObrigatoriaShape(unittest.TestCase):
    """Testes da shape :ClassificacaoObrigatoriaShape."""

    @classmethod
    def setUpClass(cls):
        cls.graph = Graph()
        cls.graph.parse(hl.ONTOLOGY_PATH, format="turtle")

    def test_shape_existe_e_targetiza_task(self):
        query = """
        PREFIX : <http://ia-core.org/harness/estrutura#>
        PREFIX sh: <http://www.w3.org/ns/shacl#>
        ASK {
            :ClassificacaoObrigatoriaShape a sh:NodeShape ;
                sh:targetClass :Task .
        }
        """
        self.assertTrue(self.graph.query(query))

    def test_shape_exige_classificacao_blast_radius_min_count(self):
        shape = EX["ClassificacaoObrigatoriaShape"]
        propriedades = list(self.graph.objects(shape, SH.property))
        self.assertTrue(propriedades, "Shape deve declarar sh:property")
        propriedade = propriedades[0]
        self.assertIn((propriedade, SH.path, EX.temClassificacaoBlastRadius), self.graph)
        min_counts = list(self.graph.objects(propriedade, SH.minCount))
        self.assertTrue(any(int(v) == 1 for v in min_counts))
        mensagens = [str(m) for m in self.graph.objects(propriedade, SH.message)]
        self.assertTrue(any("blast radius" in m.lower() for m in mensagens))

    def test_classificacoes_hard_soft_auto_existem(self):
        for nome in ["Hard", "Soft", "Auto"]:
            with self.subTest(nome=nome):
                self.assertIn((EX[nome], None, EX.ClassificacaoBlastRadius), self.graph)

    def test_propriedade_tem_domain_e_range(self):
        from rdflib import RDFS

        self.assertIn(
            (EX.temClassificacaoBlastRadius, RDFS.domain, EX.Mudanca), self.graph
        )
        self.assertIn(
            (EX.temClassificacaoBlastRadius, RDFS.range, EX.ClassificacaoBlastRadius),
            self.graph,
        )


if __name__ == "__main__":
    unittest.main()
