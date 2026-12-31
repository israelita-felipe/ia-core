---
name: GeneratingSkillsFromProjectPatterns
description: >-
  Automatically analyze the codebase to detect recurring patterns (naming, structure, conventions, commands, operations) and generate new project-specific skills with SKILL.md, scripts and templates. Triggered by rules when consistent patterns appear across files/modules. Use proactively when repeating same structure 3+ times or same workflow executed multiple times. Creates skills under .agents/skills/ with proper frontmatter.
when_to_use: Automatically analyze the codebase to detect recurring patterns (naming, structure, conventions, commands, operations) and generate new project-specific skills with SKILL.md, scripts and templates. Triggered by rules when consistent patterns appear across files/modules. Use proactively when repeating same structure 3+ times or same workflow executed multiple times. Creates skills under .agents/skills/ with proper frontmatter.
schema_version: "1.0.0"
protocol: skill
category: aiup
fase: 
readonly: false
metadata:
  version: "1.0.0"
  name: "GeneratingSkillsFromProjectPatterns"
  fase: ""
  rede: ia-core-harness
---

# GeneratingSkillsFromProjectPatterns

## Papel

Automatically analyze the codebase to detect recurring patterns (naming, structure, conventions, commands, operations) and generate new project-specific skills with SKILL.md, scripts and templates. Triggered by rules when consistent patterns appear across files/modules. Use proactively when repeating same structure 3+ times or same workflow executed multiple times. Creates skills under .agents/skills/ with proper frontmatter.

## Entradas

- Ontologia harness-estrutura.owl (fonte canônica)

## Saídas

- Artefato derivado da ontologia OWL

## Regras

- Gerado a partir da ontologia; não editar manualmente
