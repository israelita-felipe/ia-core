# RN-HARNESS-OWL-001 - Ontologia Estrutural Obrigatória

## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| CDU vinculado | UC-100 |

## Visão Geral
O harness DEVE possuir uma ontologia OWL 2 DL que defina sua estrutura completa, servindo como fonte de verdade semântica para governança, validação e roteamento.

## Regra

A ontologia `harness-estrutura.owl` deve ser válida OWL 2 DL e definir a estrutura completa do harness.

## Critérios

- Arquivo carrega sem erros no OWL API
- Perfil OWL 2 DL detectado
- Todas as classes obrigatórias definidas

## Referência
- CDU: UC-100 - Estrutura de Harness com Ontologia OWL 2 DL
- Serviço: HarnessOntologyLoader (ia-core-service)
- Módulo: ia-core-service

## Regras de Negócio

| Nome | Descrição | Critérios | Severidade | Referência CDU |
|------|-----------|-----------|------------|----------------|
| HARNESS-OWL-001.1 | A ontologia `harness-estrutura.owl` deve existir e ser válida OWL 2 DL | O arquivo carrega sem erros no OWL API; OWLOntologyManager cria a ontologia | CRITICAL | UC-100 |
| HARNESS-OWL-001.2 | A ontologia deve definir classes para: Persona, Skill, Fluxo, Fase, Checkpoint, Task, Mudanca, ArtefatoAIUP, ArtefatoOpenSpec, Configuracao, Estado, Rastreabilidade | Todas as classes listadas existem como owl:Class na ontologia | CRITICAL | UC-100 |
| HARNESS-OWL-001.3 | A ontologia deve definir propriedades objeto para relacionar estrutura: temPersona, temSkill, pertenceAoFluxo, estaNaFase, temCheckpoint, geraTask, produzArtefato, dependeDe, versaoDe | Todas as propriedades existem como owl:ObjectProperty com domain/range definidos | CRITICAL | UC-100 |
| HARNESS-OWL-001.4 | A ontologia deve incluir axiomas de subclasse (SubClassOf) para hierarquia de personas e skills | Hierarquia inferível pelo reasoner | HIGH | UC-100 |
| HARNESS-OWL-001.5 | Indivíduos OWL devem ser criados a partir de state.json, config.toml, plan.md | Cada entidade real tem um indivíduo OWL correspondente | HIGH | UC-100 |

## Padrão de Implementação
- Carregar ontologia via `DefaultOwlService` ou equivalente em `ia-core-service`
- Usar `OpenlletReasonerService` para raciocínio OWL 2 DL
- Serializar em Turtle/RDF/XML

## Referências
- docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md
- openspec/changes/ia-core-ontology-harness-estrutura/spec.md