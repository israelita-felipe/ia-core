# Test-Case TC-002 — Falha de conexão com endpoint ACP

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-002 |
| Nome | Falha de conexão com endpoint ACP |
| Versão | 1.0 |
| Data | 2026-12-05 |
| Status | Rascunho |
| Change vinculada | `llm-acp-comunicacao` |
| CDU vinculado | CDU001-ComunicacaoLLMViaACP |
| RNs vinculadas | LLM_ACP_004, LLM_ACP_005 |
| Tipo de teste | Unitário (AcpClientImpl) + Integração REST (MockMvc) |

---

## 1. Objetivo

Verificar que, quando o endpoint ACP está inacessível (conexão recusada / timeout), o sistema trata a falha, aplica retry conforme `LlmConfig` (RN LLM_ACP_005) e retorna erro adequado sem expor a chave de API (RN LLM_ACP_006).

---

## 2. Dados de teste

| Campo | Valor |
|-------|-------|
| sessionId | `sessao-teste-002` |
| texto | "Olá" |
| acpBaseUrl | `http://localhost:9999/acp/chat` (endereço inacessível) |
| timeoutSeconds | `5` |
| retryAttempts | `2` |

---

## 3. Fluxo (Flow)

| Passo | Ação | Resultado esperado |
|-------|------|-------------------|
| 1 | Enviar requisição de chat com sessionId e texto | Requisição recebida |
| 2 | `LlmChatService` monta `AcpChatRequest` | Requisição montada |
| 3 | `AcpClientImpl` tenta `POST` para `acpBaseUrl` inacessível | `ConnectTimeoutException` / `ConnectionRefused` |
| 4 | Aplica retry conforme `retryAttempts` (RN LLM_ACP_005) | Até `retryAttempts` tentativas |
| 5 | Persistindo a falha, lança `AcpCommunicationException` | Exceção de domínio lançada |
| 6 | `LlmChatService` captura e retorna erro 502/504 | Cliente recebe erro com mensagem adequada |
| 7 | Log não exibe `acpApiKey` (RN LLM_ACP_006) | Chave mascarada em log |

---

## 4. Validações

| Item | Critério de aceitação |
|------|----------------------|
| Status HTTP | 502 Bad Gateway ou 504 Gateway Timeout |
| Corpo do erro | Mensagem de falha de comunicação (não exibe stack interno detalhado da chave) |
| Tentativas de retry | Até `retryAttempts` (configurável via `LlmConfig`) |
| `acpApiKey` | Não presente em logs nem resposta |

---

## 5. Teste executável associado

- `AcpClientImplTest` (unitário com `MockRestServiceServer`): conexão recusada → `AcpCommunicationException`; verifica retry.
- `LlmChatControllerApiTest` (integração MockMvc): endpoint `/ask` retorna 502 quando ACP falha.

STATUS: DONE

## SUMMARY: TC-002 — falha de conexão com endpoint ACP; valida retry (LLM_ACP_005), erro adequado e não exposição de chave (LLM_ACP_006).
