# Proposal: Análise de Envelhecimento de Harness e Metodologias de Prune

## Why

### Problema Atual

O harness ia-core-harness acumula elementos ao longo do tempo (skills, personas, regras, scripts, ADRs, changes OpenSpec) sem um mecanismo sistemático para identificar e remover elementos que se tornaram órfãos, duplicados ou obsoletos. Embora existam validações pontuais (validate_engineering_governance.py detecta perfis legacy, validate-skills.py verifica consistência de frontmatter), não há:

1. **Detecção de envelhecimento do harness**: não há medição de quanto tempo um elemento do harness ficou sem uso ou sem referência por changes ativas
2. **Prune sistemático**: não há script automatizado para identificar candidatos a remoção com base em saliência e blast radius
3. **Taxonomia de envelhecimento**: não há classificação de elementos do harness por mecanismo de envelhecimento (compressão, interferência, revisão, manutenção)

### Oportunidade

A literatura recente (arXiv 2024-2026) fornece base sólida para abordar este problema:

- **SHarP** (arXiv:2610.04178): poda baseada em saliência via single-module ablation; mostrou que 4 harnesses mantêm performance após poda de ≥10% dos módulos
- **Your Agents Are Aging Too** (arXiv:2605.26302): taxonomia de 4 mecanismos de envelhecimento; diagnóstico contra-factual para localização de falhas
- **The Last Harness You'll Ever Build** (arXiv:2604.21003): Harness Evolution Loop e Meta-Evolution Loop para automação de engenharia de harness
- **HarnessFix** (arXiv:2606.06324): diagnóstico baseado em traces para reparo de falhas de harness

### Solução

Realizar revisão de literatura e produzir:
1. **literature-review.md**: síntese dos achados, gaps e recomendações para o harness ia-core-harness
2. **Arquivos de referência** para cada artigo arXiv consultado em `openspec/specs/ia-core/references/`
3. **Recomendações concretas** para implementação de detecção de orfãos, poda baseada em saliência, e loop de envelhecimento do harness

## What Changes

### Novos Arquivos

| Caminho | Conteúdo |
|---------|----------|
| `openspec/changes/harness-aging-prune-analysis/literature-review.md` | Revisão de literatura completa (resumo executivo, fontes, achados, gaps, recomendações) |
| `openspec/specs/ia-core/references/arxiv-2026-agent-lifespan-agingbench-260526302.md` | Referência: Your Agents Are Aging Too |
| `openspec/specs/ia-core/references/arxiv-2026-harness-pruning-sharp-261004178.md` | Referência: SHarP - Saliency-based Pruning |
| `openspec/specs/ia-core/references/arxiv-2026-harness-evolution-last-harness-260421003.md` | Referência: The Last Harness You'll Ever Build |

### Nenhuma Alteração de Código Java

Esta change é pura de documentação/pesquisa. Nenhum arquivo `.java` será modificado.

## Capabilities Novas

Nenhuma capability de runtime é adicionada nesta change. As recomendações da literature review devem ser implementadas em changes subsequentes.

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-harness` | Documentação de pesquisa; nenhuma alteração de código |

## Referências

- arXiv:2610.04178 — SHarP: Saliency-based Pruning of Agent Harnesses
- arXiv:2605.26302 — Your Agents Are Aging Too: Agent Lifespan Engineering
- arXiv:2604.21003 — The Last Harness You'll Ever Build
- arXiv:2606.06324 — From Failed Trajectories to Reliable LLM Agents
- arXiv:2510.24188 — Investigating Software Aging in LLM-Generated Software Systems
- arXiv:2601.04170 — Agent Drift: Quantifying Behavioral Degradation
- arXiv:2410.02506 — AgentPrune: Economical Communication Pipeline
- arXiv:2506.19500 — NaviAgent: Graph-Driven Bilevel Planning
- arXiv:2503.18891 — AgentDropout: Dynamic Agent Elimination
- arXiv:2508.11733 — SafeSieve: Progressive Pruning
- arXiv:2512.01939 — Empirical Study of Agent Developer Practices
- arXiv:2509.23586 — AgentDiet: Trajectory Reduction
