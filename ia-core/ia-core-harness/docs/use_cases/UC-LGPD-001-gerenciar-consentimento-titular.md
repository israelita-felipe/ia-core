# UC-LGPD-001 - Gerenciar Consentimento do Titular

## Identificador
UC-LGPD-001

## Titulo
Gerenciar Consentimento do Titular

## Descricao
Caso de uso para registro, consulta, atualização e revogação de consentimento do titular de dados pessoais, conforme Lei Geral de Proteção de Dados (LGPD - Lei 13.709/2018), Artigos 7º e 18.

## Rastreabilidade
- Fonte: change lgpd-spec (openspec/changes/lgpd-spec/)
- Regra de negocio: RN-LGPD-001 (Consentimento deve ser livre, informado e inequívoco)
- ADR vinculado: ADR-003 (Translator para i18n), ADR-018 (Business Rule Chain Pattern), ADR-019 (Service Validator Pattern)
- Change OpenSpec: lgpd-spec
- Documento AUP: este arquivo

## Atores
- Titular de Dados Pessoais
- Encarregado de Proteção de Dados (DPO)
- Controlador de Dados

## Pré-condições
- Módulo ia-core-lgpd-model compilado e disponível
- Anotações LGPD (@LgpdConsent, @LgpdPersonalData, @LgpdLegalBasis) definidas
- Entidade LgpdConsent persistível no banco de dados com campos ISO/IEC TS 27560:2023 (legalBasis, jurisdiction, storageCondition, consentStatus, indicationMethod, indicationAtTime)

## Pós-condições
- Consentimento registrado conforme ISO/IEC TS 27560:2023 (Consent Record estruturado)
- Consentimento pode ser consultado pelo titular
- Consentimento pode ser revogado a qualquer momento
- Revogação é propagada a terceiros/processadores (RevocationPropagationService)
- Log de auditoria da operação é gravado

## Objetivo
Garantir que o tratamento de dados pessoais tenha base legal no consentimento do titular, com possibilidade de revogação a qualquer momento e comunicação consistente da revogação a terceiros, conforme Art. 7º e Art. 18 da LGPD e padrão ISO/IEC TS 27560:2023.

## Fluxo principal
1. Titular acessa o canal de consentimento (view ou REST)
2. Sistema apresenta os termos de consentimento com propósito, categoria de dados, base legal e versão
3. Titular manifesta consentimento livre, informado e inequívoco
4. Sistema registra o consentimento conforme ISO/IEC TS 27560:2023 com timestamp, versão, endereço IP, método de indicação
5. Sistema gera comprovante de consentimento (Consent Receipt) para o titular
6. Sistema envia notificação de confirmação ao titular

## Fluxos alternativos
- A1: Titular revoga consentimento previamente dado
  1. Titular solicita revogação do consentimento
  2. Sistema valida identidade do titular
  3. Sistema marca o consentimento como REVOGADO com timestamp (consentStatus)
  4. Sistema interrompe o tratamento de dados baseado nesse consentimento
  5. Sistema propaga a revogação a terceiros/processadores via RevocationPropagationService
  6. Sistema notifica o titular da revogação efetivada
  7. Sistema registra a revogação em log de auditoria com indicação de terceiros notificados

- A2: Terceiro não confirma recebimento da revogação
  1. RevocationPropagationService tenta notificar terceiro com retry e backoff exponencial
  2. Falha persistente é registrada para retry posterior (não impede revogação local)
  3. DPO é alertado sobre falha de propagação para ação manual

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Regra de negocio | RN-LGPD-001 |
| Caso de teste vinculado | TC-LGPD-001 |
| Change OpenSpec | lgpd-spec |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
