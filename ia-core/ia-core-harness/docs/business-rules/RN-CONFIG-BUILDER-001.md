# RN-CONFIG-BUILDER-001

## Visão Geral
As classes de configuração `*ServiceConfig` e `*ManagerConfig` MUST ser objetos imutáveis construídos com Lombok `@SuperBuilder(toBuilder = true)`, sem construtores telescópicos e sem classes-base aninhadas duplicadas, e as configurações antes anotadas com `@Component` MUST ser expostas como beans por fábricas Spring `@Configuration` que injetam dependências comuns uma única vez e validam os campos obrigatórios quando `build()` constrói a instância.

## Referência
- **CDU**: UC-116 (Refatoração de Configurações com SuperBuilder e Factories)
- **TC**: TC-CONFIG-BUILDER-001
- **Módulo**: ia-core-service, ia-core-security-service, ia-core-communication-service, ia-core-flyway-service, ia-core-quartz-service, ia-core-view, ia-core-security-view, ia-core-communication-view, ia-core-llm-view, ia-core-quartz-view, ia-core-flyway-view, ia-core-rest (apenas testes consumidores)
- **Regra**: CONFIG-BUILDER-001

## Regra

### CONFIG-BUILDER-001 - Configurações imutáveis com SuperBuilder, hierarquia canônica, factories Spring e validação pós-build
- **Nome**: Configurações imutáveis com SuperBuilder e factories Spring
- **Descrição**: Toda classe-base e concreta das hierarquias `*ServiceConfig` e `*ManagerConfig` no escopo MUST usar `@SuperBuilder(toBuilder = true)` com campos finais e getters, removendo construtores públicos telescópicos, `@RequiredArgsConstructor` e o padrão de construtor que apenas repassa todos os parâmetros à superclasse. As hierarquias MUST ser canônicas em classes top-level (`AbstractBaseServiceConfig` → `CrudBaseServiceConfig`; `AbstractSecuredBaseServiceConfig` → `CrudSecuredBaseServiceConfig`; `AbstractBaseManagerConfig` → `DefaultBaseManagerConfig` → `DefaultSecuredViewBaseMangerConfig`/`DefaultCollectionManagerConfig`), removendo as classes de configuração aninhadas duplicadas e atualizando imports e Javadoc. As 26 configurações antes anotadas com `@Component` MUST ser produzidas por 8 fábricas `@Configuration(proxyBeanMethods = false)` com 26 métodos `@Bean`, que recebem dependências comuns no construtor da fábrica e dependências específicas em cada método, mantendo a descoberta por component scan sem adicionar `AutoConfiguration.imports` ou `spring.factories`.
- **Severidade**: ALTA
- **Referência CDU**: UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory

## Critérios
- Todas as classes de configuração no escopo usam `@SuperBuilder(toBuilder = true)`; bases e concretas compilam com builder herdado e `toBuilder()` funcional
- As classes aninhadas `AbstractBaseService.AbstractBaseServiceConfig`, `CrudBaseService.CrudBaseServiceConfig`, `AbstractSecuredBaseService.AbstractSecuredBaseServiceConfig` e `CrudSecuredBaseService.CrudSecuredBaseServiceConfig` são removidas; existe `CrudSecuredBaseServiceConfig` top-level canônico
- Nenhuma configuração no escopo mantém construtor telescópico ou pass-through; `CrudBaseServiceConfig` e `ConfiguracaoServiceConfig` não possuem mais múltiplos construtores
- Nenhuma das 26 configurações migradas permanece anotada com `@Component`; as 8 fábricas `@Configuration(proxyBeanMethods = false)` produzem todos os 26 beans nos pacotes varridos por component scan
- Nenhum arquivo `AutoConfiguration.imports` ou `spring.factories` é adicionado para registrar as configurações
- O `build()` valida campos obrigatórios: `repository`, `mapper` e `translator` na base; `authorizationManager` e `logOperationService` na configuração segura com mensagens do `Translator`; `useCase` e `collectionClient` nos managers quando aplicável
- `eventPublisher` permanece opcional e listas como `validators` usam `@Builder.Default` com lista vazia quando não informadas
- Métodos/constantes especiais são preservados: `FlywayExecutionServiceConfig.getFlyway()`, `SchedulerConfigServiceConfig.TRIGGER_SUFIX`, `DEFAULT_JOB_GROUP` e `getRepository()`, `DefaultCollectionManagerConfig.getCollectionClient()` e `UserRoleManagerConfig.createUserRoleClient`/`fromRoleManager`
- `ManagerFactory.createCollectionManagerConfig` e `UserFormViewModelConfig` usam builders/método estático; os testes afetados usam builders e fixtures/Object Mother dos módulos
- As 54 classes `*ViewModelConfig`/`*PageViewModelConfig` permanecem fora de escopo e sem alterações; nenhum `@Deprecated` é adicionado
- As suítes Maven dos 11 módulos com fontes afetadas e dos testes consumidores de `ia-core-rest` passam sem regressão e os testes de descoberta das fábricas passam

## Padrão de implementação
Lombok `@SuperBuilder(toBuilder = true, buildMethodName = "create")` em toda a hierarquia de configuração. Cada raiz de hierarquia (`AbstractBaseServiceConfig`, `AbstractBaseManagerConfig`) declara seu builder abstrato parcial (`AbstractBaseServiceConfigBuilder`/`AbstractBaseManagerConfigBuilder`) com um `build()` próprio que invoca o `create()` gerado pelo Lombok e depois chama um hook `protected validate()` sobrescrito na hierarquia (`AbstractSecuredBaseServiceConfig` acrescenta as validações com mensagens do `Translator`; `DefaultCollectionManagerConfig` valida `collectionClient`). Isso evita conflito com o `build()` gerado e garante que todo `build()`/`toBuilder().build()` valide a instância antes de devolvê-la. As fábricas usam `@Configuration(proxyBeanMethods = false)` + `@Bean` por módulo, com dependências comuns como campos finais do construtor da fábrica; fixtures/Object Mother em `src/test/java` de cada módulo. O ADR-004 não é editado neste change; eventual alinhamento documental do ADR depende de aprovação explícita do usuário.

## Referências
- `docs/use_cases/UC-116-Refatoracao-De-Configuracoes-SuperBuilder-Factory.md`
- `docs/test_cases/TC-CONFIG-BUILDER-001.md`
- `ia-core-service/src/main/java/com/ia/core/service/AbstractBaseServiceConfig.java`
- `ia-core-service/src/main/java/com/ia/core/service/CrudBaseServiceConfig.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/AbstractSecuredBaseServiceConfig.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/CrudSecuredBaseService.java`
- `ia-core-view/src/main/java/com/ia/core/view/manager/AbstractBaseManagerConfig.java`
- `ia-core-view/src/main/java/com/ia/core/view/utils/ManagerFactory.java`
- `ia-core-security-view/src/main/java/com/ia/core/security/view/user/UserRoleManagerConfig.java`
- Nível de confiança: 🟡 INFERRED (plano de refatoração; baseline conferido no código em 2026-12-29)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-service, ia-core-security-service, ia-core-communication-service, ia-core-flyway-service, ia-core-quartz-service, ia-core-view, ia-core-security-view, ia-core-communication-view, ia-core-llm-view, ia-core-quartz-view, ia-core-flyway-view e ia-core-rest (apenas testes consumidores) |
| Linked OpenSpec change | ia-core-serviceconfig-superbuilder-factory |
