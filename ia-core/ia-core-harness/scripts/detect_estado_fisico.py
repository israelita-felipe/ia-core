#!/usr/bin/env python3
"""
Detetor de Estado Físico de Artefatos AIUP.
<description>
Detecta o estado físico dos artefatos em docs/ (se existem, quando foram
modificados pela última vez) e integra com state.json na seção stagio_fisico.
Sugere o próximo passo do fluxo com base na existência dos arquivos, não apenas
em metadados de status.
</description>

Uso:
    python3 detect_estado_fisico.py [--update-state]

Argumentos:
    --update-state   Atualiza o state.json com a seção stagio_fisico
"""

import argparse
import json
import sys
from datetime import datetime, timezone
from pathlib import Path
from typing import Dict, List, Tuple


def detectar_estado_fisico(docs_dir: Path) -> Dict[str, Dict[str, str]]:
    """
    Detecta o estado físico dos artefatos AIUP em docs/.
    
    Retorna dicionário com caminho relativo como chave e dicionário com
    'existe', 'ultima_modificacao', 'tamanho' como valor.
    """
    artefatos = {}
    
    # Arquivos esperados em docs/
    arquivos_esperados = {
        'use_cases': 'docs/use_cases/',
        'business-rules': 'docs/business-rules/',
        'test_cases': 'docs/test_cases/',
        'architecture/decisions': 'docs/architecture/decisions/',
        'ui': 'docs/ui/',
        'database': 'docs/database/',
        'design-system': 'docs/design-system/',
        'coverage': 'docs/coverage/',
        'open_questions': 'docs/open_questions.md',
        'release-notes': 'docs/release-notes.md',
        'user_guide': 'docs/user_guide/',
    }
    
    for categoria, caminho_relativo in arquivos_esperados.items():
        caminho_completo = docs_dir / caminho_relativo
        
        if caminho_completo.exists():
            if caminho_completo.is_file():
                stat = caminho_completo.stat()
                artefatos[caminho_relativo] = {
                    'existe': True,
                    'tipo': 'arquivo',
                    'ultima_modificacao': datetime.fromtimestamp(stat.st_mtime, timezone.utc).strftime('%Y-%m-%dT%H:%M:%SZ'),
                    'tamanho_bytes': stat.st_size,
                }
            elif caminho_completo.is_dir():
                # Contar arquivos no diretório
                arquivos = list(caminho_completo.rglob('*'))
                arquivos_arquivo = [f for f in arquivos if f.is_file()]
                if arquivos_arquivo:
                    ultima_mod = max(f.stat().st_mtime for f in arquivos_arquivo)
                else:
                    ultima_mod = 0
                artefatos[caminho_relativo] = {
                    'existe': True,
                    'tipo': 'diretorio',
                    'ultima_modificacao': datetime.fromtimestamp(ultima_mod, timezone.utc).strftime('%Y-%m-%dT%H:%M:%SZ') if ultima_mod else None,
                    'quantidade_arquivos': len(arquivos_arquivo),
                }
        else:
            artefatos[caminho_relativo] = {
                'existe': False,
                'tipo': 'nao_encontrado',
            }
    
    return artefatos


def sugerir_proximo_passo(artefatos: Dict[str, Dict[str, str]]) -> List[str]:
    """
    Sugere o próximo passo do fluxo com base no estado físico dos artefatos.
    """
    sugestoes = []
    
    # Verificar se há CDU ausentes
    cdu_sem_arquivo = [k for k, v in artefatos.items() if k.startswith('use_cases/') and not v['existe']]
    if cdu_sem_arquivo:
        sugestoes.append(f"Criar CDUs ausentes: {', '.join(cdu_sem_arquivo[:5])}")
    
    # Verificar se há RN ausentes
    rn_sem_arquivo = [k for k, v in artefatos.items() if k.startswith('business-rules/') and not v['existe']]
    if rn_sem_arquivo:
        sugestoes.append(f"Criar RNs ausentes: {', '.join(rn_sem_arquivo[:5])}")
    
    # Verificar se há TC ausentes
    tc_sem_arquivo = [k for k, v in artefatos.items() if k.startswith('test_cases/') and not v['existe']]
    if tc_sem_arquivo:
        sugestoes.append(f"Criar TCs ausentes: {', '.join(tc_sem_arquivo[:5])}")
    
    # Verificar specs de UI
    if not artefatos.get('ui', {}).get('existe', False):
        sugestoes.append("Criar specs de UI em docs/ui/")
    
    # Verificar specs de banco de dados
    if not artefatos.get('database', {}).get('existe', False):
        sugestoes.append("Criar specs de banco de dados em docs/database/")
    
    # Se tudo está bom, sugerir próxima fase
    if not sugestoes:
        sugestoes.append("Todos os artefatos AIUP estão presentes. Prosseguir para validação e testes.")
    
    return sugestoes


def main():
    parser = argparse.ArgumentParser(
        description='Detetor de estado físico de artefatos AIUP'
    )
    parser.add_argument(
        '--update-state',
        action='store_true',
        default=False,
        help='Atualiza o state.json com a seção stagio_fisico',
    )

    args = parser.parse_args()

    base_dir = Path(__file__).resolve().parent.parent.parent
    docs_dir = base_dir / 'ia-core-harness' / 'docs'
    state_file = base_dir / 'ia-core-harness' / 'state.json'

    if not docs_dir.exists():
        print(f"ERRO: Diretório docs/ não encontrado: {docs_dir}")
        sys.exit(1)

    artefatos = detectar_estado_fisico(docs_dir)
    
    # Imprimir relatório
    print("# Detecção de Estado Físico de Artefatos AIUP")
    print("")
    print("| Artefato | Existe | Tipo | Última Modificação | Tamanho |")
    print("|----------|--------|------|-------------------|---------|")
    
    for caminho, info in sorted(artefatos.items()):
        if info['existe']:
            print(f"| {caminho} | Sim | {info['tipo']} | {info['ultima_modificacao']} | {info.get('tamanho_bytes', info.get('quantidade_arquivos', 'N/A'))} |")
        else:
            print(f"| {caminho} | Não | {info['tipo']} | - | - |")
    
    print("")
    
    # Sugestões
    sugestoes = sugerir_proximo_passo(artefatos)
    print("## Próximo Passo Sugerido")
    for sugestao in sugestoes:
        print(f"- {sugestao}")
    
    # Atualizar state.json se solicitado
    if args.update_state:
        if not state_file.exists():
            print(f"\nERRO: state.json não encontrado: {state_file}")
            sys.exit(1)
        
        with open(state_file, 'r', encoding='utf-8') as f:
            state = json.load(f)
        
        state['stagio_fisico'] = {
            'detectado_em': datetime.now(timezone.utc).strftime('%Y-%m-%dT%H:%M:%SZ'),
            'artefatos': artefatos,
            'proximo_passo_sugerido': sugestoes[0] if sugestoes else 'Nenhum',
        }
        
        with open(state_file, 'w', encoding='utf-8') as f:
            json.dump(state, f, indent=2, ensure_ascii=False)
        
        print(f"\nstate.json atualizado com seção stagio_fisico.")


if __name__ == '__main__':
    main()