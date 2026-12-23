# Proposal: Refatoração dos Métodos OWL Longos

## Why

Após a revisão de clean code dos módulos `ia-core-llm-*`, restaram quatro métodos OWL com mais de 30 linhas:

| Método | Linhas |
|---|---:|
| `DefaultOwlService.checkInferrences(OntologiaDTO)` | 49 |
| `OwlAxiomToFatoradoMapper.visit(OWLEquivalentClassesAxiom)` | 41 |
| `DefaultOwlService.addAxioms(OntologiaDTO, HasAxiomas)` | 34 |
| `OwlAxiomToFatoradoMapper.visit(OWLInverseObjectPropertiesAxiom)` | 32 |

São fluxos sequenciais de manipulação da OWL API, com baixa legibilidade e risco de regressão silenciosa ao alterar.

## What Changes

- **Testes de caracterização** para cada método (entrada OWL → saída atual), antes de qualquer refatoração.
- Extração de métodos privados coesos em `DefaultOwlService` (`addAxioms`, `checkInferrences`).
- Extração de métodos privados nos visitors do `OwlAxiomToFatoradoMapper`.
- Nenhuma alteração de comportamento: os testes de caracterização devem passar antes e depois.

## Impact

| Módulo | Impacto |
|---|---|
| `ia-core-llm-service` | Refatoração interna de 2 classes |
| `ia-core-harness` | Artefatos OpenSpec/AIUP |

Blast radius esperado: **AUTO** (refatoração interna sem mudança de contrato).
