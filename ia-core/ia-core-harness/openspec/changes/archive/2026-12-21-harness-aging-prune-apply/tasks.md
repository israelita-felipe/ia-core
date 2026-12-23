# Tasks: Aplicação das Técnicas de Envelhecimento e Prune no Harness

## Fase 1: Detector de Orfaos (R1)

- [x] T-001 Implementar `scripts/detect_harness_orphans.py` com varredura de skills, personas, regras, scripts e templates; grafo de referencias em changes ativas, state.json, configs, docs e rastreabilidade; classificacao VIVO/HISTORICO/ORFAO_PROVAVEL/AMBIGUO; opcoes `--json`, `--min-age-days` e lista de protecao. [UC-075] [RN-HARNESS-004] [TC-CDU075] (docs/use_cases/UC-075-governanca-harness-agentes.md, docs/business-rules/RN-HARNESS-004-persona-codificador-canonica.md, docs/test_cases/TC-CDU075-harness-governance.md)
- [x] T-002 Criar `scripts/test_detect_harness_orphans.py` cobrindo elemento vivo, historico, orfao provavel, protegido e a saida JSON. [UC-075] [RN-HARNESS-004] [TC-CDU075] (docs/use_cases/UC-075-governanca-harness-agentes.md, docs/business-rules/RN-HARNESS-004-persona-codificador-canonica.md, docs/test_cases/TC-CDU075-harness-governance.md)
- [x] T-003 Executar o detector e publicar `orphan-report.md` inicial na change. [UC-075] [RN-HARNESS-004] [TC-CDU075] (docs/use_cases/UC-075-governanca-harness-agentes.md, docs/business-rules/RN-HARNESS-004-persona-codificador-canonica.md, docs/test_cases/TC-CDU075-harness-governance.md)

## Fase 2: Guardrails e Gate (R4/R5)

- [x] T-004 Criar `.agents/rules/harness-prune-guardrails.md` com PRUNE-001..009 (aprovacao, dry-run, blast radius, quarentena, rollback, validacao). [UC-075] [RN-HARNESS-004] [TC-CDU075] (docs/use_cases/UC-075-governanca-harness-agentes.md, docs/business-rules/RN-HARNESS-004-persona-codificador-canonica.md, docs/test_cases/TC-CDU075-harness-governance.md)
- [x] T-005 Criar `templates/gate-checklists/prune-gate.md` e `templates/prune-plan.md`. [UC-075] [RN-HARNESS-004] [TC-CDU075] (docs/use_cases/UC-075-governanca-harness-agentes.md, docs/business-rules/RN-HARNESS-004-persona-codificador-canonica.md, docs/test_cases/TC-CDU075-harness-governance.md)

## Fase 3: Integracao e Validacao

- [x] T-006 Integrar o detector ao `scripts/harness-health.sh` em modo relatorio (nao falha o health). [UC-075] [RN-HARNESS-004] [TC-CDU075] (docs/use_cases/UC-075-governanca-harness-agentes.md, docs/business-rules/RN-HARNESS-004-persona-codificador-canonica.md, docs/test_cases/TC-CDU075-harness-governance.md)
- [x] T-007 Atualizar a persona `harness-orchestrator` referenciando detector, guardrails e templates de gate. [UC-075] [RN-HARNESS-004] [TC-CDU075] (docs/use_cases/UC-075-governanca-harness-agentes.md, docs/business-rules/RN-HARNESS-004-persona-codificador-canonica.md, docs/test_cases/TC-CDU075-harness-governance.md)
- [x] T-008 Validar: rodar detector e testes, `harness-health.sh`, `validate-skills.py` e `validate-engineering-governance.py`; registrar evidencias. [UC-075] [RN-HARNESS-004] [TC-CDU075] (docs/use_cases/UC-075-governanca-harness-agentes.md, docs/business-rules/RN-HARNESS-004-persona-codificador-canonica.md, docs/test_cases/TC-CDU075-harness-governance.md)

**Gate PRUNE:** nenhuma remocao e executada nesta change. O detector apenas relata.
