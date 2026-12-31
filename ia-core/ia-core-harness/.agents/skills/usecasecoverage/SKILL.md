---
name: UseCaseCoverage
description: >-
  Audits an already-implemented use case (UC-XXX) against its specification and reports a coverage matrix: which main success scenario steps, alternative flows, business rules, preconditions, and postconditions have code and tests behind them, which are still open, and which code or tests have drifted away from the specification. Use when the user asks to "check coverage", "run a coverage check", "is UC-001 fully implemented", "is UC-001 completely tested", "audit the use case", "show me the coverage matrix", "do a traceability check", "what is still missing for UC-001", or "can I set the status to Tested". This is specification coverage, not line coverage. It reports only, with `html` also as docs/coverage/UC-XXX.html. For projects that record layer plugins in docs/architecture/stack.md; the deprecated aiup-vaadin-jooq and aiup-angular-jpa have /coverage-check. When the user wants the gaps closed rather than listed, use /use-case-implement or /use-case-test instead. A TC-XXX journey is /test-case-coverage.
when_to_use: Audits an already-implemented use case (UC-XXX) against its specification and reports a coverage matrix: which main success scenario steps, alternative flows, business rules, preconditions, and postconditions have code and tests behind them, which are still open, and which code or tests have drifted away from the specification. Use when the user asks to \"check coverage\", \"run a coverage check\", \"is UC-001 fully implemented\", \"is UC-001 completely tested\", \"audit the use case\", \"show me the coverage matrix\", \"do a traceability check\", \"what is still missing for UC-001\", or \"can I set the status to Tested\". This is specification coverage, not line coverage. It reports only, with `html` also as docs/coverage/UC-XXX.html. For projects that record layer plugins in docs/architecture/stack.md; the deprecated aiup-vaadin-jooq and aiup-angular-jpa have /coverage-check. When the user wants the gaps closed rather than listed, use /use-case-implement or /use-case-test instead. A TC-XXX journey is /test-case-coverage.
schema_version: "1.0"
protocol: skill
category: aiup
fase: 
readonly: false
metadata:
  version: "1.0"
  name: "UseCaseCoverage"
  fase: ""
  rede: ia-core-harness
---

# UseCaseCoverage

## Papel

Audits an already-implemented use case (UC-XXX) against its specification and reports a coverage matrix: which main success scenario steps, alternative flows, business rules, preconditions, and postconditions have code and tests behind them, which are still open, and which code or tests have drifted away from the specification. Use when the user asks to "check coverage", "run a coverage check", "is UC-001 fully implemented", "is UC-001 completely tested", "audit the use case", "show me the coverage matrix", "do a traceability check", "what is still missing for UC-001", or "can I set the status to Tested". This is specification coverage, not line coverage. It reports only, with `html` also as docs/coverage/UC-XXX.html. For projects that record layer plugins in docs/architecture/stack.md; the deprecated aiup-vaadin-jooq and aiup-angular-jpa have /coverage-check. When the user wants the gaps closed rather than listed, use /use-case-implement or /use-case-test instead. A TC-XXX journey is /test-case-coverage.

## Entradas

- Ontologia harness-estrutura.owl (fonte canônica)

## Saídas

- Artefato derivado da ontologia OWL

## Regras

- Gerado a partir da ontologia; não editar manualmente
