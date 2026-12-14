#!/usr/bin/env python3
"""
Apply Alethe Worker Specialization Config to Global Alethe

This script applies the ia-core-harness worker specialization config
to the global Alethe configuration.
"""

from __future__ import annotations

import argparse
import json
import os
import shutil
import sys
from pathlib import Path
from typing import Any


def get_global_aleth_config_dir() -> Path:
    """Get the global Alethe config directory."""
    config_home = os.environ.get("XDG_CONFIG_HOME")
    if config_home:
        return Path(config_home) / "alethe"
    return Path.home() / ".config" / "alethe"


def load_global_policy(config_dir: Path) -> dict[str, Any]:
    """Load the global Alethe policy."""
    policy_path = config_dir / "policy.json"
    if policy_path.exists():
        with open(policy_path, encoding="utf-8") as f:
            return json.load(f)
    return {}


def save_global_policy(config_dir: Path, policy: dict[str, Any]) -> None:
    """Save the global Alethe policy."""
    policy_path = config_dir / "policy.json"
    with open(policy_path, "w", encoding="utf-8") as f:
        json.dump(policy, f, indent=2, ensure_ascii=False)


def apply_worker_specialization(project_config_path: Path, config_dir: Path) -> bool:
    """Apply worker specialization config to global Alethe policy."""
    
    # Load project-specific config
    with open(project_config_path, encoding="utf-8") as f:
        project_config = json.load(f)
    
    # Load global policy
    policy = load_global_policy(config_dir)
    if not policy:
        policy = {}
    
    # Ensure policy has required structure
    if "version" not in policy:
        policy["version"] = 1
    
    # Add worker specialization extension
    if "extensions" not in policy:
        policy["extensions"] = {}
    
    policy["extensions"]["ia-core-harness"] = {
        "version": project_config["version"],
        "worker_specializations": project_config["worker_specializations"],
        "routing_rules": project_config["routing_rules"],
        "blast_radius_gates": project_config["blast_radius_gates"],
        "constitutional_checks_integration": project_config["constitutional_checks_integration"],
        "heterogeneous_models": project_config["heterogeneous_models"],
        "applied_at": "2026-12-09T22:30:00Z"
    }
    
    # Save updated policy
    save_global_policy(config_dir, policy)
    
    print(f"[OK] Applied ia-core-harness worker specialization to global Alethe config")
    print(f"  Config dir: {config_dir}")
    print(f"  Extensions: ia-core-harness")
    
    return True


def main() -> int:
    parser = argparse.ArgumentParser(description="Apply ia-core-harness worker specialization to global Alethe")
    parser.add_argument("--project-config", type=Path, 
                       default=Path("/home/israel/git/ia-core-apps/ia-core/ia-core-harness/.agents/alethe-worker-config.json"),
                       help="Path to project Alethe worker config")
    parser.add_argument("--config-dir", type=Path,
                       default=None,
                       help="Global Alethe config directory (default: XDG_CONFIG_HOME/alethe or ~/.config/alethe)")
    parser.add_argument("--dry-run", action="store_true", help="Show what would be applied without saving")
    args = parser.parse_args()
    
    config_dir = args.config_dir or get_global_aleth_config_dir()
    
    if not config_dir.exists():
        print(f"[ERRO] Global Alethe config directory not found: {config_dir}", file=sys.stderr)
        print("Run 'alethe doctor' first to initialize global config", file=sys.stderr)
        return 1
    
    if not args.project_config.exists():
        print(f"[ERRO] Project config not found: {args.project_config}", file=sys.stderr)
        return 1
    
    if args.dry_run:
        with open(args.project_config, encoding="utf-8") as f:
            project_config = json.load(f)
        print("[DRY RUN] Would apply the following extension to global Alethe policy:")
        print(json.dumps({"extensions": {"ia-core-harness": project_config}}, indent=2, ensure_ascii=False))
        return 0
    
    try:
        apply_worker_specialization(args.project_config, config_dir)
        return 0
    except Exception as e:
        print(f"[ERRO] Failed to apply worker specialization: {e}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    import sys
    sys.exit(main())