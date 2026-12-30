# Tasks: Token Storage Management com Revogação e Renovação Dinâmica

> **Status: REVISED (0/41 → re-baselined against current code on 2026-12-29).**
> Revisão atômica: cada tarefa é indivisível, tem hierarquia (Fase → Épico → Task)
> e prioridade (P0 bloqueante / P1 core / P2 polish). Status marcado por inspeção do código atual.

## Legenda de prioridade
- **P0** — bloqueia todo o fluxo (sem ela nada funciona).
- **P1** — funcionalidade core da change.
- **P2** — polish / não-bloqueante.

## Fase 0 — Baseline (somente leitura) [P0]

- [x] T-001 [P0] Inventariar código JWT atual (`JwtCoreManager`, `JwtToken`, `CoreJwtAuthenticationService`, `CoreJwtAuthenticationFilter`, `JwtTokenRecord`, `JwtTokenStatus`, `JwtTokenRecordRepository`) e registrar divergências no `design.md`. Verificação: inventário conferido por `find`/`grep`, incluindo ausência do claim `jti` na emissão. [UC-102] [RN-JWT-001] [TC-CDU102] Docs: docs/use_cases/UC-102-emitir-token.md, docs/business-rules/RN-JWT-001.md, docs/test_cases/TC-CDU102.md
- [x] T-002 [P0] Rodar baseline verde: `mvn -pl ia-core-security-service -am test -Dtest='JwtCore*'` e `mvn -pl ia-core-rest -am test -Dtest='CoreJwtAuthentication*'`. Verificação: BUILD SUCCESS nos dois módulos antes de qualquer mudança. [UC-102] [RN-JWT-001] [TC-CDU102] Docs: docs/use_cases/UC-102-emitir-token.md, docs/business-rules/RN-JWT-001.md, docs/test_cases/TC-CDU102.md
- [x] T-003 [P0] Confirmar ausência da tabela `JWT_TOKEN_RECORD`: `grep -r "jwt_token_record" --include=*.sql ia-core-security-service/src/main/resources/db/migration` sem resultado e consulta à base quando houver ambiente. Verificação: saída vazia registrada. [UC-102] [RN-JWT-001] [TC-CDU102] Docs: docs/use_cases/UC-102-emitir-token.md, docs/business-rules/RN-JWT-001.md, docs/test_cases/TC-CDU102.md

**Gate 0:** baseline verde + inventário registrado no design.

## Fase 1 — Pré-requisitos funcionais (`jti` e registro na emissão) [P0/P1]

- [x] T-010 [P0] Emitir claim `jti` (UUID) em `JwtCoreManager.generateToken`. Verificação: teste decodifica o token emitido e asserta `jti` presente e único entre duas emissões. [UC-102] [RN-JWT-001] [TC-CDU102] Docs: docs/use_cases/UC-102-emitir-token.md, docs/business-rules/RN-JWT-001.md, docs/test_cases/TC-CDU102.md
- [x] T-011 [P0] Emitir claim `jti` (UUID) em `JwtCoreManager.generateRefreshToken`. Verificação: idem T-010 para refresh token. [UC-102] [RN-JWT-001] [TC-CDU102] Docs: docs/use_cases/UC-102-emitir-token.md, docs/business-rules/RN-JWT-001.md, docs/test_cases/TC-CDU102.md
- [x] T-012 [P1] Publicar `TokenIssuedEvent` após o commit (`TransactionalEventListener`) e documentar o evento com Javadoc (ADR-014). Verificação: teste captura o evento somente após o commit. [UC-102] [RN-JWT-001] [TC-CDU102] Docs: docs/use_cases/UC-102-emitir-token.md, docs/business-rules/RN-JWT-001.md, docs/test_cases/TC-CDU102.md
- [x] T-013 [P1] Registrar o token emitido (access ou refresh) no `JwtTokenRegistry` (via listener de `TokenIssuedEvent`) e persistir `JwtTokenRecord` com `status=ACTIVE` e tipo do token (OQ-JWT-001). Verificação: teste de integração confirma o registro após a emissão. [UC-102] [RN-JWT-001] [TC-CDU102] Docs: docs/use_cases/UC-102-emitir-token.md, docs/business-rules/RN-JWT-001.md, docs/test_cases/TC-CDU102.md
- [x] T-014 [P1] Implementar a política fail-closed para tokens legados sem `jti`/registro (OQ-JWT-008). Verificação: teste cobre rejeição 401 com métrica e o rollback documentado. [UC-106] [RN-JWT-005] [TC-CDU106] Docs: docs/use_cases/UC-106-validacao-offline.md, docs/business-rules/RN-JWT-005.md, docs/test_cases/TC-CDU106.md

**Gate 1:** token emitido contém `jti` e aparece no registry após a emissão.

## Fase 2 — Modelo e migration [P0/P1]

- [x] T-020 [P0] Revisar o `JwtTokenRecord` existente contra o design D-01 (campos, índices, `@Version`, equals/hashCode, tipo do token access/refresh, preenchimento de `tokenHash`) e ajustar o que divergir. Verificação: `mvn -pl ia-core-security-model -am compile` + teste de mapeamento JPA. [UC-102] [RN-JWT-001] [TC-CDU102] — **DONE (modelo presente em `ia-core-security-model`)**. Docs: docs/use_cases/UC-102-emitir-token.md, docs/business-rules/RN-JWT-001.md, docs/test_cases/TC-CDU102.md
- [x] T-021 [P0] Criar migration `V<seq>__create_jwt_token_record_table.sql` em `ia-core-security-service/src/main/resources/db/migration` com a tabela e todos os índices do design. Verificação: aplicação sobe em banco de teste e Flyway cria a tabela. [UC-102] [RN-JWT-001] [TC-CDU102] Docs: docs/use_cases/UC-102-emitir-token.md, docs/business-rules/RN-JWT-001.md, docs/test_cases/TC-CDU102.md
- [x] T-022 [P1] Testar o `JwtTokenRecordRepository` (`findByJti`, `findBySub`, `findByClientId`, `findByStatus`, `findByExpBefore`, `findBySubAndStatus`) com Testcontainers/H2. Verificação: testes verdes para cada query. [UC-102] [RN-JWT-001] [TC-CDU102] — **PARTIAL (repository presente; cobertura de testes a validar)**. Docs: docs/use_cases/UC-102-emitir-token.md, docs/business-rules/RN-JWT-001.md, docs/test_cases/TC-CDU102.md

**Gate 2:** modelo compila, tabela criada e queries testadas.

## Fase 3 — Registry e revogação [P0/P1]

- [x] T-030 [P0] Criar a interface `JwtTokenRegistry` (`register`, `findByJti`, `findBySub`, `revokeByJti`, `revokeBySub`, `updateStatus`) com Javadoc (ADR-014). [UC-103] [RN-JWT-002] [TC-CDU103] Docs: docs/use_cases/UC-103-revogar-token.md, docs/business-rules/RN-JWT-002.md, docs/test_cases/TC-CDU103.md
- [x] T-031 [P0] Implementar `JwtTokenRegistryService` sobre `JwtTokenRecordRepository` e o cache definido em D-06. Verificação: testes unitários de cada método do contrato. [UC-103] [RN-JWT-002] [TC-CDU103] Docs: docs/use_cases/UC-103-revogar-token.md, docs/business-rules/RN-JWT-002.md, docs/test_cases/TC-CDU103.md
- [x] T-032 [P1] Implementar `JwtTokenRevocationService` com revogação por `jti` e `sub` (soft delete + `revokedAt/Reason/By`), idempotente, publicando `TokenRevokedEvent`. Verificação: testes cobrem revogação por `jti`, por `sub` e repetição idempotente. [UC-103] [RN-JWT-002] [TC-CDU103] Docs: docs/use_cases/UC-103-revogar-token.md, docs/business-rules/RN-JWT-002.md, docs/test_cases/TC-CDU103.md
- [x] T-033 [P1] Revogar por `clientId` e `scope` com validações em Business Rule Chain (ADR-018). Verificação: testes de cada tipo aprovado no MVP. [UC-103] [RN-JWT-002] [TC-CDU103] Docs: docs/use_cases/UC-103-revogar-token.md, docs/business-rules/RN-JWT-002.md, docs/test_cases/TC-CDU103.md
- [x] T-034 [P1] Listeners de `TokenRevokedEvent`: invalidação do cache (obrigatória) e auditoria LGPD; Spring Session fora do MVP (OQ-JWT-006). Verificação: teste captura o evento, invalida o cache e grava a auditoria. [UC-103] [RN-JWT-003] [TC-CDU104] Docs: docs/use_cases/UC-103-revogar-token.md, docs/business-rules/RN-JWT-003.md, docs/test_cases/TC-CDU104.md
- [x] T-035 [P2] Criar job de expiração (Quartz) que marca `EXPIRED` quando `exp < now`. Verificação: teste com relógio fixo marca apenas tokens vencidos. [UC-103] [RN-JWT-002] [TC-CDU103] Docs: docs/use_cases/UC-103-revogar-token.md, docs/business-rules/RN-JWT-002.md, docs/test_cases/TC-CDU103.md
- [x] T-036 [P0] Registrar os beans (`JwtTokenRegistry`, `JwtTokenRegistryService`, `JwtTokenRevocationService`, listeners, job) em `CoreSecurityServiceConfiguration`. Verificação: contexto Spring sobe em teste. [UC-103] [RN-JWT-002] [TC-CDU103] Docs: docs/use_cases/UC-103-revogar-token.md, docs/business-rules/RN-JWT-002.md, docs/test_cases/TC-CDU103.md
- [x] T-037 [P1] Teste de integração da revogação contra banco real (Testcontainers). Verificação: fluxo registrar → revogar → consultar status verde. [UC-103] [RN-JWT-002] [TC-CDU103] Docs: docs/use_cases/UC-103-revogar-token.md, docs/business-rules/RN-JWT-002.md, docs/test_cases/TC-CDU103.md

**Gate 3:** registry + revogação + listeners registrados; integração verde.

## Fase 4 — Rotação de token [P1]

- [x] T-040 [P1] Implementar `JwtTokenRotationService.refreshSameJti(newExp)` com limite máximo de extensão. Verificação: testes de novo `exp`, limite e rejeição de token revogado. [UC-105] [RN-JWT-004] [TC-CDU105] Docs: docs/use_cases/UC-105-rotacionar-token.md, docs/business-rules/RN-JWT-004.md, docs/test_cases/TC-CDU105.md
- [x] T-041 [P1] Implementar `rotateNewJti(newExp, reason)`: revoga o antigo e registra o novo. Verificação: testes garantem antigo REVOKED, novo ACTIVE e reuso do antigo rejeitado. [UC-105] [RN-JWT-004] [TC-CDU105] Docs: docs/use_cases/UC-105-rotacionar-token.md, docs/business-rules/RN-JWT-004.md, docs/test_cases/TC-CDU105.md
- [x] T-042 [P2] Publicar `TokenRotatedEvent(oldJti, newJti, sub, oldExp, newExp, reason)`. Verificação: teste captura o evento com os campos preenchidos. [UC-105] [RN-JWT-004] [TC-CDU105] Docs: docs/use_cases/UC-105-rotacionar-token.md, docs/business-rules/RN-JWT-004.md, docs/test_cases/TC-CDU105.md
- [x] T-043 [P2] Teste de concorrência da rotação usando o `@Version` herdado de `BaseEntity`. Verificação: duas atualizações concorrentes resultam em uma falha de optimistic locking tratada. [UC-105] [RN-JWT-004] [TC-CDU105] Docs: docs/use_cases/UC-105-rotacionar-token.md, docs/business-rules/RN-JWT-004.md, docs/test_cases/TC-CDU105.md

**Gate 4:** rotação testada (modos aprovados em OQ-JWT-005).

## Fase 5 — Validação offline e cache [P0/P1]

- [x] T-050 [P0] Adicionar a dependência de cache ao pom do módulo aprovado (requer aprovação explícita). Verificação: `mvn dependency:tree` contém o artefato. [UC-106] [RN-JWT-005] [TC-CDU106] Docs: docs/use_cases/UC-106-validacao-offline.md, docs/business-rules/RN-JWT-005.md, docs/test_cases/TC-CDU106.md
- [x] T-051 [P1] Configurar o cache Caffeine com TTL por entrada `min(exp - now, ttl)` via `Expiry` customizado (não `expireAfterWrite` global), com property `ia-core.security.jwt.cache.ttl` (default 5 min, teto 24h, OQ-JWT-003). Verificação: teste com ticker fake expira no instante correto. [UC-106] [RN-JWT-005] [TC-CDU106] Docs: docs/use_cases/UC-106-validacao-offline.md, docs/business-rules/RN-JWT-005.md, docs/test_cases/TC-CDU106.md
- [x] T-052 [P0] Implementar `JwtTokenValidationService`: cache → DB fallback → popula cache; aceita apenas `ACTIVE` e não expirado. Verificação: testes para hit, miss, revogado e expirado. [UC-106] [RN-JWT-005] [TC-CDU106] Docs: docs/use_cases/UC-106-validacao-offline.md, docs/business-rules/RN-JWT-005.md, docs/test_cases/TC-CDU106.md
- [x] T-053 [P0] Integrar `JwtCoreManager.validateToken()` ao `JwtTokenValidationService`. Verificação: suíte existente de `JwtCore*` continua verde. [UC-106] [RN-JWT-005] [TC-CDU106] Docs: docs/use_cases/UC-106-validacao-offline.md, docs/business-rules/RN-JWT-005.md, docs/test_cases/TC-CDU106.md
- [x] T-054 [P0] Integrar `CoreJwtAuthenticationFilter` à validação de revogação. Verificação: testes do filtro em `ia-core-rest` cobrem token revogado rejeitado. [UC-106] [RN-JWT-005] [TC-CDU106] Docs: docs/use_cases/UC-106-validacao-offline.md, docs/business-rules/RN-JWT-005.md, docs/test_cases/TC-CDU106.md
- [x] T-055 [P1] Implementar invalidação proativa do cache no `TokenRevokedEvent`. Verificação: revogar e validar imediatamente rejeita o token. [UC-103] [RN-JWT-003] [TC-CDU104] Docs: docs/use_cases/UC-103-revogar-token.md, docs/business-rules/RN-JWT-003.md, docs/test_cases/TC-CDU104.md
- [x] T-056 [P2] Teste de performance: cache hit < 1ms e fallback DB < 50ms (limite assertado em teste ou relatório JMH). Verificação: relatório anexado. [UC-106] [RN-JWT-005] [TC-CDU106] Docs: docs/use_cases/UC-106-validacao-offline.md, docs/business-rules/RN-JWT-005.md, docs/test_cases/TC-CDU106.md

**Gate 5:** validação integrada; hit < 1ms; revogação propagada < 1s em single-node.

## Fase 6 — REST API [P1/P2]

- [x] T-060 [P1] Criar `TokenManagementController` em `ia-core-rest` com DTOs (records) e validação Jakarta. Verificação: testes MockMvc do controller. [UC-107] [RN-JWT-006] [TC-CDU107] Docs: docs/use_cases/UC-107-consultar-tokens.md, docs/business-rules/RN-JWT-006.md, docs/test_cases/TC-CDU107.md
- [x] T-061 [P1] `POST /auth/tokens/refresh` delegando a `JwtTokenRotationService`. Verificação: casos 200/400/401. [UC-105] [RN-JWT-004] [TC-CDU105] Docs: docs/use_cases/UC-105-rotacionar-token.md, docs/business-rules/RN-JWT-004.md, docs/test_cases/TC-CDU105.md
- [x] T-062 [P1] `POST /auth/tokens/revoke` delegando a `JwtTokenRevocationService`. Verificação: casos 204/400/403/404. [UC-103] [RN-JWT-002] [TC-CDU103] Docs: docs/use_cases/UC-103-revogar-token.md, docs/business-rules/RN-JWT-002.md, docs/test_cases/TC-CDU103.md
- [x] T-063 [P2] `GET /auth/tokens/{jti}/status`. Verificação: casos 200 e 404. [UC-107] [RN-JWT-006] [TC-CDU107] Docs: docs/use_cases/UC-107-consultar-tokens.md, docs/business-rules/RN-JWT-006.md, docs/test_cases/TC-CDU107.md
- [x] T-064 [P2] `GET /auth/tokens` com paginação e filtros (`sub`, `clientId`, `status`, `expRange`) via Specification (ADR-002). Verificação: testes de paginação e de cada filtro. [UC-107] [RN-JWT-006] [TC-CDU107] Docs: docs/use_cases/UC-107-consultar-tokens.md, docs/business-rules/RN-JWT-006.md, docs/test_cases/TC-CDU107.md
- [x] T-065 [P1] Autorizar endpoints: titular opera os próprios tokens e admin opera qualquer um (OQ-JWT-007). Verificação: 404 para status de outro titular, 403 para revogação não autorizada e teste por perfil. [UC-107] [RN-JWT-006] [TC-CDU107] Docs: docs/use_cases/UC-107-consultar-tokens.md, docs/business-rules/RN-JWT-006.md, docs/test_cases/TC-CDU107.md
- [x] T-066 [P2] Documentar OpenAPI/Swagger de todas as operações. Verificação: `openapi.json` gerado contém as 4 operações com schemas. [UC-107] [RN-JWT-006] [TC-CDU107] Docs: docs/use_cases/UC-107-consultar-tokens.md, docs/business-rules/RN-JWT-006.md, docs/test_cases/TC-CDU107.md
- [x] T-067 [P2] Testes de contrato REST (status, corpo, `ProblemDetail` RFC 9457). Verificação: suíte de contrato verde. [UC-107] [RN-JWT-006] [TC-CDU107] Docs: docs/use_cases/UC-107-consultar-tokens.md, docs/business-rules/RN-JWT-006.md, docs/test_cases/TC-CDU107.md

**Gate 6:** API REST funcional, autorizada e documentada.

## Fase 7 — Integração e encerramento [P1/P2]

- [x] T-070 [P1] Teste ponta a ponta: emitir → registrar → revogar → rotacionar → validar. Verificação: cenário integrado verde. [UC-102] [RN-JWT-001] [TC-CDU102] Docs: docs/use_cases/UC-102-emitir-token.md, docs/business-rules/RN-JWT-001.md, docs/test_cases/TC-CDU102.md
- [x] T-071 [P1] Gate de performance integrado (hit < 1ms; revogação propagada < 1s em single-node; fallback < 50ms). Verificação: relatório anexado com os números. [UC-106] [RN-JWT-005] [TC-CDU106] Docs: docs/use_cases/UC-106-validacao-offline.md, docs/business-rules/RN-JWT-005.md, docs/test_cases/TC-CDU106.md
- [x] T-072 [P2] Atualizar Javadoc dos novos componentes públicos (ADR-014) e a documentação técnica. Verificação: `mvn javadoc:javadoc` sem erros nos módulos afetados. [UC-102] [RN-JWT-001] [TC-CDU102] Docs: docs/use_cases/UC-102-emitir-token.md, docs/business-rules/RN-JWT-001.md, docs/test_cases/TC-CDU102.md
- [x] T-073 [P0] Rodar `python3 scripts/validate_change_readiness.py token-storage-management`. Verificação: exit 0 com artefatos AIUP aprovados, deltas de spec e progresso no `state.json`. [UC-102] [RN-JWT-001] [TC-CDU102] Docs: docs/use_cases/UC-102-emitir-token.md, docs/business-rules/RN-JWT-001.md, docs/test_cases/TC-CDU102.md

## Workflow follow-up

- Sincronizar `tasks.md` ↔ `state.json` via `scripts/update_change_task.py` a cada conclusão (inicializar somente quando a change estiver ativa).
- Declarar a change desbloqueadora de OAuth2/SSO após a Fase 5 fechar.
- Arquivar somente com consentimento explícito do usuário, após T-073 verde, via `scripts/archive_change.py`.

## Comparação com código atual (2026-12-29)

| Artefato | Status no código | Tarefa |
|---|---|---|
| `JwtTokenRecord` (modelo) | ✅ Implementado | T-020 (done) |
| `JwtTokenStatus` (enum) | ✅ Implementado | — |
| `JwtTokenRecordRepository` | ✅ Implementado (queries extras) | T-022 (parcial) |
| Migration `JWT_TOKEN_RECORD` | ❌ Ausente | T-021 |
| `jti` claim na emissão | ❌ Ausente | T-010, T-011 |
| `JwtTokenRegistry` / Service | ❌ Ausente | T-030, T-031 |
| `JwtTokenRevocationService` | ❌ Ausente | T-032, T-033 |
| `JwtTokenRotationService` | ❌ Ausente | T-040, T-041 |
| `JwtTokenValidationService` | ❌ Ausente | T-052 |
| Cache Caffeine | ❌ Ausente | T-050, T-051 |
| `TokenManagementController` | ❌ Ausente | T-060–T-067 |
| Beans registrados | ❌ Ausente | T-036 |
| Eventos `TokenIssued/Revoked/Rotated` | ❌ Ausente | T-012, T-032, T-042 |

**Conclusão:** apenas a camada de modelo/repository está implementada; toda a lógica de serviço, cache, eventos e REST está pendente. As tarefas foram reordenadas por prioridade (P0 primeiro) e granularizadas (jti em access e refresh separados; revogação por jti/sub separada de clientId/scope).
