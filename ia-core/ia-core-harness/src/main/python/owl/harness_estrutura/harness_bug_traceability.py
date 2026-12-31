#!/usr/bin/env python3
"""
harness_bug_traceability.py

Traceabilidade causal de bugs (G-007): SPEC ↔ CODE ↔ TEST ↔ BUG.

Cada defeito é registrado em rastreabilidade/bugs/<BUG-ID>.md com YAML front
matter rastreável contendo specId, codePath, testPath e bugId. O visual fix
plan deve ser aprovado antes da mudança (aprovar-fix-plan) e um lock DONE.md
é criado ao fechar o defeito (fechar). Os indivíduos :Bug e :FixPlan são
criados/vinculados na ontologia OWL 2 DL (owlready2 + OpenLlet) quando
disponível.

Comandos:
  registrar        --bug-id --spec-id --code-path --test-path [--descricao] [--severidade]
  aprovar-fix-plan --bug-id --fix-plan-path [--aprovador]
  fechar           --bug-id [--done-md-path]
  consultar        [--bug-id]
  conectar-ontologia --bug-id --spec-id --code-path --test-path [--fix-plan-aprovado]
"""

from __future__ import annotations

import argparse
import logging
import re
import sys
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

import yaml

try:
    from owlready2 import default_world, get_ontology, sync_reasoner

    OWLREADY2_AVAILABLE = True
except ImportError:  # pragma: no cover - depende do ambiente
    OWLREADY2_AVAILABLE = False

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

# ---------------------------------------------------------------------------
# Caminhos canônicos
# ---------------------------------------------------------------------------
ROOT = Path.cwd()
BUGS_DIR = ROOT / "rastreabilidade" / "bugs"
DONE_DIR = ROOT / "rastreabilidade" / "done"
ONTOLOGY_PATH = (
    ROOT / "ia-core-service" / "src" / "main" / "resources" / "ontology" / "harness-estrutura.owl"
)
ONTOL_URI = "http://ia-core.org/harness/estrutura#"

# ---------------------------------------------------------------------------
# YAML front matter
# ---------------------------------------------------------------------------
FRONT_MATTER_RE = re.compile(r"---\s*\n(.*?)\n---\s*\n", re.DOTALL)

REQUIRED_FIELDS = ("specId", "codePath", "testPath", "bugId")


def now() -> str:
    """Timestamp ISO 8601 UTC."""
    return datetime.now(timezone.utc).isoformat(timespec="seconds").replace("+00:00", "Z")


def parse_front_matter(text: str) -> dict[str, Any]:
    """Extrai o YAML front matter de um arquivo de bug."""
    match = FRONT_MATTER_RE.match(text)
    if not match:
        return {}
    loaded = yaml.safe_load(match.group(1))
    return loaded if isinstance(loaded, dict) else {}


def validate_front_matter(fm: dict[str, Any]) -> list[str]:
    """Valida que os campos obrigatórios do front matter estão presentes."""
    erros: list[str] = []
    for field in REQUIRED_FIELDS:
        if field not in fm or not str(fm[field]).strip():
            erros.append(f"campo obrigatório ausente no YAML front matter: {field}")
    return erros


def _rebuild_text(fm: dict[str, Any], body: str) -> str:
    """Reconstrui o conteúdo do arquivo mantendo o corpo após o front matter."""
    fm_yaml = yaml.dump(fm, allow_unicode=True, sort_keys=False).rstrip()
    return f"---\n{fm_yaml}\n---\n{body}"


# ---------------------------------------------------------------------------
# Operações de bug
# ---------------------------------------------------------------------------
def register_bug(
    bug_id: str,
    spec_id: str,
    code_path: str,
    test_path: str,
    descricao: str = "",
    severidade: str = "medium",
    bugs_dir: Path | None = None,
) -> Path:
    """
    Registra um novo bug com YAML front matter rastreável (G-007).

    O front matter contém: bugId, specId, codePath, testPath, status, fixPlanApproved,
    doneMdLock, dateReported, severidade e descricao.
    """
    target_dir = bugs_dir or BUGS_DIR
    target_dir.mkdir(parents=True, exist_ok=True)
    bug_file = target_dir / f"{bug_id}.md"

    if bug_file.exists():
        raise FileExistsError(f"Bug já registrado: {bug_file}")

    fm: dict[str, Any] = {
        "bugId": bug_id,
        "specId": spec_id,
        "codePath": code_path,
        "testPath": test_path,
        "status": "open",
        "fixPlanApproved": False,
        "fixPlanPath": None,
        "fixPlanApprovedAt": None,
        "fixPlanApprovedBy": None,
        "doneMdLock": False,
        "doneMdPath": None,
        "dateReported": now(),
        "dateFixed": None,
        "severidade": severidade,
        "descricao": descricao,
    }

    body = (
        f"# Bug {bug_id}\n\n"
        f"## Descrição\n{descricao}\n\n"
        f"## Traceabilidade (SPEC ↔ CODE ↔ TEST ↔ BUG)\n"
        f"- Spec: {spec_id}\n- Código: {code_path}\n- Teste: {test_path}\n"
    )
    bug_file.write_text(_rebuild_text(fm, body), encoding="utf-8")
    logger.info(f"Bug registrado: {bug_file}")
    return bug_file


def approve_fix_plan(
    bug_id: str,
    fix_plan_path: str,
    aprovador: str = "user",
    bugs_dir: Path | None = None,
) -> Path:
    """
    Aprova o visual fix plan antes da mudança (G-007).

    Não permite fechar o bug nem aplicar a correção sem esta aprovação.
    """
    target_dir = bugs_dir or BUGS_DIR
    bug_file = target_dir / f"{bug_id}.md"
    if not bug_file.exists():
        raise FileNotFoundError(f"Bug não encontrado: {bug_file}")

    text = bug_file.read_text(encoding="utf-8")
    fm = parse_front_matter(text)
    fm["fixPlanApproved"] = True
    fm["fixPlanPath"] = fix_plan_path
    fm["fixPlanApprovedAt"] = now()
    fm["fixPlanApprovedBy"] = aprovador

    # Preserva o corpo original após o front matter
    body = FRONT_MATTER_RE.sub("", text, count=1)
    bug_file.write_text(_rebuild_text(fm, body), encoding="utf-8")
    logger.info(f"Fix plan aprovado para {bug_id}: {fix_plan_path} (por {aprovador})")
    return bug_file


def close_bug(
    bug_id: str,
    done_md_path: str | None = None,
    bugs_dir: Path | None = None,
    done_dir: Path | None = None,
) -> Path:
    """
    Fecha o bug com lock DONE.md (G-007).

    Exige que o fix plan esteja aprovado. Cria rastreabilidade/done/<BUG-ID>.md
    como lock que impede reabertura sem nova aprovação.
    """
    target_bugs = bugs_dir or BUGS_DIR
    target_done = done_dir or DONE_DIR
    bug_file = target_bugs / f"{bug_id}.md"
    if not bug_file.exists():
        raise FileNotFoundError(f"Bug não encontrado: {bug_file}")

    text = bug_file.read_text(encoding="utf-8")
    fm = parse_front_matter(text)
    if not fm.get("fixPlanApproved"):
        raise ValueError(
            f"Fix plan não aprovado para {bug_id}; não é possível fechar o bug (G-007)"
        )

    target_done.mkdir(parents=True, exist_ok=True)
    done_file = target_done / f"{bug_id}.md"
    done_md_path = done_md_path or str(done_file)

    done_content = (
        f"# DONE - Bug {bug_id}\n\n"
        f"- Status: fechado\n"
        f"- Data de fechamento: {now()}\n"
        f"- Fix plan aprovado: sim\n"
        f"- Fix plan: {fm.get('fixPlanPath')}\n"
        f"- Traceabilidade: specId={fm.get('specId')}, codePath={fm.get('codePath')}, "
        f"testPath={fm.get('testPath')}\n"
        f"- Lock: este arquivo impede reabertura sem nova aprovação\n"
    )
    done_file.write_text(done_content, encoding="utf-8")

    fm["status"] = "closed"
    fm["doneMdLock"] = True
    fm["doneMdPath"] = done_md_path
    fm["dateFixed"] = now()

    body = FRONT_MATTER_RE.sub("", text, count=1)
    bug_file.write_text(_rebuild_text(fm, body), encoding="utf-8")
    logger.info(f"Bug fechado com DONE.md lock: {done_file}")
    return done_file


def query_traceability(
    bug_id: str | None = None,
    bugs_dir: Path | None = None,
) -> list[dict[str, Any]]:
    """Consulta bugs registrados com respectivo front matter de traceabilidade."""
    target_dir = bugs_dir or BUGS_DIR
    results: list[dict[str, Any]] = []
    if not target_dir.exists():
        return results
    for bug_file in sorted(target_dir.glob("*.md")):
        text = bug_file.read_text(encoding="utf-8")
        fm = parse_front_matter(text)
        if bug_id and fm.get("bugId") != bug_id:
            continue
        results.append({"file": str(bug_file), "front_matter": fm})
    return results


# ---------------------------------------------------------------------------
# Conexão com a ontologia OWL 2 DL (:Bug + :FixPlan)
# ---------------------------------------------------------------------------
def connect_ontology(
    bug_id: str,
    spec_id: str,
    code_path: str,
    test_path: str,
    fix_plan_approved: bool = False,
    ontology_path: Path | None = None,
) -> dict[str, Any]:
    """
    Conecta o bug à ontologia via indivíduos :Bug e :FixPlan.

    Cria (ou reutiliza) os indivíduos:
      :Bug_<bug_id> a :Bug  com temDescricao, temStatus, temCaminhoArquivo
      :FixPlan_<bug_id> a :FixPlan com temDescricao, temStatus

    Retorna {"ontology": "skipped"} quando owlready2 ou o arquivo da ontologia
    não estão disponíveis (não falha a operação de registro).
    """
    if not OWLREADY2_AVAILABLE:
        logger.warning("owlready2 não disponível; conexão ontológica ignorada")
        return {"ontology": "skipped", "motivo": "owlready2 nao instalado"}

    onto_path = ontology_path or ONTOLOGY_PATH
    if not onto_path.exists():
        logger.warning(
            "Ontologia nao encontrada: %s; conexao ontologica ignorada", onto_path
        )
        return {"ontology": "skipped", "motivo": f"ontologia nao encontrada: {onto_path}"}

    onto = get_ontology(str(onto_path)).load()
    ns = onto.get_namespace(ONTOL_URI)

    bug_key = f"Bug_{bug_id.replace('-', '_')}"
    fix_key = f"FixPlan_{bug_id.replace('-', '_')}"

    # Reutiliza indivíduos existentes se já criados
    try:
        bug_ind = ns[bug_key]
    except Exception:
        bug_ind = ns[bug_key]()

    bug_ind.temDescricao = [
        f"Bug {bug_id} - traceabilidade causal SPEC <-> CODE <-> TEST <-> BUG"
    ]
    bug_ind.temStatus = ["closed" if fix_plan_approved else "open"]
    bug_ind.temCaminhoArquivo = [f"rastreabilidade/bugs/{bug_id}.md"]
    bug_ind.temPrioridade = ["medium"]

    try:
        fix_ind = ns[fix_key]
    except Exception:
        fix_ind = ns[fix_key]()

    fix_ind.temDescricao = [f"Fix plan para bug {bug_id} (spec {spec_id})"]
    fix_ind.temStatus = ["aprovado" if fix_plan_approved else "pendente"]

    # Vincula especificação/código/teste como data properties para rastreabilidade
    fix_ind.temVersao = [f"spec:{spec_id};code:{code_path};test:{test_path}"]

    sync_reasoner(default_world, infer_property_values=True)

    logger.info(
        f"Ontologia conectada: {bug_ind} e {fix_ind} (OpenLlet reasoner sincronizado)"
    )
    return {
        "ontology": "connected",
        "bug_individual": str(bug_ind),
        "fixplan_individual": str(fix_ind),
    }


# ---------------------------------------------------------------------------
# CLI
# ---------------------------------------------------------------------------
def main() -> int:
    parser = argparse.ArgumentParser(
        description="Traceabilidade causal de bugs (G-007): SPEC <-> CODE <-> TEST <-> BUG"
    )
    sub = parser.add_subparsers(dest="command", required=True)

    p_reg = sub.add_parser("registrar", help="Registrar novo bug com YAML front matter")
    p_reg.add_argument("--bug-id", required=True)
    p_reg.add_argument("--spec-id", required=True)
    p_reg.add_argument("--code-path", required=True)
    p_reg.add_argument("--test-path", required=True)
    p_reg.add_argument("--descricao", default="")
    p_reg.add_argument("--severidade", default="medium")

    p_fp = sub.add_parser(
        "aprovar-fix-plan", help="Aprovar visual fix plan antes da mudança"
    )
    p_fp.add_argument("--bug-id", required=True)
    p_fp.add_argument("--fix-plan-path", required=True)
    p_fp.add_argument("--aprovador", default="user")

    p_close = sub.add_parser("fechar", help="Fechar bug com lock DONE.md")
    p_close.add_argument("--bug-id", required=True)
    p_close.add_argument("--done-md-path", default=None)

    p_query = sub.add_parser("consultar", help="Consultar traceabilidade de bugs")
    p_query.add_argument("--bug-id", default=None)

    p_onto = sub.add_parser(
        "conectar-ontologia", help="Conectar bug à ontologia :Bug + :FixPlan"
    )
    p_onto.add_argument("--bug-id", required=True)
    p_onto.add_argument("--spec-id", required=True)
    p_onto.add_argument("--code-path", required=True)
    p_onto.add_argument("--test-path", required=True)
    p_onto.add_argument("--fix-plan-aprovado", action="store_true")

    args = parser.parse_args()

    if args.command == "registrar":
        register_bug(
            args.bug_id, args.spec_id, args.code_path, args.test_path,
            args.descricao, args.severidade,
        )
    elif args.command == "aprovar-fix-plan":
        approve_fix_plan(args.bug_id, args.fix_plan_path, args.aprovador)
    elif args.command == "fechar":
        close_bug(args.bug_id, args.done_md_path)
    elif args.command == "consultar":
        results = query_traceability(args.bug_id)
        for r in results:
            fm = r["front_matter"]
            logger.info(
                "Bug=%s | status=%s | specId=%s | codePath=%s | testPath=%s",
                fm.get("bugId"),
                fm.get("status"),
                fm.get("specId"),
                fm.get("codePath"),
                fm.get("testPath"),
            )
    elif args.command == "conectar-ontologia":
        connect_ontology(
            args.bug_id, args.spec_id, args.code_path, args.test_path,
            args.fix_plan_aprovado,
        )
    else:  # pragma: no cover - argparse required=True
        parser.print_help()
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
