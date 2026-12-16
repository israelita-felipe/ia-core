#!/usr/bin/env python3
"""Block implementation until OpenSpec and referenced AIUP artifacts are valid."""

from __future__ import annotations

import argparse
import json
import re
import shutil
import subprocess
import sys
from pathlib import Path
from pathlib import PurePosixPath

from update_change_task import load_project_state

# Import blast_radius classifier
sys.path.insert(0, str(Path(__file__).parent))
from blast_radius import classify_blast_radius, analyze_change_files


TASK_RE = re.compile(r"^\s*[-*]\s+\[([ xX])\]\s+(T-\d{3})\b(.*)$")
UC_RE = re.compile(r"\bUC-\d{3}\b")
RN_RE = re.compile(r"\bRN-[A-Za-z0-9]+(?:-[A-Za-z0-9]+)*\b")
TC_RE = re.compile(r"\bTC-[A-Za-z0-9]+(?:-[A-Za-z0-9]+)*\b")
DOC_PATH_RE = re.compile(r"\bdocs/(?:use_cases|business-rules|test_cases)/[A-Za-z0-9._/-]+\.md\b")


def section(text: str, heading: str) -> str:
    match = re.search(
        rf"^##\s+{re.escape(heading)}\s*$([\s\S]*?)(?=^##\s+|\Z)",
        text,
        re.MULTILINE | re.IGNORECASE,
    )
    return match.group(1) if match else ""


def approved(text: str) -> bool:
    metadata = section(text, "Metadados")
    return bool(
        re.search(r"(?im)^\s*[-*]?\s*Status\s*:\s*Approved\s*$", metadata)
        or re.search(r"(?im)^\s*\|\s*Status\s*\|\s*Approved\s*\|\s*$", metadata)
    )


def has_use_case_format(text: str) -> bool:
    required = (
        "Identificador",
        "Objetivo",
        "Atores",
        "Pré-condições",
        "Pós-condições",
        "Fluxo principal",
        "Fluxos alternativos",
        "Metadados",
    )
    return all(section(text, heading).strip() for heading in required)


def has_rule_format(text: str) -> bool:
    return all(section(text, heading).strip() for heading in ("Metadados", "Regra", "Critérios"))


def has_test_case_format(text: str) -> bool:
    metadata = section(text, "Metadados")
    has_scenarios = bool(re.search(r"(?im)^##\s+(?:Cenário\b|Cenários de Teste\b)", text))
    has_gherkin = all(
        re.search(rf"(?im)^\s*\*\*{step}\*\*", text)
        for step in ("Dado", "Quando", "Então")
    )
    has_steps = bool(
        re.search(r"(?im)^\s*\*\*Passos:\*\*", text)
        and re.search(r"(?im)^\s*\*\*Resultado Esperado:\*\*", text)
    )
    return bool(metadata.strip() and has_scenarios and (has_gherkin or has_steps))


def find_artifact(root: Path, artifact_id: str, expected_directory: str) -> tuple[Path | None, str]:
    directory = root / expected_directory
    if expected_directory == "docs/use_cases":
        identity = re.compile(
            rf"(?im)^#\s+{re.escape(artifact_id)}\b|^##\s+Identificador\s*\n\s*{re.escape(artifact_id)}\s*$"
        )
    elif expected_directory == "docs/business-rules":
        identity = re.compile(
            rf"(?im)^#\s+{re.escape(artifact_id)}\b|^\s*[-|]*\s*ID\s*[:|]\s*{re.escape(artifact_id)}\b"
        )
    else:
        identity = re.compile(rf"(?im)^#\s+{re.escape(artifact_id)}\b")
    for path in sorted(directory.glob("*.md")) if directory.is_dir() else []:
        text = path.read_text(encoding="utf-8")
        if identity.search(text):
            return path, text
    return None, ""


def check_openspec(root: Path, change: str) -> list[str]:
    if not shutil.which("openspec"):
        return ["OpenSpec CLI não encontrado no PATH"]
    # Respeita skip_specs: true no .openspec.yaml (change pura de refatoração/tooling/docs)
    spec_yaml = root / "openspec" / "changes" / change / ".openspec.yaml"
    if spec_yaml.is_file():
        try:
            import yaml
            with open(spec_yaml) as f:
                spec_data = yaml.safe_load(f) or {}
            if spec_data.get("skip_specs") is True:
                return []
        except Exception:
            pass
    result = subprocess.run(
        ["openspec", "validate", change, "--type", "change", "--strict", "--no-interactive"],
        cwd=root,
        text=True,
        capture_output=True,
        check=False,
    )
    if result.returncode == 0:
        return []
    output = (result.stdout + result.stderr).strip()
    return [f"openspec validate falhou para {change}: {output or 'sem detalhes'}"]


def check_blast_radius(root: Path, change: str) -> list[str]:
    """Validate that the change has a blast radius classification recorded in state.json."""
    failures: list[str] = []
    change_dir = (root / "openspec" / "changes" / change).resolve()
    
    # Run blast radius classification
    analysis = analyze_change_files(change_dir)
    result = classify_blast_radius(analysis)
    
    # Check if state.json has blast_radius_gates section
    try:
        _, tracking = load_project_state(root / "state.json")
    except (OSError, ValueError) as error:
        failures.append(str(error))
        return failures
    
    changes_tracking = tracking.get("changes", {})
    change_tracking = changes_tracking.get(change, {})
    blast_radius_gates = change_tracking.get("blast_radius_gates")
    
    if not blast_radius_gates:
        failures.append(f"state.json.change_tracking.{change}.blast_radius_gates ausente; execute blast_radius.py para classificar")
    else:
        # Verify classification matches
        recorded = blast_radius_gates.get("classification")
        if recorded != result.classification:
            failures.append(f"Blast radius divergente: state.json tem '{recorded}', classificação atual é '{result.classification}'")
    
    return failures


def check_constitutional(root: Path, change: str) -> list[str]:
    """Run constitutional checks on change-related files."""
    failures: list[str] = []
    
    # Find the constitutional check script
    script_path = root / "scripts" / "constitutional_check.py"
    catalog_path = root / "docs" / "constitutional" / "constraints.yaml"
    
    if not script_path.exists():
        failures.append(f"Constitutional check script não encontrado: {script_path}")
        return failures
    
    if not catalog_path.exists():
        failures.append(f"Constitutional catalog não encontrado: {catalog_path}")
        return failures
    
    # Run constitutional check on change directory
    change_dir = (root / "openspec" / "changes" / change).resolve()
    if not change_dir.exists():
        change_dir = (root / "openspec" / "changes" / "archive" / change).resolve()
    
    if not change_dir.exists():
        failures.append(f"Change directory não encontrado para constitutional check: {change}")
        return failures
    
    import subprocess
    result = subprocess.run(
        [
            "python3", str(script_path),
            "--catalog", str(catalog_path),
            "--dir", str(change_dir),
            "--root", str(root),
            "--json",
            "--severity", "CRITICAL"
        ],
        cwd=root,
        text=True,
        capture_output=True,
        check=False,
    )
    
    if result.returncode != 0:
        try:
            output = json.loads(result.stdout)
            violations = output.get("violations", [])
            for v in violations:
                if v.get("severity") in ("CRITICAL", "HIGH"):
                    failures.append(f"CONSTITUTIONAL VIOLATION: {v['constraint_id']} @ {v['file']}:{v['line']} - {v['message']}")
        except json.JSONDecodeError:
            failures.append(f"Constitutional check falhou: {result.stderr or result.stdout}")
    
    return failures


def validate(root: Path, change: str, run_openspec: bool = True) -> list[str]:
    failures: list[str] = []
    if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._-]*", change):
        return [f"nome de change inválido: {change}"]
    change_dir = (root / "openspec" / "changes" / change).resolve()
    if not change_dir.is_dir() or change_dir.parent != (root / "openspec" / "changes").resolve():
        return [f"change ativa não encontrada: {change}"]

    for filename in (".openspec.yaml", "proposal.md", "design.md", "tasks.md"):
        if not (change_dir / filename).is_file():
            failures.append(f"artefato OpenSpec obrigatório ausente: {change}/{filename}")
    if not (change_dir / "spec.md").is_file() and not list((change_dir / "specs").glob("*/spec.md")):
        failures.append(f"spec OpenSpec ausente: {change}/spec.md ou {change}/specs/*/spec.md")
    if run_openspec and not failures:
        failures.extend(check_openspec(root, change))
    failures.extend(check_blast_radius(root, change))
    failures.extend(check_constitutional(root, change))

    tasks_path = change_dir / "tasks.md"
    if not tasks_path.is_file():
        return failures
    task_lines: list[tuple[str, str, bool]] = []
    ids_seen: set[str] = set()
    for line in tasks_path.read_text(encoding="utf-8").splitlines():
        if re.match(r"^\s*[-*]\s+\[", line) and not TASK_RE.match(line):
            failures.append(f"task sem ID estável T-NNN: {line.strip()}")
            continue
        match = TASK_RE.match(line)
        if not match:
            continue
        task_id, body = match.group(2), match.group(3)
        checked = match.group(1).lower() == "x"
        if task_id in ids_seen:
            failures.append(f"ID de task duplicado: {task_id}")
        ids_seen.add(task_id)
        task_lines.append((task_id, body, checked))
        uc_ids, rn_ids, tc_ids = set(UC_RE.findall(body)), set(RN_RE.findall(body)), set(TC_RE.findall(body))
        if not uc_ids or not rn_ids or not tc_ids:
            failures.append(f"{task_id} precisa referenciar ao menos um UC, RN e TC AIUP")
        paths = set(DOC_PATH_RE.findall(body))
        if not paths:
            failures.append(f"{task_id} não referencia caminhos canônicos AIUP em docs/")
        for doc_path in paths:
            if ".." in PurePosixPath(doc_path).parts:
                failures.append(f"{task_id} contém caminho AIUP fora da raiz: {doc_path}")
            elif not (root / doc_path).is_file():
                failures.append(f"{task_id} aponta para arquivo AIUP inexistente: {doc_path}")
        ids = uc_ids | rn_ids | tc_ids
        for artifact_id in sorted(ids):
            if artifact_id in uc_ids:
                folder = "docs/use_cases"
            elif artifact_id in rn_ids:
                folder = "docs/business-rules"
            else:
                folder = "docs/test_cases"
            artifact_path, text = find_artifact(root, artifact_id, folder)
            if not artifact_path:
                failures.append(f"artefato {artifact_id} não encontrado em {folder}/")
                continue
            if str(artifact_path.relative_to(root)) not in paths:
                failures.append(f"{task_id} não aponta para o arquivo de {artifact_id}: {artifact_path.relative_to(root)}")
            if not approved(text):
                failures.append(f"artefato AIUP não aprovado: {artifact_path.relative_to(root)}")
            if artifact_id in uc_ids and not has_use_case_format(text):
                failures.append(f"formato UC inválido/incompleto: {artifact_path.relative_to(root)}")
            if artifact_id in uc_ids:
                if not (rn_ids & set(RN_RE.findall(text))) or not (tc_ids & set(TC_RE.findall(text))):
                    failures.append(f"{artifact_path.relative_to(root)} não referencia RN e TC da task {task_id}")
            elif artifact_id in rn_ids and not has_rule_format(text):
                failures.append(f"formato RN inválido/incompleto: {artifact_path.relative_to(root)}")
            elif artifact_id in tc_ids:
                if not has_test_case_format(text):
                    failures.append(f"formato TC inválido/incompleto: {artifact_path.relative_to(root)}")
                if not (uc_ids & set(UC_RE.findall(text))) or not (rn_ids & set(RN_RE.findall(text))):
                    failures.append(f"{artifact_path.relative_to(root)} não referencia o UC e RN da task {task_id}")

    if not task_lines:
        failures.append("tasks.md não contém tasks com IDs estáveis T-NNN")

    try:
        _, tracking = load_project_state(root / "state.json")
    except (OSError, ValueError) as error:
        failures.append(str(error))
        return failures
    if tracking["active_change"] != change:
        failures.append(
            f"state.json.change_tracking.active_change deve ser {change}"
        )
    changes = tracking["changes"]
    if not isinstance(changes, dict) or not isinstance(changes.get(change), dict):
        failures.append(f"state.json.change_tracking sem progresso para {change}")
        return failures
    records = changes[change].get("tasks")
    if not isinstance(records, dict):
        failures.append(f"state.json.change_tracking sem mapa de tasks para {change}")
        return failures
    task_by_id = {task_id: (body, checked) for task_id, body, checked in task_lines}
    if set(records) != set(task_by_id):
        failures.append(
            "tasks.md e state.json.change_tracking contêm conjuntos diferentes de IDs de task"
        )
    for task_id, (body, checked) in task_by_id.items():
        record = records.get(task_id)
        if not isinstance(record, dict):
            continue
        if record.get("markdown_sync") is not True:
            failures.append(f"{task_id} ainda não está sincronizada no state.json")
        if checked != (record.get("status") == "done"):
            failures.append(f"checkbox de {task_id} diverge do state.json")
        if record.get("status") == "done" and not str(record.get("evidence", "")).strip():
            failures.append(f"{task_id} está concluída sem evidência registrada")

    return failures


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("change", help="nome da change ativa em openspec/changes/")
    parser.add_argument("--root", type=Path, default=Path.cwd())
    args = parser.parse_args()
    root = args.root.resolve()
    failures = validate(root, args.change)
    if failures:
        for failure in failures:
            print(f"[FALHA] {failure}", file=sys.stderr)
        return 1
    print(f"[OK] Prontidão OpenSpec + AIUP válida para {args.change}; implementação liberada.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
