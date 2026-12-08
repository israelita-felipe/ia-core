#!/usr/bin/env python3
"""Check that coding methodology governance is wired into the harness."""

from __future__ import annotations

import sys
from pathlib import Path


RULE = ".agents/rules/coding-methodology-governance.md"
LINKS = {
    "AGENTS.md": (
        RULE,
        "docs/use_cases/",
        "docs/business-rules/",
        "docs/test_cases/",
        "validate_change_readiness.py",
        "state.json",
        "change_tracking",
        "archive_change.py",
    ),
    ".agents/rules/use-adr.md": ("fonte de verdade", "docs/business-rules/"),
    ".agents/agents/openspec-specialist.md": ("Não cria, move ou mantém artefatos de domínio AIUP",),
    ".agents/agents/codificador.md": (
        RULE,
        "Java e ia-core",
        "Business Rule Chain",
        "TSID",
        "Alethe global",
    ),
    ".agents/agents/codereview.md": (RULE, "reprovar"),
    ".agents/agents/analista.md": ("valide formato e", "aprovação explícita"),
    ".agents/agents/gerador-openspec.md": ("Não converta nem copie", "validate_change_readiness.py"),
    ".agents/skills/openspec-aup-cycle/SKILL.md": (
        "state.json",
        "validate_change_readiness.py",
        "Perguntar ao usuário",
        "scripts/archive_change.py",
    ),
    ".agents/skills/openspec-implementation-cycle/SKILL.md": (
        "state.json",
        "validate_change_readiness.py",
        "update_change_task.py",
        "archive_change.py",
    ),
    ".agents/skills/openspec-create-domain-artifacts/SKILL.md": ("This skill is disabled for ia-core.",),
    ".agents/skills/sync-traceability-matrices/SKILL.md": (
        "it does not migrate domain artifacts as part of normal completion.",
    ),
}
REQUIRED_RULE_TEXT = (
    "Reconhecimento",
    "Escavação",
    "Interpretação",
    "Geração",
    "Revisão",
    "AIUP",
    "state.json",
    "validate_change_readiness.py",
    "archive_change.py",
    "docs/architecture/stack.md",
    "OpenSpec",
    "Alethe",
    "Red → Green → Refactor",
    "bloqueia a aprovação",
    "pergunte explicitamente ao usuário",
)
LEGACY_PROFILES = (
    ".agents/agents/code-implementer.md",
    ".agents/agents/java-ia-core-especialista.md",
)
FORBIDDEN_CONTRADICTIONS = (
    "TDD Reverso",
    "NÃO criar classe de teste antes da implementação",
)


def validate(root: Path) -> list[str]:
    failures: list[str] = []
    rule_path = root / RULE
    if not rule_path.is_file():
        failures.append(f"regra canônica ausente: {RULE}")
        rule_text = ""
    else:
        rule_text = rule_path.read_text(encoding="utf-8")

    for requirement in REQUIRED_RULE_TEXT:
        if requirement not in rule_text:
            failures.append(f"regra canônica sem critério obrigatório: {requirement}")

    for relative_path, required_text in LINKS.items():
        path = root / relative_path
        if not path.is_file():
            failures.append(f"persona/instrução obrigatória ausente: {relative_path}")
            continue
        content = path.read_text(encoding="utf-8")
        for text in required_text:
            if text not in content:
                failures.append(f"{relative_path} não vincula o gate obrigatório")
                break

    for relative_path in LEGACY_PROFILES:
        if (root / relative_path).exists():
            failures.append(f"perfil redundante ainda existe: {relative_path}")

    canonical_profile = root / ".agents/agents/codificador.md"
    if canonical_profile.is_file():
        content = canonical_profile.read_text(encoding="utf-8")
        for contradiction in FORBIDDEN_CONTRADICTIONS:
            if contradiction in content:
                failures.append(f"instrução conflitante encontrada: {contradiction}")

    return failures


def main() -> int:
    root = Path(sys.argv[1] if len(sys.argv) > 1 else ".").resolve()
    failures = validate(root)
    if failures:
        for failure in failures:
            print(f"[FALHA] {failure}", file=sys.stderr)
        return 1
    print("[OK] Gate Reversa/AIUP/OpenSpec/Alethe vinculado à persona Codificador canônica.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
