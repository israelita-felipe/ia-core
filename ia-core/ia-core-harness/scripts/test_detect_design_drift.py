#!/usr/bin/env python3
"""Testes do relatório de drift (detect_design_drift.py)."""

import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPT = Path(__file__).resolve().parent / "detect_design_drift.py"

COMPONENTS_YAML = """\
version: "1.0"
source: docs/design-system/components.md
non_components: [Component]
components:
  - id: button
    name: Button
    tier: free
    approved: true
    types: [Button]
pro_components:
  - id: charts
    name: Charts
    tier: pro
    approved: false
    types: [Chart]
    offers: Gráficos
    alternative: Relatório Jasper
"""

TOKENS_JSON = """\
{
  "color": {
    "$type": "color",
    "primary": {"$value": "#000000", "$description": "Marca."},
    "surface": {"$value": "#ffffff", "$description": "Fundo."}
  }
}
"""


class DetectDesignDriftTest(unittest.TestCase):

    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.root = Path(self._tmp.name)
        self.code_root = self.root / "code"
        self.module = self.code_root / "ia-core-view"
        self.java = self.module / "src/main/java/com/ia/core/view"
        self.java.mkdir(parents=True)
        self.java_file = self.java / "ExampleView.java"
        self.java_file.write_text(
            "package com.ia.core.view;\n"
            "import com.vaadin.flow.component.button.Button;\n"
            "class ExampleView { Button button = new Button(); }\n",
            encoding="utf-8",
        )
        self.css = self.module / "src/main/resources/themes"
        self.css.mkdir(parents=True)
        self.css_file = self.css / "styles.css"
        self.css_file.write_text(
            ".x { color: var(--ia-color-primary); "
            "background: var(--ia-color-surface); }\n",
            encoding="utf-8",
        )
        self.components = self.root / "components.yaml"
        self.components.write_text(COMPONENTS_YAML, encoding="utf-8")
        self.tokens = self.root / "tokens.json"
        self.tokens.write_text(TOKENS_JSON, encoding="utf-8")
        self.baseline = self.root / "baseline.txt"
        self.baseline.write_text(
            "# ratchet-floor: ORPHAN_TOKEN=0\n", encoding="utf-8"
        )

    def tearDown(self):
        self._tmp.cleanup()

    def run_script(self, *extra):
        command = [
            sys.executable,
            str(SCRIPT),
            "--code-root", str(self.code_root),
            "--components-yaml", str(self.components),
            "--tokens-json", str(self.tokens),
            "--baseline", str(self.baseline),
            "--no-report",
            *extra,
        ]
        return subprocess.run(command, capture_output=True, text=True)

    def test_clean_tree_passes_and_reports_module(self):
        result = self.run_script()
        self.assertEqual(0, result.returncode, result.stdout + result.stderr)
        self.assertIn("ia-core-view", result.stdout)
        self.assertIn("RESULTADO: OK", result.stdout)

    def test_pro_component_fails(self):
        self.java_file.write_text(
            "package com.ia.core.view;\n"
            "import com.vaadin.flow.component.charts.Chart;\n"
            "class ExampleView { Chart chart = new Chart(); }\n",
            encoding="utf-8",
        )
        result = self.run_script()
        self.assertEqual(1, result.returncode, result.stdout + result.stderr)
        self.assertIn("componente Pro Charts é proibido", result.stdout)
        self.assertIn("import de componente Pro", result.stdout)

    def test_component_outside_catalog_fails(self):
        self.java_file.write_text(
            "package com.ia.core.view;\n"
            "import com.vaadin.flow.component.avatar.AvatarGroup;\n"
            "class ExampleView { AvatarGroup group = new AvatarGroup(); }\n",
            encoding="utf-8",
        )
        result = self.run_script()
        self.assertEqual(1, result.returncode, result.stdout + result.stderr)
        self.assertIn("AvatarGroup", result.stdout)
        self.assertIn("não está no catálogo", result.stdout)

    def use_only_primary(self):
        self.css_file.write_text(
            ".x { color: var(--ia-color-primary); }\n", encoding="utf-8"
        )

    def test_orphan_token_fails(self):
        self.use_only_primary()
        result = self.run_script()
        self.assertEqual(1, result.returncode, result.stdout + result.stderr)
        self.assertIn("token órfão: --ia-color-surface", result.stdout)

    def test_baseline_accepts_orphan(self):
        self.use_only_primary()
        self.baseline.write_text(
            "# ratchet-floor: ORPHAN_TOKEN=1\nORPHAN_TOKEN --ia-color-surface\n",
            encoding="utf-8",
        )
        result = self.run_script()
        self.assertEqual(0, result.returncode, result.stdout + result.stderr)
        self.assertIn("1 aceito(s) no baseline", result.stdout)

    def test_stale_baseline_entry_is_reported(self):
        self.baseline.write_text(
            "# ratchet-floor: ORPHAN_TOKEN=2\n"
            "ORPHAN_TOKEN --ia-color-surface\n"
            "ORPHAN_TOKEN --ia-color-primary\n",
            encoding="utf-8",
        )
        result = self.run_script()
        self.assertEqual(0, result.returncode, result.stdout + result.stderr)
        self.assertIn("deixou de ser órfão", result.stdout)

    def test_unknown_token_is_only_a_warning(self):
        self.css_file.write_text(
            ".x { color: var(--ia-color-primary); "
            "background: var(--ia-color-surface); }\n"
            ".y { color: var(--ia-local-variant); }\n",
            encoding="utf-8",
        )
        result = self.run_script()
        self.assertEqual(0, result.returncode, result.stdout + result.stderr)
        self.assertIn("token referenciado fora da spec: --ia-local-variant", result.stdout)
        self.assertIn("RESULTADO: OK", result.stdout)

    def test_pro_dependency_fails(self):
        (self.module / "pom.xml").write_text(
            "<project><dependencies><dependency>"
            "<groupId>com.vaadin</groupId>"
            "<artifactId>vaadin-charts-flow</artifactId>"
            "</dependency></dependencies></project>\n",
            encoding="utf-8",
        )
        result = self.run_script()
        self.assertEqual(1, result.returncode, result.stdout + result.stderr)
        self.assertIn("dependência de componente Pro/TestBench (vaadin-charts-flow)",
                      result.stdout)

    def test_update_baseline_then_passes(self):
        self.use_only_primary()
        result = self.run_script("--update-baseline")
        self.assertEqual(0, result.returncode, result.stdout + result.stderr)
        text = self.baseline.read_text(encoding="utf-8")
        self.assertIn("ORPHAN_TOKEN --ia-color-surface", text)
        self.assertIn("# ratchet-floor: ORPHAN_TOKEN=1", text)
        second = self.run_script()
        self.assertEqual(0, second.returncode, second.stdout + second.stderr)

    def test_missing_spec_is_invalid(self):
        self.components.unlink()
        result = self.run_script()
        self.assertEqual(2, result.returncode, result.stdout + result.stderr)
        self.assertIn("ARQUIVO INVÁLIDO", result.stdout)


if __name__ == "__main__":
    unittest.main()
