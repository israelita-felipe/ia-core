# evolution/harness-benchmark Specification

## Purpose

Implement Harness Benchmark Suite: standardized benchmarks (ia-core-harness-bench) for evaluating harness quality across dimensions, enabling measurement-driven evolution and comparison.

## Requirements

### Requirement: Benchmark Categories
The system SHALL define benchmarks across all HarnessX dimensions and key quality attributes.

#### Scenario: Functional correctness benchmarks
- **WHEN** benchmark runs
- **THEN** it measures: change completion rate, task success rate, AIUP artifact quality, OpenSpec validation pass rate

#### Scenario: Efficiency benchmarks
- **WHEN** benchmark runs
- **THEN** it measures: token usage per change, wall-clock time per phase, Alethe dispatch latency, validator throughput

#### Scenario: Quality benchmarks
- **WHEN** benchmark runs
- **THEN** it measures: evidence pack completeness, traceability coverage, confidence distribution, constitutional compliance rate

#### Scenario: Safety benchmarks
- **WHEN** benchmark runs
- **THEN** it measures: blast radius classification accuracy, HARD gate enforcement, human approval compliance, rollback success

#### Scenario: Usability benchmarks
- **WHEN** benchmark runs
- **THEN** it measures: agent feedback scores, onboarding time, error recovery time, documentation completeness

### Requirement: Benchmark Scenarios
The system SHALL provide standardized change scenarios for benchmarking.

#### Scenario: Scenario catalog
- **WHEN** benchmark initializes
- **THEN** it loads scenarios: security review, i18n refactor, LLM feature, scheduling feature, communication feature, multi-module change, legacy migration

#### Scenario: Scenario diversity
- **WHEN** scenarios designed
- **THEN** they span: different blast radius (HARD/SOFT/AUTO), different layers (model/service/rest/view), different complexity (baixa/media/alta/critica)

#### Scenario: Ground truth
- **WHEN** scenarios defined
- **THEN** each has: expected artifacts, expected validation results, expected evidence pack criteria, known failure modes

### Requirement: Benchmark Execution and Reporting
The system SHALL execute benchmarks reproducibly and generate comparative reports.

#### Scenario: Automated execution
- **WHEN** benchmark triggered
- **THEN** it runs: harness setup → scenario execution → metric collection → report generation

#### Scenario: Baseline comparison
- **WHEN** benchmark completes
- **THEN** report compares: current harness vs. previous version vs. Λ^(best) baseline

#### Scenario: Regression detection
- **WHEN** metric degrades > threshold
- **THEN** alert generated; blocks harness deploy until investigated

#### Scenario: Leaderboard
- **WHEN** multiple harness versions benchmarked
- **THEN** leaderboard maintained: rank by composite score, show Pareto frontier
