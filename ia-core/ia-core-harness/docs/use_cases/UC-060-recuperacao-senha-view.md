# UC-060 - Recuperação de Senha View

## Identificador
UC-060

## Objetivo
Permitir que um usuário autenticado altere sua própria senha ou que um administrador resetá a senha de outro usuário, incluindo validação de senha antiga, geração de senha segura aleatória, criptografia via CryptUtils e persistência no back-end.

## Rastreabilidade
- Fonte: Novo CDU para revisão de segurança da camada view (ia-core-security-view)
- Artefato OpenSpec: change `2026-12-07-revisao-seguranca-ia-core`, task T-006
- Documento AUP: este arquivo
- RN vinculados: RN-VIEW-SEC-001
- TC vinculados: TC-CDU060

## Atores
- Usuário Final (autenticado, altera própria senha)
- Administrador (reseta senha de outro usuário)

## Pré-condições
- Usuário autenticado
- Para alterar própria senha: senha antiga válida
- Para reset de senha: papel de administrador

## Pós-condições
- Senha do usuário atualizada no back-end
- Mensagem de sucesso ou erro exibida ao usuário

## Fluxo principal
1. Usuário clica em "Alterar Senha" no menu de usuário (`SecuredMenuView`).
2. Sistema exibe `UserPasswordChangeFormView` com campos: senha antiga, nova senha, confirmação.
3. Usuário preenche os campos.
4. Sistema valida localmente: senha antiga não vazia, nova senha ≥ 8 caracteres (RN-VIEW-SEC-001 reuso), confirmação confere.
5. Sistema envia `UserPasswordChangeDTO` via `UserClient.changePassword()`.
6. Serviço valida senha antiga contra o hash armazenado.
7. Se válida, serviço codifica a nova senha e persiste.
8. Sistema exibe mensagem de sucesso ("Senha alterada com sucesso").

## Fluxos alternativos
- **AF-1 (Senha antiga incorreta):** Sistema exibe "Senha atual incorreta" e não altera a senha.
- **AF-2 (Nova senha muito curta):** Sistema exibe erro de validação (mínimo 8 caracteres).
- **AF-3 (Confirmação não confere):** Sistema exibe "A confirmação não confere com a nova senha."

## Fluxos de exceção
- **EX-1 (Usuário não encontrado):** `UserNotFountException` (sic) lançada; sistema exibe "Usuário não encontrado."
- **EX-2 (Falha de criptografia):** `RuntimeException` de `CryptUtils` capturada; sistema exibe erro genérico.

## Regras de negócio
- RN-VIEW-SEC-001: Validação de campos obrigatórios e tamanho mínimo de senha.

## Casos de teste
- TC-CDU060: Cenários de recuperação de senha (alterar própria senha, senha antiga incorreta, nova senha curta, confirmação não confere, reset por administrador)

## Nível de confiança
🟢 CONFIRMED (extraído de `UserService.changePassword()`, `UserService.resetPassword()`, `CryptUtils.java`, `UserPasswordChangeFormView.java`)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-view |
| Linked OpenSpec change | 2026-12-07-revisao-seguranca-ia-core |
