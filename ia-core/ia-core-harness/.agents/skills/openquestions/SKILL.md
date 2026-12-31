---
name: OpenQuestions
description: >-
  Keeps the log of open questions about the specification in docs/open_questions.md: records a question on a use case step, alternative flow, business rule, requirement, glossary term, or entity with the next OQ-XXX id, lists the questions filtered by use case, status, or blocking, records a person's answer, and withdraws a question that no longer applies. Owns the format every other skill appends in. Use when the user asks to "record an open question", "add a question for the product owner", "list the open questions", "which questions block UC-003", "answer OQ-002", "assign OQ-003 to P. Meier", "withdraw OQ-004", or mentions open questions, specification gaps, or docs/open_questions.md. It never resolves a question: putting the answer into the specification is /use-case-spec, /requirements, or /entity-model.
when_to_use: Keeps the log of open questions about the specification in docs/open_questions.md: records a question on a use case step, alternative flow, business rule, requirement, glossary term, or entity with the next OQ-XXX id, lists the questions filtered by use case, status, or blocking, records a person's answer, and withdraws a question that no longer applies. Owns the format every other skill appends in. Use when the user asks to \"record an open question\", \"add a question for the product owner\", \"list the open questions\", \"which questions block UC-003\", \"answer OQ-002\", \"assign OQ-003 to P. Meier\", \"withdraw OQ-004\", or mentions open questions, specification gaps, or docs/open_questions.md. It never resolves a question: putting the answer into the specification is /use-case-spec, /requirements, or /entity-model.
schema_version: "1.0"
protocol: skill
category: aiup
fase: 
readonly: false
metadata:
  version: "1.0"
  name: "OpenQuestions"
  fase: ""
  rede: ia-core-harness
---

# OpenQuestions

## Papel

Keeps the log of open questions about the specification in docs/open_questions.md: records a question on a use case step, alternative flow, business rule, requirement, glossary term, or entity with the next OQ-XXX id, lists the questions filtered by use case, status, or blocking, records a person's answer, and withdraws a question that no longer applies. Owns the format every other skill appends in. Use when the user asks to "record an open question", "add a question for the product owner", "list the open questions", "which questions block UC-003", "answer OQ-002", "assign OQ-003 to P. Meier", "withdraw OQ-004", or mentions open questions, specification gaps, or docs/open_questions.md. It never resolves a question: putting the answer into the specification is /use-case-spec, /requirements, or /entity-model.

## Entradas

- Ontologia harness-estrutura.owl (fonte canônica)

## Saídas

- Artefato derivado da ontologia OWL

## Regras

- Gerado a partir da ontologia; não editar manualmente
