# UC-057 - Logout View

## Identificador
UC-057

## Objetivo
Permitir que um usuário autenticado encerre sua sessão de forma segura, limpando SecurityContext, HttpSession, AuthenticationDetails e TokenRefreshTimer, e redirecionando para a página de login.

## Rastreabilidade
- Fonte: Novo CDU para revisão de segurança da camada view (ia-core-security-view)
- Artefato OpenSpec: change `2026-12-07-revisao-seguranca-ia-core`, task T-005
- Documento AUP: este arquivo
- RN vinculados: RN-VIEW-SEC-003
- TC vinculados: TC-CDU057

## Atores
- Usuário Final (autenticado)

## Pré-condições
- Usuário autenticado (token JWT válido em `AuthenticationDetails`)
- Botão de logout disponível no `SecuredMenuView`

## Pós-condições
- `SecurityContextHolder.getContext().getAuthentication()` é null
- `AuthenticationDetails.isAuthenticated()` retorna false
- `TokenRefreshTimer` parado
- Usuário redirecionado para `/login`

## Fluxo principal
1. Usuário clica no botão "Sair" no menu seguro.
2. Sistema invoca `SecurityUtils.logout(UI)`.
3. Sistema limpa `SecurityContextHolder` via `SecurityContextLogoutHandler`.
4. Sistema invalida a `HttpSession` atual.
5. Sistema limpa `AuthenticationDetails.authentication` (define como null).
6. Sistema para o `TokenRefreshTimer` (monitoramento proativo de refresh).
7. Sistema exibe notificação de logout realizado (opcional).
8. Sistema recarrega a página e redireciona para `/login`.

## Fluxos alternativos
- **AF-1 (Logout sem sessão ativa):** Se não houver autenticação corrente, o sistema redireciona diretamente para `/login` sem tentar limpar estado.

## Fluxos de exceção
- **EX-1 (Erro ao invalidar sessão):** Sistema loga o erro, prossegue com a limpeza de `AuthenticationDetails` e redireciona para `/login`.

## Regras de negócio
- RN-VIEW-SEC-003: Logout limpo deve invalidar toda a sessão e estado de autenticação.

## Casos de teste
- TC-CDU057: Cenários de logout (bem-sucedido, sem sessão ativa)

## Nível de confiança
🟢 CONFIRMED (extraído de código existente em `SecurityUtils.java` e `SecuredMenuView.java`)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-view |
| Linked OpenSpec change | 2026-12-07-revisao-seguranca-ia-core |
