# Design: Análise de Envelhecimento de Harness e Metodologias de Prune

## Context (Estado Atual)

O harness ia-core-harness possui:
- 95 skills em `.agents/skills/`
- 18 personas em `.agents/agents/`
- 5 regras de governança em `.agents/rules/`
- 37 scripts em `scripts/`
- 10 changes ativas em `openspec/changes/`
- 14+ changes arquivadas em `openspec/changes/archive/`
- state.json com schema_version 2, change_tracking, blast_radius_gates, loop_budget

Não existe mecanismo sistemático para detectar elementos órfãos ou obsoletos do harness.

## Goals / Non-Goals

### Goals
1. Documentar achados da literatura sobre envelhecimento de harness e prune
2. Identificar gaps no harness atual relacionados a prune de elementos obsoletos
3. Propor recomendações concretas para changes subsequentes

### Non-Goals
1. Implementar script de detecção de orfãos (será change separada)
2. Remover qualquer elemento do harness nesta change
3. Alterar código Java do ia-core

## Decisions

### D-1: Change pura de documentação

**Decisão:** Esta change não altera código Java nem remove elementos do harness. Apenas documenta achados da literatura.

**Rationale:** Permite revisão dos achados antes de qualquer ação destrutiva no harness. Conforme as regras de governança, qualquer prune requer aprovação humana explícita e dry-run obrigatório.

### D-2: skip_specs: true

**Decisão:** O `.openspec.yaml` marca `skip_specs: true` pois esta é uma change pura de documentação/pesquisa.

**Rationale:** Conforme comentado em `validate_change_readiness.py`, changes puras de refatoração/tooling/docs podem pular a validação de specs.

### D-3: Referências salvas em openspec/specs/ia-core/references/

**Decisão:** Cada artigo arXiv consultado tem seu próprio arquivo de referência com metadados, resumo, achados e relevância.

**Rationale:** Facilita consulta futura e rastreabilidade entre a literatura e as decisões do harness.

## Architecture Overview

```
Literature Review (esta change)
    │
    ├── Referências arXiv (3 artigos salvos)
    ├── Achados principais (envelhecimento multidimensional, redundância de harness, poda por saliência)
    ├── Gaps identificados (5 gaps: G1-G5)
    └── Recomendações (R1-R5 para changes subsequentes)
    
Changes subsequentes (futuras)
    ├── R1: detect_harness_orphans.py
    ├── R2: Saliência de módulo (método SHarP)
    ├── R3: Loop de envelhecimento do harness
    ├── R4: Guardrails para prune
    └── R5: Templates de gate PRUNE
```

## Data Model

Nenhuma entidade JPA ou tabela de banco de dados é afetada nesta change.

## API REST

Nenhum endpoint REST é afetado nesta change.

## Dependencies

Nenhuma nova dependência Maven é necessária.

## Module Structure

Nenhuma nova estrutura de módulos Java é criada.

## Riscos e Mitigação

| Risco | Mitigação |
|-------|-----------|
| Remoção acidental de elemento crítico do harness | Regras de governança exigem aprovação humana para HARD blast radius |
| Falta de rastreabilidade entre literatura e decisões | Arquivos de referência salvos com metadados completos |
| Prune sem validação de regressão | Método SHarP requer avaliação de validação após cada poda |

## Referências

Ver `openspec/specs/ia-core/references/` para os 3 artigos arXiv salvos.
