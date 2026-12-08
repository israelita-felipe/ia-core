# Spec Delta

## Purpose

Refactors Vaadin components in `biblia-view` to a clean MVVM pattern, separating View (UI), ViewModel (presentation logic), and ViewModelConfig (dependency injection), eliminating monolithic classes over 300 lines while keeping full backward compatibility.

## ADDED Requirements

### Requirement: ViewModel contains only presentation logic
The ViewModel SHALL contain only presentation logic (formatting, UI validation, state, navigation). Business logic (calculations, reports, persistence) SHALL live in Services or Factories injected via ViewModelConfig.

#### Scenario: ViewModel delegates report generation
- **WHEN** a ViewModel needs to generate a report
- **THEN** the ViewModel delegates to an injected ReportFactory or ReportService instead of building it directly

#### Scenario: ViewModel does not build complex request DTOs
- **WHEN** a ViewModel needs to construct request DTOs for an operation
- **THEN** the ViewModel uses dedicated builders or factories injected via ViewModelConfig

### Requirement: ViewModel is scoped as prototype
The ViewModel SHALL be annotated with `@Scope("prototype")` so each UI component gets its own instance, preventing state leakage between instances.

#### Scenario: Multiple views do not share state
- **WHEN** two views of the same entity are open simultaneously
- **THEN** each view receives its own ViewModel instance with isolated state

### Requirement: ViewModelConfig provides dependency injection
Each ViewModel SHALL have a corresponding ViewModelConfig annotated with `@Component` that injects dependencies (Services, Clients, Factories) and creates the ViewModel.

#### Scenario: ViewModelConfig creates a ViewModel with dependencies
- **WHEN** ViewModelConfig.createViewModel() is invoked
- **THEN** it returns a new ViewModel instance with all dependencies injected

### Requirement: View does not create PageActions directly
The View SHALL NOT create PageActions directly. Actions SHALL be defined in the ViewModel and exposed via observables/listeners.

#### Scenario: ViewModel exposes available actions
- **WHEN** the ViewModel initializes
- **THEN** the ViewModel publishes the list of available actions (new, edit, delete, custom) that the View consumes

#### Scenario: ViewModel controls action enabled state
- **WHEN** selection changes in the list
- **THEN** the ViewModel notifies which actions are enabled for the selected item

### Requirement: View delegates dialog opening to ViewModel
The View SHALL NOT instantiate and open dialogs directly. The ViewModel SHALL provide factory methods or commands for dialogs.

#### Scenario: ViewModel provides a factory for scale-generation dialog
- **WHEN** the user requests scale generation
- **THEN** the ViewModel returns a DialogFactory or Command that the View executes

### Requirement: Command pattern for asynchronous actions
The ViewModel SHALL provide Command objects (executable async actors with loading/error/success state) for operations such as save, delete, and generate-report, instead of void methods.

#### Scenario: SaveCommand executes async save
- **WHEN** ViewModel.saveCommand.execute() is invoked
- **THEN** the Command sets loading, executes the service, and sets success or error; the View reacts to each state

### Requirement: BaseViewModel provides observable infrastructure
Base classes (PageViewModel, FormViewModel) SHALL provide observable infrastructure: PropertyChangeSupport, and factory methods for ObservableValue and ObservableList.

#### Scenario: FormViewModel creates an observable for the model
- **WHEN** a FormViewModel is instantiated
- **THEN** modelProperty = new ObservableValue<>(initialModel) is available for binding

#### Scenario: PageViewModel creates an observable for the item list
- **WHEN** a PageViewModel loads data
- **THEN** itemsProperty = new ObservableList<>(loadedItems) notifies the View automatically

### Requirement: Compatibility with existing code is maintained
The refactoring SHALL NOT break existing code. Base classes (BibliaLogableEntityPageView, FormView) SHALL keep their public APIs. Adapters SHALL allow incremental migration.

#### Scenario: Existing views continue to work without modification
- **WHEN** the application runs with a mix of old and new views
- **THEN** both work correctly without compile or runtime errors

#### Scenario: Existing tests continue to pass
- **WHEN** the test suite is run
- **THEN** all View/ViewModel tests pass without modification