# CDU-CTX-006 - CancelReason Informado

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-CTX-006 |
| Nome | CancelReason Informado |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-service |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-CTX_006 |

## Descrição do Caso de Uso

Garante que o motivo do cancelamento seja registrado quando uma operação é cancelada. Se o contexto está cancelado, o campo cancelReason deve estar preenchido para rastreabilidade e auditoria.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Domínio | Executa operações que podem ser canceladas | Primário |
| ServiceExecutionContext | Contém o motivo do cancelamento | Secundário |

## Pré-condições

1. O contexto de execução foi cancelado (cancelled = true)

## Pós-condições

### Sucesso

- O motivo do cancelamento está registrado (cancelReason não é nulo ou vazio)

### Falha

- O contexto está cancelado mas não há motivo registrado → aviso de validação

## Fluxo Principal

**Given**: Um contexto de execução cancelado

**When**: O sistema verifica se cancelReason está preenchido

**Then**:
- Se cancelReason não é nulo e não está em branco → consistente
- Se cancelReason é nulo ou vazio → aviso de validação

## Regras de Negócio

| ID | Regra |
|----|-------|
| CTX_006 | CancelReason Informado |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| cancelled | boolean | Indica se a operação foi cancelada |
| cancelReason | String | Motivo do cancelamento |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| validate | void validate(T object, ValidationResult result) |
| getCode | String getCode() → "CTX_006" |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Severidade**: AVISO (não bloqueante)
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-CTX_006

## Rastreabilidade

- **CDU**: CDU-CTX-006
- **RN**: RN-CTX_006
- **ADR**: ADR-205-padrao-contexto-execucao.md
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/context/rules/CancelReasonInformadoRule.java:46`