# Proposal: Refatoração de Configurações com SuperBuilder e Factories Spring

## Why

Hoje as hierarquias `*ServiceConfig` e `*ManagerConfig` acumulam construtores telescópicos, construtores que apenas repassam todos os parâmetros para `super(...)`, `@RequiredArgsConstructor` e classes-base aninhadas duplicadas dentro dos serviços (`AbstractBaseService`, `CrudBaseService`, `AbstractSecuredBaseService` e `CrudSecuredBaseService`). Em 39 arquivos de configuração top-level, 26 são `@Component` e cada serviço/manager concreto repete a lista completa de dependências comuns em seu construtor; a validação de campos obrigatórios existe apenas em algumas bases e misturada à construção.

Esse desenho dificulta leitura, evolução e testes: uma nova dependência comum exige editar todos os construtores concretos, as classes aninhadas duplicadas geram importações divergentes (`CrudSecuredBaseService.CrudSecuredBaseServiceConfig` vs. `DefaultCrudSecuredBaseServiceConfig`), e a remoção de um parâmetro quebra testes e call sites de forma dispersa.

## What Changes

- **BREAKING (sem shims de compatibilidade)**: remover construtores telescópicos e pass-through, `@RequiredArgsConstructor`, `@Component` das 26 configurações e as classes de configuração aninhadas duplicadas em `AbstractBaseService`, `CrudBaseService`, `AbstractSecuredBaseService` e `CrudSecuredBaseService`; nenhuma `@Deprecated` será adicionada.
- Aplicar Lombok `@SuperBuilder(toBuilder = true, buildMethodName = "create")` em todas as configurações no escopo, com getters e campos finais, mantendo `eventPublisher` opcional e `validators` com `@Builder.Default` de lista vazia.
- Tornar canônica a hierarquia top-level:
  - `AbstractBaseServiceConfig` → `CrudBaseServiceConfig` → `DefaultCrudBaseServiceConfig`
  - `AbstractBaseServiceConfig` → `AbstractSecuredBaseServiceConfig` → novo `CrudSecuredBaseServiceConfig` top-level → `DefaultCrudSecuredBaseServiceConfig`
  - `AbstractBaseManagerConfig` → `DefaultBaseManagerConfig` → `DefaultSecuredViewBaseMangerConfig` e `DefaultCollectionManagerConfig`
- Garantir validação na construção via `build()` herdado dos builders-base, que delega ao `create()` gerado pelo Lombok e executa um hook `validate()` sobrescrito na hierarquia; preservar as mensagens do `Translator` para `security.service.authorization.manager.null` e `security.service.log.operation.null`.
- Criar 8 fábricas Spring `@Configuration(proxyBeanMethods = false)` distribuídas em 8 módulos, com dependências comuns injetadas no construtor da fábrica e 26 métodos `@Bean` no total; a descoberta continua por component scan existente, sem adicionar `AutoConfiguration.imports` nem `spring.factories`.
- Migrar os 2 pontos de construção em produção (`ManagerFactory.createCollectionManagerConfig` e `UserFormViewModelConfig`) para builders/método estático, preservar membros especiais (`getFlyway`, `TRIGGER_SUFIX`, `DEFAULT_JOB_GROUP`, `getRepository`, `getCollectionClient`, `createUserRoleClient`, `fromRoleManager`) e migrar os testes afetados para builders e fixtures/Object Mother por módulo.
- Atualizar os imports e Javadoc de consumidores em produção e testes, incluindo a referência ao tipo aninhado em `ia-core-rest`.

## Capabilities

Mudança interna de construção/injeção de dependências, sem novo comportamento funcional observável além da validação antecipada dos campos obrigatórios no build. Esta change é uma refatoração sem delta de spec (`skip_specs: true` em `.openspec.yaml`); a rastreabilidade canônica fica em UC-116, RN-CONFIG-BUILDER-001 e TC-CONFIG-BUILDER-001.

## Out of Scope

- As 54 classes `*ViewModelConfig` e `*PageViewModelConfig` permanecem sem alteração.
- Alteração do ADR-004 ou de qualquer outro ADR; eventual alinhamento documental depende de aprovação explícita do usuário.
- Novos módulos, novos contratos REST, alterações de esquema ou mudanças em repositórios/mappers.

## Impact

| Módulo | Configurações no escopo | Fábrica / beans | Outros impactos |
|--------|-------------------------|-----------------|-----------------|
| `ia-core-service` | 5 (bases + `DefaultCrudBaseServiceConfig`, `AttachmentServiceConfig`, `ConfiguracaoServiceConfig`) | — | Remoção das classes aninhadas em `AbstractBaseService`/`CrudBaseService`; 7 arquivos de teste |
| `ia-core-security-service` | 7 existentes + novo `CrudSecuredBaseServiceConfig` top-level | `SecurityServiceConfigFactory` (5 beans) | Remoção das aninhadas em `AbstractSecuredBaseService`/`CrudSecuredBaseService`; testes e contextos de integração |
| `ia-core-communication-service` | 4 | `CommunicationServiceConfigFactory` (4 beans) | 5 arquivos de teste |
| `ia-core-communication-view` | 4 | `CommunicationViewConfigFactory` (4 beans) | 1 arquivo de teste |
| `ia-core-flyway-service` | 1 (`FlywayExecutionServiceConfig<T,D>`) | `FlywayExecutionServiceConfigFactory` (1 bean tipado) | Teste de wiring genérico |
| `ia-core-flyway-view` | 1 (`FlywayExecutionManagerConfig`) | — | 1 arquivo de teste |
| `ia-core-quartz-service` | 1 (`SchedulerConfigServiceConfig`) | `QuartzServiceConfigFactory` (1 bean) | Constantes e `getRepository` preservados |
| `ia-core-quartz-view` | 2 | `QuartzViewConfigFactory` (2 beans) | 2 arquivos de teste |
| `ia-core-llm-view` | 5 | `LlmViewConfigFactory` (5 beans) | 1 arquivo de teste (6 chamadas `new`) |
| `ia-core-view` | 3 bases de manager | — | `ManagerFactory` migrado; testes de manager/collection |
| `ia-core-security-view` | 6 (base + `UserRoleManagerConfig` + 4 concretas) | `SecurityViewConfigFactory` (4 beans) | `UserFormViewModelConfig` migrado; 4 arquivos de teste |
| `ia-core-rest` | — | — | Apenas teste `LgpdMaskingRestTest` migrado do tipo aninhado para o canônico |
| `ia-core-harness` | — | — | Artefatos AIUP e tracking OpenSpec |
