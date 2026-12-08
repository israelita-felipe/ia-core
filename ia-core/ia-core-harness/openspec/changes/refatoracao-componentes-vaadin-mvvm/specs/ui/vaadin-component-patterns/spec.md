# Spec Delta

## Purpose
Define standardized patterns for Vaadin base components in ia-core-view (composition, dialogs, forms, grids, cards, layouts, accessibility) aligned with Vaadin 25 best practices.

## ADDED Requirements

### Requirement: Composition guidelines
Components SHALL follow clear composition rules: use Composite for reusable encapsulated components, keep one-off components simple, use setters/events/callbacks appropriately.

#### Scenario: Reusable component encapsulation
- **WHEN** creating reusable UI component
- **THEN** API is explicit and internal details encapsulated

### Requirement: Standardized dialogs
Dialogs SHALL follow consistent patterns with header/footer/content and controlled callbacks.

#### Scenario: Dialog usage
- **WHEN** showing form in dialog
- **THEN** follows standard pattern with save/cancel callbacks

### Requirement: Responsive forms
FormView/FormLayout SHALL be responsive and support consistent binding.

#### Scenario: Responsive form
- **WHEN** displayed on different screen sizes
- **THEN** layout adapts appropriately

### Requirement: Accessible components
Base components SHALL consider accessibility guidelines (keyboard navigation, focus).

#### Scenario: Keyboard accessibility
- **WHEN** navigating with keyboard
- **THEN** components are operable
