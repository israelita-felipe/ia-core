# evolution/harness-evolution-loop Specification

## Purpose

Implement the Harness Evolution Loop: a three-agent cycle (Worker → Evaluator → Evolver) that continuously improves the agent harness by executing tasks, adversarially diagnosing failures, and proposing validated harness modifications.

## Requirements

### Requirement: Worker Agent Execution
The system SHALL provide a Worker Agent (W_H) that executes software engineering tasks using the current harness configuration.

#### Scenario: Task execution with current harness
- **WHEN** a change is initiated
- **THEN** the Worker Agent executes tasks using current agents, rules, skills, and Alethe configuration

#### Scenario: Execution trace capture
- **WHEN** Worker Agent executes
- **THEN** structured traces are captured: tool calls, decisions, context changes, validation results, agent trajectories

### Requirement: Evaluator Agent Diagnosis
The system SHALL provide an Evaluator Agent (V) that adversarially diagnoses Worker failures and scores harness effectiveness.

#### Scenario: Adversarial diagnosis
- **WHEN** Worker completes or fails a task
- **THEN** Evaluator analyzes traces, identifies failure patterns, scores harness components (1-10 per HarnessX dimension)

#### Scenario: Failure pattern extraction
- **WHEN** Evaluator diagnoses
- **THEN** it extracts: root cause, harness component involved, severity, recurrence frequency, proposed fix category

#### Scenario: Multi-dimensional scoring
- **WHEN** Evaluator scores
- **THEN** it produces scores for all 9 HarnessX dimensions: Context & State, Agent Control, Action Interfaces, Verification & Recovery, Planning & Memory, Multi-agent Coordination, Human Oversight, Evaluation & Metrics, Environment Modeling

### Requirement: Evolver Agent Modification
The system SHALL provide an Evolver Agent (E) that proposes harness modifications based on Evaluator diagnosis.

#### Scenario: Targeted harness edit
- **WHEN** Evaluator identifies failure pattern
- **THEN** Evolver proposes specific edit to agent definition, rule, skill, or Alethe config

#### Scenario: Constrained evolution
- **WHEN** Evolver proposes edit
- **THEN** edit is constrained to task-agnostic changes that generalize (Constrained Evolution principle)

#### Scenario: Component-wise proposal
- **WHEN** Evolver proposes edit
- **THEN** it targets a single harness component (agent, rule, skill, config) per proposal

#### Scenario: Regression validation
- **WHEN** Evolver proposes edit
- **THEN** it includes regression test plan: which existing changes must still pass

### Requirement: Evolution Loop Orchestration
The system SHALL orchestrate the Worker→Evaluator→Evolver cycle with configurable iterations.

#### Scenario: Iterative improvement
- **WHEN** evolution loop runs
- **THEN** it executes: Worker task → Evaluator diagnosis → Evolver proposal → validation → deploy if passes

#### Scenario: Convergence detection
- **WHEN** scores plateau across iterations
- **THEN** loop terminates and reports converged harness configuration

#### Scenario: Human approval gate
- **WHEN** Evolver proposes harness change
- **THEN** HARD gate: explicit human approval required before deploy
