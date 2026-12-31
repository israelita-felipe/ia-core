# RN-HARNESS-OWL-005 - Blast Radius Gate Ontológico

## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| CDU vinculado | UC-100 |

## Visão Geral
Toda mudança deve ser classificada em exatamente uma categoria de blast radius (HARD, SOFT, AUTO) com base em regras determinísticas, e a classificação deve ser armazenada na ontologia.

## Regra

A classificação de blast radius deve ser única por change (HARD > SOFT > AUTO); HARD modifica root invariants e requer aprovação humana; SOFT requer review assíncrono; AUTO prossegue sob engine policy.

## Critérios

- Classificação única registrada por change
- HARD tem aprovação humana registrada antes da implementação
- Regras determinísticas seguidas para classificação

## Referência
- CDU: UC-100 - Estrutura de Harness com Ontologia OWL 2 DL
- Serviço: HarnessBlastRadiusService (ia-core-service)
- Módulo: ia-core-harness

## Regras de Negócio

| Nome | Descrição | Critérios | Severidade | Referência CDU |
|------|-----------|-----------|------------|----------------|
| HARNESS-OWL-005.1 | A classificação de blast radius deve ser única por change (HARD > SOFT > AUTO) | Indivíduo `ClassificacaoBlastRadius` com exatamente um valor | CRITICAL | UC-100 |
| HARNESS-OWL-005.2 | HARD: modifica root invariants (state.json, coding-methodology-governance.md, HARNESS.md, ADRs core, JWT/auth) | Detecção por padrão de arquivo no diff | CRITICAL | UC-100 |
| HARNESS-OWL-005.3 | HARD requer aprovação humana explícita antes de merge | Indivíduo `AprovacaoHumana` com status APROVADO | CRITICAL | UC-100 |
| HARNESS-OWL-005.4 | SOFT: mudanças aditivas a contratos (novos endpoints, campos opcionais) | Detecção por adição de contrato público | MEDIUM | UC-100 |
| HARNESS-OWL-005.5 | SOFT requer review assíncrono (notificação), não bloqueia merge | Registro de review pendente na ontologia | MEDIUM | UC-100 |
| HARNESS-OWL-005.6 | AUTO: refatoração interna, testes, docs, formatação | Apenas membros private/protected, testes, docs | BAIXA | UC-100 |
| HARNESS-OWL-005.7 | AUTO prossegue sob engine policy sem intervenção humana | Registro automático na ontologia | BAIXA | UC-100 |

## Padrão de Implementação
- `scripts/blast_radius.py` classifica antes de cada implementação
- Resultado salvo em state.json.change_tracking.<change>.blast_radius_gates
- validate_change_readiness.py bloqueia se classificação ausente

## Referências
- docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md
- .agents/rules/coding-methodology-governance.md (Gate 7)
- scripts/blast_radius.py
- state.json (seção change_tracking)