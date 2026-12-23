#!/usr/bin/env python3
"""Keep OpenSpec task checkboxes and state.json change tracking synchronized."""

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


def atomic_write_pair(
    first_path: Path,
    first_text: str,
    second_path: Path,
    second_text: str,
    first_original: str,
) -> None:
    temporary_paths: list[Path] = []
    first_replaced = False
    try:
        for path, text in ((first_path, first_text), (second_path, second_text)):
            path.parent.mkdir(parents=True, exist_ok=True)
            with tempfile.NamedTemporaryFile(
                mode="w", encoding="utf-8", dir=path.parent, delete=False
            ) as temporary:
                temporary.write(text)
                temporary.flush()
                os.fsync(temporary.fileno())
                temporary_paths.append(Path(temporary.name))
        os.replace(temporary_paths[0], first_path)
        first_replaced = True
        os.replace(temporary_paths[1], second_path)
    except OSError as error:
        if first_replaced:
            try:
                atomic_write(first_path, first_original)
            except OSError as rollback_error:
                raise OSError(
                    f"{error}; rollback de {first_path} também falhou: {rollback_error}"
                ) from error
        raise
    finally:
        for temporary_path in temporary_paths:
            if temporary_path.exists():
                temporary_path.unlink()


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


def load_project_state(path: Path) -> tuple[dict[str, Any], dict[str, Any]]:
    if not path.exists():
        raise ValueError(f"state.json ausente: {path}")
    try:
        state = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as error:
        raise ValueError(f"state.json inválido: {error}") from error
    if not isinstance(state, dict):
        raise ValueError("state.json deve conter um objeto JSON")
    tracking = state.get("change_tracking")
    if not isinstance(tracking, dict):
        raise ValueError("state.json deve conter change_tracking como objeto")
    if (
        not isinstance(tracking.get("schema_version"), int)
        or tracking.get("schema_version") < 1
        or not isinstance(tracking.get("active_change"), str)
        or not isinstance(tracking.get("updated_at"), str)
        or not isinstance(tracking.get("changes"), dict)
    ):
        raise ValueError(
            "state.json.change_tracking deve ter schema_version>=1, active_change, updated_at e changes"
        )
    return state, tracking


def change_directory(root: Path, change: str) -> Path:
    if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._-]*", change):
        raise ValueError("nome da change inválido")
    directory = (root / "openspec" / "changes" / change).resolve()
    active_root = (root / "openspec" / "changes").resolve()
    if directory.parent != active_root or not directory.is_dir():
        raise ValueError(f"change ativa não encontrada: {change}")
    return directory


def extract_traceability_links(evidence: str) -> dict[str, list[str]]:
    """Extract spec, test, and code file references from evidence text."""
    links: dict[str, list[str]] = {"specs": [], "tests": [], "code": []}

    # Pattern for file paths (relative or absolute)
    file_pattern = r'[\w/\\.-]+\.(java|md|sql|ts|tsx|py)'

    # Pattern for spec IDs (UC-XXX, RN-XXX, TC-XXX)
    spec_pattern = r'(UC-\d+|RN-\d+|TC-\d+|SPEC-\d+)'

    # Extract spec IDs
    links["specs"] = list(set(re.findall(spec_pattern, evidence, re.IGNORECASE)))

    # Extract file paths and categorize
    for match in re.finditer(file_pattern, evidence, re.IGNORECASE):
        path = match.group(0)
        if "test" in path.lower() or path.endswith("_test.java"):
            links["tests"].append(path)
        elif path.endswith((".java", ".sql", ".ts", ".tsx")):
            links["code"].append(path)

    return links


def run(root: Path, change: str, initialize: bool, task_id: str | None,
        task_status: str | None, evidence: str | None,
        archive_approval: str | None = None) -> None:
    directory = change_directory(root, change)
    tasks_path = directory / "tasks.md"
    state_path = root / "state.json"
    if not tasks_path.is_file():
        raise ValueError(f"tasks.md ausente: {tasks_path}")

    tasks_text = tasks_path.read_text(encoding="utf-8")
    parsed, lines = parse_tasks(tasks_text)
    if not parsed:
        raise ValueError("tasks.md não contém tasks com IDs estáveis T-NNN")
    ids = [task["id"] for task in parsed]
    if len(ids) != len(set(ids)):
        raise ValueError("tasks.md contém IDs T-NNN duplicados")

    state, tracking = load_project_state(state_path)
    if tracking["active_change"] not in ("", change):
        raise ValueError(f"{change} não é a change ativa em state.json.change_tracking")
    change_status = tracking["changes"].setdefault(
        change, {"tasks": {}, "archive_approval": {"status": "not_requested"}}
    )
    if not isinstance(change_status, dict):
        raise ValueError(f"registro de progresso inválido para {change}")
    records = change_status.setdefault("tasks", {})
    if not isinstance(records, dict):
        raise ValueError(f"mapa de tasks inválido para {change}")
    if set(records) - set(ids):
        raise ValueError(f"state.json contém tasks inexistentes em {change}")
    timestamp = now()

    if initialize:
        for task in parsed:
            task_id_value = task["id"]
            if task_id_value not in records:
                if task["checked"]:
                    raise ValueError(
                        f"checkbox de {task_id_value} marcada sem evidência em state.json"
                    )
                records[task_id_value] = {
                    "status": "pending",
                    "started_at": None,
                    "completed_at": None,
                    "updated_at": timestamp,
                    "evidence": "",
                    "markdown_sync": True,
                }
        tracking["active_change"] = change
        tracking["updated_at"] = timestamp
        atomic_write(state_path, json.dumps(state, ensure_ascii=False, indent=2) + "\n")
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
            raise ValueError("tasks.md e state.json precisam estar sincronizados antes do arquivamento")
        change_status["archive_approval"] = {
            "status": archive_approval,
            "updated_at": timestamp,
            "evidence": evidence,
        }
        tracking["active_change"] = change
        tracking["updated_at"] = timestamp
        atomic_write(state_path, json.dumps(state, ensure_ascii=False, indent=2) + "\n")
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
        # Extract and store traceability links automatically (SGRM by construction)
        if task_status == "done":
            traceability_links = extract_traceability_links(evidence)
            record["traceability"] = traceability_links
    if task_status == "in_progress" and record.get("started_at") is None:
        record["started_at"] = timestamp
    record["completed_at"] = timestamp if task_status == "done" else None
    record["markdown_sync"] = False
    change_status["tasks"] = records
    tracking["active_change"] = change
    tracking["updated_at"] = timestamp

    task_index = ids.index(task_id)
    line_index = int(parsed[task_index]["line"])
    line = lines[line_index]
    end = "\n" if line.endswith("\n") else ""
    body = line[:-1] if end else line
    match = TASK_RE.match(body)
    assert match is not None
    checkbox = "x" if task_status == "done" else " "
    lines[line_index] = f"{match.group(1)}[{checkbox}] {match.group(3)}{match.group(4)}{end}"

    record["markdown_sync"] = True
    atomic_write_pair(
        tasks_path,
        "".join(lines),
        state_path,
        json.dumps(state, ensure_ascii=False, indent=2) + "\n",
        tasks_text,
    )

    # Generate traceability-links.json for CI consumption (SGRM by construction)
    if task_status == "done" and evidence and "traceability" in record:
        traceability_file = root / "rastreabilidade" / "traceability-links.json"
        traceability_file.parent.mkdir(parents=True, exist_ok=True)
        existing_links = {}
        if traceability_file.exists():
            existing_links = json.loads(traceability_file.read_text(encoding="utf-8"))
        existing_links[f"{change}:{task_id}"] = {
            "timestamp": timestamp,
            "links": record["traceability"]
        }
        atomic_write(traceability_file, json.dumps(existing_links, ensure_ascii=False, indent=2) + "\n")

    print(f"[OK] {task_id}: {task_status}; state.json e tasks.md sincronizados.")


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
