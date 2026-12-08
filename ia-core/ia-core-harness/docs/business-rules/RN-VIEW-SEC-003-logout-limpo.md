# RN-VIEW-SEC-003

## Visão Geral
Define as regras para logout limpo na camada view, garantindo que todo o estado de autenticação seja invalidado (SecurityContext, HttpSession, AuthenticationDetails, TokenRefreshTimer) e o usuário seja redirecionado para a página de login.

## Referência
- **CDU**: UC-057 (Logout View)
- **Service**: ia-core-security-view / com.ia.core.security.view.util.SecurityUtils, com.ia.core.security.view.authentication.AuthenticationDetails
- **Módulo**: ia-core-security-view
- **Regra**: VIEW-SEC-003

## Regra

### VIEW-SEC-003 - Logout limpo
- **Nome**: Logout limpo
- **Descrição**: Garante que o logout encerre completamente a sessão do usuário, removendo o token de autenticação da memória, invalidando a sessão HTTP, parando o monitoramento de refresh e redirecionando para o login.
- **Severidade**: ERRO
- **Referência CDU**: UC-057-Logout-View

## Critérios
- O `SecurityContextHolder` deve ser limpo (`SecurityContextLogoutHandler`).
- A `HttpSession` deve ser invalidada.
- O `AuthenticationDetails.authentication` deve ser definido como null.
- O `TokenRefreshTimer` deve ser parado.
- Após logout, `AuthenticationDetails.isAuthenticated()` deve retornar false.
- O usuário deve ser redirecionado para `/login`.
- Se não houver autenticação corrente, o redirecionamento para `/login` ocorre sem tentar limpar estado.

## Padrão de implementação
O logout é implementado em `SecurityUtils.logout(UI)` (usa `SecurityContextLogoutHandler` e `ui.getPage().reload()`) e em `AuthenticationDetails.clearAuthentication()` (novo método para limpeza completa de estado).

## Referências
- Classe: `com.ia.core.security.view.util.SecurityUtils`
- Classe: `com.ia.core.security.view.authentication.AuthenticationDetails`
- Classe: `com.ia.core.security.view.layout.SecuredMenuView` (botão de logout)
- Nível de confiança: 🟢 CONFIRMED (extraído de código existente)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Linked OpenSpec change | 2026-12-07-revisao-seguranca-ia-core |
