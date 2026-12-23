# RN-JWT-001 - Registro de Token Obrigatório

## Visão Geral
Todo token JWT emitido pelo sistema deve ter seus metadados registrados de forma persistente antes de ser entregue ao cliente.

## Referência
- **CDU**: UC-102 - Registrar Token Emitido
- **Casos de teste**: TC-CDU102
- **Módulo**: ia-core-security-service

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| ID | RN-JWT-001 |
| Módulo | ia-core-security-service |
| CDU vinculado | UC-102 |
| Change | token-storage-management |

## Regra
### RN-JWT-001 - Registro de Token Obrigatório
- **Nome**: Registro de token obrigatório
- **Descrição**: Nenhum token pode ser entregue sem um `JwtTokenRecord` correspondente com `jti`, `sub`, `iat`, `exp`, scopes e `status=ACTIVE`. O `jti` é obrigatório na emissão e é a chave funcional do registro.

## Critérios
- O token emitido deve conter o claim `jti`.
- O registro deve ser gravado na mesma transação da emissão.
- `TokenIssuedEvent` deve ser publicado somente após o commit do registro.
- O `jti` deve ser único no banco (constraint única).
- O hash SHA-256 do token deve ser armazenado em `tokenHash`; o token bruto nunca pode ser persistido.
- Um token sem registro não pode ser aceito pela validação, exceto pela política transitória de tokens legados (OQ-JWT-008).

**Severidade**: ERRO
**Referência CDU**: UC-102-emitir-token

## Padrão de Implementação
`JwtCoreManager` emite o `jti`; `JwtTokenRegistryService` grava `JwtTokenRecord`; o evento é tratado por `TransactionalEventListener` em `ia-core-security-service`.

## Referências
- RFC 7519 (JWT)
- ADR-015: TSID para Identidade
- Classe: `com.ia.core.security.model.jwt.JwtTokenRecord`
- Nível de confiança: 🟡 INFERRED (derivado do design; implementação pendente)
