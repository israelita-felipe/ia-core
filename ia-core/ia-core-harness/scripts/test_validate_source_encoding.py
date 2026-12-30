#!/usr/bin/env python3
"""
Testes para scripts/validate_source_encoding.py.

Cria fixtures temporárias para cobrir:
- Detecção de escape \\uXXXX
- Detecção de U+FFFD
- Arquivo limpo (sem violações)
- Exclusões de diretórios (target/, node_modules/, generated/, .git/, .agents/)
"""

from __future__ import annotations

import json
import subprocess
import sys
import tempfile
from pathlib import Path

SCRIPT = Path(__file__).resolve().parent / 'validate_source_encoding.py'


def run_script(*args: str, json_output: bool = False) -> subprocess.CompletedProcess:
    cmd = [sys.executable, str(SCRIPT), *args]
    if json_output:
        cmd.append('--json')
    return subprocess.run(cmd, capture_output=True, text=True)


def test_detects_unicode_escape() -> None:
    """Deve detectar escape \\uXXXX em arquivo Java."""
    with tempfile.TemporaryDirectory() as tmp:
        f = Path(tmp) / 'Foo.java'
        f.write_text('public class Foo {\n  String s = "\\u00e7ao";\n}\n', encoding='utf-8')
        result = run_script(str(f), json_output=True)
        data = json.loads(result.stdout)
        assert data['total'] == 1, f'Esperado 1 violação, encontrado {data["total"]}'
        assert data['violations'][0]['type'] == 'unicode_escape'
        print('  OK: test_detects_unicode_escape')


def test_detects_replacement_char() -> None:
    """Deve detectar U+FFFD em arquivo Java."""
    with tempfile.TemporaryDirectory() as tmp:
        f = Path(tmp) / 'Bar.java'
        f.write_text('public class Bar {\n  String s = "execu\ufffdo";\n}\n', encoding='utf-8')
        result = run_script(str(f), json_output=True)
        data = json.loads(result.stdout)
        assert data['total'] == 1, f'Esperado 1 violação, encontrado {data["total"]}'
        assert data['violations'][0]['type'] == 'replacement_char'
        print('  OK: test_detects_replacement_char')


def test_clean_file_passes() -> None:
    """Arquivo sem escapes ou U+FFFD deve passar."""
    with tempfile.TemporaryDirectory() as tmp:
        f = Path(tmp) / 'Baz.java'
        f.write_text('public class Baz {\n  String s = "ação";\n}\n', encoding='utf-8')
        result = run_script(str(f), json_output=True)
        data = json.loads(result.stdout)
        assert data['total'] == 0, f'Esperado 0 violações, encontrado {data["total"]}'
        assert result.returncode == 0
        print('  OK: test_clean_file_passes')


def test_excludes_target_dir() -> None:
    """Arquivo em target/ deve ser ignorado."""
    with tempfile.TemporaryDirectory() as tmp:
        target = Path(tmp) / 'target'
        target.mkdir()
        f = target / 'Foo.java'
        f.write_text('public class Foo {\n  String s = "\\u00e7";\n}\n', encoding='utf-8')
        result = run_script(str(tmp), json_output=True)
        data = json.loads(result.stdout)
        assert data['total'] == 0, f'Esperado 0 violações (excluído), encontrado {data["total"]}'
        assert result.returncode == 0
        print('  OK: test_excludes_target_dir')


def test_excludes_node_modules() -> None:
    """Arquivo em node_modules/ deve ser ignorado."""
    with tempfile.TemporaryDirectory() as tmp:
        nm = Path(tmp) / 'node_modules'
        nm.mkdir()
        f = nm / 'Foo.java'
        f.write_text('public class Foo {\n  String s = "\\u00e7";\n}\n', encoding='utf-8')
        result = run_script(str(tmp), json_output=True)
        data = json.loads(result.stdout)
        assert data['total'] == 0, f'Esperado 0 violações (excluído), encontrado {data["total"]}'
        assert result.returncode == 0
        print('  OK: test_excludes_node_modules')


def test_excludes_generated_dir() -> None:
    """Arquivo em generated/ deve ser ignorado."""
    with tempfile.TemporaryDirectory() as tmp:
        gen = Path(tmp) / 'generated'
        gen.mkdir()
        f = gen / 'Foo.java'
        f.write_text('public class Foo {\n  String s = "\\u00e7";\n}\n', encoding='utf-8')
        result = run_script(str(tmp), json_output=True)
        data = json.loads(result.stdout)
        assert data['total'] == 0, f'Esperado 0 violações (excluído), encontrado {data["total"]}'
        assert result.returncode == 0
        print('  OK: test_excludes_generated_dir')


def test_excludes_git_dir() -> None:
    """Arquivo em .git/ deve ser ignorado."""
    with tempfile.TemporaryDirectory() as tmp:
        git = Path(tmp) / '.git'
        git.mkdir()
        f = git / 'Foo.java'
        f.write_text('public class Foo {\n  String s = "\\u00e7";\n}\n', encoding='utf-8')
        result = run_script(str(tmp), json_output=True)
        data = json.loads(result.stdout)
        assert data['total'] == 0, f'Esperado 0 violações (excluído), encontrado {data["total"]}'
        assert result.returncode == 0
        print('  OK: test_excludes_git_dir')


def test_excludes_agents_dir() -> None:
    """Arquivo em .agents/ deve ser ignorado."""
    with tempfile.TemporaryDirectory() as tmp:
        agents = Path(tmp) / '.agents'
        agents.mkdir()
        f = agents / 'Foo.java'
        f.write_text('public class Foo {\n  String s = "\\u00e7";\n}\n', encoding='utf-8')
        result = run_script(str(tmp), json_output=True)
        data = json.loads(result.stdout)
        assert data['total'] == 0, f'Esperado 0 violações (excluído), encontrado {data["total"]}'
        assert result.returncode == 0
        print('  OK: test_excludes_agents_dir')


def test_returns_non_zero_on_violation() -> None:
    """Deve retornar código diferente de zero quando há violações."""
    with tempfile.TemporaryDirectory() as tmp:
        f = Path(tmp) / 'Foo.java'
        f.write_text('public class Foo {\n  String s = "\\u00e7";\n}\n', encoding='utf-8')
        result = run_script(str(f))
        assert result.returncode != 0, f'Esperado código != 0, encontrado {result.returncode}'
        print('  OK: test_returns_non_zero_on_violation')


def test_returns_zero_on_clean() -> None:
    """Deve retornar zero quando não há violações."""
    with tempfile.TemporaryDirectory() as tmp:
        f = Path(tmp) / 'Foo.java'
        f.write_text('public class Foo {\n  String s = "ação";\n}\n', encoding='utf-8')
        result = run_script(str(f))
        assert result.returncode == 0, f'Esperado código 0, encontrado {result.returncode}'
        print('  OK: test_returns_zero_on_clean')


if __name__ == '__main__':
    tests = [
        test_detects_unicode_escape,
        test_detects_replacement_char,
        test_clean_file_passes,
        test_excludes_target_dir,
        test_excludes_node_modules,
        test_excludes_generated_dir,
        test_excludes_git_dir,
        test_excludes_agents_dir,
        test_returns_non_zero_on_violation,
        test_returns_zero_on_clean,
    ]

    passed = 0
    failed = 0
    for test in tests:
        try:
            test()
            passed += 1
        except Exception as exc:  # noqa: BLE001
            failed += 1
            print(f'  FALHOU: {test.__name__}: {exc}')

    print(f'\n{passed} passou, {failed} falhou de {len(tests)} testes')
    sys.exit(1 if failed else 0)
