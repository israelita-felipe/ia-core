---
name: OpenspecSyncSpecs
description: >-
  Sync delta specs from an OpenSpec change to main specs. Use when the user wants to update main specs with changes from a delta spec, without archiving the change. Also use when the user says "openspec sync" or "opsx sync".
when_to_use: Sync delta specs from an OpenSpec change to main specs. Use when the user wants to update main specs with changes from a delta spec, without archiving the change. Also use when the user says \"openspec sync\" or \"opsx sync\".
schema_version: "1.0"
protocol: skill
category: openspec
fase: 
readonly: false
metadata:
  version: "1.0"
  name: "OpenspecSyncSpecs"
  fase: ""
  rede: ia-core-harness
---

# OpenspecSyncSpecs

## Papel

Sync delta specs from an OpenSpec change to main specs. Use when the user wants to update main specs with changes from a delta spec, without archiving the change. Also use when the user says "openspec sync" or "opsx sync".

## Entradas

- Ontologia harness-estrutura.owl (fonte canônica)

## Saídas

- Artefato derivado da ontologia OWL

## Regras

- Gerado a partir da ontologia; não editar manualmente
