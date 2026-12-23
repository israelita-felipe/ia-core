#!/usr/bin/env python3
"""Testes de detect_harness_orphans.py."""

from __future__ import annotations

import json
import os
import sys
import tempfile
import time
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import detect_harness_orphans as detector  # noqa: E402


def _write(path: Path, content: str = "", age_days: int = 0) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(content, encoding="utf-8")
    if age_days:
        old = time.time() - age_days * 86400
        os.utime(path, (old, old))


class DetectHarnessOrphansTest(unittest.TestCase):

    def setUp(self) -> None:
        self._tmp = tempfile.TemporaryDirectory()
        self.root = Path(self._tmp.name)
        _write(self.root / ".agents/HARNESS.md", "# Harness\n")
        _write(self.root / "AGENTS.md", "# Agentes\n")
        _write(self.root / "state.json", "{}")
        _write(self.root / "config.toml", "")
        _write(self.root / ".agents/skills/skill-viva/SKILL.md", "Skill viva\n")
        _write(self.root / ".agents/skills/skill-orfa/SKILL.md", "Sem uso\n", age_days=120)
        _write(self.root / ".agents/skills/skill-recente/SKILL.md", "Sem uso\n")
        _write(self.root / ".agents/skills/harness-health/SKILL.md", "Protegida\n", age_days=200)
        _write(self.root / ".agents/agents/harness-orchestrator.md", "Persona\n")
        _write(self.root / "scripts/script-orfao.py", "print('x')\n", age_days=150)
        _write(self.root / "openspec/changes/ativa/proposal.md",
               "Usa a skill-viva para orquestração.\n")
        _write(self.root / "openspec/changes/archive/2026-01-01-antiga/proposal.md",
               "Usava script-orfao em outro fluxo-agendado.\n")
        # o script antigo é referenciado apenas pelo archive de "antiga"
        self.elements = detector.discover_elements(self.root)
        active, archived = detector.load_corpus(self.root)
        detector.classify(self.elements, active, archived, 90)
        self.by_name = {e.nome: e for e in self.elements}

    def tearDown(self) -> None:
        self._tmp.cleanup()

    def test_elemento_referenciado_em_change_ativa_e_vivo(self) -> None:
        self.assertEqual("VIVO", self.by_name["skill-viva"].classificacao)
        self.assertTrue(self.by_name["skill-viva"].referencias)

    def test_elemento_sem_uso_e_antigo_e_orfao_provavel(self) -> None:
        self.assertEqual("ORFAO_PROVAVEL", self.by_name["skill-orfa"].classificacao)

    def test_elemento_sem_uso_recente_e_ambiguo(self) -> None:
        self.assertEqual("AMBIGUO", self.by_name["skill-recente"].classificacao)

    def test_elemento_protegido_nunca_e_orfao(self) -> None:
        self.assertEqual("VIVO", self.by_name["harness-health"].classificacao)

    def test_referencia_apenas_em_archive_e_historico(self) -> None:
        self.assertEqual("HISTORICO", self.by_name["script-orfao"].classificacao)

    def test_saida_json_serializavel(self) -> None:
        data = json.dumps([e.to_dict() for e in self.elements])
        parsed = json.loads(data)
        self.assertTrue(all("classificacao" in item for item in parsed))


if __name__ == "__main__":
    unittest.main()
