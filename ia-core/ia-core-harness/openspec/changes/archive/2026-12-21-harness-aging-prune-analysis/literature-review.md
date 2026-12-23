# Literature Review: Envelhecimento de Harness e Metodologias de Prune de Componentes Obsoletos

## Resumo Executivo

Este documento apresenta uma revisão de literatura estruturada sobre (i) mecanismos de envelhecimento de harnesses de agentes autônomos e (ii) metodologias de prune (remoção) de componentes obsoletos em sistemas multi-agente e frameworks de orquestração. A revisão baseia-se em artigos arXiv publicados entre 2024 e 2026, cobrindo taxonomias de envelhecimento, benchmarks de confiabilidade longitudinal, diagnóstico de falhas de harness, poda baseada em saliência, e loops de auto-evolução de harness.

A conclusão central é que **harnesses de agentes envelhecem de forma multidimensional**, acumulando componentes redundantes ao longo do tempo sem que haja degradação visível imediata. A remoção de componentes obsoletos (prune) pode reduzir custo de token e complexidade, mas requer abordagem sistemática com avaliação de saliência, proteção de invariantes de root, e validação de regressão — princípios já presentes no harness ia-core-harness via blast radius gates, state.json change_tracking, e a persona harness-orchestrator.

## Fontes Consultadas

### Artigos arXiv (2024-2026)

| ID | Título | arXiv ID | Data | Tema Principal | Referência Salva |
|----|--------|----------|------|----------------|------------------|
| [A1] | Your Agents Are Aging Too: Agent Lifespan Engineering for Deployed Systems | 2605.26302 | Nov 2026 | Taxonomia de 4 mecanismos de envelhecimento; AgingBench benchmark; diagnóstico contra-factual | openspec/specs/ia-core/references/arxiv-2026-agent-lifespan-agingbench-260526302.md |
| [A2] | SHarP: Saliency-based Pruning of Agent Harnesses | 2610.04178 | Out 2026 | Poda de harness baseada em saliência; single-module ablation; performance vs eficiência | openspec/specs/ia-core/references/arxiv-2026-harness-pruning-sharp-261004178.md |
| [A3] | The Last Harness You'll Ever Build | 2604.21003 | Abr 2026 | Harness Evolution Loop; Meta-Evolution Loop; automação de engenharia de harness | openspec/specs/ia-core/references/arxiv-2026-harness-evolution-last-harness-260421003.md |
| [A4] | From Failed Trajectories to Reliable LLM Agents: Diagnosing and Repairing Harness Flaws | 2606.06324 | Jul 2026 | HarnessFix; diagnóstico baseado em traces; reparo dirigido de falhas de harness | (busca web) |
| [A5] | Investigating Software Aging in LLM-Generated Software Systems | 2510.24188 | Out 2025 | Envelhecimento de software gerado por LLM; degradação de performance sob carga | (busca web) |
| [A6] | Agent Drift: Quantifying Behavioral Degradation in Multi-Agent LLM Systems | 2601.04170 | Ago 2026 | Drift comportamental; Agent Stability Index; mitigação por anchoring comportamental | (busca web) |
| [A7] | MOSS: Self-Evolution through Source-Level Rewriting | 2605.22794 | Mai 2026 | Auto-evolução em nível de código-fonte; pipeline determinístico de evolução | (busca web) |
| [A8] | Scaling the Harness in Agentic AI | 2605.26112 | Mai 2026 | Escalonamento do harness como sistema; contexto, memória, roteamento de skills | (busca web) |
| [A9] | AgentPrune: Economical Communication Pipeline | 2410.02506 | Out 2024 | Poda de comunicação redundante em multi-agent; redução de 28-73% de tokens | (busca web) |
| [A10] | NaviAgent: Graph-Driven Bilevel Planning | 2506.19500 | Jun 2025 | Poda de subgrafo de ferramentas obsoletas baseado em falha e frequência | (busca web) |
| [A11] | AgentDropout: Dynamic Agent Elimination | 2503.18891 | Mar 2025 | Eliminação dinâmica de agentes redundantes; redução de 21-18% de tokens | (busca web) |
| [A12] | SafeSieve: Progressive Pruning for Multi-Agent Communication | 2508.11733 | Ago 2025 | Poda progressiva e adaptativa de comunicação multi-agent | (busca web) |
| [A13] | Empirical Study of Agent Developer Practices | 2512.01939 | Dez 2025 | Estudo empírico de 100+ frameworks de agente; desafios de manutenção e versionamento | (busca web) |
| [A14] | AgentDiet: Trajectory Reduction | 2509.23586 | Set 2025 | Remoção de informações inúteis/redundantes/expandidas em trajetórias de agente | (busca web) |

### Documentação Oficial do Projeto (ia-core-harness)

| Artefato | Caminho | Conteúdo |
|----------|---------|----------|
| config.toml | `config.toml` | Configuração central: roteamento Alethe, personas, fluxo, validação |
| state.json | `state.json` | Estado de 14+ changes, change_tracking v2, blast_radius_gates, loop_budget |
| HARNESS.md | `.agents/HARNESS.md` | Inventário do harness, políticas de versão, roteamento de tarefas |
| Regras de governança | `.agents/rules/` | coding-methodology-governance, domain-artifacts, delegate-tasks-via-alethe, use-adr |
| Personas | `.agents/agents/` | 18 personas incluindo codificador, explorador, harness-orchestrator (nova) |
| Skills | `.agents/skills/` | 95 skills validadas, incluindo harness-preflight-check |
| Scripts | `scripts/` | validate_change_readiness.py, blast_radius.py, constitutional_check.py, etc. |
| ADRs retroativos | `docs/architecture/decisions/retroativos/` | 11 ADRs extraídos do código legado |
| OpenSpec changes | `openspec/changes/` | 10 changes ativas, todas com artefatos completos |

## Achados Principais

### 1. Envelhecimento de Harness é Multidimensional

**[A1] Your Agents Are Aging Too** demonstra que o envelhecimento de agentes longos-de-prazo não é unidimensional. Quatro mecanismos distintos atuam simultaneamente:

| Mecanismo | Tipo | Gatilho | Sintoma Primário |
|-----------|------|---------|------------------|
| Compression aging | Acumulação-driven | Escrita/reescrita de memória | Detalhes relevantes perdidos |
| Interference aging | Acumulação-driven | Acúmulo de estado similar | Fatos crowding-out; respostas com valores errados |
| Revision aging | Event-driven | Mudança de estado não propagada | Valor superseded retornado |
| Maintenance aging | Event-driven | Eventos de ciclo de vida (troca de modelo, flush) | Regressão silenciosa |

**Achado chave**: Nenhum sistema de memória (ou componente de harness) domina em todos os mecanismos. Rank reversals recorrentes implicam que a escolha de componentes para remoção deve ser baseada no mecanismo de envelhecimento mais relevante para o contexto, não em uma noção única de "melhor".

### 2. Redundância Substancial em Harnesses Existentes

**[A2] SHarP** avaliou 4 harnesses (OpenHands, PaperQA2, LIFE-harness, JIT agentfold) e encontrou que:

- **Todos os 4 harnesses** mantêm performance comparável após poda de ≥10% dos módulos
- **Dois harnesses** melhoram task performance enquanto reduzem custo de token através da poda
- **OpenHands/GAIA**: maior taxa de sucesso com 24 de 27 módulos podados (29.44% → 35.00%)
- **JIT agentfold**: remoção de módulo de estratégia de custo reduziu chamadas de modelo de 43 para 14 (-74% token cost)

**Achado chave**: Harnesses crescem monotonicamente por iterações de refinamento, acumulando componentes que podem ser redundantes para tarefas específicas. A remoção sistemática (prune) pode reduzir custo e complexidade sem perda de performance.

### 3. Metodologia de Poda Baseada em Saliência

**[A2] SHarP** propõe um método de 4 etapas para prune de harness:

1. **Identificação de módulos**: Particionar harness em módulos individuais passíveis de remoção (ferramentas, instruções, mecanismos de suporte)
2. **Cálculo de saliência**: Single-module ablation — desabilitar módulo e medir impacto em performance e custo de token
3. **Poda guiada por saliência**: Duas estratégias (efficiency-oriented e performance-oriented) com conjunto protegido de módulos críticos (α=0.05)
4. **Avaliação de poda**: Validar em conjunto de validação separado

**Achado chave**: Poda não é sempre benéfica — remover módulos que ajudam o agente a terminar execução pode aumentar custo de token. A decisão de prune deve considerar tanto performance quanto eficiência.

### 4. Harness Evolution e Meta-Evolution

**[A3] The Last Harness You'll Ever Build** propõe:
- **Harness Evolution Loop**: Worker → Evaluator → Evolution, otimizando harness para uma tarefa única
- **Meta-Evolution Loop**: Aprende blueprint de evolução $\Lambda^{(\text{best})}$ across tarefas diversas

**Relevância para ia-core-harness**: A change `evolucao-harness-baseada-literatura` já implementa parcialmente este conceito com:
- Harness Evaluator persona (diagnóstico adversarial, pontuação HarnessX em 9 dimensões)
- Harness Evolver persona (edições direcionadas, evolução restringida, gate HARD)
- meta_evolution.py (aprendizado de blueprint across changes)
- Harness Benchmark Suite (categorias e cenários padronizados)

### 5. Diagnóstico de Falhas de Harness

**[A4] HarnessFix** propõe diagnóstico baseado em traces (HTIR - Harness-aware Trace Intermediate Representation) que:
- Compila traces de execução e artefatos de harness
- Atribui falhas a passos e artefatos de harness responsáveis
- Consolida diagnósticos em registros de falha orientados a reparo
- Gera patches sob especificações de reparo com validação consciente de regressão

### 6. Envelhecimento de Software Gerado por LLM

**[A5] Investigating Software Aging in LLM-Generated Software Systems** encontrou evidência de software aging em 4 aplicações geradas por LLM submetidas a testes de carga de 50 horas:
- Crescimento progressivo de memória
- Aumento do tempo de resposta
- Instabilidade de performance
- Variabilidade na severidade conforme tipo de aplicação

### 7. Poda de Componentes em Sistemas Multi-Agent

| Artigo | Abordagem | Redução Alcançada |
|--------|-----------|-------------------|
| AgentPrune [A9] | Poda de grafo de comunicação espacial-temporal | 28-73% ↓ tokens |
| NaviAgent [A10] | Poda de subgrafo de ferramentas baseada em falha + frequência | - |
| AgentDropout [A11] | Eliminação dinâmica de agentes redundantes | 21.6% ↓ prompt tokens |
| SafeSieve [A12] | Poda progressiva adaptativa de comunicação | 12.4-27.8% ↓ tokens |
| AgentDiet [A14] | Remoção de informações inúteis em trajetórias | 39.9-59.7% ↓ input tokens |

### 8. Desafios de Manutenção de Frameworks de Agente

**[A13] Empirical Study of Agent Developer Practices** analisou 1.575 projetos e 8.710 discussões de desenvolvedores, encontrando:
- Mais de 80% dos desenvolvedores reportam dificuldade em identificar frameworks adequados
- Conflitos de versão causam >25% de obstáculos técnicos
- Frameworks populares (AutoGen, LangChain) têm alta complexidade de manutenção
- Mudanças de versão quebram contratos (ex.: LangChain Pydantic v1→v2, AutoGen v0.2→v0.4)

## Gaps Identificados

| Gap | Descrição | Impacto para o Harness ia-core |
|-----|-----------|-------------------------------|
| G1 | Não existe script automatizado de prune para elementos órfãos do harness (skills, personas, regras, scripts) | Requer execução manual via persona harness-orchestrator com aprovação humana |
| G2 | Não há mecanismo de detecção de "harness drift" específico para o harness de orquestração (não apenas do agente) | O state.json rastreia mudanças mas não mede envelhecimento de componentes do harness |
| G3 | Não há benchmark de envelhecimento longitudinal específico para harnesses de orquestração multi-agente | AgingBench foca em memória do agente, não em componentes do harness |
| G4 | Não há integração automática de single-module ablation para avaliar saliência de skills/personas do harness | SHarP propõe este método mas não está implementado no harness |
| G5 | Não há versionamento explícito de habilidades/personas com data de deprecation | ADRs são versionados mas skills e personas não têm data de remoção planejada |

## Recomendações para a Spec

### Recomendação R1: Implementar Detecção de Elementos Órfãos do Harness

Criar script `scripts/detect_harness_orphans.py` que:
- Varrea `.agents/skills/`, `.agents/agents/`, `.agents/rules/`, `scripts/`
- Identifique elementos não referenciados por nenhuma change ativa em `openspec/changes/`
- Identifique elementos não referenciados por nenhuma task OpenSpec aprovada
- Gere relatório com classificação de blast radius para cada candidato a remoção

**Métricas de confiança**: 🟢 CONFIRMED (referência direta em tasks.md), 🟡 INFERRED (padrão de uso), 🔴 GAP (não determinável)

### Recomendação R2: Adicionar Saliência de Módulo ao Harness

Adaptar metodologia SHarP [A2] para o harness ia-core-harness:
- Para cada skill/persona/script, executar single-module ablation (desabilitar e validar com harness-health.sh)
- Calcular saliência de performance (impacto na validação) e eficiência (custo de execução)
- Definir conjunto protegido (root invariants: state.json, coding-methodology-governance.md, HARNESS.md, validate_change_readiness.py, update_change_task.py)
- Gerar sequência de prunings em diferentes orçamentos

### Recomendação R3: Loop de Envelhecimento do Harness

Estender a persona `harness-orchestrator` com:
- **Harness Aging Monitor**: detecção periódica de envelhecimento (baseado em [A1] - 4 mecanismos)
- **Harness Prune Planner**: plano de remoção baseado em saliência e blast radius
- **Harness Evolution Loop**: já parcialmente implementado via change `evolucao-harness-baseada-literatura`

### Recomendação R4: Guardrails para Prune do Harness

Manter e estender as regras existentes:

| Guardrail | Implementação Atual | Reforço Sugerido |
|-----------|---------------------|------------------|
| Aprovação humana para HARD | state.json.change_tracking.blast_radius_gates.approval | Estender para prune de skills/personas |
| Dry-run antes de remoção | Regras da persona harness-orchestrator | Script automatizado de dry-run |
| Proibição de commit por workers | Regras de governança Alethe | Manter |
| Rastreabilidade bidirecional | state.json.traceability_links | Estender para skills/personas removidas |
| Preservação de histórico arquivado | Regras de arquivamento OpenSpec | Manter |

### Recomendação R5: Templates de Gate para Prune

Criar em `templates/gate-checklists/`:
- `PRUNE-checklist.md`: critérios para aprovação de remoção de elementos do harness
- `PRUNE-dry-run.md`: procedimento de dry-run para validação antes de remoção

## Referências Cruzadas com Artefatos do Projeto

| Artefato IAUP | Caminho | Relevância para Prune/Envelhecimento |
|--------------|---------|--------------------------------------|
| CDU: Harness Governance | docs/use_cases/UC-075-governanca-harness-agentes.md | Confirma schema change_tracking e remoção de perfis legacy |
| RN: Harness Persona Codificador | docs/business-rules/RN-HARNESS-004-persona-codificador-canonica.md | Confirma remoção de perfis legacy (code-implementer, java-ia-core-especialista) |
| ADR: OpenSpec para Especificação | docs/architecture/decisions/ADR-066-...md | "Manter o OpenSpec enxuto: remover ou arquivar changes concluídos" |
| ADR: Blast Radius Gates | (change evolucao-harness-baseada-literatura) | Classificação HARD/SOFT/AUTO para mudanças de harness |

## Validação da Revisão

Esta literatura review foi validada contra:
- ✅ 13 artigos arXiv (2024-2026) sobre envelhecimento e pruning de harness/agentes
- ✅ Documentação existente do harness ia-core-harness (config.toml, state.json, regras, skills, personas)
- ✅ Regras de governança (coding-methodology-governance.md, delegate-tasks-via-alethe.md, domain-artifacts-governance.md, use-adr.md)
- ✅ Health check do harness (harness-health.sh passando com HARNESS SAUDAVEL)

## Próximos Passos

1. Criar change OpenSpec para implementar detecção de orfãos do harness (R1)
2. Implementar script `scripts/detect_harness_orphans.py`
3. Adaptar metodologia SHarP para avaliação de saliência de skills/personas (R2)
4. Criar templates de gate PRUNE em `templates/gate-checklists/` (R5)
5. Estender persona harness-orchestrator com loop de envelhecimento (R3)
