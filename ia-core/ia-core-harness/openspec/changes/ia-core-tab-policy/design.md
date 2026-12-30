# Design: Política de criação de tabs (hasTabcreator)

## Visão Geral

A política é implementada por sobrecargas aditivas e validação centralizada em `HasTabSheetCreator`, preservando os contratos existentes de `IaTabSheet` e `TabSheetLevel`:

1. `createTabSheet(String title)` — sobrecarga que valida `title`, delega para `createTabSheet()` e retorna `IaTabSheet` com `title` preenchido. `createTabSheet()` sem argumentos permanece para `TabSheet` de toolbar e compatibilidade.
2. `validateTabLabel(String label)` — método `private default` em `HasTabSheetCreator`, invocado por todas as sobrecargas de `createTab(...)` e `createLazyTab(...)` que recebem `String label`.
3. `@TabDomain(String value)` — anotação em `com.ia.core.view.properties` (`@Target({TYPE, FIELD, METHOD})`, `@Retention(RUNTIME)`) para declaração do domínio semântico.

## Alterações por Arquivo

### `ia-core-view/.../properties/HasTabSheetCreator.java`

- Adicionar `default IaTabSheet createTabSheet(String title)` (L123 é a sobrecarga sem título).
- Adicionar `default void validateTabLabel(String label)` privada: rejeita `null`, vazio após trim, `< 3` caracteres e padrões genéricos; normaliza trim/capitalização.
- Aplicar `validateTabLabel` em: `createTab(Icon, String)` L37, `createTab(String)` L50, `createTab(TabSheet, Icon, String, Component)` L82, `createTab(TabSheet, String, Component)` L102, `createLazyTab(IaTabSheet, String, String, Supplier)` L150 e `createLazyTab(IaTabSheet, String, Icon, String, Supplier)` L166.
- **Invariante**: `IaTabSheet.derivedKey()` (L469) usa o label/posição; a normalização deve preservar as chaves de seleção atuais de `UserFormView` (`"user"`, `"roles"`, `"privileges"`) e `RoleFormView`, verificadas em `UserPageViewTest` e `RolePageViewTest`.
- **Invariante**: `createTab(Icon)` L24 (sem label) e `createTab(TabSheet, ...)` da toolbar de `PageView` L327 não devem ser quebrados pela validação; a política de rótulo aplica-se às sobrecargas com `String label`.

### `ia-core-view/.../properties/IaTabSheet.java`

- Adicionar campo `private final String title` (ou `String title` compatível com `@SuperBuilder`/Lombok conforme o padrão do módulo) e `getTitle()`.
- Adicionar construtor sobrecarregado `IaTabSheet(TabSheetLevel level, String title)` delegando ao construtor existente L100/L109, mantendo os construtores atuais.

### `TabDomain.java` (nova anotação)

```java
@Target({ElementType.TYPE, ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface TabDomain {
    String value();
}
```

## Validação de Label Genérico

Padrões rejeitados (case-insensitive, após trim), compartilhados entre `title` e `label`:

- Contém `Tab de` ou `Aba de`
- Contém `Tab ` ou `Aba ` seguido de dígito
- É exatamente `Tab` ou `Aba`
- Tamanho < 3 caracteres

## Revisão das Views Concretas

| View | Ação |
|------|------|
| `UserFormView.java` L109-151 | `createTabSheet("Cadastro de Usuario")` e `@TabDomain("Usuario")` nas constantes de chave L40-44; manter `$(UserTranslator.USER)`, `$(RoleTranslator.ROLE)`, `$(PrivilegeTranslator.PRIVILEGE)` e ícones |
| `RoleFormView.java` L55-86 | `createTabSheet("Cadastro de Role")` e `@TabDomain("Role")` nas constantes L39-43; manter ícones e chaves |
| `PrivilegePageView.java` / `PrivilegeFormView.java` | **Sem abas de conteúdo**: registrar decisão de não criar `TabSheet` nem `@TabDomain` (AF-4 de UC-112); não inventar tabs |

## Referências e Impacto

- `HasTabSheetCreator.java` L24-170; `IaTabSheet.java` L100-252, L469; `TabSheetLevel.java` L37, L83
- `docs/design-system/tabs.md` A-10, A-12; ADR-003 (Translator), ADR-010 (Nomenclatura), ADR-101 §12
- **Blast radius**: HARD — altera métodos públicos `default` de `HasTabSheetCreator` (contrato público de view) e adiciona estado a `IaTabSheet`; exige aprovação humana registrada em `state.json.change_tracking.ia-core-tab-policy.blast_radius_gates`.
