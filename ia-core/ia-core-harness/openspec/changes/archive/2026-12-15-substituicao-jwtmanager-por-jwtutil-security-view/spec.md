# Spec: Substituicao JwtManager por JwtUtil na camada security-view

## Requirements
- JWT-UTIL-001: `JwtUtil` MUST fornecer método estático `getJwtSecret()` que lê `System.getenv("JWT_SECRET")`.
- JWT-UTIL-002: `JwtUtil` MUST fornecer método estático `getSigningKey()` que retorna `buildSecretKey(getJwtSecret())`.
- JWT-VIEW-001: `JwtCoreViewManager` MUST ser removido do `ia-core-security-view`.
- JWT-VIEW-002: `JwtUserProvider` MUST não depender de `JwtManager`; deve usar `JwtUtil.getSigningKey()` e métodos estáticos de `JwtUtil`.
- JWT-VIEW-003: `AuthenticationDetails` MUST não injetar `JwtManager`; deve criar `JwtUserProvider` sem parâmetros.
- JWT-VIEW-004: `TokenRefreshManager` MUST não injetar `JwtManager`; deve usar `JwtUtil.getSigningKey()` e `JwtUtil.extractExpiration()`.
- JWT-POM-001: `pom.xml` do `ia-core-security-view` MUST conter property parametrizada para `jwt.secret` (sobreescrevível por apps consumidoras).
- JWT-YML-001: `application.yml` do `ia-core-security-view` MUST definir `ia-core.security.jwt.secret=${JWT_SECRET}`.
- JWT-TEST-001: Testes unitários existentes MUST ser atualizados para não mockar `JwtManager`.

## Acceptance
- Todos os módulos afetados compilam com sucesso.
- Testes unitários passam (85%+ cobertura no módulo `ia-core-security-view`).
- Nenhuma referência a `JwtManager` permanece no `ia-core-security-view` (exceto imports de interface, se houver).
- `JwtCoreViewManager` não existe mais no código-fonte.
