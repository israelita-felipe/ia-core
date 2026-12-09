# arXiv:2606.23696 — Privacy Engineering: A Systematic Literature Review

## Metadados
- **Título**: Privacy Engineering: A Systematic Literature Review
- **Ano**: 2026
- **arXiv ID**: 2606.23696
- **Link PDF**: https://arxiv.org/html/2606.23696v1

## Resumo
Revisão sistemática da literatura sobre Privacy Engineering. Aborda dimensões como Data Subject Rights Management (extração/gerenciamento de direitos, rolling consent, tooling & dashboards), privacy tactics (anonymize, aggregate, log) bound a componentes como gateways, data stores e API facades, e pattern repositories com decision records para seleção auditável de padrões de privacidade.

## Relevância para lgpd-spec
- **Alta**: Fornece padrões arquiteturais de privacidade (anonymize, aggregate, log) e ferramentas para gerenciamento de direitos do titular (access, deletion, portability).
- **Impacto na spec**: Os módulos de auditoria (LgpdAuditAccess) e eliminação (LgpdErasureService) devem seguir esses padrões de privacy engineering.
