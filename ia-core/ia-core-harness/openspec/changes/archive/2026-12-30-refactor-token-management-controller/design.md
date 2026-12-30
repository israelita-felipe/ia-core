# Design

## Context

O `TokenManagementController` (em `ia-core-rest`) ainda concentrava lógica de negócio: validação de `jti` no `refresh`, decisão de revogar por `jti` vs `sub` no `revoke`, lançamento de exceção de autorização no `status`, montagem de `Specification`/paginação no `list`, e mapeamento `toResponse`/`buildSearchRequest`. Ver `proposal.md`.

## Goals / Non-Goals

**Goals:**
- Controller = adaptador REST fino: depende apenas de `JwtTokenManagementUseCase` e de DTOs; não conhece `JwtCoreManager`, repositório nem entidades JPA.
- Toda lógica de negócio (validação de titular, decisão de revogar por jti/sub, lançamento de exceção de negócio, montagem de filtros) reside no service (`JwtTokenManagementService`).
- `list` removido: reutiliza `findAll` herdado do `DefaultBaseController` (filtrado por titular no service).
- `toResponse`/`buildSearchRequest` removidos: o service retorna DTOs; o controller apenas expõe.
- `JwtCoreManager` injetado somente na camada de serviço (via `JwtTokenServiceConfig`).

**Non-Goals:**
- Não alterar contratos HTTP (endpoints, DTOs, status codes).
- Não forçar token management em `DefaultBaseController`/`CrudSecuredBaseService` além do que já herda (não-CRUD).

## Decisions

1. **Controller passa DTOs de request para o usecase; o usecase decide a validação.**
   - *Decisão:* `refresh` passa `jti`/`newExp` extraídos do `TokenRefreshRequest` para o usecase; o usecase valida jti e titular. `revoke` passa `jti`/`sub`/`reason` do `TokenRevocationRequest`; o usecase decide se revoga por jti ou por sub.
   - *Rationale:* O controller não testa jti nem decide forma de revogar — apenas adapta o request HTTP para a chamada do usecase.

2. **Exceções de negócio lançadas pelo service.**
   - *Decisão:* O service lança `InsufficientAuthenticationException` (sem bearer), `AccessDeniedException` (titular diferente), `ResourceNotFoundException` (token não encontrado). O controller não lança exceções de negócio.
   - *Rationale:* Camada de serviço é a guardiã das regras de negócio.

3. **`list` removido; `findAll` herdado do `DefaultBaseController`.**
   - *Decisão:* O `findAll` padrão (via `ListBaseController`) chama `service.findAll(SearchRequestDTO)`. O service já implementa `findAll` (herdado de `CrudSecuredBaseService`/`ListBaseService`) e filtra por titular.
   - *Rationale:* Elimina duplicação; `list` é redundante com `findAll`.

4. **Port `JwtTokenRecordRepositoryPort` obtido via `getRepository()` do config; não injetado diretamente no service.**

5. **Serviços de segurança (`JwtCoreManager`, registry, revocation, rotation) obtidos via `JwtTokenServiceConfig` (getConfig()), seguindo `PrivilegeService`.**

## Risks / Trade-offs

- [Testes existentes do controller quebram] → Reescrever `TokenManagementControllerTest` mockando `JwtTokenManagementUseCase` e DTOs; titular-only.
- [DTO/mapper novo] → Manter `cloneObject` e mapeamento bidirecional; testar mapper.
- [Port com ID Long] → Atenção: `JwtTokenRecord` usa `Long` (TSID), não `String`.

## Migration Plan

1. Criar `JwtTokenDTO`, `JwtTokenMapper`, `JwtTokenManagementUseCase` (DTO-based).
2. Criar port + adapter (ID Long) + `JwtTokenServiceConfig` (todos os componentes).
3. Reescrever `JwtTokenManagementService` estendendo `CrudSecuredBaseService`, componentes via config.
4. Refatorar controller para depender apenas do use case + DTOs; remover `list`, `toResponse`, `buildSearchRequest`, `JwtCoreManager`, repositório, `isAdmin()`.
5. Atualizar testes.

## Open Questions

- (none)