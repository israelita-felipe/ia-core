#!/usr/bin/env python3
"""
Traceability Query CLI

Bidirectional queries: spec→code and code→spec.
"""

from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path
from typing import Any


def load_traceability_store(root: Path) -> dict[str, Any]:
    """Load traceability links from state.json and traceability_links.json."""
    links = []
    
    # Try traceability_links.json first
    links_path = root / "traceability_links.json"
    if links_path.exists():
        try:
            with open(links_path, encoding="utf-8") as f:
                data = json.load(f)
                links = data.get("links", [])
        except Exception:
            pass
    
    # Fallback to state.json
    if not links:
        state_path = root / "state.json"
        if state_path.exists():
            try:
                with open(state_path, encoding="utf-8") as f:
                    state = json.load(f)
                    # Check active change
                    active = state.get("change_tracking", {}).get("active_change")
                    if active:
                        links = state.get("change_tracking", {}).get("changes", {}).get(active, {}).get("traceability_links", [])
            except Exception:
                pass
    
    return {"links": links, "root": str(root)}


def query_spec_to_code(store: dict[str, Any], spec_element_id: str) -> list[dict[str, Any]]:
    """Query artifacts that realize a spec element."""
    results = []
    for link in store["links"]:
        if link.get("spec_element_id") == spec_element_id:
            results.append({
                "spec_element_type": link.get("spec_element_type"),
                "spec_element_id": link.get("spec_element_id"),
                "artifact_path": link.get("artifact_path"),
                "artifact_hash": link.get("artifact_hash"),
                "confidence": link.get("confidence"),
                "validated_by": link.get("validated_by"),
                "test_case_id": link.get("test_case_id"),
                "timestamp": link.get("timestamp")
            })
    return results


def query_code_to_spec(store: dict[str, Any], artifact_path: str) -> list[dict[str, Any]]:
    """Query spec elements realized by an artifact."""
    results = []
    for link in store["links"]:
        if link.get("artifact_path") == artifact_path:
            results.append({
                "spec_element_type": link.get("spec_element_type"),
                "spec_element_id": link.get("spec_element_id"),
                "confidence": link.get("confidence"),
                "validated_by": link.get("validated_by"),
                "test_case_id": link.get("test_case_id"),
                "timestamp": link.get("timestamp")
            })
    return results


def query_all(store: dict[str, Any]) -> list[dict[str, Any]]:
    """Return all links."""
    return store["links"]


def query_coverage(store: dict[str, Any]) -> dict[str, Any]:
    """Analyze coverage: which spec elements have links."""
    spec_elements = {}
    for link in store["links"]:
        elem_id = link.get("spec_element_id")
        if elem_id not in spec_elements:
            spec_elements[elem_id] = {
                "spec_element_id": elem_id,
                "spec_element_type": link.get("spec_element_type"),
                "links": [],
                "has_artifact": False,
                "confidence_levels": set()
            }
        spec_elements[elem_id]["links"].append(link)
        if link.get("artifact_path"):
            spec_elements[elem_id]["has_artifact"] = True
        spec_elements[elem_id]["confidence_levels"].add(link.get("confidence", "GAP"))
    
    total = len(spec_elements)
    with_artifacts = sum(1 for e in spec_elements.values() if e["has_artifact"])
    confirmed = sum(1 for e in spec_elements.values() if "CONFIRMED" in e["confidence_levels"])
    inferred = sum(1 for e in spec_elements.values() if "INFERRED" in e["confidence_levels"])
    gap = sum(1 for e in spec_elements.values() if "GAP" in e["confidence_levels"] and len(e["confidence_levels"]) == 1)
    
    return {
        "total_spec_elements": total,
        "with_realizing_artifacts": with_artifacts,
        "coverage_percentage": (with_artifacts / total * 100) if total > 0 else 0,
        "confidence_distribution": {
            "CONFIRMED": confirmed,
            "INFERRED": inferred,
            "GAP": gap
        },
        "elements": [
            {
                "spec_element_id": e["spec_element_id"],
                "spec_element_type": e["spec_element_type"],
                "links": e["links"],
                "has_artifact": e["has_artifact"],
                "confidence_levels": list(e["confidence_levels"])
            }
            for e in spec_elements.values()
        ]
    }


def query_drift(store: dict[str, Any], root: str) -> list[dict[str, Any]]:
    """Detect drift: spec elements changed since last validation."""
    # This would compare current spec artifacts with recorded links
    # For now, return empty - would need git history integration
    return []


def main() -> int:
    parser = argparse.ArgumentParser(description="Traceability Query CLI", add_help=False)
    parser.add_argument("--root", type=Path, default=Path.cwd(), help="Project root")
    parser.add_argument("-h", "--help", action="help", help="Show help")
    
    subparsers = parser.add_subparsers(dest="command", required=True)
    
    # spec-to-code
    p1 = subparsers.add_parser("spec-to-code", help="Query artifacts realizing a spec element", add_help=False)
    p1.add_argument("spec_element_id", help="Spec element ID (e.g., UC-075, RN-HARNESS-004)")
    p1.add_argument("--json", action="store_true", help="Output JSON")
    
    # code-to-spec
    p2 = subparsers.add_parser("code-to-spec", help="Query spec elements realized by an artifact", add_help=False)
    p2.add_argument("artifact_path", help="Artifact path relative to root")
    p2.add_argument("--json", action="store_true", help="Output JSON")
    
    # all
    p3 = subparsers.add_parser("all", help="List all traceability links", add_help=False)
    p3.add_argument("--json", action="store_true", help="Output JSON")
    
    # coverage
    p4 = subparsers.add_parser("coverage", help="Show traceability coverage report", add_help=False)
    p4.add_argument("--json", action="store_true", help="Output JSON")
    
    # drift
    p5 = subparsers.add_parser("drift", help="Detect spec-code drift", add_help=False)
    p5.add_argument("--json", action="store_true", help="Output JSON")
    
    args = parser.parse_args()
    
    root = args.root.resolve()
    store = load_traceability_store(root)
    
    if args.command == "spec-to-code":
        results = query_spec_to_code(store, args.spec_element_id)
    elif args.command == "code-to-spec":
        results = query_code_to_spec(store, args.artifact_path)
    elif args.command == "all":
        results = query_all(store)
    elif args.command == "coverage":
        results = query_coverage(store)
    elif args.command == "drift":
        results = query_drift(store, str(root))
    else:
        print("Usage: traceability_query.py [--root ROOT] {spec-to-code|code-to-spec|all|coverage|drift} ...", file=sys.stderr)
        return 1
    
    output_json = getattr(args, 'json', False)
    if output_json:
        print(json.dumps(results, indent=2, ensure_ascii=False))
    else:
        if isinstance(results, list):
            for item in results:
                print(json.dumps(item, ensure_ascii=False))
        else:
            print(json.dumps(results, indent=2, ensure_ascii=False))
    
    return 0


if __name__ == "__main__":
    import sys
    sys.exit(main())