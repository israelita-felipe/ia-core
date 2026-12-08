# Análise: ia-core-view (componentes base Vaadin)

## Inventário
- PageView (841 linhas): orquestra toolbar(TabSheet), filtros, ListView, editor em dialog; usa PageLayout auxiliar
- FormView (247 linhas): estende CustomField<T>, usa FormLayout com ResponsiveSteps configuráveis, Binder
- ListView (94 linhas): estende Grid<T>, configuração de colunas, variantes
- Dialogs: DialogHeaderBar, factories (Confirm, Exception, Information, Frame)
- Cards: no ia-core-view base não há Card genérico; no Biblia existem CardViews (estendem FormLayout) - oportunidade de padronizar
- Layouts: Vertical/Horizontal/Flex, PageLayout em factory

## Observações / Oportunidades

### Composição
- PageView faz muito (toolbar, ações, filtros, editor). PageLayout já extraído mas não amplamente usado. Avaliar composição vs herança.
- FormView estende CustomField<T> - flexível, mas API mista. Verificar uso de Composite vs CustomField.
- Há muitas interfaces em properties/ (Has*). Bom para composição.

### Estilos
- Uso pontual de addClassName e estilos inline via getStyle().set. Pouco uso de tema/CSS classes. Melhor centralizar em temas Lumo/MD3.
- ExceptionDialogViewFactory usa classes CSS (error-dialog-content, error-details-content) - já há abordagem por classes.

### Diálogos
- DialogHeaderBar adiciona header customizado (maximizar/restaurar/fechar) - interessante para Vaadin 25.
- ExceptionDialogViewFactory já bem estruturado (código, mensagem, detalhes, correlationId) - alinha com propagação REST->View feita.
- ConfirmDialogViewFactory usa ConfirmDialog nativo - coerente.

### Grid/List
- ListView básico (configura colunas, variantes). Pode melhorar: empty state, seleção, paginação/lazy loading, acessibilidade.
- PageView gerencia data provider via DataProviderFactory.

### Acessibilidade
- Poucos indicadores explícitos de ARIA. Foco em navegação por teclado pode ser aprimorado.
- DialogHeaderBar tem botões com ícones - verificar rótulos/aria.
- Ajuda via HasHelp/HelpOnlineComponent presente.

## Propostas concretas
1. **Padronizar Card base** (opcional) - criar Card base no ia-core-view (Composite) com header/body/footer/actions, alinhado ao uso no Biblia (EventoCardView/LivroCardView estendem FormLayout com estilos inline). Reduz duplicação.
2. **Guias de composição** - documentar quando usar Composite vs herança vs CustomField. Adicionar exemplos.
3. **Dialog guidelines** - padronizar uso de DialogHeaderBar vs header nativo, callbacks, fechamento.
4. **Grid/ListView** - adicionar hooks para empty state, configurar acessibilidade, considerar GridVariant padronizados.
5. **FormView** - revisar uso de CustomField vs Composite; manter compatibilidade. Melhorar documentação de ResponsiveSteps.
6. **Temas/estilos** - preferir addClassName + CSS, reduzir getStyle().set, documentar variáveis Lumo.
7. **Acessibilidade checklist** - criar checklist e aplicar em componentes base.

## Notas
- Vaadin 25.3.4 no projeto. Focar em padrões compatíveis.
- Não quebrar APIs públicas.
- Biblia herda melhorias.

## Análise de Padrões de Projeto e Clean Code

### Padrões Identificados
| Padrão | Local | Avaliação | Observações |
|---|---|---|---|
| MVVM | PageView/FormView/ListView + ViewModels | Bom | Separação clara UI/lógica |
| Factory | PageLayout, Dialog Factories, DataProviderFactory | Bom | Encapsula criação complexa |
| Template Method | PageView (create*/can*/refresh*), FormView | Bom | Extensibilidade sem quebrar fluxo |
| Strategy | PageAction/EditorAction (enableFunction/action) | Bom | Comportamentos parametrizáveis |
| Singleton | Factories de diálogo | Aceitável | Poderia migrar para DI, mas funciona |
| Composite | Pouco usado | Oportunidade | DialogHeaderBar é bom exemplo; Cards precisam padronizar |

### SOLID
| Princípio | Status | Detalhes |
|---|---|---|
| SRP | Parcial | PageView tem 841 linhas (toolbar, filtros, editor, ações). PageLayout iniciou separação. |
| OCP | Bom | Extensível via hooks e actions |
| LSP | Bom | Interfaces bem definidas |
| ISP | Excelente | Muitas interfaces pequenas em properties/ |
| DIP | Bom | Depende de interfaces IViewModel/IListViewModel |

### Clean Code
- **Tamanho**: PageView extenso (candidato a extrair ToolbarManager/ActionManager)
- **Estilos**: 28 ocorrências de getStyle().set() - migrar gradualmente para addClassName() + CSS
- **Duplicação**: Cards no Biblia repetem estilos inline - padronizar com Card base
- **Nomenclatura**: Clara e consistente
- **Tratamento de erros**: ExceptionDialogViewFactory bem estruturado com correlation-id

### Recomendações
1. Continuar extração SRP em PageView (incremental, sem breaking change)
2. Criar Card base (Composite) no ia-core-view
3. Migrar estilos inline para classes CSS + variáveis Lumo
4. Documentar diretrizes de composição
5. Fortalecer hooks para empty state em ListView
