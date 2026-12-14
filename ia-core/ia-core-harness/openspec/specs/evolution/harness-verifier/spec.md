# evolution/harness-verifier Specification

## Purpose

Implement Harness Verifier: automated pre-stop verifiers, auto-repair routing, and regression suite for harness changes, ensuring harness modifications don't break existing capabilities.

## Requirements

### Requirement: Pre-Stop Verifiers
The system SHALL run automated verifiers before allowing harness changes to deploy.

#### Scenario: Syntax and structure validation
- **WHEN** harness edit proposed
- **THEN** verifiers check: YAML/JSON syntax, schema compliance, required fields, cross-references

#### Scenario: Semantic validation
- **WHEN** harness edit proposed
- **THEN** verifiers check: agent references exist, skill dependencies resolved, rule IDs valid, config keys defined

#### Scenario: Behavioral validation
- **WHEN** harness edit proposed
- **THEN** verifiers run: smoke tests on core workflows (change init, task exec, validation, archive)

#### Scenario: Gate enforcement
- **WHEN** any verifier fails
- **THEN** deployment blocked with specific failure report; no bypass without human HARD approval

### Requirement: Auto-Repair Routing
The system SHALL automatically route common harness failures to repair procedures.

#### Scenario: Common failure patterns
- **WHEN** verifier detects known pattern
- **THEN** system suggests/applies auto-repair: missing import, version mismatch, deprecated API, config drift

#### Scenario: Repair validation
- **WHEN** auto-repair applied
- **THEN** verifiers re-run; if pass, repair accepted; if fail, escalated to human

#### Scenario: Repair history
- **WHEN** auto-repair executed
- **THEN** logged in evolution ledger with before/after diff

### Requirement: Regression Suite for Harness Changes
The system SHALL maintain a dedicated regression test suite for harness components.

#### Scenario: Test categories
- **WHEN** regression suite runs
- **THEN** it covers: agent sync correctness, Alethe routing, OpenSpec workflow, AIUP validation, state.json persistence, skill execution, persona projection

#### Scenario: Change-specific regression
- **WHEN** harness edit targets component X
- **THEN** regression suite runs focused tests for X + integration tests for dependent components

#### Scenario: CI integration
- **WHEN** harness change proposed
- **THEN** regression suite runs in CI; must pass for merge; results in evidence pack

#### Scenario: Performance regression
- **WHEN** regression suite runs
- **THEN** it includes: sync time, validation latency, Alethe dispatch overhead, memory footprint
