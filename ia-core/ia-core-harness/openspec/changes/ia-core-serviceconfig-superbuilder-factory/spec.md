# Spec: Refatoração de Configurações com SuperBuilder e Factories Spring

## Contexto

Change de refatoração interna (`skip_specs: true`). A especificação canônica está em:
- `docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md`
- `docs/business-rules/RN-CONFIG-BUILDER-001.md`
- `docs/test_cases/TC-CONFIG-BUILDER-001.md`

## Requisitos de Construção

### R-CONFIG-BUILDER-01 — SuperBuilder hierárquico

Todas as classes de configuração no escopo MUST usar `@SuperBuilder(toBuilder = true, buildMethodName = "create")` com campos finais e getters, sem `@RequiredArgsConstructor`, sem construtores telescópicos e sem construtores pass-through.

#### Scenario: Construção e derivação preservam a hierarquia
- **GIVEN** uma configuração concreta que estende a base canônica
- **WHEN** ela é construída por `builder()` e derivada por `toBuilder()`
- **THEN** campos da base e da subclasse são preservados e os getters expõem os mesmos valores

### R-CONFIG-BUILDER-02 — Hierarquia canônica top-level

As classes aninhadas duplicadas MUST ser removidas e todas as referências MUST usar as classes top-level canônicas, incluindo o novo `CrudSecuredBaseServiceConfig`.

#### Scenario: Ausência de duplicatas aninhadas
- **GIVEN** o código-fonte dos 11 módulos com fontes afetadas
- **WHEN** a hierarquia é inspecionada
- **THEN** não existem classes de configuração aninhadas duplicadas em `AbstractBaseService`, `CrudBaseService`, `AbstractSecuredBaseService` nem `CrudSecuredBaseService`

### R-CONFIG-BUILDER-03 — Validação na construção

O `build()` herdado dos builders-base MUST validar os campos obrigatórios antes de retornar a instância, preservando as mensagens do `Translator` da configuração segura. `eventPublisher` MUST permanecer opcional e `validators` MUST usar `@Builder.Default` com lista vazia.

#### Scenario: Campo obrigatório ausente
- **GIVEN** um builder sem `repository`, `mapper`, `translator`, `authorizationManager`, `logOperationService`, `useCase` ou `collectionClient` conforme a hierarquia
- **WHEN** `build()` é chamado
- **THEN** uma `IllegalStateException` é lançada antes da criação do serviço/manager, com a mensagem do `Translator` quando aplicável

### R-CONFIG-BUILDER-04 — Fábricas Spring por módulo

As 26 configurações antes `@Component` MUST ser produzidas por 8 fábricas `@Configuration(proxyBeanMethods = false)` com 26 métodos `@Bean` no total, sem `@Component` nas configurações, sem `AutoConfiguration.imports` e sem `spring.factories`.

#### Scenario: Descoberta por component scan
- **GIVEN** os 8 módulos com configurações antes anotadas com `@Component`
- **WHEN** o component scan dos pacotes base é executado
- **THEN** as 8 fábricas são descobertas e produzem os 26 beans esperados

### R-CONFIG-BUILDER-05 — Migração de chamadores e testes

`ManagerFactory`, `UserFormViewModelConfig`, testes afetados e o teste consumidor de `ia-core-rest` MUST usar builders/fixtures/Object Mother; os membros especiais existentes MUST ser preservados e as 54 classes `*ViewModelConfig`/`*PageViewModelConfig` MUST permanecer intocadas.

#### Scenario: Suítes sem regressão
- **GIVEN** os 11 módulos com fontes afetadas e os testes de `ia-core-rest`
- **WHEN** as suítes Maven são executadas
- **THEN** todos os testes passam sem regressão e sem novos `@Deprecated`
