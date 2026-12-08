# Spec: Suporte a Múltiplos Provedores de LLM na Captura de Milagres

## Visão Geral

Esta especificação detalha o suporte a múltiplos provedores de LLM na change de captura de milagres, permitindo que o usuário configure qualquer provedor (Kilo, OpenAI, Claude, OpenAI-compatible) diretamente na aplicação.

## Modelos de Dados Envolvidos

Nenhuma alteração no modelo de dados JPA (`Milagre`, `MilagreEucaristico`). A alteração é puramente na camada de serviço de LLM.

## Novas Classes

| Classe | Responsabilidade | Módulo |
|--------|-----------------|--------|
| `LlmProvider` | Interface de abstração de provedor de LLM | biblia-service |
| `LlmProviderFactory` | Factory que seleciona o provedor baseado na configuração | biblia-service |
| `KiloLlmProvider` | Adaptador para Kilo Gateway | biblia-service |
| `OpenAiLlmProvider` | Adaptador para OpenAI Chat Completions | biblia-service |
| `AnthropicLlmProvider` | Adaptador para Claude (Anthropic Messages API) | biblia-service |
| `OpenSpecLlmProvider` | Adaptador genérico para qualquer endpoint OpenAI-compatible | biblia-service |

## Configuração (`MiracleScraperProperties.AgenteConfig`)

Novos campos:

| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| `provedor` | `LlmProviderType` | Sim | Provedor: KILO, OPENAI, ANTHROPIC, OPENSPEC |
| `modelo` | `String` | Sim | ID do modelo LLM |
| `apiKey` | `String` | Sim | Chave de API do provedor |
| `baseUrl` | `String` | Não | URL base do provedor (opcional para provedores com URL fixa) |
| `temperatura` | `double` | Não | Temperatura (padrão: 0.3) |

## Enum `LlmProviderType`

| Valor | Descrição | URL base padrão |
|-------|-----------|-----------------|
| `KILO` | Kilo Gateway | `https://ai-gateway.kilo.ai/api/v1` |
| `OPENAI` | OpenAI Chat Completions | `https://api.openai.com/v1` |
| `ANTHROPIC` | Claude (Anthropic Messages) | `https://api.anthropic.com/v1` |
| `OPENSPEC` | Qualquer endpoint OpenAI-compatible | Configurável pelo usuário |

## Fluxo de Execução

```
1. MilagreCaptureService.capturarTodos()
   ↓ Validar configuração (chave, endpoint MCP, allowlist)
2. LlmProviderFactory.create(provedor, apiKey, baseUrl, modelo, temperatura)
   ↓ Retorna instância do provedor correto
3. KiloGatewayMilagreCaptureAgent.pesquisar(prompt, llmProvider)
   ↓ Delegar chamada de chat completion para llmProvider.complete()
4. llmProvider.complete(messages, tools, modelo, temperatura)
   ↓ Chamada HTTP ao provedor específico
   ↓ Transformar resposta para formato interno comum
5. Processar tool calls via MCP (inalterado)
6. Retornar JSON com milagres extraídos
```

## Regras de Negócio

| Código | Nome | Descrição |
|--------|------|-----------|
| AGT_006 | Provedor de LLM configurável | O usuário pode escolher qualquer provedor suportado via configuração |
| AGT_007 | Validação de configuração por provedor | Cada provedor valida suas próprias credenciais e endpoint antes de chamar |
| AGT_008 | Formato de resposta unificado | Todo provedor retorna resposta no formato interno comum (JSON com tool_calls ou content) |
| AGT_009 | Retrocompatibilidade | Configuração existente (Kilo) continua funcionando sem alteração |

## Testes

| TC | Cenário | Resultado esperado |
|----|---------|-------------------|
| TC-LLM-001 | KiloLlmProvider com configuração válida | Chamada HTTP bem-sucedida, resposta parseada |
| TC-LLM-002 | OpenAiLlmProvider com configuração válida | Chamada para api.openai.com, autenticação Bearer |
| TC-LLM-003 | AnthropicLlmProvider com configuração válida | Chamada para api.anthropic.com, header x-api-key, transformação de formato |
| TC-LLM-004 | OpenSpecLlmProvider com URL customizada | Chamada para URL configurada pelo usuário |
| TC-LLM-005 | LlmProviderFactory seleciona provedor correto | Factory retorna instância do tipo esperado |
| TC-LLM-006 | Provedor sem apiKey | Exceção IllegalStateException com mensagem explícita |
| TC-LLM-007 | Provedor desconhecido | Exceção IllegalStateException |

## Dependências

- `biblia-service`: Change `agente-navegacao-autonoma` (implementação base)
- `biblia-service-model`: DTOs existentes (sem alteração)
- Bibliotecas HTTP: `java.net.http.HttpClient` (JDK 25, sem dependência externa)

## Referências

- Change `agente-navegacao-autonoma` — implementação base do Kilo Gateway
- ADR CORE-098 — Ciclo de Implementação de Agentes
- Kilo Gateway API Reference
- OpenAI Chat Completions API Reference
- Anthropic Messages API Reference
