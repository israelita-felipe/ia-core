# evolution/proactive-feedback Specification

## Purpose

Implement Proactive Agent Feedback: collecting first-person feedback from agents about harness usability, pain points, and improvement suggestions during task execution.

## Requirements

### Requirement: Feedback Collection During Execution
The system SHALL collect structured feedback from agents during and after task execution.

#### Scenario: In-task feedback prompts
- **WHEN** agent completes a subtask
- **THEN** system prompts: "How well did the harness support this subtask? (1-5) What hindered/helped?"

#### Scenario: Post-task retrospective
- **WHEN** change completes
- **THEN** all participating agents submit structured retrospective: harness strengths, weaknesses, specific pain points, improvement ideas

#### Scenario: Continuous feedback stream
- **WHEN** agents execute
- **THEN** they can emit feedback events anytime via dedicated tool: `emit_harness_feedback(component, severity, description, suggestion)`

### Requirement: Feedback Structuring and Analysis
The system SHALL structure feedback for quantitative analysis and trend detection.

#### Scenario: Feedback categorization
- **WHEN** feedback received
- **THEN** it is categorized by: harness component (agent/rule/skill/config/Alethe/OpenSpec/AIUP), severity (blocker/major/minor/enhancement), type (usability/correctness/performance/gap)

#### Scenario: Aggregation and trends
- **WHEN** feedback accumulates
- **THEN** system computes: top pain points by frequency, component health scores, recurring themes, regression detection

#### Scenario: Feedback-to-evolution pipeline
- **WHEN** high-severity feedback pattern detected
- **THEN** it automatically seeds Evolver proposals in next Harness Evolution Loop iteration

### Requirement: Human-Readable Feedback Reports
The system SHALL generate actionable feedback reports for harness maintainers.

#### Scenario: Periodic feedback digest
- **WHEN** weekly/monthly
- **THEN** report generated: executive summary, top 5 improvements, agent verbatims, trend charts

#### Scenario: Change-specific feedback
- **WHEN** change completes
- **THEN** feedback report attached to change archive for traceability
