#!/usr/bin/env python3
"""Check that the configured global Alethe runner has an eligible worker."""

from __future__ import annotations

import json
import os
import shutil
import sys
from pathlib import Path
from typing import Any


def validate(config_home: Path | None = None, home: Path | None = None) -> list[str]:
    home = home or Path.home()
    config_home = config_home or Path(os.environ.get("XDG_CONFIG_HOME", home / ".config"))
    policy_path = config_home / "alethe" / "orchestrate.json"
    runner = home / ".agents" / "skills" / "alethe" / "scripts" / "orchestrate.py"
    failures: list[str] = []
    if not runner.is_file():
        failures.append(f"runner global Alethe ausente: {runner}")
    if not policy_path.is_file():
        failures.append(f"política global Alethe ausente: {policy_path}")
        return failures
    try:
        policy: dict[str, Any] = json.loads(policy_path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as error:
        return [f"política global Alethe inválida: {error}"]
    if policy.get("backend") != "skill":
        failures.append("backend Alethe deve ser skill para usar o runner canônico")
    allowlist = policy.get("workerAllowlist")
    if not isinstance(allowlist, list) or not allowlist:
        failures.append("allowlist global Alethe vazia ou inválida")
        return failures
    available = [
        str(worker.get("command"))
        for worker in allowlist
        if isinstance(worker, dict)
        and isinstance(worker.get("command"), str)
        and shutil.which(worker["command"])
    ]
    if not available:
        failures.append("nenhum worker da allowlist global Alethe está disponível no PATH")
    return failures


def main() -> int:
    failures = validate()
    if failures:
        for failure in failures:
            print(f"[FALHA] {failure}", file=sys.stderr)
        return 1
    print("[OK] Runner, política global e ao menos um worker Alethe estão disponíveis.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
