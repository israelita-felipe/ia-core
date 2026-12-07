#!/usr/bin/env python3
"""Regression tests for per-task progress and OpenSpec/AIUP readiness gates."""

from __future__ import annotations

import json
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

    def test_valid_open_spec_and_approved_aiup_artifacts_pass(self) -> None:
        self.assertEqual(validate(self.root, CHANGE, run_openspec=False), [])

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
        status = json.loads((self.root / "status.json").read_text(encoding="utf-8"))
        task = status["changes"][CHANGE]["tasks"]["T-001"]
        self.assertEqual(task["status"], "in_progress")
        self.assertIsNotNone(task["started_at"])

    def test_completing_task_updates_markdown_and_status_json(self) -> None:
        update_task(self.root, CHANGE, False, "T-001", "done", "Red failed, Green passed.")
        tasks = (self.root / "openspec" / "changes" / CHANGE / "tasks.md").read_text(encoding="utf-8")
        status = json.loads((self.root / "status.json").read_text(encoding="utf-8"))
        self.assertIn("- [x] T-001", tasks)
        self.assertEqual(status["changes"][CHANGE]["tasks"]["T-001"]["status"], "done")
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
        status = json.loads((self.root / "status.json").read_text(encoding="utf-8"))
        self.assertEqual(status["active_change"], "")
        self.assertIn("archived_at", status["changes"][CHANGE])

    def test_alethe_global_runner_and_allowlisted_worker_are_required(self) -> None:
        with tempfile.TemporaryDirectory(prefix="alethe-readiness-") as directory:
            home = Path(directory)
            config_home = home / ".config"
            policy_path = config_home / "alethe" / "orchestrate.json"
            policy_path.parent.mkdir(parents=True)
            policy_path.write_text(
                json.dumps({
                    "backend": "skill",
                    "workerAllowlist": [{"command": "junie"}],
                }),
                encoding="utf-8",
            )
            runner = home / ".agents" / "skills" / "alethe" / "scripts" / "orchestrate.py"
            runner.parent.mkdir(parents=True)
            runner.write_text("# runner", encoding="utf-8")
            with patch("validate_alethe.shutil.which", return_value="/bin/junie"):
                self.assertEqual(validate_alethe(config_home, home), [])
            with patch("validate_alethe.shutil.which", return_value=None):
                self.assertTrue(any("nenhum worker" in item for item in validate_alethe(config_home, home)))


if __name__ == "__main__":
    unittest.main()


if __name__ == "__main__":
    unittest.main()
