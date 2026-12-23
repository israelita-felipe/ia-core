# Specification: Ports and Adapters (Hexagonal Architecture) no ia-core

## 1. Contexto

O framework ia-core adota Clean Architecture (ADR-067) com separação em camadas (Model, Service, REST, View). Já possui Ports e Adapters de persistência (Driven Ports `*RepositoryPort` e Driven Adapters `*JpaRepositoryAdapter`), mas os conceitos de Hexagonal Architecture estão subexplorados nas demais camadas.

Este spec define a padronização completa de Ports and Adapters para:
- Driving Ports (`*UseCase`) como contrato de casos de uso de negócio.
- Driven Ports (`*RepositoryPort`) com métodos de negócio por domínio.
- Driving Adapters (controllers REST, adapters de entrada intermediários na view).
- Driven Adapters (JPA adapters, adapters de saída para sistemas externos).

## 2. Diagrama de Dependência

```mermaid
graph TB
    subgraph View Layer (ia-core-*-view)
        VM[View Managers]:::view
        UFA[UseCaseFeignAdapter]:::adapter
        FC[@FeignClient]:::adapter
    end

    subgraph API/REST Layer (ia-core-*-rest)
        RC[REST Controllers]:::adapter
    end

    subgraph Service Layer (ia-core-*-service)
        UC[*UseCase]:::port
        SVC[Services]:::service
        RP[*RepositoryPort]:::port
    end

    subgraph Infrastructure Layer (ia-core-*-model, JPA)
        JA[*JpaRepositoryAdapter]:::adapter
        JR[*Repository]:::infra
        DB[(Database)]:::infra
    end

    VM --> UFA
    UFA --> FC
    FC -.-> RC
    RC --> UC
    UC --> SVC
    SVC --> RP
    RP --> JA
    JA --> JR
    JR --> DB

    classDef view fill:#e1f5fe,stroke:#01579b
    classDef adapter fill:#fff3e0,stroke:#e65100
    classDef port fill:#e8f5e9,stroke:#1b5e20
    classDef service fill:#f3e5f5,stroke:#4a148c
    classDef infra fill:#ffebee,stroke:#b71c1c
```

**Regra de dependência**: setas apontam para dentro. View → UseCase → Service → RepositoryPort → JpaRepositoryAdapter → JPA Repository → Database.

## 3. Contratos por Camada

### 3.1 Driving Ports (`*UseCase`)

Localização: `*-service-model/src/main/java/com/ia/core/*/service/model/*/*UseCase.java`

Contrato comum consumido tanto por View Managers quanto por REST Controllers.

```java
public interface UserUseCase extends CrudUseCase<UserDTO> {
    // Métodos de negócio específicos (além do CRUD genérico)
}
```

### 3.2 Driven Ports (`*RepositoryPort`)

Localização: `*-service/src/main/java/com/ia/core/*/service/*/port/*RepositoryPort.java`

Interface de persistência por domínio, agnóstica de JPA.

```java
public interface UserRepositoryPort extends RepositoryPort<User, Long> {
    Optional<User> findByUserCode(String userCode);
    Optional<User> findByEmail(String email);
    List<User> findAtivos();
    boolean existsByUserCode(String userCode);
}
```

### 3.3 Driven Adapters (`*JpaRepositoryAdapter`)

Localização: `*-service/src/main/java/com/ia/core/*/service/*/adapter/*JpaRepositoryAdapter.java`

Implementação JPA do Driven Port.

```java
@Component
@ConditionalOnClass(JpaRepository.class)
public class UserJpaRepositoryAdapter implements UserRepositoryPort {
    private final UserRepository jpaRepository;
    // delega para Spring Data JPA
}
```

### 3.4 Driving Adapters — View (caixa preta)

#### 3.4.1 View Manager (consome, não implementa)

```java
@Service
public class UserManager extends DefaultSecuredViewBaseManager<UserDTO> {
    private final UserUseCase userUseCase;  // injeção do contrato
    
    public UserManager(UserManagerConfig config, UserUseCase userUseCase) {
        super(config);
        this.userUseCase = userUseCase;
    }
}
```

#### 3.4.2 UseCaseFeignAdapter (implementa o port, delega para Feign)

```java
@Component
public class UserUseCaseFeignAdapter implements UserUseCase {
    private final UserClient userClient;  // @FeignClient
    
    public UserUseCaseFeignAdapter(UserClient userClient) {
        this.userClient = userClient;
    }
    
    @Override
    public UserDTO save(UserDTO toSave) throws ServiceException {
        return userClient.save(toSave);
    }
    // ... delega todos os métodos do UseCase
}
```

#### 3.4.3 Feign Client (Driving Adapter remoto)

```java
@FeignClient(name = UserClient.NOME, url = UserClient.URL)
public interface UserClient extends DefaultBaseClient<UserDTO> {
    // métodos HTTP para chamada remota
}
```

## 4. Fluxo de Caixa Preta

```
View (Vaadin)
  └── UserManager (consome UserUseCase via injeção)
        └── UserUseCase  ← contrato comum (Driving Port)
              ├─ Implementação A: UserService (local, lógica real + JPA)
              └─ Implementação B: UserUseCaseFeignAdapter (remoto, delega para UserClient Feign → HTTP → REST → Controller → Service)
```

Se a camada REST for removida, basta trocar a implementação injetada no Manager. O Manager não muda.

## 5. Mudanças por Módulo

### 5.1 ia-core-security-service

| Arquivo | Mudança |
|---------|---------|
| `UserRepositoryPort.java` | Adicionar `findByUserCode`, `findByEmail`, `findAtivos`, `existsByUserCode` |
| `RoleRepositoryPort.java` | Adicionar métodos de negócio |
| `PrivilegeRepositoryPort.java` | Adicionar métodos de negócio |
| `LogOperationRepositoryPort.java` | Adicionar métodos de negócio |
| `CoreJwtAuthenticationService.java` | Substituir `UserRepository`, `PrivilegeRepository` por `UserRepositoryPort`, `PrivilegeRepositoryPort` |
| `DefaultFunctionalityManager.java` | Substituir `PrivilegeRepository` por `PrivilegeRepositoryPort` |
| `LgpdErasureService.java` | Substituir repositories JPA por RepositoryPorts |
| `LgpdAccessService.java` | Substituir repository JPA por RepositoryPort |
| `LgpdConsentService.java` | Substituir repository JPA por RepositoryPort |
| `LgpdRetentionScheduler.java` | Substituir repository JPA por RepositoryPort |
| `RevocationPropagationService.java` | Substituir repository JPA por RepositoryPort |

### 5.2 ia-core-security-view

| Arquivo | Mudança |
|---------|---------|
| `UserManager.java` | Remover `implements UserUseCase`, injetar `UserUseCase` |
| `RoleManager.java` | Remover `implements RoleUseCase`, injetar `RoleUseCase` |
| `PrivilegeManager.java` | Remover `implements PrivilegeUseCase`, injetar `PrivilegeUseCase` |
| `UserUseCaseFeignAdapter.java` | **NOVO** — implementa `UserUseCase`, delega para `UserClient` |
| `RoleUseCaseFeignAdapter.java` | **NOVO** — implementa `RoleUseCase`, delega para `RoleClient` |
| `PrivilegeUseCaseFeignAdapter.java` | **NOVO** — implementa `PrivilegeUseCase`, delega para `PrivilegeClient` |

### 5.3 ia-core-communication-service

| Arquivo | Mudança |
|---------|---------|
| `MensagemRepositoryPort.java` | Adicionar métodos de negócio |
| `GrupoContatoRepositoryPort.java` | Adicionar métodos de negócio |
| `ModeloMensagemRepositoryPort.java` | Adicionar métodos de negócio |
| `ContatoMensagemRepositoryPort.java` | Adicionar métodos de negócio |
| `MensagemBatchProcessor.java` | Substituir repositories JPA por RepositoryPorts |
| `MensagemServiceConfig.java` | Substituir repositories JPA por RepositoryPorts |
| `WebhookEventListener.java` | Substituir repository JPA por RepositoryPort |

### 5.4 ia-core-communication-view

| Arquivo | Mudança |
|---------|---------|
| `MensagemManager.java` | Remover `implements MensagemUseCase`, injetar `MensagemUseCase` |
| `GrupoContatoManager.java` | Remover `implements GrupoContatoUseCase`, injetar `GrupoContatoUseCase` |
| `ModeloMensagemManager.java` | Remover `implements ModeloMensagemUseCase`, injetar `ModeloMensagemUseCase` |
| `ContatoMensagemManager.java` | Remover `implements ContatoMensagemUseCase`, injetar `ContatoMensagemUseCase` |
| `MensagemUseCaseFeignAdapter.java` | **NOVO** — implementa `MensagemUseCase`, delega para `MensagemClient` |
| `GrupoContatoUseCaseFeignAdapter.java` | **NOVO** — implementa `GrupoContatoUseCase`, delega para `GrupoContatoClient` |
| `ModeloMensagemUseCaseFeignAdapter.java` | **NOVO** — implementa `ModeloMensagemUseCase`, delega para `ModeloMensagemClient` |
| `ContatoMensagemUseCaseFeignAdapter.java` | **NOVO** — implementa `ContatoMensagemUseCase`, delega para `ContatoMensagemClient` |

### 5.5 ia-core-llm-service

| Arquivo | Mudança |
|---------|---------|
| `LlmSessionService.java` | Substituir `LlmSessionRepository`, `AgenteRepository` por RepositoryPorts |
| `LlmAgentService.java` | Substituir `AgenteRepository`, `SkillRepository` por RepositoryPorts |
| `OntologiaSessaoService.java` | Substituir `LlmSessionRepository` por RepositoryPort |

### 5.6 ia-core-llm-view

| Arquivo | Mudança |
|---------|---------|
| `AgentSessionManager.java` | Remover `implements AgentSessionUseCase`, injetar `AgentSessionUseCase` |
| `AgentSessionUseCaseFeignAdapter.java` | **NOVO** — implementa `AgentSessionUseCase`, delega para `AgentSessionClient` |

### 5.7 ia-core-rest

| Arquivo | Mudança |
|---------|---------|
| `DefaultBaseController.java` | Aceitar `BaseUseCase<T, D>` em vez de `BaseService<T, D>` (interface base) |

### 5.8 Testes ArchUnit (todos os módulos afetados)

| Arquivo | Conteúdo |
|---------|----------|
| `ArchitectureDependencyTest.java` | Verificar que services não importam classes de infraestrutura (JPA, Spring MVC, Vaadin) |
| `PortAdapterComplianceTest.java` | Verificar que `*RepositoryPort` não importam `*Repository` ou classes JPA |
| `UseCaseImplementationTest.java` | Verificar que View Managers não implementam `*UseCase` |

## 6. Critérios de Aceite

1. ADR-104 criado e aprovado.
2. Todos os 14 services injetam `*RepositoryPort` em vez de `*Repository`.
3. Todos os `*RepositoryPort` têm ≥2 métodos de negócio específicos por domínio.
4. Nenhum View Manager declara `implements *UseCase`.
5. Cada domínio tem um `*UseCaseFeignAdapter` implementando `*UseCase` delegando para `@FeignClient`.
6. Testes ArchUnit passam (dependência inward enforced).
7. `mvn test -pl <modulo>` passa em todos os módulos afetados.
8. Cobertura JaCoCo ≥85% nos módulos alterados.
