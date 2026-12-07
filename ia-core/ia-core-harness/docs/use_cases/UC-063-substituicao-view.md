# UC-063 - Substituição de Strings nas Views Vaadin

## Identificador
UC-063

## Objetivo
Substituir strings hardcoded em views Vaadin (security-view, service-view, quartz-view, llm-view, communication-view, flyway-view) por chamadas ao mecanismo Translator usando `$(chave)`.

## Rastreabilidade
- Fonte: Revisão completa do mecanismo de tradução (ia-core)
- Artefato OpenSpec: change `2026-12-07-revisao-tradutor-ia-core`, task T-003
- Documento AUP: este arquivo
- RN vinculados: RN-I18N-004
- TC vinculados: TC-CDU063

## Atores
- Engenheiro de Software (implementa substituições)

## Pré-condições
- Inventário de strings hardcoded concluído (UC-061)
- Classes view implementam HasTranslator (ou têm acesso ao translator)

## Pós-condições
- Todas as strings de UI (labels, placeholders, placeholders, error messages, button texts, dialog headers) usam `$(chave)`
- Nenhuma string hardcoded de UI permanece nas views revisadas

## Fluxo principal
1. Para cada string hardcoded identificada no inventário (UC-061) nas views:
   a. Criar chave de tradução no arquivo .properties do módulo
   b. Substituir string literal por `$(chave)`
2. Verificar compilação dos módulos de view alterados
3. Executar testes de view existentes

## Fluxos alternativos
- AF-1 (View sem HasTranslator): Se a view não tem acesso ao translator, injetar via construtor ou usar view model que implemente HasTranslator

## Fluxos de exceção
- EX-1 (String condicional): Strings construídas dinamicamente com variáveis são tratadas com parâmetros de tradução

## Pós-condições
- Strings de UI traduzidas
- Compilação bem-sucedida
- Sem regressão de testes

## Regras de negócio
- RN-I18N-004: Views devem usar mecanismo consistente de tradução

## Casos de teste
- TC-CDU063: Validação de substituição de strings nas views

## Nível de confiança
🟢 CONFIRMED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-view, ia-core-service-view, ia-core-quartz-view, ia-core-llm-view, ia-core-communication-view, ia-core-flyway-view |
| Linked OpenSpec change | 2026-12-07-revisao-tradutor-ia-core |
