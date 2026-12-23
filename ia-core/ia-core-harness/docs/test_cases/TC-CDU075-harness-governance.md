# TC-CDU075-harness-governance - Governança do estado e catálogo de agentes do harness

## Fonte
Este caso de teste é mantido no AI Unified Process (AIUP). Baseado no caso de uso:
- **CDU**: UC-075

## Metadados
| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-075 |
| Módulo | ia-core-harness |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-HARNESS-002, RN-HARNESS-003, RN-HARNESS-004 |

## Cenários de Teste

### TC-CDU075-001: Atualizar progresso dentro do estado canônico
**Dado** um `state.json` válido com `change_tracking` e outros metadados de projeto  
**Quando** uma task é iniciada ou concluída por `update_change_task.py`  
**Então** o progresso é salvo em `state.json.change_tracking` e os demais metadados são preservados.

**Pré-condições:**
- A change e a task existem em `openspec/changes/<change>/tasks.md`.
- `state.json` contém metadados não relacionados e `change_tracking` válido.

**Passos:**
1. Salvar os metadados de projeto existentes no estado.
2. Marcar uma task como `in_progress` e depois como `done` com evidência.
3. Ler novamente `state.json` e `tasks.md`.
4. Confirmar que não foi criado nem exigido `status.json`.

**Resultado Esperado:**
- O status e a evidência estão em `state.json.change_tracking`.
- A checkbox e o status da task estão sincronizados.
- Os metadados preexistentes de `state.json` permanecem inalterados.
- Não há escrita parcial quando o estado é inválido.

**Referências:** UC-075; RN-HARNESS-002.

### TC-CDU075-002: Validar disponibilidade pelo runner Alethe real
**Dado** uma policy Alethe válida e a lista de providers instalados reportada pelo runner  
**Quando** `scripts/validate_alethe.py` executa o preflight  
**Então** a validação aceita a interseção entre policy e providers instalados sem exigir `workerAllowlist`.

**Pré-condições:**
- Runner global acessível.
- Policy `backend=skill` e `providerOrder` válidos.
- `doctor` e `policy show` fornecem saída JSON válida.

**Passos:**
1. Validar o ambiente atual, no qual `copilot` está na policy e é reportado instalado pelo doctor.
2. Validar que um hint informativo de orçamento não causa falha.
3. Simular policy inválida, saída JSON inválida e nenhuma interseção de providers.

**Resultado Esperado:**
- O caso atual passa sem o campo `workerAllowlist`.
- Cada condição inválida bloqueia o preflight com mensagem clara.
- A validação não escolhe nem força provider/modelo.
- A disponibilidade do Copilot não é descrita como custo gratuito sem uma fonte de preço autoritativa.

**Referências:** UC-075; RN-HARNESS-003.

### TC-CDU075-003: Manter uma persona canônica de implementação
**Dado** o catálogo de agentes após a migração  
**Quando** `scripts/validate_engineering_governance.py` valida os vínculos metodológicos  
**Então** somente `codificador.md` fornece a persona consolidada e os dois perfis redundantes não existem.

**Pré-condições:**
- A decisão aprovada define `codificador.md` como canônico e remove os outros perfis.

**Passos:**
1. Verificar no perfil canônico as responsabilidades de implementação Java/ia-core, Reversa, AIUP, OpenSpec, Alethe e TDD.
2. Verificar a ausência de `code-implementer.md` e `java-ia-core-especialista.md`.
3. Executar a validação de governança do harness.

**Resultado Esperado:**
- O perfil canônico conserva as instruções necessárias sem fixar provider/modelo.
- Os arquivos redundantes estão removidos e não são exigidos por validadores.
- A governança metodológica permanece vinculada ao perfil canônico.

**Referências:** UC-075; RN-HARNESS-004.

## Nível de confiança
🟢 CONFIRMED (os cenários refletem o schema de estado observado, a saída do doctor/probe e as decisões explícitas do usuário).

## Rastreabilidade
- UC: `docs/use_cases/UC-075-governanca-harness-agentes.md`
- RN: `docs/business-rules/RN-HARNESS-002-change-tracking-state-json.md`, `docs/business-rules/RN-HARNESS-003-alethe-global-routing.md`, `docs/business-rules/RN-HARNESS-004-persona-codificador-canonica.md`
- Change OpenSpec: `openspec/changes/2026-12-08-harness-governance-agent-consolidation/`