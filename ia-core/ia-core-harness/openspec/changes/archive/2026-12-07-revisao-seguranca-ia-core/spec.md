# Spec: Revisão e correção de segurança da camada view (ia-core-security-view)

## Objetivo

Garantir que a camada de view de segurança do ia-core implemente autenticação JWT segura, renovação automática de token, logout limpo, validação de formulário e autorização reativa, conforme os artefatos AIUP vinculados.

## Requisitos Funcionais

- **RF-001 — Renovação proativa correta:** `TokenRefreshManager.shouldRefreshToken()` deve usar a expiração real do JWT (claim `exp`) e só renovar dentro do threshold configurável (padrão 5 minutos).
- **RF-002 — Interceptador Feign com retry 401:** clientes Feign (`AuthenticationBaseClient`, `UserClient`, `PrivilegeClient`, `RoleClient`, `LogOperationClient`) devem dispor de um `RequestInterceptor` que intercepte resposta 401, dispare `refreshAccessToken()` com lock de concorrência e repita a requisição original uma vez.
- **RF-003 — Logout limpo:** `SecurityUtils.logout()` e `AuthenticationDetails.clearAuthentication()` devem limpar `SecurityContextHolder`, `HttpSession`, `AuthenticationDetails.authentication` e parar o `TokenRefreshTimer`.
- **RF-004 — Fallback de renovação falhada:** quando o refresh token expirar ou falhar, o sistema deve exibir notificação amigável (`Notification`) e redirecionar para `LoginView`, limpando todo o estado de autenticação.
- **RF-005 — Validação local de login:** `LoginView` deve validar `userCode` e `senha` localmente (`@NotBlank`, `@Size`) antes de chamar o servidor, com mensagens de erro específicas por campo.
- **RF-006 — Autorização reativa:** `CoreViewAuthorizationManager` e `ViewAcessDecisionResolver` devem refletir mudanças de permissão/role sem exigir reinício de sessão (releitura do `SecurityContextHolder` a cada navegação).
- **RF-007 — Testes executáveis:** cada cenário de TC vinculado deve ter pelo menos um teste JUnit 5 / Vaadin TestBench executável na camada view.

## Critérios de Aceite

- `TokenRefreshManager` não renova token fora do threshold; testes cobrem expiração real e threshold.
- Interceptador Feign renova token automaticamente em 401; testes unitários simulam 401 → refresh → retry bem-sucedido.
- Logout limpa `AuthenticationDetails.authentication` e `SecurityContextHolder`; após recarregar página, `isAuthenticated()` retorna `false`.
- Refresh falhado exibe `Notification` e navega para `LoginView`.
- `LoginView` bloqueia envio com campos vazios e exibe mensagem específica por campo.
- Cobertura de testes da camada view ≥ 85% (ADR-012).
- Rastreabilidade: cada task referencia CDU/RN/TC AIUP aplicáveis.
