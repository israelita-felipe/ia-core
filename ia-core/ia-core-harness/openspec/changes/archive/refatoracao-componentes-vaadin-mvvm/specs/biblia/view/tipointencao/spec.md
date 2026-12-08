# Spec Delta

## Purpose

Updates the `tipointencao` (intention type) components in `biblia-view` to the refactored MVVM pattern, with a reusable sub-form for intention metadata and conditions.

## ADDED Requirements

### Requirement: TipoIntencao components follow the refactored MVVM pattern
The tipointencao views (PageView, FormView, ListView) and their ViewModels SHALL follow the refactored MVVM pattern with `@Scope("prototype")` ViewModels and a dedicated ViewModelConfig for dependency injection.

#### Scenario: TipoIntencaoViewModel uses prototype scope
- **WHEN** two TipoIntencaoFormView instances are open simultaneously
- **THEN** each receives its own TipoIntencaoViewModel instance with isolated state

#### Scenario: TipoIntencaoViewModelConfig injects dependencies
- **WHEN** TipoIntencaoViewModelConfig.createViewModel() is invoked
- **THEN** it returns a new TipoIntencaoViewModel with injected TipoIntencaoService and related dependencies

### Requirement: TipoIntencao FormView uses sub-form composition
TipoIntencaoFormView SHALL be composed of sub-forms for metadata and conditions instead of building all fields inline.

#### Scenario: TipoIntencaoFormView composes sub-forms
- **WHEN** TipoIntencaoFormView.createLayout() runs
- **THEN** it instantiates metadata and condition sub-forms via factories and composes them into the main layout

### Requirement: Field creation uses TipoIntencaoFieldBuilder
TipoIntencaoFormView SHALL delegate field creation to TipoIntencaoFieldBuilder, which creates fields with binding, validation, i18n labels, and help text.

#### Scenario: FieldBuilder creates bound fields
- **WHEN** TipoIntencaoFieldBuilder.createNomeField(viewModel, layout) is invoked
- **THEN** it creates a TextField bound to TipoIntencaoDTO.CAMPOS.NOME with Translator-provided label and help

### Requirement: Page actions come from the ViewModel
TipoIntencaoPageView SHALL NOT create PageActions directly; actions (new, edit, delete, custom) SHALL be defined in TipoIntencaoViewModel and exposed via observables.

#### Scenario: ViewModel publishes available actions
- **WHEN** TipoIntencaoViewModel initializes
- **THEN** it publishes the list of available actions that TipoIntencaoPageView consumes for the toolbar

### Requirement: Reactive binding between view and model
TipoIntencaoFormView SHALL bind fields reactively to TipoIntencaoViewModel properties via observables.

#### Scenario: View reflects model changes
- **WHEN** TipoIntencaoViewModel alters the selected model
- **THEN** TipoIntencaoFormView receives a property change notification and updates the UI automatically