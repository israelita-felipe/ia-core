# Evidence Packs - Estrutura e Critérios

**Data**: 2026-12-22
**Baseado em**: Literature review harness-improvement (arXiv:2607.16680)

---

## Resumo Executivo

Evidence Packs são pacotes de evidência estruturados que acompanham cada mudança de código, fornecendo rastreabilidade completa e auditabilidade. Cada pack deve conter 5 critérios essenciais.

---

## 1. Estrutura do Evidence Pack

### Formato JSON

```json
{
  "evidence_pack_id": "EP-CHANGE-TASK-TIMESTAMP",
  "change_id": "change-name",
  "task_id": "T-NNN",
  "timestamp": "2026-12-22T12:00:00Z",
  "criteria": {
    "spec_anchored": { ... },
    "test_coverage": { ... },
    "validation_passed": { ... },
    "traceability_links": { ... },
    "governance_approval": { ... }
  },
  "artifacts": {
    "specs": [],
    "code": [],
    "tests": [],
    "docs": []
  }
}
```

---

## 2. Critérios (5 Essenciais)

### C1: Spec-Anchored (Especificação Ancorada)

**Definição**: A implementação é derivada de especificações aprovadas.

**Verificações**:
- [ ] UC/RN/TC referenciados existem em `docs/`
- [ ] Artefatos AIUP têm status "approved" ou "Tested"
- [ ] Task OpenSpec vincula aos artefatos AIUP canônicos
- [ ] Nenhuma mudança sem spec correspondente

**Evidência**:
- Lista de IDs de specs (UC-XXX, RN-XXX, TC-XXX)
- Links para artefatos AIUP
- Status de aprovação de cada artefato

**Exemplo**:
```json
{
  "spec_anchored": {
    "passed": true,
    "specs": ["UC-001", "RN-BR-001", "TC-001"],
    "links": {
      "UC-001": "docs/use_cases/UC-001-criar-usuario.md",
      "RN-BR-001": "docs/business-rules/RN-BR-001-email-unico.md",
      "TC-001": "docs/test_cases/TC-001-criar-usuario.md"
    },
    "status": {
      "UC-001": "approved",
      "RN-BR-001": "approved",
      "TC-001": "Tested"
    }
  }
}
```

---

### C2: Test Coverage (Cobertura de Testes)

**Definição**: A implementação tem cobertura de testes adequada.

**Verificações**:
- [ ] Testes unitários implementados
- [ ] Cobertura ≥ 85% (ADR-012)
- [ ] Testes de integração passam (Testcontainers)
- [ ] Testes E2E passam (quando aplicável)
- [ ] Testes falhando antes da implementação (TDD Red→Green)

**Evidência**:
- Relatório de cobertura Jacoco
- Lista de testes executados
- Resultados dos testes (pass/fail)
- Cobertura por módulo

**Exemplo**:
```json
{
  "test_coverage": {
    "passed": true,
    "coverage_percentage": 87.5,
    "unit_tests": {
      "total": 15,
      "passed": 15,
      "failed": 0
    },
    "integration_tests": {
      "total": 5,
      "passed": 5,
      "failed": 0
    },
    "modules": {
      "ia-core-service": 89.2,
      "ia-core-model": 62.1
    }
  }
}
```

---

### C3: Validation Passed (Validação Passou)

**Definição**: A implementação passou por todos os validadores determinísticos.

**Verificações**:
- [ ] V_stat: Compilação e linting passam
- [ ] V_test: Todos os testes passam
- [ ] V_contract: Contratos validados
- [ ] V_arch: Regras arquiteturais passam (ArchUnit)

**Evidência**:
- Saída do `scripts/validator.py`
- Saída do `mvn test`
- Saída do `PortsAndAdaptersArchTest.java`
- Lista de violações (se houver)

**Exemplo**:
```json
{
  "validation_passed": {
    "passed": true,
    "components": {
      "V_stat": {
        "passed": true,
        "checks": ["compilation", "checkstyle", "javadoc"]
      },
      "V_test": {
        "passed": true,
        "checks": ["unit", "integration", "e2e"]
      },
      "V_contract": {
        "passed": true,
        "checks": ["openapi", "dto_validation"]
      },
      "V_arch": {
        "passed": true,
        "checks": ["dependency_inward", "ports_compliance"]
      }
    }
  }
}
```

---

### C4: Traceability Links (Links de Rastreabilidade)

**Definição**: Links explícitos entre spec, código e testes.

**Verificações**:
- [ ] Links spec → código registrados
- [ ] Links código → testes registrados
- [ ] Links testes → spec registrados
- [ ] Matriz de rastreabilidade atualizada
- [ ] `traceability-links.json` gerado

**Evidência**:
- Lista de arquivos de código modificados
- Lista de testes criados/modificados
- Lista de specs relacionadas
- Matriz de rastreabilidade

**Exemplo**:
```json
{
  "traceability_links": {
    "passed": true,
    "links": {
      "specs": ["UC-001", "RN-BR-001"],
      "code": [
        "ia-core-service/src/main/java/com/ia/core/service/user/UserService.java",
        "ia-core-model/src/main/java/com/ia/core/model/user/User.java"
      ],
      "tests": [
        "ia-core-service-test/src/test/java/com/ia/core/service/user/UserServiceTest.java"
      ]
    },
    "matrix": {
      "UC-001": ["UserService.java", "User.java", "UserServiceTest.java"],
      "RN-BR-001": ["UserService.java"]
    }
  }
}
```

---

### C5: Governance Approval (Aprovação de Governança)

**Definição**: A mudança foi aprovada pelo gate de governança.

**Verificações**:
- [ ] Blast radius classificado (HARD/SOFT/AUTO)
- [ ] Checkpoint humano confirmado (se HARD)
- [ ] Revisão de código aprovada
- [ ] Task marcada como "done" em `state.json`
- [ ] Evidência registrada em `update_change_task.py`

**Evidência**:
- Classificação de blast radius
- Aprovação humana (se aplicável)
- Review de código
- Timestamp de aprovação

**Exemplo**:
```json
{
  "governance_approval": {
    "passed": true,
    "blast_radius": "SOFT",
    "human_approval": false,
    "code_review": {
      "reviewer": "codereview",
      "approved": true,
      "timestamp": "2026-12-22T12:00:00Z"
    },
    "task_status": "done",
    "evidence": "Implementação validada com todos os critérios passando"
  }
}
```

---

## 3. Geração Automática

### Integração com `update_change_task.py`

Ao concluir uma task (`--status done`), o script deve gerar automaticamente o Evidence Pack:

```python
def generate_evidence_pack(change: str, task_id: str, root: Path) -> dict:
    """Generate evidence pack for a completed task."""
    pack = {
        "evidence_pack_id": f"EP-{change}-{task_id}-{now()}",
        "change_id": change,
        "task_id": task_id,
        "timestamp": now(),
        "criteria": {
            "spec_anchored": check_spec_anchored(change, task_id, root),
            "test_coverage": check_test_coverage(root),
            "validation_passed": check_validation(root),
            "traceability_links": check_traceability(change, task_id, root),
            "governance_approval": check_governance(change, task_id, root)
        },
        "artifacts": extract_artifacts(change, task_id, root)
    }
    return pack
```

### Armazenamento

Evidence Packs são armazenados em:
- `rastreabilidade/evidence-packs/EP-CHANGE-TASK-TIMESTAMP.json`
- Indexados em `rastreabilidade/evidence-packs/index.json`

---

## 4. Uso para Impact Analysis

### Query: Qual impacto de mudar X?

```bash
# Encontrar todos os evidence packs que modificam X
python3 scripts/query_evidence.py --file UserService.java

# Resultado: Lista de changes, tasks, specs e testes relacionados
```

### Query: Qual spec cobre X?

```bash
# Encontrar specs que cobrem um arquivo
python3 scripts/query_evidence.py --spec-for-file UserService.java

# Resultado: UC-001, RN-BR-001
```

---

## 5. Auditoria e Compliance

### Checklist de Auditoria

Para cada change:
- [ ] Evidence Pack completo gerado
- [ ] Todos os 5 critérios passaram
- [ ] Evidências verificáveis (arquivos existem)
- [ ] Timestamps consistentes
- [ ] Assinaturas/aprovações válidas

### Relatório de Compliance

```bash
python3 scripts/compliance_report.py --period 2026-12
```

Gera relatório com:
- Total de changes no período
- Changes com Evidence Pack completo
- Changes com critérios falhando
- Métricas de conformidade

---

## 6. Exemplo Completo

```json
{
  "evidence_pack_id": "EP-ia-core-ports-adapters-padronizacao-T-001-20261222T120000Z",
  "change_id": "ia-core-ports-adapters-padronizacao",
  "task_id": "T-001",
  "timestamp": "2026-12-22T12:00:00Z",
  "criteria": {
    "spec_anchored": {
      "passed": true,
      "specs": ["UC-001", "RN-BR-001"],
      "links": { ... }
    },
    "test_coverage": {
      "passed": true,
      "coverage_percentage": 87.5,
      "unit_tests": { ... }
    },
    "validation_passed": {
      "passed": true,
      "components": { ... }
    },
    "traceability_links": {
      "passed": true,
      "links": { ... }
    },
    "governance_approval": {
      "passed": true,
      "blast_radius": "SOFT",
      "task_status": "done"
    }
  },
  "artifacts": {
    "specs": ["docs/use_cases/UC-001-*.md"],
    "code": ["ia-core-service/src/main/java/..."],
    "tests": ["ia-core-service-test/src/test/java/..."],
    "docs": ["docs/architecture/decisions/ADR-104-*.md"]
  }
}
```

---

## 7. Referências

- Literature review harness-improvement (arXiv:2607.16680)
- `scripts/update_change_task.py` - Geração de evidence packs
- `rastreabilidade/evidence-packs/` - Armazenamento de packs

---

*Documento definindo a estrutura de Evidence Packs para o ia-core-harness.*
