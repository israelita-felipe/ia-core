# Catálogo de Componentes da Camada View

Vinculado a: [UC-085 - Melhorias Visuais](../use_cases/UC-085-melhorias-visuais.md)
Regra: VIW_015 - CatalogoComponentesGratuitosRule ([RN-VIEW-001](../business-rules/RN-VIEW-001-MelhoriasVisuais.md))
Caso de teste: TC-CDU085-017 - Catálogo de componentes gratuitos e proibição de componentes Pro ([TC-CDU085](../test_cases/TC-CDU085-melhorias-visuais.md))
Change: `ia-core-view-ui-standardization` (task T-020, decisão D-03)

> Este catálogo é a lista fechada de componentes aprovados para a camada view do
> ia-core. Um componente que não está aqui não pode ser usado, e um componente
> Pro não pode ser adicionado. A verificação de dependências, o linter da design
> spec (T-025) e o relatório de drift (T-045) comparam o código com este documento.

> Catálogo legível por máquina: [spec/components.yaml](spec/components.yaml),
> validado por `scripts/validate_design_spec.py`.

## Metadados

| Campo | Valor |
|-------|-------|
| Documento | Catálogo de componentes da camada view |
| Versão | 1.0 |
| Status | Aprovado (revisão do usuário registrada em 2026-12-23) |
| Base | Vaadin 25.4.0, tier gratuito: Flow, 50+ componentes core (Apache 2.0), temas Lumo (padrão) e MD3 (suportado) e Browserless Testing. Aura segue em avaliação (OQ-VIEW-001). |
| Código verificado | Seis módulos `ia-core-*-view` em 2026-12-23 (201/128/48/45/39/8 arquivos Java em `src/main`) |
| Referência oficial | [vaadin-free-components.md](../../openspec/changes/ia-core-view-ui-standardization/references/vaadin-free-components.md) |
| ADRs | ADR-003, ADR-008, ADR-056, ADR-057, ADR-099, ADR-100, ADR-101 |
| Change / task | `ia-core-view-ui-standardization` / T-020 |
| Aprovação | Aprovado pelo usuário em 2026-12-23 |

## 1. Escopo e princípios

- O catálogo cobre os componentes Vaadin do tier gratuito aprovados para a
  camada view do ia-core, os componentes compostos do próprio ia-core
  (`RichTextArea`, `ColorPicker`) e os elementos HTML semânticos usados nas views.
- O tier Pro do Vaadin não é usado. Para cada componente Pro existe uma
  alternativa gratuita aprovada na seção 4.
- A ordem de preferência é: componente Vaadin com responsividade e
  acessibilidade nativas, depois composição de layout aprovada, e só então
  elemento HTML semântico - nunca HTML para interação que já tem componente.
- O catálogo vale para os seis módulos view de produção e para
  `ia-core-view-test`. Componentes citados apenas em testes também precisam de
  entrada.

## 2. Legenda das fábricas

A coluna "Fábrica / creator" usa marcadores para indicar o estado de cada
componente:

| Marcador | Significado | Consequência |
|----------|-------------|--------------|
| **E** | Creator ou fábrica existente no ia-core hoje | Uso obrigatório via fábrica |
| **P** | Creator ou fábrica planejado (decisão futura) | Uso direto até a entrega, com dívida registrada |
| **B** | Encapsulado por classe base do ia-core (`PageView`, `FormView`, `ListView`, `CollectionPageView`, `MainLayoutView`, `ViewFactory`) | Não instanciar fora da base |
| **N** | Elemento HTML nativo ou utilitário do Vaadin (sem fábrica por definição) | Apenas para conteúdo e estrutura |
| **D** | Aprovado, mas sem fábrica definida | Uso direto exige registro da dívida e entrada futura no catálogo |

Nenhuma view concreta instancia componente Vaadin diretamente: a instanciação
fica restrita ao pacote de fábricas/creators (D-04, VIW_016).

## 3. Catálogo dos componentes gratuitos aprovados

### 3.1 Entrada de dados

| Componente | Finalidade | Fábrica / creator | Acessibilidade | Quando NÃO usar |
|------------|------------|-------------------|----------------|-----------------|
| TextField | Texto curto, busca, filtro, código, telefone | **E** `HasTextFieldCreator.createTextField(label, help)` (também `createInteiroTextField`, `createNumeroTextField`, `createValorMonetarioTextField`) | Label sempre visível (nunca placeholder como label); help via `setHelp` (helper text); erro do Binder anunciado; teclado nativo | Texto longo (TextArea), senha (PasswordField), rich text (RichTextArea) |
| TextArea | Texto longo multilinha | **E** `HasTextAreaCreator.createTextArea(label, help)` | Label; limite de caracteres e contador; resize; erro anunciado | Rich text (RichTextArea); texto curto em formulário denso |
| RichTextArea (ia-core) | Texto rico/HTML em formulário | **E** `HasTextAreaCreator.createRichTextArea(label, help)` | Toolbar acessível por teclado; conteúdo não pode depender só de formatação visual; sanitizar antes de exibir | Conteúdo exibido como texto puro (risco de XSS); HTML estrutural da própria view |
| PasswordField | Senha e segredo | **E** `HasPasswordCreator.createPasswordField(label, help)` | Label; valor nunca logado; revelação opcional com botão nomeado; autocomplete apropriado | Dado sensível apenas exibido (mascarar na listagem, VIW_012/LGPD); valor que precisa ser lido |
| EmailField | Endereço de e-mail | **D** extensão de `HasTextFieldCreator` (a definir) | `type=email` melhora o teclado mobile; validação anunciada | E-mail como seleção de entidade (ComboBox com DataProvider) |
| NumberField | Número decimal | **E** `HasNumberFieldCreator.createNumberField(label, help)` | Label; `min`, `max` e `step`; mensagem de validação; não confiar no campo para regra de negócio | Dinheiro (TextField monetário com prefixo) e códigos com zeros à esquerda (TextField) |
| IntegerField | Número inteiro | **E** `HasNumberFieldCreator.createIntegerField(label, help)` | Label; limites; mensagem de validação | Quantidades decimais ou monetárias |
| ComboBox | Seleção com busca ou entidade relacionada | **E** `HasComboBoxCreator.createComboBox(...)` e `createEnumComboBox(...)` | Label; valor anunciado; teclado (setas, Enter, Esc); `itemLabelGenerator` traduzido | Conjunto fixo pequeno (Select ou RadioButtonGroup); múltipla escolha (MultiSelectComboBox); centenas de itens sem paginação |
| Select | Escolha única simples | **D** `HasSelectCreator` (a definir; hoje usar ComboBox) | Label; teclado nativo; opções traduzidas | Lista longa que exige busca (ComboBox) |
| MultiSelectComboBox | Múltipla escolha | **D** a definir | Label; chips anunciados; teclado | Poucas opções (CheckboxGroup); quando a ordem importa |
| Checkbox | Booleano | **E** `HasCheckBoxCreator.createCheckBoxField(label, help)` | Label associado; não usar só cor; alvo de 24px | Ação destrutiva (Button + ConfirmDialog); item de menu |
| CheckboxGroup | Conjunto de opções | **E** `HasCheckBoxCreator.createEnumCheckBox(...)` | Label do grupo; ordem de tabulação; vertical em mobile via `ViewVariant` | Mais de ~10 opções (MultiSelectComboBox); escolha exclusiva (RadioButtonGroup) |
| RadioButtonGroup | Escolha exclusiva pequena | **D** a definir | Label do grupo; setas entre opções; foco visível | Muitas opções; booleanos independentes |
| DatePicker | Data | **E** `HasDatePickerCreator.createDatePicker(label, help)` | i18n de data (`DatePickerI18n`); formato anunciado; erro do Binder | Data e hora juntas (DateTimePicker); intervalo (dois campos com validação) |
| DateTimePicker | Data e hora | **E** `HasDateTimeCreator.createDateTimePickerField(label, help)` | i18n; fuso documentado; erro anunciado | Apenas data (DatePicker) ou apenas hora (TimePicker) |
| TimePicker | Hora | **E** `HasDateTimeCreator.createTimeField(label, help)` | Label; `step`; valor anunciado | Duração (NumberField); data e hora (DateTimePicker) |
| Upload | Anexos | **E** `HasUploaderCreator.createUploadField(label, help, handler)` e `createUploaderI18N()` | Label; erros i18n; status anunciado; limite de tipo e tamanho | Download ou visualização (Anchor, IFrame ou FrameDialog) |
| CustomField | Composição de campos | **E** base de `HasColorPickerCreator.ColorPicker` e usada por `FormView`; novos campos compostos estendem `CustomField` | Label do composto; cada subcampo com label; foco gerenciado | Quando um único componente Vaadin resolve |
| ColorPicker (ia-core) | Cor hexadecimal | **E** `HasColorPickerCreator.createColorPicker(label, help)` | Input `type=color` + texto; não depender só da prévia; contraste do valor | Cor como enum ou tema (Select) |
| ListBox | Lista de seleção | **D** a definir | Label; teclado; opções traduzidas | Quando precisa de busca (ComboBox) |
| Slider | Faixa numérica | **D** a definir | Label; valor anunciado; alternativa numérica para precisão | Valor exato ou obrigatório |
| MessageInput | Entrada de chat | **D** a definir | Label; envio por teclado; anúncio da mensagem | Formulário comum |

### 3.2 Visualização e interação

#### 3.2.1 Ações e feedback

| Componente | Finalidade | Fábrica / creator | Acessibilidade | Quando NÃO usar |
|------------|------------|-------------------|----------------|-----------------|
| Button | Ação | **E** `HasButtonCreator.createButton(label, help)` e `createIconButton(ariaLabel, help, icon)` | Texto acessível; ícone sozinho com `aria-label`; foco visível; alvo de 24px; uma ação primária por contexto | Navegação (Anchor ou RouterLink); ação destrutiva sem confirmação |
| Notification | Feedback transitório | **E** `HasMessageNotification.show*Message` e `HasNotificationCreator` agnóstica | Live region; não depender só de cor; erro com tempo suficiente; variante semântica | Erro de campo (mensagem inline no campo); conteúdo que exige ação (Dialog) |
| ProgressBar | Progresso | **D** a definir | Valor anunciado; modo indeterminado quando não mensurável | Feedback pontual (Notification) |
| Tooltip | Dica contextual | **D** a definir | Nunca conter informação essencial; não para conteúdo interativo; acessível por teclado e foco | Instrução obrigatória ou erro de validação |
| Popover | Conteúdo flutuante | **D** a definir | Foco gerenciado; abrir e fechar por teclado; Esc fecha | Navegação principal |
| ContextMenu | Ações contextuais | **D** a definir | Acesso por teclado (Shift+F10); itens nomeados | Ações primárias escondidas |

#### 3.2.2 Dados e listas

| Componente | Finalidade | Fábrica / creator | Acessibilidade | Quando NÃO usar |
|------------|------------|-------------------|----------------|-----------------|
| Grid | Lista tabular | **B** `ListView` e `CollectionPageView`; **E** `HasGridColumnCreator.addColumn(...)` | Caption ou `aria-label`; headers; ordenação anunciada; teclado; mobile com colunas priorizadas ou modo Card | Lista curta não tabular; formulário de edição (FormView ou diálogo) |
| TreeGrid | Hierarquia em tabela | **D** a definir | Expandir e colapsar anunciados; níveis | Navegação (SideNav); hierarquia de menu |
| VirtualList | Lista longa | **D** a definir | Item focado anunciado | Dados paginados do servidor (Grid com lazy data view) |
| Scroller | Área rolável | **D** a definir | Scroll por teclado; não esconder conteúdo essencial | Layout de página inteira; substituto de responsividade |
| MessageList | Log de mensagens | **D** a definir | Ordem cronológica; labels | Notificações transitórias; conteúdo crítico |
| Avatar | Identificação | **D** a definir (uso direto hoje) | Decorativo (`aria-hidden`) se o nome está ao lado; `alt` com o nome quando sozinho | Único identificador; imagem sem alt |
| Badge | Status ou contagem | **E** `HasBadgeCreator.createBadge(text, accessibleLabel, help)` | Cor + texto; `aria-label` com significado; não usar só cor | Status crítico sem explicação; contagem sem contexto |
| Card | Agrupamento | **D** `vaadin-card-flow` (dependência disponível) | Título semântico; não usar card para tudo | Formulários densos; cards aninhados |

#### 3.2.3 Navegação e organização

| Componente | Finalidade | Fábrica / creator | Acessibilidade | Quando NÃO usar |
|------------|------------|-------------------|----------------|-----------------|
| Tabs / Tab | Barra de abas sem painel | **D** `Tabs` (a definir); `Tab` via `HasTabSheetCreator.createTab` | Roles tablist/tab/tabpanel; setas/Home/End; label único; foco visível | Toolbar de formulário; comparação entre painéis |
| TabSheet | Abas com painel | **E** `HasTabSheetCreator.createTabSheet()` e `createTab(...)` | Máximo de 2 níveis de conteúdo; 5-7 abas; lazy-load; seleção preservada; scroll horizontal em menos de 640px; aninhamento substituído por Accordion | Formulário curto (menos de 10 campos, sem coleção); terceiro nível; toolbar que contém formulário |
| Accordion | Seções colapsáveis | **D** a definir | Cabeçalho botão; estado expandido anunciado | Conteúdo crítico escondido; primeiro nível de navegação (usar abas ou rota) |
| Details | Disclosure simples | **D** (uso direto atual em `ExceptionDialogViewFactory`; migrar para fábrica) | `summary` textual claro; estado anunciado | Navegação principal; conteúdo que precisa estar sempre visível |
| MenuBar | Menu horizontal | **D** a definir | Roles de menu; teclado; itens traduzidos | Ações de página (toolbar); mobile (usar SideNav) |
| SideNav / SideNavItem | Navegação lateral | **B** `AbstractMenuLayoutView` e `SecuredMenuView` | Landmark `nav`; `aria-current`; foco visível; itens traduzidos | Toolbar de ações; abas de conteúdo |
| Breadcrumbs | Hierarquia de navegação | **D** a definir | Landmark; item atual não é link; labels | Fluxo linear curto; quando o menu já mostra a hierarquia |

#### 3.2.4 Diálogos e sobreposições

| Componente | Finalidade | Fábrica / creator | Acessibilidade | Quando NÃO usar |
|------------|------------|-------------------|----------------|-----------------|
| Dialog | Modal ou conteúdo | **B** `ViewFactory.information()`, `.exception()`, `.help()` e `.frame()` | Título ou `aria-label`; foco preso; Esc fecha; botão fechar nomeado; retorno de foco | Conteúdo permanente; fluxo longo multipassos (usar rota) |
| ConfirmDialog | Confirmação | **B** `ViewFactory.confirm().show(action, title, message)` | Pergunta clara; botões nomeados (não "OK"); variante de erro para ação destrutiva | Informação simples (Notification ou InformationDialog); formulário (Dialog + FormView) |

#### 3.2.5 Autenticação

| Componente | Finalidade | Fábrica / creator | Acessibilidade | Quando NÃO usar |
|------------|------------|-------------------|----------------|-----------------|
| LoginForm | Tela de login | **B** `ia-core-security-view` | Labels automáticos; mensagem de erro; foco no erro; não customizar sem manter a semântica | Telas internas; formulário genérico |

### 3.3 Layouts

| Componente | Finalidade | Fábrica / creator | Acessibilidade | Quando NÃO usar |
|------------|------------|-------------------|----------------|-----------------|
| AppLayout | Shell da aplicação | **B** `MainLayoutView` (`createToggle`, `createNavbar`) | Landmarks header/nav/main; toggle nomeado; skip link | Aninhar AppLayout; view sem MainLayout |
| FormLayout | Formulário responsivo | **B** `FormView.createFormLayout()` e `createResponsiveSteps()` | Ordem de leitura; labels; progressão 1/2/4/6/6 colunas | Dados tabulares (Grid); layout de página |
| HorizontalLayout | Composição em linha | **B** classes base | Contêiner neutro (div): não usar para semântica de seção | Quando FlexLayout ou FormLayout expressa melhor; estilos inline |
| VerticalLayout | Composição em coluna | **B** classes base | Contêiner neutro (div) | Quando FormLayout resolve; estilos inline |
| FlexLayout | Composição flexível | **B** classes base | Contêiner neutro (div) | Estilo de layout inline; semântica de conteúdo |
| SplitLayout | Mestre-detalhe simples | **D** a definir | Divisor acessível; ordem de foco | Mobile (MasterDetailLayout); layout complexo |
| MasterDetailLayout | Mestre-detalhe responsivo | **D** a definir | Foco entre painéis; modo empilhado em mobile | Quando a lista é uma página própria com rota |

### 3.4 Conteúdo, mídia e HTML semântico

| Componente | Finalidade | Fábrica / creator | Acessibilidade | Quando NÃO usar |
|------------|------------|-------------------|----------------|-----------------|
| Div | Contêiner genérico | **N** | Sem papel semântico; não usar para conteúdo interativo | Onde há componente Vaadin; div clicável |
| Span | Texto inline | **N** | Sem papel semântico | Bloco de conteúdo |
| H1 a H6 | Títulos e hierarquia | **N** | Hierarquia sem saltos; um H1 por página | Apenas para estilo visual |
| Paragraph | Parágrafo | **N** | Texto legível | Espaçador |
| Pre | Código ou stack trace | **N** | Monoespaçado; scroll por teclado | Texto comum |
| Hr | Separador semântico | **N** | Separa seções | Espaçador visual |
| NativeLabel | Label nativo | **N** (usado por `HasTabSheetCreator`) | Associar ao controle (`for`/id) | Quando `setLabel` do campo resolve |
| Input | Input HTML | **N** (usado pelo ColorPicker) | Label; tipo apropriado | Novos campos (preferir componente Vaadin) |
| Html | HTML bruto | **N** (`HelpDialog`) | Sanitizar; semântica correta | Conteúdo interativo ou não confiável |
| Icon / VaadinIcon | Ícones | **N** `VaadinIcon.X.create()` | `aria-hidden` se decorativo; ação com ícone vira Button com `aria-label` | Ícone sem texto como única navegação |
| Image | Imagem | **N** `Image` | `alt` obrigatório (vazio se decorativa) | Ícone (Icon) |
| IFrame | Conteúdo embutido | **N** HTML IFrame ou `FrameDialogViewFactory` | `title` obrigatório | Substituir rota ou navegação |
| Anchor | Link externo ou download | **N** `Anchor` | Texto do link descritivo | Ação que não navega (Button) |
| RouterLink | Link de rota interna | **N** `RouterLink` | Texto descritivo; rota traduzida | Ação sem navegação |
| Markdown | Renderizar Markdown | **D** a definir | Sanitizar; headings semânticos | HTML arbitrário (Html) |

## 4. Componentes Pro e alternativas gratuitas

O tier Pro é proibido (VIW_015, R-02). Para cada componente Pro, a coluna
"Alternativa aprovada" indica o caminho gratuito permitido no ia-core.

| Componente Pro | Tier | O que oferece | Alternativa gratuita aprovada no ia-core | Observação |
|----------------|------|---------------|------------------------------------------|------------|
| Charts | UI | Gráficos interativos | Relatório Jasper via `ReportUtils` (estático) | Gráfico em tela não tem add-on aprovado; exige entrada no catálogo e aprovação (R-03) |
| CRUD | UI | Tela CRUD pronta | `PageView` + `FormView` + `ListView` (+ `CollectionPageView`) | ADR-101 e ADR-099 |
| Grid Pro | UI | Edição inline e filtros avançados | `Grid` com edição via diálogo `FormEditorView` | A edição acontece no formulário, não na célula |
| Dashboard | UI | Painéis configuráveis | `FlexLayout` ou CSS Grid com `Card` | Layout responsivo por CSS |
| Map | UI | Mapa interativo | Imagem estática; add-on gratuito (ex.: Leaflet) exige aprovação | Nenhum add-on de mapa aprovado hoje |
| Rich Text Editor | UI | Editor rico | `RichTextArea` (ia-core) e `ckeditor-vaadin` | Já disponível no módulo |
| Spreadsheet | UI | Planilha interativa | Leitura/geração de arquivo (Apache POI na camada report) + `Upload` + download; prévia em `Grid` | Não editar planilha em tela |
| Board | UI | Kanban | `SplitLayout` ou `FlexLayout` + `Card` | Composição gratuita |
| PDF Viewer | UI | Visualizador de PDF | `FrameDialogViewFactory` (iframe/embedded) | `ViewFactory.frame()` |
| TestBench | Testes | E2E com navegador real e licença comercial | Browserless Testing e Playwright for Java (E2E) | Removido em T-044; sem licença válida (OQ-VIEW-002, D-11) |

## 5. Tabela de decisão

| Situação | Use | Fábrica |
|----------|-----|---------|
| Texto curto, busca ou filtro | TextField | `createTextField` |
| Texto longo | TextArea | `createTextArea` |
| Texto rico | RichTextArea | `createRichTextArea` |
| Senha | PasswordField | `createPasswordField` |
| E-mail | EmailField | A definir |
| Inteiro | IntegerField | `createIntegerField` |
| Decimal | NumberField | `createNumberField` |
| Dinheiro | TextField monetário | `createValorMonetarioTextField` |
| Enum, escolha única | ComboBox | `createEnumComboBox` |
| Enum, múltipla escolha | CheckboxGroup | `createEnumCheckBox` |
| Sim/Não | Checkbox | `createCheckBoxField` |
| Data | DatePicker | `createDatePicker` |
| Data e hora | DateTimePicker | `createDateTimePickerField` |
| Hora | TimePicker | `createTimeField` |
| Cor | ColorPicker (ia-core) | `createColorPicker` |
| Arquivo | Upload | `createUploadField` |
| Seleção com busca | ComboBox | `createComboBox` com DataProvider |
| Seleção simples fixa | Select | A definir (hoje ComboBox) |
| Múltipla escolha | MultiSelectComboBox ou CheckboxGroup | A definir |
| Escolha exclusiva pequena | RadioButtonGroup | A definir |
| Faixa numérica | Slider | A definir |
| Ação | Button | `HasButtonCreator.createButton` |
| Ação destrutiva | Button + ConfirmDialog | `ViewFactory.confirm()` |
| Navegação interna | RouterLink | Nativo |
| Link externo ou download | Anchor | Nativo |
| Feedback rápido | Notification | `HasNotificationCreator` |
| Erro de campo | Mensagem do próprio campo (Binder) | `FormView` |
| Erro de aplicação | ExceptionDialog | `ViewFactory.exception()` |
| Confirmação | ConfirmDialog | `ViewFactory.confirm()` |
| Informação | InformationDialog | `ViewFactory.information()` |
| Ajuda | HelpDialog | `ViewFactory.help()` |
| Conteúdo embutido ou PDF | FrameDialog | `ViewFactory.frame()` |
| Lista tabular | Grid | `ListView` ou `CollectionPageView` |
| Lista hierárquica | TreeGrid | A definir |
| Coleção dentro de formulário | CollectionPageView | ADR-099 |
| CRUD completo | PageView | ADR-101 |
| Formulário | FormView + FormLayout | `createFormLayout` |
| Agrupamento em abas | TabSheet | `HasTabSheetCreator` (máximo de 2 níveis) |
| Toolbar de ações | TabSheet com variante de toolbar ou grupo de Button | A definir |
| Seção colapsável | Details ou Accordion | A definir |
| Menu lateral | SideNav | `MainLayoutView` |
| Shell da aplicação | AppLayout | `MainLayoutView` |
| Mestre-detalhe | MasterDetailLayout ou SplitLayout | A definir |
| Login | LoginForm | `ia-core-security-view` |
| Status ou contagem | Badge | `HasBadgeCreator.createBadge` |
| Identificação | Avatar | A definir |
| Ícone | Icon | `VaadinIcon` |
| Imagem | Image | Nativo |
| Título ou seção | H1-H6 e Paragraph | Nativo |
| Gráfico | Relatório Jasper | `ReportUtils` |
| Planilha | Upload + arquivo gerado na camada report | A definir |
| Mapa | Imagem estática ou add-on aprovado | A definir |
| Dashboard | FlexLayout + Card | A definir |
| Kanban | SplitLayout ou FlexLayout + Card | A definir |

## 6. Regras gerais

- **R-01 Catálogo fechado.** Toda view usa apenas componentes com entrada neste
  catálogo. Componente fora do catálogo é drift e deve falhar a verificação
  (VIW_015, VIW_023).
- **R-02 Pro proibido.** Nenhum módulo view declara dependência de componente
  Pro (Charts, CRUD, Grid Pro, Dashboard, Map, Rich Text Editor, Spreadsheet,
  Board, PDF Viewer) nem TestBench como dependência obrigatória. A verificação
  de dependências falha com a mensagem deste catálogo. Exceção de teste só com
  aprovação explícita documentada (D-11).
- **R-03 Componente novo exige entrada no catálogo.** Adicionar um componente
  significa: entrada neste documento com finalidade, fábrica, acessibilidade e
  quando não usar; creator/fábrica; teste de defaults; e atualização da design
  spec legível por máquina (T-025). Add-on gratuito novo exige licença
  compatível, aprovação do usuário e registro na seção 4.
- **R-04 Preferir o nativo.** Preferir o componente Vaadin com suporte nativo de
  responsividade e acessibilidade; não criar wrapper próprio se o componente
  resolve; não usar HTML para interação que já tem componente.
- **R-05 Fábricas obrigatórias.** Views concretas não fazem `new` de componente
  Vaadin; usam `Has*Creator` ou fábrica (D-04, VIW_016). Enquanto o creator não
  existe, a instância fica na view com dívida registrada e migração na T-023.
- **R-06 i18n.** Label, help, placeholder, mensagens e itens de menu vêm do
  Translator (ADR-003, VIW_004).
- **R-07 Variantes agnósticas.** A intenção semântica (erro, sucesso, aviso,
  primária, contraste) passa por `ViewVariant`/`HasViewVariants`; nenhum
  `LUMO_*` em classe compartilhada (VIW_017).
- **R-08 Acessibilidade.** Label em todo campo; help; erro anunciado; foco
  visível; teclado completo; alvo de 24x24 px; contraste AA; ícone decorativo
  `aria-hidden`; imagem com alt; iframe com title (ADR-057, VIW_002).
- **R-09 CSS-first.** Sem `getStyle().set`; estilos em classes do tema
  (ADR-056, VIW_018).
- **R-10 Responsividade.** Larguras fluidas; uma coluna abaixo de 640px; matriz
  de viewports; Grid com colunas priorizadas ou modo Card (D-17, VIW_021).
- **R-11 Abas.** Máximo de 2 níveis de conteúdo; um eixo por nível; 5-7 abas;
  toolbar visualmente distinta e sem formulário (VIW_020).
- **R-12 Tema.** Lumo é o default; MD3 é tema suportado (OQ-VIEW-004, D-12);
  variantes agnósticas (D-05). Aura segue em avaliação (OQ-VIEW-001).
- **R-13 Testes.** Browserless Testing; axe-core no gate; cada componente novo
  com teste de defaults e de acessibilidade quando interativo.
- **R-14 Exceção documentada.** Qualquer exceção (componente sem fábrica,
  add-on gratuito, dependência de teste) é registrada neste documento com
  justificativa, responsável e data. Exceção não documentada é violação.

## 7. Cobertura do código atual

### 7.1 Método

Inventário de 2026-12-23 sobre Vaadin 25.4.0:

```bash
grep -rh --include='*.java' -E '^\s*import com\.vaadin\.flow\.component\.' \
  ia-core-view/src ia-core-security-view/src ia-core-llm-view/src \
  ia-core-communication-view/src ia-core-quartz-view/src ia-core-flyway-view/src \
  | sed -E 's/^\s*import (static )?//; s/;$//' | sort -u
```

Resultado: 102 linhas de import únicas, todas mapeadas abaixo. Nenhum import de
componente Pro foi encontrado nos módulos view.

### 7.2 Mapeamento import → entrada do catálogo

| Tipo importado do Vaadin | Entrada no catálogo |
|--------------------------|---------------------|
| `AppLayout`, `DrawerToggle` | AppLayout (3.3) |
| `Avatar`, `AvatarVariant` | Avatar (3.2.2) |
| `Badge` | Badge (3.2.2) |
| `Button`, `ButtonVariant` | Button (3.2.1) |
| `Checkbox` | Checkbox (3.1) |
| `CheckboxGroup`, `CheckboxGroupVariant` | CheckboxGroup (3.1) |
| `ComboBox` | ComboBox (3.1) |
| `ConfirmDialog` | ConfirmDialog (3.2.4) |
| `CustomField` | CustomField (3.1), incluindo `ColorPicker` do ia-core |
| `DatePicker`, `DatePicker.DatePickerI18n` | DatePicker (3.1) |
| `DateTimePicker` | DateTimePicker (3.1) |
| `Details` | Details (3.2.3) |
| `Dialog`, `DialogVariant` | Dialog (3.2.4) |
| `FormLayout`, `FormLayout.ResponsiveStep` | FormLayout (3.3) |
| `Grid`, `Grid.Column`, `GridSortOrder`, `GridVariant`, `GridDataView`, `GridLazyDataView`, `GridListDataView`, `ItemClickEvent` | Grid (3.2.2) |
| `Html` | Html (3.4) |
| `Div`, `H1`, `H2`, `H3`, `H4`, `Hr`, `IFrame`, `Image`, `Input`, `NativeLabel`, `Paragraph`, `Pre`, `Span` | Elementos HTML (3.4) |
| `Icon`, `VaadinIcon` | Icon / VaadinIcon (3.4) |
| `LoginForm`, `LoginI18n` e classes aninhadas, `AbstractLogin` | LoginForm (3.2.5) |
| `Notification`, `Notification.Position`, `NotificationVariant` | Notification (3.2.1) |
| `FlexLayout`, `FlexLayout.FlexWrap`, `FlexComponent`, `FlexComponent.Alignment`, `FlexComponent.JustifyContentMode`, `HorizontalLayout`, `VerticalLayout`, `ThemableLayout` | FlexLayout, HorizontalLayout e VerticalLayout (3.3) |
| `SideNav`, `SideNavItem` | SideNav (3.2.3) |
| `Tab`, `TabSheet` | Tabs/TabSheet (3.2.3) |
| `PasswordField`, `TextArea`, `TextField` | Campos de texto (3.1) |
| `TimePicker` | TimePicker (3.1) |
| `Upload`, `UploadI18N` e classes aninhadas, `Receiver` | Upload (3.1) |
| `UI`, `Page`, `Unit`, `Tag`, `JsModule`, `NpmPackage`, `Component`, `ComponentEventListener`, `ComponentUtil`, `ClickEvent`, `KeyDownEvent`, `ItemLabelGenerator`, `Focusable`, `HasAllowedCharPattern`, `HasComponents`, `HasElement`, `HasHelper`, `HasLabel`, `HasPlaceholder`, `HasSize`, `HasStyle`, `HasTheme`, `HasValue` | Tipo base, mixin, evento, anotação ou enum: não é componente visual (7.3) |

### 7.3 Tipos que não são componentes

Interfaces (`Has*`, `Focusable`), eventos (`ClickEvent`, `KeyDownEvent`,
`ItemClickEvent`), variantes (`*Variant`), enums de configuração
(`Notification.Position`, `GridSortOrder`, `Unit`), anotações (`Tag`,
`JsModule`, `NpmPackage`), mixins (`ThemableLayout`,
`HasAllowedCharPattern`), tipos de dados (`GridDataView`,
`GridLazyDataView`, `GridListDataView`, `UploadI18N`, `LoginI18n`) e classes
infraestruturais (`Component`, `ComponentUtil`, `ComponentEventListener`, `UI`,
`Page`, `Receiver`) não são componentes visuais e não exigem entrada própria.
Eles pertencem ao componente pai listado em 7.2 e o linter de drift deve
resolvê-los para essa entrada.

### 7.4 Componentes aprovados e ainda sem uso no código

`Select`, `MultiSelectComboBox`, `RadioButtonGroup`, `ListBox`, `Slider`,
`EmailField`, `NumberField`, `IntegerField`, `MessageInput`, `MessageList`,
`Markdown`, `TreeGrid`, `VirtualList`, `Scroller`, `Card`, `ProgressBar`,
`Tooltip`, `Popover`, `ContextMenu`, `MenuBar`, `Breadcrumbs`, `Accordion`,
`SplitLayout`, `MasterDetailLayout`, `Anchor`, `RouterLink`, `Tabs`.

Esses componentes são permitidos, mas qualquer uso novo passa pelas regras
R-03 e R-05 (fábrica ou dívida registrada).

## 8. Manutenção

- O catálogo é atualizado junto com a design spec legível por máquina (T-025) e
  verificado pelo relatório de drift (T-045).
- A cada atualização do Vaadin, revisar componentes removidos, renomeados ou
  promovidos de Pro para gratuito (e vice-versa).
- Mudanças neste documento são governadas por VIW_015 e cobertas por
  TC-CDU085-017.
- Link para a revisão de literatura da change:
  [literature-review.md](../../openspec/changes/ia-core-view-ui-standardization/literature-review.md).

## Referências

- [UC-085 - Melhorias Visuais](../use_cases/UC-085-melhorias-visuais.md)
- [RN-VIEW-001 - Melhorias Visuais](../business-rules/RN-VIEW-001-MelhoriasVisuais.md)
- [TC-CDU085 - Melhorias Visuais](../test_cases/TC-CDU085-melhorias-visuais.md)
- [ADR-056 - Customização de componentes Vaadin com CSS](../architecture/decisions/ADR-056-adr-056-padro-de-customizao-de-componentes-vaadin-com-css.md)
- [ADR-057 - WCAG 2.2](../architecture/decisions/ADR-057-adr-057-implementar-wcag-22-para-acessibilidade-em-aplicaes-vaadin.md)
- [ADR-100 - Padronização de componentes de view](../architecture/decisions/ADR-100-adr-100-padro-de-padronizao-de-componentes-de-view.md)
- [ADR-101 - Construção de views CRUD](../architecture/decisions/ADR-101-adr-101-padro-de-construo-de-views-crud-client-manager-config-viewmodel-view.md)
- [Referência de componentes gratuitos do Vaadin](../../openspec/changes/ia-core-view-ui-standardization/references/vaadin-free-components.md)
- [Documentação oficial do Vaadin](https://vaadin.com/docs/latest/components)
- [WCAG 2.2](https://www.w3.org/TR/WCAG22/)
