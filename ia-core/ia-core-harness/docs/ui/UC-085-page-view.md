# Spec de UI: PageView (Página Padrão)

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regras: VIW_001 a VIW_006 e VIW_013 a VIW_025 (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)
Padrão: [docs/design-system/README.md](../design-system/README.md) - tokens, catálogo, abas e responsividade
Tipo: Especificação de interface extraída de código-fonte (baseline)

## Identificação

| Campo | Valor |
|-------|-------|
| Nome da View | PageView |
| Classe Java | `com.ia.core.view.components.page.PageView` |
| Pacote | `ia-core-view/src/main/java/com/ia/core/view/components/page/` |
| Tipo | Abstração abstrata de página padrão (MVVM) |
| UC Vinculado | UC-085 |
| Tema | Lumo (padrão) ou MD3 (tema suportado) |

## Descrição

A `PageView<T>` é a abstração base para páginas de listagem no padrão MVVM do ia-core. Estende `VerticalLayout` e implementa `IPageView<T>`, `HasTabSheetCreator` e `HasHelp`. Fornece estrutura padrão com toolbar, lista de dados, filtro de pesquisa, editor e ações CRUD.

## Anatomia da Página

Padrão D-08: **página = toolbar + filtro + lista + editor**.

| Região | Implementação | Padrão aplicável |
|--------|----------------|------------------|
| Toolbar de ações | `IaTabSheet` na variante de toolbar (`createToolBarTabSheet()`) | [tabs.md](../design-system/tabs.md) A-03: única por página, distinta do conteúdo, sem campos de formulário |
| Filtro de pesquisa | `ISearchRequestView` com classe responsiva (`search-request-panel`) | [responsividade.md](../design-system/responsividade.md) B-02/B-04 |
| Lista de dados | `IListView<T>` com `ConfigurableFilterDataProvider` | [components.md](../design-system/components.md) §3.2.2 |
| Editor | Diálogo de edição (`IFormEditorView<T>`) com tamanho por token | [tokens.md](../design-system/tokens.md) §Tamanho |

## Estrutura da Interface

### Layout Principal

- `VerticalLayout` raiz com `setSizeFull()`
- `HelpOnlineComponent` (botão de ajuda) adicionado no topo via `viewFactory.help()`
- `HorizontalLayout` wrapper contendo toolbar e lista de dados

### Toolbar (`IaTabSheet`)

Criada via `createToolBar()`/`createToolBarTabSheet()`, contém:

- Botão Novo (ícone PLUS_CIRCLE) - ação create
- Botão Editar (ícone PENCIL) - ação edit
- Botão Copiar (ícone COPY) - ação copy
- Botão Visualizar (ícone EYE) - ação view
- Botão Excluir (ícone TRASH) - ação delete
- Botão Imprimir (ícone PRINT) - ação print
- Botão Filtrar (ícone FILTER) - ação showFilter

Cada botão possui tooltip e help description via `CoreApplicationTranslator`.

Regras de abas aplicáveis:

- Nível `TOOLBAR` (`TabSheetLevel`): não conta como nível de conteúdo e não aceita conteúdo de formulário (`IaTabSheet.requireActionContent`).
- Uma única toolbar por jornada; uma `PageView` embutida em aba de conteúdo não pode criar uma segunda (A-03, DIV-TAB-01).
- Grupos de ações padrão: ações, relatórios e filtros.
- Rótulos de 1-2 palavras via Translator, sem caixa alta (A-10).
- Lazy-load e preservação da aba selecionada ainda não existem na toolbar (DIV-TAB-06, DIV-TAB-07).

### Lista de Dados

- `IListView<T>` com `DataProvider` configurável via `ConfigurableFilterDataProvider`
- Filtro de pesquisa integrado (`ISearchRequestView`)
- Seleção de item com refresh automático de botões
- Modo Card abaixo de 640 px e colunas fluidas (B-08, `ListView`)

### Editor

- Tamanho lido dos tokens `--ia-size-editor-width` e `--ia-size-editor-height`
  (`ViewSizeTokens`), aplicado como `min(800px, 95vw)` x `min(600px, 85vh)`.
- O editor não pode causar overflow em 320 px (B-04).

### Ações de Página

| Ação | Ícone | Visibilidade Padrão | Descrição |
|------|-------|---------------------|-----------|
| Novo | PLUS_CIRCLE | Se não readOnly | Criar novo objeto |
| Editar | PENCIL | Se não readOnly | Editar objeto selecionado |
| Copiar | COPY | Se não readOnly | Copiar objeto selecionado |
| Visualizar | EYE | Sempre | Visualizar objeto selecionado |
| Excluir | TRASH | Se não readOnly | Excluir objeto selecionado |
| Imprimir | PRINT | Sempre | Imprimir listagem (PDF via ReportUtils) |
| Filtrar | FILTER | Sempre | Mostrar/ocultar filtro de pesquisa |

## Conformidade com o Padrão de View

| Requisito | Referência | Situação |
|-----------|------------|----------|
| Token único `--ia-*` | [tokens.md](../design-system/tokens.md), VIW_013 | ✅ Tamanhos do editor e estilos do tema via tokens; sem valor de paleta duplicado em Java. |
| Componente do catálogo gratuito | [components.md](../design-system/components.md), VIW_015 | ✅ Componentes usados têm entrada no catálogo; nenhum componente Pro. |
| Criação via fábrica | components.md R-05, VIW_016 | ⚠️ `Button` ainda é instanciado diretamente em `PageView` (linha 246); dívida registrada para migrar para `HasButtonCreator`. |
| Variante agnóstica | [md3.md](../design-system/md3.md), VIW_017 | ✅ Intenção semântica via `ViewVariant`/`HasViewVariants`; sem `LUMO_*` em `components/page`. |
| CSS-first | ADR-056, VIW_018 | ✅ Nenhum `getStyle().set(...)` no módulo; estilos em classes de `themes/core/`. |
| i18n | ADR-003, VIW_004 | ✅ Labels e help descriptions via `CoreApplicationTranslator`. |
| Abas ≤ 2 níveis | [tabs.md](../design-system/tabs.md), VIW_020 | ⚠️ Toolbar conforme (variante própria); conteúdo criado eager e sem seleção preservada (DIV-TAB-06, DIV-TAB-07). |
| Breakpoints e matriz | [responsividade.md](../design-system/responsividade.md), VIW_021 | ⚠️ Editor fluido após T-036; alvo de 16 px no `DialogHeaderBar` (DIV-RSP-09); matriz browserless pendente (T-048). |

## Declaração de Responsividade

| Campo | Valor |
|-------|-------|
| Breakpoints | XS < 640 / S 640 / M 768 / L 1024 / XL 1440 (`IFormView.ScreenSize`) |
| FormLayout | 1 / 2 / 4 / 6 / 6 colunas no formulário do editor (`FormView`) |
| Container queries | Sim no conteúdo embutido (B-05); verificação em runtime pendente (T-048) |
| Tamanho fluido | Editor `min(800px, 95vw)` x `min(600px, 85vh)`; diálogos pelos tokens `--ia-size-dialog-*` |
| Alvo de toque mínimo | 24x24 px (WCAG 2.5.8); atual 16 px nos botões do `DialogHeaderBar` (DIV-RSP-09) |
| Matriz | 320/360/640/768/1024/1440 px + 200% de zoom + `dir="rtl"` |
| Evidência | Auditoria estática em [responsividade.md](../design-system/responsividade.md) §7.4; matriz browserless pendente (T-048) |
| Divergências | DIV-RSP-09 (alvo de toque) permanece; DIV-RSP-04 e DIV-RSP-07 corrigidas em T-036 |

## Validações e Regras (VIW_*)

- VIW_001: Usa CSS custom properties do tema ativo (Lumo ou MD3) via camada `--ia-*`
- VIW_002: Contraste WCAG 2.2 AA, focus indicators, navegação por teclado
- VIW_003: Responsividade mobile-first (FormLayout com responsive steps)
- VIW_004: Textos internacionalizados via Translator (ADR-003)
- VIW_005: Segue padrão de 5 camadas (PageView, FormView, ListView, etc.)
- VIW_006: Tokens de design em docs/design-system/
- VIW_013 a VIW_025: Contrato da padronização de view (tokens únicos, spec legível por máquina, catálogo gratuito, fábricas, variantes, CSS-first, RTL, abas, breakpoints, gates, drift, revisão humana e Browserless)

## Estados de Exceção

- View model não disponível: exibe `IllegalStateException` via `handleError()`
- Erro de salvamento: exibe diálogo de exceção via `viewFactory.exception().show(ex)`
- viewFactory nulo: null safety aplicada (BUG-004) - `viewFactory != null ? viewFactory.help() : null`

## Nível de Confiança

🟢 CONFIRMED - Especificação extraída diretamente do código-fonte (PageView.java, linhas 52-957), reconciliada com o padrão da change em 2026-12-23.
