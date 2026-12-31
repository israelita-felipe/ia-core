# TC-HARNESS-OWL-007 - Confiança por Afirmação (G-001)

## Fonte
Este caso de teste está baseado no CDU UC-100 e na RN-HARNESS-OWL-007.

## Metadados
| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-100 |
| RN vinculado | HARNESS-OWL-007 |
| Módulo | ia-core-harness |
| Versão | 1.0 |
| Status | Approved |

## Cenários de Teste

### TC-HARNESS-OWL-007-001: 100% das afirmações têm nível de confiança

**Cenário:** Verificar que nenhuma afirmação está sem classificação de confiança.

**Pré-condições:**
- Especificações do harness com afirmações
- Script scripts/validate_confidence_levels.py

**Passos:**
1. Executar validate_confidence_levels.py
2. Verificar que 100% das afirmações têm nível definido (CONFIRMED/INFERRED/GAP)

**Resultado Esperado:**
- 100% das afirmações classificadas
- Nenhuma afirmação sem nível de confiança

**Referência RN:** HARNESS-OWL-007.1

### TC-HARNESS-OWL-007-002: CONFIRMED referencia arquivo e linha

**Cenário:** Verificar que afirmações CONFIRMED têm arquivo+linha.

**Pré-condições:**
- Afirmação classificada como CONFIRMED
- Arquivo e linha de código disponíveis

**Passos:**
1. Verificar propriedade fonteArquivo na afirmação
2. Verificar propriedade numeroLinha na afirmação
3. Verificar que arquivo+linha apontam para código real

**Resultado Esperado:**
- fonteArquivo e numeroLinha preenchidos
- Arquivo e linha existem no código

**Referência RN:** HARNESS-OWL-007.2

### TC-HARNESS-OWL-007-003: GAP registrado em open_questions.md

**Cenário:** Verificar que afirmações GAP são registradas como questões em aberto.

**Pré-condições:**
- Afirmação classificada como GAP
- docs/open_questions.md existente

**Passos:**
1. Verificar que o GAP tem ID OQ-XXX
2. Verificar que está em docs/open_questions.md
3. Verificar que requer validação humana

**Resultado Esperado:**
- GAP registrado como OQ-XXX
- Entrada em docs/open_questions.md
- Status: requer validação humana

**Referência RN:** HARNESS-OWL-007.4