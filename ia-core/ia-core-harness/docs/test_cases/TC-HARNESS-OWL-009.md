# TC-HARNESS-OWL-009 - Traceabilidade Causal de Bugs (G-007)

## Fonte
Este caso de teste está baseado no CDU UC-100 e na RN-HARNESS-OWL-009.

## Metadados
| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-100 |
| RN vinculado | HARNESS-OWL-009 |
| Módulo | ia-core-harness |
| Versão | 1.0 |
| Status | Approved |

## Cenários de Teste

### TC-HARNESS-OWL-009-001: Bug tem YAML front matter rastreável

**Cenário:** Verificar que cada bug tem YAML front matter com rastreabilidade SPEC ↔ CODE ↔ TEST ↔ BUG.

**Pré-condições:**
- Bug relatado no harness
- Especificação associada

**Passos:**
1. Verificar YAML front matter no documento do bug
2. Verificar campos: specId, codePath, testPath, bugId
3. Verificar rastreabilidade bidirecional

**Resultado Esperado:**
- YAML front matter presente
- Todos os campos de rastreabilidade preenchidos
- Rastreabilidade completa SPEC ↔ CODE ↔ TEST ↔ BUG

**Referência RN:** HARNESS-OWL-009.1

### TC-HARNESS-OWL-009-002: Fix plan aprovado antes da mudança

**Cenário:** Verificar que visual fix plan é aprovado antes da implementação.

**Pré-condições:**
- Bug com fix plan proposto

**Passos:**
1. Verificar que fix plan tem status APROVADO
2. Verificar que aprovação foi registrada antes de qualquer mudança de código

**Resultado Esperado:**
- Fix plan APROVADO
- Aprovado antes da implementação

**Referência RN:** HARNESS-OWL-009.2

### TC-HARNESS-OWL-009-003: DONE.md lock ao fechar bug

**Cenário:** Verificar que DONE.md é criado ao fechar o bug.

**Pré-condições:**
- Bug corrigido e pronto para fechamento

**Passos:**
1. Verificar que arquivo DONE.md foi criado
2. Verificar que DONE.md está vinculado ao bug
3. Verificar que bug está fechado (lock)

**Resultado Esperado:**
- DONE.md criado
- DONE.md vinculado ao bug
- Bug fechado com lock

**Referência RN:** HARNESS-OWL-009.3