# Questões em Aberto

Este documento registra questões em aberto identificadas durante o processo de especificação e desenvolvimento do projeto ia-core.

## Questões Pendentes

| ID | Questão | Relacionado a | Status |
|----|---------|---------------|--------|
| OQ-001 | Como integrar múltiplos provedores de LLM (Kilo, OpenAI, Anthropic) sem acoplar a um específico? | CDU-FLUXO-001 | Em Aberto |
| OQ-002 | Qual o estado atual do fluxo de code review para mudanças OpenSpec? | CDU-FLUXO-003 | Em Aberto |
| OQ-003 | Como sincronizar o state.json com mudanças no código do ia-core? | CDU-FLUXO-011 | Em Aberto |
| OQ-004 | Quais afirmacoes de especificacao tem confianca GAP (inexistente no codigo) e requerem validacao humana? | G-001 | Em Aberto |
| OQ-005 | Quais modulos de codigo legado nao possuem specs extraídas e precisam de reverse-engineer? | G-006 | Em Aberto |
| OQ-006 | Como estabelecer traceabilidade causal SPEC <-> CODE <-> TEST <-> BUG para defeitos? | G-007 | Em Aberto |
| OQ-007 | Quais telas da camada Vaadin view precisam de specs extraídas via screenshots (Visor)? | G-009 | Em Aberto |
| OQ-008 | Quais artefatos de banco de dados (DDL, ERD, triggers, procedures) precisam de specs em docs/database/? | G-010 | Em Aberto |
| OQ-009 | Qual o estágio físico atual dos artefatos em docs/ (use_cases, business-rules, test_cases, ui, design-system, database)? | G-011 | Em Aberto |
| OQ-010 | Quais decisoes arquiteturais implicitas no codigo precisam de ADR retroativo? | G-012 | Em Aberto |

| OQ-011 | Confiança GAP na afirmação 'C' | G-001 (harness_confidence.py) | Em Aberto |

| OQ-012 | Confiança GAP na afirmação 'C' | G-001 (harness_confidence.py) | Em Aberto |

| OQ-013 | Confiança GAP na afirmação 'C' | G-001 (harness_confidence.py) | Em Aberto |

| OQ-014 | Confiança GAP na afirmação 'C' | G-001 (harness_confidence.py) | Em Aberto |

| OQ-015 | Confiança GAP na afirmação 'C' | G-001 (harness_confidence.py) | Em Aberto |

| OQ-016 | Confiança GAP na afirmação 'C' | G-001 (harness_confidence.py) | Em Aberto |

| OQ-017 | Confiança GAP na afirmação 'C' | G-001 (harness_confidence.py) | Em Aberto |

| OQ-018 | Confiança GAP na afirmação 'C' | G-001 (harness_confidence.py) | Em Aberto |

| OQ-019 | Confiança GAP na afirmação 'C' | G-001 (harness_confidence.py) | Em Aberto |

| OQ-020 | Confiança GAP na afirmação 'C' | G-001 (harness_confidence.py) | Em Aberto |

| OQ-021 | Confiança GAP na afirmação 'C' | G-001 (harness_confidence.py) | Em Aberto |

| OQ-022 | Confiança GAP na afirmação 'C' | G-001 (harness_confidence.py) | Em Aberto |

| OQ-023 | Confiança GAP na afirmação 'C' | G-001 (harness_confidence.py) | Em Aberto |

| OQ-024 | Confiança GAP na afirmação 'C' | G-001 (harness_confidence.py) | Em Aberto |

## Como Adicionar uma Questão

1. Crie uma nova entrada na tabela acima
2. Relacione o CDU/UC correspondente
3. Marque o status como "Em Aberto"
4. Resolva e atualize para "Resolvido" quando concluído

## Relacionamento com Gaps

Todos os GAPs identificados pela validacao de confianca (G-001) sao consolidados aqui como questoes em aberto. Nao sao criados arquivos separados `gaps.md` ou `questions.md`. Use a skill `open-questions` para gerenciar essas questoes.
