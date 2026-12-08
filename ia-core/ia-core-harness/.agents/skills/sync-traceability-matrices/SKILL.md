---
name: sync-traceability-matrices
description: >-
  Maintain bidirectional traceability between canonical AIUP requirements,
  OpenSpec tasks, executable tests, and code. Domain artifacts in docs/ remain
  canonical; migration is a separate, explicitly approved legacy operation.
allowed-tools: Read, Write, Edit, Bash, Glob, Grep, List, Todowrite
license: MIT
compatibility: Requires ia-core-harness and its traceability validation scripts.
metadata:
  author: ia-core-harness
  version: "2.0.0"
---

# Skill: Synchronize Traceability Matrices

## Purpose

Keep the trace from AIUP domain requirements to implementation current without
moving or duplicating the source artifacts:

`docs/AIUP requirement → OpenSpec task → executable test → source code`

AIUP requirements, use cases/CDUs, business rules/RNs, test cases, and stack
remain canonical in `docs/`. OpenSpec owns change proposals, specs, designs,
tasks, verification, and archiving. This skill synchronizes references and
matrices; it does not migrate domain artifacts as part of normal completion.

## Prerequisites

1. Read `.agents/rules/coding-methodology-governance.md` and the current project
   state.
2. Confirm the OpenSpec task has passed code review and identify its approved
   AIUP references in `docs/`.
3. Locate the traceability matrices and validation script before editing them.
4. If a requirement or artifact is absent or ambiguous, stop and route it to the
   AIUP workflow rather than creating a competing copy in OpenSpec.

## Synchronization

1. Update `rastreabilidade/spec-impact-matrix.md` with each affected AIUP
   requirement, OpenSpec task, code path, test path, and confidence level.
2. Update `rastreabilidade/code-spec-matrix.md` with the reverse mapping from
   changed code/tests to the AIUP requirement and OpenSpec task.
3. Preserve links to the canonical files in `docs/`; do not copy their contents.
4. Run `scripts/validate-rastreabilidade.py` and report any unresolved
   requirement, code, or test mapping. Do not mark the phase approved while
   blocking traceability issues remain.
5. Update `state.json` only according to the active AIUP workflow and actual
   validation results.

## Legacy Migration

Use `migrate-openspec-to-aup` only when a human explicitly authorizes migration
of historical CDU/RN/Test-Case files. Validate AIUP destinations and links
before any source removal; this skill itself never deletes or moves artifacts.

## Guardrails

- Never treat OpenSpec as the canonical source for domain requirements.
- Never create or update domain artifacts in OpenSpec to replace missing AIUP
  approval.
- Never remove an OpenSpec file or directory as part of routine synchronization.
- Never report successful validation unless the validation script completed
  successfully.
- Always preserve bidirectional mapping among AIUP requirement, task, test, and
  code, and report gaps explicitly.
