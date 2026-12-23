# Design: Token Storage Management com Revogação e Renovação Dinâmica

> **Status: READY (rascunho aprovado).** Pré-requisitos satisfeitos em 2026-12-21:
> 1. artefatos AIUP `UC-102`, `UC-103` e `UC-105..107`, `RN-JWT-001..006` e `TC-CDU102..107` em `docs/` (UC-104 fundido em UC-103);
> 2. deltas de especificação em `specs/*/spec.md`;
> 3. OQ-JWT bloqueantes respondidas em [openquestions.md](openquestions.md).
>
> O contexto abaixo foi verificado no código em 2026-12-21.

## Context

| Componente | Local real | Estado verificado |
|---|---|---|
| `JwtCoreManager` | `ia-core-security-service/.../service/authentication/` | Emite e valida JWT. `generateToken` define `sub`, `iat`, `exp`, claim de funcionalidades e claim de nome de usuário. **Não define claim `jti`.** |
| `JwtToken` | `ia-core-security-model/.../model/authentication/` | Value object imutável (`value`, `issuedAt`, `expiration`). Não é persistido. |
| `CoreJwtAuthenticationService` | `ia-core-security-service/.../service/authentication/` | Delega a validação ao `JwtCoreManager`. |
| `CoreJwtAuthenticationFilter` | `ia-core-rest/.../filter/` | Valida o JWT do header `Authorization` a cada requisição. |
| `CoreJwtAuthenticationEntryPoint` | `ia-core-rest/.../security/` | Trata falhas de autenticação (401/403). |
| `JwtTokenRecord` | `ia-core-security-model/.../model/jwt/` | **Já existe** (commit `3ef628eb`): estende `BaseEntity` (id TSID, `@Version`), `jti` unique, índices por `jti`, `sub`, `client_id`, `exp`, `status` e compostos. **Sem migration Flyway.** |
| `JwtTokenStatus` | `ia-core-security-model/.../model/jwt/` | **Já existe**: `ACTIVE`, `REVOKED`, `EXPIRED`. |
| `JwtTokenRecordRepository` | `ia-core-security-service/.../service/jwt/` | **Já existe**: `BaseEntityRepository<JwtTokenRecord>` + `JpaSpecificationExecutor`, com `findByJti`, `findBySub`, `findByClientId`, `findByStatus`, `findByExpBefore`, `findBySubAndStatus`, `findBySubAndJti`. |
| Caffeine / Redis / Spring Session | — | **Não declarados em nenhum `pom.xml`.** Adicionar dependência exige aprovação (AGENTS.md). |

**Restrições que moldam o design:**
- ADR-015 (identidade TSID), ADR-020 (`@SuperBuilder`), ADR-018/019 (Business Rule Chain / Service Validator), ADR-002 (Specification), ADR-003 (Translator), ADR-014 (Javadoc).
- Java 25 / Spring Boot 4.
- Tokens já emitidos em produção não possuem registro e podem não possuir `jti` → política fail-closed decidida (OQ-JWT-008).

## Goals / Non-Goals

**Goals (nível de design):**
1. Metadados persistidos por token com chave funcional estável (`jti`) e auditoria de revogação.
2. Revogação consultável na validação sem ir ao banco a cada requisição.
3. Contrato de validação explícito para token registrado ativo, revogado, expirado e desconhecido.
4. Eventos de domínio para invalidação de cache e integrações futuras.
5. API REST para refresh/revoke/status/list, com autorização definida.

**Non-Goals:**
- OAuth2 completo (Authorization Server), SSO/federation.
- PKCE, Proof-of-Possession, token binding.
- Detecção de replay via hash do token (OQ-JWT-009) e cache distribuído Redis no MVP (OQ-JWT-002/010).

## Decisions

### D-01: Identidade do registro = `BaseEntity.id` (TSID) + `jti` unique
**Decisão:** manter o modelo já implementado: PK `id` (TSID de `BaseEntity`) com `@Version` para locking otimista, e `jti` como coluna única indexada. O `tokenHash` (SHA-256 do token) é preenchido no registro e o token bruto nunca é persistido (OQ-JWT-009). O design anterior (jti como PK UUID) está superado.
**Rationale:** ADR-015 exige TSID; `BaseEntityRepository` e os padrões do projeto dependem de `BaseEntity`. `jti` continua sendo a chave funcional de busca. O atributo de tipo do token (ACCESS/REFRESH) precisa ser adicionado à entidade e à migration (OQ-JWT-001).
**Alternativa rejeitada:** `jti` como PK (UUID) — quebra o contrato de `BaseEntityRepository` e a convenção do projeto.

### D-02: `jti` é pré-requisito funcional e deve ser emitido
**Decisão:** `JwtCoreManager.generateToken` e `generateRefreshToken` passam a emitir o claim `jti` (UUID), e todo registro/cache/revogação usa esse valor.
**Rationale:** sem `jti` não há como correlacionar token e registro sem armazenar o token bruto, o que amplia o impacto de vazamento do banco.
**Alternativa rejeitada:** usar apenas o hash do token como chave; o hash fica em `tokenHash` para correlação e detecção de reuso (OQ-JWT-009).

### D-03: Registro obrigatório na emissão
**Decisão:** ao emitir um token, gravar o `JwtTokenRecord` e publicar `TokenIssuedEvent` após o commit (`TransactionalEventListener`).
**Rationale:** o registry só revoga o que conhece. Registro assíncrono evita adicionar latência de escrita ao caminho de emissão.
**Alternativa rejeitada:** registro preguiçoso na primeira validação (deixa janela de tokens invisíveis ao registry).

### D-04: Revogação por soft delete + expiração por job
**Decisão:** revogação lógica (`status=REVOKED`, `revokedAt`, `revokedReason`, `revokedBy`), idempotente. por `jti`, `sub`, `clientId` e `scope` (OQ-JWT-004). Job periódico (Quartz) marca `EXPIRED` quando `exp < now`.
**Rationale:** preserva auditoria (LGPD) e mantém consultas indexadas rápidas.

### D-05: Validação online/offline com política explícita
**Decisão:** no filtro, extrair `jti` → consultar cache → em miss consultar DB → popular cache. Apenas token `ACTIVE` e não expirado é aceito. Token sem registro segue a política fail-closed decidida em OQ-JWT-008.
**Rationale:** fecha a janela de token revogado sem quebrar todos os tokens legados de uma vez.

### D-06: Cache local com TTL por entrada
**Decisão:** cache local Caffeine (OQ-JWT-002 aprovada), chave `jti`, valor = resultado da validação, TTL por entrada = `min(exp - now, ia-core.security.jwt.cache.ttl)`, com default curto de 5 minutos e teto de 24h (OQ-JWT-003), implementado com `Expiry` customizado (não `expireAfterWrite` global). Invalidação proativa no `TokenRevokedEvent`.
**Rationale:** o TTL global de 24h manteria um token revogado válido por até 24h. Em multi-nó, a garantia de propagação < 1s só existe com Redis (OQ-JWT-010); sem ele a janela é o TTL, que deve ser curto e configurável (OQ-JWT-003).
**Alternativa:** cache apenas de revogações (blocklist) + consulta DB no hit — mais seguro, mais lento.

### D-07: Eventos de domínio
**Decisão:** publicar `TokenIssuedEvent`, `TokenRevokedEvent` e `TokenRotatedEvent` via `ApplicationEventPublisher`. Listener de invalidação de cache e listener de auditoria LGPD são obrigatórios; Spring Session fica fora do MVP (OQ-JWT-006).
**Rationale:** desacoplamento e extensibilidade sem alterar o core.

### D-08: API REST
**Decisão:** `TokenManagementController` em `ia-core-rest` com `POST /auth/tokens/refresh`, `POST /auth/tokens/revoke`, `GET /auth/tokens/{jti}/status`, `GET /auth/tokens` (paginação/filtros via Specification, ADR-002), DTOs records e erros RFC 9457 (`ProblemDetail`).
**Rationale:** padrão já usado no projeto. A autorização (titular vs. admin) está em OQ-JWT-007 e precisa de regra própria.

### D-09: Detecção de reuso de token
**Decisão:** o hash SHA-256 do token é persistido em `tokenHash`; um token rotacionado ou revogado apresentado novamente é rejeitado e auditado (OQ-JWT-009). O token bruto nunca é armazenado.
**Rationale:** permite correlacionar e detectar reuso sem guardar credenciais; a detecção se apoia no status do registro.

## Risks / Trade-offs

- **Janela de revogação em multi-nó sem Redis** → mitigação: TTL curto configurável ou Redis (OQ-JWT-002/010).
- **Lockout de tokens legados** → mitigação: política de transição (OQ-JWT-008) com métrica de tokens sem registro antes de ativar fail-closed.
- **Dependência do banco no caminho de autenticação** → mitigação: cache + definir comportamento em indisponibilidade do banco; avaliar fail-open só com métrica e alerta.
- **Write amplification na emissão** → mitigação: registro via evento transacional após commit.
- **Dependência de cache sem aprovação** → Caffeine não está em nenhum pom; requer aprovação explícita.
- **Crescimento da tabela sem retenção** → job de expiração e política de retenção LGPD.
- **Rotação com dois modos sem regra de negócio** → OQ-JWT-005 respondida; falta aprovar a RN-JWT-004.

## Migration Plan

1. Migration Flyway cria `JWT_TOKEN_RECORD` + índices (aditiva; nenhum token existente é afetado).
2. Emissão passa a incluir `jti` e gravar o registro (escrita dupla; tokens antigos continuam válidos).
3. Validação passa a consultar o registry com a política de transição escolhida.
4. Endpoints REST.
5. **Rollback:** desativar a consulta ao registry no filtro e a gravação do registro; a tabela e o `jti` extra são inócuos para tokens existentes.

## Open Questions

Todas as OQ-JWT foram respondidas em 2026-12-21 (ver [openquestions.md](openquestions.md)): OQ-JWT-001 (access e refresh), OQ-JWT-002 (Caffeine local), OQ-JWT-003 (TTL configurável), OQ-JWT-004 (os quatro tipos), OQ-JWT-005 (ambos os modos), OQ-JWT-006 (cache + LGPD), OQ-JWT-007 (titular + admin), OQ-JWT-008 (fail-closed), OQ-JWT-009 (hash + detecção de reuso), OQ-JWT-010 (sem Redis no MVP) e OQ-JWT-011 (sem diferenciação por cliente).

## Capabilities

### New Capabilities
- `jwt-token-registry` — Registro persistente de tokens JWT com CRUD completo
- `jwt-token-revocation` — Revogação por jti/sub/clientId/scope com cascata
- `jwt-token-rotation` — Renovação/rotação com controle de prazo
- `jwt-token-validation` — Validação offline com cache local + fallback DB

### Modified Capabilities
- `authentication/jwt-core` — Emissão de `jti` e consulta ao registry na validação
- `authentication/jwt-filter` — Verificação de revogação no filtro + cache offline

> Observação: a capability `jwt-core` não existe hoje em `openspec/specs/`; os deltas precisam criá-la ou mapear para a capability `ia-core` existente.

## Impact
- **Código afetado**: `ia-core-security-model`, `ia-core-security-service`, `ia-core-rest`.
- **Banco de dados**: tabela `JWT_TOKEN_RECORD` + índices (`jti` unique, `sub`, `client_id`, `exp`, `status`, compostos).
- **Cache**: Caffeine local; Redis fora do MVP (OQ-JWT-002/010).
- **Eventos**: `TokenIssuedEvent`, `TokenRevokedEvent`, `TokenRotatedEvent`.
- **Risco**: Médio — aditivo, mas toca o caminho crítico de autenticação (filtro e validação).

## Referências
- RFC 7519 (JWT), RFC 7009 (Token Revocation), RFC 6749 (OAuth 2.0), RFC 7800 (PoP), RFC 8693 (Token Exchange).
- OWASP JWT Cheat Sheet, NIST SP 800-63B.
- Spring Security OAuth2 Resource Server, Caffeine Cache, Redis, Spring Session.
