# RN-VIEW-SEC-004

## Visão Geral
Define as regras para autorização reativa na camada view, garantindo que permissões e roles do usuário sejam reavaliadas a cada navegação e que o menu reflita corretamente o acesso permitido.

## Referência
- **CDU**: UC-059 (Autorização View)
- **Service**: ia-core-security-view / com.ia.core.security.view.config.ViewAcessDecisionResolver, com.ia.core.security.view.authorization.CoreViewAuthorizationManager
- **Módulo**: ia-core-security-view
- **Regra**: VIEW-SEC-004

## Regra

### VIEW-SEC-004 - Autorização reativa
- **Nome**: Autorização reativa
- **Descrição**: Garante que o acesso a views seja verificado a cada navegação com base nos privilégios atuais do usuário, sem cache de permissões entre requisições, e que o menu exiba apenas itens autorizados.
- **Severidade**: ERRO
- **Referência CDU**: UC-059-Autorizacao-View

## Critérios
- Cada navegação para uma view protegida invoca `ViewAcessDecisionResolver.resolve()`.
- O resolver chama `authorizationManager.check(viewClass, authenticated)` a cada requisição.
- `getCurrentRoles()` lê o `SecurityContextHolder` atual (não usa cache estático de permissões).
- Views não registradas no `accessMap` são negadas por padrão (default seguro).
- Se `isEnabledAll()` for true, o acesso é permitido (sujeito a autenticação).
- O `SecuredMenuView.addItem()` retorna null para views sem acesso, ocultando itens do menu.
- Mudanças de permissão no back-end devem ser refletidas na UI sem reinício de sessão (gap identificado — requer reavaliação a cada navegação).

## Padrão de implementação
A autorização é implementada em `ViewAcessDecisionResolver.java` (implementa `AccessCheckDecisionResolver`), `CoreViewAuthorizationManager.java` (mapa de acesso e autenticação por classe de view) e `SecuredMenuView.java` (filtragem de itens de menu por `hasAccess`).

## Referências
- Classe: `com.ia.core.security.view.config.ViewAcessDecisionResolver`
- Classe: `com.ia.core.security.view.authorization.CoreViewAuthorizationManager`
- Classe: `com.ia.core.security.view.layout.menu.SecuredMenuView`
- Config: `com.ia.core.security.view.config.CoreSecurityViewConfiguration` (getCurrentRoles lê SecurityContextHolder)
- Nível de confiança: 🟢 CONFIRMED (extraído de código existente)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Linked OpenSpec change | 2026-12-07-revisao-seguranca-ia-core |
