# free-provider-routing Specification

## Purpose
Defines consistent system-wide Alethe routing to the approved free models, with bounded nested delegation and trustworthy model-pricing data.

## Requirements

### Requirement: Use the global Alethe configuration
Every task MUST use the system-global Alethe configuration under `${XDG_CONFIG_HOME}/alethe` when `XDG_CONFIG_HOME` is set, or `~/.config/alethe` otherwise. Provider-specific skill and workspace copies MUST NOT be used.

#### Scenario: XDG configuration directory is set
- **WHEN** a task is routed while `XDG_CONFIG_HOME` is set
- **THEN** Alethe is invoked using the global configuration under `${XDG_CONFIG_HOME}/alethe`

#### Scenario: Default configuration directory is used
- **WHEN** a task is routed and `XDG_CONFIG_HOME` is not set
- **THEN** Alethe is invoked using the global configuration under `~/.config/alethe`

#### Scenario: Provider-specific copies are present
- **WHEN** provider-specific skill or workspace configuration copies exist
- **THEN** task routing ignores those copies and continues to use the global Alethe configuration

### Requirement: Allow only the approved free models
The eligible destinations MUST be limited to Kilo `kilo-auto/free` and Junie `junie-lite`; no other provider/model combination is eligible.

#### Scenario: Kilo free model is selected
- **WHEN** Alethe selects Kilo for a task
- **THEN** the selected model is `kilo-auto/free`

#### Scenario: Junie free model is selected
- **WHEN** Alethe selects Junie for a task
- **THEN** the selected model is `junie-lite`

#### Scenario: An unapproved model is proposed
- **WHEN** a route proposes any model other than the two approved destinations
- **THEN** the route is rejected and is not dispatched

### Requirement: Alethe owns provider and model selection
Alethe MUST choose the provider and model for each task. This selection rule applies independently to every nested subtask; callers and parent workers MUST NOT force a provider or model.

#### Scenario: Top-level task is routed
- **WHEN** a caller submits a task without selecting a provider or model
- **THEN** Alethe selects an eligible provider and model for that task

#### Scenario: Nested subtask is routed
- **WHEN** a parent delegates a subtask through Alethe
- **THEN** Alethe independently selects an eligible provider and model for the subtask

### Requirement: Classify each task before dispatch
The caller MUST classify every task and subtask as `baixa`, `media`, `alta` or `critica` before dispatch and include that classification in the worker brief. Classification MUST NOT pin or determine the provider, model or effort; Alethe retains destination selection.

#### Scenario: Classified task is dispatched
- **WHEN** a caller dispatches a task or subtask with one of the permitted classifications
- **THEN** the classification is included in the brief sent through the global Alethe configuration

#### Scenario: Task has no classification
- **WHEN** a caller attempts to dispatch a task or subtask without a permitted classification
- **THEN** dispatch is blocked until the caller classifies it

#### Scenario: Classification is supplied
- **WHEN** a caller provides a task classification
- **THEN** the caller does not use it to force a provider, model or effort

### Requirement: Bound nested delegation and await its result
A task MAY use at most one nested Alethe delegation layer. The parent worker MUST wait for that subtask's result before continuing or returning its own result.

#### Scenario: Parent delegates one nested subtask
- **WHEN** a parent worker delegates a subtask through Alethe
- **THEN** the parent waits for and receives the subtask result before proceeding

#### Scenario: Nested worker attempts another delegation
- **WHEN** a nested worker attempts to delegate a further Alethe subtask
- **THEN** the further delegation is not dispatched

### Requirement: Use authoritative pricing sources
Kilo free-model pricing MUST be refreshed from Kilo's public model catalog. This change defines no Junie pricing API; routing MUST NOT call an invented Junie pricing endpoint or represent such a call as authoritative.

#### Scenario: Kilo pricing is refreshed
- **WHEN** pricing information for `kilo-auto/free` is refreshed
- **THEN** the value is obtained from Kilo's public model catalog

#### Scenario: Junie pricing is requested
- **WHEN** routing uses `junie-lite` and pricing information is considered
- **THEN** no invented Junie pricing API is called or claimed as a source
