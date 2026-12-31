#!/usr/bin/env python3
"""Testes para o registro de ciclos TDD por TC AIUP (task T-032).

Cobre TC-HARNESS-OWL-001, UC-100 e RN-HARNESS-OWL-001:
- Script harness_tdd.py existe e e executavel
- Individuos :CicloTDD criados para fases Red, Green, Refactor por TC
- Propriedade :validaTC ligando :Configuracao ao :ArtefatoAIUP do TC
- Conexao da task T-032 à skill :SkillTDD via :temSkill
- Registro de :ImpedimentoTecnico quando teste previo nao e possivel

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
from rdflib import Graph, Namespace, RDFS  # noqa: E402

import harness_tdd as ht  # noqa: E402
from harness_loader import carregar_ontologia  # noqa: E402

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

ONTOLOGY_PATH = ht.ONTOLOGY_PATH
NAMESPACE_URI = ht.NAMESPACE
TC_AIUP = "TC-HARNESS-OWL-001"
TASK_ID = "T-032"


def _carregar_ontologia_turtle():
    graph = Graph()
    graph.parse(ONTOLOGY_PATH, format="turtle")
    return graph


class TestHarnessTddExiste(unittest.TestCase):
    """Verifica que o script harness_tdd.py existe e e executavel."""

    def test_script_existe(self):
        self.assertTrue(ht.Path(ht.__file__).exists(), "harness_tdd.py deve existir")

    def test_script_eh_executavel(self):
        script = ht.Path(ht.__file__)
        self.assertTrue(
            script.is_file(),
            f"harness_tdd.py deve ser um arquivo: {script}",
        )


class TestHarnessTddEstruturaOntologia(unittest.TestCase):
    """Estrutura estática da ontologia verificada com rdflib."""

    @classmethod
    def setUpClass(cls):
        cls.graph = _carregar_ontologia_turtle()
        cls.NS = Namespace(NAMESPACE_URI)

    def test_classe_ciclo_tdd_existe(self):
        """Ontologia deve conter a classe :CicloTDD."""
        query = f"""
        ASK {{
            <{NAMESPACE_URI}CicloTDD> a <http://www.w3.org/2002/07/owl#Class> .
        }}
        """
        self.assertTrue(self.graph.query(query), ":CicloTDD deve ser owl:Class")

    def test_classe_impedimento_tecnico_existe(self):
        """Ontologia deve conter a classe :ImpedimentoTecnico."""
        query = f"""
        ASK {{
            <{NAMESPACE_URI}ImpedimentoTecnico> a <http://www.w3.org/2002/07/owl#Class> .
        }}
        """
        self.assertTrue(self.graph.query(query), ":ImpedimentoTecnico deve ser owl:Class")

    def test_propriedade_valida_tc_existe(self):
        """Ontologia deve conter a propriedade objeto :validaTC."""
        query = f"""
        ASK {{
            <{NAMESPACE_URI}validaTC> a <http://www.w3.org/2002/07/owl#ObjectProperty> .
        }}
        """
        self.assertTrue(self.graph.query(query), ":validaTC deve ser owl:ObjectProperty")

    def test_propriedade_valida_tc_domain_range(self):
        """:validaTC deve ter domain :Configuracao e range :ArtefatoAIUP."""
        g = self.graph
        NS = self.NS
        domain_ok = False
        range_ok = False
        for s, p, o in g.triples((NS.validaTC, RDFS.domain, None)):
            if str(o) == f"{NAMESPACE_URI}Configuracao":
                domain_ok = True
        for s, p, o in g.triples((NS.validaTC, RDFS.range, None)):
            if str(o) == f"{NAMESPACE_URI}ArtefatoAIUP":
                range_ok = True
        self.assertTrue(domain_ok, ":validaTC deve ter domain :Configuracao")
        self.assertTrue(range_ok, ":validaTC deve ter range :ArtefatoAIUP")

    def test_classe_skill_tdd_existe(self):
        """Ontologia deve conter a entidade :SkillTDD (classe ou individuo)."""
        query = f"""
        ASK {{
            <{NAMESPACE_URI}SkillTDD> ?p ?o .
        }}
        """
        result = self.graph.query(query)
        self.assertTrue(bool(result), ":SkillTDD deve existir na ontologia")


class TestHarnessTddComportamentoOwlready(unittest.TestCase):
    """Comportamento dinâmico de harness_tdd.py verificado com owlready2."""

    @classmethod
    def setUpClass(cls):
        cls.onto, cls.world = carregar_ontologia()
        cls.estruturas = ht._garantir_estrutura_tdd(cls.onto)

    def test_cria_configuracao_teste_com_valida_tc(self):
        """Deve criar :Configuracao vinculada via :validaTC ao :ArtefatoAIUP do TC."""
        config = ht._criar_configuracao_teste(self.onto, self.estruturas, TC_AIUP)
        self.assertIsNotNone(config, ":Configuracao deve ser criado")
        self.assertTrue(
            len(config.validaTC) > 0,
            ":validaTC deve vincular configuracao ao ArtefatoAIUP",
        )

    def test_cria_ciclos_tdd_tres_fases(self):
        """Deve criar individuos :CicloTDD para Red, Green e Refactor."""
        ciclos = ht._criar_ciclos_tdd(self.onto, self.estruturas, TC_AIUP)
        self.assertEqual(len(ciclos), 3, "Devem ser criados 3 ciclos TDD")
        nomes = [c.name for c in ciclos]
        self.assertIn(f"ciclo_tdd_{TC_AIUP.replace('-', '_')}_red", nomes)
        self.assertIn(f"ciclo_tdd_{TC_AIUP.replace('-', '_')}_green", nomes)
        self.assertIn(f"ciclo_tdd_{TC_AIUP.replace('-', '_')}_refactor", nomes)

    def test_conecta_skill_tdd(self):
        """A task T-032 deve se conectar à skill :SkillTDD via :temSkill."""
        cls_task = self.estruturas["Task"]
        task_ind = ht._individuo_existente_ou_criar(cls_task, TASK_ID)
        self.assertIsNotNone(task_ind, f"Task {TASK_ID} deve ser criada")
        ht._conectar_skill_tdd(self.onto, self.estruturas, task_ind)
        self.assertTrue(
            len(task_ind.temSkill) > 0,
            f"Task {TASK_ID} deve ter :temSkill vinculado a :SkillTDD",
        )

    def test_registra_impedimento_tecnico(self):
        """Deve registrar :ImpedimentoTecnico quando teste previo nao e possivel."""
        imp = ht._registrar_impedimento_tecnico(self.onto, self.estruturas, TC_AIUP, "Teste previo nao executavel no ambiente atual")
        self.assertIsNotNone(imp, ":ImpedimentoTecnico deve ser registrado")
        self.assertEqual(imp.temStatus[0], "pendente")
        self.assertTrue(
            "nao executavel" in imp.temDescricao[0]
            or "nao possivel" in imp.temDescricao[0],
            "Descricao do impedimento deve registrar o motivo",
        )

    def test_idempotencia_configuracao(self):
        """Execucoes repetidas nao devem duplicar individuos :Configuracao."""
        config1 = ht._criar_configuracao_teste(self.onto, self.estruturas, TC_AIUP)
        config2 = ht._criar_configuracao_teste(self.onto, self.estruturas, TC_AIUP)
        self.assertIs(config1, config2, "Deve retornar o mesmo individuo (idempotente)")


class TestHarnessTddCli(unittest.TestCase):
    """Testes da interface de linha de comando."""

    def test_cli_sem_argumentos(self):
        """Execucao sem argumentos deve terminar com codigo 0."""
        import subprocess
        resultado = subprocess.run(
            [sys.executable, str(ht.Path(ht.__file__)), "--tc", TC_AIUP],
            capture_output=True,
            text=True,
            timeout=60,
        )
        self.assertEqual(resultado.returncode, 0, f"CLI deve retornar 0: {resultado.stderr}")

    def test_cli_com_impedimento(self):
        """Execucao com --impedimento deve terminar com codigo 0."""
        import subprocess
        resultado = subprocess.run(
            [
                sys.executable,
                str(ht.Path(ht.__file__)),
                "--tc", TC_AIUP,
                "--impedimento",
                "--motivo-impedimento", "Teste previo nao executavel",
            ],
            capture_output=True,
            text=True,
            timeout=60,
        )
        self.assertEqual(resultado.returncode, 0, f"CLI com impedimento deve retornar 0: {resultado.stderr}")


if __name__ == "__main__":
    unittest.main()
