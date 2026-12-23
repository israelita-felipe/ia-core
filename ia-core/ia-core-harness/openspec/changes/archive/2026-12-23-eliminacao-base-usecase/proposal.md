# Proposal: Eliminação do BaseUseCase

## Why

A change `ia-core-ports-adapters-padronizacao` criou `BaseUseCase<T, D>` como contrato comum dos `*UseCase`, mas
ele não define nenhuma operação própria: é apenas `CrudUseCase<D>` com o tipo da entidade `T` adicionado como
parâmetro. Isso duplica conceitos já existentes (`ReadOnlyUseCase` para leitura e `CrudUseCase` para escrita) e
propaga `T` por toda a camada de view/REST sem que esse tipo seja efetivamente usado nesses contratos.

### Evidências

| # | Fato | Evidência |
|---|------|-----------|
| R1 | `BaseUseCase<T,D>` não declara nenhum método: só estende `CrudUseCase<D>` | `ia-core-service-model/.../usecase/BaseUseCase.java:19` |
| R2 | `CrudUseCase<D>` já estende `ReadOnlyUseCase<D>` e adiciona `save`/`delete` | `ia-core-service-model/.../usecase/CrudUseCase.java:20-38` |
| R3 | 19 interfaces de caso de uso de produção estendem `BaseUseCase`, em 8 módulos | grep `extends BaseUseCase` (communication, flyway, llm, quartz, security) |
| R4 | Controllers e managers genéricos dependem de `BaseUseCase<T,D>` | `ia-core-rest/.../control/{BaseController,AbstractBaseController,DefaultBaseController}.java`; `ia-core-view/.../manager/{BaseManager,AbstractBaseManager,AbstractBaseManagerConfig,DefaultBaseManagerConfig}.java` |
| R5 | `CrudService<T,D>` estende simultaneamente `CrudUseCase<D>` e `BaseUseCase<T,D>` | `ia-core-service/.../CrudService.java:34` |
| R6 | Os managers escondem `T` (`BaseUseCase<?, D>`), ou seja, o parâmetro não é consumido | `AbstractBaseManagerConfig.java:23`; `BaseManager.java:24` |
| R7 | `ReadOnlyUseCase` não é usado em código de produção; ports somente leitura simulam escrita lançando `UnsupportedOperationException` | `FlywayExecutionUseCase.java` (`save`/`delete` com `UnsupportedOperationException`) |

### Impacto

- Modelo de tipos confuso: três contratos para expressar duas capacidades (leitura e escrita).
- Ports somente leitura obrigados a declarar `save`/`delete` para "não usar".
- API pública com parâmetro de tipo inútil em controllers/managers, dificultando testes e implementações.

## What Changes

- **Remover** `BaseUseCase<T,D>` de `ia-core-service-model`.
- **Ports de domínio** passam a estender `CrudUseCase<D>` (quando expõem escrita) ou `ReadOnlyUseCase<D>`
  (quando somente leitura), sem o tipo da entidade no contrato do use case.
- **Consumidores genéricos** (`CrudService`, `BaseController`/`AbstractBaseController`/`DefaultBaseController`,
  `BaseManager`/configs, `DefaultCollectionBaseClient`) passam a usar `CrudUseCase<D>`/`ReadOnlyUseCase<D>`.
- **`T` permanece** onde é estrutural: `CrudService<T,D>`, `BaseController<T,D>`, mappers, repositórios e DTOs.
- **Documentação AIUP** (UC-019, RN-PA-001, TC-PA-001) atualizada com a hierarquia final.

## Impact

- **Módulos afetados**: `ia-core-service-model`, `ia-core-service`, `ia-core-security-service-model`,
  `ia-core-security-view`, `ia-core-communication-service-model`, `ia-core-flyway-service-model`,
  `ia-core-llm-service-model`, `ia-core-quartz-service-model`, `ia-core-view`, `ia-core-rest`.
- **Compatibilidade**: quebra de API pública da biblioteca (`BaseUseCase` deixa de existir). Consumidores externos
  migram para `CrudUseCase<D>` (escrita) ou `ReadOnlyUseCase<D>` (leitura). Nenhuma mudança de comportamento em runtime.
- **Fora de escopo**: converter ports hoje pseudo-somente-leitura (`FlywayExecutionUseCase`, `LogOperationUseCase`)
  em `ReadOnlyUseCase`, pois os managers que os consomem estendem `DefaultBaseManager` (com `save`/`delete`).
  Fica registrado como follow-up no design.
