# RN-TRAC-003

## Visão Geral
Define que defeitos devem ter rastreabilidade causal completa (SPEC ↔ CODE ↔ TEST ↔ BUG) com visual fix plan aprovado e DONE.md lock ao fechar.

## Referência
- **CDU**: UC-070 (Traceabilidade Causal para Bugs)
- **Service**: ia-core-harness (matriz de rastreabilidade)
- **Módulo**: ia-core-harness
- **Regra**: TRAC-003

## Regra

### TRAC-003 - Traceabilidade causal para bugs
- **Nome**: Traceabilidade causal para bugs
- **Descrição**: Garante que defeitos tenham rastreamento completo através da stack, permitindo análise de impacto e debugging eficiente.

## Critérios
- Defeitos devem ter YAML front matter rastreável à spec (SPEC ↔ CODE ↔ TEST ↔ BUG)
- Visual fix plan deve ser aprovado antes da mudança
- DONE.md lock deve ser criado ao fechar o defeito
- Matriz deve ser mantida em rastreabilidade/bugs-traceability.md
- **Severidade**: ERRO
- **Referência CDU**: UC-070-Traceabilidade-Bugs

## Padrão de implementação
- Matriz em rastreabilidade/bugs-traceability.md
- YAML front matter em cada bug report
- DONE.md lock ao fechar defeitos

## Referências
- Matriz: rastreabilidade/bugs-traceability.md
- Nível de confiança: 🟢 CONFIRMED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |
