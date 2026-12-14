# Design: Token Storage Management com Revogação e Renovação Dinâmica

## Context (estado real verificado no código)

| Componente | Estado real |
|---|---|
| `JwtCoreManager` | Gerencia emissão/validação JWT, extrai claims do token (`getUserNameFromJWT`, `getUserCodeFromJWT`, `getFunctionalitiesFromJWT`). Não possui armazenamento persistente de tokens. |
| `JwtToken` | Value object imutável encapsulando token JWT string + metadata (issuedAt, expiration). Não persistido. |
| `CoreJwtAuthenticationService` | Autentica via JWT, delega validação para `JwtCoreManager`. |
| `CoreJwtAuthenticationFilter` | Filtro `OncePerRequestAuthenticationFilter` que valida JWT no header Authorization. |
| `CoreJwtAuthenticationEntryPoint` | Tratamento de falhas de autenticação (401/403). |
| `JwtToken` (model) | Value object com `value`, `issuedAt`, `expiration`. Não persistido. |
| `CoreJwtAuthenticationService` | Serviço de autenticação que delega validação para `JwtCoreManager`. |
| `JwtCoreManager` | Interface + implementação para emitir/validar JWT. Gera token com claims padrão (sub, iat, exp, authorities). |

## Goals / Non-Goals

**Goals:**
1. Armazenamento persistente de metadados de tokens JWT emitidos (`JwtTokenRecord`)
2. Revogação de tokens por `jti`, `sub`, `clientId`, `scope` com propagação em cascata
3. Renovação/rotação de tokens com novo `exp` (mesmo `jti`) ou novo `jti`
4. Validação offline com cache local (Caffeine) + fallback para DB
5. Eventos de domínio para revogação em cascata (logout em cascata, invalidação de cache)
5. API REST para refresh/revoke/status/list tokens

**Non-Goals:**
- Implementar OAuth2 completo (Authorization Server) — fora de escopo
- Single Sign-On (SSO) / Federation — fora de escopo
- PKCE / Proof-of-Possession — fora de escopo (follow-up)
- Token Binding / Proof-of-Possession — follow-up separado

## Decisions

### D-01: Modelo de Dados — `JwtTokenRecord`
**Decisão:** Entidade JPA `JwtTokenRecord` com campos:
- `jti` (PK, UUID) — JWT ID único
- `sub` (String, indexed) — Subject (userId)
- `clientId` (String, indexed, nullable) — Cliente OAuth2 (futuro)
- `iat` (Instant) — Issued At
- `exp` (Instant, indexed) — Expiration
- `scopes` (String, JSON array) — Scopes/authorities
- `status` (Enum: ACTIVE, REVOKED, EXPIRED) — Status do token
- `revokedAt` (Instant, nullable) — Timestamp de revogação
- `revokedReason` (String, nullable) — Motivo da revogação
- `revokedBy` (String, nullable) — Quem revogou
- `iat` (Instant) — Issued At
- `clientId` (String, nullable, indexed) — Cliente OAuth2 (futuro)
- `tokenHash` (String, nullable) — Hash do token para detecção de replay (opcional)
- `metadata` (JSON, nullable) — Metadados extras (userAgent, IP, deviceId, etc.)

**Rationale:** Armazenamento mínimo para suportar revogação, expiração, auditoria e rotação. Índices em `jti` (PK), `sub`, `exp`, `status`, `clientId` para queries performáticas.

### D-02: Revogação — Estratégia
**Decisão:** Revogação lógica (soft delete) via `status=REVOKED` + `revokedAt` + `revokedReason` + `revokedBy`.
- **Por jti** — Revogação pontual de um token específico
- **Por sub** — Revogação em massa de todos os tokens de um usuário (logout all devices)
- **Por clientId** — Revogação por cliente OAuth2 (futuro)
- **Por scope** — Revogação por escopo/autorização específica
- **Por exp expired** — Job de limpeza periódica marca EXPIRED tokens como EXPIRED

**Rationale:** Soft delete permite auditoria completa; índices em `sub`, `clientId`, `status`, `exp` tornam queries performáticas.

### D-03: Cache de Validação Offline
**Decisão:** Cache local (Caffeine) com TTL = `exp - now` (máximo 24h). Fallback para DB se cache miss.
- Cache key: `jti` → `TokenValidationResult` (valid, revoked, expired, claims)
- TTL = `min(exp - now, 24h)` — evita tokens eternos no cache
- Invalidação proativa: ao revogar, invalida entrada no cache local + publica evento para outros nós invalidarem

**Rationale:** Latência sub-milissegundo para validação; consistência eventual aceitável para revogação (eventual consistency window < 1s com invalidação proativa via evento).

### D-04: Revogação em Cascata (Event-Driven)
**Decisão:** Evento `TokenRevokedEvent` publicado no `ApplicationEventPublisher`.
- Listeners:
  - `SessionInvalidationListener` → Invalida sessões do usuário (Spring Session)
  - `CacheInvalidationListener` → Invalida cache Caffeine local + publica para Redis (se cluster)
  - `AuditLogListener` → Registra em `LgpdAuditAccess` (integração LGPD)

**Rationale:** Desacoplamento via eventos de domínio; escalável; permite listeners adicionais sem modificar core.

### D-04: Rotação de Token (Refresh/Rotation)
**Decisão:** Dois modos:
1. **Same JTI, New Exp** — Mesmo `jti`, novo `exp`. Útil para estender sessão ativa.
2. **New JTI, New Exp** — Novo `jti` + novo `exp`. Revoga token antigo (REVOKED), emite novo. Útil para rotação de segurança (ex: mudança de IP, device fingerprint).

**Rationale:** Flexibilidade para casos de uso: "extend session" vs "rotate for security".

### D-05: Validação Offline com Cache
**Decisão:** Fluxo de validação no `CoreJwtAuthenticationFilter`:
1. Extrai `jti` do token
2. Consulta cache Caffeine (`jti` → `TokenValidationResult`)
3. Se HIT e válido → OK
4. Se MISS ou REVOKED no cache → Consulta `JwtTokenRegistry` (DB)
5. Se REVOKED/EXPIRED no DB → Atualiza cache + rejeita
6. Se válido → Popula cache (TTL = `exp - now`, max 24h) → OK

**Rationale:** Latência sub-ms para validação; consistência eventual para revogação (< 1s com invalidação proativa).

### D-05: Eventos de Domínio
**Decisão:** Três eventos publicados via `ApplicationEventPublisher`:
- `TokenIssuedEvent(jti, sub, exp, scopes)` — Emissão
- `TokenRevokedEvent(jti, sub, revokedAt, reason, revokedBy)` — Revogação
- `TokenRotatedEvent(oldJti, newJti, sub, oldExp, newExp, reason)` — Rotação

Listeners registrados em `CoreSecurityServiceConfiguration`:
- `CacheInvalidationListener` → Invalida cache Caffeine + publica Redis
- `SessionInvalidationListener` → Invalida Spring Session
- `LgpdAuditListener` → Grava em `LgpdAuditAccess` (integração LGPD)

## Capabilities

### New Capabilities
- `security/jwt-token-registry` — Registro persistente de tokens JWT com CRUD completo
- `security/jwt-token-revocation` — Revogação por jti/sub/clientId/scope com cascata
- `security/jwt-token-rotation` — Renovação/rotação com controle de prazo
- `security/jwt-token-validation` — Validação offline com cache local + fallback DB

### Modified Capabilities
- `authentication/jwt-core` — Consulta `JwtTokenRegistry` na validação
- `authentication/jwt-filter` — Verificação de revogação no filtro + cache offline

## Impact
- **Código afetado**: `ia-core-security-model`, `ia-core-security-service`, `ia-core-rest`
- **Banco de dados**: Nova tabela `JWT_TOKEN_RECORD` + índices (jti PK, sub, clientId, status, exp)
- **Cache**: Caffeine (local) + Redis (cluster opcional) com TTL = `exp - now` (max 24h)
- **Eventos**: `TokenIssuedEvent`, `TokenRevokedEvent`, `TokenRotatedEvent`
- **Risco**: Baixo — aditivo, não quebra compatibilidade com tokens existentes

## Referências
- RFC 7519 (JWT), RFC 7009 (Token Revocation), RFC 6749 (OAuth 2.0), RFC 7636 (PKCE)
- OWASP JWT Cheat Sheet, NIST SP 800-63B
- Spring Security OAuth2 Resource Server, Spring Session, Caffeine Cache, Redis
- Padrão Short-lived JWT + Refresh Token (Google, Auth0, Keycloak, Okta)
- Token Binding / Proof-of-Possession (RFC 7800)
- OAuth 2.0 Token Exchange (RFC 8693)