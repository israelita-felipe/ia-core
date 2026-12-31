# RN-HARNESS-OWL-010 - TDD Red→Green→Refactor com Ontologia

## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| CDU vinculado | UC-100 |

## Visão Geral
Quando houver cenário executável, cada TC AIUP deve mapear para pelo menos um teste executável, seguindo TDD Red→Green→Refactor, com a ontologia registrando qual TC é validado por qual teste.

## Regra

Cada TC mapeia para pelo menos um teste executável; TDD Red→Green→Refactor evidenciado; impedimento técnico registrado se teste prévio não for possível; cobertura mínima 85%.

## Critérios

- Cada TC aplicável tem pelo menos um teste executável vinculado
- Ciclo TDD Red→Green→Refactor evidenciado com teste falhando primeiro
- Cobertura mínima de 85% verificada via JaCoCo

## Referência
- CDU: UC-100 - Estrutura de Harness com Ontologia OWL 2 DL
- Serviço: HarnessTDDService (ia-core-service)
- Módulo: ia-core-harness

## Regras de Negócio

| Nome | Descrição | Critérios | Severidade | Referência CDU |
|------|-----------|-----------|------------|----------------|
| HARNESS-OWL-010.1 | Cada TC aplicável deve mapear para pelo menos um teste executável | Propriedade `validaTC` ligando teste ao TC | CRITICAL | UC-100 |
| HARNESS-OWL-010.2 | TDD Red→Green→Refactor deve ser evidenciado | Teste falha (Red) antes do código, passa (Green) após, refatorado (Refactor) | CRITICAL | UC-100 |
| HARNESS-OWL-010.3 | Impedimento técnico ao teste prévio deve ser registrado em vez de declarar TDD sem evidência | Indivíduo `ImpedimentoTecnico` com justificativa | HIGH | UC-100 |
| HARNESS-OWL-010.4 | Cobertura mínima de 85% (ADR-012), target 90%+, critical paths 100% | JaCoCo report verificado | HIGH | UC-100 |

## Padrão de Implementação
- Indivíduo `TesteExecutavel` vinculado ao TC via `validaTC`
- Indivíduo `CicloTDD` com fases Red/Green/Refactor
- Relatório JaCoCo vinculado à ontologia

## Referências
- docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md
- .agents/rules/coding-methodology-governance.md (Gate 2, TDD)
- ADR-012 (cobertura de testes)
- scripts/ (testes)