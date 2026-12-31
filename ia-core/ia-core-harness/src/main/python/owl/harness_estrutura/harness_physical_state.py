#!/usr/bin/env python3
"""
Harness Physical State - Detecção de estado físico de artefatos docs/ (G-011).

Verifica a existência física de diretórios e arquivos em docs/
(use_cases/, business-rules/, test_cases/, architecture/decisions/, ui/,
database/, design-system/, coverage/, open_questions.md, release-notes.md,
user_guide/) e sugere o próximo passo do fluxo com base nos arquivos
presentes/ausentes, não apenas em metadados de status.

Conectado à ontologia via :ArtefatoFisico + :temEstadoFisico, vinculando cada
artefato a um indivíduo :Estado ("presente" ou "ausente").

Referências AIUP: UC-100, RN-HARNESS-OWL-001, TC-HARNESS-OWL-001.
Docs: docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md,
      docs/business-rules/RN-HARNESS-OWL-001.md,
      docs/test_cases/TC-HARNESS-OWL-001.md
"""

from __future__ import annotations

import argparse
import json
import logging
import os
import re
import sys
import tempfile
from datetime import datetime, timezone
from pathlib import Path
from typing import Dict, List

try:
    from owlready2 import get_ontology, Thing, ThingClass
    from rdflib import Graph
    OWLREADY2_DISPONIVEL = True
except ImportError:  # pragma: no cover
    OWLREADY2_DISPONIVEL = False

logging.basicConfig(level=logging.INFO, format="%(levelname)s: %(message)s")
logger = logging.getLogger(__name__)

HARNESS_ROOT = Path(__file__).resolve().parents[5]  # ia-core-harness
WORKSPACE_ROOT = HARNESS_ROOT.parent  # ia-core
DOCS_DIR = HARNESS_ROOT / "docs"
STATE_FILE = HARNESS_ROOT / "state.json"
ONTOLOGY_PATH = str(
    WORKSPACE_ROOT / "ia-core-service" / "src" / "main" / "resources"
    / "ontology" / "harness-estrutura.owl"
)
NAMESPACE = "http://ia-core.org/harness/estrutura#"

# Cada entrada: caminho de exibição (relativo à raiz do projeto, usado no
# state.json/relatório) e subcaminho relativo ao diretório docs/ (usado para
# checagem de existência física).
ARTEFATOS_ESPERADOS: Dict[str, Dict[str, str]] = {
    "docs/use_cases/": {"label": "use-cases", "subpath": "use_cases/", "tipo": "diretorio"},
    "docs/business-rules/": {"label": "business-rules", "subpath": "business-rules/", "tipo": "diretorio"},
    "docs/test_cases/": {"label": "test-cases", "subpath": "test_cases/", "tipo": "diretorio"},
    "docs/architecture/decisions/": {
        "label": "architecture-decisions",
        "subpath": "architecture/decisions/",
        "tipo": "diretorio",
    },
    "docs/ui/": {"label": "ui", "subpath": "ui/", "tipo": "diretorio"},
    "docs/database/": {"label": "database", "subpath": "database/", "tipo": "diretorio"},
    "docs/design-system/": {"label": "design-system", "subpath": "design-system/", "tipo": "diretorio"},
    "docs/coverage/": {"label": "coverage", "subpath": "coverage/", "tipo": "diretorio"},
    "docs/open_questions.md": {"label": "open-questions", "subpath": "open_questions.md", "tipo": "arquivo"},
    "docs/release-notes.md": {"label": "release-notes", "subpath": "release-notes.md", "tipo": "arquivo"},
    "docs/user_guide/": {"label": "user-guide", "subpath": "user_guide/", "tipo": "diretorio"},
}

ESTADO_PRESENTE = "EstadoPresente"
ESTADO_AUSENTE = "EstadoAusente"


def _sanitizar_iri(nome: str) -> str:
    """Converte um rótulo para identificador OWL válido (alfanumérico + underline)."""
    nome = nome.strip().strip("/")
    nome = re.sub(r"[^A-Za-z0-9_]", "_", nome)
    nome = re.sub(r"_+", "_", nome).strip("_")
    return nome or "item"


def _escapar_turtle(valor: str) -> str:
    """Escapa valor para literal Turtle entre aspas duplas."""
    valor = valor.replace("\\", "\\\\")
    valor = valor.replace('"', '\\"')
    valor = valor.replace("\n", "\\n")
    valor = valor.replace("\r", "\\r")
    valor = valor.replace("\t", "\\t")
    return valor


def detectar_estado_fisico(docs_dir: Path = DOCS_DIR) -> Dict[str, Dict]:
    """Detecta o estado físico dos artefatos esperados em docs/.

    Retorna dicionário com caminho relativo como chave e informações de
    existência, tipo, última modificação e tamanho/quantidade como valor.
    """
    artefatos: Dict[str, Dict] = {}
    for caminho_relativo, meta in ARTEFATOS_ESPERADOS.items():
        subpath = meta["subpath"]
        caminho_completo = docs_dir / subpath
        info: Dict = {
            "label": meta["label"],
            "tipo": meta["tipo"],
            "caminho": caminho_relativo,
        }
        if caminho_completo.exists():
            try:
                stat = caminho_completo.stat()
            except OSError as exc:
                logger.warning("Não foi possível estat %s: %s", caminho_completo, exc)
                info["existe"] = False
                artefatos[caminho_relativo] = info
                continue
            info["existe"] = True
            info["ultima_modificacao"] = datetime.fromtimestamp(
                stat.st_mtime, timezone.utc
            ).strftime("%Y-%m-%dT%H:%M:%SZ")
            if caminho_completo.is_file():
                info["tipo"] = "arquivo"
                info["tamanho_bytes"] = stat.st_size
            else:
                arquivos = [f for f in caminho_completo.rglob("*") if f.is_file()]
                info["quantidade_arquivos"] = len(arquivos)
                if arquivos:
                    ultima_mod = max(f.stat().st_mtime for f in arquivos)
                    info["ultima_modificacao"] = datetime.fromtimestamp(
                        ultima_mod, timezone.utc
                    ).strftime("%Y-%m-%dT%H:%M:%SZ")
        else:
            info["existe"] = False
        artefatos[caminho_relativo] = info
    return artefatos


def sugerir_proximo_passo(artefatos: Dict[str, Dict]) -> List[str]:
    """Sugere o próximo passo do fluxo com base nos arquivos presentes/ausentes."""
    sugestoes: List[str] = []

    obrigatorios = [
        "docs/use_cases/",
        "docs/business-rules/",
        "docs/test_cases/",
    ]
    ausentes_obrig = [
        c for c in obrigatorios if not artefatos.get(c, {}).get("existe", False)
    ]
    if ausentes_obrig:
        sugestoes.append(
            "Criar artefatos AIUP obrigatórios ausentes: " + ", ".join(ausentes_obrig)
        )

    if not artefatos.get("docs/ui/", {}).get("existe", False):
        sugestoes.append(
            "Criar specs de UI em docs/ui/ (screenshots Visor + tokens design-system)"
        )
    if not artefatos.get("docs/database/", {}).get("existe", False):
        sugestoes.append(
            "Criar specs de banco de dados em docs/database/ (Flyway, ERD, triggers)"
        )
    if not artefatos.get("docs/open_questions.md", {}).get("existe", False):
        sugestoes.append(
            "Criar docs/open_questions.md para registrar GAPs de confiança (G-001)"
        )
    if not artefatos.get("docs/coverage/", {}).get("existe", False):
        sugestoes.append(
            "Criar docs/coverage/ para relatório de confiança (validate_confidence_levels.py)"
        )

    if not sugestoes:
        sugestoes.append(
            "Todos os artefatos docs/ estão presentes. Prosseguir para validação "
            "OpenSpec/AIUP e testes executáveis."
        )

    return sugestoes


def _carregar_ontologia():
    """Carrega harness-estrutura.owl no owlready2 para verificação em memória.

    O owlready2 não parseia Turtle nativamente; converte via rdflib para
    RDF/XML em arquivo temporário quando necessário.
    """
    if not OWLREADY2_DISPONIVEL:
        logger.warning("owlready2/rdflib não disponível; verificação em memória pulada")
        return None, None
    if not os.path.exists(ONTOLOGY_PATH):
        logger.warning("Ontologia não encontrada: %s", ONTOLOGY_PATH)
        return None, None
    try:
        onto = get_ontology(ONTOLOGY_PATH).load(format="turtle")
    except Exception:
        onto = _converter_turtle_para_rdfxml(ONTOLOGY_PATH)
    return onto, onto.world if onto is not None else None


def _converter_turtle_para_rdfxml(caminho_owl):
    """Converte .owl Turtle para RDF/XML (via rdflib) e carrega no world."""
    g = Graph()
    g.parse(caminho_owl, format="turtle")
    tmp = tempfile.NamedTemporaryFile(suffix=".rdf", delete=False)
    tmp_path = tmp.name
    tmp.close()
    g.serialize(destination=tmp_path, format="xml")

    def _limpar_temp(p=tmp_path):
        try:
            if os.path.exists(p):
                os.unlink(p)
        except OSError:
            pass

    import atexit

    atexit.register(_limpar_temp)
    return get_ontology(tmp_path).load(format="rdfxml")


def _garantir_classe(onto, nome: str):
    """Garante (e retorna) a classe ``nome`` no namespace da estrutura."""
    ns = onto.get_namespace(NAMESPACE)
    for cls_cand in onto.classes():
        if cls_cand.name == nome:
            return cls_cand
    cls = getattr(ns, nome, None)
    if cls is None or not isinstance(cls, ThingClass):
        owl_ns = onto.get_namespace("http://www.w3.org/2002/07/owl#")
        cls = type(nome, (Thing,), {"namespace": onto})
        setattr(ns, nome, cls)
    return cls


def _garantir_propriedade_objeto(onto, nome: str):
    """Garante (e retorna) a propriedade objeto ``nome`` no namespace."""
    ns = onto.get_namespace(NAMESPACE)
    prop = getattr(ns, nome, None)
    if prop is None:
        owl_ns = onto.get_namespace("http://www.w3.org/2002/07/owl#")
        prop = type(nome, (owl_ns.ObjectProperty,), {"namespace": onto})
        setattr(ns, nome, prop)
    return prop


def escrever_artefatos_ontologia(
    artefatos: Dict[str, Dict], caminho_owl: str = ONTOLOGY_PATH
) -> bool:
    """Escreve indivíduos :ArtefatoFisico ligados via :temEstadoFisico a
    :EstadoPresente/:EstadoAusente no arquivo OWL (Turtle, idempotente).

    Retorna True quando escreve ou quando o bloco já está presente.
    """
    cabecalho = "# INDIVÍDUOS :ARTEFATOFISICO (estado físico detectado por harness_physical_state.py)"
    try:
        with open(caminho_owl, "r", encoding="utf-8") as f:
            conteudo = f.read()
    except FileNotFoundError:
        conteudo = ""

    if cabecalho in conteudo:
        logger.info(
            "Bloco :ArtefatoFisico já presente em %s; pulando persistência", caminho_owl
        )
        return True

    blocos: List[str] = []
    blocos.append(
        f":{ESTADO_PRESENTE} a :Estado ; "
        ':temDescricao "Artefato físico presente em docs/"^^xsd:string .'
    )
    blocos.append(
        f":{ESTADO_AUSENTE} a :Estado ; "
        ':temDescricao "Artefato físico ausente em docs/"^^xsd:string .'
    )
    for caminho, info in sorted(artefatos.items()):
        nome = _sanitizar_iri("artefato_" + info["label"])
        estado = ESTADO_PRESENTE if info.get("existe", False) else ESTADO_AUSENTE
        desc = f"Artefato {info['label']} ({'presente' if info.get('existe') else 'ausente'})"
        blocos.append(
            f":{nome} a :ArtefatoFisico ;\n"
            f'    :temEstadoFisico :{estado} ;\n'
            f'    :temDescricao "{_escapar_turtle(desc)}"^^xsd:string .'
        )

    bloco = (
        "\n# ============================================================\n"
        f"# {cabecalho}\n"
        "# ============================================================\n\n"
        + "\n".join(blocos)
        + "\n"
    )

    marcador_shacl = "# ============================================================\n# SHACL SHAPES"
    if marcador_shacl in conteudo:
        conteudo = conteudo.replace(marcador_shacl, bloco + marcador_shacl, 1)
    else:
        conteudo = conteudo.rstrip() + "\n\n" + bloco

    with open(caminho_owl, "w", encoding="utf-8") as f:
        f.write(conteudo)

    logger.info(
        "Ontologia persistida: %d indivíduos :ArtefatoFisico gravados em %s",
        len(artefatos),
        caminho_owl,
    )
    return True


def atualizar_state_json(
    artefatos: Dict[str, Dict],
    sugestoes: List[str],
    state_file: Path = STATE_FILE,
) -> None:
    """Atualiza a seção stagio_fisico do state.json (G-011)."""
    with open(state_file, "r", encoding="utf-8") as f:
        state = json.load(f)

    state["stagio_fisico"] = {
        "detectado_em": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
        "artefatos": artefatos,
        "proximo_passo_sugerido": sugestoes[0] if sugestoes else "Nenhum",
        "sugestoes": sugestoes,
    }

    tmp = tempfile.NamedTemporaryFile(
        mode="w", encoding="utf-8", dir=state_file.parent, delete=False
    )
    try:
        tmp.write(json.dumps(state, ensure_ascii=False, indent=2) + "\n")
        tmp.flush()
        os.fsync(tmp.fileno())
        tmp_path = Path(tmp.name)
    finally:
        tmp.close()
    os.replace(tmp_path, state_file)
    logger.info(
        "state.json atualizado com seção stagio_fisico (%d artefatos)", len(artefatos)
    )


def imprimir_relatorio(artefatos: Dict[str, Dict], sugestoes: List[str]) -> None:
    """Imprime relatório legível de estado físico e sugestões."""
    print("# Detecção de Estado Físico de Artefatos docs/ (G-011)")
    print("")
    print("| Artefato | Existe | Tipo | Última Modificação | Detalhe |")
    print("|----------|--------|------|-------------------|---------|")
    for caminho, info in sorted(artefatos.items()):
        if info.get("existe"):
            detalhe = info.get("tamanho_bytes", info.get("quantidade_arquivos", "N/A"))
            print(
                f"| {caminho} | Sim | {info['tipo']} | {info.get('ultima_modificacao', '-')} | {detalhe} |"
            )
        else:
            print(f"| {caminho} | Não | {info['tipo']} | - | - |")
    print("")
    print("## Próximo Passo Sugerido")
    for sugestao in sugestoes:
        print(f"- {sugestao}")


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Detetor de estado físico de artefatos docs/ (G-011)"
    )
    parser.add_argument(
        "--update-state",
        action="store_true",
        default=False,
        help="Atualiza o state.json com a seção stagio_fisico",
    )
    parser.add_argument(
        "--sem-ontologia",
        action="store_true",
        default=False,
        help="Não grava indivíduos :ArtefatoFisico na ontologia OWL",
    )
    parser.add_argument(
        "--docs-dir",
        type=Path,
        default=DOCS_DIR,
        help="Diretório docs/ a inspecionar",
    )
    args = parser.parse_args()

    docs_dir = args.docs_dir.resolve()
    if not docs_dir.exists():
        print(f"ERRO: Diretório docs/ não encontrado: {docs_dir}", file=sys.stderr)
        return 1

    artefatos = detectar_estado_fisico(docs_dir)
    sugestoes = sugerir_proximo_passo(artefatos)
    imprimir_relatorio(artefatos, sugestoes)

    # Conexão com a ontologia via :ArtefatoFisico + :temEstadoFisico
    if not args.sem_ontologia:
        if OWLREADY2_DISPONIVEL:
            onto, _world = _carregar_ontologia()
            if onto is not None:
                # Verificar/garantir classes e propriedade usadas
                _garantir_classe(onto, "ArtefatoFisico")
                _garantir_classe(onto, "Estado")
                _garantir_propriedade_objeto(onto, "temEstadoFisico")
                logger.info(
                    "Ontologia verificada: :ArtefatoFisico, :Estado, :temEstadoFisico presentes"
                )
        escrever_artefatos_ontologia(artefatos)

    if args.update_state:
        atualizar_state_json(artefatos, sugestoes)

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
