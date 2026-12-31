#!/usr/bin/env python3
"""Testes para harness_flow_validator.py — transições de fase e checkpoint G-017 (T-051).

Cobre TC-HARNESS-OWL-002, UC-100 e RN-HARNESS-OWL-002:
- Transições de fase permitidas apenas para a fase imediatamente seguinte
- Tentativa de pular fases é rejeitada
- Regressão de fase é rejeitada
- Checkpoint G-017 exige o token explícito 'CONTINUE'
- Fluxo completo (transição + checkpoint) é validado

Referências AIUP: UC-100, RN-HARNESS-OWL-002, TC-HARNESS-OWL-002.
"""

import logging
import sys
import unittest
from pathlib import Path
from unittest import mock

sys.path.insert(
    0, str(Path(__file__).resolve().parents[4] / "main" / "python" / "owl" / "harness_estrutura")
)

import harness_flow_validator as hfv  # noqa: E402

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

FASES_ESPERADAS = [
    "descricao",
    "extracao_conhecimento",
    "validacao_confianca",
    "especificar_aup",
    "gerar_openspec",
    "implementar",
    "code_review",
    "sincronizar_rastreabilidade",
    "aprovado",
]


class TestTransicoesFase(unittest.TestCase):
    """Transições de fase: sequência obrigatória, sem pular nem regredir."""

    def test_nove_fases_obrigatorias_em_ordem(self):
        self.assertEqual(hfv.FASES_OBRIGATORIAS, FASES_ESPERADAS)
        self.assertEqual(len(hfv.FASES_OBRIGATORIAS), 9)

    def test_transicoes_sequenciais_validas(self):
        for atual, destino in zip(FASES_ESPERADAS, FASES_ESPERADAS[1:]):
            valido, msg = hfv.validar_transicao_fase(atual, destino)
            self.assertTrue(valido, f"{atual} → {destino} deveria ser válida: {msg}")
            self.assertIn("válida", msg.lower())

    def test_pular_fase_e_rejeitado(self):
        valido, msg = hfv.validar_transicao_fase("descricao", "validacao_confianca")
        self.assertFalse(valido, "Pular extracao_conhecimento deve ser rejeitado")
        self.assertIn("Pulo de fase", msg)
        self.assertIn("extracao_conhecimento", msg)

    def test_pular_varias_fases_e_rejeitado(self):
        valido, msg = hfv.validar_transicao_fase("descricao", "aprovado")
        self.assertFalse(valido)
        self.assertIn("Pulo de fase", msg)

    def test_regressao_de_fase_e_rejeitada(self):
        valido, msg = hfv.validar_transicao_fase("implementar", "gerar_openspec")
        self.assertFalse(valido)
        self.assertIn("Não pode regressar", msg)

    def test_mesma_fase_e_rejeitada(self):
        valido, msg = hfv.validar_transicao_fase("implementar", "implementar")
        self.assertFalse(valido)
        self.assertIn("Não pode regressar", msg)

    def test_fase_atual_invalida_rejeitada(self):
        valido, msg = hfv.validar_transicao_fase("inexistente", "descricao")
        self.assertFalse(valido)
        self.assertIn("Fase atual inválida", msg)

    def test_fase_destino_invalida_rejeitada(self):
        valido, msg = hfv.validar_transicao_fase("descricao", "inexistente")
        self.assertFalse(valido)
        self.assertIn("Fase destino inválida", msg)

    def test_proxima_fase(self):
        self.assertEqual(hfv.proxima_fase("descricao"), "extracao_conhecimento")
        self.assertEqual(hfv.proxima_fase("sincronizar_rastreabilidade"), "aprovado")
        self.assertEqual(hfv.proxima_fase("aprovado"), "")
        self.assertEqual(hfv.proxima_fase("inexistente"), "")

    def test_indice_fase(self):
        for indice, fase in enumerate(FASES_ESPERADAS):
            self.assertEqual(hfv.indice_fase(fase), indice)
        self.assertEqual(hfv.indice_fase("inexistente"), -1)


class TestCheckpointG017(unittest.TestCase):
    """Checkpoint de confirmação humana G-017."""

    def test_token_continue_confirma(self):
        valido, msg = hfv.validar_checkpoint_g017("implementar", "CONTINUE")
        self.assertTrue(valido)
        self.assertIn("confirmado", msg.lower())

    def test_token_continue_com_espacos_confirma(self):
        valido, _ = hfv.validar_checkpoint_g017("implementar", " CONTINUE ")
        self.assertTrue(valido)

    def test_respostas_vagas_rejeitadas(self):
        for resposta in ["", "ok", "certo", "pode continuar", "sim", None]:
            with self.subTest(resposta=resposta):
                valido, _ = hfv.validar_checkpoint_g017("implementar", resposta)
                self.assertFalse(valido)

    def test_validar_fluxo_exige_transicao_e_checkpoint(self):
        valido, msg = hfv.validar_fluxo(
            "descricao", "extracao_conhecimento", "CONTINUE"
        )
        self.assertTrue(valido)
        self.assertIn("Fluxo aprovado", msg)

    def test_validar_fluxo_rejeita_sem_checkpoint(self):
        valido, msg = hfv.validar_fluxo("descricao", "extracao_conhecimento", None)
        self.assertFalse(valido)
        self.assertIn("Checkpoint G-017", msg)

    def test_validar_fluxo_rejeita_pulo_antes_do_checkpoint(self):
        valido, msg = hfv.validar_fluxo("descricao", "implementar", "CONTINUE")
        self.assertFalse(valido)
        self.assertIn("Pulo de fase", msg)

    def test_main_cli_retorno(self):
        with mock.patch.object(
            sys,
            "argv",
            [
                "harness_flow_validator.py",
                "--fase-atual",
                "descricao",
                "--fase-destino",
                "extracao_conhecimento",
                "--checkpoint-confirmado",
                "CONTINUE",
            ],
        ):
            self.assertEqual(hfv.main(), 0)

        with mock.patch.object(
            sys,
            "argv",
            [
                "harness_flow_validator.py",
                "--fase-atual",
                "descricao",
                "--fase-destino",
                "implementar",
                "--checkpoint-confirmado",
                "CONTINUE",
            ],
        ):
            self.assertEqual(hfv.main(), 1)

    def test_skill_conectada(self):
        self.assertEqual(hfv.SKILL_CONECTADA, ":SkillReversa")


if __name__ == "__main__":
    unittest.main()
