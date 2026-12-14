# governance/blast-radius-gates Specification

## Purpose

Define governance gates classified by blast radius (HARD/SOFT/AUTO) to ensure authority follows blast radius and reversibility, enabling autonomous changes for low-risk modifications while requiring human approval for high-impact changes.

## Requirements

### Requirement: Blast Radius Classification
The system SHALL classify every proposed change into exactly one of three blast radius categories: HARD (high blast radius, low reversibility), SOFT (medium blast radius, medium reversibility), or AUTO (low blast radius, high reversibility).

#### Scenario: Change classified as HARD
- **WHEN** a change affects root invariants, creates new container boundaries, or breaks public contracts
- **THEN** the change is classified as HARD and requires explicit human approval before merge

#### Scenario: Change classified as SOFT
- **WHEN** a change adds new component boundaries or makes additive contract changes
- **THEN** the change is classified as SOFT and requests asynchronous human review

#### Scenario: Change classified as AUTO
- **WHEN** a change modifies only internal design, performs pure refactoring within owned nodes, or adds pure additions to provides
- **THEN** the change is classified as AUTO and proceeds under engine policy without human intervention

### Requirement: Gate Enforcement
The system SHALL enforce the approval workflow corresponding to each blast radius classification.

#### Scenario: HARD gate blocks merge
- **WHEN** a HARD change reaches merge readiness
- **THEN** the system blocks merge until explicit human approval is recorded with rationale

#### Scenario: SOFT gate requests review
- **WHEN** a SOFT change reaches merge readiness
- **THEN** the system records the change as pending async review and notifies designated reviewers

#### Scenario: AUTO gate auto-approves
- **WHEN** an AUTO change passes all deterministic validators
- **THEN** the system auto-approves the change and records the approval in state.json

### Requirement: Blast Radius Detection
The system SHALL automatically detect blast radius from change characteristics using deterministic rules.

#### Scenario: Root invariant change detected
- **WHEN** a change modifies BaseEntity, TSID generation, or core ADRs
- **THEN** the system classifies the change as HARD with reason "root invariant change"

#### Scenario: Breaking contract change detected
- **WHEN** a change removes or modifies fields in public APIs, DTOs, or entity contracts
- **THEN** the system classifies the change as HARD with reason "breaking contract change"

#### Scenario: Additive contract change detected
- **WHEN** a change adds new fields to DTOs, new endpoints, or new optional parameters
- **THEN** the system classifies the change as SOFT with reason "additive contract change"

#### Scenario: Internal refactoring detected
- **WHEN** a change only modifies private implementation, formatting, or internal logic without contract impact
- **THEN** the system classifies the change as AUTO with reason "internal refactoring"

### Requirement: Consumer Impact Analysis
The system SHALL identify all consumers of a changed contract and report which consumers mention the removed/changed elements.

#### Scenario: Consumer analysis for HARD change
- **WHEN** a HARD change is proposed
- **THEN** the system lists all dependent nodes, which mention the changed elements, and what evidence was recorded against the old contract

#### Scenario: Consumer analysis for SOFT change
- **WHEN** a SOFT change is proposed
- **THEN** the system lists affected consumers and confirms additive-only impact

### Requirement: Protected Boundaries
The system SHALL allow declaring protected boundaries that make every breaking change HARD regardless of dependency graph.

#### Scenario: Protected boundary declared
- **WHEN** a node or subtree is declared protected (e.g., CLI, API, file format boundaries)
- **THEN** any breaking change to that boundary is classified as HARD even with no internal consumers
