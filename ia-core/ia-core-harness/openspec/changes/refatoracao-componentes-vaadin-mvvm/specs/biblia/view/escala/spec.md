# Spec Delta

## Purpose

Updates the `escala` (scale/rota) components in `biblia-view` to the refactored MVVM pattern, with scale generation delegated to the ViewModel and a dedicated dialog factory.

## ADDED Requirements

### Requirement: Escala components follow the refactored MVVM pattern
The escala views (PageView, FormView, ListView) and their ViewModels SHALL follow the refactored MVVM pattern with `@Scope("prototype")` ViewModels and a dedicated ViewModelConfig for dependency injection.

#### Scenario: EscalaViewModel uses prototype scope
- **WHEN** two EscalaFormView instances are open simultaneously
- **THEN** each receives its own EscalaViewModel instance with isolated state

#### Scenario: EscalaViewModelConfig injects dependencies
- **WHEN** EscalaViewModelConfig.createViewModel() is invoked
- **THEN** it returns a new EscalaViewModel with injected EscalaService and related dependencies

### Requirement: Scale generation is delegated to the ViewModel
EscalaPageView SHALL NOT generate scales directly; EscalaViewModel SHALL provide a Command or factory that the View executes.

#### Scenario: ViewModel provides a generate-scale command
- **WHEN** the user requests scale generation
- **THEN** EscalaViewModel exposes a generateScaleCommand that EscalaPageView executes, setting loading, success, and error states

#### Scenario: Dialog opening uses a ViewModel factory
- **WHEN** the user requests the scale generation dialog
- **THEN** EscalaViewModel returns a DialogFactory that EscalaPageView executes to open the dialog

### Requirement: Escala FormView uses sub-form composition
EscalaFormView SHALL be composed of sub-forms for scale entries, participants, and substitutions instead of building all fields inline.

#### Scenario: EscalaFormView composes sub-forms
- **WHEN** EscalaFormView.createLayout() runs
- **THEN** it instantiates entry, participant, and substitution sub-forms via factories and composes them into the main layout

### Requirement: Field creation uses EscalaFieldBuilder
EscalaFormView SHALL delegate field creation to EscalaFieldBuilder, which creates fields with binding, validation, i18n labels, and help text.

#### Scenario: FieldBuilder creates bound fields
- **WHEN** EscalaFieldBuilder.createFuncaoField(viewModel, layout) is invoked
- **THEN** it creates a ComboBox bound to EscalaDTO.CAMPOS.FUNCAO with Translator-provided items, label, and help

### Requirement: Reactive binding between view and model
EscalaFormView SHALL bind fields reactively to EscalaViewModel properties via observables.

#### Scenario: View reflects model changes
- **WHEN** EscalaViewModel alters the selected model
- **THEN** EscalaFormView receives a property change notification and updates the UI automatically