# evolution/meta-evolution-loop Specification

## Purpose

Implement the Meta-Evolution Loop: learning an optimal harness blueprint Λ^(best) = (W_H, H⁰, V, E) across diverse tasks, enabling rapid harness convergence on ANY new change without human harness engineering.

## Requirements

### Requirement: Blueprint Representation
The system SHALL represent the harness blueprint Λ as a composable, versioned object with substitution algebra (HarnessX).

#### Scenario: Blueprint components
- **WHEN** blueprint is defined
- **THEN** it includes: Worker Agent config (W_H), Initial Harness H⁰, Evaluator Agent config (V), Evolver Agent config (E)

#### Scenario: Substitution algebra
- **WHEN** blueprint is modified
- **THEN** changes are expressed as component substitutions with formal composition rules

#### Scenario: Blueprint versioning
- **WHEN** blueprint evolves
- **THEN** each version is immutable and traceable with full lineage

### Requirement: Cross-Task Learning
The system SHALL learn from multiple diverse changes to converge on Λ^(best).

#### Scenario: Diverse task exposure
- **WHEN** meta-evolution runs
- **THEN** it samples changes from different domains (security, i18n, LLM, scheduling, communication, etc.)

#### Scenario: Shared replay buffer
- **WHEN** harness and model co-evolve
- **THEN** experiences are stored in shared replay buffer for joint optimization (HarnessX co-evolution)

#### Scenario: Pareto frontier optimization
- **WHEN** optimizing blueprint
- **THEN** it maintains Pareto frontier across objectives: accuracy, cost, latency, safety (Harmony multi-objective)

#### Scenario: Rapid convergence
- **WHEN** new change arrives
- **THEN** harness initializes from Λ^(best) and converges in minimal iterations

### Requirement: Blueprint Persistence and Transfer
The system SHALL persist learned blueprints and enable transfer across projects.

#### Scenario: Blueprint serialization
- **WHEN** meta-evolution completes cycle
- **THEN** Λ^(best) is serialized to `docs/architecture/harness-blueprint.yaml` with metadata

#### Scenario: Cross-project transfer
- **WHEN** new project adopts harness
- **THEN** it can import Λ^(best) as starting point, avoiding cold-start
