# Spec Delta

## Purpose

Updates the `evento` (event) components in `biblia-view` to the refactored MVVM pattern, including a custom ToolBarRegion for event-specific actions such as Prestacao Contas and Gerar Escala.

## ADDED Requirements

### Requirement: Evento components follow the refactored MVVM pattern
The evento views (PageView, FormView, ListView) and their ViewModels SHALL follow the refactored MVVM pattern with `@Scope("prototype")` ViewModels and a dedicated ViewModelConfig for dependency injection.

#### Scenario: EventoViewModel uses prototype scope
- **WHEN** two EventoFormView instances are open simultaneously
- **THEN** each receives its own EventoViewModel instance with isolated state

#### Scenario: EventoViewModelConfig injects dependencies
- **WHEN** EventoViewModelConfig.createViewModel() is invoked
- **THEN** it returns a new EventoViewModel with injected EventoService and EscalaService dependencies

### Requirement: EventoPageView uses a custom ToolBarRegion
EventoPageView SHALL use EventoToolBarRegion (extending BaseToolBarRegion) to provide event-specific actions such as Prestacao Contas and Gerar Escala.

#### Scenario: Custom actions appear in the toolbar
- **WHEN** EventoPageView is rendered
- **THEN** the toolbar exposes Prestacao Contas and Gerar Escala actions in addition to the standard new/edit/delete actions

#### Scenario: Action availability reflects selection state
- **WHEN** no event is selected in the list
- **THEN** EventoViewModel notifies that Prestacao Contas and Gerar Escala are disabled

### Requirement: Evento FormView uses sub-form composition
EVENTOFormView SHALL be composed of sub-forms for event details, participants, and materials instead of building all fields inline.

#### Scenario: EventoFormView composes sub-forms
- **WHEN** EventoFormView.createLayout() runs
- **THEN** it instantiates detail, participant, and material sub-forms via factories and composes them into the main layout

### Requirement: Dialog opening is delegated to the ViewModel
EVENTOPageView SHALL NOT open the Prestacao Contas or Gerar Escala dialogs directly; the ViewModel SHALL provide factory methods or commands that the View executes.

#### Scenario: ViewModel provides a dialog factory for Prestacao Contas
- **WHEN** the user requests prestacao de contas
- **THEN** EventoViewModel returns a DialogFactory or Command that EventoPageView executes to open the dialog

### Requirement: Reactive binding between view and model
EVENTOFormView SHALL bind fields reactively to EventoViewModel properties via observables.

#### Scenario: View reflects model changes
- **WHEN** EventoViewModel alters the selected model
- **THEN** EventoFormView receives a property change notification and updates the UI automatically