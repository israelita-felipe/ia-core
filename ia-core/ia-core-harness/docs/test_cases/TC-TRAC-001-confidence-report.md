# TC-TRAC-001 - Confidence Report

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-068-Confidence-Report

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-068 |
| Módulo | ia-core-harness |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-TRAC-001 |

## Cenários de Teste

### TC-TRAC-001-001: Validação de níveis de confiança em CDU

**Dado** que existem arquivos de CDU em docs/use_cases/
**Quando** o validador de confiança é executado
**Então** cada CDU tem nível de confiança definido (🟢/🟡/🔴)

**Pré-condições:**
- Arquivos de CDU existem em docs/use_cases/
- Script de validação de confiança está disponível

**Passos:**
1. Executar validador de confiança nos CDUs
2. Verificar que cada CDU tem nível de confiança definido
3. Verificar que GAPs são registrados em docs/open_questions.md

**Resultado Esperado:**
- Cada CDU tem nível de confiança definido
- GAPs são registrados como questões em aberto
- Relatório de confiança é gerado em docs/coverage/

**Referência CDU:** UC-068
**Referência RN:** RN-TRAC-001

---

### TC-TRAC-001-002: Validação de níveis de confiança em RN

**Dado** que existem arquivos de RN em docs/business-rules/
**Quando** o validador de confiança é executado
**Então** cada RN tem nível de confiança definido (🟢/🟡/🔴)

**Pré-condições:**
- Arquivos de RN existem em docs/business-rules/
- Script de validação de confiança está disponível

**Passos:**
1. Executar validador de confiança nos RNs
2. Verificar que cada RN tem nível de confiança definido
3. Verificar que GAPs são registrados em docs/open_questions.md

**Resultado Esperado:**
- Cada RN tem nível de confiança definido
- GAPs são registrados como questões em aberto
- Relatório de confiança é gerado em docs/coverage/

**Referência CDU:** UC-068
**Referência RN:** RN-TRAC-001

---

### TC-TRAC-001-003: Validação de níveis de confiança em TC

**Dado** que existem arquivos de TC em docs/test_cases/
**Quando** o validador de confiança é executado
**Então** cada TC tem nível de confiança definido (🟢/🟡/🔴)

**Pré-condições:**
- Arquivos de TC existem em docs/test_cases/
- Script de validação de confiança está disponível

**Passos:**
1. Executar validador de confiança nos TCs
2. Verificar que cada TC tem nível de confiança definido
3. Verificar que GAPs são registrados em docs/open_questions.md

**Resultado Esperado:**
- Cada TC tem nível de confiança definido
- GAPs são registrados como questões em aberto
- Relatório de confiança é gerado em docs/coverage/

**Referência CDU:** UC-068
**Referência RN:** RN-TRAC-001
