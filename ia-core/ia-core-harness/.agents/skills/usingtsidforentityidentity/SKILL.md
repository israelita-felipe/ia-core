---
name: UsingTsidForEntityIdentity
description: >-
  Using TSID (Time-Sorted Unique Identifier) as the entity ID generation strategy for JPA entities to guarantee uniqueness in distributed environments, temporal ordering, and avoid ID conflicts during data migrations. Use when creating a new JPA entity, operating in distributed environments with multiple nodes, avoiding ID collisions during data migrations or merges, preventing predictable IDs in public APIs, or requiring temporal record ordering without a date field.
when_to_use: Using TSID (Time-Sorted Unique Identifier) as the entity ID generation strategy for JPA entities to guarantee uniqueness in distributed environments, temporal ordering, and avoid ID conflicts during data migrations. Use when creating a new JPA entity, operating in distributed environments with multiple nodes, avoiding ID collisions during data migrations or merges, preventing predictable IDs in public APIs, or requiring temporal record ordering without a date field.
schema_version: "1.0.0"
protocol: skill
category: aiup
fase: 
readonly: false
metadata:
  version: "1.0.0"
  name: "UsingTsidForEntityIdentity"
  fase: ""
  rede: ia-core-harness
---

# UsingTsidForEntityIdentity

## Papel

Using TSID (Time-Sorted Unique Identifier) as the entity ID generation strategy for JPA entities to guarantee uniqueness in distributed environments, temporal ordering, and avoid ID conflicts during data migrations. Use when creating a new JPA entity, operating in distributed environments with multiple nodes, avoiding ID collisions during data migrations or merges, preventing predictable IDs in public APIs, or requiring temporal record ordering without a date field.

## Entradas

- Ontologia harness-estrutura.owl (fonte canônica)

## Saídas

- Artefato derivado da ontologia OWL

## Regras

- Gerado a partir da ontologia; não editar manualmente
