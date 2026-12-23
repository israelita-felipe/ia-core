# Proposal: Gerenciamento de Armazenamento de Tokens JWT com Revogação e Renovação Dinâmica

## Why

Atualmente, a expiração ou revogação de tokens JWT é feita apenas online (validando o token no momento da requisição). Isso cria problemas:

1. **Revogação antecipada**: Se um token precisa ser revogado antes do prazo de expiração (ex.: usuário desligado, permissão alterada, vazamento de token), não há mecanismo para invalidar o token antes do `exp` — o cliente continua acessando o serviço REST até o token expirar naturalmente.

2. **Renovação com prazo diferente**: Não há mecanismo para renovar um token com um prazo diferente do original (ex.: estender sessão por atividade do usuário, reduzir prazo por risco detectado).

3. **Acesso offline/validação distribuída**: Serviços REST não conseguem validar tokens offline ou em arquitetura distribuída sem consultar o serviço de autenticação a cada requisição.

## Solução: Token Storage com Revogação e Renovação

Implementar armazenamento persistente de metadados de tokens JWT com:

1. **Token Registry** - Tabela de tokens emitidos com metadados (jti, sub, iat, exp, scopes, status)
2. **Revocation List** - Lista de tokens revogados (blocklist) com consulta rápida
3. **Refresh/Rotation** - Endpoint para renovar token com novo prazo (`exp`) mantendo o mesmo `sub`/`jti` ou emitindo novo `jti`
4. **Validation Offline** - Cache local (Redis/In-memory) com TTL sincronizado com expiração do token
5. **Event-Driven Revocation** - Eventos de domínio para revogação em cascata (logout em todos os dispositivos, invalidação de cache)

## What Changes

### Modelo de Dados (ia-core-security-model)
- `JwtTokenRecord` - Entidade JPA para armazenar metadados do token (jti, sub, iat, exp, scopes, status)
- `JwtTokenRecordRepository` - Repository JPA
- Flyway migration para criar tabela `JWT_TOKEN_RECORD`

### Serviço (ia-core-security-service)
- `JwtTokenRegistry` - Interface para operações CRUD no registro de tokens
- `JwtTokenRegistryService` - Implementação com cache (Caffeine/Redis) e eventos de domínio
- `JwtTokenRevocationService` - Serviço de revogação (por jti, por subject, por clientId, por scope)
- `JwtTokenRotationService` - Renovação/rotação de tokens com novo `exp` ou novo `jti`
- `JwtTokenValidationService` - Validação offline com cache local + fallback para DB

### REST API (ia-core-rest)
- `POST /auth/tokens/refresh` - Renovar token com novo `exp` (mesmo `jti` ou novo)
- `POST /auth/tokens/revoke` - Revogar token por `jti`, `sub`, `clientId`, `scope`
- `GET /auth/tokens/{jti}/status` - Consultar status do token
- `GET /auth/tokens` - Listar tokens do usuário (com paginação/filtros)

### Segurança
- `JwtCoreManager` - Atualizado para consultar `JwtTokenRegistry` na validação
- `CoreJwtAuthenticationFilter` - Verificar revogação no filtro de autenticação
- Cache local (Caffeine) com TTL = `exp - now` para validação offline rápida

### Eventos de Domínio
- `TokenIssuedEvent` - Emitido na emissão do token
- `TokenRevokedEvent` - Emitido na revogação (dispara logout em cascata, invalidação de cache)
- `TokenRotatedEvent` - Emitido na rotação/renovação de token

## Capabilities

### New Capabilities
- `jwt-token-registry` - Registro persistente de tokens JWT com CRUD completo
- `jwt-token-revocation` - Revogação por jti/sub/clientId/scope com propagação em cascata
- `jwt-token-rotation` - Renovação/rotação de tokens com controle de prazo
- `jwt-token-validation` - Validação offline com cache local + fallback DB

### Modified Capabilities
- `authentication/jwt-core` - Atualizado para consultar registry na validação
- `authentication/jwt-filter` - Verificação de revogação no filtro

## Impact
- **Código afetado**: `ia-core-security-model`, `ia-core-security-service`, `ia-core-rest`
- **Banco de dados**: Nova tabela `JWT_TOKEN_RECORD` + índices (jti, sub, clientId, status, exp)
- **Cache**: Caffeine/Redis com TTL = `exp - now`
- **Eventos**: Novos eventos de domínio para integração com outros módulos
- **Risco**: Médio — aditivo, mas toca o caminho crítico de autenticação (filtro e validação); exige política de transição para tokens legados.

## Referências
- RFC 7519 (JWT), RFC 7009 (Token Revocation), RFC 6749 (OAuth 2.0), RFC 7636 (PKCE)
- OWASP JWT Cheat Sheet, NIST SP 800-63B
- Spring Security OAuth2 Resource Server, Spring Session, Caffeine Cache, Redis
- Padrão Short-lived JWT + Refresh Token (Google, Auth0, Keycloak, Okta)