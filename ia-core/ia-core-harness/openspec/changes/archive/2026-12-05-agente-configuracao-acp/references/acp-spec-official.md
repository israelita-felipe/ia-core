# Referência - Especificação Oficial ACP (Agent Client Protocol)

**Título**: Agent Client Protocol - Schema v2 draft (Providers)

**Tipo**: Especificação oficial

**URL**: https://agentclientprotocol.com/protocol/v2/draft/schema

**Resumo**: Define a capacidade `providers/set` para configurar um provedor LLM via ACP, com os campos:
- `providerId` (string): identificador único do provedor (ex: "main", "openai")
- `apiType` (LlmProtocol): tipo de protocolo — anthropic, openai, azure, vertex, bedrock, other
- `baseUrl` (string, formato URI): URL base para requisições através do provedor
- `headers` (mapa string→string): cabeçalhos completos, pode incluir Authorization/API key
- `_meta`: metadados reservados pelo ACP

Define ainda `ProviderCurrentConfig` (apiType + baseUrl efetivos), `LlmProtocol` (union de protocolos conhecidos) e `AuthAccount` (conta/credencial como API key — apenas informações de exibição, clientes não devem logar nem enviar a telemetria).

**Relevância para a change**: Os campos `providerId`, `apiType`, `baseUrl` e `headers` (API key) mapeiam diretamente para os campos ACP a adicionar ao cadastro de agente (`acpProvider`, `acpApiType`, `acpBaseUrl`, `acpApiKey`).

**Link**: https://agentclientprotocol.com/protocol/v2/draft.schema
