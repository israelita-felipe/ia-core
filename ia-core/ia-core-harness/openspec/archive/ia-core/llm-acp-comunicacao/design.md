# Design Técnico — llm-acp-comunicacao

## Metadados

| Campo | Valor |
|-------|-------|
| Nome da change | `llm-acp-comunicacao` |
| Versão | 1.0 |
| Status | Proposta |
| Data | 2026-12-05 |
| Autor | Kilo (codificador) |

---

## 1. Visão geral da arquitetura

A comunicação LLM deixa de ser feita diretamente com o Ollama (via `LLMCommunicator` + `OllamaChatOptions`) e passa a ser feita através de um **cliente ACP genérico** baseado em `RestClient` do Spring Boot, que chama o endpoint ACP configurado na entidade `Agente` (campos `acp_*`).

```
+----------------+      HTTP/ACP      +-----------------------------+
|   LlmChatService  ---------------->  |   AcpCommunicator           |
| (serviço de chat)                    | (@Component, injeta LlmConfig)|
+----------------+                     +-----------------------------+
                                            |
                                            | usa
                                            v
                                    +-----------------------------+
                                    |   AcpClient (interface)     |
                                    |   AcpClientImpl (RestClient)|
                                    +-----------------------------+
                                            |
                                            | HTTP POST (JSON)
                                            v
                                    +-----------------------------+
                                    |   Endpoint ACP do Agente    |
                                    |   (acpBaseUrl + acpModel)   |
                                    +-----------------------------+
```

---

## 2. Novas classes e interfaces

### 2.1 `AcpClient` (interface) — `ia-core-llm-service`

Local: `com.ia.core.llm.service.acp.AcpClient`

Contrato de envio de mensagem LLM via ACP:

```java
public interface AcpClient {
    AcpChatResponse send(AcpChatRequest request);
}
```

- `send` é síncrono, bloqueante, com timeout e retry configurados pelo `LlmConfig`.
- Não expõe tipos do Spring AI nem do Ollama na assinatura.

### 2.2 `AcpClientImpl` — `ia-core-llm-service`

Local: `com.ia.core.llm.service.acp.AcpClientImpl`

Implementação com `org.springframework.web.client.RestClient`:
- Monta a URL: `{acpBaseUrl}/chat` (ou `{acpBaseUrl}` conforme configuração do agente).
- Cabeçalhos: `Authorization: Bearer {acpApiKey}`, `Content-Type: application/json`, `X-ACP-Model: {acpModel}`, `X-ACP-Api-Type: {acpApiType}`, `X-ACP-Session-Mode: {acpSessionMode}`.
- Body: serialização de `AcpChatRequest` para JSON.
- Timeout e retry a partir de `LlmConfig.timeoutSeconds` e `LlmConfig.retryAttempts` (via `RestClient` + `ResponseErrorHandler` personalizado ou `RetryTemplate` quando aplicável).
- Tratamento de erros HTTP 4xx/5xx lançando `AcpCommunicationException` (domain exception).

Anotação: `@Component` (ou `@Service`) para ser injetável.

### 2.3 `AcpCommunicator` — `ia-core-llm-service` (substitui `LLMCommunicator`)

Local: `com.ia.core.llm.service.chat.AcpCommunicator`

- `@Component`, `@RequiredArgsConstructor`.
- Injeta `AcpClient` e `LlmConfig`.
- Método `sendPrompt(Prompt, sessionId, tools...)` retornando `ChatClient.CallResponseSpec` para manter compatibilidade com `LlmChatService` (ou adaptar `LlmChatService` para consumir `AcpClient` diretamente).
- Não é mais `OllamaChatOptions`; temperatura/modelo vêm de `LlmConfig` e do `acpModel` do agente.
- **Não hardcoda Ollama** nem `temperature(0.1)`.

> Nota de migração: `LLMCommunicator` não era bean Spring (gap previamente identificado). `AcpCommunicator` será anotado como `@Component` para corrigir isso.

### 2.4 DTOs ACP — `ia-core-llm-service-model`

Local: `com.ia.core.llm.service.model.acp`

- `AcpChatRequest`: `texto`, `sessionId`, `modelo`, `temperatura`, `maxTokens`, `skills` (opcional), `tools` (opcional).
- `AcpChatResponse`: `resposta`, `sessionId`, `modelo`, `tempoExecucao`.
- `AcpError`: `codigo`, `mensagem`, `detalhe`.

Todos implementam `DTO<?>` (ADR-001) e usam `CAMPOS` nested class (ADR-040).

---

## 3. Classes modificadas

### 3.1 `LlmConfig` — `ia-core-llm-service/config`

- **Remover** o campo `ollamaBaseUrl` e sua validação (pattern URL + `@PostConstruct`).
- Manter `temperature`, `maxTokens`, `timeoutSeconds`, `retryAttempts`, `mcpEndpoints`, `prefix`.
- Adicionar (opcional) `acpBaseUrl` default e `acpTimeoutSeconds` se fizer sentido a nível de módulo.

### 3.2 `LlmChatService` — `ia-core-llm-service/chat`

- Substituir injeção de `LLMCommunicator` por `AcpClient` / `AcpCommunicator`.
- Remover uso de `org.springframework.ai.chat.prompt.Prompt` se não fizer mais sentido; caso contrário, adaptar para montar `AcpChatRequest` a partir do `Prompt`.
- Manter `RN001` (sessão automática) e `RN002` (formato de resposta).
- Manter anotação `@Resilient(ResilienceProfile.LLM_SERVICE)` (cuidado com retry aninhado — ver seção 5).

### 3.3 `LlmChatController` — `ia-core-llm-rest/web`

- Nenhuma mudança de endpoint obrigatória (mantém `/ask`, etc.).
- O comportamento interno muda para ACP.
- Ajustar `RequestMapping` se `${api.version}` for resolvido (problema R-001 da análise anterior — fora do escopo estrito, mas relacionado).

### 3.4 `Agente` — `ia-core-llm-model`

- Nenhuma alteração obrigatória (campos `acp_*` já existem).
- Javadoc dos campos `acp_*` já existe; manter.

---

## 4. Exceções de domínio

### 4.1 `AcpCommunicationException`

Local: `com.ia.core.llm.service.exception.AcpCommunicationException`

- Estende `ServiceException` (ou exceção de domínio própria).
- Usada quando o endpoint ACP retorna erro ou não responde.
- Código de erro: `llm.acp.communication.error`.

---

## 5. Retry / Resilience (evitar retry aninhado)

O Spring AI 2.0.0-M1 já possui retry nativo (`spring.ai.retry.max-attempts`) e o projeto usa Resilience4j (`@Resilient`). Para evitar retry aninhado (N × M tentativas):

- **Escolha UM layer de retry** para a chamada ACP.
- Recomendação: manter `@Resilient(ResilienceProfile.LLM_SERVICE)` em `LlmChatService` (circuit breaker) e **não** adicionar `RetryTemplate` adicional no `AcpClientImpl`, a menos que o retry nativo do Spring AI seja desabilitado para Ollama/ACP.
- Timeouts HTTP via `spring.http.clients.connect-timeout` / `read-timeout` (Spring Boot 3.4+).

---

## 6. Segurança

- `acpApiKey` nunca é logado nem retornado em `AcpChatResponse` ou DTOs de resposta (regra `LLM_ACP_006`).
- Em exceções, mascarar a chave (ex. `***`).
- Headers `Authorization: Bearer {acpApiKey}` enviados apenas no canal HTTPS (validação de URI em `AGENTE_ACP_002`).

---

## 7. Mudanças de dependência (pom.xml)

| Módulo | Dependência | Ação |
|--------|-------------|------|
| `ia-core-llm-service` | `spring-ai-starter-model-ollama` | **Remover** |
| `ia-core-llm-service` | `spring-boot-starter-web` (RestClient) | Já presente; garantir |
| `ia-core-llm-service-model` | Nenhuma nova | DTOs puros |

---

## 8. Fluxo de execução (ACP)

1. `LlmChatService.ask(...)` recebe requisição de chat.
2. Garante sessão (RN001 via `LlmSessionService`).
3. Resolve o agente associado à sessão (se houver) e lê `acpBaseUrl`, `acpModel`, `acpApiKey`, etc.
4. Constrói `AcpChatRequest` com texto, sessionId, modelo, temperatura, maxTokens.
5. Chama `AcpClient.send(request)` → `AcpClientImpl` faz `RestClient.post()` para `{acpBaseUrl}/chat`.
6. Endpoint ACP responde com JSON → mapeado para `AcpChatResponse`.
7. `LlmChatService.buildResponse(...)` monta `LlmChatResponseDTO` (RN002: formata como texto ou JSON).
8. Se resposta contiver `[[CONFIRM]]`, `LlmAgentService` registra execução pendente (RN005) — persistir se necessário (gap prévio: `pendingExecutions` em memória).

---

## 9. Diagramas (texto)

### Sequência: envio de mensagem via ACP

```
Cliente REST
   |
   | POST /api/llm/chat/ask (LlmChatRequestDTO)
   v
LlmChatController
   |
   | llmChatService.ask(dto)
   v
LlmChatService
   | 1. ensureSessionExists (RN001)
   v
LlmSessionService
   | 2. retorna LlmSessionDTO (com agenteId)
   v
LlmChatService
   | 3. monta AcpChatRequest (texto, acpModel, acpApiKey...)
   v
AcpCommunicator / AcpClient
   | 4. RestClient POST {acpBaseUrl}/chat
   |    headers: Authorization: Bearer ***, X-ACP-Model: acpModel
   |    body: AcpChatRequest JSON
   v
Endpoint ACP do Agente (acpBaseUrl)
   | 5. processa e retorna JSON
   v
AcpClientImpl
   | 6. mapeia JSON -> AcpChatResponse
   v
LlmChatService
   | 7. buildResponse (RN002: formato texto/JSON)
   v
LlmChatResponseDTO
   v
Cliente REST (200 OK)
```

---

## 10. Critérios de aceitação de design

- [ ] `AcpClient` interface definida sem dependência de Spring AI/Ollama.
- [ ] `AcpClientImpl` usa `RestClient` e respeita `LlmConfig.timeoutSeconds` / `retryAttempts`.
- [ ] `AcpCommunicator` anotado `@Component` (bean Spring).
- [ ] `LlmConfig` sem `ollamaBaseUrl` nem imports de `OllamaChatOptions`.
- [ ] `pom.xml` sem `spring-ai-starter-model-ollama`.
- [ ] `acpApiKey` mascarado em logs e ausente de DTOs de resposta.
- [ ] Exceção `AcpCommunicationException` para falhas de comunicação ACP.

STATUS: DONE

## SUMMARY: Design técnico da change `llm-acp-comunicacao` — cliente ACP genérico (RestClient), AcpCommunicator bean Spring, DTOs ACP, remoção de Ollama, fluxo de execução, segurança e critérios de aceitação.
