# Spec: Análise de Envelhecimento de Harness e Metodologias de Prune

## Resumo Executivo

Change de documentação/pesquisa que consolida achados da literatura sobre (i) envelhecimento de harnesses de agentes autônomos e (ii) metodologias de prune de componentes obsoletos. Não altera código Java nem remove elementos do harness.

## Escopo

### Incluído
- Revisão de literatura baseada em 13 artigos arXiv (2024-2026)
- 3 arquivos de referência detalhados em openspec/specs/ia-core/references/
- literature-review.md com resumo executivo, fontes, achados, gaps e recomendações
- 5 recomendações concretas (R1-R5) para changes subsequentes

### Não Incluído
- Implementação de script de detecção de orfãos
- Remoção de qualquer elemento do harness
- Alteração de código Java do ia-core

## Arquitetura

Este change não altera a arquitetura do harness. Apenas adiciona documentação de referência.

## Recomendações

| ID | Recomendação | Descrição |
|----|--------------|-----------|
| R1 | Detecção de orfãos do harness | Script detect_harness_orphans.py para varrer skills, personas, regras, scripts não referenciados |
| R2 | Saliência de módulo (método SHarP) | Single-module ablation para avaliar importância de cada elemento do harness |
| R3 | Loop de envelhecimento do harness | Extender persona harness-orchestrator com monitor de envelhecimento |
| R4 | Guardrails para prune | Regras de aprovação, dry-run, blast radius para remoção de elementos |
| R5 | Templates de gate PRUNE | Checklists em templates/gate-checklists/ para aprovação de prune |

## Taxonomia de Envelhecimento (baseada em [A1])

| Mecanismo | Tipo | Descrição |
|-----------|------|-----------|
| Compression aging | Acumulação-driven | Detalhes perdidos à medida que elementos são escritos/reescritos |
| Interference aging | Acumulação-driven | Elementos similares crowding-out de elementos relevantes |
| Revision aging | Event-driven | Estado alterado não atualizado; valor superseded retornado |
| Maintenance aging | Event-driven | Regressão após eventos de ciclo de vida (troca de configuração, flush) |

## Dependências

Nenhuma nova dependência.

## Referências

- openspec/specs/ia-core/references/arxiv-2026-agent-lifespan-agingbench-260526302.md
- openspec/specs/ia-core/references/arxiv-2026-harness-pruning-sharp-261004178.md
- openspec/specs/ia-core/references/arxiv-2026-harness-evolution-last-harness-260421003.md
