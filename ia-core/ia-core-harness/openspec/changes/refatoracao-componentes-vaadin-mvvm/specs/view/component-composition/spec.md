# Spec Delta

## Purpose

Introduces composition of smaller, reusable Vaadin components — sub-forms, field builders, list views, and page regions — so large FormViews and PageViews can be assembled from independent, testable pieces instead of monolithic classes.

## ADDED Requirements

### Requirement: FormView uses sub-form composition
Large FormViews SHALL be decomposed into composite sub-forms (e.g. PessoaEnderecoSubForm, PessoaContatoSubForm), each with its own ViewModel.

#### Scenario: Main FormView is composed of sub-forms
- **WHEN** a FormView is created
- **THEN** it instantiates sub-forms via factories and composes them into the main layout

#### Scenario: Sub-form manages its own state
- **WHEN** the address sub-form is edited
- **THEN** only the sub-form and its ViewModel are affected, leaving the main fields untouched

### Requirement: Field creation is extracted to FieldBuilders
create*Field() methods SHALL be moved to dedicated FieldBuilder classes, reducing FormView to a thin layout coordinator.

#### Scenario: FormView uses a FieldBuilder to create fields
- **WHEN** FormView.createLayout() runs
- **THEN** it delegates to PessoaFieldBuilder.createAllFields(viewModel, formLayout)

#### Scenario: FieldBuilder creates a field with automatic binding
- **WHEN** PessoaFieldBuilder.createNomeField(viewModel, layout) is invoked
- **THEN** it creates a TextField bound to PessoaDTO.CAMPOS.NOME with label and help from the Translator

#### Scenario: FieldBuilder supports complex field types
- **WHEN** FieldBuilder.createEnumComboBox() or createDateField() is invoked
- **THEN** it returns a component configured with items, label generator, and converter as needed

### Requirement: Sub-forms are reusable across entities
The system SHALL provide sub-forms (SubFormView + SubFormViewModel) for logical sections such as addresses, contacts, and documents, which can be composed into main FormViews.

#### Scenario: Address sub-form is used by multiple entities
- **WHEN** PessoaFormView and FornedorFormView both need an address section
- **THEN** both use EnderecoSubFormView with a shared EnderecoSubFormViewModel

#### Scenario: Sub-form manages its own collection
- **WHEN** the user adds an address inside the sub-form
- **THEN** the sub-form updates its internal list and notifies the parent ViewModel via callback

### Requirement: ListView components are embeddable in collections
The system SHALL provide ListView components that can be embedded in FormViews or PageViews to manage collections (contacts, addresses, materials).

#### Scenario: CollectionListView embedded in a FormView
- **WHEN** a FormView includes ContatoCollectionListView
- **THEN** the list shows the contacts of the current model, allows inline CRUD, and synchronizes with the parent ViewModel

### Requirement: PageView is composed of independent regions
PageView SHALL be composed of independent regions (ToolBar, FilterBar, ListView, EditorRegion) that can be customized or swapped.

#### Scenario: PageView uses a custom ToolBarRegion
- **WHEN** EventoPageView needs extra actions (Prestacao Contas, Gerar Escala)
- **THEN** it uses EventoToolBarRegion that extends BaseToolBarRegion with custom actions

#### Scenario: ListViewRegion is configurable via ViewModel
- **WHEN** the ViewModel defines visible columns and filters
- **THEN** ListViewRegion renders the grid according to the ViewModel configuration

### Requirement: ComponentRegistry resolves sub-components by type
The system SHALL provide a ComponentRegistry to discover and instantiate sub-components by entity/field type, enabling extensibility.

#### Scenario: ComponentRegistry resolves a SubFormView for a field
- **WHEN** a FormView needs a sub-form for the "enderecos" field
- **THEN** ComponentRegistry.getSubForm("enderecos", EnderecoDTO.class) returns EnderecoSubFormView