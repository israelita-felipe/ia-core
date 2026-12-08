---
adr: ADR-102
title: core-102:-consolidação-dos-módulos-llm-com-migração-compatível
status: Proposed
deciders: ## Deciders
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-102
title: "CORE-102: Consolidação dos Módulos LLM com Migração Compatível"
status: Proposed
deciders: ## Deciders
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# CORE-102: Consolidação dos Módulos LLM com Migração Compatível

## Status
Proposed — aguardando revisão arquitetural e aprovação da change.

## Deciders
- Israel Felipe de Lima Araújo Silva

## Data
2026-11-23

## Tags
[architecture, llm, migration, compatibility, security]

## Contexto e Problema
A change `ia-core-llm-simplification` propõe consolidar serviços, sessões, ferramentas, configuração e controllers. O inventário precisa distinguir contagem total de fontes da redundância real e manter rastreabilidade de capacidades; a unificação das entidades de sessão também altera dados persistidos. O proprietário escolheu preservar contratos REST existentes durante a transição e permitir mudanças em APIs Java/JPA com migração e versionamento documentados.

## Drivers de Decisão
- Preservar funcionalidade e dados existentes.
- Não usar redução de classes como objetivo que justifique perda de capacidade.
- Preservar contratos REST durante a transição.
- Permitir evolução de APIs Java/JPA com plano de migração/versionamento.
- Evitar exposição de credenciais e execução de ferramentas não autorizadas.

## Opções Consideradas
| Opção | Prós | Contras |
|---|---|---|
| Manter interfaces REST, Java e JPA integralmente compatíveis | Menor impacto para consumidores | Restringe consolidação e pode perpetuar entidades/tabelas legadas |
| Preservar REST e versionar/migrar APIs Java/JPA | Mantém contrato de integração REST e permite refatoração interna | Exige migração documentada e coordenação com consumidores Java |
| Quebrar REST e APIs Java/JPA sem transição | Simplificação mais rápida | Alto risco de regressão e custo para consumidores |

## Decisão
**Proposta:** adotar a segunda opção. Contratos REST existentes permanecem compatíveis durante a transição. APIs Java/JPA podem mudar, desde que inventariadas e acompanhadas de migração/versionamento documentados. A consolidação só remove uma classe ou entidade após demonstrar equivalência funcional, mapear dependências e validar testes. Segredos devem ser fornecidos por referências a mecanismo externo; confirmações de ações críticas são verificadas no servidor e vinculadas à ação e ao usuário.

A proposta não aprova por si só a implementação; a change continua sujeita à validação e aprovação de acordo com o ciclo OpenSpec.

## Consequências
### Positivas
- Redução de risco para consumidores REST.
- Migração Java/JPA explícita e verificável.
- Metas de simplificação baseadas em inventário, não em números arbitrários.
### Negativas
- Parte dos consumidores Java poderá precisar atualizar-se.
- Compatibilidade REST temporária pode exigir adaptadores legados.
### Riscos
- Migração das sessões pode perder campos/relacionamentos se não houver backfill testado.
- Ferramentas genéricas podem perder semântica específica se o mapeamento for incompleto.

## Links
- **Related ADRs:** CORE-015, CORE-017, CORE-024, CORE-037, CORE-097
- **Linked OpenSpec change:** ia-core-llm-simplification

## Referências
- Change: `.agents/openspec/openspec/changes/ia-core-llm-simplification/`
