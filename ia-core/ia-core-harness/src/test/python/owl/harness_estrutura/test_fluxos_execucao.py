#!/usr/bin/env python3
"""Testes para fluxos de execução por persona (task T-083).

Cobre TC-HARNESS-OWL-001, UC-100 e RN-HARNESS-OWL-001:
- :FluxoDeExecucao com sequência de fases via :temFaseSequente
- vínculo :segueFluxo entre :Persona e :FluxoDeExecucao
- SHACL :PersonaSegueFluxoShape e :NoSkipFaseShape

Depende de T-081 (:definir_fluxos_execucao em harness_loader.py) e da ontologia
harness-estrutura.owl (T-001).

A estrutura estática da ontologia é verificada com rdflib (parser Turtle nativo,
consistente com o conteúdo do arquivo .owl). O comportamento dinâmico de
:definir_fluxos_execucao (criação dos indivíduos :FluxoDeExecucao e vínculos
:segueFluxo em memória) é verificado com owlready2 via carregar_ontologia().

Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
"""

import logging
import sys
import unittest
from pathlib import Path

# Adiciona o diretório do harness_loader ao path
sys.path.insert(
    0, str(Path(__file__).resolve().parents[4] / "main" / "python" / "owl" / "harness_estrutura")
)

import rdflib  # noqa: E402
from rdflib import Graph, Namespace  # noqa: E402

import harness_loader as hl  # noqa: E402

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

ONTOLOGY_PATH = hl.ONTOLOGY_PATH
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


def _carregar_ontologia_turtle():
    """Carrega o arquivo Turtle da ontologia com rdflib (parser nativo)."""
    graph = Graph()
    graph.parse(ONTOLOGY_PATH, format="turtle")
    return graph


class TestEstruturaFluxosExecucaoRDFlib(unittest.TestCase):
    """Estrutura estática da ontologia verificada com rdflib."""

    @classmethod
    def setUpClass(cls):
        cls.graph = _carregar_ontologia_turtle()

    def _query(self, sparql):
        return list(self.graph.query(sparql))

    def test_fluxo_de_execucao_e_subclasse_de_fluxo(self):
        """TC: :FluxoDeExecucao é subclasse de :Fluxo (classe, não indivíduo)."""
        resultados = self._query(
            """
            PREFIX : <http://ia-core.org/harness/estrutura#>
            PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
            ASK {
                :FluxoDeExecucao rdfs:subClassOf :Fluxo .
            }
            """
        )
        self.assertTrue(
            resultados,
            ":FluxoDeExecucao deveria ser subclasse de :Fluxo",
        )

    def test_tem_fase_sequente_e_propriedade_transitiva(self):
        """TC: :temFaseSequente é owl:ObjectProperty transitivo (domain :FluxoDeExecucao, range :Fase)."""
        resultados = self._query(
            """
            PREFIX : <http://ia-core.org/harness/estrutura#>
            PREFIX owl: <http://www.w3.org/2002/07/owl#>
            PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
            ASK {
                :temFaseSequente a owl:ObjectProperty .
                :temFaseSequente a owl:TransitiveProperty .
                :temFaseSequente rdfs:domain :FluxoDeExecucao .
                :temFaseSequente rdfs:range :Fase .
            }
            """
        )
        self.assertTrue(
            resultados,
            ":temFaseSequente deveria ser transitivo com domain/range definidos",
        )

    def test_fluxo_codificador_tem_sequencia_de_nove_fases(self):
        """TC: :fluxoCodificador tem as 9 fases via :temFaseSequente."""
        resultados = self._query(
            """
            PREFIX : <http://ia-core.org/harness/estrutura#>
            SELECT ?fase WHERE {
                :fluxoCodificador :temFaseSequente ?fase .
            }
            """
        )
        fases = {str(r.fase).split("#")[-1] for r in resultados}
        self.assertEqual(
            len(fases),
            9,
            f"esperado 9 fases em :fluxoCodificador, obtido {len(fases)}: {fases}",
        )
        self.assertEqual(fases, set(FASES_OBRIGATORIAS))

    def test_tem_fase_sequente_transitivo_compoe_cadeia(self):
        """TC: a transitividade de :temFaseSequente compõe a cadeia de fases do fluxo."""
        resultados = self._query(
            """
            PREFIX : <http://ia-core.org/harness/estrutura#>
            SELECT ?fase WHERE {
                :fluxoCodificador :temFaseSequente+ ?fase .
            }
            """
        )
        fases = {str(r.fase).split("#")[-1] for r in resultados}
        self.assertEqual(
            len(fases),
            9,
            f"fechamento transitivo deveria ter 9 fases: {fases}",
        )

    def test_segue_fluxo_e_propriedade_entre_persona_e_fluxo(self):
        """TC: :segueFluxo é owl:ObjectProperty (domain :Persona, range :FluxoDeExecucao)."""
        resultados = self._query(
            """
            PREFIX : <http://ia-core.org/harness/estrutura#>
            PREFIX owl: <http://www.w3.org/2002/07/owl#>
            PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
            ASK {
                :segueFluxo a owl:ObjectProperty .
                :segueFluxo rdfs:domain :Persona .
                :segueFluxo rdfs:range :FluxoDeExecucao .
            }
            """
        )
        self.assertTrue(
            resultados,
            ":segueFluxo deveria ligar :Persona a :FluxoDeExecucao",
        )

    def test_shacl_persona_segue_fluxo_shape(self):
        """TC: SHACL :PersonaSegueFluxoShape exige :segueFluxo minCount 1 em :Persona."""
        resultados = self._query(
            """
            PREFIX : <http://ia-core.org/harness/estrutura#>
            PREFIX sh: <http://www.w3.org/ns/shacl#>
            ASK {
                :PersonaSegueFluxoShape a sh:NodeShape .
                :PersonaSegueFluxoShape sh:targetClass :Persona .
                :PersonaSegueFluxoShape sh:property [
                    sh:path :segueFluxo ;
                    sh:minCount 1 ;
                ] .
            }
            """
        )
        self.assertTrue(
            resultados,
            ":PersonaSegueFluxoShape deveria exigir :segueFluxo minCount 1 em :Persona",
        )

    def test_shacl_no_skip_fase_shape(self):
        """TC: SHACL :NoSkipFaseShape targetiza :Fase."""
        resultados = self._query(
            """
            PREFIX : <http://ia-core.org/harness/estrutura#>
            PREFIX sh: <http://www.w3.org/ns/shacl#>
            ASK {
                :NoSkipFaseShape a sh:NodeShape .
                :NoSkipFaseShape sh:targetClass :Fase .
            }
            """
        )
        self.assertTrue(
            resultados,
            ":NoSkipFaseShape deveria targetizar a classe :Fase",
        )


class TestFluxosExecucaoOwlready2(unittest.TestCase):
    """Comportamento dinâmico de :definir_fluxos_execucao (T-081) via owlready2."""

    @classmethod
    def setUpClass(cls):
        """Carrega ontologia (owlready2), garante estrutura de fluxos e define fluxos."""
        cls.onto, cls.world = hl.carregar_ontologia()
        hl.definir_fluxos_execucao(cls.onto)
        cls.ns = cls.onto.get_namespace(hl.NAMESPACE)

    def _ind(self, nome):
        """Resolvo um indivíduo/classe via proxy de namespace do owlready2."""
        return getattr(self.ns, nome, None)

    def test_definir_fluxos_execucao_cria_fluxo_codificador_com_9_fases(self):
        """T-081/T-083: :fluxoCodificador tem 9 :temFaseSequente em ordem."""
        fluxo = self._ind("fluxoCodificador")
        self.assertIsNotNone(fluxo, ":fluxoCodificador deveria existir")
        fases = [f.name for f in fluxo.temFaseSequente]
        self.assertEqual(len(fases), 9)
        self.assertEqual(fases, FASES_OBRIGATORIAS)

    def test_definir_vincula_segue_fluxo_codificador(self):
        """T-081/T-083: :Codificador :segueFluxo :fluxoCodificador."""
        codificador = self._ind("Codificador")
        self.assertIsNotNone(codificador, ":Codificador deveria existir")
        fluxos = [f.name for f in codificador.segueFluxo]
        self.assertIn("fluxoCodificador", fluxos)

    def test_definir_vincula_segue_fluxo_orquestrador(self):
        """T-081/T-083: :Orquestrador :segueFluxo :fluxoOrquestrador (9 fases)."""
        orquestrador = self._ind("Orquestrador")
        self.assertIsNotNone(orquestrador, ":Orquestrador deveria existir")
        fluxos = [f.name for f in orquestrador.segueFluxo]
        self.assertIn("fluxoOrquestrador", fluxos)
        fluxo = self._ind("fluxoOrquestrador")
        self.assertIsNotNone(fluxo)
        self.assertEqual(len(list(fluxo.temFaseSequente)), 9)

    def test_definir_fluxos_para_todas_as_personas(self):
        """T-081/T-083: toda persona do mapa tem um :FluxoDeExecucao via :segueFluxo."""
        from harness_loader import FLUXOS_POR_PERSONA  # noqa: E402

        for persona_nome in FLUXOS_POR_PERSONA:
            persona = self._ind(persona_nome)
            self.assertIsNotNone(
                persona, f":{persona_nome} deveria existir após definir_fluxos_execucao"
            )
            fluxos = [f.name for f in persona.segueFluxo]
            self.assertTrue(
                fluxos,
                f":{persona_nome} deveria seguir pelo menos um :FluxoDeExecucao via :segueFluxo",
            )

    def test_shacl_shapes_existem_na_ontologia_owlready2(self):
        """T-083: as SHACL shapes :PersonaSegueFluxoShape e :NoSkipFaseShape existem."""
        self.assertIsNotNone(
            self._ind("PersonaSegueFluxoShape"),
            ":PersonaSegueFluxoShape deveria existir",
        )
        self.assertIsNotNone(
            self._ind("NoSkipFaseShape"),
            ":NoSkipFaseShape deveria existir",
        )


if __name__ == "__main__":
    unittest.main()