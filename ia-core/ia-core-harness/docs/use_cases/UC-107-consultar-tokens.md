# UC-107: Consultar Tokens

## Overview
**Use Case ID:** UC-107
**Use Case Name:** Consultar Tokens
**Primary Actor:** Usuário titular do token ou administrador autorizado
**Goal:** Permitir que o titular (ou administrador autorizado) consulte o status de um token e liste seus tokens com filtros e paginação.
**Requirements:** NFR-JWT-001
**Status:** Approved

## Identificador
UC-107

## Objetivo
Permitir que o titular (ou administrador autorizado) consulte o status de um token e liste seus tokens com filtros e paginação.

## Rastreabilidade
- Fonte: change `token-storage-management` (`proposal.md`, `design.md`)
- RN vinculada: RN-JWT-006
- TC vinculado: TC-CDU107
- Módulos: `ia-core-security-service`, `ia-core-rest`

## Atores
- Primário: Usuário titular do token ou administrador autorizado
- Secundário: `JwtTokenRegistry`, `TokenManagementController`

## Pré-condições
- O solicitante está autenticado

## Pós-condições
- **Sucesso:** o solicitante recebe o status do `jti` consultado ou a página de tokens filtrada, contendo apenas registros autorizados.
- **Falha:** nenhum dado é exposto e o motivo é informado.

## Fluxo principal
1. O ator solicita `GET /auth/tokens/{jti}/status` ou `GET /auth/tokens` com filtros (`sub`, `clientId`, `status`, faixa de `exp`) e paginação.
2. O sistema valida a autorização do solicitante (OQ-JWT-007).
3. O sistema consulta o `JwtTokenRegistry`.
4. O sistema devolve os dados em DTO de resposta com paginação.

## Fluxos alternativos
- **AF-1 (`jti` inexistente) (passo 3):** o sistema responde 404 sem revelar dados de outro titular. Use case ends.
- **AF-2 (consulta sobre outro titular sem permissão) (passo 2):** o sistema responde 404 para status por `jti` (não revela existência); a listagem é silenciosamente filtrada pelo `sub` do solicitante. Use case ends.
- **AF-3 (nenhum token encontrado) (passo 3):** o sistema devolve lista vazia com paginação. Use case ends.
- **AF-4 (filtro inválido) (passo 1):** o sistema responde 400 com detalhes de validação. Use case ends.

## Regras de negócio
- RN-JWT-006 - Consulta Restrita ao Titular

## Casos de teste
- TC-CDU107 - Consulta de Tokens

## Nível de confiança
🟡 INFERRED (derivado de `design.md`; as regras de autorização dependem de OQ-JWT-007)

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
