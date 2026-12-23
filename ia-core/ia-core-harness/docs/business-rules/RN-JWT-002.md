# RN-JWT-002 - Revogação de Token

## Visão Geral
Um token pode ser revogado antes da expiração natural, por `jti` ou por `sub`, preservando auditoria e idempotência.

## Referência
- **CDU**: UC-103 - Revogar Token
- **Casos de teste**: TC-CDU103
- **Módulo**: ia-core-security-service

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| ID | RN-JWT-002 |
| Módulo | ia-core-security-service |
| CDU vinculado | UC-103 |
| Change | token-storage-management |

## Regra
### RN-JWT-002 - Revogação de Token
- **Nome**: Revogação de token
- **Descrição**: A revogação é lógica (`status=REVOKED`) e registra `revokedAt`, `revokedReason` e `revokedBy`. São revogados por `jti`, `sub`, `clientId` e `scope` (OQ-JWT-004).

## Critérios
- Somente `ACTIVE` pode transitar para `REVOKED`.
- A revogação deve ser idempotente: repetir a operação não altera os dados de auditoria originais.
- `TokenRevokedEvent` deve ser publicado após a revogação persistida.
- O solicitante deve estar autorizado (OQ-JWT-007).
- Tokens expirados devem ser marcados `EXPIRED` por job, não revogados.

**Severidade**: ERRO
**Referência CDU**: UC-103-revogar-token

## Padrão de Implementação
`JwtTokenRevocationService` sobre `JwtTokenRegistryService`; eventos via `ApplicationEventPublisher`.

## Referências
- RFC 7009 (OAuth 2.0 Token Revocation)
- Classe: `com.ia.core.security.model.jwt.JwtTokenStatus`
- Nível de confiança: 🟡 INFERRED (derivado do design; implementação pendente)
