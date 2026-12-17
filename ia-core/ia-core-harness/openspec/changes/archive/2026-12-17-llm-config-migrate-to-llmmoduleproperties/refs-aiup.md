# Referências AIUP: Migração LlmConfig → LlmModuleProperties

Este documento vincula a change OpenSpec aos artefatos canônicos AIUP em `docs/`. A change OpenSpec apenas referencia; não duplica nem move as fontes de verdade.

## CDU (Casos de Uso)

| Artefato | Caminho | Relevância |
|----------|---------|------------|
| UC-047 — DTOs e Mappers LLM | `docs/use_cases/UC-047-dtos-mappers-llm.md` | Fluxo principal menciona verificação de equivalência com classes unificadas incluindo `LlmConfig` e remoção de classes legadas após compilação e testes aprovados. |

## RN (Regras de Negócio)

| Artefato | Caminho | Relevância |
|----------|---------|------------|
| RN-ConfiguracaoExtensivel | `docs/business-rules/RN-ConfiguracaoExtensivel.md` | RN-CONFIG: configuração extensível via `ConfigurationProvider`/`ModuleProperties`. Define que provedores de configuração devem ser implementados por domínio e que configuração por módulo (`moduleproperties`) deve ser suportada. |

## TC (Casos de Teste)

| Artefato | Caminho | Relevância |
|----------|---------|------------|
| TC-CDU047 — DTOs e Mappers LLM | `docs/test_cases/TC-CDU047-dtos-mappers-llm.md` | Casos de teste vinculados a UC-047 e RN-MAPPER. |

## OpenSpec specs relacionadas (não canônicos AIUP)

| Artefato | Caminho | Relevância |
|----------|---------|------------|
| RN007 — Validação de configuração LLM | `openspec/specs/ia-core/llm/rn/RN001-SessaoChatAutomatica.md` | Escopo atual `LlmConfig`; deve ser atualizado para `LlmModuleProperties` + `LlmConfigurationProvider`. |
| RN009 — Configuração centralizada | `openspec/specs/ia-core/llm/rn/RN001-SessaoChatAutomatica.md` | Referência atual `LlmConfig`; deve ser atualizada para `LlmModuleProperties`. |

## Rastreabilidade bidirecional

- Change OpenSpec → `openspec/changes/llm-config-migrate-to-llmmoduleproperties/`
- Tasks OpenSpec → `tasks.md` (T-001 a T-009)
- Código → `ia-core-llm-service/src/main/java/com/ia/core/llm/service/config/`
- Testes → `ia-core-llm-service/src/test/java/com/ia/core/llm/service/`
