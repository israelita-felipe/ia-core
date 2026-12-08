#!/usr/bin/env python3
"""Archive an OpenSpec change only after an explicit recorded user approval."""

from __future__ import annotations

import argparse
import json
import subprocess
import sys
from pathlib import Path

from update_change_task import atomic_write, load_project_state, now
from validate_change_readiness import validate


def archive(root: Path, change: str) -> None:
    state_path = root / "state.json"
    try:
        state, tracking = load_project_state(state_path)
    except (OSError, ValueError) as error:
        raise ValueError(f"estado canônico inválido: {error}") from error
    change_state = tracking["changes"].get(change, {})
    if not isinstance(change_state, dict):
        raise ValueError("registro da change inválido em state.json.change_tracking")
    if tracking["active_change"] != change:
        raise ValueError(f"{change} não é a change ativa em state.json.change_tracking")
    approval = change_state.get("archive_approval", {})
    if not isinstance(approval, dict):
        raise ValueError("registro de autorização de arquivamento inválido")
    evidence = approval.get("evidence", "")
    if approval.get("status") != "approved" or not isinstance(evidence, str) or not evidence.strip():
        raise ValueError("arquivamento bloqueado: falta aprovação explícita registrada do usuário")
    tasks = change_state.get("tasks", {})
    if not isinstance(tasks, dict) or not tasks or any(
        not isinstance(record, dict)
        or record.get("status") != "done"
        or record.get("markdown_sync") is not True
        for record in tasks.values()
    ):
        raise ValueError("arquivamento bloqueado: há tasks pendentes ou dessincronizadas")
    failures = validate(root, change, run_openspec=True)
    if failures:
        raise ValueError("change não passou na validação de prontidão: " + "; ".join(failures))
    result = subprocess.run(
        ["openspec", "archive", change, "--yes"],
        cwd=root,
        text=True,
        capture_output=True,
        check=False,
    )
    if result.returncode:
        output = (result.stdout + result.stderr).strip()
        raise RuntimeError(f"openspec archive falhou: {output or 'sem detalhes'}")
    tracking["active_change"] = ""
    tracking["updated_at"] = now()
    change_state["archived_at"] = tracking["updated_at"]
    atomic_write(state_path, json.dumps(state, ensure_ascii=False, indent=2) + "\n")
    print(result.stdout.strip() or f"[OK] Change {change} arquivada; histórico preservado em openspec/changes/archive/.")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("change")
    parser.add_argument("--root", type=Path, default=Path.cwd())
    args = parser.parse_args()
    try:
        archive(args.root.resolve(), args.change)
    except (OSError, ValueError, RuntimeError) as error:
        print(f"[FALHA] {error}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
