# UC-059 - Autorização View

## Identificador
UC-059

## Objetivo
Controlar o acesso às views do Vaadin com base nos privilégios/roles do usuário autenticado, incluindo resolução de acesso por rota, registro de permissões por classe de view, exibição condicional de itens de menu e reavaliação de permissões a cada navegação.

## Rastreabilidade
- Fonte: Novo CDU para revisão de segurança da camada view (ia-core-security-view)
- Artefato OpenSpec: change `2026-12-07-revisao-seguranca-ia-core`, task T-009
- Documento AUP: este arquivo
- RN vinculados: RN-VIEW-SEC-004
- TC vinculados: TC-CDU059

## Atores
- Usuário Final (autenticado)
- Administrador de Sistema (configura permissões)

## Pré-condições
- Usuário autenticado com privilégios definidos em `UserDTO.getAllPrivileges()`
- `CoreViewAuthorizationManager` inicializado com `accessMap` e `authenticationMap`

## Pós-condições
- Acesso concedido ou negado com base nos privilégios do usuário
- Menu exibe apenas itens para os quais o usuário tem permissão

## Fluxo principal
1. Usuário tenta navegar para uma view protegida (ex: `/usuarios`).
2. `ViewAcessDecisionResolver.resolve()` é invocado pelo Vaadin.
3. Resolver chama `authorizationManager.check(viewClass, authenticated)`.
4. `check()` verifica `isEnabledAll()`; se true, permite acesso (sujeito a autenticação).
5. Se não está tudo habilitado, verifica `mustBeAuthenticated(viewClass)`.
6. Se autenticação obrigatória e usuário não autenticado, nega acesso.
7. Se autenticado, obtém `getRoleAccess(viewClass)` do `accessMap`.
8. Verifica se algum papel do usuário (`getCurrentRoles().roles()`) está na lista de acesso.
9. Se houver correspondência, permite acesso; caso contrário, nega com "Acesso não autorizado".

## Fluxos alternativos
- **AF-1 (Todas as operações habilitadas):** `isEnabledAll()` retorna true; acesso permitido sem verificação de papel.
- **AF-2 (View não registrada no accessMap):** `getRoleAccess()` retorna null; acesso negado (default seguro).
- **AF-3 (View sem papel exigido):** `roleAccess` vazio; acesso permitido para qualquer usuário autenticado.

## Fluxos de exceção
- **EX-1 (Mudança de papel não refletida):** Se as permissões do usuário mudam no back-end, a UI continua com as antigas até reiniciar a sessão (gap identificado — veja RN-VIEW-SEC-004).
- **EX-2 (Principal não é UserDTO):** `getCurrentRoles()` no `CoreSecurityViewConfiguration` retorna lista vazia; acesso negado.

## Regras de negócio
- RN-VIEW-SEC-004: Autorização deve ser reativa e refletir mudanças de permissão.

## Casos de teste
- TC-CDU059: Cenários de autorização (acesso concedido, acesso negado, view não registrada, isEnabledAll, menu oculta itens não autorizados)

## Nível de confiança
🟢 CONFIRMED (extraído de `ViewAcessDecisionResolver.java`, `CoreViewAuthorizationManager.java`, `SecuredMenuView.java`)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-view |
| Linked OpenSpec change | 2026-12-07-revisao-seguranca-ia-core |
