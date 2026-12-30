# TC-CONFIG-BUILDER-001

## Identificador
TC-CONFIG-BUILDER-001

## Título
Refatoração de configurações com SuperBuilder, hierarquia canônica e factories Spring

## CDU Relacionado
UC-116 - Refatoração de Configurações com SuperBuilder e Factories

## RN Relacionada
RN-CONFIG-BUILDER-001 - Configurações imutáveis com SuperBuilder, hierarquia canônica, factories Spring e validação pós-build

## Descrição
Verificar que as hierarquias `*ServiceConfig` e `*ManagerConfig` usam `@SuperBuilder(toBuilder = true)`, que as classes-base aninhadas duplicadas e os construtores telescópicos foram removidos, que as 26 configurações antes `@Component` são produzidas por 8 fábricas Spring descobertas por component scan sem `AutoConfiguration.imports`, que a validação executada pelo `build()` preserva as mensagens obrigatórias e que todos os pontos de construção e testes afetados foram migrados.

## Pré-condições
- Módulos afetados compilados com Lombok 1.18.48 e Java 25
- Dependências de teste JUnit 5, AssertJ, Mockito e Spring Boot disponíveis nos módulos
- Configurações-base canônicas top-level existentes e classes aninhadas duplicadas removidas

## Dados de Teste
- Mocks de `RepositoryPort`/`BaseEntityRepository`, `Mapper`/`BaseEntityMapper`, `SearchRequestMapper`, `Translator`, `CoreAuthorizationManager`, `CoreSecurityAuthorizationManager`, `LogOperationService`, `AuditHandlerChain`, `ContextBuilder`, `ApplicationEventPublisher`, `UserPasswordEncoder` e `Scheduler`
- Configuração segura sem `authorizationManager` e sem `logOperationService`
- `RoleManager` mock para `UserRoleManagerConfig.fromRoleManager`
- `DefaultCollectionBaseClient` criado via `ManagerFactory.createCollectionBaseClient` para `DefaultCollectionManagerConfig`
- Lista vazia e lista preenchida de `IServiceValidator` para validar `@Builder.Default`

## Cenários de Teste

### Cenário de Sucesso - Builder hierárquico e toBuilder
**Dado** uma configuração concreta que estende a base canônica, como `UserServiceConfig` ou `ContatoMensagemManagerConfig`
**Quando** a configuração é montada via `builder()` preenchendo campos da base e campos específicos, e depois derivada com `toBuilder()`
**Então** os campos da superclasse e da subclasse são preservados na instância original e na derivada
**E** os getters expõem os mesmos valores informados sem setters públicos

### Cenário de Sucesso - Configuração sem campos obrigatórios falha no build
**Dado** um builder de `AbstractBaseServiceConfig`, `AbstractBaseServiceConfig` concreto ou `AbstractSecuredBaseServiceConfig`
**Quando** `repository`, `mapper` ou `translator` está ausente/nulo na base, ou `authorizationManager`/`logOperationService` está ausente/nulo na configuração segura
**Então** o `build()` herdado do builder-base (que delega ao `create()` gerado por `@SuperBuilder(buildMethodName = "create")` e ao hook `validate()`) lança `IllegalStateException` antes da criação do serviço
**E** na configuração segura a mensagem corresponde à chave retornada por `Translator.getTranslation(...)` para o campo ausente

### Cenário de Sucesso - Lista padrão e campo opcional
**Dado** um builder de `CrudBaseServiceConfig` ou `CrudSecuredBaseServiceConfig` sem `validators` informado
**Quando** `build()` é chamado
**Então** `getValidators()` retorna uma lista vazia imutável/não nula
**E** `getEventPublisher()` pode permanecer nulo sem falhar

### Cenário de Sucesso - Hierarquia canônica sem duplicatas
**Dado** o código-fonte dos 11 módulos com fontes afetadas
**Quando** a hierarquia de configurações é inspecionada
**Então** não existem as classes aninhadas `AbstractBaseService.AbstractBaseServiceConfig`, `CrudBaseService.CrudBaseServiceConfig`, `AbstractSecuredBaseService.AbstractSecuredBaseServiceConfig` nem `CrudSecuredBaseService.CrudSecuredBaseServiceConfig`
**E** todas as referências usam as classes top-level canônicas

### Cenário de Sucesso - Fábricas produzem os 26 beans sem AutoConfiguration.imports
**Dado** os 8 módulos com configurações antes anotadas com `@Component`
**Quando** o component scan do pacote base do módulo é simulado com `ClassPathScanningCandidateComponentProvider` e os métodos `@Bean` das 8 fábricas são executados com dependências mockadas
**Então** as 8 fábricas são descobertas como `@Configuration(proxyBeanMethods = false)` e produzem os 26 tipos de configuração esperados
**E** nenhuma das 26 configurações permanece anotada com `@Component`
**E** nenhum arquivo `AutoConfiguration.imports` ou `spring.factories` é adicionado

### Cenário de Sucesso - Pontos de construção especiais migrados
**Dado** `ManagerFactory.createCollectionManagerConfig`, `UserFormViewModelConfig` e `UserRoleManagerConfig`
**Quando** os pontos de criação são executados ou inspecionados
**Então** `ManagerFactory` usa o builder de `DefaultCollectionManagerConfig` preenchendo `useCase` e `collectionClient` com o mesmo cliente
**E** `UserFormViewModelConfig` usa `UserRoleManagerConfig.fromRoleManager(roleService)` ou builder equivalente sem construtor antigo
**E** `FlywayExecutionServiceConfig.getFlyway()`, `SchedulerConfigServiceConfig.getRepository()`, `SchedulerConfigServiceConfig.TRIGGER_SUFIX`, `DEFAULT_JOB_GROUP` e `DefaultCollectionManagerConfig.getCollectionClient()` permanecem funcionais

### Cenário de Sucesso - Escopo preservado
**Dado** o repositório após a refatoração
**Quando** as classes `*ViewModelConfig`/`*PageViewModelConfig` e anotações `@Deprecated` são auditadas
**Então** as 54 classes de ViewModelConfig permanecem sem alteração
**E** nenhum `@Deprecated` novo foi adicionado às configurações refatoradas

### Cenário de Sucesso - Suítes dos módulos afetados
**Dado** os 11 módulos com fontes afetadas compilados
**Quando** as suítes de teste Maven dos 11 módulos com fontes afetadas e dos testes consumidores de `ia-core-rest` são executadas
**Então** todas passam sem regressão nos testes unitários, de integração e de view existentes
**E** os testes de descoberta das fábricas também passam

## Validações Esperadas
- [ ] `@SuperBuilder(toBuilder = true)` presente nas bases e configurações concretas do escopo (RN-CONFIG-BUILDER-001)
- [ ] Classes-base aninhadas duplicadas removidas e `CrudSecuredBaseServiceConfig` top-level criado (RN-CONFIG-BUILDER-001)
- [ ] Construtores telescópicos/pass-through removidos sem `@Deprecated` (RN-CONFIG-BUILDER-001)
- [ ] 8 fábricas `@Configuration(proxyBeanMethods = false)` com 26 `@Bean` e descoberta por component scan sem `AutoConfiguration.imports` (RN-CONFIG-BUILDER-001)
- [ ] Validação pós-build preserva mensagens do `Translator` para configuração segura (RN-CONFIG-BUILDER-001)
- [ ] `validators` com default não nulo e `eventPublisher` opcional (RN-CONFIG-BUILDER-001)
- [ ] `ManagerFactory`, `UserFormViewModelConfig` e testes afetados migrados para builders/fixtures/Object Mother (RN-CONFIG-BUILDER-001)
- [ ] Membros especiais preservados: `getFlyway`, constantes/getRepository do Scheduler, `getCollectionClient`, `createUserRoleClient`/`fromRoleManager` (RN-CONFIG-BUILDER-001)
- [ ] 54 classes `*ViewModelConfig`/`*PageViewModelConfig` intocadas (RN-CONFIG-BUILDER-001)
- [ ] `mvn test` dos 11 módulos com fontes afetadas e dos testes consumidores de `ia-core-rest` passando (RN-CONFIG-BUILDER-001)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-116** e valida a regra de negócio **RN-CONFIG-BUILDER-001**.

## Nível de confiança
🟡 INFERRED (plano de refatoração; inventário baseline conferido em 2026-12-29)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-service, ia-core-security-service, ia-core-communication-service, ia-core-flyway-service, ia-core-quartz-service, ia-core-view, ia-core-security-view, ia-core-communication-view, ia-core-llm-view, ia-core-quartz-view, ia-core-flyway-view e ia-core-rest (apenas testes consumidores) |
| Linked OpenSpec change | ia-core-serviceconfig-superbuilder-factory |
