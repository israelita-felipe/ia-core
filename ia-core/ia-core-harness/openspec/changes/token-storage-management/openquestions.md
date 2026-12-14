# Open Questions - Token Storage Management

> Perguntas pendentes para a change `token-storage-management`. Serão tratadas em momento futuro.

---

## 1. Escopo do Armazenamento
- [ ] O armazenamento deve ser apenas para **access tokens** ou também **refresh tokens**?
- [ ] Tokens de diferentes clientes (mobile, web, API) devem ser tratados de forma diferente?

## 2. Cache e Armazenamento
- [ ] **Cache local**: Caffeine (in-memory) é suficiente para começar? Redis distribuído é fase 2?
- [ ] **TTL do cache**: `exp - now` com máximo 24h é aceitável? Ou precisa ser configurável via property?
- [ ] **Redis cluster**: Já existe infraestrutura Redis ou precisa provisionar?
- [ ] **Hash do token**: Armazenar hash (SHA-256) do token para detecção de replay?

## 3. Revogação
- [ ] Quais tipos de revogação são obrigatórios no MVP?
  - [ ] Por `jti` (token específico)
  - [ ] Por `sub` (todos tokens do usuário - logout all devices)
  - [ ] Por `clientId` (por cliente OAuth2 - futuro)
  - [ ] Por `scope` (por escopo/permissão)
- [ ] Revogação em cascata: precisa disparar logout em cascata (Spring Session) + invalidação de cache + evento LGPD?

## 4. Rotação/Renovação
- [ ] Dois modos necessários no MVP?
  - **Same JTI, New Exp** (mesmo jti, novo exp) — estender sessão
  - **New JTI, New Exp** (novo jti + novo exp) — rotação de segurança
- [ ] Endpoint único `/auth/tokens/refresh` com parâmetro `rotation=true/false` ou endpoints separados?

## 5. Endpoints REST (MVP)
- [ ] `POST /auth/tokens/refresh` - renovar (same JTI ou novo JTI)
- [ ] `POST /auth/tokens/revoke` - revogar por jti/sub/clientId/scope
- [ ] `GET /auth/tokens/{jti}/status` - consultar status
- [ ] `GET /auth/tokens` - listar com paginação/filtros

## 6. Integração com LGPD Existente
- [ ] Evento `TokenRevokedEvent` deve gravar em `LgpdAuditAccess`?
- [ ] `TokenRevokedEvent` deve disparar `LgpdAuditSinkDecorator`?
- [ ] Revogação em cascata deve integrar com `LgpdAuditAccess` existente?

---

## Status
**Parking lot** — Tratamento adiado para momento futuro. Prioridade atual: implementação LGPD×LogOperation.