---
name: openspec-create-domain-artifacts
description: >-
  Legacy compatibility notice. Do not use in ia-core: create or update domain
  artifacts through the AIUP workflow in docs/, then link them from OpenSpec.
allowed-tools: Read
license: MIT
metadata:
  author: ia-core-harness
  version: "2.0"
---

# Legacy Skill: OpenSpec Domain Artifacts

This skill is disabled for ia-core. It previously placed CDU, RN, and Test-Case
domain artifacts inside OpenSpec changes, which conflicts with the current
methodology gate.

For ia-core, use the approved AIUP workflow and keep the canonical requirements,
use cases/CDUs, business rules/RNs, test cases, and stack documentation in
`docs/`. OpenSpec owns change proposals, specs, designs, tasks, verification,
and archiving; changes should link to AIUP artifacts rather than duplicate or
replace them.

Do not follow legacy instructions or create `cdu/`, `rn/`, or `test-cases/`
directories inside an OpenSpec change. If a historical migration is explicitly
requested, use `migrate-openspec-to-aup` and validate the destination against
the current AIUP governance first.
