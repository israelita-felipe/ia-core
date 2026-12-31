---
name: TestCaseCoverage
description: >-
  Audits an already-automated test case (TC-XXX) — one end-to-end journey across several use cases — against its document and reports a coverage matrix: which Flow rows, Validation items, and postconditions have a test step and code behind them, which are still open, and which test steps have drifted away from the test case. Use when the user asks to "check coverage of TC-001", "is TC-001 completely automated", "audit the journey", "show me the coverage matrix for the test case", "what is still missing for TC-001", or "can I set TC-001 to Automated". This is specification coverage, not line coverage. It reports only, with `html` also as docs/coverage/TC-XXX.html. For projects that record layer plugins in docs/architecture/stack.md; the deprecated aiup-vaadin-jooq and aiup-angular-jpa bring their own /coverage-check TC-XXX. A use case (UC-XXX) is /use-case-coverage. When the user wants the gaps closed rather than listed, use /test-case-implement or /use-case-implement instead.
when_to_use: Audits an already-automated test case (TC-XXX) — one end-to-end journey across several use cases — against its document and reports a coverage matrix: which Flow rows, Validation items, and postconditions have a test step and code behind them, which are still open, and which test steps have drifted away from the test case. Use when the user asks to \"check coverage of TC-001\", \"is TC-001 completely automated\", \"audit the journey\", \"show me the coverage matrix for the test case\", \"what is still missing for TC-001\", or \"can I set TC-001 to Automated\". This is specification coverage, not line coverage. It reports only, with `html` also as docs/coverage/TC-XXX.html. For projects that record layer plugins in docs/architecture/stack.md; the deprecated aiup-vaadin-jooq and aiup-angular-jpa bring their own /coverage-check TC-XXX. A use case (UC-XXX) is /use-case-coverage. When the user wants the gaps closed rather than listed, use /test-case-implement or /use-case-implement instead.
schema_version: "1.0"
protocol: skill
category: aiup
fase: 
readonly: false
metadata:
  version: "1.0"
  name: "TestCaseCoverage"
  fase: ""
  rede: ia-core-harness
---

# TestCaseCoverage

## Papel

Audits an already-automated test case (TC-XXX) — one end-to-end journey across several use cases — against its document and reports a coverage matrix: which Flow rows, Validation items, and postconditions have a test step and code behind them, which are still open, and which test steps have drifted away from the test case. Use when the user asks to "check coverage of TC-001", "is TC-001 completely automated", "audit the journey", "show me the coverage matrix for the test case", "what is still missing for TC-001", or "can I set TC-001 to Automated". This is specification coverage, not line coverage. It reports only, with `html` also as docs/coverage/TC-XXX.html. For projects that record layer plugins in docs/architecture/stack.md; the deprecated aiup-vaadin-jooq and aiup-angular-jpa bring their own /coverage-check TC-XXX. A use case (UC-XXX) is /use-case-coverage. When the user wants the gaps closed rather than listed, use /test-case-implement or /use-case-implement instead.

## Entradas

- Ontologia harness-estrutura.owl (fonte canônica)

## Saídas

- Artefato derivado da ontologia OWL

## Regras

- Gerado a partir da ontologia; não editar manualmente
