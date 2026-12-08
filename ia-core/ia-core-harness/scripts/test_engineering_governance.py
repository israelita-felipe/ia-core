#!/usr/bin/env python3
"""Regression tests for the mandatory engineering-governance gate."""

import tempfile
import unittest
from pathlib import Path
from shutil import copyfile

from validate_engineering_governance import LINKS, RULE, validate


ROOT = Path(__file__).resolve().parents[1]
REQUIRED_FILES = (RULE, *LINKS.keys())


class EngineeringGovernanceTest(unittest.TestCase):
    def create_fixture(self, directory: str) -> Path:
        root = Path(directory)
        for relative_path in set(REQUIRED_FILES):
            target = root / relative_path
            target.parent.mkdir(parents=True, exist_ok=True)
            copyfile(ROOT / relative_path, target)
        return root

    def test_current_harness_satisfies_gate(self) -> None:
        self.assertEqual(validate(ROOT), [])

    def test_missing_persona_link_fails_validation(self) -> None:
        with tempfile.TemporaryDirectory(prefix="engineering-governance-") as directory:
            root = self.create_fixture(directory)
            persona = root / ".agents/agents/codificador.md"
            persona.write_text(
                persona.read_text(encoding="utf-8").replace(RULE, ""),
                encoding="utf-8",
            )
            self.assertTrue(any("codificador.md" in item for item in validate(root)))

    def test_legacy_profiles_are_not_required(self) -> None:
        with tempfile.TemporaryDirectory(prefix="engineering-governance-") as directory:
            root = self.create_fixture(directory)
            for relative_path in (
                ".agents/agents/code-implementer.md",
                ".agents/agents/java-ia-core-especialista.md",
            ):
                (root / relative_path).unlink(missing_ok=True)
            self.assertEqual(validate(root), [])

    def test_legacy_profile_presence_fails_validation(self) -> None:
        with tempfile.TemporaryDirectory(prefix="engineering-governance-") as directory:
            root = self.create_fixture(directory)
            legacy_profiles = (
                ".agents/agents/code-implementer.md",
                ".agents/agents/java-ia-core-especialista.md",
            )
            for relative_path in legacy_profiles:
                path = root / relative_path
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text("# Legacy profile\n", encoding="utf-8")
            failures = validate(root)
            for relative_path in legacy_profiles:
                self.assertTrue(any(relative_path in failure for failure in failures))

    def test_missing_methodology_criterion_fails_validation(self) -> None:
        with tempfile.TemporaryDirectory(prefix="engineering-governance-") as directory:
            root = self.create_fixture(directory)
            rule = root / RULE
            rule.write_text(
                rule.read_text(encoding="utf-8").replace("Alethe", "dispatch"),
                encoding="utf-8",
            )
            self.assertTrue(any("Alethe" in item for item in validate(root)))

    def test_canonical_state_tracking_is_required_by_instructions(self) -> None:
        with tempfile.TemporaryDirectory(prefix="engineering-governance-") as directory:
            root = self.create_fixture(directory)
            for relative_path in ("AGENTS.md", RULE):
                path = root / relative_path
                path.write_text(
                    path.read_text(encoding="utf-8").replace("state.json", "state tracking"),
                    encoding="utf-8",
                )
            failures = validate(root)
            self.assertTrue(any("AGENTS.md" in item for item in failures))
            self.assertTrue(any("state.json" in item for item in failures))

    def test_domain_ownership_guard_fails_when_openspec_artifact_skill_is_enabled(self) -> None:
        with tempfile.TemporaryDirectory(prefix="engineering-governance-") as directory:
            root = self.create_fixture(directory)
            skill = root / ".agents/skills/openspec-create-domain-artifacts/SKILL.md"
            skill.write_text(
                skill.read_text(encoding="utf-8").replace(
                    "This skill is disabled for ia-core.",
                    "This skill creates domain artifacts for ia-core.",
                ),
                encoding="utf-8",
            )
            self.assertTrue(any("openspec-create-domain-artifacts" in item for item in validate(root)))

    def test_preimplementation_and_archive_gates_are_required(self) -> None:
        with tempfile.TemporaryDirectory(prefix="engineering-governance-") as directory:
            root = self.create_fixture(directory)
            skill = root / ".agents/skills/openspec-aup-cycle/SKILL.md"
            skill.write_text(
                skill.read_text(encoding="utf-8").replace("validate_change_readiness.py", "readiness-check"),
                encoding="utf-8",
            )
            self.assertTrue(any("openspec-aup-cycle" in item for item in validate(root)))


if __name__ == "__main__":
    unittest.main()
