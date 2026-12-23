---
name: harness-prune-guardrails
description: >-
  Guardrails para remoção de elementos do harness (skills, personas, regras,
  scripts e templates): aprovação humana, dry-run, blast radius, quarentena,
  rollback e validação pós-prune.
category: governance
when_to_use: Antes de qualquer prune, quarentena ou remoção de elemento do harness.
schema_version: "1"
protocol: rules
readonly: true
metadata:
  version: "1.0.0"
  persona: "harness-orchestrator"
  fase: "harness_prune"
  rede: "ia-core-harness"
---

# Guardrails de Prune do Harness

Aplica-se a qualquer remoção, quarentena ou reconfiguração destrutiva de elementos
do `ia-core-harness`. Base: `harness-aging-prune-analysis/specifications.md` (R4).

## Regras

| ID | Regra | Severidade |
|----|-------|------------|
| PRUNE-001 | Nenhuma remoção sem aprovação humana explícita, registrada em `state.json`. | HARD |
| PRUNE-002 | Dry-run obrigatório: relatório do que seria removido anexado antes de qualquer ação. | HARD |
| PRUNE-003 | Blast radius do prune: regras/personas/fluxo = HARD; skills não referenciadas = SOFT; docs de referência = AUTO. | HARD |
| PRUNE-004 | Working tree limpo e commit/tag de segurança antes do prune. | HARD |
| PRUNE-005 | Quarentena: mover para `.agents/_attic/<data>/` por 30 dias antes de excluir. | SOFT |
| PRUNE-006 | Nunca podar elemento referenciado por change ativa, `state.json`, config ou rastreabilidade. | HARD |
| PRUNE-007 | Validação pós-prune: `harness-health.sh`, `validate-skills.py`, `validate_engineering_governance.py`, `validate_alethe.py`. | HARD |
| PRUNE-008 | Registrar a decisão (evidência + aprovação) em ADR/evidence pack e no `state.json`. | HARD |
| PRUNE-009 | A quarentena deve permitir rollback documentado. | SOFT |

## Fluxo obrigatório

1. Executar `scripts/detect_harness_orphans.py` e anexar o relatório.
2. Quando aplicável, avaliar saliência (R2) antes de propor.
3. Preencher `templates/prune-plan.md` e `templates/gate-checklists/prune-gate.md`.
4. Obter aprovação humana explícita (checkpoint G-017).
5. Executar quarentena (nunca exclusão direta).
6. Validar com `scripts/harness-health.sh` e os validadores de governança.
7. Registrar o resultado em `state.json.harness_aging` e no histórico.

## Proibições

- Nunca apagar o histórico arquivado de changes.
- Nunca podar elementos essenciais listados em `.agents/HARNESS.md`.
- Nunca fazer commit/push de alterações do harness pela persona `harness-orchestrator`.
