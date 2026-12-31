---
name: OpenspecAupCycle
description: >-
  Orquestra o ciclo completo SDD (Specification-Driven Development) integrando OpenSpec (controle de changes e tasks), AIUP (fonte de verdade dos requisitos e artefatos de domínio) e Alethe (orquestração de workers). OpenSpec controla a mudança; AIUP mantém os casos de uso, regras, testes e stack canônicos; Alethe despacha para os workers permitidos pela configuração global.
when_to_use: Orquestra o ciclo completo SDD (Specification-Driven Development) integrando OpenSpec (controle de changes e tasks), AIUP (fonte de verdade dos requisitos e artefatos de domínio) e Alethe (orquestração de workers). OpenSpec controla a mudança; AIUP mantém os casos de uso, regras, testes e stack canônicos; Alethe despacha para os workers permitidos pela configuração global.
schema_version: "1.0.0"
protocol: skill
category: openspec
fase: 
readonly: false
metadata:
  version: "1.0.0"
  name: "OpenspecAupCycle"
  fase: ""
  rede: ia-core-harness
---

# OpenspecAupCycle

## Papel

Orquestra o ciclo completo SDD (Specification-Driven Development) integrando OpenSpec (controle de changes e tasks), AIUP (fonte de verdade dos requisitos e artefatos de domínio) e Alethe (orquestração de workers). OpenSpec controla a mudança; AIUP mantém os casos de uso, regras, testes e stack canônicos; Alethe despacha para os workers permitidos pela configuração global.

## Entradas

- Ontologia harness-estrutura.owl (fonte canônica)

## Saídas

- Artefato derivado da ontologia OWL

## Regras

- Gerado a partir da ontologia; não editar manualmente
