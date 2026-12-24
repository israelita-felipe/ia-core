# Spec de UI: FormView (Formulário Padrão)

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regras: VIW_001 a VIW_006 e VIW_013 a VIW_025 (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)
Padrão: [docs/design-system/README.md](../design-system/README.md) - tokens, catálogo, abas e responsividade
Tipo: Especificação de interface extraída de código-fonte (baseline)

## Identificação

| Campo | Valor |
|-------|-------|
| Nome da View | FormView |
| Classe Java | `com.ia.core.view.components.form.FormView` |
| Pacote | `ia-core-view/src/main/java/com/ia/core/view/components/form/` |
| Tipo | Abstração abstrata de formulário (CustomField) |
| UC Vinculado | UC-085 |
| Tema | Lumo (padrão) ou MD3 (tema suportado) |

## Descrição

A `FormView<T>` é a abstração base para formulários de edição no padrão MVVM do ia-core. Estende `CustomField<T>` e implementa `IFormView<T>` e `HasHelp`. Utiliza `FormLayout` com `Binder` para binding de dados via ViewModel.

## Anatomia do Formulário

Padrão D-08: **formulário = `FormLayout` com `ResponsiveStep`**.

| Região | Implementação | Padrão aplicável |
|--------|----------------|------------------|
| Cabeçalho de ajuda | `HelpOnlineComponent` no topo | [components.md](../design-system/components.md) §3.2.1 |
| Corpo | `FormLayout` com passos responsivos | [responsividade.md](../design-system/responsividade.md) B-03 |
| Seções e abas | Seções com título; abas somente quando a diretriz permitir | [tabs.md](../design-system/tabs.md) A-08 (formulário curto sem abas) |
| Rodapé de ações | Fornecido pela página/diálogo que hospeda o formulário | [tokens.md](../design-system/tokens.md) §Tamanho |

## Estrutura da Interface

### Layout Principal

- `CustomField<T>` com tag `form-view`
- `FormLayout` com cinco passos responsivos (XSM, SM, MD, LG, XLG)
- `HelpOnlineComponent` (botão de ajuda) adicionado no topo via `viewFactory.help()`
- Layout do formulário adicionado abaixo do componente de ajuda
- `DesignSystemApplier.applyToForm(...)` aplica o tema ativo (Lumo ou MD3)

### Binder

- `Binder<IFormViewModel<T>>` com bean do ViewModel
- `setReadOnly()` propagado para o binder e campos
- `refreshFields()` atualiza estado de somente leitura

### Breakpoints Responsivos (B-03)

| Breakpoint | Colunas | Método |
|------------|---------|--------|
| XSM (< 640px) | 1 | `xsm()` |
| SM (640px) | 2 | `sm()` |
| MD (768px) | 4 | `md()` |
| LG (1024px) | 6 | `lg()` |
| XLG (1440px) | 6 | `xlg()` |

O `FormLayout` mede a largura do próprio formulário (não a viewport), então os passos respondem ao contêiner em que a view está embutida (aba, diálogo, editor) - comportamento de container query exigido por B-05/D-17.

### Fábricas e i18n

- Campos compostos usam os criadores `Has*Creator` (`FormView` já implementa `HasDateTimeCreator` e `HasColorPickerCreator`).
- O título de ajuda vem do Translator (ADR-003): `$(CoreApplicationTranslator.VIEW.FORM_EDITING, ...)`.

## Conformidade com o Padrão de View

| Requisito | Referência | Situação |
|-----------|------------|----------|
| Token único `--ia-*` | [tokens.md](../design-system/tokens.md), VIW_013 | ✅ Estilos via tema e camada semântica; sem valor de paleta em Java. |
| Componente do catálogo gratuito | [components.md](../design-system/components.md), VIW_015 | ✅ Componentes usados têm entrada no catálogo; nenhum componente Pro. |
| Criação via fábrica | components.md R-05, VIW_016 | ✅ Campos compostos via `Has*Creator`; views concretas não devem instanciar componentes crus. |
| Variante agnóstica | [md3.md](../design-system/md3.md), VIW_017 | ✅ Intenção via `ViewVariant`/`HasViewVariants`; sem `LUMO_*` em `components/form`. |
| CSS-first | ADR-056, VIW_018 | ✅ Nenhum `getStyle().set(...)` no módulo. |
| i18n | ADR-003, VIW_004 | ✅ Título de ajuda via Translator. |
| Abas ≤ 2 níveis | [tabs.md](../design-system/tabs.md), VIW_020 | ✅ O formulário base não cria abas; formulários com abas seguem A-01 a A-12. |
| Breakpoints e matriz | [responsividade.md](../design-system/responsividade.md), VIW_021 | ✅ Passos 1/2/4/6/6 desde T-036; matriz browserless pendente (T-048). |

## Declaração de Responsividade

| Campo | Valor |
|-------|-------|
| Breakpoints | XS < 640 / S 640 / M 768 / L 1024 / XL 1440 (`IFormView.ScreenSize`) |
| FormLayout | 1 / 2 / 4 / 6 / 6 colunas |
| Container queries | Sim - o `FormLayout` responde à largura do próprio contêiner (B-05) |
| Tamanho fluido | Campos com 100% da largura do `FormLayout`; nenhuma largura fixa própria |
| Alvo de toque mínimo | 24x24 px (botão de ajuda com 30 px) |
| Matriz | 320/360/640/768/1024/1440 px + 200% de zoom + `dir="rtl"` |
| Evidência | Código atual (`FormView.createResponsiveSteps`) e auditoria em [responsividade.md](../design-system/responsividade.md) §7.6; matriz browserless pendente (T-048) |
| Divergências | DIV-RSP-01 corrigida em T-036 (antes 1/6/6/6/6) |

## Validações e Regras (VIW_*)

- VIW_001: Usa CSS custom properties do tema ativo (Lumo ou MD3) via camada `--ia-*`
- VIW_002: Contraste WCAG 2.2 AA, focus indicators, labels em todos os campos
- VIW_003: Responsividade mobile-first (`FormLayout` com passos 1/2/4/6/6)
- VIW_004: Textos internacionalizados via Translator (ADR-003)
- VIW_005: Binding via DTO.CAMPOS (ADR-040), segue padrão de 5 camadas
- VIW_006: Tokens de design em docs/design-system/
- VIW_013 a VIW_025: Contrato da padronização de view

## Estados de Exceção

- viewFactory nulo: null safety aplicada (BUG-004) - `viewFactory != null ? viewFactory.help() : null`
- ViewModel nulo: comportamento depende da implementação concreta

## Nível de Confiança

🟢 CONFIRMED - Especificação extraída diretamente do código-fonte (FormView.java,
linhas 29-264), reconciliada com o padrão da change em 2026-12-23.
