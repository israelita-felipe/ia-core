# Design: Padronização de Ports and Adapters no ia-core

## 1. Contexto

Este documento detalha o design arquitetural para padronizar Ports and Adapters (Hexagonal Architecture) no ia-core, expandindo além do eixo de persistência já implementado.

## 2. Decisões de Arquitetura

### D-01: ADR dedicado a Ports and Adapters

**Decisão**: Criar `ADR-104: Ports and Adapters (Hexagonal Architecture)` documentando:
- Driving Ports: interfaces `*UseCase` no `*-service-model`
- Driven Ports: interfaces `*RepositoryPort` no `*-service`
- Driving Adapters: controllers REST, `*UseCaseFeignAdapter` na view
- Driven Adapters: `*JpaRepositoryAdapter`, adapters de saída para sistemas externos
- Regra de dependência: dependências apontam para dentro

**Rationale**: ADR-067 adota Clean Architecture mas menciona Hexagonal como alternativa rejeitada sem justificativa aprofundada. Um ADR dedicado padroniza o uso dos conceitos.

**Consequência**: Todas as mudanças de Ports/Adapters devem referenciar este ADR.

---

### D-02: RepositoryPort com métodos de negócio por domínio

**Decisão**: Cada `*RepositoryPort` deve expor métodos de negócio específicos, não apenas CRUD genérico.

```java
public interface UserRepositoryPort extends RepositoryPort<User, Long> {
    Optional<User> findByUserCode(String userCode);
    Optional<User> findByEmail(String email);
    List<User> findAtivos();
    boolean existsByUserCode(String userCode);
}
```

**Rationale**: O arXiv 2512.08657 afirma que Ports devem ser específicos e agnósticos, fornecendo apenas o necessário ao core. Ports genéricos (apenas CRUD) não encapsulam regras de domínio.

**Consequência**: Services podem usar RepositoryPort sem conhecer JPA, e consultas de domínio ficam encapsuladas no port.

---

### D-03: Services injetam RepositoryPort, não Repository JPA

**Decisão**: Substituir injeção de `*Repository` (Spring Data JPA) por `*RepositoryPort` nos services mapeados (23 pontos de injeção em ~18 classes).

```java
// ANTES
private final UserRepository userRepository;

// DEPOIS
private final UserRepositoryPort userRepositoryPort;
```

**Rationale**: Regra de dependência inward (Clean Architecture). Domain/Service não deve conhecer infraestrutura JPA.

**Consequência**: Testes de service podem mockar `*RepositoryPort` sem banco de dados.

---

### D-04: View Manager consome UseCase (não implementa)

**Decisão**: View Managers devem injetar `*UseCase` via construtor, não declarar `implements *UseCase`.

```java
// ANTES (incorreto)
public class UserManager implements UserUseCase {
    public void changePassword(...) { getClient().changePassword(...); }
}

// DEPOIS (correto)
public class UserManager {
    private final UserUseCase userUseCase;
    public UserManager(UserManagerConfig config, UserUseCase userUseCase) { ... }
    public void changePassword(...) { userUseCase.changePassword(...); }
}
```

**Rationale**: O Manager não executa lógica de negócio; apenas valida UI e delega. Implementar o port cria falso contrato.

**Consequência**: View fica desacoplada da implementação (local ou remota).

---

### D-05: Adapter de entrada intermediário (`*UseCaseFeignAdapter`)

**Decisão**: Criar classe `@Component` (não `@FeignClient`) que implemente `*UseCase` delegando para o `@FeignClient`.

```java
@Component
public class UserUseCaseFeignAdapter implements UserUseCase {
    private final UserClient userClient;
    public UserDTO save(UserDTO dto) throws ServiceException {
        return userClient.save(dto);
    }
}
```

**Rationale**: O `@FeignClient` não pode implementar `*UseCase` diretamente devido a incompatibilidades:
- Exceções verificadas (`ServiceException`) não declaradas no Client
- Métodos sem anotação HTTP quebram o proxy Feign
- Conflito de tipos genéricos

**Consequência**: Caixa preta entre view e API. Se REST for removido, basta trocar a implementação injetada.

---

### D-06: DefaultBaseController aceita BaseUseCase

**Decisão**: Alterar `DefaultBaseController` para receber `BaseUseCase<T, D>` (interface) em vez de `BaseService<T, D>` (classe concreta).

```java
public abstract class DefaultBaseController<T extends BaseEntity, D extends DTO<?>>
    extends AbstractBaseController<T, D> {
    public DefaultBaseController(BaseUseCase<T, D> useCase) {
        super(Objects.requireNonNull(useCase, "UseCase não pode ser nulo"));
    }
}
```

**Rationale**: Controller deve depender do contrato (UseCase), não da implementação concreta (Service).

**Consequência**: Precisa criar interface `BaseUseCase<T, D>` como base dos `*UseCase`.

---

### D-07: Testes ArchUnit para regra de dependência inward

**Decisão**: Adicionar testes de arquitetura em cada módulo afetado.

```java
@ArchTest
public static void serviceShouldNotDependOnInfrastructure(JavaClasses classes) {
    rule()
        .classes().that().haveNameMatching(".*Service.*")
        .and().resideInAPackage("com.ia.core..service..")
        .should().notDependOnClassesThat().resideInAPackage("com.ia.core..infrastructure..")
        .check(classes);
}
```

**Rationale**: O arXiv 2512.04273 demonstra que, sem linting arquitetural, 80% dos serviços violam Ports and Adapters.

**Consequência**: CI bloqueia commits que introduzam dependências fora da regra inward.

---

## 3. Modelo de Pacotes

| Camada | Pacote | Exemplo |
|--------|--------|---------|
| Driving Port | `com.ia.core.security.service.model.user` | `UserUseCase` |
| Driven Port | `com.ia.core.security.service.user.port` | `UserRepositoryPort` |
| Driven Adapter | `com.ia.core.security.service.user.adapter` | `UserJpaRepositoryAdapter` |
| Driving Adapter (view) | `com.ia.core.security.view.user.adapter` | `UserUseCaseFeignAdapter` |
| Driving Adapter (view client) | `com.ia.core.security.view.user` | `UserClient` (@FeignClient) |
| View Manager | `com.ia.core.security.view.user` | `UserManager` |

---

## 4. Fluxo de Caixa Preta

```
View (Vaadin)
  └── UserManager  ← injeta UserUseCase
        └── UserUseCase  ← contrato comum
              ├─ UserService (local: lógica real + UserRepositoryPort → JPA)
              └── UserUseCaseFeignAdapter (remoto: UserClient Feign → HTTP → REST)
```

**Caixa preta**: `[UserClient → HTTP → REST Controller → Service]` é abstraída pelo `UserUseCaseFeignAdapter`.

**Troca local ↔ remoto**: alterar apenas a implementação injetada no `UserManager`. Nenhuma linha do Manager muda.

---

## 5. Dependências entre Tasks

```
T-001 (ADR) → T-002 (RepositoryPort métodos) → T-003 (Service injetar Port)
                                                      ↓
T-004 (View Manager consumir) ← T-005 (UseCaseFeignAdapter) ← T-006 (DefaultBaseController)
                                                      ↓
T-007 (ArchUnit testes) ← valida todas as anteriores
```

---

## 6. Riscos e Mitigações

| Risco | Probabilidade | Impacto | Mitigação |
|-------|---------------|---------|-----------|
| Quebra de compilação em services que usam `*Repository` diretamente | Alta | Alto | Migrar um service por vez, executar `mvn compile` após cada |
| Feign Client sem anotação HTTP em métodos do UseCase | Média | Alto | Adapter intermediário trata a conversão; Client mantém anotações |
| View Manager com lógica de negócio vazando | Média | Médio | Code review + ArchUnit validar que Manager não implementa UseCase |
| DefaultBaseController mudança afeta todos controllers | Alta | Médio | Testar todos controllers após mudança; manter retrocompatibilidade se necessário |

---

## 7. Referências

- `literature-review.md` — revisão completa da literatura
- `proposal.md` — proposta da change
- `tasks.md` — tasks atômicas detalhadas
- `refs-aiup.md` — referências aos artefatos AIUP canônicos
- ADR-067: Clean Architecture
- ADR-092: Data Mapper
- ADR-093: Repository
- ADR-074: Adapter
- arXiv 2512.04273: erosão arquitetural sem linting
- arXiv 2512.08657: Ports específicos, adapters finos
- arXiv 2607.06471: Hexagonal em 11.91% dos repositórios DDD

## Análise de refinamento (2026-12-22)

### UseCase no ManagerConfig, não no Manager
Levantamento completo (2026-12-22):
- `MensagemManager`: recebe `MensagemUseCase` no construtor junto do config.
- `AgentSessionManager`: recebe `AgentSessionUseCase`, **não é bean Spring** (sem `@Service`/`@Component`) e só é referenciado pelo próprio teste.
- `DefaultBaseManager<D>` (base): implementa `CrudUseCase<D>` diretamente - caso estrutural não coberto pelo levantamento inicial.
- Nenhum `*ManagerConfig` (incluindo as bases) guarda `*UseCase`.

Decisão: mover o UseCase para o `*ManagerConfig` correspondente; criar `AgentSessionManagerConfig` ou remover o manager sem consumidor; avaliar a remoção de `CrudUseCase` da base do manager.

### `BaseService`/`HasRepository` apontando para port
`BaseService.getRepository()` e `HasRepository.getRepository()` retornam `BaseEntityRepository<T>` (JPA). Uso atual em main:
`findById` (4), `findAll` (4), `registerTransactionSynchronization` (2), `save`, `deleteById`, `count` e consultas de domínio (`findByUserId`, `findByOperacao`, `findByOperationTimestampBetween`, `findByIdExterno`, `findAllActiveWithPeriodicidade`, `existsByName`).

Estratégia:
1. `RepositoryPort<T, ID>` recebe as operações genéricas necessárias (incluindo busca por `SearchRequestDTO` e `registerTransactionSynchronization` com default via `TransactionSynchronizationManager`).
2. `HasRepository`/`BaseService` passam a declarar `<R extends RepositoryPort<T, Long>> R getRepository();`.
3. As consultas de domínio saem de `getRepository()` e passam a usar o `*RepositoryPort` específico do módulo (já existentes após a Fase 1/2).
4. `BaseEntityRepository` permanece apenas dentro dos adapters JPA.

### Cliente Feign acessível somente via FeignAdapter (2026-12-22)
Levantamento: `AbstractBaseManagerConfig` guarda `BaseClient<D>` e `AbstractBaseManager.getClient()` o expõe; **14 de 20** `*ManagerConfig` injetam o `*FeignClient` diretamente. Exemplo `Role`: `RoleManagerConfig(RoleClient client, ...)` e `RoleUseCaseFeignAdapter(RoleClient client)` - o mesmo cliente é injetado em dois pontos.

Alvo: o `*FeignClient` só pode ser injetado pelo `*UseCaseFeignAdapter` (implementação do `*UseCase`); `*ManagerConfig` e managers passam a consumir `*UseCase`.
Impacto: base da view (`AbstractBaseManagerConfig`, `DefaultBaseManagerConfig`, `AbstractBaseManager`, `DefaultBaseManager`), 14 configs, managers que sobrescrevem `getClient()` e criação de UseCase/FeignAdapter onde ainda não existir.

### Achado: `BaseEntityRepository` x `RepositoryPort` (2026-12-22)
Ao tentar trocar o bound (`HasRepository`/`BaseService`) para o port, `BaseEntityRepository` não pôde estender `RepositoryPort`:
- `save(T)` do port colide com `CrudRepository.save(S)` (mesma erasure; nenhum sobrescreve o outro);
- `findById(Serializable)` fica ambíguo com `findById(Object)` do `CrudRepository` (mesmo ocorrendo para `deleteById`/`existsById`).

Caminhos possíveis:
1. Alinhar as assinaturas do `RepositoryPort` às do Spring Data (perde a neutralidade do port).
2. Migrar todos os `*ServiceConfig` para receber ports (o caminho completo, que exige adapter para cada entidade e a troca do bound no mesmo passo).

Passos 1-2 já concluídos: `RepositoryPort` e `BaseEntityRepository` têm busca por `SearchRequest`, e os call sites de `ListBaseService`, `CountBaseService`, `FindSecuredBaseService` e `DeleteSecuredBaseService` foram migrados.

### Troca completa `BaseClient` → `BaseUseCase` na view (2026-12-22, aprovada)
Escopo: `ia-core-view` (base) e as views de security, communication, quartz, llm e flyway.

Estratégia (sem camada adicional - o `*UseCaseFeignAdapter` já é o adaptador):
1. Trocar `AbstractBaseManagerConfig`/`DefaultBaseManagerConfig`/`DefaultSecuredViewBaseMangerConfig` para `BaseUseCase<?, D>` e expor `getUseCase()`.
2. Ajustar as interfaces base de manager (`SaveBaseManager`, `FindBaseManager`, `ListBaseManager`, `CountBaseManager`, `DeleteBaseManager`) para consumir `getUseCase()` diretamente.
3. Ajustar os 17 `*ManagerConfig` (client → UseCase) e os `getClient()` sobrescritos nos managers.
4. Declarar nos `*UseCase` os métodos custom hoje chamados via client pelos managers.
5. Manter `BaseClient`/`DefaultBaseClient` apenas como declarações Feign usadas pelos `*UseCaseFeignAdapter` (nenhum config/manager os consome).
6. Atualizar os testes das views e validar o reactor.

Risco: o reactor fica não compilável durante a troca; a mitigação é executar tudo em uma única rodada e validar build + gate ao final.
