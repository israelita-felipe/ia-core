#!/usr/bin/env python3
"""
Validador automático de chaves de tradução (i18n) para o ia-core.
<description>
Escaneia o código-fonte Java por chamadas ao mecanismo Translator
(getTranslation("chave") e $(chave)) e verifica se todas as chaves
referenciadas existem nos arquivos .properties correspondentes.
</description>

Uso:
    python3 validate_i18n_keys.py [--module MODULO] [--fail-on-missing]

Argumentos:
    --module MODULO    Nome do módulo para validar (ex: ia-core-security-service-model)
    --fail-on-missing  Retorna código de erro se houver chaves ausentes
    --report           Gera relatório de chaves ausentes ou não utilizadas
"""

import argparse
import re
import sys
from pathlib import Path
from typing import Dict, List, Set, Tuple


def extract_java_translation_keys(java_file: Path) -> Set[str]:
    """Extrai chaves de tradução de um arquivo Java."""
    keys: Set[str] = set()

    try:
        content = java_file.read_text(encoding="utf-8")
    except Exception:
        return keys

    # Padrão 1: getTranslation("chave") ou getTranslation('chave')
    pattern1 = r'getTranslation\(["\']([^"\']+)["\']'
    for match in re.finditer(pattern1, content):
        keys.add(match.group(1))

    # Padrão 2: $("chave") ou $('chave')
    pattern2 = r'\$\(["\']([^"\']+)["\']'
    for match in re.finditer(pattern2, content):
        keys.add(match.group(1))

    return keys


def extract_properties_keys(properties_file: Path) -> Set[str]:
    """Extrai chaves de um arquivo .properties."""
    keys: Set[str] = set()

    try:
        content = properties_file.read_text(encoding="utf-8")
    except Exception:
        return keys

    for line in content.splitlines():
        line = line.strip()
        # Ignorar comentários e linhas vazias
        if not line or line.startswith("#") or line.startswith("!"):
            continue
        # Ignorar linhas sem '='
        if "=" not in line:
            continue
        key = line.split("=", 1)[0].strip()
        if key:
            keys.add(key)

    return keys


def find_java_files(module_dir: Path) -> List[Path]:
    """Encontra todos os arquivos Java em um módulo."""
    return list(module_dir.rglob("*.java"))


def find_properties_files(module_dir: Path) -> List[Path]:
    """Encontra todos os arquivos .properties em um módulo."""
    return list(module_dir.rglob("*.properties"))


def validate_i18n_keys(module_dir: Path, fail_on_missing: bool = False) -> Tuple[bool, List[str], List[str]]:
    """
    Valida se todas as chaves de tradução referenciadas no código Java
    existem nos arquivos .properties.

    Retorna:
        (sucesso, chaves_ausentes, chaves_nao_utilizadas)
    """
    java_files = find_java_files(module_dir)
    properties_files = find_properties_files(module_dir)

    # Extrair todas as chaves referenciadas no código Java
    referenced_keys: Set[str] = set()
    for java_file in java_files:
        referenced_keys.update(extract_java_translation_keys(java_file))

    # Extrair todas as chaves definidas nos .properties
    defined_keys: Set[str] = set()
    properties_key_map: Dict[str, Path] = {}
    for prop_file in properties_files:
        for key in extract_properties_keys(prop_file):
            defined_keys.add(key)
            properties_key_map[key] = prop_file

    # Encontrar chaves ausentes (referenciadas mas não definidas)
    missing_keys = referenced_keys - defined_keys

    # Encontrar chaves não utilizadas (definidas mas não referenciadas)
    unused_keys = defined_keys - referenced_keys

    sucesso = len(missing_keys) == 0

    return sucesso, sorted(missing_keys), sorted(unused_keys)


def main():
    parser = argparse.ArgumentParser(
        description="Validador de chaves de tradução (i18n) para o ia-core"
    )
    parser.add_argument(
        "--module",
        type=str,
        default=None,
        help="Nome do módulo para validar (ex: ia-core-security-service-model)",
    )
    parser.add_argument(
        "--fail-on-missing",
        action="store_true",
        default=False,
        help="Retorna código de erro se houver chaves ausentes",
    )
    parser.add_argument(
        "--report",
        action="store_true",
        default=False,
        help="Gera relatório de chaves ausentes ou não utilizadas",
    )

    args = parser.parse_args()

    base_dir = Path(__file__).resolve().parent.parent.parent
    modules_dir = base_dir

    if args.module:
        module_dir = modules_dir / args.module
        if not module_dir.exists():
            print(f"ERRO: Módulo não encontrado: {module_dir}")
            sys.exit(1)
        modules_to_validate = [module_dir]
    else:
        # Validar todos os módulos que têm código Java e arquivos .properties
        modules_to_validate = [
            d for d in modules_dir.iterdir()
            if d.is_dir() and (d / "src").exists()
        ]

    total_missing = 0
    total_unused = 0

    for module_dir in modules_to_validate:
        sucesso, missing, unused = validate_i18n_keys(module_dir, args.fail_on_missing)

        if missing or unused:
            print(f"\n=== Módulo: {module_dir.name} ===")

            if missing:
                print(f"  Chaves ausentes ({len(missing)}):")
                for key in missing:
                    print(f"    - {key}")
                total_missing += len(missing)

            if unused:
                print(f"  Chaves não utilizadas ({len(unused)}):")
                for key in unused[:20]:  # Limitar a 20 para não poluir
                    print(f"    - {key}")
                if len(unused) > 20:
                    print(f"    ... e mais {len(unused) - 20}")
                total_unused += len(unused)

            if args.fail_on_missing and missing:
                print(f"\n  FALHA: {len(missing)} chave(s) ausente(s) encontrada(s)!")

    if total_missing > 0:
        print(f"\n=== RESUMO: {total_missing} chave(s) ausente(s), {total_unused} chave(s) não utilizada(s) ===")
        if args.fail_on_missing:
            sys.exit(1)
    else:
        print("\n=== TODAS AS CHAVES DE TRADUÇÃO ESTÃO PRESENTES ===")


if __name__ == "__main__":
    main()