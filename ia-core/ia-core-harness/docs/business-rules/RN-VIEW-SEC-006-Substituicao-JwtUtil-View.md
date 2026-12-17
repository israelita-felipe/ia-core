# RN-VIEW-SEC-006-Substituicao-JwtUtil-View

## Visão Geral
Define a regra de negócio para substituição da interface `JwtManager` pela classe utilitária estática `JwtUtil` na camada `ia-core-security-view`, obtendo o segredo JWT da variável de ambiente `JWT_SECRET`.

## Referência
- **CDU**: UC-084 (Substituicao JwtManager por JwtUtil na View)
- **Service**: ia-core-security-view / com.ia.core.security.view.authentication.*
- **Módulo**: ia-core-security-view
- **Regra**: VIEW-SEC-006

## Regra

### VIEW-SEC-006 - Substituicao JwtManager por JwtUtil na View
- **Nome**: Substituicao JwtManager por JwtUtil na View
- **Descrição**: Garante que a camada view utilize `JwtUtil` diretamente (métodos estáticos) em vez da interface `JwtManager` injetada via Spring, removendo `JwtCoreViewManager` e obtendo o segredo JWT da variável de ambiente `JWT_SECRET`.
- **Severidade**: ALTA
- **Referência CDU**: UC-084-Substituicao-JwtManager-por-JwtUtil-View

## Critérios
- `JwtCoreViewManager` deve ser removido do código-fonte do `ia-core-security-view`.
- `JwtUserProvider` não deve receber `JwtManager` no construtor; deve usar `JwtUtil.getSigningKey()` e métodos estáticos de `JwtUtil`.
- `AuthenticationDetails` não deve injetar `JwtManager`; deve criar `JwtUserProvider()` sem parâmetros.
- `TokenRefreshManager` não deve receber `JwtManager` no construtor; deve usar `JwtUtil.getSigningKey()` e `JwtUtil.extractExpiration()`.
- `JwtUtil` deve fornecer método estático `getJwtSecret()` que lê `System.getenv("JWT_SECRET")`.
- `JwtUtil` deve fornecer método estático `getSigningKey()` que retorna `buildSecretKey(getJwtSecret())`.
- O `pom.xml` do `ia-core-security-view` deve conter property parametrizada para `jwt.secret` (sobreescrevível por apps consumidoras).
- O `application.yml` do `ia-core-security-view` deve definir `ia-core.security.jwt.secret=${JWT_SECRET}`.
- Testes unitários existentes devem ser atualizados para não mockar `JwtManager`.

## Padrão de implementação
A substituição é feita remoção da classe `JwtCoreViewManager` e alteração das classes dependentes para usar `JwtUtil` estaticamente, obtendo a `SecretKey` via `JwtUtil.getSigningKey()` a cada operação.

## Referências
- Classe: `com.ia.core.security.service.model.authentication.JwtUtil`
- Classe (removida): `com.ia.core.security.view.authentication.JwtCoreViewManager`
- Classe: `com.ia.core.security.view.authentication.JwtUserProvider`
- Classe: `com.ia.core.security.view.authentication.AuthenticationDetails`
- Classe: `com.ia.core.security.view.authentication.TokenRefreshManager`
- Nível de confiança: 🟢 CONFIRMED (baseado em análise de código existente)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-view |
| Linked OpenSpec change | 2026-12-15-substituicao-jwtmanager-por-jwtutil-security-view |
