# Spec de UI: PageView (Página Padrão)

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regra: VIW_001 a VIW_006 (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)
Tipo: Especificação de interface extraída de código-fonte (baseline)

## Identificação

| Campo | Valor |
|-------|-------|
| Nome da View | PageView |
| Classe Java | `com.ia.core.view.components.page.PageView` |
| Pacote | `ia-core-view/src/main/java/com/ia/core/view/components/page/` |
| Tipo | Abstração abstrata de página padrão (MVVM) |
| UC Vinculado | UC-085 |

## Descrição

A `PageView<T>` é a abstração base para páginas de listagem no padrão MVVM do ia-core. Estende `VerticalLayout` e implementa `IPageView<T>`, `HasTabSheetCreator` e `HasHelp`. Fornece estrutura padrão com toolbar, lista de dados, filtro de pesquisa, editor e ações CRUD.

## Estrutura da Interface

### Layout Principal

- `VerticalLayout` raiz com `setSizeFull()`
- `HelpOnlineComponent` (botão de ajuda) adicionado no topo via `viewFactory.help()`
- `HorizontalLayout` wrapper contendo toolbar e lista de dados

### Toolbar (TabSheet)

Criada via `createToolBar()`, contém:
- Botão Novo (ícone PLUS_CIRCLE) - ação create
- Botão Editar (ícone PENCIL) - ação edit
- Botão Copiar (ícone COPY) - ação copy
- Botão Visualizar (ícone EYE) - ação view
- Botão Excluir (ícone TRASH) - ação delete
- Botão Imprimir (ícone PRINT) - ação print
- Botão Filtrar (ícone FILTER) - ação showFilter

Cada botão possui tooltip e help description via `CoreApplicationTranslator`.

### Lista de Dados

- `IListView<T>` com `DataProvider` configurável via `ConfigurableFilterDataProvider`
- Filtro de pesquisa integrado (`ISearchRequestView`)
- Seleção de item com refresh automático de botões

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

## Validações e Regras (VIW_*)

- VIW_001: Deve usar CSS custom properties do tema (Lumo/Aura ou MD3)
- VIW_002: Contraste WCAG 2.2 AA, focus indicators, navegação por teclado
- VIW_003: Responsividade mobile-first (FormLayout com responsive steps)
- VIW_004: Textos internacionalizados via Translator (ADR-003)
- VIW_005: Segue padrão de 5 camadas (PageView, FormView, ListView, etc.)
- VIW_006: Tokens de design em docs/design-system/

## Estados de Exceção

- View model não disponível: exibe `IllegalStateException` via `handleError()`
- Erro de salvamento: exibe diálogo de exceção via `viewFactory.exception().show(ex)`
- viewFactory nulo: null safety aplicada (BUG-004) - `viewFactory != null ? viewFactory.help() : null`

## Nível de Confiança

🟢 CONFIRMED - Especificação extraída diretamente do código-fonte (PageView.java, linhas 52-957).
