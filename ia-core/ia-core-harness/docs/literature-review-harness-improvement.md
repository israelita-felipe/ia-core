# Revisão de Literatura: Harnesses de Engenharia de Software com IA

**Data:** 2026-12-09  
**Projeto:** ia-core-harness  
**Objetivo:** Fundamentar melhorias no harness baseadas em pesquisa acadêmica recente (2022-2026)

---

## 1. Resumo Executivo

Esta revisão analisa 10+ papers relevantes do arXiv (2023-2026) sobre:
- Multi-agent systems para engenharia de software
- Specification-Driven Development (SDD) com IA
- Governança de agentes de código com gates e rastreabilidade
- Orchestration frameworks (Alethe, HyperAgent, MASAI, etc.)

**Principais achados para ia-core-harness:**
1. **Architetura multi-agente modular** (MASAI, HyperAgent) supera agentes monolíticos
2. **SDD com validator determinístico** (SGRM) é essencial para confiança
3. **Governança por gates com human-in-the-loop** (Gated Spec-Driven Workflow) reduz risco
4. **Rastreabilidade by construction** (não after-the-fact) inverte economia clássica
5. **Spec-anchored tier** (validação contínua) é o sweet spot custo-benefício

---

## 2. Papers Analisados

### 2.1 Multi-Agent Orchestration Frameworks

| Paper | Ano | Framework | Key Contribution |
|-------|-----|-----------|------------------|
| **HyperAgent** (2409.16299v3) | 2025 | HyperAgent | 4 agentes especializados (Planner, Navigator, Editor, Executor) com Message Queue assíncrona; SOTA no SWE-Bench |
| **AutoDev** (2403.08299) | 2024 | AutoDev | Agentes autônomos com acesso a build, test, git em Docker; 91.5% Pass@1 HumanEval |
| **ChatDev** (2307.07924v5) | 2024 | ChatDev | Chat chain com agentes instrutor/assistente; 3 fases: design, coding, testing |
| **MASAI** (2406.11638) | 2024 | MASAI | Arquitetura modular com sub-agentes especializados; 28.33% no SWE-bench Lite |
| **MAGIS** (2403.17927) | 2024 | MAGIS | 4 agentes (Manager, Custodian, Developer, QA); 13.94% GitHub issues resolvidos |
| **AgileCoder** (2406.11912) | 2024 | AgileCoder | Integra Scrum com sprints; Dynamic Code Graph Generator |
| **CodePori** (2402.01411v2) | 2024 | CodePori | Sistema completo para projetos large-scale; 85% accuracy manual |
| **AgentCoder** (2312.13010) | 2023 | AgentCoder | Test Designer + Programmer + Test Executor; 96.3% Pass@1 HumanEval |

### 2.2 Specification-Driven Development & Governance

| Paper | Ano | Framework | Key Contribution |
|-------|-----|-----------|------------------|
| **SGRM** (2607.16680) | 2026 | Specification Governance Reference Model | Modelo formal: Spec=(F,Q,K,Σ), Generator, Validator, Governance; 3 tiers de rigor |
| **Gated Spec-Driven Workflow** (2611.05094v1) | 2026 | Claude Code workflow | Gates com aprovação humana, reviewer subagent, file-inventory check |
| **SDAD** (2608.20341) | 2026 | Spec-Driven Agentic Development | Gates: SRS signed, P1 risks mitigated, CI green |
| **Spec Growth Engine** (2606.27045) | 2026 | Spec Growth Engine | Governance gates HARD/SOFT/AUTO baseados em blast radius |
| **Spec-Driven for Agentic SE** (2609.00252) | 2026 | SDD Harnesses | 7 harnesses: executable specs, evidence-backed acceptance, etc. |
| **Constitutional SDD** (2602.02584) | 2026 | Constitutional SDD | Security by construction; matriz rastreabilidade requirements↔implementation |

### 2.3 Foundational/Vision Papers

| Paper | Ano | Key Contribution |
|-------|-----|------------------|
| **Agentic SE: Foundational Pillars** (2509.06216v2) | 2025 | SE 3.0: ACE (Agent Command Environment) + AEE (Agent Execution Environment); LoopScript para SOPs |
| **Productivity-Reliability Paradox** (2605.01160) | 2026 | Specification-Governance Mechanism (SGM) para AI-augmented development |

---

## 3. Síntese de Padrões Relevantes para ia-core-harness

### 3.1 Arquitetura de Agentes (do HyperAgent, MASAI, MAGIS)

```
┌─────────────────────────────────────────────────────────────┐
│                    ORQUESTRADOR (Planner/Manager)            │
│  - Decomposição de tarefas                                  │
│  - Classificação de risco (baixa/média/alta/crítica)        │
│  - Coordenação via Message Queue / Alethe global            │
└─────────────────────────────────────────────────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        ▼                   ▼                   ▼
┌───────────────┐   ┌───────────────┐   ┌───────────────┐
│  EXPLORADOR   │   │  IMPLEMENTADOR │   │   VALIDADOR   │
│  (Navigator)  │   │  (Editor/Dev)  │   │  (QA/Executor)│
│               │   │               │   │               │
│ - Code search │   │ - Code gen    │   │ - Test exec   │
│ - Call graph  │   │ - Refactor    │   │ - Static anal │
│ - Doc extract │   │ - TDD Red→Grn │   │ - Gate check  │
└───────────────┘   └───────────────┘   └───────────────┘
```

**Lições para ia-core-harness:**
- ✅ Já tem: Orquestrador (Codificador), Explorador, Extrator, Validador, Analista, CodeReview
- ⚠️ **Gap**: Falta especialização clara entre Navigator (busca) e Editor (modificação)
- ⚠️ **Gap**: Message Queue assíncrona para paralelismo (Alethe é síncrono/sequencial)

### 3.2 Specification-Driven Development (do SGRM, Spec Growth Engine)

**Três Tiers de Rigor (Piskala/SGRM):**

| Tier | Artefato Humano | Invariante de Processo | Manutenção |
|------|-----------------|------------------------|------------|
| **Spec-first** | 𝒮 then I | 𝒮 antes de I; V(𝒮,I)=⊤ no integration | I evolui independentemente; bond 𝒮-I pode decair |
| **Spec-anchored** | 𝒮 and I | V(𝒮,I)=⊤ mantido continuamente | Divergência detectada imediatamente; co-evolução |
| **Spec-as-source** | 𝒮 only | Edição humana restrita a 𝒮; I regenerado | Manutenção = mudança na spec + regeneração |

**Status atual ia-core-harness:** **Spec-anchored** (AIUP em `docs/` + OpenSpec changes + validação contínua via `validate_change_readiness.py`)

**Recomendação:** Manter spec-anchored; evoluir para spec-as-source em módulos maduros.

### 3.3 Governance Gates (do Gated Spec-Driven Workflow, Spec Growth Engine)

**Modelo de Gates por Blast Radius (Spec Growth Engine):**

| Gate | Critério | Aprovação | Exemplo ia-core |
|------|----------|-----------|-----------------|
| **HARD** | Root invariant, new container boundary, breaking contract | Humana obrigatória antes merge | Nova entidade BaseEntity, mudança em TSID, ADR novo |
| **SOFT** | New component boundary, additive contract | Assíncrona (review solicitado) | Novo módulo, novo endpoint REST aditivo |
| **AUTO** | Internal design, pure refactoring owned node | Engine policy (sem humano) | Refatoração interna, otimização, formatação |

**Status atual ia-core-harness:** Gates implícitos no `coding-methodology-governance.md` (G-001 a G-017) mas não classificados explicitamente por blast radius.

### 3.4 Closed-Loop Generation (do SGRM Algorithm 1)

```
specification 𝒮 = (F,Q,K,Σ)
generator G (estocástico)
validator V = V_stat ∧ V_test ∧ V_contract ∧ V_arch (determinístico)
budget B

loop i=1..B:
  I_i ~ p_G(·|𝒮, C)
  r = V(𝒮, I_i)
  if r = ⊤:
    record traceability links T
    return I_i
  else:
    C = C ∪ diagnostics(r)  # falhas viram contexto corretivo
escalate to governance layer
```

**Propriedades-chave:**
1. **Self-correcting**: mesma spec que gera também valida
2. **Monotone in validator**: fortalecer V aperta garantias sem tocar G
3. **Safe degradation**: budget exhaustion → human governance (não lower the bar)

**Status atual ia-core-harness:** Loop implícito no `openspec-aup-cycle` (Fases 5-6) mas sem budget explícito nem diagnostics automáticos.

### 3.5 Rastreabilidade By Construction (do SGRM, Spec Growth Engine)

> "Traceability is restored by construction: because every artifact enters the system through validation against 𝒮, the relation T linking specification elements to realizing artifacts is a byproduct of the process rather than an after-the-fact reconstruction—inverting the classical economics of traceability."

**Status atual ia-core-harness:** 
- ✅ Matrizes `spec-impact-matrix.md` e `code-spec-matrix.md` populadas pós-implementação
- ✅ `state.json` rastreia tasks ↔ evidence
- ⚠️ **Gap**: Rastreabilidade ainda é *after-the-fact* (sincronização manual via `update_change_task.py`)
- ⚠️ **Gap**: Falta link automático spec element → test → code no momento da geração

### 3.6 Human-in-the-Loop Checkpoints (do Gated Spec-Driven Workflow, SASE/ACE)

**Fases com checkpoint humano (G-017 no ia-core):**
1. `descricao` → `extracao_conhecimento`
2. `extracao_conhecimento` → `validacao_confianca`
3. `validacao_confianca` → `especificar_aup`
4. `especificar_aup` → `gerar_openspec`
5. `gerar_openspec` → `implementar`
6. `implementar` → `code_review`
7. `code_review` → `sincronizar_rastreabilidade`
8. `sincronizar_rastreabilidade` → `aprovado`
9. `aprovado` → **arquivamento (confirmação explícita)**

**Status atual ia-core-harness:** ✅ Implementado no `state.json.checkpoints` e `coding-methodology-governance.md` G-017.

---

## 4. Análise de Gaps: ia-core-harness vs. Estado da Arte

| Capacidade | Estado da Arte (Papers) | ia-core-harness Atual | Gap | Prioridade |
|------------|-------------------------|----------------------|-----|------------|
| **Arquitetura multi-agente** | HyperAgent (4 agentes + MQ), MASAI (modular) | 8 personas definidas, Alethe global | Paralelismo assíncrono; especialização Navigator/Editor | Alta |
| **SDD Formal Model** | SGRM: Spec=(F,Q,K,Σ), Generator, Validator, Governance | AIUP docs + OpenSpec + rules | Modelo formal não explicitado; validator components não separados | Média |
| **Governance Gates** | HARD/SOFT/AUTO por blast radius | Gates G-001 a G-017 implícitos | Classificação explícita por blast radius; auto-gates | Alta |
| **Closed-loop Generation** | Algorithm 1 SGRM (rejection sampling + diagnostics) | TDD Red→Green→Refactor manual | Budget explícito; diagnostics automáticos; escalation | Média |
| **Traceability by Construction** | SGRM: byproduct of validation | Matrizes pós-facto + state.json | Auto-link no momento da geração/validação | Alta |
| **Spec Tiers** | Spec-first / Spec-anchored / Spec-as-source | Spec-anchored (implícito) | Documentar tier atual; path para spec-as-source | Baixa |
| **Executor/Validation** | HyperAgent Executor (bash, test), MAGIS QA | CodeReview persona + testes | Executor dedicado com sandbox (Docker/Testcontainers) | Média |
| **Dynamic Code Graph** | AgileCoder Code Dependency Graph | Panorama estático em state.json | Grafo dinâmico atualizado a cada mudança | Média |
| **LoopScript/SOP** | SASE LoopScript (declarative SOPs) | Skills OpenSpec + rules | SOPs declarativas versionadas para workflows comuns | Baixa |
| **Evidence-backed Acceptance** | Merge-Readiness Packs (Hassan et al. 2025) | Evidence em state.json + tasks.md | Evidence pack estruturado (5 critérios) | Média |

---

## 5. Recomendações Prioritárias para ia-core-harness

### 5.1 Curto Prazo (1-2 sprints)

1. **Explicitar Governance Gates por Blast Radius**
   - Adicionar classificação HARD/SOFT/AUTO em `coding-methodology-governance.md`
   - Integrar com `validate_change_readiness.py` para auto-gates

2. **Executor Dedicado com Sandbox**
   - Criar persona `executor` que roda testes em Testcontainers/Docker
   - Isolar execução de código gerado (como AutoDev)

3. **Rastreabilidade Automática no Loop**
   - Modificar `update_change_task.py` para registrar links spec→test→code automaticamente
   - Gerar `traceability-links.json` consumido por CI

4. **Budget e Diagnostics no Loop TDD**
   - Adicionar `--max-iterations` e `--diagnostics` no ciclo de implementação
   - Falhas de teste viram contexto corretivo automático (SGRM Algorithm 1)

### 5.2 Médio Prazo (3-6 sprints)

5. **Message Queue Assíncrona para Alethe**
   - Evoluir Alethe para suportar paralelismo (múltiplos workers simultâneos)
   - Inspirar em HyperAgent Message Queue + LLM summarizer

6. **Dynamic Code Graph Generator**
   - Implementar grafo de dependências atualizado incremental (como AgileCoder)
   - Integrar com Navigator para code search eficiente

7. **Spec-as-Source Path para Módulos Core**
   - Definir critérios para mover módulos maduros para spec-as-source
   - Regeneração automática de código a partir de specs AIUP

8. **Evidence Packs Estruturados**
   - Implementar Merge-Readiness Packs (5 critérios: functional completeness, verification soundness, engineering maintainability, rationale, auditability)
   - Output: `evidence-pack-<task>.json` para auditoria

### 5.3 Longo Prazo (6+ sprints)

9. **ACE/AEE Workbenches (SASE Vision)**
   - ACE: Command center para humanos (dashboard de changes, MRPs, CRPs)
   - AEE: Digital workbench para agents (sandbox, tools, LoopScript runner)

10. **LoopScript Declarative SOPs**
    - Linguagem declarativa para workflows comuns
    - Versionamento e evolução de SOPs

11. **Constitutional Constraints (K no SGRM)**
    - Implementar `constitutional-checks` automáticos (security, privacy, regulatory)
    - Integrar com validator V_contract

---

## 6. Referências Completas

### Multi-Agent Orchestration
1. **HyperAgent**: Wang et al. "HyperAgent: Generalist Software Engineering Agents to Solve Coding Tasks at Scale" arXiv:2409.16299v3 (2025)
2. **AutoDev**: Zhang et al. "AutoDev: Automated AI-Driven Development" arXiv:2403.08299 (2024)
3. **ChatDev**: Qian et al. "ChatDev: Communicative Agents for Software Development" arXiv:2307.07924v5 (2024)
4. **MASAI**: Chen et al. "MASAI: Modular Architecture for Software-engineering AI Agents" arXiv:2406.11638 (2024)
5. **MAGIS**: Li et al. "MAGIS: LLM-Based Multi-Agent Framework for GitHub Issue Resolution" arXiv:2403.17927 (2024)
6. **AgileCoder**: Liu et al. "AgileCoder: Dynamic Collaborative Agents for Software Development based on Agile Methodology" arXiv:2406.11912 (2024)
7. **CodePori**: Chen et al. "CodePori: Large-Scale System for Autonomous Software Development Using Multi-Agent Technology" arXiv:2402.01411v2 (2024)
8. **AgentCoder**: Huang et al. "AgentCoder: Multi-Agent-based Code Generation with Iterative Testing and Optimisation" arXiv:2312.13010 (2023)

### Specification-Driven Development & Governance
9. **SGRM**: Piskala et al. "Specification-Driven Development as the Foundation of AI-Native Enterprise Software Engineering" arXiv:2607.16680 (2026)
10. **Gated Spec-Driven Workflow**: "A Gated Spec-Driven Workflow: An Audit-Trail Study of Coding-Agent Work" arXiv:2611.05094v1 (2026)
11. **SDAD**: "SDAD: Spec-Driven Agentic Development for the AI-Native SDLC" arXiv:2608.20341 (2026)
12. **Spec Growth Engine**: "The Spec Growth Engine: Spec-Anchored, Code-Coupled, Drift-Enforced Architecture for AI-Assisted Software Development" arXiv:2606.27045 (2026)
13. **Spec-Driven for Agentic SE**: "Spec-Driven Development for Agentic Software Engineering: Harnessing Human-Agent Teamwork" arXiv:2609.00252 (2026)
14. **Constitutional SDD**: "Constitutional Spec-Driven Development: Enforcing Security by Construction in AI-Assisted Code Generation" arXiv:2602.02584 (2026)

### Foundational/Vision
15. **Agentic SE Pillars**: Wang et al. "Agentic Software Engineering: Foundational Pillars and a Research Roadmap" arXiv:2509.06216v2 (2025)
16. **Productivity-Reliability Paradox**: "The Productivity-Reliability Paradox: Specification-Driven Governance for AI-Augmented Software Development" arXiv:2605.01160 (2026)
17. **VNVSpec**: "Integrating High-Level Requirements to Low-Level Tests with Machine-Readable V&V Specifications" arXiv:2607.17686 (2026)

---

## 7. Mapeamento: Paper → Melhoria ia-core-harness

| Paper | Melhoria Direta | Arquivo/Componente Alvo |
|-------|-----------------|------------------------|
| HyperAgent | Message Queue assíncrona + LLM summarizer | `.agents/skills/alethe/`, `scripts/orchestrate.py` |
| MASAI | Sub-agentes especializados com objetivos próprios | `.agents/agents/` (novas personas) |
| MAGIS | QA Engineer agent dedicado | Nova persona `qa-engineer.md` |
| AgileCoder | Dynamic Code Graph Generator | Novo script `scripts/code_graph.py` |
| SGRM | Modelo formal Spec=(F,Q,K,Σ) + Validator components | `docs/architecture/sgrm-model.md`, `scripts/validator.py` |
| Spec Growth Engine | Gates HARD/SOFT/AUTO por blast radius | `.agents/rules/coding-methodology-governance.md` |
| Gated Spec-Driven | File-inventory check para undeclared changes | `scripts/file_inventory_check.py` |
| SDAD | Gate checklists template | `templates/gate-checklists/` |
| Agentic SE Pillars | ACE Dashboard + AEE Sandbox | Novo módulo `ia-core-ace/`, `ia-core-aee/` |
| Constitutional SDD | Constitutional checks automáticos | `scripts/constitutional_check.py` |
| VNVSpec | Machine-readable V&V specs | `docs/architecture/vnvspec/` |

---

*Documento gerado como parte do plano de melhoria do ia-core-harness. Baseado em revisão de literatura arXiv 2023-2026.*