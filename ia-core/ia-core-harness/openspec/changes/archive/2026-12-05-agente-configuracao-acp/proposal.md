# Proposal

## Why

Ao cadastrar um agente no módulo `ia-core-llm-*`, não existem campos de configuração do Agent Communication Protocol (ACP) — chave de API, provider, URL base, tipo de protocolo, etc. O `AgenteDTO` contempla apenas `acpModel` e `acpSessionMode` (parciais) e a entidade `Agente` não possui nenhum campo ACP. Com isso, não é possível cadastrar um agente com credenciais e endpoint ACP, impedindo a utilização do ACP no cadastro de um determinado agente.

## What Changes

- Adicionar campos de configuração ACP ao `Agente` (entidade JPA) e `AgenteDTO`: `acpProvider`, `acpApiType`, `acpBaseUrl`, `acpApiKey` (mantendo `acpModel` e `acpSessionMode` já existentes).
- Adicionar validações de Jakarta e regras de negócio (Business Rule Chain) para os campos ACP.
- Adicionar chaves de internacionalização (Translator/i18n) para os novos campos e mensagens de validação.
- Atualizar `AgenteFormView` para exposição dos campos ACP no cadastro/edição do agente.
- Adicionar migration Flyway para as novas colunas da tabela `llm_AGENTE`.
- Manter rastreabilidade CDU → RN → Test-Case → código.

## Capabilities

### New Capabilities
- `agente-configuracao-acp`: Cadastro de agente com campos de configuração ACP (provider, api type, base URL, chave de API).

### Modified Capabilities
- `agente-cadastro`: acrescimo de campos ACP ao formulário e modelo de agente.

## Impact

- Afeta `ia-core-llm-model`, `ia-core-llm-service-model`, `ia-core-llm-service`, `ia-core-llm-view` e recursos de i18n.
- Não quebra retrocompatibilidade: novos campos são opcionais; `acpModel` e `acpSessionMode` continuam disponíveis.
- Chave de API é tratada como dado sensível (não exposta em logs/toString).
