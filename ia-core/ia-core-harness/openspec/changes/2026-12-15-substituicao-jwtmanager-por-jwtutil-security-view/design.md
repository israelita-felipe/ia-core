# Design: Substituicao JwtManager por JwtUtil na camada security-view

## Approach
Substituir a injeção de dependência de `JwtManager` por chamadas estáticas à `JwtUtil`, que obtém o segredo JWT da variável de ambiente `JWT_SECRET`. A classe `JwtCoreViewManager` é excluída. Todas as classes da view que dependiam de `JwtManager` passam a obter a `SecretKey` via `JwtUtil.getSigningKey()` e a chamar métodos estáticos de `JwtUtil` diretamente.

## Changes
- `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/authentication/JwtUtil.java`: adicionar `getJwtSecret()` (privado, estático) e `getSigningKey()` (público, estático).
- `ia-core-security-view/src/main/java/com/ia/core/security/view/authentication/JwtCoreViewManager.java`: excluir arquivo.
- `ia-core-security-view/src/main/java/com/ia/core/security/view/authentication/JwtUserProvider.java`: remover campo/construtor `JwtManager`; usar `JwtUtil` estaticamente.
- `ia-core-security-view/src/main/java/com/ia/core/security/view/authentication/AuthenticationDetails.java`: remover campo `jwtManager`; criar `JwtUserProvider()` sem parâmetros.
- `ia-core-security-view/src/main/java/com/ia/core/security/view/authentication/TokenRefreshManager.java`: remover campo/construtor `JwtManager`; usar `JwtUtil.getSigningKey()` e `JwtUtil.extractExpiration()`.
- `ia-core-security-view/src/test/java/com/ia/core/security/view/authentication/AuthenticationDetailsTest.java`: atualizar para não mockar `JwtManager`.
- `ia-core-security-view/src/test/java/com/ia/core/security/view/authentication/TokenRefreshManagerTest.java`: atualizar para não mockar `JwtManager`.
- `ia-core-security-view/pom.xml`: adicionar property `ia.core.security.jwt.secret`.
- `../../../../ia-core-security-view/src/main/resources/security-view.yml`: criar com `ia-core.security.jwt.secret=${JWT_SECRET}`.

## Rationale
A camada view não precisa de um bean Spring (`JwtCoreViewManager`) apenas para obter uma `SecretKey`. Utilizar `JwtUtil` estaticamente simplifica o design, remove acoplamento ao `ConfigurationManager` e permite que o segredo seja fornecido via variável de ambiente, seguindo o princípio de configuração externa (12-factor app).

## Alternatives Considerated
- Manter `JwtCoreViewManager` como bean Spring: rejeitado, pois adiciona complexidade desnecessária para apenas obter uma `SecretKey`.
- Usar `@Value("${ia-core.security.jwt.secret}")`: rejeitado, pois o usuário especificou leitura via `System.getenv("JWT_SECRET")`.
