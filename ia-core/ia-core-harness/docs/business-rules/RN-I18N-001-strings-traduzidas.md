# RN-I18N-001

## Visão Geral
Define que todas as strings visíveis ao usuário final (UI labels, mensagens de erro, exceções de serviço, notificações, placeholders, textos de botões e diálogos) devem utilizar o mecanismo Translator (ADR-003) e não podem ser strings hardcoded.

## Referência
- **CDU**: UC-061, UC-062, UC-063
- **Service**: Todos os módulos de service e view do ia-core
- **Módulo**: ia-core (todos)
- **Regra**: I18N-001

## Regra

### I18N-001 - Strings visíveis ao usuário devem ser traduzidas
- **Nome**: Strings visíveis ao usuário devem ser traduzidas
- **Descrição**: Garante que toda string apresentada ao usuário final passe pelo mecanismo Translator, permitindo internacionalização.
- **Critérios**:
  - Exceções de serviço (IllegalArgumentException, IllegalStateException, ServiceException, RuntimeException) que são expostas ao usuário via REST devem usar `getTranslator().getTranslation("chave")`
  - Notificações Vaadin (Notification.show) devem usar `$(chave)` ou `getTranslator().getTranslation("chave")`
  - Labels de campos Vaadin (setLabel) devem usar `$(chave)`
  - Placeholders de campos (setPlaceholder) devem usar `$(chave)`
  - Mensagens de erro de validação (setErrorMessage) devem usar `$(chave)`
  - Textos de botões (Button) devem usar `$(chave)`
  - Cabeçalhos de diálogos e colunas de grid (setHeader, setHeaderTitle, setCaption, setText) devem usar `$(chave)`
  - Strings de log interno e mensagens de desenvolvedor estão isentas (baixa prioridade)
- **Severidade**: ERRO
- **Referência CDU**: UC-061, UC-062, UC-063

## Critérios
- Toda exceção de serviço exposta via REST deve usar getTranslator().getTranslation()
- Toda notificação Vaadin deve usar $(chave) ou getTranslator().getTranslation()
- Todo label de campo Vaadin deve usar $(chave)
- Todo placeholder de campo deve usar $(chave)
- Toda mensagem de erro de validação deve usar $(chave)
- Todo texto de botão deve usar $(chave)
- Strings de log interno estão isentas

## Padrão de implementação
- Camada service: `getTranslator().getTranslation("chave.i18n")` onde `getTranslator()` vem de `HasTranslator`
- Camada view: `$(chave.i18n)` onde `$( )` vem de `HasTranslator` (view)
- Chaves devem seguir convenção: `<modulo>.<contexto>.<nome>`

## Referências
- ADR-003: Translator para i18n
- Classe: `com.ia.core.service.translator.Translator`
- Interface: `com.ia.core.service.contract.HasTranslator` (service)
- Interface: `com.ia.core.view.components.properties.HasTranslator` (view)
- Nível de confiança: 🟢 CONFIRMED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Linked OpenSpec change | 2026-12-07-revisao-tradutor-ia-core |
