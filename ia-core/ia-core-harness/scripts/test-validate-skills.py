#!/usr/bin/env python3
"""Exercise skill catalog generation and frontmatter validation."""

import subprocess
import tempfile
from pathlib import Path


ROOT = Path(__file__).resolve().parents[2]
VALIDATOR = ROOT / ".agents" / "scripts" / "validate-skills.py"


def create_skill(root: Path, frontmatter: str) -> Path:
    skill_dir = root / ".agents" / "skills" / "sample-skill"
    skill_dir.mkdir(parents=True, exist_ok=True)
    (skill_dir / "SKILL.md").write_text(
        f"---\n{frontmatter}---\n\n# Sample skill\n",
        encoding="utf-8",
    )
    return skill_dir / "SKILL.md"


def run_validator(root: Path, *args: str) -> subprocess.CompletedProcess[str]:
    return subprocess.run(
        ["python3", str(VALIDATOR), *args, str(root)],
        check=False,
        capture_output=True,
        text=True,
    )


def main() -> None:
    valid_frontmatter = (
        "name: sample-skill\n"
        "description: A sample skill used to test the catalog validator.\n"
        "version: 1.0.0\n"
        "platforms:\n  - markdown\n"
        "tags:\n  - testing\n"
    )
    with tempfile.TemporaryDirectory(prefix="skill-catalog-") as directory:
        root = Path(directory)
        skill_file = create_skill(root, valid_frontmatter)
        generated = run_validator(root, "--write")
        if generated.returncode:
            raise AssertionError(generated.stderr)
        checked = run_validator(root, "--check")
        if checked.returncode:
            raise AssertionError(checked.stderr)
        readme = root / ".agents" / "skills" / "README.md"
        if "[sample-skill](sample-skill/SKILL.md)" not in readme.read_text(encoding="utf-8"):
            raise AssertionError("generated catalog does not link to the discovered skill")
        if not skill_file.is_file():
            raise AssertionError("test fixture skill was not created")

        skill_file.write_text("---\nname: wrong-name\ndescription: Broken metadata.\n---\n", encoding="utf-8")
        invalid_metadata = run_validator(root, "--check")
        if invalid_metadata.returncode == 0 or "does not match directory" not in invalid_metadata.stderr:
            raise AssertionError("validator accepted a skill with a mismatched name")

        skill_file.write_text("---\nname: sample-skill\n---\n", encoding="utf-8")
        missing_description = run_validator(root, "--check")
        if missing_description.returncode == 0 or "description" not in missing_description.stderr:
            raise AssertionError("validator accepted a skill without a description")

        create_skill(root, valid_frontmatter)
        run_validator(root, "--write")
        readme.write_text(readme.read_text(encoding="utf-8") + "\n[broken](missing/SKILL.md)\n", encoding="utf-8")
        stale_catalog = run_validator(root, "--check")
        if stale_catalog.returncode == 0 or "is stale" not in stale_catalog.stderr:
            raise AssertionError("validator accepted a catalog with an invalid skill link")

    print("Skill catalog tests passed.")


if __name__ == "__main__":
    main()
