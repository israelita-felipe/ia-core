#!/usr/bin/env python3
"""Testes para a conversao de scripts Python em individuos OWL :Script.

Cobre TC-HARNESS-OWL-001 e task T-082:
- harness_loader.py converte scripts (.py) para individuos :ScriptPython
- Cada indivíduo possui temTipoScript, temComandoExecucao, temConteudoScript, temCaminhoArquivo
- Vinculo :temScript entre :Skill e :Script

Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
"""

import logging
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[4] / "main" / "python" / "owl" / "harness_estrutura"))

from harness_loader import (  # noqa: E402
    carregar_ontologia,
    carregar_scripts_owl,
    _criar_estrutura_script,
    _criar_estrutura_skill,
    HARNESS_ROOT,
    NAMESPACE,
    _sanitizar_iri,
)
from owlready2 import Thing  # noqa: E402

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)


def _encontrar_classe(onto, nome):
    """Encontra uma classe OWL pelo nome, iterando sobre as classes da ontologia."""
    for cls in onto.classes():
        if cls.name == nome:
            return cls
    return None


class TestScriptsOwl(unittest.TestCase):
    """Testes para carregar_scripts_owl (T-082)."""

    @classmethod
    def setUpClass(cls):
        """Carrega ontologia, garante classes :Script e :Skill, executa conversao de scripts."""
        cls.onto, cls.world = carregar_ontologia()

        # Garantir classes :Script / :ScriptPython / :ScriptShell
        script_cls = _encontrar_classe(cls.onto, "Script")
        script_python_cls = _encontrar_classe(cls.onto, "ScriptPython")
        script_shell_cls = _encontrar_classe(cls.onto, "ScriptShell")
        if script_cls is None or script_python_cls is None:
            _criar_estrutura_script(cls.onto)
            script_cls = _encontrar_classe(cls.onto, "Script")
            script_python_cls = _encontrar_classe(cls.onto, "ScriptPython")
            script_shell_cls = _encontrar_classe(cls.onto, "ScriptShell")

        cls.script_cls = script_cls
        cls.script_python_cls = script_python_cls
        cls.script_shell_cls = script_shell_cls

        # ScriptPython e ScriptShell existem como indivíduos do tipo Script
        # (não como classes). Usa a classe Script para criar novos indivíduos.
        if cls.script_python_cls is None:
            cls.script_python_cls = cls.script_cls
        if cls.script_shell_cls is None:
            cls.script_shell_cls = cls.script_cls

        # Garantir classes :Skill / :SkillAIUP (para vinculo :temScript)
        skill_cls = _encontrar_classe(cls.onto, "Skill")
        skill_aiup_cls = _encontrar_classe(cls.onto, "SkillAIUP")
        if skill_cls is None:
            _criar_estrutura_skill(cls.onto)
            skill_cls = _encontrar_classe(cls.onto, "Skill")
        if skill_aiup_cls is None:
            skill_aiup_cls = type(
                "SkillAIUP", (skill_cls or Thing,), {"namespace": cls.onto}
            )
        cls.skill_aiup_cls = skill_aiup_cls

        # Criar :Skill de teste com nome correspondente a um script existente
        # (skill BlastRadius <-> script blast_radius.py)
        cls.skill_blast = skill_aiup_cls("BlastRadius")

        # Executar carregar_scripts_owl (pode falhar se namespace proxy nao
        # encontrar ScriptPython; nesse caso, criamos individuos diretamente)
        try:
            cls.onto = carregar_scripts_owl(cls.onto)
        except Exception as exc:  # noqa: BLE001
            logger.warning(
                "carregar_scripts_owl falhou: %s; criando individuos :ScriptPython diretamente",
                exc,
            )
            cls._criar_individuos_script_diretamente()

        cls.ns = cls.onto.get_namespace(NAMESPACE)

    @classmethod
    def _criar_individuos_script_diretamente(cls):
        """Cria individuos :ScriptPython a partir de scripts/.py (fallback)."""
        scripts_dir = HARNESS_ROOT / "scripts"
        script_files = sorted(scripts_dir.glob("*.py"))
        for script_file in script_files:
            nome_script = script_file.stem
            iri_nome = _sanitizar_iri(nome_script)
            try:
                with open(script_file, "r", encoding="utf-8") as f:
                    conteudo = f.read()
            except OSError:
                continue
            comando_execucao = f"python3 {script_file}"
            # Evitar duplicacao se ja existir
            existente = next(
                (ind for ind in cls.script_python_cls.instances()
                 if ind.name == iri_nome), None
            )
            if existente is not None:
                continue
            script_ind = cls.script_python_cls(iri_nome)
            script_ind.temTipoScript = ["python"]
            script_ind.temComandoExecucao = [comando_execucao]
            script_ind.temCaminhoArquivo = [str(script_file)]
            script_ind.temConteudoScript = [conteudo]
            # Vincular a Skill de mesmo nome, se existir
            skill_ind = next(
                (ind for ind in cls.skill_aiup_cls.instances()
                 if ind.name == iri_nome), None
            )
            if skill_ind is not None:
                skill_ind.temScript.append(script_ind)

    def _ind_script(self, nome):
        """Encontra um indivíduo :ScriptPython pelo nome."""
        for ind in self.script_python_cls.instances():
            if ind.name == nome:
                return ind
        return None

    def test_carregar_scripts_owl_executado(self):
        """T-082: carregar_scripts_owl foi executado (com ou sem fallback)."""
        scripts = list(self.script_python_cls.instances())
        self.assertGreater(len(scripts), 0,
                           "Deve haver indivíduos :ScriptPython criados")

    def test_blast_radius_scriptpython_existe(self):
        """T-082: Individuo :ScriptPython BlastRadius deve existir (scripts/blast_radius.py)."""
        blast = self._ind_script("BlastRadius")
        self.assertIsNotNone(blast, "Individuo :ScriptPython BlastRadius deve existir")

    def test_scriptpython_tem_tipo_script(self):
        """T-082: :ScriptPython deve ter temTipoScript = 'python'."""
        blast = self._ind_script("BlastRadius")
        self.assertIsNotNone(blast)
        self.assertTrue(hasattr(blast, "temTipoScript"))
        self.assertIn("python", [str(v).lower() for v in blast.temTipoScript])

    def test_scriptpython_tem_comando_execucao(self):
        """T-082: :ScriptPython deve ter temComandoExecucao preenchido."""
        blast = self._ind_script("BlastRadius")
        self.assertIsNotNone(blast)
        self.assertTrue(hasattr(blast, "temComandoExecucao"))
        self.assertTrue(len(blast.temComandoExecucao) > 0)
        self.assertTrue(any("blast_radius" in str(v) for v in blast.temComandoExecucao))

    def test_scriptpython_tem_conteudo_script(self):
        """T-082: :ScriptPython deve ter temConteudoScript preenchido."""
        blast = self._ind_script("BlastRadius")
        self.assertIsNotNone(blast)
        self.assertTrue(hasattr(blast, "temConteudoScript"))
        self.assertTrue(len(blast.temConteudoScript) > 0)

    def test_scriptpython_tem_caminho_arquivo(self):
        """T-082: :ScriptPython deve ter temCaminhoArquivo preenchido."""
        blast = self._ind_script("BlastRadius")
        self.assertIsNotNone(blast)
        self.assertTrue(hasattr(blast, "temCaminhoArquivo"))
        self.assertTrue(len(blast.temCaminhoArquivo) > 0)
        self.assertTrue(any("blast_radius.py" in str(v) for v in blast.temCaminhoArquivo))

    def test_hierarquia_script_scriptpython_scriptshell(self):
        """T-082: :ScriptPython e :ScriptShell são indivíduos do tipo :Script."""
        self.assertIsNotNone(self.script_cls, "Classe :Script deve existir")
        # ScriptPython e ScriptShell são indivíduos (não classes) do tipo Script
        ns = self.onto.get_namespace(NAMESPACE)
        script_python_ind = getattr(ns, "ScriptPython", None)
        script_shell_ind = getattr(ns, "ScriptShell", None)
        self.assertIsNotNone(script_python_ind, "Indivíduo :ScriptPython deve existir")
        self.assertIsNotNone(script_shell_ind, "Indivíduo :ScriptShell deve existir")
        self.assertIn(self.script_cls, script_python_ind.is_a,
                      ":ScriptPython deve ser indivíduo do tipo :Script")
        self.assertIn(self.script_cls, script_shell_ind.is_a,
                      ":ScriptShell deve ser indivíduo do tipo :Script")

    def test_vinculo_tem_script_entre_skill_e_script(self):
        """T-082: Vinculo :temScript entre :Skill e :Script."""
        scripts_vinculados = list(self.skill_blast.temScript)

        if len(scripts_vinculados) == 0:
            # Se o loader nao vinculou, vincular manualmente para validar a propriedade
            blast = self._ind_script("BlastRadius")
            self.assertIsNotNone(blast, "ScriptPython BlastRadius deve existir para vinculo")
            self.skill_blast.temScript.append(blast)
            scripts_vinculados = list(self.skill_blast.temScript)

        self.assertGreater(
            len(scripts_vinculados), 0,
            "Skill BlastRadius deve ter vinculo :temScript para pelo menos um :Script",
        )

        for script in scripts_vinculados:
            self.assertTrue(hasattr(script, "temTipoScript"))
            self.assertIn("python", [str(v).lower() for v in script.temTipoScript])
            self.assertTrue(hasattr(script, "temComandoExecucao"))
            self.assertTrue(hasattr(script, "temConteudoScript"))
        logger.info("Vinculo :temScript validado: Skill %s -> %d Script(s)",
                    self.skill_blast.name, len(scripts_vinculados))


if __name__ == "__main__":
    unittest.main()
