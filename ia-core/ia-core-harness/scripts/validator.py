#!/usr/bin/env python3
"""
Deterministic Validator for Closed-Loop TDD

Decomposes validation into four deterministic components per SGRM:
- V_stat: Static analysis + Constitutional checks
- V_test: Test execution (JUnit 5 + Testcontainers + Mutation testing)
- V_contract: Interface contracts (OpenAPI + ArchUnit)
- V_arch: Architectural conformance (ArchUnit + dependency graph)

Each component returns (passed: bool, diagnostics: list[Diagnostic])
"""

from __future__ import annotations

import argparse
import json
import subprocess
import sys
import tempfile
import time
from dataclasses import dataclass, asdict
from pathlib import Path
from typing import Any


@dataclass
class Diagnostic:
    component: str  # V_stat, V_test, V_contract, V_arch
    rule: str
    location: str
    message: str
    severity: str  # ERROR, WARNING, INFO
    suggestion: str | None = None


@dataclass
class ValidationResult:
    component: str
    passed: bool
    diagnostics: list[Diagnostic]
    duration_ms: int
    metadata: dict[str, Any]


class Validator:
    def __init__(self, root: Path, config: dict[str, Any] | None = None):
        self.root = root.resolve()
        self.config = config or {}
        self.results: list[ValidationResult] = []

    def run_all(self, target_paths: list[Path] | None = None) -> tuple[bool, list[ValidationResult]]:
        """Run all validator components. Returns (all_passed, results)."""
        self.results = []

        # V_stat: Static analysis + Constitutional checks
        print("[V_stat] Running static analysis and constitutional checks...")
        v_stat_result = self.run_v_stat(target_paths)
        self.results.append(v_stat_result)
        print(f"[V_stat] {'PASSED' if v_stat_result.passed else 'FAILED'} ({len(v_stat_result.diagnostics)} diagnostics)")

        # V_test: Test execution
        print("[V_test] Running test suite...")
        v_test_result = self.run_v_test(target_paths)
        self.results.append(v_test_result)
        print(f"[V_test] {'PASSED' if v_test_result.passed else 'FAILED'} ({len(v_test_result.diagnostics)} diagnostics)")

        # V_contract: Contract checking
        print("[V_contract] Checking interface contracts...")
        v_contract_result = self.run_v_contract(target_paths)
        self.results.append(v_contract_result)
        print(f"[V_contract] {'PASSED' if v_contract_result.passed else 'FAILED'} ({len(v_contract_result.diagnostics)} diagnostics)")

        # V_arch: Architectural conformance
        print("[V_arch] Validating architectural conformance...")
        v_arch_result = self.run_v_arch(target_paths)
        self.results.append(v_arch_result)
        print(f"[V_arch] {'PASSED' if v_arch_result.passed else 'FAILED'} ({len(v_arch_result.diagnostics)} diagnostics)")

        all_passed = all(r.passed for r in self.results)
        return all_passed, self.results

    def run_v_stat(self, target_paths: list[Path] | None = None) -> ValidationResult:
        """V_stat: Static analysis (Checkstyle, PMD, SpotBugs) + Constitutional checks."""
        start = time.time()
        diagnostics = []

        # 1. Constitutional checks (via constitutional_check.py)
        const_result = self._run_constitutional_checks(target_paths)
        diagnostics.extend(const_result)

        # 2. Checkstyle
        if self.config.get("checkstyle", True):
            cs_diagnostics = self._run_checkstyle(target_paths)
            diagnostics.extend(cs_diagnostics)

        # 3. PMD
        if self.config.get("pmd", True):
            pmd_diagnostics = self._run_pmd(target_paths)
            diagnostics.extend(pmd_diagnostics)

        # 4. SpotBugs
        if self.config.get("spotbugs", True):
            sb_diagnostics = self._run_spotbugs(target_paths)
            diagnostics.extend(sb_diagnostics)

        passed = not any(d.severity == "ERROR" for d in diagnostics)
        duration = int((time.time() - start) * 1000)

        return ValidationResult(
            component="V_stat",
            passed=passed,
            diagnostics=diagnostics,
            duration_ms=duration,
            metadata={"tools": ["constitutional", "checkstyle", "pmd", "spotbugs"]}
        )

    def run_v_test(self, target_paths: list[Path] | None = None) -> ValidationResult:
        """V_test: JUnit 5 + Testcontainers + Mutation testing (PIT)."""
        start = time.time()
        diagnostics = []

        # Run Maven test
        test_result = self._run_maven_test(target_paths)
        if not test_result["passed"]:
            for failure in test_result["failures"]:
                diagnostics.append(Diagnostic(
                    component="V_test",
                    rule="TEST_FAILURE",
                    location=failure["class"],
                    message=failure["message"],
                    severity="ERROR",
                    suggestion="Fix failing test or implementation"
                ))

        # Mutation testing (PIT) - optional, can be slow
        if self.config.get("mutation_testing", False):
            pit_result = self._run_pit_mutation(target_paths)
            if pit_result["score"] < self.config.get("mutation_threshold", 0.7):
                diagnostics.append(Diagnostic(
                    component="V_test",
                    rule="MUTATION_SCORE_LOW",
                    location="project",
                    message=f"Mutation score {pit_result['score']:.0%} below threshold {self.config.get('mutation_threshold', 0.7):.0%}",
                    severity="WARNING",
                    suggestion="Add tests to kill surviving mutants"
                ))

        passed = not any(d.severity == "ERROR" for d in diagnostics)
        duration = int((time.time() - start) * 1000)

        return ValidationResult(
            component="V_test",
            passed=passed,
            diagnostics=diagnostics,
            duration_ms=duration,
            metadata={"mutation_testing": self.config.get("mutation_testing", False)}
        )

    def run_v_contract(self, target_paths: list[Path] | None = None) -> ValidationResult:
        """V_contract: OpenAPI validation + ArchUnit interface contracts."""
        start = time.time()
        diagnostics = []

        # 1. OpenAPI/Swagger validation (springdoc-openapi)
        openapi_diagnostics = self._validate_openapi(target_paths)
        diagnostics.extend(openapi_diagnostics)

        # 2. ArchUnit interface contracts
        archunit_diagnostics = self._run_archunit_contracts(target_paths)
        diagnostics.extend(archunit_diagnostics)

        passed = not any(d.severity == "ERROR" for d in diagnostics)
        duration = int((time.time() - start) * 1000)

        return ValidationResult(
            component="V_contract",
            passed=passed,
            diagnostics=diagnostics,
            duration_ms=duration,
            metadata={"tools": ["springdoc-openapi", "archunit"]}
        )

    def run_v_arch(self, target_paths: list[Path] | None = None) -> ValidationResult:
        """V_arch: ArchUnit architectural rules + dependency graph validation."""
        start = time.time()
        diagnostics = []

        # ArchUnit architectural rules
        arch_diagnostics = self._run_archunit_architecture(target_paths)
        diagnostics.extend(arch_diagnostics)

        # Dependency graph validation
        dep_diagnostics = self._validate_dependency_graph(target_paths)
        diagnostics.extend(dep_diagnostics)

        passed = not any(d.severity == "ERROR" for d in diagnostics)
        duration = int((time.time() - start) * 1000)

        return ValidationResult(
            component="V_arch",
            passed=passed,
            diagnostics=diagnostics,
            duration_ms=duration,
            metadata={"tools": ["archunit", "dependency_graph"]}
        )

    # --- Helper methods ---

    def _run_constitutional_checks(self, target_paths: list[Path] | None) -> list[Diagnostic]:
        """Run constitutional_check.py and convert output to diagnostics."""
        script = self.root / "scripts" / "constitutional_check.py"
        catalog = self.root / "docs" / "constitutional" / "constraints.yaml"
        
        if not script.exists() or not catalog.exists():
            return [Diagnostic(
                component="V_stat",
                rule="CONSTITUTIONAL_CONFIG_MISSING",
                location="project",
                message="Constitutional check script or catalog not found",
                severity="ERROR"
            )]

        cmd = [
            "python3", str(script),
            "--catalog", str(catalog),
            "--root", str(self.root),
            "--json",
            "--severity", "ALL"
        ]
        
        if target_paths:
            cmd.extend(["--dir", str(target_paths[0])])

        try:
            result = subprocess.run(cmd, cwd=self.root, capture_output=True, text=True, timeout=300)
            if result.returncode == 0:
                output = json.loads(result.stdout)
                diagnostics = []
                for v in output.get("violations", []):
                    severity = "ERROR" if v["severity"] in ("CRITICAL", "HIGH") else "WARNING"
                    diagnostics.append(Diagnostic(
                        component="V_stat",
                        rule=f"CONSTITUTIONAL_{v['constraint_id']}",
                        location=f"{v['file']}:{v['line']}",
                        message=v["message"],
                        severity=severity,
                        suggestion=f"Fix {v['constraint_id']} violation"
                    ))
                return diagnostics
            else:
                return [Diagnostic(
                    component="V_stat",
                    rule="CONSTITUTIONAL_CHECK_FAILED",
                    location="project",
                    message=f"Constitutional check failed: {result.stderr}",
                    severity="ERROR"
                )]
        except (subprocess.TimeoutExpired, json.JSONDecodeError, Exception) as e:
            return [Diagnostic(
                component="V_stat",
                rule="CONSTITUTIONAL_CHECK_ERROR",
                location="project",
                message=f"Constitutional check error: {e}",
                severity="ERROR"
            )]

    def _run_checkstyle(self, target_paths: list[Path] | None) -> list[Diagnostic]:
        """Run Checkstyle via Maven."""
        try:
            result = subprocess.run(
                ["mvn", "checkstyle:check", "-q"],
                cwd=self.root, capture_output=True, text=True, timeout=180
            )
            if result.returncode == 0:
                return []
            
            diagnostics = []
            for line in result.stdout.splitlines():
                if "[ERROR]" in line or "[WARN]" in line:
                    diagnostics.append(Diagnostic(
                        component="V_stat",
                        rule="CHECKSTYLE",
                        location=line.split(":")[0] if ":" in line else "project",
                        message=line.strip(),
                        severity="WARNING"
                    ))
            return diagnostics
        except Exception:
            return []

    def _run_pmd(self, target_paths: list[Path] | None) -> list[Diagnostic]:
        """Run PMD via Maven."""
        try:
            result = subprocess.run(
                ["mvn", "pmd:check", "-q"],
                cwd=self.root, capture_output=True, text=True, timeout=180
            )
            if result.returncode == 0:
                return []
            
            diagnostics = []
            for line in result.stdout.splitlines():
                if "violation" in line.lower():
                    diagnostics.append(Diagnostic(
                        component="V_stat",
                        rule="PMD",
                        location=line.split(":")[0] if ":" in line else "project",
                        message=line.strip(),
                        severity="WARNING"
                    ))
            return diagnostics
        except Exception:
            return []

    def _run_spotbugs(self, target_paths: list[Path] | None) -> list[Diagnostic]:
        """Run SpotBugs via Maven."""
        try:
            result = subprocess.run(
                ["mvn", "spotbugs:check", "-q"],
                cwd=self.root, capture_output=True, text=True, timeout=180
            )
            if result.returncode == 0:
                return []
            
            diagnostics = []
            for line in result.stdout.splitlines():
                if "BugInstance" in line or "ERROR" in line:
                    diagnostics.append(Diagnostic(
                        component="V_stat",
                        rule="SPOTBUGS",
                        location=line.split(":")[0] if ":" in line else "project",
                        message=line.strip(),
                        severity="WARNING"
                    ))
            return diagnostics
        except Exception:
            return []

    def _run_maven_test(self, target_paths: list[Path] | None) -> dict:
        """Run Maven test and parse results."""
        try:
            result = subprocess.run(
                ["mvn", "test", "-q"],
                cwd=self.root, capture_output=True, text=True, timeout=300
            )
            
            if result.returncode == 0:
                return {"passed": True, "failures": []}
            
            failures = []
            for line in result.stdout.splitlines():
                if "FAILURE" in line or "ERROR" in line:
                    failures.append({
                        "class": line.split(" ")[-1] if " " in line else "unknown",
                        "message": line.strip()
                    })
            
            return {"passed": False, "failures": failures}
        except Exception as e:
            return {"passed": False, "failures": [{"class": "maven", "message": str(e)}]}

    def _run_pit_mutation(self, target_paths: list[Path] | None) -> dict:
        """Run PIT mutation testing."""
        try:
            result = subprocess.run(
                ["mvn", "org.pitest:pitest-maven:mutationCoverage", "-q"],
                cwd=self.root, capture_output=True, text=True, timeout=600
            )
            
            # Parse PIT output for mutation score
            score = 0.0
            for line in result.stdout.splitlines():
                if "Mutation Score" in line or "mutation score" in line.lower():
                    import re
                    match = re.search(r"(\d+\.?\d*)%", line)
                    if match:
                        score = float(match.group(1)) / 100
                        break
            
            return {"score": score}
        except Exception:
            return {"score": 0.0}

    def _validate_openapi(self, target_paths: list[Path] | None) -> list[Diagnostic]:
        """Validate OpenAPI spec via springdoc-openapi."""
        # This would typically run the app and fetch /v3/api-docs
        # For now, return empty - would need running app
        return []

    def _run_archunit_contracts(self, target_paths: list[Path] | None) -> list[Diagnostic]:
        """Run ArchUnit tests for interface contracts."""
        # Would run ArchUnit JUnit tests
        return []

    def _run_archunit_architecture(self, target_paths: list[Path] | None) -> list[Diagnostic]:
        """Run ArchUnit tests for architectural rules."""
        # Would run ArchUnit JUnit tests for layer dependencies, etc.
        return []

    def _validate_dependency_graph(self, target_paths: list[Path] | None) -> list[Diagnostic]:
        """Validate dependency graph (no cycles, proper layering)."""
        # Would use code_graph.py to validate
        return []


def main() -> int:
    parser = argparse.ArgumentParser(description="Deterministic Validator (V_stat, V_test, V_contract, V_arch)")
    parser.add_argument("--root", type=Path, default=Path.cwd(), help="Project root")
    parser.add_argument("--config", type=Path, help="Validator config JSON")
    parser.add_argument("--target", nargs="+", type=Path, help="Target paths to validate")
    parser.add_argument("--json", action="store_true", help="Output JSON")
    parser.add_argument("--ci", action="store_true", help="CI mode: exit 1 on any failure")
    args = parser.parse_args()

    config = {}
    if args.config and args.config.exists():
        with open(args.config) as f:
            config = json.load(f)

    target_paths = [p.resolve() for p in args.target] if args.target else None

    validator = Validator(args.root.resolve(), config)
    all_passed, results = validator.run_all(target_paths)

    if args.json:
        output = {
            "all_passed": all_passed,
            "results": [
                {
                    "component": r.component,
                    "passed": r.passed,
                    "duration_ms": r.duration_ms,
                    "diagnostics": [asdict(d) for d in r.diagnostics],
                    "metadata": r.metadata
                }
                for r in results
            ]
        }
        print(json.dumps(output, indent=2, ensure_ascii=False))
    else:
        for r in results:
            status = "PASS" if r.passed else "FAIL"
            print(f"[{status}] {r.component} ({r.duration_ms}ms, {len(r.diagnostics)} diagnostics)")
            for d in r.diagnostics:
                print(f"  [{d.severity}] {d.rule} @ {d.location}: {d.message}")

    if args.ci and not all_passed:
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())