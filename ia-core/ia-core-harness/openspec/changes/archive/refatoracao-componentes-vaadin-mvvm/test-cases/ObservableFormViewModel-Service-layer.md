# Test-Case: ObservableFormViewModel - Service Layer

## Visão Geral

**Classe**: `ObservableFormViewModel` (e subclasses: PessoaFormViewModel, EventoFormViewModel, etc.)
**Camada**: Service/ViewModel Layer
**Conformidade ADR-012**:
- **Classe de Teste Base**: `AbstractViewModelTest` (ia-core-test)
- **Referências CDU**: CDU100-RefatorarComponentesVaadinMVVM
- **Tipo de Teste**: Unitário + Integração
- **Padrões**: PropertyChangeListener, ObservableValue, SubFormViewModel composition

## Cenários de Teste

### 1. Cenário: FormViewModel Inicializa Com Observables e SubForms

**Dado** que um ObservableFormViewModel é instanciado via FormViewModelConfig
**Quando** construtor completa
**Então**
- modelProperty não é null
- readOnlyProperty valor inicial false (ou config.isReadOnly())
- validationErrorsProperty lista vazia
- SubFormViewModels injetados (ex: ContatoSubFormViewModel, EnderecoSubFormViewModel)
- SubFormViewModels têm callback onCollectionChange configurado

**Referência RN**: RVW_001, RVW_002, RVW_006, RVW_007

---

### 2. Cenário: modelProperty Notifica Mudança de Modelo

**Dado** que FormViewModel tem modelProperty
**Quando** setModel(novoModelo) chamado
**Então**
- modelProperty.getValue() = novoModelo
- PropertyChangeEvent disparado para "model"
- SubFormViewModels notificados se modelo tem coleções relacionadas
- FieldBuilder rebinda campos automaticamente via binder

**Referência RN**: RVW_007

#### Sub-cenários de Borda

**2.1 Dado** modelo com coleções (contatos, endereços)
**Quando** setModel(pessoaComContatos) chamado
**Então** ContatoSubFormViewModel.collection atualizada, EnderecoSubFormViewModel.collection atualizada

**2.2 Dado** modelo = null (novo registro)
**Quando** setModel(null) ou createNewObject() chamado
**Então** modelProperty = novo DTO vazio, SubForms com coleções vazias

---

### 3. Cenário: setReadOnly Propaga Para SubFormViewModels

**Dado** que FormViewModel tem SubFormViewModels filhos
**Quando** setReadOnly(true) chamado no pai
**Então**
- pai.readOnlyProperty = true
- cada SubFormViewModel.setReadOnly(true) chamado
- SubForms.UI entram em modo readOnly

**Referência RN**: RVW_006, RVW_007

---

### 4. Cenário: SubFormViewModel Gerencia Coleção Independentemente

**Dado** que ContatoSubFormViewModel gerencia contatos do modelo
**Quando** usuário adiciona contato via SubFormView
**Então**
- SubFormViewModel.collection adicionado item
- onCollectionChange callback notifica pai
- pai.model.getContatos() reflete adição
- pai.validationErrorsProperty atualizado se validação falhar

**Referência RN**: RVW_006

#### Sub-cenários de Borda

**4.1 Dado** contato com dados inválidos
**Quando** tentativa de adicionar
**Então** SubFormViewModel.validationErrorsProperty contém erros, item não adicionado

**4.2 Dado** remoção de contato
**Quando** usuário remove contato da lista
**Então** item removido da collection, pai notificado, UI atualizada

---

### 5. Cenário: FieldBuilder Cria Campos Com Binding Correto

**Dado** que PessoaFieldBuilder.buildInformacoesGerais(vm, layout)
**Quando** executado
**Então**
- Todos campos do DTO criados: TIPO, SEXO, DOCUMENTO, NOME, ESTADO_CIVIL, DATA_NASCIMENTO, DATA_OBITO, DATA_ABERTURA, DATA_ENCERRAMENTO, OBSERVACOES
- Cada campo bindado via binder.forField().bind(PessoaDTO.CAMPOS.XXX)
- Labels e help vindos de PessoaTranslator via $(translator.key)
- Campos com colspan correto (2 ou 6)

**Referência RN**: RVW_005

---

### 6. Cenário: FormView Compose SubForms Via FieldBuilder

**Dado** que PessoaFormView.createLayout() chama fieldBuilder.buildContatosSubForm
**Quando** executado
**Então**
- ContatoSubFormView instanciado com ContatoSubFormViewModel
- Adicionado ao TabSheet com aba "Contatos"
- EnderecoSubFormView similar na aba "Endereços"
- FormView principal não tem lógica de criação de contatos/endereços

**Referência RN**: RVW_005, RVW_006

---

### 7. Cenário: FormView @Scope("prototype") Isola Estado

**Dado** que Spring injeta PessoaFormViewModel (prototype) em dois FormViews
**Quando** FormView1.setModel(pessoa1), FormView2.setModel(pessoa2)
**Então** modelos, contatos, endereços, validationErrors isolados entre instâncias

**Referência RN**: RVW_001

---

## Fluxo do Teste

### Teste Unitário
1. Mock FormViewModelConfig, SubFormViewModelConfigs
2. Instanciar FormViewModel real
3. Verificar modelProperty, SubForms injetados
4. Testar setModel propaga para SubForms
5. Testar setReadOnly propaga para SubForms
6. Testar FieldBuilder cria campos corretos (verificar binder bindings)
7. Testar validação: setModel com dados inválidos → validationErrorsProperty populado

### Teste de Integração
1. Spring context com FormViewModelConfig real
2. Verificar injeção de SubFormViewModelConfigs
3. Testar fluxo completo: novo -> preenche campos -> adiciona contatos/enderecos -> save
4. Verificar que Command save executa service e atualiza model