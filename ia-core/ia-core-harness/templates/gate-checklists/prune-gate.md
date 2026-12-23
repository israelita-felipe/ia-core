# Gate PRUNE - <change>

> Preencher antes de qualquer remoção/quarentena de elemento do harness.
> Regras: `.agents/rules/harness-prune-guardrails.md` (PRUNE-001..009).

## Contexto
- Trigger: <manual | mensal | N changes arquivadas | queda de health>
- Data:
- Responsável (harness-orchestrator):
- Change vinculada:

## Evidência
- [ ] Relatório R1 (`detect_harness_orphans.py`) anexado
- [ ] Avaliação R2 (saliência), quando aplicável, anexada
- [ ] Blast radius classificado: HARD | SOFT | AUTO
- [ ] Dry-run executado e anexado
- [ ] Working tree limpo e tag de segurança criada

## Candidatos
| Elemento | Tipo | Evidência | Blast radius | Ação proposta |
|----------|------|-----------|--------------|---------------|
|          |      |           |              |               |

## Aprovação
- Aprovado por:
- Em:
- Observações:

## Plano de rollback
<como restaurar a partir da quarentena `.agents/_attic/...`>

## Validação pós-prune
- [ ] `scripts/harness-health.sh`
- [ ] `scripts/validate-skills.py --check .`
- [ ] `scripts/validate_engineering_governance.py .`
- [ ] `scripts/validate_alethe.py`

## Encerramento
- Resultado: <podado | mantido | reversão>
- Registrado em `state.json.harness_aging`:
