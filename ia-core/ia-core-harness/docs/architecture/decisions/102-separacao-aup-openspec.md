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

# ADR-102: Separação de Responsabilidades entre AUP (Documentação) e OpenSpec (Codificação)

## Status

✅ Aceito

## Contexto

O harness ia-core-harness utiliza o OpenSpec para especificar mudanças (proposal, design, spec, tasks, CDU, RN, test-cases, scripts Flyway). Com a adoção do AI Unified Process (AUP), é necessário separar claramente:

- **OpenSpec**: artefatos de codificação — o que o código deve fazer, especificações técnicas para implementação
- **AUP (docs/)**: casos de uso, casos de teste e documentação de usuário — documentação para humanos

## Problema

- CDU e TC existem no OpenSpec para codificação, mas não há estrutura dedicada a documentação humana
- Rastreabilidade entre documentação humana e artefatos de codificação não era formalizada

## Decisão

### 1. O OpenSpec continua dono de:

- `openspec/changes/<change>/cdu/` — CDU formais para especificação de codificação
- `openspec/changes/<change>/rn/` — regras de negócio para implementação
- `openspec/changes/<change>/test-cases/` — casos de teste para automação (TDD)
- `openspec/changes/<change>/tasks.md` — tarefas de implementação
- `openspec/changes/<change>/spec.md`, `design.md`, `proposal.md`, `.openspec.yaml`

### 2. O AUP (docs/) passa a ser dono de:

- `docs/use_cases/` — casos de uso documentados para humanos
- `docs/test_cases/` — casos de teste documentados para humanos
- `docs/user_guide/` — guias de usuário por ator

### 3. Rastreabilidade bidirecional

Cada arquivo em `docs/` referencia o artefato original no OpenSpec (e vice-versa):

- `docs/use_cases/CDU001-*.md` → `openspec/changes/<change>/cdu/CDU001/README.md`
- `docs/test_cases/TC-*.md` → `openspec/changes/<change>/test-cases/TC-*.md`

## Consequências

### Positivas

- Separação clara entre documentação para humanos (AUP) e especificação para código (OpenSpec)
- Rastreabilidade formal bidirecional
- Guias de usuário centralizados em `docs/user_guide/`

### Negativas

- Duplicação controlada de CDU/TC entre OpenSpec e docs/
- Overhead de manter sincronia entre as duas estruturas

## Confirmação de Implementação

- A skill `openspec-aup-cycle` orquestra o ciclo SDD integrando OpenSpec, AUP e alethe
- A skill `migrate-openspec-to-aup` migra CDU/TC de OpenSpec para docs/

## Referências

1. ADR-053: CDU para Documentação de Casos de Uso
2. ADR-054: RN para Regras de Negócio
3. ADR-066: OpenSpec para Especificação de Mudanças
4. AI Unified Process (AUP): estrutura de documentação de casos de uso, casos de teste e guias de usuário