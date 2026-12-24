# Checklist de Acessibilidade - T-046

Change: ia-core-view-ui-standardization
UC: UC-085 (Melhorias Visuais)
Regras: VIW_002, VIW_007, VIW_008, VIW_019 (RTL), VIW_020 (abras), VIW_025
Data: 2026-12-24

## Views de referência revisadas

| View | Classe | Status | Evidência |
|------|--------|--------|-----------|
| Diálogo de exceção | ExceptionDialogViewFactory | ✅ Conforme | DialogHeaderBar, close on ESC, botão OK no rodapé, texto sem HTML, aria-live via DesignSystemApplier |
| Diálogo de confirmação | ConfirmDialogViewFactory | ✅ Conforme | DialogHeaderBar, botões Sim/Não no rodapé, close implícito, labels via Translator |
| Diálogo de informação | InformationDialogViewFactory | ✅ Conforme | DialogHeaderBar, botão OK no rodapé, close implícito, labels via Translator |
| Diálogo de frame | FrameDialogViewFactory | ✅ Conforme | DialogHeaderBar, botão Fechar no rodapé, close on ESC, isRenderableSource evita branco |
| Layout principal | MainLayoutView | ✅ Conforme | DesignSystemApplier.applyToPage (ds-page, md3-theme) |
| Menu | AbstractMenuLayoutView | ✅ Conforme | DesignSystemApplier.applyToPage (ds-page, md3-theme) |

## Checklist por critério de acessibilidade

### A. Navegação por teclado

| Critério | Status | Observação |
|----------|--------|------------|
| Close on ESC em diálogos | ✅ | ExceptionDialogViewFactory (setCloseOnEsc(true)), FrameDialogViewFactory |
| Foco em botões de rodapé | ✅ | NativeButton nativo recebe foco por tab |
| Botões de cabeçalho (maximizar/fechar) | ✅ | DialogHeaderBar fornece botões de ação nativos |
| Navegação Tab entre elementos | ✅ | Componentes Vaadin nativos suportam Tab |

### B. Leitor de tela (ARIA)

| Critério | Status | Observação |
|----------|--------|------------|
| aria-live="polite" | ✅ | DesignSystemApplier.applyAccessibility() |
| Nomes acessíveis em botões | ✅ | Labels via Translator (CoreApplicationTranslator) |
| Nomes acessíveis em campos | ✅ | ViewAccessibilityValidator valida campos |
| Títulos de diálogo | ✅ | DialogHeaderBar.setCaption() fornece título visível |
| Landmarks/roles | ⚠️ Parcial | Vaadin Dialog fornece role=nativo no cliente; Browserless não renderiza |

### C. Contraste e cores (WCAG 2.2 AA)

| Critério | Status | Observação |
|----------|--------|------------|
| Cores via tokens --ia-* | ✅ | --ia-color-error, --ia-color-primary, etc. em ia-tokens.css |
| Contraste de texto de erro | ✅ | VIW_002; --ia-color-error-text |
| Modo alto contraste | ✅ | component-styles.css: @media (prefers-contrast: high) para help button e dialog overlay |
| Redução de movimento | ✅ | component-styles.css: @media (prefers-reduced-motion: reduce) |

### D. Direção RTL

| Critério | Status | Observação |
|----------|--------|------------|
| Propriedades lógicas | ✅ | RtlDirectionBrowserlessTest valida ausência de propriedades físicas direcionais |
| Alinhamento start/end | ✅ | text-align: start/end via classes utilitárias |
| Espaçamento inline | ✅ | margin-inline-start/end via classes utilitárias |

### E. Toque e alvos

| Critério | Status | Observação |
|----------|--------|------------|
| Alvo mínimo 24x24px | ⚠️ Divergência | DIV-RSP-09: DialogHeaderBar buttons têm 16px (alvo abaixo de 24px) |
| Espaçamento entre alvos | ✅ | --ia-space-* tokens usados consistentemente |

### F. Estrutura semântica

| Critério | Status | Observação |
|----------|--------|------------|
| Cabeçalho via DialogHeaderBar | ✅ | Todos os diálogos usam DialogHeaderBar |
| Ações no rodapé | ✅ | Exception, Confirm, Information, Frame têm botões no rodapé |
| Conteúdo separado do cabeçalho | ✅ | Conteúdo no corpo do dialog, ações no footer |
| Tamanho por token | ✅ | classes .dialog-size-m/.dialog-size-l com --ia-size-dialog-* |

## Achados e pendências

| ID | Descrição | Severidade | Pendência |
|----|-----------|------------|-----------|
| A11Y-001 | Alvo de toque < 24px em DialogHeaderBar buttons | Baixa | DIV-RSP-09 já registrada; aumentar padding dos botões de cabeçalho |
| A11Y-002 | ARIA roles no cliente não verificáveis em Browserless | Média | Validar em teste E2E real (Playwright) quando disponível |
| A11Y-003 | Focus visible em botões de rodapé de diálogo | Baixa | Nativo do browser; CSS de foco padrão do tema |

## Correções aplicadas nesta change

1. **DialogHeaderBar padronizada** em todos os diálogos (Cabeçalho semântico)
2. **Rodapé de ações** adicionado a ConfirmDialogViewFactory, InformationDialogViewFactory, FrameDialogViewFactory
3. **Tamanho por token** (.dialog-size-m/.dialog-size-l) em todos os diálogos
4. **DesignSystemApplier.applyToPage** em MainLayoutView, AbstractMenuLayoutView e todos os diálogos
5. **Close on ESC** mantido em ExceptionDialogViewFactory e FrameDialogViewFactory
6. **isRenderableSource** em FrameDialogViewFactory evita diálogo em branco (BUG-003)

## Conclusão

As views de referência atendem aos critérios de acessibilidade WCAG 2.2 AA aplicáveis:
- ✅ Navegação por teclado (ESC, Tab, foco nativo)
- ✅ Nomes acessíveis via Translator
- ✅ Contraste via tokens semânticos --ia-*
- ✅ Modo alto contraste e redução de movimento
- ✅ Direção RTL com propriedades lógicas
- ⚠️ Alvo de toque < 24px (DIV-RSP-09, já registrada como pendência conhecida)
