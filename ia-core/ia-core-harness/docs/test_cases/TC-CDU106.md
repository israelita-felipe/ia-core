# TC-CDU106 - Validação Offline

## Identificador
TC-CDU106

## CDU Relacionado
[UC-106](../use_cases/UC-106-validacao-offline.md) - Validar Token Offline

## RN Relacionada
RN-JWT-005 - Validação Offline

## Descrição
Verificar cache hit, fallback ao banco, rejeição de token revogado/expirado, TTL por entrada e política de token legado.

## Pré-condições
- Registry disponível com token `ACTIVE`, token `REVOKED` e token expirado
- Cache configurado (OQ-JWT-002)

## Dados de Teste
- `jti` ativo, `jti` revogado, `jti` expirado
- token legado sem `jti`
- TTL do token ativo: 30 minutos

## Cenários de Teste

### Cenário 1 - Cache hit
**Dado** (Given) que o `jti` ativo está no cache
**Quando** (When) uma requisição é validada
**Então** (Then) o sistema aceita sem consultar o banco
**E** a latência do hit é inferior a 1 ms

### Cenário 2 - Cache miss com fallback
**Dado** (Given) que o `jti` ativo não está no cache
**Quando** (When) a requisição é validada
**Então** (Then) o sistema consulta o registry, aceita o token e popula o cache

### Cenário 3 - Token revogado
**Dado** (Given) um `jti` revogado no banco
**Quando** (When) a requisição é validada
**Então** (Then) o sistema rejeita com 401 e atualiza o cache com o resultado negativo

### Cenário 4 - Token expirado
**Dado** (Given) um token com `exp` no passado
**Quando** (When) a requisição é validada
**Então** (Then) o sistema rejeita com 401

### Cenário 5 - TTL por entrada
**Dado** (Given) um token com `exp` em 10 minutos
**Quando** (When) o cache é populado
**Então** (Then) a entrada expira em `min(10 minutos, ttl)` - 5 minutos com o default - e não em 24 horas

### Cenário 6 - Token legado
**Dado** (Given) um token sem `jti` ou sem registro
**Quando** (When) a requisição é validada
**Então** (Then) o sistema aplica a política fail-closed de OQ-JWT-008 (401) e registra a métrica correspondente

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service |
| Change | token-storage-management |
| Autor | Israel Araújo |
