# Matriz de Rastreabilidade Causal para Bugs (SPEC ↔ CODE ↔ TEST ↔ BUG)

## Visão Geral

Esta matriz mantém a rastreabilidade causal entre defeitos (bugs) e os artefatos de especificação, código e testes associados. Cada defeito deve ter:

1. **YAML front matter rastreável** à spec, código, teste e bug
2. **Visual fix plan aprovado** antes da mudança
3. **DONE.md lock** ao fechar o defeito

## Matriz de Rastreabilidade

| Bug ID | Spec (UC/RN/TC) | Código | Teste | Status | Visual Fix Plan | DONE.md | Data |
|--------|-----------------|--------|-------|--------|-----------------|---------|------|
| BUG-002 | UC-075, RN-HARNESS-002/003, TC-CDU075; UC-070, RN-TRAC-003, TC-TRAC-003 | `scripts/validate_alethe.py`, `scripts/update_change_task.py`, `scripts/validate_change_readiness.py`, `scripts/archive_change.py`, `scripts/harness-health.sh` | `scripts/test_change_workflow.py`, TC-CDU075, TC-TRAC-003 | open — revisão Alethe pendente | N/A aprovado (sem UI) | não criado | 2026-12-08 |

## Regras de Negócio

### RN-TRAC-003 - Traceabilidade causal para bugs

- Todo defeito deve ter YAML front matter rastreável à spec (SPEC ↔ CODE ↔ TEST ↔ BUG)
- Visual fix plan deve ser aprovado antes da mudança
- DONE.md lock deve ser criado ao fechar o defeito
- Matriz deve ser mantida em rastreabilidade/bugs-traceability.md

## Exemplo de Bug com Rastreabilidade

```yaml
---
bug_id: BUG-001
spec_link: UC-056-login-view
code_link: ia-core-security-view/src/main/java/com/ia/core/security/view/components/login/LoginView.java
test_link: TC-CDU056-cdu056-login-view.md
status: open
visual_fix_plan_approved: true
done_md_lock: false
date_reported: 2026-12-07
date_fixed: null
---
```

## Instruções para Registro de Bugs

1. Criar arquivo de bug em `rastreabilidade/bugs/BUG-XXX.md`
2. Incluir YAML front matter com links para spec, código e teste
3. Criar visual fix plan e obter aprovação
4. Implementar correção vinculando código, teste e spec
5. Criar DONE.md lock ao fechar o defeito
6. Atualizar esta matriz com o status do bug
