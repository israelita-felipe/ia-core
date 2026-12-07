#!/usr/bin/env python3
"""Regression tests for the harness secret scanner; fixtures contain fake values only."""

import subprocess
import tempfile
from pathlib import Path


ROOT = Path(__file__).resolve().parents[2]
SCANNER = ROOT / ".agents" / "scripts" / "scan-secrets.sh"
FIXTURES = (
    ("github_pat_", "A" * 24),
    ("sk-or-v1-", "a" * 32),
    ("sk-", "A" * 24),
    ("ghp_", "A" * 40),
    ("glpat-", "A" * 24),
)


def scan(directory: Path) -> subprocess.CompletedProcess[str]:
    return subprocess.run(
        ["bash", str(SCANNER), str(directory)],
        check=False,
        capture_output=True,
        text=True,
    )


def main() -> None:
    with tempfile.TemporaryDirectory(prefix="harness-secret-scan-") as temporary:
        fixture_root = Path(temporary)
        for index, (prefix, suffix) in enumerate(FIXTURES):
            token = prefix + suffix
            fixture = fixture_root / f"positive-{index}.txt"
            fixture.write_text(token, encoding="utf-8")
            result = scan(fixture_root)
            if result.returncode == 0:
                raise AssertionError("scanner failed to detect a supported fake token")
            if token in result.stdout or token in result.stderr:
                raise AssertionError("scanner output leaked a fixture value")
            fixture.unlink()

        (fixture_root / "mcp.json").write_text(
            '{"OPENROUTER_API_KEY":"${OPENROUTER_API_KEY}"}',
            encoding="utf-8",
        )
        result = scan(fixture_root)
        if result.returncode != 0:
            raise AssertionError("scanner rejected an environment-variable reference")
        if result.stderr:
            raise AssertionError("scanner emitted an unexpected error")

    print("Secret scanner tests passed.")


if __name__ == "__main__":
    main()
