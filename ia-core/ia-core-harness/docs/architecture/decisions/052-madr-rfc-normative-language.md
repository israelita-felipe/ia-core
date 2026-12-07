---
status: accepted
date: 2026-12-05
decision-makers:
  - Equipe de Arquitetura
consulted:
  - Time de Desenvolvimento
informed:
  - Todos os desenvolvedores do harness
---

# ADR-052: Adotar MADR e Linguagem Normativa RFC 2119/8174 nos ADRs

## Status

✅ Aceito

## Contexto e Problema

O harness ia-core-harness precisa de um formato padronizado para seus ADRs (Architecture Decision Records). Atualmente não há ADRs no diretório `docs/architecture/decisions/` do harness, e a adoção de um formato consistente é necessária para garantir rastreabilidade, comparabilidade entre decisões e automação com LLMs.

## Drivers de Decisão

- Consistência entre decisões arquiteturais
- Rastreabilidade de decisões e responsáveis
- Preparo para automação com LLMs e ferramentas de lint
- Clareza sobre obrigatoriedade (MUST/SHOULD/MAY) versus recomendação

## Opções Consideradas

### Opção A: Manter formato variado (sem padrão)

**Prós:**
- Sem curva de aprendizado
- Flexibilidade total

**Contras:**
- Dificulta revisão arquitetural
- Aumenta risco de ADRs incompletos
- Dificulta automação

### Opção B: Adotar MADR (Markdown Architectural Decision Record) com RFC 2119/8174

**Prós:**
- Formato explícito e estruturado
- Melhor rastreabilidade entre decisão, responsáveis e impactos
- Maior clareza sobre obrigatoriedade versus recomendação
- Melhor preparo para automação com LLMs

**Contras:**
- Pequeno overhead na criação de novos ADRs

## Resultado da Decisão

Adotar progressivamente o formato MADR como referência para novos ADRs do harness ia-core-harness, com linguagem normativa RFC 2119/8174.

Todo novo ADR no harness MUST conter:
- Contexto e problema
- Drivers da decisão
- Opções consideradas
- Resultado da decisão
- Consequências positivas e negativas
- Confirmação de implementação ou conformidade
- Referências externas

A linguagem normativa MUST seguir RFC 2119 e RFC 8174:
- `MUST`, `MUST NOT`, `REQUIRED`, `SHALL`, `SHALL NOT`: requisitos absolutos
- `SHOULD`, `SHOULD NOT`, `RECOMMENDED`, `NOT RECOMMENDED`: recomendações com possibilidade justificada de exceção
- `MAY`, `OPTIONAL`: comportamento opcional

## Consequências

### Positivas

- Maior consistência entre ADRs do harness
- Melhor rastreabilidade entre decisão, responsáveis e impactos
- Maior clareza sobre obrigatoriedade versus recomendação
- Melhor preparo para automação com LLMs

### Negativas

- Pequeno aumento de overhead na criação de novos ADRs

## Confirmação de Implementação

- Este ADR (ADR-052) serve como template para novos ADRs do harness
- Todos os ADRs migrados da Bíblia para o harness devem seguir este formato

## Referências

1. MADR — Markdown Architectural Decision Records: https://adr.github.io/madr/
2. RFC 2119 — Key words for use in RFCs to Indicate Requirement Levels: https://www.rfc-editor.org/rfc/rfc2119
3. RFC 8174 — Ambiguity of Uppercase vs Lowercase in RFC 2119 Key Words: https://www.rfc-editor.org/rfc/rfc8174