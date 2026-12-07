# TC-CDU061 - CDU061-Inventario-de-Strings-Hardcoded

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-061

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-061 |
| Módulo | ia-core (todos) |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-I18N-001 |

## Cenários de Teste

### TC-CDU061-001: Inventário de strings hardcoded na camada service

**Dado** que o inventário de strings hardcoded foi executado
**Quando** o engenheiro revisa cada exceção de serviço
**Então** cada exceção usa `getTranslator().getTranslation("chave")`

**Pré-condições:**
- Inventário de strings hardcoded concluído
- Acesso ao código-fonte de todos os módulos de service

**Passos:**
1. Executar busca por `throw new` em todos os módulos de service
2. Para cada exceção encontrada, verificar se usa Translator
3. Documentar exceções que ainda usam strings hardcoded
4. Classificar por severidade

**Resultado Esperado:**
- Documento de inventário criado com todas as strings hardcoded
- Cada string tem arquivo, linha, tipo, severidade e sugestão de chave i18n
- Strings críticas (expostas ao usuário) identificadas

**Referência CDU:** UC-061
**Referência RN:** RN-I18N-001

---

### TC-CDU061-002: Inventário de strings hardcoded na camada view

**Dado** que o inventário de strings hardcoded foi executado
**Quando** o engenheiro revisa cada string de UI nas views
**Então** cada string usa `$(chave)` ou `getTranslator().getTranslation("chave")`

**Pré-condições:**
- Inventário de strings hardcoded concluído
- Acesso ao código-fonte de todos os módulos de view

**Passos:**
1. Executar busca por `setLabel(`, `setPlaceholder(`, `setErrorMessage(`, `setText(`, `setHeader(`, `Notification.show(` em todos os módulos de view
2. Para cada string encontrada, verificar se usa Translator
3. Documentar strings que ainda usam literais hardcoded
4. Classificar por severidade

**Resultado Esperado:**
- Documento de inventário atualizado com strings de view
- Cada string tem arquivo, linha, tipo, severidade e sugestão de chave i18n

**Referência CDU:** UC-061
**Referência RN:** RN-I18N-001
