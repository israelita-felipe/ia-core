# TC-HARNESS-OWL-006 - Checkpoints de Confirmação Humana (G-017)

## Fonte
Este caso de teste está baseado no CDU UC-100 e na RN-HARNESS-OWL-006.

## Metadados
| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-100 |
| RN vinculado | HARNESS-OWL-006 |
| Módulo | ia-core-harness |
| Versão | 1.0 |
| Status | Approved |

## Cenários de Teste

### TC-HARNESS-OWL-006-001: Pausa entre fases aguarda CONTINUE

**Cenário:** Verificar que o agente pausa após cada checkpoint aguardando confirmação explícita.

**Pré-condições:**
- state.json com fase_atual e checkpoints
- Fluxo em execução

**Passos:**
1. Atingir checkpoint entre fases
2. Verificar que execução pausa
3. Enviar resposta vaga ("ok") - verificar que é rejeitada
4. Enviar `CONTINUE` - verificar que execução avança

**Resultado Esperado:**
- Execução pausa no checkpoint
- Resposta vaga rejeitada
- `CONTINUE` explícito aceito e avança para próxima fase

**Referência RN:** HARNESS-OWL-006.3

### TC-HARNESS-OWL-006-002: Timestamps de checkpoint registrados

**Cenário:** Verificar que cada checkpoint tem timestamp em state.json.

**Pré-condições:**
- state.json com seção checkpoints

**Passos:**
1. Verificar que cada entrada de checkpoint tem campo timestamp
2. Verificar formato ISO 8601

**Resultado Esperado:**
- Todo checkpoint tem timestamp
- Formato ISO 8601 válido

**Referência RN:** HARNESS-OWL-006.5