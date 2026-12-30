# Design: Refatoração de Configurações com SuperBuilder e Factories Spring

## Visão Geral

A mudança ataca três problemas estruturais das configurações de serviço e manager:

1. **Construção verbosa**: construtores com até 15 parâmetros, construtores telescópicos (ex.: `CrudBaseServiceConfig` e `ConfiguracaoServiceConfig`) e subclasses que apenas repassam parâmetros a `super(...)` (`DefaultCrudBaseServiceConfig`, `DefaultCrudSecuredBaseServiceConfig`, `AttachmentServiceConfig`, `DefaultBaseManagerConfig`, `DefaultSecuredViewBaseMangerConfig`, `FlywayExecutionManagerConfig`).
2. **Duplicação de hierarquia**: bases top-level (`AbstractBaseServiceConfig`, `CrudBaseServiceConfig`, `AbstractSecuredBaseServiceConfig`) convivem com classes aninhadas equivalentes dentro dos serviços (`AbstractBaseService.AbstractBaseServiceConfig`, `CrudBaseService.CrudBaseServiceConfig`, `AbstractSecuredBaseService.AbstractSecuredBaseServiceConfig`, `CrudSecuredBaseService.CrudSecuredBaseServiceConfig`), e `DefaultCrudSecuredBaseServiceConfig` estende a versão aninhada.
3. **Injeção e descoberta acopladas**: 26 configurações são `@Component` e recebem todas as dependências via construtor, enquanto outras 13 top-level são construídas manualmente. Cada configuração concreta repete as dependências comuns de segurança/auditoria/i18n, mesmo quando um manager só precisa de `useCase` e um serviço CRUD simples só precisa de repositório, mapper, translator e validadores.

A solução escolhida é **`@SuperBuilder(toBuilder = true)` em toda a hierarquia + 8 fábricas Spring por módulo**, removendo o legado sem shims `@Deprecated`.

Fora de escopo: as 54 classes `*ViewModelConfig`/`*PageViewModelConfig`, alteração de ADRs e novos módulos/contratos externos.

## Inventário Baseline (2026-12-29)

- **Arquivos de configuração top-level no escopo**: 39 existentes + 1 novo top-level (`CrudSecuredBaseServiceConfig`) = 40 classes após a refatoração, em 11 módulos.
- **`@Component` a remover**: 26 configurações.
  - `ia-core-communication-service` (4): `ContatoMensagemServiceConfig`, `GrupoContatoServiceConfig`, `MensagemServiceConfig`, `ModeloMensagemServiceConfig`.
  - `ia-core-communication-view` (4): `ContatoMensagemManagerConfig`, `GrupoContatoManagerConfig`, `MensagemManagerConfig`, `ModeloMensagemManagerConfig`.
  - `ia-core-flyway-service` (1): `FlywayExecutionServiceConfig`.
  - `ia-core-llm-view` (5): `AgenteManagerConfig`, `ConstrucaoManagerConfig`, `DialogoManagerConfig`, `OntologiaManagerConfig`, `ValidacaoManagerConfig`.
  - `ia-core-quartz-service` (1): `SchedulerConfigServiceConfig`.
  - `ia-core-quartz-view` (2): `QuartzJobManagerConfig`, `QuartzManagerConfig`.
  - `ia-core-security-service` (5): `LgpdAuditServiceConfig`, `LogOperationServiceConfig`, `PrivilegeServiceConfig`, `RoleServiceConfig`, `UserServiceConfig`.
  - `ia-core-security-view` (4): `LogOperationManagerConfig`, `PrivilegeManagerConfig`, `RoleManagerConfig`, `UserManagerConfig`.
- **Configurações sem `@Component` (13)**: bases `AbstractBaseServiceConfig`, `CrudBaseServiceConfig`, `DefaultCrudBaseServiceConfig`, `AbstractSecuredBaseServiceConfig`, `DefaultCrudSecuredBaseServiceConfig`, `AbstractBaseManagerConfig`, `DefaultBaseManagerConfig`, `DefaultSecuredViewBaseMangerConfig`, `DefaultCollectionManagerConfig`; e concretas `AttachmentServiceConfig`, `ConfiguracaoServiceConfig`, `UserRoleManagerConfig`, `FlywayExecutionManagerConfig`.
- **Classes aninhadas duplicadas a remover (4)**: `AbstractBaseService.AbstractBaseServiceConfig`, `CrudBaseService.CrudBaseServiceConfig`, `AbstractSecuredBaseService.AbstractSecuredBaseServiceConfig`, `CrudSecuredBaseService.CrudSecuredBaseServiceConfig`.
- **Pontos de construção em produção (2)**: `ManagerFactory.createCollectionManagerConfig` e `UserFormViewModelConfig.getUserRoleManager`.
- **Testes**: 48 chamadas diretas `new *Config(` em 30 arquivos de teste nos 8 módulos com beans/4 módulos de config sem beans, além de referências a tipos aninhados em testes de `ia-core-security-service`, `ia-core-service` e `ia-core-rest` (`LgpdMaskingRestTest`, `LgpdReadAuditIntegrationTest`, `SecuredBaseServiceDefaultsTest`, `SecuredBaseServiceReadAuditTest`, `LgpdMaskedValueSaveTest`, `AbstractBaseServiceTest`, `CrudBaseServiceTest`, `CrudOperationsTest`).
- **Lombok/Java**: Lombok 1.18.48, Java 25.

## Decisão 1 — `@SuperBuilder` com validação no `build()`

### Mecanismo técnico

`@SuperBuilder` gera um construtor protegido `Foo(FooBuilder<?,?> b)` e um `build()` no builder. Declarar um construtor com a mesma assinatura ou um `build()` concreto no builder-base entra em conflito com o código gerado. Para validar obrigatoriamente durante a construção, sem abrir mão de `@SuperBuilder`:

1. Anotar toda a hierarquia com:
   ```java
   @Getter
   @SuperBuilder(toBuilder = true, buildMethodName = "create")
   ```
2. Na **raiz** de cada hierarquia (`AbstractBaseServiceConfig` e `AbstractBaseManagerConfig`), declarar o builder abstrato parcial que o Lombok completa (com os type parameters da classe + `C` e `B`, seguindo a convenção do `@SuperBuilder`) e publicar um `build()` próprio que chama o `create()` gerado e depois o hook `validate()`:
   ```java
   public abstract static class AbstractBaseServiceConfigBuilder<
       T extends Serializable, D extends DTO<?>,
       C extends AbstractBaseServiceConfig<T, D>,
       B extends AbstractBaseServiceConfigBuilder<T, D, C, B>> {
       public C build() {
           C instance = create();
           instance.validate();
           return instance;
       }
   }
   ```
3. O hook `protected void validate()` na raiz valida `repository`, `mapper` e `translator`; subclasses sobrescrevem chamando `super.validate()` e adicionando suas invariantes (`AbstractSecuredBaseServiceConfig` valida `authorizationManager` e `logOperationService`; `DefaultCollectionManagerConfig` valida `collectionClient`). Como `validate()` é chamado na instância construída, o polimorfismo garante a validação da subclasse mesmo quando o código de build pertence ao builder-base.
4. As subclasses usam apenas `@SuperBuilder(toBuilder = true, buildMethodName = "create")`; o builder gerado herda o `build()` que retorna o tipo concreto `C`, e `toBuilder().build()` também revalida.

Os testes de unidade devem cobrir `builder()`, `toBuilder()` e cada validação da hierarquia. Não haverá construtor público/se protegido adicional com a mesma assinatura do builder gerado.

### Validações preservadas

| Hierarquia | Campo obrigatório | Exceção | Mensagem |
|------------|-------------------|---------|----------|
| `AbstractBaseServiceConfig` | `repository`, `mapper`, `translator` | `IllegalStateException` | mensagem clara indicando campo/classe (mesmo contrato de `AbstractBaseService.validateConfiguration`, sem tradução existente) |
| `AbstractSecuredBaseServiceConfig` | `authorizationManager` | `IllegalStateException` | `translator.getTranslation("security.service.authorization.manager.null")` |
| `AbstractSecuredBaseServiceConfig` | `logOperationService` | `IllegalStateException` | `translator.getTranslation("security.service.log.operation.null")` |
| `AbstractBaseManagerConfig` | `useCase` | `IllegalStateException` | mensagem clara indicando `useCase` e a classe |
| `DefaultCollectionManagerConfig` | `collectionClient` | `IllegalStateException` | mensagem clara indicando `collectionClient` e a classe |

`eventPublisher` continua opcional (pode ser nulo). `validators` em `CrudBaseServiceConfig` e `CrudSecuredBaseServiceConfig` usa:
```java
@Builder.Default
@Getter
private final List<IServiceValidator<D>> validators = List.of();
```
de modo que `getValidators()` nunca seja nulo quando o builder não informa a lista. `ConfiguracaoServiceConfig.providers` continua recebido pelo builder, sem construtores telescópicos.

## Decisão 2 — Hierarquias canônicas top-level

### Serviços

```
AbstractBaseServiceConfig<T,D>                (ia-core-service)
├── CrudBaseServiceConfig<T,D>                (ia-core-service; validators default List.of())
│   ├── DefaultCrudBaseServiceConfig<T,D>     (ia-core-service)
│   ├── AttachmentServiceConfig<T,D>          (ia-core-service)
│   └── ConfiguracaoServiceConfig<T,D>        (ia-core-service; providers)
└── AbstractSecuredBaseServiceConfig<T,D>     (ia-core-security-service; validação Translator)
    └── CrudSecuredBaseServiceConfig<T,D>     (NOVO top-level em ia-core-security-service; validators default List.of())
        ├── DefaultCrudSecuredBaseServiceConfig<T,D>
        ├── ContatoMensagemServiceConfig        (extends DefaultCrudSecuredBaseServiceConfig)
        ├── GrupoContatoServiceConfig           (extends DefaultCrudSecuredBaseServiceConfig)
        ├── ModeloMensagemServiceConfig         (extends CrudSecuredBaseServiceConfig)
        ├── MensagemServiceConfig               (extends CrudSecuredBaseServiceConfig; EstrategiaEnvioFactory, repositories, ProcessadorVariaveis, ContatoMensagemMapper)
        ├── FlywayExecutionServiceConfig<T,D>   (extends CrudSecuredBaseServiceConfig; FlywayConfiguration, getFlyway())
        ├── SchedulerConfigServiceConfig        (extends CrudSecuredBaseServiceConfig; Scheduler, constantes, getRepository())
        ├── PrivilegeServiceConfig              (extends CrudSecuredBaseServiceConfig; UserPrivilegeMapper, ContextRegistry)
        ├── RoleServiceConfig                   (extends CrudSecuredBaseServiceConfig; UserRoleMapper)
        └── UserServiceConfig                   (extends CrudSecuredBaseServiceConfig; UserPasswordEncoder)
```

Em `ia-core-security-service`, `LgpdAuditServiceConfig` e `LogOperationServiceConfig` continuam estendendo `DefaultCrudBaseServiceConfig`.

**Remoções**: eliminar as classes aninhadas duplicadas de `AbstractBaseService`, `CrudBaseService`, `AbstractSecuredBaseService` e `CrudSecuredBaseService`, deixando os serviços referenciando apenas os tipos top-level e atualizando imports, `@link`/`@see` e Javadoc. `DefaultCrudBaseServiceConfig` passa a estender `CrudBaseServiceConfig` top-level; `DefaultCrudSecuredBaseServiceConfig` passa a estender `CrudSecuredBaseServiceConfig` top-level; `AttachmentServiceConfig` e `ConfiguracaoServiceConfig` passam a importar `com.ia.core.service.CrudBaseServiceConfig`.

### Managers

```
AbstractBaseManagerConfig<D>                    (ia-core-view; valida useCase no build)
└── DefaultBaseManagerConfig<T>                 (ia-core-view)
    ├── DefaultSecuredViewBaseMangerConfig<D>   (ia-core-security-view; authorizationManager)
    │   ├── ContatoMensagemManagerConfig
    │   ├── GrupoContatoManagerConfig
    │   ├── MensagemManagerConfig
    │   ├── ModeloMensagemManagerConfig
    │   ├── QuartzJobManagerConfig
    │   ├── QuartzManagerConfig
    │   ├── PrivilegeManagerConfig
    │   ├── RoleManagerConfig
    │   ├── UserManagerConfig               (passwordEncoder)
    │   └── FlywayExecutionManagerConfig<TModel,T> (ia-core-flyway-view; builder manual)
    ├── LogOperationManagerConfig              (ia-core-security-view; não-securado)
    ├── AgenteManagerConfig                    (ia-core-llm-view)
    ├── ConstrucaoManagerConfig                (ia-core-llm-view)
    ├── DialogoManagerConfig                   (ia-core-llm-view)
    ├── OntologiaManagerConfig                 (ia-core-llm-view)
    ├── ValidacaoManagerConfig                 (ia-core-llm-view)
    └── DefaultCollectionManagerConfig<D>      (ia-core-view; valida collectionClient; getCollectionClient())
        └── UserRoleManagerConfig              (ia-core-security-view; createUserRoleClient + fromRoleManager)
```

### Contratos preservados

- `FlywayExecutionServiceConfig<T extends FlywayExecution, D extends FlywayExecutionDTO<T>>`: `getFlyway()` continua chamando `flywayConfiguration.refresh()` e retornando `new Flyway(flywayConfiguration)`.
- `SchedulerConfigServiceConfig`: mantém `TRIGGER_SUFIX = "Trigger"`, `DEFAULT_JOB_GROUP = "FiCifModificationGroup"` e `getRepository()` retornando `SchedulerConfigRepositoryPort`.
- `DefaultCollectionManagerConfig`: mantém `getCollectionClient()`; `ManagerFactory.createCollectionManagerConfig` monta o builder preenchendo `useCase` e `collectionClient` com a mesma instância de `DefaultCollectionBaseClient`.
- `UserRoleManagerConfig`: mantém `createUserRoleClient(RoleManager)` e adiciona `public static UserRoleManagerConfig fromRoleManager(RoleManager)` que usa o builder com o cliente como `useCase` e `collectionClient`; `UserFormViewModelConfig` passa a usar `new UserRoleManager(UserRoleManagerConfig.fromRoleManager(roleService))` (ou `builder()` equivalente).
- Nenhum método ou classe `@Deprecated` é adicionado; construtores antigos são removidos sem shims.

## Decisão 3 — 8 fábricas Spring e 26 beans

Todas as fábricas são `@Configuration(proxyBeanMethods = false)`, ficam em pacotes `com.ia.core...` já cobertos pelo component scan dos módulos e injetam dependências comuns no construtor (campos `final`). Cada método `@Bean` recebe apenas dependências específicas e monta o objeto via `builder()` preenchendo os campos da base e da subclasse. Nenhum arquivo `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` ou `spring.factories` é criado/alterado.

| Módulo | Fábrica proposta | Beans | Dependências comuns no construtor | Dependências específicas por `@Bean` |
|--------|------------------|-------|-----------------------------------|--------------------------------------|
| `ia-core-communication-service` | `com.ia.core.communication.service.config.CommunicationServiceConfigFactory` | 4 | `Translator`, `CoreAuthorizationManager`, `LogOperationService`, `AuditHandlerChain`, `ContextBuilder`, `ApplicationEventPublisher`, `SearchRequestMapper` | repositório/mapper específicos + `List<IServiceValidator<D>>`; extras de `MensagemServiceConfig` (`EstrategiaEnvioFactory`, `GrupoContatoRepositoryPort`, `ContatoMensagemRepositoryPort`, `ModeloMensagemRepositoryPort`, `ProcessadorVariaveis`, `ContatoMensagemMapper`) e de `ModeloMensagemServiceConfig` (`MensagemService`, `ContatoMensagemRepository`, `ProcessadorVariaveis`, `ContatoMensagemMapper`) |
| `ia-core-security-service` | `com.ia.core.security.service.config.SecurityServiceConfigFactory` | 5 | `Translator`, `CoreAuthorizationManager`, `LogOperationService`, `AuditHandlerChain`, `ContextBuilder`, `ApplicationEventPublisher`, `SearchRequestMapper` | repositório/mapper específicos + `List<IServiceValidator<D>>`; extras de `PrivilegeServiceConfig` (`UserPrivilegeMapper`, `ContextRegistry`), `RoleServiceConfig` (`UserRoleMapper`) e `UserServiceConfig` (`UserPasswordEncoder`) |
| `ia-core-flyway-service` | `com.ia.core.flyway.service.flywayexecution.FlywayExecutionServiceConfigFactory` | 1 | `Translator`, `CoreAuthorizationManager`, `LogOperationService`, `AuditHandlerChain`, `ContextBuilder`, `ApplicationEventPublisher`, `SearchRequestMapper` | `@Bean` tipado `FlywayExecutionServiceConfig<FlywayExecution, FlywayExecutionDTO<FlywayExecution>>` com `BaseEntityRepository<FlywayExecution>`, `FlywayExecutionMapper<FlywayExecution, FlywayExecutionDTO<FlywayExecution>>`, `List<IServiceValidator<FlywayExecutionDTO<FlywayExecution>>>`, `FlywayConfiguration` |
| `ia-core-quartz-service` | `com.ia.core.quartz.service.config.QuartzServiceConfigFactory` | 1 | `Translator`, `CoreAuthorizationManager`, `LogOperationService`, `AuditHandlerChain`, `ContextBuilder`, `ApplicationEventPublisher`, `SearchRequestMapper` | `SchedulerConfigRepositoryPort`, `Mapper<SchedulerConfig, SchedulerConfigDTO>`, `List<IServiceValidator<SchedulerConfigDTO>>`, `Scheduler` |
| `ia-core-communication-view` | `com.ia.core.communication.view.config.CommunicationViewConfigFactory` | 4 | `CoreSecurityAuthorizationManager` | `ContatoMensagemUseCase`, `GrupoContatoUseCase`, `MensagemUseCase`, `ModeloMensagemUseCase` |
| `ia-core-llm-view` | `com.ia.core.llm.view.config.LlmViewConfigFactory` | 5 | — (sem dependências comuns) | `AgenteUseCase`, `ConstrucaoUseCase`, `DialogoUseCase`, `OntologiaUseCase`, `ValidacaoUseCase` |
| `ia-core-quartz-view` | `com.ia.core.quartz.view.config.QuartzViewConfigFactory` | 2 | `CoreSecurityAuthorizationManager` | `QuartzJobUseCase`, `SchedulerUseCase` |
| `ia-core-security-view` | `com.ia.core.security.view.config.SecurityViewConfigFactory` | 4 | `CoreSecurityAuthorizationManager` | `LogOperationUseCase`; `PrivilegeUseCase`; `RoleUseCase`; `UserUseCase` + `UserPasswordEncoder` (somente `UserManagerConfig`) |

Nomes dos `@Bean`: o nome do tipo com inicial minúscula (ex.: `contatoMensagemServiceConfig`, `userManagerConfig`). Os 26 métodos `@Bean` cobrem exatamente os 26 tipos antes `@Component`; as 13 configurações sem `@Component` não ganham bean e continuam construídas por builder.

### Verificação de descoberta

- Testes de fábrica por módulo instanciam a fábrica com mocks (ou usam `ApplicationContextRunner`/`AnnotationConfigApplicationContext`) e verificam que cada método `@Bean` retorna o tipo concreto com os campos preenchidos e com as validações do builder ativas.
- Um teste de descoberta por módulo varre os pacotes base (ou inspeciona as classes das fábricas) para confirmar `@Configuration(proxyBeanMethods = false)` e a contagem de métodos `@Bean`; um teste/auditoria transversal confirma que nenhuma das 26 configurações possui `@Component` e que não existem recursos `AutoConfiguration.imports`/`spring.factories` adicionados para essas configurações.
- Contextos Spring existentes de `ia-core-security-service` e `ia-core-security-view` continuam subindo com os beans das fábricas substituindo os componentes removidos.

## Decisão 4 — Migração de testes e fixtures

Cada módulo afetado ganha fixtures/Object Mother em `src/test/java` (ex.: `ServiceConfigTestFixtures`, `SecurityServiceConfigTestFixtures`, `CommunicationServiceConfigTestFixtures`, `CommunicationViewConfigTestFixtures`, `FlywayConfigTestFixtures`, `LlmViewConfigTestFixtures`, `QuartzConfigTestFixtures`, `SecurityViewConfigTestFixtures`), com métodos estáticos que criam mocks e configs via builder. Regras:

- Testes existentes que chamam `new *Config(...)` migram para `builder()`/fixture; nenhum teste é enfraquecido ou deletado para acomodar a refatoração.
- `AbstractBaseServiceTest`, `CrudBaseServiceTest`, `CrudOperationsTest` e testes de integração da trilha de segurança (`AuditChainRollbackIntegrationTest`, `LgpdReadAuditIntegrationTest`, `LgpdMaskedValueSaveTest`, `SecuredBaseServiceDefaultsTest`, `SecuredBaseServiceReadAuditTest`, `LgpdMaskingRestTest` de `ia-core-rest`) atualizam imports/tipos aninhados para os top-level canônicos e builders.
- Testes de validação preservam as asserções das chaves `security.service.authorization.manager.null` e `security.service.log.operation.null` com `Translator` mockado.
- Adicionam-se testes explícitos para `toBuilder()`, default de `validators` (`List.of()`), `eventPublisher` nulo permitido, `useCase`/`collectionClient` obrigatórios, `UserRoleManagerConfig.fromRoleManager`, `SchedulerConfigServiceConfig` (constantes e `getRepository`), `FlywayExecutionServiceConfig.getFlyway()` e `DefaultCollectionManagerConfig.getCollectionClient()`.

## Decisão 5 — Ordem de implementação e gates

1. Base de serviço (`ia-core-service`) e base segura (`ia-core-security-service`), incluindo novo `CrudSecuredBaseServiceConfig` top-level e remoção das aninhadas.
2. Configurações concretas de serviço (`communication-service`, `flyway-service`, `quartz-service`) sem `@Component`.
3. Hierarquia de managers (`ia-core-view`, `ia-core-security-view`, `ia-core-flyway-view`) e concretas de manager.
4. 8 fábricas Spring (26 beans) e auditoria de `@Component`/recursos de auto-configuração.
5. Pontos de construção em produção (`ManagerFactory`, `UserFormViewModelConfig`).
6. Fixtures e migração de testes por módulo, incluindo `ia-core-rest`, e testes de fábrica/descoberta.
7. Suítes Maven dos 11 módulos com fontes afetadas + `ia-core-rest`, auditoria de escopo (54 ViewModelConfig intocadas, zero `@Deprecated` novo, zero construtores telescópicos/pass-through) e registro de evidências.

## Riscos e Mitigações

| Risco | Mitigação |
|-------|-----------|
| Lombok `@SuperBuilder` não gerar `build()` herdado corretamente em builders genéricos | Validar cedo com compilação dos módulos-base; os builders-base declaram o hook `validate()` e os testes cobrem `builder()`/`toBuilder()` em hierarquias genéricas |
| Conflito de nomes/visibilidade do builder parcial com o Lombok 1.18.48 | Seguir a convenção de nome `*Builder` e type parameters da classe + `C, B`; compilar módulos-base antes de propagar às concretas |
| Beans duplicados ou ausentes após remover `@Component` | Criar as 8 fábricas antes de rodar contextos; teste de descoberta confirma 26 beans e ausência de `@Component` nas 26 configs |
| Perda de validação/ mensagens do `Translator` | Mover validação para `validate()` sobrescrito mantendo as chaves exatas e testes de mensagem |
| `FlywayExecutionServiceConfig` genérico perder tipo do bean | `@Bean` explicitamente tipado com `<FlywayExecution, FlywayExecutionDTO<FlywayExecution>>` e teste de wiring/injeção |
| `UserRoleManagerConfig` perder comportamento `useCase == collectionClient` | Método `fromRoleManager` e `ManagerFactory` preenchem ambos com o mesmo cliente; testes verificam `getCollectionClient()` e `getUseCase()` |
| Dependências circulares nas fábricas de comunicação (ex.: `ModeloMensagemServiceConfig` depende de `MensagemService`) | Injeção em parâmetro do método `@Bean` (não no construtor da fábrica), preservando o grafo existente de beans `@Service` |
| Testes de contexto que dependem de beans `@Component` | Atualizar contextos de teste para importar/scanning das fábricas e rodar suítes completas dos módulos afetados |

## Referências

- UC-116, RN-CONFIG-BUILDER-001 e TC-CONFIG-BUILDER-001 em `docs/use_cases/`, `docs/business-rules/` e `docs/test_cases/`.
- ADR-004 (ServiceConfig para injeção de dependências), ADR-014 (Javadoc), ADR-101 (ManagerConfig/ViewModel) — nenhum ADR será editado nesta change.
- Código-base inventariado em `ia-core-service`, `ia-core-security-service`, `ia-core-security-view`, `ia-core-communication-service`, `ia-core-communication-view`, `ia-core-flyway-service`, `ia-core-flyway-view`, `ia-core-quartz-service`, `ia-core-quartz-view`, `ia-core-llm-view`, `ia-core-view` e teste `ia-core-rest`.
- Blast radius: classificado por `scripts/blast_radius.py` e registrado em `state.json.change_tracking.ia-core-serviceconfig-superbuilder-factory.blast_radius_gates`; por conter referências a ADR e mudança de contrato de construção em configurações de segurança, a classificação esperada é `HARD` e exige aprovação explícita antes da implementação/arquivamento.
