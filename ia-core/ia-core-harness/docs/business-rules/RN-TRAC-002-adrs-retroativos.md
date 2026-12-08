# RN-TRAC-002

## Visão Geral
Define que decisões arquiteturais implícitas encontradas no código existente devem ser documentadas como ADRs retroativos seguindo o ciclo de vida Proposed → Accepted/Rejected → Superseded.

## Referência
- **CDU**: UC-069 (ADRs Retroativos)
- **Service**: ia-core-harness (skill reverse-engineer)
- **Módulo**: ia-core-harness
- **Regra**: TRAC-002

## Regra

### TRAC-002 - ADRs retroativos
- **Nome**: ADRs retroativos
- **Descrição**: Garante que decisões arquiteturais implícitas encontradas no código existente que não tenham ADR em docs/architecture/decisions/ sejam extraídas como ADRs retroativos.

## Critérios
- Cada decisão arquitetural implícita deve ser documentada como ADR retroativo
- ADRs retroativos devem seguir ciclo de vida Proposed → Accepted/Rejected → Superseded
- ADRs históricos nunca devem ser deletados, apenas marcados como Superseded com links cruzados
- Cada ADR deve incluir metadados completos (status, deciders, data, tags, links)
- ADRs devem ser armazenados em docs/architecture/decisions/retroativos/
- **Severidade**: ERRO
- **Referência CDU**: UC-069-ADRs-Retroativos

## Padrão de implementação
- ADRs em docs/architecture/decisions/retroativos/
- Formato YAML front matter com metadados completos
- Links cruzados para ADRs supersedidos

## Referências
- Skill: reverse-engineer
- Diretório: docs/architecture/decisions/retroativos/
- Nível de confiança: 🟢 CONFIRMED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |
