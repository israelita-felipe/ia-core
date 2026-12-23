# TC-CDU103 - Revogação de Token

## Identificador
TC-CDU103

## CDU Relacionado
[UC-103](../use_cases/UC-103-revogar-token.md) - Revogar Token

## RN Relacionada
RN-JWT-002 - Revogação de Token

## Descrição
Verificar a revogação por `jti` e por `sub`, a idempotência e a preservação dos dados de auditoria.

## Pré-condições
- Tokens `ACTIVE` registrados para o `sub` de teste
- Solicitante com permissão de revogação

## Dados de Teste
- `sub`: `usuario-teste`
- tokens ativos: 3
- motivo: `LOGOUT`
- autor: `admin`

## Cenários de Teste

### Cenário 1 - Revogação por jti
**Dado** (Given) um token `ACTIVE` com `jti` conhecido
**Quando** (When) a revogação por `jti` é solicitada com motivo e autor
**Então** (Then) o registro fica `REVOKED` com `revokedAt`, `revokedReason` e `revokedBy` preenchidos
**E** `TokenRevokedEvent` é publicado

### Cenário 2 - Revogação por sub
**Dado** (Given) três tokens `ACTIVE` do mesmo `sub`
**Quando** (When) a revogação por `sub` é solicitada
**Então** (Then) os três registros ficam `REVOKED`

### Cenário 3 - Idempotência
**Dado** (Given) um token já revogado
**Quando** (When) a revogação é repetida
**Então** (Then) os dados originais de auditoria são preservados e nenhuma exceção de negócio é lançada

### Cenário 4 - Revogação por clientId
**Dado** (Given) tokens `ACTIVE` de um mesmo `clientId`
**Quando** (When) a revogação por `clientId` é solicitada
**Então** (Then) todos os tokens do cliente ficam `REVOKED`

### Cenário 5 - Revogação por scope
**Dado** (Given) tokens `ACTIVE` com o scope informado
**Quando** (When) a revogação por `scope` é solicitada
**Então** (Then) todos os tokens com aquele scope ficam `REVOKED`

### Cenário 6 - Sem permissão
**Dado** (Given) um solicitante sem permissão sobre o token
**Quando** (When) a revogação é solicitada
**Então** (Then) o sistema responde 403 sem revelar a existência do token

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service |
| Change | token-storage-management |
| Autor | Israel Araújo |
