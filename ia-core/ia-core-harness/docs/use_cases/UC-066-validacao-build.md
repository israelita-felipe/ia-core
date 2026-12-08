# UC-066 - Validação Automática de Tradução

## Identificador
UC-066

## Objetivo
Implementar validação automática no build que verifique se todas as chaves de tradução referenciadas no código existem nos arquivos .properties.

## Rastreabilidade
- Fonte: Revisão completa do mecanismo de tradução (ia-core)
- Artefato OpenSpec: change `2026-12-07-revisao-tradutor-ia-core`, task T-006
- Documento AUP: este arquivo
- RN vinculados: RN-I18N-003
- TC vinculados: TC-CDU066

## Atores
- Engenheiro de Software (implementa validador)
- DevOps (integra no pipeline de build)

## Pré-condições
- Arquivos .properties criados/atualizados (UC-064, UC-065)

## Pós-condições
- Validador de tradução executado no build Maven
- Build falha se houver chave de tradução ausente no .properties
- Relatório de chaves ausentes gerado

## Fluxo principal
1. Implementar validador Maven (script ou plugin) que:
   a. Escaneia o código-fonte por chamadas `getTranslation("chave")` e `$(chave)`
   b. Extrai todas as chaves de tradução referenciadas
   c. Verifica se cada chave existe nos arquivos .properties correspondentes
   d. Relatório de chaves ausentes ou não utilizadas
2. Integrar validador na fase `verify` do Maven
3. Testar validador com cenários de chave ausente e chave presente

## Fluxos alternativos
- AF-1 (Chave dinâmica): Chaves construídas em tempo de execução são marcadas para revisão manual

## Fluxos de exceção
- EX-1 (Falso positivo): Chaves que são intencionalmente dinamicas são adicionadas a uma lista de exclusão

## Pós-condições
- Validação automática integrada ao build
- Build falha com chaves ausentes
- Relatório gerado

## Regras de negócio
- RN-I18N-003: Validação de tradução no build

## Casos de teste
- TC-CDU066: Validação da validação automática de tradução

## Nível de confiança
🟡 INFERRED (baseado em requisitos funcionais)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core (todos) |
| Linked OpenSpec change | 2026-12-07-revisao-tradutor-ia-core |
