# Test-Case TC-001 — Envio de mensagem LLM via ACP com sucesso

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-001 |
| Nome | Envio de mensagem LLM via ACP com sucesso |
| Versão | 1.0 |
| Data | 2026-12-05 |
| Status | Rascunho |
| Change vinculada | `llm-acp-comunicacao` |
| CDU vinculado | CDU001-ComunicacaoLLMViaACP |
| RNs vinculadas | LLM_ACP_004, LLM_ACP_005, RN001, RN002 |
| Tipo de teste | Unitário (AcpClientImpl, AcpCommunicator, LlmChatService) + Integração REST (MockMvc) |

---

## 1. Objetivo

Verificar que o sistema consegue enviar uma mensagem de texto para um agente LLM através do protocolo ACP, receber a resposta e retorná-la formatada ao cliente REST, sem depender do Ollama.

---

## 2. Dados de teste

| Campo | Valor |
|-------|-------|
| sessionId | `sessao-teste-001` |
| texto | "Qual é a capital do Brasil?" |
| agenteId | (agente com `ativo=true`, `acpBaseUrl=http://localhost:8090/acp/chat`, `acpModel=llama3`, `acpApiKey=chave-teste`, `acpApiType=openai`, `acpProvider=openai`) |
| acpBaseUrl | `http://localhost:8090/acp/chat` |
| Resposta simulada do ACP | `{"resposta":"A capital do Brasil é Brasília.","sessionId":"sessao-teste-001","modelo":"llama3","tempoExecucao":1250}` |

---

## 3. Fluxo (Flow)

| Passo | Ação | Resultado esperado |
|-------|------|-------------------|
| 1 | Enviar `POST /api/llm/chat/ask` com `{ texto, sessionId }` | Requisição recebida pelo `LlmChatController` |
| 2 | `LlmChatService` garante sessão (RN001) | Sessão existe ou é criada |
| 3 | Serviço monta `AcpChatRequest` com texto, modelo, temperatura, maxTokens | `AcpChatRequest` preenchido corretamente |
| 4 | `AcpClientImpl` envia `POST` para `acpBaseUrl` com headers `Authorization: Bearer ***`, `X-ACP-Model`, etc. | Requisição ACP enviada com chave mascarada em log |
| 5 | Endpoint ACP responde 200 com JSON de resposta | Resposta recebida |
| 6 | `AcpClientImpl` mapeia JSON para `AcpChatResponse` | `AcpChatResponse` com resposta, sessionId, tempoExecucao |
| 7 | `LlmChatService` formata resposta (RN002) | Resposta formatada como texto simples |
| 8 | Retornar `LlmChatResponseDTO` com status 200 | Cliente recebe resposta com `resposta` preenchida |

---

## 4. Validações

| Item | Critério de aceitação |
|------|----------------------|
| Status HTTP | 200 OK |
| Campo `resposta` | Não vazio, contém a resposta do modelo |
| Campo `sessionId` | Igual ao informado na requisição |
| Campo `tempoExecucao` | Preenchido (momento de processamento) |
| `acpApiKey` | Não presente na resposta HTTP nem em logs |
| Dependência Ollama | Nenhuma chamada a `OllamaChatOptions` nem a starter Ollama |

---

## 5. Teste executável associado

- `AcpClientImplTest` (unitário com `MockRestServiceServer`): cenário de sucesso.
- `AcpCommunicatorTest` (unitário): delegação para `AcpClient`.
- `LlmChatServiceTest` (unitário com `AcpClient` mockado): fluxo de chat com RN001/RN002.
- `LlmChatControllerApiTest` (integração MockMvc): endpoint `/ask` retorna 200 com corpo esperado.

STATUS: DONE

## SUMMARY: TC-001 — envio de mensagem LLM via ACP com sucesso; vincula CDU001, RNs LLM_ACP_004/005/RN001/RN002; dados de teste, fluxo, validações e testes executáveis associados.
