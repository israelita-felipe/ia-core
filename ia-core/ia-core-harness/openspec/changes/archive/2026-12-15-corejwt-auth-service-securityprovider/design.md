# Design: CoreJwtAuthenticationService com SecurityConfigurationProvider

## Visão geral

`CoreJwtAuthenticationService` recebe `SecurityConfigurationProvider` via construtor e obtém tempos de expiração de JWT das propriedades configuradas, em vez de constantes hardcoded.

## Mudanças por classe

### 1. CoreJwtAuthenticationService

**Campo novo:** `private final SecurityConfigurationProvider securityConfigurationProvider;`

**Construtor:** `@RequiredArgsConstructor` (Lombok) inclui o novo campo como último parâmetro.

**Métodos alterados:**
- `getExpirationTime()`: retorna `securityConfigurationProvider.getSecurityProperties().getJwt().getExpiration()`
- `getRefreshExpirationTime()`: retorna `securityConfigurationProvider.getSecurityProperties().getJwt().getRefreshExpiration()`

**Removido:** Constantes `TOKEN_EXPIRATION_HOURS` e `REFRESH_TOKEN_EXPIRATION_DAYS`, import de `TimeUnit`.

### 2. SecurityProperties.JwtConfig

**Campo novo:** `private long refreshExpiration = 604800000L;` (7 dias em ms)

### 3. SecurityPropertiesConstants

**Constante nova:** `public static final String JWT_REFRESH_EXPIRATION = "security.jwt.refresh-expiration";`

### 4. SecurityConfigurationProvider

- `JWT_REFRESH_EXPIRATION` adicionado a `ALLOWED_CHAVES`
- `validar()`: case para validar `refreshExpiration` como long > 0
- `aplicar()`: case para `setRefreshExpiration(Long.parseLong(valor))`
- `buildConfigurations()`: registro da config
- `createProperties()`: registro da property

### 5. CoreSecurityServiceConfiguration

- `@Bean authenticationService()` recebe `SecurityConfigurationProvider` e o repassa para `CoreJwtAuthenticationService`

## Diagrama (textual)

```
SecurityConfigurationProvider (@Component)
    └─ getSecurityProperties().getJwt()
        ├─ getExpiration()        → usado por getExpirationTime()
        └─ getRefreshExpiration() → usado por getRefreshExpirationTime()

CoreJwtAuthenticationService (@RequiredArgsConstructor)
    └─ securityConfigurationProvider (injetado via construtor)
```

## Critérios de aceite

Veja `proposal.md` seção "Critérios de aceite".
