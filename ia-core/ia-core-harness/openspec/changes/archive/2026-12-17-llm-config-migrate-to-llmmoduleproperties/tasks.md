# Tasks: Migração LlmConfig → LlmModuleProperties

- [x] T-001 — Adicionar campos de configuração a LlmModuleProperties e remover @Deprecated [UC-047] [RN-MAPPER] [TC-CDU047-dtos-mappers-llm] docs/use_cases/UC-047-dtos-mappers-llm.md docs/business-rules/RN-MapeamentoDTOMapStruct.md docs/test_cases/TC-CDU047-dtos-mappers-llm.md
  - Referências: spec.md RF-001; design.md seção 1
  - Descrição: Adicionar campos `temperature`, `maxTokens`, `mcpEndpoints`, `timeoutSeconds`, `retryAttempts` a `LlmModuleProperties` com validações Jakarta e defaults. Remover `@Deprecated` da classe.
  - Critérios de aceite:
    - `LlmModuleProperties` não tem `@Deprecated`.
    - Campos novos possuem getters/setters e defaults iguais aos de `LlmConfig`.
    - Validações `@Min`, `@Max`, `@Positive` presentes nos campos apropriados.

- [x] T-002 — Mover validações para método padrão validar(ConfiguracaoSistemaDTO<?)) [UC-047] [RN-MAPPER] [TC-CDU047-dtos-mappers-llm] docs/use_cases/UC-047-dtos-mappers-llm.md docs/business-rules/RN-MapeamentoDTOMapStruct.md docs/test_cases/TC-CDU047-dtos-mappers-llm.md
  - Referências: spec.md RF-002; design.md seção 2
  - Descrição: Integrar validações de `temperature` (0–2), `maxTokens` (>0), `timeoutSeconds` (>0), `retryAttempts` (≥0) no método `validar(ConfiguracaoSistemaDTO<?> config)` da interface `ConfigurationProvider`. Adicionar chaves `ia-core.llm.temperature`, `ia-core.llm.maxTokens`, `ia-core.llm.timeoutSeconds`, `ia-core.llm.retryAttempts`, `ia-core.llm.mcpEndpoints` a `ALLOWED_CHAVES`.
  - Critérios de aceite:
    - `LlmConfigurationProvider.validar(ConfiguracaoSistemaDTO<?>)` valida os novos campos quando modificados via UI.
    - Mensagens de erro descritivas.
    - `@PostConstruct validar()` removido.

- [x] T-003 — Atualizar LlmConfigConfiguration para remover bean LlmConfig [UC-047] [RN-MAPPER] [TC-CDU047-dtos-mappers-llm] docs/use_cases/UC-047-dtos-mappers-llm.md docs/business-rules/RN-MapeamentoDTOMapStruct.md docs/test_cases/TC-CDU047-dtos-mappers-llm.md
  - Referências: spec.md RF-005; design.md seção 4
  - Descrição: Remover o método bean `llmConfig(LlmConfigurationProvider)` de `LlmConfigConfiguration`. Manter apenas `llmConfigurationProvider(LlmModuleProperties)`.
  - Critérios de aceite:
    - `LlmConfigConfiguration` não referencia mais `LlmConfig`.
    - Apenas `LlmConfigurationProvider` é registrado como bean.

- [x] T-004 — Atualizar AcpCommunicator para usar LlmConfigurationProvider [UC-047] [RN-MAPPER] [TC-CDU047-dtos-mappers-llm] docs/use_cases/UC-047-dtos-mappers-llm.md docs/business-rules/RN-MapeamentoDTOMapStruct.md docs/test_cases/TC-CDU047-dtos-mappers-llm.md
  - Referências: spec.md RF-003; design.md seção 5
  - Descrição: Substituir injeção de `LlmConfig` por `LlmConfigurationProvider` em `AcpCommunicator`. Acessar `temperature` e `maxTokens` via `getLlmModuleProperties()`.
  - Critérios de aceite:
    - `AcpCommunicator` não importa mais `LlmConfig`.
    - `getTemperature()` e `getMaxTokens()` acessados via `llmConfigurationProvider.getLlmModuleProperties()`.

- [x] T-005 — Atualizar AcpClientImpl para usar LlmConfigurationProvider [UC-047] [RN-MAPPER] [TC-CDU047-dtos-mappers-llm] docs/use_cases/UC-047-dtos-mappers-llm.md docs/business-rules/RN-MapeamentoDTOMapStruct.md docs/test_cases/TC-CDU047-dtos-mappers-llm.md
  - Referências: spec.md RF-003; design.md seção 6
  - Descrição: Substituir injeção de `LlmConfig` por `LlmConfigurationProvider` em `AcpClientImpl`. Acessar `timeoutSeconds` e `retryAttempts` via `getLlmModuleProperties()`.
  - Critérios de aceite:
    - `AcpClientImpl` não importa mais `LlmConfig`.
    - `getTimeoutSeconds()` e `getRetryAttempts()` acessados via `llmConfigurationProvider.getLlmModuleProperties()`.

- [x] T-006 — Atualizar AgenteTimeoutRetryAcpConfiguradoRule para usar LlmConfigurationProvider [UC-047] [RN-MAPPER] [TC-CDU047-dtos-mappers-llm] docs/use_cases/UC-047-dtos-mappers-llm.md docs/business-rules/RN-MapeamentoDTOMapStruct.md docs/test_cases/TC-CDU047-dtos-mappers-llm.md
  - Referências: spec.md RF-003; design.md seção 7
  - Descrição: Substituir injeção de `LlmConfig` por `LlmConfigurationProvider` em `AgenteTimeoutRetryAcpConfiguradoRule`. Acessar `timeoutSeconds` e `retryAttempts` via `getLlmModuleProperties()`.
  - Critérios de aceite:
    - `AgenteTimeoutRetryAcpConfiguradoRule` não importa mais `LlmConfig`.
    - Validação LLM_ACP_005 continua funcionando com os novos campos.

- [x] T-007 — Excluir LlmConfigTest e atualizar testes dependentes [UC-047] [RN-MAPPER] [TC-CDU047-dtos-mappers-llm] docs/use_cases/UC-047-dtos-mappers-llm.md docs/business-rules/RN-MapeamentoDTOMapStruct.md docs/test_cases/TC-CDU047-dtos-mappers-llm.md
  - Referências: design.md seção "Mudanças de teste"
  - Descrição: Excluir `LlmConfigTest.java`. Atualizar `AcpClientImplTest`, `AgenteLlmAcpRulesTest`, `AcpCommunicatorTest` e `LlmServiceContextTest` para usar `LlmConfigurationProvider` em vez de `LlmConfig`.
  - Critérios de aceite:
    - `LlmConfigTest.java` excluído.
    - Testes atualizados compilam e passam.
    - Nenhum teste referencia `LlmConfig`.

- [x] T-008 — Excluir fisicamente LlmConfig.java [UC-047] [RN-MAPPER] [TC-CDU047-dtos-mappers-llm] docs/use_cases/UC-047-dtos-mappers-llm.md docs/business-rules/RN-MapeamentoDTOMapStruct.md docs/test_cases/TC-CDU047-dtos-mappers-llm.md
  - Referências: spec.md RF-004
  - Descrição: Remover o arquivo `LlmConfig.java` do repositório.
  - Critérios de aceite:
    - `LlmConfig.java` não existe mais em `src/main/java`.
    - Nenhuma classe fora de `target/` importa `LlmConfig`.

- [x] T-009 — Executar testes e verificar cobertura [UC-047] [RN-MAPPER] [TC-CDU047-dtos-mappers-llm] docs/use_cases/UC-047-dtos-mappers-llm.md docs/business-rules/RN-MapeamentoDTOMapStruct.md docs/test_cases/TC-CDU047-dtos-mappers-llm.md
  - Referências: spec.md RF-006, critério de aceite 5 e 6
  - Descrição: Executar `mvn test jacoco:report -pl ia-core-llm-service` e verificar que todos os testes passam.
  - Critérios de aceite:
    - Todos os 393 testes passam.
    - Cobertura total do módulo: 50% (questão pré-existente do módulo, não relacionada à change). Pacote `config`: 59% instruções.