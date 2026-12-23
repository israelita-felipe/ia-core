# UC-103: Revogar Token

## Overview
**Use Case ID:** UC-103
**Use Case Name:** Revogar Token
**Primary Actor:** Usuário titular do token ou administrador autorizado
**Goal:** Invalidar tokens antes da expiração natural, por jti, sub, clientId ou scope, com auditoria e propagação por evento.
**Requirements:** NFR-JWT-002
**Status:** Approved

## Identificador
UC-103

## Objetivo
Permitir que um token emitido seja invalidado antes da expiração natural, por token específico ou por titular, com registro de auditoria.

## Rastreabilidade
- Fonte: change `token-storage-management` (`proposal.md`, `design.md`)
- RN vinculadas: RN-JWT-002, RN-JWT-003
- TC vinculados: TC-CDU103, TC-CDU104
- Módulos: `ia-core-security-service`, `ia-core-rest`

## Atores
- Primário: Usuário titular do token ou administrador autorizado
- Secundário: `JwtTokenRevocationService`, `JwtTokenRegistry`, cache local

## Pré-condições
- O solicitante está autenticado
- O registry de tokens está disponível

## Pós-condições
- **Sucesso:** os tokens alvo ficam com `status=REVOKED`, `revokedAt`, `revokedReason` e `revokedBy` preenchidos; `TokenRevokedEvent` é publicado e o cache é invalidado.
- **Falha:** nenhum token é alterado e o motivo é informado ao solicitante.

## Fluxo principal
1. O ator solicita a revogação informando `jti`, `sub`, `clientId` ou `scope`.
2. O sistema valida a autorização do solicitante (OQ-JWT-007).
3. O sistema localiza os tokens alvo com `status=ACTIVE`.
4. O sistema marca cada token como `REVOKED` com data, motivo e autor.
5. O sistema publica `TokenRevokedEvent`.
6. O listener de cache invalida as entradas dos `jti` revogados.
7. O listener de auditoria LGPD registra a revogação em `LgpdAuditAccess`.
8. A próxima requisição com o token revogado é rejeitada na validação.
9. O sistema confirma a revogação ao solicitante.

## Fluxos alternativos
- **AF-1 (sem permissão) (passo 2):** o sistema recusa a operação (403) sem revelar a existência do token. Use case ends.
- **AF-2 (nenhum token ativo encontrado) (passo 3):** o sistema responde de forma idempotente (sem erro de negócio) e registra que nada foi revogado. Use case ends.
- **AF-3 (token já revogado) (passo 4):** a revogação é idempotente; os dados de auditoria originais são preservados. Use case continues at step 7.
- **AF-4 (falha ao invalidar o cache) (passo 6):** o evento é reentregue; o token permanece revogado no banco e o cache expira pelo TTL. Use case continues at step 9.
- **AF-5 (evento duplicado) (passos 6-7):** o processamento é idempotente e não gera efeitos repetidos. Use case ends.
- **AF-6 (falha em um listener) (passos 6-7):** o evento é reenfileirado e os demais listeners seguem; a validação continua rejeitando o token pelo banco. Use case continues at step 9.
- **AF-7 (múltiplos nós sem Redis) (passo 6):** apenas o nó que processou o evento invalida o cache; os demais mantêm a entrada até o TTL (OQ-JWT-010). Use case continues at step 8.

## Regras de negócio
- RN-JWT-002 - Revogação de Token
- RN-JWT-003 - Revogação em Cascata

## Casos de teste
- TC-CDU103 - Revogação de Token
- TC-CDU104 - Revogação em Cascata

## Nível de confiança
🟡 INFERRED (derivado de `design.md`; os serviços de revogação ainda não existem)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service |
| Change | token-storage-management |
| Autor | Israel Araújo |

## Preconditions
_Ver Pré-condições._

## Main Success Scenario
_Ver Fluxo principal._

## Alternative Flows
_Ver Fluxos alternativos._

## Postconditions
### Success Postconditions
_Ver Pós-condições._

### Failure Postconditions
_Ver Pós-condições._

## Business Rules
_Ver Regras de negócio._
