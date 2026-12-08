# Test-Case: Múltiplos Provedores de LLM

## Metadados

| Campo | Valor |
|-------|-------|
| Nome | TC-LLM-Provedores-LLM |
| Camada | Service layer |
| Módulo | biblia-service |
| Change vinculada | agente-llm-provedores-multiplos |
| CDU vinculado | CDU-LLM-001-ProvedorLLMConfiguravel |
| RN vinculado | AGT_006 a AGT_009 |
| Versão | 1.0 |
| Status | Proposed |

## Cenários de Teste

### TC-LLM-001: Provedor Kilo com configuração válida

**Cenário:** Verificar que o KiloLlmProvider faz chamada HTTP bem-sucedida e retorna resposta parseada.

**Pré-condições:**
- `biblia.milagres.agente.provedor=KILO`
- `biblia.milagres.agente.apiKey` configurada
- Mock do endpoint Kilo Gateway respondendo com JSON válido

**Passos:**
1. Instanciar `KiloLlmProvider` com configuração válida
2. Chamar `complete(messages, tools, modelo, temperatura)`
3. Verificar resposta

**Resultado Esperado:**
- Chamada HTTP para `{baseUrl}/chat/completions` com header `Authorization: Bearer <apiKey>`
- Resposta contém `tool_calls` ou `content`
- Nenhuma exceção lançada

**Referência CDU/RN:** CDU-LLM-001, AGT_006, AGT_009

---

### TC-LLM-002: Provedor OpenAI com configuração válida

**Cenário:** Verificar que o OpenAiLlmProvider chama a API OpenAI corretamente.

**Pré-condições:**
- `biblia.milagres.agente.provedor=OPENAI`
- `biblia.milagres.agente.apiKey` configurada com chave OpenAI
- Mock do endpoint `api.openai.com/v1/chat/completions`

**Passos:**
1. Instanciar `OpenAiLlmProvider` com configuração válida
2. Chamar `complete(messages, tools, modelo, temperatura)`
3. Verificar chamada HTTP e resposta

**Resultado Esperado:**
- Chamada HTTP para `https://api.openai.com/v1/chat/completions`
- Header `Authorization: Bearer <apiKey>`
- Resposta no formato interno comum (tool_calls ou content)
- Nenhuma exceção lançada

**Referência CDU/RN:** CDU-LLM-001, AGT_006, AGT_008

---

### TC-LLM-003: Provedor Anthropic Claude com configuração válida

**Cenário:** Verificar que o AnthropicLlmProvider chama a API Anthropic e transforma formato.

**Pré-condições:**
- `biblia.milagres.agente.provedor=ANTHROPIC`
- `biblia.milagres.agente.apiKey` configurada com chave Claude
- Mock do endpoint `api.anthropic.com/v1/messages`

**Passos:**
1. Instanciar `AnthropicLlmProvider` com configuração válida
2. Chamar `complete(messages, tools, modelo, temperatura)`
3. Verificar chamada HTTP e resposta

**Resultado Esperado:**
- Chamada HTTP para `https://api.anthropic.com/v1/messages`
- Header `x-api-key: <apiKey>`
- Mensagens transformadas do formato OpenAI para o formato Anthropic
- Resposta transformada de volta para o formato interno comum
- Nenhuma exceção lançada

**Referência CDU/RN:** CDU-LLM-001, AGT_006, AGT_008

---

### TC-LLM-004: Provedor OpenSpec-compatible com URL customizada

**Cenário:** Verificar que o OpenSpecLlmProvider chama URL configurável pelo usuário.

**Pré-condições:**
- `biblia.milagres.agente.provedor=OPENSPEC`
- `biblia.milagres.agente.baseUrl` configurada com URL válida
- `biblia.milagres.agente.apiKey` configurada
- Mock do endpoint customizado

**Passos:**
1. Instanciar `OpenSpecLlmProvider` com configuração válida
2. Chamar `complete(messages, tools, modelo, temperatura)`
3. Verificar chamada HTTP

**Resultado Esperado:**
- Chamada HTTP para a URL base configurada + `/chat/completions`
- Header de autenticação com a apiKey configurada
- Resposta no formato interno comum
- Nenhuma exceção lançada

**Referência CDU/RN:** CDU-LLM-001, AGT_006, AGT_008

---

### TC-LLM-005: LlmProviderFactory seleciona provedor correto

**Cenário:** Verificar que a factory retorna a instância do tipo esperado para cada provedor.

**Pré-condições:**
- Todas as classes de provedor disponíveis no classpath

**Passos:**
1. Chamar `LlmProviderFactory.create(KILO, ...)` → verificar `KiloLlmProvider`
2. Chamar `LlmProviderFactory.create(OPENAI, ...)` → verificar `OpenAiLlmProvider`
3. Chamar `LlmProviderFactory.create(ANTHROPIC, ...)` → verificar `AnthropicLlmProvider`
4. Chamar `LlmProviderFactory.create(OPENSPEC, ...)` → verificar `OpenSpecLlmProvider`

**Resultado Esperado:**
- Cada chamada retorna a implementação correta
- Cada provedor tem `getProviderName()` retornando o nome correto

**Referência CDU/RN:** CDU-LLM-001, AGT_006

---

### TC-LLM-006: Provedor sem apiKey

**Cenário:** Verificar que provedores que exigem apiKey falham com erro explícito quando não configurada.

**Pré-condições:**
- `biblia.milagres.agente.provedor=KILO` (ou OPENAI, ANTHROPIC)
- `biblia.milagres.agente.apiKey` nula ou em branco

**Passos:**
1. Tentar criar o provedor via `LlmProviderFactory`
2. Chamar `validateConfiguration()`
3. Verificar exceção

**Resultado Esperado:**
- `IllegalStateException` lançada com mensagem explícita
- Mensagem menciona qual provedor está sem chave
- Nenhuma chamada HTTP é feita

**Referência CDU/RN:** CDU-LLM-001, AGT_007

---

### TC-LLM-007: Provedor desconhecido

**Cenário:** Verificar que a factory lança erro para provedor não suportado.

**Pré-condições:**
- Valor inválido para `biblia.milagres.agente.provedor`

**Passos:**
1. Chamar `LlmProviderFactory.create()` com o valor inválido
2. Verificar exceção

**Resultado Esperado:**
- `IllegalStateException` lançada
- Mensagem informa que o provedor não é suportado
- Lista os provedores válidos (KILO, OPENAI, ANTHROPIC, OPENSPEC)

**Referência CDU/RN:** CDU-LLM-001, AGT_006

---

## Dados de Teste

- Provedores suportados: KILO, OPENAI, ANTHROPIC, OPENSPEC
- Modelos de exemplo: `kilo-auto/free`, `gpt-4o-mini`, `claude-3-sonnet-20240229`
- Rate limit padrão: 1000 ms

## Referências

- CDU: CDU-LLM-001-ProvedorLLMConfiguravel
- RN: AGT_006 a AGT_009
- Módulo: biblia-service
