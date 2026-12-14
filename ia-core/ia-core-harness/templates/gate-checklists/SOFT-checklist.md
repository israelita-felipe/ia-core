# SOFT Gate Checklist

## Change: {{CHANGE_NAME}}
## Classification: SOFT
## Date: {{DATE}}
## Classified By: blast_radius.py

---

## Pré-requisitos Obrigatórios

- [ ] **Classificação confirmada**: `blast_radius.py` classifica como SOFT com confidence ≥ 85%
- [ ] **Registro em state.json**: `blast_radius_gates` preenchido com classification=SOFT, reasons, affected_components, confidence, timestamp
- [ ] **Validação passou**: `validate_change_readiness.py` retorna OK para blast radius

---

## Critérios SOFT Atendidos (pelo menos um)

- [ ] **Additive Contract**: Novos endpoints, novos campos opcionais com default, novos parâmetros opcionais
- [ ] **New Component Boundary**: Nova feature, novo endpoint, nova entity, novo service (sem quebrar existentes)

---

## Review Assíncrono (Não Bloqueante)

- [ ] **Reviewer designado**: {{REVIEWER_NAME}} ({{REVIEWER_ROLE}})
- [ ] **Notificação enviada**: {{NOTIFICATION_TIMESTAMP}} via {{NOTIFICATION_CHANNEL}}
- [ ] **SLA de review**: {{REVIEW_SLA_HOURS}} horas
- [ ] **Status do review**: {{REVIEW_STATUS}} (PENDING/APPROVED/CHANGES_REQUESTED)
- [ ] **Comentários do reviewer**: {{REVIEW_COMMENTS}}
- [ ] **Registro em state.json**: `blast_radius_gates.async_review` com reviewer, timestamp, status, comments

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

## Pós-Merge Monitoring (Obrigatório para SOFT)

- [ ] **Monitoramento ativo por 48h** pós-merge
- [ ] **Alertas configurados** para:
  - [ ] Regressões funcionais
  - [ ] Degradação de performance > 10%
  - [ ] Erros 5xx > 1%
- [ ] **Rollback trigger**: Se qualquer alerta crítico disparar → rollback automático em < 10 min
- [ ] **Responsável pelo monitoramento**: {{MONITORING_OWNER}}

---

## Rollback Plan (Simplificado)

- [ ] Plano de rollback documentado (pode ser: `git revert <commit>`)
- [ ] Tempo estimado de rollback: < 5 minutos

---

## Assinaturas

**Orquestrador**: {{ORCHESTRATOR_NAME}} / {{ORCHESTRATOR_DATE}}

**Reviewer Assíncrono**: {{REVIEWER_NAME}} / {{REVIEW_DATE}} (status: {{REVIEW_STATUS}})

**Code Review**: {{CODE_REVIEWER_NAME}} / {{CODE_REVIEW_DATE}}