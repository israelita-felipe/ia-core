# orchestration/alethe-global Specification

## Purpose

Enhance the global Alethe orchestration with worker specialization (Navigator, Editor, QA-Engineer, Executor) via synchronous dispatch, blast radius awareness, and constitutional check integration — without message queue infrastructure.

## Requirements

### Requirement: Configuração global obrigatória
All task routing and delegation SHALL use the global Alethe configuration. The system SHALL NOT use provider-specific or workspace-specific copies, nor directly invoke provider subagents/tools.

**Configuração global**: The system SHALL use `${XDG_CONFIG_HOME}/alethe` when XDG_CONFIG_HOME is defined; otherwise `~/.config/alethe`. The canonical skill SHALL be `~/.agents/skills/alethe`.

**Passive mode por padrão**: Alethe SHALL operate in passive mode, awaiting human approval before executing destructive actions.

**Dry-run obrigatório**: For unsolicited orchestration, dry-run SHALL be executed first.

**Rastreabilidade de briefs**: Every task SHALL have a brief linked to its originating CDU/TC.

**Proibição de commit por workers**: Alethe workers SHALL NOT commit. Commits SHALL be made by the human or a separate process after approval.

**Classificação obrigatória**: Before each dispatch, the system SHALL classify the task or subtask as `baixa`, `media`, `alta`, or `critica` and include this classification in the worker brief.

**Seleção delegada**: The caller SHALL pass description and classification; Alethe SHALL choose between Kilo `kilo-auto/free` and Junie `junie-lite` for each task, without the caller fixing provider/model.

**Delegações exclusivamente por Alethe**: Every subtask SHALL also be sent to Alethe, which SHALL select its destination independently. The system SHALL NOT invoke subagents or provider tools directly.

**Limite aninhado e espera**: The system SHALL allow at most one nested delegation layer; the parent worker SHALL await the result before proceeding. A nested worker SHALL NOT initiate another Alethe delegation.

#### Scenario: Global config enforcement
- **WHEN** a task is dispatched
- **THEN** Alethe validates global config is used, passive mode is active, dry-run runs for unsolicited orchestration, brief has CDU/TC link, classification is included, provider/model not fixed by caller, nested delegation limited to one layer

### Requirement: Worker Specialization Routing
The system SHALL route subtasks to specialized worker personas based on task type via synchronous Alethe dispatch.

#### Scenario: Navigator routing
- **WHEN** a code exploration subtask is dispatched
- **THEN** Alethe routes to the Navigator persona with code_search, go_to_definition, call_graph, impact_analysis tools

#### Scenario: Editor routing
- **WHEN** a code modification subtask is dispatched
- **THEN** Alethe routes to the Editor persona with auto_repair_editor, code_search, open_file, refactor_tools

#### Scenario: QA-Engineer routing
- **WHEN** a validation subtask is dispatched
- **THEN** Alethe routes to the QA-Engineer persona with test_executor, static_analyzer, contract_checker, mutation_tester

#### Scenario: Executor routing
- **WHEN** a test execution subtask is dispatched
- **THEN** Alethe routes to the Executor persona with sandboxed_test_runner (Testcontainers), coverage_collector

### Requirement: Blast Radius Aware Dispatch
The system SHALL enforce human approval checkpoints based on blast radius classification.

#### Scenario: HARD gate enforcement
- **WHEN** dispatching a HARD-classified task
- **THEN** Alethe enforces human approval checkpoint before worker execution

#### Scenario: SOFT gate notification
- **WHEN** dispatching a SOFT-classified task
- **THEN** Alethe records async review request and proceeds

#### Scenario: AUTO gate auto-proceed
- **WHEN** dispatching an AUTO-classified task
- **THEN** Alethe proceeds under engine policy without human intervention

### Requirement: Constitutional Check Integration
The system SHALL run constitutional checks (V_stat) as part of the validation pipeline for worker output.

#### Scenario: Constitutional validation on worker result
- **WHEN** a worker completes a subtask
- **THEN** Alethe runs constitutional checks (V_stat) on the output before returning to orchestrator

### Requirement: Heterogeneous Model Support
The system SHALL support different models for different worker roles within a single change.

#### Scenario: Model per role
- **WHEN** orchestrating a change
- **THEN** the orchestrator can specify: planner model (e.g., Gemini for planning), navigator model, editor model (e.g., Claude for code gen), QA model, executor model
