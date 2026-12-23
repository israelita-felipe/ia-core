# Proposal: Aplicação das Técnicas de Envelhecimento e Prune no Harness

## Why

A change `harness-aging-prune-analysis` (10/10) levantou e especificou técnicas de detecção de envelhecimento e prune do harness (R1–R5), com recomendações concretas. O harness atual ainda não possui:

- detecção automatizada de elementos órfãos (skills, personas, regras, scripts);
- guardrails formais para qualquer remoção de elemento do harness;
- templates de gate PRUNE para registrar evidência e aprovação.

Sem aplicar essas técnicas, o harness continua acumulando elementos sem critério de saída, e qualquer prune futuro ficaria sem rastreabilidade.

## What Changes

Escopo desta change: aplicar **R1, R4 e R5** (o sequenciamento recomendado pela análise). R2 (saliência por ablação) e R3 (loop de envelhecimento) ficam para changes subsequentes, pois R2 exige um regime de avaliação e R3 depende de R1+R2.

| Entrega | Caminho |
|---|---|
| Detector de órfãos (leitura, sem remoção) | `scripts/detect_harness_orphans.py` |
| Testes do detector | `scripts/test_detect_harness_orphans.py` |
| Relatório inicial de órfãos | `openspec/changes/harness-aging-prune-apply/orphan-report.md` |
| Guardrails de prune (PRUNE-001..009) | `.agents/rules/harness-prune-guardrails.md` |
| Template de gate PRUNE | `templates/gate-checklists/prune-gate.md` |
| Template de plano de prune | `templates/prune-plan.md` |
| Integração de saúde | `scripts/harness-health.sh` (detector em modo relatório) |
| Persona atualizada | `.agents/agents/harness-orchestrator.md` |

## Out of Scope

- R2 (avaliação de saliência/SHarP) — change subsequente.
- R3 (loop de envelhecimento no `state.json`) — change subsequente.
- Qualquer remoção efetiva de elemento do harness. Nada é apagado nesta change; o detector apenas relata.

## Impact

| Área | Impacto |
|---|---|
| `ia-core-harness` | Novos scripts, regra, templates e atualização de persona |
| Código Java do `ia-core` | Nenhum |
| `state.json` | Registro da change em `change_tracking` |

Blast radius esperado: **HARD** (alterações em scripts/regras do harness exigem aprovação humana explícita).
