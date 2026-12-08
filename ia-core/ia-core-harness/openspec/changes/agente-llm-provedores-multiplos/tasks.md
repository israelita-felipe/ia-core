# Tarefas de Implementação - Suporte a Múltiplos Provedores de LLM

## Visão Geral

| Fase | Atividade | Status | Dependências |
|------|-----------|--------|--------------|
| 1 | Criar interface `LlmProvider` | Pendente | Nenhuma |
| 2 | Criar `LlmProviderFactory` | Pendente | Tarefa 1 |
| 3 | Criar `KiloLlmProvider` (adaptador Kilo) | Pendente | Tarefa 1 |
| 4 | Criar `OpenAiLlmProvider` | Pendente | Tarefa 1 |
| 5 | Criar `AnthropicLlmProvider` | Pendente | Tarefa 1 |
| 6 | Criar `OpenSpecLlmProvider` | Pendente | Tarefa 1 |
| 7 | Modificar `MiracleScraperProperties` — adicionar campos de provedor | Pendente | Nenhuma |
| 8 | Modificar `KiloGatewayMilagreCaptureAgent` — usar `LlmProvider` | Pendente | Tarefas 1-6, 7 |
| 9 | Testes de unidade para cada provedor | Pendente | Tarefas 1-8 |
| 10 | Testes de integração (captura completa com cada provedor) | Pendente | Tarefa 9 |
| 11 | Sincronizar specs consolidadas | Pendente | Tarefa 10 |
| 12 | Revisão de pares e arquivamento | Pendente | Tarefa 11 |

## Critérios de Aceitação

- [ ] Interface `LlmProvider` criada com métodos `getProviderName()`, `complete()`, `validateConfiguration()`
- [ ] `LlmProviderFactory` seleciona provedor baseado em `LlmProviderType`
- [ ] `KiloLlmProvider` reutiliza lógica existente de `KiloGatewayChatCompletionClient`
- [ ] `OpenAiLlmProvider` chama `api.openai.com/v1/chat/completions` com autenticação Bearer
- [ ] `AnthropicLlmProvider` chama `api.anthropic.com/v1/messages` com header `x-api-key` e transforma formato
- [ ] `OpenSpecLlmProvider` chama URL configurável pelo usuário
- [ ] `MiracleScraperProperties.AgenteConfig` tem campos `provedor`, `modelo`, `apiKey`, `baseUrl`, `temperatura`
- [ ] `KiloGatewayMilagreCaptureAgent` usa `LlmProvider` em vez de `KiloGatewayChatCompletionClient` diretamente
- [ ] Testes de unidade com 85%+ de cobertura para cada provedor
- [ ] Configuração existente (Kilo) continua funcionando sem alteração (retrocompatibilidade)

## Próximos Passos

1. Iniciar pela Tarefa 1 (criar interface `LlmProvider`)
2. Seguir o ciclo ADR CORE-098 (Análise → Requisitos → Implementação → Teste → Correção → Reinício)
