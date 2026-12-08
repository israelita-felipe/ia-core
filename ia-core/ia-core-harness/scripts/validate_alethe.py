#!/usr/bin/env python3
"""Check that the configured global Alethe runner has an eligible worker."""

from __future__ import annotations

import json
import os
import subprocess
import sys
from pathlib import Path
from typing import Any


def _run_json(
    runner: Path, arguments: tuple[str, ...], config_home: Path
) -> tuple[dict[str, Any] | None, str | None]:
    environment = os.environ.copy()
    environment["XDG_CONFIG_HOME"] = str(config_home)
    command = [sys.executable, str(runner), *arguments]
    try:
        result = subprocess.run(
            command, capture_output=True, text=True, check=False, env=environment, timeout=30
        )
    except (OSError, subprocess.TimeoutExpired) as error:
        return None, f"falha ao executar Alethe {' '.join(arguments)}: {error}"
    if result.returncode != 0:
        return None, (
            f"comando Alethe {' '.join(arguments)} terminou com código "
            f"{result.returncode}: {result.stderr.strip()}"
        )
    try:
        payload = json.loads(result.stdout)
    except json.JSONDecodeError as error:
        return None, f"saída JSON inválida de Alethe {' '.join(arguments)}: {error}"
    if not isinstance(payload, dict):
        return None, f"saída Alethe {' '.join(arguments)} deve ser um objeto JSON"
    return payload, None


def validate(config_home: Path | None = None, home: Path | None = None) -> list[str]:
    home = home or Path.home()
    config_home = config_home or Path(os.environ.get("XDG_CONFIG_HOME", home / ".config"))
    runner = home / ".agents" / "skills" / "alethe" / "scripts" / "orchestrate.py"
    failures: list[str] = []
    if not runner.is_file():
        failures.append(f"runner global Alethe ausente: {runner}")
        return failures

    doctor, doctor_error = _run_json(runner, ("doctor",), config_home)
    policy_result, policy_error = _run_json(runner, ("policy", "show"), config_home)
    if doctor_error:
        failures.append(doctor_error)
    if policy_error:
        failures.append(policy_error)
    if failures:
        return failures

    assert doctor is not None and policy_result is not None
    policy = policy_result.get("policy")
    if not isinstance(policy, dict):
        failures.append("policy show do Alethe não contém objeto policy")
        return failures
    if policy.get("backend") != "skill":
        failures.append("backend Alethe deve ser skill para usar o runner canônico")
    provider_order = policy.get("providerOrder")
    provider_order_valid = isinstance(provider_order, list) and bool(provider_order) and all(
        isinstance(provider, str) and provider for provider in provider_order
    )
    if not provider_order_valid:
        failures.append("providerOrder global Alethe vazio ou inválido")
    installed = doctor.get("installedProviders")
    installed_valid = isinstance(installed, list) and all(
        isinstance(provider, str) and provider for provider in installed
    )
    if not installed_valid:
        failures.append("doctor Alethe não forneceu installedProviders válido")
    if provider_order_valid and installed_valid and not set(provider_order).intersection(installed):
        failures.append("nenhum provider elegível da policy global está instalado no Alethe")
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
