# evolution/component-wise-optimizer Specification

## Purpose

Implement Component-wise Optimization: optimizing harness components (agents, rules, skills, configs) separately with reconciliation, avoiding monolithic edits that interfere across components.

## Requirements

### Requirement: Component Isolation
The system SHALL isolate harness components with well-defined interfaces and independent optimization boundaries.

#### Scenario: Component registry
- **WHEN** harness initializes
- **THEN** it registers all components: agents (personas), rules (governance), skills (capabilities), configs (Alethe, OpenSpec, AIUP)

#### Scenario: Independent optimization
- **WHEN** optimizing a component
- **THEN** changes to one component do not require changes to others (HarnessX composable principle)

#### Scenario: Interface contracts
- **WHEN** components interact
- **THEN** they do so via explicit contracts (agent↔rule, skill↔Alethe, config↔state)

### Requirement: Separate Optimization with Reconciliation
The system SHALL optimize each component independently then reconcile into coherent harness.

#### Scenario: Agent optimization
- **WHEN** optimizing agents
- **THEN** Evaluator scores each persona independently; Evolver proposes per-agent edits

#### Scenario: Rule optimization
- **WHEN** optimizing rules
- **THEN** Evaluator checks rule coverage, conflicts, redundancy; Evolver proposes rule edits

#### Scenario: Skill optimization
- **WHEN** optimizing skills
- **THEN** Evaluator measures skill utilization, success rate; Evolver proposes skill edits

#### Scenario: Reconciliation phase
- **WHEN** all components optimized
- **THEN** reconciliation validates cross-component consistency, resolves conflicts, produces unified harness

### Requirement: Optimization Metrics per Component
The system SHALL track component-specific metrics for optimization guidance.

#### Scenario: Agent metrics
- **WHEN** measuring agents
- **THEN** metrics: task success rate, token efficiency, tool utilization, handoff quality

#### Scenario: Rule metrics
- **WHEN** measuring rules
- **THEN** metrics: coverage, false positive rate, conflict count, enforcement latency

#### Scenario: Skill metrics
- **WHEN** measuring skills
- **THEN** metrics: invocation count, success rate, context relevance, maintenance burden
