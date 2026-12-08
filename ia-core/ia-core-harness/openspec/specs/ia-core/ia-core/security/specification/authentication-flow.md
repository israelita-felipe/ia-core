# Authentication Flow Specification

## Overview

The authentication flow in ia-core-security* uses JWT (JSON Web Tokens) for stateless authentication. The system supports:

- User login with username/password
- JWT access token generation (1 hour expiration)
- JWT refresh token generation (7 days expiration)
- First-time system initialization with admin user creation
- Token validation and user extraction

## Authentication Components

### Key Classes

- `AuthenticationService<R>` - Generic authentication interface
- `JwtAuthenticationService` - JWT-specific authentication interface
- `CoreJwtAuthenticationService` - JWT implementation
- `JwtManager` - JWT token management interface
- `JwtCoreManager` - JWT implementation with singleton pattern
- `AuthenticationRequest` - Login request DTO
- `AuthenticationResponse` - Login response with tokens
- `AuthenticationManager` (View) - View-layer authentication management
- `DefaultAuthenticationManager` - Default view authentication implementation

## Authentication Flow Diagrams

### Login Flow

```mermaid
sequenceDiagram
    participant User as User
    participant View as LoginView
    participant AuthMgr as AuthenticationManager
    participant AuthSvc as AuthenticationService
    participant UserRepo as UserRepository
    participant JwtMgr as JwtManager
    participant PrivRepo as PrivilegeRepository

    User->>View: Enter credentials (username, password)
    View->>AuthMgr: authenticate(request)
    AuthMgr->>AuthSvc: login(request, passwordChecker)

    alt First-time initialization
        AuthSvc->>UserRepo: count()
        UserRepo-->>AuthSvc: 0 users
        AuthSvc->>AuthSvc: initializeSecurity() = true
        AuthSvc->>AuthSvc: createFirstUser(request)
        AuthSvc->>PrivRepo: findAll()
        PrivRepo-->>AuthSvc: all privileges
        AuthSvc->>AuthSvc: buildUserWithAllPrivileges()
        AuthSvc->>UserRepo: save(user)
        UserRepo-->>AuthSvc: user saved
    else Normal login
        AuthSvc->>UserRepo: findByUserCode(username)
        UserRepo-->>AuthSvc: User entity
        AuthSvc->>AuthSvc: validate password
    end

    AuthSvc->>UserRepo: findByUserCode(username)
    UserRepo-->>AuthSvc: User with roles/privileges
    AuthSvc->>AuthSvc: extract functionalities
    AuthSvc->>JwtMgr: generateToken(userCode, userName, expiration, functionalities)
    JwtMgr->>JwtMgr: build JWT claims
    JwtMgr->>JwtMgr: sign with secret key
    JwtMgr-->>AuthSvc: access token
    AuthSvc->>JwtMgr: generateRefreshToken(userCode, userName, expiration)
    JwtMgr-->>AuthSvc: refresh token
    AuthSvc-->>AuthMgr: AuthenticationResponse(tokens)
    AuthMgr-->>View: AuthenticationResponse
    View-->>User: JWT tokens stored
```

### JWT Token Generation Flow

```mermaid
flowchart TD
    A[Start: generateToken] --> B{Validate inputs}
    B -->|userCode null| C[Throw NullPointerException]
    B -->|userName null| C
    B -->|functionalities null| C
    B -->|All valid| D[Get current date]
    D --> E[Calculate expiration date]
    E --> F[Build JWT Builder]
    F --> G[Add functionalities claim]
    G --> H[Add userName claim]
    H --> I[Set subject to userCode]
    I --> J[Set issuedAt]
    J --> K[Set expiration]
    K --> L[Get signing key from secret]
    L --> M[Sign token with key]
    M --> N[Compact token]
    N --> O[Return JWT string]

    style C fill:#ffcccc
    style L fill:#ffffcc
```

### Token Validation Flow

```mermaid
flowchart TD
    A[Start: validateToken] --> B{Token null?}
    B -->|Yes| C[Return false]
    B -->|No| D[Parse with secret key]
    D --> E{Signature valid?}
    E -->|No| F[Return false]
    E -->|Yes| G{Token malformed?}
    G -->|Yes| F
    G -->|No| H{Token expired?}
    H -->|Yes| F
    H -->|No| I{Token supported?}
    I -->|No| F
    I -->|Yes| J{Other JWT error?}
    J -->|Yes| F
    J -->|No| K[Return true]

    style C fill:#ffcccc
    style F fill:#ffcccc
    style K fill:#ccffcc
```

### First User Creation Flow

```mermaid
sequenceDiagram
    participant Admin as Admin
    participant View as LoginView
    participant AuthSvc as AuthenticationService
    participant UserRepo as UserRepository
    participant PrivRepo as PrivilegeRepository

    Admin->>View: Access system first time
    View->>AuthSvc: initializeSecurity()
    AuthSvc->>UserRepo: count()
    UserRepo-->>AuthSvc: 0
    AuthSvc-->>View: true (needs initialization)
    View->>Admin: Show first user setup form
    Admin->>View: Enter username and password
    View->>AuthSvc: createFirstUser(request)

    AuthSvc->>AuthSvc: Check initializeSecurity()
    alt Security already initialized
        AuthSvc-->>View: Throw ServiceException
    else Security not initialized
        AuthSvc->>AuthSvc: buildUserWithPrivileges()
        AuthSvc->>PrivRepo: findAll()
        PrivRepo-->>AuthSvc: List<Privilege>
        loop For each privilege
            AuthSvc->>AuthSvc: buildUserPrivilegeWithAllOperations()
            AuthSvc->>AuthSvc: Create all CRUD operations
        end
        AuthSvc->>UserRepo: save(user)
        UserRepo-->>AuthSvc: Saved user with all privileges
        AuthSvc-->>View: UserDTO
    end
```

## Detailed Flow Specifications

### 1. Login Process

**Entry Point:** `AuthenticationService.login(R request, BiFunction<String, String, Boolean> passwordChecker)`

**Steps:**

1. **Validate Request**
   - Check if request is not null
   - Check if username (codUsuario) is not null
   - Check if password (senha) is not null

2. **Check First-Time Initialization**
   - Call `initializeSecurity()` to check if users exist
   - If `userRepository.count() == 0`, system needs initialization

3. **Retrieve User**
   - Call `userRepository.findByUserCode(username)`
   - If not found, throw `UserNotFountException`

4. **Validate Password**
   - Use provided `passwordChecker` function
   - Compare input password with stored hash
   - If invalid, throw `InvalidPasswordException`

5. **Extract User Functionalities**
   - Get user's roles
   - Get user's privileges (direct and via roles)
   - Extract functionality names from privileges
   - Combine into a collection of functionality strings

6. **Generate Access Token**
   - Call `JwtManager.generateToken(userCode, userName, expiration, functionalities)`
   - Access token expiration: 1 hour (configurable)
   - Include functionalities in JWT claims
   - Include userName in JWT claims
   - Subject = userCode

7. **Generate Refresh Token**
   - Call `JwtManager.generateRefreshToken(userCode, userName, expiration)`
   - Refresh token expiration: 7 days (configurable)
   - Does NOT include functionalities (simpler token)

8. **Build Response**
   - Create `AuthenticationResponse` with both tokens
   - Return to caller

**Security Concerns:**
- Password validation is delegated to caller (passwordChecker) - ensure it uses proper hashing
- No rate limiting on login attempts
- No account lockout on failed attempts
- Password stored in plain text in request (should be hashed before transmission)

### 2. JWT Token Generation

**Entry Point:** `JwtManager.generateToken(String userCode, String userName, long expiration, Collection<String> functionalities)`

**Implementation:** `JwtCoreManager.generateToken()`

**Steps:**

1. **Validate Inputs**
   - Check userCode is not null (throw NullPointerException if null)
   - Check userName is not null (throw NullPointerException if null)
   - Check functionalities is not null (throw NullPointerException if null)
   - Context can be null (optional)

2. **Calculate Dates**
   - Current date = `new Date()`
   - Expiration date = current + expiration milliseconds

3. **Build JWT**
   - Use `Jwts.builder()`
   - Add claim: `claim.functionalities` = functionalities collection
   - Add claim: `claim.userName` = userName
   - Set subject = userCode
   - Set issuedAt = current date
   - Set expiration = expiration date

4. **Sign Token**
   - Get signing key from secret: `getKey(getSecret())`
   - Sign with HMAC-SHA algorithm
   - Secret is Base64-encoded

5. **Compact and Return**
   - Call `.compact()` to generate string
   - Return JWT string

**JWT Structure:**
```
Header: {"alg":"HS256","typ":"JWT"}
Payload: {
  "claim.functionalities": ["FUNC1", "FUNC2", ...],
  "claim.userName": "user_display_name",
  "sub": "user_code",
  "iat": 1234567890,
  "exp": 1234571490
}
Signature: HMACSHA256(base64UrlEncode(header) + "." + base64UrlEncode(payload), secret)
```

**Security Concerns:**
- Default secret is hardcoded: `hvIRaPetw4yPjt65kITgF45T6UJ21ss7ppYhBnff55Tttredc9tty`
- Secret should be loaded from secure configuration (environment variable, vault)
- No token revocation mechanism
- No audience/issuer claims
- No JWT ID (jti) for tracking
- Signing key cached in static field (potential memory leak)

### 3. JWT Token Validation

**Entry Point:** `JwtManager.validateToken(String token)`

**Implementation:** `JwtCoreManager.validateToken()`

**Steps:**

1. **Null Check**
   - If token is null, return false

2. **Parse and Verify**
   - Use `Jwts.parser().verifyWith(getKey(getSecret())).build()`
   - Call `parseSignedClaims(token)`

3. **Handle Exceptions**
   - `SignatureException` → Invalid signature → return false
   - `MalformedJwtException` → Malformed token → return false
   - `ExpiredJwtException` → Token expired → return false
   - `UnsupportedJwtException` → Unsupported token → return false
   - `JwtException` → Other JWT error → return false

4. **Success**
   - If no exception, return true

**Security Concerns:**
- No token blacklist/revocation check
- No check for token reuse (replay attacks)
- No validation of issuer/audience
- Silent failure (returns false without logging)
- No distinction between different error types (information leakage prevention is good, but debugging is hard)

### 4. First User Creation

**Entry Point:** `AuthenticationService.createFirstUser(R request)`

**Implementation:** `CoreJwtAuthenticationService.createFirstUser()`

**Steps:**

1. **Validate Inputs**
   - Check request is not null
   - Check codUsuario is not null
   - Check senha is not null

2. **Check Security Initialization**
   - Call `initializeSecurity()` (checks if user count == 0)
   - If already initialized, throw `ServiceException("Security já foi inicializado")`

3. **Build User with Privileges**
   - Call `buildUserWithPrivileges(request)`

4. **Build User Entity**
   - Set `accountNotExpired = true`
   - Set `accountNotLocked = true` (NOTE: default is false in User entity, but set to true here)
   - Set `credentialsNotExpired = true`
   - Set `enabled = true`
   - Set `userCode = request.getCodUsuario()`
   - Set `userName = request.getCodUsuario()`
   - Set `password = request.getSenha()` (PLAIN TEXT - NOT HASHED)

5. **Retrieve All Privileges**
   - Call `privilegeRepository.findAll()`
   - If null, set empty privileges

6. **Build User Privileges**
   - For each privilege in system:
     - Create `UserPrivilege` with all CRUD operations
     - Operations: CREATE, READ, UPDATE, DELETE
     - Associate with user and privilege

7. **Save User**
   - Call `userRepository.save(user)`
   - Return mapped DTO

**Security Concerns:**
- **CRITICAL**: Password stored in PLAIN TEXT (not hashed)
- No password complexity validation
- No password confirmation check
- First user gets ALL privileges (no restriction)
- No audit log for first user creation
- `accountNotLocked` default is false in entity but set to true here (inconsistent)
- No way to revoke first user privileges later

### 5. Token Refresh Flow

**Entry Point:** `JwtManager.generateRefreshToken(String userCode, String userName, long expiration)`

**Implementation:** `JwtCoreManager.generateRefreshToken()`

**Steps:**

1. **Validate Inputs**
   - Check userCode is not null
   - Check userName is not null

2. **Calculate Dates**
   - Current date = `new Date()`
   - Expiration date = current + expiration (7 days)

3. **Build Refresh Token**
   - Use `Jwts.builder()`
   - Add claim: `claim.userName` = userName
   - Set subject = userCode
   - Set issuedAt = current date
   - Set expiration = expiration date
   - Sign with secret key

4. **Compact and Return**
   - Return JWT string

**Differences from Access Token:**
- Does NOT include functionalities claim
- Longer expiration (7 days vs 1 hour)
- Simpler payload (less data exposed)

**Security Concerns:**
- No refresh token rotation
- No refresh token revocation
- No limit on refresh token usage
- Same secret as access token
- No tracking of refresh tokens issued

## Authentication State Management

### Thread-Local Authentication Context

The authentication system does NOT use thread-local state for authentication. Instead:

- JWT tokens are stateless
- Each request includes the token in Authorization header
- Token is validated on each request
- User information is extracted from token claims

### View Layer Authentication

**Components:**
- `AuthenticationManager` - Interface for view authentication
- `DefaultAuthenticationManager` - Default implementation
- `AuthenticationBaseClient` - Client for authentication API calls
- `JwtUserProvider` - Provides user from JWT token
- `TokenRefreshManager` - Manages token refresh

**Flow:**
1. User enters credentials in LoginView
2. LoginView calls AuthenticationManager
3. AuthenticationManager uses AuthenticationBaseClient to call REST API
4. REST API returns JWT tokens
5. Tokens stored in browser (localStorage or sessionStorage)
6. Subsequent requests include Authorization header with token
7. JwtUserProvider extracts user info from token
8. TokenRefreshManager refreshes token before expiration

## Security Vulnerabilities Summary

### Critical Vulnerabilities

1. **Plain Text Password Storage**
   - Location: `CoreJwtAuthenticationService.buildUserWithPrivileges()`
   - Line: `password = request.getSenha()`
   - Impact: Passwords stored unencrypted in database
   - Fix: Use BCrypt or Argon2 to hash passwords before saving

2. **Hardcoded JWT Secret**
   - Location: `JwtCoreManager`
   - Line: `private String secret = "hvIRaPetw4yPjt65kITgF45T6UJ21ss7ppYhBnff55Tttredc9tty"`
   - Impact: All tokens can be forged if secret is known
   - Fix: Load from environment variable or secret management system

3. **No Password Hashing in Login**
   - Location: `AuthenticationService.login()`
   - Issue: Password validation delegated to caller without specification
   - Impact: May compare plain text passwords
   - Fix: Ensure passwordChecker uses proper hashing

### High Vulnerabilities

4. **No Rate Limiting**
   - Location: Login endpoint
   - Impact: Brute force attacks possible
   - Fix: Implement rate limiting (e.g., Spring Security + Resilience4j)

5. **No Account Lockout**
   - Location: User entity
   - Issue: `accountNotLocked` set to true by default
   - Impact: No protection against brute force
   - Fix: Implement lockout after N failed attempts

6. **No Token Revocation**
   - Location: JWT validation
   - Impact: Compromised tokens remain valid until expiration
   - Fix: Implement token blacklist or short-lived tokens with refresh

7. **First User Gets All Privileges**
   - Location: `createFirstUser()`
   - Impact: Excessive privilege for first user
   - Fix: Limit first user to specific admin privileges

### Medium Vulnerabilities

8. **No Password Complexity Validation**
   - Location: User creation
   - Impact: Weak passwords allowed
   - Fix: Implement password policy validation

9. **No JWT Audience/Issuer Claims**
   - Location: JWT generation
   - Impact: Tokens can be used across different applications
   - Fix: Add aud and iss claims

10. **No JWT ID (jti)**
    - Location: JWT generation
    - Impact: Cannot track individual tokens
    - Fix: Add jti claim for token tracking

11. **Silent Token Validation Failure**
    - Location: `validateToken()`
    - Impact: No logging of failed attempts
    - Fix: Log validation failures for security monitoring

12. **Inconsistent accountNotLocked Default**
    - Location: User entity vs createFirstUser
    - Issue: Entity default is false, but set to true in creation
    - Impact: Confusing behavior
    - Fix: Make default consistent

### Low Vulnerabilities

13. **No Password Confirmation**
    - Location: First user creation
    - Impact: Typo in password not caught
    - Fix: Add password confirmation field

14. **No Audit Logging**
    - Location: Authentication operations
    - Impact: Cannot track security events
    - Fix: Implement audit logging (LogOperation exists but not used)

15. **Static Signing Key Cache**
    - Location: `JwtCoreManager.signingKey`
    - Impact: Potential memory leak in long-running applications
    - Fix: Use proper key management or clear cache

## Bug Hunting Checklist

### Authentication Flow

- [ ] Verify passwords are hashed before saving to database
- [ ] Verify JWT secret is loaded from secure configuration
- [ ] Verify password validation uses proper hashing (BCrypt/Argon2)
- [ ] Verify rate limiting is implemented on login endpoint
- [ ] Verify account lockout after N failed attempts
- [ ] Verify token validation checks expiration correctly
- [ ] Verify token validation checks signature correctly
- [ ] Verify token validation handles all exception types
- [ ] Verify first user creation checks security initialization
- [ ] Verify first user cannot be created after initialization
- [ ] Verify first user password is hashed
- [ ] Verify first user privileges are appropriate (not all privileges)
- [ ] Verify access token expiration is appropriate (1 hour or less)
- [ ] Verify refresh token expiration is appropriate (7 days or less)
- [ ] Verify refresh token does not include sensitive claims
- [ ] Verify token generation includes all required claims
- [ ] Verify token extraction works correctly
- [ ] Verify token refresh mechanism exists
- [ ] Verify token refresh rotates tokens
- [ ] Verify token refresh validates old token

### JWT Security

- [ ] Verify JWT secret is at least 256 bits
- [ ] Verify JWT secret is Base64-encoded
- [ ] Verify JWT uses HMAC-SHA256 or stronger
- [ ] Verify JWT includes aud claim
- [ ] Verify JWT includes iss claim
- [ ] Verify JWT includes jti claim
- [ ] Verify JWT includes iat claim
- [ ] Verify JWT includes exp claim
- [ ] Verify JWT signature verification works
- [ ] Verify JWT expiration validation works
- [ ] Verify JWT malformed token handling works
- [ ] Verify JWT unsupported token handling works
- [ ] Verify JWT signature exception handling works
- [ ] Verify JWT parsing does not leak error details

### Thread Safety

- [ ] Verify JwtCoreManager singleton is thread-safe
- [ ] Verify double-checked locking is correct
- [ ] Verify volatile keyword is used correctly
- [ ] Verify signing key cache is thread-safe
- [ ] Verify concurrent token generation works
- [ ] Verify concurrent token validation works
