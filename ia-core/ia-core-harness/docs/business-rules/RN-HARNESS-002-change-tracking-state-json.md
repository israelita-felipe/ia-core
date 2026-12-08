# RN-HARNESS-002 - Progresso de changes em state.json

## Metadados
- ID: RN-HARNESS-002
- Nome: Progresso de changes em `state.json`
- Severidade: BLOQUEANTE
- Referência CDU: UC-075
- Versão: 1.0.0
- Status: Approved

## Regra
O progresso OpenSpec por change MUST ser armazenado em `state.json.change_tracking`. Scripts de readiness, atualização de tasks, arquivamento e health check MUST NOT depender de um `status.json` separado. Toda gravação MUST preservar os demais campos de `state.json` e MUST falhar sem escrita parcial se o arquivo ou a seção `change_tracking` estiver ausente ou inválida.

## Critérios
- `change_tracking` mantém `schema_version`, `active_change`, `updated_at` e `changes`.
- Status, evidência, aprovação de arquivamento e sincronização de checkbox permanecem associados à change e à task correspondentes.
- A atualização de `tasks.md` e do estado é consistente; falha de uma etapa não deixa gravação parcial.
- A ausência de `status.json` não é falha quando `state.json.change_tracking` é válido.
- Nenhuma change histórica é inferida como ativa ou arquivada por heurística de diretório.

## Nível de confiança
🟢 CONFIRMED (`state.json:857-861` contém o schema canônico; `scripts/update_change_task.py:89-111` valida `change_tracking`; `scripts/test_change_workflow.py:90-136` cobre ausência de `status.json`, preservação dos metadados e rejeição de estado inválido).

## Rastreabilidade
- CDU: `docs/use_cases/UC-075-governanca-harness-agentes.md`
- TC: `docs/test_cases/TC-CDU075-harness-governance.md`
- Change OpenSpec: `openspec/changes/2026-12-08-harness-governance-agent-consolidation/`