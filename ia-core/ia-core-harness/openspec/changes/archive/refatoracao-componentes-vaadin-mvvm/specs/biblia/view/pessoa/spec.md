# Spec Delta

## Purpose

Updates the `pessoa` (person) components in `biblia-view` to the refactored MVVM pattern: View, ViewModel, and ViewModelConfig separated, with reactive observable binding and reusable sub-forms for addresses and contacts.

## ADDED Requirements

### Requirement: Pessoa components follow the refactored MVVM pattern
The pessoa views (PageView, FormView, ListView) and their ViewModels SHALL follow the refactored MVVM pattern with `@Scope("prototype")` ViewModels and a dedicated ViewModelConfig for dependency injection.

#### Scenario: PessoaViewModel uses prototype scope
- **WHEN** two PessoaFormView instances are open simultaneously
- **THEN** each receives its own PessoaViewModel instance with isolated state

#### Scenario: PessoaViewModelConfig injects dependencies
- **WHEN** PessoaViewModelConfig.createViewModel() is invoked
- **THEN** it returns a new PessoaViewModel with injected PessoaService and related dependencies

### Requirement: Pessoa FormView uses sub-form composition
PessoaFormView SHALL be composed of sub-forms (PessoaEnderecoSubForm, PessoaContatoSubForm) instead of building all fields inline, keeping the main form under 80 lines.

#### Scenario: PessoaFormView composes address and contact sub-forms
- **WHEN** PessoaFormView.createLayout() runs
- **THEN** it instantiates EnderecoSubFormView and ContatoSubFormView via factories and composes them into the main layout

#### Scenario: Sub-forms manage their own collections
- **WHEN** the user adds a contact in the contact sub-form
- **THEN** the sub-form updates its internal list and notifies PessoaViewModel via callback

### Requirement: Field creation uses PessoaFieldBuilder
PessoaFormView SHALL delegate field creation to PessoaFieldBuilder, which creates fields with binding, validation, i18n labels, and help text.

#### Scenario: FieldBuilder creates bound fields
- **WHEN** PessoaFieldBuilder.createNomeField(viewModel, layout) is invoked
- **THEN** it creates a TextField bound to PessoaDTO.CAMPOS.NOME with Translator-provided label and help

### Requirement: Page actions come from the ViewModel
PessoaPageView SHALL NOT create PageActions directly; actions (new, edit, delete, custom) SHALL be defined in PessoaViewModel and exposed via observables.

#### Scenario: ViewModel publishes available actions
- **WHEN** PessoaViewModel initializes
- **THEN** it publishes the list of available actions that PessoaPageView consumes for the toolbar

### Requirement: Reactive binding between view and model
PessoaFormView SHALL bind fields reactively to PessoaViewModel properties via observables, so changes in the ViewModel update the UI automatically.

#### Scenario: View reflects model selection changes
- **WHEN** PessoaViewModel alters the selected model
- **THEN** PessoaFormView receives a property change notification and updates the UI automatically