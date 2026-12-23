# Open Questions - Token Storage Management

> Perguntas da change `token-storage-management`, com IDs estáveis usados por `design.md` e `tasks.md`.
> Todas foram respondidas pelo product owner em 2026-12-21.

---

## Respondidas (2026-12-21)

- [x] **OQ-JWT-001** Escopo: **access tokens e refresh tokens** são registrados e revogáveis. Consequência: `JwtTokenRecord` precisa de um atributo de tipo do token (ACCESS/REFRESH) e a migration correspondente.
- [x] **OQ-JWT-002** Cache no MVP: **Caffeine local**. Redis fica para fase 2 e não é pré-requisito.
- [x] **OQ-JWT-003** TTL por entrada: **configurável** via property `ia-core.security.jwt.cache.ttl`, com default curto (5 min) e teto de 24h.
- [x] **OQ-JWT-004** Tipos de revogação no MVP: **os quatro** (`jti`, `sub`, `clientId`, `scope`).
- [x] **OQ-JWT-005** Rotação: **os dois modos** (same jti/new exp e new jti/new exp), via `POST /auth/tokens/refresh` com parâmetro de modo.
- [x] **OQ-JWT-006** Cascata: **invalidação de cache + auditoria LGPD**. Spring Session fica fora do MVP (não é dependência).
- [x] **OQ-JWT-007** Autorização: **titular + admin**. Titular opera os próprios tokens; admin opera qualquer um.
- [x] **OQ-JWT-008** Tokens legados sem `jti`/registro: **fail-closed imediato** (401 com métrica); usuários precisam de reemissão.
- [x] **OQ-JWT-009** Hash/replay: **armazenar hash SHA-256 do token + detecção de reuso** (token rotacionado ou revogado apresentado de novo é rejeitado e auditado). O token bruto nunca é armazenado.
- [x] **OQ-JWT-010** Redis: **sem Redis no MVP**; a garantia de revogação propagada < 1s vale para single-node.
- [x] **OQ-JWT-011** Diferenciação por tipo de cliente (mobile/web/API): **não no MVP**; `clientId` fica registrado para auditoria.

## Decisões de especificação decorrentes

- **UC-104 (Revogação em Cascata) fundida em UC-103 (Revogar Token)**: a cascata é fluxo/regra de negócio da revogação; listeners são implementação da RN-JWT-003.
- Consulta de status de outro titular responde **404** (não revela existência); listagem é filtrada pelo `sub`, salvo admin.
- Test cases renomeados para `TC-CDU102..107` para respeitar a gramática de IDs do lint (`TC-[A-Za-z0-9]+`).

## Status

**Resolvida** - nenhuma questão bloqueante ou não bloqueante em aberto.
