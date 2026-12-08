# Test-Case: ObservablePageViewModel - Service Layer

## Visão Geral

**Classe**: `ObservablePageViewModel` (e subclasses: PessoaPageViewModel, EventoPageViewModel, etc.)
**Camada**: Service/ViewModel Layer
**Conformidade ADR-012**:
- **Classe de Teste Base**: `AbstractViewModelTest` (ia-core-test)
- **Referências CDU**: CDU100-RefatorarComponentesVaadinMVVM
- **Tipo de Teste**: Unitário + Integração
- **Padrões**: PropertyChangeListener, ObservableValue, Mockito para dependências

## Cenários de Teste

### 1. Cenário: ViewModel Inicializa Com Observables Válidos

**Dado** que um ObservablePageViewModel é instanciado via ViewModelConfig
**Quando** o construtor completa
**Então** 
- selectedItemProperty não é null
- readOnlyProperty valor inicial false
- loadingProperty valor inicial false
- validationErrorsProperty lista vazia
- actionsProperty contém actions padrão (new, edit, delete, view, print)
- customActionsProperty pode ser vazio ou com actions customizadas

**Referência RN**: RVW_001, RVW_004, RVW_007

#### Sub-cenários de Borda

**1.1 Dado** ViewModelConfig com dependências nulas
**Quando** createViewModel() chamado
**Então** lança IllegalArgumentException ou NullPointerException com mensagem clara

**1.2 Dado** ViewModel instanciado múltiplas vezes via prototype scope
**Quando** duas instâncias criadas
**Então** cada instância tem seus próprios observables independentes (mudança em uma não afeta outra)

---

### 2. Cenário: selectedItemProperty Notifica Mudança de Seleção

**Dado** que ViewModel tem selectedItemProperty
**Quando** setSelectedItem(item) é chamado com item não-nulo
**Então**
- selectedItemProperty.getValue() retorna item
- PropertyChangeEvent disparado com propertyName "selectedItem", oldValue=null, newValue=item
- Listeners registrados recebem notificação

**Referência RN**: RVW_007

#### Sub-cenários de Borda

**2.1 Dado** item anterior não-nulo
**Quando** setSelectedItem(novoItem) chamado
**Então** oldValue = item anterior, newValue = novoItem

**2.2 Dado** item = null (desseleção)
**Quando** setSelectedItem(null) chamado
**Então** selectedItemProperty.getValue() = null, event oldValue = item anterior

---

### 3. Cenário: readOnlyProperty Controla Estado de Edição

**Dado** que ViewModel tem readOnlyProperty
**Quando** setReadOnly(true) chamado
**Então**
- readOnlyProperty.getValue() = true
- PropertyChangeEvent disparado para "readOnly"
- Views ouvindo atualizam campos para disabled

**Referência RN**: RVW_007

#### Sub-cenários de Borda

**3.1 Dado** setReadOnly(false) após true
**Quando** setReadOnly(false) chamado
**Então** readOnlyProperty = false, event disparado

**3.2 Dado** ViewModel propaga readOnly para SubFormViewModels
**Quando** setReadOnly(true) no ViewModel pai
**Então** todos SubFormViewModels filhos têm setReadOnly(true) chamado

---

### 4. Cenário: actionsProperty Expõe Actions Padrão Com enableFunctions

**Dado** que PageViewModel inicializa
**Quando** actionsProperty é acessado
**Então** lista contém PageAction para: new, edit, delete, view, print
**E** cada action tem enableFunction que avalia:
- new/edit/delete: !readOnly && (seleção válida para edit/delete)
- view/print: seleção válida

**Referência RN**: RVW_004

#### Sub-cenários de Borda

**4.1 Dado** readOnly = true
**Quando** actionsProperty avaliado
**Então** new/edit/delete disabled, view/print enabled se seleção válida

**4.2 Dado** seleção = null
**Quando** actionsProperty avaliado
**Então** edit/delete/view/print disabled, new enabled se !readOnly

---

### 5. Cenário: customActionsProperty Expõe Actions Customizadas

**Dado** que PageViewModel específico (ex: EventoPageViewModel) define customActions
**Quando** customActionsProperty acessado
**Então** contém actions customizadas (ex: prestacaoContas, gerarEscala, gerarIntencoes, imprimirCalendario)
**E** cada action tem enableFunction apropriada

**Referência RN**: RVW_004

---

### 6. Cenário: ViewModel Delega Relatórios Para ReportFactory

**Dado** que EventoPageViewModel tem EventoReportFactory injetada
**Quando** createReport(evento) chamado
**Então** delega para reportFactory.createReport(evento)
**E** não instancia EventoReport diretamente

**Referência RN**: RVW_003

---

### 6. Cenário: ViewModel Delega Operação Assíncrona Para Command

**Dado** que EventoPageViewModel expõe getGerarEscalaCommand()
**Quando** command.execute() chamado
**Então**
- command.loadingProperty() = true imediatamente
- operação executada em background
- ao completar: loadingProperty = false, resultProperty = resultado OU errorProperty = exception

**Referência RN**: RVW_008

---

### 7. Cenário: ViewModel @Scope("prototype") Isola Estado

**Dado** que Spring injeta PessoaPageViewModel (prototype) em duas Views diferentes
**Quando** View1.setSelected(item1) e View2.setSelected(item2)
**Então** View1.selectedItemProperty = item1, View2.selectedItemProperty = item2 (independentes)

**Referência RN**: RVW_001

---

### 8. Cenário: ViewModelConfig Injeta Dependências Corretamente

**Dado** que PessoaPageViewModelConfig tem @Autowired dependências
**Quando** createViewModel() chamado
**Então** ViewModel recebe todas dependências: service, client, reportFactory, subViewModelConfigs

**Referência RN**: RVW_002

---

## Fluxo do Teste

### Teste Unitário (Mockito)
1. Mock ViewModelConfig e dependências (service, client, factories)
2. Instanciar ViewModel real com config mockado
3. Verificar observables inicializados
4. Verificar setSelectedItem dispara PropertyChangeEvent
5. Verificar setReadOnly dispara PropertyChangeEvent
6. Verificar actionsProperty contém actions esperadas
7. Verificar delegação para factories (verify mock)
8. Verificar Command executa operação e atualiza properties

### Teste de Integração (Spring Context)
1. @SpringBootTest carregando ViewModelConfig real
2. Autowire ViewModel (prototype via scoped proxy)
3. Verificar injeção de todas dependências reais
4. Verificar prototype scope: duas injeções = instâncias diferentes
5. Verificar integração com SubFormViewModelConfigs

### Teste de Contrato (Consumer-Driven)
1. Verificar que View (PageView) pode registrar listeners nos observables
2. Verificar que View recebe notificações esperadas
3. Verificar que View atualiza UI corretamente (teste com Vaadin TestBench se E2E)