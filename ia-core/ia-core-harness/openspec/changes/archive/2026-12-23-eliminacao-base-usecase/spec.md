# Spec: Eliminação do BaseUseCase

## Resumo Executivo

Remove `BaseUseCase<T,D>` do `ia-core-service-model` e faz os contratos de caso de uso expressarem apenas
capacidades: `ReadOnlyUseCase<D>` para leitura e `CrudUseCase<D>` para escrita. O tipo da entidade `T` deixa de
trafegar nos ports de use case e permanece onde é estrutural (serviços, controllers, mappers, repositórios e DTOs).

## Escopo

### Incluído

- Remoção de `BaseUseCase<T,D>`.
- Migração de 19 ports de domínio em communication, flyway, llm, quartz e security para `CrudUseCase<D>`.
- Migração dos consumidores genéricos: `CrudService`, `BaseController`/`AbstractBaseController`/
  `DefaultBaseController`, `BaseManager`/configs, `DefaultCollectionBaseClient`, `AttachmentUseCase`,
  `ConfigurationUseCase` e `DefaultSecuredViewBaseMangerConfig`.
- Ajuste do teste `LgpdMaskingRestTest` e de Javadocs que citam `BaseUseCase`.
- Atualização de UC-019, RN-PA-001 e TC-PA-001.

### Não Incluído

- Converter `FlywayExecutionUseCase`/`LogOperationUseCase` em `ReadOnlyUseCase` (follow-up; managers de escrita).
- Redesenhar managers/controllers.
- Alterar ADRs existentes.

## Requisitos

### REQ-BU-001 - `BaseUseCase` não existe

- Nenhum arquivo, import ou referência a `BaseUseCase` permanece no repositório.

### REQ-BU-002 - Capacidades explícitas

- Port que expõe `save`/`delete` estende `CrudUseCase<D>`.
- Port somente leitura estende `ReadOnlyUseCase<D>`.

### REQ-BU-003 - `T` fora dos contratos de use case

- `ReadOnlyUseCase`/`CrudUseCase` têm apenas o parâmetro `D`.
- `T` continua em `CrudService<T,D>`, `BaseController<T,D>` e nas classes que o usam estruturalmente.

### REQ-BU-004 - Consumidores compilam e mantêm a inferência

- Controllers, managers e configs compilam com `CrudUseCase<D>`.
- `BaseController.getService()` preserva a inferência de tipo para controllers concretos.

### REQ-BU-005 - Sem mudança de comportamento

- A suíte de testes dos módulos afetados permanece verde; nenhum teste existente é enfraquecido.

### REQ-BU-006 - Documentação AIUP coerente

- UC-019, RN-PA-001 e TC-PA-001 descrevem a hierarquia final sem `BaseUseCase`.

## Arquitetura

```
ReadOnlyUseCase<D>  (count, find, findAll)
        ▲
CrudUseCase<D>      (+ save, delete)
        ▲
Ports de domínio / managers / controllers / CrudService
```

## Regras de Negócio

| ID | Descrição | Vínculo |
|----|-----------|---------|
| RN-PA-001 | Dependência aponta para dentro; domínio não conhece infraestrutura | `docs/business-rules/RN-PA-001-dependencia-inward.md` |
| RN-BU-001 | Contratos de use case expressam capacidade, não entidade | Derivada de REQ-BU-002/003 |
| RN-BU-002 | `BaseUseCase` não é recriado nem aliasado | Derivada de REQ-BU-001 |
| RN-BU-003 | Refactor sem mudança de comportamento observável | Derivada de REQ-BU-005 |

## Dependências

- `ia-core-service-model` (contratos)
- `ia-core-service` (`CrudService`)
- Módulos de portas e views consumidores
- JUnit 5 + Mockito; ArchUnit (testes de dependência)

## Critérios de Aceite

- [ ] `grep -rn "BaseUseCase" --include=*.java` retorna zero ocorrências (fora de histórico/archive).
- [ ] `./mvnw -o -DskipTests compile` no reactor completo verde.
- [ ] Testes dos módulos afetados verdes.
- [ ] `ReadOnlyUseCaseTest` e `CrudUseCaseTest` seguem passando.
- [ ] Nenhuma alteração de comportamento em runtime.
