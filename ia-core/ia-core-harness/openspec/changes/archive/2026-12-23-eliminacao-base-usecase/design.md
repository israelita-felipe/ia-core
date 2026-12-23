# Design: Eliminação do BaseUseCase

## Context (Estado Atual)

| Componente | Estado atual |
|------------|--------------|
| `ReadOnlyUseCase<D>` | `count`, `find`, `findAll` |
| `CrudUseCase<D>` | estende `ReadOnlyUseCase<D>` + `save`, `delete` |
| `BaseUseCase<T,D>` | estende `CrudUseCase<D>`; nenhum método; carrega `T` |
| Ports de domínio | 19 interfaces estendem `BaseUseCase<Entidade, DTO>` |
| `CrudService<T,D>` | estende `CrudUseCase<D>` **e** `BaseUseCase<T,D>` |
| `BaseController<T,D>` | `getService()` limitado a `BaseUseCase<?,D>` |
| `BaseManager<D>` / configs | Campos e retornos em `BaseUseCase<?,D>` |
| `ReadOnlyUseCase` | Sem uso em produção |

## Goals / Non-Goals

**Goals**

1. Remover `BaseUseCase` sem substituto que replique a ambiguidade.
2. Cada contrato de use case expressa uma capacidade: leitura (`ReadOnlyUseCase`) ou escrita (`CrudUseCase`).
3. Manter `T` apenas onde ele é estrutural (service, controller, mapper, repositório, DTO).
4. Não alterar comportamento em runtime.

**Non-Goals**

- Converter ports pseudo-somente-leitura em `ReadOnlyUseCase` (ver D-03).
- Redesenhar a hierarquia de managers/controllers.
- Alterar ADRs existentes (ADR-104 permanece como está; a mudança de modelo é registrada nesta change).

## Decisions

### D-01: `BaseUseCase` é removido sem substituto direto

Não se cria `BaseUseCase2` nem alias. Cada uso escolhe a capacidade mínima:

| Contexto | Contrato |
|----------|----------|
| Port de domínio com escrita | `CrudUseCase<DTO>` |
| Port de domínio somente leitura | `ReadOnlyUseCase<DTO>` |
| Consumidor genérico que salva/exclui | `CrudUseCase<DTO>` |
| Consumidor genérico que só consulta | `ReadOnlyUseCase<DTO>` |

**Rationale**: `BaseUseCase` só adicionava `T`; os dois contratos existentes já cobrem as capacidades.

### D-02: `T` sai dos contratos de use case, não do domínio

- `CrudService<T extends BaseEntity, D>` continua com `T` por causa de `HasRepository<T>` e `HasMapper<T,D>`.
- `BaseController<T,D>` continua com `T` como parâmetro da classe, mas o serviço fica `CrudUseCase<D>`.
- Ports de domínio perdem `T` (ex.: `UserUseCase extends CrudUseCase<UserDTO>`), e o import da entidade sai.

**Rationale**: `T` é irrelevante para a operação do use case; onde importa (persistência/mapeamento) já está declarado por outras interfaces.

### D-03: Não migrar ports read-only nesta change

`FlywayExecutionUseCase` e `LogOperationUseCase` são semanticamente leitura, mas:

- `FlywayExecutionManager extends DefaultBaseManager<T>`, que expõe `save`/`delete` via managers de escrita.
- `LogOperationUseCaseFeignAdapter` implementa `save`/`delete` chamando a API REST.

Migrá-los exigiria um `ReadOnlyBaseManager`/variante de config e mudança de exposição REST. Fica como follow-up
documentado; esta change mantém `CrudUseCase` nesses dois ports.

### D-04: `getService()` mantém o método genérico

`BaseController<T,D>` passa a declarar `<R extends CrudUseCase<D>> R getService();` (em vez de
`BaseUseCase<?,D>`). O getter do campo `CrudUseCase<D>` continua satisfazendo o contrato e a inferência de tipo nos
controllers concretos é preservada.

### D-05: Ordem de execução das tasks

Refactor de tipo em monorepo. Para cada etapa compilar:

1. **Consumidores primeiro** (view managers/configs/client, REST controllers, `CrudService`), pois aceitam
   `BaseUseCase` (que é um `CrudUseCase`).
2. **Produtores depois** (ports de domínio por módulo), que deixam de estender `BaseUseCase`.
3. **Remoção** do arquivo `BaseUseCase.java` por último, seguida do build do reactor.

### D-06: Verificação

- Compilação por módulo a cada fase e reactor completo ao final.
- Testes existentes dos módulos afetados verdes (`CrudUseCaseTest`, `ReadOnlyUseCaseTest`, view, rest, security).
- Teste ArchUnit de dependência (`ArchitectureDependencyTest`) e `PortAdapterComplianceTest` verdes.

## Architecture

```
Antes                                  Depois
ReadOnlyUseCase<D>                     ReadOnlyUseCase<D>
      ▲                                      ▲
CrudUseCase<D>                         CrudUseCase<D>
      ▲                                      ▲
BaseUseCase<T,D>                       (removido)
      ▲
  ports / controllers / managers        ports / controllers / managers
                                       usam CrudUseCase<D> (ou ReadOnlyUseCase)
```

## Risks & Mitigations

| Risco | Mitigação |
|-------|-----------|
| Quebra de consumidores externos da API | Documentar no changelog/UC-019 a migração `BaseUseCase<T,D>` → `CrudUseCase<D>` ou `ReadOnlyUseCase<D>` |
| Perda de `T` em pontos que o usavam | Verificado por compilação do reactor; `T` já existe em service/controller/mapper |
| Referência esquecida | Busca final por `BaseUseCase` no repositório deve retornar zero |
| Regressão silenciosa | Testes dos módulos + build completo |

## Migration

- Interna ao monorepo: mecânica.
- Externa: substituir `BaseUseCase<Entidade, DTO>` por `CrudUseCase<DTO>` (se houver escrita) ou
  `ReadOnlyUseCase<DTO>` (se somente consulta). Se o consumidor precisar de `T`, declare-o no seu próprio
  componente genérico.
