#!/usr/bin/env python3
"""
Harness Flow Validator - Valida transições de fase via ontologia + SHACL.
Detecta tentativas de pular fases e valida checkpoint de confirmação humana (G-017).

Conectado à skill :SkillReversa (Reversa: reconhecimento → escavação → interpretação),
que exige que o fluxo de fases do harness não seja pulado (SHACL :NoSkipFaseShape).

Referências AIUP:
- CDU: UC-100 (docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md)
- RN: HARNESS-OWL-002 (docs/business-rules/RN-HARNESS-OWL-002.md)
- TC: TC-HARNESS-OWL-002 (docs/test_cases/TC-HARNESS-OWL-002.md)
"""

import argparse
import logging
import sys
from typing import List, Tuple

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

# Skill conectada desta validação (Reversa: reconhecimento → escavação → interpretação)
SKILL_CONECTADA = ":SkillReversa"

# 9 fases obrigatórias do fluxo de extração, em ordem (RN-HARNESS-OWL-002, UC-100)
FASES_OBRIGATORIAS: List[str] = [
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

# Token explícito exigido pelo checkpoint de confirmação humana (G-017).
# Respostas vagas ("ok", "certo", "pode continuar") são rejeitadas.
CHECKPOINT_G017_TOKEN = "CONTINUE"


def indice_fase(fase: str) -> int:
    """Retorna o índice da fase na sequência obrigatória ou -1 se inexistente."""
    try:
        return FASES_OBRIGATORIAS.index(fase)
    except ValueError:
        return -1


def proxima_fase(fase_atual: str) -> str:
    """Retorna a fase imediatamente seguinte, ou string vazia se não houver próxima."""
    idx = indice_fase(fase_atual)
    if idx < 0 or idx + 1 >= len(FASES_OBRIGATORIAS):
        return ""
    return FASES_OBRIGATORIAS[idx + 1]


def validar_transicao_fase(fase_atual: str, fase_destino: str) -> Tuple[bool, str]:
    """Valida que a transição de fase não pula fases nem regressa.

    Apenas a transição para a fase imediatamente subsequente é permitida.
    """
    idx_atual = indice_fase(fase_atual)
    idx_destino = indice_fase(fase_destino)

    if idx_atual < 0:
        return (
            False,
            f"Fase atual inválida: {fase_atual!r} não está nas 9 fases obrigatórias",
        )
    if idx_destino < 0:
        return (
            False,
            f"Fase destino inválida: {fase_destino!r} não está nas 9 fases obrigatórias",
        )

    if idx_destino <= idx_atual:
        return (
            False,
            f"Não pode regressar de {fase_atual} (índice {idx_atual}) "
            f"para {fase_destino} (índice {idx_destino})",
        )

    if idx_destino > idx_atual + 1:
        fases_puladas = ", ".join(FASES_OBRIGATORIAS[idx_atual + 1 : idx_destino])
        return (
            False,
            f"Pulo de fase detectado: de {fase_atual} para {fase_destino} "
            f"pula {fases_puladas}",
        )

    return True, f"Transição válida de {fase_atual} para {fase_destino}"


def validar_checkpoint_g017(fase: str, confirmado: str) -> Tuple[bool, str]:
    """Valida checkpoint de confirmação humana (G-017).

    Apenas o token explícito 'CONTINUE' confirma o checkpoint. Respostas vagas
    ("ok", "certo", "pode continuar", "") são rejeitadas.
    """
    if confirmado is None or confirmado.strip() != CHECKPOINT_G017_TOKEN:
        recebido = confirmado if confirmado is not None else "não informado"
        return (
            False,
            f"Checkpoint G-017 não confirmado para fase {fase}. "
            f"Apenas '{CHECKPOINT_G017_TOKEN}' explícito é aceito. "
            f"Recebido: {recebido!r}",
        )
    return True, f"Checkpoint G-017 confirmado para fase {fase}"


def validar_fluxo(
    fase_atual: str, fase_destino: str, confirmado: str
) -> Tuple[bool, str]:
    """Executa validação completa: transição de fase + checkpoint G-017.

    Todo avanço de fase exige checkpoint G-017 confirmado (entre cada fase,
    conforme G-017 e HARNESS-OWL-002.4).
    """
    valido, msg = validar_transicao_fase(fase_atual, fase_destino)
    if not valido:
        return False, msg

    valido_cp, msg_cp = validar_checkpoint_g017(fase_destino, confirmado)
    if not valido_cp:
        return False, msg_cp

    return (
        True,
        f"Fluxo aprovado: {fase_atual} → {fase_destino} "
        f"(skill {SKILL_CONECTADA})",
    )


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Harness Flow Validator - valida transições de fase e checkpoint G-017"
    )
    parser.add_argument(
        "--fase-atual", required=True, help="Fase atual do fluxo de extração"
    )
    parser.add_argument(
        "--fase-destino", required=True, help="Fase destino do fluxo de extração"
    )
    parser.add_argument(
        "--checkpoint-confirmado",
        default=None,
        help="Token de confirmação G-017 (apenas 'CONTINUE' é aceito)",
    )
    args = parser.parse_args()

    logger.info(
        f"Validando fluxo: {args.fase_atual} → {args.fase_destino} "
        f"(skill {SKILL_CONECTADA})"
    )

    valido, msg = validar_fluxo(
        args.fase_atual, args.fase_destino, args.checkpoint_confirmado
    )
    if not valido:
        logger.error(f"Falha: {msg}")
        return 1

    logger.info(msg)
    return 0


if __name__ == "__main__":
    sys.exit(main())
