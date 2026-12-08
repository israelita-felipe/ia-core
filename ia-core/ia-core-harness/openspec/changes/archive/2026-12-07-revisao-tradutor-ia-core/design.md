# Design: Revisão completa do mecanismo de tradução (Translator) do ia-core

## Decisões

1. **Inventário primeiro:** Mapear todas as strings hardcoded antes de qualquer alteração de código. O inventário será documentado em `docs/i18n/strings-hardcoded-inventario.md`.
2. **Substituição por Translator:** Todas as strings hardcoded identificadas serão substituídas por chamadas ao mecanismo Translator:
   - Camada service: `getTranslator().getTranslation("chave")`
   - Camada view: `$(chave)` ou `getTranslator().getTranslation("chave")`
3. **Arquivos de propriedades:** Cada nova chave terá entrada em `translations_*_pt_BR.properties` e `translations_*_en.properties`.
4. **Validação automática:** Implementar um validador Maven que verifique, no build, se todas as chaves referenciadas no código existem nos `.properties`.
5. **Testes executáveis:** Criar testes JUnit 5 que verifiquem a existência e retorno correto de traduções.

## Fluxo de execução

`Reversa` → `CDU/RN/TC AIUP criados e aprovados` → `OpenSpec planejado e status inicializado` → `preflight OpenSpec+AIUP` → `T-001..T-010 in_progress` → `implementação (Red-Green-Refactor)` → `tasks.md+status.json done com evidência` → `revisão/testes` → `pergunta de autorização` → `archive wrapper`.

## Artefatos AIUP vinculados

- CDU: UC-061 a UC-067 (docs/use_cases/)
- RN: RN-I18N-001 a RN-I18N-005 (docs/business-rules/)
- TC: TC-CDU061 a TC-CDU067 (docs/test_cases/)

## Rastreabilidade com módulos

| Módulo | Tarefas | Artefatos AIUP |
|--------|---------|----------------|
| ia-core-security-service | T-002, T-004 | UC-062, RN-I18N-001, TC-CDU062 |
| security-service-model | T-003, T-004 | UC-063, UC-064, RN-I18N-002, TC-CDU063 |
| security-view | T-003, T-004 | UC-063, RN-I18N-004, TC-CDU063 |
| service | T-002 | UC-062, RN-I18N-001, TC-CDU062 |
| service-view | T-003 | UC-063, RN-I18N-004, TC-CDU063 |
| quartz-view | T-003 | UC-063, RN-I18N-004, TC-CDU063 |
| llm-view | T-003 | UC-063, RN-I18N-004, TC-CDU063 |
| communication-view | T-003 | UC-063, RN-I18N-004, TC-CDU063 |
| flyway-view | T-003 | UC-063, RN-I18N-004, TC-CDU063 |
