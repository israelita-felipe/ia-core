# governance/coding-methodology Specification

## Purpose

Define the enhanced coding methodology governance gates with blast radius classification, closed-loop TDD, constitutional constraints, traceability by construction, and evidence-based completion criteria.

## Requirements

### Requirement: Gate 1 — Reversa: entender antes de gerar
The system SHALL enforce the Recognition → Excavation → Interpretation → Generation → Review path before any code generation.

1. **Reconhecimento:** The system SHALL confirm repository, modules, stack, entry points, worktree state, and permitted scope.
2. **Escavação:** The system SHALL read existing implementation, tests, ADRs, and documentation; trace callers/flows; and extract invariants/patterns with file and line references.
3. **Interpretação:** The system SHALL relate evidence to requirements; distinguish confirmed, inferred, and gaps; record risks and dependencies. Blocking GAP or ambiguity SHALL require human clarification before modification.
4. **Reverse-Engineer (G-006):** When existing code lacks specs in `docs/use_cases/`, the system SHALL apply the `reverse-engineer` skill to generate `docs/use_cases.puml`, `docs/use_cases/UC-XXX-*.md`, and `docs/entity_model.md` before any modification.
5. **ADRs Retroativos (G-012):** Implicit architectural decisions in existing code without ADRs in `docs/architecture/decisions/` SHALL be extracted as retroactive ADRs following Proposed → Accepted/Rejected → Superseded lifecycle.
6. **Geração:** The system SHALL implement the minimum increment satisfying the contract using the architecture and layer-specific skills.
7. **Revisão:** The system SHALL re-evaluate the entire diff against requirements, invariants, repository constraints, and executed checks.

#### Scenario: Blast radius assessment during Reconnaissance
- **WHEN** starting a new change
- **THEN** the orchestrator assesses blast radius using deterministic rules and classifies the change as HARD, SOFT, or AUTO before proceeding

#### Scenario: Constitutional check during Interpretation
- **WHEN** interpreting requirements
- **THEN** the orchestrator validates against constitutional constraints (K) and flags any conflicts

### Requirement: Gate 2 — AIUP: domínio e stack orientam o código
For new or modified behavior, the system SHALL first identify or produce canonical UC, RN, and TC in `docs/use_cases/`, `docs/business-rules/`, and `docs/test_cases/` (AIUP), in that order. The analyst SHALL use `use-case-spec`, applicable business rule skill, and `test-case`; each TC SHALL reference UC/RN and define preconditions, steps, and verifiable expected outcomes. Approval SHALL be recorded in the artifacts before proceeding.

**Especificação de UI (G-009):** Vaadin views SHALL have specs extracted via screenshots (Visor) in `docs/ui/` and design tokens in `docs/design-system/`, linked to the corresponding UC.

**Especificação de Banco de Dados (G-010):** Flyway migrations, schema, ERD, triggers, and procedures SHALL have specs in `docs/database/`, linked to persistence UCs.

**Confiança por Afirmação (G-001):** Each assertion in specs SHALL be individually marked with 🟢 CONFIRMED (file+line), 🟡 INFERRED, or 🔴 GAP. GAPs SHALL be recorded as open questions in `docs/open_questions.md`. The system SHALL generate `docs/coverage/confidence-report.md` as validation output.

Before any production code, the system SHALL execute `python3 scripts/validate_change_readiness.py <change>`; it SHALL validate OpenSpec, format, existence, approval, and AIUP artifact traceability. Failure or missing artifact SHALL block implementation.

The system SHALL consult relevant requirements, use cases/CDUs, business rules/RNs, test cases, and `docs/architecture/stack.md` in `docs/`; it SHALL use stack AIUP skills for implementation and test of each layer.

The system SHALL follow the layer order and integration documented by the stack, implementing dependencies bottom-up and tests from integration outward when the layer skill so determines. It SHALL NOT impose a generic architecture on the project.

The system SHALL derive behavior from approved requirements and cover main flows, alternatives, errors, and applicable rules. If artifacts/stack are missing, it SHALL use the appropriate AIUP activity to complete them and obtain approval before coding.

The system SHALL practice TDD **Red → Green → Refactor**: create/execute the behavior test before code whenever executable; record any technical impossibility instead of declaring TDD complete without evidence.

#### Scenario: Closed-loop TDD with budget
- **WHEN** implementing a task
- **THEN** the system runs the closed-loop TDD cycle with budget B, diagnostic feedback, and safe escalation

#### Scenario: Constitutional validation before coding
- **WHEN** validate_change_readiness.py runs
- **THEN** it includes constitutional checks (V_stat) alongside existing validations

### Requirement: Gate 3 — OpenSpec: change e tarefas de implementação
Each task SHALL have stable ID `T-NNN` and references to canonical UC/RN/TC paths in `docs/use_cases/`, `docs/business-rules/`, and `docs/test_cases/` (AIUP). The system SHALL initialize `state.json` when creating the change; before starting, record `in_progress`; upon completion, record evidence and mark checkbox done via `scripts/update_change_task.py`. Blockers/failures SHALL be recorded without marking task as done. Only the parent/orchestrator agent SHALL write progress; workers SHALL return evidence to parent. The system SHALL NEVER update only one of the two files.

**Traceabilidade Causal de Bugs (G-007):** Defects SHALL have YAML front matter traceable to spec (`SPEC ↔ CODE ↔ TEST ↔ BUG`), visual fix plan approved before change, and `DONE.md` lock on close. The system SHALL maintain the matrix in `rastreabilidade/bugs-traceability.md`.

**Estágio Físico (G-011):** The `state.json` SHALL include physical state detection of artifacts in `docs/` (`stagio_fisico` section). The next flow step SHALL be suggested based on file existence and updates, not just status metadata.

The system SHALL require approved OpenSpec change/task for behavior changes and keep progress/result synchronized with `tasks.md` and `openspec-verify-change`.

The system SHALL maintain OpenSpec as plan and control of code change. AIUP domain artifacts SHALL remain in canonical `docs/` location; the task SHALL link to them by reference, without duplicating or moving their source of truth.

#### Scenario: Traceability by construction
- **WHEN** a task completes validation
- **THEN** traceability links are automatically recorded linking spec elements to realizing artifacts

#### Scenario: Evidence pack generation
- **WHEN** a change completes all tasks
- **THEN** an evidence pack is generated with all five merge-readiness criteria

### Requirement: Gate 4 — Alethe: delegação controlada
The system SHALL route tasks and subtasks exclusively through global Alethe configuration (`${XDG_CONFIG_HOME}/alethe` or `~/.config/alethe`); it SHALL NOT invoke workers directly nor fix provider/model.

Before each dispatch, the system SHALL classify as `baixa`, `media`, `alta`, or `critica`. The brief SHALL include objective, evidence/context, paths under responsibility, acceptance criteria, validation commands, constraints, and handoff.

The system SHALL limit to one nested delegation layer. The parent agent SHALL await the result, verify diff/checks, and decide the next step. Workers SHALL NOT commit nor push.

The system SHALL perform dry-run when global Alethe rule requires it; it SHALL NOT circumvent human approval for destructive actions.

#### Scenario: Async message queue dispatch
- **WHEN** dispatching subtasks
- **THEN** tasks are published to Message Queue with Context and Request, enabling parallel worker execution

#### Scenario: Worker specialization
- **WHEN** dispatching
- **THEN** subtasks are routed to specialized workers (Navigator, Editor, QA-Engineer, Executor) based on type

#### Scenario: LLM summarizer aggregation
- **WHEN** workers complete
- **THEN** LLM summarizer condenses logs and sends summaries to orchestrator

### Requirement: Gate 5 — Checkpoints de Confirmação Humana (G-017)
Between each flow phase (`descricao → extracao_conhecimento → validacao_confianca → especificar_aup → gerar_openspec → implementar → code_review → sincronizar_rastreabilidade → aprovado`), the `state.json` SHALL record whether the checkpoint was confirmed or is pending.

The agent SHALL pause after each checkpoint and explicitly request `CONTINUE` before advancing to the next phase. Vague responses ("ok", "certo", "pode continuar") SHALL NOT be accepted as confirmation.

This checkpoint SHALL merge with the `execucao-incremental` skill incremental flow: one step at a time, persistent state, resumable, idempotent.

The `state.json` SHALL record timestamps of each checkpoint and the current phase (`fase_atual`).

#### Scenario: Blast radius gate checkpoints
- **WHEN** change crosses blast radius boundaries
- **THEN** additional human checkpoints are enforced per HARD/SOFT classification

### Requirement: Gate 6 — Evidência e revisão
The system SHALL verify global runner availability and policy before dispatch; use `python3 ~/.agents/skills/alethe/scripts/orchestrate.py` and record status, result, and worker chosen by Alethe. It SHALL NEVER substitute runner failure/absence with direct worker call.

Before closing the task, the system SHALL concisely report: artifacts/requirements used, recognition/excavation evidence, skills/layers applied, Red→Green test when executable, commands and results, limitations/gaps, and review status.

The reviewer SHALL verify these items against the diff. Absence of applicable evidence, failing test, unapproved contract, regression, or ADR/stack/Alethe violation SHALL BLOCK approval; the system SHALL correct and review again before advancing OpenSpec.

#### Scenario: Evidence pack verification
- **WHEN** reviewing a completed task
- **THEN** reviewer verifies the evidence pack against all five merge-readiness criteria

#### Scenario: Constitutional compliance verification
- **WHEN** reviewing
- **THEN** reviewer confirms all constitutional constraints are satisfied
