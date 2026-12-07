# Test-Case TC-005 — Validação de campos obrigatórios ACP (provider/baseUrl/apiKey)

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-005 |
| Nome | Validação de campos obrigatórios ACP (provider/baseUrl/apiKey) |
| Versão | 1.0 |
| Data | 2026-12-05 |
| Status | Rascunho |
| Change vinculada | `llm-acp-comunicacao` |
| CDU vinculado | CDU003-ValidacaoConfiguracaoACP |
| RNs vinculadas | AGENTE_ACP_001, AGENTE_ACP_002, AGENTE_ACP_003 |
| Tipo de teste | Unitário (regras de negócio `Agente*AcpRule`) |

---

## 1. Objetivo

Verificar que as regras de negócio ACP rejeitam configurações inválidas:
- `AGENTE_ACP_001`: `acpProvider` ou `acpBaseUrl` informado sem `acpApiKey` → erro.
- `AGENTE_ACP_002`: `acpBaseUrl` com formato inválido → erro.
- `AGENTE_ACP_003`: `acpProvider` e `acpApiType` não preenchidos conjuntamente → erro.

---

## 2. Dados de teste

| Cenário | acpProvider | acpApiType | acpBaseUrl | acpApiKey | Esperado |
|---------|-------------|------------|------------|-----------|----------|
| C1 (válido completo) | openai | openai | http://localhost:8090/acp | chave-teste | Sucesso |
| C2 (sem ACP) | (vazio) | (vazio) | (vazio) | (vazio) | Sucesso |
| C3 (provider sem chave) | openai | openai | http://x | (vazio) | Erro AGENTE_ACP_001 (acpApiKey) |
| C4 (baseUrl sem chave) | (vazio) | (vazio) | http://x | (vazio) | Erro AGENTE_ACP_001 (acpApiKey) |
| C5 (baseUrl inválido) | openai | openai | url-invalida | chave-teste | Erro AGENTE_ACP_002 (acpBaseUrl) |
| C6 (provider sem apiType) | openai | (vazio) | http://x | chave-teste | Erro AGENTE_ACP_003 (provider/apiType) |
| C7 (apiType sem provider) | (vazio) | openai | http://x | chave-teste | Erro AGENTE_ACP_003 (provider/apiType) |

---

## 3. Fluxo (Flow)

| Passo | Ação | Resultado esperado |
|-------|------|-------------------|
| 1 | Submeter `AgenteDTO` com cada cenário acima ao `AgenteValidator` | Regras executadas |
| 2 | Regra `AGENTE_ACP_001` avalia provider/baseUrl vs apiKey | Erro quando aplicável |
| 3 | Regra `AGENTE_ACP_002` avalia formato de acpBaseUrl | Erro quando URI inválida |
| 4 | Regra `AGENTE_ACP_003` avalia provider/apiType juntos | Erro quando desalinhados |
| 5 | `ValidationResult` contém erros nos campos esperados | 400 com detalhes traduzidos (Translator) |

---

## 4. Validações

| Item | Critério de aceitação |
|------|----------------------|
| C1, C2 | Sem erros de validação (sucesso) |
| C3, C4 | Erro no campo `acpApiKey` (código AGENTE_ACP_001) |
| C5 | Erro no campo `acpBaseUrl` (código AGENTE_ACP_002) |
| C6, C7 | Erro nos campos `acpProvider` e `acpApiType` (código AGENTE_ACP_003) |
| Mensagens | Traduzidas via `Translator` (não hardcoded) |

---

## 5. Teste executável associado

- `AgenteAcpRulesTest` (unitário): cobre C1..C7 para cada regra (`AGENTE_ACP_001`, `AGENTE_ACP_002`, `AGENTE_ACP_003`).
- `AgenteDTOTest` (atualizado): verifica campos `acp_*` no DTO.

STATUS: DONE

## SUMMARY: TC-005 — validação de campos obrigatórios ACP; cobre AGENTE_ACP_001/002/003 com 7 cenários de entrada e resultados esperados.
