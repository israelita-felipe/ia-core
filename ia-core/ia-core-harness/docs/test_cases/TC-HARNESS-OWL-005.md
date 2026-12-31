# TC-HARNESS-OWL-005 - Blast Radius Gate Ontológico

## Fonte
Este caso de teste está baseado no CDU UC-100 e na RN-HARNESS-OWL-005.

## Metadados
| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-100 |
| RN vinculado | HARNESS-OWL-005 |
| Módulo | ia-core-harness |
| Versão | 1.0 |
| Status | Approved |

## Cenários de Teste

### TC-HARNESS-OWL-005-001: Classificação única de blast radius

**Cenário:** Verificar que cada change tem exatamente uma classificação de blast radius.

**Pré-condições:**
- Change OpenSpec existente
- Script scripts/blast_radius.py disponível

**Passos:**
1. Executar `scripts/blast_radius.py <change>`
2. Verificar que resultado é exatamente um de: HARD, SOFT, AUTO
3. Verificar que classificação é salva em state.json

**Resultado Esperado:**
- Classificação única (HARD ou SOFT ou AUTO)
- Classificação salva em state.json.change_tracking.<change>.blast_radius_gates

**Referência RN:** HARNESS-OWL-005.1

### TC-HARNESS-OWL-005-002: HARD requer aprovação humana

**Cenário:** Verificar que mudanças HARD não avançam sem aprovação humana.

**Pré-condições:**
- Change classificada como HARD
- state.json com seção blast_radius_gates

**Passos:**
1. Verificar que aprovação humana está registrada
2. Verificar que implementação não iniciou sem aprovação

**Resultado Esperado:**
- AprovacaoHumana registrada com timestamp e decisor
- Implementação bloqueada até aprovação

**Referência RN:** HARNESS-OWL-005.3

### TC-HARNESS-OWL-005-003: Regras determinísticas de classificação

**Cenário:** Verificar que classificação segue regras determinísticas (HARD > SOFT > AUTO).

**Pré-condições:**
- Diff da change disponível
- scripts/blast_radius.py

**Passos:**
1. Executar blast_radius.py no diff
2. Verificar que primeira regra que dispara determina a classificação
3. Verificar prioridade: HARD > SOFT > AUTO

**Resultado Esperado:**
- Classificação determinística
- Primeira regra correspondente vence

**Referência RN:** HARNESS-OWL-005.2