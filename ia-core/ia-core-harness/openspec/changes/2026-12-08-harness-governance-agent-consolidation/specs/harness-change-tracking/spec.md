## ADDED Requirements

### Requirement: Persist OpenSpec progress in the canonical project state
Task status, evidence, archive approval, and task-markdown synchronization MUST be stored under `state.json.change_tracking`. Workflow scripts MUST NOT require a separate root `status.json`.

#### Scenario: Update task progress
- **WHEN** a task changes status or receives evidence
- **THEN** the update is persisted in the matching change/task under `state.json.change_tracking` and synchronized with `tasks.md`

#### Scenario: Preserve unrelated project state
- **WHEN** a workflow script updates change tracking
- **THEN** all unrelated top-level fields in `state.json` remain unchanged

#### Scenario: Invalid canonical state
- **WHEN** `state.json` or its `change_tracking` section is missing or invalid
- **THEN** the script reports an error and performs no partial write