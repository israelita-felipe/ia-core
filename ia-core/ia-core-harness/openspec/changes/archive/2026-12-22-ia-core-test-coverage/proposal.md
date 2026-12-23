# Proposal: Cobertura de Testes do ia-core

## Why

O ADR-012 estabelece cobertura mínima de 85% e o gate da change `ia-core-ports-adapters-padronizacao` mediu a realidade atual, muito abaixo da meta:

| Módulo | Cobertura (instruções) |
|---|---:|
| `ia-core-security-service` | 33,6% |
| `ia-core-communication-service` | 6,1% |
| `ia-core-llm-service` | 63,5% |
| `ia-core-security-view` | 3,9% |
| `ia-core-communication-view` | 0,0% |
| `ia-core-quartz-view` | 0,0% |
| `ia-core-llm-view` | 31,5% |

Além disso, o gate `jacoco:check` não está vinculado ao `verify`, então a cobertura não bloqueia regressões. Sem testes, refatorações como a padronização de Ports and Adapters não têm rede de segurança.

## What Changes

- **Configuração JaCoCo**: metas por módulo no pom pai, `jacoco:check` vinculado ao `verify`, exclusões explícitas e justificadas (código gerado, DTOs triviais, enums, builders, mappers gerados).
- **Testes de serviço/integração** por módulo (regras de negócio, validadores, adapters, fluxos).
- **Testes das views** com a suíte gratuita baseada em Spring já existente (view models, managers e componentes Vaadin).
- **Métricas antes/depois** registradas por módulo.

## Out of Scope

- Testes E2E com browser (TestBench) além do já existente.
- Alteração de comportamento de produção.

## Impact

| Área | Impacto |
|---|---|
| 8 módulos ia-core-* | Novos testes e configuração de cobertura |
| `ia-core-harness` | Artefatos OpenSpec/AIUP |

Blast radius esperado: **AUTO** (mudanças em testes e configuração de build).
