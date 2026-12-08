# arXiv:2405.04528 — Implementing ISO/IEC TS 27560:2023 Consent Records and Receipts for GDPR and DGA

## Metadados
- **Título**: Implementing ISO/IEC TS 27560:2023 Consent Records and Receipts for GDPR and DGA
- **Ano**: 2024
- **arXiv ID**: 2405.04528
- **Link PDF**: https://arxiv.org/html/2405.04528v1

## Resumo
Apresenta implementação de registros de consentimento (Consent Records) e recibos (Consent Receipts) seguindo o padrão ISO/IEC TS 27560:2023 para GDPR e DGA. Inclui campos obrigatórios como dataSubject, dataController, dataProcessor, jurisdiction, applicableLaw, legalBasis, process, purpose, personalData, storageCondition, notice, impactAssessment, involvementControl, rights, consentStatus. Fornece modelo JSON estruturado para rastreabilidade completa de consentimento.

## Relevância para lgpd-spec
- **Alta**: O UC-LGPD-001 propõe registro de consentimento com versão, propósito e timestamp. O padrão ISO/IEC TS 27560 fornece um modelo canônico para esses registros, incluindo campos como hasLegalBasis, hasConsentStatus, hasIndicationMethod, hasIndicationAtTime.
- **Impacto na spec**: A entidade LgpdConsent deve seguir a estrutura do padrão ISO/IEC TS 27560 para garantir interoperabilidade e rastreabilidade de consentimento.
