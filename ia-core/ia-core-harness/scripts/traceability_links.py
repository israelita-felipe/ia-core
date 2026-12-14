#!/usr/bin/env python3
"""
Traceability Link Generator

Auto-generates traceability links between spec elements and realizing artifacts
on validation success (V(𝒮, I_i) = ⊤). Implements traceability by construction.
"""

from __future__ import annotations

import argparse
import json
import re
import sys
import time
from dataclasses import dataclass, asdict
from pathlib import Path
from typing import Any


@dataclass
class TraceabilityLink:
    spec_element_type: str  # requirement, scenario, rule
    spec_element_id: str    # UC-075, RN-HARNESS-004, TC-CDU075
    artifact_path: str      # path to realizing artifact
    artifact_hash: str      # SHA256 of artifact content
    confidence: str         # CONFIRMED, INFERRED, GAP
    validated_by: str       # V_stat, V_test, V_contract, V_arch
    test_case_id: str | None = None
    timestamp: str = ""


class TraceabilityStore:
    def __init__(self, root: Path):
        self.root = root.resolve()
        self.store_path = self.root / "state.json"
        self.links_path = self.root / "traceability_links.json"
        
        # Load existing links
        self.links: list[TraceabilityLink] = []
        if self.links_path.exists():
            try:
                with open(self.links_path, encoding="utf-8") as f:
                    data = json.load(f)
                    self.links = [TraceabilityLink(**item) for item in data.get("links", [])]
            except Exception:
                self.links = []

    def add_link(self, link: TraceabilityLink):
        """Add a new traceability link."""
        link.timestamp = time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime())
        self.links.append(link)

    def add_links(self, links: list[TraceabilityLink]):
        """Add multiple links."""
        for link in links:
            self.add_link(link)

    def save(self):
        """Save links to file."""
        with open(self.links_path, "w", encoding="utf-8") as f:
            json.dump({
                "version": "1.0",
                "updated_at": time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime()),
                "links": [asdict(link) for link in self.links]
            }, f, ensure_ascii=False, indent=2)

    def query_spec_to_code(self, spec_element_id: str) -> list[TraceabilityLink]:
        """Query artifacts that realize a spec element."""
        return [link for link in self.links if link.spec_element_id == spec_element_id]

    def query_code_to_spec(self, artifact_path: str) -> list[TraceabilityLink]:
        """Query spec elements realized by an artifact."""
        return [link for link in self.links if link.artifact_path == artifact_path]

    def get_confidence_distribution(self) -> dict[str, int]:
        """Get distribution of confidence levels."""
        dist = {"CONFIRMED": 0, "INFERRED": 0, "GAP": 0}
        for link in self.links:
            dist[link.confidence] = dist.get(link.confidence, 0) + 1
        return dist


def compute_file_hash(file_path: Path) -> str:
    """Compute SHA256 hash of file content."""
    import hashlib
    try:
        content = file_path.read_bytes()
        return hashlib.sha256(content).hexdigest()[:16]
    except Exception:
        return "unknown"


def extract_spec_elements_from_validation(root: Path, change: str) -> list[dict[str, Any]]:
    """Extract spec elements that were validated from change artifacts."""
    elements = []
    
    # Parse tasks.md for UC/RN/TC references
    tasks_md = root / "openspec" / "changes" / change / "tasks.md"
    if tasks_md.exists():
        content = tasks_md.read_text(encoding="utf-8")
        
        # Find all UC, RN, TC references
        uc_refs = set(re.findall(r"UC-\d{3}", content))
        rn_refs = set(re.findall(r"RN-[A-Z0-9-]+", content))
        tc_refs = set(re.findall(r"TC-[A-Z0-9-]+", content))
        
        for uc in uc_refs:
            elements.append({"type": "use_case", "id": uc, "source": "tasks.md"})
        for rn in rn_refs:
            elements.append({"type": "business_rule", "id": rn, "source": "tasks.md"})
        for tc in tc_refs:
            elements.append({"type": "test_case", "id": tc, "source": "tasks.md"})
    
    # Parse spec.md for spec clauses
    spec_md = root / "openspec" / "changes" / change / "spec.md"
    if spec_md.exists():
        content = spec_md.read_text(encoding="utf-8")
        # Extract requirement IDs (RF-XXX)
        rf_refs = set(re.findall(r"RF-\d{3}", content))
        for rf in rf_refs:
            elements.append({"type": "requirement", "id": rf, "source": "spec.md"})
    
    return elements


def find_realizing_artifacts(root: Path, spec_element: dict[str, Any]) -> list[dict[str, Any]]:
    """Find code artifacts that realize a spec element."""
    artifacts = []
    element_id = spec_element["id"]
    element_type = spec_element["type"]
    
    # Search for references in Java files
    java_files = list(root.rglob("*.java"))
    for java_file in java_files[:200]:  # Limit for performance
        try:
            content = java_file.read_text(encoding="utf-8")
            if element_id in content:
                rel_path = str(java_file.relative_to(root))
                artifacts.append({
                    "path": rel_path,
                    "type": "java",
                    "hash": compute_file_hash(java_file)
                })
        except Exception:
            pass
    
    # Search for references in test files
    test_files = list(root.rglob("*Test*.java"))
    for test_file in test_files[:100]:
        try:
            content = test_file.read_text(encoding="utf-8")
            if element_id in content:
                rel_path = str(test_file.relative_to(root))
                artifacts.append({
                    "path": rel_path,
                    "type": "test",
                    "hash": compute_file_hash(test_file)
                })
        except Exception:
            pass
    
    return artifacts


def determine_confidence(validated_by: str, artifact_type: str) -> str:
    """Determine confidence level based on validation component and artifact type."""
    if validated_by in ("V_test", "V_contract") and artifact_type == "test":
        return "CONFIRMED"
    elif validated_by in ("V_stat", "V_arch") and artifact_type == "java":
        return "INFERRED"
    else:
        return "GAP"


def generate_traceability_links(root: Path, change: str, validated_by: str = "V_test") -> list[TraceabilityLink]:
    """Generate traceability links for all spec elements in a change."""
    links = []
    
    # Get spec elements from change
    spec_elements = extract_spec_elements_from_validation(root, change)
    
    for spec_element in spec_elements:
        # Find realizing artifacts
        artifacts = find_realizing_artifacts(root, spec_element)
        
        if not artifacts:
            # No artifacts found - GAP
            links.append(TraceabilityLink(
                spec_element_type=spec_element["type"],
                spec_element_id=spec_element["id"],
                artifact_path="",
                artifact_hash="",
                confidence="GAP",
                validated_by=validated_by,
                test_case_id=None
            ))
        else:
            for artifact in artifacts:
                confidence = determine_confidence(validated_by, artifact["type"])
                links.append(TraceabilityLink(
                    spec_element_type=spec_element["type"],
                    spec_element_id=spec_element["id"],
                    artifact_path=artifact["path"],
                    artifact_hash=artifact["hash"],
                    confidence=confidence,
                    validated_by=validated_by,
                    test_case_id=artifact["path"] if artifact["type"] == "test" else None
                ))
    
    return links


def main() -> int:
    parser = argparse.ArgumentParser(description="Generate traceability links on validation success")
    parser.add_argument("--root", type=Path, default=Path.cwd(), help="Project root")
    parser.add_argument("--change", required=True, help="OpenSpec change name")
    parser.add_argument("--validated-by", choices=["V_stat", "V_test", "V_contract", "V_arch"], default="V_test")
    parser.add_argument("--json", action="store_true", help="Output JSON")
    args = parser.parse_args()

    root = args.root.resolve()
    store = TraceabilityStore(root)
    
    # Generate links
    links = generate_traceability_links(root, args.change, args.validated_by)
    
    # Add to store
    store.add_links(links)
    store.save()
    
    if args.json:
        output = {
            "change": args.change,
            "validated_by": args.validated_by,
            "links_generated": len(links),
            "confidence_distribution": store.get_confidence_distribution(),
            "links": [asdict(link) for link in links]
        }
        print(json.dumps(output, indent=2, ensure_ascii=False))
    else:
        print(f"[OK] Generated {len(links)} traceability links for {args.change}")
        print(f"  Confidence: {store.get_confidence_distribution()}")
        print(f"  Stored in: {store.links_path}")
    
    return 0


if __name__ == "__main__":
    sys.exit(main())