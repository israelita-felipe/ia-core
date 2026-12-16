# RN: AutenticacaoJWT

## Visão Geral
Define a regra de negócio para autenticação stateless baseada em JWT (JSON Web Token), utilizando filtro de autenticação e serviço de token, sem sessão no servidor.

## Referência
- **CDU**: UC-015 (Manter-Security)
- **Service**: ia-core-security-service / ia-core-rest
- **Módulo**: ia-core-security-service
- **Regra**: RN-JWT

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| ID | RN-AutenticacaoJWT |
| Módulo | ia-core-security-service |
| CDU vinculado | UC-015 |

## Regra
### RN-JWT - Autenticacao stateless JWT
- **Nome**: Autenticação stateless JWT
- **Descrição**: Garante que a autenticação do sistema seja stateless baseada em JWT, utilizando `CoreJwtAuthenticationFilter` e `TokenService` para validação de tokens, sem manutenção de sessão no servidor.

## Critérios
- A autenticação deve ser stateless (sem sessão no servidor)
- Tokens JWT devem ser validados pelo `CoreJwtAuthenticationFilter`
- O `TokenService` deve ser responsável por geração e validação de tokens
- Endpoints protegidos devem exigir token JWT válido
- A expiração do token deve ser respeitada pelo filtro de autenticação

**Severidade**: ERRO
**Referência CDU**: UC-015-Manter-Security

## Padrão de Implementação
A autenticação JWT é implementada no pacote `security` do ia-core-rest, com `CoreJwtAuthenticationFilter` e `TokenService` (utilizando JJWT 0.13.0).

## Referências
- ADR-028: Usar JWT para Autenticacao Stateless
- ADR-043: Use JWT Tokens for Authentication
- Classe: `com.ia.core.rest.security.CoreJwtAuthenticationFilter`
- Classe: `com.ia.core.rest.security.TokenService`
- Nível de confiança: 🟢 CONFIRMED (extraído de código existente)
