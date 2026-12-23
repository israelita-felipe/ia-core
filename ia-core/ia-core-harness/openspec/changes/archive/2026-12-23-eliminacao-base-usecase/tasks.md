# Tasks: Eliminação do BaseUseCase

> Refactor de tipos. Ordem obrigatória: consumidores genéricos → ports de domínio → remoção do arquivo → build.
> Cada task referencia o triplete AIUP canônico da arquitetura Ports and Adapters.

## Fase 1: Consumidores genéricos

- [x] T-010 Ajustar `BaseController`, `AbstractBaseController` e `DefaultBaseController` (`ia-core-rest`): trocar `BaseUseCase<T,D>` por `CrudUseCase<D>`, mantendo `<R extends CrudUseCase<D>> R getService()` para preservar a inferência de tipo. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-011 Ajustar `AbstractBaseManagerConfig` e `DefaultBaseManagerConfig` (`ia-core-view`): campo/construtor `BaseUseCase<?, D>` → `CrudUseCase<D>`. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-012 Ajustar `BaseManager` e `AbstractBaseManager` (`ia-core-view`): `getUseCase()` → `CrudUseCase<D>`. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-013 Ajustar `DefaultCollectionBaseClient` (`ia-core-view`): `implements BaseUseCase<Object, D>` → `implements CrudUseCase<D>` mantendo `ValidationUseCase<D>`. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-014 Ajustar `AttachmentUseCase` e `ConfigurationUseCase` (`ia-core-view`): `BaseUseCase<Object, T>` → `CrudUseCase<T>`. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-015 Ajustar `DefaultSecuredViewBaseMangerConfig` (`ia-core-security-view`): construtor `BaseUseCase<?, D>` → `CrudUseCase<D>`. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-016 Atualizar o Javadoc de `SaveBaseManager` (`ia-core-view`): `@see BaseUseCase#save` → `@see CrudUseCase#save`. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-017 Ajustar `CrudService` (`ia-core-service`): remover `BaseUseCase<T, D>` da lista de contratos, mantendo `CrudUseCase<D>`, `HasRepository<T>` e `HasMapper<T, D>`. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)

**Gate 1:** `ia-core-rest`, `ia-core-view`, `ia-core-security-view` e `ia-core-service` compilam com `CrudUseCase<D>`.

## Fase 2: Ports de domínio

- [x] T-020 Migrar os ports de `ia-core-security-service-model` (`UserUseCase`, `RoleUseCase`, `PrivilegeUseCase`, `LogOperationUseCase`) de `BaseUseCase<Entidade, DTO>` para `CrudUseCase<DTO>`, removendo imports das entidades. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-021 Migrar os ports de `ia-core-communication-service-model` (`ContatoMensagemUseCase`, `GrupoContatoUseCase`, `MensagemUseCase`, `ModeloMensagemUseCase`) para `CrudUseCase<DTO>`, removendo imports das entidades. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-022 Migrar os ports de `ia-core-llm-service-model` (`AgenteUseCase`, `ConstrucaoUseCase`, `DialogoUseCase`, `OntologiaUseCase`, `ValidacaoUseCase`) para `CrudUseCase<DTO>`, removendo imports das entidades. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-023 Migrar os ports de `ia-core-quartz-service-model` (`QuartzJobUseCase`, `SchedulerUseCase`) para `CrudUseCase<DTO>`, removendo imports das entidades. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-024 Migrar `FlywayExecutionUseCase<T extends FlywayExecution, D extends FlywayExecutionDTO<T>>` para `CrudUseCase<D>`, mantendo `T` apenas no bound de `D`; não migrar para `ReadOnlyUseCase` nesta change (follow-up do design). [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)

**Gate 2:** todos os módulos de portas compilam e nenhum port importa entidade só para declarar o contrato.

## Fase 3: Remoção e verificação

- [x] T-030 Ajustar `LgpdMaskingRestTest.TestController` (`ia-core-rest`) para `CrudUseCase<TestDTO>`, removendo o import de `BaseUseCase`. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-031 Remover `ia-core-service-model/.../usecase/BaseUseCase.java` e confirmar `grep -rn "BaseUseCase" --include=*.java` sem ocorrências ativas. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-032 Executar `./mvnw -o -DskipTests compile` no reactor completo e corrigir qualquer referência remanescente. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-033 Executar os testes dos módulos afetados (`ia-core-service-model`, `ia-core-service`, `ia-core-rest`, `ia-core-view`, `ia-core-security-service`, `ia-core-security-view`) e registrar evidência no `state.json`. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)

**Gate 3:** zero referências, reactor compilando e testes verdes.

## Fase 4: Documentação AIUP

- [x] T-040 Atualizar UC-019 com a hierarquia final (`ReadOnlyUseCase` ← `CrudUseCase`, sem `BaseUseCase`) e a nota de migração para consumidores. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-041 Atualizar RN-PA-001 com o critério de que ports expressam capacidade e não carregam o tipo da entidade. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-042 Atualizar TC-PA-001 com cenários de verificação da ausência de `BaseUseCase` e do uso de `ReadOnlyUseCase`/`CrudUseCase`. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-043 Rodar `openspec validate eliminacao-base-usecase --strict` e `python3 scripts/validate_change_readiness.py eliminacao-base-usecase` antes de iniciar a implementação. [UC-019](docs/use_cases/UC-019-operacoescrudservico.md) [RN-PA-001](docs/business-rules/RN-PA-001-dependencia-inward.md) [TC-PA-001](docs/test_cases/TC-PA-001-port-adapter-compliance.md)

**Gate 4 (Definition of Done):** build e testes verdes, documentos AIUP atualizados e nenhuma referência a
`BaseUseCase`.
