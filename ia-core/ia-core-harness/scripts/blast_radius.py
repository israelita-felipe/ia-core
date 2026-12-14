#!/usr/bin/env python3
"""
Blast Radius Classification Engine

Classifies changes into HARD/SOFT/AUTO based on deterministic rules:
- HARD: High blast radius, low reversibility (root invariants, breaking contracts, new container boundaries)
- SOFT: Medium blast radius, medium reversibility (additive contracts, new component boundaries)
- AUTO: Low blast radius, high reversibility (internal refactoring, pure additions to provides)
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from dataclasses import dataclass, asdict
from pathlib import Path
from typing import Any


@dataclass
class BlastRadiusResult:
    classification: str  # HARD, SOFT, AUTO
    reasons: list[str]
    affected_components: list[str]
    confidence: float  # 0.0 to 1.0
    consumer_impact: dict[str, Any] | None = None  # Consumer impact analysis


# Patterns for detecting change characteristics
ROOT_INVARIANT_PATTERNS = [
    r"BaseEntity\.java",
    r"TSID",
    r"HasVersion",
    r"ADR-\d{3}",
    r"coding-methodology-governance\.md",
    r"HARNESS\.md",
    r"state\.json",
    r"validate_change_readiness\.py",
    r"update_change_task\.py",
    r"archive_change\.py",
]

SECURITY_AUTH_PATTERNS = [
    r"JWT",
    r"JwtToken",
    r"TokenRefresh",
    r"refreshAccessToken",
    r"AuthenticationDetails",
    r"SecurityUtils",
    r"LoginView",
    r"Logout",
    r"Feign.*Interceptor",
    r"RequestInterceptor",
    r"401",
    r"authentication",
    r"authorization",
    r"SecurityContext",
    r"ViewAcessDecisionResolver",
    r"authorizationManager",
    r"clearAuthentication",
    r"logoutFallback",
]

BREAKING_CONTRACT_PATTERNS = [
    r"@RequestMapping",
    r"@GetMapping",
    r"@PostMapping",
    r"@PutMapping",
    r"@DeleteMapping",
    r"@PatchMapping",
    r"public interface.*Repository",
    r"public interface.*Service",
    r"public interface.*Controller",
    r"DTO.*\.java",
    r"Record.*\.java",
    r"enum.*\.java",
    r"@Entity",
    r"@Table",
    r"@Column",
    r"@Id",
    r"@Version",
    r"BaseEntity",
]

ADDITIVE_CONTRACT_PATTERNS = [
    r"@RequestMapping.*path.*=.*\+\w+",
    r"@GetMapping.*path.*=.*\+\w+",
    r"@PostMapping.*path.*=.*\+\w+",
    r"new.*DTO",
    r"new.*Record",
    r"optional.*field",
    r"@Schema.*defaultValue",
]

INTERNAL_REFACTORING_PATTERNS = [
    r"private\s+\w+",
    r"protected\s+\w+",
    r"@Component",
    r"@Service",
    r"@Repository",
    r"@Configuration",
    r"impl\s*\{",
    r"refactor",
    r"optimize",
    r"cleanup",
    r"format",
    r"lint",
    r"test",
]


def analyze_change_files(change_dir: Path) -> dict[str, Any]:
    """Analyze all files in a change directory to extract change characteristics."""
    analysis = {
        "modified_files": [],
        "added_files": [],
        "deleted_files": [],
        "file_contents": {},
    }

    # Look for OpenSpec change artifacts
    tasks_md = change_dir / "tasks.md"
    if tasks_md.exists():
        content = tasks_md.read_text(encoding="utf-8")
        # Extract file references from tasks
        file_refs = re.findall(r"`([^`]+\.(?:java|yml|yaml|md|py|json|xml))`", content)
        analysis["referenced_files"] = file_refs

    # Check for proposal.md which describes what changes
    proposal_md = change_dir / "proposal.md"
    if proposal_md.exists():
        analysis["proposal"] = proposal_md.read_text(encoding="utf-8")

    # Check for design.md
    design_md = change_dir / "design.md"
    if design_md.exists():
        analysis["design"] = design_md.read_text(encoding="utf-8")

    # Check specs
    specs_dir = change_dir / "specs"
    if specs_dir.exists():
        analysis["specs"] = {}
        for spec_file in specs_dir.rglob("*.md"):
            rel = spec_file.relative_to(change_dir)
            analysis["specs"][str(rel)] = spec_file.read_text(encoding="utf-8")

    return analysis


def analyze_consumer_impact(analysis: dict[str, Any], root: Path) -> dict[str, Any]:
    """
    Analyze consumer impact of the change by identifying dependent nodes.

    Returns dict with:
    - consumers: list of dependent components
    - mentions_changed: which consumers mention changed elements
    - evidence_recorded: what evidence was recorded against old contract
    """
    impact = {
        "consumers": [],
        "mentions_changed": [],
        "evidence_recorded": [],
    }

    # Extract changed components from analysis
    changed_components = set()
    all_text = ""
    for key in ("proposal", "design"):
        if key in analysis:
            all_text += analysis[key] + "\n"
    for spec_content in analysis.get("specs", {}).values():
        all_text += spec_content + "\n"

    # Find Java interfaces/classes that might be contracts
    contract_patterns = [
        r"public interface\s+(\w+)",
        r"@Repository\s+public interface\s+(\w+)",
        r"@Service\s+public interface\s+(\w+)",
        r"@Controller\s+public interface\s+(\w+)",
        r"@RestController\s+public interface\s+(\w+)",
        r"public class\s+(\w+DTO)",
        r"public record\s+(\w+)",
        r"@Entity\s+public class\s+(\w+)",
    ]

    potential_contracts = set()
    for pattern in contract_patterns:
        matches = re.findall(pattern, all_text, re.IGNORECASE)
        potential_contracts.update(matches)

    # If we have a project root, scan for consumers
    if root and root.exists():
        # Find Java files that import these contracts
        java_files = list(root.rglob("*.java"))
        for java_file in java_files[:200]:  # Limit for performance
            try:
                content = java_file.read_text(encoding="utf-8")
                for contract in potential_contracts:
                    if contract.lower() in content.lower() and contract not in changed_components:
                        # Check if this file mentions specific changed elements
                        rel_path = java_file.relative_to(root)
                        impact["consumers"].append(str(rel_path))
                        # Check for specific mentions
                        for changed in changed_components:
                            if changed.lower() in content.lower():
                                impact["mentions_changed"].append({
                                    "consumer": str(rel_path),
                                    "changed_element": changed
                                })
            except Exception:
                pass

    # Deduplicate
    impact["consumers"] = list(set(impact["consumers"]))

    # Check for evidence recorded against old contract (from test files)
    test_files = list(root.rglob("*Test*.java")) if root and root.exists() else []
    for test_file in test_files[:50]:
        try:
            content = test_file.read_text(encoding="utf-8")
            for contract in potential_contracts:
                if contract.lower() in content.lower():
                    rel_path = test_file.relative_to(root)
                    impact["evidence_recorded"].append({
                        "test_file": str(rel_path),
                        "contract": contract
                    })
        except Exception:
            pass

    return impact


def classify_blast_radius(analysis: dict[str, Any], root: Path | None = None) -> BlastRadiusResult:
    """
    Classify blast radius based on deterministic rules.

    Priority order (highest first):
    1. HARD - Root invariants, breaking contracts, new container boundaries, security/auth
    2. SOFT - Additive contracts, new component boundaries
    3. AUTO - Internal refactoring, pure additions to provides
    """
    reasons = []
    affected = []
    confidence = 0.8

    # Combine all text for analysis
    all_text = ""
    for key in ("proposal", "design"):
        if key in analysis:
            all_text += analysis[key] + "\n"
    for spec_content in analysis.get("specs", {}).values():
        all_text += spec_content + "\n"

    # Check for HARD classification triggers
    hard_triggers = []

    # Root invariant changes
    for pattern in ROOT_INVARIANT_PATTERNS:
        if re.search(pattern, all_text, re.IGNORECASE):
            hard_triggers.append(f"Root invariant: {pattern}")
            affected.append(pattern)

    # Security/Auth changes (always HARD due to blast radius)
    for pattern in SECURITY_AUTH_PATTERNS:
        if re.search(pattern, all_text, re.IGNORECASE):
            hard_triggers.append(f"Security/Auth: {pattern}")
            affected.append(pattern)

    # Breaking contract changes
    for pattern in BREAKING_CONTRACT_PATTERNS:
        if re.search(pattern, all_text, re.IGNORECASE):
            # Check if it's a removal/modification (not just addition)
            if re.search(rf"(remov|delet|modif|chang|break).{{0,50}}{pattern}", all_text, re.IGNORECASE):
                hard_triggers.append(f"Breaking contract: {pattern}")
                affected.append(pattern)

    # New container boundary (new module, new package structure)
    if re.search(r"new\s+(module|package|component|boundary)", all_text, re.IGNORECASE):
        hard_triggers.append("New container boundary")
        affected.append("new_component")

    if hard_triggers:
        consumer_impact = analyze_consumer_impact(analysis, root) if root else None
        return BlastRadiusResult(
            classification="HARD",
            reasons=hard_triggers,
            affected_components=list(set(affected)),
            confidence=0.9,
            consumer_impact=consumer_impact
        )

    # Check for SOFT classification triggers
    soft_triggers = []

    # Additive contract changes
    for pattern in ADDITIVE_CONTRACT_PATTERNS:
        if re.search(pattern, all_text, re.IGNORECASE):
            soft_triggers.append(f"Additive contract: {pattern}")
            affected.append(pattern)

    # New component boundary (but not container)
    if re.search(r"new\s+(component|feature|endpoint|entity|service)", all_text, re.IGNORECASE):
        soft_triggers.append("New component boundary")
        affected.append("new_component")

    # New optional parameter, new field with default
    if re.search(r"(optional|default|nullable).*field", all_text, re.IGNORECASE):
        soft_triggers.append("Additive field with default")
        affected.append("additive_field")

    if soft_triggers:
        consumer_impact = analyze_consumer_impact(analysis, root) if root else None
        return BlastRadiusResult(
            classification="SOFT",
            reasons=soft_triggers,
            affected_components=list(set(affected)),
            confidence=0.85,
            consumer_impact=consumer_impact
        )

    # Check for AUTO classification (internal refactoring)
    auto_triggers = []
    for pattern in INTERNAL_REFACTORING_PATTERNS:
        if re.search(pattern, all_text, re.IGNORECASE):
            auto_triggers.append(f"Internal: {pattern}")
            affected.append(pattern)

    # If only test changes, docs, formatting
    if re.search(r"(test|doc|format|lint|style|comment|readme)", all_text, re.IGNORECASE) and not hard_triggers and not soft_triggers:
        auto_triggers.append("Test/doc/formatting only")
        affected.append("test_docs")

    if auto_triggers or not (hard_triggers or soft_triggers):
        consumer_impact = analyze_consumer_impact(analysis, root) if root else None
        return BlastRadiusResult(
            classification="AUTO",
            reasons=auto_triggers or ["Default: no HARD/SOFT triggers detected"],
            affected_components=list(set(affected)),
            confidence=0.7,
            consumer_impact=consumer_impact
        )

    # Fallback
    consumer_impact = analyze_consumer_impact(analysis, root) if root else None
    return BlastRadiusResult(
        classification="AUTO",
        reasons=["Fallback: no clear classification"],
        affected_components=[],
        confidence=0.5,
        consumer_impact=consumer_impact
    )


def main() -> int:
    parser = argparse.ArgumentParser(description="Classify blast radius of a change")
    parser.add_argument("change_dir", nargs="?", help="Path to OpenSpec change directory")
    parser.add_argument("--json", action="store_true", help="Output JSON")
    parser.add_argument("--sample", action="store_true", help="Run with sample data for testing")
    args = parser.parse_args()

    if args.sample:
        # Test with sample data
        sample_analysis = {
            "proposal": "Change BaseEntity TSID generation and add new REST endpoint for user management",
            "design": "Modify BaseEntity.java to use new TSID algorithm. Add UserController with @GetMapping /users",
            "specs": {}
        }
        result = classify_blast_radius(sample_analysis)
        if args.json:
            print(json.dumps(asdict(result), indent=2))
        else:
            print(f"Classification: {result.classification}")
            print(f"Confidence: {result.confidence}")
            print(f"Reasons: {result.reasons}")
            print(f"Affected: {result.affected_components}")
        return 0

    change_dir = Path(args.change_dir).resolve()
    if not change_dir.exists():
        print(f"[ERRO] Change directory not found: {change_dir}", file=sys.stderr)
        return 1

    analysis = analyze_change_files(change_dir)
    result = classify_blast_radius(analysis, root=change_dir.parent.parent)

    if args.json:
        print(json.dumps(asdict(result), indent=2))
    else:
        print(f"Classification: {result.classification}")
        print(f"Confidence: {result.confidence:.0%}")
        print(f"Reasons:")
        for r in result.reasons:
            print(f"  - {r}")
        if result.affected_components:
            print(f"Affected components: {', '.join(result.affected_components)}")

    return 0


if __name__ == "__main__":
    sys.exit(main())