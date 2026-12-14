#!/usr/bin/env python3
"""
State.json Schema v2 Migration Script

Migrates state.json from schema_version 1 to 2, adding:
- blast_radius_gates section per change
- evidence_packs section per change
- loop_budget section per change
- ace_aee section
- harness_evolution section

Run this script after upgrading to harness v2.
"""

from __future__ import annotations

import argparse
import json
import sys
from datetime import datetime, timezone
from pathlib import Path

# Add scripts to path for blast_radius import
sys.path.insert(0, str(Path(__file__).parent))
from blast_radius import classify_blast_radius, analyze_change_files


def migrate_state(state_path: Path, dry_run: bool = False) -> tuple[bool, list[str]]:
    """
    Migrate state.json to schema_version 2.

    Returns (success, messages)
    """
    if not state_path.exists():
        return False, [f"state.json not found: {state_path}"]

    try:
        with open(state_path, encoding="utf-8") as f:
            state = json.load(f)
    except (OSError, json.JSONDecodeError) as e:
        return False, [f"Failed to read state.json: {e}"]

    # Check current schema version
    tracking = state.get("change_tracking", {})
    current_version = tracking.get("schema_version", 1)

    if current_version >= 2:
        return True, [f"Already at schema version {current_version}, no migration needed"]

    messages = [f"Migrating from schema v{current_version} to v2..."]

    # Migrate each change
    changes = tracking.get("changes", {})
    for change_name, change_data in changes.items():
        if not isinstance(change_data, dict):
            messages.append(f"  {change_name}: skipping (invalid data)")
            continue

        # Add blast_radius_gates if missing
        if "blast_radius_gates" not in change_data:
            # Try to classify from OpenSpec artifacts
            change_dir = Path("openspec/changes") / change_name
            if not change_dir.exists():
                change_dir = Path("openspec/changes/archive") / change_name

            if change_dir.exists():
                analysis = analyze_change_files(change_dir)
                result = classify_blast_radius(analysis)
                change_data["blast_radius_gates"] = {
                    "classification": result.classification,
                    "reasons": result.reasons,
                    "affected_components": result.affected_components,
                    "confidence": result.confidence,
                    "classified_at": datetime.now(timezone.utc).isoformat().replace("+00:00", "Z"),
                    "classified_by": "blast_radius.py (migration)"
                }
                messages.append(f"  {change_name}: added blast_radius_gates ({result.classification})")
            else:
                # Default for changes without artifacts
                change_data["blast_radius_gates"] = {
                    "classification": "AUTO",
                    "reasons": ["Migration default: no artifacts found for classification"],
                    "affected_components": [],
                    "confidence": 0.5,
                    "classified_at": datetime.now(timezone.utc).isoformat().replace("+00:00", "Z"),
                    "classified_by": "blast_radius.py (migration default)"
                }
                messages.append(f"  {change_name}: added blast_radius_gates (AUTO default)")

        # Add evidence_packs placeholder if missing
        if "evidence_packs" not in change_data:
            change_data["evidence_packs"] = {}
            messages.append(f"  {change_name}: added evidence_packs placeholder")

        # Add loop_budget placeholder if missing
        if "loop_budget" not in change_data:
            change_data["loop_budget"] = {}
            messages.append(f"  {change_name}: added loop_budget placeholder")

    # Add top-level sections if missing
    if "ace_aee" not in tracking:
        tracking["ace_aee"] = {}
        messages.append("  Added ace_aee section")

    if "harness_evolution" not in tracking:
        tracking["harness_evolution"] = {}
        messages.append("  Added harness_evolution section")

    # Update schema version
    tracking["schema_version"] = 2
    tracking["updated_at"] = datetime.now(timezone.utc).isoformat().replace("+00:00", "Z")

    if not dry_run:
        # Write back
        with open(state_path, "w", encoding="utf-8") as f:
            json.dump(state, f, ensure_ascii=False, indent=2)
        messages.append("Migration completed and saved.")
    else:
        messages.append("Dry run completed. No changes saved.")

    return True, messages


def main() -> int:
    parser = argparse.ArgumentParser(description="Migrate state.json to schema v2")
    parser.add_argument("--root", type=Path, default=Path.cwd(), help="Project root directory")
    parser.add_argument("--dry-run", action="store_true", help="Show what would be done without saving")
    args = parser.parse_args()

    state_path = args.root / "state.json"
    success, messages = migrate_state(state_path, args.dry_run)

    for msg in messages:
        print(msg)

    return 0 if success else 1


if __name__ == "__main__":
    sys.exit(main())