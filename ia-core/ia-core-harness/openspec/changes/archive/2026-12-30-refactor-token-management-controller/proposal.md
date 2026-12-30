# Proposal

## Why

`TokenManagementController` (REST) atualmente injeta diretamente o `JwtCoreManager` e o `JwtTokenRecordRepository`, acumula lógica de negócio (rotação de token, consulta por jti, filtros/paginação) e mapeia entidade JPA diretamente para DTO, além de decidir autorização via `isAdmin()` com roles. Isso viola a separação de camadas do ia-core (controller = view REST, service = lógica), o padrão port/adapter e o princípio "controller só conhece DTO". A refatoração realinha o controller ao padrão estabelecido, sem alterar o comportamento externo da API.

## What Changes

- Mover `JwtCoreManager` para a camada de serviço: o controller passa o token Bearer para o service, que extrai o `sub` via `JwtCoreManager`; o controller não conhece `JwtCoreManager`.
- Introduzir port `JwtTokenRecordRepositoryPort` (estendendo `RepositoryPort<JwtTokenRecord, Long>`) e adapter JPA, para que controller e service dependam apenas da abstração.
- Criar DTO `JwtTokenDTO` e mapper `JwtTokenMapper` (entidade <-> DTO); o service manipula DTOs e delega persistência ao port; o controller retorna DTOs diretamente.
- Criar `JwtTokenManagementUseCase` (interface) e `JwtTokenManagementService` (implementação) que orquestram registry/revocation/rotation, validam titular do token e aplicam `@Transactional`.
- Remover `isAdmin()` e a autorização por role (`ROLE_ADMIN`/`ROLE_DPO`); a autorização considera apenas o titular do token (`sub` autenticado).
- Ajustar os testes de controller e criar testes de service, refletindo a nova fronteira (mock do use case + DTOs, não repositório).

## Capabilities

### New Capabilities
- (none)

### Modified Capabilities
- (none — refatoração pura, sem mudança de requisitos/specs)

## Impact

- Código afetado: `ia-core-rest/.../TokenManagementController.java`; novos arquivos em `ia-core-security-service` (DTO, mapper, use case, service, port, adapter).
- APIs REST: sem alteração de contratos (endpoints, payloads DTO, status codes permanecem).
- Dependências: `ia-core-rest` deixa de depender de `JwtCoreManager` e do repositório JPA de tokens.
- Testes: `TokenManagementControllerTest` reescrito; novo `JwtTokenManagementServiceTest`.