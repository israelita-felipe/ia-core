---
name: DelegateTasksViaAlethe
description: >-
  Classifica cada tarefa e subtarefa antes do despacho e orienta o uso exclusivo da configuração global do Alethe, incluindo espera pelo resultado aninhado.

when_to_use: Antes de encaminhar qualquer tarefa ou subtarefa do ia-core-harness.
schema_version: "1"
protocol: skill
category: orchestration
fase: 
readonly: false
metadata:
  version: "1"
  name: "DelegateTasksViaAlethe"
  fase: ""
  rede: ia-core-harness
---

# DelegateTasksViaAlethe

## Papel

Classifica cada tarefa e subtarefa antes do despacho e orienta o uso exclusivo da configuração global do Alethe, incluindo espera pelo resultado aninhado.


## Entradas

- Ontologia harness-estrutura.owl (fonte canônica)

## Saídas

- Artefato derivado da ontologia OWL

## Regras

- Gerado a partir da ontologia; não editar manualmente
