# Modelo Formal SGRM - Specification Governance Reference Model

**Data**: 2026-12-22
**Baseado em**: Piskala et al. "Specification-Driven Development as the Foundation of AI-Native Enterprise Software Engineering" (arXiv:2607.16680)

---

## Resumo Executivo

Este documento formaliza o modelo SGRM (Specification Governance Reference Model) para o ia-core-harness, definindo:
- Especificação formal 𝒮 = (F, Q, K, Σ)
- Gerador G (estocástico)
- Validador V = V_stat ∧ V_test ∧ V_contract ∧ V_arch (determinístico)
- Governança com tiers de rigor

---

## 1. Especificação Formal 𝒮

### Definição

Uma especificação 𝒮 é uma tupla:

```
𝒮 = (F, Q, K, Σ)
```

Onde:

- **F (Features)**: Conjunto de funcionalidades e comportamentos requeridos
  - Representado por Use Cases (UC-XXX) em `docs/use_cases/`
  - Cada UC define pré-condições, cenários principais, fluxos alternativos e pós-condições

- **Q (Quality Attributes)**: Conjunto de atributos de qualidade não-funcionais
  - Performance, segurança, usabilidade, manutenibilidade
  - Representado por Requisitos Não-Funcionais (RN-NF-XXX) em `docs/business-rules/`

- **K (Constraints)**: Conjunto de restrições constitucionais
  - Regras de negócio que não podem ser violadas
  - Representado por Business Rules (RN-BR-XXX) em `docs/business-rules/`
  - Exemplo: regras de LGPD, validações de domínio

- **Σ (Signature)**: Assinatura da especificação (metadados)
  - ID, versão, data, responsáveis, status
  - Representado por frontmatter YAML nos artefatos AIUP

### Exemplo no ia-core

Para um Use Case UC-001:

```
𝒮_UC-001 = (
  F = {criar usuário, validar email, gerar TSID},
  Q = {performance < 200ms, segurança JWT},
  K = {email único, senha forte, LGPD consentimento},
  Σ = {id: UC-001, version: 1.0, status: approved}
)
```

---

## 2. Gerador G (Generator)

### Definição

O gerador G é um processo estocástico que produz implementações I a partir de 𝒮:

```
I ~ p_G(· | 𝒮, C)
```

Onde:
- **I**: Implementação candidata (código, testes, configurações)
- **C**: Contexto corretivo (diagnósticos de falhas anteriores)
- **p_G**: Distribuição de probabilidade do gerador

### Implementação no ia-core

O gerador é composto por:
- **Persona Codificador**: Responsável pela geração de código
- **Skills AIUP**: Skills específicas por camada (migration, persistence, service, API, UI)
- **Alethe Global**: Orquestrador que delega para workers especializados

### Loop de Geração

```
loop i=1..B:
  I_i ~ p_G(· | 𝒮, C_i)
  r = V(𝒮, I_i)
  if r = ⊤:
    return I_i
  else:
    C_{i+1} = C_i ∪ diagnostics(r)
```

Onde **B** é o budget (complexidade: baixa=3, média=5, alta=10, crítica=15).

---

## 3. Validador V (Validator)

### Definição

O validador V é um processo determinístico composto por 4 componentes:

```
V = V_stat ∧ V_test ∧ V_contract ∧ V_arch
```

### V_stat: Validação Estática

Verificações estáticas de código:
- Compilação (Java, TypeScript)
- Linting (Checkstyle, ESLint)
- Conformidade com ADRs
- Javadoc completo (ADR-014)
- TSID para IDs (ADR-015)
- @SuperBuilder para entidades (ADR-020)

**Implementação**: `scripts/validator.py` com checks estáticos

### V_test: Validação de Testes

Verificações de testes:
- Testes unitários passam (JUnit 5)
- Cobertura de código ≥ 85% (ADR-012)
- Testes de integração passam (Testcontainers)
- Testes E2E passam (Playwright/Selenium)

**Implementação**: `mvn test`, `mvn verify jacoco:report`

### V_contract: Validação de Contrato

Verificações de contratos:
- Endpoints REST funcionam conforme OpenAPI
- DTOs de request/response validados
- Mensagens de erro RFC 9457 (Problem Details)
- Ports implementam interfaces corretamente

**Implementação**: `scripts/validate_contracts.py`

### V_arch: Validação Arquitetural

Verificações de arquitetura:
- Dependência inward (Ports and Adapters)
- Services não injetam Repository JPA diretamente
- View Managers não implementam UseCase
- Adapters implementam ports correspondentes

**Implementação**: `PortsAndAdaptersArchTest.java` (ArchUnit)

---

## 4. Governança

### Tiers de Rigor

| Tier | Artefato Humano | Invariante de Processo | Manutenção |
|------|-----------------|------------------------|------------|
| **Spec-first** | 𝒮 then I | 𝒮 antes de I; V(𝒮,I)=⊤ no integration | I evolui independentemente; bond 𝒮-I pode decair |
| **Spec-anchored** | 𝒮 and I | V(𝒮,I)=⊤ mantido continuamente | Divergência detectada imediatamente; co-evolução |
| **Spec-as-source** | 𝒮 only | Edição humana restrita a 𝒮; I regenerado | Manutenção = mudança na spec + regeneração |

### Status do ia-core

**Tier atual**: **Spec-anchored**
- AIUP em `docs/` + OpenSpec changes + validação contínua via `validate_change_readiness.py`
- Rastreabilidade by construction implementada em `update_change_task.py`
- Matrizes de rastreabilidade mantidas sincronizadas

**Path para Spec-as-source**:
- Definir critérios para módulos maduros (cobertura > 90%, estáveis há 6 meses)
- Regeneração automática de código a partir de specs AIUP
- Edição humana restrita a `docs/`, código gerado automaticamente

---

## 5. Propriedades do Loop

### Self-Correcting

A mesma spec que gera também valida. Falhas viram contexto corretivo:

```
C_{i+1} = C_i ∪ {diagnostics de V(𝒮, I_i)}
```

### Monotone in Validator

Fortalecer V aperta garantias sem tocar G:
- Adicionar novos checks estáticos
- Aumentar cobertura mínima
- Adicionar regras arquiteturais

### Safe Degradation

Budget exhaustion → human governance (não lower the bar):

```
if i == B and V(𝒮, I_i) = ⊥:
  escalate to governance layer
```

---

## 6. Mapeamento para Artefatos ia-core

| Componente SGRM | Artefato ia-core | Localização |
|-----------------|------------------|-------------|
| **F (Features)** | Use Cases | `docs/use_cases/UC-XXX-*.md` |
| **Q (Quality)** | Requisitos Não-Funcionais | `docs/business-rules/RN-NF-XXX.md` |
| **K (Constraints)** | Business Rules | `docs/business-rules/RN-BR-XXX.md` |
| **Σ (Signature)** | Frontmatter YAML | Em todos os artefatos AIUP |
| **G (Generator)** | Persona Codificador + Skills | `.agents/agents/codificador.md`, `.agents/skills/` |
| **V (Validator)** | Scripts de validação | `scripts/validator.py`, `PortsAndAdaptersArchTest.java` |
| **B (Budget)** | Complexidade da task | `closed_loop_tdd.py` (baixa=3, média=5, alta=10, crítica=15) |
| **C (Context)** | Diagnósticos + evidência | `state.json.change_tracking`, `update_change_task.py` |

---

## 7. Exemplo de Execução

### Task: Implementar UC-001 (Criar Usuário)

```
𝒮 = (F={criar usuário}, Q={performance < 200ms}, K={email único}, Σ={id: UC-001})
B = 5 (complexidade média)

Iteração 1:
  I_1 = G(𝒮, C_0)
  r = V(𝒮, I_1) = ⊥ (falha: sem testes)
  C_1 = C_0 ∪ {diagnostics: "adicionar testes unitários"}

Iteração 2:
  I_2 = G(𝒮, C_1)
  r = V(𝒮, I_2) = ⊥ (falha: cobertura 60% < 85%)
  C_2 = C_1 ∪ {diagnostics: "aumentar cobertura"}

Iteração 3:
  I_3 = G(𝒮, C_2)
  r = V(𝒮, I_3) = ⊤ (passou)
  return I_3
```

---

## 8. Referências

- Piskala et al. "Specification-Driven Development as the Foundation of AI-Native Enterprise Software Engineering" arXiv:2607.16680 (2026)
- `scripts/closed_loop_tdd.py` - Implementação do loop SGRM
- `scripts/update_change_task.py` - Rastreabilidade by construction
- `docs/literature-review-harness-improvement.md` - Revisão de literatura

---

*Documento formalizando o modelo SGRM para o ia-core-harness.*
