# Test-Case TC-003 — Resposta ACP inválida/malformada

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-003 |
| Nome | Resposta ACP inválida/malformada |
| Versão | 1.0 |
| Data | 2026-12-05 |
| Status | Rascunho |
| Change vinculada | `llm-acp-comunicacao` |
| CDU vinculado | CDU001-ComunicacaoLLMViaACP |
| RNs vinculadas | LLM_ACP_004 |
| Tipo de teste | Unitário (AcpClientImpl) |

---

## 1. Objetivo

Verificar que, quando o endpoint ACP retorna um corpo não-JSON ou com estrutura inesperada, o `AcpClientImpl` trata a falha de mapeamento e retorna erro adequado, sem expor a chave de API.

---

## 2. Dados de teste

| Campo | Valor |
|-------|-------|
| sessionId | `sessao-teste-003` |
| texto | "Teste de resposta invalida" |
| acpBaseUrl | `http://localhost:8090/acp/chat` |
| Resposta simulada do ACP (inválida) | `não é um json válido` ou `<html>erro</html>` |

---

## 3. Fluxo (Flow)

| Passo | Ação | Resultado esperado |
|-------|------|-------------------|
| 1 | Enviar requisição de chat | Requisição recebida |
| 2 | `AcpClientImpl` envia `POST` para `acpBaseUrl` | Requisição ACP enviada |
| 3 | Endpoint ACP responde 200 com corpo não-JSON | Corpo recebido |
| 4 | `AcpClientImpl` tenta mapear JSON para `AcpChatResponse` | Falha de mapeamento (`JsonSyntaxException` ou similar) |
| 5 | Lança `AcpCommunicationException` com detalhe da falha | Exceção de domínio lançada |
| 6 | `LlmChatService` retorna erro 502 | Cliente recebe erro com mensagem adequada |

---

## 4. Validações

| Item | Critério de aceitação |
|------|----------------------|
| Status HTTP | 502 Bad Gateway |
| Mensagem de erro | Indica falha de processamento/resposta do ACP |
| `acpApiKey` | Não presente na resposta nem em logs |

---

## 5. Teste executável associado

- `AcpClientImplTest` (unitário com `MockRestServiceServer`): resposta 200 com corpo não-JSON → `AcpCommunicationException`.

STATUS: DONE

## SUMMARY: TC-003 — resposta ACP inválida/malformada; verifica tratamento de falha de mapeamento e erro 502 sem expor chave de API.
