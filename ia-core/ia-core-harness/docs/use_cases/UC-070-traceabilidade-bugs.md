# UC-070 - Traceabilidade Causal para Bugs

## Identificador
UC-070

## Objetivo
Implementar estrutura e skill para rastrear defeitos através da stack: SPEC ↔ CODE ↔ TEST ↔ BUG, permitindo análise de impacto e debugging eficiente.

## Rastreabilidade
- Fonte: Melhorias de Rastreabilidade e Governança SDD
- Artefato OpenSpec: change `2026-12-07-melhorias-rastreabilidade-governanca-sdd`, task T-003
- Documento AUP: este arquivo
- RN vinculados: RN-TRAC-003
- TC vinculados: TC-TRAC-003

## Atores
- Engenheiro de Software (implementa estrutura de traceabilidade)
- Analista de QA (valida rastreamento)

## Pré-condições
- Matriz de rastreabilidade existente
- Skills OpenSkill disponíveis

## Pós-condições
- Matriz de rastreabilidade causal mantida em rastreabilidade/bugs-traceability.md
- Cada defeito tem YAML front matter rastreável à spec
- Visual fix plan aprovado antes de mudanças
- DONE.md lock ao fechar defeitos

## Fluxo principal
1. Criar estrutura de matriz de rastreabilidade causal
2. Implementar skill para registrar defeitos com rastreamento
3. Vincular cada bug a spec, código, teste e DONE.md
4. Validar que todo defeito tem visual fix plan aprovado

## Fluxos alternativos
- AF-1 (Bug sem spec): Defeitos sem spec são registrados como GAP

## Fluxos de exceção
- EX-1 (Spec ausente): Criar open question para especificação ausente

## Pós-condições
- Matriz de rastreabilidade causal mantida
- Todo defeito rastreável através da stack

## Regras de negócio
- RN-TRAC-003: Traceabilidade causal obrigatória para defeitos

## Casos de teste
- TC-TRAC-003: Validação de traceabilidade causal

## Nível de confiança
🟢 CONFIRMED (baseado em requisitos da change)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-harness |
| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |
