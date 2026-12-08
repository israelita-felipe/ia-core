#!/usr/bin/env python3
"""Offline contract tests for the harness's declarative Alethe routing policy."""

import re
import tomllib
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]


class AletheRoutingConfigTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls) -> None:
        cls.config = tomllib.loads((ROOT / "config.toml").read_text(encoding="utf-8"))
        cls.routing = cls.config["roteamento"]

    def test_routes_through_global_xdg_or_default_configuration(self) -> None:
        self.assertEqual(self.routing["dispatcher"], "alethe")
        self.assertEqual(self.routing["alethe_config_xdg"], "${XDG_CONFIG_HOME}/alethe")
        self.assertEqual(self.routing["alethe_config_padrao"], "~/.config/alethe")
        self.assertEqual(self.routing["alethe_skill_global"], "~/.agents/skills/alethe")
        self.assertTrue(self.routing["falhar_se_global_ausente"])

    def test_only_approved_free_adapter_models_are_configured(self) -> None:
        self.assertEqual(
            self.routing["destinos_permitidos"],
            [
                {"adapter": "kilo", "model": "kilo-auto/free"},
                {"adapter": "junie", "model": "junie-lite"},
            ],
        )

    def test_every_dispatch_requires_a_classified_task_and_brief(self) -> None:
        self.assertTrue(
            self.routing["classificacao_obrigatoria_antes_de_cada_despacho"]
        )
        self.assertEqual(
            self.routing["classificacoes_permitidas"],
            ["baixa", "media", "alta", "critica"],
        )
        skill = (
            ROOT / ".agents/skills/delegate-tasks-via-alethe/SKILL.md"
        ).read_text(encoding="utf-8")
        for classification in self.routing["classificacoes_permitidas"]:
            with self.subTest(classification=classification):
                self.assertIn(f"`{classification}`", skill)
        self.assertIn("classifique-a", skill)
        self.assertIn("cada subtarefa", skill)
        self.assertIn("orchestrate.py", skill)
        self.assertIn("wait", skill)
        self.assertIn("classificação estiver faltando", skill)
        self.assertIn("Omita `--policy`", skill)

    def test_personas_contain_only_role_and_phase(self) -> None:
        for persona in self.config["personas"].values():
            self.assertEqual(set(persona), {"papel", "fase"})

    def test_nested_delegation_is_bounded_and_waited_for(self) -> None:
        self.assertEqual(self.routing["max_niveis_delegacao_aninhada"], 1)
        self.assertTrue(self.routing["aguardar_resultado_subtarefa"])
        self.assertTrue(self.routing["subtarefas_via_alethe"])
        self.assertFalse(self.routing["subagentes_diretos_de_provedor"])
        skill = (
            ROOT / ".agents/skills/delegate-tasks-via-alethe/SKILL.md"
        ).read_text(encoding="utf-8")
        wait_step = skill.split("5. **Espere pelo resultado.**", maxsplit=1)[1]
        wait_step = wait_step.split("6. **Respeite o limite.**", maxsplit=1)[0]
        self.assertIn("execute `wait`", wait_step)
        self.assertLess(wait_step.index("execute `wait`"), wait_step.index("Só então prossiga"))

    def test_harness_metadata_has_no_provider_model_pins_or_direct_workers(self) -> None:
        metadata_paths = []
        for directory in (".agents/agents", ".agents/rules"):
            metadata_paths.extend((ROOT / directory).glob("*.md"))
        metadata_paths.extend((ROOT / ".agents/skills").glob("*/SKILL.md"))

        for path in metadata_paths:
            with self.subTest(path=path):
                frontmatter = path.read_text(encoding="utf-8").split("---", 2)[1]
                self.assertIsNone(
                    re.search(r"(?m)^\s*(provider|model):", frontmatter)
                )
                self.assertNotRegex(frontmatter, r"(?m)^\s*task:\s*allow\s*$")

        agent_text = "\n".join(
            path.read_text(encoding="utf-8")
            for path in (ROOT / ".agents/agents").glob("*.md")
        )
        self.assertNotRegex(agent_text, r"(?m)^\s*task agent=")
        self.assertNotIn("agent_manager_models", agent_text)

    def test_installer_verifies_global_paths_without_installing_alethe_copies(self) -> None:
        installer = (ROOT / "scripts/install-harness.sh").read_text(encoding="utf-8")
        self.assertIn('ALETHE_CONFIG_DIR="${XDG_CONFIG_HOME}/alethe"', installer)
        self.assertIn('ALETHE_SKILL_DIR="${USER_HOME}/.agents/skills/alethe"', installer)
        self.assertIn('"${ALETHE_CONFIG_DIR}/orchestrate.json"', installer)
        self.assertIn('"${ALETHE_SKILL_DIR}/SKILL.md"', installer)
        self.assertNotIn("npx -y skills add Kc1t/alethe-orchestrate-skill", installer)
        self.assertNotIn(".openclaw/workspace/skills/alethe", installer)
        self.assertIn('"$(basename "$SKILL_SOURCE")" = "alethe"', installer)


if __name__ == "__main__":
    unittest.main()