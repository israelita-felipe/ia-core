# RN: Suporte a Múltiplos Provedores de LLM

## Visão geral

Regras de negócio para o suporte a múltiplos provedores de LLM na captura autônoma de milagres.

## Referência

- **CDU**: CDU-LLM-001-ProvedorLLMConfiguravel
- **Change**: agente-llm-provedores-multiplos
- **Serviço**: `MilagreCaptureService`, `KiloGatewayMilagreCaptureAgent`, `LlmProviderFactory`
- **Módulo**: biblia-service
- **Versão**: 1.0

## Regras de Negócio

### AGT_006 - Provedor de LLM configurável

**Descrição:** O usuário pode configurar qualquer provedor de LLM suportado (KILO, OPENAI, ANTHROPIC, OPENSPEC) para o agente de captura de milagres.

**Escopo:** `MiracleScraperProperties.AgenteConfig.provedor`, `LlmProviderFactory`

**Critérios de Aceitação:**
- A propriedade `biblia.milagres.agente.provedor` aceita um dos valores do enum `LlmProviderType`
- O valor padrão (quando não configurado) é `KILO` (retrocompatibilidade)
- Cada provedor tem sua própria classe de implementação

**Severidade:** Alta

**Referência CDU:** CDU-LLM-001

---

### AGT_007 - Validação de configuração por provedor

**Descrição:** Cada provedor de LLM valida suas próprias credenciais e endpoint antes de realizar qualquer chamada remota.

**Escopo:** `LlmProvider.validateConfiguration()`, cada implementação concreta

**Critérios de Aceitação:**
- `KiloLlmProvider` valida que `apiKey` não está em branco
- `OpenAiLlmProvider` valida que `apiKey` não está em branco
- `AnthropicLlmProvider` valida que `apiKey` não está em branco
- `OpenSpecLlmProvider` valida que `baseUrl` está configurada e é uma URL válida
- Se a validação falhar, lança `IllegalStateException` com mensagem explícita
- Nenhuma chamada HTTP é feita se a validação falhar

**Severidade:** Alta

**Referência CDU:** CDU-LLM-001

---

### AGT_008 - Formato de resposta unificado

**Descrição:** Todo provedor de LLM deve retornar a resposta no formato interno comum, independente do formato nativo da API do provedor.

**Escopo:** Cada implementação de `LlmProvider`

**Critérios de Aceitação:**
- A resposta contém `tool_calls` quando o modelo solicita ferramentas, ou `content` com texto
- Para Anthropic, mensagens e tool definitions são transformadas do formato OpenAI para o formato Anthropic antes da chamada, e a resposta é transformada de volta
- O formato interno é compatível com o processamento de tool calls existente no `KiloGatewayMilagreCaptureAgent`

**Severidade:** Alta

**Referência CDU:** CDU-LLM-001

---

### AGT_009 - Retrocompatibilidade

**Descrição:** A configuração existente usando Kilo Gateway deve continuar funcionando sem qualquer alteração.

**Escopo:** `KiloLlmProvider`, `KiloGatewayMilagreCaptureAgent`

**Critérios de Aceitação:**
- Quando `biblia.milagres.agente.provedor=KILO` (ou não configurado), o comportamento é idêntico à change `agente-navegacao-autonoma`
- `KiloLlmProvider` reutiliza a lógica existente de `KiloGatewayChatCompletionClient`
- Nenhuma alteração no modelo de dados JPA
- Nenhuma alteração na camada de persistência ou UI

**Severidade:** Alta

**Referência CDU:** CDU-LLM-001
