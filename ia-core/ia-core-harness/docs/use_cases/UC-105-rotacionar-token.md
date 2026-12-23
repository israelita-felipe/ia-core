# UC-105: Rotacionar Token

## Overview
**Use Case ID:** UC-105
**Use Case Name:** Rotacionar Token
**Primary Actor:** Usuário titular do token
**Goal:** Renovar um token ativo com novo prazo (mesmo jti) ou emitir novo token revogando o anterior (novo jti), com limite e auditoria.
**Requirements:** NFR-JWT-002
**Status:** Approved

## Identificador
UC-105

## Objetivo
Renovar um token ativo com novo prazo (mesmo `jti`) ou emitir um novo token revogando o anterior (novo `jti`), com controle de limite e auditoria.

## Rastreabilidade
- Fonte: change `token-storage-management` (`proposal.md`, `design.md`)
- RN vinculada: RN-JWT-004
- TC vinculado: TC-CDU105
- Módulos: `ia-core-security-service`, `ia-core-rest`

## Atores
- Primário: Usuário titular do token
- Secundário: `JwtTokenRotationService`, `JwtTokenRegistry`, `JwtCoreManager`

## Pré-condições
- O token informado é válido e não está revogado
- O modo de rotação está definido (OQ-JWT-005)

## Pós-condições
- **Sucesso:** o token retornado é válido com o novo `exp` (e novo `jti`, se rotacionado); o token anterior está revogado quando o modo é novo `jti`; `TokenRotatedEvent` foi publicado.
- **Falha:** nenhum dado é alterado e o token original permanece como estava.

## Fluxo principal
1. O ator solicita a renovação em `POST /auth/tokens/refresh` informando o token e o modo.
2. O sistema valida o token, a revogação e a autorização.
3. O sistema calcula o novo `exp` respeitando o limite máximo de extensão.
4. **Modo same jti:** o sistema atualiza o `exp` do registro existente.
5. **Modo new jti:** o sistema revoga o registro antigo e registra um novo token com novo `jti`.
6. O sistema publica `TokenRotatedEvent`.
7. O sistema devolve o novo token ao ator.

## Fluxos alternativos
- **AF-1 (token expirado ou revogado) (passo 2):** o sistema recusa a renovação (401). Use case ends.
- **AF-2 (autorização insuficiente) (passo 2):** o sistema recusa a operação (403). Use case ends.
- **AF-3 (limite máximo excedido) (passo 3):** o sistema recusa com mensagem de negócio (400) e mantém o token atual. Use case ends.
- **AF-4 (concorrência: registro alterado por outra requisição) (passos 4-5):** o locking otimista falha; o sistema informa conflito e não altera nada. Use case ends.

## Regras de negócio
- RN-JWT-004 - Rotação Controlada

## Casos de teste
- TC-CDU105 - Rotação de Token

## Nível de confiança
🟡 INFERRED (derivado de `design.md`; os modos de rotação dependem de OQ-JWT-005)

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
