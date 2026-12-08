# Design: Melhorias nos componentes visuais Vaadin

## Pesquisa base
- Vaadin Docs: Components, Compose UIs, Build Custom Components, Layouts, Dialogs/Drawers, Grid
- Vaadin Blog: What's new in Vaadin 25, UI components updates
- Padrões MVVM existentes no ia-core-view

## Diretrizes

### Composição
- **Composite** para componentes reutilizáveis que devem encapsular API
- **Classes simples** para componentes one-off
- **Comunicação**: setters (down), events/callbacks (up), signals quando estado compartilhado
- **Negócio fora de componentes UI**

### Diálogos
- Usar Dialog com header/footer/content
- Callbacks/consumers para ações
- Não bloquear fluxo (event-driven)
- Reutilizar formulários

### FormLayout
- Responsivo, considerar auto-responsive
- Labels consistentes
- Binding com Binder

### Grid
- Empty state
- Seleção
- Lazy loading quando apropriado
- Acessibilidade

### Acessibilidade
- Navegação por teclado
- Foco gerenciado
- ARIA quando necessário
- Seguir diretrizes Vaadin accessibility

## Escopo
Apenas ia-core-view (base). Biblia herda melhorias.

## Análise detalhada (descobertas)

### Componentes base existentes
- **PageView**: Orquestra toolbar (TabSheet), filtros, ListView, editor em dialog. Usa PageLayout em factory mas PageView ainda centraliza muito. Boa separação via interfaces.
- **FormView**: Estende CustomField<T>, usa FormLayout com ResponsiveSteps configuráveis (xsm=1, sm/md/lg/xlg=6). Binder integrado. Bom para reutilização em dialogs.
- **ListView**: Estende Grid<T>, configura colunas (auto-width/resizable), multi-sort, LUMO_WRAP_CELL_CONTENT. Simples e eficaz.
- **Dialogs**: DialogHeaderBar customizado (maximizar/restaurar/fechar), factories padronizadas. ExceptionDialogViewFactory bem estruturado com correlation-id.
- **Cards**: Ausentes no ia-core-view base; no Biblia (EventoCardView/LivroCardView) estendem FormLayout com estilos inline (border/padding/margin/border-radius). Oportunidade de padronizar.

### Oportunidades

#### Composição
- Avaliar quando usar Composite vs herança. PageView tem muitas responsabilidades - PageLayout já iniciou separação.
- Documentar fronteiras: comunicação via setters/events/callbacks, evitar acoplamento direto.

#### Estilos e temas
- Pouco uso de addClassName (apenas DialogHeaderBar, ExceptionDialog). Maioria usa getStyle().set inline.
- Preferir classes CSS + variáveis Lumo (--lumo-*) ao invés de estilos hardcoded.
- Centralizar estilos comuns.

#### Grid/ListView
- Adicionar hooks para empty state (texto/ação customizáveis)
- Considerar variantes padronizadas e acessibilidade
- Documentar lazy loading

#### FormView
- Manter CustomField<T> (compatível com uso atual). Documentar bem.
- ResponsiveSteps já configuráveis - bom.

#### Acessibilidade
- Verificar rótulos em botões com ícones
- Garantir navegação por teclado em diálogos customizados
- Adicionar checklist WCAG 2.1 AA

## Propostas incrementais (sem breaking change)

1. **Documentação**: Expandir design/spec com diretrizes práticas
2. **Card base opcional**: Criar com.vaadin.flow.component.orderedlayout ou Composite com header/body/footer/actions no ia-core-view (opcional, não obrigatório)
3. **ListView enhancements**: Adicionar métodos protected para empty state
4. **Guias**: Criar exemplos de uso
5. **Estilos**: Sugerir migração gradual para classes CSS

## Padrões de Projeto e Clean Code

### Padrões aplicados
- **MVVM**: Separação entre View (PageView/FormView/ListView) e ViewModel. Mantido.
- **Factory**: Dialog factories, PageLayout, DataProviderFactory - bem utilizados.
- **Template Method**: Hooks protegidos em PageView/FormView permitem customização.
- **Strategy**: PageAction/EditorAction com funções configuráveis.
- **Composite**: Pouco utilizado - oportunidade para Cards e componentes reutilizáveis.

### SOLID
- **SRP**: PageView concentra múltiplas responsabilidades. Iniciar refatoração incremental extraindo gerenciadores (ToolbarManager, ActionManager) mantendo API pública.
- **OCP**: Bom - extensível via herança/hooks.
- **LSP**: Interfaces consistentes.
- **ISP**: Excelente uso de interfaces pequenas em `properties/`.
- **DIP**: Depende de abstrações (IViewModel).

### Clean Code Guidelines
- **Tamanho de classes**: Reduzir PageView gradualmente (<400 linhas ideal), sem quebra.
- **Estilos**: Preferir `addClassName()` + CSS com variáveis `--lumo-*`. Migrar `getStyle().set()` incrementalmente.
- **Duplicação**: Eliminar duplicação de Cards criando base reutilizável.
- **Métodos**: Manter curtos e com responsabilidade única.
- **Testabilidade**: Facilitar testes com melhor separação.
