# validation/closed-loop-tdd Specification

## Purpose

Implement a closed-loop TDD cycle with deterministic validator, budget-bounded generation iterations, automatic diagnostic feedback, and safe escalation to human governance when budget is exhausted.

## Requirements

### Requirement: Deterministic Validator Components
The system SHALL decompose validation into four deterministic components: static analysis (V_stat), test execution (V_test), contract checking (V_contract), and architectural conformance (V_arch).

#### Scenario: Static analysis validation
- **WHEN** a candidate implementation is validated
- **THEN** V_stat applies static analysis and constitutional checks against K (security, privacy, regulatory rules)

#### Scenario: Test execution validation
- **WHEN** a candidate implementation is validated
- **THEN** V_test executes test suites derived from F (functional obligations), including specification-derived augmentation

#### Scenario: Contract checking validation
- **WHEN** a candidate implementation is validated
- **THEN** V_contract checks interface contracts and invokes proof obligations where formal semantics exist

#### Scenario: Architectural conformance validation
- **WHEN** a candidate implementation is validated
- **THEN** V_arch checks dependency and module boundary conformance against Σ (architectural structure)

### Requirement: Budget-Bounded Generation Loop
The system SHALL bound generation attempts by a configurable budget B, preventing infinite loops.

#### Scenario: Loop respects budget
- **WHEN** the generator produces candidates
- **THEN** the loop terminates after B iterations maximum

#### Scenario: Budget configurable per task complexity
- **WHEN** a task is classified
- **THEN** budget B is set proportionally (baixa=3, media=5, alta=10, critica=15)

### Requirement: Diagnostic Feedback Loop
The system SHALL feed validation diagnostics back as corrective context for the next generation iteration.

#### Scenario: Failed validation produces diagnostics
- **WHEN** V(𝒮, I_i) = ⊥ (validation fails)
- **THEN** diagnostics(r) are added to context C for the next iteration

#### Scenario: Diagnostics include specific failures
- **WHEN** diagnostics are generated
- **THEN** they include which V component failed, specific rule violated, and location in candidate

### Requirement: Safe Escalation to Governance
The system SHALL escalate to human governance when budget is exhausted, never silently lowering the validation bar.

#### Scenario: Budget exhaustion escalates
- **WHEN** B iterations complete without V(𝒮, I_i) = ⊤
- **THEN** the system escalates to governance layer with full history of candidates and diagnostics

#### Scenario: Governance options presented
- **WHEN** escalation occurs
- **THEN** human can: revise specification 𝒮, decompose the task, or implement manually

### Requirement: Traceability Link Recording
The system SHALL record traceability links between specification elements and realizing artifacts upon successful validation.

#### Scenario: Links recorded on success
- **WHEN** V(𝒮, I_i) = ⊤
- **THEN** traceability links T ← T ∪ {(e, I_i) : e ∈ elem(𝒮) realized by I_i} are recorded

#### Scenario: Links include spec element mapping
- **WHEN** links are recorded
- **THEN** each link maps a specific spec element (requirement, scenario, rule) to the artifact
