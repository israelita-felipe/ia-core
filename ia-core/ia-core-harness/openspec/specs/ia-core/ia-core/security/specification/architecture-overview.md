# Architecture Overview - ia-core-security* Modules

## Module Structure

The ia-core-security subsystem consists of four main modules following the ia-core layered architecture:

```
┌─────────────────────────────────────────────────────────────┐
│                    ia-core-security-view                     │
│                  (Vaadin UI Layer)                           │
│  - LoginView, User Management, Role Management               │
│  - AuthenticationManager, AuthorizationManager               │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│              ia-core-security-service-model                  │
│                   (DTO Layer)                                │
│  - UserDTO, RoleDTO, PrivilegeDTO                           │
│  - AuthenticationResponseDTO, LogOperationDTO               │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│                ia-core-security-service                      │
│                (Business Logic Layer)                        │
│  - AuthenticationService, AuthorizationManager              │
│  - ContextProvider, SecuredBaseService                      │
│  - JwtAuthenticationService                                  │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│                ia-core-security-model                       │
│                 (Domain Model Layer)                        │
│  - User, Role, Privilege                                    │
│  - JwtManager, AuthenticationRequest/Response               │
│  - Security Exceptions                                       │
└─────────────────────────────────────────────────────────────┘
```

## Module Dependencies

```mermaid
graph TD
    A[ia-core-security-view] --> B[ia-core-security-service-model]
    B --> C[ia-core-security-service]
    C --> D[ia-core-security-model]
    C --> E[ia-core-service]
    D --> F[ia-core-model]
    A --> G[ia-core-view]
    C --> H[ia-core-rest]

    style A fill:#e1f5ff
    style B fill:#fff4e1
    style C fill:#ffe1e1
    style D fill:#e1ffe1
```

## Core Domain Entities

### Entity Relationship Diagram

```mermaid
erDiagram
    USER ||--o{ USER_PRIVILEGE : "has"
    USER }o--o{ ROLE : "belongs to"
    ROLE ||--o{ ROLE_PRIVILEGE : "has"
    PRIVILEGE ||--o{ PRIVILEGE_CONTEXT : "contains"
    ROLE_PRIVILEGE }o--|| PRIVILEGE : "references"
    USER_PRIVILEGE }o--|| PRIVILEGE : "references"

    USER {
        uuid id PK
        string user_name UK
        string user_code UK
        string password
        boolean enabled
        boolean account_not_expired
        boolean account_not_locked
        boolean credentials_not_expired
    }

    ROLE {
        uuid id PK
        string name
    }

    PRIVILEGE {
        uuid id PK
        string name UK
        privilege_type type
    }

    ROLE_PRIVILEGE {
        uuid id PK
        uuid role_id FK
        uuid privilege_id FK
        operation operation
        string context
    }

    USER_PRIVILEGE {
        uuid id PK
        uuid user_id FK
        uuid privilege_id FK
        operation operation
        string context
    }

    PRIVILEGE_CONTEXT {
        uuid privilege_id FK
        string context
    }
```

## Key Components by Module

### ia-core-security-model

**Domain Entities:**
- `User` - User account with authentication status
- `Role` - Role/group for RBAC
- `Privilege` - Granular permission with context support
- `RolePrivilege` - Junction entity for role-privilege mapping
- `UserPrivilege` - Junction entity for user-privilege mapping

**Authentication:**
- `JwtManager` - Interface for JWT token operations
- `JwtCoreManager` - JWT implementation
- `AuthenticationRequest` - Login request DTO
- `AuthenticationResponse` - Login response with tokens
- `TokenValidationResult` - Token validation status

**Authorization:**
- `PrivilegeType` - SYSTEM, FUNCTIONAL, DATA
- `Operation` - CRUD operations
- `OperationEnum` - CREATE, READ, UPDATE, DELETE
- `PrivilegeOperation` - Combined privilege+operation
- `PrivilegeOperationContext` - Context-aware privilege

**Exceptions:**
- `SecurityException` - Base security exception
- `AuthenticationException` - Authentication failures
- `AccessDeniedException` - Authorization failures
- `InvalidTokenException` - Invalid JWT tokens
- `TokenExpiredException` - Expired JWT tokens
- `UserNotFoundException` - User not found

**Logging:**
- `LogOperation` - Audit log for security operations

### ia-core-security-service

**Authentication:**
- `AuthenticationService<R>` - Generic authentication interface
- `CoreJwtAuthenticationService` - JWT-based authentication implementation
- `JwtAuthenticationService` - JWT authentication service

**Authorization:**
- `CoreAuthorizationManager` - Base authorization manager
- `HasAuthorizationManager` - Has-based authorization
- `CoreSecurityAuthorizationManager` - Security authorization interface

**Context Management:**
- `ContextProvider<T>` - Interface for context providers
- `ContextRegistry` - Registry of context providers
- `AbstractContextProvider` - Base context provider implementation

**Secured Services:**
- `AbstractSecuredBaseService` - Base secured service
- `CrudSecuredBaseService` - CRUD with security
- `FindSecuredBaseService` - Find operations with security
- `SaveSecuredBaseService` - Save operations with security
- `DeleteSecuredBaseService` - Delete operations with security
- `ListSecuredBaseService` - List operations with security
- `CountSecuredBaseService` - Count operations with security

**Configuration:**
- `SecurityConfigurationProvider` - Security configuration
- `SecurityProperties` - Security properties
- `SecurityPropertiesConstants` - Security constants
- `CoreSecurityServiceConfiguration` - Spring configuration

**Adapters:**
- `UserJpaRepositoryAdapter` - JPA adapter for User
- `RoleJpaRepositoryAdapter` - JPA adapter for Role
- `PrivilegeJpaRepositoryAdapter` - JPA adapter for Privilege

**Validation:**
- `SecurityConfigurationValidator` - Validates security configuration

### ia-core-security-service-model

**DTOs:**
- `UserDTO` - User data transfer
- `RoleDTO` - Role data transfer
- `PrivilegeDTO` - Privilege data transfer
- `RolePrivilegeDTO` - Role-privilege mapping
- `PrivilegeOperationDTO` - Privilege operation
- `PrivilegeOperationContextDTO` - Context-aware privilege

**Authentication DTOs:**
- `JwtAuthenticationResponseDTO` - JWT response
- `LoginTranslator` - Login translation

**Authorization:**
- `CoreSecurityAuthorizationManager` - Authorization manager model
- `FunctionalityManager` - Functionality management
- `FunctionalityMapper` - Functionality mapping

**Context:**
- `ContextDefinition<T>` - Context definition

**Logging:**
- `LogOperationDTO` - Log operation data
- `LogOperationDetailsDTO` - Log operation details
- `LogOperationSearchRequestDTO` - Log search request
- `OperationItemDetailsDTO` - Operation item details

**Translators:**
- `RoleTranslator`, `PrivilegeTranslator`, `UserTranslator`
- `PrivilegeOperationTranslator`, `RolePrivilegeTranslator`
- `LogOperationTranslator`, `PrivilegeOperationContextTranslator`

**Use Cases:**
- `RoleUseCase`, `PrivilegeUseCase`, `UserUseCase`

### ia-core-security-view

**Authentication:**
- `AuthenticationManager` - Authentication management interface
- `DefaultAuthenticationManager` - Default authentication implementation
- `AuthenticationDetails` - Authentication details
- `AuthenticationBaseClient` - Base authentication client
- `JwtUserProvider` - JWT user provider
- `TokenRefreshManager` - Token refresh management

**Authorization:**
- `CoreSecurityViewAuthorizationManager` - View authorization
- `CoreViewAuthorizationManager` - Core view authorization
- `ViewAcessDecisionResolver` - View access decision

**Components:**
- `LoginView` - Login screen
- `LoginViewModel` - Login view model
- `LoginViewModelConfig` - Login view configuration

**Layout:**
- `SecuredLayoutView` - Secured layout
- `SecuredLayoutViewModel` - Secured layout view model
- `HasUserAuthentication` - User authentication marker
- `SecuredMenuView` - Secured menu

**Functionality:**
- `DefaultViewFunctionalityManager` - View functionality management

**Log Operation:**
- `LogOperationClient` - Log operation client
- `LogOperationManager` - Log operation manager
- `LogOperationFormView` - Log operation form
- `AuditOperationListView` - Audit log list

**Configuration:**
- `CoreSecurityViewConfiguration` - View security configuration
- `ViewPasswordEncoder` - View password encoder

## Security Architecture Layers

```mermaid
graph TB
    subgraph "Presentation Layer"
        A[LoginView]
        B[SecuredLayoutView]
        C[User Management UI]
    end

    subgraph "View Security"
        D[AuthenticationManager]
        E[ViewAuthorizationManager]
        F[TokenRefreshManager]
    end

    subgraph "Service Layer"
        G[AuthenticationService]
        H[AuthorizationManager]
        I[ContextProvider]
        J[SecuredBaseService]
    end

    subgraph "Domain Layer"
        K[User Entity]
        L[Role Entity]
        M[Privilege Entity]
        N[JwtManager]
    end

    subgraph "Infrastructure"
        O[JPA Repositories]
        P[PasswordEncoder]
        Q[JWT Library]
    end

    A --> D
    B --> E
    C --> E
    D --> G
    E --> H
    F --> G
    G --> N
    G --> P
    H --> I
    H --> K
    H --> L
    H --> M
    J --> H
    J --> O
    N --> Q

    style D fill:#ffe1e1
    style E fill:#ffe1e1
    style H fill:#ffe1e1
    style I fill:#ffe1e1
```

## Thread-Local Authorization State

The authorization system uses `InheritableThreadLocal` to maintain CRUD operation permissions per thread:

```mermaid
graph LR
    A[Thread Start] --> B[AuthorizationManager]
    B --> C[setCreateEnabled]
    B --> D[setReadEnabled]
    B --> E[setUpdateEnabled]
    B --> F[setDeleteEnabled]

    C --> G[ThreadLocal&lt;Boolean&gt;]
    D --> H[ThreadLocal&lt;Boolean&gt;]
    E --> I[ThreadLocal&lt;Boolean&gt;]
    F --> J[ThreadLocal&lt;Boolean&gt;]

    G --> K[isCreateEnabled]
    H --> L[isReadEnabled]
    I --> M[isUpdateEnabled]
    J --> N[isDeleteEnabled]

    K --> O[Authorization Decision]
    L --> O
    M --> O
    N --> O

    style G fill:#ffcccc
    style H fill:#ffcccc
    style I fill:#ffcccc
    style J fill:#ffcccc
```

**Security Concern:** Thread-local state can leak between thread pools and async operations.

## Security Context Flow

```mermaid
sequenceDiagram
    participant UI as Vaadin View
    participant Auth as AuthenticationManager
    participant Service as SecuredService
    participant Authz as AuthorizationManager
    participant Context as ContextProvider
    participant DB as Database

    UI->>Auth: authenticate(credentials)
    Auth->>Service: validate user
    Service->>DB: query user
    DB-->>Service: user data
    Service-->>Auth: user authenticated
    Auth-->>UI: JWT token

    UI->>Service: perform operation
    Service->>Authz: check authorization
    Authz->>Context: get context values
    Context->>DB: query context data
    DB-->>Context: context values
    Context-->>Authz: resolved context
    Authz->>Authz: evaluate privileges
    Authz-->>Service: authorized/denied
    Service->>DB: execute operation
    DB-->>Service: result
    Service-->>UI: response
```

## Key Design Patterns

1. **Layered Architecture** - Clear separation between view, service, and model layers
2. **Repository Pattern** - JPA adapters abstract database access
3. **Strategy Pattern** - Multiple authentication strategies (JWT)
4. **Template Method** - AbstractSecuredBaseService defines security template
5. **Registry Pattern** - ContextRegistry for context providers
6. **Thread-Local Pattern** - InheritableThreadLocal for authorization state
7. **Builder Pattern** - DTOs use Lombok @Builder
8. **Adapter Pattern** - JPA adapters adapt entities to services

## Security Concerns Summary

1. **Thread-Local State** - Authorization state in ThreadLocal can leak
2. **JWT Security** - Token validation and secret key management
3. **Context Injection** - Dynamic context resolution needs validation
4. **Privilege Escalation** - Role and privilege assignment needs controls
5. **Password Storage** - Password hashing and verification
6. **SQL Injection** - JPA queries need parameterization
7. **Authorization Bypass** - All operations must check authorization
8. **Concurrent Access** - Thread-local state in concurrent scenarios
