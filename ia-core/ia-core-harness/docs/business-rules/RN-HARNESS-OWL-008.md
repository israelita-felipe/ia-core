# RN-HARNESS-OWL-008 - Estado Físico dos Artefatos (G-011)

## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| CDU vinculado | UC-100 |

## Visão Geral
O state.json deve incluir detecção de estado físico dos artefatos em docs/ (seção stagio_fisico), baseado na existência e atualização dos arquivos, não apenas em metadados de status.

## Regra

state.json tem seção stagio_fisico; próximo passo sugerido baseado em existência de arquivos; artefatos ausentes marcados como nao_encontrado; scripts de detecção executados periodicamente.

## Critérios

- Seção stagio_fisico presente em state.json
- Próximo passo do fluxo sugerido com base em existência/atualização de arquivos
- Artefatos ausentes marcados com estadoFisico=nao_encontrado

## Referência
- CDU: UC-100 - Estrutura de Harness com Ontologia OWL 2 DL
- Serviço: HarnessPhysicalStateService (ia-core-service)
- Módulo: ia-core-harness

## Regras de Negócio

| Nome | Descrição | Critérios | Severidade | Referência CDU |
|------|-----------|-----------|------------|----------------|
| HARNESS-OWL-008.1 | state.json deve ter seção stagio_fisico com detecção de artefatos docs/ | Verifica existência de docs/use_cases/, docs/business-rules/, docs/test_cases/, etc. | HIGH | UC-100 |
| HARNESS-OWL-008.2 | O próximo passo do fluxo é sugerido com base na existência/atualização dos arquivos | Lógica de decisão baseada em presença de arquivos | HIGH | UC-100 |
| HARNESS-OWL-008.3 | Artefatos ausentes são marcados como nao_encontrado no stagio_fisico | Propriedade `estadoFisico` (existe/nao_encontrado) | MEDIUM | UC-100 |
| HARNESS-OWL-008.4 | Scripts de detecção de estado físico executados periodicamente | `scripts/detect_estado_fisico.py` | MEDIUM | UC-100 |

## Padrão de Implementação
- Indivíduo `ArtefatoFisico` com caminho e estado (existe/nao_encontrado)
- Detecção automática via script Python
- Integração com state.json.stagio_fisico

## Referências
- docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md
- .agents/rules/coding-methodology-governance.md (G-011)
- scripts/detect_estado_fisico.py
- state.json (seção stagio_fisico)