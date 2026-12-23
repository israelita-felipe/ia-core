# UC-102: Emitir Token

## Overview
**Use Case ID:** UC-102
**Use Case Name:** Emitir Token
**Primary Actor:** Usuário autenticado
**Goal:** Emitir um token JWT (access ou refresh) para um usuário autenticado e registrá-lo no registry antes da entrega.
**Requirements:** NFR-JWT-002
**Status:** Approved

## Identificador
UC-102

## Objetivo
Registrar os metadados de cada token JWT emitido (access e refresh) pelo sistema, para que revogação, rotação e validação offline tenham uma fonte de verdade persistida.

## Rastreabilidade
- Fonte: change `token-storage-management` (`proposal.md`, `design.md`)
- Nível: subfunção `<<include>>` dos fluxos de autenticação (UC-056 Login e UC-058 Refresh), mantida como UC própria para rastrear o registry
- RN vinculada: RN-JWT-001
- TC vinculado: TC-CDU102
- Módulos: `ia-core-security-model`, `ia-core-security-service`

## Atores
- Primário: Usuário autenticado (recebe o token)
- Secundário: `JwtCoreManager`, `JwtTokenRegistry`, banco de dados

## Pré-condições
- A emissão de token JWT está configurada (segredo e expiração definidos)
- A tabela `JWT_TOKEN_RECORD` existe no banco

## Pós-condições
- **Sucesso:** existe um `JwtTokenRecord` com `status=ACTIVE` para o `jti` emitido e `TokenIssuedEvent` foi publicado após o commit.
- **Falha:** nenhum registro parcial permanece e nenhum token é entregue ao cliente.

## Fluxo principal
1. O `JwtCoreManager` gera o token (access ou refresh) com `sub`, `iat`, `exp`, funcionalidades e `jti`.
2. O `JwtCoreManager` solicita o registro do token ao `JwtTokenRegistry`.
3. O `JwtTokenRegistry` grava um `JwtTokenRecord` com `jti`, `sub`, tipo do token (access/refresh), `iat`, `exp`, scopes, `status=ACTIVE` e metadados disponíveis.
4. O sistema confirma a transação.
5. Após o commit, o sistema publica `TokenIssuedEvent`.
6. O token é entregue ao cliente.

## Fluxos alternativos
- **AF-1 (`jti` ausente) (passo 1):** a emissão falha com erro de configuração; nenhum token é entregue. Use case ends.
- **AF-2 (falha ao gravar o registro) (passo 3):** a transação é revertida e a emissão falha; nenhum token é entregue. Use case ends.
- **AF-3 (`jti` duplicado) (passo 3):** a constraint única é violada, a transação é revertida e um novo `jti` é gerado. Use case continues at step 1.
- **AF-4 (falha ao publicar o evento após o commit) (passo 5):** o registro permanece; o evento é reprocessado pela política de retry. Use case continues at step 6.

## Regras de negócio
- RN-JWT-001 - Registro de Token Obrigatório

## Casos de teste
- TC-CDU102 - Registro de Token

## Nível de confiança
🟡 INFERRED (derivado de `design.md`; o código atual não emite `jti` nem registra tokens)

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
