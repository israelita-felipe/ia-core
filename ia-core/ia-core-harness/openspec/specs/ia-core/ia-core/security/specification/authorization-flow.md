# Authorization Flow Specification

## Overview

The authorization system in ia-core-security* implements a privilege-based access control (PBAC) with context-aware authorization. The system uses:

- **Privilege-based authorization** - Granular permissions with operations
- **Role-based authorization** - Groups of privileges assigned to roles
- **Context-aware authorization** - Dynamic context resolution for data-level security
- **Thread-local authorization state** - CRUD operation permissions per thread
- **Functionality-based authorization** - High-level functionality permissions

## Authorization Components

### Key Classes

**Authorization Managers:**
- `CoreAuthorizationManager` - Base authorization manager with thread-local state
- `HasAuthorizationManager` - Has-based authorization
- `CoreSecurityAuthorizationManager` - Security authorization interface
- `CoreSecurityViewAuthorizationManager` - View-layer authorization
- `CoreViewAuthorizationManager` - Core view authorization

**Secured Services:**
- `AbstractSecuredBaseService` - Base secured service
- `CrudSecuredBaseService` - CRUD with security
- `FindSecuredBaseService` - Find operations with security
- `SaveSecuredBaseService` - Save operations with security
- `DeleteSecuredBaseService` - Delete operations with security
- `ListSecuredBaseService` - List operations with security
- `CountSecuredBaseService` - Count operations with security

**Privilege Model:**
- `Privilege` - Granular permission with context
- `PrivilegeType` - SYSTEM, USER (with operation sets)
- `PrivilegeOperation` - Privilege + operation combination
- `PrivilegeOperationContext` - Context-aware privilege
- `RolePrivilege` - Role-privilege mapping
- `UserPrivilege` - User-privilege mapping

**Context Management:**
- `ContextProvider<T>` - Interface for context providers
- `ContextRegistry` - Registry of context providers
- `AbstractContextProvider` - Base context provider implementation
- `ContextDefinition<T>` - Context definition

## Authorization Flow Diagrams

### Authorization Decision Flow

```mermaid
flowchart TD
    A[Start: Authorization Check] --> B{User Authenticated?}
    B -->|No| C[Deny Access]
    B -->|Yes| D[Extract User from JWT]
    D --> E[Get User Privileges]
    E --> F[Get Role Privileges]
    F --> G[Merge All Privileges]
    G --> H{Privilege Exists?}
    H -->|No| C
    H -->|Yes| I{Operation Allowed?}
    I -->|No| C
    I -->|Yes| J{Context Match?}
    J -->|No| C
    J -->|Yes| K[Check Thread-Local State]
    K --> L{Operation Enabled?}
    L -->|No| C
    L -->|Yes| M[Grant Access]

    style C fill:#ffcccc
    style M fill:#ccffcc
```

### Thread-Local Authorization State Flow

```mermaid
sequenceDiagram
    participant Service as SecuredService
    participant Authz as AuthorizationManager
    participant ThreadLocal as ThreadLocal&lt;Boolean&gt;
    participant Operation as Business Operation

    Service->>Authz: setCreateEnabled(true)
    Authz->>ThreadLocal: set(true)
    ThreadLocal-->>Authz: stored
    Authz-->>Service: confirmation

    Service->>Operation: execute create
    Operation->>Authz: isCreateEnabled()
    Authz->>ThreadLocal: get()
    ThreadLocal-->>Authz: true
    Authz-->>Operation: true
    Operation->>Operation: perform create
    Operation-->>Service: result

    Service->>Authz: setCreateEnabled(false)
    Authz->>ThreadLocal: set(false)
    ThreadLocal-->>Authz: stored
```

### Context-Aware Authorization Flow

```mermaid
sequenceDiagram
    participant Service as SecuredService
    participant Authz as AuthorizationManager
    participant ContextReg as ContextRegistry
    participant ContextProv as ContextProvider
    participant DB as Database

    Service->>Authz: check authorization with context
    Authz->>Authz: extract privilege context
    Authz->>ContextReg: getContextProvider(contextName)
    ContextReg-->>Authz: ContextProvider
    Authz->>ContextProv: getContextValues(filter)
    ContextProv->>DB: query context data
    DB-->>ContextProv: context values
    ContextProv-->>Authz: resolved context
    Authz->>Authz: evaluate privilege against context
    Authz->>Authz: check operation permission
    Authz-->>Service: authorization decision
```

### CRUD Operation Authorization Flow

```mermaid
flowchart TD
    A[Service Method Called] --> B{Operation Type}
    B -->|CREATE| C[Check isCreateEnabled]
    B -->|READ| D[Check isReadEnabled]
    B -->|UPDATE| E[Check isUpdateEnabled]
    B -->|DELETE| F[Check isDeleteEnabled]

    C --> G{Thread-Local State}
    D --> G
    E --> G
    F --> G

    G -->|false| H[Throw AccessDeniedException]
    G -->|true| I[Check User Privileges]

    I --> J{Has Privilege?}
    J -->|No| H
    J -->|Yes| K{Has Operation?}

    K -->|No| H
    K -->|Yes| L{Context Valid?}

    L -->|No| H
    L -->|Yes| M[Execute Operation]

    style H fill:#ffcccc
    style M fill:#ccffcc
```

## Detailed Flow Specifications

### 1. Thread-Local Authorization State

**Entry Point:** `CoreAuthorizationManager`

**Implementation:**
- Uses `InheritableThreadLocal<Boolean>` for each CRUD operation
- Four thread-local variables: `createEnabled`, `readEnabled`, `updateEnabled`, `deleteEnabled`
- Default value: `false` for all operations

**Methods:**

```java
public boolean isCreateEnabled() {
    Boolean value = createEnabled.get();
    return value != null && value;
}

public void setCreateEnabled(boolean createEnabled) {
    CoreAuthorizationManager.createEnabled.set(createEnabled);
}
```

**Flow:**

1. **Service Initialization**
   - Thread-local variables initialized to `false` in static block
   - Each thread gets its own copy of the variables

2. **Authorization Setup**
   - Before executing a secured operation, service calls `setXEnabled(true)`
   - Thread-local variable set to `true` for current thread

3. **Authorization Check**
   - During operation execution, service calls `isXEnabled()`
   - Returns `true` only if thread-local variable is `true`

4. **Authorization Cleanup**
   - After operation completes, service calls `setXEnabled(false)`
   - Thread-local variable reset to `false`

**Security Concerns:**
- **CRITICAL**: Thread-local state can leak between thread pools
- **CRITICAL**: No automatic cleanup on exception
- **CRITICAL**: InheritableThreadLocal propagates to child threads (potential privilege escalation)
- **HIGH**: No validation of who can set the state (any code can call setXEnabled)
- **HIGH**: State persists across requests in thread pool if not cleaned
- **MEDIUM**: No audit logging of state changes
- **MEDIUM**: No way to query current state for debugging

### 2. Privilege-Based Authorization

**Privilege Structure:**

```
Privilege
├── name (unique identifier)
├── type (SYSTEM, USER)
└── values (Set<String> - context values)

PrivilegeOperation
├── privilege (reference to Privilege)
├── operation (CREATE, READ, UPDATE, DELETE)
└── context (Collection<PrivilegeOperationContext>)

UserPrivilege
├── user (reference to User)
├── privilege (reference to Privilege)
├── operations (Set<PrivilegeOperation>)
└── context (optional)

RolePrivilege
├── role (reference to Role)
├── privilege (reference to Privilege)
├── operations (Set<PrivilegeOperation>)
└── context (optional)
```

**Privilege Types:**

1. **SYSTEM**
   - Code: 1
   - Operations: All operations (CREATE, READ, UPDATE, DELETE)
   - Use case: Administrative privileges
   - Security: Grants full access to system functionality

2. **USER**
   - Code: 2
   - Operations: Empty set (no default operations)
   - Use case: Granular user-specific privileges
   - Security: Requires explicit operation assignment

**Authorization Flow:**

1. **Extract User from JWT**
   - Parse JWT token
   - Extract userCode from subject
   - Extract userName from claim
   - Extract functionalities from claim

2. **Load User from Database**
   - Query user by userCode
   - Load user's roles (EAGER fetch)
   - Load user's direct privileges (LAZY fetch)

3. **Collect All Privileges**
   - Get user's direct privileges (UserPrivilege)
   - Get privileges from user's roles (RolePrivilege)
   - Merge into a single set

4. **Check Privilege**
   - Search for privilege by name
   - If not found, deny access

5. **Check Operation**
   - Check if operation is in privilege's operations
   - If not found, deny access

6. **Check Context**
   - If privilege has context values
   - Check if current context matches
   - If no match, deny access

7. **Check Thread-Local State**
   - Call `isXEnabled()` for operation type
   - If false, deny access

8. **Grant Access**
   - All checks passed, allow operation

**Security Concerns:**
- **HIGH**: No caching of user privileges (performance + DoS risk)
- **HIGH**: Lazy loading of privileges can cause N+1 queries
- **MEDIUM**: No privilege inheritance hierarchy
- **MEDIUM**: No privilege expiration
- **MEDIUM**: No privilege revocation check
- **LOW**: Context matching logic not specified

### 3. Context-Aware Authorization

**Context Provider Interface:**

```java
public interface ContextProvider<T> {
    String getContextName();
    List<ContextDefinition<T>> getContextFilters();
    Page<?> getContextValues(SearchRequestDTO request);
}
```

**Context Flow:**

1. **Define Context**
   - Implement `ContextProvider<T>` for a context type
   - Register in `ContextRegistry`
   - Define context filters

2. **Resolve Context**
   - Authorization manager calls `ContextRegistry.getContextProvider(contextName)`
   - Gets context provider instance
   - Calls `getContextValues()` with search request

3. **Apply Context**
   - Context values applied to filters
   - Filters used to restrict data access
   - Only data matching context is accessible

4. **Evaluate Authorization**
   - Check if user's privilege context matches resolved context
   - If match, grant access
   - If no match, deny access

**Example Context Types:**
- Organization context (user can only access their organization's data)
- Department context (user can only access their department's data)
- Region context (user can only access their region's data)
- Tenant context (multi-tenant SaaS)

**Security Concerns:**
- **HIGH**: Context injection attacks if user input not validated
- **HIGH**: No validation of context provider registration
- **MEDIUM**: Context values not cached (performance)
- **MEDIUM**: No context hierarchy
- **LOW**: Context resolution failure handling not specified

### 4. Secured Service Authorization

**Secured Service Hierarchy:**

```
AbstractSecuredBaseService
├── CrudSecuredBaseService
│   ├── FindSecuredBaseService
│   ├── SaveSecuredBaseService
│   ├── DeleteSecuredBaseService
│   ├── ListSecuredBaseService
│   └── CountSecuredBaseService
```

**Authorization in Secured Services:**

1. **Service Configuration**
   - Service configured with `CoreAuthorizationManager`
   - Service configured with `LogOperationService`
   - Validators registered

2. **Operation Execution**
   - Before operation: Check thread-local authorization
   - Before operation: Check user privileges
   - Before operation: Check context
   - Execute operation
   - After operation: Log operation (if enabled)
   - After operation: Publish event (if configured)

3. **Authorization Check Pattern:**

```java
public D save(D dto) throws ServiceException {
    // Check thread-local state
    if (!authorizationManager.isCreateEnabled()) {
        throw new AccessDeniedException("Create operation not enabled");
    }

    // Check user privileges (implementation varies)
    // Check context (implementation varies)

    // Execute operation
    return super.save(dto);
}
```

**Security Concerns:**
- **CRITICAL**: Authorization checks can be bypassed if not called
- **HIGH**: No automatic authorization enforcement (manual checks required)
- **MEDIUM**: No authorization check on read operations by default
- **MEDIUM**: No authorization check on list operations by default
- **LOW**: No authorization check on count operations by default

### 5. Functionality-Based Authorization

**Functionality Interface:**

```java
public interface Functionality extends Comparable<Functionality> {
    String getName();
    PrivilegeType getType();
}
```

**Functionality in JWT:**

- Functionalities extracted from user's privileges
- Stored in JWT claim: `claim.functionalities`
- Collection of functionality names
- Used for coarse-grained authorization

**Authorization Flow:**

1. **Extract Functionalities from JWT**
   - Parse JWT token
   - Extract `claim.functionalities` claim
   - Get collection of functionality names

2. **Check Functionality**
   - Compare required functionality with user's functionalities
   - If match, grant access
   - If no match, deny access

**Security Concerns:**
- **MEDIUM**: Functionalities in JWT can become stale
- **MEDIUM**: No functionality hierarchy
- **LOW**: Functionality names not validated
- **LOW**: No functionality expiration

## Security Vulnerabilities Summary

### Critical Vulnerabilities

1. **Thread-Local State Leak**
   - Location: `CoreAuthorizationManager` thread-local variables
   - Issue: Thread-local state persists across requests in thread pools
   - Impact: User A's authorization state can leak to User B's request
   - Fix: Use try-finally to always reset state, or use request-scoped beans

2. **No Automatic Authorization Enforcement**
   - Location: Secured services
   - Issue: Authorization checks are manual, can be bypassed
   - Impact: Developers can forget to check authorization
   - Fix: Use AOP to enforce authorization automatically

3. **InheritableThreadLocal Privilege Escalation**
   - Location: `CoreAuthorizationManager` uses InheritableThreadLocal
   - Issue: Child threads inherit parent's authorization state
   - Impact: Async operations can inherit elevated privileges
   - Fix: Use regular ThreadLocal, or explicitly pass authorization context

### High Vulnerabilities

4. **No Privilege Caching**
   - Location: Privilege loading
   - Issue: Privileges loaded from database on every request
   - Impact: Performance degradation, DoS risk
   - Fix: Cache user privileges with TTL

5. **Lazy Loading N+1 Queries**
   - Location: User entity with LAZY fetch on privileges
   - Issue: Multiple queries to load all privileges
   - Impact: Performance degradation
   - Fix: Use JOIN FETCH or EAGER loading

6. **Context Injection Attacks**
   - Location: Context resolution
   - Issue: User input used in context queries without validation
   - Impact: SQL injection, unauthorized data access
   - Fix: Validate and sanitize all context input

7. **No Context Provider Validation**
   - Location: `ContextRegistry`
   - Issue: Any code can register context providers
   - Impact: Malicious code can register fake providers
   - Fix: Validate context provider registration

### Medium Vulnerabilities

8. **No Privilege Expiration**
   - Location: Privilege entities
   - Issue: Privileges never expire
   - Impact: Stale privileges remain valid indefinitely
   - Fix: Add expiration date to privileges

9. **No Privilege Revocation Check**
   - Location: Authorization checks
   - Issue: Privileges not revalidated after revocation
   - Impact: Revoked privileges remain valid until cache expires
   - Fix: Check privilege status on each authorization

10. **No Authorization on Read/List/Count**
    - Location: Secured services
    - Issue: Read, list, and count operations may not check authorization
    - Impact: Unauthorized data access
    - Fix: Add authorization checks to all operations

11. **No Audit Logging of Authorization**
    - Location: Authorization checks
    - Issue: Authorization decisions not logged
    - Impact: Cannot track authorization failures
    - Fix: Log all authorization decisions

12. **Stale Functionalities in JWT**
    - Location: JWT token
    - Issue: Functionalities in JWT don't reflect current privileges
    - Impact: User retains access after privileges revoked until token expires
    - Fix: Use short-lived tokens or check privileges on each request

### Low Vulnerabilities

13. **No Privilege Hierarchy**
    - Location: Privilege model
    - Issue: No inheritance between privileges
    - Impact: Difficult to manage complex privilege structures
    - Fix: Implement privilege hierarchy

14. **No Context Hierarchy**
    - Location: Context providers
    - Issue: No inheritance between contexts
    - Impact: Difficult to manage complex context structures
    - Fix: Implement context hierarchy

15. **No Functionality Hierarchy**
    - Location: Functionality model
    - Issue: No inheritance between functionalities
    - Impact: Difficult to manage complex functionality structures
    - Fix: Implement functionality hierarchy

16. **Context Resolution Failure Handling**
    - Location: Context providers
    - Issue: Failure behavior not specified
    - Impact: Inconsistent error handling
    - Fix: Define clear failure handling strategy

## Bug Hunting Checklist

### Thread-Local Authorization

- [ ] Verify thread-local state is always reset (try-finally)
- [ ] Verify thread-local state is reset on exception
- [ ] Verify thread-local state doesn't leak between requests
- [ ] Verify InheritableThreadLocal doesn't cause privilege escalation
- [ ] Verify thread-local state is not accessible from other threads
- [ ] Verify thread-local state is initialized correctly
- [ ] Verify thread-local state default values are correct

### Privilege-Based Authorization

- [ ] Verify user privileges are loaded correctly
- [ ] Verify role privileges are loaded correctly
- [ ] Verify privileges are merged correctly
- [ ] Verify privilege check works for missing privileges
- [ ] Verify operation check works for missing operations
- [ ] Verify context check works for missing context
- [ ] Verify privilege type operations are correct
- [ ] Verify SYSTEM type has all operations
- [ ] Verify USER type has no default operations
- [ ] Verify PrivilegeType.of() throws on invalid code
- [ ] Verify privilege loading doesn't cause N+1 queries

### Context-Aware Authorization

- [ ] Verify context providers are registered correctly
- [ ] Verify context providers are validated on registration
- [ ] Verify context values are resolved correctly
- [ ] Verify context values are applied to filters correctly
- [ ] Verify context matching works correctly
- [ ] Verify context injection is prevented
- [ ] Verify context resolution failures are handled
- [ ] Verify context values are cached appropriately

### Secured Service Authorization

- [ ] Verify authorization checks are called before operations
- [ ] Verify authorization checks cannot be bypassed
- [ ] Verify authorization checks are called for all operations
- [ ] Verify authorization checks are called for read operations
- [ ] Verify authorization checks are called for list operations
- [ ] Verify authorization checks are called for count operations
- [ ] Verify authorization checks are called for create operations
- [ ] Verify authorization checks are called for update operations
- [ ] Verify authorization checks are called for delete operations
- [ ] Verify authorization failures throw appropriate exceptions
- [ ] Verify authorization failures are logged

### Functionality-Based Authorization

- [ ] Verify functionalities are extracted from JWT correctly
- [ ] Verify functionality check works correctly
- [ ] Verify functionality names are validated
- [ ] Verify functionalities are not stale
- [ ] Verify functionality check is performed on sensitive operations

### General Authorization

- [ ] Verify authorization is checked before data access
- [ ] Verify authorization is checked before data modification
- [ ] Verify authorization failures are logged
- [ ] Verify authorization failures are audited
- [ ] Verify authorization decisions are consistent
- [ ] Verify authorization is not bypassed by direct database access
- [ ] Verify authorization is not bypassed by cache
- [ ] Verify authorization is not bypassed by async operations
