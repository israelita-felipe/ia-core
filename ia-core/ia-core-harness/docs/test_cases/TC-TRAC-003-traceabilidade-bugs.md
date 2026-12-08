# TC-TRAC-003 - Traceabilidade Causal para Bugs

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-070-Traceabilidade-Bugs

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-070 |
| Módulo | ia-core-harness |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-TRAC-003 |

## Cenários de Teste

### TC-TRAC-003-001: Validação de rastreabilidade causal SPEC ↔ CODE ↔ TEST ↔ BUG

**Dado** que um defeito foi identificado
**Quando** o defeito é registrado com rastreamento causal
**Então** o defeito tem YAML front matter rastreável à spec, código, teste e DONE.md

**Pré-condições:**
- Matriz de rastreabilidade existe em rastreabilidade/bugs-traceability.md
- Defeito foi identificado

**Passos:**
1. Registrar defeito com YAML front matter rastreável à spec
2. Criar visual fix plan e obter aprovação
3. Implementar correção vinculando código, teste e spec
4. Criar DONE.md lock ao fechar o defeito

**Resultado Esperado:**
- Defeito tem YAML front matter rastreável (SPEC ↔ CODE ↔ TEST ↔ BUG)
- Visual fix plan é aprovado antes da mudança
- DONE.md lock é criado ao fechar o defeito
- Matriz de rastreabilidade é atualizada

**Referência CDU:** UC-070
**Referência RN:** RN-TRAC-003

---

### TC-TRAC-003-002: Validação de matriz de rastreabilidade

**Dado** que existem defeitos registrados com rastreamento
**Quando** a matriz de rastreabilidade é consultada
**Então** é possível rastrear cada defeito através da stack

**Pré-condições:**
- Pelo menos um defeito registrado com rastreamento

**Passos:**
1. Consultar matriz de rastreabilidade em rastreabilidade/bugs-traceability.md
2. Verificar que cada defeito tem links para spec, código, teste e DONE.md
3. Verificar que análise de impacto é possível através da matriz

**Resultado Esperado:**
- Matriz de rastreabilidade está atualizada
- Cada defeito é rastreável através da stack
- Análise de impacto é possível

**Referência CDU:** UC-070
**Referência RN:** RN-TRAC-003
