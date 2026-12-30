# jwt-token-revocation Specification

## Purpose

Revogação antecipada de tokens JWT com auditoria, idempotência e propagação por evento de domínio.

## Requirements

### Requirement: A revogação é lógica e auditável
O sistema MUST revogar marcando `status=REVOKED` e preenchendo `revokedAt`, `revokedReason` e `revokedBy`, preservando o histórico. A operação MUST ser idempotente.

#### Scenario: Revogação por jti
- **WHEN** um token `ACTIVE` é revogado por `jti` com motivo e autor
- **THEN** o registro fica `REVOKED` com os campos de auditoria preenchidos

#### Scenario: Revogação por sub
- **WHEN** a revogação por `sub` é solicitada
- **THEN** todos os tokens `ACTIVE` do titular ficam `REVOKED`

#### Scenario: Revogação repetida
- **WHEN** um token já revogado é revogado novamente
- **THEN** os dados originais de auditoria são preservados e nenhum erro de negócio é lançado

### Requirement: A revogação publica evento após persistir
O sistema MUST publicar `TokenRevokedEvent` somente depois de a revogação ser persistida.

#### Scenario: Evento publicado
- **WHEN** a revogação é confirmada
- **THEN** `TokenRevokedEvent` é publicado com `jti`, `sub`, motivo e autor

### Requirement: Tokens expirados são marcados por job
O sistema MUST marcar `EXPIRED` os registros com `exp` no passado por meio de um job periódico, sem tratá-los como revogados.

#### Scenario: Job de expiração
- **WHEN** o job executa com um token vencido e um token válido
- **THEN** apenas o vencido passa a `EXPIRED`
