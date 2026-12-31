#!/usr/bin/env python3
"""
Harness Traceability - Rastreabilidade CDU/RN/TC <-> task <-> codigo <-> teste via SPARQL.

Implementa a task T-012 da change `ia-core-ontology-harness-estrutura`.

Este script e a camada de consulta da skill :SkillAIUP (CDU/RN/TC canônicos em
docs/) e expõe a rastreabilidade bidirecional modelada na ontologia
`harness-estrutura.owl`:

    Task --referenciaCDU--> :ArtefatoAIUP (CDU)
    Task --referenciaRN-->  :ArtefatoAIUP (RN)
    Task --referenciaTC-->  :ArtefatoAIUP (TC)
    Task --alteraArquivo--> :Configuracao
    :Configuracao --validaTC--> :ArtefatoAIUP (TC)

As consultas sao executadas com SPARQL 1.1 sobre o OpenLlet embarcado
(owlready2), sem servidor triple store externo (decisao D-18 do design).

Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
Docs: docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md,
      docs/business-rules/RN-HARNESS-OWL-001.md,
      docs/test_cases/TC-HARNESS-OWL-001.md
"""

import argparse
import atexit
import logging
import os
import tempfile
from pathlib import Path

from owlready2 import get_ontology, default_world
from rdflib import Graph

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

HARNESS_ROOT = Path(__file__).resolve().parents[5]  # ia-core-harness
WORKSPACE_ROOT = HARNESS_ROOT.parent  # ia-core

ONTOLOGY_PATH = str(
    WORKSPACE_ROOT / "ia-core-service" / "src" / "main" / "resources"
    / "ontology" / "harness-estrutura.owl"
)

NAMESPACE = "http://ia-core.org/harness/estrutura#"
NAMED_GRAPH = "urn:ia-core:harness:estrutura"

# Skill da AIUP a que este script esta conectado (CDU/RN/TC canônicos).
SKILL_CONECTADA = "SkillAIUP"


def _carregar_turtle_via_rdfxml(caminho_owl):
    """Converte um arquivo .owl Turtle em RDF/XML (via rdflib) e carrega
    via owlready2.

    O owlready2 nao possui parser Turtle completo. Como a ontologia
    ``harness-estrutura.owl`` e escrita em Turtle, esta funcao converte o
    arquivo para RDF/XML em um arquivo temporario e carrega-o no world,
    preservando o conteúdo original sem modificar o arquivo de origem.
    (Mesma estrategia de harness_loader.py.)
    """
    g = Graph()
    g.parse(caminho_owl, format="turtle")

    tmp = tempfile.NamedTemporaryFile(suffix=".rdf", delete=False)
    tmp_path = tmp.name
    g.serialize(destination=tmp_path, format="xml")
    tmp.close()

    def _limpar_temp(p=tmp_path):
        try:
            if os.path.exists(p):
                os.unlink(p)
        except OSError:
            pass
    atexit.register(_limpar_temp)

    logger.info("Ontologia convertida de Turtle para RDF/XML via rdflib")
    return get_ontology(tmp_path).load(format="rdfxml")


def _carregar_ontologia():
    """Carrega `harness-estrutura.owl` no default_world (OpenLlet), se existir.

    Retorna a ontologia carregada ou None quando o arquivo ainda nao foi
    criado (responsabilidade das tasks T-001/T-010). Nao gera excecao para
    permitir a execucao do script mesmo antes da ontologia existir.
    """
    if not os.path.exists(ONTOLOGY_PATH):
        logger.warning(
            "Ontologia nao encontrada (%s); consulta SPARQL retornara vazio. "
            "Crie harness-estrutura.owl (task T-001) antes de consultar rastreabilidade.",
            ONTOLOGY_PATH,
        )
        return None
    try:
        # O arquivo .owl e gravado em Turtle; especificar o formato evita erro
        # de deteccao automática do owlready2 (mesma convencao de harness_loader.py).
        onto = get_ontology(ONTOLOGY_PATH).load(format="turtle")
        if len(list(onto.classes())) == 0:
            raise ValueError("nenhuma classe carregada pelo parser Turtle nativo")
        logger.info(f"Ontologia carregada para rastreabilidade: {ONTOLOGY_PATH}")
        return onto
    except Exception as exc_turtle:  # noqa: BLE001
        logger.warning(
            f"Falha ao carregar ontologia em Turtle ({exc_turtle}); convertendo via rdflib para RDF/XML"
        )
        try:
            onto = _carregar_turtle_via_rdfxml(ONTOLOGY_PATH)
            logger.info(f"Ontologia carregada via RDF/XML: {ONTOLOGY_PATH}")
            return onto
        except Exception as exc_auto:  # noqa: BLE001
            logger.warning(f"Falha ao carregar ontologia: {exc_auto}")
            return None


def consultar_rastreabilidade(task_id, ontology=None):
    """Consulta rastreabilidade de uma task via SPARQL.

    Retorna lista de tuplas (cdu, rn, tc, arquivo, teste) para a task
    informada, utilizando as propriedades objeto da ontologia:
    referenciaCDU, referenciaRN, referenciaTC, alteraArquivo, validaTC.

    Quando ``ontology`` é informada, executa a consulta no world dessa
    ontologia (isolado), evitando contaminar/sofrer contaminacao do
    ``default_world`` do owlready2.

    Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
    Conectado à skill :SkillAIUP.
    """
    if ontology is not None:
        world = getattr(ontology, "world", default_world)
    else:
        onto = _carregar_ontologia()
        world = getattr(onto, "world", default_world) if onto is not None else default_world

    query = f"""
    PREFIX : <{NAMESPACE}>
    SELECT ?cdu ?rn ?tc ?arquivo ?teste WHERE {{
        :{task_id} :referenciaCDU ?cdu ;
                   :referenciaRN ?rn ;
                   :referenciaTC ?tc ;
                   :alteraArquivo ?arquivo ;
                   :validaTC ?teste .
    }}
    """
    try:
        results = list(world.sparql(query))
    except Exception as exc:  # noqa: BLE001
        logger.warning(f"Falha na consulta SPARQL para {task_id}: {exc}")
        results = []
    return results


def _formatar_valor(valor):
    """Converte um termo de consulta SPARQL (Thing ou literal) para string."""
    if valor is None:
        return ""
    try:
        return getattr(valor, "name", str(valor))
    except Exception:
        return str(valor)


def main():
    parser = argparse.ArgumentParser(
        description="Harness Traceability - consulta CDU/RN/TC <-> task <-> codigo <-> teste via SPARQL"
    )
    parser.add_argument(
        "--task",
        required=True,
        help="ID da task para consultar (ex: T-012)",
    )
    args = parser.parse_args()

    results = consultar_rastreabilidade(args.task)
    logger.info(
        "Rastreabilidade para %s (skill %s): %d resultado(s)",
        args.task,
        SKILL_CONECTADA,
        len(results),
    )
    for r in results:
        logger.info(
            "  CDU=%s, RN=%s, TC=%s, Arquivo=%s, Teste=%s",
            _formatar_valor(r[0]),
            _formatar_valor(r[1]),
            _formatar_valor(r[2]),
            _formatar_valor(r[3]),
            _formatar_valor(r[4]),
        )


if __name__ == "__main__":
    main()
