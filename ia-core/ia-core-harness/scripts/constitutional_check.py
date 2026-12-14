#!/usr/bin/env python3
"""
Constitutional Constraints Checker

Validates Java code against constitutional constraints catalog (CWE, LGPD, GDPR, Org policies).
Integrated as V_stat component of the deterministic validator.
"""

from __future__ import annotations

import argparse
import json
import re
import sys
import yaml
from dataclasses import dataclass, asdict
from pathlib import Path
from typing import Any


@dataclass
class Violation:
    constraint_id: str
    file: str
    line: int
    pattern: str
    severity: str
    message: str
    context: str | None = None


@dataclass
class Constraint:
    id: str
    source: str
    severity: str
    checkable: bool
    description: str
    implementation: str
    patterns: list[str]
    allowed_contexts: str
    test_case: str


class ConstitutionalChecker:
    def __init__(self, catalog_path: Path):
        self.catalog_path = catalog_path
        self.constraints = self._load_catalog()
        self.violations: list[Violation] = []

    def _load_catalog(self) -> dict[str, Constraint]:
        with open(self.catalog_path, encoding="utf-8") as f:
            data = yaml.safe_load(f)

        constraints = {}
        for key, value in data.items():
            if key in ("Metadados", "Validação", "Auditoria"):
                continue
            if isinstance(value, dict) and "id" in value:
                constraints[value["id"]] = Constraint(**value)
        return constraints

    def check_file(self, file_path: Path, root: Path) -> list[Violation]:
        """Check a single Java file against all constraints."""
        violations = []

        try:
            content = file_path.read_text(encoding="utf-8")
            lines = content.splitlines()
        except Exception as e:
            return [Violation(
                constraint_id="CONST-READ-ERROR",
                file=str(file_path.relative_to(root)),
                line=0,
                pattern="",
                severity="ERROR",
                message=f"Failed to read file: {e}"
            )]

        rel_path = str(file_path.relative_to(root))

        # Check each constraint
        for constraint in self.constraints.values():
            if not constraint.checkable:
                continue

            constraint_violations = self._check_constraint(
                constraint, lines, rel_path, content
            )
            violations.extend(constraint_violations)

        return violations

    def _check_constraint(
        self,
        constraint: Constraint,
        lines: list[str],
        rel_path: str,
        full_content: str
    ) -> list[Violation]:
        """Check a single constraint against file content."""
        violations = []

        for pattern in constraint.patterns:
            try:
                regex = re.compile(pattern, re.IGNORECASE)
            except re.error:
                continue

            for line_num, line in enumerate(lines, 1):
                if regex.search(line):
                    # Check if this is in an allowed context
                    if self._is_allowed_context(constraint, line, full_content, line_num):
                        continue

                    violations.append(Violation(
                        constraint_id=constraint.id,
                        file=rel_path,
                        line=line_num,
                        pattern=pattern,
                        severity=constraint.severity,
                        message=f"{constraint.description}: matched '{pattern}'",
                        context=line.strip()[:200]
                    ))

        return violations

    def _is_allowed_context(
        self,
        constraint: Constraint,
        line: str,
        full_content: str,
        line_num: int
    ) -> bool:
        """Check if the matched pattern is in an allowed context."""
        # Simple heuristic: check for known safe patterns around the match
        allowed_keywords = [
            "sanitize", "escape", "parametrized", "parameterized",
            "PreparedStatement", "CriteriaBuilder", "@Query",
            "SecurityUtils.", "ConsentService.", "DataSubjectPurgeable",
            "@Value(", "Environment.getProperty", "Vault", "SecretsManager",
            "structured", "Map.of", "atInfo()", "addKeyValue",
            "ErrorResponse", "v1/", "v2/", "v3/",
        ]

        # Check surrounding context (5 lines before/after)
        start = max(0, line_num - 6)
        end = min(len(full_content.splitlines()), line_num + 4)
        context = "\n".join(full_content.splitlines()[start:end])

        for keyword in allowed_keywords:
            if keyword.lower() in context.lower():
                return True

        # Constraint-specific allowed contexts
        if constraint.id == "CONST-CWE-079" and "SecurityUtils.escapeHtml" in full_content:
            return True
        if constraint.id == "CONST-CWE-089" and ("PreparedStatement" in full_content or "CriteriaBuilder" in full_content):
            return True
        if constraint.id == "CONST-CWE-798" and ("@Value(" in full_content or "Environment.getProperty" in full_content):
            return True
        if constraint.id == "CONST-ORG-003" and ("Map.of" in full_content or "atInfo()" in full_content):
            return True
        if constraint.id == "CONST-ORG-004" and "ErrorResponse" in full_content:
            return True
        if constraint.id == "CONST-ORG-005" and ("v1/" in full_content or "v2/" in full_content):
            return True

        return False

    def check_directory(self, dir_path: Path, root: Path, extensions: list[str] = None) -> list[Violation]:
        """Recursively check all files in directory."""
        if extensions is None:
            extensions = [".java", ".yml", ".yaml", ".xml", ".properties"]

        all_violations = []
        for ext in extensions:
            for file_path in dir_path.rglob(f"*{ext}"):
                if file_path.is_file():
                    violations = self.check_file(file_path, root)
                    all_violations.extend(violations)
        return all_violations


def main() -> int:
    parser = argparse.ArgumentParser(description="Constitutional Constraints Checker")
    parser.add_argument("--catalog", type=Path, default=Path("docs/constitutional/constraints.yaml"))
    parser.add_argument("--change", type=str, help="OpenSpec change name to validate")
    parser.add_argument("--files", nargs="+", type=Path, help="Specific files to check")
    parser.add_argument("--dir", type=Path, help="Directory to scan")
    parser.add_argument("--root", type=Path, default=Path.cwd(), help="Project root")
    parser.add_argument("--json", action="store_true", help="Output JSON")
    parser.add_argument("--ci", action="store_true", help="CI mode: exit 1 on CRITICAL/HIGH violations")
    parser.add_argument("--severity", choices=["CRITICAL", "HIGH", "MEDIUM", "ALL"], default="ALL")
    args = parser.parse_args()

    if not args.catalog.exists():
        print(f"[ERRO] Catalog not found: {args.catalog}", file=sys.stderr)
        return 1

    checker = ConstitutionalChecker(args.catalog)
    root = args.root.resolve()
    all_violations = []

    if args.change:
        # Scan change-related files from OpenSpec artifacts
        change_dir = root / "openspec" / "changes" / args.change
        if not change_dir.exists():
            change_dir = root / "openspec" / "changes" / "archive" / args.change

        if change_dir.exists():
            # Parse tasks.md for referenced files
            tasks_md = change_dir / "tasks.md"
            if tasks_md.exists():
                content = tasks_md.read_text(encoding="utf-8")
                file_refs = re.findall(r"`([^`]+\.(?:java|yml|yaml|xml|properties))`", content)
                for file_ref in file_refs:
                    file_path = root / file_ref
                    if file_path.exists():
                        all_violations.extend(checker.check_file(file_path, root))

    elif args.files:
        for file_path in args.files:
            abs_path = file_path if file_path.is_absolute() else root / file_path
            if abs_path.exists():
                all_violations.extend(checker.check_file(abs_path, root))
            else:
                print(f"[AVISO] File not found: {abs_path}", file=sys.stderr)

    elif args.dir:
        all_violations.extend(checker.check_directory(args.dir, root))

    else:
        # Default: scan main source directories
        for src_dir in ["src/main/java", "src/main/resources"]:
            src_path = root / src_dir
            if src_path.exists():
                all_violations.extend(checker.check_directory(src_path, root))

    # Filter by severity
    if args.severity != "ALL":
        severity_order = {"CRITICAL": 0, "HIGH": 1, "MEDIUM": 2, "LOW": 3}
        min_level = severity_order[args.severity]
        all_violations = [v for v in all_violations if severity_order.get(v.severity, 4) <= min_level]

    # Output
    if args.json:
        output = {
            "violations": [asdict(v) for v in all_violations],
            "summary": {
                "total_files_scanned": len(set(v.file for v in all_violations)),
                "violations_found": len(all_violations),
                "by_severity": {}
            }
        }
        for v in all_violations:
            output["summary"]["by_severity"][v.severity] = output["summary"]["by_severity"].get(v.severity, 0) + 1
        print(json.dumps(output, indent=2, ensure_ascii=False))
    else:
        if all_violations:
            for v in all_violations:
                print(f"[{v.severity}] {v.constraint_id} @ {v.file}:{v.line}")
                print(f"  Pattern: {v.pattern}")
                print(f"  Message: {v.message}")
                if v.context:
                    print(f"  Context: {v.context}")
                print()
        else:
            print("[OK] Nenhuma violação constitucional encontrada.")

    # CI mode
    if args.ci:
        critical_high = [v for v in all_violations if v.severity in ("CRITICAL", "HIGH")]
        if critical_high:
            print(f"[CI FALHA] {len(critical_high)} violações CRITICAL/HIGH encontradas", file=sys.stderr)
            return 1

    return 0


if __name__ == "__main__":
    import re
    sys.exit(main())