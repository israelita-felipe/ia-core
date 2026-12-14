# evolution/constrained-evolution Specification

## Purpose

Implement Constrained Evolution: guardrails ensuring harness edits are task-agnostic and generalize across changes, preventing overfitting to specific tasks.

## Requirements

### Requirement: Task-Agnostic Constraint
The system SHALL constrain harness edits to be task-agnostic (generalize across tasks, not overfit to one).

#### Scenario: Generalization check
- **WHEN** Evolver proposes edit
- **THEN** system validates: does this edit improve performance on held-out changes, not just the current one?

#### Scenario: Overfitting prevention
- **WHEN** edit is task-specific
- **THEN** system rejects or flags: "this edit appears specific to change X; generalize or reject"

#### Scenario: Abstraction enforcement
- **WHEN** edit references specific change details
- **THEN** system requires abstraction to pattern level (e.g., "blast radius gates" not "UC-075 gate")

### Requirement: Edit Scope Limitation
The system SHALL limit edit scope to prevent cascading unintended changes.

#### Scenario: Single component per edit
- **WHEN** Evolver proposes
- **THEN** edit targets exactly one component type (agent OR rule OR skill OR config)

#### Scenario: Bounded impact radius
- **WHEN** edit is proposed
- **THEN** system computes blast radius of edit; rejects if > threshold without human approval

#### Scenario: Dependency validation
- **WHEN** edit modifies component
- **THEN** system validates no downstream components break (via component dependency graph)

### Requirement: Evolution History Tracking
The system SHALL track all evolution attempts for audit and learning.

#### Scenario: Evolution ledger
- **WHEN** edit is proposed/accepted/rejected
- **THEN** ledger records: timestamp, change context, component, edit diff, evaluator scores, decision, rationale

#### Scenario: Pattern mining
- **WHEN** sufficient history accumulates
- **THEN** system mines successful edit patterns to guide future evolution
