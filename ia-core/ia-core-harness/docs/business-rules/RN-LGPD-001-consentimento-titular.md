# RN-LGPD-001 - Consentimento deve ser livre, informado e inequívoco

## Visão Geral
Regra de negócio que define os requisitos para validação de consentimento do titular de dados pessoais, conforme Artigo 7º e Artigo 11 da LGPD (Lei 13.709/2018).

## Referência
- CDU: UC-076 (Gerenciar Consentimento do Titular)
- Módulo: ia-core-lgpd-service
- Change: lgpd-spec
- Padrão: ISO/IEC TS 27560:2023 (Consent Records and Receipts)

## Regras de Negócio

### RN-LGPD-001.1 - Consentimento Livre
O consentimento do titular não pode ser obtido mediante coação, condicionamento ou oferta de vantagens indevidas. Qualquer indício de condicionamento invalida o consentimento.

**Critério:** O campo `condicionado` deve ser falso e o campo `livre` deve ser verdadeiro no registro de consentimento.

### RN-LGPD-001.2 - Consentimento Informado
O titular deve receber informações claras, adequadas e ostensivas sobre a finalidade do tratamento, o tipo de dados coletados, o uso que será feito e os eventuais compartilhamentos antes de manifestar consentimento.

**Critério:** O campo `informacoes_fornecidas` deve ser verdadeiro e o campo `versao_termos` deve estar preenchido.

### RN-LGPD-001.3 - Consentimento Inequívoco
O consentimento deve ser manifestação clara e positiva da vontade do titular. Aceitação tácita ou silêncio não constituem consentimento válido.

**Critério:** O campo `manifestacao_positiva` deve ser verdadeiro. Aceitações por omissão são rejeitadas.

### RN-LGPD-001.4 - Modelo de Consentimento ISO/IEC TS 27560:2023
O registro de consentimento deve seguir o padrão ISO/IEC TS 27560:2023 para garantir rastreabilidade e interoperabilidade.

**Critério:** O registro deve conter: dataSubject, dataController, applicableLaw, legalBasis, process, purpose, personalData, consentStatus, indicationMethod, indicationAtTime, storageCondition.

### RN-LGPD-001.5 - Revogação com Comunicação a Terceiros
A revogação de consentimento deve ser comunicada a todos os terceiros/processadores que receberam os dados, de forma consistente e uniforme. A falha na comunicação não impede a revogação local, mas deve ser registrada para retry posterior.

**Critério:** A revogação deve gerar registro em RevocationPropagationService com status de cada terceiro notificado. O endpoint de revogação deve estar disponível e a operação deve ser registrada com timestamp.

## Regra

Esta regra define os requisitos de negócio aplicáveis.

## Padrão de Implementação
Implementar via Business Rule Chain (ADR-018) com regras sequenciais: validar livre → validar informado → validar inequívoco → validar modelo ISO 27560 → permitir revogação → propagar revogação a terceiros. Usar Service Validator (ADR-019) para registro dinâmico de validadores. Todas as mensagens via Translator (ADR-003) com chaves `lgpd.consentimento.*`.

## Critérios

| Critério | Valor |
|----------|-------|
| Conformidade | 100% |
| Aplicabilidade | Todas as instâncias |

## Referências
- Lei 13.709/2018 (LGPD), Art. 7º, inciso I e Art. 11
- ISO/IEC TS 27560:2023 (Consent Records and Receipts)
- Change OpenSpec: lgpd-spec
- CDU vinculado: UC-076
- Artigo: arXiv:2411.15414 (consent revocation compliance - 74% de violação quando terceiros não são notificados)



## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |

