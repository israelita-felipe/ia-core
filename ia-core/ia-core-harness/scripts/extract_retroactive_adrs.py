#!/usr/bin/env python3
"""
Extrator de ADRs Retroativos (Architecture Decision Records).
<description>
Analisa código existente para identificar decisões arquiteturais implícitas
que não tenham ADR correspondente em docs/architecture/decisions/.
Gera documentos ADR seguindo o ciclo de vida Proposed → Accepted/Rejected.
</description>

Uso:
    python3 extract_retroactive_adrs.py [--module MODULO] [--output-dir DIR]

Argumentos:
    --module MODULO   Nome do módulo para analisar (ex: ia-core-security-service)
    --output-dir DIR  Diretório de saída para ADRs (default: docs/architecture/decisions/retroativos/)
"""

import argparse
import re
import sys
from pathlib import Path
from typing import Dict, List, Set, Tuple
from datetime import datetime, timezone


def find_java_files(module_dir: Path) -> List[Path]:
    """Encontra todos os arquivos Java em um módulo."""
    return list(module_dir.rglob("*.java"))


def extract_adrs_from_java(filepath: Path) -> List[Dict[str, str]]:
    """
    Extrai decisões arquiteturais implícitas de um arquivo Java.
    Retorna lista de dicionários com tipo_decisao, descricao, arquivo, linha.
    """
    adrs: List[Dict[str, str]] = []

    try:
        content = filepath.read_text(encoding="utf-8")
    except Exception:
        return adrs

    lines = content.splitlines()

    patterns = [
        (r'BusinessRule', 'ADR-018: Business Rule Chain Pattern',
         'Uso de Business Rule Chain para validações de negócio'),
        (r'BusinessRuleChain', 'ADR-018: Business Rule Chain Pattern',
         'Uso de Business Rule Chain para validações de negócio'),
        (r'ServiceValidator', 'ADR-019: Service Validator Pattern',
         'Uso de Service Validator para validação dinâmica'),
        (r'TSID', 'ADR-015: TSID para Identidade',
         'Uso de TSID para geração de IDs de entidades'),
        (r'@SuperBuilder', 'ADR-020: SuperBuilder para JPA',
         'Uso de @SuperBuilder para entidades JPA'),
        (r'Specification', 'ADR-002: Specification para Filtros',
         'Uso de Specification para filtros dinâmicos'),
        (r'Translator', 'ADR-003: Translator para i18n',
         'Uso de Translator para internacionalização'),
        (r'ServiceConfig', 'ADR-004: ServiceConfig para DI',
         'Uso de ServiceConfig para injeção de dependências'),
        (r'DomainEvent', 'ADR-005: Domain Events',
         'Uso de Domain Events para comunicação entre módulos'),
        (r'HasVersion', 'ADR: Using HasVersion for Entity Versioning',
         'Uso de HasVersion para versionamento de entidades JPA'),
        (r'@Data', 'ADR-021: Lombok @Data para classes de domínio',
         'Uso de Lombok @Data para classes de domínio'),
        (r'@BusinessRule', 'ADR-018: Business Rule Chain Pattern',
         'Uso de Business Rule Chain para validações de negócio'),
        (r'@Valid', 'ADR-019: Service Validator Pattern',
         'Uso de @Valid para validação de entradas'),
        (r'@Entity', 'ADR-020: @SuperBuilder para JPA Entities',
         'Uso de entidades JPA com @Entity'),
        (r'@Repository', 'ADR: Repositório Spring Data JPA',
         'Uso de repositórios Spring Data JPA'),
        (r'@Service', 'ADR: Camada de Serviço Spring',
         'Uso de camada de serviço com @Service'),
        (r'@RestController', 'ADR: Camada REST Spring Boot',
         'Uso de controladores REST com @RestController'),
        (r'@Route', 'ADR: View Vaadin Flow com @Route',
         'Uso de views Vaadin Flow com @Route'),
    ]

    for i, line in enumerate(lines, 1):
        for pattern, adr_title, adr_description in patterns:
            if re.search(pattern, line, re.IGNORECASE):
                adrs.append({
                    'tipo_decisao': adr_title,
                    'descricao': adr_description,
                    'arquivo': str(filepath),
                    'linha': str(i),
                    'codigo': line.strip()[:100],
                })

    return adrs


def generate_adr(adr: Dict[str, str], adr_id: str) -> str:
    """Gera o conteúdo de um arquivo ADR."""
    now = datetime.now(timezone.utc).strftime('%Y-%m-%d')

    lines = []
    lines.append('---')
    lines.append('name: ' + adr_id)
    lines.append('description: >')
    lines.append('  ' + adr['descricao'])
    lines.append('category: governance')
    lines.append('when_to_use: Quando a decisão arquitetural implícita identificada no código existente precisa ser documentada.')
    lines.append('tools:')
    lines.append('  - Read')
    lines.append('  - Grep')
    lines.append('  - Glob')
    lines.append('  - List')
    lines.append('schema_version: "1"')
    lines.append('protocol: rule')
    lines.append('readonly: true')
    lines.append('metadata:')
    lines.append('  version: "1.0.0"')
    lines.append('  persona: "adr-researcher"')
    lines.append('  argument-hint: "[decisão arquitetural] | [contexto do ADR]"')
    lines.append('  fase: "governanca"')
    lines.append('  rede: "ia-core-harness"')
    lines.append('---')
    lines.append('')
    lines.append('# ' + adr['tipo_decisao'])
    lines.append('')
    lines.append('## Contexto')
    lines.append('')
    lines.append('Decisão arquitetural implícita identificada no código existente em ' + adr['arquivo'] + ' (linha ' + adr['linha'] + ').')
    lines.append('')
    lines.append('Código fonte:')
    lines.append('```java')
    lines.append(adr['codigo'])
    lines.append('```')
    lines.append('')
    lines.append('## Decisão')
    lines.append('')
    lines.append(adr['descricao'])
    lines.append('')
    lines.append('## Consequências')
    lines.append('')
    lines.append('Esta decisão arquitetural foi identificada através de análise reversa do código existente. Deve ser revisada e validada pela equipe de arquitetura antes de ser aceita oficialmente.')
    lines.append('')
    lines.append('## Rastreabilidade')
    lines.append('')
    lines.append('- Fonte: Análise reversa de código existente')
    lines.append('- Arquivo: ' + adr['arquivo'])
    lines.append('- Linha: ' + adr['linha'])
    lines.append('- Linked OpenSpec change: 2026-12-07-melhorias-rastreabilidade-governanca-sdd')
    lines.append('')
    lines.append('## Metadados')
    lines.append('')
    lines.append('| Campo | Valor |')
    lines.append('|-------|-------|')
    lines.append('| Status | Proposed |')
    lines.append('| Versão | 1.0 |')
    lines.append('| Data | ' + now + ' |')
    lines.append('| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |')
    lines.append('')

    return '\n'.join(lines)


def main():
    parser = argparse.ArgumentParser(
        description='Extrator de ADRs Retroativos (Architecture Decision Records).'
    )
    parser.add_argument(
        '--module',
        type=str,
        default=None,
        help='Nome do módulo para analisar (ex: ia-core-security-service)',
    )
    parser.add_argument(
        '--output-dir',
        type=str,
        default=None,
        help='Diretório de saída para ADRs (default: docs/architecture/decisions/retroativos/)',
    )

    args = parser.parse_args()

    base_dir = Path(__file__).resolve().parent.parent.parent
    modules_dir = base_dir

    if args.module:
        module_dir = modules_dir / args.module
        if not module_dir.exists():
            print('ERRO: Módulo não encontrado: ' + str(module_dir))
            sys.exit(1)
        modules_to_validate = [module_dir]
    else:
        modules_to_validate = [
            d for d in modules_dir.iterdir()
            if d.is_dir() and (d / 'src').exists()
        ]

    adr_counter = 1
    total_adrs = 0

    for module_dir in modules_to_validate:
        java_files = find_java_files(module_dir)
        for java_file in java_files:
            adrs = extract_adrs_from_java(java_file)
            for adr in adrs:
                adr_id = 'ADR-RETRO-' + str(adr_counter).zfill(3)
                adr_counter += 1
                total_adrs += 1

                # Determinar diretório de saída
                if args.output_dir:
                    output_dir = Path(args.output_dir)
                else:
                    output_dir = base_dir / 'ia-core-harness' / 'docs' / 'architecture' / 'decisions' / 'retroativos'

                output_dir.mkdir(parents=True, exist_ok=True)

                adr_filename = adr_id + '-' + adr['tipo_decisao'].replace(' ', '-').replace(':', '').lower() + '.md'
                adr_path = output_dir / adr_filename

                content = generate_adr(adr, adr_id)
                adr_path.write_text(content, encoding='utf-8')
                print('Gerado: ' + str(adr_path))

    print('')
    print('Total de ADRs retroativos gerados: ' + str(total_adrs))
    print('Diretório de saída: ' + str(output_dir))


if __name__ == '__main__':
    main()