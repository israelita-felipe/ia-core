# RN-TAB-005

## Visão Geral
Tabs que pertencem ao mesmo domínio semântico MUST ser agrupadas sob uma única `TabSheet` de conteúdo, identificada por `@TabDomain`.

## Referência
- **CDU**: UC-112 (Política de Criação de Tabs em Formulários)
- **Módulo**: ia-core-view, ia-core-security-view
- **Regra**: TAB-005

## Regra

### TAB-005 - Agrupamento por domínio de tab
- **Nome**: Agrupamento por domínio de tab
- **Descrição**: A anotação `@TabDomain(String value)` declara o domínio de uma aba ou de um componente de formulário. Abas com o mesmo valor de `@TabDomain` devem ser criadas na mesma `TabSheet` de conteúdo, evitando dispersão ou aninhamento de `TabSheet` de conteúdo.
- **Severidade**: MEDIA
- **Referência CDU**: UC-112-Politica-De-Criacao-De-Tabs

## Critérios
- `@TabDomain` existe em `com.ia.core.view.properties` com alvos TYPE, FIELD e METHOD e retenção RUNTIME
- `UserFormView` e `RoleFormView` declaram o domínio de suas abas
- Não há `TabSheet` de conteúdo aninhada em outra `TabSheet` de conteúdo (`TabSheetLevel.MAX_CONTENT_DEPTH = 2`)
- `PrivilegePageView` e `PrivilegeFormView`, sem abas de conteúdo, não precisam declarar `@TabDomain`

## Padrão de implementação
Anotar as constantes de chave ou métodos de criação de abas com `@TabDomain("Usuario")` / `@TabDomain("Role")` e validar o agrupamento nos testes de view.

## Referências
- `ia-core-view/src/main/java/com/ia/core/view/properties/TabSheetLevel.java` L37
- `ia-core-security-view/src/main/java/com/ia/core/security/view/user/form/UserFormView.java` L40-44, L109-151
- `ia-core-security-view/src/main/java/com/ia/core/security/view/role/form/RoleFormView.java` L39-43, L55-86
- Nível de confiança: 🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-view, ia-core-security-view |
| Linked OpenSpec change | ia-core-tab-policy |
