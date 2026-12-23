# TC-CDU104 - Revogação em Cascata

## Identificador
TC-CDU104

## CDU Relacionado
[UC-103](../use_cases/UC-103-revogar-token.md) - Revogar Token (fluxo de revogação em cascata)

## RN Relacionada
RN-JWT-003 - Revogação em Cascata

## Descrição
Verificar que `TokenRevokedEvent` invalida o cache e aciona os listeners habilitados de forma idempotente.

## Pré-condições
- Token revogado com evento publicado
- Cache local populado com o `jti` revogado

## Dados de Teste
- `jti`: token revogado de teste
- listeners: cache habilitado; sessão e LGPD conforme OQ-JWT-006

## Cenários de Teste

### Cenário 1 - Cache invalidado
**Dado** (Given) que o `jti` revogado está no cache como válido
**Quando** (When) o `TokenRevokedEvent` é processado
**Então** (Then) a entrada é removida do cache
**E** a próxima validação do token é rejeitada

### Cenário 2 - Evento duplicado
**Dado** (Given) que o mesmo evento é entregue duas vezes
**Quando** (When) o listener é executado novamente
**Então** (Then) não há efeito duplicado e nenhuma exceção não tratada

### Cenário 3 - Falha em listener
**Dado** (Given) que um listener opcional falha
**Quando** (When) o evento é processado
**Então** (Then) a revogação persistida permanece e o evento fica pendente de reentrega

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service |
| Change | token-storage-management |
| Autor | Israel Araújo |
