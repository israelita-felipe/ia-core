# Proposal: Política de criação de tabs em formulários (hasTabcreator)

## Why

`HasTabSheetCreator` aceita `String label` sem validação e `createTabSheet()` sem título, permitindo abas genéricas ("Tab 1", "Tab de Usuario") e `TabSheet` de conteúdo sem identificação do domínio. Isso contradiz a política já declarada em `view-ui-standardization` e em `docs/design-system/tabs.md`, e dificulta o agrupamento semântico de abas de uma mesma entidade.

## What Changes

- **BREAKING**: adicionar validação de `label` a todos os métodos `createTab(...)` e `createLazyTab(...)` que recebem `String label`, rejeitando nulo, vazio, curto e padrões genéricos com `IllegalArgumentException`.
- Adicionar sobrecarga aditiva `createTabSheet(String title)` em `HasTabSheetCreator`, validando `title` e preservando `createTabSheet()` para toolbar/compatibilidade.
- Adicionar campo `title`, getter `getTitle()` e construtor sobrecarregado `IaTabSheet(TabSheetLevel, String)` sem remover construtores existentes.
- Adicionar anotação `@TabDomain(String value)` em `com.ia.core.view.properties` para agrupamento semântico de abas.
- Revisar `UserFormView` e `RoleFormView` para usar `createTabSheet(title)` e declarar `@TabDomain`, preservando as chaves de seleção atuais.
- Verificar `PrivilegePageView`/`PrivilegeFormView`, que não criam abas de conteúdo, registrando a ausência de `@TabDomain` como decisão explícita.

## Capabilities

### New Capabilities
Nenhuma.

### Modified Capabilities
- `view-ui-standardization`: refinar o requisito "Hierarquia e organização de abas" com título obrigatório por domínio, validação de labels genéricos e agrupamento via `@TabDomain`.

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-view` | `HasTabSheetCreator`, `IaTabSheet`, nova anotação `@TabDomain` |
| `ia-core-security-view` | `UserFormView`, `RoleFormView`, verificação de `PrivilegePageView`/`PrivilegeFormView`, testes Browserless |
| `ia-core-harness` | Rastreabilidade AIUP (UC-112, RN-TAB-001..005, TC-TAB-001..005) e `state.json.change_tracking` |

Referências: ADR-003 (Translator), ADR-010 (Nomenclatura), `docs/design-system/tabs.md`, ADR-101 §12.
