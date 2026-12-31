#!/usr/bin/env python3
"""Testes para harness_traceability.py — rastreabilidade CDU/RN/TC ↔ task ↔ código/teste (T-052).

Cobre TC-HARNESS-OWL-003, UC-100 e RN-HARNESS-OWL-003:
- Consulta SPARQL retorna CDU, RN, TC, arquivo alterado e teste validador
- Rastreabilidade bidirecional (task→artefatos e artefatos→task)
- Task sem vínculos retorna vazio sem erro
- Formatação de termos SPARQL e skill conectada :SkillAIUP

Referências AIUP: UC-100, RN-HARNESS-OWL-003, TC-HARNESS-OWL-003.
"""

import logging
import sys
import unittest
from pathlib import Path

sys.path.insert(
    0, str(Path(__file__).resolve().parents[4] / "main" / "python" / "owl" / "harness_estrutura")
)

import harness_traceability as ht  # noqa: E402
import harness_loader as hl  # noqa: E402

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

NAMESPACE_URI = "http://ia-core.org/harness/estrutura#"


class TestRastreabilidadeSPARQL(unittest.TestCase):
    """Rastreabilidade bidirecional via SPARQL sobre a ontologia isolada."""

    @classmethod
    def setUpClass(cls):
        cls.onto, cls.world = hl.carregar_ontologia()
        ns = cls.onto.get_namespace(NAMESPACE_URI)

        cls.task = ns.Task("TaskTraceTest")
        cls.cdu = ns.ArtefatoAIUP("TraceTestCDU")
        cls.rn = ns.ArtefatoAIUP("TraceTestRN")
        cls.tc = ns.ArtefatoAIUP("TraceTestTC")
        cls.cfg = ns.Configuracao("TraceTestConfig")

        cls.task.referenciaCDU.append(cls.cdu)
        cls.task.referenciaRN.append(cls.rn)
        cls.task.referenciaTC.append(cls.tc)
        # alteraArquivo é owl:FunctionalProperty (um único valor)
        cls.task.alteraArquivo = cls.cfg
        cls.task.validaTC.append(cls.tc)
        cls.cfg.validaTC.append(cls.tc)

    def test_consulta_retorna_rastreabilidade_da_task(self):
        resultados = ht.consultar_rastreabilidade("TaskTraceTest", ontology=self.onto)
        self.assertGreater(len(resultados), 0)
        valores = [ht._formatar_valor(v) for v in resultados[0]]
        self.assertIn("TraceTestCDU", valores)
        self.assertIn("TraceTestRN", valores)
        self.assertIn("TraceTestTC", valores)
        self.assertIn("TraceTestConfig", valores)

    def test_rastreabilidade_bidirecional(self):
        # Task -> artefatos
        resultados = ht.consultar_rastreabilidade("TaskTraceTest", ontology=self.onto)
        tc_da_task = {ht._formatar_valor(r[2]) for r in resultados}
        self.assertIn("TraceTestTC", tc_da_task)
        # Artefatos -> tasks (consulta reversa via SPARQL no mesmo world)
        query = f"""
        PREFIX : <{ht.NAMESPACE}>
        SELECT ?task WHERE {{ ?task :referenciaTC :TraceTestTC . }}
        """
        tasks = {ht._formatar_valor(row[0]) for row in self.world.sparql(query)}
        self.assertIn("TaskTraceTest", tasks)

    def test_task_sem_vinculos_retorna_vazio(self):
        resultados = ht.consultar_rastreabilidade("TaskInexistenteTrace", ontology=self.onto)
        self.assertEqual(resultados, [])

    def test_formatar_valor(self):
        self.assertEqual(ht._formatar_valor(None), "")
        self.assertEqual(ht._formatar_valor(self.task), "TaskTraceTest")
        self.assertEqual(ht._formatar_valor("texto"), "texto")

    def test_skill_conectada_e_named_graph(self):
        self.assertEqual(ht.SKILL_CONECTADA, "SkillAIUP")
        self.assertEqual(ht.NAMED_GRAPH, "urn:ia-core:harness:estrutura")

    def test_ontologia_possui_propriedades_de_rastreabilidade(self):
        from rdflib import Graph

        graph = Graph()
        graph.parse(ht.ONTOLOGY_PATH, format="turtle")
        for prop in [
            "referenciaCDU",
            "referenciaRN",
            "referenciaTC",
            "alteraArquivo",
            "validaTC",
        ]:
            query = f"""
            PREFIX : <{NAMESPACE_URI}>
            PREFIX owl: <http://www.w3.org/2002/07/owl#>
            ASK {{ :{prop} a owl:ObjectProperty . }}
            """
            self.assertTrue(
                graph.query(query), f":{prop} deve ser owl:ObjectProperty na ontologia"
            )


if __name__ == "__main__":
    unittest.main()
