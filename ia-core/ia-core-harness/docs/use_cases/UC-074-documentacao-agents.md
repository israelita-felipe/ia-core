# UC-074 - Documentação AGENTS.md e Regras de Governança

## Identificador
UC-074

## Objetivo
Atualizar documentação AGENTS.md e regras de governança para refletir a arquitetura híbrida OpenSpec + AIUP e as melhorias de rastreabilidade implementadas.

## Rastreabilidade
- Fonte: Melhorias de Rastreabilidade e Governança SDD
- Artefato OpenSpec: change `2026-12-07-melhorias-rastreabilidade-governanca-sdd`, task T-007
- Documento AUP: este arquivo
- RN vinculados: RN-TRAC-001
- TC vinculados: TC-TRAC-007

## Atores
- Engenheiro de Software (atualiza documentação)
- Analista de QA (valida documentação)

## Pré-condições
- AGENTS.md existente
- Regras de governança existentes
- Melhorias de rastreabilidade implementadas

## Pós-condições
- AGENTS.md atualizado com seções sobre arquitetura híbrida
- Regras de governança atualizadas com melhorias de rastreabilidade
- Documentação explica separação entre OpenSpec e AIUP

## Fluxo principal
1. Revisar AGENTS.md existente
2. Adicionar seções sobre arquitetura híbrida OpenSpec + AIUP
3. Documentar melhorias de rastreabilidade (confidence report, estágio físico, traceabilidade causal)
4. Atualizar regras de governança com novas melhorias
5. Validar que documentação é consistente com implementação

## Fluxos alternativos
- AF-1 (Seção já existe): Seção existente é atualizada em vez de criada

## Fluxos de exceção
- EX-1 (Conflito de documentação): Conflitos são resolvidos com a versão mais recente

## Pós-condições
- AGENTS.md atualizado com melhorias de rastreabilidade
- Regras de governança atualizadas
- Documentação consistente com implementação

## Regras de negócio
- RN-TRAC-001: Níveis de confiança e rastreabilidade documentados

## Casos de teste
- TC-TRAC-007: Validação de documentação AGENTS.md

## Nível de confiança
🟢 CONFIRMED (baseado em requisitos da change)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-harness |
| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |
