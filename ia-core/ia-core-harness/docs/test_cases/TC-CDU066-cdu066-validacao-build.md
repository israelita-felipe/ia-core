# TC-CDU066 - CDU066-Validacao-Build

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-066

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-066 |
| Módulo | ia-core (todos) |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-I18N-003 |

## Cenários de Teste

### TC-CDU066-001: Build falha com chave de tradução ausente

**Dado** que o validador de tradução está implementado
**Quando** o código referencia uma chave que não existe no .properties
**Então** o build Maven falha na fase verify

**Pré-condições:**
- Validador de tradução implementado
- Código com chave ausente no .properties

**Passos:**
1. Adicionar referência a chave inexistente no código
2. Executar `mvn verify`
3. Verificar que o build falha com mensagem de chave ausente

**Resultado Esperado:**
- Build falha
- Mensagem indica a chave ausente
- Relatório de chaves ausentes gerado

**Referência CDU:** UC-066
**Referência RN:** RN-I18N-003

---

### TC-CDU066-002: Build passa com todas as chaves presentes

**Dado** que o validador de tradução está implementado
**Quando** todas as chaves referenciadas existem no .properties
**Então** o build Maven passa na fase verify

**Pré-condições:**
- Validador de tradução implementado
- Todas as chaves presentes no .properties

**Passos:**
1. Executar `mvn verify`
2. Verificar que o build passa

**Resultado Esperado:**
- Build passa sem erros de tradução

**Referência CDU:** UC-066
**Referência RN:** RN-I18N-003
