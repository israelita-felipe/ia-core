# Privilege and Role Management Specification

## Overview

The privilege and role management system implements a hybrid RBAC (Role-Based Access Control) and PBAC (Privilege-Based Access Control) model. The system supports:

- **Roles** - Groups of users with similar access patterns
- **Privileges** - Granular permissions with operations and context
- **Operations** - CRUD operations (CREATE, READ, UPDATE, DELETE)
- **Context** - Data-level security constraints
- **Privilege Types** - SYSTEM (all operations) and USER (granular)

## Privilege and Role Components

### Key Classes

**Entities:**
- `User` - User account with authentication status
- `Role` - Role/group for RBAC
- `Privilege` - Granular permission with context support
- `RolePrivilege` - Junction entity for role-privilege mapping
- `UserPrivilege` - Junction entity for user-privilege mapping
- `PrivilegeOperation` - Privilege + operation combination
- `PrivilegeOperationContext` - Context-aware privilege

**Enums:**
- `PrivilegeType` - SYSTEM, USER
- `OperationEnum` - CREATE, READ, UPDATE, DELETE

**Interfaces:**
- `Functionality` - High-level functionality abstraction
- `Operation` - Operation abstraction

## Entity Relationship Diagram

```mermaid
erDiagram
    USER ||--o{ USER_PRIVILEGE : "has direct"
    USER }o--o{ ROLE : "belongs to"
    ROLE ||--o{ ROLE_PRIVILEGE : "has"
    PRIVILEGE ||--o{ PRIVILEGE_CONTEXT : "contains"
    ROLE_PRIVILEGE }o--|| PRIVILEGE : "references"
    USER_PRIVILEGE }o--|| PRIVILEGE : "references"
    ROLE_PRIVILEGE }o--o{ PRIVILEGE_OPERATION : "has"
    USER_PRIVILEGE }o--o{ PRIVILEGE_OPERATION : "has"
    PRIVILEGE_OPERATION ||--o{ PRIVILEGE_OPERATION_CONTEXT : "has"

    USER {
        uuid id PK
        string user_name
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
    }

    USER_PRIVILEGE {
        uuid id PK
        uuid user_id FK
        uuid privilege_id FK
    }

    PRIVILEGE_OPERATION {
        uuid id PK
        operation_enum operation
    }

    PRIVILEGE_OPERATION_CONTEXT {
        uuid id PK
        uuid privilege_operation_id FK
        string context_key
        set<string> values
    }

    PRIVILEGE_CONTEXT {
        uuid privilege_id FK
        string context
    }
```

## Privilege and Role Flow Diagrams

### Privilege Assignment Flow

```mermaid
flowchart TD
    A[Start: Assign Privilege] --> B{Assignment Type}
    B -->|To Role| C[Create RolePrivilege]
    B -->|To User| D[Create UserPrivilege]

    C --> E[Select Privilege]
    D --> E

    E --> F[Select Operations]
    F --> G{Context Required?}
    G -->|Yes| H[Define Context]
    G -->|No| I[Skip Context]
    H --> J[Create PrivilegeOperationContext]
    I --> K[Create PrivilegeOperation]
    J --> K

    K --> L[Associate with Role/User]
    L --> M[Save to Database]
    M --> N[Return Success]

    style N fill:#ccffcc
```

### User Privilege Resolution Flow

```mermaid
flowchart TD
    A[Start: Get User Privileges] --> B[Load User from DB]
    B --> C[Load User Roles]
    C --> D[Load User Direct Privileges]
    D --> E[Load Role Privileges]
    E --> F[Merge All Privileges]
    F --> G{Privilege Name Match?}
    G -->|No| H[Deny Access]
    G -->|Yes| I{Operation Match?}
    I -->|No| H
    I -->|Yes| J{Context Match?}
    J -->|No| H
    J -->|Yes| K[Grant Access]

    style H fill:#ffcccc
    style K fill:#ccffcc
```

### Role Creation and Assignment Flow

```mermaid
sequenceDiagram
    participant Admin as Admin
    participant Service as RoleService
    participant Repo as RoleRepository
    participant PrivRepo as PrivilegeRepository

    Admin->>Service: Create Role(name)
    Service->>Repo: save(Role)
    Repo-->>Service: Role saved
    Service-->>Admin: Role created

    Admin->>Service: Assign Privilege to Role
    Service->>PrivRepo: findByName(privilegeName)
    PrivRepo-->>Service: Privilege
    Service->>Service: Create RolePrivilege
    Service->>Repo: save(RolePrivilege)
    Repo-->>Service: RolePrivilege saved
    Service-->>Admin: Privilege assigned

    Admin->>Service: Assign Role to User
    Service->>Service: Add Role to User
    Service->>Repo: save(User)
    Repo-->>Service: User updated
    Service-->>Admin: Role assigned
```

## Detailed Specifications

### 1. Privilege Entity

**Location:** `com.ia.core.security.model.privilege.Privilege`

**Structure:**
```java
@Entity
@Table(name = "SEC_PRIVILEGE")
public class Privilege extends BaseEntity {
    @Column(unique = true, nullable = false)
    private String name;

    @Column(nullable = false)
    private PrivilegeType type = PrivilegeType.SYSTEM;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "SEC_PRIVILEGE_CONTEXT")
    @Column(name = "context")
    private Set<String> values = new HashSet<>();
}
```

**Fields:**
- `name` - Unique identifier for the privilege (e.g., "USER_MANAGEMENT")
- `type` - SYSTEM or USER (default: SYSTEM)
- `values` - Set of context values for data-level security

**Privilege Types:**

1. **SYSTEM (code: 1)**
   - All operations allowed (CREATE, READ, UPDATE, DELETE)
   - Used for administrative privileges
   - Example: "SYSTEM_ADMIN", "CONFIGURATION_MANAGEMENT"

2. **USER (code: 2)**
   - No default operations (empty set)
   - Requires explicit operation assignment
   - Used for granular user-specific privileges
   - Example: "USER_READ_OWN", "USER_WRITE_DEPARTMENT"

**Security Concerns:**
- **MEDIUM**: No privilege hierarchy or inheritance
- **MEDIUM**: No privilege expiration
- **MEDIUM**: No privilege versioning
- **LOW**: No privilege description field
- **LOW**: No privilege category/grouping

### 2. Role Entity

**Location:** `com.ia.core.security.model.role.Role`

**Structure:**
```java
@Entity
@Table(name = "SEC_ROLE")
public class Role extends BaseEntity {
    @Column(nullable = false)
    private String name;

    @ManyToMany
    @JoinTable(name = "SEC_users_roles")
    private Collection<User> users = new HashSet<>();

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Collection<RolePrivilege> privileges = new HashSet<>();
}
```

**Fields:**
- `name` - Role name (e.g., "ADMIN", "MANAGER", "USER")
- `users` - Collection of users with this role
- `privileges` - Collection of role privileges

**Relationships:**
- User ↔ Role: Many-to-Many (via `SEC_users_roles` junction table)
- Role ↔ Privilege: One-to-Many via RolePrivilege

**Security Concerns:**
- **MEDIUM**: No role hierarchy
- **MEDIUM**: No role expiration
- **LOW**: No role description field
- **LOW**: No role category/grouping

### 3. RolePrivilege Entity

**Location:** `com.ia.core.security.model.role.RolePrivilege`

**Structure:**
```java
@Entity
@Table(name = "SEC_ROLE_PRIVILEGE")
public class RolePrivilege extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Privilege privilege;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Role role;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinTable(name = "SEC_ROLE_PRIVILEGE_OPERATION")
    private Set<PrivilegeOperation> operations = new HashSet<>();
}
```

**Fields:**
- `privilege` - Reference to Privilege entity
- `role` - Reference to Role entity
- `operations` - Set of allowed operations for this role-privilege pair

**Security Note:**
- `getOperations()` returns `Collections.unmodifiableSet()` to prevent external modification
- This is a security fix to prevent privilege escalation via direct set manipulation

**Security Concerns:**
- **LOW**: No context field at RolePrivilege level (context is at PrivilegeOperationContext level)

### 4. UserPrivilege Entity

**Location:** `com.ia.core.security.model.user.UserPrivilege`

**Structure:**
```java
@Entity
@Table(name = "SEC_USER_PRIVILEGE")
public class UserPrivilege extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Privilege privilege;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinTable(name = "SEC_USER_PRIVILEGE_OPERATION")
    private Set<PrivilegeOperation> operations = new HashSet<>();
}
```

**Fields:**
- `privilege` - Reference to Privilege entity
- `user` - Reference to User entity
- `operations` - Set of allowed operations for this user-privilege pair

**Use Case:**
- Direct user-specific privileges (bypassing roles)
- Used for fine-grained user-specific permissions
- Overrides role privileges (if implemented)

**Security Concerns:**
- **CRITICAL**: No `getOperations()` override with unmodifiable set (unlike RolePrivilege)
- **HIGH**: Direct user privileges can bypass role-based security
- **MEDIUM**: No priority/d precedence between user and role privileges

### 5. PrivilegeOperation Entity

**Location:** `com.ia.core.security.model.privilege.PrivilegeOperation`

**Structure:**
```java
@Entity
@Table(name = "SEC_PRIVILEGE_OPERATION")
public class PrivilegeOperation extends BaseEntity {
    @Column(nullable = false)
    private OperationEnum operation;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Collection<PrivilegeOperationContext> context = new HashSet<>();
}
```

**Fields:**
- `operation` - OperationEnum (CREATE, READ, UPDATE, DELETE)
- `context` - Collection of context constraints

**Operations:**
- CREATE - Create new resources
- READ - Read/view resources
- UPDATE - Modify existing resources
- DELETE - Remove resources

**Security Concerns:**
- **LOW**: No operation-specific context validation
- **LOW**: No operation hierarchy (e.g., UPDATE implies READ)

### 6. PrivilegeOperationContext Entity

**Location:** `com.ia.core.security.model.privilege.PrivilegeOperationContext`

**Structure:**
```java
@Entity
@Table(name = "SEC_PRIVILEGE_OPERATION_CONTEXT")
public class PrivilegeOperationContext extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private PrivilegeOperation privilegeOperation;

    @Column(name = "context_key")
    private String contextKey;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "SEC_PRIVILEGE_OPERATION_CONTEXT_VALUE")
    @Column(name = "privilege_operation_context_value")
    private Set<String> values = new HashSet<>();
}
```

**Fields:**
- `privilegeOperation` - Reference to PrivilegeOperation
- `contextKey` - Context type (e.g., "organization", "department", "region")
- `values` - Set of allowed context values

**Example Contexts:**
- Organization context: `contextKey="organization"`, `values=["ORG1", "ORG2"]`
- Department context: `contextKey="department"`, `values=["DEPT_A", "DEPT_B"]`
- Region context: `contextKey="region"`, `values=["NORTH", "SOUTH"]`

**Security Concerns:**
- **HIGH**: No validation of contextKey values
- **HIGH**: No validation of context values
- **MEDIUM**: No context hierarchy
- **MEDIUM**: No context inheritance

### 7. PrivilegeType Enum

**Location:** `com.ia.core.security.model.privilege.PrivilegeType`

**Values:**
- `SYSTEM (1)` - All operations allowed
- `USER (2)` - No default operations

**Methods:**
- `of(int codigo)` - Converts code to enum, throws `IllegalArgumentException` on invalid code
- `getOperations()` - Returns set of allowed operations

**Security Note:**
- `of()` throws `IllegalArgumentException` instead of returning null (security fix)
- This prevents privilege escalation via invalid codes

**Security Concerns:**
- **LOW**: Limited to two types (may need more for complex scenarios)

### 8. OperationEnum Enum

**Location:** `com.ia.core.security.model.functionality.OperationEnum`

**Values:**
- `CREATE` - Create operation
- `READ` - Read operation
- `UPDATE` - Update operation
- `DELETE` - Delete operation

**Security Concerns:**
- **LOW**: No custom operations (e.g., EXECUTE, APPROVE)
- **LOW**: No operation hierarchy (UPDATE implies READ)

## Privilege Resolution Algorithm

### Step-by-Step Resolution

1. **Load User**
   - Query user by userCode
   - Load user's roles (EAGER fetch)
   - Load user's direct privileges (LAZY fetch)

2. **Collect Role Privileges**
   - For each role in user's roles:
     - Load role's privileges
     - For each RolePrivilege:
       - Add privilege to set
       - Add operations to privilege's operation set

3. **Collect User Privileges**
   - For each UserPrivilege:
     - Add privilege to set
     - Add operations to privilege's operation set

4. **Merge Privileges**
   - Combine role privileges and user privileges
   - Resolve conflicts (user privileges override role privileges if implemented)

5. **Check Privilege**
   - Search for privilege by name
   - If not found, deny access

6. **Check Operation**
   - Check if operation is in privilege's operations
   - If not found, deny access

7. **Check Context**
   - If privilege has context values:
     - Check if current context matches
     - If no match, deny access

8. **Grant Access**
   - All checks passed, allow operation

**Pseudocode:**
```java
public boolean hasPrivilege(User user, String privilegeName, OperationEnum operation, String context) {
    // Collect all privileges
    Set<Privilege> allPrivileges = new HashSet<>();

    // Add role privileges
    for (Role role : user.getRoles()) {
        for (RolePrivilege rolePrivilege : role.getPrivileges()) {
            allPrivileges.add(rolePrivilege.getPrivilege());
        }
    }

    // Add user privileges
    for (UserPrivilege userPrivilege : user.getPrivileges()) {
        allPrivileges.add(userPrivilege.getPrivilege());
    }

    // Find privilege by name
    Privilege privilege = allPrivileges.stream()
        .filter(p -> p.getName().equals(privilegeName))
        .findFirst()
        .orElse(null);

    if (privilege == null) {
        return false;
    }

    // Check operation
    boolean hasOperation = privilege.getOperations().stream()
        .anyMatch(op -> op.getOperation() == operation);

    if (!hasOperation) {
        return false;
    }

    // Check context
    if (privilege.getValues() != null && !privilege.getValues().isEmpty()) {
        if (!privilege.getValues().contains(context)) {
            return false;
        }
    }

    return true;
}
```

## Security Vulnerabilities Summary

### Critical Vulnerabilities

1. **UserPrivilege Operations Not Immutable**
   - Location: `UserPrivilege.getOperations()`
   - Issue: Returns mutable set (unlike RolePrivilege which returns unmodifiable)
   - Impact: Privilege escalation via direct set manipulation
   - Fix: Override `getOperations()` to return `Collections.unmodifiableSet()`

2. **No Privilege Validation on Assignment**
   - Location: Privilege assignment logic
   - Issue: No validation of privilege names or operations
   - Impact: Invalid or malicious privileges can be assigned
   - Fix: Validate privilege names and operations on assignment

### High Vulnerabilities

3. **No Context Validation**
   - Location: `PrivilegeOperationContext`
   - Issue: No validation of contextKey or values
   - Impact: Invalid or malicious contexts can be created
   - Fix: Validate contextKey against allowed values
   - Fix: Validate context values against allowed patterns

4. **User Privileges Can Bypass Role Security**
   - Location: Privilege resolution
   - Issue: Direct user privileges not properly integrated with role privileges
   - Impact: Users can bypass role-based security
   - Fix: Implement proper privilege merging with precedence rules

5. **No Privilege Caching**
   - Location: Privilege loading
   - Issue: Privileges loaded from database on every request
   - Impact: Performance degradation, DoS risk
   - Fix: Cache user privileges with TTL

### Medium Vulnerabilities

6. **No Privilege Hierarchy**
   - Location: Privilege model
   - Issue: No inheritance between privileges
   - Impact: Difficult to manage complex privilege structures
   - Fix: Implement privilege hierarchy

7. **No Role Hierarchy**
   - Location: Role model
   - Issue: No inheritance between roles
   - Impact: Difficult to manage complex role structures
   - Fix: Implement role hierarchy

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

10. **No Context Hierarchy**
    - Location: Context providers
    - Issue: No inheritance between contexts
    - Impact: Difficult to manage complex context structures
    - Fix: Implement context hierarchy

### Low Vulnerabilities

11. **No Privilege Description**
    - Location: Privilege entity
    - Issue: No description field for documentation
    - Impact: Difficult to understand privilege purpose
    - Fix: Add description field

12. **No Role Description**
    - Location: Role entity
    - Issue: No description field for documentation
    - Impact: Difficult to understand role purpose
    - Fix: Add description field

13. **Limited Privilege Types**
    - Location: PrivilegeType enum
    - Issue: Only SYSTEM and USER types
    - Impact: May need more types for complex scenarios
    - Fix: Add more privilege types if needed

14. **No Operation Hierarchy**
    - Location: OperationEnum
    - Issue: No relationship between operations (e.g., UPDATE implies READ)
    - Impact: Redundant privilege assignments
    - Fix: Implement operation hierarchy

15. **No Custom Operations**
    - Location: OperationEnum
    - Issue: Only CRUD operations
    - Impact: Cannot represent custom operations (e.g., APPROVE)
    - Fix: Add custom operation support

## Bug Hunting Checklist

### Privilege Entity

- [ ] Verify privilege name is unique
- [ ] Verify privilege type is valid (SYSTEM or USER)
- [ ] Verify SYSTEM type has all operations
- [ ] Verify USER type has no default operations
- [ ] Verify privilege context values are validated
- [ ] Verify privilege context values are not null
- [ ] Verify PrivilegeType.of() throws on invalid code
- [ ] Verify PrivilegeType.of() includes valid values in error message

### Role Entity

- [ ] Verify role name is not null
- [ ] Verify role users collection is initialized
- [ ] Verify role privileges collection is initialized
- [ ] Verify role-user relationship is bidirectional
- [ ] Verify role-privilege relationship is bidirectional
- [ ] Verify role deletion cascades to role privileges

### RolePrivilege Entity

- [ ] Verify privilege reference is not null
- [ ] Verify role reference is not null
- [ ] Verify operations collection is initialized
- [ ] Verify getOperations() returns unmodifiable set
- [ ] Verify operations cannot be modified externally
- [ ] Verify role-privilege uniqueness constraint works

### UserPrivilege Entity

- [ ] Verify privilege reference is not null
- [ ] Verify user reference is not null
- [ ] Verify operations collection is initialized
- [ ] Verify getOperations() returns unmodifiable set (CRITICAL)
- [ ] Verify operations cannot be modified externally (CRITICAL)
- [ ] Verify user-privilege uniqueness constraint works

### PrivilegeOperation Entity

- [ ] Verify operation is not null
- [ ] Verify operation is valid OperationEnum
- [ ] Verify context collection is initialized
- [ ] Verify operation-context relationship is bidirectional

### PrivilegeOperationContext Entity

- [ ] Verify privilegeOperation reference is not null
- [ ] Verify contextKey is validated
- [ ] Verify context values are validated
- [ ] Verify context values collection is initialized
- [ ] Verify context values are not empty

### Privilege Resolution

- [ ] Verify user roles are loaded correctly
- [ ] Verify user direct privileges are loaded correctly
- [ ] Verify role privileges are loaded correctly
- [ ] Verify privileges are merged correctly
- [ ] Verify privilege name matching works
- [ ] Verify operation matching works
- [ ] Verify context matching works
- [ ] Verify missing privilege denies access
- [ ] Verify missing operation denies access
- [ ] Verify missing context denies access
- [ ] Verify user privileges override role privileges (if implemented)

### General

- [ ] Verify privilege assignment validates inputs
- [ ] Verify role assignment validates inputs
- [ ] Verify privilege removal cascades correctly
- [ ] Verify role removal cascades correctly
- [ ] Verify user removal cascades correctly
- [ ] Verify privilege changes are not cached indefinitely
- [ ] Verify role changes are not cached indefinitely
