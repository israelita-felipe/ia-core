# CDU-ACP-001 - Cadastro de Agente com Configuração ACP

## Metadados
- ID: CDU-ACP-001
- Nome: Cadastro de Agente com Configuração ACP
- Módulo: ia-core-llm (model, service, view)
- Change: 2026-12-05-agente-configuracao-acp
- Versão: 1.0
- Ator: Administrador de Agentes / Usuário com permissão de cadastro de agente

## Descrição

Permite cadastrar ou editar um agente informando, além dos dados existentes (identificador, título, descrição, instruções, modelo, etc.), os campos de configuração do Agent Communication Protocol (ACP): provider, tipo de protocolo (api type), URL base e chave de API. Os campos ACP são opcionais, permitindo compatibilidade com agentes já cadastrados sem ACP.

## Pré-condições
- O usuário possui permissão para cadastrar/editar agentes.
- O formulário de cadastro de agente está acessível.

## Pós-condições
- O agente é persistido com os campos ACP preenchidos (ou nulos, quando não informados).
- Regras de negócio ACP são validadas antes da persistência.
- Mensagem de sucesso é exibida ao usuário.

## Fluxo Principal (Given-When-Then)

**Given**: O usuário acessa o formulário de cadastro de agente.
**When**: O usuário preenche identificador, título, modelo e os campos ACP (provider, api type, base URL, chave de API) e submete o formulário.
**Then**: O sistema valida as regras de negócio (AGENTE_ACP_001, AGENTE_ACP_002, AGENTE_ACP_003), persiste o agente com os campos ACP e exibe mensagem de sucesso (`agente.message.created`).

## Fluxos Alternativos

### AF-001: Campos ACP não informados (agente sem ACP)
**Given**: O usuário preenche apenas os campos obrigatórios existentes (identificador, título).
**When**: Submete o formulário sem preencher os campos ACP.
**Then**: O agente é cadastrado sem configuração ACP (campos ACP nulos), compatível com agentes existentes.

### AF-002: Chave de API ausente com provider/baseUrl informados
**Given**: O usuário preenche `acpProvider` ou `acpBaseUrl` mas não preenche `acpApiKey`.
**When**: Submete o formulário.
**Then**: O sistema rejeita com erro de validação (regra AGENTE_ACP_001) e exibe mensagem `agente.validation.acp_api_key_required`.

### AF-003: Base URL inválida
**Given**: O usuário preenche `acpBaseUrl` com valor que não é URI válida.
**When**: Submete o formulário.
**Then**: O sistema rejeita com erro de validação (regra AGENTE_ACP_002) e exibe mensagem `agente.validation.acp_base_url_invalid`.

### AF-004: Provider informado sem apiType (ou vice-versa)
**Given**: O usuário preenche `acpProvider` sem `acpApiType` (ou o inverso).
**When**: Submete o formulário.
**Then**: O sistema rejeita com erro de validação (regra AGENTE_ACP_003) e exibe mensagem `agente.validation.acp_provider_and_api_type_together`.

## Regras de Negócio
- AGENTE_ACP_001: Chave de API obrigatória quando ACP configurado.
- AGENTE_ACP_002: Base URL válida quando informada.
- AGENTE_ACP_003: Provider e apiType informados juntos.

## Estrutura de Dados
- `AgenteDTO`: identificador, titulo, descricao, instrucoes, modelo, acpModel, acpSessionMode, acpProvider, acpApiType, acpBaseUrl, acpApiKey, ativo, moduloOrigem, temperature, maxTokens, ferramentas, skills.

## Contratos
- Requisição: `AgenteDTO` (via REST/ORM do serviço de agente).
- Resposta: `AgenteDTO` persistido ou erros de validação (`ValidationResult`).

## Requisitos Especiais
- `acpApiKey` é dado sensível: não logar, não expor em `toString` nem em telemetria.
- Suporte a protocolos ACP: openai, anthropic, azure, vertex, bedrock, other.

## Referências
- `spec.md`
- `literature-review.md`
- `references/acp-spec-official.md`
