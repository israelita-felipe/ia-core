# RN-I18N-003

## Visão Geral
Define a validação automática de chaves de tradução no build Maven, impedindo que chaves ausentes ou incorretas sejam comprometidas.

## Referência
- **CDU**: UC-066
- **Service**: Build/Maven do ia-core
- **Módulo**: ia-core (todos)
- **Regra**: I18N-003

## Regra

### I18N-003 - Validação de tradução no build
- **Nome**: Validação de tradução no build
- **Descrição**: Garante que toda chave de tradução referenciada no código exista nos arquivos .properties, falhando o build caso contrário.
- **Critérios**:
  - Validador Maven executado na fase `verify`
  - Escaneia código-fonte por chamadas `getTranslation("chave")` e `$(chave)`
  - Extrai todas as chaves de tradução referenciadas
  - Verifica se cada chave existe nos arquivos .properties correspondentes
  - Build falha se houver chave ausente
  - Relatório de chaves ausentes ou não utilizadas é gerado
  - Chaves construídas dinamicamente em tempo de execução são marcadas para revisão manual (lista de exclusão)
- **Severidade**: ERRO
- **Referência CDU**: UC-066

## Critérios
- Validador Maven na fase verify
- Escaneia chamadas getTranslation e $(chave)
- Build falha com chave ausente
- Relatório de chaves ausentes gerado

## Padrão de implementação
- Validador Maven customizado ou plugin existente
- Integrado na fase verify do ciclo de vida Maven
- Relatório salvo em `target/i18n-validation-report.txt`

## Referências
- ADR-003: Translator para i18n
- Classe: `com.ia.core.service.translator.Translator`
- Nível de confiança: 🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Linked OpenSpec change | 2026-12-07-revisao-tradutor-ia-core |
