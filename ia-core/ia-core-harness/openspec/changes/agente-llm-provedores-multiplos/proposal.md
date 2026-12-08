# Proposal: Suporte a Múltiplos Provedores de LLM na Captura de Milagres

## Identificação

| Campo | Valor |
|-------|-------|
| Change | agente-llm-provedores-multiplos |
| Nome | Suporte a Múltiplos Provedores de LLM na Captura de Milagres |
| Tipo | Evolução funcional - Extensão de provedores LLM |
| Módulo alvo | biblia-service |
| Domínio | Ingestão de milagres eucarísticos (captura autônoma) |
| Status | Proposed |
| Versão | 1.0 |
| Data | 2026-11-13 |
| Autor | DevAssist / Israel Araújo |

## Resumo Executivo

A change `agente-navegacao-autonoma` implementou captura de milagres usando exclusivamente o **Kilo Gateway** como provedor de LLM via endpoint OpenAI-compatible. Esta change propõe estender o suporte para **múltiplos provedores de LLM**, permitindo que o usuário configure qualquer provedor com API compatível (Kilo, OpenAI, Claude/Anthropic, OpenRouter, Groq, OpenSpec-compatible, etc.) diretamente na aplicação, sem depender de um único provedor.

## Motivação

O usuário deseja que o agente de captura de milagres possa conter **qualquer configuração de API**: Kilo Code, OpenAI, OpenAPI (REST genérico), Claude, etc. Atualmente a implementação está acoplada ao Kilo Gateway:

1. `KiloGatewayChatCompletionClient` está hardcoded para endpoint `/chat/completions` com autenticação `Bearer <apiKey>` do Kilo
2. `MiracleScraperProperties.GatewayConfig` só tem `baseUrl` e `apiKey`
3. Não há abstração de provedor — não é possível trocar para Claude, OpenAI ou outro provedor sem modificar código

## Escopo

### Incluído

1. **Interface `LlmProvider`** — abstração de provedor de LLM com método `complete(messages, tools, model, temperature)`
2. **Implementação `KiloLlmProvider`** — adaptador para Kilo Gateway (reutiliza lógica atual)
3. **Implementação `OpenAiLlmProvider`** — suporte nativo à API OpenAI Chat Completions
4. **Implementação `AnthropicLlmProvider`** — suporte à API Claude (com transformação de formato de mensagens)
5. **Implementação `OpenSpecLlmProvider`** — suporte a qualquer endpoint OpenAI-compatible (Kilo, OpenRouter, Groq, etc.)
6. **`LlmProviderFactory`** — factory que seleciona o provedor baseado na configuração
7. **Novos campos em `MiracleScraperProperties`** — `provedor` (enum: kilo, openai, anthropic, openspec), `modelo`, `apiKey`, `baseUrl`, `temperatura`
8. **Suporte a múltiplas chaves de API** — cada provedor pode ter sua própria chave
9. **Testes de unidade para cada provedor** — mock de chamadas HTTP

### Não Incluído

1. Alteração no modelo de dados de milagre (`Milagre`, `MilagreEucaristico`)
2. Alteração na camada de persistência (JPA, repositório)
3. Alteração na UI (Vaadin views)
4. Suporte a provedores que não sigam formato de chat completions (ex: modelos de embeddings apenas)

## Resultados Esperados

- O usuário pode configurar qualquer provedor de LLM via `application.yml` ou variáveis de ambiente
- O agente de captura de milagres funciona com Kilo, OpenAI, Claude ou qualquer endpoint OpenAI-compatible
- Nenhuma alteração no modelo de dados ou persistência
- Testes de unidade com 85%+ de cobertura para cada provedor
- Retrocompatibilidade: configuração atual (Kilo) continua funcionando sem alteração

## Riscos e Mitigações

| Risco | Probabilidade | Impacto | Mitigação |
|-------|---------------|---------|-----------|
| Formato de resposta diferente entre provedores | Alta | Médio | Cada provedor transforma sua resposta para o formato interno comum |
| Autenticação diferente (Bearer vs API-key header) | Média | Médio | Cada provedor implementa sua própria lógica de autenticação |
| Tool calling não suportado por algum provedor | Média | Médio | Documentar quais provedores suportam tool calling; fallback para modo sem ferramentas |
| Configuração incorreta de provedor | Baixa | Médio | Validação na inicialização com erro explícito |

## Artefatos Relacionados

- Change existente: `agente-navegacao-autonoma` (implementação base do Kilo Gateway)
- ADR CORE-098: Ciclo de Implementação de Agentes
- ADR CORE-066: OpenSpec para Especificação

## Aprovação

Pendente aprovação do usuário.
