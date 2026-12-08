# CDU-FLUXO-001: Exploração de Código

## Identificador
CDU-FLUXO-001

## Título
Exploração de Código do ia-core

## Descrição
A persona Explorador lê o código existente no repositório ia-core, extrai lógica de negócio, regras implícitas, estrutura de módulos e gera um panorama geral do estado atual do código.

## Atores
- Explorador (persona)

## Pré-condições
- Repositório ia-core clonado e acessível
- Harness instalado com dependências básicas

## Pós-condições
- Panorama do código salvo em `state.json`
- Fase atual do projeto definida como "descricao"

## Fluxo Principal
1. Explorador lê estrutura de pastas do ia-core
2. Identifica módulos e dependências
3. Extrai regras de negócio do código existente
4. Gera panorama em state.json

## Regras de Negócio
- RN-FLUXO-001: Nenhum código é modificado durante a exploração
- RN-FLUXO-002: Todo achado deve ser registrado no state.json

## Rastreabilidade
- Fonte: Reversa (fase Reconnaissance/Scout)
- Relacionado a: CDU-FLUXO-002 (Elicitação de Requisitos)
- Artefato de estado: `state.json` (raiz do harness)
- Não produz artefatos OpenSpec (CDU/TC/RN são do AIUP)

## Documentos AUP Relacionados
- docs/use_cases/ (quando migrado para requisitos)
