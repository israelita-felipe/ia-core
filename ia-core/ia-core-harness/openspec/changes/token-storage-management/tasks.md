# Tasks: Token Storage Management com Revogação e Renovação Dinâmica

> **Status: READY (0/41).** Pré-requisitos satisfeitos em 2026-12-21:
> 1. artefatos AIUP `UC-102`, `UC-103` e `UC-105..107`, `RN-JWT-001..006` e `TC-CDU102..006` em `docs/` (UC-104 fundido em UC-103);
> 2. deltas em `specs/*/spec.md`;
> 3. OQ-JWT bloqueantes respondidas em `openquestions.md`;
> 4. `state.json.change_tracking` inicializado para esta change.
>
> Restam OQ-JWT-003, OQ-JWT-009 e OQ-JWT-011 (não bloqueantes).
> Mapeamento planejado dos artefatos AIUP: ver final deste arquivo.

## Fase 0 - Baseline (somente leitura)

- [ ] T-001 Inventariar o código JWT atual (`JwtCoreManager`, `JwtToken`, `CoreJwtAuthenticationService`, `CoreJwtAuthenticationFilter`, `JwtTokenRecord`, `JwtTokenStatus`, `JwtTokenRecordRepository`) e registrar divergências no design. Verificação: inventário conferido por `find`/`grep`, incluindo a ausência do claim `jti` na emissão. [UC-102] [RN-JWT-001] [TC-CDU102] docs/use_cases/UC-102-emitir-token.md docs/business-rules/RN-JWT-001.md docs/test_cases/TC-CDU102.md
- [ ] T-002 Rodar baseline verde: `mvn -pl ia-core-security-service -am test -Dtest='JwtCore*'` e `mvn -pl ia-core-rest -am test -Dtest='CoreJwtAuthentication*'`. Verificação: BUILD SUCCESS nos dois módulos antes de qualquer mudança. [UC-102] [RN-JWT-001] [TC-CDU102] docs/use_cases/UC-102-emitir-token.md docs/business-rules/RN-JWT-001.md docs/test_cases/TC-CDU102.md
- [ ] T-003 Confirmar a ausência da tabela `JWT_TOKEN_RECORD`: `grep -r "jwt_token_record" --include=*.sql ia-core-security-service/src/main/resources/db/migration` sem resultado e consulta à base quando houver ambiente. Verificação: saída vazia registrada. [UC-102] [RN-JWT-001] [TC-CDU102] docs/use_cases/UC-102-emitir-token.md docs/business-rules/RN-JWT-001.md docs/test_cases/TC-CDU102.md

**Gate 0:** baseline verde + inventário registrado no design.

## Fase 1 - Pré-requisitos funcionais (`jti` e registro na emissão)

- [ ] T-010 Emitir claim `jti` (UUID) em `JwtCoreManager.generateToken` e `generateRefreshToken`. Verificação: teste decodifica o token emitido e asserta `jti` presente e único entre duas emissões. [UC-102] [RN-JWT-001] [TC-CDU102] docs/use_cases/UC-102-emitir-token.md docs/business-rules/RN-JWT-001.md docs/test_cases/TC-CDU102.md
- [ ] T-011 Registrar o token emitido (access ou refresh) no `JwtTokenRegistry` (via listener de `TokenIssuedEvent`) e persistir `JwtTokenRecord` com `status=ACTIVE` e tipo do token (OQ-JWT-001 respondida). Verificação: teste de integração confirma o registro após a emissão. [UC-102] [RN-JWT-001] [TC-CDU102] docs/use_cases/UC-102-emitir-token.md docs/business-rules/RN-JWT-001.md docs/test_cases/TC-CDU102.md
- [ ] T-012 Publicar `TokenIssuedEvent` após o commit (`TransactionalEventListener`) e documentar o evento com Javadoc (ADR-014). Verificação: teste captura o evento somente após o commit. [UC-102] [RN-JWT-001] [TC-CDU102] docs/use_cases/UC-102-emitir-token.md docs/business-rules/RN-JWT-001.md docs/test_cases/TC-CDU102.md
- [ ] T-013 Implementar a política fail-closed para tokens legados sem `jti`/registro (OQ-JWT-008 respondida). Verificação: teste cobre rejeição 401 com métrica e o rollback documentado. [UC-106] [RN-JWT-005] [TC-CDU106] docs/use_cases/UC-106-validacao-offline.md docs/business-rules/RN-JWT-005.md docs/test_cases/TC-CDU106.md

**Gate 1:** token emitido contém `jti` e aparece no registry após a emissão.

## Fase 2 - Modelo e migration

- [ ] T-020 Revisar o `JwtTokenRecord` existente contra o design D-01 (campos, índices, `@Version`, equals/hashCode, tipo do token access/refresh, preenchimento de `tokenHash`) e ajustar o que divergir. Verificação: `mvn -pl ia-core-security-model -am compile` + teste de mapeamento JPA. [UC-102] [RN-JWT-001] [TC-CDU102] docs/use_cases/UC-102-emitir-token.md docs/business-rules/RN-JWT-001.md docs/test_cases/TC-CDU102.md
- [ ] T-021 Criar migration `V<seq>__create_jwt_token_record_table.sql` em `ia-core-security-service/src/main/resources/db/migration` com a tabela e todos os índices do design. Verificação: aplicação sobe em banco de teste e Flyway cria a tabela. [UC-102] [RN-JWT-001] [TC-CDU102] docs/use_cases/UC-102-emitir-token.md docs/business-rules/RN-JWT-001.md docs/test_cases/TC-CDU102.md
- [ ] T-022 Testar o `JwtTokenRecordRepository` (`findByJti`, `findBySub`, `findByClientId`, `findByStatus`, `findByExpBefore`, `findBySubAndStatus`) com Testcontainers/H2. Verificação: testes verdes para cada query. [UC-102] [RN-JWT-001] [TC-CDU102] docs/use_cases/UC-102-emitir-token.md docs/business-rules/RN-JWT-001.md docs/test_cases/TC-CDU102.md

**Gate 2:** modelo compila, tabela criada e queries testadas.

## Fase 3 - Registry e revogação

- [ ] T-030 Criar a interface `JwtTokenRegistry` (`register`, `findByJti`, `findBySub`, `revokeByJti`, `revokeBySub`, `updateStatus`) com Javadoc (ADR-014). Verificação: compila e o contrato está documentado. [UC-103] [RN-JWT-002] [TC-CDU103] docs/use_cases/UC-103-revogar-token.md docs/business-rules/RN-JWT-002.md docs/test_cases/TC-CDU103.md
- [ ] T-031 Implementar `JwtTokenRegistryService` sobre `JwtTokenRecordRepository` e o cache definido em D-06. Verificação: testes unitários de cada método do contrato. [UC-103] [RN-JWT-002] [TC-CDU103] docs/use_cases/UC-103-revogar-token.md docs/business-rules/RN-JWT-002.md docs/test_cases/TC-CDU103.md
- [ ] T-032 Implementar `JwtTokenRevocationService` com revogação por `jti` e `sub` (soft delete + `revokedAt/Reason/By`), idempotente, publicando `TokenRevokedEvent`. Verificação: testes cobrem revogação por `jti`, por `sub` e repetição idempotente. [UC-103] [RN-JWT-002] [TC-CDU103] docs/use_cases/UC-103-revogar-token.md docs/business-rules/RN-JWT-002.md docs/test_cases/TC-CDU103.md
- [ ] T-033 Revogar por `clientId` e `scope` com validações em Business Rule Chain (ADR-018). Verificação: testes de cada tipo aprovado no MVP. [UC-103] [RN-JWT-002] [TC-CDU103] docs/use_cases/UC-103-revogar-token.md docs/business-rules/RN-JWT-002.md docs/test_cases/TC-CDU103.md
- [ ] T-034 Listeners de `TokenRevokedEvent`: invalidação do cache (obrigatória) e auditoria LGPD; Spring Session fora do MVP (OQ-JWT-006 respondida). Verificação: teste captura o evento, invalida o cache e grava a auditoria. [UC-103] [RN-JWT-003] [TC-CDU104] docs/use_cases/UC-103-revogar-token.md docs/business-rules/RN-JWT-003.md docs/test_cases/TC-CDU104.md
- [ ] T-035 Criar job de expiração (Quartz) que marca `EXPIRED` quando `exp < now`. Verificação: teste com relógio fixo marca apenas tokens vencidos. [UC-103] [RN-JWT-002] [TC-CDU103] docs/use_cases/UC-103-revogar-token.md docs/business-rules/RN-JWT-002.md docs/test_cases/TC-CDU103.md
- [ ] T-036 Registrar os beans (`JwtTokenRegistry`, `JwtTokenRegistryService`, `JwtTokenRevocationService`, listeners, job) em `CoreSecurityServiceConfiguration`. Verificação: contexto Spring sobe em teste. [UC-103] [RN-JWT-002] [TC-CDU103] docs/use_cases/UC-103-revogar-token.md docs/business-rules/RN-JWT-002.md docs/test_cases/TC-CDU103.md
- [ ] T-037 Teste de integração da revogação contra banco real (Testcontainers). Verificação: fluxo registrar → revogar → consultar status verde. [UC-103] [RN-JWT-002] [TC-CDU103] docs/use_cases/UC-103-revogar-token.md docs/business-rules/RN-JWT-002.md docs/test_cases/TC-CDU103.md

**Gate 3:** registry + revogação + listeners registrados; integração verde.

## Fase 4 - Rotação de token

- [ ] T-040 Implementar `JwtTokenRotationService.refreshSameJti(newExp)` com limite máximo de extensão. Verificação: testes de novo `exp`, limite e rejeição de token revogado. [UC-105] [RN-JWT-004] [TC-CDU105] docs/use_cases/UC-105-rotacionar-token.md docs/business-rules/RN-JWT-004.md docs/test_cases/TC-CDU105.md
- [ ] T-041 Implementar `rotateNewJti(newExp, reason)`: revoga o antigo e registra o novo. Verificação: testes garantem antigo REVOKED, novo ACTIVE e reuso do antigo rejeitado. [UC-105] [RN-JWT-004] [TC-CDU105] docs/use_cases/UC-105-rotacionar-token.md docs/business-rules/RN-JWT-004.md docs/test_cases/TC-CDU105.md
- [ ] T-042 Publicar `TokenRotatedEvent(oldJti, newJti, sub, oldExp, newExp, reason)`. Verificação: teste captura o evento com os campos preenchidos. [UC-105] [RN-JWT-004] [TC-CDU105] docs/use_cases/UC-105-rotacionar-token.md docs/business-rules/RN-JWT-004.md docs/test_cases/TC-CDU105.md
- [ ] T-043 Teste de concorrência da rotação usando o `@Version` herdado de `BaseEntity`. Verificação: duas atualizações concorrentes resultam em uma falha de optimistic locking tratada. [UC-105] [RN-JWT-004] [TC-CDU105] docs/use_cases/UC-105-rotacionar-token.md docs/business-rules/RN-JWT-004.md docs/test_cases/TC-CDU105.md

**Gate 4:** rotação testada (modos aprovados em OQ-JWT-005).

## Fase 5 - Validação offline e cache

- [ ] T-050 Adicionar a dependência de cache ao pom do módulo aprovado (requer aprovação explícita). Verificação: `mvn dependency:tree` contém o artefato. [UC-106] [RN-JWT-005] [TC-CDU106] docs/use_cases/UC-106-validacao-offline.md docs/business-rules/RN-JWT-005.md docs/test_cases/TC-CDU106.md
- [ ] T-051 Configurar o cache Caffeine com TTL por entrada `min(exp - now, ttl)` via `Expiry` customizado (não `expireAfterWrite` global), com property `ia-core.security.jwt.cache.ttl` (default 5 min, teto 24h, OQ-JWT-003). Verificação: teste com ticker fake expira no instante correto. [UC-106] [RN-JWT-005] [TC-CDU106] docs/use_cases/UC-106-validacao-offline.md docs/business-rules/RN-JWT-005.md docs/test_cases/TC-CDU106.md
- [ ] T-052 Implementar `JwtTokenValidationService`: cache → DB fallback → popula cache; aceita apenas `ACTIVE` e não expirado. Verificação: testes para hit, miss, revogado e expirado. [UC-106] [RN-JWT-005] [TC-CDU106] docs/use_cases/UC-106-validacao-offline.md docs/business-rules/RN-JWT-005.md docs/test_cases/TC-CDU106.md
- [ ] T-053 Integrar `JwtCoreManager.validateToken()` ao `JwtTokenValidationService`. Verificação: suíte existente de `JwtCore*` continua verde. [UC-106] [RN-JWT-005] [TC-CDU106] docs/use_cases/UC-106-validacao-offline.md docs/business-rules/RN-JWT-005.md docs/test_cases/TC-CDU106.md
- [ ] T-054 Integrar `CoreJwtAuthenticationFilter` à validação de revogação. Verificação: testes do filtro em `ia-core-rest` cobrem token revogado rejeitado. [UC-106] [RN-JWT-005] [TC-CDU106] docs/use_cases/UC-106-validacao-offline.md docs/business-rules/RN-JWT-005.md docs/test_cases/TC-CDU106.md
- [ ] T-055 Implementar invalidação proativa do cache no `TokenRevokedEvent`. Verificação: revogar e validar imediatamente rejeita o token. [UC-103] [RN-JWT-003] [TC-CDU104] docs/use_cases/UC-103-revogar-token.md docs/business-rules/RN-JWT-003.md docs/test_cases/TC-CDU104.md
- [ ] T-056 Teste de performance: cache hit < 1ms e fallback DB < 50ms (limite assertado em teste ou relatório JMH). Verificação: relatório anexado. [UC-106] [RN-JWT-005] [TC-CDU106] docs/use_cases/UC-106-validacao-offline.md docs/business-rules/RN-JWT-005.md docs/test_cases/TC-CDU106.md

**Gate 5:** validação integrada; hit < 1ms; revogação propagada < 1s em single-node.

## Fase 6 - REST API

- [ ] T-060 Criar `TokenManagementController` em `ia-core-rest` com DTOs (records) e validação Jakarta. Verificação: testes MockMvc do controller. [UC-107] [RN-JWT-006] [TC-CDU107] docs/use_cases/UC-107-consultar-tokens.md docs/business-rules/RN-JWT-006.md docs/test_cases/TC-CDU107.md
- [ ] T-061 `POST /auth/tokens/refresh` delegando a `JwtTokenRotationService`. Verificação: casos 200/400/401. [UC-105] [RN-JWT-004] [TC-CDU105] docs/use_cases/UC-105-rotacionar-token.md docs/business-rules/RN-JWT-004.md docs/test_cases/TC-CDU105.md
- [ ] T-062 `POST /auth/tokens/revoke` delegando a `JwtTokenRevocationService`. Verificação: casos 204/400/403/404. [UC-103] [RN-JWT-002] [TC-CDU103] docs/use_cases/UC-103-revogar-token.md docs/business-rules/RN-JWT-002.md docs/test_cases/TC-CDU103.md
- [ ] T-063 `GET /auth/tokens/{jti}/status`. Verificação: casos 200 e 404. [UC-107] [RN-JWT-006] [TC-CDU107] docs/use_cases/UC-107-consultar-tokens.md docs/business-rules/RN-JWT-006.md docs/test_cases/TC-CDU107.md
- [ ] T-064 `GET /auth/tokens` com paginação e filtros (`sub`, `clientId`, `status`, `expRange`) via Specification (ADR-002). Verificação: testes de paginação e de cada filtro. [UC-107] [RN-JWT-006] [TC-CDU107] docs/use_cases/UC-107-consultar-tokens.md docs/business-rules/RN-JWT-006.md docs/test_cases/TC-CDU107.md
- [ ] T-065 Autorizar endpoints: titular opera os próprios tokens e admin opera qualquer um (OQ-JWT-007 respondida). Verificação: 404 para status de outro titular, 403 para revogação não autorizada e teste por perfil. [UC-107] [RN-JWT-006] [TC-CDU107] docs/use_cases/UC-107-consultar-tokens.md docs/business-rules/RN-JWT-006.md docs/test_cases/TC-CDU107.md
- [ ] T-066 Documentar OpenAPI/Swagger de todas as operações. Verificação: `openapi.json` gerado contém as 4 operações com schemas. [UC-107] [RN-JWT-006] [TC-CDU107] docs/use_cases/UC-107-consultar-tokens.md docs/business-rules/RN-JWT-006.md docs/test_cases/TC-CDU107.md
- [ ] T-067 Testes de contrato REST (status, corpo, `ProblemDetail` RFC 9457). Verificação: suíte de contrato verde. [UC-107] [RN-JWT-006] [TC-CDU107] docs/use_cases/UC-107-consultar-tokens.md docs/business-rules/RN-JWT-006.md docs/test_cases/TC-CDU107.md

**Gate 6:** API REST funcional, autorizada e documentada.

## Fase 7 - Integração e encerramento

- [ ] T-070 Teste ponta a ponta: emitir → registrar → revogar → rotacionar → validar. Verificação: cenário integrado verde. [UC-102] [RN-JWT-001] [TC-CDU102] docs/use_cases/UC-102-emitir-token.md docs/business-rules/RN-JWT-001.md docs/test_cases/TC-CDU102.md
- [ ] T-071 Gate de performance integrado (hit < 1ms; revogação propagada < 1s em single-node; fallback < 50ms). Verificação: relatório anexado com os números. [UC-106] [RN-JWT-005] [TC-CDU106] docs/use_cases/UC-106-validacao-offline.md docs/business-rules/RN-JWT-005.md docs/test_cases/TC-CDU106.md
- [ ] T-072 Atualizar Javadoc dos novos componentes públicos (ADR-014) e a documentação técnica. Verificação: `mvn javadoc:javadoc` sem erros nos módulos afetados. [UC-102] [RN-JWT-001] [TC-CDU102] docs/use_cases/UC-102-emitir-token.md docs/business-rules/RN-JWT-001.md docs/test_cases/TC-CDU102.md
- [ ] T-073 Rodar `python3 scripts/validate_change_readiness.py token-storage-management`. Verificação: exit 0 com artefatos AIUP aprovados, deltas de spec e progresso no `state.json`. [UC-102] [RN-JWT-001] [TC-CDU102] docs/use_cases/UC-102-emitir-token.md docs/business-rules/RN-JWT-001.md docs/test_cases/TC-CDU102.md

## Workflow follow-up

- Sincronizar `tasks.md` ↔ `state.json` via `scripts/update_change_task.py` a cada conclusão (inicializar somente quando a change estiver ativa).
- Declarar a change desbloqueadora de OAuth2/SSO após a Fase 5 fechar.
- Arquivar somente com consentimento explícito do usuário, após T-073 verde, via `scripts/archive_change.py`.

## Mapeamento planejado dos artefatos AIUP (a criar e aprovar em `docs/`)

| ID | Artefato | Arquivo planejado |
|---|---|---|
| UC-102 | Emitir token | `docs/use_cases/UC-102-emitir-token.md` |
| UC-103 | Revogar token | `docs/use_cases/UC-103-revogar-token.md` |
| UC-105 | Rotacionar token | `docs/use_cases/UC-105-rotacionar-token.md` |
| UC-106 | Validar token offline | `docs/use_cases/UC-106-validacao-offline.md` |
| UC-107 | Consultar tokens (status/listagem) | `docs/use_cases/UC-107-consultar-tokens.md` |
| RN-JWT-001 | Registro de token obrigatório | `docs/business-rules/RN-JWT-001.md` |
| RN-JWT-002 | Revogação de token | `docs/business-rules/RN-JWT-002.md` |
| RN-JWT-003 | Revogação em cascata | `docs/business-rules/RN-JWT-003.md` |
| RN-JWT-004 | Rotação controlada | `docs/business-rules/RN-JWT-004.md` |
| RN-JWT-005 | Validação offline | `docs/business-rules/RN-JWT-005.md` |
| RN-JWT-006 | Consulta restrita ao titular | `docs/business-rules/RN-JWT-006.md` |
| TC-CDU102 | Teste de registro de token | `docs/test_cases/TC-CDU102.md` |
| TC-CDU103 | Teste de revogação | `docs/test_cases/TC-CDU103.md` |
| TC-CDU104 | Teste de revogação em cascata | `docs/test_cases/TC-CDU104.md` |
| TC-CDU105 | Teste de rotação | `docs/test_cases/TC-CDU105.md` |
| TC-CDU106 | Teste de validação offline | `docs/test_cases/TC-CDU106.md` |
| TC-CDU107 | Teste de consulta de tokens | `docs/test_cases/TC-CDU107.md` |
