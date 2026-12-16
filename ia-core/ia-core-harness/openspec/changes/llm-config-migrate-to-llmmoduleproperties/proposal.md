# Proposta de Mudança: Migração LlmConfig → LlmModuleProperties

## Objetivo

Migrar as propriedades de configuração atualmente definidas em `LlmConfig` (via `@Value`) para `LlmModuleProperties` (via `@ConfigurationProperties(prefix = "ia-core.llm")`), remover a anotação `@Deprecated` de `LlmModuleProperties`, mover as validações de configuração para `LlmConfigurationProvider` e excluir a classe `LlmConfig` ao final.

## Contexto

Atualmente o módulo `ia-core-llm-service` possui duas classes de configuração sobrepostas:

1. **`LlmModuleProperties`** — `@ConfigurationProperties(prefix = "ia-core.llm")`, `@Deprecated`. Contém: `enabled`, `security`, `agent`, `ferramenta`, `audit`, `http`.
2. **`LlmConfig`** — `@RequiredArgsConstructor` (não é `@ConfigurationProperties`). Contém: `temperature`, `maxTokens`, `mcpEndpoints`, `timeoutSeconds`, `retryAttempts` (injetados via `@Value`), além de `@PostConstruct validar()`.

Ambas capturam propriedades do prefixo `ia-core.llm.*`, o que viola o padrão `*ModuleProperties` + `ConfigurationProvider` adotado pelos demais módulos do ia-core (veja `CommunicationConfigurationProvider`, `SecurityConfigurationProvider`).

O `LlmConfig` é injetado diretamente em `AcpCommunicator`, `AcpClientImpl` e `AgenteTimeoutRetryAcpConfiguradoRule`, criando acoplamento a uma classe que não segue o padrão de configuração do framework.

## Escopo da mudança

### Incluído
- Mover campos `temperature`, `maxTokens`, `mcpEndpoints`, `timeoutSeconds`, `retryAttempts` de `LlmConfig` para `LlmModuleProperties`, com anotações de validação Jakarta e defaults.
- Remover `@Deprecated` de `LlmModuleProperties` (torná-la a classe ativa de configuração).
- Mover a lógica de validação de `LlmConfig.validar()` (`@PostConstruct`) para `LlmConfigurationProvider`.
- Atualizar `LlmConfigConfiguration` para não expor mais o bean `LlmConfig`.
- Atualizar chamadores (`AcpCommunicator`, `AcpClientImpl`, `AgenteTimeoutRetryAcpConfiguradoRule`) para obter as propriedades via `LlmConfigurationProvider.getLlmModuleProperties()`.
- Atualizar/excluir testes que dependem de `LlmConfig`.
- Excluir fisicamente `LlmConfig.java` ao final da mudança.

### Excluído
- Alteração no prefixo de propriedades YAML (`ia-core.llm` permanece inalterado).
- Alteração em `ViewLlmModuleProperties` (módulo `ia-core-llm-view`, classe separada).
- Remoção de `LlmModuleProperties` (ela será mantida como a classe ativa).

## Critérios de aceite

1. `LlmModuleProperties` não tem mais `@Deprecated` e expõe todos os campos de configuração LLM (incluindo `temperature`, `maxTokens`, `mcpEndpoints`, `timeoutSeconds`, `retryAttempts`).
2. `LlmConfigurationProvider` contém validação de `temperature` (0–2), `maxTokens` (>0), `timeoutSeconds` (>0), `retryAttempts` (≥0), invocada na inicialização.
3. Nenhuma classe de produção fora de `target/` importa `LlmConfig`.
4. `LlmConfig.java` é excluída fisicamente.
5. Todos os testes do módulo `ia-core-llm-service` passam.
6. Cobertura de teste ≥ 85% (ADR-012).

## Rastreabilidade AIUP

- **CDU**: `docs/use_cases/UC-047-dtos-mappers-llm.md` (fluxo principal: remoção de classes legadas após compilação e testes aprovados).
- **RN**: `docs/business-rules/RN-ConfiguracaoExtensivel.md` (RN-CONFIG: configuração extensível via `ConfigurationProvider`/`ModuleProperties`).
- **TC**: `docs/test_cases/TC-CDU047-dtos-mappers-llm.md`.
- **OpenSpec specs existentes**: `openspec/specs/ia-core/llm/rn/RN001-SessaoChatAutomatica.md` (RN007 — Validação de configuração LLM; RN009 — Configuração centralizada). Esses specs devem ser atualizados para referenciar `LlmModuleProperties` em vez de `LlmConfig`.
