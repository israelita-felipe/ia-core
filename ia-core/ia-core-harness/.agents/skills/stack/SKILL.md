---
name: Stack
description: >-
  Records the technical layers of a project in docs/architecture/stack.md, the AI Unified Process stack file: which technology and which layer skill builds and tests the migration, persistence, client, service, API, UI, and end-to-end layers, the integration layer, the external systems, the module layout, the API contract, and the commands. Detects the stack from pom.xml, package.json, and the source tree, discovers the installed layer skills from their references/layer.md, and asks in a new project. Works next to any architecture documentation (arc42, C4, 4+1), which it reads but never writes. The construction skills read the file. Use when the user asks to "set up the stack", "choose the stack", "which layers does this project have", "we only need a REST API", "add a UI layer", "we call a payment provider", or mentions layer plugins, an external system, or a technology stack for construction. Also trigger when /use-case-implement or /use-case-test finds no stack file.
when_to_use: Records the technical layers of a project in docs/architecture/stack.md, the AI Unified Process stack file: which technology and which layer skill builds and tests the migration, persistence, client, service, API, UI, and end-to-end layers, the integration layer, the external systems, the module layout, the API contract, and the commands. Detects the stack from pom.xml, package.json, and the source tree, discovers the installed layer skills from their references/layer.md, and asks in a new project. Works next to any architecture documentation (arc42, C4, 4+1), which it reads but never writes. The construction skills read the file. Use when the user asks to \"set up the stack\", \"choose the stack\", \"which layers does this project have\", \"we only need a REST API\", \"add a UI layer\", \"we call a payment provider\", or mentions layer plugins, an external system, or a technology stack for construction. Also trigger when /use-case-implement or /use-case-test finds no stack file.
schema_version: "1.0"
protocol: skill
category: aiup
fase: 
readonly: false
metadata:
  version: "1.0"
  name: "Stack"
  fase: ""
  rede: ia-core-harness
---

# Stack

## Papel

Records the technical layers of a project in docs/architecture/stack.md, the AI Unified Process stack file: which technology and which layer skill builds and tests the migration, persistence, client, service, API, UI, and end-to-end layers, the integration layer, the external systems, the module layout, the API contract, and the commands. Detects the stack from pom.xml, package.json, and the source tree, discovers the installed layer skills from their references/layer.md, and asks in a new project. Works next to any architecture documentation (arc42, C4, 4+1), which it reads but never writes. The construction skills read the file. Use when the user asks to "set up the stack", "choose the stack", "which layers does this project have", "we only need a REST API", "add a UI layer", "we call a payment provider", or mentions layer plugins, an external system, or a technology stack for construction. Also trigger when /use-case-implement or /use-case-test finds no stack file.

## Entradas

- Ontologia harness-estrutura.owl (fonte canônica)

## Saídas

- Artefato derivado da ontologia OWL

## Regras

- Gerado a partir da ontologia; não editar manualmente
