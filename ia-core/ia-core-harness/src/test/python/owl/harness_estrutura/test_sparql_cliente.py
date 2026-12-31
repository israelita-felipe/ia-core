#!/usr/bin/env python3
"""Testes de consulta dinâmica SPARQL agente -> cliente (task T-093).

UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
"""

import json
import os
import sys
from pathlib import Path

import pytest

HARNESS_ROOT = Path(__file__).resolve().parents[5]
sys.path.insert(0, str(HARNESS_ROOT / "src" / "main" / "python" / "owl" / "harness_estrutura"))
import harness_loader as hl  # noqa: E402
from owlready2 import Thing, sync_reasoner, default_world  # noqa: E402

NAMESPACE = hl.NAMESPACE
ONTOLOGY_PATH = hl.ONTOLOGY_PATH


def _ontologia_com_clientes():
    from owlready2 import get_ontology
    onto = get_ontology(NAMESPACE)
    world = onto.world
    hl.carregar_clientes_agente(onto)
    # Garantir classe :Persona e indivíduo :Codificador
    ns = onto.get_namespace(NAMESPACE)
    if getattr(ns, "Persona", None) is None:
        ns.Persona = type("Persona", (Thing,), {"namespace": onto})
    if not any(ind.name == "Codificador" for ind in onto.individuals()):
        ns.Persona("Codificador")
    # Garantir propriedade :usaClienteAgente (ObjectProperty, NAO funcional)
    owl_ns = onto.get_namespace("http://www.w3.org/2002/07/owl#")
    if getattr(ns, "usaClienteAgente", None) is None:
        ns.usaClienteAgente = type(
            "usaClienteAgente", (owl_ns.ObjectProperty,), {"namespace": onto}
        )
    for prop_name in ["temProvedor", "temModelo"]:
        if getattr(ns, prop_name, None) is None:
            setattr(
                ns,
                prop_name,
                type(prop_name, (owl_ns.DatatypeProperty,), {"namespace": onto}),
            )
    return onto, world


@pytest.fixture
def onto_bound():
    onto, world = _ontologia_com_clientes()
    hl.vincular_agentes_clientes(onto)
    sync_reasoner(world, infer_property_values=True)
    return onto, world


def test_codificador_usa_cliente_codex(onto_bound):
    onto, world = onto_bound
    q = (
        "PREFIX : <http://ia-core.org/harness/estrutura#> "
        "SELECT ?cliente ?modelo WHERE { "
        ":Codificador :usaClienteAgente ?cliente ; :temModelo ?modelo . }"
    )
    rows = list(world.as_rdflib_graph().query(q))
    assert rows, "Codificador deve ter ao menos um cliente vinculado"
    clientes = [str(r[0]).split("#")[-1] for r in rows]
    assert "Codex" in clientes, f"Esperado Codex, obtido {clientes}"
    modelos = [str(r[1]) for r in rows]
    assert any(m == "codex" for m in modelos), f"Modelo padrão esperado 'codex', obtido {modelos}"


def test_consulta_agentes_por_cliente_codex(onto_bound):
    onto, world = onto_bound
    q = (
        "PREFIX : <http://ia-core.org/harness/estrutura#> "
        "SELECT ?agente WHERE { ?agente :usaClienteAgente :Codex . }"
    )
    rows = list(world.as_rdflib_graph().query(q))
    agentes = [str(r[0]).split("#")[-1] for r in rows]
    assert "Codificador" in agentes, f"Esperado Codificador em {agentes}"


def test_usa_cliente_agente_nao_e_functional(onto_bound):
    onto, world = onto_bound
    ns = onto.get_namespace(NAMESPACE)
    cod = next(ind for ind in onto.individuals() if ind.name == "Codificador")
    # Anexar um segundo cliente para provar que nao e FunctionalProperty
    cod.usaClienteAgente.append(ns.Junie)
    sync_reasoner(world, infer_property_values=True)
    q = "PREFIX : <http://ia-core.org/harness/estrutura#> SELECT ?c WHERE { :Codificador :usaClienteAgente ?c }"
    rows = list(world.as_rdflib_graph().query(q))
    assert len(rows) >= 2, f"Esperado >=2 clientes, obtido {len(rows)}"
    # Verifica que a propriedade nao esta marcada como FunctionalProperty
    owl_ns = onto.get_namespace("http://www.w3.org/2002/07/owl#")
    prop = ns.usaClienteAgente
    is_functional = owl_ns.FunctionalProperty in getattr(prop, "is_a", [])
    assert not is_functional, "usaClienteAgente nao deve ser FunctionalProperty"


def test_modelo_padrao_do_cliente_codex(onto_bound):
    onto, world = onto_bound
    q = (
        "PREFIX : <http://ia-core.org/harness/estrutura#> "
        "SELECT ?modelo WHERE { :Codex :temModeloDefault ?modelo . }"
    )
    rows = list(world.as_rdflib_graph().query(q))
    assert rows, "Codex deve ter temModeloDefault"
    assert str(rows[0][0]) == "codex", f"Esperado 'codex', obtido {rows[0][0]}"


def test_vinculo_dinamico_nao_hardcodeia_provedor(tmp_path):
    onto, world = _ontologia_com_clientes()
    # state.json alternativo: Codificador usa junie
    state = {
        "personas": [
            {"nome": "Codificador", "provedor": "junie", "modelo": "junie-lite"},
        ],
        "change_tracking": {"active_change": None, "changes": {}},
    }
    state_file = tmp_path / "state.json"
    state_file.write_text(json.dumps(state), encoding="utf-8")
    hl.vincular_agentes_clientes(onto, state_json_path=state_file)
    sync_reasoner(world, infer_property_values=True)
    q = (
        "PREFIX : <http://ia-core.org/harness/estrutura#> "
        "SELECT ?cliente ?modelo WHERE { "
        ":Codificador :usaClienteAgente ?cliente ; :temModelo ?modelo . }"
    )
    rows = list(world.as_rdflib_graph().query(q))
    assert rows, "Vinculo dinamico deve existir"
    clientes = [str(r[0]).split("#")[-1] for r in rows]
    assert "Junie" in clientes, f"Esperado Junie (dados dinamicos), obtido {clientes}"
    modelos = [str(r[1]) for r in rows]
    assert any(m == "junie-lite" for m in modelos), f"Esperado 'junie-lite', obtido {modelos}"
