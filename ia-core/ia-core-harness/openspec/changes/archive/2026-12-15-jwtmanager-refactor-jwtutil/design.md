# Design: Refatoração JwtManager com JwtUtil centralizado

## Visão geral da arquitetura

A refatoração introduz uma camada de utilitários estáticos (`JwtUtil`) para centralizar a lógica de baixo nível de manipulação de JWT (JJWT), e torna a interface `JwtManager` mais enxuta com métodos `default` que delegam a `JwtUtil`. A interface `JwtManager` migra para `security-service-model`, e a camada view passa a ter sua própria implementação (`JwtCoreViewManager`) registrada como bean.

## Diagrama arquitetural (textual)

### Antes

```
ia-core-security-model
  └─ authentication/
      └─ JwtManager (interface, sem métodos default)

ia-core-security-service
  └─ authentication/
      └─ JwtCoreManager (@Service, implementa JwtManager, lógica JJWT embarcada)

ia-core-security-view
  └─ authentication/
      ├─ TokenRefreshManager (@Component, injeta JwtManager)
      ├─ JwtUserProvider (injeta JwtManager)
      └─ AuthenticationDetails (injeta JwtManager)
      └─ (sem implementação própria de JwtManager; depende de beans do service/rest)

ia-core-rest
  └─ CoreRestSecurityConfig (injeta JwtManager)
```

### Depois

```
ia-core-security-service-model
  └─ authentication/
      ├─ JwtUtil (nova: métodos estáticos, construtor privado)
      └─ JwtManager (migrado daqui: interface com métodos default delegando a JwtUtil)

ia-core-security-service
  └─ authentication/
      └─ JwtCoreManager (@Service, implementa JwtManager, delega a JwtUtil)

ia-core-security-view
  └─ authentication/
      ├─ JwtCoreViewManager (nova: implementa JwtManager, delega a JwtUtil, @Component/@Bean)
      ├─ TokenRefreshManager (@Component, injeta JwtManager do bean JwtCoreViewManager)
      ├─ JwtUserProvider (injeta JwtManager do bean JwtCoreViewManager)
      └─ AuthenticationDetails (injeta JwtManager do bean JwtCoreViewManager)

ia-core-rest
  └─ CoreRestSecurityConfig (injeta JwtManager do bean JwtCoreManager do service)
```

## Mudanças por classe

### 1. JwtUtil (NOVO — security-service-model)

**Pacote:** `com.ia.core.security.service.model.authentication`

**Classe utilitária final com construtor privado e métodos estáticos:**

```java
public final class JwtUtil {
    private JwtUtil() {} // construtor privado

    public static SecretKey buildSecretKey(String base64Secret) { ... }
    public static String extractSubject(String token, SecretKey key) { ... }
    public static <T> T extractClaim(String token, SecretKey key, ...) { ... }
    public static boolean validateSignature(String token, SecretKey key) { ... }
    public static long extractExpiration(String token, SecretKey key) { ... }
    public static boolean isTokenExpired(String token, SecretKey key) { ... }
}
```

### 2. JwtManager (MIGRADO — security-service-model)

**Origem:** `ia-core-security-model/.../authentication/JwtManager.java`

**Destino:** `ia-core-security-service-model/.../authentication/JwtManager.java`

**Métodos default adicionados:**

```java
default long getExpirationFromToken(String token) {
    // delega a JwtUtil (requer SecretKey; pode obter via ConfigurationProvider ou parâmetro)
}
```

> Nota: Como `JwtUtil` precisa de `SecretKey` (derivado de `jwt.secret`), os métodos default podem delegar a um provedor de configuração ou assumir que a chave está disponível via `SecurityConfigurationProvider`. O design exato será definido na implementação.

### 3. JwtCoreManager (ATUALIZADO — security-service/authentication)

**Delegação para `JwtUtil`:**
- `getExpirationFromToken(token)` → `JwtUtil.extractExpiration(token, secretKey)`
- `validateToken(token)` → `JwtUtil.validateSignature(token, secretKey)` + validações de expiração
- Outros métodos de extração de claim → `JwtUtil.extractClaim(...)`

### 4. JwtCoreViewManager (NOVO — security-view/authentication)

**Pacote:** `com.ia.core.security.service.authentication`

**Classe:** `@Component` ou bean declarado na configuração da view.

**Implementa:** `JwtManager` delegando toda a lógica para `JwtUtil`.

### 5. TokenRefreshManager (ATUALIZADO — security-view/authentication)

**Mudança:** Injetar `JwtManager` via bean `JwtCoreViewManager` em vez de depender de beans do service/rest. Nenhuma mudança de comportamento, apenas origem do bean.

### 6. JwtUserProvider (ATUALIZADO — security-view/authentication)

**Mudança:** Injetar `JwtManager` via bean `JwtCoreViewManager`.

### 7. AuthenticationDetails (ATUALIZADO — security-view/authentication)

**Mudança:** Injetar `JwtManager` via bean `JwtCoreViewManager`.

### 8. CoreRestSecurityConfig / CoreSecurityServiceConfiguration (ATUALIZADO — rest/service)

**Mudança:** Garantir que o bean `JwtManager` injetado nas camadas rest/service seja o `JwtCoreManager` do service, e que a view use o `JwtCoreViewManager`.

## Rastreabilidade com OpenSpec specs existentes

Nenhuma.

## Critérios de aceite

Veja `proposal.md` seção "Critérios de aceite".
