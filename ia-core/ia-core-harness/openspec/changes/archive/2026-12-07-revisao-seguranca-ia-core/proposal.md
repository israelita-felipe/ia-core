# Proposal: Revisão e correção de segurança da camada view (ia-core-security-view)

## Why

A revisão da camada de view de segurança (`ia-core-security-view`) identificou bugs críticos de segurança e falhas de funcionamento:
- `TokenRefreshManager.shouldRefreshToken()` retorna sempre `true`, renovando tokens desnecessariamente a cada minuto.
- Não há interceptador Feign para retry automático em 401 com refresh de token; requisições autenticadas com token expirado falham.
- `SecurityUtils.logout()` não limpa `AuthenticationDetails.authentication`, deixando estado inválido após recarregar a página.
- `LoginView` não valida campos localmente e exibe mensagem de erro genérica.
- Não há fallback de logout limpo (limpeza de store, cookies, redirecionamento) quando a renovação do refresh token falha.
- `CoreViewAuthorizationManager` e `ViewAcessDecisionResolver` não refletem mudanças de permissão em tempo real.

## What Changes

- Corrigir `TokenRefreshManager` para usar expiração real do JWT e threshold configurável.
- Implementar interceptador Feign com `RequestInterceptor` que capture 401, dispare `refreshAccessToken()` e repita a requisição original, com controle de concorrência.
- Corrigir `SecurityUtils.logout()` e adicionar `AuthenticationDetails.clearAuthentication()` para limpeza completa de estado.
- Adicionar validação Bean Validation (`@NotBlank`, `@Size`) no `LoginView` e mensagens de erro específicas.
- Implementar fallback de logout limpo com notificação Vaadin (`Notification`) antes do redirecionamento quando o refresh falha.
- Criar testes executáveis (JUnit 5 + Vaadin TestBench) para a camada de view.
- Criar/atualizar artefatos AIUP (CDU, RN, TC) rastreáveis às tasks.

## Capabilities

### New Capabilities
- `refresh-token-interceptor`: renovação automática de JWT antes de chamadas autenticadas com retry em 401.
- `secure-logout-fallback`: logout limpo com limpeza de estado e notificação ao usuário.
- `view-login-validation`: validação local de formulário de login com mensagens específicas.

## Impact

Afeta `ia-core-security-view` (authentication, authorization, layout, login, util) e `ia-core-security-service` (AuthenticationDetails). Não altera runtime nem dependências de produção. Testes adicionados na camada view (atualmente 0 testes).
