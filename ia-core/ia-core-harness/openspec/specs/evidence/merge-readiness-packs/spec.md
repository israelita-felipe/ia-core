# evidence/merge-readiness-packs Specification

## Purpose

Replace informal "PR merged" or "feels right" completion criteria with structured evidence packs demonstrating conformance to specification across five merge-readiness criteria: functional completeness, verification soundness, engineering maintainability, rationale, and auditability.

## Requirements

### Requirement: Evidence Pack Structure
The system SHALL generate a structured evidence pack for each completed task/change containing all five merge-readiness criteria.

#### Scenario: Evidence pack generated
- **WHEN** a task reaches done status with all validations passing
- **THEN** an evidence pack is generated as evidence-pack-<task>.json with all five criteria

### Requirement: Functional Completeness Evidence
The system SHALL include evidence that all acceptance criteria from the specification have been exercised.

#### Scenario: Acceptance criteria mapping
- **WHEN** evidence pack is generated
- **THEN** it includes a mapping table: spec clause → executed acceptance test → result

#### Scenario: All criteria exercised
- **WHEN** evidence pack is generated
- **THEN** it confirms 100% of acceptance criteria have at least one passing test

### Requirement: Verification Soundness Evidence
The system SHALL include evidence that the test plan is coherent and not merely green.

#### Scenario: Test plan coherence
- **WHEN** evidence pack is generated
- **THEN** it includes: test strategy rationale, coverage metrics (line/branch/condition), mutation testing score

#### Scenario: No flaky tests
- **WHEN** evidence pack is generated
- **THEN** it confirms zero flaky tests in the test suite for this change

### Requirement: Engineering Maintainability Evidence
The system SHALL include evidence of code quality: code smells, style conformance, pattern conformance.

#### Scenario: Static analysis results
- **WHEN** evidence pack is generated
- **THEN** it includes: Checkstyle/PMD/SpotBugs results, cyclomatic complexity per changed file, duplication percentage

#### Scenario: Pattern conformance
- **WHEN** evidence pack is generated
- **THEN** it confirms adherence to project patterns (ADR-001 MapStruct, ADR-015 TSID, ADR-018 Business Rule Chain, etc.)

### Requirement: Rationale Evidence
The system SHALL include a human-readable summary of the approach and trade-offs.

#### Scenario: Rationale documented
- **WHEN** evidence pack is generated
- **THEN** it includes: 3-paragraph rationale (approach, alternatives considered, trade-offs), pointers to recorded consultations

#### Scenario: Decision references
- **WHEN** evidence pack is generated
- **THEN** it links to ADRs created/updated, open questions resolved, and rejected alternatives

### Requirement: Auditability Evidence
The system SHALL include links to originating specification, rules in force, and agent trajectory.

#### Scenario: Full traceability chain
- **WHEN** evidence pack is generated
- **THEN** it includes: SPEC ↔ CODE ↔ TEST ↔ BUG traceability matrix, agent decision log, validation history

#### Scenario: Normative specifications referenced
- **WHEN** evidence pack is generated
- **THEN** it links to the exact specification version and normative specs in force at generation time

### Requirement: Evidence Pack Verification
The system SHALL verify evidence pack completeness before allowing change archival.

#### Scenario: Incomplete pack blocks archive
- **WHEN** evidence pack is missing any of the five criteria
- **THEN** archival is blocked with specific missing criteria listed

#### Scenario: Complete pack allows archive
- **WHEN** evidence pack has all five criteria with passing evidence
- **THEN** archival proceeds (pending human authorization per G-017)
