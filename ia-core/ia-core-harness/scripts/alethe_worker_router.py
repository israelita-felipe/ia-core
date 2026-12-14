#!/usr/bin/env python3
"""
Alethe Worker Specialization Router for ia-core-harness

Extends the global Alethe configuration with worker specialization routing
for Navigator, Editor, QA-Engineer, Executor personas.
"""

from __future__ import annotations

import argparse
import json
import os
import sys
from pathlib import Path
from typing import Any


WORKER_SPECIALIZATIONS = {
    "navigator": {
        "description": "Code exploration: code_search, go_to_definition, call_graph, impact_analysis",
        "tools": ["code_search", "go_to_definition", "call_graph", "impact_analysis", "traceability_query"],
        "model_preference": "codex",  # Good for read-only exploration
        "task_types": ["exploration", "code_search", "impact_analysis", "spec_mapping"],
        "blast_radius_awareness": True,
        "constitutional_checks": True,
    },
    "editor": {
        "description": "Code modification: auto_repair_editor, code_search, open_file, refactor_tools, tdd_runner",
        "tools": ["auto_repair_editor", "code_search", "open_file", "refactor_tools", "tdd_runner", "pattern_applier", "constitutional_check"],
        "model_preference": "claude",  # Good for code generation
        "task_types": ["implementation", "code_generation", "refactoring", "tdd"],
        "blast_radius_awareness": True,
        "constitutional_checks": True,
        "tdd_mode": "red_green_refactor",
    },
    "qa-engineer": {
        "description": "Quality validation: test_executor, static_analyzer, contract_checker, mutation_tester",
        "tools": ["test_executor", "static_analyzer", "contract_checker", "mutation_tester", "blast_radius_gate", "evidence_pack_validator", "traceability_verifier", "constitutional_check"],
        "model_preference": "codex",  # Good for test execution
        "task_types": ["validation", "test_execution", "static_analysis", "contract_check", "gate_verification"],
        "blast_radius_awareness": True,
        "constitutional_checks": True,
        "validation_components": ["V_stat", "V_test", "V_contract", "V_arch"],
    },
    "executor": {
        "description": "Sandboxed execution: sandboxed_test_runner, container_pool_manager, secret_scanner",
        "tools": ["sandboxed_test_runner", "container_pool_manager", "secret_scanner", "coverage_collector", "database_provisioner", "resource_monitor"],
        "model_preference": "codex",  # Good for execution orchestration
        "task_types": ["execution", "test_execution_in_sandbox", "mutation_testing", "integration_testing"],
        "blast_radius_awareness": True,
        "constitutional_checks": False,
        "isolation": "testcontainers_docker",
    },
}

TASK_TYPE_TO_SPECIALIZATION = {
    "exploration": "navigator",
    "code_search": "navigator",
    "impact_analysis": "navigator",
    "spec_mapping": "navigator",
    "implementation": "editor",
    "code_generation": "editor",
    "refactoring": "editor",
    "tdd": "editor",
    "validation": "qa-engineer",
    "test_execution": "qa-engineer",
    "static_analysis": "qa-engineer",
    "contract_check": "qa-engineer",
    "gate_verification": "qa-engineer",
    "execution": "executor",
    "test_execution_in_sandbox": "executor",
    "mutation_testing": "executor",
    "integration_testing": "executor",
}


def get_specialization_for_task(task_type: str) -> str:
    """Get the appropriate worker specialization for a task type."""
    return TASK_TYPE_TO_SPECIALIZATION.get(task_type, "editor")


def get_specialization_config(specialization: str) -> dict[str, Any]:
    """Get the full configuration for a specialization."""
    return WORKER_SPECIALIZATIONS.get(specialization, WORKER_SPECIALIZATIONS["editor"])


def generate_alethe_worker_config() -> dict[str, Any]:
    """Generate Alethe worker configuration for ia-core-harness."""
    config = {
        "version": "1.0",
        "project": "ia-core-harness",
        "worker_specializations": {},
        "routing_rules": {
            "default_specialization": "editor",
            "task_type_mapping": TASK_TYPE_TO_SPECIALIZATION,
        },
        "blast_radius_gates": {
            "HARD": {"requires_human_approval": True, "blocks_auto_merge": True},
            "SOFT": {"requires_async_review": True, "allows_auto_merge_with_monitoring": True},
            "AUTO": {"engine_policy_approval": True, "allows_auto_merge": True},
        },
        "constitutional_checks_integration": True,
        "heterogeneous_models": {
            "planner": "gemini",
            "navigator": "codex",
            "editor": "claude",
            "qa_engineer": "codex",
            "executor": "codex",
        }
    }
    
    for spec_id, spec in WORKER_SPECIALIZATIONS.items():
        config["worker_specializations"][spec_id] = {
            "description": spec["description"],
            "tools": spec["tools"],
            "model_preference": spec["model_preference"],
            "task_types": spec["task_types"],
            "blast_radius_awareness": spec["blast_radius_awareness"],
            "constitutional_checks": spec["constitutional_checks"],
        }
        if "tdd_mode" in spec:
            config["worker_specializations"][spec_id]["tdd_mode"] = spec["tdd_mode"]
        if "validation_components" in spec:
            config["worker_specializations"][spec_id]["validation_components"] = spec["validation_components"]
        if "isolation" in spec:
            config["worker_specializations"][spec_id]["isolation"] = spec["isolation"]
    
    return config


def main() -> int:
    parser = argparse.ArgumentParser(description="Generate Alethe worker specialization config for ia-core-harness")
    parser.add_argument("--output", type=Path, help="Output file path")
    parser.add_argument("--json", action="store_true", help="Output JSON to stdout")
    parser.add_argument("--show-specialization", type=str, help="Show config for specific specialization")
    args = parser.parse_args()
    
    if args.show_specialization:
        spec = args.show_specialization
        if spec in WORKER_SPECIALIZATIONS:
            config = get_specialization_config(spec)
            print(json.dumps(config, indent=2, ensure_ascii=False))
        else:
            print(f"Unknown specialization: {spec}", file=sys.stderr)
            print(f"Available: {list(WORKER_SPECIALIZATIONS.keys())}", file=sys.stderr)
        return 0
    
    config = generate_alethe_worker_config()
    
    if args.json:
        print(json.dumps(config, indent=2, ensure_ascii=False))
    else:
        print(json.dumps(config, indent=2, ensure_ascii=False))
    
    if args.output:
        with open(args.output, "w", encoding="utf-8") as f:
            json.dump(config, f, indent=2, ensure_ascii=False)
        print(f"Config saved to {args.output}", file=sys.stderr)
    
    return 0


if __name__ == "__main__":
    sys.exit(main())