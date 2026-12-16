# Literature Review: Migração LlmConfig → LlmModuleProperties

## Resumo executivo

Esta change migra as propriedades de configuração do módulo LLM de `LlmConfig` (injeção via `@Value` + `@PostConstruct validar()`) para `LlmModuleProperties` (`@ConfigurationProperties(prefix = "ia-core.llm")`), move validações para `LlmConfigurationProvider` e exclui `LlmConfig`. O objetivo é alinhar o módulo LLM ao padrão `*ModuleProperties` + `ConfigurationProvider` adotado pelos demais módulos do ia-core.

## Fontes consultadas

### Código existente (repositório local)
- `ia-core-llm-service/src/main/java/com/ia/core/llm/service/config/LlmConfig.java` — classe atual com `@Value` e `@PostConstruct validar()`.
- `ia-core-llm-service/src/main/java/com/ia/core/llm/service/config/LlmModuleProperties.java` — `@ConfigurationProperties`, `@Deprecated`.
- `ia-core-llm-service/src/main/java/com/ia/core/llm/service/config/LlmConfigurationProvider.java` — `@Component` implements `ConfigurationProvider`.
- `ia-core-llm-service/src/main/java/com/ia/core/llm/service/config/LlmConfigConfiguration.java` — `@Configuration` registra ambos os beans.
- `ia-core-llm-service/src/main/java/com/ia/core/llm/service/chat/AcpCommunicator.java` — injeta `LlmConfig`.
- `ia-core-llm-service/src/main/java/com/ia/core/llm/service/acp/AcpClientImpl.java` — injeta `LlmConfig`.
- `ia-core-llm-service/src/main/java/com/ia/core/llm/service/agente/rules/AgenteTimeoutRetryAcpConfiguradoRule.java` — injeta `LlmConfig`.

### Padrões de referência no próprio projeto
- `CommunicationConfigurationProvider` / `SecurityConfigurationProvider` — padrão `*ModuleProperties` + `ConfigurationProvider` (referenciado em ADR-060).
- `LlmConfigurationProvider` já implementa `ConfigurationProvider` envolvendo `LlmModuleProperties`.

### ADRs aplicáveis
- **ADR-004**: ServiceConfig para injeção de dependências.
- **ADR-014**: Javadoc Standards.
- **ADR-018**: Business Rule Chain Pattern.
- **ADR-019**: Service Validator Pattern.
- **ADR-021**: Lombok para Boilerplate.
- **ADR-060**: Configuração Extensível Modular.

### OpenSpec specs existentes
- `openspec/specs/ia-core/llm/rn/RN001-SessaoChatAutomatica.md` — RN007 (Validação de configuração LLM, escopo `LlmConfig`), RN009 (Configuração centralizada, referência `LlmConfig`).

## Achados principais

1. **Duplicação de prefixo**: `LlmModuleProperties` e `LlmConfig` (antes) ambos capturavam propriedades do prefixo `ia-core.llm.*`, mas via mecanismos diferentes (`@ConfigurationProperties` vs `@Value`). Isso viola o princípio de fonte única de configuração.
2. **`LlmModuleProperties` está `@Deprecated`**: apesar de ser a classe correta pelo padrão `*ModuleProperties`, está marcada como obsoleta, enquanto `LlmConfig` (não-padrão) é a usada em produção.
3. **Validação fragmentada**: `LlmConfig.validar()` (`@PostConstruct`) valida `temperature`, `maxTokens`, `timeoutSeconds`, `retryAttempts`. `LlmConfigurationProvider.validar(ConfiguracaoSistemaDTO<?>)` valida chaves individuais da UI. As validações de propriedades do módulo devem ficar em `LlmConfigurationProvider`.
4. **Acoplamento direto**: `AcpCommunicator`, `AcpClientImpl` e `AgenteTimeoutRetryAcpConfiguradoRule` injetam `LlmConfig` diretamente, criando acoplamento a uma classe não-padrão.

## Gaps identificados

- Nenhum gap crítico. A migração é mecânica: mover campos, mover validação, atualizar importações.
- `RN007` e `RN009` nos specs OpenSpec referenciam `LlmConfig` e devem ser atualizados para referenciar `LlmModuleProperties` + `LlmConfigurationProvider`.

## Recomendações para a spec

1. Executar T-001 a T-008 em ordem, com T-008 (exclusão de `LlmConfig`) por último.
2. Manter `LlmModuleProperties` como a única classe `@ConfigurationProperties(prefix = "ia-core.llm")`.
3. `LlmConfigurationProvider` continua como o único ponto de acesso às propriedades via `getLlmModuleProperties()`.
4. Atualizar `RN007` e `RN009` nos specs OpenSpec após a implementação.
