---
name: MigrateOpenspecToAup
description: >-
  Migra artefatos de domínio legados encontrados no OpenSpec para a estrutura canônica do AIUP em docs/. Use somente para migração explicitamente solicitada; após validação, docs/ é a fonte de verdade e OpenSpec apenas referencia os artefatos.
when_to_use: Migra artefatos de domínio legados encontrados no OpenSpec para a estrutura canônica do AIUP em docs/. Use somente para migração explicitamente solicitada; após validação, docs/ é a fonte de verdade e OpenSpec apenas referencia os artefatos.
schema_version: "1.0.0"
protocol: skill
category: openspec
fase: 
readonly: false
metadata:
  version: "1.0.0"
  name: "MigrateOpenspecToAup"
  fase: ""
  rede: ia-core-harness
---

# MigrateOpenspecToAup

## Papel

Migra artefatos de domínio legados encontrados no OpenSpec para a estrutura canônica do AIUP em docs/. Use somente para migração explicitamente solicitada; após validação, docs/ é a fonte de verdade e OpenSpec apenas referencia os artefatos.

## Entradas

- Ontologia harness-estrutura.owl (fonte canônica)

## Saídas

- Artefato derivado da ontologia OWL

## Regras

- Gerado a partir da ontologia; não editar manualmente
