# traceability/sync-matrices Specification

## Purpose

Enhance traceability synchronization with automatic link generation on validation, confidence levels, bidirectional queries, and bug traceability integration.

## Requirements

### Requirement: Rastreabilidade bidirecional AIUP ↔ OpenSpec ↔ Código ↔ Teste
The system SHALL maintain bidirectional traceability between canonical AIUP requirements (docs/use_cases/, docs/business-rules/, docs/test_cases/), OpenSpec tasks, executable tests, and production code. Domain artifacts in docs/ SHALL remain canonical; migration SHALL be a separate, explicitly approved operation.

#### Scenario: Automatic link generation on validation
- **WHEN** a candidate passes deterministic validation V(𝒮, I_i) = ⊤
- **THEN** traceability links are automatically generated mapping each realized spec element to the artifact

#### Scenario: Confidence level per link
- **WHEN** links are generated
- **THEN** each link is assigned confidence: 🟢 CONFIRMED (validator output), 🟡 INFERRED (static analysis), 🔴 GAP (no automated validation)

#### Scenario: Links persisted in traceability store
- **WHEN** links are generated
- **THEN** they are stored in a queryable traceability store alongside state.json with full metadata

### Requirement: Matrizes de impacto spec↔code
The system SHALL maintain `spec-impact-matrix.md` and `code-spec-matrix.md` updated automatically.

#### Scenario: Matrix updated on validation
- **WHEN** validation succeeds
- **THEN** both matrices are updated with new links and confidence levels

#### Scenario: Matrix includes validation evidence
- **WHEN** matrix is updated
- **THEN** it includes: validation component (V_stat/V_test/V_contract/V_arch), test case ID, artifact hash

#### Scenario: Drift detection via matrix
- **WHEN** CI runs
- **THEN** matrices are used to detect spec-code drift and report coverage gaps

### Requirement: Traceability causal de bugs (G-007)
Defects SHALL have YAML front matter traceable to spec (`SPEC ↔ CODE ↔ TEST ↔ BUG`), visual fix plan approved before change, and `DONE.md` lock on close.

#### Scenario: Bug traceability automatic
- **WHEN** a bug is recorded
- **THEN** its YAML front matter is pre-populated from traceability store links

#### Scenario: Fix plan validation
- **WHEN** a visual fix plan is proposed
- **THEN** it is validated against traceability matrix to ensure all affected elements are addressed
