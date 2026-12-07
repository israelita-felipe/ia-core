# UC-069 - ADRs Retroativos

## Identificador
UC-069

## Objetivo
Executar reverse-engineer em módulos sem specs e documentar decisões arquiteturais implícitas como ADRs retroativos.

## Rastreabilidade
- Fonte: Melhorias de Rastreabilidade e Governança SDD
- Artefato OpenSpec: change `2026-12-07-melhorias-rastreabilidade-governanca-sdd`, task T-002
- Documento AUP: este arquivo
- RN vinculados: RN-TRAC-002
- TC vinculados: TC-TRAC-002

## Atores
- Arquiteto de Software (executa reverse-engineer)
- Engenheiro de Software (documenta ADRs)

## Pré-condições
- Módulos sem specs identificados
- Skill reverse-engineer disponível

## Pós-condições
- Pelo menos 5 ADRs retroativos criados em docs/architecture/decisions/retroativos/
- Cada ADR documenta decisão arquitetural implícita encontrada no código
- ADRs seguem ciclo de vida Proposed → Accepted/Rejected

## Fluxo principal
1. Identificar módulos sem specs em docs/
2. Executar skill reverse-engineer para extrair use cases e entity model
3. Identificar decisões arquiteturais implícitas no código
4. Criar ADRs retroativos para cada decisão identificada
5. Validar que cada ADR segue o ciclo de vida adequado

## Fluxos alternativos
- AF-1 (Módulo sem código): Módulos sem código Java são ignorados

## Fluxos de exceção
- EX-1 (Decisão ambígua): Decisões ambíguas são marcadas como Proposed para revisão

## Pós-condições
- Pelo menos 5 ADRs retroativos criados
- Decisões arquiteturais documentadas e rastreáveis

## Regras de negócio
- RN-TRAC-002: ADRs retroativos devem seguir ciclo de vida adequado

## Casos de teste
- TC-TRAC-002: Validação de ADRs retroativos

## Nível de confiança
🟢 CONFIRMED (baseado em requisitos da change)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-harness |
| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |
