# RN-I18N-004

## Visão Geral
Define que as views Vaadin devem usar o mecanismo consistente de tradução `$(chave)` do HasTranslator para todos os textos de UI.

## Referência
- **CDU**: UC-063
- **Service**: Todos os módulos de view (security-view, service-view, quartz-view, llm-view, communication-view, flyway-view)
- **Módulo**: ia-core (todos)
- **Regra**: I18N-004

## Regra

### I18N-004 - Consistência de tradução nas views
- **Nome**: Consistência de tradução nas views
- **Descrição**: Garante que todas as views Vaadin usem o mecanismo Translator de forma consistente, sem strings hardcoded de UI.
- **Critérios**:
  - `setLabel()` deve receber `$(chave)`
  - `setPlaceholder()` deve receber `$(chave)`
  - `setErrorMessage()` deve receber `$(chave)`
  - `setHeader()`, `setHeaderTitle()`, `setCaption()`, `setText()` (quando para UI) devem receber `$(chave)`
  - `Button` deve receber `$(chave)` como texto
  - Cabeçalhos de coluna de grid (`addColumn(...).setHeader()`) devem receber `$(chave)`
  - Views que não implementam HasTranslator devem injetar o translator via construtor ou view model
- **Severidade**: ERRO
- **Referência CDU**: UC-063

## Critérios
- setLabel recebe $(chave)
- setPlaceholder recebe $(chave)
- setErrorMessage recebe $(chave)
- setHeader/setHeaderTitle/setCaption/setText recebem $(chave)
- Button texto recebe $(chave)
- addColumn.setHeader recebe $(chave)

## Padrão de implementação
- View implementa `HasTranslator` (view) e usa `$(chave)`
- Alternativamente, view model implemente `HasTranslator` e a view chama `viewModel.getTranslator().getTranslation("chave")`
- Chaves seguem convenção: `<modulo>.<contexto>.<nome>`

## Referências
- ADR-003: Translator para i18n
- Interface: `com.ia.core.view.components.properties.HasTranslator` (view)
- Nível de confiança: 🟢 CONFIRMED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Linked OpenSpec change | 2026-12-07-revisao-tradutor-ia-core |
