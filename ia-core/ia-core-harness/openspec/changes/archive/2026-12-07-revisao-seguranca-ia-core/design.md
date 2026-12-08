# Design: Revisão e correção de segurança da camada view (ia-core-security-view)

## Decisões

1. `TokenRefreshManager` extrai a data de expiração do JWT via `JwtManager.getExpirationFromToken()` (novo método) e compara com `System.currentTimeMillis()` mais threshold. Se não houver token, não renova.
2. Cria-se `JwtRefreshInterceptor` implementando `RequestInterceptor` (Feign) que:
   - captura resposta 401 nos clientes Feign de segurança;
   - chama `AuthenticationDetails.refreshAccessToken()` dentro de um `ReentrantLock` (uma renovação por vez);
   - repete a requisição original uma única vez após refresh bem-sucedido;
   - se o refresh falhar, invoca `AuthenticationDetails.logoutFallback(UI)`.
3. `AuthenticationDetails.clearAuthentication()` limpa o campo `authentication`, `SecurityContextHolder`, atributo de sessão e chama `tokenRefreshManager.clearTokens()`.
4. `SecurityUtils.logout(UI)` chama `clearAuthentication()` e exibe `Notification` antes de `ui.getPage().reload()`.
5. `LoginView` adiciona validação local com `Binder`/`@NotBlank`/`@Size` e `setErrorMessage()` específico por campo.
6. `ViewAcessDecisionResolver.resolve()` reavalia `authorizationManager.check()` a cada navegação, lendo `SecurityContextHolder` atual (sem cache de permissões entre requisições).
7. Testes JUnit 5 + Vaadin TestBench criados em `ia-core-security-view/src/test/`.

## Fluxo de execução

`Reversa` → `CDU/RN/TC AIUP criados e aprovados` → `OpenSpec planejado e status inicializado` → `preflight OpenSpec+AIUP` → `T-001..T-010 in_progress` → `implementação (Red-Green-Refactor)` → `tasks.md+status.json done com evidência` → `revisão/testes` → `pergunta de autorização` → `archive wrapper`.

## Artefatos AIUP vinculados

- CDU: UC-056 (Login View), UC-057 (Logout View), UC-058 (Refresh Token View), UC-059 (Autorização View), UC-060 (Recuperação de Senha View)
- RN: RN-VIEW-SEC-001 (Validação Login), RN-VIEW-SEC-002 (Refresh JWT), RN-VIEW-SEC-003 (Logout Limpo), RN-VIEW-SEC-004 (Autorização Reativa), RN-VIEW-SEC-005 (Fallback Sessão Expirada)
- TC: TC-CDU056 a TC-CDU060 (um por CDU)

## Rastreabilidade com módulos

| Módulo | Camada | Responsabilidade |
|--------|--------|------------------|
| ia-core-security-model | model | Entidades User, Role, Privilege, JwtToken, exceções |
| ia-core-security-service-model | service-model | DTOs, translators, use cases, CryptUtils |
| ia-core-security-service | service | Autenticação, autorização, JWT, regras de negócio |
| ia-core-security-view | view | Login, logout, layout seguro, autorização Vaadin, clients Feign |
