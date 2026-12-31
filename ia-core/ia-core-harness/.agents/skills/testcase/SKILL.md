---
name: TestCase
description: >-
  Creates end-to-end test case documents (TC-*.md) that chain several use cases into one user journey with a step-by-step Flow table, concrete test data, and final validations. Use when the user asks to "create a test case", "write a test case", "define an end-to-end scenario", "document a user journey for testing", "chain use cases into a test", or mentions a test case document, TC-001, journey test, or end-to-end test scenario. Also trigger whenever the user lists several use case IDs (UC-*) and wants one test definition spanning them, or wants test cases derived from a business process (BP-001), a BPMN process model, or a .bpmn file (one test case per path through the process), or wants an existing one brought back in line with its use cases (/test-case TC-001) — the resulting TC-* document is what /test-case-implement TC-001 (layer plugins) or a stack's /playwright-test TC-001 automates.
when_to_use: Creates end-to-end test case documents (TC-*.md) that chain several use cases into one user journey with a step-by-step Flow table, concrete test data, and final validations. Use when the user asks to \"create a test case\", \"write a test case\", \"define an end-to-end scenario\", \"document a user journey for testing\", \"chain use cases into a test\", or mentions a test case document, TC-001, journey test, or end-to-end test scenario. Also trigger whenever the user lists several use case IDs (UC-*) and wants one test definition spanning them, or wants test cases derived from a business process (BP-001), a BPMN process model, or a .bpmn file (one test case per path through the process), or wants an existing one brought back in line with its use cases (/test-case TC-001) — the resulting TC-* document is what /test-case-implement TC-001 (layer plugins) or a stack's /playwright-test TC-001 automates.
schema_version: "1.0"
protocol: skill
category: aiup
fase: 
readonly: false
metadata:
  version: "1.0"
  name: "TestCase"
  fase: ""
  rede: ia-core-harness
---

# TestCase

## Papel

Creates end-to-end test case documents (TC-*.md) that chain several use cases into one user journey with a step-by-step Flow table, concrete test data, and final validations. Use when the user asks to "create a test case", "write a test case", "define an end-to-end scenario", "document a user journey for testing", "chain use cases into a test", or mentions a test case document, TC-001, journey test, or end-to-end test scenario. Also trigger whenever the user lists several use case IDs (UC-*) and wants one test definition spanning them, or wants test cases derived from a business process (BP-001), a BPMN process model, or a .bpmn file (one test case per path through the process), or wants an existing one brought back in line with its use cases (/test-case TC-001) — the resulting TC-* document is what /test-case-implement TC-001 (layer plugins) or a stack's /playwright-test TC-001 automates.

## Entradas

- Ontologia harness-estrutura.owl (fonte canônica)

## Saídas

- Artefato derivado da ontologia OWL

## Regras

- Gerado a partir da ontologia; não editar manualmente
