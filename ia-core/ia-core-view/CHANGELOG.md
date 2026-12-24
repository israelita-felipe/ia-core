# Changelog - ia-core-view

Mudanças notáveis deste módulo. O formato segue o
[Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e o versionamento
segue a **ADR-037** (Semantic Versioning 2.0.0): quebra de API pública exige
incremento **MAJOR**.

## [Não lançado] - PRÓXIMA MAJOR

> **Nota de versão (ADR-037).** A padronização de view/UI (ADR-105, change
> `ia-core-view-ui-standardization`) quebra a API pública do módulo:
> `HasTabSheetCreator.createTabSheet()` mudou de assinatura, `HasMessageNotification`
> mudou variantes e retornos, e `ScreenSize` mudou de valores. Por SemVer, a
> próxima release é **MAJOR**. A versão concreta é definida pelo processo de
> release; este documento não altera versões de `pom.xml`.
>
> Guia completo, com antes/depois por API e rollback:
> [MIGRATION_GUIDE.md](MIGRATION_GUIDE.md).

### Alterado (quebra de compatibilidade)

- `HasTabSheetCreator.createTabSheet()` agora retorna `IaTabSheet`
  (antes `TabSheet`). Overrides com retorno `TabSheet` não compilam mais, e
  consumidores compilados contra a versão anterior precisam ser recompilados.
- `HasMessageNotification.showMessage(NotificationVariant, String)` foi
  substituído por `showMessage(ViewVariant, String)`.
- Todos os métodos `show*Message` de `HasMessageNotification` agora retornam
  `Notification` (antes `void`).
- `IFormView.ScreenSize` passou a usar os breakpoints canônicos do Lumo:
  `XSM 0`, `SM 640`, `MD 768`, `LG 1024`, `XLG 1440` (antes `1/480/640/720/1080`).
- `FormView` usa os novos breakpoints nos passos responsivos: o salto de 1 para
  6 colunas acontece em 640px (antes 480px).
- `PageView.getEditorWidth()`/`getEditorHeight()` leem os tokens
  `--ia-size-editor-width`/`--ia-size-editor-height` (mesmos valores padrão
  800x600, agora sobrescrevíveis por CSS).
- A toolbar de `PageView` passa a ser criada por `createToolBarTabSheet()`
  (variante de toolbar do `IaTabSheet`), não mais por `createTabSheet()`.
- `ListView` usa `GridVariant.WRAP_CELL_CONTENT` em vez de
  `GridVariant.LUMO_WRAP_CELL_CONTENT` (mesmo tema aplicado, sem mudança
  visual).

### Adicionado

- Criadores `HasButtonCreator`, `HasDatePickerCreator`, `HasNumberFieldCreator`,
  `HasGridColumnCreator`, `HasNotificationCreator` e `HasBadgeCreator`.
- `IaTabSheet`, `TabSheetLevel` e `TabSheetHierarchyException` (hierarquia de
  abas com profundidade máxima 2, toolbar, lazy-load e preservação de seleção).
- `HasTabSheetCreator.createToolBarTabSheet()`, `createLazyTab(...)` e as
  sobrecargas `IaTabSheet.addTab(...)`/`addLazyTab(...)`.
- `HasMessageNotification.showInfoMessage(...)`.
- `ViewVariant`, `ViewVariantStyle`, `HasViewVariants`, `ViewTheme` e
  `ViewThemeContext` (variantes agnósticas de tema e contexto de tema/aparência).
- `ViewSizeTokens` (tamanhos da camada `--ia-size-*` lidos do CSS).
- `ia-tokens.css` e `view-styles.css` no tema `core`.

### Documentado

- `TESTBENCH_MIGRATION_MAP.md`: mapa da migração TestBench → Browserless/
  Playwright (T-044).
- `view-conformance.md` e `view-conformance-baseline.txt`: baseline do gate de
  conformidade.
