# Change: Substituicao JwtManager por JwtUtil na camada security-view

## Summary
Substituir a dependência da interface `JwtManager` pela classe utilitária estática `JwtUtil` na camada `ia-core-security-view`, removendo a classe `JwtCoreViewManager` e injetando o segredo JWT via variável de ambiente `JWT_SECRET`.

## Motivation
Atualmente a camada view depende de `JwtManager` (interface) implementada por `JwtCoreViewManager`, que obtém o segredo JWT via `ConfigurationManager` (configuração persistida em banco). A proposta é simplificar essa dependência utilizando `JwtUtil` diretamente, com o segredo lido da variável de ambiente `JWT_SECRET`, removendo a camada de abstração desnecessária na view e permitindo que aplicações consumidoras do ia-core parametrizem o segredo via property Maven e variável de ambiente.

## Scope
- ia-core-security-service-model: adicionar métodos `getJwtSecret()` e `getSigningKey()` estáticos em `JwtUtil`.
- ia-core-security-view: remover `JwtCoreViewManager`.
- ia-core-security-view: atualizar `JwtUserProvider`, `AuthenticationDetails` e `TokenRefreshManager` para usar `JwtUtil` diretamente.
- ia-core-security-view: atualizar testes unitários (`AuthenticationDetailsTest`, `TokenRefreshManagerTest`).
- ia-core-security-view pom.xml: adicionar property parametrizada para `jwt.secret`.
- ia-core-security-view: criar `application.yml` com `ia-core.security.jwt.secret=${JWT_SECRET}`.
