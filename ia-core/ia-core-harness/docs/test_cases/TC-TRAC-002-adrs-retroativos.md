# TC-TRAC-002 - ADRs Retroativos

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-069-ADRs-Retroativos

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-069 |
| Módulo | ia-core-harness |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-TRAC-002 |

## Cenários de Teste

### TC-TRAC-002-001: Validação de ADR retroativo criado

**Dado** que um módulo sem specs foi analisado
**Quando** um ADR retroativo é criado para uma decisão arquitetural implícita
**Então** o ADR segue o ciclo de vida Proposed → Accepted/Rejected

**Pré-condições:**
- Módulo sem specs identificado
- Skill reverse-engineer disponível

**Passos:**
1. Executar reverse-engineer no módulo sem specs
2. Identificar decisões arquiteturais implícitas
3. Criar ADR retroativo para cada decisão
4. Validar que cada ADR segue o ciclo de vida adequado

**Resultado Esperado:**
- Pelo menos 5 ADRs retroativos criados
- Cada ADR tem metadados completos (status, deciders, data, tags, links)
- ADRs históricos não são deletados, apenas marcados como Superseded

**Referência CDU:** UC-069
**Referência RN:** RN-TRAC-002

---

### TC-TRAC-002-002: Validação de ADR não deletado

**Dado** que um ADR histórico existe
**Quando** uma decisão é alterada
**Então** o ADR original é marcado como Superseded com links cruzados, não deletado

**Pré-condições:**
- ADR histórico existe em docs/architecture/decisions/

**Passos:**
1. Identificar ADR que deve ser substituído
2. Criar novo ADR que suprime o anterior
3. Marcar ADR original como Superseded com link cruzado para o novo

**Resultado Esperado:**
- ADR original não é deletado
- ADR original é marcado como Superseded
- Link cruzado é adicionado para o novo ADR

**Referência CDU:** UC-069
**Referência RN:** RN-TRAC-002
