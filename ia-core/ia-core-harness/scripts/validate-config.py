#!/usr/bin/env python3
"""Validate JSON harness configuration and exact package pins without echoing values."""

import json
import re
import sys
from pathlib import Path


VERSION = re.compile(r"^\d+\.\d+\.\d+(?:-[0-9A-Za-z.-]+)?$")
NPM_VERSION = re.compile(r"@\d+\.\d+\.\d+(?:-[0-9A-Za-z.-]+)?$")


def main() -> int:
    root = Path(sys.argv[1] if len(sys.argv) > 1 else ".").resolve()
    agents = root / ".agents"
    failures: list[str] = []
    dependency_versions: dict[str, tuple[str, Path]] = {}

    manifests = [agents / "package.json"]
    manifests.extend(
        root / directory / "package.json"
        for directory in (".kilo", ".kilocode", ".aiassistant", ".ai")
    )
    for path in manifests:
        if not path.exists():
            if path == agents / "package.json":
                # .agents/package.json é opcional (gerenciado pelo AIUP)
                continue
            continue
        try:
            data = json.loads(path.read_text(encoding="utf-8"))
        except (OSError, json.JSONDecodeError):
            failures.append(f"{path}: JSON inválido ou ilegível")
            continue
        dependencies = data.get("dependencies", {})
        if not isinstance(dependencies, dict):
            failures.append(f"{path}: dependências devem ser um objeto")
            continue
        for name, version in dependencies.items():
            if not isinstance(version, str) or not VERSION.fullmatch(version):
                failures.append(f"{path}: dependência sem versão exata")
                break
            previous = dependency_versions.get(name)
            if previous and previous[0] != version:
                failures.append(
                    f"{path}: versão de {name} diverge de {previous[1]}"
                )
            else:
                dependency_versions[name] = (version, path)

        lock_path = path.with_name("package-lock.json")
        if lock_path.exists():
            try:
                lock = json.loads(lock_path.read_text(encoding="utf-8"))
                locked = lock["packages"][""]["dependencies"]
            except (OSError, json.JSONDecodeError, KeyError, TypeError):
                failures.append(f"{lock_path}: lockfile inválido")
                continue
            if locked != dependencies:
                failures.append(f"{lock_path}: dependências divergem do manifesto")
            for name, version in dependencies.items():
                package = lock.get("packages", {}).get(f"node_modules/{name}")
                if isinstance(package, dict) and package.get("version") != version:
                    failures.append(f"{lock_path}: versão resolvida de {name} diverge do manifesto")

    mcp_paths = [agents / "mcp" / "mcp.json"]
    mcp_paths.extend(
        root / directory / "mcp.json"
        for directory in (".kilo", ".kilocode", ".devin", ".aiassistant", ".ai", ".windsurf")
    )
    for path in mcp_paths:
        if not path.exists():
            continue
        try:
            data = json.loads(path.read_text(encoding="utf-8"))
        except (OSError, json.JSONDecodeError):
            failures.append(f"{path}: JSON inválido ou ilegível")
            continue
        servers = data.get("mcpServers")
        if not isinstance(servers, dict):
            failures.append(f"{path}: objeto mcpServers ausente")
            continue
        for name, config in servers.items():
            if not isinstance(config, dict):
                failures.append(f"{path}: configuração inválida para servidor {name}")
                continue
            headers = config.get("headers", {})
            if isinstance(headers, dict) and any(
                key.lower() == "authorization" for key in headers
            ):
                failures.append(f"{path}: autenticação MCP não pode ser versionada")
            if Path(str(config.get("command", ""))).name in ("npx", "npx.cmd"):
                args = config.get("args", [])
                if not isinstance(args, list) or not any(
                    isinstance(arg, str) and NPM_VERSION.search(arg) for arg in args
                ):
                    failures.append(f"{path}: pacote MCP sem versão npm exata")
                if any(isinstance(arg, str) and "@latest" in arg for arg in args):
                    failures.append(f"{path}: pacote MCP usa tag móvel")

    if failures:
        for failure in failures:
            print(f"[FALHA] {failure}")
        return 1
    print("[OK] Configurações JSON válidas e dependências com versões exatas.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
