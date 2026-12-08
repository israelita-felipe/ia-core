# TC-CDU057 - CDU032-Logout-View

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-057-Logout-View

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-057-Logout-View |
| Módulo | ia-core-security-view |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-VIEW-SEC-003 |

## Cenários de Teste

### TC-CDU057-001: Fluxo Principal - Logout bem-sucedido

**Cenário:** Logout limpo que invalida toda a sessão

**Dado** que o usuário está autenticado com token JWT válido
**E** o `TokenRefreshTimer` está ativo (monitoramento proativo iniciado)

**Quando** o usuário clica no botão "Sair" no `SecuredMenuView`
**E** o sistema invoca `SecurityUtils.logout(UI)`
**E** o sistema limpa `SecurityContextHolder`
**E** o sistema invalida a `HttpSession`
**E** o sistema limpa `AuthenticationDetails.authentication`
**E** o sistema para o `TokenRefreshTimer`
**E** o sistema redireciona para `/login`

**Então** `SecurityContextHolder.getContext().getAuthentication()` é null
**E** `AuthenticationDetails.isAuthenticated()` retorna false
**E** `TokenRefreshTimer` está parado
**E** o usuário é redirecionado para `/login`
**E** após recarregar a página, `isAuthenticated()` continua false

**Pré-condições:**
- Usuário autenticado com token JWT válido
- `TokenRefreshTimer` ativo (monitoramento proativo iniciado)

**Passos:**
1. Usuário clica no botão "Sair" no menu seguro.
2. Sistema invoca `SecurityUtils.logout(UI)`.
3. Sistema limpa `SecurityContextHolder` via `SecurityContextLogoutHandler`.
4. Sistema invalida a `HttpSession` atual.
5. Sistema limpa `AuthenticationDetails.authentication` (define como null).
6. Sistema para o `TokenRefreshTimer` (monitoramento proativo de refresh).
7. Sistema exibe notificação de logout realizado (opcional).
8. Sistema recarrega a página e redireciona para `/login`.

**Resultado Esperado:**
- `SecurityContextHolder.getContext().getAuthentication()` é null.
- `AuthenticationDetails.isAuthenticated()` retorna false.
- `TokenRefreshTimer` parado.
- Usuário redirecionado para `/login`.
- Após recarregar a página, `isAuthenticated()` continua false (estado não persiste inválido).

**Referência CDU:** UC-057-Logout-View
**Referência RN:** RN-VIEW-SEC-003

---

### TC-CDU057-002: Fluxo Alternativo AF-1 - Logout sem sessão ativa

**Cenário:** Redirecionamento quando não há autenticação

**Dado** que nenhum usuário está autenticado (`AuthenticationDetails.authentication` é null)

**Quando** o usuário tenta acessar o botão "Sair" (ou acessa `/logout` diretamente)

**Então** o sistema não tenta limpar estado inexistente
**E** o usuário é redirecionado para `/login`
**E** nenhuma exceção é lançada

**Pré-condições:**
- Nenhum usuário autenticado (`AuthenticationDetails.authentication` é null)

**Passos:**
1. Usuário tenta acessar o botão "Sair" (ou acessa `/logout` diretamente).

**Resultado Esperado:**
- Sistema não tenta limpar estado inexistente.
- Usuário é redirecionado para `/login`.
- Nenhuma exceção é lançada.

**Referência CDU:** UC-057-Logout-View
