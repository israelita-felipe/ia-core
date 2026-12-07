#!/usr/bin/env python3
"""Keep OpenSpec task checkboxes and per-change status.json synchronized."""

from __future__ import annotations

import argparse
import json
import os
import re
import sys
import tempfile
from datetime import datetime, timezone
from pathlib import Path
from typing import Any


TASK_RE = re.compile(r"^(\s*[-*]\s+)\[([ xX])\]\s+(T-\d{3})\b(.*)$")


def now() -> str:
    return datetime.now(timezone.utc).isoformat(timespec="seconds").replace("+00:00", "Z")


def atomic_write(path: Path, text: str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.NamedTemporaryFile(
        mode="w", encoding="utf-8", dir=path.parent, delete=False
    ) as temporary:
        temporary.write(text)
        temporary.flush()
        os.fsync(temporary.fileno())
        temporary_path = Path(temporary.name)
    os.replace(temporary_path, path)


def parse_tasks(text: str) -> tuple[list[dict[str, str]], list[str]]:
    tasks: list[dict[str, str]] = []
    lines = text.splitlines(keepends=True)
    for index, line in enumerate(lines):
        match = TASK_RE.match(line.rstrip("\r\n"))
        if match:
            tasks.append(
                {
                    "id": match.group(3),
                    "checked": match.group(2).lower() == "x",
                    "line": str(index),
                }
            )
    return tasks, lines


def load_status(path: Path) -> dict[str, Any]:
    if not path.exists():
        return {
            "schema_version": 1,
            "active_change": "",
            "updated_at": now(),
            "changes": {},
        }
    try:
        status = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as error:
        raise ValueError(f"status.json inválido: {error}") from error
    if not isinstance(status, dict) or status.get("schema_version") != 1 or not isinstance(status.get("changes"), dict):
        raise ValueError("status.json deve ter schema_version=1 e objeto changes")
    return status


def change_directory(root: Path, change: str) -> Path:
    if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._-]*", change):
        raise ValueError("nome da change inválido")
    directory = (root / "openspec" / "changes" / change).resolve()
    active_root = (root / "openspec" / "changes").resolve()
    if directory.parent != active_root or not directory.is_dir():
        raise ValueError(f"change ativa não encontrada: {change}")
    return directory


def run(root: Path, change: str, initialize: bool, task_id: str | None,
        task_status: str | None, evidence: str | None,
        archive_approval: str | None = None) -> None:
    directory = change_directory(root, change)
    tasks_path = directory / "tasks.md"
    status_path = root / "status.json"
    if not tasks_path.is_file():
        raise ValueError(f"tasks.md ausente: {tasks_path}")

    tasks_text = tasks_path.read_text(encoding="utf-8")
    parsed, lines = parse_tasks(tasks_text)
    if not parsed:
        raise ValueError("tasks.md não contém tasks com IDs estáveis T-NNN")
    ids = [task["id"] for task in parsed]
    if len(ids) != len(set(ids)):
        raise ValueError("tasks.md contém IDs T-NNN duplicados")

    status = load_status(status_path)
    change_status = status["changes"].setdefault(
        change, {"tasks": {}, "archive_approval": {"status": "not_requested"}}
    )
    if not isinstance(change_status, dict):
        raise ValueError(f"registro de progresso inválido para {change}")
    records = change_status.setdefault("tasks", {})
    if not isinstance(records, dict):
        raise ValueError(f"mapa de tasks inválido para {change}")
    timestamp = now()

    if initialize:
        for task in parsed:
            task_id_value = task["id"]
            if task_id_value not in records:
                completed = bool(task["checked"])
                records[task_id_value] = {
                    "status": "done" if completed else "pending",
                    "started_at": None,
                    "completed_at": timestamp if completed else None,
                    "updated_at": timestamp,
                    "evidence": (
                        "Checkbox already completed when status tracking was initialized."
                        if completed else ""
                    ),
                    "markdown_sync": True,
                }
        status["active_change"] = change
        status["updated_at"] = timestamp
        atomic_write(status_path, json.dumps(status, ensure_ascii=False, indent=2) + "\n")
        print(f"[OK] Progresso inicializado para {len(parsed)} tasks em {change}.")
        return

    if archive_approval:
        if not (evidence or "").strip():
            raise ValueError("--evidence deve registrar a pergunta e a resposta explícita do usuário")
        if any(
            not isinstance(records.get(item), dict)
            or records[item].get("status") != "done"
            for item in ids
        ):
            raise ValueError("arquivamento só pode ser proposto após todas as tasks estarem done")
        if any(
            not isinstance(records.get(item), dict)
            or records[item].get("markdown_sync") is not True
            for item in ids
        ):
            raise ValueError("tasks.md e status.json precisam estar sincronizados antes do arquivamento")
        change_status["archive_approval"] = {
            "status": archive_approval,
            "updated_at": timestamp,
            "evidence": evidence,
        }
        status["active_change"] = change
        status["updated_at"] = timestamp
        atomic_write(status_path, json.dumps(status, ensure_ascii=False, indent=2) + "\n")
        print(f"[OK] Aprovação de arquivamento registrada como {archive_approval}; nenhum arquivo foi arquivado.")
        return

    if not task_id or not task_status:
        raise ValueError("informe --task e --status, ou use --initialize")
    if task_id not in ids:
        raise ValueError(f"task {task_id} não existe em {tasks_path}")
    if task_status == "done" and not (evidence or "").strip():
        raise ValueError("--evidence é obrigatório para concluir uma task")

    record = records.setdefault(
        task_id,
        {
            "status": "pending",
            "started_at": None,
            "completed_at": None,
            "updated_at": timestamp,
            "evidence": "",
            "markdown_sync": True,
        },
    )
    record["status"] = task_status
    record["updated_at"] = timestamp
    if evidence:
        record["evidence"] = evidence
    if task_status == "in_progress" and record.get("started_at") is None:
        record["started_at"] = timestamp
    record["completed_at"] = timestamp if task_status == "done" else None
    record["markdown_sync"] = False
    change_status["tasks"] = records
    status["active_change"] = change
    status["updated_at"] = timestamp

    task_index = ids.index(task_id)
    line_index = int(parsed[task_index]["line"])
    line = lines[line_index]
    end = "\n" if line.endswith("\n") else ""
    body = line[:-1] if end else line
    match = TASK_RE.match(body)
    assert match is not None
    checkbox = "x" if task_status == "done" else " "
    lines[line_index] = f"{match.group(1)}[{checkbox}] {match.group(3)}{match.group(4)}{end}"

    atomic_write(status_path, json.dumps(status, ensure_ascii=False, indent=2) + "\n")
    atomic_write(tasks_path, "".join(lines))
    record["markdown_sync"] = True
    status["updated_at"] = now()
    atomic_write(status_path, json.dumps(status, ensure_ascii=False, indent=2) + "\n")
    print(f"[OK] {task_id}: {task_status}; status.json e tasks.md sincronizados.")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=Path.cwd())
    parser.add_argument("--change", required=True)
    parser.add_argument("--initialize", action="store_true")
    parser.add_argument("--task")
    parser.add_argument("--status", choices=("pending", "in_progress", "done", "blocked"))
    parser.add_argument("--evidence", default="")
    parser.add_argument("--archive-approval", choices=("pending", "approved", "denied"))
    args = parser.parse_args()
    try:
        run(args.root.resolve(), args.change, args.initialize, args.task, args.status, args.evidence,
            args.archive_approval)
    except (OSError, ValueError) as error:
        print(f"[FALHA] {error}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
