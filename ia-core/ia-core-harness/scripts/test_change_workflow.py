#!/usr/bin/env python3
"""Regression tests for per-task progress and OpenSpec/AIUP readiness gates."""

from __future__ import annotations

import json
import subprocess
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

from archive_change import archive as archive_change
from update_change_task import run as update_task
from validate_change_readiness import validate
from validate_alethe import validate as validate_alethe


CHANGE = "demo-change"
UC_PATH = "docs/use_cases/UC-001-test.md"
RN_PATH = "docs/business-rules/RN-001-test.md"
TC_PATH = "docs/test_cases/TC-001-test.md"


class ChangeWorkflowTest(unittest.TestCase):
    def setUp(self) -> None:
        self.temporary = tempfile.TemporaryDirectory(prefix="change-workflow-")
        self.root = Path(self.temporary.name)
        change_dir = self.root / "openspec" / "changes" / CHANGE
        change_dir.mkdir(parents=True)
        for filename, content in {
            ".openspec.yaml": "schema: spec-driven\n",
            "proposal.md": "# Proposal\n",
            "design.md": "# Design\n",
            "spec.md": "# Spec\n",
            "tasks.md": (
                f"- [ ] T-001 Implement behavior — AIUP: UC-001, RN-001, TC-001; "
                f"refs: {UC_PATH}, {RN_PATH}, {TC_PATH}\n"
            ),
        }.items():
            (change_dir / filename).write_text(content, encoding="utf-8")
        self.write_state()
        self.write_artifacts()
        update_task(self.root, CHANGE, True, None, None, None)

    def tearDown(self) -> None:
        self.temporary.cleanup()

    def write_artifacts(self, status: str = "Approved") -> None:
        documents = {
            UC_PATH: (
                "# UC-001 - Test\n\n## Identificador\nUC-001\n\n## Objetivo\nConcluir ação\n\n"
                "## Atores\nUsuário\n\n"
                "## Pré-condições\nSistema ativo\n\n## Pós-condições\nConcluído\n\n"
                "## Fluxo principal\n1. Executar ação\n\n## Fluxos alternativos\nNenhum\n\n"
                "## Rastreabilidade\nRN-001, TC-001\n"
                f"\n## Metadados\n- Status: {status}\n"
            ),
            RN_PATH: (
                f"# RN-001 - Regra\n\n## Metadados\n- ID: RN-001\n- Status: {status}\n\n"
                "## Regra\nA ação deve funcionar.\n\n## Critérios\n- Resultado verificável\n"
            ),
            TC_PATH: (
                f"# TC-001 - Test\n\n## Metadados\n- UC vinculado: UC-001\n"
                f"- RN vinculada: RN-001\n- Status: {status}\n\n## Cenário 1\n"
                "**Dado** o sistema ativo\n**Quando** executo a ação\n**Então** conclui\n"
            ),
        }
        for relative, content in documents.items():
            path = self.root / relative
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(content, encoding="utf-8")

    def write_state(self, state: dict | None = None) -> None:
        state = state or {
            "project_metadata": {"name": "fixture", "preserve": True},
            "change_tracking": {
                "schema_version": 1,
                "active_change": "",
                "updated_at": "2026-01-01T00:00:00Z",
                "changes": {},
            },
        }
        (self.root / "state.json").write_text(
            json.dumps(state, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
        )

    def test_valid_open_spec_and_approved_aiup_artifacts_pass(self) -> None:
        self.assertEqual(validate(self.root, CHANGE, run_openspec=False), [])

    def test_readiness_uses_canonical_state_without_status_json(self) -> None:
        (self.root / "status.json").unlink(missing_ok=True)
        self.assertEqual(validate(self.root, CHANGE, run_openspec=False), [])

    def test_initialization_preserves_project_state_and_does_not_create_status_json(self) -> None:
        state = json.loads((self.root / "state.json").read_text(encoding="utf-8"))
        self.assertEqual(state["project_metadata"], {"name": "fixture", "preserve": True})
        tracking = state["change_tracking"]
        self.assertEqual(tracking["active_change"], CHANGE)
        self.assertEqual(set(tracking["changes"][CHANGE]["tasks"]), {"T-001"})
        self.assertFalse((self.root / "status.json").exists())

    def test_invalid_canonical_state_fails_without_partial_writes(self) -> None:
        state_path = self.root / "state.json"
        state_path.write_text('{"project_metadata":{"preserve":true}}\n', encoding="utf-8")
        original_state = state_path.read_text(encoding="utf-8")
        tasks_path = self.root / "openspec" / "changes" / CHANGE / "tasks.md"
        original_tasks = tasks_path.read_text(encoding="utf-8")
        (self.root / "status.json").unlink(missing_ok=True)
        with self.assertRaisesRegex(ValueError, "change_tracking"):
            update_task(self.root, CHANGE, False, "T-001", "in_progress", "Start.")
        self.assertEqual(state_path.read_text(encoding="utf-8"), original_state)
        self.assertEqual(tasks_path.read_text(encoding="utf-8"), original_tasks)
        self.assertFalse((self.root / "status.json").exists())

    def test_failed_task_sync_rolls_back_state_and_markdown(self) -> None:
        state_path = self.root / "state.json"
        tasks_path = self.root / "openspec" / "changes" / CHANGE / "tasks.md"
        original_state = state_path.read_text(encoding="utf-8")
        original_tasks = tasks_path.read_text(encoding="utf-8")
        real_replace = __import__("os").replace
        replace_calls = 0

        def fail_state_replace(source: str, target: str) -> None:
            nonlocal replace_calls
            replace_calls += 1
            if replace_calls == 2:
                raise OSError("simulated state write failure")
            real_replace(source, target)

        with patch("update_change_task.os.replace", side_effect=fail_state_replace):
            with self.assertRaisesRegex(OSError, "simulated state write failure"):
                update_task(self.root, CHANGE, False, "T-001", "done", "Evidence.")
        self.assertEqual(state_path.read_text(encoding="utf-8"), original_state)
        self.assertEqual(tasks_path.read_text(encoding="utf-8"), original_tasks)
        self.assertFalse((self.root / "status.json").exists())

    def test_invalid_or_unapproved_aiup_artifact_blocks_readiness(self) -> None:
        self.write_artifacts(status="Proposed")
        failures = validate(self.root, CHANGE, run_openspec=False)
        self.assertTrue(any("não aprovado" in failure for failure in failures))

    def test_missing_aiup_artifact_blocks_readiness(self) -> None:
        (self.root / TC_PATH).unlink()
        failures = validate(self.root, CHANGE, run_openspec=False)
        self.assertTrue(any("TC-001" in failure and "não encontrado" in failure for failure in failures))

    def test_invalid_aiup_document_format_blocks_readiness(self) -> None:
        use_case = self.root / UC_PATH
        use_case.write_text(
            use_case.read_text(encoding="utf-8").replace("## Fluxos alternativos\nNenhum\n\n", ""),
            encoding="utf-8",
        )
        failures = validate(self.root, CHANGE, run_openspec=False)
        self.assertTrue(any("formato UC inválido" in failure for failure in failures))

    def test_starting_task_persists_in_progress_status(self) -> None:
        update_task(self.root, CHANGE, False, "T-001", "in_progress", "Reversa concluída.")
        state = json.loads((self.root / "state.json").read_text(encoding="utf-8"))
        task = state["change_tracking"]["changes"][CHANGE]["tasks"]["T-001"]
        self.assertEqual(task["status"], "in_progress")
        self.assertIsNotNone(task["started_at"])

    def test_completing_task_updates_markdown_and_state_json(self) -> None:
        update_task(self.root, CHANGE, False, "T-001", "done", "Red failed, Green passed.")
        tasks = (self.root / "openspec" / "changes" / CHANGE / "tasks.md").read_text(encoding="utf-8")
        state = json.loads((self.root / "state.json").read_text(encoding="utf-8"))
        self.assertIn("- [x] T-001", tasks)
        self.assertEqual(
            state["change_tracking"]["changes"][CHANGE]["tasks"]["T-001"]["status"],
            "done",
        )
        self.assertFalse((self.root / "status.json").exists())
        self.assertEqual(validate(self.root, CHANGE, run_openspec=False), [])

    def test_done_requires_evidence(self) -> None:
        with self.assertRaisesRegex(ValueError, "evidence"):
            update_task(self.root, CHANGE, False, "T-001", "done", "")

    def test_markdown_status_divergence_blocks_readiness(self) -> None:
        tasks = self.root / "openspec" / "changes" / CHANGE / "tasks.md"
        tasks.write_text(tasks.read_text(encoding="utf-8").replace("[ ]", "[x]"), encoding="utf-8")
        failures = validate(self.root, CHANGE, run_openspec=False)
        self.assertTrue(any("diverge" in failure for failure in failures))

    def test_archive_is_blocked_without_explicit_approval(self) -> None:
        with patch("archive_change.subprocess.run") as run:
            with self.assertRaisesRegex(ValueError, "aprovação explícita"):
                archive_change(self.root, CHANGE)
            run.assert_not_called()

    def test_archive_approval_is_only_recorded_when_all_tasks_are_done(self) -> None:
        with self.assertRaisesRegex(ValueError, "todas as tasks"):
            update_task(
                self.root, CHANGE, False, None, None, "Usuário autorizou arquivamento.",
                archive_approval="approved",
            )

    def test_archive_runs_only_after_recorded_consent_and_readiness(self) -> None:
        update_task(self.root, CHANGE, False, "T-001", "done", "Evidence: tests passed.")
        update_task(
            self.root, CHANGE, False, None, None,
            "User approved archive after final checks.", archive_approval="approved",
        )
        with patch("archive_change.validate", return_value=[]), patch(
            "archive_change.subprocess.run"
        ) as run:
            run.return_value.returncode = 0
            run.return_value.stdout = "archived"
            run.return_value.stderr = ""
            archive_change(self.root, CHANGE)
            run.assert_called_once_with(
                ["openspec", "archive", CHANGE, "--yes"],
                cwd=self.root,
                text=True,
                capture_output=True,
                check=False,
            )
        state = json.loads((self.root / "state.json").read_text(encoding="utf-8"))
        tracking = state["change_tracking"]
        self.assertEqual(tracking["active_change"], "")
        self.assertIn("archived_at", tracking["changes"][CHANGE])
        self.assertFalse((self.root / "status.json").exists())

    def prepare_alethe(self, home: Path) -> tuple[Path, Path]:
        config_home = home / ".config"
        policy_path = config_home / "alethe" / "orchestrate.json"
        policy_path.parent.mkdir(parents=True)
        policy_path.write_text(
            json.dumps({"backend": "skill", "providerOrder": ["copilot"]}),
            encoding="utf-8",
        )
        runner = home / ".agents" / "skills" / "alethe" / "scripts" / "orchestrate.py"
        runner.parent.mkdir(parents=True)
        runner.write_text("# runner", encoding="utf-8")
        return config_home, home

    def test_alethe_accepts_installed_global_provider_without_worker_allowlist(self) -> None:
        with tempfile.TemporaryDirectory(prefix="alethe-readiness-") as directory:
            config_home, home = self.prepare_alethe(Path(directory))
            doctor = {
                "installedProviders": ["copilot"],
                "hints": ["no default budget; policy set can add hard limits"],
            }
            policy = {"path": "global-policy", "policy": {
                "backend": "skill", "providerOrder": ["copilot", "claude"]
            }}

            def mock_run(command: list[str], **_: object) -> subprocess.CompletedProcess[str]:
                output = doctor if command[-1] == "doctor" else policy
                return subprocess.CompletedProcess(command, 0, json.dumps(output), "")

            with patch("subprocess.run", side_effect=mock_run):
                self.assertEqual(validate_alethe(config_home, home), [])

    def test_alethe_rejects_policy_without_installed_provider(self) -> None:
        with tempfile.TemporaryDirectory(prefix="alethe-readiness-") as directory:
            config_home, home = self.prepare_alethe(Path(directory))
            doctor = {"installedProviders": ["copilot"], "hints": []}
            policy = {"policy": {"backend": "skill", "providerOrder": ["claude"]}}

            def mock_run(command: list[str], **_: object) -> subprocess.CompletedProcess[str]:
                output = doctor if command[-1] == "doctor" else policy
                return subprocess.CompletedProcess(command, 0, json.dumps(output), "")

            with patch("subprocess.run", side_effect=mock_run):
                failures = validate_alethe(config_home, home)
            self.assertTrue(any("provider elegível" in failure for failure in failures))

    def test_alethe_rejects_invalid_runner_json(self) -> None:
        with tempfile.TemporaryDirectory(prefix="alethe-readiness-") as directory:
            config_home, home = self.prepare_alethe(Path(directory))

            def mock_run(command: list[str], **_: object) -> subprocess.CompletedProcess[str]:
                return subprocess.CompletedProcess(command, 0, "not-json", "")

            with patch("subprocess.run", side_effect=mock_run):
                failures = validate_alethe(config_home, home)
            self.assertTrue(any("JSON" in failure for failure in failures))


if __name__ == "__main__":
    unittest.main()


if __name__ == "__main__":
    unittest.main()
