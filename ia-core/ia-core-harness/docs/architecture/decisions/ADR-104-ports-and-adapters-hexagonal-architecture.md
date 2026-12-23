---
adr: ADR-104
title: "ADR-104: Ports and Adapters (Hexagonal Architecture)"
status: Proposed
deciders: Israel Felipe de Lima Araújo Silva
data: 2026-12-21
tags:
  - adr
  - decisao-arquitetural
  - architecture
  - ports-and-adapters
---

# ADR-104: Ports and Adapters (Hexagonal Architecture)

## Status
Accepted - decisão formalizada com base em literature review (arXiv:2512.08657, arXiv:2607.06471) que demonstra que Hexagonal Architecture é padrão maduro (11.91% dos repositórios DDD) e que sem linting arquitetural automatizado, 80% dos microserviços violam Ports and Adapters.

## Deciders
- Israel Felipe de Lima Araújo Silva

## Data
**Date:** 2026-12-21

## Tags
[architecture, ports-and-adapters, hexagonal, dependency-rule, usecase, repository-port]

## Contexto e Problema
O ia-core tem uma implementação parcial de Ports and Adapters restrita ao eixo de persistência (17 `*RepositoryPort` + 16 `*JpaRepositoryAdapter`). Faltam conceitos e enforcement:

- Não há Driving Ports de negócio específicos (`*UseCase` além dos CRUD genéricos).
- Services injetam `*Repository` JPA diretamente (23 pontos de injeção), violando a regra de dependência inward.
- View Managers implementam `*UseCase` em vez de consumi-lo (9 managers).
- Não há adapter de entrada intermediário na view.
- Não há verificação automatizada (ArchUnit).

## Drivers de Decisão
- Aplicar a regra de dependência inward no domínio.
- Permitir testar services sem banco (mockando ports).
- Encapsular consultas de domínio nos ports.
- Padronizar a fronteira view ↔ REST.
- Prevenir erosão arquitetural com testes.
- Não criar novos módulos nem mudar o comportamento funcional.

## Decisão
Adotar formalmente Ports and Adapters:

- **Driving Ports**: `*UseCase` nos módulos `*-service-model`, estendendo `BaseUseCase<T, D>`.
- **Driven Ports**: `*RepositoryPort` nos módulos `*-service`, estendendo `RepositoryPort<T, ID>` com métodos de negócio.
- **Driving Adapters**: controllers REST e `*UseCaseFeignAdapter` na view.
- **Driven Adapters**: `*JpaRepositoryAdapter` e adapters de sistemas externos.
- **Regra de dependência**: domínio/serviço dependem de ports; infraestrutura (JPA, Spring MVC, Vaadin) fica nos adapters.
- **Enforcement**: testes ArchUnit em cada módulo garantem a regra.

## Consequências
**Positivas**: domínio isolado de infraestrutura; testes sem banco; ports expressam o domínio; arquitetura verificada automaticamente.

**Negativas/custos**: mais interfaces e configuração; migração de 23 pontos de injeção; necessidade de adapters Feign na view; dependência de teste ArchUnit (`archunit-junit5`).

**Neutras**: entidades e DTOs permanecem; nenhuma migration de schema é criada por esta decisão.

## Alternativas Consideradas
- Manter apenas Ports de persistência (status quo): não resolve o acoplamento do domínio.
- Aplicar Clean Architecture completa (ADR-067): mais camadas do que o projeto precisa; Ports and Adapters cobre a regra de dependência com menos cerimônia.

## Referências
- Change `ia-core-ports-adapters-padronizacao`
- `RN-PA-001` (dependência inward), `RN-PA-002` (ArchUnit), `RN-PA-003` (port compliance), `RN-PA-004` (view manager)
- ADR-067 (Clean Architecture)
