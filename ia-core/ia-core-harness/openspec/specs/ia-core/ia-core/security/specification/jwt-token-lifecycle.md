# JWT Token Lifecycle Specification

## Overview

The JWT (JSON Web Token) lifecycle in ia-core-security* manages the complete lifecycle of access and refresh tokens from generation to expiration. The system uses:

- **Access Tokens** - Short-lived tokens (1 hour) for API access
- **Refresh Tokens** - Long-lived tokens (7 days) for token renewal
- **Stateless Authentication** - No server-side token storage
- **HMAC-SHA256 Signing** - Cryptographic signature verification

## Token Lifecycle Components

### Key Classes

- `JwtManager` - JWT token management interface
- `JwtCoreManager` - JWT implementation with singleton pattern
- `AuthenticationRequest` - Login request
- `AuthenticationResponse` - Login response with tokens
- `JwtToken` - Token model (if exists)
- `TokenValidationResult` - Token validation status

## Token Lifecycle Diagrams

### Complete Token Lifecycle

```mermaid
stateDiagram-v2
    [*] --> Generated: User authenticates
    Generated --> Active: Token issued
    Active --> Validating: API request
    Validating --> Active: Token valid
    Validating --> Expired: Token expired
    Validating --> Invalid: Signature invalid
    Active --> Expired: Time passes
    Expired --> Refreshed: Refresh token used
    Refreshed --> Active: New access token
    Expired --> [*]: No refresh token
    Invalid --> [*]: Authentication required
    Active --> Revoked: User logout (not implemented)
    Revoked --> [*]
```

### Access Token Generation Flow

```mermaid
flowchart TD
    A[Start: User Login] --> B[Validate Credentials]
    B --> C{Credentials Valid?}
    C -->|No| D[Return Error]
    C -->|Yes| E[Load User from DB]
    E --> F[Extract User Functionalities]
    F --> G[Get User Code]
    G --> H[Get User Name]
    H --> I[Calculate Expiration]
    I --> J[Build JWT Claims]
    J --> K[Add Functionalities Claim]
    K --> L[Add User Name Claim]
    L --> M[Set Subject to User Code]
    M --> N[Set Issued At]
    N --> O[Set Expiration]
    O --> P[Get Signing Key]
    P --> Q[Sign Token]
    Q --> R[Compact Token]
    R --> S[Return Access Token]

    style D fill:#ffcccc
    style S fill:#ccffcc
```

### Refresh Token Generation Flow

```mermaid
flowchart TD
    A[Start: Token Refresh] --> B[Validate Refresh Token]
    B --> C{Token Valid?}
    C -->|No| D[Return Error]
    C -->|Yes| E[Extract User Code]
    E --> F[Extract User Name]
    F --> G[Calculate Expiration]
    G --> H[Build JWT Claims]
    H --> I[Add User Name Claim]
    I --> J[Set Subject to User Code]
    J --> K[Set Issued At]
    K --> L[Set Expiration]
    L --> M[Get Signing Key]
    M --> N[Sign Token]
    N --> O[Compact Token]
    O --> P[Generate New Access Token]
    P --> Q[Return Both Tokens]

    style D fill:#ffcccc
    style Q fill:#ccffcc
```

### Token Validation Flow

```mermaid
flowchart TD
    A[Start: Validate Token] --> B{Token Null?}
    B -->|Yes| C[Return Invalid]
    B -->|No| D[Parse JWT with Secret]
    D --> E{Signature Valid?}
    E -->|No| C
    E -->|Yes| F{Token Malformed?}
    F -->|Yes| C
    F -->|No| G{Token Expired?}
    G -->|Yes| H[Return Expired]
    G -->|No| I{Token Supported?}
    I -->|No| C
    I -->|Yes| J{Other Error?}
    J -->|Yes| C
    J -->|No| K[Return Valid]

    style C fill:#ffcccc
    style H fill:#ffffcc
    style K fill:#ccffcc
```

### Token Usage Flow

```mermaid
sequenceDiagram
    participant Client as Client Application
    participant API as REST API
    participant Filter as JWT Filter
    participant JwtMgr as JwtManager
    participant Service as Secured Service

    Client->>API: Request with Authorization header
    API->>Filter: Intercept request
    Filter->>Filter: Extract token from header
    Filter->>JwtMgr: validateToken(token)
    JwtMgr->>JwtMgr: Parse and verify signature
    JwtMgr->>JwtMgr: Check expiration
    JwtMgr-->>Filter: true/false
    alt Token Valid
        Filter->>JwtMgr: getUserCodeFromJWT(token)
        JwtMgr-->>Filter: userCode
        Filter->>JwtMgr: getUserNameFromJWT(token)
        JwtMgr-->>Filter: userName
        Filter->>JwtMgr: getFunctionalitiesFromJWT(token)
        JwtMgr-->>Filter: functionalities
        Filter->>Service: Set authentication context
        Service->>Service: Process request
        Service-->>API: Response
        API-->>Client: Response
    else Token Invalid
        Filter-->>API: 401 Unauthorized
        API-->>Client: 401 Unauthorized
    end
```

## Detailed Lifecycle Specifications

### 1. Token Generation

**Entry Point:** `JwtManager.generateToken(String userCode, String userName, long expiration, Collection<String> functionalities)`

**Implementation:** `JwtCoreManager.generateToken()`

**Steps:**

1. **Input Validation**
   - Check `userCode` is not null → throw `NullPointerException` if null
   - Check `userName` is not null → throw `NullPointerException` if null
   - Check `functionalities` is not null → throw `NullPointerException` if null
   - Context can be null (optional parameter)

2. **Calculate Dates**
   - `currentDate = new Date()`
   - `expirationDate = new Date(currentDate.getTime() + expiration)`

3. **Build JWT Claims**
   ```java
   Jwts.builder()
       .claim("claim.functionalities", functionalities)
       .claim("claim.userName", userName)
       .subject(userCode)
       .issuedAt(currentDate)
       .expiration(expirationDate)
   ```

4. **Sign Token**
   - Get signing key: `getKey(getSecret())`
   - Sign with HMAC-SHA256 algorithm
   - Secret is Base64-encoded string

5. **Compact and Return**
   - Call `.compact()` to generate string
   - Return JWT string

**Access Token Structure:**
```
Header: {"alg":"HS256","typ":"JWT"}
Payload: {
  "claim.functionalities": ["FUNC_USER_READ", "FUNC_USER_WRITE", ...],
  "claim.userName": "John Doe",
  "sub": "johndoe",
  "iat": 1696560000,
  "exp": 1696563600
}
Signature: HMACSHA256(base64UrlEncode(header) + "." + base64UrlEncode(payload), secret)
```

**Expiration Times:**
- Access token: 1 hour (3,600,000 ms)
- Refresh token: 7 days (604,800,000 ms)

**Security Concerns:**
- **CRITICAL**: Hardcoded secret key
- **HIGH**: No token ID (jti) for tracking
- **HIGH**: No audience (aud) claim
- **HIGH**: No issuer (iss) claim
- **MEDIUM**: Functionalities in token can become stale
- **MEDIUM**: No token-specific expiration per user
- **LOW**: No custom claims for additional security

### 2. Refresh Token Generation

**Entry Point:** `JwtManager.generateRefreshToken(String userCode, String userName, long expiration)`

**Implementation:** `JwtCoreManager.generateRefreshToken()`

**Steps:**

1. **Input Validation**
   - Check `userCode` is not null → throw `NullPointerException` if null
   - Check `userName` is not null → throw `NullPointerException` if null

2. **Calculate Dates**
   - `currentDate = new Date()`
   - `expirationDate = new Date(currentDate.getTime() + expiration)`

3. **Build JWT Claims**
   ```java
   Jwts.builder()
       .claim("claim.userName", userName)
       .subject(userCode)
       .issuedAt(currentDate)
       .expiration(expirationDate)
   ```

4. **Sign Token**
   - Get signing key: `getKey(getSecret())`
   - Sign with HMAC-SHA256 algorithm

5. **Compact and Return**
   - Call `.compact()` to generate string
   - Return JWT string

**Refresh Token Structure:**
```
Header: {"alg":"HS256","typ":"JWT"}
Payload: {
  "claim.userName": "John Doe",
  "sub": "johndoe",
  "iat": 1696560000,
  "exp": 1697164800
}
Signature: HMACSHA256(base64UrlEncode(header) + "." + base64UrlEncode(payload), secret)
```

**Differences from Access Token:**
- Does NOT include `claim.functionalities`
- Longer expiration (7 days vs 1 hour)
- Simpler payload (less data exposed)

**Security Concerns:**
- **CRITICAL**: No refresh token rotation
- **CRITICAL**: No refresh token revocation
- **HIGH**: No limit on refresh token usage
- **HIGH**: Same secret as access token
- **MEDIUM**: No tracking of issued refresh tokens
- **MEDIUM**: Refresh token can be reused indefinitely
- **LOW**: No refresh token expiration per user

### 3. Token Validation

**Entry Point:** `JwtManager.validateToken(String token)`

**Implementation:** `JwtCoreManager.validateToken()`

**Steps:**

1. **Null Check**
   - If token is null, return `false`

2. **Parse and Verify**
   ```java
   Jwts.parser()
       .verifyWith(getKey(getSecret()))
       .build()
       .parseSignedClaims(token)
   ```

3. **Handle Exceptions**
   - `SignatureException` → Invalid signature → return `false`
   - `MalformedJwtException` → Malformed token → return `false`
   - `ExpiredJwtException` → Token expired → return `false`
   - `UnsupportedJwtException` → Unsupported token → return `false`
   - `JwtException` → Other JWT error → return `false`

4. **Success**
   - If no exception, return `true`

**Validation Checks:**
- Signature verification using secret key
- Token format validation
- Expiration date validation
- Algorithm validation (must be HMAC-SHA256)

**Security Concerns:**
- **HIGH**: No token blacklist check
- **HIGH**: No replay attack prevention
- **MEDIUM**: Silent failure (no logging)
- **MEDIUM**: No distinction between error types
- **LOW**: No validation of issuer/audience
- **LOW**: No validation of token ID (jti)

### 4. Token Extraction

**Extract User Code:**

**Entry Point:** `JwtManager.getUserCodeFromJWT(String token)`

**Steps:**
1. Check token is not null → throw `NullPointerException` if null
2. Parse JWT with secret key
3. Extract subject claim
4. Return user code

**Extract User Name:**

**Entry Point:** `JwtManager.getUserNameFromJWT(String token)`

**Steps:**
1. Check token is not null → throw `NullPointerException` if null
2. Parse JWT with secret key
3. Extract `claim.userName` claim
4. Return user name

**Extract Functionalities:**

**Entry Point:** `JwtManager.getFunctionalitiesFromJWT(String token)`

**Steps:**
1. Check token is not null → throw `NullPointerException` if null
2. Parse JWT with secret key
3. Extract `claim.functionalities` claim
4. Return collection of functionality names

**Security Concerns:**
- **MEDIUM**: No validation of extracted values
- **LOW**: No null safety on claim extraction
- **LOW**: No type safety on claim extraction

### 5. Token Storage

**Client-Side Storage:**
- Access tokens stored in browser (localStorage or sessionStorage)
- Refresh tokens stored in browser (localStorage or httpOnly cookie)
- No server-side token storage (stateless)

**Storage Options:**

1. **localStorage**
   - Pros: Easy to access, persists across sessions
   - Cons: Vulnerable to XSS attacks

2. **sessionStorage**
   - Pros: Cleared on tab close
   - Cons: Vulnerable to XSS attacks

3. **httpOnly Cookie**
   - Pros: Not accessible via JavaScript, protected from XSS
   - Cons: Vulnerable to CSRF attacks

**Current Implementation:**
- Not specified in code (client-side responsibility)
- Likely using localStorage or sessionStorage

**Security Concerns:**
- **HIGH**: No specification for secure token storage
- **HIGH**: No httpOnly cookie option
- **MEDIUM**: No SameSite cookie attribute
- **MEDIUM**: No secure cookie flag (HTTPS only)

### 6. Token Refresh Flow

**Flow:**

1. **Client Detects Expiration**
   - Client checks token expiration
   - Or receives 401 Unauthorized from API

2. **Client Requests Refresh**
   - Send refresh token to refresh endpoint
   - Include refresh token in Authorization header

3. **Server Validates Refresh Token**
   - Validate refresh token signature
   - Check refresh token expiration
   - Extract user code from refresh token

4. **Server Generates New Tokens**
   - Load user from database
   - Extract current user functionalities
   - Generate new access token
   - Generate new refresh token (optional rotation)

5. **Server Returns New Tokens**
   - Return new access token
   - Return new refresh token (if rotated)

6. **Client Updates Storage**
   - Replace old access token with new
   - Replace old refresh token with new (if rotated)

**Security Concerns:**
- **CRITICAL**: No refresh token rotation implemented
- **CRITICAL**: No refresh token revocation
- **HIGH**: No limit on refresh attempts
- **MEDIUM**: No refresh token tracking
- **LOW**: No refresh token family tracking

### 7. Token Expiration Handling

**Access Token Expiration:**

1. **Client-Side Detection**
   - Check `exp` claim in JWT
   - Compare with current time
   - If expired, request refresh

2. **Server-Side Detection**
   - Validate token on each request
   - Check expiration claim
   - If expired, return 401 Unauthorized

**Refresh Token Expiration:**

1. **Client-Side Detection**
   - Check `exp` claim in JWT
   - If expired, force re-authentication

2. **Server-Side Detection**
   - Validate refresh token
   - Check expiration claim
   - If expired, return 401 Unauthorized

**Expiration Times:**
- Access token: 1 hour
- Refresh token: 7 days

**Security Concerns:**
- **MEDIUM**: No sliding expiration
- **MEDIUM**: No idle timeout
- **LOW**: No configurable expiration per user
- **LOW**: No warning before expiration

### 8. Token Revocation (Not Implemented)

**Current State:**
- No token revocation mechanism
- Tokens remain valid until expiration
- No way to invalidate compromised tokens

**Recommended Implementation:**

1. **Token Blacklist**
   - Store revoked token IDs in database
   - Check blacklist on validation
   - Clean up expired tokens

2. **Token Version**
   - Store token version in user entity
   - Increment on revocation
   - Check version in token validation

3. **Short-Lived Tokens**
   - Use very short access token expiration (5-15 minutes)
   - Force frequent refresh
   - Reduce window of compromise

**Security Concerns:**
- **CRITICAL**: No token revocation mechanism
- **HIGH**: Compromised tokens remain valid until expiration
- **HIGH**: No way to force logout
- **MEDIUM**: No way to revoke all user tokens

## Security Vulnerabilities Summary

### Critical Vulnerabilities

1. **Hardcoded JWT Secret**
   - Location: `JwtCoreManager.secret`
   - Value: `hvIRaPetw4yPjt65kITgF45T6UJ21ss7ppYhBnff55Tttredc9tty`
   - Impact: All tokens can be forged if secret is known
   - Fix: Load from environment variable or secret management system

2. **No Token Revocation**
   - Location: Token validation
   - Impact: Compromised tokens remain valid until expiration
   - Fix: Implement token blacklist or version-based revocation

3. **No Refresh Token Rotation**
   - Location: Token refresh flow
   - Impact: Compromised refresh token can be reused indefinitely
   - Fix: Implement refresh token rotation on each use

### High Vulnerabilities

4. **No Token ID (jti)**
   - Location: JWT generation
   - Impact: Cannot track individual tokens for revocation
   - Fix: Add jti claim with unique identifier

5. **No Audience (aud) Claim**
   - Location: JWT generation
   - Impact: Tokens can be used across different applications
   - Fix: Add aud claim to restrict token usage

6. **No Issuer (iss) Claim**
   - Location: JWT generation
   - Impact: Cannot verify token origin
   - Fix: Add iss claim to identify token issuer

7. **No Replay Attack Prevention**
   - Location: Token validation
   - Impact: Captured tokens can be replayed
   - Fix: Implement token nonce or timestamp validation

8. **No Limit on Refresh Attempts**
   - Location: Token refresh
   - Impact: Brute force attacks on refresh tokens
   - Fix: Implement rate limiting on refresh endpoint

### Medium Vulnerabilities

9. **Stale Functionalities in Token**
   - Location: Access token
   - Impact: User retains access after privileges revoked
   - Fix: Use short-lived tokens or check privileges on each request

10. **No Token Blacklist**
    - Location: Token validation
    - Impact: Cannot invalidate specific tokens
    - Fix: Implement token blacklist with TTL

11. **Silent Token Validation Failure**
    - Location: `validateToken()`
    - Impact: No logging of failed attempts
    - Fix: Log validation failures for security monitoring

12. **No Refresh Token Tracking**
    - Location: Token refresh
    - Impact: Cannot track issued refresh tokens
    - Fix: Store refresh token IDs in database

13. **No Secure Token Storage Specification**
    - Location: Client-side storage
    - Impact: Tokens vulnerable to XSS attacks
    - Fix: Specify httpOnly cookie storage

### Low Vulnerabilities

14. **No Configurable Expiration Per User**
    - Location: Token generation
    - Impact: Cannot adjust security per user
    - Fix: Add user-specific expiration configuration

15. **No Sliding Expiration**
    - Location: Token refresh
    - Impact: Users logged out after fixed time
    - Fix: Implement sliding expiration for active users

16. **No Idle Timeout**
    - Location: Token validation
    - Impact: No auto-logout on inactivity
    - Fix: Implement idle timeout check

17. **No Warning Before Expiration**
    - Location: Client-side
    - Impact: Users surprised by logout
    - Fix: Implement expiration warning

## Bug Hunting Checklist

### Token Generation

- [ ] Verify JWT secret is loaded from secure configuration
- [ ] Verify JWT secret is Base64-encoded
- [ ] Verify JWT secret is at least 256 bits
- [ ] Verify JWT uses HMAC-SHA256 or stronger
- [ ] Verify JWT includes jti claim
- [ ] Verify JWT includes aud claim
- [ ] Verify JWT includes iss claim
- [ ] Verify JWT includes iat claim
- [ ] Verify JWT includes exp claim
- [ ] Verify JWT includes sub claim
- [ ] Verify access token expiration is appropriate (1 hour or less)
- [ ] Verify refresh token expiration is appropriate (7 days or less)
- [ ] Verify functionalities claim is included in access token
- [ ] Verify functionalities claim is NOT included in refresh token
- [ ] Verify userName claim is included in both tokens
- [ ] Verify userCode is used as subject
- [ ] Verify token is signed with correct key
- [ ] Verify token is compacted correctly

### Token Validation

- [ ] Verify token null check works
- [ ] Verify signature validation works
- [ ] Verify malformed token handling works
- [ ] Verify expired token handling works
- [ ] Verify unsupported token handling works
- [ ] Verify JWT exception handling works
- [ ] Verify token blacklist is checked (if implemented)
- [ ] Verify token version is checked (if implemented)
- [ ] Verify issuer is validated (if implemented)
- [ ] Verify audience is validated (if implemented)
- [ ] Verify validation failures are logged
- [ ] Verify validation returns false on all errors

### Token Extraction

- [ ] Verify userCode extraction works
- [ ] Verify userName extraction works
- [ ] Verify functionalities extraction works
- [ ] Verify null token throws NullPointerException
- [ ] Verify missing claims are handled
- [ ] Verify claim type safety is maintained

### Token Refresh

- [ ] Verify refresh token validation works
- [ ] Verify new access token is generated
- [ ] Verify new refresh token is generated (if rotation implemented)
- [ ] Verify old refresh token is invalidated (if rotation implemented)
- [ ] Verify refresh attempts are rate limited
- [ ] Verify refresh token tracking works (if implemented)
- [ ] Verify refresh token family tracking works (if implemented)

### Token Storage

- [ ] Verify tokens are stored securely on client
- [ ] Verify httpOnly cookie is used (if implemented)
- [ ] Verify secure flag is set (if using cookies)
- [ ] Verify SameSite attribute is set (if using cookies)
- [ ] Verify tokens are not exposed to XSS (if using localStorage)

### Token Expiration

- [ ] Verify access token expiration is enforced
- [ ] Verify refresh token expiration is enforced
- [ ] Verify expiration check uses correct time
- [ ] Verify expiration check handles time zones
- [ ] Verify sliding expiration works (if implemented)
- [ ] Verify idle timeout works (if implemented)
- [ ] Verify expiration warning works (if implemented)

### Token Revocation

- [ ] Verify token blacklist works (if implemented)
- [ ] Verify token version check works (if implemented)
- [ ] Verify all user tokens can be revoked (if implemented)
- [ ] Verify specific token can be revoked (if implemented)
- [ ] Verify revoked tokens are cleaned up (if implemented)
