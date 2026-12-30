#!/usr/bin/env python3
"""
Validador de encoding de fontes Java.

Detecta sequências literais \\uXXXX e caracteres U+FFFD (substituição) em
arquivos Java mantidos, impedindo reincidência de escapes Unicode literais
e caracteres corrompidos.

Exclusões: target/, target.old/, node_modules/, generated/, .git/, .agents/.

Uso:
    python3 scripts/validate_source_encoding.py [caminhos...]
    python3 scripts/validate_source_encoding.py --json [caminhos...]

Se nenhum caminho for informado, varre todos os módulos Java do reactor.
Retorna código diferente de zero se encontrar violações.
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path
from typing import Any

# Padrões de detecção
ESCAPE_UNICODE_RE = re.compile(r'\\u[0-9a-fA-F]{4}')
U_FFFD = '\ufffd'

# Diretórios excluídos da varredura
EXCLUDED_DIRS = {
    'target', 'target.old', 'node_modules', 'generated', '.git', '.agents',
}


def should_exclude(path: Path) -> bool:
    """Verifica se o caminho deve ser excluído da varredura."""
    parts = path.parts
    return any(part in EXCLUDED_DIRS for part in parts)


def scan_file(path: Path) -> list[dict[str, Any]]:
    """Varre um único arquivo Java em busca de escapes \\uXXXX e U+FFFD."""
    violations: list[dict[str, Any]] = []
    try:
        content = path.read_text(encoding='utf-8')
    except (UnicodeDecodeError, OSError):
        return violations

    lines = content.splitlines()
    for line_no, line in enumerate(lines, start=1):
        # Detecção de escape \\uXXXX literal
        for match in ESCAPE_UNICODE_RE.finditer(line):
            violations.append({
                'file': str(path),
                'line': line_no,
                'column': match.start() + 1,
                'type': 'unicode_escape',
                'value': match.group(0),
                'message': f'Escape Unicode literal \\uXXXX encontrado: {match.group(0)}',
            })
        # Detecção de U+FFFD
        if U_FFFD in line:
            col = line.index(U_FFFD) + 1
            violations.append({
                'file': str(path),
                'line': line_no,
                'column': col,
                'type': 'replacement_char',
                'value': U_FFFD,
                'message': f'Caractere de substituição U+FFFD encontrado na coluna {col}',
            })

    return violations


def scan_java_files(root: Path) -> list[dict[str, Any]]:
    """Varre todos os arquivos Java sob root, excluindo diretórios ignorados."""
    violations: list[dict[str, Any]] = []
    for java_file in root.rglob('*.java'):
        if should_exclude(java_file):
            continue
        violations.extend(scan_file(java_file))
    return violations


def find_reactor_modules(root: Path) -> list[Path]:
    """Encontra módulos Maven com código Java (pastas src/main/java)."""
    modules: list[Path] = []
    for candidate in root.iterdir():
        if not candidate.is_dir():
            continue
        if should_exclude(candidate):
            continue
        java_dir = candidate / 'src' / 'main' / 'java'
        if java_dir.exists():
            modules.append(java_dir)
    return modules


def main() -> int:
    parser = argparse.ArgumentParser(
        description='Valida encoding de fontes Java (detecta \\uXXXX e U+FFFD)'
    )
    parser.add_argument(
        'paths', nargs='*', help='Caminhos de arquivos ou diretórios para varrer'
    )
    parser.add_argument(
        '--json', action='store_true', help='Saída em formato JSON'
    )
    parser.add_argument(
        '--root', default=None, help='Raiz do repositório (padrão: diretório pai do scripts/)'
    )
    args = parser.parse_args()

    # Determina raiz do repositório
    if args.root:
        repo_root = Path(args.root).resolve()
    else:
        # scripts/ está em ia-core-harness/scripts/, raiz é ia-core-harness/
        repo_root = Path(__file__).resolve().parent.parent

    all_violations: list[dict[str, Any]] = []

    if args.paths:
        # Varre caminhos específicos
        for p in args.paths:
            path = Path(p).resolve()
            if path.is_file() and path.suffix == '.java':
                all_violations.extend(scan_file(path))
            elif path.is_dir():
                all_violations.extend(scan_java_files(path))
    else:
        # Varre todos os módulos Java do reactor
        modules = find_reactor_modules(repo_root)
        for module in modules:
            all_violations.extend(scan_java_files(module))

    if args.json:
        output = {
            'violations': all_violations,
            'total': len(all_violations),
            'files_affected': len({v['file'] for v in all_violations}),
        }
        print(json.dumps(output, indent=2, ensure_ascii=False))
    else:
        if all_violations:
            print(f'ENCONTRADAS {len(all_violations)} violação(ões) de encoding:')
            for v in all_violations:
                print(
                    f"  {v['file']}:{v['line']}:{v['column']} "
                    f"[{v['type']}] {v['message']}"
                )
        else:
            print('Nenhuma violação de encoding encontrada.')

    return 1 if all_violations else 0


if __name__ == '__main__':
    sys.exit(main())
