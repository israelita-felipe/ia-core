# Test-Case - AgenteDTO Configuração ACP

## Cenário
Validação dos campos de configuração ACP (provider, api type, base URL, chave de API) no `AgenteDTO` e nas regras de negócio AGENTE_ACP_001, AGENTE_ACP_002, AGENTE_ACP_003.

## Referências
- CDU: CDU-ACP-001
- RN: LLM_ConfiguracaoAcpAgente (AGENTE_ACP_001, AGENTE_ACP_002, AGENTE_ACP_003)
- Change: 2026-12-05-agente-configuracao-acp

## Dados de Teste

| Caso | identificador | titulo | acpProvider | acpApiType | acpBaseUrl | acpApiKey | Esperado |
|------|---------------|--------|-------------|------------|------------|-----------|----------|
| TC-001 | agente.acp.openai | Agente ACP OpenAI | openai | openai | https://api.openai.com/v1 | sk-1234567890 | Sucesso |
| TC-002 | agente.sem.acp | Agente Sem ACP | (vazio) | (vazio) | (vazio) | (vazio) | Sucesso (sem ACP) |
| TC-003 | agente.acp.sem.chave | Agente ACP Sem Chave | openai | openai | https://api.openai.com/v1 | (vazio) | Rejeitado (AGENTE_ACP_001) |
| TC-004 | agente.acp.url.invalida | Agente ACP URL Inválida | openai | openai | nao-e-uma-url | sk-xyz | Rejeitado (AGENTE_ACP_002) |
| TC-005 | agente.acp.sem.apiType | Agente ACP Sem ApiType | openai | (vazio) | https://api.openai.com/v1 | sk-xyz | Rejeitado (AGENTE_ACP_003) |

## Passos
1. Instanciar `AgenteDTO` com os dados do caso de teste.
2. Executar validação via `AgenteValidator` (ou regras de negócio diretamente).
3. Verificar `ValidationResult`: não deve haver erros para casos de sucesso; deve haver erro com o código da RN correspondente para casos de rejeição.
4. Verificar que `acpApiKey` não aparece em `toString()` do DTO.

## Resultado Esperado
- TC-001, TC-002: `ValidationResult` sem erros.
- TC-003: erro `AGENTE_ACP_001` no campo `acpApiKey`.
- TC-004: erro `AGENTE_ACP_002` no campo `acpBaseUrl`.
- TC-005: erro `AGENTE_ACP_003` nos campos `acpProvider` e `acpApiType`.
- `toString()` não contém o valor de `acpApiKey`.

## Tipo de Teste
- Unitário (JUnit 5) para `AgenteDTO` e regras de negócio.
- Cobertura alvo: ≥ 85% nos módulos afetados (ADR-012).
