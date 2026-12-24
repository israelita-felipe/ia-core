#!/usr/bin/env python3
"""Testes da checagem de referências var() do CSS do tema (validate_tokens.py)."""

import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from validate_tokens import Report, check_css_references  # noqa: E402


class CheckCssReferencesTest(unittest.TestCase):

    def check(self, files: dict[str, str]) -> Report:
        with tempfile.TemporaryDirectory() as tmp:
            theme = Path(tmp)
            for name, content in files.items():
                (theme / name).write_text(content, encoding="utf-8")
            report = Report()
            check_css_references(report, theme)
            return report

    def test_accepts_reference_defined_in_another_theme_file(self):
        report = self.check({
            "md3-tokens.css": ":root { --md-sys-color-primary: #6750A4; }",
            "md3-utilities.css": ".a { color: var(--md-sys-color-primary); }",
        })

        self.assertEqual([], report.errors)
        self.assertEqual(1, len(report.passed))

    def test_reports_undefined_reference_with_file_and_line(self):
        report = self.check({
            "md3-utilities.css": ".a {\n  color: var(--md-sys-color-missing);\n}\n",
        })

        self.assertEqual(1, len(report.errors))
        self.assertIn("md3-utilities.css:2", report.errors[0])
        self.assertIn("--md-sys-color-missing", report.errors[0])

    def test_ignores_external_lumo_and_vaadin_tokens(self):
        report = self.check({
            "components.css": (
                ".a { color: var(--lumo-body-text-color); "
                "padding: var(--vaadin-padding); }"
            ),
        })

        self.assertEqual([], report.errors)

    def test_ignores_references_inside_comments(self):
        report = self.check({
            "components.css": "/* color: var(--missing); */\n.a { color: red; }\n",
        })

        self.assertEqual([], report.errors)

    def test_reports_reference_that_only_has_a_fallback(self):
        report = self.check({
            "components.css": ".a { color: var(--missing, red); }\n",
        })

        self.assertEqual(1, len(report.errors))
        self.assertIn("--missing", report.errors[0])

    def test_accepts_declaration_without_trailing_semicolon(self):
        report = self.check({
            "tokens.css": ":root { --md3-spacing-s: 12px }",
            "utilities.css": ".a { margin: var(--md3-spacing-s); }",
        })

        self.assertEqual([], report.errors)

    def test_warns_when_theme_directory_is_missing(self):
        report = Report()
        check_css_references(report, Path("/nonexistent/theme"))

        self.assertEqual([], report.errors)
        self.assertEqual(1, len(report.warnings))


if __name__ == "__main__":
    unittest.main()
