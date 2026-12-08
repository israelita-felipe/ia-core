# Test-Case: ObservablePageView - View Layer

## Visão Geral

**Classe**: `ObservablePageView` (e subclasses: PessoaPageView, EventoPageView, etc.)
**Camada**: View Layer (Vaadin UI)
**Conformidade ADR-012**:
- **Classe de Teste Base**: `AbstractViewTest` / `SpringUIUnitTest` (ia-core-test)
- **Referências CDU**: CDU100-RefatorarComponentesVaadinMVVM
- **Tipo de Teste**: Unitário (com SpringUIUnitTest) + Integração + E2E (TestBench)
- **Padrões**: Listener registration/detach, Vaadin component testing

## Cenários de Teste

### 1. Cenário: View Registra Listeners nos Observables do ViewModel

**Dado** que ObservablePageView é construída com ObservablePageViewModel
**Quando** construtor completa
**Então**
- View registrou listener em viewModel.selectedItemProperty()
- View registrou listener em viewModel.readOnlyProperty()
- View registrou listener em viewModel.actionsProperty()
- View registrou listener em viewModel.customActionsProperty()
- View registrou listener em viewModel.loadingProperty()

**Referência RN**: RVW_007

---

### 2. Cenário: View Remove Listeners no Detach

**Dado** que View tem listeners registrados
**Quando** View.detach() chamado (navegação away)
**Então**
- Todos listeners removidos dos observables do ViewModel
- Sem memory leaks
- ViewModel não tenta notificar View desanexada

**Referência RN**: RVW_007

---

### 3. Cenário: View Atualiza Toolbar Quando actionsProperty Muda

**Dado** que View tem toolbar com botões
**Quando** viewModel.actionsProperty notifica mudança (adição/remoção/habilitação)
**Então**
- View.refreshToolBar() chamado
- Botões na toolbar correspondem à actionsProperty atual
- Botões disabled/enabled conforme enableFunction de cada action

**Referência RN**: RVW_004

#### Sub-cenários de Borda

**3.1 Dado** action "delete" disabled (seleção null)
**Quando** usuário seleciona item na grid
**Então** action "delete" enabled, botão na toolbar clicável

**3.2 Dado** readOnly = true
**Quando** ViewModel.setReadOnly(true)
**Então** actions new/edit/delete disabled na toolbar

---

### 4. Cenário: View Atualiza Actions Customizadas

**Dado** que EventoPageView tem customActionsProperty listener
**Quando** viewModel.customActionsProperty notifica mudança
**Então**
- View.refreshCustomActions() chamado
- Botões customizados (Prestação Contas, Gerar Escala, etc.) aparecem/desaparecem
- EnableFunction respeitada (ex: Gerar Escala só enabled se evento selecionado)

**Referência RN**: RVW_004

---

### 5. Cenário: View Abre Diálogo Via Command do ViewModel

**Dado** que ViewModel expõe getGerarEscalaCommand()
**Quando** usuário clica botão "Gerar Escala"
**Então**
- View chama command.execute()
- command.loadingProperty() = true → View mostra ProgressBar/Spinner
- Ao completar sucesso: command.resultProperty() → View mostra Notification sucesso, fecha diálogo
- Ao erro: command.errorProperty() → View mostra Notification erro, mantém diálogo aberto

**Referência RN**: RVW_008

---

### 6. Cenário: View Exibe Erros de Validação Via validationErrorsProperty

**Dado** que FormViewModel.validationErrorsProperty tem erros
**Quando** erros adicionados (ex: campo "nome" obrigatório)
**Então**
- View destaca campo "nome" com erro (red border, error message)
- Botão Save disabled se erros bloqueantes

**Referência RN**: RVW_007

---

### 7. Cenário: View Composta Com SubFormViews Renderiza Corretamente

**Dado** que PessoaFormView tem ContatoSubFormView e EnderecoSubFormView
**Quando** FormView renderizada
**Então**
- TabSheet com abas: "Informações Gerais", "Contatos", "Endereços"
- Aba Contatos mostra ContatoSubFormView com grid + botões CRUD
- Aba Endereços mostra EnderecoSubFormView similar
- Mudanças em SubForms propagam para ViewModel pai

**Referência RN**: RVW_006

---

### 8. Cenário: Rota @Route Funciona Com View Refatorada

**Dado** que @Route(value = "pessoa", layout = BibliaLayoutView.class) em PessoaPageView
**Quando** usuário navega para /pessoa
**Então**
- PessoaPageView instanciada pelo Spring/Vaadin
- Construtor recebe ObservablePageViewModel (via DI)
- View carrega lista, toolbar, filter bar funcionais
- CRUD completo operacional

**Referência RN**: RVW_009

---

## Fluxo do Teste

### Teste Unitário (SpringUIUnitTest)
1. @SpringUIUnitTest com ViewModel mockado
2. Instanciar View real via `ui.navigate(PessoaPageView.class)`
3. Verificar listeners registrados (usar reflection ou spy)
4. Simular viewModel.selectedItemProperty.setValue(item) → verificar UI atualiza
5. Simular viewModel.readOnlyProperty.setValue(true) → verificar campos disabled
6. Simular actionsProperty.change → verificar toolbar atualizada
7. Testar detach() remove listeners

### Teste de Integração (SpringBootTest + Vaadin)
1. @SpringBootTest webEnvironment=RANDOM_PORT
2. TestRestTemplate ou WebTestClient para navegar rotas
3. Verificar HTML contém elementos esperados
4. Testar fluxo CRUD via API REST + UI

### Teste E2E (TestBench)
1. TestBench test case para cada módulo
2. Login -> navegar /pessoa -> novo -> preencher -> salvar -> editar -> excluir
3. Verificar contatos/endereços sub-forms funcionam
4. Testar ações customizadas (Evento: Prestação Contas, Gerar Escala)
5. Validar relatórios abrem/baixam PDF