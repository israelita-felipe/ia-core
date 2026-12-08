# CDU100 - Refatorar Componentes Vaadin com Padrão MVVM

## Metadados

| Campo | Valor |
|-------|-------|
| **Nome do CDU** | CDU100 - Refatorar Componentes Vaadin com Padrão MVVM |
| **Versão** | 1.0.0 |
| **Data** | 2026-10-22 |
| **Autor** | Israel Araújo |
| **Status** | Proposto |
| **Módulos Alvo** | biblia-view |
| **Dependências** | ia-core-view (base classes), Spring Framework, Vaadin Flow |
| **Referências** | ADR-008, ADR-053, ADR-054, ADR-012, ADR-018, ADR-019 |

## Descrição do Caso de Uso

### Descrição Breve
Refatorar todos os componentes Vaadin do módulo `biblia-view` para aderir ao padrão MVVM definido no ADR-008, separando claramente View (UI), ViewModel (lógica de apresentação) e ViewModelConfig (injeção de dependências), eliminando classes gigantes (>300 linhas), movendo lógica de negócios para Services/Factories, e implementando binding reativo via observables.

### Objetivos
1. Aplicar `@Scope("prototype")` em todos os ViewModels com ViewModelConfig dedicado
2. Remover lógica de negócios (relatórios, builders de DTO) dos ViewModels para Factories/Services
3. Implementar comunicação View-ViewModel via PropertyChangeSupport/ObservableValue
4. Decompor FormViews em SubFormViews + FieldBuilders (<50 linhas cada)
5. Views consomem ações via observable do ViewModel, não criam PageActions diretamente
5. Manter 100% compatibilidade: rotas, APIs públicas, testes existentes

### Escopo

**Incluído:**
- Refatoração de PageViewModel, FormViewModel, PageView, FormView para Pessoa, Evento, Escala, Livro, MovimentoFinanceiro, TipoIntencao, Configuracao
- Criação de infraestrutura base: ObservableViewModel, Command, SubFormView/ViewModel, FieldBuilder
- Criação de ViewModelConfig para cada ViewModel
- Migração incremental módulo a módulo

**Excluído:**
- Mudanças em `ia-core-view` (base classes preservadas)
- Refatoração de módulos service, rest, model
- Substituição de PropertyChangeSupport por RxJava/Reactor

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Desenvolvedor | Implementa e mantém componentes Vaadin | Primário |
| Usuário Final | Usa interface web do sistema | Secundário |
| QA/Tester | Valida funcionalidades após refatoração | Secundário |

## Pré-condições
- Módulo `biblia-view` compila e testes passam
- ADR-008 definido e aprovado
- OpenSpec change `refatoracao-componentes-vaadin-mvvm` criado com proposal, specs, design, tasks

## Pós-condições

### Sucesso
- Todos os ViewModels usam `@Scope("prototype")` e têm ViewModelConfig
- Nenhum ViewModel contém lógica de negócios (relatórios, DTO builders)
- Views não criam PageActions; consomem actionsProperty do ViewModel
- FormViews < 100 linhas, usam FieldBuilder e SubFormViews
- Testes existentes passam sem modificação
- Cobertura ≥ 85%

### Falha
- Testes quebrados
- Rotas não funcionam
- Compilação falha

## Fluxo Principal (Basic Flow)

### Trigger
Desenvolvedor inicia implementação da change `refatoracao-componentes-vaadin-mvvm`

### Passos

1. **Dado** que a infraestrutura base (ObservableViewModel, Command, FieldBuilder, SubFormView) está criada
   **Quando** o desenvolvedor executa tarefas da Fase 1
   **Então** classes base compilam e estão disponíveis para módulos

2. **Dado** que a infraestrutura base está pronta
   **Quando** o desenvolvedor refatora módulo Pessoa (Piloto)
   **Então** PessoaPageViewModel/Config, PessoaFormViewModel/Config, PessoaFieldBuilder, ContatoSubForm, EnderecoSubForm, PessoaPageView, PessoaFormView refatorados e testados

3. **Dado** que módulo Pessoa validado
   **Quando** o desenvolvedor refatora módulo Evento
   **Então** EventoPageViewModel/Config, EventoFormViewModel/Config, EventoReportFactory, EventoFieldBuilder, MaterialSubForm, PeriodicidadeSubForm, EventoPageView, EventoFormView refatorados; GerarEscalaCommand criado

4. **Dado** que módulo Evento validado
   **Quando** o desenvolvedor refatora módulo Escala
   **Então** EscalaPageViewModel/Config, EscalaFormViewModel/Config, EscalaFieldBuilder, EscalaIntegranteFuncaoSubForm, IntervaloTemporalSubForm, EscalaPageView, EscalaFormView, GerarEscalaDialogViewModel refatorados

5. **Dado** que módulos piloto validados
   **Quando** o desenvolvedor refatora módulos Livro, MovimentoFinanceiro, TipoIntencao, Configuracao
   **Então** Todos os ViewModels/Views dos módulos seguem novo padrão

6. **Dado** que todos módulos refatorados
   **Quando** executa suite completa de testes e build
   **Então** 100% testes passam, cobertura ≥ 85%, build sucesso

## Fluxos Alternativos

### A1: Módulo com complexidade diferente
Se módulo não tem SubForms (ex: TipoIntencao simples):
- Pula criação de SubFormView/ViewModel
- Usa apenas FieldBuilder para decompor FormView

### A2: ViewModel já segue padrão parcialmente
Se ViewModel já tem @UIScope mas não prototype:
- Muda para @Scope("prototype") + @Component
- Cria ViewModelConfig correspondente
- Adiciona observables para properties existentes

## Fluxos de Exceção

### E1: Teste existente quebra
**Dado** que teste falha após refatoração
**Quando** desenvolvedor analisa falha
**Então** cria adapter ou ajusta teste para nova API mantendo comportamento

### E2: Dependência circular ViewModelConfig
**Dado** que Config A injeta Config B que injeta Config A
**Quando** Spring falha na inicialização
**Então** usa @Lazy ou refatorar para factory method

### E3: Rota não carrega
**Dado** que @Route aponta para View antiga
**Quando** usuário acessa rota
**Então** verifica se View refatorada mantém mesmo construtor e @Route

## Regras de Negócio

| ID | Regra | Tipo | Aplicação |
|----|-------|------|-----------|
| [RVW_001] | ViewModel DEVE usar @Scope("prototype") | Estrutural | Todos ViewModels |
| [RVW_002] | ViewModel DEVE ter ViewModelConfig correspondente | Estrutural | Todos ViewModels |
| [RVW_003] | ViewModel NÃO DEVE conter lógica de negócios (relatórios, DTO builders) | Comportamental | Todos ViewModels |
| [RVW_004] | View NÃO DEVE criar PageActions diretamente | Comportamental | Todas Views |
| [RVW_005] | FormView DEVE usar FieldBuilder para criação de campos | Estrutural | Todos FormViews |
| [RVW_006] | FormView complexo DEVE compor SubFormViews | Estrutural | FormViews com >2 seções |
| [RVW_007] | Comunicação View-ViewModel DEVE usar observables | Comportamental | Todas Views/ViewModels |
| [RVW_008] | Operações assíncronas DEVE usar Command pattern | Comportamental | Save, Delete, GenerateReport |
| [RVW_009] | Compatibilidade com código existente DEVE ser mantida | Não-funcional | Toda refatoração |

## Estrutura de Dados

```mermaid
erDiagram
    PAGE_VIEW_MODEL ||--o{ PAGE_VIEW_MODEL_CONFIG : "created by"
    PAGE_VIEW_MODEL ||--o{ FORM_VIEW_MODEL : "creates"
    PAGE_VIEW_MODEL ||--o{ SUB_FORM_VIEW_MODEL : "composes"
    FORM_VIEW_MODEL ||--o{ FIELD_BUILDER : "uses"
    FORM_VIEW_MODEL ||--o{ COMMAND : "exposes"
    PAGE_VIEW ||--o{ PAGE_VIEW_MODEL : "observes"
    FORM_VIEW ||--o{ FORM_VIEW_MODEL : "observes"
    PAGE_VIEW ||--o{ SUB_FORM_VIEW : "composes"
    FORM_VIEW ||--o{ SUB_FORM_VIEW : "composes"
    
    PAGE_VIEW_MODEL {
        ObservableList actionsProperty
        ObservableList customActionsProperty
        ObservableValue selectedItemProperty
        ObservableValue readOnlyProperty
        ObservableValue loadingProperty
    }
    FORM_VIEW_MODEL {
        ObservableValue modelProperty
        ObservableList validationErrorsProperty
    }
    COMMAND {
        execute()
        ObservableValue loadingProperty
        ObservableValue errorProperty
        ObservableValue resultProperty
    }
```

## Contratos de Interface

### ViewModelConfig Interface
```java
public interface PageViewModelConfig<T> {
    PageViewModel<T> createViewModel();
    DefaultBaseManager<T> getService();
    // ... outros getters para dependências
}
```

### ViewModel Observable Properties
```java
public interface ObservablePageViewModel<T> {
    ObservableList<PageAction<T>> getActionsProperty();
    ObservableList<PageAction<T>> getCustomActionsProperty();
    ObservableValue<T> selectedItemProperty();
    ObservableValue<Boolean> readOnlyProperty();
    ObservableValue<Boolean> loadingProperty();
}
```

### Command Interface
```java
public interface Command<R> {
    void execute();
    ObservableValue<Boolean> loadingProperty();
    ObservableValue<Throwable> errorProperty();
    ObservableValue<R> resultProperty();
}
```

## Requisitos Especiais

### Performance
- PropertyChangeSupport leve, single-threaded UI
- ObservableList apenas para seleção/erros; lista completa via DataProvider padrão
- Lazy loading de SubFormViewModels

### Segurança
- @Scope("prototype") garante isolamento de estado por instância
- ViewModelConfig singleton com scoped proxy para prototype ViewModel

### Conformidade
- ADR-008 (MVVM Architecture)
- ADR-018 (Business Rule Chain) para validações
- ADR-019 (Service Validator) para validações dinâmicas
- ADR-012 (Testing Patterns) para cobertura ≥ 85%

## Pontos de Extensão
- ComponentRegistry para descoberta dinâmica de SubFormViews
- FieldBuilder customizado por módulo
- Command implementations específicas por operação

## Referências
- ADR-008: Arquitetura MVVM com ViewModel e ViewModelConfig
- ADR-018: Business Rule Chain Pattern
- ADR-019: Service Validator Pattern
- ADR-012: Testing Patterns
- ADR-053: CDU para Documentação de Casos de Uso
- ADR-054: RN para Documentação de Regras de Negócio
- Proposal: `openspec/changes/refatoracao-componentes-vaadin-mvvm/proposal.md`
- Specs: `openspec/changes/refatoracao-componentes-vaadin-mvvm/spec.md`
- Design: `openspec/changes/refatoracao-componentes-vaadin-mvvm/design.md`
- Tasks: `openspec/changes/refatoracao-componentes-vaadin-mvvm/tasks.md`

## Histórico de Revisões

| Versão | Data | Autor | Mudanças |
|--------|------|-------|----------|
| 1.0.0 | 2026-10-22 | Israel Araújo | Criação inicial |