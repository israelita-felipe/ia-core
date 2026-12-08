# RN-I18N-005

## Visão Geral
Define a cobertura mínima de testes executáveis para validar o mecanismo de tradução e a ausência de strings hardcoded críticas.

## Referência
- **CDU**: UC-067
- **Service**: Todos os módulos de teste do ia-core
- **Módulo**: ia-core (todos)
- **Regra**: I18N-005

## Regra

### I18N-005 - Testes de cobertura de tradução
- **Nome**: Testes de cobertura de tradução
- **Descrição**: Garante que existem testes executáveis (JUnit 5) validando o mecanismo de tradução e a ausência de strings hardcoded críticas.
- **Critérios**:
  - Todo módulo modificado possui testes JUnit 5 para tradução
  - Teste verifica se cada chave de tradução retorna valor não-vazio
  - Teste verifica se strings hardcoded críticas foram substituídas
  - Teste de integração verifica consistência entre pt_BR e en
  - Cobertura de testes de tradução ≥ 85% (ADR-012)
  - Teste falha se chave referenciada no código não existe no .properties
- **Severidade**: ERRO
- **Referência CDU**: UC-067

## Critérios
- Todo módulo modificado tem testes JUnit 5 para tradução
- Teste verifica chave retorna valor não-vazio
- Teste verifica substituição de strings hardcoded críticas
- Teste de integração verifica consistência pt_BR/en
- Cobertura ≥ 85%

## Padrão de implementação
- Classes de teste nomeadas `*TranslatorTest` ou `*I18nTest`
- Anotadas com `@UseCase` vinculando ao UC-067
- Executadas na fase `test` do Maven

## Referências
- ADR-012: Cobertura de testes
- ADR-003: Translator para i18n
- Nível de confiança: 🟢 CONFIRMED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Linked OpenSpec change | 2026-12-07-revisao-tradutor-ia-core |
