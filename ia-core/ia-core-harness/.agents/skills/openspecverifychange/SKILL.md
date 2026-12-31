---
name: OpenspecVerifyChange
description: >-
  Verify implementation matches OpenSpec change artifacts. Use when the user wants to validate that implementation is complete, correct, and coherent before archiving. Also use when the user says "openspec verify" or "opsx verify".
when_to_use: Verify implementation matches OpenSpec change artifacts. Use when the user wants to validate that implementation is complete, correct, and coherent before archiving. Also use when the user says \"openspec verify\" or \"opsx verify\".
schema_version: "1.0"
protocol: skill
category: openspec
fase: 
readonly: false
metadata:
  version: "1.0"
  name: "OpenspecVerifyChange"
  fase: ""
  rede: ia-core-harness
---

# OpenspecVerifyChange

## Papel

Verify implementation matches OpenSpec change artifacts. Use when the user wants to validate that implementation is complete, correct, and coherent before archiving. Also use when the user says "openspec verify" or "opsx verify".

## Entradas

- Ontologia harness-estrutura.owl (fonte canônica)

## Saídas

- Artefato derivado da ontologia OWL

## Regras

- Gerado a partir da ontologia; não editar manualmente
