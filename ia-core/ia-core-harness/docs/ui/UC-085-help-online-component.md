# Spec de UI: HelpOnlineComponent (Componente de Ajuda Online)

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regras: VIW_001, VIW_002, VIW_004, VIW_013 a VIW_025 (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)
Padrão: [docs/design-system/README.md](../design-system/README.md)
Tipo: Especificação de interface extraída de código-fonte (baseline)

## Identificação

| Campo | Valor |
|-------|-------|
| Nome do Componente | HelpOnlineComponent |
| Classe Java | `com.ia.core.view.help.HelpOnlineComponent` |
| Pacote | `ia-core-view/src/main/java/com/ia/core/view/help/` |
| Tipo | Componente de botão de ajuda contextual (estende Button) |
| UC Vinculado | UC-085 |
| Tema | Lumo (padrão) ou MD3 (tema suportado) |

## Descrição

Componente que adiciona um botão de ajuda (ícone QUESTION_CIRCLE) que, ao ser clicado, abre um diálogo com informações detalhadas sobre o campo ou view. Utiliza `HasHelp` para obter conteúdo de ajuda recursivamente e gera documentação com screenshots dos elementos.

## Estrutura do Componente

### Botão de Ajuda

- Ícone: `VaadinIcon.QUESTION_CIRCLE`
- Variantes estruturais (agnósticas de tema): `ButtonVariant.SMALL`, `ButtonVariant.TERTIARY`
- Classe CSS: `help-button`
- Visível por padrão: false (`setVisible(false)`)

### Atributos de Acessibilidade (WCAG 2.2)

- `aria-label`: "Ajuda" (texto literal hoje; deve vir do Translator - pendência VIW_004)
- `aria-expanded`: "false" (reflete o estado do diálogo)
- Event listeners: mouseover (mostra componentes de ajuda), mouseout (oculta)

### Diálogo de Ajuda

- Título: `hasHelp.getHelpTitle()` ou "Ajuda" (fallback literal - pendência VIW_004)
- Conteúdo: Markdown renderizado via `FlexmarkHelpRenderer` para HTML seguro
- Screenshots: capturados via `HelpScreenshotComponent.capture()` para cada HasHelp
- Fábrica de diálogo: `HelpDialogViewFactory.show(title, safeHtml)`
- Tamanho: tokens `--ia-size-dialog-width-l` (`min(980px, 95vw)`) x `--ia-size-dialog-height-l` (`min(75vh, 90dvh)`)
- Atributos: `aria-modal="true"`, `role="dialog"`, `aria-live="polite"` no conteúdo

## Integração com PageView e FormView

- Adicionado em `PageView.createLayout()`: `new HelpOnlineComponent(this, viewFactory.help())`
- Adicionado em `FormView` construtor: `new HelpOnlineComponent(this, viewFactory.help())`
- Null safety (BUG-004): `viewFactory != null ? viewFactory.help() : null`

## Conformidade com o Padrão de View

| Requisito | Referência | Situação |
|-----------|------------|----------|
| Token único `--ia-*` | [tokens.md](../design-system/tokens.md), VIW_013 | ✅ Tamanho do diálogo via `--ia-size-dialog-*`; nenhum valor de paleta em Java. |
| Componente do catálogo gratuito | [components.md](../design-system/components.md), VIW_015 | ✅ Button, Html e diálogo têm entrada no catálogo; nenhum componente Pro. |
| Criação via fábrica | components.md R-05, VIW_016 | ✅ Diálogo criado por `HelpDialogViewFactory`; o botão é o próprio componente especializado. |
| Variante agnóstica | [md3.md](../design-system/md3.md), VIW_017 | ✅ Variantes estruturais `SMALL`/`TERTIARY` (agnósticas de tema), sem `LUMO_*`. |
| CSS-first | ADR-056, VIW_018 | ✅ Classe `help-button` em `themes/core/`; sem `getStyle().set(...)`. |
| i18n | ADR-003, VIW_004 | ⚠️ `aria-label` e fallback do título ainda literais ("Ajuda"); migrar para o Translator. |
| Abas ≤ 2 níveis | [tabs.md](../design-system/tabs.md), VIW_020 | n/a - o componente não cria abas. |
| Breakpoints e matriz | [responsividade.md](../design-system/responsividade.md), VIW_021 | ⚠️ Diálogo fluido após T-036; alvo de 16 px no `DialogHeaderBar` (DIV-RSP-09); matriz pendente (T-048). |

## Declaração de Responsividade

| Campo | Valor |
|-------|-------|
| Breakpoints | XS < 640 / S 640 / M 768 / L 1024 / XL 1440 |
| FormLayout | n/a (conteúdo HTML) |
| Container queries | n/a - diálogo responde à viewport |
| Tamanho fluido | `min(980px, 95vw)` x `min(75vh, 90dvh)` pelos tokens `--ia-size-dialog-width-l`/`--ia-size-dialog-height-l` |
| Alvo de toque mínimo | 24x24 px; atual 16 px nos botões do `DialogHeaderBar` (DIV-RSP-09) |
| Matriz | 320/360/640/768/1024/1440 px + 200% de zoom + `dir="rtl"` |
| Evidência | Auditoria em [responsividade.md](../design-system/responsividade.md) §7.11; matriz browserless pendente (T-048) |
| Divergências | DIV-RSP-05 corrigida em T-036 (tamanho por token); DIV-RSP-09 permanece |

## Regras (VIW_*)

- VIW_001: Componente segue padrão visual do tema ativo
- VIW_002: Acessibilidade WCAG 2.2 AA (aria-label, aria-expanded, navegação por teclado)
- VIW_004: Textos internacionalizados via Translator
- VIW_013 a VIW_025: Contrato da padronização de view

## Nível de Confiança

🟢 CONFIRMED - Especificação extraída diretamente do código-fonte
(HelpOnlineComponent.java, linhas 38-298; HelpDialogViewFactory.java),
reconciliada com o padrão da change em 2026-12-23.
