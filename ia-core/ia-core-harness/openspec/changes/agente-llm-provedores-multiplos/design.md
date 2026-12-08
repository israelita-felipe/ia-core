# Design: Suporte a Múltiplos Provedores de LLM

## Decisões de Design

### 1. Interface `LlmProvider` — Abstração de Provedor

Uma interface única desacopla o serviço de captura do provedor específico:

```java
public interface LlmProvider {
    String getProviderName();
    JsonNode complete(List<JsonNode> messages, List<JsonNode> tools,
                      String model, double temperature);
    void validateConfiguration();
}
```

### 2. Implementações de Provedor

| Provedor | Classe | Endpoint | Autenticação | Formato de resposta |
|----------|--------|----------|--------------|---------------------|
| Kilo | `KiloLlmProvider` | `{baseUrl}/chat/completions` | Bearer token | OpenAI-compatible |
| OpenAI | `OpenAiLlmProvider` | `https://api.openai.com/v1/chat/completions` | Bearer token | OpenAI-native |
| Anthropic Claude | `AnthropicLlmProvider` | `https://api.anthropic.com/v1/messages` | `x-api-key` header | Anthropic (transformado) |
| OpenSpec-compatible | `OpenSpecLlmProvider` | `{baseUrl}` configurável | Bearer token ou API-key | Configurável |

### 3. `LlmProviderFactory`

Selecionar provedor baseado na propriedade `biblia.milagres.agente.provedor`:

```java
public enum LlmProviderType {
    KILO, OPENAI, ANTHROPIC, OPENSPEC
}
```

### 4. Configuração (`MiracleScraperProperties`)

Novos campos na classe `AgenteConfig`:

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `provedor` | `LlmProviderType` | Provedor de LLM (kilo, openai, anthropic, openspec) |
| `modelo` | `String` | ID do modelo (ex: `kilo-auto/free`, `gpt-4o-mini`, `claude-3-sonnet`) |
| `apiKey` | `String` | Chave de API do provedor |
| `baseUrl` | `String` | URL base (opcional para provedores com URL fixa) |
| `temperatura` | `double` | Temperatura do modelo |

### 5. Fluxo de Execução

```
MilagreCaptureService.capturarTodos()
    ↓
Validar configuração do provedor (chave, endpoint, allowlist)
    ↓
LlmProviderFactory.create(provedor) → instancia o provedor correto
    ↓
KiloGatewayMilagreCaptureAgent.pesquisar(prompt)
    ↓ (agora delega para LlmProvider em vez de KiloGatewayChatCompletionClient diretamente)
llmProvider.complete(messages, tools, modelo, temperatura)
    ↓
Processar tool calls via MCP (inalterado)
    ↓
Retornar JSON com milagres extraídos
```

### 6. Transformação de Formato (Anthropic)

A API Claude usa formato diferente de mensagens e tool calling. O `AnthropicLlmProvider` deve:
- Converter mensagens do formato OpenAI para o formato Anthropic
- Converter tool definitions de OpenAI para o formato Anthropic
- Converter a resposta de volta para o formato interno comum

### 7. Rate Limit (inalterado)

O rate limit configurado em `biblia.milagres.agente.rate-limit-ms` continua se aplicando antes de cada chamada ao provedor.

## Arquivos Afetados

### Novos
- `biblia-service/src/main/java/com/ia/biblia/service/milagres/LlmProvider.java` — interface
- `biblia-service/src/main/java/com/ia/biblia/service/milagres/LlmProviderFactory.java` — factory
- `biblia-service/src/main/java/com/ia/biblia/service/milagres/KiloLlmProvider.java` — adaptador Kilo
- `biblia-service/src/main/java/com/ia/biblia/service/milagres/OpenAiLlmProvider.java` — adaptador OpenAI
- `biblia-service/src/main/java/com/ia/biblia/service/milagres/AnthropicLlmProvider.java` — adaptador Claude
- `biblia-service/src/main/java/com/ia/biblia/service/milagres/OpenSpecLlmProvider.java` — adaptador genérico

### Modificados
- `biblia-service/src/main/java/com/ia/biblia/service/owl/milagres/MiracleScraperProperties.java` — adicionar campos de provedor
- `biblia-service/src/main/java/com/ia/biblia/service/milagres/KiloGatewayMilagreCaptureAgent.java` — usar LlmProvider em vez de KiloGatewayChatCompletionClient diretamente

### Testes Novos
- `biblia-service/src/test/java/com/ia/biblia/service/milagres/KiloLlmProviderTest.java`
- `biblia-service/src/test/java/com/ia/biblia/service/milagres/OpenAiLlmProviderTest.java`
- `biblia-service/src/test/java/com/ia/biblia/service/milagres/AnthropicLlmProviderTest.java`
- `biblia-service/src/test/java/com/ia/biblia/service/milagres/OpenSpecLlmProviderTest.java`
- `biblia-service/src/test/java/com/ia/biblia/service/milagres/LlmProviderFactoryTest.java`

## Referências

- Kilo Gateway API: https://kilo.ai/docs/gateway/api-reference
- OpenAI Chat Completions API: https://platform.openai.com/docs/api-reference/chat
- Anthropic Messages API: https://docs.anthropic.com/en/api/messages
- MCP Streamable HTTP: https://modelcontextprotocol.io/specification/2025-03-26/basic/transports
