#!/usr/bin/env python3
"""Testes do lint de direcionalidade (lint_logical_css.py)."""

import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from lint_logical_css import find_violations  # noqa: E402


class FindViolationsTest(unittest.TestCase):

    def test_accepts_logical_properties(self):
        css = """
        .a {
            margin-inline-start: 8px;
            padding-inline-end: 4px;
            border-inline-start: 1px solid red;
            inset-inline-start: 0;
            text-align: start;
        }
        """
        self.assertEqual([], find_violations(css))

    def test_rejects_physical_margin_with_line(self):
        css = ".a {\n  margin-left: 8px;\n}\n"
        self.assertEqual([(2, "margin-left: 8px")], find_violations(css))

    def test_rejects_physical_border_and_padding(self):
        css = """
        .a {
            border-right: 1px solid red;
            padding-left: 2px;
        }
        """
        self.assertEqual(
            [(3, "border-right: 1px solid red"), (4, "padding-left: 2px")],
            find_violations(css),
        )

    def test_rejects_left_and_right_properties(self):
        css = ".a { left: 0; right: 10%; }\n"
        self.assertEqual(
            [(1, "left: 0"), (1, "right: 10%")], find_violations(css)
        )

    def test_rejects_physical_text_align(self):
        css = ".a { text-align: right; }\n.b { text-align: left; }\n"
        self.assertEqual(
            [(1, "text-align: right"), (2, "text-align: left")],
            find_violations(css),
        )

    def test_rejects_physical_corner_radius(self):
        css = ".a { border-top-left-radius: 4px; }\n"
        self.assertEqual(
            [(1, "border-top-left-radius: 4px")], find_violations(css)
        )

    def test_ignores_comments(self):
        css = "/* margin-left: 8px; */\n.a { margin-inline-start: 8px; }\n"
        self.assertEqual([], find_violations(css))

    def test_ignores_non_directional_properties(self):
        css = ".a { margin-top: 1px; padding-bottom: 2px; text-align: center; }\n"
        self.assertEqual([], find_violations(css))


if __name__ == "__main__":
    unittest.main()
