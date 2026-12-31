#!/usr/bin/env python3
"""
harness_tdd.py - Registro de ciclos TDD Red→Green→Refactor por TC AIUP.

Implementa a tarefa OpenSpec T-032 da change ia-core-ontology-harness-estrutura.

Funcionalidades:
- Cria indivíduos :CicloTDD para cada fase (Red, Green, Refactor) do ciclo TDD por TC AIUP
- Propriedade :validaTC ligando o :Configuracao do teste ao :ArtefatoAIUP do TC
- Registra :ImpedimentoTecnico quando teste prévio não é possível
- Conecta a task T-032 à skill :SkillTDD via :temSkill

Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
Docs: docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md,
      docs/business-rules/RN-HARNESS-OWL-001.md,
      docs/test_cases/TC-HARNESS-OWL-001.md
"""

import argparse
import logging
import sys
from datetime import datetime, timezone
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from harness_loader import (  # noqa: E402
    carregar_ontologia,
    _garantir_classe,
    _garantir_propriedade_objeto,
    _garantir_propriedade_dados,
    _individuo_existente_ou_criar,
    _escapar_turtle,
    _anexar_blocos_ao_owl,
    NAMESPACE,
    HARNESS_ROOT,
    ONTOLOGY_PATH,
)

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

TC_AIUP = "TC-HARNESS-OWL-001"
TASK_ID = "T-032"
CHANGE_NAME = "ia-core-ontology-harness-estrutura"

FASES_TDD = ["Red", "Green", "Refactor"]


def now_iso() -> str:
    return datetime.now(timezone.utc).isoformat(timespec="seconds").replace("+00:00", "Z")


def _garantir_estrutura_tdd(onto):
    """Garante classes e propriedades necessárias para ciclos TDD na ontologia."""
    ns = onto.get_namespace(NAMESPACE)

    cls_ciclo_tdd = _garantir_classe(onto, "CicloTDD")
    cls_impedimento = _garantir_classe(onto, "ImpedimentoTecnico")
    cls_configuracao = _garantir_classe(onto, "Configuracao")
    cls_artefato_aiup = _garantir_classe(onto, "ArtefatoAIUP")
    cls_task = _garantir_classe(onto, "Task")
    cls_skill = _garantir_classe(onto, "Skill")

    prop_valida_tc = _garantir_propriedade_objeto(onto, "validaTC")
    prop_tem_skill = _garantir_propriedade_objeto(onto, "temSkill")
    prop_tem_caminho = _garantir_propriedade_dados(onto, "temCaminhoArquivo")
    prop_tem_descricao = _garantir_propriedade_dados(onto, "temDescricao")
    prop_tem_status = _garantir_propriedade_dados(onto, "temStatus")

    return {
        "CicloTDD": cls_ciclo_tdd,
        "ImpedimentoTecnico": cls_impedimento,
        "Configuracao": cls_configuracao,
        "ArtefatoAIUP": cls_artefato_aiup,
        "Task": cls_task,
        "Skill": cls_skill,
        "validaTC": prop_valida_tc,
        "temSkill": prop_tem_skill,
        "temCaminhoArquivo": prop_tem_caminho,
        "temDescricao": prop_tem_descricao,
        "temStatus": prop_tem_status,
    }


def _encontrar_artefato_aiup(onto, tc_id):
    """Encontra indivíduo :ArtefatoAIUP correspondente ao TC AIUP."""
    ns = onto.get_namespace(NAMESPACE)
    for ind in onto.individuals():
        if ind.name == tc_id or ind.name == tc_id.replace("-", "_"):
            return ind
    cls = getattr(ns, "ArtefatoAIUP", None)
    if cls is not None:
        for ind in cls.instances():
            if ind.name == tc_id or ind.name == tc_id.replace("-", "_"):
                return ind
    return None


def _criar_artefato_aiup_tc(onto, estruturas, tc_id):
    """Cria ou retorna o :ArtefatoAIUP para o TC AIUP."""
    existente = _encontrar_artefato_aiup(onto, tc_id)
    if existente is not None:
        return existente

    cls_artefato = estruturas["ArtefatoAIUP"]
    prop_descricao = estruturas["temDescricao"]
    name = tc_id.replace("-", "_")
    ind = _individuo_existente_ou_criar(cls_artefato, name)
    if ind is not None:
        ind.temDescricao = [f"Artefato AIUP: Caso de Teste {tc_id}"]
    return ind


def _criar_configuracao_teste(onto, estruturas, tc_id):
    """Cria :Configuracao para o teste do TC e vincula via :validaTC ao :ArtefatoAIUP."""
    ns = onto.get_namespace(NAMESPACE)
    cls_config = estruturas["Configuracao"]
    prop_caminho = estruturas["temCaminhoArquivo"]
    prop_descricao = estruturas["temDescricao"]
    prop_valida_tc = estruturas["validaTC"]

    config_name = f"configuracao_teste_{tc_id.replace('-', '_')}"
    config_ind = _individuo_existente_ou_criar(cls_config, config_name)
    if config_ind is None:
        return None

    config_ind.temCaminhoArquivo = [
        "src/main/python/owl/harness_estrutura/harness_tdd.py"
    ]
    config_ind.temDescricao = [
        f"Configuracao de execucao de teste para {tc_id} "
        f"(ciclos TDD Red→Green→Refactor)"
    ]

    artefato_tc = _criar_artefato_aiup_tc(onto, estruturas, tc_id)
    if artefato_tc is not None:
        config_ind.validaTC.append(artefato_tc)
        logger.info(
            ":validaTC vinculado: :%s -> :%s", config_ind.name, artefato_tc.name)

    return config_ind


def _encontrar_classe_por_nome(onto, nome):
    """Encontra uma classe OWL pelo nome, evitando punning (classe vs individuo)."""
    for cls_cand in onto.classes():
        if cls_cand.name == nome:
            return cls_cand
    return None


def _conectar_skill_tdd(onto, estruturas, task_ind):
    """Conecta a task T-032 à skill :SkillTDD via :temSkill."""
    ns = onto.get_namespace(NAMESPACE)
    cls_skill = estruturas["Skill"]
    prop_tem_skill = estruturas["temSkill"]

    skill_tdd_cls = _encontrar_classe_por_nome(onto, "SkillTDD")
    if skill_tdd_cls is None:
        skill_tdd_cls = type("SkillTDD", (cls_skill,), {"namespace": onto})
        setattr(ns, "SkillTDD", skill_tdd_cls)

    skill_ind = _individuo_existente_ou_criar(skill_tdd_cls, "harness_tdd")
    if skill_ind is not None and task_ind is not None:
        task_ind.temSkill.append(skill_ind)
        logger.info(":temSkill vinculado: :%s -> :%s", task_ind.name, skill_ind.name)


def _criar_ciclos_tdd(onto, estruturas, tc_id):
    """Cria indivíduos :CicloTDD para cada fase Red→Green→Refactor."""
    ns = onto.get_namespace(NAMESPACE)
    cls_ciclo = estruturas["CicloTDD"]
    prop_status = estruturas["temStatus"]
    prop_descricao = estruturas["temDescricao"]

    ciclos = []
    for fase in FASES_TDD:
        ciclo_name = f"ciclo_tdd_{tc_id.replace('-', '_')}_{fase.lower()}"
        ciclo_ind = _individuo_existente_ou_criar(cls_ciclo, ciclo_name)
        if ciclo_ind is None:
            continue
        ciclo_ind.temStatus = ["registrado"]
        ciclo_ind.temDescricao = [
            f"Ciclo TDD {fase} para {tc_id}: fase {fase} do Red→Green→Refactor"
        ]
        ciclos.append(ciclo_ind)
        logger.info(":CicloTDD criado: :%s (fase=%s)", ciclo_ind.name, fase)

    return ciclos


def _registrar_impedimento_tecnico(onto, estruturas, tc_id, motivo):
    """Registra :ImpedimentoTecnico quando teste prévio não é possível."""
    ns = onto.get_namespace(NAMESPACE)
    cls_imp = estruturas["ImpedimentoTecnico"]
    prop_status = estruturas["temStatus"]
    prop_descricao = estruturas["temDescricao"]

    imp_name = f"impedimento_tecnico_{tc_id.replace('-', '_')}"
    imp_ind = _individuo_existente_ou_criar(cls_imp, imp_name)
    if imp_ind is None:
        return None

    imp_ind.temStatus = ["pendente"]
    imp_ind.temDescricao = [
        f"Impedimento tecnico para {tc_id}: {motivo}"
    ]
    logger.info(":ImpedimentoTecnico registrado: :%s", imp_ind.name)
    return imp_ind


def _persistir_turtle(estruturas, config_ind, task_ind, ciclos, impedimento):
    """Gera blocos Turtle e persiste no arquivo OWL (idempotente)."""
    blocos = []

    # Bloco :Configuracao com :validaTC
    if config_ind is not None:
        caminho = config_ind.temCaminhoArquivo[0] if config_ind.temCaminhoArquivo else ""
        desc = config_ind.temDescricao[0] if config_ind.temDescricao else ""
        blocos.append(
            f":{config_ind.name} a :Configuracao ;\n"
            f'    :temCaminhoArquivo "{_escapar_turtle(caminho)}"^^xsd:string ;\n'
            f'    :temDescricao "{_escapar_turtle(desc)}"^^xsd:string .\n'
        )
        # :validaTC -> :ArtefatoAIUP
        for val in config_ind.validaTC:
            blocos.append(
                f":{config_ind.name} :validaTC :{val.name} .\n"
            )

    # Bloco :Task T-032 -> :temSkill :SkillTDD
    if task_ind is not None:
        desc = task_ind.temDescricao[0] if task_ind.temDescricao else f"Task {TASK_ID}"
        status = task_ind.temStatus[0] if task_ind.temStatus else "in_progress"
        blocos.append(
            f":{task_ind.name} a :Task ;\n"
            f'    :temDescricao "{_escapar_turtle(desc)}"^^xsd:string ;\n'
            f'    :temStatus "{_escapar_turtle(status)}"^^xsd:string .\n'
        )
        for skill_val in task_ind.temSkill:
            blocos.append(
                f":{task_ind.name} :temSkill :{skill_val.name} .\n"
            )

    # Blocos :CicloTDD
    for ciclo in ciclos:
        desc = ciclo.temDescricao[0] if ciclo.temDescricao else ""
        status = ciclo.temStatus[0] if ciclo.temStatus else "registrado"
        blocos.append(
            f":{ciclo.name} a :CicloTDD ;\n"
            f'    :temStatus "{_escapar_turtle(status)}"^^xsd:string ;\n'
            f'    :temDescricao "{_escapar_turtle(desc)}"^^xsd:string .\n'
        )

    # Bloco :ImpedimentoTecnico
    if impedimento is not None:
        desc = impedimento.temDescricao[0] if impedimento.temDescricao else ""
        status = impedimento.temStatus[0] if impedimento.temStatus else "pendente"
        blocos.append(
            f":{impedimento.name} a :ImpedimentoTecnico ;\n"
            f'    :temStatus "{_escapar_turtle(status)}"^^xsd:string ;\n'
            f'    :temDescricao "{_escapar_turtle(desc)}"^^xsd:string .\n'
        )

    if not blocos:
        logger.info("Nenhum bloco Turtle para persistir")
        return

    _anexar_blocos_ao_owl(
        ONTOLOGY_PATH,
        blocos,
        "INDIVÍDUOS :TDD (populados a partir de harness_tdd.py)",
    )
    logger.info("Ontologia persistida com %d bloco(s) Turtle de TDD", len(blocos))


def main():
    parser = argparse.ArgumentParser(description="Registro de ciclos TDD por TC AIUP")
    parser.add_argument("--tc", default=TC_AIUP, help="ID do TC AIUP")
    parser.add_argument(
        "--impedimento",
        action="store_true",
        help="Registrar impedimento tecnico (teste previo nao possivel)",
    )
    parser.add_argument(
        "--motivo-impedimento",
        default="",
        help="Motivo do impedimento tecnico",
    )
    args = parser.parse_args()

    onto, world = carregar_ontologia()
    estruturas = _garantir_estrutura_tdd(onto)

    # Criar ou recuperar a task T-032 e conectar à skill :SkillTDD
    cls_task = estruturas["Task"]
    task_ind = _individuo_existente_ou_criar(cls_task, TASK_ID)
    if task_ind is not None:
        task_ind.temStatus = ["in_progress"]
        task_ind.temDescricao = [
            f"Criar harness_tdd.py - ciclos TDD por TC {args.tc}"
        ]
        _conectar_skill_tdd(onto, estruturas, task_ind)
        logger.info("Task :%s conectada à skill :SkillTDD", TASK_ID)

    impedimento = None
    if args.impedimento:
        motivo = args.motivo_impedimento or "Teste previo nao executavel no ambiente atual"
        impedimento = _registrar_impedimento_tecnico(onto, estruturas, args.tc, motivo)
        _persistir_turtle(estruturas, None, task_ind, [], impedimento)
        logger.info("Impedimento tecnico registrado para %s", args.tc)
    else:
        # Criar configuracao de teste e vincular :validaTC ao TC AIUP
        config_ind = _criar_configuracao_teste(onto, estruturas, args.tc)
        # Criar ciclos TDD Red→Green→Refactor
        ciclos = _criar_ciclos_tdd(onto, estruturas, args.tc)
        # Persistir no arquivo OWL
        _persistir_turtle(estruturas, config_ind, task_ind, ciclos, None)
        logger.info(
            "Ciclos TDD registrados para %s: %d ciclo(s), :validaTC vinculado, :SkillTDD conectado",
            args.tc, len(ciclos))


if __name__ == "__main__":
    main()
