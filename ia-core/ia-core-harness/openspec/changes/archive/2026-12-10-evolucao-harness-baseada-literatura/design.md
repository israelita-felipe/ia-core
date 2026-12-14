# Design

## Context

See proposal.md for motivation. The ia-core-harness currently operates at Spec-Anchored tier with implicit governance gates (G-001 to G-017), synchronous Alethe dispatch, after-the-fact traceability matrices, and informal completion criteria. This design evolves the harness to incorporate state-of-the-art patterns from HyperAgent, MASAI, SGRM, Spec Growth Engine, Gated Spec-Driven Workflow, Agentic SE Pillars (arXiv 2023-2026) **and Agent Harnesses 2024-2026 (Harnesses That Improve Themselves, The Last Harness You'll Ever Build, HarnessCompass, HarnessX, Harmony Harness, Self-Harness, Code as Agent Harness)**.

Current state:
- 37 modules analyzed, 22 CONFIRMED business rules, 11 retroactive ADRs
- 8 personas defined (Orquestrador, Explorador, Extrator, Validador, Analista, Gerador OpenSpec, Codificador, CodeReview, Arquiteto, Sincronizador)
- Alethe global config with passive mode, dry-run, synchronous sequential dispatch
- state.json schema v1 with change_tracking, personas, fluxo, checkpoints, stagio_fisico
- Validation scripts: validate_change_readiness.py, validate_engineering_governance.py, detect_estado_fisico.py
- OpenSpec changes: 3 archived, 1 active (revisao-tradutor-ia-core)

## Goals / Non-Goals

**Goals:**
1. Implement Blast Radius Gates (HARD/SOFT/AUTO) with deterministic classification
2. **Add Worker Specialization via synchronous Alethe dispatch (Navigator, Editor, QA-Engineer, Executor)**
3. Implement Closed-Loop TDD with budget-bounded generation, diagnostic feedback, and safe escalation
4. Add Constitutional Constraints (V_stat) for security/privacy/regulatory compliance
5. Achieve Traceability By Construction: automatic links on validation success
6. Replace informal completion with Evidence Packs (5 merge-readiness criteria)
7. Provide Sandboxed Executor with Testcontainers/Docker isolation
8. Implement Harness Evolution Loop (Worker→Evaluator→Evolver) and Meta-Evolution Loop (Λ^(best))
9. Maintain backward compatibility for existing changes and scripts

**Non-Goals:**
- Spec-as-Source migration (remains Spec-Anchored tier)
- New ADR authoring workflow (uses existing AIUP workflow)
- Multi-repository support (single repo only)
- **Message Queue infrastructure (Redis/Kafka), Dynamic Code Graph, LLM Summarizer**

## Decisions

### 1. Blast Radius Classification Engine
**Decision**: Implement deterministic classification in `scripts/blast_radius.py` using AST analysis and dependency graph.
**Rationale**: Spec Growth Engine proves blast radius + reversibility is the correct governance principle. Deterministic rules avoid LLM subjectivity.
**Alternatives**: LLM-based classification (rejected: non-deterministic, hard to audit); manual classification (rejected: doesn't scale)

### 2. Worker Specialization via Synchronous Alethe Dispatch
**Decision**: Four specialized worker personas routed synchronously via Alethe global:
- Navigator: code_search, go_to_definition, call_graph, impact_analysis
- Editor: auto_repair_editor, code_search, open_file, refactor_tools
- QA-Engineer: test_executor, static_analyzer, contract_checker, mutation_tester
- Executor: sandboxed_test_runner (Testcontainers), coverage_collector
**Rationale**: MASAI and HyperAgent show specialization outperforms generalist agents. Synchronous Alethe dispatch maintains simplicity (no message queue infrastructure) while enabling role-based tool isolation. Sequential dispatch with context passing enables effective handoffs.
**Alternatives**: Async Message Queue with Redis (rejected: operational complexity, not needed for current scale); single generalist worker (rejected: context pollution, lower performance)

### 3. Closed-Loop TDD Validator
**Decision**: Decompose validator into four deterministic components (V_stat, V_test, V_contract, V_arch) per SGRM.
- V_stat: Checkstyle/PMD/SpotBugs + constitutional checks (scripts/constitutional_check.py)
- V_test: JUnit 5 + Testcontainers + mutation testing (PIT)
- V_contract: springdoc-openapi validation + ArchUnit for architecture rules
- V_arch: ArchUnit + dependency graph validation
**Rationale**: SGRM proves monotone validator improvement tightens guarantees without touching generator. Component separation enables incremental improvement.
**Alternatives**: Single monolithic validator (rejected: hard to maintain, all-or-nothing)

### 4. Constitutional Constraints Catalog
**Decision**: Versioned YAML catalog at `docs/constitutional/constraints.yaml` with metadata (source, severity, checkable, implementation).
**Rationale**: Constitutional SDD paper shows mechanical enforcement of CWE/regulation/policy constraints is essential for security by construction.
**Alternatives**: Hardcoded in validator (rejected: not versioned, not auditable); ADR-based (rejected: ADRs are for architecture, not operational constraints)

### 5. Traceability By Construction
**Decision**: Extend `scripts/update_change_task.py` and validator to auto-generate links on V(𝒮, I_i)=⊤. Store in `state.json.traceability_links` and SQLite for queries.
**Rationale**: SGRM inverts traceability economics: links become byproduct of validation, not after-the-fact reconstruction.
**Alternatives**: Post-hoc analysis (rejected: current approach, expensive, incomplete); Git history mining (rejected: semantic gap)

### 6. Evidence Packs
**Decision**: Generate `evidence-pack-<task>.json` with five criteria per Hassan et al. 2025:
1. Functional Completeness: spec clause → acceptance test mapping
2. Verification Soundness: test strategy, coverage, mutation score
3. Engineering Maintainability: static analysis, complexity, pattern conformance
4. Rationale: 3-paragraph summary + decision references
5. Auditability: SPEC↔CODE↔TEST↔BUG matrix + agent trajectory
**Rationale**: Spec-Driven for Agentic SE paper shows evidence packs scale to agent volumes where PR review doesn't.
**Alternatives**: Markdown reports (rejected: not machine-verifiable); CI logs only (rejected: missing rationale/auditability)

### 7. Sandboxed Executor
**Decision**: Testcontainers-based executor with per-test containers, non-root, network isolation, secret scanning.
**Rationale**: AutoDev proves Docker isolation enables safe autonomous execution. Testcontainers integrates with existing Maven/JUnit stack.
**Alternatives**: Shared test database (rejected: flaky, not isolated); VM-based (rejected: slow, heavy)

### 8. State Schema v2
**Decision**: Bump state.json schema_version to 2 with new sections:
- blast_radius_gates: per-task classification, gate status, approval records
- evidence_packs: per-task pack paths, criteria status
- loop_budget: per-task budget, iterations used, diagnostics history, escalation status
- harness_evolution: evolution ledger, blueprint, feedback, benchmark results
**Rationale**: Clean migration path; old fields preserved for compatibility.
**Alternatives**: New file (rejected: fragmentation); in-place v1 extension (rejected: breaking changes)

### 10. Harness Evolution Loop + Meta-Evolution
**Decision**: Implement Worker→Evaluator→Evolver loop for continuous harness improvement, plus Meta-Evolution learning Λ^(best) across changes.
- Worker: executes change with current harness, captures structured traces
- Evaluator: adversarial diagnosis, 9-dimension HarnessX scoring, failure pattern extraction
- Evolver: targeted edits with constrained evolution, substitution algebra, regression validation, HARD gate
- Meta-Evolution: blueprint learning across diverse changes, Pareto frontier optimization, cross-project transfer
**Rationale**: Harnesses That Improve Themselves, The Last Harness, HarnessCompass, HarnessX, Harmony Harness prove self-improving harnesses achieve significant gains (+12-44% on benchmarks) and eliminate manual harness engineering.
**Alternatives**: Manual harness evolution (rejected: doesn't scale, inconsistent); monolithic edits (rejected: component interference)

## Risks / Trade-offs

| Risk | Mitigation |
|------|------------|
| Worker specialization increases persona count | Reuse existing personas where possible; Navigator≈Explorador, Editor≈Codificador worker mode |
| Constitutional checks may have false positives | Start with warning mode; promote to blocking after calibration |
| Traceability auto-generation may create noise | Confidence levels (CONFIRMED/INFERRED/GAP) filter signal from noise |
| Evidence packs increase completion overhead | Generate automatically from existing artifacts; only rationale needs human input |
| Sandboxed executor slows test execution | Container pooling + parallelism; cache base images |
| ACE/AEE APIs without UI limit immediate value | APIs enable CLI tools and scripts; UI is separate change |
| Schema v2 migration breaks existing tooling | Provide migration script; run validate_change_readiness on all archived changes |
| Harness Evolution Loop adds complexity | Start with single change type; expand after validation; HARD gate ensures human control |

## Migration Plan

1. **Phase 1 (Core Infrastructure)**: blast_radius.py, constitutional_check.py, validator.py, state.json v2 migration
2. **Phase 2 (Worker Specialization)**: Navigator/Editor/QA/Executor personas, Alethe routing updates, blast radius dispatch
3. **Phase 3 (Closed-Loop TDD)**: validator components, loop budget, diagnostic feedback, escalation
4. **Phase 4 (Traceability + Evidence)**: auto-links, evidence pack generator, CI integration
5. **Phase 5 (Executor + Sandbox)**: Testcontainers executor, security baseline, parallel pool
6. **Phase 6 (Harness Evolution)**: Worker→Evaluator→Evolver loop, meta-evolution, component optimizer, verifier, benchmark
7. **Phase 7 (Validation + Docs)**: validate all archived changes against new gates, update AGENTS.md, ADRs

Rollback: Each phase is independently reversible via git. state.json v2 migration script includes downgrade path.

## Open Questions

1. **Constitutional Constraint Sources**: Which CWE classes, regulations (LGPD, GDPR), and org policies to include initially?
2. **Mutation Testing Budget**: PIT mutation testing adds significant time; what's acceptable budget per task complexity?
3. **Cross-Change Traceability**: Should traceability links span archived changes? (Proposal: yes, for impact analysis)
4. **Harness Evolution Trigger**: What triggers evolution loop — scheduled, on-change, or manual? (Proposal: on-change for HARD/SOFT changes)
5. **Blueprint Initialization**: How to initialize Λ⁰ for meta-evolution? (Proposal: extract from current harness state)