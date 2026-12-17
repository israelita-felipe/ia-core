# Design: Migração JwtCoreManager para security-service/authentication

## Visão geral

A migração move `JwtCoreManager` do módulo `ia-core-security-model` para `ia-core-security-service/authentication`, seguindo o padrão de injeção de dependência via construtor com `SecurityConfigurationProvider`.

## Mudanças por classe

### 1. JwtCoreManager (NOVO local)

**Pacote:** `com.ia.core.security.service.authentication`

**Construtor:**
```java
public JwtCoreManager(SecurityConfigurationProvider securityConfigurationProvider) {
    String secret = securityConfigurationProvider
        .getSecurityProperties()
        .getJwt()
        .getSecret();
    Objects.requireNonNull(secret, "secret não pode ser null");
    if (secret.isBlank()) {
        throw new IllegalArgumentException("ia-core.security.jwt.secret não pode estar em branco");
    }
    byte[] bytes = Decoders.BASE64.decode(secret);
    this.signingKey = Keys.hmacShaKeyFor(bytes);
}
```

**Mantido:** Toda a lógica JJWT (generateToken, validateToken, etc.) permanece inalterada.

**Interface:** Continua implementando `JwtManager` (mantida no model).

### 2. JwtCoreManager (EXCLUÍDO do model)

**Caminho:** `ia-core-security-model/src/main/java/com/ia/core/security/model/authentication/JwtCoreManager.java`

**Ação:** Excluir fisicamente.

### 3. CoreRestSecurityConfig (import atualizado)

- Altera import: `model.authentication.JwtCoreManager` → `service.authentication.JwtCoreManager`
- Construtor mantém injeção direta do bean `JwtCoreManager` (agora `@Service` no security-service)

### 4. CoreJwtAuthenticationFilter (import atualizado)

- Altera import para o novo pacote

### 5. CoreJwtAuthenticationService (import atualizado)

- Altera import para o novo pacote

### 6. CoreSecurityServiceConfiguration (import atualizado + @Bean)

- Altera import para o novo pacote
- `@Bean authenticationService()` injeta o novo bean `JwtCoreManager`

## Diagrama (textual)

### Antes

```
ia-core-security-model
    └─┬ authentication/
        └─ JwtCoreManager (@Value("${jwt.secret}"))
            implements JwtManager

ia-core-security-service
    └─┬ config/
        └─ SecurityConfigurationProvider (@Component)
```

### Depois

```
ia-core-security-model
    └─┬ authentication/
        └─ JwtManager (interface, mantida)
            AuthenticationRequest, AuthenticationResponse, JwtToken, TokenValidationResult

ia-core-security-service
    ├─┬ authentication/
    │   └─ JwtCoreManager (@Service, injeta SecurityConfigurationProvider)
    │       implements JwtManager
    └─┬ config/
        └─ SecurityConfigurationProvider (@Component)
```

## Rastreabilidade com OpenSpec specs existentes

Nenhuma spec OpenSpec existente relacionada diretamente a esta mudança.

## Critérios de aceite

1. `JwtCoreManager` existe apenas em `ia-core-security-service/.../authentication/`
2. `JwtCoreManager` não existe mais em `ia-core-security-model/.../authentication/`
3. `JwtCoreManager` injeta `SecurityConfigurationProvider` via construtor
4. `JwtCoreManager` obtém secret via `getSecurityProperties().getJwt().getSecret()`
5. Nenhum código de produção importa `com.ia.core.security.model.authentication.JwtCoreManager`
6. `JwtManager` interface permanece no model
7. Compilação sem erros
8. Testes passam
