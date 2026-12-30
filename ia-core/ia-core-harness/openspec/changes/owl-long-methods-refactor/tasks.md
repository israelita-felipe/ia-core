# Tasks: Refatoração dos Métodos OWL Longos

## Fase 1: DefaultOwlService

- [ ] T-001 Escrever testes de caracterização para `DefaultOwlService.addAxioms(OntologiaDTO, HasAxiomas)` [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md) [P0]
- [ ] T-002 Refatorar `addAxioms` extraindo `aplicarAxiomas` e `verificarConsistenciaFinal` [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md) [P0]
- [ ] T-003 Escrever testes de caracterização para `DefaultOwlService.checkInferrences(OntologiaDTO)` [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md) [P0]
- [ ] T-004 Refatorar `checkInferrences` extraindo `carregarOntologia`, `executarRaciocinio` e `montarAnalise` [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md) [P0]

## Fase 2: OwlAxiomToFatoradoMapper

- [ ] T-010 Escrever testes de caracterização dos visitors `OWLEquivalentClassesAxiom` e `OWLInverseObjectPropertiesAxiom` [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md) [P1]
- [ ] T-011 Refatorar `visit(OWLEquivalentClassesAxiom)` [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md) [P1]
- [ ] T-012 Refatorar `visit(OWLInverseObjectPropertiesAxiom)` [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md) [P1]

## Fase 3: Validação

- [ ] T-020 Rodar `./mvnw clean install` e o gate Checkstyle, confirmando equivalência de comportamento [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md) [P2]


## Comparação com código atual

Verificação por grep no codebase `ia-core` (artefatos relevantes):

- `DefaultOwlService`: 70 arquivo(s) encontrado(s) — ex.: ia-core-harness/openspec/specs/ia-core/ia-core/llm/cdu/agentes-guiados-por-ontologias.md
- `OwlAxiomToFatorado`: 33 arquivo(s) encontrado(s) — ex.: ia-core-harness/openspec/changes/dl-business-rules-validation/design.md
