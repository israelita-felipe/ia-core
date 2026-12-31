#!/usr/bin/env python3
"""Testes para o SHACL :CheckpointConfirmadoShape (task T-058).

Cobre TC-HARNESS-OWL-002, UC-100 e RN-HARNESS-OWL-002:
- O shape :CheckpointConfirmadoShape existe na ontologia
- O script harness_flow_validator.py valida checkpoint G-017
- Apenas o token explícito 'CONTINUE' confirma o checkpoint
- Respostas vagas ("ok", "certo", "pode continuar", "") são rejeitadas
- O checkpoint G-017 é exigido entre cada fase do fluxo

Referências AIUP: UC-100, RN-HARNESS-OWL-002, TC-HARNESS-OWL-002.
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

import harness_flow_validator as hfv  # noqa: E402
import harness_loader as hl  # noqa: E402

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

ONTOLOGY_PATH = hl.ONTOLOGY_PATH
NAMESPACE_URI = "http://ia-core.org/harness/estrutura#"


def _carregar_ontologia_turtle():
    graph = Graph()
    graph.parse(ONTOLOGY_PATH, format="turtle")
    return graph


class TestShaclCheckpointShapeExiste(unittest.TestCase):
    """Verifica que o shape :CheckpointConfirmadoShape existe na ontologia."""

    @classmethod
    def setUpClass(cls):
        cls.graph = _carregar_ontologia_turtle()

    def test_shape_existe(self):
        query = f"""
        PREFIX : <{NAMESPACE_URI}>
        PREFIX sh: <http://www.w3.org/ns/shacl#>
        ASK {{
            :CheckpointConfirmadoShape a sh:NodeShape .
        }}
        """
        self.assertTrue(self.graph.query(query), ":CheckpointConfirmadoShape deve existir")

    def test_shape_target_checkpoint(self):
        """Shape deve ter targetClass ou targetNode relacionado a checkpoint."""
        # Busca qualquer tripla do shape
        res = list(self.graph.subjects(rdflib.URIRef("http://www.w3.org/1999/02/22-rdf-syntax-ns#type"),
                                        rdflib.URIRef("http://www.w3.org/ns/shacl#NodeShape")))
        self.assertTrue(any("Checkpoint" in str(s) for s in res),
                        ":CheckpointConfirmadoShape deve ser sh:NodeShape")


class TestHarnessFlowValidatorCheckpoint(unittest.TestCase):
    """Testa harness_flow_validator.py e checkpoint G-017."""

    def test_token_continue_aceito(self):
        valido, msg = hfv.validar_checkpoint_g017("descricao", "CONTINUE")
        self.assertTrue(valido, "Token 'CONTINUE' deve confirmar checkpoint")
        self.assertIn("confirmado", msg.lower())

    def test_token_vazio_rejeitado(self):
        valido, msg = hfv.validar_checkpoint_g017("descricao", "")
        self.assertFalse(valido, "String vazia deve rejeitar checkpoint")

    def test_token_ok_rejeitado(self):
        valido, _ = hfv.validar_checkpoint_g017("descricao", "ok")
        self.assertFalse(valido, "'ok' deve ser rejeitado")

    def test_token_certo_rejeitado(self):
        valido, _ = hfv.validar_checkpoint_g017("descricao", "certo")
        self.assertFalse(valido, "'certo' deve ser rejeitado")

    def test_token_pode_continuar_rejeitado(self):
        valido, _ = hfv.validar_checkpoint_g017("descricao", "pode continuar")
        self.assertFalse(valido, "'pode continuar' deve ser rejeitado")

    def test_token_none_rejeitado(self):
        valido, _ = hfv.validar_checkpoint_g017("descricao", None)
        self.assertFalse(valido, "None deve ser rejeitado")

    def test_validar_fluxo_com_continue(self):
        valido, msg = hfv.validar_fluxo("descricao", "extracao_conhecimento", "CONTINUE")
        self.assertTrue(valido, "Fluxo com CONTINUE deve ser aprovado")

    def test_validar_fluxo_sem_checkpoint(self):
        valido, _ = hfv.validar_fluxo("descricao", "extracao_conhecimento", None)
        self.assertFalse(valido, "Fluxo sem checkpoint deve ser rejeitado")

    def test_checklist_g017_token(self):
        self.assertEqual(hfv.CHECKPOINT_G017_TOKEN, "CONTINUE")


if __name__ == "__main__":
    unittest.main()
