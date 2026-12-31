---
name: UseCaseDiagram
description: >-
  Creates or updates PlantUML use case diagrams (docs/use_cases.puml) from the requirements catalog: identifies primary and secondary actors, derives one use case per user goal with a UC-XXX id traced to its functional requirements, draws include and extend relationships, and keeps a split by module. Use when the user asks to "create a use case diagram", "draw a UML use case diagram", "map actors to use cases", "add a use case to the diagram", "generate a .puml file", or mentions PlantUML, use case overview, actor diagram, or system use cases. Class, sequence, and ER diagrams are not use case diagrams; the entity model is /entity-model.
when_to_use: Creates or updates PlantUML use case diagrams (docs/use_cases.puml) from the requirements catalog: identifies primary and secondary actors, derives one use case per user goal with a UC-XXX id traced to its functional requirements, draws include and extend relationships, and keeps a split by module. Use when the user asks to \"create a use case diagram\", \"draw a UML use case diagram\", \"map actors to use cases\", \"add a use case to the diagram\", \"generate a .puml file\", or mentions PlantUML, use case overview, actor diagram, or system use cases. Class, sequence, and ER diagrams are not use case diagrams; the entity model is /entity-model.
schema_version: "1.0"
protocol: skill
category: aiup
fase: 
readonly: false
metadata:
  version: "1.0"
  name: "UseCaseDiagram"
  fase: ""
  rede: ia-core-harness
---

# UseCaseDiagram

## Papel

Creates or updates PlantUML use case diagrams (docs/use_cases.puml) from the requirements catalog: identifies primary and secondary actors, derives one use case per user goal with a UC-XXX id traced to its functional requirements, draws include and extend relationships, and keeps a split by module. Use when the user asks to "create a use case diagram", "draw a UML use case diagram", "map actors to use cases", "add a use case to the diagram", "generate a .puml file", or mentions PlantUML, use case overview, actor diagram, or system use cases. Class, sequence, and ER diagrams are not use case diagrams; the entity model is /entity-model.

## Entradas

- Ontologia harness-estrutura.owl (fonte canônica)

## Saídas

- Artefato derivado da ontologia OWL

## Regras

- Gerado a partir da ontologia; não editar manualmente
