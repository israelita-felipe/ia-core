# Proposal

## Why

O ia-core-harness atingiu maturidade operacional (28 tasks concluídas, 3 changes arquivadas, health check passando), mas sua arquitetura de orquestração multi-agente, governança de gates e rastreabilidade ainda não refletem o estado da arte em SDD (Specification-Driven Development) e agentic software engineering conforme identificado na revisão de literatura arXiv 2023-2026 (HyperAgent, MASAI, SGRM, Spec Growth Engine, Gated Spec-Driven Workflow, Agentic SE Pillars) **e na revisão especializada de Agent Harnesses 2024-2026 (Harnesses That Improve Themselves, The Last Harness You'll Ever Build, HarnessCompass, HarnessX, Harmony Harness, Self-Harness, Code as Agent Harness)**.

Gaps críticos identificados:
1. **Arquitetura de agentes**: Ausência de especialização Navigator/Editor/QA-Executor (HyperAgent/MASAI) — melhoria via personas especializadas, não message queue
2. **Governança de gates**: Gates implícitos (G-001 a G-017) sem classificação explícita por blast radius HARD/SOFT/AUTO (Spec Growth Engine)
3. **Closed-loop generation**: TDD manual sem budget explícito, diagnostics automáticos nem escalation estruturada (SGRM Algorithm 1)
4. **Rastreabilidade**: Ainda after-the-fact (matrizes pós-implementação) em vez de by-construction (SGRM)
5. **Executor dedicado**: Falta sandbox isolado para execução de testes (AutoDev/Testcontainers)
6. **Evidence packs**: Evidência atual dispersa em state.json/tasks.md sem estrutura de Merge-Readiness Packs (5 critérios)
7. **Harness Evolution Loop**: Ausência de loop automático Worker→Evaluator→Evolution para auto-melhoria do próprio harness (Harnesses That Improve Themselves, The Last Harness)
8. **Meta-Evolution Loop**: Não aprende blueprint Λ^(best) across tasks; cada change recomeça do zero (The Last Harness)
9. **Component-wise Optimization**: Harness evoluído como monolito; mudanças em agents/rules/skills interferem entre si (HarnessCompass, Harmony)
10. **Constrained Evolution**: Sem guardrails para garantir task-agnostic changes que generalizam (HarnessCompass, Self-Harness)
11. **Proactive Agent Feedback**: Agentes não reportam "como o harness me ajudou/atrapalhou" em primeira pessoa (HarnessCompass)
12. **Automated Verification/Recovery**: Sem pre-stop verifiers, auto-repair, regression suite para mudanças no harness (Harnesses That Improve Themselves)
13. **Benchmark Suite**: Não há SWE-bench-like para avaliar qualidade do harness (todos papers usam benchmarks)

Esta change propõe evoluir o harness para **Spec-Anchored Tier 2** com path para **Spec-As-Source**, adotando governança por blast radius, loop fechado com validator determinístico, rastreabilidade automática, **e capacidades de auto-evolução do harness (Harness Evolution Loop + Meta-Evolution)**, **sem introduzir message queue externa nem grafo de dependências dinâmico** — a orquestração permanece síncrona via Alethe global, com especialização de workers via personas dedicadas.

## What Changes

### Novas Capacidades (New Capabilities)
- **governance/blast-radius-gates**: Classificação HARD/SOFT/AUTO de mudanças por blast radius e reversibilidade
- **orchestration/worker-specialization**: Personas especializadas (Navigator, Editor, QA-Engineer, Executor) via Alethe global síncrono
- **validation/closed-loop-tdd**: Loop TDD com budget, diagnostics automáticos e escalation governança
- **validation/constitutional-checks**: Constitutional constraints (security, privacy, regulatory) automáticas
- **traceability/by-construction**: Links spec→test→code registrados automaticamente no momento da validação
- **evidence/merge-readiness-packs**: Evidence packs estruturados (5 critérios) para auditoria
- **execution/sandboxed-executor**: Executor dedicado com Testcontainers/Docker para isolamento
- **evolution/harness-evolution-loop**: Loop Worker→Evaluator→Evolution para auto-melhoria contínua do harness
- **evolution/meta-evolution-loop**: Meta-evolução aprendendo blueprint Λ^(best) across diverse tasks
- **evolution/component-wise-optimizer**: Otimização componente-a-componente com reconciliação (HarnessCompass, Harmony)
- **evolution/constrained-evolution**: Guardrails para mudanças task-agnostic que generalizam
- **evolution/proactive-feedback**: Coleta de feedback em primeira pessoa dos agentes sobre o harness
- **evolution/harness-verifier**: Pre-stop verifiers automatizados, auto-repair routing, regression suite para harness
- **evolution/harness-benchmark**: Suite de benchmarks internos (ia-core-harness-bench) para avaliar qualidade do harness

### Capacidades Modificadas (Modified Capabilities)
- **governance/coding-methodology**: Adicionar classificação HARD/SOFT/AUTO aos gates G-001 a G-017
- **orchestration/alethe-global**: Suportar worker specialization via personas (Navigator/Editor/QA/Executor) — síncrono
- **validation/change-readiness**: Integrar blast-radius gates, constitutional checks, loop budget
- **traceability/sync-matrices**: Migrar de pós-facto para by-construction (auto-link no validator)
- **personas/codificador**: Especializar em Orquestrador; criar personas Navigator, Editor, QA-Engineer, Executor
- **evolution/harness-evolution**: Migrar de evolução manual para sistemática via loops automatizados

### Remoções/Refatorações
- **BREAKING**: `coding-methodology-governance.md` será reestruturado com seção explícita de Blast Radius Gates
- **BREAKING**: `state.json` schema_version bump para 2 (nova seção `blast_radius_gates`, `evidence_packs`, `loop_budget`, `ace_aee`, `harness_evolution`)
- Refatoração de `update_change_task.py` para registrar traceability links automaticamente
- Refatoração de `validate_change_readiness.py` para validar blast radius, constitutional checks, loop budget
- **REMOVIDO**: `orchestration/async-message-queue` e `orchestration/dynamic-code-graph` — não serão implementados

## Capabilities

### New Capabilities
- `governance/blast-radius-gates`: Classificação de mudanças por blast radius (HARD/SOFT/AUTO) com aprovação correspondente
- `orchestration/worker-specialization`: Personas especializadas (Navigator, Editor, QA-Engineer, Executor) via Alethe global síncrono
- `validation/closed-loop-tdd`: Loop TDD automatizado com budget, diagnostics corretivos e escalation para governança
- `validation/constitutional-checks`: Constitutional constraints automáticas (security, privacy, regulatory) no validator
- `traceability/by-construction`: Rastreabilidade automática spec→test→code registrada no momento da validação
- `evidence/merge-readiness-packs`: Evidence packs estruturados com 5 critérios (functional completeness, verification soundness, engineering maintainability, rationale, auditability)
- `execution/sandboxed-executor`: Executor dedicado com Testcontainers/Docker para execução isolada de testes
- `evolution/harness-evolution-loop`: Loop automático Worker→Evaluator→Evolution para auto-melhoria contínua do harness
- `evolution/meta-evolution-loop`: Meta-evolução aprendendo blueprint Λ^(best) across diverse changes
- `evolution/component-wise-optimizer`: Otimização componente-a-componente com reconciliação
- `evolution/constrained-evolution`: Guardrails para mudanças task-agnostic que generalizam
- `evolution/proactive-feedback`: Coleta de feedback em primeira pessoa dos agentes sobre o harness
- `evolution/harness-verifier`: Pre-stop verifiers, auto-repair, regression suite para mudanças no harness
- `evolution/harness-benchmark`: Suite de benchmarks internos para avaliar qualidade do harness

### Modified Capabilities
- `governance/coding-methodology`: Adicionar classificação explícita HARD/SOFT/AUTO por blast radius aos gates existentes
- `orchestration/alethe-global`: Suportar worker specialization (Navigator/Editor/QA/Executor) via Alethe global síncrono
- `validation/change-readiness`: Validar blast radius gates, constitutional checks, loop budget
- `traceability/sync-matrices`: Migrar sincronização pós-facto para registro automático no validator
- `personas/codificador`: Especializar como Orquestrador; novas personas Navigator, Editor, QA-Engineer, Executor
- `evolution/harness-evolution`: Migrar de evolução manual para sistemática via loops automatizados

## Impact

### Código Afetado
- `.agents/rules/coding-methodology-governance.md` - Reestruturação completa com Blast Radius Gates + Harness Evolution
- `.agents/HARNESS.md` - Atualização de inventário e roteamento
- `scripts/validate_change_readiness.py` - Novas validações: blast radius, constitutional checks, loop budget, harness evolution
- `scripts/update_change_task.py` - Auto-registro de traceability links, evidence packs
- `scripts/detect_estado_fisico.py` - Integração com nova arquitetura
- `state.json` - Schema v2: `blast_radius_gates`, `evidence_packs`, `loop_budget`, `harness_evolution`
- `.agents/skills/alethe/` - Worker specialization (sem message queue)
- `.agents/skills/openspec-aup-cycle/` - Integração com novos gates e loop fechado
- `.agents/skills/openspec-implementation-cycle/` - TDD loop com budget e diagnostics

### Novos Arquivos
- `.agents/agents/navigator.md` - Persona Navigator (code search, call graph)
- `.agents/agents/editor.md` - Persona Editor (code gen, refactor, TDD)
- `.agents/agents/qa-engineer.md` - Persona QA Engineer (test exec, static analysis, gate check)
- `.agents/agents/executor.md` - Persona Executor (sandboxed test execution)
- `.agents/agents/harness-evaluator.md` - Persona Harness Evaluator (adversarial diagnosis, scoring)
- `.agents/agents/harness-evolver.md` - Persona Harness Evolver (modifica harness baseado no histórico)
- `scripts/validator.py` - Validator determinístico (V_stat, V_test, V_contract, V_arch)
- `scripts/constitutional_check.py` - Constitutional constraints automáticas
- `scripts/file_inventory_check.py` - File-inventory check para undeclared changes
- `scripts/evidence_pack.py` - Generator de Merge-Readiness Packs
- `scripts/harness_evolution_loop.py` - Worker→Evaluator→Evolution loop para harness
- `scripts/meta_evolution.py` - Meta-evolution learning blueprint across tasks
- `scripts/component_optimizer.py` - Component-wise optimization with reconciliation
- `scripts/constrained_evolution.py` - Guardrails for task-agnostic changes
- `scripts/proactive_feedback.py` - First-person agent feedback collection
- `scripts/harness_verifier.py` - Pre-stop verifiers, auto-repair, regression suite
- `scripts/harness_benchmark.py` - Internal benchmark suite runner
- `templates/gate-checklists/` - Templates HARD/SOFT/AUTO checklists
- `templates/loop-script/` - LoopScript templates para SOPs declarativas
- `templates/harness-evolution/` - Templates para harness evolution loops
- `docs/architecture/sgrm-model.md` - Modelo formal Spec=(F,Q,K,Σ), Generator, Validator, Governance
- `docs/architecture/harness-evolution-model.md` - Modelo formal Harness Evolution Loop + Meta-Evolution

### ADRs Novos/Atualizados
- ADR novo: Blast Radius Gates Governance
- ADR novo: Closed-Loop TDD with Budget
- ADR novo: Traceability By Construction
- ADR novo: Constitutional Constraints in Validator
- ADR novo: Harness Evolution Loop (Worker→Evaluator→Evolution)
- ADR novo: Meta-Evolution Loop (Blueprint Learning Across Tasks)
- ADR novo: Component-wise Optimization with Constrained Evolution
- ADR novo: Proactive Agent Feedback for Harness Improvement
- ADR novo: Harness Verifier (Pre-stop Verifiers, Auto-repair, Regression)
- ADR novo: Harness Benchmark Suite
- Atualização: ADR-066 (OpenSpec) para integrar blast radius

### Dependências
- Testcontainers (já presente) para sandboxed executor
- SQLite (já presente) para persistence
- **REMOVIDO**: LLM summarizer, Redis/Kafka, Graph library (JGraphT)

### Sistemas
- CI/CD: Novos checks de blast radius, constitutional, evidence packs, harness evolution
- Alethe global: Configuração para worker specialization (sem message queue)
- OpenSpec CLI: Validação de skip_specs apenas para mudanças puramente técnicas

## Rastreabilidade AIUP

- **CDU:** UC-075 (Governança Harness Agentes) - docs/use_cases/UC-075-governanca-harness-agentes.md
- **RN:** RN-HARNESS-004 (Persona Codificador canônica) - docs/business-rules/RN-HARNESS-004-persona-codificador-canonica.md
- **TC:** TC-CDU075 (Harness Governance) - docs/test_cases/TC-CDU075-harness-governance.md