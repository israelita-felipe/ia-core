#!/usr/bin/env python3
"""
Closed-Loop TDD Engine

Implements budget-bounded generation loop with diagnostic feedback per SGRM Algorithm 1:
- Generator produces candidates
- Validator (V_stat, V_test, V_contract, V_arch) validates
- On failure: diagnostics fed back as corrective context
- On budget exhaustion: safe escalation to human governance
"""

from __future__ import annotations

import argparse
import json
import subprocess
import sys
import time
from dataclasses import dataclass, asdict
from pathlib import Path
from typing import Any


@dataclass
class GenerationAttempt:
    iteration: int
    candidate_code: str
    files_modified: list[str]
    timestamp: str


@dataclass
class ValidationResult:
    passed: bool
    diagnostics: list[dict[str, Any]]
    validator_output: dict[str, Any]


@dataclass
class LoopState:
    task_id: str
    spec_elements: list[str]
    budget: int
    iterations_used: int
    attempts: list[GenerationAttempt]
    diagnostics_history: list[list[dict[str, Any]]]
    escalated: bool
    escalation_reason: str | None
    final_result: str | None  # "passed", "escalated", "budget_exhausted"


# Budget per complexity (from spec)
COMPLEXITY_BUDGET = {
    "baixa": 3,
    "media": 5,
    "alta": 10,
    "critica": 15,
}


class ClosedLoopTDDEngine:
    def __init__(self, root: Path, task_id: str, complexity: str = "media", config: dict[str, Any] | None = None):
        self.root = root.resolve()
        self.task_id = task_id
        self.complexity = complexity
        self.budget = config.get("budget", COMPLEXITY_BUDGET.get(complexity, 5)) if config else COMPLEXITY_BUDGET.get(complexity, 5)
        self.config = config or {}
        
        self.state = LoopState(
            task_id=task_id,
            spec_elements=[],
            budget=self.budget,
            iterations_used=0,
            attempts=[],
            diagnostics_history=[],
            escalated=False,
            escalation_reason=None,
            final_result=None
        )

    def run(self, spec_elements: list[str], initial_context: str = "") -> LoopState:
        """Run the closed-loop TDD cycle."""
        self.state.spec_elements = spec_elements
        
        print(f"[TDD Loop] Task: {self.task_id}, Budget: {self.budget}, Complexity: {self.complexity}")
        print(f"[TDD Loop] Spec elements: {len(spec_elements)}")
        
        context = initial_context
        
        for iteration in range(1, self.budget + 1):
            self.state.iterations_used = iteration
            print(f"\n[TDD Loop] Iteration {iteration}/{self.budget}")
            
            # Step 1: Generate candidate (Red phase - write failing test first)
            candidate = self._generate_candidate(iteration, context, spec_elements)
            
            # Step 2: Validate (Green phase - run validator)
            validation = self._validate_candidate(candidate)
            
            # Record attempt
            attempt = GenerationAttempt(
                iteration=iteration,
                candidate_code=candidate.get("code", ""),
                files_modified=candidate.get("files", []),
                timestamp=time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime())
            )
            self.state.attempts.append(attempt)
            self.state.diagnostics_history.append(validation.diagnostics)
            
            if validation.passed:
                print(f"[TDD Loop] ✓ Validation PASSED on iteration {iteration}")
                self.state.final_result = "passed"
                return self.state
            
            # Step 3: Diagnostic feedback (Red → Green → Refactor)
            print(f"[TDD Loop] ✗ Validation FAILED: {len(validation.diagnostics)} diagnostics")
            for diag in validation.diagnostics:
                print(f"  [{diag['severity']}] {diag['rule']} @ {diag['location']}: {diag['message']}")
            
            # Feed diagnostics back as corrective context
            context = self._build_corrective_context(context, validation.diagnostics, iteration)
            
            # Check if we should continue or escalate
            if iteration == self.budget:
                print(f"[TDD Loop] Budget exhausted ({self.budget} iterations)")
                self._escalate("budget_exhausted", f"Validation failed after {self.budget} iterations")
                self.state.final_result = "budget_exhausted"
                return self.state
        
        return self.state

    def _generate_candidate(self, iteration: int, context: str, spec_elements: list[str]) -> dict[str, Any]:
        """
        Generate candidate implementation.
        In a real implementation, this would call an LLM/code generator.
        For now, returns a placeholder that would be replaced by actual generation.
        """
        # This is where the Generator (G) would be called
        # For the harness, we simulate by returning the task context
        return {
            "code": f"# Iteration {iteration} candidate for {self.task_id}",
            "files": [],
            "context_used": context[:500] if context else ""
        }

    def _validate_candidate(self, candidate: dict[str, Any]) -> ValidationResult:
        """Run the deterministic validator (V_stat, V_test, V_contract, V_arch)."""
        try:
            result = subprocess.run(
                [
                    "python3", "scripts/validator.py",
                    "--root", str(self.root),
                    "--json"
                ],
                cwd=self.root,
                capture_output=True,
                text=True,
                timeout=300
            )
            
            # Find JSON output in stdout (skip progress messages)
            stdout = result.stdout.strip()
            json_start = stdout.find('{')
            if json_start >= 0:
                json_str = stdout[json_start:]
                output = json.loads(json_str)
            else:
                return ValidationResult(
                    passed=False,
                    diagnostics=[{
                        "component": "VALIDATOR",
                        "rule": "VALIDATOR_NO_JSON",
                        "location": "scripts/validator.py",
                        "message": f"Validator produced no JSON output: {stdout[:200]}",
                        "severity": "ERROR"
                    }],
                    validator_output={}
                )
            
            if result.returncode == 0 and output.get("all_passed"):
                all_diagnostics = []
                for r in output["results"]:
                    all_diagnostics.extend(r["diagnostics"])
                
                return ValidationResult(
                    passed=True,
                    diagnostics=all_diagnostics,
                    validator_output=output
                )
            else:
                all_diagnostics = []
                for r in output.get("results", []):
                    all_diagnostics.extend(r["diagnostics"])
                
                return ValidationResult(
                    passed=False,
                    diagnostics=all_diagnostics,
                    validator_output=output
                )
        except json.JSONDecodeError as e:
            return ValidationResult(
                passed=False,
                diagnostics=[{
                    "component": "VALIDATOR",
                    "rule": "VALIDATOR_JSON_PARSE_ERROR",
                    "location": "scripts/validator.py",
                    "message": f"Validator JSON parse error: {e}",
                    "severity": "ERROR"
                }],
                validator_output={}
            )
        except Exception as e:
            return ValidationResult(
                passed=False,
                diagnostics=[{
                    "component": "VALIDATOR",
                    "rule": "VALIDATOR_EXCEPTION",
                    "location": "scripts/validator.py",
                    "message": f"Validator exception: {e}",
                    "severity": "ERROR"
                }],
                validator_output={}
            )

    def _build_corrective_context(self, previous_context: str, diagnostics: list[dict], iteration: int) -> str:
        """Build corrective context from validation diagnostics for next iteration."""
        if not diagnostics:
            return previous_context
        
        # Group diagnostics by component
        by_component = {}
        for d in diagnostics:
            comp = d.get("component", "UNKNOWN")
            if comp not in by_component:
                by_component[comp] = []
            by_component[comp].append(d)
        
        # Build structured feedback
        feedback = f"\n=== CORRECTIVE FEEDBACK (Iteration {iteration}) ===\n"
        feedback += f"Previous context:\n{previous_context[-1000:] if previous_context else '(none)'}\n\n"
        feedback += "VALIDATION FAILURES TO FIX:\n"
        
        for comp, diags in by_component.items():
            feedback += f"\n--- {comp} ---\n"
            for d in diags:
                feedback += f"  [{d['severity']}] {d['rule']} @ {d['location']}\n"
                feedback += f"    {d['message']}\n"
                if d.get('suggestion'):
                    feedback += f"    → Suggestion: {d['suggestion']}\n"
        
        feedback += "\n=== END FEEDBACK ===\n"
        
        # Combine with previous context (keep last 3 iterations of feedback)
        combined = previous_context + "\n" + feedback
        return combined[-8000:]  # Limit context size

    def _escalate(self, reason: str, details: str):
        """Escalate to human governance."""
        self.state.escalated = True
        self.state.escalation_reason = reason
        print(f"\n[TDD Loop] ⚠ ESCALATION: {reason}")
        print(f"  Details: {details}")
        print(f"  History: {len(self.state.attempts)} attempts, {sum(len(d) for d in self.state.diagnostics_history)} total diagnostics")
        
        # Generate escalation report
        self._generate_escalation_report()

    def _generate_escalation_report(self):
        """Generate detailed escalation report for human governance."""
        report = {
            "task_id": self.task_id,
            "budget": self.budget,
            "iterations_used": self.state.iterations_used,
            "spec_elements": self.state.spec_elements,
            "attempts": [asdict(a) for a in self.state.attempts],
            "diagnostics_history": self.state.diagnostics_history,
            "escalation_reason": self.state.escalation_reason,
            "timestamp": time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime())
        }
        
        # Save to file
        report_path = self.root / f"escalation-report-{self.task_id}-{int(time.time())}.json"
        with open(report_path, "w") as f:
            json.dump(report, f, indent=2, ensure_ascii=False)
        
        print(f"[TDD Loop] Escalation report saved: {report_path}")


def main() -> int:
    parser = argparse.ArgumentParser(description="Closed-Loop TDD Engine")
    parser.add_argument("--root", type=Path, default=Path.cwd(), help="Project root")
    parser.add_argument("--task-id", required=True, help="Task ID (T-NNN)")
    parser.add_argument("--complexity", choices=["baixa", "media", "alta", "critica"], default="media")
    parser.add_argument("--budget", type=int, help="Override budget")
    parser.add_argument("--spec-elements", nargs="+", help="Spec element IDs to implement")
    parser.add_argument("--config", type=Path, help="Config JSON file")
    parser.add_argument("--initial-context", type=str, default="", help="Initial context for generation")
    parser.add_argument("--json", action="store_true", help="Output final state as JSON")
    args = parser.parse_args()

    config = {}
    if args.config and args.config.exists():
        with open(args.config) as f:
            config = json.load(f)
    
    if args.budget:
        config["budget"] = args.budget

    engine = ClosedLoopTDDEngine(args.root.resolve(), args.task_id, args.complexity, config)
    
    spec_elements = args.spec_elements or [f"SPEC-{args.task_id}"]
    
    final_state = engine.run(spec_elements, args.initial_context)
    
    if args.json:
        print(json.dumps(asdict(final_state), indent=2, ensure_ascii=False))
    
    # Exit code: 0 = passed, 1 = escalated/budget_exhausted
    if final_state.final_result == "passed":
        return 0
    else:
        return 1


if __name__ == "__main__":
    sys.exit(main())