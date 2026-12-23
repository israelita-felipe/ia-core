# RN-JWT-004 - Rotação Controlada

## Visão Geral
A renovação de um token deve respeitar limite máximo de extensão, modo de rotação explícito e concorrência segura.

## Referência
- **CDU**: UC-105 - Rotacionar Token
- **Casos de teste**: TC-CDU105
- **Módulo**: ia-core-security-service

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| ID | RN-JWT-004 |
| Módulo | ia-core-security-service |
| CDU vinculado | UC-105 |
| Change | token-storage-management |

## Regra
### RN-JWT-004 - Rotação Controlada
- **Nome**: Rotação controlada
- **Descrição**: A renovação só é permitida para token válido, não revogado e dentro do limite máximo de extensão. No modo novo `jti`, o token anterior deve ser revogado.

## Critérios
- Token expirado ou revogado não pode ser renovado.
- O novo `exp` não pode ultrapassar o limite máximo configurado.
- `TokenRotatedEvent` deve registrar `oldJti`, `newJti`, `sub`, `oldExp`, `newExp` e o motivo.
- A atualização deve usar locking otimista (`@Version`).
- O reuso de um token já rotacionado ou revogado deve ser rejeitado e auditado.
- Os modos disponíveis dependem de OQ-JWT-005.

**Severidade**: ERRO
**Referência CDU**: UC-105-rotacionar-token

## Padrão de Implementação
`JwtTokenRotationService` com `JwtTokenRegistryService` e `JwtCoreManager`.

## Referências
- RFC 6749 (OAuth 2.0)
- ADR-020: SuperBuilder para JPA
- Nível de confiança: 🟡 INFERRED (derivado do design; implementação pendente)
