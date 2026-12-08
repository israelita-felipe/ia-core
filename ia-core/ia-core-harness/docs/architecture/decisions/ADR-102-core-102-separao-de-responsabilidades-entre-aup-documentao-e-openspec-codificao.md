---
adr: ADR-102
title: core-102:-separação-de-responsabilidades-entre-aup-(documentação)-e-openspec-(codificação)
status: Aceito
deciders: Equipe de Arquitetura
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-102
title: "CORE-102: Separação de Responsabilidades entre AUP (Documentação) e OpenSpec (Codificação)"
status: Aceito
deciders: Equipe de Arquitetura
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# CORE-102: Separação de Responsabilidades entre AUP (Documentação) e OpenSpec (Codificação)

## Status
Aceito

## Contexto
O framework ia-core utiliza CDU/ na raiz e OpenSpec em `.agents/openspec/changes/` para especificar mudanças. Com a adoção do AI Unified Process (AUP), é necessário separar claramente:

- **OpenSpec**: artefatos de codificação — especificações técnicas para implementação, CDU/RN/test-cases para automação, scripts de migração, tasks.
- **AUP (docs/)**: casos de uso, casos de teste e documentação de usuário — documentação para humanos, guias, rastreabilidade funcional.

## Decisão

### 1. O OpenSpec continua dono de:
- `.agents/openspec/changes/<change>/cdu/` — CDU formais para especificação de codificação
- `.agents/openspec/changes/<change>/rn/` — regras de negócio para implementação
- `.agents/openspec/changes/<change>/test-cases/` — casos de teste para automação (TDD)
- `.agents/openspec/changes/<change>/tasks.md` — tarefas de implementação
- Scripts Flyway e classes Java
- CDU/RN na raiz (`CDU/`, `RN/`) continuam como fontes para casos de uso e regras de negócio

### 2. O AUP (docs/) passa a ser dono de:
- `docs/use_cases/` — casos de uso documentados para humanos (cópia/adaptação dos CDU)
- `docs/test_cases/` — casos de teste documentados para humanos (cópia/adaptação dos TC)
- `docs/user_guide/` — guias de usuário por ator/módulo

### 3. Rastreabilidade bidirecional
Cada arquivo em `docs/` referencia o artefato original (CDU raiz ou OpenSpec), e vice-versa.

### 4. Regra de implementação
- Código de produção é guiado pelos artefatos do OpenSpec e CDU/RN.
- Documentação humana é guiada pelos arquivos em `docs/`.
- Nenhum código de produção é escrito antes dos artefatos obrigatórios estarem validados (ADR CORE-098).

## Data
2026-11-29

## Referências
- CORE-053: CDU para Documentação de Casos de Uso
- CORE-054: RN para Regras de Negócio
- CORE-066: OpenSpec para Especificação de Mudanças
- CORE-097: TDD guiado por Test-Cases
- CORE-098: Ciclo de Implementação de Agentes
- AI Unified Process (AUP)
