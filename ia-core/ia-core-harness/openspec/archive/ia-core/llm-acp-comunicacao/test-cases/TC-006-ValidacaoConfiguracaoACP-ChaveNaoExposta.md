# Test-Case TC-006 — Chave de API não exposta em resposta/log

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-006 |
| Nome | Chave de API não exposta em resposta/log |
| Versão | 1.0 |
| Data | 2026-12-05 |
| Status | Rascunho |
| Change vinculada | `llm-acp-comunicacao` |
| CDU vinculado | CDU001-ComunicacaoLLMViaACP, CDU003-ValidacaoConfiguracaoACP |
| RNs vinculadas | LLM_ACP_006 |
| Tipo de teste | Unitário (DTOs, logs de AcpClientImpl) |

---

## 1. Objetivo

Verificar que o campo `acpApiKey` (dado sensível) nunca é retornado em DTOs de resposta nem gravado em texto claro nos logs da comunicação ACP.

---

## 2. Dados de teste

| Campo | Valor |
|-------|-------|
| acpApiKey | `sk-senha-secreta-123456` |
| Valor mascarado esperado | `***` (ou ausente) |

---

## 3. Fluxo (Flow)

| Passo | Ação | Resultado esperado |
|-------|------|-------------------|
| 1 | Criar `AgenteDTO` com `acpApiKey` preenchido | DTO com chave sensível |
| 2 | Retornar `AgenteDTO` de resposta via endpoint REST | Resposta NÃO contém `acpApiKey` (ou contém máscara) |
| 3 | `AcpClientImpl` enviar requisição com `Authorization: Bearer sk-senha-secreta-123456` | Log NÃO contém `sk-senha-secreta-123456` em texto claro |
| 4 | Exceção `AcpCommunicationException` com contexto da requisição | Mensagem de erro não vaza a chave |

---

## 4. Validações

| Item | Critério de aceitação |
|------|----------------------|
| DTO de resposta | Campo `acpApiKey` ausente ou mascarado |
| Logs de `AcpClientImpl` | Não contêm o valor real de `acpApiKey` |
| Exceções de comunicação | Não contêm o valor real de `acpApiKey` |

---

## 5. Teste executável associado

- `AgenteDTOTest` (unitário): verificar que DTO de resposta não expõe `acpApiKey` (ex. `toString` não contém a chave, conforme já parcialmente coberto no teste existente).
- `AcpClientImplTest` (unitário): capturar logs e verificar que não contêm a chave real.
- Teste de exceção: verificar que `AcpCommunicationException` message não vaza a chave.

STATUS: DONE

## SUMMARY: TC-006 — chave de API não exposta em resposta/log; valida máscara/ausência de `acpApiKey` em DTOs, logs e exceções (RN LLM_ACP_006).
