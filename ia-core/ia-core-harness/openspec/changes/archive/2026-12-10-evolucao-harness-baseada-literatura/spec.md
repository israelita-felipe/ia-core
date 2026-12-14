# Spec: Evolução do ia-core-harness baseada em revisão de literatura

## Objetivo

Evoluir o ia-core-harness para incorporar padrões state-of-the-art de Specification-Driven Development (SDD) e agentic software engineering identificados na revisão de literatura arXiv 2023-2026 (HyperAgent, MASAI, SGRM, Spec Growth Engine, Gated Spec-Driven Workflow, Agentic SE Pillars), atingindo o tier Spec-Anchored com path para Spec-As-Source.

## Requisitos Funcionais

### RF-001 — Blast Radius Gates
O sistema DEVE classificar toda mudança proposta em exatamente uma de três categorias de blast radius: HARD (alto blast radius, baixa reversibilidade), SOFT (médio blast radius, média reversibilidade), ou AUTO (baixo blast radius, alta reversibilidade), e enforçar o workflow de aprovação correspondente.

### RF-002 — Constitutional Constraints
O sistema DEVE suportar constraints constitucionais (CWE classes, LGPD/GDPR, políticas organizacionais) como regras mecanicamente verificáveis no validator (V_stat), bloqueando candidatos não-conformes.

### RF-003 — Closed-Loop TDD com Budget
O sistema DEVE implementar loop TDD fechado com validator determinístico decomposto em V_stat, V_test, V_contract, V_arch; budget B configurável por complexidade; feedback diagnóstico automático; e escalation segura para governança humana na exaustão do budget.

### RF-004 — Async Message Queue com Worker Specialization
O sistema DEVE despachar tarefas assincronamente via Message Queue (Redis Streams) com workers especializados (Navigator, Editor, QA-Engineer, Executor), LLM summarizer para agregação de logs, e distribuição dinâmica baseada em carga.

### RF-005 — Dynamic Code Graph
O sistema DEVE manter grafo de dependências incremental (Java/TypeScript) com detecção de imports cross-node não declarados, APIs de navegação (go-to-definition, call graph, impact analysis), e persistência com startup <5s.

### RF-006 — Traceability By Construction
O sistema DEVE gerar links de rastreabilidade automaticamente na validação bem-sucedida (V(𝒮, I_i)=⊤), com níveis de confiança (CONFIRMED/INFERRED/GAP), armazenamento queryável, e consultas bidirecionais spec↔code.

### RF-007 — Evidence Packs / Merge-Readiness Packs
O sistema DEVE gerar evidence packs estruturados com 5 critérios (functional completeness, verification soundness, engineering maintainability, rationale, auditability) para cada task/change completado, verificáveis antes do arquivamento.

### RF-008 — Sandboxed Executor
O sistema DEVE prover executor dedicado com Testcontainers/Docker para execução isolada de testes (non-root, network isolation, secret scanning, container pooling, database per test).

### RF-009 — ACE/AEE Workbenches
O sistema DEVE prover APIs para Agent Command Environment (ACE - dashboard humano com MRP/CRP inbox, team orchestration, LoopScript management) e Agent Execution Environment (AEE - sandbox digital com tool registry, LoopScript runner, proactive human callback, artifact management).

### RF-010 — State Schema v2 Migration
O sistema DEVE migrar state.json para schema_version 2 com seções blast_radius_gates, evidence_packs, loop_budget, ace_aee, com script de migração reversível para changes arquivadas.

## Critérios de Aceite

- Blast radius classification bloqueia implementação sem classificação; HARD requer aprovação humana explícita; SOFT solicita review assíncrono; AUTO auto-aprova sob engine policy.
- Constitutional checks rodam em validate_change_readiness.py; catálogo YAML versionado com metadata; audit trail por constraint.
- Closed-loop TDD executa até budget B (baixa=3, media=5, alta=10, critica=15); diagnostics alimentam próxima iteração; exaustão escala para governança com histórico completo.
- Message Queue permite paralelismo; workers especializados com toolsets distintos; LLM summarizer condensa logs; distribuição dinâmica por carga.
- Code graph detecta undeclared dependencies como erro bloqueante; query latency <100ms; persistence SQLite com checkpointing.
- Traceability links auto-gerados em validação; confidence levels por link; CI verifica coverage e drift.
- Evidence packs gerados automaticamente; 5 critérios preenchidos; verificação em validate_change_readiness.py.
- Sandboxed executor isola testes em containers; secret scanning pré-execução; pool configurável; database isolado per test.
- ACE API expõe changes, MRPs, CRPs, LoopScripts; AEE API expõe sandbox, tools, CRP routing, artifacts.
- State v2 migra 3 changes arquivadas sem perda de dados; validate_change_readiness.py valida novos campos.

## Rastreabilidade AIUP

- **CDU:** UC-075 (Governança Harness Agentes) - docs/use_cases/UC-075-governanca-harness-agentes.md
- **RN:** RN-HARNESS-004 (Persona Codificador canônica) - docs/business-rules/RN-HARNESS-004-persona-codificador-canonica.md
- **TC:** TC-CDU075 (Harness Governance) - docs/test_cases/TC-CDU075-harness-governance.md