# Tasks

## 0. DTO e Mapper (entidade <-> DTO)

- [x] 0.1 Criar `JwtTokenDTO` em `ia-core-security-service-model` (pacote `...model.jwt`) implementando `DTO<JwtTokenRecord>` com os campos do registro e `cloneObject`; verificar compilação do módulo model.
  - **Depende de:** (nenhuma)
- [x] 0.2 Criar `JwtTokenMapper` em `ia-core-security-service` (pacote `...jwt`) com `@Mapper(componentModel = "spring")` estendendo `BaseEntityMapper<JwtTokenRecord, JwtTokenDTO>`; verificar geração do Mapstruct.
  - **Depende de:** 0.1

## 1. Interface de Use Case (padrão ia-core)

- [x] 1.1 Criar interface `JwtTokenManagementUseCase` em `ia-core-security-service` (pacote `...jwt`) com métodos `refresh`, `revoke`, `status`, `list` operando com `JwtTokenDTO`; verificar compilação do módulo service.
  - **Depende de:** 0.2

## 2. Port/Adapter para o repositório de tokens

- [x] 2.1 Criar interface `JwtTokenRecordRepositoryPort` em `ia-core-security-service` (pacote `...jwt.port`) estendendo `RepositoryPort<JwtTokenRecord, Long>`, adicionando `Optional<JwtTokenRecord> findByJti(String jti)`; verificar compilação do módulo service.
  - **Depende de:** (nenhuma)
- [x] 2.2 Criar adapter `JwtTokenRecordRepositoryAdapter` implementando o port sobre `JwtTokenRecordRepository` (JPA), estendendo `AbstractJpaRepositoryAdapter`; verificar compilação.
  - **Depende de:** 2.1
- [x] 2.3 Verificar que o adapter é registrado como bean Spring (`@Component`) e o contexto sobe.
  - **Depende de:** 2.2

## 3. Serviço de aplicação (depende do port, mapper e use case)

- [x] 3.1 Criar `JwtTokenManagementService` em `ia-core-security-service` implementando `JwtTokenManagementUseCase`, com construtor recebendo `JwtTokenServiceConfig` (componentes via `getConfig()`); verificar compilação.
  - **Depende de:** 1.1, 2.1, 0.2
- [x] 3.2 Implementar método `refresh(jti, newExp, tokenBearer)` com extração de `sub` via `JwtCoreManager`, validação de titular, rotação via `rotationService.rotateNewJti`, retorno de `JwtTokenDTO`; verificar teste unitário.
  - **Depende de:** 3.1
- [x] 3.3 Implementar método `revoke(jti, sub, reason, tokenBearer)` com decisão de forma de revogar no service, extração de `sub`, validação de titular; verificar teste unitário.
  - **Depende de:** 3.1
- [x] 3.5 Implementar método `status(jti, tokenBearer)` com extração de `sub`, `findByJti` via port/registry, validação de titular, retorno de `JwtTokenDTO`; verificar teste unitário.
  - **Depende de:** 3.1
- [x] 3.6 Implementar método `list(SearchRequestDTO request, tokenBearer)` com extração de `sub`, `port.findAll(request)` forçando sub=titular (sem roles, sem Specification no controller), retorno de `Page<JwtTokenDTO>`; verificar teste unitário.
  - **Depende de:** 3.1
- [x] 3.7 Anotar métodos do service com `@Transactional`/`@TransactionalReadOnly` (mover do controller); verificar compilação.
  - **Depende de:** 3.2, 3.3, 3.5, 3.6

## 4. Refatoração do controller (depende do service)

- [x] 4.1 Alterar construtor de `TokenManagementController` para receber apenas `JwtTokenManagementUseCase`; remover `JwtCoreManager`, `JwtTokenRegistryService`, `JwtTokenRecordRepository`, `JwtTokenRevocationService`, `JwtTokenRotationService`; verificar compilação do módulo rest.
  - **Depende de:** 1.1, 3.1
- [x] 4.2 Refatorar endpoint `/refresh` para delegar a `service.refresh(...)` passando o token Bearer; verificar compilação e teste de controller.
  - **Depende de:** 4.1, 3.2
- [x] 4.3 Refatorar endpoint `/revoke` para delegar a `service.revoke(...)` passando o token Bearer; verificar compilação e teste de controller.
  - **Depende de:** 4.1, 3.3
- [x] 4.4 Refatorar endpoint `/{jti}/status` para delegar a `service.status(...)` passando o token Bearer; verificar compilação e teste de controller.
  - **Depende de:** 4.1, 3.5
- [x] 4.5 Endpoint `list` removido; `findAll` herdado do `DefaultBaseController` é usado (filtrado por titular no service); verificar compilação e teste de controller.
  - **Depende de:** 4.1, 3.6
- [x] 4.6 Remover `isAdmin()`, `exigeTitularOuAdmin`, mapeamento entidade->DTO e imports de `SimpleGrantedAuthority`/`AccessDeniedException`/`repository`/`JwtCoreManager`/`Specification`; verificar compilação.
  - **Depende de:** 4.2, 4.3, 4.4, 4.5

## 5. Testes e validação

- [x] 5.1 Reescrever `TokenManagementControllerTest` para mockar `JwtTokenManagementUseCase` e autorização por titular (sem admin bypass); verificar que todos os testes do controller passam.
  - **Depende de:** 4.6
- [x] 5.2 Criar `JwtTokenManagementServiceTest` cobrindo refresh/revoke/status/list, extração de sub via JwtCoreManager e autorização por titular; verificar cobertura.
  - **Depende de:** 3.7
- [x] 5.3 Executar `mvn test` em `ia-core-security-service` e `ia-core-rest`; verificar que todos os testes passam.
  - **Depende de:** 5.1, 5.2

## Hierarquia de dependência

```
0.1 → 0.2 → 1.1
2.1 → 2.2 → 2.3
0.2 → 3.1
1.1 → 3.1
2.1 → 3.1
3.1 → {3.2, 3.3, 3.5, 3.6} → 3.7
3.1 → 4.1 → {4.2, 4.3, 4.4, 4.5} → 4.6
4.6 → 5.1
3.7 → 5.2
5.1, 5.2 → 5.3
```

## Workflow follow-up

- Archive the change after review requirements are satisfied.
- Verify the archived result.