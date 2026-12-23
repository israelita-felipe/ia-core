# TC-CDU105 - Rotação de Token

## Identificador
TC-CDU105

## CDU Relacionado
[UC-105](../use_cases/UC-105-rotacionar-token.md) - Rotacionar Token

## RN Relacionada
RN-JWT-004 - Rotação Controlada

## Descrição
Verificar os modos de rotação, o limite máximo de extensão, a revogação do token anterior e o tratamento de concorrência.

## Pré-condições
- Token válido `ACTIVE` do `sub` de teste
- Modo de rotação aprovado (OQ-JWT-005)

## Dados de Teste
- `sub`: `usuario-teste`
- `exp` atual: agora + 10 minutos
- limite máximo: 24 horas

## Cenários de Teste

### Cenário 1 - Same JTI, New Exp
**Dado** (Given) um token `ACTIVE`
**Quando** (When) a renovação no modo same `jti` é solicitada com novo `exp` dentro do limite
**Então** (Then) o registro mantém o `jti` e recebe o novo `exp`
**E** `TokenRotatedEvent` é publicado

### Cenário 2 - New JTI, New Exp
**Dado** (Given) um token `ACTIVE`
**Quando** (When) a rotação no modo novo `jti` é solicitada
**Então** (Then) o registro anterior fica `REVOKED` e um novo registro `ACTIVE` é criado com novo `jti`

### Cenário 3 - Limite excedido
**Dado** (Given) um `exp` solicitado acima do limite máximo
**Quando** (When) a renovação é solicitada
**Então** (Then) o sistema responde 400 e o token permanece inalterado

### Cenário 4 - Token revogado
**Dado** (Given) um token `REVOKED`
**Quando** (When) a renovação é solicitada
**Então** (Then) o sistema responde 401

### Cenário 5 - Concorrência
**Dado** (Given) duas renovações simultâneas do mesmo registro
**Quando** (When) as duas transações competem
**Então** (Then) uma falha por locking otimista e é tratada, sem perda de dados

### Cenário 6 - Reuso do token rotacionado
**Dado** (Given) um token já rotacionado (antigo `REVOKED`)
**Quando** (When) o token antigo é apresentado novamente
**Então** (Then) a requisição é rejeitada (401) e o reuso é auditado

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service |
| Change | token-storage-management |
| Autor | Israel Araújo |
