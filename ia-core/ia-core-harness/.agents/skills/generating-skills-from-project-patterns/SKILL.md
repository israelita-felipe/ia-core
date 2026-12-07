---
name: generating-skills-from-project-patterns
description: >-
  Automatically analyze the codebase to detect recurring patterns (naming, structure, conventions, commands, operations)
  and generate new project-specific skills with SKILL.md, scripts and templates. Triggered by rules when consistent
  patterns appear across files/modules. Use proactively when repeating same structure 3+ times or same workflow
  executed multiple times. Creates skills under .agents/skills/ with proper frontmatter.
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - skills
  - automation
  - patterns
  - learning
  - project-specific
  - meta
---

# Gerando Skills a partir de Padrões do Projeto

Esta skill analisa o projeto como um todo para identificar padrões consistentes e recorrentes e gera novas skills automaticamente, baseadas no contexto real do repositório.

## Quando usar

- **Padrões repetidos**: Mesma estrutura aparece em 3+ arquivos/módulos
- **Workflows manuais repetitivos**: Mesmo roteiro executado várias vezes
- **Convenções emergentes**: Time segue padrão não documentado
- **Comandos recorrentes**: Sequência de comandos usada frequentemente
- **Novos padrões Vaadin/MVVM/DTO/Service**: Surgem após implementações

## Processo

### 1. Análise global
- Escanear `src/`, `openspec/`, `.agents/` para padrões
- Identificar estruturas repetidas (classes, pacotes, anotações)
- Detectar convenções (nomenclatura, herança, composição)
- Mapear fluxos em ADRs/rules/skills existentes

### 2. Detecção de padrões candidatos
Critérios para gerar skill:
- **Frequência**: >= 3 ocorrências consistentes
- **Consistência**: Mesma estrutura/nomes/padrão
- **Reutilizável**: Aplicável a outros módulos/entidades
- **Não coberto**: Não existe skill cobrindo esse caso exato
- **Valor**: Economiza tempo e reduz erros

### 3. Geração de skill
Criar em `.agents/skills/<nome-kebab-case>/`:
- `SKILL.md` com frontmatter completo (name, description, tags, etc.)
- `templates/` com arquivos modelo quando aplicável
- `scripts/` com scripts auxiliares se útil
- Documentar gatilhos, passos, validação e exemplos reais do projeto

### 4. Integração
- Atualizar indexação (README de skills se regenerável)
- Seguir governança de skills do projeto
- Respeitar modelo híbrido (local tem precedência)

## Regras
- **Baseado em evidências**: Só gerar se houver exemplos reais
- **Não inventar**: Basear em código existente
- **Kebab-case**: Nomes de skills em kebab-case
- **Conciso e acionável**: Focar em "como fazer" prático
- **Contextual**: Incluir referências a ADRs/rules aplicáveis
- **Incremental**: Gerar uma skill por vez, validar antes de criar próxima

## Saída
Skill gerada pronta para uso, com exemplos extraídos do projeto.
