# TC-CDU060 - CDU035-Recuperacao-de-Senha-View

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-060-Recuperacao-de-Senha-View

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-060-Recuperacao-de-Senha-View |
| Módulo | ia-core-security-view |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-VIEW-SEC-001 |

## Cenários de Teste

### TC-CDU060-001: Fluxo Principal - Alterar própria senha com sucesso

**Cenário:** Alteração de senha do usuário autenticado

**Dado** que o usuário está autenticado
**E** a senha antiga é válida

**Quando** o usuário clica em "Alterar Senha" no menu de usuário
**E** o sistema exibe `UserPasswordChangeFormView`
**E** o usuário preenche: senha antiga, nova senha (≥ 8 chars), confirmação
**E** o sistema valida localmente (RN-VIEW-SEC-001)
**E** o sistema envia `UserPasswordChangeDTO` via `UserClient.changePassword()`
**E** o serviço valida senha antiga contra o hash armazenado
**E** se válida, o serviço codifica a nova senha e persiste

**Então** a nova senha é persistida no back-end
**E** a mensagem "Senha alterada com sucesso" é exibida
**E** a criptografia usa `CryptUtils` com IV aleatório (não fixo)

**Pré-condições:**
- Usuário autenticado
- Senha antiga válida

**Passos:**
1. Usuário clica em "Alterar Senha" no menu de usuário (`SecuredMenuView`).
2. Sistema exibe `UserPasswordChangeFormView` com campos: senha antiga, nova senha, confirmação.
3. Usuário preenche os campos.
4. Sistema valida localmente: senha antiga não vazia, nova senha ≥ 8 caracteres (RN-VIEW-SEC-001 reuso), confirmação confere.
5. Sistema envia `UserPasswordChangeDTO` via `UserClient.changePassword()`.
6. Serviço valida senha antiga contra o hash armazenado.
7. Se válida, serviço codifica a nova senha e persiste.
8. Sistema exibe mensagem de sucesso ("Senha alterada com sucesso").

**Resultado Esperado:**
- Nova senha é persistida no back-end.
- Mensagem de sucesso é exibida.
- Criptografia usa `CryptUtils` com IV aleatório.

**Referência CDU:** UC-060-Recuperacao-de-Senha-View
**Referência RN:** RN-VIEW-SEC-001 (critério: senha mínima 8 caracteres)

---

### TC-CDU060-002: Fluxo Alternativo AF-1 - Senha antiga incorreta

**Cenário:** Rejeição quando a senha antiga está incorreta

**Dado** que o usuário está autenticado
**E** a senha antiga informada está incorreta

**Quando** o usuário preenche senha antiga incorreta
**E** o sistema envia `UserPasswordChangeDTO`
**E** o serviço valida senha antiga contra o hash armazenado

**Então** o `InvalidPasswordException` é lançada
**E** o sistema exibe "Senha atual incorreta."
**E** a senha não é alterada

**Pré-condições:**
- Usuário autenticado
- Senha antiga informada está incorreta

**Passos:**
1. Usuário preenche senha antiga incorreta.
2. Sistema envia `UserPasswordChangeDTO`.
3. Serviço valida senha antiga contra o hash armazenado.

**Resultado Esperado:**
- `InvalidPasswordException` é lançada.
- Sistema exibe "Senha atual incorreta."
- Senha não é alterada.

**Referência CDU:** UC-060-Recuperacao-de-Senha-View

---

### TC-CDU060-003: Fluxo Alternativo AF-2 - Nova senha muito curta

**Cenário:** Validação de tamanho mínimo da nova senha

**Dado** que o usuário preenche nova senha com menos de 8 caracteres

**Quando** o usuário preenche nova senha com 6 caracteres
**E** o sistema valida localmente (RN-VIEW-SEC-001)

**Então** o sistema exibe erro de validação (mínimo 8 caracteres)
**E** a requisição não é enviada ao servidor

**Pré-condições:**
- Usuário preenche nova senha com menos de 8 caracteres

**Passos:**
1. Usuário preenche nova senha com 6 caracteres.
2. Sistema valida localmente (RN-VIEW-SEC-001).

**Resultado Esperado:**
- Sistema exibe erro de validação (mínimo 8 caracteres).
- Requisição não é enviada ao servidor.

**Referência CDU:** UC-060-Recuperacao-de-Senha-View
**Referência RN:** RN-VIEW-SEC-001 (critério: @Size(min=8) consistente)

---

### TC-CDU060-004: Fluxo Alternativo AF-3 - Confirmação não confere

**Cenário:** Validação de confirmação de senha

**Dado** que o usuário preenche nova senha e confirmação diferentes

**Quando** o usuário preenche nova senha "MinhaSenha123" e confirmação "OutraSenha456"
**E** o sistema valida localmente

**Então** o sistema exibe "A confirmação não confere com a nova senha."
**E** a requisição não é enviada

**Pré-condições:**
- Usuário preenche nova senha e confirmação diferentes

**Passos:**
1. Usuário preenche nova senha "MinhaSenha123" e confirmação "OutraSenha456".
2. Sistema valida localmente.

**Resultado Esperado:**
- Sistema exibe "A confirmação não confere com a nova senha."
- Requisição não é enviada.

**Referência CDU:** UC-060-Recuperacao-de-Senha-View

---

### TC-CDU060-005: Fluxo Principal - Reset de senha por administrador

**Cenário:** Reset de senha de outro usuário por administrador

**Dado** que o administrador está autenticado
**E** o usuário alvo existe no sistema

**Quando** o administrador acessa `UserListView`
**E** seleciona o usuário e clica em "Resetar Senha"
**E** o sistema gera senha segura aleatória via `CryptUtils.generateDefaultSecureRandomPassword()`
**E** o sistema envia `UserPasswordResetDTO` via `UserClient.resetPassword()`
**E** o serviço persiste a nova senha criptografada

**Então** a nova senha é gerada aleatoriamente (forte, com números, maiúsculas, minúsculas, especiais)
**E** a senha do usuário alvo é atualizada
**E** o administrador visualiza a senha gerada para compartilhar

**Pré-condições:**
- Administrador autenticado
- Usuário alvo existe no sistema

**Passos:**
1. Administrador acessa `UserListView`.
2. Seleciona usuário e clica em "Resetar Senha".
3. Sistema gera senha segura aleatória via `CryptUtils.generateDefaultSecureRandomPassword()`.
4. Sistema envia `UserPasswordResetDTO` via `UserClient.resetPassword()`.
5. Serviço persiste a nova senha criptografada.
6. Sistema exibe a nova senha gerada.

**Resultado Esperado:**
- Nova senha é gerada aleatoriamente (forte, com números, maiúsculas, minúsculas, especiais).
- Senha do usuário alvo é atualizada.
- Administrador visualiza a senha gerada para compartilhar.

**Referência CDU:** UC-060-Recuperacao-de-Senha-View
