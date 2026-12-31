# RN-HARNESS-OWL-007 - Confiança por Afirmação (G-001)

## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| CDU vinculado | UC-100 |

## Visão Geral
Cada afirmação nas especificações do harness deve ser marcada individualmente com nível de confiança: 🟢 CONFIRMED (arquivo+linha), 🟡 INFERRED ou 🔴 GAP.

## Regra

100% das afirmações devem ter nível de confiança definido; CONFIRMED referencia arquivo e linha; INFERRED requer revisão; GAP requer validação humana; relatório gerado em docs/coverage/confidence-report.md.

## Critérios

- 100% das afirmações classificadas com nível de confiança
- CONFIRMED referencia arquivo e linha de código
- GAP registrado como questão aberta (OQ-XXX) em docs/open_questions.md

## Referência
- CDU: UC-100 - Estrutura de Harness com Ontologia OWL 2 DL
- Serviço: HarnessConfidenceService (ia-core-service)
- Módulo: ia-core-harness

## Regras de Negócio

| Nome | Descrição | Critérios | Severidade | Referência CDU |
|------|-----------|-----------|------------|----------------|
| HARNESS-OWL-007.1 | 100% das afirmações devem ter nível de confiança definido | Nenhuma afirmação sem classificação | CRITICAL | UC-100 |
| HARNESS-OWL-007.2 | CONFIRMED deve referenciar arquivo e linha de código | Propriedade `fonteArquivo` e `numeroLinha` no indivíduo | CRITICAL | UC-100 |
| HARNESS-OWL-007.3 | INFERRED é deduzido de padrões, pode estar incorreto | Requer revisão antes de aprovação | MEDIUM | UC-100 |
| HARNESS-OWL-007.4 | GAP não é determinável do código, requer validação humana | Registrado em docs/open_questions.md como OQ-XXX | HIGH | UC-100 |
| HARNESS-OWL-007.5 | Relatório de confiança gerado em docs/coverage/confidence-report.md | Script `validate_confidence_levels.py` executa validação | HIGH | UC-100 |

## Padrão de Implementação
- Indivíduo `Afirmacao` com propriedade `nivelConfianca` (CONFIRMED/INFERRED/GAP)
- Propriedade `fonteArquivo` e `numeroLinha` para CONFIRMED
- Script de validação de níveis de confiança

## Referências
- docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md
- docs/open_questions.md
- docs/coverage/confidence-report.md
- scripts/validate_confidence_levels.py
- .agents/rules/coding-methodology-governance.md (Gate 2, G-001)