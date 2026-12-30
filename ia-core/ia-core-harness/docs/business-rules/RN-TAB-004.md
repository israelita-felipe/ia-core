# RN-TAB-004

## Visão Geral
Toda aba de conteúdo SHOULD ter um ícone apropriado ao contexto, acompanhado de texto, conforme o catálogo de componentes e a política de abas.

## Referência
- **CDU**: UC-112 (Política de Criação de Tabs em Formulários)
- **Módulo**: ia-core-view, ia-core-security-view
- **Regra**: TAB-004

## Regra

### TAB-004 - Ícone associado à tab
- **Nome**: Ícone associado à tab
- **Descrição**: Abas de conteúdo devem ser criadas com `Icon` coerente com o domínio (ex.: `VaadinIcon.USER` para dados pessoais), sempre acompanhado de `label` traduzido. A ausência de ícone só é admitida mediante justificativa registrada na revisão da view.
- **Severidade**: BAIXA
- **Referência CDU**: UC-112-Politica-De-Criacao-De-Tabs

## Critérios
- `UserFormView` e `RoleFormView` mantêm ícones em todas as abas de conteúdo
- Nenhuma aba usa ícone sem rótulo textual
- Exceções são documentadas no artefato de review da view

## Padrão de implementação
Preferir `createTab(TabSheet, Icon, String label, Component)` e `createLazyTab(IaTabSheet, String, Icon, String, Supplier)`.

## Referências
- `ia-core-security-view/src/main/java/com/ia/core/security/view/user/form/UserFormView.java` L129-151
- `ia-core-security-view/src/main/java/com/ia/core/security/view/role/form/RoleFormView.java` L63-77
- `docs/design-system/tabs.md` A-10, A-12
- Nível de confiança: 🟢 CONFIRMED (padrão já observado em `UserFormView.java` L129-151 e `RoleFormView.java` L63-77)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-view |
| Linked OpenSpec change | ia-core-tab-policy |
