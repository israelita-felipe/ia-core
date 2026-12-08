# TC-CDU059 - CDU034-Autorizacao-View

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-059-Autorizacao-View

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-059-Autorizacao-View |
| Módulo | ia-core-security-view |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-VIEW-SEC-004 |

## Cenários de Teste

### TC-CDU059-001: Fluxo Principal - Acesso concedido com papel válido

**Cenário:** Usuário com papel autorizado acessa view protegida

**Dado** que o usuário está autenticado com papel "ADMIN" em `UserDTO.getAllPrivileges()`
**E** a view `/usuarios` está registrada no `accessMap` com papel "ADMIN"

**Quando** o usuário tenta navegar para `/usuarios`
**E** o `ViewAcessDecisionResolver.resolve()` é invocado
**E** o resolver chama `authorizationManager.check(UserView.class, true)`
**E** o `check()` verifica `getRoleAccess(UserView.class)` → {"ADMIN"}
**E** verifica se "ADMIN" está em `getCurrentRoles().roles()`

**Então** o acesso é concedido (`AccessCheckResult.allow()`)
**E** o usuário visualiza a view de usuários

**Pré-condições:**
- Usuário autenticado com papel "ADMIN" em `UserDTO.getAllPrivileges()`
- View `/usuarios` registrada no `accessMap` com papel "ADMIN"

**Passos:**
1. Usuário tenta navegar para `/usuarios`.
2. `ViewAcessDecisionResolver.resolve()` é invocado.
3. Resolver chama `authorizationManager.check(viewClass, authenticated)`.
4. `check()` verifica `getRoleAccess(viewClass)` do `accessMap`.
5. Verifica se algum papel do usuário (`getCurrentRoles().roles()`) está na lista de acesso.

**Resultado Esperado:**
- Acesso é concedido (`AccessCheckResult.allow()`).
- Usuário visualiza a view de usuários.

**Referência CDU:** UC-059-Autorizacao-View
**Referência RN:** RN-VIEW-SEC-004 (critério: verificação de papel a cada navegação)

---

### TC-CDU059-002: Fluxo Principal - Acesso negado sem papel válido

**Cenário:** Usuário sem papel autorizado é negado

**Dado** que o usuário está autenticado com papel "USER" (sem "ADMIN")
**E** a view `/usuarios` exige papel "ADMIN"

**Quando** o usuário tenta navegar para `/usuarios`
**E** o `ViewAcessDecisionResolver.resolve()` é invocado
**E** o resolver chama `authorizationManager.check(UserView.class, true)`
**E** o `getRoleAccess()` retorna {"ADMIN"}
**E** "ADMIN" não está em `getCurrentRoles().roles()`

**Então** o acesso é negado (`AccessCheckResult.deny("Access denied")`)
**E** a página "Acesso não autorizado" é exibida (CustomAccessDeniedError)

**Pré-condições:**
- Usuário autenticado com papel "USER" (sem "ADMIN")
- View `/usuarios` exige papel "ADMIN"

**Passos:**
1. Usuário tenta navegar para `/usuarios`.
2. `ViewAcessDecisionResolver.resolve()` é invocado.
3. Resolver chama `authorizationManager.check(UserView.class, true)`.
4. `getRoleAccess()` retorna {"ADMIN"}.
5. "ADMIN" não está em `getCurrentRoles().roles()`.

**Resultado Esperado:**
- Acesso é negado (`AccessCheckResult.deny("Access denied")`).
- Página "Acesso não autorizado" é exibida (CustomAccessDeniedError).

**Referência CDU:** UC-059-Autorizacao-View
**Referência RN:** RN-VIEW-SEC-004

---

### TC-CDU059-003: Fluxo Alternativo AF-1 - View não registrada (default seguro)

**Cenário:** View não registrada no accessMap é negada

**Dado** que a view `/nova-view` não está registrada em `accessMap`

**Quando** o usuário tenta navegar para `/nova-view`
**E** o `ViewAcessDecisionResolver.resolve()` é invocado
**E** o `getRoleAccess(NovaView.class)` retorna null

**Então** o acesso é negado (default seguro)
**E** o usuário não acessa a view não registrada

**Pré-condições:**
- View `/nova-view` não está registrada em `accessMap`

**Passos:**
1. Usuário tenta navegar para `/nova-view`.
2. `ViewAcessDecisionResolver.resolve()` é invocado.
3. `getRoleAccess(NovaView.class)` retorna null.

**Resultado Esperado:**
- Acesso é negado (default seguro).
- Usuário não acessa a view não registrada.

**Referência CDU:** UC-059-Autorizacao-View
**Referência RN:** RN-VIEW-SEC-004 (critério: default seguro para views não registradas)

---

### TC-CDU059-004: Fluxo Alternativo AF-2 - Todas as operações habilitadas

**Cenário:** `isEnabledAll()` permite acesso sem verificação de papel

**Dado** que `CoreViewAuthorizationManager.isEnabledAll()` retorna true
**E** o usuário está autenticado

**Quando** o usuário tenta navegar para qualquer view
**E** o `check()` verifica `isEnabledAll()` primeiro

**Então** o acesso é permitido (sujeito a autenticação)
**E** a verificação de papel é pulada

**Pré-condições:**
- `CoreViewAuthorizationManager.isEnabledAll()` retorna true
- Usuário autenticado

**Passos:**
1. Usuário tenta navegar para qualquer view.
2. `check()` verifica `isEnabledAll()` primeiro.

**Resultado Esperado:**
- Acesso é permitido (sujeito a autenticação).
- Verificação de papel é pulada.

**Referência CDU:** UC-059-Autorizacao-View
**Referência RN:** RN-VIEW-SEC-004 (critério: isEnabledAll)

---

### TC-CDU059-005: Fluxo Alternativo AF-3 - Menu oculta itens não autorizados

**Cenário:** `SecuredMenuView` oculta itens sem acesso

**Dado** que o usuário está autenticado sem papel "ADMIN"
**E** o menu tem item para "Privileges" (exige papel ADMIN)

**Quando** o `SecuredMenuView.createLayout()` é executado
**E** o `bindMenuSecurity()` cria o grupo de segurança
**E** o `addMenuItemPrivilege()` chama `addItem()` para `PrivilegePageView`
**E** o `hasAccess(PrivilegePageView.class)` retorna false

**Então** o `addItem()` retorna null
**E** o item de menu "Privileges" não é exibido
**E** o usuário não vê opções não autorizadas

**Pré-condições:**
- Usuário autenticado sem papel "ADMIN"
- Menu tem item para "Privileges" (exige papel ADMIN)

**Passos:**
1. `SecuredMenuView.createLayout()` é executado.
2. `bindMenuSecurity()` cria o grupo de segurança.
3. `addMenuItemPrivilege()` chama `addItem()` para PrivilegePageView.
4. `hasAccess(PrivilegePageView.class)` retorna false.

**Resultado Esperado:**
- `addItem()` retorna null.
- Item de menu "Privileges" não é exibido.
- Usuário não vê opções não autorizadas.

**Referência CDU:** UC-059-Autorizacao-View
**Referência RN:** RN-VIEW-SEC-004 (critério: menu exibe apenas itens autorizados)
