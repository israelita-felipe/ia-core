# RN-HARNESS-OWL-009 - Traceabilidade Causal de Bugs (G-007)

## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| CDU vinculado | UC-100 |

## Visão Geral
Defeitos devem ter YAML front matter rastreável à spec (SPEC ↔ CODE ↔ TEST ↔ BUG), visual fix plan aprovado antes da mudança, e DONE.md lock ao fechar.

## Regra

Cada bug tem YAML front matter com specId, codePath, testPath, bugId; fix plan aprovado antes da mudança; DONE.md lock ao fechar; matriz mantida em rastreabilidade/bugs-traceability.md.

## Critérios

- YAML front matter presente em cada arquivo de bug
- Fix plan APROVADO antes de qualquer mudança de código
- DONE.md criado e vinculado ao bug ao fechar

## Referência
- CDU: UC-100 - Estrutura de Harness com Ontologia OWL 2 DL
- Serviço: HarnessBugTraceabilityService (ia-core-service)
- Módulo: ia-core-harness

## Regras de Negócio

| Nome | Descrição | Critérios | Severidade | Referência CDU |
|------|-----------|-----------|------------|----------------|
| HARNESS-OWL-009.1 | Cada bug deve ter YAML front matter rastreável à spec | Front matter com specId, codePath, testPath, bugId | HIGH | UC-100 |
| HARNESS-OWL-009.2 | Visual fix plan deve ser aprovado antes da mudança | Indivíduo `FixPlan` com status APROVADO | HIGH | UC-100 |
| HARNESS-OWL-009.3 | DONE.md lock ao fechar o bug | Arquivo DONE.md criado e vinculado ao bug | MEDIUM | UC-100 |
| HARNESS-OWL-009.4 | Matriz de rastreabilidade de bugs mantida em rastreabilidade/bugs-traceability.md | Atualizada a cada bug aberto/fechado | MEDIUM | UC-100 |

## Padrão de Implementação
- Indivíduo `Bug` com propriedades rastreáveis (specId, codePath, testPath)
- Indivíduo `FixPlan` vinculado ao bug
- Arquivo DONE.md como lock de fechamento

## Referências
- docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md
- .agents/rules/coding-methodology-governance.md (G-007)
- rastreabilidade/bugs-traceability.md
- state.json (seção bugs)