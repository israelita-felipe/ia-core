# RN - Refatoração de Componentes Vaadin View (RVW)

## Visão Geral

Este documento define as regras de negócio (RNs) para a refatoração dos componentes Vaadin do módulo `biblia-view` aplicando o padrão MVVM conforme ADR-008. As regras garantem separação de responsabilidades, testabilidade, reutilização e compatibilidade.

**Prefixo das Regras**: `RVW` (Refatoração View)

**Referência CDU**: CDU100-RefatorarComponentesVaadinMVVM

**Módulo**: biblia-view

**Services Relacionados**: Todos os ViewModels e Views do biblia-view

## Regras de Negócio

### RVW_001 - ViewModel Deve Usar @Scope("prototype")

**Nome**: ViewModel Prototype Scope

**Descrição**: Todo ViewModel (PageViewModel, FormViewModel, SubFormViewModel) DEVE ser anotado com `@Scope("prototype")` e `@Component` para garantir nova instância por componente UI, evitando vazamento de estado entre instâncias simultâneas.

**Critérios**:
- ViewModel anotado com `@Scope("prototype")` e `@Component`
- ViewModelConfig correspondente injeta ViewModel via scoped proxy
- Múltiplas Views da mesma entidade abertas simultaneamente têm estado isolado
- Spring cria scoped proxy automaticamente para injeção em Config singleton

**Severidade**: ERRO

**Referência CDU**: CDU100-RVW_001

**Padrão de Implementação**:
```java
@Scope("prototype")
@Component
public class PessoaPageViewModel extends ObservablePageViewModel<PessoaDTO> {
    // ...
}

@Component
public class PessoaPageViewModelConfig extends PageViewModelConfig<PessoaDTO> {
    @Override
    public PessoaPageViewModel createViewModel() {
        return new PessoaPageViewModel(this); // Spring injeta proxy prototype
    }
}
```

### RVW_002 - ViewModel Deve Ter ViewModelConfig Correspondente

**Nome**: ViewModelConfig Obrigatório

**Descrição**: Todo ViewModel DEVE ter uma classe ViewModelConfig correspondente (PageViewModelConfig, FormViewModelConfig, SubFormViewModelConfig) anotada com `@Component` que centraliza injeção de dependências e expõe método `createViewModel()`.

**Critérios**:
- Config estende base config apropriada (PageViewModelConfig, FormViewModelConfig)
- Config anotado com `@Component` (singleton)
- Config injeta todas dependências: Clients, Services, Factories, SubViewModelConfigs
- Método `createViewModel()` retorna nova instância do ViewModel
- ViewModel recebe Config no construtor

**Severidade**: ERRO

**Referência CDU**: CDU100-RVW_002

**Padrão de Implementação**:
```java
@Component
public class PessoaFormViewModelConfig extends FormViewModelConfig<PessoaDTO> {
    private final ContatoPageViewModelConfig contatoConfig;
    private final EnderecoPessoaPageViewModelConfig enderecoConfig;
    
    @Autowired
    public PessoaFormViewModelConfig(
            ContatoPageViewModelConfig contatoConfig,
            EnderecoPessoaPageViewModelConfig enderecoConfig,
            // ... outras dependências
    ) {
        super(/* service, client, security */);
        this.contatoConfig = contatoConfig;
        this.enderecoConfig = enderecoConfig;
    }
    
    @Override
    public PessoaFormViewModel createViewModel() {
        return new PessoaFormViewModel(this);
    }
    
    public ContatoPageViewModelConfig getContatoConfig() { return contatoConfig; }
    public EnderecoPessoaPageViewModelConfig getEnderecoConfig() { return enderecoConfig; }
}
```

### RVW_003 - ViewModel Não Deve Conter Lógica de Negócios

**Nome**: Separação Lógica Negócios ViewModel

**Descrição**: ViewModels DEVEM conter exclusivamente lógica de apresentação (formatação, validação UI, estado UI, navegação). Lógica de negócios (cálculos, relatórios, persistência, builders de DTO complexos) DEVE residir em Services, Factories ou Builders injetados via Config.

**Critérios**:
- Nenhum `new RelatorioClass()` ou `new ReportClass()` no ViewModel
- Nenhum builder de DTO de requisição complexo no ViewModel (ex: `GeracaoEscalaRequestDTO.builder()`)
- Geração de relatórios delegada para ReportFactory injetada
- Operações de negócio delegadas para Services injetados

**Severidade**: ERRO

**Referência CDU**: CDU100-RVW_003

**Padrão de Implementação**:
```java
// ❌ INCORRETO - Lógica de negócios no ViewModel
public class EventoPageViewModel {
    public EventoReport createReport(EventoDTO evento) {
        return new EventoReport(evento); // Lógica de relatório aqui
    }
}

// ✅ CORRETO - Delegação para Factory
public class EventoPageViewModel extends ObservablePageViewModel<EventoDTO> {
    private final EventoReportFactory reportFactory;
    
    public EventoPageViewModel(EventoPageViewModelConfig config) {
        super(config);
        this.reportFactory = config.getReportFactory();
    }
    
    public EventoReport createReport(EventoDTO evento) {
        return reportFactory.createReport(evento); // Delegado
    }
}
```

### RVW_004 - View Não Deve Criar PageActions Diretamente

**Nome**: Actions Via ViewModel Observable

**Descrição**: Views (PageView, FormView) NÃO DEVEM criar PageActions (new, edit, delete, custom) diretamente no código. Actions DEVEM ser definidas no ViewModel e expostas via `ObservableList<PageAction<T>> actionsProperty` e `customActionsProperty`. View consome via listeners.

**Critérios**:
- PageViewModel inicializa actionsProperty com actions padrão (new, edit, delete, view, print)
- PageViewModel inicializa customActionsProperty com actions customizadas
- View registra listener em actionsProperty/customActionsProperty no construtor
- View atualiza toolbar/botões quando observable notifica mudança
- enableFunction das actions avaliada pelo ViewModel baseada em estado (seleção, readOnly)

**Severidade**: ERRO

**Referência CDU**: CDU100-RVW_004

**Padrão de Implementação**:
```java
// No ObservablePageViewModel
public ObservableList<PageAction<T>> getActionsProperty() { return actionsProperty; }
public ObservableList<PageAction<T>> getCustomActionsProperty() { return customActionsProperty; }

// Na View (construtor)
viewModel.getActionsProperty().addListener((list, change) -> refreshToolBar());
viewModel.getCustomActionsProperty().addListener((list, change) -> refreshCustomActions());
```

### RVW_005 - FormView Deve Usar FieldBuilder Para Criação de Campos

**Nome**: FieldBuilder Obrigatório

**Descrição**: FormViews complexos DEVEM delegar criação de campos para classes FieldBuilder dedicadas (ex: PessoaFieldBuilder, EventoFieldBuilder). Métodos `create*Field()` individuais NÃO DEVEM permanecer no FormView. FormView.createLayout() deve chamar `fieldBuilder.buildAllFields(viewModel, layout)`.

**Critérios**:
- FieldBuilder componente `@Component` injetado no FormView ou instanciado
- Métodos create*Field movidos de FormView para FieldBuilder
- FieldBuilder usa Translator para labels/help, CAMPOS constants para binding
- FormView.createLayout() reduzido a ~30 linhas chamando builders

**Severidade**: ERRO

**Referência CDU**: CDU100-RVW_005

**Padrão de Implementação**:
```java
@Component
public class PessoaFieldBuilder {
    public void buildInformacoesGerais(PessoaFormViewModel vm, FormLayout layout) {
        bind(vm, layout, PessoaDTO.CAMPOS.NOME, createNomeField(vm));
        bind(vm, layout, PessoaDTO.CAMPOS.DOCUMENTO, createDocumentoField(vm));
        // ...
    }
    
    private TextField createNomeField(PessoaFormViewModel vm) {
        return createTextField(vm, PessoaDTO.CAMPOS.NOME, PessoaTranslator.NOME);
    }
}

// No PessoaFormView
@Override
public void createLayout() {
    super.createLayout();
    createMainTabSheet();
    pessoaFieldBuilder.buildInformacoesGerais(getViewModel(), informacoesGerais);
    pessoaFieldBuilder.buildContatosSubForm(getViewModel(), tabSheet);
    pessoaFieldBuilder.buildEnderecosSubForm(getViewModel(), tabSheet);
}
```

### RVW_006 - FormView Complexo Deve Compor SubFormViews

**Nome**: Composição SubFormView

**Descrição**: FormViews com múltiplas seções lógicas (ex: abas de Contatos, Endereços, Materiais, Integrantes) DEVEM compor SubFormViews dedicados (ContatoSubFormView, EnderecoSubFormView, etc.) cada um com seu SubFormViewModel, em vez de gerenciar coleções diretamente no FormView principal.

**Critérios**:
- SubFormViewModel estende SubFormViewModel<T> gerenciando sua coleção
- SubFormView estende SubFormView<T> renderizando lista + CRUD inline
- FormView principal instancia SubFormViews via SubFormFactory
- SubFormViewModel notifica pai via callback `onCollectionChange()` quando coleção muda
- Pai propaga readOnly para filhos via override de `setReadOnly()`

**Severidade**: AVISO (para FormViews com >2 seções; ERRO para >3)

**Referência CDU**: CDU100-RVW_006

**Padrão de Implementação**:
```java
// SubFormViewModel
public class ContatoSubFormViewModel extends SubFormViewModel<ContatoDTO> {
    private final Consumer<Collection<ContatoDTO>> onChange;
    
    public ContatoSubFormViewModel(SubFormViewModelConfig<ContatoDTO> config, 
                                   Consumer<Collection<ContatoDTO>> onChange) {
        super(config);
        this.onChange = onChange;
    }
    
    @Override
    protected void onCollectionModified() {
        onChange.accept(getCollection());
    }
}

// FormView principal
pessoaFieldBuilder.buildContatosSubForm(getViewModel(), tabSheet);
// Internamente:
ContatoSubFormView subForm = subFormFactory.createContatoSubForm(
    viewModel.getContatoSubFormViewModel());
```

### RVW_007 - Comunicação View-ViewModel Deve Usar Observables

**Nome**: Binding Reativo Observables

**Descrição**: Comunicação entre View e ViewModel DEVE usar observables (PropertyChangeSupport, ObservableValue, ObservableList) para binding reativo. Views registram listeners no construtor, removem no detach(). ViewModel notifica mudanças via `firePropertyChange()` ou `observable.setValue()`.

**Critérios**:
- ViewModel expõe: selectedItemProperty, readOnlyProperty, loadingProperty, validationErrorsProperty, actionsProperty, itemsProperty
- View registra PropertyChangeListener/ValueChangeListener no construtor
- View remove listeners no `detach()` (Vaadin)
- Mudanças de modelo, seleção, readOnly, loading, erros propagam automaticamente para UI

**Severidade**: ERRO

**Referência CDU**: CDU100-RVW_007

**Padrão de Implementação**:
```java
// Base ObservableViewModel
public abstract class ObservableViewModel<T> {
    protected final PropertyChangeSupport pcs = new PropertyChangeSupport(this);
    protected final ObservableValue<T> selectedItemProperty = new ObservableValue<>();
    protected final ObservableValue<Boolean> readOnlyProperty = new ObservableValue<>(false);
    protected final ObservableValue<Boolean> loadingProperty = new ObservableValue<>(false);
    protected final ObservableList<ValidationError> validationErrorsProperty = new ObservableArrayList<>();
    
    public void setSelectedItem(T item) {
        T old = selectedItemProperty.getValue();
        selectedItemProperty.setValue(item);
        pcs.firePropertyChange("selectedItem", old, item);
    }
    
    public ObservableValue<T> selectedItemProperty() { return selectedItemProperty; }
    // ... getters para outros observables
}

// Na View
public class PessoaPageView extends ObservablePageView<PessoaDTO> {
    public PessoaPageView(ObservablePageViewModel<PessoaDTO> vm) {
        super(vm);
        vm.selectedItemProperty().addListener(this::onSelectedItemChanged);
        vm.readOnlyProperty().addListener(this::onReadOnlyChanged);
    }
    
    @Override
    public void detach() {
        getViewModel().selectedItemProperty().removeListener(this::onSelectedItemChanged);
        getViewModel().readOnlyProperty().removeListener(this::onReadOnlyChanged);
        super.detach();
    }
}
```

### RVW_008 - Operações Assíncronas Devem Usar Command Pattern

**Nome**: Command Pattern Para Operações Assíncronas

**Descrição**: Operações assíncronas no ViewModel (save, delete, generateReport, gerarEscala, etc.) DEVEM expor objetos `Command<R>` com `execute()`, `loadingProperty`, `errorProperty`, `resultProperty`. View binda UI (spinner, error message, success notification) às propriedades do Command.

**Critérios**:
- Interface `Command<R>` definida com execute(), loadingProperty, errorProperty, resultProperty
- Implementação `AsyncCommand<R>` executa em background thread, atualiza properties
- ViewModel expõe getters para Commands (getSaveCommand, getDeleteCommand, getGerarEscalaCommand)
- View observa loadingProperty para mostrar ProgressBar, errorProperty para Notification, resultProperty para sucesso

**Severidade**: AVISO

**Referência CDU**: CDU100-RVW_008

**Padrão de Implementação**:
```java
public interface Command<R> {
    void execute();
    ObservableValue<Boolean> loadingProperty();
    ObservableValue<Throwable> errorProperty();
    ObservableValue<R> resultProperty();
}

public class AsyncCommand<R> implements Command<R> {
    private final Supplier<R> operation;
    private final ObservableValue<Boolean> loading = new ObservableValue<>(false);
    private final ObservableValue<Throwable> error = new ObservableValue<>();
    private final ObservableValue<R> result = new ObservableValue<>();
    
    public AsyncCommand(Supplier<R> operation) { this.operation = operation; }
    
    @Override
    public void execute() {
        loading.setValue(true);
        error.setValue(null);
        result.setValue(null);
        
        CompletableFuture.supplyAsync(operation)
            .whenComplete((r, ex) -> {
                loading.setValue(false);
                if (ex != null) error.setValue(ex);
                else result.setValue(r);
            });
    }
    // getters...
}

// No ViewModel
public Command<GeracaoEscalaResultadoDTO> getGerarEscalaCommand() {
    return new AsyncCommand<>(() -> escalaService.gerar(buildRequest()));
}
```

### RVW_009 - Compatibilidade Com Código Existente Deve Ser Mantida

**Nome**: Compatibilidade Retroativa

**Descrição**: A refatoração NÃO DEVE quebrar código existente. Classes base (BibliaLogableEntityPageView, BibliaLogableEntityPageViewModel, FormView, PageView de ia-core-view) DEVEM manter APIs públicas. Adapters DEVEM permitir migração incremental. Rotas @Route, construtores de View, métodos públicos de ViewModel não podem mudar assinatura.

**Critérios**:
- `mvn compile -pl biblia-view` sucesso sem modificações em outros módulos
- `mvn test -pl biblia-view` 100% testes passam sem modificação
- Rotas @Route funcionam idêntico antes/depois
- Injeção de dependência existente continua funcionando
- Testes de integração/E2E passam

**Severidade**: ERRO

**Referência CDU**: CDU100-RVW_009

**Padrão de Implementação**:
```java
// Nova base estende antiga, mantém construtores compatíveis
public abstract class ObservablePageViewModel<T> extends BibliaLogableEntityPageViewModel<T> {
    // Adiciona observables, mantém todos métodos públicos da superclasse
}

// View mantém construtor compatível
@Route(value = "pessoa", layout = BibliaLayoutView.class)
public class PessoaPageView extends ObservablePageView<PessoaDTO> {
    public PessoaPageView(IPageViewModel<PessoaDTO> viewModel) { // Compatível
        super(viewModel);
    }
}
```

## Padrão de Implementação Geral

Todas as regras seguem os padrões:
- **ADR-018 Business Rule Chain**: Validações implementadas como `BusinessRule<T>` com código rastreável `RVW_XXX`
- **ADR-019 Service Validator**: Validações dinâmicas registradas no ServiceValidator
- **ADR-012 Testing**: Cada RN tem Test-Case correspondente em `test-cases/`

## Referências

- CDU100-RefatorarComponentesVaadinMVVM
- ADR-008: Arquitetura MVVM com ViewModel e ViewModelConfig
- ADR-018: Business Rule Chain Pattern
- ADR-019: Service Validator Pattern
- ADR-012: Testing Patterns
- ADR-053: CDU para Documentação de Casos de Uso
- ADR-054: RN para Documentação de Regras de Negócio
- Design: `openspec/changes/refatoracao-componentes-vaadin-mvvm/design.md`