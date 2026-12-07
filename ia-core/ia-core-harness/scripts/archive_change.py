#!/usr/bin/env python3
"""Archive an OpenSpec change only after an explicit recorded user approval."""

from __future__ import annotations

import argparse
import json
import subprocess
import sys
from pathlib import Path

from update_change_task import atomic_write, now
from validate_change_readiness import validate


def archive(root: Path, change: str) -> None:
    status_path = root / "status.json"
    try:
        status = json.loads(status_path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as error:
        raise ValueError(f"status.json ausente ou inválido: {error}") from error
    if not isinstance(status, dict) or not isinstance(status.get("changes"), dict):
        raise ValueError("status.json deve conter objeto changes")
    change_state = status["changes"].get(change, {})
    if not isinstance(change_state, dict):
        raise ValueError("registro da change inválido em status.json")
    if status.get("active_change") != change:
        raise ValueError(f"{change} não é a change ativa registrada em status.json")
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
    status["active_change"] = ""
    status["updated_at"] = now()
    change_state["archived_at"] = status["updated_at"]
    atomic_write(status_path, json.dumps(status, ensure_ascii=False, indent=2) + "\n")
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
