# validation/change-readiness Specification

## Purpose

Enhance change readiness validation with blast radius classification, constitutional checks, loop budget validation, evidence pack readiness, and state.json v2 synchronization.

## Requirements

### Requirement: Validação OpenSpec + AIUP pré-requisito
Before any production code, the system SHALL execute `python3 scripts/validate_change_readiness.py <change>`; it SHALL validate OpenSpec, format, existence, approval, and AIUP artifact traceability. Failure or missing artifact SHALL block implementation.

#### Scenario: Blast radius validation
- **WHEN** validate_change_readiness.py runs
- **THEN** it validates the change has a blast radius classification (HARD/SOFT/AUTO) recorded in state.json

#### Scenario: Constitutional checks validation
- **WHEN** validate_change_readiness.py runs
- **THEN** it runs constitutional checks (V_stat) against the change's proposed modifications

#### Scenario: Loop budget validation
- **WHEN** validate_change_readiness.py runs
- **THEN** it validates the task has a loop budget B configured per complexity classification

#### Scenario: Evidence pack readiness
- **WHEN** validate_change_readiness.py runs for a completing change
- **THEN** it validates all five merge-readiness criteria evidence is present or planned

### Requirement: Validação de tasks.md
Tasks SHALL have stable ID `T-NNN`, reference at least one UC, RN, and TC AIUP, point to canonical paths in `docs/`, and have approved AIUP artifacts with valid format.

#### Scenario: Task blast radius annotation
- **WHEN** a task is created
- **THEN** it includes blast radius classification and expected gate (HARD/SOFT/AUTO)

#### Scenario: Task evidence pack reference
- **WHEN** a task is created
- **THEN** it references the evidence pack template for its completion criteria

### Requirement: Sincronização state.json ↔ tasks.md
The `state.json.change_tracking` SHALL mirror `tasks.md`: same active_change, same task IDs, consistent status, evidence recorded for done tasks, markdown_sync=true.

#### Scenario: Blast radius gates in state.json
- **WHEN** state.json is updated
- **THEN** it includes blast_radius_gates section with per-task classification and approval status

#### Scenario: Evidence packs in state.json
- **WHEN** state.json is updated
- **THEN** it includes evidence_packs section with per-task evidence pack paths and criteria status

#### Scenario: Loop budget tracking
- **WHEN** state.json is updated during implementation
- **THEN** it tracks loop iterations, diagnostics, and escalation status per task
