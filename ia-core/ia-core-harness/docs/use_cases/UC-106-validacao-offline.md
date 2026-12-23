# UC-106: Validar Token Offline

## Overview
**Use Case ID:** UC-106
**Use Case Name:** Validar Token Offline
**Primary Actor:** Cliente que envia uma requisição com token JWT
**Goal:** Validar cada requisição autenticada com cache local e fallback ao registry, rejeitando tokens revogados ou expirados.
**Requirements:** NFR-JWT-001, NFR-JWT-002
**Status:** Approved

## Identificador
UC-106

## Objetivo
Validar cada requisição autenticada consultando primeiro um cache local e, em caso de ausência, o registry persistido, rejeitando tokens revogados ou expirados com baixa latência.

## Rastreabilidade
- Fonte: change `token-storage-management` (`proposal.md`, `design.md`)
- RN vinculada: RN-JWT-005
- TC vinculado: TC-CDU106
- Módulos: `ia-core-security-service`, `ia-core-rest`

## Atores
- Primário: Cliente que envia uma requisição com token JWT
- Secundário: `CoreJwtAuthenticationFilter`, `JwtTokenValidationService`, cache local, `JwtTokenRegistry`

## Pré-condições
- O registry e o cache estão inicializados

## Pós-condições
- **Sucesso:** o token é aceito apenas se estiver `ACTIVE` e não expirado; o resultado é armazenado no cache com TTL `min(exp - now, 24h)`.
- **Falha:** a requisição é rejeitada (401) sem efeitos colaterais além da atualização do cache.

## Fluxo principal
1. O filtro recebe a requisição com o header `Authorization`.
2. O sistema valida a assinatura e extrai o `jti`.
3. O sistema consulta o cache local pelo `jti`.
4. **Cache hit válido:** o sistema aceita a requisição.
5. **Cache miss:** o sistema consulta o `JwtTokenRegistry`.
6. O sistema confirma que o registro está `ACTIVE` e não expirado.
7. O sistema popula o cache com TTL `min(exp - now, 24h)`.
8. O sistema prossegue com a requisição autenticada.

## Fluxos alternativos
- **AF-1 (token revogado ou expirado no cache) (passo 3):** o sistema rejeita a requisição (401) e remove a entrada. Use case ends.
- **AF-2 (token revogado ou expirado no banco) (passo 6):** o sistema atualiza o cache com o resultado negativo e rejeita a requisição (401). Use case ends.
- **AF-3 (token legado sem `jti` ou sem registro) (passo 2):** o sistema aplica a política fail-closed definida em OQ-JWT-008 (rejeita 401 e registra métrica), exigindo reemissão do token. Use case ends.
- **AF-4 (registry indisponível) (passo 5):** o sistema aplica a política de indisponibilidade definida com o produto, sem aceitar token revogado conhecido no cache. Use case ends.
- **AF-5 (token malformado ou assinatura inválida) (passo 2):** o sistema rejeita a requisição (401). Use case ends.

## Regras de negócio
- RN-JWT-005 - Validação Offline

## Casos de teste
- TC-CDU106 - Validação Offline

## Nível de confiança
🟡 INFERRED (derivado de `design.md`; a dependência de cache e a política de tokens legados estão em aberto)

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
