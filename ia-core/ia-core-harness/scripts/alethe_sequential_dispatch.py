#!/usr/bin/env python3
"""
Synchronous Sequential Dispatch via Alethe

Implements the Navigator → Editor → QA-Engineer → Executor flow
with context passing between workers and blast radius gate enforcement.
"""

from __future__ import annotations

import argparse
import json
import os
import subprocess
import sys
import time
from dataclasses import dataclass, asdict
from pathlib import Path
from typing import Any


@dataclass
class WorkerResult:
    worker: str
    success: bool
    output: dict[str, Any]
    duration_ms: int
    error: str | None = None


@dataclass
class DispatchContext:
    task_id: str
    change_name: str
    spec_elements: list[str]
    blast_radius: str
    loop_budget: int
    initial_context: str = ""


class AletheDispatcher:
    def __init__(self, root: Path, config: dict[str, Any] | None = None):
        self.root = root.resolve()
        self.config = config or {}
        self.worker_specializations = self._load_worker_specializations()
    
    def _load_worker_specializations(self) -> dict[str, Any]:
        """Load worker specializations from project Alethe config."""
        config_path = self.root / ".agents" / "alethe-worker-config.json"
        if config_path.exists():
            with open(config_path, encoding="utf-8") as f:
                return json.load(f).get("worker_specializations", {})
        return {}
    
    def _run_aleth_worker(self, worker_type: str, brief: str, context: str, 
                          classification: str = "media", timeout: int = 600) -> WorkerResult:
        """Run a specialized worker via Alethe global dispatch."""
        start = time.time()
        
        # Prepare the Alethe command
        # In passive mode, we use the global Alethe runner
        config_home = Path(os.environ.get("XDG_CONFIG_HOME", Path.home() / ".config"))
        runner = Path.home() / ".agents" / "skills" / "alethe" / "scripts" / "orchestrate.py"
        
        if not runner.exists():
            return WorkerResult(
                worker=worker_type,
                success=False,
                output={},
                duration_ms=int((time.time() - start) * 1000),
                error=f"Alethe runner not found: {runner}"
            )
        
        # Build the task description for the specialized worker
        task_description = f"""
Worker Type: {worker_type}
Task: {brief}
Context: {context}
Classification: {classification}
Blast Radius Awareness: Required
Constitutional Checks: Required (inline)
"""
        
        try:
            result = subprocess.run(
                [
                    sys.executable, str(runner),
                    "run",
                    "--task", task_description,
                    "--classification", classification,
                    "--json"
                ],
                cwd=self.root,
                capture_output=True,
                text=True,
                timeout=timeout,
                env={**os.environ, "XDG_CONFIG_HOME": str(config_home)}
            )
            
            duration = int((time.time() - start) * 1000)
            
            if result.returncode == 0:
                try:
                    output = json.loads(result.stdout)
                    return WorkerResult(
                        worker=worker_type,
                        success=True,
                        output=output,
                        duration_ms=duration
                    )
                except json.JSONDecodeError:
                    return WorkerResult(
                        worker=worker_type,
                        success=True,
                        output={"raw_output": result.stdout},
                        duration_ms=duration
                    )
            else:
                return WorkerResult(
                    worker=worker_type,
                    success=False,
                    output={},
                    duration_ms=duration,
                    error=f"Alethe worker {worker_type} failed: {result.stderr}"
                )
        except subprocess.TimeoutExpired:
            return WorkerResult(
                worker=worker_type,
                success=False,
                output={},
                duration_ms=int((time.time() - start) * 1000),
                error=f"Worker {worker_type} timed out after {timeout}s"
            )
        except Exception as e:
            return WorkerResult(
                worker=worker_type,
                success=False,
                output={},
                duration_ms=int((time.time() - start) * 1000),
                error=f"Worker {worker_type} exception: {e}"
            )
    
    def dispatch_sequential(self, ctx: DispatchContext) -> list[WorkerResult]:
        """
        Dispatch workers in sequential order: Navigator → Editor → QA-Engineer → Executor
        with context passing between each step.
        """
        results = []
        current_context = ctx.initial_context
        
        # Step 1: Navigator - Code Exploration
        print(f"[Dispatch] Step 1/4: Navigator - Code Exploration for {ctx.task_id}")
        nav_brief = f"Explore codebase for {ctx.task_id}: map spec elements {ctx.spec_elements} to code, identify callers, extract patterns"
        nav_result = self._run_aleth_worker(
            "navigator",
            nav_brief,
            current_context,
            classification=ctx.blast_radius.lower()
        )
        results.append(nav_result)
        
        if not nav_result.success:
            print(f"[Dispatch] Navigator failed: {nav_result.error}")
            return results
        
        # Update context with Navigator findings
        current_context = self._update_context(current_context, "navigator", nav_result.output)
        
        # Step 2: Editor - Implementation
        print(f"[Dispatch] Step 2/4: Editor - Implementation for {ctx.task_id}")
        edit_brief = f"Implement {ctx.task_id} based on Navigator findings. Spec elements: {ctx.spec_elements}. Loop budget: {ctx.loop_budget}. Blast radius: {ctx.blast_radius}"
        edit_result = self._run_aleth_worker(
            "editor",
            edit_brief,
            current_context,
            classification=ctx.blast_radius.lower()
        )
        results.append(edit_result)
        
        if not edit_result.success:
            print(f"[Dispatch] Editor failed: {edit_result.error}")
            return results
        
        # Update context with Editor output
        current_context = self._update_context(current_context, "editor", edit_result.output)
        
        # Step 3: QA-Engineer - Validation
        print(f"[Dispatch] Step 3/4: QA-Engineer - Validation for {ctx.task_id}")
        qa_brief = f"Validate {ctx.task_id} implementation. Run validator.py (V_stat, V_test, V_contract, V_arch). Check blast radius gates ({ctx.blast_radius}). Verify evidence pack criteria."
        qa_result = self._run_aleth_worker(
            "qa-engineer",
            qa_brief,
            current_context,
            classification=ctx.blast_radius.lower()
        )
        results.append(qa_result)
        
        if not qa_result.success:
            print(f"[Dispatch] QA-Engineer failed: {qa_result.error}")
            return results
        
        # Update context with QA findings
        current_context = self._update_context(current_context, "qa-engineer", qa_result.output)
        
        # Step 4: Executor - Sandboxed Test Execution
        print(f"[Dispatch] Step 4/4: Executor - Sandboxed Test Execution for {ctx.task_id}")
        exec_brief = f"Execute tests for {ctx.task_id} in sandboxed environment (Testcontainers). Collect coverage, mutation score. Return results for evidence pack."
        exec_result = self._run_aleth_worker(
            "executor",
            exec_brief,
            current_context,
            classification=ctx.blast_radius.lower()
        )
        results.append(exec_result)
        
        return results
    
    def _update_context(self, current_context: str, worker: str, output: dict[str, Any]) -> str:
        """Update context with worker output for next worker."""
        summary = f"\n=== {worker.upper()} OUTPUT ===\n"
        if isinstance(output, dict):
            for key, value in output.items():
                if isinstance(value, (str, int, float, bool)):
                    summary += f"{key}: {value}\n"
                elif isinstance(value, list):
                    summary += f"{key}: {len(value)} items\n"
                elif isinstance(value, dict):
                    summary += f"{key}: {{dict with {len(value)} keys}}\n"
        return current_context + summary + "\n"
    
    def enforce_blast_radius_gate(self, blast_radius: str, ctx: DispatchContext) -> bool:
        """Enforce blast radius gate before allowing worker execution."""
        if blast_radius == "HARD":
            # HARD requires explicit human approval
            approval_path = self.root / "state.json"
            if approval_path.exists():
                with open(approval_path, encoding="utf-8") as f:
                    state = json.load(f)
                change_state = state.get("change_tracking", {}).get("changes", {}).get(ctx.change_name, {})
                blast_gates = change_state.get("blast_radius_gates", {})
                approval = blast_gates.get("approval", {})
                if not approval.get("approved", False):
                    print(f"[Gate] HARD gate: Human approval required for {ctx.task_id}")
                    print(f"[Gate] Approval status: {approval}")
                    return False
            print(f"[Gate] HARD gate check passed for {ctx.task_id}")
            return True
        
        elif blast_radius == "SOFT":
            # SOFT requires async review request
            print(f"[Gate] SOFT gate: Async review requested for {ctx.task_id}")
            # Record review request in state.json
            self._record_soft_review(ctx)
            return True
        
        elif blast_radius == "AUTO":
            # AUTO proceeds under engine policy
            print(f"[Gate] AUTO gate: Engine policy approval for {ctx.task_id}")
            return True
        
        return False
    
    def _record_soft_review(self, ctx: DispatchContext):
        """Record SOFT gate async review request in state.json."""
        state_path = self.root / "state.json"
        if state_path.exists():
            with open(state_path, encoding="utf-8") as f:
                state = json.load(f)
            
            change_state = state.get("change_tracking", {}).get("changes", {}).get(ctx.change_name, {})
            blast_gates = change_state.get("blast_radius_gates", {})
            
            if "async_review" not in blast_gates:
                blast_gates["async_review"] = {}
            
            blast_gates["async_review"][ctx.task_id] = {
                "requested_at": time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime()),
                "status": "PENDING",
                "reviewer": "TBD"
            }
            
            state["change_tracking"]["updated_at"] = time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime())
            
            with open(state_path, "w", encoding="utf-8") as f:
                json.dump(state, f, ensure_ascii=False, indent=2)


def main() -> int:
    parser = argparse.ArgumentParser(description="Synchronous Sequential Dispatch via Alethe")
    parser.add_argument("--root", type=Path, default=Path.cwd(), help="Project root")
    parser.add_argument("--task-id", required=True, help="Task ID (T-NNN)")
    parser.add_argument("--change", required=True, help="Change name")
    parser.add_argument("--spec-elements", nargs="+", required=True, help="Spec element IDs")
    parser.add_argument("--blast-radius", choices=["HARD", "SOFT", "AUTO"], required=True)
    parser.add_argument("--loop-budget", type=int, default=5, help="Loop budget")
    parser.add_argument("--initial-context", type=str, default="", help="Initial context")
    parser.add_argument("--json", action="store_true", help="Output JSON")
    args = parser.parse_args()
    
    root = args.root.resolve()
    config_home = Path(os.environ.get("XDG_CONFIG_HOME", Path.home() / ".config"))
    
    ctx = DispatchContext(
        task_id=args.task_id,
        change_name=args.change,
        spec_elements=args.spec_elements,
        blast_radius=args.blast_radius,
        loop_budget=args.loop_budget,
        initial_context=args.initial_context
    )
    
    dispatcher = AletheDispatcher(root)
    
    # Enforce blast radius gate before dispatch
    if not dispatcher.enforce_blast_radius_gate(args.blast_radius, ctx):
        print(f"[Gate] Blast radius gate blocked dispatch for {args.task_id}")
        return 1
    
    print(f"[Dispatch] Starting sequential dispatch for {args.task_id} (blast_radius={args.blast_radius})")
    results = dispatcher.dispatch_sequential(ctx)
    
    # Summary
    all_success = all(r.success for r in results)
    total_duration = sum(r.duration_ms for r in results)
    
    print(f"\n[Dispatch] Complete: {'SUCCESS' if all_success else 'FAILED'} in {total_duration}ms")
    for r in results:
        status = "OK" if r.success else "FAIL"
        print(f"  [{status}] {r.worker}: {r.duration_ms}ms")
        if r.error:
            print(f"       Error: {r.error}")
    
    if args.json:
        output = {
            "task_id": args.task_id,
            "change": args.change,
            "blast_radius": args.blast_radius,
            "all_success": all_success,
            "total_duration_ms": total_duration,
            "results": [asdict(r) for r in results]
        }
        print(json.dumps(output, indent=2, ensure_ascii=False))
    
    return 0 if all_success else 1


if __name__ == "__main__":
    import time
    sys.exit(main())