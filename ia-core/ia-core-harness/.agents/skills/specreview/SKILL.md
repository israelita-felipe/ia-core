---
name: SpecReview
description: >-
  Reviews the specification artifacts in docs/ (requirements, use case diagram, use cases, test cases, BPMN models, entity model, glossary, ADRs) against each other: a deterministic lint that can block a build (missing specifications, duplicate or unresolved ids, uncovered FRs, unmapped BPMN activities, actor mismatches, weak words, glossary synonyms, blocking questions, unlinked ADRs) and an advisory semantic review (contradicting or duplicated rules, wrong level of detail, missing alternative flows, untestable rules, ambiguity), plus a traceability matrix, requirement coverage, an HTML report, and a change impact analysis of what a changed requirement, rule, or use case affects. Use when the user asks to "review the specs", "lint the use cases", "find contradictions", "is this use case ready", "show the traceability matrix", "which use cases realize FR-014", "are all requirements covered", "HTML report", "what does FR-014 affect", "impact analysis", or wants a CI spec gate. It never edits a specification.
when_to_use: Reviews the specification artifacts in docs/ (requirements, use case diagram, use cases, test cases, BPMN models, entity model, glossary, ADRs) against each other: a deterministic lint that can block a build (missing specifications, duplicate or unresolved ids, uncovered FRs, unmapped BPMN activities, actor mismatches, weak words, glossary synonyms, blocking questions, unlinked ADRs) and an advisory semantic review (contradicting or duplicated rules, wrong level of detail, missing alternative flows, untestable rules, ambiguity), plus a traceability matrix, requirement coverage, an HTML report, and a change impact analysis of what a changed requirement, rule, or use case affects. Use when the user asks to \"review the specs\", \"lint the use cases\", \"find contradictions\", \"is this use case ready\", \"show the traceability matrix\", \"which use cases realize FR-014\", \"are all requirements covered\", \"HTML report\", \"what does FR-014 affect\", \"impact analysis\", or wants a CI spec gate. It never edits a specification.
schema_version: "1.0"
protocol: skill
category: aiup
fase: 
readonly: false
metadata:
  version: "1.0"
  name: "SpecReview"
  fase: ""
  rede: ia-core-harness
---

# SpecReview

## Papel

Reviews the specification artifacts in docs/ (requirements, use case diagram, use cases, test cases, BPMN models, entity model, glossary, ADRs) against each other: a deterministic lint that can block a build (missing specifications, duplicate or unresolved ids, uncovered FRs, unmapped BPMN activities, actor mismatches, weak words, glossary synonyms, blocking questions, unlinked ADRs) and an advisory semantic review (contradicting or duplicated rules, wrong level of detail, missing alternative flows, untestable rules, ambiguity), plus a traceability matrix, requirement coverage, an HTML report, and a change impact analysis of what a changed requirement, rule, or use case affects. Use when the user asks to "review the specs", "lint the use cases", "find contradictions", "is this use case ready", "show the traceability matrix", "which use cases realize FR-014", "are all requirements covered", "HTML report", "what does FR-014 affect", "impact analysis", or wants a CI spec gate. It never edits a specification.

## Entradas

- Ontologia harness-estrutura.owl (fonte canônica)

## Saídas

- Artefato derivado da ontologia OWL

## Regras

- Gerado a partir da ontologia; não editar manualmente
