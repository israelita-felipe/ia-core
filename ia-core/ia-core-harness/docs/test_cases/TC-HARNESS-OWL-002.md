# TC-HARNESS-OWL-002 - Fluxo de Extração Governado por Ontologia

## Fonte
Este caso de teste está baseado no CDU UC-100 e na RN-HARNESS-OWL-002.

## Metadados
| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-100 |
| RN vinculado | HARNESS-OWL-002 |
| Módulo | ia-core-harness |
| Versão | 1.0 |
| Status | Approved |

## Cenários de Teste

### TC-HARNESS-OWL-002-001: 9 fases do fluxo existem na ontologia

**Cenário:** Verificar que as 9 fases do fluxo de extração são modeladas na ontologia.

**Pré-condições:**
- Ontologia `harness-estrutura.owl` carregada

**Passos:**
1. Consultar indivíduos/classes de fase: descricao, extracao_conhecimento, validacao_confianca, especificar_aup, gerar_openspec, implementar, code_review, sincronizar_rastreabilidade, aprovado
2. Verificar que cada uma está na ontologia

**Resultado Esperado:**
- 9 fases definidas na ontologia
- Ordem de precedência definida

**Referência RN:** HARNESS-OWL-002.1

### TC-HARNESS-OWL-002-002: Transições respeitam precedência

**Cenário:** Verificar que não é possível pular fases no fluxo.

**Pré-condições:**
- Ontologia carregada com axiomas de precedência
- state.json com fase_atual

**Passos:**
1. Tentar transição de `descricao` para `implementar` (pulando fases intermediárias)
2. Verificar que o reasoner detecta inconsistência ou SHACL rejeita

**Resultado Esperado:**
- Transição inválida rejeitada
- Violação reportada

**Referência RN:** HARNESS-OWL-002.2

### TC-HARNESS-OWL-002-003: Checkpoint de confirmação humana (G-017)

**Cenário:** Verificar que checkpoints são modelados e exigem confirmação explícita.

**Pré-condições:**
- Ontologia com classe CheckpointHumano
- state.json com seção checkpoints

**Passos:**
1. Verificar que cada fase tem checkpoint associado
2. Simular resposta vaga ("ok") - deve ser rejeitada
3. Simular resposta `CONTINUE` - deve ser aceita

**Resultado Esperado:**
- Resposta vaga rejeitada
- `CONTINUE` aceito e checkpoint marcado como confirmado
- Timestamp registrado

**Referência RN:** HARNESS-OWL-002.4