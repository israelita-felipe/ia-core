# orchestration/worker-specialization Specification

## Purpose

Define specialized worker personas (Navigator, Editor, QA-Engineer, Executor) that are routed via the synchronous Alethe global dispatcher, enabling role-based task execution without message queue infrastructure.

## Requirements

### Requirement: Worker Persona Definitions
The system SHALL define four specialized worker personas with distinct toolsets and objectives, invoked synchronously via Alethe global.

#### Scenario: Navigator persona
- **WHEN** a code exploration subtask is dispatched
- **THEN** the Navigator persona executes with tools: code_search, go_to_definition, call_graph, impact_analysis

#### Scenario: Editor persona
- **WHEN** a code modification subtask is dispatched
- **THEN** the Editor persona executes with tools: auto_repair_editor, code_search, open_file, refactor_tools

#### Scenario: QA-Engineer persona
- **WHEN** a validation subtask is dispatched
- **THEN** the QA-Engineer persona executes with tools: test_executor, static_analyzer, contract_checker, mutation_tester

#### Scenario: Executor persona
- **WHEN** a test execution subtask is dispatched
- **THEN** the Executor persona executes with tools: sandboxed_test_runner (Testcontainers), coverage_collector

### Requirement: Synchronous Alethe Dispatch with Specialization
The system SHALL route subtasks to specialized workers via synchronous Alethe global dispatch.

#### Scenario: Task decomposition and routing
- **WHEN** the orchestrator decomposes a task into subtasks
- **THEN** each subtask is classified by type (exploration, modification, validation, execution) and routed to the corresponding persona via Alethe

#### Scenario: Sequential execution with aggregation
- **WHEN** multiple subtasks are dispatched
- **THEN** they execute sequentially via Alethe; results are aggregated by the orchestrator for next-step planning

#### Scenario: Heterogeneous team composition
- **WHEN** a change requires diverse skills
- **THEN** the orchestrator assembles a heterogeneous team by dispatching to different personas in sequence (e.g., Navigator for exploration → Editor for implementation → QA-Engineer for validation → Executor for test run)

### Requirement: Worker Result Aggregation
The system SHALL collect and synthesize results from specialized workers for orchestrator decision-making.

#### Scenario: Result synthesis
- **WHEN** workers complete subtasks
- **THEN** the orchestrator receives structured results (success/fail, artifacts, diagnostics, recommendations) and decides next steps

#### Scenario: Context passing
- **WHEN** dispatching sequential subtasks
- **THEN** context from previous worker (explored files, code snippets, diagnostics) is passed to the next worker via Alethe brief
