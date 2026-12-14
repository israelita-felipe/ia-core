# HARD Gate Checklist

## Change: {{CHANGE_NAME}}
## Classification: HARD
## Date: {{DATE}}
## Classified By: blast_radius.py

---

## Pré-requisitos Obrigatórios

- [ ] **Classificação confirmada**: `blast_radius.py` classifica como HARD com confidence ≥ 90%
- [ ] **Registro em state.json**: `blast_radius_gates` preenchido com classification=HARD, reasons, affected_components, confidence, timestamp
- [ ] **Validação passou**: `validate_change_readiness.py` retorna OK para blast radius

---

## Critérios HARD Atendidos (pelo menos um)

- [ ] **Root Invariant**: Modifica BaseEntity, TSID, HasVersion, ADRs core, coding-methodology-governance.md, HARNESS.md, state.json, validate_change_readiness.py, update_change_task.py, archive_change.py
- [ ] **Segurança/Auth**: JWT, TokenRefresh, AuthenticationDetails, SecurityUtils, LoginView, Logout, Feign Interceptor, 401, SecurityContext, autorização
- [ ] **Breaking Contract**: Remove/modifica endpoints REST, interfaces públicas, DTOs/Records/enums públicos, entidades JPA
- [ ] **New Container Boundary**: Novo módulo, novo package boundary

---

## Aprovação Humana Explícita

- [ ] **Aprovador**: {{APPROVER_NAME}} ({{APPROVER_ROLE}})
- [ ] **Data/Hora**: {{APPROVAL_TIMESTAMP}}
- [ ] **Rationale**: {{APPROVAL_RATIONALE}}
- [ ] **Registro em state.json**: `blast_radius_gates.approval` com approver, timestamp, rationale

---

## Evidence Pack (Merge-Readiness Packs - 5 Critérios)

### 1. Functional Completeness
- [ ] Todos os acceptance criteria do spec mapeados para testes executáveis
- [ ] Mapeamento spec clause → test case documentado

### 2. Verification Soundness
- [ ] Test strategy documentado
- [ ] Cobertura: line ≥ 85%, branch ≥ 80%, condition ≥ 75%
- [ ] Mutation score (PIT) ≥ 70%
- [ ] Zero flaky tests

### 3. Engineering Maintainability
- [ ] Checkstyle/PMD/SpotBugs: zero violations novas
- [ ] Complexidade ciclomática ≤ 10 por método
- [ ] Conformidade ADR-001 (MapStruct), ADR-015 (TSID), ADR-018 (Business Rule Chain), ADR-019 (Service Validator)

### 4. Rationale
- [ ] Summary 3 parágrafos: abordagem, alternativas consideradas, trade-offs
- [ ] Referências a ADRs criados/atualizados, open questions resolvidas, alternativas rejeitadas

### 5. Auditability
- [ ] Matriz SPEC↔CODE↔TEST↔BUG completa
- [ ] Agent trajectory log anexado
- [ ] Links para spec version e normative specs in force

---

## Rollback Plan

- [ ] Plano de rollback documentado
- [ ] Testado em ambiente de staging
- [ ] Tempo estimado de rollback: {{ROLLBACK_TIME}} minutos

---

## Pós-Merge Monitoring

- [ ] Monitoramento ativo por {{MONITORING_HOURS}} horas
- [ ] Alertas configurados para regressões
- [ ] Rollback trigger definido

---

## Assinaturas

**Orquestrador**: {{ORCHESTRATOR_NAME}} / {{ORCHESTRATOR_DATE}}

**Aprovador (HARD)**: {{HARD_APPROVER_NAME}} / {{HARD_APPROVER_DATE}}

**Code Review**: {{CODE_REVIEWER_NAME}} / {{CODE_REVIEW_DATE}}