# RN-TRAC-001

## Visão Geral
Define que todos os artefatos AIUP (CDU, RN, TC) devem ter nível de confiança definido (🟢 CONFIRMED, 🟡 INFERRED, 🔴 GAP) e que relatórios de confiança devem ser gerados periodicamente.

## Referência
- **CDU**: UC-068 (Confidence Report Automatizado), UC-074 (Documentação AGENTS.md)
- **Service**: ia-core-harness (scripts de validação)
- **Módulo**: ia-core-harness
- **Regra**: TRAC-001

## Regra

### TRAC-001 - Níveis de confiança obrigatórios
- **Nome**: Níveis de confiança obrigatórios
- **Descrição**: Garante que todo artefato AIUP tenha nível de confiança definido individualmente e que relatórios de confiança sejam gerados para rastrear a qualidade das especificações.
- **Critérios**:
  - Cada especificação (CDU, RN, TC) deve ter nível de confiança definido individualmente
  - Níveis válidos: 🟢 CONFIRMED (arquivo+linha), 🟡 INFERRED, 🔴 GAP
  - GAPs devem ser registrados como questões em aberto em docs/open_questions.md
  - Relatório de confiança deve ser gerado como output da validação
  - Relatório deve ser salvo em docs/coverage/confidence-report.md
- **Severidade**: ERRO
- **Referência CDU**: UC-068-Confidence-Report, UC-074-Documentacao-Agents

## Critérios
- Cada especificação (CDU, RN, TC) deve ter nível de confiança definido individualmente
- Níveis válidos: 🟢 CONFIRMED (arquivo+linha), 🟡 INFERRED, 🔴 GAP
- GAPs devem ser registrados como questões em aberto em docs/open_questions.md
- Relatório de confiança deve ser gerado como output da validação
- Relatório deve ser salvo em docs/coverage/confidence-report.md

## Padrão de implementação
- Script de validação em scripts/validate_confidence_levels.py
- Relatório gerado em docs/coverage/confidence-report.md
- Marcações individuais em cada artefato AIUP

## Referências
- Classe: scripts/validate_confidence_levels.py
- Relatório: docs/coverage/confidence-report.md
- Nível de confiança: 🟢 CONFIRMED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |
