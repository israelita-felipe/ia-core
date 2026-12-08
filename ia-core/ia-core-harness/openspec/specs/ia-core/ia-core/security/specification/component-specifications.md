# Component Specifications - ia-core-security* Modules

## Overview

This document provides detailed specifications for each major component in the ia-core-security* modules, including responsibilities, methods, security concerns, and bug hunting guidance.

## Component Index

### Model Layer (ia-core-security-model)
1. User Entity
2. Role Entity
3. Privilege Entity
4. RolePrivilege Entity
5. UserPrivilege Entity
6. PrivilegeOperation Entity
7. PrivilegeOperationContext Entity
8. JwtManager Interface
9. JwtCoreManager Implementation
10. AuthenticationRequest
11. AuthenticationResponse
12. Security Exceptions

### Service Layer (ia-core-security-service)
13. AuthenticationService Interface
14. CoreJwtAuthenticationService
15. CoreAuthorizationManager
16. ContextRegistry
17. ContextProvider Interface
18. AbstractContextProvider
19. CrudSecuredBaseService
20. Security Configuration Components

### Service Model Layer (ia-core-security-service-model)
21. DTOs (UserDTO, RoleDTO, PrivilegeDTO)
22. Authentication Response DTO
23. Context Definition
24. Translators
25. Use Cases

### View Layer (ia-core-security-view)
26. AuthenticationManager
27. DefaultAuthenticationManager
28. LoginView
29. SecuredLayoutView
30. View Authorization Managers

---

## Model Layer Components

### 1. User Entity

**Location:** `com.ia.core.security.model.user.User`

**Responsibilities:**
- Represents user account with authentication status
- Stores user credentials (username, password)
- Maintains user account status (enabled, locked, expired)
- Manages user-role relationships
- Manages user-privilege relationships

**Key Fields:**
- `userName` - Display name (nullable: false, length: 500)
- `userCode` - Unique user code (nullable: false, length: 500, unique)
- `password` - Hashed password (nullable: true, length: 500)
- `enabled` - Account enabled status (default: true)
- `accountNotExpired` - Account expiration status (default: true)
- `accountNotLocked` - Account lock status (default: false - INCONSISTENT)
- `credentialsNotExpired` - Credentials expiration status (default: true)
- `roles` - Collection of roles (Many-to-Many, EAGER fetch)
- `privileges` - Collection of user privileges (One-to-Many, LAZY fetch)

**Security Concerns:**
- **CRITICAL**: Password stored in plain text in first user creation
- **HIGH**: `accountNotLocked` default is false (inconsistent with first user creation)
- **MEDIUM**: No password complexity validation
- **MEDIUM**: No password history tracking
- **LOW**: No password expiration date

**Bug Hunting:**
- [ ] Verify password is hashed before saving
- [ ] Verify password is never exposed in DTOs
- [ ] Verify accountNotLocked default is consistent
- [ ] Verify enabled status is validated on login
- [ ] Verify accountNotExpired is validated on login
- [ ] Verify credentialsNotExpired is validated on login
- [ ] Verify roles are loaded with EAGER fetch
- [ ] Verify privileges are loaded correctly

---

### 2. Role Entity

**Location:** `com.ia.core.security.model.role.Role`

**Responsibilities:**
- Represents role/group for RBAC
- Groups users with similar access patterns
- Manages role-privilege relationships
- Manages role-user relationships

**Key Fields:**
- `name` - Role name (nullable: false, length: 500)
- `users` - Collection of users (Many-to-Many)
- `privileges` - Collection of role privileges (One-to-Many, LAZY fetch)

**Security Concerns:**
- **MEDIUM**: No role hierarchy
- **MEDIUM**: No role expiration
- **LOW**: No role description field
- **LOW**: No role category/grouping

**Bug Hunting:**
- [ ] Verify role name is unique
- [ ] Verify role deletion cascades to role privileges
- [ ] Verify role deletion does not delete users
- [ ] Verify role-privilege relationship is bidirectional
- [ ] Verify role-user relationship is bidirectional

---

### 3. Privilege Entity

**Location:** `com.ia.core.security.model.privilege.Privilege`

**Responsibilities:**
- Represents granular permission
- Defines privilege type (SYSTEM, USER)
- Stores context values for data-level security
- Used in role-privilege and user-privilege mappings

**Key Fields:**
- `name` - Privilege name (nullable: false, length: 500, unique)
- `type` - Privilege type (default: SYSTEM)
- `values` - Set of context values (ElementCollection, LAZY fetch)

**Privilege Types:**
- `SYSTEM (1)` - All operations allowed
- `USER (2)` - No default operations

**Security Concerns:**
- **MEDIUM**: No privilege hierarchy
- **MEDIUM**: No privilege expiration
- **LOW**: No privilege description field
- **LOW**: No privilege category/grouping

**Bug Hunting:**
- [ ] Verify privilege name is unique
- [ ] Verify privilege type is valid
- [ ] Verify SYSTEM type has all operations
- [ ] Verify USER type has no default operations
- [ ] Verify context values are validated
- [ ] Verify PrivilegeType.of() throws on invalid code

---

### 4. RolePrivilege Entity

**Location:** `com.ia.core.security.model.role.RolePrivilege`

**Responsibilities:**
- Junction entity for role-privilege mapping
- Associates operations with role-privilege pair
- Provides immutable operations set

**Key Fields:**
- `privilege` - Reference to Privilege (ManyToOne, LAZY)
- `role` - Reference to Role (ManyToOne, LAZY)
- `operations` - Set of PrivilegeOperation (OneToMany, LAZY)

**Security Note:**
- `getOperations()` returns `Collections.unmodifiableSet()` to prevent external modification

**Security Concerns:**
- **LOW**: No context field at RolePrivilege level

**Bug Hunting:**
- [ ] Verify privilege reference is not null
- [ ] Verify role reference is not null
- [ ] Verify operations collection is initialized
- [ ] Verify getOperations() returns unmodifiable set
- [ ] Verify operations cannot be modified externally
- [ ] Verify role-privilege uniqueness constraint works

---

### 5. UserPrivilege Entity

**Location:** `com.ia.core.security.model.user.UserPrivilege`

**Responsibilities:**
- Junction entity for user-privilege mapping
- Associates operations with user-privilege pair
- Allows direct user-specific privileges

**Key Fields:**
- `privilege` - Reference to Privilege (ManyToOne, LAZY)
- `user` - Reference to User (ManyToOne, LAZY)
- `operations` - Set of PrivilegeOperation (OneToMany, LAZY)

**Security Concerns:**
- **CRITICAL**: No `getOperations()` override with unmodifiable set (unlike RolePrivilege)
- **HIGH**: Direct user privileges can bypass role-based security
- **MEDIUM**: No priority between user and role privileges

**Bug Hunting:**
- [ ] Verify privilege reference is not null
- [ ] Verify user reference is not null
- [ ] Verify operations collection is initialized
- [ ] Verify getOperations() returns unmodifiable set (CRITICAL)
- [ ] Verify operations cannot be modified externally (CRITICAL)
- [ ] Verify user-privilege uniqueness constraint works

---

### 6. PrivilegeOperation Entity

**Location:** `com.ia.core.security.model.privilege.PrivilegeOperation`

**Responsibilities:**
- Represents privilege + operation combination
- Stores operation type (CREATE, READ, UPDATE, DELETE)
- Manages operation-specific contexts

**Key Fields:**
- `operation` - OperationEnum (nullable: false)
- `context` - Collection of PrivilegeOperationContext (OneToMany, LAZY)

**Operations:**
- CREATE - Create new resources
- READ - Read/view resources
- UPDATE - Modify existing resources
- DELETE - Remove resources

**Security Concerns:**
- **LOW**: No operation-specific context validation
- **LOW**: No operation hierarchy (e.g., UPDATE implies READ)

**Bug Hunting:**
- [ ] Verify operation is not null
- [ ] Verify operation is valid OperationEnum
- [ ] Verify context collection is initialized
- [ ] Verify operation-context relationship is bidirectional

---

### 7. PrivilegeOperationContext Entity

**Location:** `com.ia.core.security.model.privilege.PrivilegeOperationContext`

**Responsibilities:**
- Represents context constraints for operations
- Stores context key and values
- Enables data-level security

**Key Fields:**
- `privilegeOperation` - Reference to PrivilegeOperation (ManyToOne, LAZY)
- `contextKey` - Context type (e.g., "organization", "department")
- `values` - Set of allowed context values (ElementCollection, LAZY)

**Security Concerns:**
- **HIGH**: No validation of contextKey values
- **HIGH**: No validation of context values
- **MEDIUM**: No context hierarchy
- **MEDIUM**: No context inheritance

**Bug Hunting:**
- [ ] Verify privilegeOperation reference is not null
- [ ] Verify contextKey is validated
- [ ] Verify context values are validated
- [ ] Verify context values collection is initialized
- [ ] Verify context values are not empty

---

### 8. JwtManager Interface

**Location:** `com.ia.core.security.model.authentication.JwtManager`

**Responsibilities:**
- Defines contract for JWT token operations
- Provides singleton access via `get()`

**Methods:**
- `generateToken(userCode, userName, expiration, functionalities)` - Generate access token
- `generateRefreshToken(userCode, userName, expiration)` - Generate refresh token
- `getFunctionalitiesFromJWT(token)` - Extract functionalities from token
- `getUserCodeFromJWT(token)` - Extract user code from token
- `getUserNameFromJWT(token)` - Extract user name from token
- `validateToken(token)` - Validate access token
- `validateRefreshToken(token)` - Validate refresh token

**Security Concerns:**
- **LOW**: No interface-level validation requirements

**Bug Hunting:**
- [ ] Verify all methods have null checks
- [ ] Verify token generation includes all required claims
- [ ] Verify token validation checks all security aspects
- [ ] Verify token extraction handles missing claims

---

### 9. JwtCoreManager Implementation

**Location:** `com.ia.core.security.model.authentication.JwtCoreManager`

**Responsibilities:**
- Implements JWT token operations
- Manages JWT signing key
- Provides singleton instance

**Key Fields:**
- `INSTANCE` - Singleton instance (volatile, double-checked locking)
- `secret` - JWT secret key (default: hardcoded)
- `signingKey` - Cached signing key (volatile)

**Methods:**
- `get()` - Returns singleton instance (thread-safe)
- `generateToken()` - Generates JWT with claims
- `generateRefreshToken()` - Generates refresh token
- `validateToken()` - Validates token signature and expiration
- `validateRefreshToken()` - Validates refresh token (same as access token)
- `getFunctionalitiesFromJWT()` - Extracts functionalities claim
- `getUserCodeFromJWT()` - Extracts subject claim
- `getUserNameFromJWT()` - Extracts userName claim
- `getKey(secret)` - Gets or creates signing key
- `getSecret()` - Returns secret (throws if null/blank)

**Security Concerns:**
- **CRITICAL**: Hardcoded JWT secret
- **HIGH**: No token ID (jti)
- **HIGH**: No audience (aud) claim
- **HIGH**: No issuer (iss) claim
- **MEDIUM**: Static signing key cache (memory leak risk)

**Bug Hunting:**
- [ ] Verify singleton is thread-safe
- [ ] Verify double-checked locking is correct
- [ ] Verify volatile keyword is used correctly
- [ ] Verify secret is loaded from configuration
- [ ] Verify secret is Base64-encoded
- [ ] Verify secret is at least 256 bits
- [ ] Verify signing key caching is thread-safe
- [ ] Verify token generation includes all claims
- [ ] Verify token validation checks signature
- [ ] Verify token validation checks expiration
- [ ] Verify token validation handles all exceptions

---

### 10. AuthenticationRequest

**Location:** `com.ia.core.security.model.authentication.AuthenticationRequest`

**Responsibilities:**
- Represents login request
- Contains user credentials

**Key Fields:**
- `codUsuario` - User code
- `senha` - Password (plain text)

**Security Concerns:**
- **HIGH**: Password transmitted in plain text
- **MEDIUM**: No password confirmation field
- **MEDIUM**: No captcha/anti-bot protection

**Bug Hunting:**
- [ ] Verify codUsuario is not null
- [ ] Verify senha is not null
- [ ] Verify password is hashed before transmission (if possible)
- [ ] Verify request is validated

---

### 11. AuthenticationResponse

**Location:** `com.ia.core.security.model.authentication.AuthenticationResponse`

**Responsibilities:**
- Represents login response
- Contains JWT tokens

**Key Fields:**
- `accessToken` - JWT access token
- `refreshToken` - JWT refresh token
- `tokenType` - Token type (e.g., "Bearer")
- `expiresIn` - Token expiration time

**Security Concerns:**
- **LOW**: No token metadata (issued at, scopes)

**Bug Hunting:**
- [ ] Verify accessToken is not null
- [ ] Verify refreshToken is not null
- [ ] Verify tokenType is correct
- [ ] Verify expiresIn is correct

---

### 12. Security Exceptions

**Location:** `com.ia.core.security.model.exception`

**Exceptions:**
- `SecurityException` - Base security exception
- `AuthenticationException` - Authentication failures
- `AccessDeniedException` - Authorization failures
- `InvalidTokenException` - Invalid JWT tokens
- `TokenExpiredException` - Expired JWT tokens
- `UserNotFoundException` - User not found

**Security Concerns:**
- **MEDIUM**: No exception logging
- **LOW**: No exception codes for i18n

**Bug Hunting:**
- [ ] Verify exceptions are thrown correctly
- [ ] Verify exceptions have meaningful messages
- [ ] Verify exceptions do not leak sensitive information

---

## Service Layer Components

### 13. AuthenticationService Interface

**Location:** `com.ia.core.security.service.authentication.AuthenticationService<R>`

**Responsibilities:**
- Defines contract for authentication operations
- Manages user login
- Manages first user creation
- Initializes security

**Methods:**
- `login(request, passwordChecker)` - Authenticates user and returns token
- `initializeSecurity()` - Checks if security is initialized
- `createFirstUser(request)` - Creates first admin user

**Security Concerns:**
- **HIGH**: Password validation delegated to caller
- **MEDIUM**: No rate limiting specified
- **MEDIUM**: No account lockout specified

**Bug Hunting:**
- [ ] Verify login validates credentials
- [ ] Verify login generates tokens
- [ ] Verify initializeSecurity checks user count
- [ ] Verify createFirstUser checks initialization
- [ ] Verify createFirstUser hashes password
- [ ] Verify createFirstUser grants appropriate privileges

---

### 14. CoreJwtAuthenticationService

**Location:** `com.ia.core.security.service.authentication.CoreJwtAuthenticationService`

**Responsibilities:**
- Implements JWT-based authentication
- Manages token generation
- Manages first user creation
- Manages user retrieval

**Key Fields:**
- `userRepository` - User repository
- `privilegeRepository` - Privilege repository
- `mapper` - Entity-DTO mapper

**Constants:**
- `TOKEN_EXPIRATION_HOURS` - 1 hour
- `REFRESH_TOKEN_EXPIRATION_DAYS` - 7 days

**Security Concerns:**
- **CRITICAL**: Password stored in plain text in first user creation
- **HIGH**: No password hashing in createFirstUser
- **MEDIUM**: First user gets all privileges
- **MEDIUM**: No password complexity validation

**Bug Hunting:**
- [ ] Verify getUser validates inputs
- [ ] Verify getUser throws UserNotFountException
- [ ] Verify initializeSecurity returns correct value
- [ ] Verify createFirstUser checks initialization
- [ ] Verify createFirstUser throws ServiceException if initialized
- [ ] Verify createFirstUser hashes password (CRITICAL)
- [ ] Verify createFirstUser grants all privileges
- [ ] Verify getExpirationTime returns correct value
- [ ] Verify getRefreshExpirationTime returns correct value

---

### 15. CoreAuthorizationManager

**Location:** `com.ia.core.security.service.authorization.CoreAuthorizationManager`

**Responsibilities:**
- Manages thread-local authorization state
- Provides CRUD operation permissions
- Manages context creation
- Implements authorization checks

**Key Fields:**
- `contextRegistry` - Context registry
- `updateEnabled` - Thread-local update permission
- `deleteEnabled` - Thread-local delete permission
- `createEnabled` - Thread-local create permission
- `readEnabled` - Thread-local read permission

**Methods:**
- `isUpdateEnabled()` - Check update permission
- `setUpdateEnabled(boolean)` - Set update permission
- `isDeleteEnabled()` - Check delete permission
- `setDeleteEnabled(boolean)` - Set delete permission
- `isCreateEnabled()` - Check create permission
- `setCreateEnabled(boolean)` - Set create permission
- `isReadEnabled()` - Check read permission
- `setReadEnabled(boolean)` - Set read permission
- `createContext()` - Create authorization context

**Security Concerns:**
- **CRITICAL**: Thread-local state can leak between requests
- **CRITICAL**: No automatic cleanup on exception
- **CRITICAL**: InheritableThreadLocal propagates to child threads
- **HIGH**: No validation of who can set state
- **HIGH**: State persists across requests in thread pool

**Bug Hunting:**
- [ ] Verify thread-local state is initialized to false
- [ ] Verify thread-local state is set correctly
- [ ] Verify thread-local state is read correctly
- [ ] Verify thread-local state is reset after operation
- [ ] Verify thread-local state is reset on exception
- [ ] Verify thread-local state does not leak between threads
- [ ] Verify InheritableThreadLocal does not cause escalation
- [ ] Verify createContext resolves context correctly

---

### 16. ContextRegistry

**Location:** `com.ia.core.security.service.context.ContextRegistry`

**Responsibilities:**
- Registry of all context providers
- Provides context lookup
- Manages context provider registration

**Key Fields:**
- `providers` - Map of context name to provider

**Methods:**
- `getContextValues(contextName, request)` - Get context values
- `getContextFilters(contextName)` - Get context filters
- `getContextProvider(contextName)` - Get context provider

**Security Concerns:**
- **CRITICAL**: No validation of provider registration
- **HIGH**: No null check on getContextProvider
- **HIGH**: Duplicate context names silently overwrite
- **MEDIUM**: No way to unregister providers

**Bug Hunting:**
- [ ] Verify provider registration works
- [ ] Verify duplicate context names are detected
- [ ] Verify getContextProvider handles missing context
- [ ] Verify getContextValues handles missing context
- [ ] Verify getContextFilters handles missing context
- [ ] Verify provider map is immutable after construction

---

### 17. ContextProvider Interface

**Location:** `com.ia.core.security.service.context.ContextProvider<T>`

**Responsibilities:**
- Defines contract for context providers
- Provides context name
- Provides context filters
- Resolves context values

**Methods:**
- `getContextName()` - Returns context name
- `getContextFilters()` - Returns context definitions
- `getContextValues(request)` - Resolves context values

**Security Concerns:**
- **HIGH**: No validation of context name format
- **HIGH**: No validation of context filter definitions

**Bug Hunting:**
- [ ] Verify getContextName returns unique value
- [ ] Verify getContextName is not null
- [ ] Verify getContextFilters returns non-empty list
- [ ] Verify getContextFilters returns valid definitions
- [ ] Verify getContextValues validates input
- [ ] Verify getContextValues limits result size

---

### 18. AbstractContextProvider

**Location:** `com.ia.core.security.service.context.AbstractContextProvider<T, D>`

**Responsibilities:**
- Base implementation for context providers
- Provides context value resolution
- Implements filter matching

**Key Fields:**
- `repository` - Entity repository
- `mapper` - Entity-DTO mapper
- `searchRequestMapper` - Search request mapper

**Methods:**
- `fromFilter(filter)` - Matches filter to context definition
- `getContextValues(request)` - Resolves context values from database

**Security Concerns:**
- **HIGH**: No validation of context filter
- **HIGH**: No validation of extractor function
- **MEDIUM**: fromFilter returns null if no match
- **MEDIUM**: No limit on result set size

**Bug Hunting:**
- [ ] Verify fromFilter handles null filter
- [ ] Verify fromFilter returns Optional instead of null
- [ ] Verify getContextValues validates context filter
- [ ] Verify getContextValues clears context from request
- [ ] Verify getContextValues limits result size
- [ ] Verify getContextValues handles empty results
- [ ] Verify extractor function is validated

---

### 19. CrudSecuredBaseService

**Location:** `com.ia.core.security.service.CrudSecuredBaseService<T, D>`

**Responsibilities:**
- Base secured service for CRUD operations
- Manages validators
- Manages event publishing
- Manages log operations

**Key Fields:**
- `config` - Service configuration
- `validators` - List of validators

**Methods:**
- `getValidators()` - Returns validators
- `afterSave()` - Publishes event after save
- `afterDelete()` - Publishes event after delete

**Security Concerns:**
- **HIGH**: No automatic authorization enforcement
- **MEDIUM**: No authorization check on read operations
- **MEDIUM**: No authorization check on list operations

**Bug Hunting:**
- [ ] Verify validators are registered
- [ ] Verify validators are called before operations
- [ ] Verify afterSave publishes event
- [ ] Verify afterDelete publishes event
- [ ] Verify event publishing is transactional
- [ ] Verify authorization checks are called

---

### 20. Security Configuration Components

**Components:**
- `SecurityConfigurationProvider` - Provides security configuration
- `SecurityProperties` - Security properties
- `SecurityPropertiesConstants` - Security constants
- `CoreSecurityServiceConfiguration` - Spring configuration
- `SecurityConfigurationValidator` - Validates security configuration

**Security Concerns:**
- **MEDIUM**: Configuration may not be validated
- **LOW**: No configuration versioning

**Bug Hunting:**
- [ ] Verify configuration is loaded correctly
- [ ] Verify configuration is validated
- [ ] Verify configuration constants are correct
- [ ] Verify configuration is immutable after load

---

## Service Model Layer Components

### 21. DTOs

**Components:**
- `UserDTO` - User data transfer
- `RoleDTO` - Role data transfer
- `PrivilegeDTO` - Privilege data transfer
- `RolePrivilegeDTO` - Role-privilege mapping
- `PrivilegeOperationDTO` - Privilege operation
- `PrivilegeOperationContextDTO` - Context-aware privilege

**Security Concerns:**
- **MEDIUM**: DTOs may expose sensitive data
- **LOW**: No DTO validation annotations

**Bug Hunting:**
- [ ] Verify DTOs do not expose passwords
- [ ] Verify DTOs have validation annotations
- [ ] Verify DTOs have proper field mappings

---

### 22. Authentication Response DTO

**Location:** `com.ia.core.security.service.model.authentication.JwtAuthenticationResponseDTO`

**Responsibilities:**
- DTO for JWT authentication response

**Key Fields:**
- `accessToken` - JWT access token
- `refreshToken` - JWT refresh token
- `tokenType` - Token type
- `expiresIn` - Expiration time

**Bug Hunting:**
- [ ] Verify accessToken is not null
- [ ] Verify refreshToken is not null
- [ ] Verify tokenType is correct
- [ ] Verify expiresIn is correct

---

### 23. Context Definition

**Location:** `com.ia.core.security.service.model.context.ContextDefinition<T>`

**Responsibilities:**
- Defines context with filter and extractor
- Provides context matching logic
- Provides value extraction logic

**Key Fields:**
- `filter` - FilterRequestDTO
- `extractor` - Function to extract value

**Methods:**
- `matches(context)` - Matches context by filter
- `matches(filter)` - Matches filter
- `extract(value)` - Extracts value using extractor

**Security Concerns:**
- **HIGH**: No validation of filter structure
- **HIGH**: No validation of extractor function

**Bug Hunting:**
- [ ] Verify filter is not null
- [ ] Verify extractor is not null
- [ ] Verify matches handles null
- [ ] Verify extract handles null
- [ ] Verify extractor function is safe

---

### 24. Translators

**Components:**
- `RoleTranslator` - Role translation
- `PrivilegeTranslator` - Privilege translation
- `UserTranslator` - User translation
- `PrivilegeOperationTranslator` - Privilege operation translation
- `RolePrivilegeTranslator` - Role-privilege translation
- `LogOperationTranslator` - Log operation translation
- `PrivilegeOperationContextTranslator` - Context translation

**Security Concerns:**
- **LOW**: Translators may not handle null values

**Bug Hunting:**
- [ ] Verify translators handle null values
- [ ] Verify translators handle all fields
- [ ] Verify translators are consistent

---

### 25. Use Cases

**Components:**
- `RoleUseCase` - Role use cases
- `PrivilegeUseCase` - Privilege use cases
- `UserUseCase` - User use cases

**Security Concerns:**
- **MEDIUM**: Use cases may not enforce authorization

**Bug Hunting:**
- [ ] Verify use cases enforce authorization
- [ ] Verify use cases validate inputs
- [ ] Verify use cases handle errors

---

## View Layer Components

### 26. AuthenticationManager

**Location:** `com.ia.core.security.view.authentication.AuthenticationManager`

**Responsibilities:**
- Interface for view-layer authentication
- Manages authentication in Vaadin views

**Security Concerns:**
- **MEDIUM**: No specification for authentication flow

**Bug Hunting:**
- [ ] Verify authentication is performed correctly
- [ ] Verify tokens are stored securely
- [ ] Verify tokens are refreshed correctly

---

### 27. DefaultAuthenticationManager

**Location:** `com.ia.core.security.view.authentication.DefaultAuthenticationManager`

**Responsibilities:**
- Default implementation of AuthenticationManager
- Uses AuthenticationBaseClient for API calls

**Key Fields:**
- `authenticationClient` - Authentication API client

**Bug Hunting:**
- [ ] Verify authenticationClient is not null
- [ ] Verify authentication calls are made correctly
- [ ] Verify authentication errors are handled

---

### 28. LoginView

**Location:** `com.ia.core.security.view.components.login.LoginView`

**Responsibilities:**
- Vaadin login screen
- Collects user credentials
- Initiates authentication

**Security Concerns:**
- **MEDIUM**: No CSRF protection specified
- **LOW**: No rate limiting on login attempts

**Bug Hunting:**
- [ ] Verify login form validates inputs
- [ ] Verify login form handles errors
- [ ] Verify login form does not expose passwords
- [ ] Verify login form has CSRF protection

---

### 29. SecuredLayoutView

**Location:** `com.ia.core.security.view.layout.SecuredLayoutView`

**Responsibilities:**
- Secured layout for authenticated views
- Manages authentication state
- Provides secured menu

**Security Concerns:**
- **MEDIUM**: No specification for authentication check

**Bug Hunting:**
- [ ] Verify authentication is checked before rendering
- [ ] Verify unauthorized users are redirected
- [ ] Verify menu items are filtered by permissions

---

### 30. View Authorization Managers

**Components:**
- `CoreSecurityViewAuthorizationManager` - View authorization
- `CoreViewAuthorizationManager` - Core view authorization
- `ViewAcessDecisionResolver` - View access decision

**Security Concerns:**
- **MEDIUM**: No specification for authorization logic

**Bug Hunting:**
- [ ] Verify authorization is checked before view access
- [ ] Verify authorization decisions are correct
- [ ] Verify authorization failures are handled

---

## Summary of Critical Security Issues

### Must Fix (Critical)

1. **Plain text password storage** in `CoreJwtAuthenticationService.createFirstUser()`
2. **Hardcoded JWT secret** in `JwtCoreManager`
3. **UserPrivilege operations not immutable** (missing unmodifiable set)
4. **Thread-local state leak** in `CoreAuthorizationManager`
5. **No automatic authorization enforcement** in secured services
6. **No context provider registration validation** in `ContextRegistry`
7. **No context input validation** in `AbstractContextProvider`

### Should Fix (High)

8. **No password hashing in login** (delegated to caller)
9. **No token revocation mechanism**
10. **No refresh token rotation**
11. **No privilege caching** (performance + DoS)
12. **Context injection attacks** possible
13. **No rate limiting on login**
14. **No account lockout**
15. **First user gets all privileges**

### Nice to Fix (Medium/Low)

16. No privilege/role/context hierarchy
17. No privilege/role expiration
18. No audit logging
19. No operation hierarchy
20. Limited privilege types
21. No custom operations
22. No context fallback mechanism
