# Spec - Configuração ACP no Cadastro de Agente

## Change
`2026-12-05-agente-configuracao-acp`

## Objetivo

Permitir o cadastro de um agente com campos de configuração do Agent Communication Protocol (ACP): chave de API, provider, tipo de protocolo e URL base, de modo que o agente possa ser utilizado com ACP.

## Escopo

Módulos afetados:
- `ia-core-llm-model` — entidade `Agente`
- `ia-core-llm-service-model` — DTO `AgenteDTO`, `AgenteTranslator`
- `ia-core-llm-service` — regras de negócio (Business Rule Chain), `AgenteValidator`
- `ia-core-llm-view` — `AgenteFormView` (cadastro/edição)
- Recursos i18n — `translations_llm_service_model_pt_BR.properties`
- Flyway — migration da tabela `llm_AGENTE`

## Requisitos Funcionais (RF)

- **RF-001**: O `Agente` e o `AgenteDTO` devem conter os campos ACP: `acpProvider`, `acpApiType`, `acpBaseUrl`, `acpApiKey` (além dos já existentes `acpModel` e `acpSessionMode`).
- **RF-002**: Os campos ACP são opcionais; um agente pode ser cadastrado sem configuração ACP (compatibilidade com agentes existentes).
- **RF-003**: Quando `acpProvider` ou `acpBaseUrl` for informado, a chave de API (`acpApiKey`) torna-se obrigatória.
- **RF-004**: `acpBaseUrl`, quando informado, deve ser uma URI válida.
- **RF-005**: `acpProvider` e `acpApiType` devem ser informados juntos (ou nenhum dos dois).
- **RF-006**: A chave de API (`acpApiKey`) é dado sensível: não deve aparecer em `toString`, logs ou telemetria.
- **RF-007**: O formulário de cadastro/edição (`AgenteFormView`) deve expor os novos campos ACP com labels i18n.
- **RF-008**: Migration Flyway deve adicionar as novas colunas à tabela `llm_AGENTE`.

## Regras de Negócio (RN)

| Código | Nome | Descrição | Severidade |
|--------|------|-----------|------------|
| AGENTE_ACP_001 | Chave de API obrigatória com ACP | Quando `acpProvider` ou `acpBaseUrl` informado, `acpApiKey` é obrigatório | ERROR |
| AGENTE_ACP_002 | Base URL válida | `acpBaseUrl`, quando informado, deve ser URI válida | ERROR |
| AGENTE_ACP_003 | Provider e ApiType juntos | `acpProvider` e `acpApiType` devem ser preenchidos conjuntamente | ERROR |

## Critérios de Aceite

- Cadastro de agente com campos ACP preenchidos é persistido com sucesso.
- Cadastro com provider/baseUrl sem chave de API é rejeitado (AGENTE_ACP_001).
- Cadastro com baseUrl inválido é rejeitado (AGENTE_ACP_002).
- Cadastro com provider sem apiType (ou vice-versa) é rejeitado (AGENTE_ACP_003).
- `acpApiKey` não aparece em `toString` nem em logs de validação.
- Migration Flyway aplica as colunas `acp_provider`, `acp_api_type`, `acp_base_url`, `acp_api_key` na tabela `llm_AGENTE`.
- Cobertura de testes ≥ 85% nos módulos afetados (ADR-012).

## Referências

- `literature-review.md`
- `references/arxiv-2025-acp-interoperabilidade-250502279.md`
- `references/acp-spec-official.md`
- ADR-003 (Translator), ADR-014 (Javadoc), ADR-015 (TSID), ADR-018 (Business Rule Chain), ADR-019 (Service Validator), ADR-020 (SuperBuilder), ADR-021 (Lombok), ADR-026 (HasVersion), ADR-040 (CAMPOS)

## Rastreabilidade

- CDU: `cdu/CDU-ACP-001-CadastroAgenteComConfiguracaoAcp/README.md`
- RN: `rn/LLM_ConfiguracaoAcpAgente/README.md`
- Test-Case: `test-cases/AgenteDTO-AcpConfiguracao.md`
