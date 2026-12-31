---
name: VisorUiSpecExtractor
description: >-
  Extrai specs de UI (screenshots via Visor e tokens de design) para views Vaadin que não têm especificação correspondente. Vincula cada spec ao UC correspondente.

when_to_use: Ative quando houver views Vaadin sem specs de UI correspondentes em docs/ui/.
schema_version: "1"
protocol: rules
category: governance
fase: 
readonly: false
metadata:
  version: "1"
  name: "VisorUiSpecExtractor"
  fase: ""
  rede: ia-core-harness
---

# VisorUiSpecExtractor

## Papel

Extrai specs de UI (screenshots via Visor e tokens de design) para views Vaadin que não têm especificação correspondente. Vincula cada spec ao UC correspondente.


## Entradas

- Ontologia harness-estrutura.owl (fonte canônica)

## Saídas

- Artefato derivado da ontologia OWL

## Regras

- Gerado a partir da ontologia; não editar manualmente
