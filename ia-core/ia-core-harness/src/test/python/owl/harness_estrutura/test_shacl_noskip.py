#!/usr/bin/env python3
"""Testes para o SHACL :NoSkipFaseShape — detecção de fase pulada (T-056).

Cobre TC-HARNESS-OWL-002, UC-100 e RN-HARNESS-OWL-002:
- O shape :NoSkipFaseShape existe na ontologia e targetiza :Fase
- O shape contém regra que relaciona :pertenceAoFluxo e :estaNaFase
- As 9 fases obrigatórias existem e o fluxo do Codificador tem as 9 em sequência

Referências AIUP: UC-100, RN-HARNESS-OWL-002, TC-HARNESS-OWL-002.
"""

import logging
import sys
import unittest
from pathlib import Path

sys.path.insert(
    0, str(Path(__file__).resolve().parents[4] / "main" / "python" / "owl" / "harness_estrutura")
)

from rdflib import Graph, Namespace, RDF, URIRef  # noqa: E402

import harness_loader as hl  # noqa: E402

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

ONTOLOGY_PATH = hl.ONTOLOGY_PATH
EX = Namespace("http://ia-core.org/harness/estrutura#")
SH = Namespace("http://www.w3.org/ns/shacl#")

FASES_OBRIGATORIAS = [
    "Descricao",
    "ExtracaoConhecimento",
    "ValidacaoConfianca",
    "EspecificarAUP",
    "GerarOpenSpec",
    "Implementar",
    "CodeReview",
    "SincronizarRastreabilidade",
    "Aprovado",
]


class TestShaclNoSkipFaseShape(unittest.TestCase):
    """Testes da shape :NoSkipFaseShape."""

    @classmethod
    def setUpClass(cls):
        cls.graph = Graph()
        cls.graph.parse(ONTOLOGY_PATH, format="turtle")

    def test_shape_existe_e_targetiza_fase(self):
        query = """
        PREFIX : <http://ia-core.org/harness/estrutura#>
        PREFIX sh: <http://www.w3.org/ns/shacl#>
        ASK {
            :NoSkipFaseShape a sh:NodeShape ;
                sh:targetClass :Fase .
        }
        """
        self.assertTrue(
            self.graph.query(query),
            ":NoSkipFaseShape deve existir e targetizar :Fase",
        )

    def test_shape_peculiaridade_pertence_ao_fluxo(self):
        shape = EX["NoSkipFaseShape"]
        regras = list(self.graph.objects(shape, SH.rule))
        self.assertTrue(regras, ":NoSkipFaseShape deve declarar sh:rule")
        regra = regras[0]
        condicoes = list(self.graph.objects(regra, SH.condition))
        self.assertTrue(condicoes, "Regra deve ter sh:condition")
        condicao = condicoes[0]
        self.assertIn((condicao, SH.path, EX.pertenceAoFluxo), self.graph)
        min_counts = list(self.graph.objects(condicao, SH.minCount))
        self.assertTrue(any(int(v) >= 1 for v in min_counts))

    def test_shape_usa_esta_na_fase_em_inverse_path(self):
        shape = EX["NoSkipFaseShape"]
        regra = next(self.graph.objects(shape, SH.rule))
        sh_not = URIRef("http://www.w3.org/ns/shacl#not")
        negacoes = list(self.graph.objects(regra, sh_not))
        self.assertTrue(negacoes, "Regra deve ter sh:not")
        negacao = negacoes[0]
        paths = list(self.graph.objects(negacao, SH.path))
        self.assertTrue(paths, "sh:not deve ter sh:path")
        inverse = paths[0]
        self.assertIn((inverse, SH.inversePath, EX.estaNaFase), self.graph)
        self.assertIn((negacao, SH.hasValue, EX["this"]), self.graph)

    def test_nove_fases_existem_como_fase(self):
        query = """
        PREFIX : <http://ia-core.org/harness/estrutura#>
        PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
        ASK {
            :FaseFluxo rdfs:subClassOf :Fase .
        }
        """
        self.assertTrue(self.graph.query(query))
        for fase in FASES_OBRIGATORIAS:
            # Verifica que cada fase é instância de :FaseFluxo
            self.assertIn(
                (EX[fase], RDF.type, EX.FaseFluxo),
                self.graph,
                f":{fase} deve ser instância de :FaseFluxo",
            )

    def test_fluxo_codificador_tem_nove_fases_sem_pulo(self):
        fases = [
            str(o).split("#")[-1]
            for o in self.graph.objects(EX.fluxoCodificador, EX.temFaseSequente)
        ]
        self.assertEqual(fases, FASES_OBRIGATORIAS)


if __name__ == "__main__":
    unittest.main()
