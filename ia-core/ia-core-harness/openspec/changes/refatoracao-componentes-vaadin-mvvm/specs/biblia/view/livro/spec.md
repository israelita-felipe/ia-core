# Spec Delta

## Purpose

Updates the `livro` (book) components in `biblia-view` to the refactored MVVM pattern, with a reusable sub-form for book metadata and authors.

## ADDED Requirements

### Requirement: Livro components follow the refactored MVVM pattern
The livro views (PageView, FormView, ListView) and their ViewModels SHALL follow the refactored MVVM pattern with `@Scope("prototype")` ViewModels and a dedicated ViewModelConfig for dependency injection.

#### Scenario: LivroViewModel uses prototype scope
- **WHEN** two LivroFormView instances are open simultaneously
- **THEN** each receives its own LivroViewModel instance with isolated state

#### Scenario: LivroViewModelConfig injects dependencies
- **WHEN** LivroViewModelConfig.createViewModel() is invoked
- **THEN** it returns a new LivroViewModel with injected LivroService and AutorService dependencies

### Requirement: Livro FormView uses sub-form composition
LivroFormView SHALL be composed of sub-forms for book metadata and authors instead of building all fields inline.

#### Scenario: LivroFormView composes sub-forms
- **WHEN** LivroFormView.createLayout() runs
- **THEN** it instantiates metadata and author sub-forms via factories and composes them into the main layout

### Requirement: Field creation uses LivroFieldBuilder
LivroFormView SHALL delegate field creation to LivroFieldBuilder, which creates fields with binding, validation, i18n labels, and help text.

#### Scenario: FieldBuilder creates bound fields
- **WHEN** LivroFieldBuilder.createTituloField(viewModel, layout) is invoked
- **THEN** it creates a TextField bound to LivroDTO.CAMPOS.TITULO with Translator-provided label and help

### Requirement: Page actions come from the ViewModel
LivroPageView SHALL NOT create PageActions directly; actions (new, edit, delete, custom) SHALL be defined in LivroViewModel and exposed via observables.

#### Scenario: ViewModel publishes available actions
- **WHEN** LivroViewModel initializes
- **THEN** it publishes the list of available actions that LivroPageView consumes for the toolbar

### Requirement: Reactive binding between view and model
LivroFormView SHALL bind fields reactively to LivroViewModel properties via observables.

#### Scenario: View reflects model changes
- **WHEN** LivroViewModel alters the selected model
- **THEN** LivroFormView receives a property change notification and updates the UI automatically