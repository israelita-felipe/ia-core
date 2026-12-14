# AUTO Gate Checklist

## Change: {{CHANGE_NAME}}
## Classification: AUTO
## Date: {{DATE}}
## Classified By: blast_radius.py

---

## Pré-requisitos Obrigatórios

- [ ] **Classificação confirmada**: `blast_radius.py` classifica como AUTO com confidence ≥ 70%
- [ ] **Registro em state.json**: `blast_radius_gates` preenchido com classification=AUTO, reasons, affected_components, confidence, timestamp
- [ ] **Validação passou**: `validate_change_readiness.py` retorna OK para blast radius
- [ ] **Nenhum critério HARD/SOFT**: Verificado que change NÃO atende critérios HARD nem SOFT

---

## Critérios AUTO Atendidos (todos devem se aplicar)

- [ ] **Apenas refatoração interna**: `private`/`protected` members, `@Component`, `@Service`, `@Repository`, `@Configuration`, `impl` blocks
- [ ] **Testes, docs, formatação, lint, comments, README** apenas
- [ ] **Otimizações, cleanup, refactor** sem impacto em contratos públicos
- [ ] **Adições puras a `provides`**: Novas funcionalidades sem modificar existentes
- [ ] **Nenhuma mudança em**: BaseEntity, TSID, HasVersion, ADRs core, contratos públicos, segurança/auth, endpoints REST, entidades JPA

---

## Engine Policy Auto-Aprovação

- [ ] **Engine policy aplicada**: `validate_change_readiness.py` auto-aprova AUTO
- [ ] **Registro em state.json**: `blast_radius_gates.auto_approval` = true com timestamp
- [ ] **Sem intervenção humana necessária**: Prossegue implementação automaticamente

---

## Evidence Pack (Merge-Readiness Packs - 5 Critérios) - Automatizado

### 1. Functional Completeness
- [ ] **Automático**: `scripts/evidence_pack.py` mapeia spec clauses → testes via traceability links
- [ ] Verificação: 100% acceptance criteria cobertos

### 2. Verification Soundness
- [ ] **Automático**: Cobertura coletada via JaCoCo (line/branch/condition)
- [ ] **Automático**: Mutation score via PIT
- [ ] **Automático**: Flaky test detection via CI history
- [ ] Thresholds: line ≥ 85%, branch ≥ 80%, condition ≥ 75%, mutation ≥ 70%

### 3. Engineering Maintainability
- [ ] **Automático**: Checkstyle/PMD/SpotBugs via CI
- [ ] **Automático**: Complexidade ciclomática via static analysis
- [ ] **Automático**: Pattern conformance (ADR-001, ADR-015, ADR-018, ADR-019)

### 4. Rationale
- [ ] **Template preenchido automaticamente** com:
  - Abordagem: implementação direta seguindo padrões estabelecidos
  - Alternativas: N/A (change AUTO segue padrões existentes)
  - Trade-offs: N/A (baixo risco, alta reversibilidade)
- [ ] Referências: ADRs existentes aplicáveis

### 5. Auditability
- [ ] **Automático**: Matriz SPEC↔CODE↔TEST↔BUG via traceability store
- [ ] **Automático**: Agent trajectory log
- [ ] Links para spec version e normative specs in force

---

## Smoke Tests Obrigatórios (Pós-Implementação)

- [ ] `mvn test` passa (full test suite)
- [ ] `mvn verify` passa (inclui checkstyle, spotbugs, etc.)
- [ ] `python3 scripts/validate_change_readiness.py <change>` retorna OK
- [ ] `openspec validate <change> --strict` retorna OK

---

## Rollback Automático

- [ ] **Rollback trigger**: Qualquer falha nos smoke tests → rollback automático
- [ ] **Rollback method**: `git revert <commit>` (single commit AUTO)
- [ ] **Tempo de rollback**: < 2 minutos

---

## Assinaturas

**Orquestrador**: {{ORCHESTRATOR_NAME}} / {{ORCHESTRATOR_DATE}}

**Engine Policy**: Auto-aprovado via `validate_change_readiness.py` em {{AUTO_APPROVAL_TIMESTAMP}}

**Code Review**: {{CODE_REVIEWER_NAME}} / {{CODE_REVIEW_DATE}} (pode ser pós-merge para AUTO)