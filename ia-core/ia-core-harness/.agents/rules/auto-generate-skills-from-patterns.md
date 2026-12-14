---
name: auto-generate-skills-from-patterns
description: >
  Detecta padrões consistentes e repetidos no projeto e gera automaticamente
  novas skills específicas do projeto.
category: governance
when_to_use: Ative quando identificar padrões repetitivos (estrutura de classes, workflows, convenções emergentes, padrões Vaadin/MVVM, DTO/Service/Client, comandos recorrentes, OpenSpec/domain artifacts) que merecem uma skill própria.
tools:
  - Read
  - Grep
  - Glob
  - List
schema_version: "1"
protocol: rules
readonly: true
metadata:
  version: "1.0.0"
  persona: "auto-generate-skills-from-patterns"
  argument-hint: "[padrão identificado] | [contexto do projeto]"
  fase: "governanca"
  rede: "ia-core-harness"
  permissions:
    read: allow
    glob: allow
    grep: allow
    list: allow
---

# Auto-Geração de Skills a partir de Padrões Consistentes

Sempre que identificar padrões consistentes e repetidos no projeto, DEVE criar novas skills automaticamente.

## Quando ativar

Ative a skill `generating-skills-from-project-patterns` sempre que:
- **Estrutura repetida**: Mesma classe/pacote/padrão aparece em >= 3 locais distintos
- **Workflow repetitivo**: Mesmo roteiro executado manualmente múltiplas vezes
- **Convenção emergente**: Padrão seguido consistentemente mas não documentado em skill
- **Padrão Vaadin/MVVM**: Novos PageView/ListView/FormView seguem estrutura idêntica
- **DTO/Service/Client**: Criação segue sequência mecânica repetida
- **Comandos recorrentes**: Mesma sequência de comandos usada frequentemente
- **OpenSpec/domain artifacts**: Fluxo repetitivo merece skill própria

## Requisitos para geração
- **Evidências reais**: Basear em código existente (mínimo 3 exemplos)
- **Consistência**: Padrão deve ser consistente entre exemplos
- **Reutilizável**: Aplicável a outros casos futuros
- **Não coberto**: Não existe skill em `.agents/skills/` cobrindo adequadamente
- **Valor prático**: Reduz trabalho repetitivo ou previne erros

## Comportamento
1. **Observar**: Durante trabalho normal, detectar padrões
2. **Analisar**: Usar `generating-skills-from-project-patterns` para analisar globalmente
3. **Propor**: Gerar skill com nome descritivo em kebab-case
4. **Validar**: Incluir exemplos reais extraídos do projeto
5. **Criar**: Salvar em `.agents/skills/<nome>/SKILL.md` (+ templates/scripts se útil)
6. **Integrar**: Seguir governança e respeitar precedência local

## Diretrizes
- Priorizar padrões mais frequentes e com maior impacto
- Gerar skill minimalista mas completo (frontmatter + passos + exemplos + validação)
- Referenciar ADRs/rules relevantes quando aplicável
- Não duplicar skills existentes
- Respeitar modelo híbrido (Biblia local tem precedência)
- Focar em **como fazer** no contexto deste projeto, não genérico
