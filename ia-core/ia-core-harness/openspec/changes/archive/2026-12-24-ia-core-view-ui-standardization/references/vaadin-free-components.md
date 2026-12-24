# Referência: Componentes Gratuitos do Vaadin (pesquisa oficial)

Pesquisado em 2026-12-23 na documentação oficial da Vaadin (versão 25.4).
Fontes: [components](https://vaadin.com/docs/latest/components),
[styling components](https://vaadin.com/docs/latest/styling/styling-components),
[themes](https://vaadin.com/docs/latest/styling/themes),
[Lumo](https://vaadin.com/docs/latest/styling/themes/lumo),
[accessibility](https://vaadin.com/accessibility),
[pricing](https://vaadin.com/pricing),
[web-components](https://github.com/vaadin/web-components).

## Licenciamento

- O framework Vaadin (Flow), os 50+ componentes core, os temas Aura/Lumo, as
  Figma libraries e o Browserless Testing são gratuitos; os componentes core
  são Apache 2.0 e livres para uso comercial.
- São **comerciais** (assinatura Pro): Charts, CRUD, Grid Pro, Dashboard, Map,
  Rich Text Editor, Spreadsheet, Board, PDF Viewer e TestBench.
- Hilla e React views são gratuitos.

## Catálogo gratuito por categoria

### Entrada de dados

| Componente | Uso recomendado no ia-core | Fábrica preferida |
|---|---|---|
| TextField | texto curto, filtros | `HasTextFieldCreator.createTextField` |
| TextArea | texto longo | `HasTextAreaCreator` |
| PasswordField | senha | `HasPasswordCreator` |
| EmailField | e-mail | criar em `HasTextFieldCreator` (a definir) |
| NumberField / IntegerField | números | `HasNumberFieldCreator` (a criar, T-021) |
| ComboBox | seleção com busca | `HasComboBoxCreator` |
| Select | seleção simples | `HasComboBoxCreator` (ou criar `HasSelectCreator`) |
| MultiSelectComboBox | múltipla escolha | a definir |
| Checkbox / CheckboxGroup | booleano / conjunto | `HasCheckBoxCreator` |
| RadioButtonGroup | escolha exclusiva pequena | a definir |
| DatePicker | data | `HasDatePickerCreator` (a criar, T-021) |
| DateTimePicker | data e hora | `HasDateTimeCreator` |
| TimePicker | hora | a definir |
| ListBox | lista de seleção | a definir |
| Slider | faixa numérica | a definir |
| Upload | anexos | `HasUploaderCreator` |
| CustomField | composição de campos | usado por `FormView` |
| MessageInput | entrada de chat | a definir |

### Visualização e interação

| Componente | Uso recomendado no ia-core | Fábrica preferida |
|---|---|---|
| Button | ações | `HasButtonCreator` (a criar, T-021) |
| Grid / TreeGrid | listas | `ListView` (Grid) / `Grid column` factory |
| Tabs / TabSheet | organização | `HasTabSheetCreator` |
| Accordion / Details | conteúdo colapsável | a definir |
| Dialog / ConfirmDialog | modal | `ViewFactory` (`frame`, `confirm`) |
| Notification | feedback | `HasNotificationCreator` (a criar, T-021) |
| MenuBar / SideNav | navegação | a definir |
| ContextMenu / Popover / Tooltip | interação contextual | a definir |
| Breadcrumbs | hierarquia | a definir |
| Avatar / Badge | identificação / status | `HasBadgeCreator` (a criar, T-021) |
| Card | agrupamento | `vaadin-card-flow` (já no pom) |
| ProgressBar | progresso | a definir |
| VirtualList / Scroller | listas longas | a definir |
| Markdown | conteúdo | a definir |
| MessageList | log de mensagens | a definir |
| Icon / HTML elements | ícones / semântica | `VaadinIcon` |
| Math / PDF / Spreadsheet (quando gratuito) | verificar caso a caso | - |

### Layouts

| Componente | Uso recomendado no ia-core | Fábrica preferida |
|---|---|---|
| AppLayout | shell da aplicação | `MainLayoutView` |
| FormLayout | formulários responsivos | `FormView.createFormLayout` |
| HorizontalLayout / VerticalLayout / FlexLayout | composição | classes base |
| SplitLayout | mestre-detalhe simples | a definir |
| MasterDetailLayout | mestre-detalhe responsivo | a definir |
| Login | tela de login | `ia-core-security-view` |

## Componentes Pro e alternativas gratuitas

| Pro | Alternativa gratuita aprovada no ia-core |
|---|---|
| Charts | relatórios Jasper via `ReportUtils`; para gráfico em tela, avaliar add-on gratuito (OQ-VIEW-005) |
| CRUD | composição `PageView` + `FormView` + `ListView` (ADR-101) |
| Grid Pro | edição inline via diálogo `FormEditorView` |
| Dashboard | `FlexLayout`/CSS Grid com `Card` |
| Map | add-on gratuito (ex.: Leaflet wrapper) ou imagem estática |
| Rich Text Editor | `ckeditor-vaadin` / `RichTextArea` (já em uso) |
| Spreadsheet | geração/leitura de arquivo (Apache POI) + `Upload`
| Board | `SplitLayout`/`FlexLayout`
| PDF Viewer | `FrameDialogViewFactory` (iframe/embedded) |

## Customização (ordem recomendada pela Vaadin)

1. **Tema**: Aura (default do Vaadin 25) ou Lumo;
2. **Variante**: `addThemeVariants(...)` quando houver equivalente;
3. **Style properties**: `--vaadin-*` por componente (principal API de estilo) e
   `--aura-*`/`--lumo-*` por tema; nunca misturar `--aura-*` e `--lumo-*`;
4. **Blocos CSS** com `::part()`, atributos de estado e pseudo-classes.

O ia-core adiciona uma camada acima: `--ia-*` semântico, que referencia o tema
ativo. A documentação oficial alerta para não sobrescrever acidentalmente
estados/variantes embutidos; por isso as regras customizadas devem usar
`:not([disabled])`/`:not([theme~="primary"])` quando necessário.

## Acessibilidade

- Os componentes Vaadin visam WCAG 2.1 AA e são testados com NVDA+Chrome/Firefox,
  JAWS+Chrome/Firefox e VoiceOver+Safari (macOS/iOS); auditoria anual externa
  (TetraLogical).
- A aplicação também determina a conformidade: contraste, foco, teclado,
  semântica, labels e uso correto dos componentes.
- O ia-core tem ADR-057 (WCAG 2.2 AA) e deve validar o uso nas views, não apenas
  o componente isolado.

## Testes

- **Browserless Testing** (gratuito, `browserless-test-junit6`/suporte Spring):
  teste de views Java sem navegador.
- **TestBench** (Pro): E2E com navegador real.
- Para E2E gratuito, usar Playwright for Java (usado pelo `vaadin-e2e-test` do
  harness).

## Observações para o ia-core

- O ia-core usa `vaadin-spring-boot-starter`, `vaadin-card-flow`,
  `ckeditor-vaadin` e não depende de nenhum componente Pro - decisão a manter e
  documentar no catálogo.
- O tema default do ia-core é Lumo (`ia-core.view.theme=lumo`), enquanto o
  Vaadin 25 usa Aura como default quando há `AppShellConfigurator` próprio.
  A decisão está em OQ-VIEW-001.
