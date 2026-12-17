# Design: Migração LlmConfig → LlmModuleProperties

## Visão geral da arquitetura

A mudança segue o padrão `*ModuleProperties` + `ConfigurationProvider` já adotado pelos demais módulos do ia-core (veja `CommunicationConfigurationProvider` / `SecurityConfigurationProvider`). `LlmModuleProperties` se torna a classe ativa de propriedades (`@ConfigurationProperties`), e `LlmConfigurationProvider` continua como o provedor que a envolve e implementa `ConfigurationProvider`.

## Mudanças por classe

### 1. LlmModuleProperties (ativa, deixa de ser @Deprecated)

**Pacote:** `com.ia.core.llm.service.config`

**Campos novos (migração de LlmConfig):**

```java
@Min(value = 0, message = "A temperatura deve estar entre 0 e 2")
@Max(value = 2, message = "A temperatura deve estar entre 0 e 2")
private Double temperature = 0.7;

@Positive(message = "O maxTokens deve ser um valor positivo")
private Integer maxTokens = 2048;

private List<String> mcpEndpoints = new ArrayList<>();

@Positive(message = "O timeoutSeconds deve ser um valor positivo")
private Integer timeoutSeconds = 30;

@Min(value = 0, message = "O retryAttempts deve ser um valor não negativo")
private Integer retryAttempts = 3;
```

**Mudanças:**
- Remover `@Deprecated` da classe.
- Adicionar imports de validação Jakarta (`jakarta.validation.constraints.*`).
- Adicionar getters/setters para os novos campos (Lombok ou manual).

### 2. LlmConfigurationProvider (validações movidas para cá)

**Pacote:** `com.ia.core.llm.service.config`

**Método de validação na inicialização:**

Adicionar método anotado com `@PostConstruct` (ou similar) que valide:
- `temperature` entre 0 e 2
- `maxTokens` > 0
- `timeoutSeconds` > 0
- `retryAttempts` >= 0

Lançar `IllegalArgumentException` com mensagem descritiva em caso de falha.

**Não alterar:** o método `validar(ConfiguracaoSistemaDTO<?>)` existente (interface `ConfigurationProvider`) continua inalterado, pois valida chaves individuais da UI, não as propriedades do módulo.

### 3. LlmConfig (EXCLUIR)

**Ação:** excluir fisicamente o arquivo `LlmConfig.java`.

**Motivo:** suas responsabilidades (captura de propriedades via `@Value` e validação) são absorvidas por `LlmModuleProperties` + `LlmConfigurationProvider`.

### 4. LlmConfigConfiguration (atualizar)

**Pacote:** `com.ia.core.llm.service.config`

**Mudanças:**
- Remover o método bean `llmConfig(LlmConfigurationProvider provider)`.
- Manter apenas o bean `llmConfigurationProvider(LlmModuleProperties properties)`.
- Atualizar Javadoc para não referenciar `LlmConfig`.

### 5. AcpCommunicator (atualizar)

**Pacote:** `com.ia.core.llm.service.chat`

**Mudanças:**
- Substituir campo `private final LlmConfig llmConfig` por `private final LlmConfigurationProvider llmConfigurationProvider`.
- Substituir `llmConfig.getTemperature()` por `llmConfigurationProvider.getLlmModuleProperties().getTemperature()`.
- Substituir `llmConfig.getMaxTokens()` por `llmConfigurationProvider.getLlmModuleProperties().getMaxTokens()`.
- Atualizar imports e Javadoc.

### 6. AcpClientImpl (atualizar)

**Pacote:** `com.ia.core.llm.service.acp`

**Mudanças:**
- Substituir campo `private final LlmConfig llmConfig` por `private final LlmConfigurationProvider llmConfigurationProvider`.
- Substituir `llmConfig.getTimeoutSeconds()` por `llmConfigurationProvider.getLlmModuleProperties().getTimeoutSeconds()`.
- Substituir `llmConfig.getRetryAttempts()` por `llmConfigurationProvider.getLlmModuleProperties().getRetryAttempts()`.
- Atualizar imports e Javadoc.

### 7. AgenteTimeoutRetryAcpConfiguradoRule (atualizar)

**Pacote:** `com.ia.core.llm.service.agente.rules`

**Mudanças:**
- Substituir campo `private final LlmConfig llmConfig` por `private final LlmConfigurationProvider llmConfigurationProvider`.
- Substituir `llmConfig.getTimeoutSeconds()` por `llmConfigurationProvider.getLlmModuleProperties().getTimeoutSeconds()`.
- Substituir `llmConfig.getRetryAttempts()` por `llmConfigurationProvider.getLlmModuleProperties().getRetryAttempts()`.
- Atualizar imports e Javadoc.

## Mudanças de teste

### Excluir
- `LlmConfigTest.java` — testa a classe que será excluída.

### Atualizar
- `AcpClientImplTest.java` — substituir criação de `LlmConfig` por `LlmConfigurationProvider` (mockado) com `getLlmModuleProperties()`.
- `AgenteLlmAcpRulesTest.java` — substituir criação de `LlmConfig` por `LlmConfigurationProvider`.
- `AcpCommunicatorTest.java` — substituir `@Mock LlmConfig` por `@Mock LlmConfigurationProvider`.
- `LlmServiceContextTest.java` — remover `@Autowired LlmConfig llmConfig` e ajustar contexto.

## Diagramas (textuais)

### Antes

```
ia-core.llm.* properties
    │
    ├─► LlmModuleProperties (@ConfigurationProperties, @Deprecated)
    │       └─► LlmConfigurationProvider (@Component, implements ConfigurationProvider)
    │
    └─► LlmConfig (@Value injection, @PostConstruct validar())
            ├─► AcpCommunicator
            ├─► AcpClientImpl
            └─► AgenteTimeoutRetryAcpConfiguradoRule
```

### Depois

```
ia-core.llm.* properties
    │
    └─► LlmModuleProperties (@ConfigurationProperties, ativo)
            └─► LlmConfigurationProvider (@Component, implements ConfigurationProvider, @PostConstruct validar())
                    ├─► AcpCommunicator (via getLlmModuleProperties())
                    ├─► AcpClientImpl (via getLlmModuleProperties())
                    └─► AgenteTimeoutRetryAcpConfiguradoRule (via getLlmModuleProperties())
```

## Rastreabilidade com OpenSpec specs existentes

- **RN007** (Validação de configuração LLM): escopo atualizado de `LlmConfig` para `LlmModuleProperties` + `LlmConfigurationProvider`.
- **RN009** (Configuração centralizada): referência atualizada de `LlmConfig` para `LlmModuleProperties`.

## Critérios de aceite (repetidos do spec.md)

1. `LlmModuleProperties` sem `@Deprecated`, com todos os campos de configuração LLM.
2. `LlmConfigurationProvider` com validação de `temperature`, `maxTokens`, `timeoutSeconds`, `retryAttempts` na inicialização.
3. Nenhuma classe de produção importa `LlmConfig`.
4. `LlmConfig.java` excluída fisicamente.
5. Todos os testes do módulo `ia-core-llm-service` passam.
6. Cobertura ≥ 85% (ADR-012).
