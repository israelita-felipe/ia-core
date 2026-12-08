# Literature Review - Configuração ACP no Cadastro de Agente

## Resumo Executivo

A change `2026-12-05-agente-configuracao-acp` adiciona campos de configuração do Agent Communication Protocol (ACP) ao cadastro de agente do framework ia-core (chave de API, provider, tipo de protocolo, URL base). A revisão confirma que o ACP é um protocolo aberto e em evolução (IBM, agora parte do A2A/Linux Foundation) com especificação oficial em `agentclientprotocol.com` e `agentcommunicationprotocol.dev`. O RFD "Configurable LLM Providers" define exatamente os campos necessários para configurar um provedor LLM via ACP: `providerId`, `apiType` (openai/anthropic/azure/vertex/bedrock/other), `baseUrl` e `headers` (incluindo Authorization com API key). Não existe change pendente para este tópico; a implementação deve seguir o padrão de domínio do projeto (entidade JPA, DTO com CAMPOS, Translator, Business Rule Chain, Service Validator, MapStruct, Flyway, i18n).

## Fontes Consultadas

| Fonte | Tipo | URL | Relevância |
|-------|------|-----|------------|
| Agent Client Protocol - Schema v2 draft | Especificação oficial ACP | https://agentclientprotocol.com/protocol/v2/draft/schema | Define `providers/set` com `apiType`, `baseUrl`, `headers`, `providerId` e `LlmProtocol` |
| Configurable LLM Providers (RFD) | Proposta oficial ACP | https://agentclientprotocol.com/rfds/custom-llm-endpoint | Define tipos de provedor configurável, autenticação via headers e escopo de configuração |
| Agent Communication Protocol - Welcome | Portal oficial ACP | https://agentcommunicationprotocol.dev/introduction/welcome | ACP agora parte do A2A sob Linux Foundation; protocolo aberto para interoperabilidade de agentes |
| A Survey of Agent Interoperability Protocols (MCP, ACP, A2A, ANP) | arXiv 2505.02279v2 | https://arxiv.org/html/2505.02279 | Compara ACP com outros protocolos; arquitetura Cliente/Servidor/Agente, sessões, autenticação Bearer/JWT |
| Security Analysis of Agentic AI Communication Protocols | arXiv 2511.03841 | https://arxiv.org/html/2511.03841 | Análise de segurança do ACP: autenticação, integridade (JWS), confidencialidade (mTLS), credenciais sensíveis |
| Collaborative Agentic AI Needs Interoperability | arXiv 2505.21550v1 | https://arxiv.org/pdf/2505.21550 | Cita ACP (IBM, abril 2025) entre protocolos de interoperabilidade de agentes |

## Achados Principais

1. **ACP especifica provedores configuráveis** via `providers/set`: `providerId` (id do provedor), `apiType` (protocolo: openai, anthropic, azure, vertex, bedrock, other), `baseUrl` (URL base, formato URI) e `headers` (mapa que pode conter Authorization/API key). Esses campos mapeiam diretamente para a necessidade do usuário (chave de api, provider, url).
2. **Autenticação é implementation-specific**: ACP não define mecanismo de autenticação único; suporta Bearer tokens, Basic Auth, JWTs e mTLS. Credenciais (API key) são dados sensíveis — não devem ser logados nem enviados a telemetria (conforme `AuthAccount` do schema ACP).
3. **Configuração é escopo de processo, não persistida a disco** (conforme RFD `providers/*`), mas no contexto do ia-core o cadastro do agente persiste a configuração no banco para reutilização — diferente do modelo cliente transitório do ACP, justificando colunas na entidade `Agente`.
4. **Protocolo é opcional e evolutivo**: campos marcados `UNSTABLE` no schema v2; a implementação deve tratar valores desconhecidos com graça (open string) e permitir extensão via sufixo `_` para customizações.
5. **Não existe change pendente** sobre configuração ACP de agente no repositório; todas as changes anteriores estão em `archive/`.

## Gaps Identificados

- A entidade `Agente` e o `AgenteDTO` não possuem colunas/campos para `provider`, `apiType`, `baseUrl` e `apiKey` do ACP.
- Não há validação de negócio que vincule a obrigatoriedade da chave de API ao preenchimento de provider/baseUrl.
- Não há i18n para os novos campos nem view de cadastro exposta.
- Não há migration Flyway para as novas colunas da tabela `llm_AGENTE`.

## Recomendações para a Spec

- Adicionar ao `Agente` e `AgenteDTO`: `acpProvider` (String), `acpApiType` (String), `acpBaseUrl` (String, URI), `acpApiKey` (String, sensível). Manter `acpModel` e `acpSessionMode`.
- Regras de negócio: (RN1) chave de API obrigatória quando provider/baseUrl informados; (RN2) baseUrl deve ser URI válida; (RN3) provider e apiType informados juntos.
- Tratar `acpApiKey` como dado sensível (excluir de `toString`, não logar).
- Adicionar chaves i18n e campos no `AgenteFormView`.
- Migration Flyway `V__add_acp_fields_to_llm_agente.sql`.

## Referências Salvas

- `references/arxiv-2025-acp-interoperabilidade-250502279.md`
- `references/acp-spec-official.md`
