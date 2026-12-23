# Design: Refatoração dos Métodos OWL Longos

## Contexto

Os quatro métodos restantes manipulam a OWL API (`OWLOntologyManager`, reasoner Openllet, visitors de axiomas). O `DefaultOwlService` é um bean Spring (`@Service`) e o `OwlAxiomToFatoradoMapper` é um visitor de `OWLAxiom` que converte axiomas em nós fatorados.

| Classe | Método | Linhas | Natureza |
|---|---|---:|---|
| `DefaultOwlService` | `checkInferrences(OntologiaDTO)` | 49 | parse → reasoner → análise |
| `DefaultOwlService` | `addAxioms(OntologiaDTO, HasAxiomas)` | 34 | parse → loop de axiomas → consistência |
| `OwlAxiomToFatoradoMapper` | `visit(OWLEquivalentClassesAxiom)` | 41 | dispatch por tipo de expressão |
| `OwlAxiomToFatoradoMapper` | `visit(OWLInverseObjectPropertiesAxiom)` | 32 | montagem de nós |

## Decisões

### D-01: Testes de caracterização primeiro
Cada método recebe testes que capturam o comportamento atual (entradas representativas → saída atual) **antes** da refatoração. A refatoração só é aceita com os mesmos testes verdes.

### D-02: Extração por responsabilidade
- `checkInferrences`: separar `carregarOntologia`, `executarRaciocinio` e `montarAnalise`.
- `addAxioms`: separar a aplicação de axiomas da checagem final.
- Visitors: extrair `nodesDe(expressão)` e helpers de montagem por tipo de construtor.

### D-03: Sem mudança de contrato
Assinaturas públicas preservadas; nenhum DTO alterado.

## Riscos e mitigação

| Risco | Mitigação |
|---|---|
| Regressão silenciosa no OWL | Testes de caracterização antes/depois |
| Diferença de comportamento do reasoner | Mesmo conjunto de axiomas de teste e mesma configuração |
| Custo do reasoner nos testes | Ontologias pequenas e determinísticas |

## Referências
- `openspec/changes/llm-dialogue-ontology-flows` (change anterior de polimento)
- `docs/reviews/final-quality-report.md`
