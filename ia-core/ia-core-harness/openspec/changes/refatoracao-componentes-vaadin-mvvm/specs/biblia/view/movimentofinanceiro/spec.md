# Spec Delta

## Purpose

Updates the `movimentofinanceiro` (financial movement) components in `biblia-view` to the refactored MVVM pattern, with sub-forms for receipts, payments, and boletos.

## ADDED Requirements

### Requirement: MovimentoFinanceiro components follow the refactored MVVM pattern
The movimentofinanceiro views (PageView, FormView, ListView) and their ViewModels SHALL follow the refactored MVVM pattern with `@Scope("prototype")` ViewModels and a dedicated ViewModelConfig for dependency injection.

#### Scenario: MovimentoFinanceiroViewModel uses prototype scope
- **WHEN** two MovimentoFinanceiroFormView instances are open simultaneously
- **THEN** each receives its own MovimentoFinanceiroViewModel instance with isolated state

#### Scenario: MovimentoFinanceiroViewModelConfig injects dependencies
- **WHEN** MovimentoFinanceiroViewModelConfig.createViewModel() is invoked
- **THEN** it returns a new MovimentoFinanceiroViewModel with injected MovimentoFinanceiroService and ContaService dependencies

### Requirement: MovimentoFinanceiro FormView uses sub-form composition
MovimentoFinanceiroFormView SHALL be composed of sub-forms for receipts, payments, and boletos instead of building all fields inline.

#### Scenario: MovimentoFinanceiroFormView composes sub-forms
- **WHEN** MovimentoFinanceiroFormView.createLayout() runs
- **THEN** it instantiates receita, despesa, and boleto sub-forms via factories and composes them into the main layout

### Requirement: Field creation uses MovimentoFinanceiroFieldBuilder
MovimentoFinanceiroFormView SHALL delegate field creation to MovimentoFinanceiroFieldBuilder, which creates fields with binding, validation, i18n labels, and help text.

#### Scenario: FieldBuilder creates bound fields
- **WHEN** MovimentoFinanceiroFieldBuilder.createValorField(viewModel, layout) is invoked
- **THEN** it creates a TextField bound to MovimentoFinanceiroDTO.CAMPOS.VALOR with Translator-provided label and help

### Requirement: Page actions come from the ViewModel
MovimentoFinanceiroPageView SHALL NOT create PageActions directly; actions (new, edit, delete, custom) SHALL be defined in MovimentoFinanceiroViewModel and exposed via observables.

#### Scenario: ViewModel publishes available actions
- **WHEN** MovimentoFinanceiroViewModel initializes
- **THEN** it publishes the list of available actions that MovimentoFinanceiroPageView consumes for the toolbar

### Requirement: Reactive binding between view and model
MovimentoFinanceiroFormView SHALL bind fields reactively to MovimentoFinanceiroViewModel properties via observables.

#### Scenario: View reflects model changes
- **WHEN** MovimentoFinanceiroViewModel alters the selected model
- **THEN** MovimentoFinanceiroFormView receives a property change notification and updates the UI automatically