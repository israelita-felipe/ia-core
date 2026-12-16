# Especificação: Migração LlmConfig → LlmModuleProperties

## Requisitos funcionais

### RF-001 — LlmModuleProperties como fonte única de configuração LLM

`LlmModuleProperties` deve ser anotada com `@ConfigurationProperties(prefix = "ia-core.llm")` (já está) e deixar de ser `@Deprecated`. Deve expor todos os campos de configuração do módulo LLM, incluindo aqueles atualmente em `LlmConfig`:

| Campo | Tipo | Default | Validação | Origem |
|-------|------|---------|-----------|--------|
| enabled | boolean | true | — | LlmModuleProperties |
| temperature | Double | 0.7 | @Min(0), @Max(2) | LlmConfig |
| maxTokens | Integer | 2048 | @Positive | LlmConfig |
| mcpEndpoints | List<String> | vazio | — | LlmConfig |
| timeoutSeconds | Integer | 30 | @Positive | LlmConfig |
| retryAttempts | Integer | 3 | @Min(0) | LlmConfig |
| security.* | — | — | — | LlmModuleProperties |
| agent.* | — | — | — | LlmModuleProperties |
| ferramenta.* | — | — | — | LlmModuleProperties |
| audit.* | — | — | — | LlmModuleProperties |
| http.* | — | — | — | LlmModuleProperties |

### RF-002 — Validações em LlmConfigurationProvider

`LlmConfigurationProvider` deve conter a lógica de validação atualmente em `LlmConfig.validar()` (`@PostConstruct`):

- `temperature` deve estar entre 0 e 2
- `maxTokens` deve ser positivo
- `timeoutSeconds` deve ser positivo
- `retryAttempts` deve ser não negativo

A validação deve ser executada na inicialização do bean (ex.: `@PostConstruct` ou similar).

### RF-003 — Chamadores usam LlmConfigurationProvider

Todas as classes que atualmente injetam `LlmConfig` devem obter as propriedades via `LlmConfigurationProvider.getLlmModuleProperties()`:

- `AcpCommunicator`: `getTemperature()`, `getMaxTokens()`
- `AcpClientImpl`: `getTimeoutSeconds()`, `getRetryAttempts()`
- `AgenteTimeoutRetryAcpConfiguradoRule`: `getTimeoutSeconds()`, `getRetryAttempts()`

### RF-004 — Exclusão de LlmConfig

A classe `LlmConfig.java` deve ser excluída fisicamente do repositório após a migração completa.

### RF-005 — LlmConfigConfiguration atualizada

`LlmConfigConfiguration` deve registrar apenas `LlmConfigurationProvider` como bean. O bean `LlmConfig` deve ser removido.

## Requisitos não funcionais

- **ADR-014**: Javadoc completo em classes públicas modificadas.
- **ADR-015**: Não se aplica (não há novas entidades com ID).
- **ADR-021**: Lombok para boilerplate (getters/setters/construção).
- **ADR-12**: Cobertura de testes ≥ 85%.
- **ADR-018**: Business Rule Chain não se aplica diretamente (validação de configuração, não de negócio).
- **ADR-019**: Service Validator não se aplica diretamente.

## Rastreabilidade com OpenSpec specs existentes

- **RN007** (Validação de configuração LLM): escopo muda de `LlmConfig` para `LlmModuleProperties` + `LlmConfigurationProvider`.
- **RN009** (Configuração centralizada): referência muda de `LlmConfig` para `LlmModuleProperties`.
