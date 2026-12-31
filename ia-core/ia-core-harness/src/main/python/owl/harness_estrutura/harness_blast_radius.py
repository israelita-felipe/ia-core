#!/usr/bin/env python3
"""
Harness Blast Radius - Classifica mudança como HARD/SOFT/AUTO e registra na ontologia.

Reutiliza os padrões do ``scripts/blast_radius.py`` existente e grava o
resultado em ``state.json.change_tracking.<change>.blast_radius_gates``,
conforme o Gate 7 (Blast Radius Gates) da metodologia de codificaçăo.

Refer├¬ncias AIUP:
- UC-100: docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md
- RN-HARNESS-OWL-001: docs/business-rules/RN-HARNESS-OWL-001.md
- TC-HARNESS-OWL-001: docs/test_cases/TC-HARNESS-OWL-001.md

Skill conectada: :SkillAlethe (delegaçăo de tarefas via Alethe).
"""

from __future__ import annotations

import argparse
import importlib.machinery
import importlib.util
import json
import logging
import os
import re
import sys
import tempfile
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

# Diretório raiz do repositório (4 níveis acima deste arquivo):
# .../ia-core-harness/src/main/python/owl/harness_estrutura/harness_blast_radius.py
PROJECT_ROOT = Path(__file__).resolve().parents[5]
STATE_PATH = PROJECT_ROOT / "state.json"
SCRIPTS_DIR = PROJECT_ROOT / "scripts"
EXISTING_BLAST_RADIUS = SCRIPTS_DIR / "blast_radius.py"

# Padrões determinísticos de classificação HARD (Gate 7).
# Qualquer correspondęncia em um arquivo modificado classifica a mudança como HARD.
# Fonte: scripts/blast_radius.py (ROOT_INVARIANT_PATTERNS, SECURITY_AUTH_PATTERNS,
# BREAKING_CONTRACT_PATTERNS), reduzido aos padrões exigidos pela task T-020.
HARD_PATTERNS = [
    r"state\.json",
    r"coding-methodology-governance\.md",
    r"HARNESS\.md",
    r"validate_change_readiness\.py",
    r"update_change_task\.py",
    r"BaseEntity",
    r"TSID",
    r"HasVersion",
    r"JWT",
    r"AuthenticationDetails",
    r"SecurityUtils",
    r"LoginView",
    r"Logout",
    r"@RequestMapping",
    r"@Entity",
]

# Padrões que indicam mudança aditiva (SOFT): novos componentes/arquivos sem
# tocar invariantes de raiz ou contratos públicos. Avaliados apenas quando não
# há gatilhos HARD.
SOFT_PATTERNS = [
    r"(?i)novo|nova",
    r"(?i)\bnew\b",
    r"(?i)\badd\b",
    r"(?i)\bcreate\b",
    r"(?i)adicion",
    r"(?i)optional.*field",
    r"(?i)@Schema.*defaultValue",
]

CONFIDENCE_HARD = 0.95
CONFIDENCE_SOFT = 0.85
CONFIDENCE_AUTO = 0.70


def now_iso() -> str:
    """Retorna timestamp UTC em ISO 8601 com sufixo Z."""
    return datetime.now(timezone.utc).isoformat(timespec="seconds").replace("+00:00", "Z")


def _compile_hard_patterns() -> list[tuple[str, "re.Pattern[str]"]]:
    return [(p, re.compile(p, re.IGNORECASE)) for p in HARD_PATTERNS]


def classificar_blast_radius(arquivos_modificados: list[str]) -> tuple[str, list[str]]:
    """Classifica mudança com base em padrões textuais (HARD_PATTERNS).

    Regras determinísticas (prioridade HARD > SOFT > AUTO):
    - HARD: qualquer arquivo modificado corresponde a um HARD_PATTERN.
    - SOFT: mudança aditiva (novos componentes/arquivos) sem gatilhos HARD.
    - AUTO: refatoraçăo interna, testes, documentaçăo, formataçăo.

    Retorna tupla (classificacao, reasons).
    """
    reasons: list[str] = []

    if not arquivos_modificados:
        return "AUTO", ["Nenhum arquivo modificado informado"]

    compiled = _compile_hard_patterns()

    for arquivo in arquivos_modificados:
        for pattern, regex in compiled:
            if regex.search(arquivo):
                reasons.append(f"Match HARD: {pattern} em {arquivo}")

    if reasons:
        return "HARD", reasons

    # Verificar se é mudança aditiva (SOFT)
    soft_reasons: list[str] = []
    for arquivo in arquivos_modificados:
        for pattern in SOFT_PATTERNS:
            if re.search(pattern, arquivo, re.IGNORECASE):
                soft_reasons.append(f"Match SOFT: {pattern} em {arquivo}")

    if soft_reasons:
        return "SOFT", soft_reasons

    return "AUTO", ["Apenas refatoraçăo interna / testes / documentaçăo"]


def _load_existing_engine() -> Any:
    """Tenta importar o engine existente em scripts/blast_radius.py.

    A integraçăo é năo bloqueante: se o módulo năo estiver disponível, a
    classificaçăo local (HARD_PATTERNS) permanece como autoridade.
    """
    if not EXISTING_BLAST_RADIUS.exists():
        logger.debug("scripts/blast_radius.py năo encontrado; integraçăo ignorada")
        return None
    spec = importlib.util.spec_from_file_location("blast_radius_existing", EXISTING_BLAST_RADIUS)
    if spec is None:
        return None
    module = importlib.util.module_from_spec(spec)
    # Registra em sys.modules para que decoradores (ex.: @dataclass) do
    # módulo alvo consigam resolver sys.modules[cls.__module__].
    sys.modules["blast_radius_existing"] = module
    try:
        if spec.loader is not None:
            spec.loader.exec_module(module)
        else:
            # Fallback para .py sem loader padrăo
            loader = importlib.machinery.SourceFileLoader(
                "blast_radius_existing", str(EXISTING_BLAST_RADIUS)
            )
            loader.exec_module(module)
    except Exception as exc:  # pragma: no cover - integraçăo defensiva
        logger.warning("Năo foi possível importar scripts/blast_radius.py: %s", exc)
        sys.modules.pop("blast_radius_existing", None)
        return None
    return module


def _cross_check_existing_engine(
    module: Any, arquivos_modificados: list[str]
) -> str | None:
    """Executa o engine existente como cruzamento (năo substitui o resultado local)."""
    try:
        analysis = {
            "proposal": " ".join(arquivos_modificados),
            "design": " ".join(arquivos_modificados),
            "specs": {},
        }
        root = PROJECT_ROOT
        result = module.classify_blast_radius(analysis, root=root)
        return result.classification
    except Exception as exc:  # pragma: no cover - cruzamento defensivo
        logger.debug("Cruzamento com scripts/blast_radius.py indisponível: %s", exc)
        return None


def registrar_ontologia(
    change_name: str,
    classificacao: str,
    reasons: list[str],
    arquivos_modificados: list[str] | None = None,
) -> dict[str, Any]:
    """Registra classificação de blast radius em state.json.

    Atualiza ``state.json.change_tracking.<change>.blast_radius_gates`` com
    classificaçăo, motivos, componentes afetados, confiança, timestamp e
    responsável pela classificaçăo.

    Retorna o dicionário gravado.
    """
    if not STATE_PATH.exists():
        raise FileNotFoundError(f"state.json năo encontrado: {STATE_PATH}")

    state = json.loads(STATE_PATH.read_text(encoding="utf-8"))
    tracking = state.setdefault("change_tracking", {})
    changes = tracking.setdefault("changes", {})

    # Usa a change ativa se o nome informado năo estiver registrado.
    if change_name not in changes:
        active = tracking.get("active_change")
        if active and active in changes:
            change_name = active
        else:
            changes.setdefault(change_name, {"tasks": {}})

    change_record = changes[change_name]
    if not isinstance(change_record, dict):
        change_record = {}
        changes[change_name] = change_record

    affected_files = arquivos_modificados or []
    affected_components = list(affected_files)

    gate = {
        "classification": classificacao,
        "reasons": reasons,
        "affected_components": affected_components,
        "affected_files": affected_files,
        "confidence": {
            "HARD": CONFIDENCE_HARD,
            "SOFT": CONFIDENCE_SOFT,
            "AUTO": CONFIDENCE_AUTO,
        }.get(classificacao, CONFIDENCE_AUTO),
        "classified_at": now_iso(),
        "classified_by": "harness_blast_radius.py",
        "updated_at": now_iso(),
    }

    change_record["blast_radius_gates"] = gate
    tracking["active_change"] = change_name
    tracking["updated_at"] = now_iso()

    _atomic_write_state(state)
    logger.info(
        "Blast radius %s registrado para %s (reasons=%d)",
        classificacao,
        change_name,
        len(reasons),
    )
    return gate


def _atomic_write_state(state: dict[str, Any]) -> None:
    """Escreve state.json de forma atômica (sem corromper em caso de falha)."""
    STATE_PATH.parent.mkdir(parents=True, exist_ok=True)
    text = json.dumps(state, ensure_ascii=False, indent=2) + "\n"
    fd, tmp_name = tempfile.mkstemp(dir=str(STATE_PATH.parent), prefix=".state_tmp_")
    try:
        with os.fdopen(fd, "w", encoding="utf-8") as tmp:
            tmp.write(text)
            tmp.flush()
            os.fsync(tmp.fileno())
        os.replace(tmp_name, STATE_PATH)
    except BaseException:
        try:
            os.unlink(tmp_name)
        except OSError:
            pass
        raise


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(
        description="Classifica blast radius de uma mudança e registra na ontologia (state.json)."
    )
    parser.add_argument(
        "change_dir",
        help="Diretório da change OpenSpec (ex.: openspec/changes/ia-core-ontology-harness-estrutura)",
    )
    parser.add_argument(
        "--arquivos",
        nargs="*",
        default=[],
        help="Arquivos modificados para classificar",
    )
    parser.add_argument(
        "--change",
        default=None,
        help="Nome da change para registrar (padrão: change ativa em state.json)",
    )
    parser.add_argument(
        "--json",
        action="store_true",
        help="Saída em JSON",
    )
    args = parser.parse_args(argv)

    change_dir = Path(args.change_dir).resolve()
    if not change_dir.exists():
        print(f"[ERRO] Change directory năo encontrado: {change_dir}", file=sys.stderr)
        return 1

    arquivos = list(args.arquivos)
    classificacao, reasons = classificar_blast_radius(arquivos)

    # Integraçăo com scripts/blast_radius.py existente (cruzamento defensivo).
    engine = _load_existing_engine()
    cross = None
    if engine is not None:
        cross = _cross_check_existing_engine(engine, arquivos)
        logger.info(
            "Integraçăo scripts/blast_radius.py: classificaçăo cruzada=%s",
            cross,
        )

    change_name = args.change or change_dir.name

    registrar_ontologia(
        change_name=change_name,
        classificacao=classificacao,
        reasons=reasons,
        arquivos_modificados=arquivos,
    )

    if args.json:
        print(
            json.dumps(
                {
                    "change": change_name,
                    "classification": classificacao,
                    "confidence": {
                        "HARD": CONFIDENCE_HARD,
                        "SOFT": CONFIDENCE_SOFT,
                        "AUTO": CONFIDENCE_AUTO,
                    }.get(classificacao, CONFIDENCE_AUTO),
                    "reasons": reasons,
                    "cross_check_existing_engine": cross,
                    "arquivos": arquivos,
                    "registered_at": now_iso(),
                },
                ensure_ascii=False,
                indent=2,
            )
        )
    else:
        print(f"Classificação: {classificacao}")
        print(f"Change: {change_name}")
        print(f"Confiança: { {'HARD': CONFIDENCE_HARD, 'SOFT': CONFIDENCE_SOFT, 'AUTO': CONFIDENCE_AUTO}.get(classificacao, CONFIDENCE_AUTO):.0%}")
        print("Motivos:")
        for r in reasons:
            print(f"  - {r}")
        if cross:
            print(f"Cruzamento scripts/blast_radius.py: {cross}")

    return 0


if __name__ == "__main__":
    sys.exit(main())
