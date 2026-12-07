# TC-CTX-006 - CancelReason Informado

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-CTX-006 |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| CDU Referência | CDU-CTX-006 |
| RN Referência | RN-CTX_006 |
| Status | Aprovado |

## Cenário de Teste

Validar que o motivo do cancelamento seja registrado quando uma operação é cancelada.

## Pré-condições

1. Um ServiceExecutionContext foi cancelado (cancelled = true)

## Passos de Teste

| Passo | Ação | Resultado Esperado |
|-------|------|-------------------|
| 1 | Criar contexto cancelado com cancelReason preenchido | Consistente |
| 2 | Criar contexto cancelado com cancelReason nulo | Aviso: "Motivo do cancelamento não foi informado" |
| 3 | Criar contexto cancelado com cancelReason em branco | Aviso: "Motivo do cancelamento não foi informado" |

## Dados de Teste

| Caso | cancelled | cancelReason | Resultado Esperado |
|------|-----------|--------------|-------------------|
| 1 | true | "Usuário solicitou cancelamento" | Consistente |
| 2 | true | null | Aviso WARNING |
| 3 | true | "" | Aviso WARNING |

## Resultado Esperado

- Quando o contexto está cancelado, o cancelReason está preenchido
- Quando cancelReason está ausente, um aviso é gerado para auditoria

## Rastreabilidade

- **CDU**: CDU-CTX-006
- **RN**: RN-CTX_006
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/context/rules/CancelReasonInformadoRule.java:46`
- **Nível de confiança**: 🟢 CONFIRMED