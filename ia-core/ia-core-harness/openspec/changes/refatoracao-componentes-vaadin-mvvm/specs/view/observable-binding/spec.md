# Spec Delta

## Purpose

Establishes reactive binding between View and ViewModel through observables (PropertyChangeSupport, ObservableValue, ObservableList), so the View automatically reflects ViewModel state changes without direct method calls or polling.

## ADDED Requirements

### Requirement: Communication uses observables, not direct method calls
Communication between View and ViewModel SHALL use observables (PropertyChangeSupport or equivalent) for reactive binding, with no direct method calls from View into ViewModel.

#### Scenario: View reacts to ViewModel model changes automatically
- **WHEN** the ViewModel changes the selected model via setModel()
- **THEN** the View receives a PropertyChangeListener notification and updates the UI automatically

#### Scenario: ViewModel notifies readOnly changes
- **WHEN** ViewModel.setReadOnly(true) is invoked
- **THEN** the View receives a notification and places all fields in read-only mode

### Requirement: ObservableValue encapsulates observable properties
The system SHALL provide ObservableValue<T> to encapsulate properties with automatic change notification.

#### Scenario: ObservableValue notifies on value change
- **WHEN** observableValue.setValue(newValue) is invoked with a different value
- **THEN** registered listeners are notified; if the value is unchanged, notification may be skipped (configurable)

### Requirement: View reacts to ViewModel state automatically
Views SHALL react automatically to state changes (loading, readOnly, validationErrors) via observables, without polling.

#### Scenario: View shows/hides a loading spinner
- **WHEN** ViewModel.loadingProperty changes to true
- **THEN** the View displays a ProgressBar; when false, it hides it

### Requirement: Validation errors are exposed via observables
Validation errors SHALL be exposed as an ObservableList<ValidationError> or an observable Map<String, String>, allowing the View to show inline errors automatically.

#### Scenario: View shows validation errors in real time
- **WHEN** ViewModel.validationErrorsProperty adds an error for field "nome"
- **THEN** the View highlights field "nome" and displays the error message

### Requirement: Binding is reactive without direct coupling
Binding between View fields and ViewModel properties SHALL be reactive and decoupled; the View subscribes to property changes and updates itself, never calling ViewModel methods directly to read state.

#### Scenario: View updates without calling ViewModel methods
- **WHEN** a ViewModel property changes
- **THEN** the View updates the bound field via the registered listener without invoking any ViewModel method to read the new value