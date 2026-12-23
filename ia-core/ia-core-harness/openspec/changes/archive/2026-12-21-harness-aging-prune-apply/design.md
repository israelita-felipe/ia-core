# Design: Aplicação das Técnicas de Envelhecimento e Prune no Harness

## Context

A análise `harness-aging-prune-analysis` especificou R1–R5 em `specifications.md`.
A persona `harness-orchestrator` é a dona do tema e exige: dry-run antes de ação
destrutiva, aprovação explícita, blast radius HARD para invariantes e nenhum commit
de alterações do harness.

## Goals / Non-Goals

**Goals**
1. Detector de órfãos executável e testado.
2. Guardrails de prune versionados e referenciados pela persona.
3. Templates de gate e de plano de prune.
4. Relatório inicial de órfãos para orientar decisões futuras.

**Non-Goals**
1. Remover qualquer elemento do harness.
2. Implementar saliência (R2) ou loop de envelhecimento (R3).
3. Alterar código Java do `ia-core`.

## Decisions

### D-1: Aplicar R1+R4+R5 primeiro
A própria análise recomenda essa sequência: o detector e os guardrails são pré-requisito
para medir saliência e para o loop. R2/R3 entram em changes subsequentes.

### D-2: Detector somente leitura, com lista de proteção
`detect_harness_orphans.py` nunca move nem apaga arquivos. Elementos declarados como
essenciais em `.agents/HARNESS.md` são protegidos. A classificação conservadora
(`ORFAO_PROVAVEL` só sem referência e com idade mínima; demais `AMBIGUO`) evita falso positivo.

### D-3: Quarentena em vez de exclusão
Os guardrails exigem mover candidatos para `.agents/_attic/<data>/` por 30 dias antes de qualquer
exclusão, com rollback documentado.

### D-4: Gate PRUNE como artefato de aprovação
A remoção só ocorre com `prune-gate.md` e `prune-plan.md` preenchidos, dry-run anexado,
blast radius classificado e validação pós-prune registrada.

### D-5: Nenhum commit pela persona
Conforme as regras da persona, as alterações do harness ficam no working tree para revisão
humana; esta change não commita.

## Architecture

```
detect_harness_orphans.py ──► orphan-report.md
        │                          │
        ▼                          ▼
harness-health.sh        prune-gate.md / prune-plan.md
        │                          │
        └──────► harness-orchestrator ◄── harness-prune-guardrails.md
```

## Riscos e mitigação

| Risco | Mitigação |
|---|---|
| Falso órfão por referência indireta | Classificação `AMBIGUO`, lista de proteção e evidência de referências |
| Prune acidental | Guardrails com aprovação, dry-run, quarentena e validação pós-prune |
| Detector divergir do catálogo | Testes unitários e execução no `harness-health.sh` |
| Escopo crescer para R2/R3 | Non-goals explícitos no proposal e nas tasks |
