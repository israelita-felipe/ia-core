# Spec Delta

## Purpose

Updates the `configuracao` (configuration) components in `biblia-view` to the refactored MVVM pattern, with configuration read-only state propagated reactively from the ViewModel to the View.

## ADDED Requirements

### Requirement: Configuracao components follow the refactored MVVM pattern
The configuracao views (PageView, FormView, ListView) and their ViewModels SHALL follow the refactored MVVM pattern with `@Scope("prototype")` ViewModels and a dedicated ViewModelConfig for dependency injection.

#### Scenario: ConfiguracaoViewModel uses prototype scope
- **WHEN** two ConfiguracaoFormView instances are open simultaneously
- **THEN** each receives its own ConfiguracaoViewModel instance with isolated state

#### Scenario: ConfiguracaoViewModelConfig injects dependencies
- **WHEN** ConfiguracaoViewModelConfig.createViewModel() is invoked
- **THEN** it returns a new ConfiguracaoViewModel with injected ConfiguracaoService and ConfigurationProvider dependencies

### Requirement: Read-only configuration is propagated reactively
Configurations marked as `somenteLeitura=true` SHALL be exposed by the ViewModel via an observable property, and the View SHALL react by disabling the corresponding fields automatically.

#### Scenario: View disables read-only fields
- **WHEN** ConfiguracaoViewModel sets a property as read-only
- **THEN** ConfiguracaoFormView receives a notification and disables the corresponding fields

### Requirement: Configuracao FormView uses sub-form composition
ConfiguracaoFormView SHALL be composed of sub-forms for system, church, and module-specific settings instead of building all fields inline.

#### Scenario: ConfiguracaoFormView composes sub-forms
- **WHEN** ConfiguracaoFormView.createLayout() runs
- **THEN** it instantiates system, church, and module sub-forms via factories and composes them into the main layout

### Requirement: Field creation uses ConfiguracaoFieldBuilder
ConfiguracaoFormView SHALL delegate field creation to ConfiguracaoFieldBuilder, which creates fields with binding, validation, i18n labels, and help text.

#### Scenario: FieldBuilder creates bound fields
- **WHEN** ConfiguracaoFieldBuilder.createValorField(viewModel, layout) is invoked
- **THEN** it creates a TextField bound to ConfiguracaoDTO.CAMPOS.VALOR with Translator-provided label and help

### Requirement: Page actions come from the ViewModel
ConfiguracaoPageView SHALL NOT create PageActions directly; actions (new, edit, delete, custom) SHALL be defined in ConfiguracaoViewModel and exposed via observables.

#### Scenario: ViewModel publishes available actions
- **WHEN** ConfiguracaoViewModel initializes
- **THEN** it publishes the list of available actions that ConfiguracaoPageView consumes for the toolbar

### Requirement: Reactive binding between view and model
ConfiguracaoFormView SHALL bind fields reactively to ConfiguracaoViewModel properties via observables.

#### Scenario: View reflects model changes
- **WHEN** ConfiguracaoViewModel alters the selected model
- **THEN** ConfiguracaoFormView receives a property change notification and updates the UI automatically