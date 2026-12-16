# Spec de UI: HelpOnlineComponent (Componente de Ajuda Online)

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regra: VIW_001, VIW_002, VIW_004 (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)
Tipo: Especificação de interface extraída de código-fonte (baseline)

## Identificação

| Campo | Valor |
|-------|-------|
| Nome do Componente | HelpOnlineComponent |
| Classe Java | `com.ia.core.view.help.HelpOnlineComponent` |
| Pacote | `ia-core-view/src/main/java/com/ia/core/view/help/` |
| Tipo | Componente de botão de ajuda contextual (extende Button) |
| UC Vinculado | UC-085 |

## Descrição

Componente que adiciona um botão de ajuda (ícone QUESTION_CIRCLE) que, ao ser clicado, abre um diálogo com informações detalhadas sobre o campo ou view. Utiliza `HasHelp` para obter conteúdo de ajuda recursivamente e gera documentação com screenshots dos elementos.

## Estrutura do Componente

### Botão de Ajuda
- Ícone: `VaadinIcon.QUESTION_CIRCLE`
- Variantes: `ButtonVariant.LUMO_SMALL`, `ButtonVariant.LUMO_TERTIARY`
- Classe CSS: `help-button`
- Visível por padrão: false (setVisible(false))

### Atributos de Acessibilidade (WCAG 2.2)
- `aria-label`: "Ajuda"
- `aria-expanded`: "false" (reflete estado do diálogo)
- Event listeners: mouseover (mostra componentes de ajuda), mouseout (oculta)

### Diálogo de Ajuda
- Título: `hasHelp.getHelpTitle()` ou "Ajuda"
- Conteúdo: Markdown renderizado via `FlexmarkHelpRenderer` para HTML seguro
- Screenshots: capturados via `HelpScreenshotComponent.capture()` para cada HasHelp
- Fábrica de diálogo: `HelpDialogViewFactory.show(title, safeHtml)`
- Tamanho: 980px x 75vh
- Atributos: `aria-modal="true"`, `role="dialog"`, `aria-live="polite"`

## Integração com PageView e FormView

- Adicionado em `PageView.createLayout()` (linha 534): `new HelpOnlineComponent(this, viewFactory.help())`
- Adicionado em `FormView` construtor (linha 65): `new HelpOnlineComponent(this, viewFactory.help())`
- Null safety (BUG-004): `viewFactory != null ? viewFactory.help() : null`

## Regras (VIW_*)

- VIW_001: Componente segue padrão visual do tema ativo
- VIW_002: Acessibilidade WCAG 2.2 AA (aria-label, aria-expanded, navegação por teclado)
- VIW_004: Textos internacionalizados via Translator

## Nível de Confiança

🟢 CONFIRMED - Especificação extraída diretamente do código-fonte (HelpOnlineComponent.java, linhas 38-298).
