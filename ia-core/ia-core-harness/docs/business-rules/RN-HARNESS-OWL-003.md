# RN-HARNESS-OWL-003 - Rastreabilidade Causal Ontológica

## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| CDU vinculado | UC-100 |

## Visão Geral
Toda mudança de código deve ter rastreabilidade bidirecional modelada na ontologia: requisito AIUP (CDU/RN/TC) ↔ task OpenSpec ↔ código ↔ teste.

## Regra

Cada task OpenSpec deve referenciar CDU/RN/TC AIUP; cada arquivo de código alterado deve ter indivíduo OWL vinculado à task; cada teste executável deve mapear para pelo menos um TC AIUP.

## Critérios

- Cada task tem referência a pelo menos um CDU, um RN e um TC
- Cada arquivo alterado tem indivíduo OWL vinculado à task
- Cada teste executável mapeia para pelo menos um TC AIUP

## Referência
- CDU: UC-100 - Estrutura de Harness com Ontologia OWL 2 DL
- Serviço: HarnessTraceabilityService (ia-core-service)
- Módulo: ia-core-harness

## Regras de Negócio

| Nome | Descrição | Critérios | Severidade | Referência CDU |
|------|-----------|-----------|------------|----------------|
| HARNESS-OWL-003.1 | Cada task OpenSpec deve referenciar CDU/RN/TC AIUP | Propriedade `referenciaCDU`, `referenciaRN`, `referenciaTC` no indivíduo da task | CRITICAL | UC-100 |
| HARNESS-OWL-003.2 | Cada arquivo de código alterado deve ter indivíduo OWL vinculado à task | Propriedade `alteraArquivo` ligando task ao arquivo | HIGH | UC-100 |
| HARNESS-OWL-003.3 | Cada teste executável deve mapear para pelo menos um TC AIUP | Propriedade `validaTC` ligando teste ao caso de teste | HIGH | UC-100 |
| HARNESS-OWL-003.4 | Matrizes de rastreabilidade (spec-impact-matrix, code-spec-matrix) devem ser deriváveis da ontologia | Consultas SPARQL geram as matrizes | MEDIUM | UC-100 |
| HARNESS-OWL-003.5 | GAPs de confiança (🔴) devem ser indivíduos OWL com estado `requerValidacaoHumana` | Indivíduo `GapDeConfianca` vinculado à afirmação | HIGH | UC-100 |

## Padrão de Implementação
- Propriedades objeto para rastreabilidade (referenciaCDU, referenciaRN, referenciaTC, alteraArquivo, validaTC)
- Indivíduo `GapDeConfianca` para afirmações 🔴
- SPARQL queries para geração de matrizes

## Referências
- docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md
- .agents/rules/coding-methodology-governance.md
- rastreabilidade/spec-impact-matrix.md
- rastreabilidade/code-spec-matrix.md