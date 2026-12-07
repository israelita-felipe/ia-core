# RN - CancelReason Informado

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CTX_006 |
| Nome | CancelReason Informado |
| Código | CTX_006 |
| Severidade | AVISO |
| Referência CDU | CDU001-ExtracaoConceitosEngenharia |
| Versão | 1.0.0 |
| Fonte | `CancelReasonInformadoRule.java` |

## Descrição

Garante que o motivo do cancelamento seja registrado quando uma operação é cancelada. Se o contexto está cancelado, o campo `cancelReason` deve estar preenchido.

## Contexto

Esta regra garante auditoria adequada de operações canceladas, exigindo que o motivo do cancelamento seja sempre registrado para rastreabilidade e debugging.

## Regras de Negócio

1. **CTX_006.1**: Se o contexto está cancelado, `cancelReason` não pode ser nulo ou vazio em branco.

## Implementação

| Campo | Valor |
|-------|-------|
| Classe | `CancelReasonInformadoRule` |
| Pacote | `com.ia.core.service.context.rules` |
| Módulo | `ia-core-service` |
| Arquivo | `ia-core-service/src/main/java/com/ia/core/service/context/rules/CancelReasonInformadoRule.java` |

## Casos de Teste

| ID | Descrição | Referência |
|----|-----------|------------|
| TC-CTX_006-01 | Verifica que motivo do cancelamento é registrado | TC-ExtracaoConceitos-Engenharia |

## Rastreabilidade

- **CDU**: CDU001-ExtracaoConceitosEngenharia
- **ADR**: ADR-205-padrao-contexto-execucao.md
- **Nível de Confiança**: 🟢 CONFIRMED (código existente)
- **Change**: adaptacao-conceitos-engenharia-harware

## Histórico de Atualizações

| Data | Versão | Descrição |
|------|--------|-----------|
| 2026-12-05 | 1.0.0 | Extraída do código existente durante a fase de extração de conhecimento |