#!/usr/bin/env python3
"""
Dynamic Code Graph Generator

Generates a dynamic dependency graph of the codebase for impact analysis.
Based on literature review (arXiv:2607.16680) - Dynamic Code Graph for traceability.

Output: JSON graph with nodes (classes/files) and edges (dependencies)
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
class Node:
    id: str
    type: str  # class, interface, enum, file
    path: str
    module: str
    layer: str  # model, service, rest, view, test
    language: str


@dataclass
class Edge:
    source: str
    target: str
    type: str  # extends, implements, imports, uses, calls
    strength: float  # 0.0 to 1.0


@dataclass
class CodeGraph:
    nodes: list[Node]
    edges: list[Edge]
    metadata: dict[str, Any]


class DynamicCodeGraphGenerator:
    def __init__(self, root: Path):
        self.root = root.resolve()
        self.graph = CodeGraph(nodes=[], edges=[], metadata={})

    def generate(self) -> CodeGraph:
        """Generate the dynamic code graph."""
        print(f"[Graph] Analyzing codebase: {self.root}")

        # Scan for Java files
        java_files = list(self.root.rglob("*.java"))
        print(f"[Graph] Found {len(java_files)} Java files")

        # Extract nodes
        for java_file in java_files:
            node = self._extract_node(java_file)
            if node:
                self.graph.nodes.append(node)

        print(f"[Graph] Extracted {len(self.graph.nodes)} nodes")

        # Extract edges (dependencies)
        for java_file in java_files:
            edges = self._extract_edges(java_file)
            self.graph.edges.extend(edges)

        print(f"[Graph] Extracted {len(self.graph.edges)} edges")

        # Add metadata
        self.graph.metadata = {
            "generated_at": self._now(),
            "root": str(self.root),
            "total_nodes": len(self.graph.nodes),
            "total_edges": len(self.graph.edges),
            "modules": self._get_modules(),
            "layers": self._get_layers()
        }

        return self.graph

    def _extract_node(self, java_file: Path) -> Node | None:
        """Extract a node from a Java file."""
        rel_path = java_file.relative_to(self.root)
        path_str = str(rel_path)

        # Determine module
        module = self._extract_module(path_str)

        # Determine layer
        layer = self._extract_layer(path_str)

        # Determine type from file content
        type_ = "file"
        try:
            content = java_file.read_text(encoding="utf-8")
            if re.search(r"\bclass\s+\w+", content):
                type_ = "class"
            elif re.search(r"\binterface\s+\w+", content):
                type_ = "interface"
            elif re.search(r"\benum\s+\w+", content):
                type_ = "enum"
        except Exception:
            pass

        # Generate ID
        node_id = path_str.replace("/", ".").replace("\\", ".").replace(".java", "")

        return Node(
            id=node_id,
            type=type_,
            path=path_str,
            module=module,
            layer=layer,
            language="java"
        )

    def _extract_edges(self, java_file: Path) -> list[Edge]:
        """Extract dependency edges from a Java file."""
        edges = []

        try:
            content = java_file.read_text(encoding="utf-8")
            rel_path = java_file.relative_to(self.root)
            source_id = str(rel_path).replace("/", ".").replace("\\", ".").replace(".java", "")

            # Extract imports
            import_pattern = r'import\s+([a-zA-Z0-9._]+);'
            for match in re.finditer(import_pattern, content):
                target = match.group(1)
                # Filter out standard library imports
                if not target.startswith(("java.", "javax.", "org.springframework.", "com.vaadin.")):
                    edges.append(Edge(
                        source=source_id,
                        target=target,
                        type="imports",
                        strength=0.5
                    ))

            # Extract extends
            extends_pattern = r'\bclass\s+\w+\s+extends\s+(\w+)'
            for match in re.finditer(extends_pattern, content):
                target = match.group(1)
                edges.append(Edge(
                    source=source_id,
                    target=target,
                    type="extends",
                    strength=0.8
                ))

            # Extract implements
            implements_pattern = r'\bclass\s+\w+\s+implements\s+([^{]+)'
            for match in re.finditer(implements_pattern, content):
                interfaces = [i.strip() for i in match.group(1).split(",")]
                for interface in interfaces:
                    edges.append(Edge(
                        source=source_id,
                        target=interface,
                        type="implements",
                        strength=0.7
                    ))

        except Exception:
            pass

        return edges

    def _extract_module(self, path: str) -> str:
        """Extract module name from path."""
        parts = path.split("/")
        for part in parts:
            if part.startswith("ia-core-") and part != "ia-core":
                return part
        return "unknown"

    def _extract_layer(self, path: str) -> str:
        """Extract layer from path."""
        parts = path.split("/")
        if "model" in parts:
            return "model"
        elif "service" in parts:
            return "service"
        elif "rest" in parts:
            return "rest"
        elif "view" in parts:
            return "view"
        elif "test" in parts:
            return "test"
        return "unknown"

    def _get_modules(self) -> list[str]:
        """Get unique modules."""
        return sorted(set(node.module for node in self.graph.nodes))

    def _get_layers(self) -> list[str]:
        """Get unique layers."""
        return sorted(set(node.layer for node in self.graph.nodes))

    def _now(self) -> str:
        """Get current timestamp."""
        from datetime import datetime, timezone
        return datetime.now(timezone.utc).isoformat(timespec="seconds").replace("+00:00", "Z")

    def save(self, output_path: Path):
        """Save graph to JSON file."""
        output_path.parent.mkdir(parents=True, exist_ok=True)
        with open(output_path, "w", encoding="utf-8") as f:
            json.dump(asdict(self.graph), f, indent=2, ensure_ascii=False)
        print(f"[Graph] Saved to: {output_path}")


def main() -> int:
    parser = argparse.ArgumentParser(description="Dynamic Code Graph Generator")
    parser.add_argument("--root", type=Path, default=Path.cwd(), help="Project root")
    parser.add_argument("--output", type=Path, default=Path("rastreabilidade/code-graph.json"), help="Output file")
    args = parser.parse_args()

    generator = DynamicCodeGraphGenerator(args.root.resolve())
    graph = generator.generate()
    generator.save(args.output.resolve())

    return 0


if __name__ == "__main__":
    sys.exit(main())
