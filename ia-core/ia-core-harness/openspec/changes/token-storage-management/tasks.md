# Tasks: Token Storage Management com Revogação e Renovação Dinâmica

## Fase 0 — Baseline (somente leitura)

- [ ] T-001 Registrar estado atual: `JwtCoreManager`, `JwtToken`, `CoreJwtAuthenticationService`, `CoreJwtAuthenticationFilter` — sem armazenamento persistente [UC-JWT-001] [RN-JWT-001] [TC-JWT-001]
- [ ] T-002 Rodar baseline verde da stack: `mvn -pl ia-core-security-service -am test -Dtest='JwtCore*'` → deve passar antes de qualquer mudança [UC-JWT-001] [RN-JWT-001] [TC-JWT-001]
- [ ] T-003 Confirmar que `JWT_TOKEN_RECORD` não existe em nenhum ambiente [UC-JWT-001] [RN-JWT-001] [TC-JWT-001]

**Gate 0:** baseline verde + inventário vazio registrados.

## Fase 1 — Modelo (ia-core-security-model)

- [ ] T-010 Criar enum `JwtTokenStatus` (ACTIVE, REVOKED, EXPIRED) em `ia-core-security-model/src/main/java/com/ia/core/security/model/jwt/JwtTokenStatus.java` [UC-JWT-002] [RN-JWT-001] [TC-JWT-002] docs/use_cases/UC-JWT-001-registrar-token.md docs/business-rules/RN-JWT-001-registro-token.md docs/test_cases/TC-JWT-001-registro-token.md
- [ ] T-011 Criar entidade `JwtTokenRecord` em `ia-core-security-model/src/main/java/com/ia/core/security/model/jwt/JwtTokenRecord.java` com campos: jti (PK), sub, clientId, iat, exp, scopes, status, revokedAt, revokedReason, revokedBy, iat, clientId, tokenHash, metadata [UC-JWT-002] [RN-JWT-001] [TC-JWT-002] docs/use_cases/UC-JWT-001-registrar-token.md docs/business-rules/RN-JWT-001-registro-token.md docs/test_cases/TC-JWT-001-registro-token.md
- [ ] T-012 Criar `JwtTokenRecordRepository` extendendo `BaseEntityRepository<JwtTokenRecord>` + `JpaSpecificationExecutor` com queries: `findByJti`, `findBySub`, `findByClientId`, `findByStatus`, `findByExpBefore`, `findBySubAndStatus` [UC-JWT-002] [RN-JWT-001] [TC-JWT-002] docs/use_cases/UC-JWT-001-registrar-token.md docs/business-rules/RN-JWT-001-registro-token.md docs/test_cases/TC-JWT-001-registro-token.md
- [ ] T-013 Criar Flyway migration `V<seq>__create_jwt_token_record_table.sql` com índices em jti (PK), sub, clientId, exp, status [UC-JWT-002] [RN-JWT-001] [TC-JWT-002] docs/use_cases/UC-JWT-001-registrar-token.md docs/business-rules/RN-JWT-001-registro-token.md docs/test_cases/TC-JWT-001-registro-token.md
- [ ] T-014 Compilar modelo: `mvn -pl ia-core-security-model -am compile` → zero erros [UC-JWT-002] [RN-JWT-001] [TC-JWT-002] docs/use_cases/UC-JWT-001-registrar-token.md docs/business-rules/RN-JWT-001-registro-token.md docs/test_cases/TC-JWT-001-registro-token.md

**Gate 1:** modelo compila; `grep -r "JwtTokenRecord" ia-core-security-model/src/main/java` retorna a entidade.

## Fase 2 — Registro e Revogação (ia-core-security-service)

- [ ] T-015 Criar interface `JwtTokenRegistry` em `ia-core-security-service/src/main/java/com/ia/core/security/service/jwt/JwtTokenRegistry.java` com métodos: `register(issuedToken)`, `findByJti(jti)`, `findBySub(sub)`, `findByClientId(clientId)`, `revokeByJti(jti, reason, revokedBy)`, `revokeBySub(sub, reason, revokedBy)`, `revokeByClientId(clientId, reason, revokedBy)`, `revokeByScope(scope, reason, revokedBy)`, `updateStatus(jti, status)` [UC-JWT-003] [RN-JWT-002] [TC-JWT-003] docs/use_cases/UC-JWT-002-revogar-token.md docs/business-rules/RN-JWT-002-revogacao-token.md docs/test_cases/TC-JWT-002-revogar-token.md
- [ ] T-016 Implementar `JwtTokenRegistryService` em `ia-core-security-service/src/main/java/com/ia/core/security/service/jwt/JwtTokenRegistryService.java` usando `JwtTokenRecordRepository` + cache Caffeine (TTL = exp - now, max 24h) [UC-JWT-003] [RN-JWT-002] [TC-JWT-003] docs/use_cases/UC-JWT-002-revogar-token.md docs/business-rules/RN-JWT-002-revogacao-token.md docs/test_cases/TC-JWT-002-revogar-token.md
- [ ] T-017 Criar `JwtTokenRevocationService` com métodos: `revokeByJti`, `revokeBySub`, `revokeByClientId`, `revokeByScope` — publicando `TokenRevokedEvent` [UC-JWT-004] [RN-JWT-003] [TC-JWT-004] docs/use_cases/UC-JWT-002-revogar-token.md docs/business-rules/RN-JWT-002-revogacao-token.md docs/test_cases/TC-JWT-002-revogar-token.md
- [ ] T-018 Criar listeners para `TokenRevokedEvent`: `CacheInvalidationListener` (invalida Caffeine + publica Redis), `SessionInvalidationListener` (invalida Spring Session), `LgpdAuditListener` (grava em `LgpdAuditAccess`) [UC-JWT-004] [RN-JWT-003] [TC-JWT-004] docs/use_cases/UC-JWT-003-revogacao-cascata.md docs/business-rules/RN-JWT-003-revogacao-cascata.md docs/test_cases/TC-JWT-003-revogacao-cascata.md
- [ ] T-019 Registrar beans em `CoreSecurityServiceConfiguration`: `JwtTokenRegistry`, `JwtTokenRegistryService`, `JwtTokenRevocationService`, listeners [UC-JWT-003] [RN-JWT-002] [TC-JWT-003] docs/use_cases/UC-JWT-002-revogar-token.md docs/business-rules/RN-JWT-002-revogacao-token.md docs/test_cases/TC-JWT-002-revogar-token.md
- [ ] T-020 Compilar service: `mvn -pl ia-core-security-service -am compile` → zero erros [UC-JWT-003] [RN-JWT-002] [TC-JWT-003] docs/use_cases/UC-JWT-002-revogar-token.md docs/business-rules/RN-JWT-002-revogacao-token.md docs/test_cases/TC-JWT-002-revogar-token.md

**Gate 2:** service compila; registry + revocation service + listeners registrados.

## Fase 3 — Rotação de Token (Refresh/Rotation)

- [ ] T-021 Criar `JwtTokenRotationService` com métodos: `refreshSameJti(newExp)`, `rotateNewJti(newExp, reason)` — revoga antigo, emite novo [UC-JWT-005] [RN-JWT-004] [TC-JWT-005] docs/use_cases/UC-JWT-004-rotacionar-token.md docs/business-rules/RN-JWT-004-rotacao-token.md docs/test_cases/TC-JWT-004-rotacionar-token.md
- [ ] T-022 Emitir `TokenRotatedEvent(oldJti, newJti, sub, oldExp, newExp, reason)` na rotação [UC-JWT-005] [RN-JWT-004] [TC-JWT-005] docs/use_cases/UC-JWT-004-rotacionar-token.md docs/business-rules/RN-JWT-004-rotacao-token.md docs/test_cases/TC-JWT-004-rotacionar-token.md
- [ ] T-023 Endpoint REST `POST /auth/tokens/refresh` em `ia-core-rest` → `JwtTokenRotationService.refreshSameJti` ou `rotateNewJti` [UC-JWT-005] [RN-JWT-004] [TC-JWT-005] docs/use_cases/UC-JWT-004-rotacionar-token.md docs/business-rules/RN-JWT-004-rotacao-token.md docs/test_cases/TC-JWT-004-rotacionar-token.md
- [ ] T-024 Endpoint REST `POST /auth/tokens/revoke` em `ia-core-rest` → `JwtTokenRevocationService.revokeByJti/Sub/ClientId/Scope` [UC-JWT-003] [RN-JWT-002] [TC-JWT-003] docs/use_cases/UC-JWT-002-revogar-token.md docs/business-rules/RN-JWT-002-revogacao-token.md docs/test_cases/TC-JWT-002-revogar-token.md
- [ ] T-024 Endpoint REST `GET /auth/tokens/{jti}/status` → consulta status do token [UC-JWT-003] [RN-JWT-002] [TC-JWT-003] docs/use_cases/UC-JWT-002-revogar-token.md docs/business-rules/RN-JWT-002-revogacao-token.md docs/test_cases/TC-JWT-002-revogar-token.md
- [ ] T-025 Endpoint REST `GET /auth/tokens` com paginação/filtros (sub, clientId, status, expRange) [UC-JWT-001] [RN-JWT-001] [TC-JWT-001] docs/use_cases/UC-JWT-001-registrar-token.md docs/business-rules/RN-JWT-001-registro-token.md docs/test_cases/TC-JWT-001-registro-token.md

**Gate 3:** endpoints REST funcionais; rotação e revogação testadas.

## Fase 4 — Validação Offline com Cache

- [ ] T-027 Implementar `JwtTokenValidationService` com cache Caffeine (TTL = `exp - now`, max 24h) + fallback DB [UC-JWT-006] [RN-JWT-005] [TC-JWT-006] docs/use_cases/UC-JWT-005-validacao-offline.md docs/business-rules/RN-JWT-005-validacao-offline.md docs/test_cases/TC-JWT-005-validacao-offline.md
- [ ] T-028 Atualizar `JwtCoreManager.validateToken()` para consultar `JwtTokenValidationService` [UC-JWT-006] [RN-JWT-005] [TC-JWT-006] docs/use_cases/UC-JWT-005-validacao-offline.md docs/business-rules/RN-JWT-005-validacao-offline.md docs/test_cases/TC-JWT-005-validacao-offline.md
- [ ] T-029 Atualizar `CoreJwtAuthenticationFilter` para verificar revogação via `JwtTokenValidationService` [UC-JWT-006] [RN-JWT-005] [TC-JWT-006] docs/use_cases/UC-JWT-005-validacao-offline.md docs/business-rules/RN-JWT-005-validacao-offline.md docs/test_cases/TC-JWT-005-validacao-offline.md
- [ ] T-029 Cache Caffeine com TTL = `min(exp - now, 24h)`; invalidação proativa via `TokenRevokedEvent` listener [UC-JWT-006] [RN-JWT-005] [TC-JWT-006] docs/use_cases/UC-JWT-005-validacao-offline.md docs/business-rules/RN-JWT-005-validacao-offline.md docs/test_cases/TC-JWT-005-validacao-offline.md

**Gate 4:** validação offline funcional; cache hit < 1ms; revogação propagada < 1s.

## Fase 5 — REST API (ia-core-rest)

- [ ] T-030 Controller `TokenManagementController` em `ia-core-rest/src/main/java/com/ia/core/rest/control/jwt/TokenManagementController.java` [UC-JWT-001] [RN-JWT-001] [TC-JWT-001] docs/use_cases/UC-JWT-001-registrar-token.md docs/business-rules/RN-JWT-001-registro-token.md docs/test_cases/TC-JWT-001-registro-token.md
- [ ] T-031 `POST /auth/tokens/refresh` → `JwtTokenRotationService.refreshSameJti` ou `rotateNewJti` [UC-JWT-005] [RN-JWT-004] [TC-JWT-005] docs/use_cases/UC-JWT-004-rotacionar-token.md docs/business-rules/RN-JWT-004-rotacao-token.md docs/test_cases/TC-JWT-004-rotacionar-token.md
- [ ] T-032 `POST /auth/tokens/revoke` → `JwtTokenRevocationService.revokeByJti/Sub/ClientId/Scope` [UC-JWT-003] [RN-JWT-002] [TC-JWT-003] docs/use_cases/UC-JWT-002-revogar-token.md docs/business-rules/RN-JWT-002-revogacao-token.md docs/test_cases/TC-JWT-002-revogar-token.md
- [ ] T-033 `GET /auth/tokens/{jti}/status` → consulta status do token [UC-JWT-003] [RN-JWT-002] [TC-JWT-003] docs/use_cases/UC-JWT-002-revogar-token.md docs/business-rules/RN-JWT-002-revogacao-token.md docs/test_cases/TC-JWT-002-revogar-token.md
- [ ] T-034 `GET /auth/tokens` com paginação/filtros (sub, clientId, status, expRange) [UC-JWT-001] [RN-JWT-001] [TC-JWT-001] docs/use_cases/UC-JWT-001-registrar-token.md docs/business-rules/RN-JWT-001-registro-token.md docs/test_cases/TC-JWT-001-registro-token.md
- [ ] T-035 Swagger/OpenAPI documentado para todos endpoints [UC-JWT-001] [RN-JWT-001] [TC-JWT-001] docs/use_cases/UC-JWT-001-registrar-token.md docs/business-rules/RN-JWT-001-registro-token.md docs/test_cases/TC-JWT-001-registro-token.md

**Gate 5:** API REST documentada e funcional.

## Fase 6 — Validação Offline + Cache

- [ ] T-036 Cache Caffeine configurado: `maximumSize=10000`, `expireAfterWrite = Duration.ofHours(24)`, `expireAfterAccess = Duration.ofMinutes(30)` [UC-JWT-006] [RN-JWT-005] [TC-JWT-006] docs/use_cases/UC-JWT-005-validacao-offline.md docs/business-rules/RN-JWT-005-validacao-offline.md docs/test_cases/TC-JWT-005-validacao-offline.md
- [ ] T-037 Listener `TokenRevokedEvent` → invalida cache Caffeine + publica Redis (se cluster) [UC-JWT-004] [RN-JWT-003] [TC-JWT-004] docs/use_cases/UC-JWT-003-revogacao-cascata.md docs/business-rules/RN-JWT-003-revogacao-cascata.md docs/test_cases/TC-JWT-003-revogacao-cascata.md
- [ ] T-038 `JwtTokenValidationService` com fallback: cache → DB; TTL = `min(exp - now, 24h)` [UC-JWT-006] [RN-JWT-005] [TC-JWT-006] docs/use_cases/UC-JWT-005-validacao-offline.md docs/business-rules/RN-JWT-005-validacao-offline.md docs/test_cases/TC-JWT-005-validacao-offline.md
- [ ] T-039 `CoreJwtAuthenticationFilter` atualizado para verificar revogação via `JwtTokenValidationService` [UC-JWT-006] [RN-JWT-005] [TC-JWT-006] docs/use_cases/UC-JWT-005-validacao-offline.md docs/business-rules/RN-JWT-005-validacao-offline.md docs/test_cases/TC-JWT-005-validacao-offline.md
- [ ] T-040 Teste de integração: cache hit < 1ms; revogação propagada < 1s; fallback DB funcional [UC-JWT-006] [RN-JWT-005] [TC-JWT-006] docs/use_cases/UC-JWT-005-validacao-offline.md docs/business-rules/RN-JWT-005-validacao-offline.md docs/test_cases/TC-JWT-005-validacao-offline.md

**Gate 6:** integração verde + cache hit < 1ms; revogação propagada < 1s; fallback DB funcional.

## Fase 7 — Testes e Documentação

- [ ] T-041 Testes unitários: `JwtTokenRegistryServiceTest`, `JwtTokenRevocationServiceTest`, `JwtTokenRotationServiceTest`, `JwtTokenValidationServiceTest` [UC-JWT-001] [RN-JWT-001] [TC-JWT-001]
- [ ] T-042 Testes de integração: fluxo completo issue → revoke → rotate → validate [UC-JWT-001] [RN-JWT-001] [TC-JWT-001]
- [ ] T-043 Teste de performance: cache hit < 1ms; revogação propagada < 1s; fallback DB < 50ms [UC-JWT-006] [RN-JWT-005] [TC-JWT-006] docs/use_cases/UC-JWT-005-validacao-offline.md docs/business-rules/RN-JWT-005-validacao-offline.md docs/test_cases/TC-JWT-005-validacao-offline.md
- [ ] T-044 Documentação OpenAPI/Swagger atualizada para endpoints de token [UC-JWT-001] [RN-JWT-001] [TC-JWT-001]
- [ ] T-045 Validar readiness: `python3 scripts/validate_change_readiness.py token-storage-management` [UC-JWT-001] [RN-JWT-001] [TC-JWT-001]
- [ ] T-046 Arquivar change com consentimento explícito via `scripts/archive_change.py` [UC-JWT-001] [RN-JWT-001] [TC-JWT-001]

## Workflow

- Validar readiness: `python3 scripts/validate_change_readiness.py token-storage-management`
- Sincronizar `tasks.md` ↔ `state.json` via `scripts/update_change_task.py` a cada conclusão
- Ao concluir Fase 6, declarar change desbloqueadora para futuras mudanças OAuth2/SSO
- Arquivar somente com consentimento explícito via `scripts/archive_change.py`

## Plano B (se cache Caffeine falhar)
Substituir Caffeine por Redis distribuído com TTL = `exp - now` (max 24h). Mesma interface `TokenValidationCache` com implementações `CaffeineTokenCache` / `RedisTokenCache`. Decisão registrada no design (D-03) antes de executar Fase 4.

## Referências UC/RN/TC

- UC-JWT-001: Registrar Token
- UC-JWT-002: Revogar Token
- UC-JWT-003: Revogação em Cascata
- UC-JWT-004: Rotacionar Token
- UC-JWT-005: Validar Token Offline
- RN-JWT-001: Registro de Token Obrigatório
- RN-JWT-002: Revogação Obrigatória
- RN-JWT-003: Revogação em Cascata Obrigatória
- RN-JWT-004: Rotação de Token Controlada
- RN-JWT-005: Validação Offline Obrigatória
- TC-JWT-001: Teste Registro Token
- TC-JWT-002: Teste Revogação Token
- TC-JWT-003: Teste Revogação Cascata
- TC-JWT-004: Teste Rotação Token
- TC-JWT-005: Teste Validação Offline