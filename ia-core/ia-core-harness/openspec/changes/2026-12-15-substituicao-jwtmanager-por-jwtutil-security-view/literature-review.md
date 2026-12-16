# Literature Review: Substituicao JwtManager por JwtUtil na camada security-view

## Resumo executivo
A mudança substitui a dependência da interface `JwtManager` pela classe utilitária estática `JwtUtil` na camada `ia-core-security-view`, removendo `JwtCoreViewManager` e obtendo o segredo JWT via variável de ambiente `JWT_SECRET`. A revisão confirma que `JwtUtil` já existe e é usada por `JwtCoreViewManager` e `JwtCoreManager` (service), delegando toda a lógica de baixo nível do JJWT. A abordagem alinha-se ao padrão de configuração externa (12-factor app) e simplifica o design da camada view.

## Fontes consultadas
- Código fonte: `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/authentication/JwtUtil.java`
- Código fonte: `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/authentication/JwtManager.java`
- Código fonte: `ia-core-security-service/src/main/java/com/ia/core/security/service/authentication/JwtCoreManager.java`
- Código fonte: `ia-core-security-view/src/main/java/com/ia/core/security/view/authentication/JwtCoreViewManager.java`
- Código fonte: `ia-core-security-view/src/main/java/com/ia/core/security/view/authentication/JwtUserProvider.java`
- Código fonte: `ia-core-security-view/src/main/java/com/ia/core/security/view/authentication/AuthenticationDetails.java`
- Código fonte: `ia-core-security-view/src/main/java/com/ia/core/security/view/authentication/TokenRefreshManager.java`
- ADR-043: Use JWT Tokens for Authentication (`docs/architecture/decisions/ADR-043-adr-043-use-jwt-tokens-for-authentication.md`)
- ADR-065: Usar refresh automático de token JWT em clientes Feign (`docs/architecture/decisions/ADR-065-adr-065-usar-refresh-automatico-de-token-jwt-em-clientes-feign.md`)
- RN-AutenticacaoJWT (`docs/business-rules/RN-AutenticacaoJWT.md`)
- RN-VIEW-SEC-002 (`docs/business-rules/RN-VIEW-SEC-002-refresh-jwt.md`)

## Achados principais
1. `JwtUtil` já centraliza toda a lógica de baixo nível do JJWT (extração de claims, validação de assinatura, expiração, construção de SecretKey).
2. `JwtCoreViewManager` implementa `JwtManager` e delega tudo para `JwtUtil`, obtendo o `SecretKey` via `ConfigurationManager` no construtor.
3. `JwtUserProvider`, `AuthenticationDetails` e `TokenRefreshManager` injetam `JwtManager` via construtor.
4. Não existem testes para `JwtUserProvider`.
5. Os testes existentes (`AuthenticationDetailsTest`, `TokenRefreshManagerTest`) mockam `JwtManager`.
6. Não há `application.yml` no módulo `ia-core-security-view`.
7. O pom do `ia-core-security-service` gerencia versões JJWT via parent POM (`jjwt.version = 0.13.0`).

## Gaps identificados
- Não há método estático em `JwtUtil` que obtenha o segredo da variável de ambiente `JWT_SECRET` e construa a `SecretKey` em uma chamada.
- Não há `application.yml` no módulo `ia-core-security-view` para definir `ia-core.security.jwt.secret`.
- Não há property Maven parametrizada no pom do `ia-core-security-view` para o segredo JWT.

## Recomendacoes para a spec
- Adicionar `getJwtSecret()` (privado, estático, lê `System.getenv("JWT_SECRET")`) e `getSigningKey()` (público, estático, retorna `buildSecretKey(getJwtSecret())`) ao `JwtUtil`.
- Remover `JwtCoreViewManager` e atualizar todas as classes dependentes para usar `JwtUtil` estaticamente.
- Criar `application.yml` no security-view e adicionar property parametrizada no pom.
- Atualizar testes para não depender de mock de `JwtManager`.
