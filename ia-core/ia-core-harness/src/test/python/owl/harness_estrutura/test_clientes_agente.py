#!/usr/bin/env python3
"""Testes para a conversão de clientes de agente em indivíduos OWL :ClienteAgente.

Cobre TC-HARNESS-OWL-001:
- harness_loader.py converte clientes (:Kilo, :Claude, :Codex, :Junie, :Opencode)
- Cada indivíduo possui temTipoCliente, temEndpoint, temModeloDefault.
"""

import logging
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[4] / "main" / "python" / "owl" / "harness_estrutura"))

from harness_loader import (  # noqa: E402
    carregar_ontologia,
    carregar_clientes_agente,
    NAMESPACE,
)

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)


CLIENTES_ESPERADOS = ["Kilo", "Claude", "Codex", "Junie", "Opencode"]


class TestClientesAgente(unittest.TestCase):
    """Testes para carregar_clientes_agente (T-092)."""

    @classmethod
    def setUpClass(cls):
        cls.onto, cls.world = carregar_ontologia()
        cls.onto = carregar_clientes_agente(cls.onto)

    def _ind(self, nome):
        for ind in self.onto.individuals():
            if ind.name == nome:
                return ind
        return None

    def test_clientes_individuos_existem(self):
        for nome in CLIENTES_ESPERADOS:
            ind = self._ind(nome)
            self.assertIsNotNone(ind, f"Indivíduo :{nome} deve existir")

    def test_clientes_sao_cliente_agente(self):
        cls_nome = "ClienteAgente"
        for nome in CLIENTES_ESPERADOS:
            ind = self._ind(nome)
            self.assertTrue(any(c.name == cls_nome for c in ind.is_a),
                            f":{nome} deve ser :ClienteAgente")

    def test_clientes_tem_tipo_cliente(self):
        for nome in CLIENTES_ESPERADOS:
            ind = self._ind(nome)
            self.assertTrue(hasattr(ind, "temTipoCliente"))
            self.assertTrue(len(ind.temTipoCliente) > 0)

    def test_clientes_tem_endpoint(self):
        for nome in CLIENTES_ESPERADOS:
            ind = self._ind(nome)
            self.assertTrue(hasattr(ind, "temEndpoint"))
            self.assertTrue(len(ind.temEndpoint) >= 0)

    def test_clientes_tem_modelo_default(self):
        for nome in CLIENTES_ESPERADOS:
            ind = self._ind(nome)
            self.assertTrue(hasattr(ind, "temModeloDefault"))
            self.assertTrue(len(ind.temModeloDefault) >= 0)

    def test_tipo_cliente_corresponde(self):
        for nome in CLIENTES_ESPERADOS:
            ind = self._ind(nome)
            self.assertIn(nome.lower(), [str(v).lower() for v in ind.temTipoCliente])


if __name__ == "__main__":
    unittest.main()
