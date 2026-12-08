# RN-LGPD-004 - Transferência internacional deve respeitar hipóteses do Art. 33

## Visão Geral
Regra de negócio que define as condições para transferência internacional de dados pessoais, conforme Artigo 33 da LGPD (Lei 13.709/2018).

## Referência
- CDU: UC-079 (Gerenciar Transferência Internacional de Dados)
- Módulo: ia-core-lgpd-service
- Change: lgpd-spec

## Regras de Negócio

### RN-LGPD-004.1 - Hipóteses de Transferência
Transferência internacional de dados pessoais só é permitida se houver uma das hipóteses do Artigo 33: país com nível de proteção adequado, garantias contratuais, cláusulas padrão, regras corporativas, selos, certificações, autorização da ANPD, acordo internacional, ou consentimento específico do titular.

**Critério:** Pelo menos uma hipótese do Artigo 33 deve estar atendida para autorizar a transferência.

### RN-LGPD-004.2 - Garantias de Proteção
Quando o país de destino não possui nível de proteção adequado, devem ser oferecidas garantias contratuais (cláusulas contratuais padrão, regras corporativas vinculantes, selos de certificação) que assegurem o nível de proteção equivalente ao da LGPD.

**Critério:** Para países não adequados, o campo `garantias_contratuais` deve estar preenchido e válido.

### RN-LGPD-004.3 - Informação ao Titular
O titular deve ser informado sobre a transferência internacional de seus dados, incluindo o país de destino e as garantias aplicáveis.

**Critério:** O titular deve ser notificado antes ou no momento da transferência internacional.

### RN-LGPD-004.4 - Registro da Transferência
Toda transferência internacional de dados pessoais deve ser registrada no log de auditoria com o país de destino, a hipótese aplicável e as garantias oferecidas.

**Critério:** A transferência deve gerar registro em LgpdAuditAccess com detalhes da operação internacional.

## Regra

Esta regra define os requisitos de negócio aplicáveis.

## Padrão de Implementação
Implementar via Business Rule Chain (ADR-018) com regras: verificar adequação do país → validar hipótese do Artigo 33 → verificar garantias contratuais → notificar titular → autorizar/rejeitar transferência.

## Critérios

| Critério | Valor |
|----------|-------|
| Conformidade | 100% |
| Aplicabilidade | Todas as instâncias |

## Referências
- Lei 13.709/2018 (LGPD), Art. 33
- Change OpenSpec: lgpd-spec
- CDU vinculado: UC-079



## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |

