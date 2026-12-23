# RN-JWT-005 - Validação Offline

## Visão Geral
A validação de token deve usar cache local com fallback ao registry, aceitando apenas tokens ativos e não expirados.

## Referência
- **CDU**: UC-106 - Validar Token Offline
- **Casos de teste**: TC-CDU106
- **Módulo**: ia-core-security-service

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| ID | RN-JWT-005 |
| Módulo | ia-core-security-service |
| CDU vinculado | UC-106 |
| Change | token-storage-management |

## Regra
### RN-JWT-005 - Validação Offline
- **Nome**: Validação offline
- **Descrição**: A validação consulta o cache local primeiro e, em miss, o `JwtTokenRegistry`. O TTL por entrada é `min(exp - now, 24h)`.

## Critérios
- Token `REVOKED` ou `EXPIRED` conhecido (cache negativo ou banco) deve ser rejeitado.
- Entrada positiva no cache deve ser invalidada no `TokenRevokedEvent`; a janela residual em multi-nó sem Redis é limitada pelo TTL por entrada.
- O cache só pode armazenar resultado válido se o token estiver `ACTIVE` e não expirado.
- Token sem `jti` ou sem registro segue a política de transição de OQ-JWT-008.
- Indisponibilidade do registry deve seguir política explícita, sem aceitar token com revogação conhecida no cache.
- O TTL por entrada vem de `ia-core.security.jwt.cache.ttl` (default 5 min, teto 24h) e não pode ser substituído por expiração global fixa.

**Severidade**: ERRO
**Referência CDU**: UC-106-validacao-offline

## Padrão de Implementação
`JwtTokenValidationService` no `ia-core-security-service`, consumido por `JwtCoreManager` e `CoreJwtAuthenticationFilter` (`ia-core-rest`).

## Referências
- OWASP JWT Cheat Sheet
- Classe: `com.ia.core.rest.filter.CoreJwtAuthenticationFilter`
- Nível de confiança: 🟡 INFERRED (derivado do design; implementação pendente)
