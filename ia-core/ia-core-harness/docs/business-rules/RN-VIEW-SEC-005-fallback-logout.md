# RN-VIEW-SEC-005

## Visão Geral
Define as regras para fallback de logout quando a renovação do token (refresh) falha, garantindo notificação amigável ao usuário, limpeza completa de estado e redirecionamento seguro para o login.

## Referência
- **CDU**: UC-058 (Refresh Token View)
- **Service**: ia-core-security-view / com.ia.core.security.view.authentication.TokenRefreshManager, com.ia.core.security.view.authentication.AuthenticationDetails
- **Módulo**: ia-core-security-view
- **Regra**: VIEW-SEC-005

## Regra

### VIEW-SEC-005 - Fallback de logout quando refresh falha
- **Nome**: Fallback de logout quando refresh falha
- **Descrição**: Garante que, quando o refresh token expirar ou a renovação falhar (erro de rede, token inválido), o sistema exiba notificação amigável ao usuário, limpe todo o estado de autenticação e redirecione para a página de login.
- **Severidade**: CRÍTICO
- **Referência CDU**: UC-058-Refresh-Token-View

## Critérios
- Se o refresh token estiver expirado ou inválido, o fallback de logout deve ser invocado.
- Se houver falha de rede durante o refresh, o fallback deve ser invocado após tentativas esgotadas.
- O usuário deve receber uma notificação (`Notification` do Vaadin) com mensagem amigável (ex: "Sessão expirada. Faça login novamente.").
- Após a notificação, o usuário deve ser redirecionado para `/login`.
- Todo o estado de autenticação deve ser limpo (SecurityContext, HttpSession, AuthenticationDetails, TokenRefreshTimer).

## Padrão de implementação
O fallback é implementado em `TokenRefreshManager.handleRefreshFailure()` (novo método) e `AuthenticationDetails.clearAuthentication()` (novo método), integrados ao `JwtRefreshInterceptor` (quando o refresh falha após 401).

## Referências
- Classe: `com.ia.core.security.view.authentication.TokenRefreshManager`
- Classe: `com.ia.core.security.view.authentication.AuthenticationDetails`
- Classe (nova): `com.ia.core.security.view.authentication.JwtRefreshInterceptor`
- Nível de confiança: 🔴 GAP (não implementado no código existente; identificado como necessidade na revisão de segurança)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Linked OpenSpec change | 2026-12-07-revisao-seguranca-ia-core |
