# Tasks: Refatoração de Configurações com SuperBuilder e Factories Spring

Tasks atômicas com hierarquia de dependências para implementar UC-116, RN-CONFIG-BUILDER-001 e TC-CONFIG-BUILDER-001. Nenhum código foi alterado nesta fase de planejamento: todas as tasks estão pendentes e a implementação só deve começar após a aprovação do blast radius (`HARD`) e do usuário.

## Fase 0 — Pré-requisitos e baseline

- [ ] T-001 Confirmar que UC-116, RN-CONFIG-BUILDER-001 e TC-CONFIG-BUILDER-001 estão aprovados e coerentes com o plano, e verificar/registrar em `state.json.change_tracking.ia-core-serviceconfig-superbuilder-factory.blast_radius_gates` a classificação determinística de `scripts/blast_radius.py` com aprovação explícita do usuário antes de implementar (classificação esperada `HARD` por referências a ADR/segurança e mudança dos construtores) [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: nenhuma
  - Critério de conclusão: AIUP aprovado, classificação registrada com `approval.approved=true` antes da primeira alteração de código; sem aprovação, implementação bloqueada.
- [ ] T-002 Registrar baseline verificável (39 configurações top-level existentes, 26 `@Component`, 4 classes aninhadas duplicadas, 8 módulos com beans, 13 configurações sem `@Component`, 2 pontos de construção em produção e chamadas `new *Config` nos testes) e confirmar que as 54 classes `*ViewModelConfig`/`*PageViewModelConfig` ficam fora do escopo [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-001
  - Critério de conclusão: Baseline anexado à evidência da task; lista de arquivos fora de escopo preservada intacta.

## Fase 1 — Hierarquia canônica de serviços (`ia-core-service`)

- [ ] T-010 Refatorar `ia-core-service/src/main/java/com/ia/core/service/AbstractBaseServiceConfig.java` para `@Getter` + `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, remover `@RequiredArgsConstructor` e o construtor, declarar o builder abstrato parcial `AbstractBaseServiceConfigBuilder` com `public C build()` chamando `create()` e `instance.validate()`, e implementar `protected void validate()` exigindo `repository`, `mapper` e `translator` não nulos com `IllegalStateException`; manter `eventPublisher` opcional [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-002
  - Critério de conclusão: Classe compila sem construtor público; `builder().build()` e `toBuilder().build()` validam; campos continuam finais com getters.
- [ ] T-011 Refatorar `CrudBaseServiceConfig` para estender `AbstractBaseServiceConfig` com `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, substituir `validators` por `@Builder.Default` `List.of()`, remover os dois construtores telescópicos e manter os getters [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-010
  - Critério de conclusão: Classe sem construtores próprios; `validators` não nulo quando omitido no builder; `toBuilder()` preserva os campos da base.
- [ ] T-012 Refatorar `DefaultCrudBaseServiceConfig` para estender o `CrudBaseServiceConfig` top-level canônico com `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, remover o construtor pass-through e atualizar Javadoc [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-011
  - Critério de conclusão: Classe sem construtor; compila herdando `build()`/`validate()` do builder-base; Javadoc sem referência a `CrudBaseService.CrudBaseServiceConfig`.
- [ ] T-013 Refatorar `AttachmentServiceConfig` para estender o `CrudBaseServiceConfig` top-level com `@SuperBuilder(toBuilder = true, buildMethodName = "create")` e remover o construtor pass-through [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-011
  - Critério de conclusão: Classe sem construtor; assinatura genérica `<T extends Attachment, D extends AttachmentDTO<T>>` preservada.
- [ ] T-014 Refatorar `ConfiguracaoServiceConfig` para estender o `CrudBaseServiceConfig` top-level com `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, remover os dois construtores telescópicos e expor `providers` pelo builder e getter [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-011
  - Critério de conclusão: Classe sem construtores; `providers`, `validators` e `eventPublisher` preenchidos pelo builder; validação da base herdada.
- [ ] T-015 Remover as classes aninhadas `AbstractBaseService.AbstractBaseServiceConfig` e `CrudBaseService.CrudBaseServiceConfig`, atualizar `AbstractBaseService`/`CrudBaseService` e demais fontes de `ia-core-service` para usar as classes top-level canônicas, corrigindo imports e Javadoc `@link`/`@see` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-011, T-012, T-013, T-014
  - Critério de conclusão: Nenhuma referência a classes aninhadas em `src/main/java` de `ia-core-service`; serviços continuam recebendo as configurações top-level.
- [ ] T-016 Executar gate de compilação do módulo base `ia-core-service` (`mvn -q -pl ia-core-service -am -DskipTests compile`) e confirmar que as bases e configurações concretas do módulo compilam com o builder herdado [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-015
  - Critério de conclusão: Compilação de `ia-core-service` verde; nenhum erro de Lombok/construtor duplicado.

**Gate T-016:** compilação/testes/validação exigidos acima devem estar verdes antes de avançar para as tasks dependentes.

## Fase 2 — Hierarquia segura e serviços (`ia-core-security-service`)

- [ ] T-020 Refatorar `AbstractSecuredBaseServiceConfig` para `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, remover o construtor, sobrescrever `protected void validate()` chamando `super.validate()` e validando `authorizationManager` e `logOperationService` com `IllegalStateException` usando as chaves exatas `security.service.authorization.manager.null` e `security.service.log.operation.null` do `Translator` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-010
  - Critério de conclusão: Build sem `authorizationManager`/`logOperationService` lança `IllegalStateException` com o texto retornado por `Translator.getTranslation(...)`; campos finais com getters.
- [ ] T-021 Criar a classe top-level canônica `ia-core-security-service/src/main/java/com/ia/core/security/service/CrudSecuredBaseServiceConfig.java` estendendo `AbstractSecuredBaseServiceConfig` com `@Getter` + `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, validators com `@Builder.Default` `List.of()` e sem construtores telescópicos [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-020
  - Critério de conclusão: Classe top-level existe no pacote `com.ia.core.security.service`, compila e herda validação da base segura; `getValidators()` não nulo por padrão.
- [ ] T-022 Refatorar `DefaultCrudSecuredBaseServiceConfig` para estender o novo `CrudSecuredBaseServiceConfig` top-level com `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, remover o construtor completo e atualizar imports/Javadoc [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-021
  - Critério de conclusão: Sem construtor; herda validação segura e default de validators; Javadoc sem referência à classe aninhada.
- [ ] T-023 Refatorar `LgpdAuditServiceConfig` e `LogOperationServiceConfig` para `@SuperBuilder(toBuilder = true, buildMethodName = "create")` estendendo `DefaultCrudBaseServiceConfig`, removendo os construtores pass-through e removendo `@Component` de ambas [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-012
  - Critério de conclusão: Ambas compilam via builder, sem construtores e sem `@Component`; campos/getters preservados.
- [ ] T-024 Refatorar `PrivilegeServiceConfig`, `RoleServiceConfig` e `UserServiceConfig` para `@SuperBuilder(toBuilder = true, buildMethodName = "create")` estendendo o `CrudSecuredBaseServiceConfig` top-level, removendo construtores e `@Component`, preservando `userPrivilegeMapper`/`contextRegistry`, `userRoleMapper` e `passwordEncoder` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-021
  - Critério de conclusão: As três configurações usam o tipo top-level, compilam sem construtores/`@Component` e mantêm campos extras com getters.
- [ ] T-025 Remover as classes aninhadas `AbstractSecuredBaseService.AbstractSecuredBaseServiceConfig` e `CrudSecuredBaseService.CrudSecuredBaseServiceConfig`, atualizando `AbstractSecuredBaseService`, `CrudSecuredBaseService` e todos os imports/tipos/Javadoc de `ia-core-security-service` para as classes top-level canônicas [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-021, T-022, T-023, T-024
  - Critério de conclusão: Nenhuma referência a config aninhada em `src/main/java` de `ia-core-security-service`; serviços usam `AbstractSecuredBaseServiceConfig` e `CrudSecuredBaseServiceConfig` top-level.
- [ ] T-026 Auditar imports e Javadoc de todas as classes de configuração e serviços de `ia-core-security-service` para garantir o uso exclusivo de `AbstractBaseServiceConfig`, `CrudBaseServiceConfig`, `AbstractSecuredBaseServiceConfig`, `CrudSecuredBaseServiceConfig`, `DefaultCrudBaseServiceConfig` e `DefaultCrudSecuredBaseServiceConfig` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-025
  - Critério de conclusão: Auditoria sem ocorrências de tipos aninhados ou imports obsoletos no módulo.
- [ ] T-027 Executar gate de compilação de `ia-core-security-service` (`mvn -q -pl ia-core-security-service -am -DskipTests compile`) confirmando a criação da classe top-level e a validação via builder-base [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-026
  - Critério de conclusão: Compilação verde; sem erro de tipo/construtor duplicado.

**Gate T-027:** compilação/testes/validação exigidos acima devem estar verdes antes de avançar para as tasks dependentes.

## Fase 3 — Configurações concretas de serviço e hierarquia de managers

- [ ] T-030 Refatorar as 4 configurações de serviço de `ia-core-communication-service` (`ContatoMensagemServiceConfig`, `GrupoContatoServiceConfig`, `MensagemServiceConfig`, `ModeloMensagemServiceConfig`) para `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, estender as bases canônicas (`DefaultCrudSecuredBaseServiceConfig`/`CrudSecuredBaseServiceConfig` top-level), remover construtores e `@Component`, preservando todos os campos extras com getters [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-021
  - Critério de conclusão: 4 classes compilam via builder sem construtores/`@Component`; campos extras de `MensagemServiceConfig` e `ModeloMensagemServiceConfig` preservados.
- [ ] T-031 Refatorar `FlywayExecutionServiceConfig<T,D>` para `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, estender o `CrudSecuredBaseServiceConfig` top-level, remover o construtor e `@Component`, preservando `flywayConfiguration`, o getter e `getFlyway()` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-021
  - Critério de conclusão: Classe genérica compila via builder; `getFlyway()` mantém `refresh()` + `new Flyway(flywayConfiguration)`; sem `@Component`.
- [ ] T-032 Refatorar `SchedulerConfigServiceConfig` para `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, estender o `CrudSecuredBaseServiceConfig` top-level, remover o construtor e `@Component`, preservando `quartzScheduler`, `TRIGGER_SUFIX`, `DEFAULT_JOB_GROUP` e `getRepository()` com cast para `SchedulerConfigRepositoryPort` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-021
  - Critério de conclusão: Classe compila via builder sem construtor/`@Component`; constantes, campo e `getRepository()` preservados.
- [ ] T-033 Refatorar `AbstractBaseManagerConfig` e `DefaultBaseManagerConfig` (`ia-core-view`) para `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, remover `@RequiredArgsConstructor` e o construtor pass-through, declarar o builder parcial na raiz com `build()` -> `create()` -> `validate()` e validar `useCase` não nulo em `validate()` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-002
  - Critério de conclusão: Ambas compilam sem construtores; build sem `useCase` lança `IllegalStateException`; `DefaultBaseManagerConfig` herda o builder da raiz.
- [ ] T-034 Refatorar `DefaultCollectionManagerConfig` para `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, remover o construtor, preservar `collectionClient` e `getCollectionClient()`, e sobrescrever `validate()` chamando `super.validate()` e exigindo `collectionClient` não nulo [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-033
  - Critério de conclusão: Build com `useCase`/`collectionClient` preenchidos funciona; ausência de `collectionClient` ou `useCase` lança `IllegalStateException`; `getCollectionClient()` preservado.
- [ ] T-035 Refatorar `DefaultSecuredViewBaseMangerConfig` para `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, estender `DefaultBaseManagerConfig`, remover o construtor e preservar `authorizationManager` com getter [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-033
  - Critério de conclusão: Classe compila via builder sem construtor; `getUseCase()` e `getAuthorizationManager()` retornam os valores preenchidos.
- [ ] T-036 Refatorar `UserRoleManagerConfig` para `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, remover o construtor, preservar `createUserRoleClient(RoleManager)` e adicionar `public static UserRoleManagerConfig fromRoleManager(RoleManager)` que monta o builder preenchendo `useCase` e `collectionClient` com o mesmo `DefaultCollectionBaseClient` retornado por `createUserRoleClient` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-034
  - Critério de conclusão: `fromRoleManager` retorna config com `getUseCase() == getCollectionClient()` e mesmos dados do `RoleManager`; `createUserRoleClient` preservado.
- [ ] T-037 Refatorar `FlywayExecutionManagerConfig<TModel,T>` para `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, estender `DefaultSecuredViewBaseMangerConfig` e remover o construtor [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-035
  - Critério de conclusão: Classe genérica compila via builder sem construtor; tipos `<TModel extends FlywayExecution, T extends FlywayExecutionDTO<TModel>>` preservados.
- [ ] T-038 Executar gate de compilação principal dos módulos de configuração (`mvn -q -pl ia-core-service,ia-core-security-service,ia-core-security-view,ia-core-communication-service,ia-core-communication-view,ia-core-flyway-service,ia-core-flyway-view,ia-core-quartz-service,ia-core-quartz-view,ia-core-llm-view,ia-core-view -am -DskipTests compile`) [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-016, T-027, T-030, T-031, T-032, T-033, T-034, T-035, T-036, T-037
  - Critério de conclusão: Compilação principal verde nos 11 módulos; nenhum tipo aninhado pendente.

**Gate T-038:** compilação/testes/validação exigidos acima devem estar verdes antes de avançar para as tasks dependentes.

## Fase 4 — Managers concretos (`view`)

- [ ] T-040 Refatorar as 4 configurações de manager de `ia-core-communication-view` (`ContatoMensagemManagerConfig`, `GrupoContatoManagerConfig`, `MensagemManagerConfig`, `ModeloMensagemManagerConfig`) para `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, remover construtores e `@Component` e estender `DefaultSecuredViewBaseMangerConfig` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-035
  - Critério de conclusão: 4 classes compilam via builder sem construtores/`@Component`; `useCase` e `authorizationManager` preenchidos pelo builder.
- [ ] T-041 Refatorar as 5 configurações de manager de `ia-core-llm-view` (`AgenteManagerConfig`, `ConstrucaoManagerConfig`, `DialogoManagerConfig`, `OntologiaManagerConfig`, `ValidacaoManagerConfig`) para `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, remover construtores e `@Component` e estender `DefaultBaseManagerConfig` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-033
  - Critério de conclusão: 5 classes compilam via builder sem construtores/`@Component`; validação de `useCase` herdada.
- [ ] T-042 Refatorar as 2 configurações de manager de `ia-core-quartz-view` (`QuartzJobManagerConfig`, `QuartzManagerConfig`) para `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, remover construtores e `@Component` e estender `DefaultSecuredViewBaseMangerConfig` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-035
  - Critério de conclusão: 2 classes compilam via builder sem construtores/`@Component`; `useCase`/`authorizationManager` preenchidos pelo builder.
- [ ] T-043 Refatorar as 4 configurações de manager de `ia-core-security-view` (`LogOperationManagerConfig`, `PrivilegeManagerConfig`, `RoleManagerConfig`, `UserManagerConfig`) para `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, remover construtores e `@Component`, preservando `passwordEncoder` em `UserManagerConfig` e a base `DefaultBaseManagerConfig` em `LogOperationManagerConfig` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-035
  - Critério de conclusão: 4 classes compilam via builder sem construtores/`@Component`; `UserManagerConfig.getPasswordEncoder()` preservado.

## Fase 5 — 8 fábricas Spring e auditoria de descoberta (26 beans)

- [ ] T-050 Criar `CommunicationServiceConfigFactory` (`@Configuration(proxyBeanMethods = false)`) em `ia-core-communication-service` injetando `Translator`, `CoreAuthorizationManager`, `LogOperationService`, `AuditHandlerChain`, `ContextBuilder`, `ApplicationEventPublisher` e `SearchRequestMapper` no construtor, com 4 métodos `@Bean` (`contatoMensagemServiceConfig`, `grupoContatoServiceConfig`, `mensagemServiceConfig`, `modeloMensagemServiceConfig`) que recebem repositórios/mappers/validadores e dependências extras do domínio e usam os builders [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-030
  - Critério de conclusão: Factory descoberta por component scan; 4 beans do tipo concreto construídos via builder com todos os campos preenchidos; sem `AutoConfiguration.imports`/`spring.factories`.
- [ ] T-051 Criar `SecurityServiceConfigFactory` (`@Configuration(proxyBeanMethods = false)`) em `ia-core-security-service` injetando as 7 dependências comuns (`Translator`, `CoreAuthorizationManager`, `LogOperationService`, `AuditHandlerChain`, `ContextBuilder`, `ApplicationEventPublisher`, `SearchRequestMapper`) no construtor, com 5 métodos `@Bean` para `LgpdAuditServiceConfig`, `LogOperationServiceConfig`, `PrivilegeServiceConfig`, `RoleServiceConfig` e `UserServiceConfig` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-023, T-024, T-025
  - Critério de conclusão: 5 beans construídos via builder, com validadores e extras (`UserPrivilegeMapper`, `ContextRegistry`, `UserRoleMapper`, `UserPasswordEncoder`) corretos; descoberta por component scan.
- [ ] T-052 Criar `FlywayExecutionServiceConfigFactory` (`@Configuration(proxyBeanMethods = false)`) em `ia-core-flyway-service` com dependências comuns no construtor e 1 método `@Bean` explicitamente tipado `FlywayExecutionServiceConfig<FlywayExecution, FlywayExecutionDTO<FlywayExecution>>` recebendo `BaseEntityRepository<FlywayExecution>`, `FlywayExecutionMapper<FlywayExecution, FlywayExecutionDTO<FlywayExecution>>`, `List<IServiceValidator<FlywayExecutionDTO<FlywayExecution>>>` e `FlywayConfiguration` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-031
  - Critério de conclusão: Bean tipado registrado e injetável em `FlywayExecutionService`; `getFlyway()` funcional; sem `AutoConfiguration.imports`/`spring.factories`.
- [ ] T-053 Criar `QuartzServiceConfigFactory` (`@Configuration(proxyBeanMethods = false)`) em `ia-core-quartz-service` com dependências comuns no construtor e 1 método `@Bean` `schedulerConfigServiceConfig` recebendo `SchedulerConfigRepositoryPort`, `Mapper<SchedulerConfig, SchedulerConfigDTO>`, `List<IServiceValidator<SchedulerConfigDTO>>` e `Scheduler` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-032
  - Critério de conclusão: Bean único registrado via builder; constantes e `getRepository()` operacionais; sem `@Component` no config.
- [ ] T-054 Criar `CommunicationViewConfigFactory` (`@Configuration(proxyBeanMethods = false)`) em `ia-core-communication-view` injetando `CoreSecurityAuthorizationManager` no construtor e declarando 4 métodos `@Bean` para os managers de contato/mensagem/grupo/modelo usando os builders [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-040
  - Critério de conclusão: 4 beans construídos via builder com o `authorizationManager` comum; descoberta por component scan.
- [ ] T-055 Criar `LlmViewConfigFactory` (`@Configuration(proxyBeanMethods = false)`) em `ia-core-llm-view` sem dependências comuns, declarando 5 métodos `@Bean` para `AgenteManagerConfig`, `ConstrucaoManagerConfig`, `DialogoManagerConfig`, `OntologiaManagerConfig` e `ValidacaoManagerConfig`, cada um recebendo seu `useCase` e usando o builder [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-041
  - Critério de conclusão: 5 beans construídos via builder; nenhum `@Component` restante nos managers.
- [ ] T-056 Criar `QuartzViewConfigFactory` (`@Configuration(proxyBeanMethods = false)`) em `ia-core-quartz-view` injetando `CoreSecurityAuthorizationManager` no construtor e declarando 2 métodos `@Bean` para `QuartzJobManagerConfig` e `QuartzManagerConfig` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-042
  - Critério de conclusão: 2 beans construídos via builder com `useCase` e `authorizationManager`.
- [ ] T-057 Criar `SecurityViewConfigFactory` (`@Configuration(proxyBeanMethods = false)`) em `ia-core-security-view` injetando `CoreSecurityAuthorizationManager` no construtor e declarando 4 métodos `@Bean` para `LogOperationManagerConfig`, `PrivilegeManagerConfig`, `RoleManagerConfig` e `UserManagerConfig`, com `UserPasswordEncoder` apenas no método do manager de usuário [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-043
  - Critério de conclusão: 4 beans construídos via builder com dependências corretas; `UserManagerConfig` com `passwordEncoder`.
- [ ] T-058 Auditar a remoção completa de `@Component` das 26 configurações migradas, confirmar as 8 fábricas `@Configuration(proxyBeanMethods = false)` com exatamente 26 métodos `@Bean` e verificar que nenhum `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` ou `spring.factories` foi adicionado para registrar as configurações [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-050, T-051, T-052, T-053, T-054, T-055, T-056, T-057
  - Critério de conclusão: 0 ocorrências de `@Component` nas 26 classes; 8 fábricas e 26 `@Bean`; nenhum novo arquivo de auto-configuração.
- [ ] T-059 Executar gate de compilação principal dos 11 módulos com fontes afetadas incluindo as 8 fábricas (`mvn -q -pl ia-core-service,ia-core-security-service,ia-core-security-view,ia-core-communication-service,ia-core-communication-view,ia-core-flyway-service,ia-core-flyway-view,ia-core-quartz-service,ia-core-quartz-view,ia-core-llm-view,ia-core-view -am -DskipTests compile`) [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-058
  - Critério de conclusão: Compilação principal verde nos 11 módulos com as fábricas e configurações sem `@Component`.

**Gate T-059:** compilação/testes/validação exigidos acima devem estar verdes antes de avançar para as tasks dependentes.

## Fase 6 — Pontos de construção em produção

- [ ] T-060 Migrar `ManagerFactory.createCollectionManagerConfig` (`ia-core-view`) para obter o `DefaultCollectionBaseClient` uma vez e montar `DefaultCollectionManagerConfig.<T>builder().useCase(client).collectionClient(client).build()`, preservando `createCollectionBaseClient` e `createManagerFromCollection` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-034
  - Critério de conclusão: `createCollectionManagerConfig` sem `new DefaultCollectionManagerConfig(...)`; `getUseCase()==getCollectionClient()`; builder invoca validação.
- [ ] T-061 Migrar `UserFormViewModelConfig.getUserRoleManager` (`ia-core-security-view`) para usar `UserRoleManagerConfig.fromRoleManager(roleService)` (ou builder equivalente) e remover qualquer chamada ao construtor antigo [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-036
  - Critério de conclusão: `getUserRoleManager()` retorna `UserRoleManager` com config derivada via `fromRoleManager`; sem `new UserRoleManagerConfig(...)`.
- [ ] T-062 Auditar todo `src/main/java` dos 11 módulos confirmando ausência de chamadas `new *ServiceConfig`/`new *ManagerConfig`/`new *MangerConfig` e de imports de classes aninhadas, atualizando Javadoc/imports restantes (incluindo `FlywayExecutionManagerConfig`) [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-059, T-060, T-061
  - Critério de conclusão: Nenhum call site de produção usa construtores antigos; apenas builders/métodos estáticos/fábricas restam.

## Fase 7 — Fixtures, testes e descoberta

- [ ] T-070 Criar `ServiceConfigTestFixtures` em `ia-core-service/src/test/java` com mocks e builders para as bases/CRUD/anexo/configuração, migrar os testes do módulo (`ComponentAccessorTest`, `ConfigurationValidatorTest`, `ServiceConfigsTest`, `AttachmentServiceConfigTest`, `AttachmentServiceOperationsTest`, `AttachmentServiceTest`, `AbstractConfiguracaoServiceTest`, `AbstractBaseServiceTest`, `CrudBaseServiceTest`, `CrudOperationsTest`) para builders/fixtures/tipos top-level e adicionar testes de validação de `repository`/`mapper`/`translator`, default de `validators` e `eventPublisher` opcional [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-062
  - Critério de conclusão: Nenhum `new *Config(`, incluindo tipos aninhados, nos testes de `ia-core-service`; novos testes de builder/validação passam.
- [ ] T-071 Criar `SecurityServiceConfigTestFixtures` em `ia-core-security-service/src/test/java`, migrar os testes afetados (`SecuredBaseServiceDefaultsTest`, `AuditChainRollbackIntegrationTest`, `LgpdAuditServiceReadTest`, `LgpdAuditServiceTest`, `LgpdReadAuditIntegrationTest`, `LogOperationMaskingTest`, `LogOperationServiceTest`, `RoleServiceCoverageTest`, `UserServicePasswordTest`, `LgpdMaskedValueSaveTest`, `SecuredBaseServiceReadAuditTest`, `SecurityComponentAccessorTest`, `SecurityConfigurationValidatorTest`) para builders/tipos top-level e adicionar teste da `SecurityServiceConfigFactory` (5 beans) e das mensagens `Translator` de configuração segura [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-062
  - Critério de conclusão: Nenhum `new *Config(`/tipo aninhado nos testes do módulo; testes de validação segura/contexto e de fábrica passam.
- [ ] T-072 Criar `CommunicationServiceConfigTestFixtures` em `ia-core-communication-service/src/test/java`, migrar `ContatoMensagemServiceTest`, `GrupoContatoServiceTest`, `MensagemServiceConfigTest`, `MensagemServiceEnvioTest` e `ModeloMensagemServiceTest` para builders/fixtures e adicionar teste da `CommunicationServiceConfigFactory` (4 beans) [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-062
  - Critério de conclusão: Nenhum `new *Config(` nos testes de comunicação-service; teste de fábrica cobre os 4 beans e campos extras.
- [ ] T-073 Criar `CommunicationViewConfigTestFixtures` em `ia-core-communication-view/src/test/java`, migrar `CommunicationManagersAndComponentsTest` para builders/fixtures e adicionar teste da `CommunicationViewConfigFactory` (4 beans) e da validação de `useCase` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-062
  - Critério de conclusão: Teste de comunicação-view sem `new *Config(`; 4 beans e validação de `useCase` cobertos.
- [ ] T-074 Adicionar teste da `FlywayExecutionServiceConfigFactory` em `ia-core-flyway-service/src/test/java` cobrindo o bean tipado `FlywayExecutionServiceConfig<FlywayExecution, FlywayExecutionDTO<FlywayExecution>>`, a injeção em `FlywayExecutionService` e `getFlyway()`, sem construir configuração por construtor [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-062
  - Critério de conclusão: Teste de fábrica/wiring genérico passa; nenhum `new FlywayExecutionServiceConfig(`.
- [ ] T-075 Migrar `FlywayExecutionManagerTest` (`ia-core-flyway-view`) para construir `FlywayExecutionManagerConfig` via builder e adicionar mutantes de `toBuilder()`/validação de `useCase` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-062
  - Critério de conclusão: Teste de flyway-view sem `new FlywayExecutionManagerConfig(`; builder validado.
- [ ] T-076 Criar `LlmViewConfigTestFixtures` em `ia-core-llm-view/src/test/java`, migrar `LlmViewManagersTest` (6 chamadas) para builders/fixtures e adicionar teste da `LlmViewConfigFactory` (5 beans) [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-062
  - Critério de conclusão: Nenhum `new *ManagerConfig(` em llm-view; teste de fábrica cobre os 5 beans.
- [ ] T-077 Adicionar teste da `QuartzServiceConfigFactory` em `ia-core-quartz-service/src/test/java` cobrindo o bean único, a validação do builder e os membros especiais `TRIGGER_SUFIX`, `DEFAULT_JOB_GROUP` e `getRepository()` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-062
  - Critério de conclusão: Teste de fábrica e membros especiais passa; nenhum `new SchedulerConfigServiceConfig(`.
- [ ] T-078 Migrar `QuartzJobManagerTest` e `QuartzManagerTest` (`ia-core-quartz-view`) para builders/fixtures e adicionar teste da `QuartzViewConfigFactory` (2 beans) [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-062
  - Critério de conclusão: Testes de quartz-view sem `new *ManagerConfig(`; fábrica cobre os 2 beans.
- [ ] T-079 Criar `SecurityViewConfigTestFixtures` em `ia-core-security-view/src/test/java`, migrar `DefaultSecuredViewBaseManagerTest`, `PrivilegePageViewTest`, `RolePageViewTest` e `UserPageViewTest` para builders/fixtures, adicionar teste de `UserRoleManagerConfig.fromRoleManager` e teste da `SecurityViewConfigFactory` (4 beans, incluindo `passwordEncoder` no `UserManagerConfig`) [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-062
  - Critério de conclusão: Testes de security-view sem `new *Config(`; `fromRoleManager` e os 4 beans cobertos; contextos existentes sobem.
- [ ] T-080 Migrar `ia-core-rest/src/test/java/com/ia/core/rest/lgpd/masking/LgpdMaskingRestTest.java` do tipo aninhado `CrudSecuredBaseService.CrudSecuredBaseServiceConfig` para o tipo top-level `CrudSecuredBaseServiceConfig` e construção via builder/fixture [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-025, T-062
  - Critério de conclusão: Teste de `ia-core-rest` compila sem import/tipo aninhado e passa.
- [ ] T-081 Consolidar/verificar testes de descoberta e fábrica por módulo para confirmar 8 `@Configuration(proxyBeanMethods = false)`, 26 métodos `@Bean`, 26 tipos esperados, nenhuma das 26 configurações com `@Component` e nenhum `AutoConfiguration.imports`/`spring.factories` adicionado [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-070, T-071, T-072, T-073, T-074, T-075, T-076, T-077, T-078, T-079, T-080
  - Critério de conclusão: Testes de descoberta/descoberta por módulo passam e comprovam 8 fábricas/26 beans/sem auto-configuração.

## Fase 8 — Validação final e governança

- [ ] T-090 Executar as suítes Maven dos 11 módulos com fontes afetadas e dos testes de `ia-core-rest` (`mvn test -pl ia-core-service,ia-core-security-service,ia-core-communication-service,ia-core-communication-view,ia-core-flyway-service,ia-core-flyway-view,ia-core-quartz-service,ia-core-quartz-view,ia-core-llm-view,ia-core-view,ia-core-security-view,ia-core-rest -am`) e registrar o resultado [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-081
  - Critério de conclusão: Suítes verdes nos 12 módulos, sem regressão; resultado registrado com evidência.

**Gate T-090:** compilação/testes/validação exigidos acima devem estar verdes antes de avançar para as tasks dependentes.

- [ ] T-091 Auditar o escopo final: as 54 classes `*ViewModelConfig`/`*PageViewModelConfig` intocadas, nenhum `@Deprecated` novo, nenhuma classe aninhada duplicada, nenhum construtor telescópico/pass-through nas 40 configurações top-level, 40 classes com `@SuperBuilder(toBuilder = true, buildMethodName = "create")`, 8 fábricas/26 beans e 26 configurações sem `@Component` [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-090
  - Critério de conclusão: Auditoria por `git diff`/grep sem violações; contagens conferem com shard.
- [ ] T-092 Resolver qualquer regressão apontada por T-090/T-091 sem enfraquecer testes nem alterar o oráculo da especificação (se houver divergência real de spec, registrar questão em aberto e pedir decisão ao usuário antes de mudar o contrato) [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-090, T-091
  - Critério de conclusão: Todas as falhas resolvidas com evidência; nenhum teste deletado/desabilitado para mascarar regressão.
- [ ] T-093 Registrar evidências de cada task e sincronizar `tasks.md`/`state.json.change_tracking.ia-core-serviceconfig-superbuilder-factory` com `scripts/update_change_task.py`, executar `scripts/validate_change_readiness.py ia-core-serviceconfig-superbuilder-factory` e atualizar documentação de implementação apenas com fatos verificados [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-092
  - Critério de conclusão: Readiness válido, checkboxes/estado sincronizados e evidências rastreáveis por task.

**Gate T-093:** compilação/testes/validação exigidos acima devem estar verdes antes de avançar para as tasks dependentes.

- [ ] T-094 Solicitar ao usuário aprovação explícita para arquivar a change e, somente após a resposta afirmativa, arquivar com `scripts/archive_change.py`; sem aprovação, manter a change ativa [UC-116] [RN-CONFIG-BUILDER-001] [TC-CONFIG-BUILDER-001] docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md docs/business-rules/RN-CONFIG-BUILDER-001.md docs/test_cases/TC-CONFIG-BUILDER-001.md
  - Depende de: T-093
  - Critério de conclusão: Aprovação explícita registrada em `archive_approval`; nenhum arquivamento automático.

## Grafo de dependências

```mermaid
flowchart TD
  T001 --> T002
  T002 --> T010
  T010 --> T011
  T011 --> T012
  T011 --> T013
  T011 --> T014
  T011 --> T015
  T012 --> T015
  T013 --> T015
  T014 --> T015
  T015 --> T016
  T010 --> T020
  T020 --> T021
  T021 --> T022
  T012 --> T023
  T021 --> T024
  T021 --> T025
  T022 --> T025
  T023 --> T025
  T024 --> T025
  T025 --> T026
  T026 --> T027
  T021 --> T030
  T021 --> T031
  T021 --> T032
  T002 --> T033
  T033 --> T034
  T033 --> T035
  T034 --> T036
  T035 --> T037
  T016 --> T038
  T027 --> T038
  T030 --> T038
  T031 --> T038
  T032 --> T038
  T033 --> T038
  T034 --> T038
  T035 --> T038
  T036 --> T038
  T037 --> T038
  T035 --> T040
  T033 --> T041
  T035 --> T042
  T035 --> T043
  T030 --> T050
  T023 --> T051
  T024 --> T051
  T025 --> T051
  T031 --> T052
  T032 --> T053
  T040 --> T054
  T041 --> T055
  T042 --> T056
  T043 --> T057
  T050 --> T058
  T051 --> T058
  T052 --> T058
  T053 --> T058
  T054 --> T058
  T055 --> T058
  T056 --> T058
  T057 --> T058
  T058 --> T059
  T034 --> T060
  T036 --> T061
  T059 --> T062
  T060 --> T062
  T061 --> T062
  T062 --> T070
  T062 --> T071
  T062 --> T072
  T062 --> T073
  T062 --> T074
  T062 --> T075
  T062 --> T076
  T062 --> T077
  T062 --> T078
  T062 --> T079
  T025 --> T080
  T062 --> T080
  T070 --> T081
  T071 --> T081
  T072 --> T081
  T073 --> T081
  T074 --> T081
  T075 --> T081
  T076 --> T081
  T077 --> T081
  T078 --> T081
  T079 --> T081
  T080 --> T081
  T081 --> T090
  T090 --> T091
  T090 --> T092
  T091 --> T092
  T092 --> T093
  T093 --> T094
```

## Referências AIUP

- CDU: `docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md`
- RN: `docs/business-rules/RN-CONFIG-BUILDER-001.md`
- TC: `docs/test_cases/TC-CONFIG-BUILDER-001.md`
