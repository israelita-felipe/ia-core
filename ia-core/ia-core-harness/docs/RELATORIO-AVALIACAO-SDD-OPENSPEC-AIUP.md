# Relatório de Avaliação: Fluxo OpenSpec + AIUP do ia-core

**Data:** 2026-12-07
**Avaliador:** Cascade (Arquiteto de Software e Engenheiro de IA)
**Escopo:** Repositório ia-core, harness ia-core-harness, integração OpenSpec + AIUP

---

## 1. DIAGNÓSTICO DO FLUXO ATUAL VS. REFERÊNCIAS EXTERNAS

### 1.1 Organização de Especificações e Deltas de Mudança

#### Estrutura Atual do ia-core

O projeto adota uma arquitetura híbrida que combina:

- **AIUP (AI Unified Process)** como fonte canônica de artefatos de domínio em `docs/`:
  - `docs/use_cases/` (88 UCs documentados)
  - `docs/business-rules/` (52 RNs documentadas)
  - `docs/test_cases/` (82 TCs documentados)
  - `docs/architecture/decisions/` (105 ADRs prospectivos + 12 retroativos)
  - `docs/architecture/stack.md` (stack técnica com 38 módulos mapeados)
  - `docs/open_questions.md` (10 questões em aberto)
  - `docs/ui/` e `docs/database/` (estruturas preparadas para specs de UI e banco)

- **OpenSpec** como controle de mudança de código em `openspec/`:
  - `openspec/changes/` (53 changes ativas + 42 arquivadas)
  - `openspec/specs/` (8 specs isoladas)
  - Cada change contém: `.openspec.yaml`, `proposal.md`, `design.md`, `spec.md`/`specs/`, `tasks.md`
  - Delta specs seguem o padrão OpenSpec (ADDED/MODIFIED/REMOVED requirements)

#### Comparação com GitHub Spec Kit

**GitHub Spec Kit** estrutura:
```
.specify/memory/constitution.md    # Princípios do projeto
specs/001-feature/
  ├── spec.md                       # O que e por que
  ├── plan.md                       # Como (design técnico)
  ├── tasks.md                      # Tarefas ordenadas
  └── checklists/                   # Quality gates
```

**ia-core vs Spec Kit:**

| Aspecto | GitHub Spec Kit | ia-core (OpenSpec + AIUP) | Alinhamento |
|---------|----------------|---------------------------|-------------|
| **Fonte de verdade** | `specs/` (feature-level) | `docs/` (AIUP) + `openspec/changes/` (delta) | ✅ Separação mais granular |
| **Constitution** | `.specify/memory/constitution.md` | ADRs em `docs/architecture/decisions/` + regras em `.agents/rules/` | ✅ ADRs mais estruturados |
| **Spec** | `spec.md` por feature | UC/RN/TC em `docs/` + `spec.md` delta em change | ✅ AIUP mais detalhado em domínio |
| **Plan** | `plan.md` por feature | `design.md` em change + `stack.md` global | ✅ Similar, mas stack global |
| **Tasks** | `tasks.md` por feature | `tasks.md` em change com rastreabilidade AIUP | ✅ Superior rastreabilidade |
| **Checklists** | `checklists/` customizáveis | `validate_change_readiness.py` + gates em regras | ✅ Automatizado via scripts |
| **Branching** | Git branches + feature dirs | Changes isoladas em `openspec/changes/` | ✅ Paralelismo similar |

**Conclusão:** O ia-core está **alinhado e mais avançado** que o Spec Kit em vários aspectos:
- Separação clara entre domínio (AIUP) e controle de mudança (OpenSpec)
- Rastreabilidade bidirecional mais explícita (code-spec-matrix, spec-impact-matrix)
- Automação de validação via scripts Python
- ADRs retroativos para capturar decisões implícitas do legado

#### Comparação com OpenSpec Padrão

**OpenSpec** estrutura canônica:
```
openspec/
├── specs/              # Fonte de verdade (source of truth)
└── changes/            # Propostas de modificação (deltas)
    └── add-dark-mode/
        ├── proposal.md
        ├── design.md
        ├── tasks.md
        └── specs/      # Delta specs
```

**ia-core vs OpenSpec Padrão:**

| Aspecto | OpenSpec Padrão | ia-core | Alinhamento |
|---------|----------------|---------|-------------|
| **Source of truth** | `openspec/specs/` | `docs/` (AIUP) | ⚠️ Divergência proposital |
| **Delta specs** | `changes/*/specs/*/spec.md` | `changes/*/spec.md` ou `specs/*/spec.md` | ✅ Compatível |
| **Arquivamento** | Move para `changes/archive/` | Move para `changes/archive/` | ✅ Idêntico |
| **Merge de deltas** | Archive merge em `specs/` | Archive NÃO merge em `docs/` | ⚠️ Separação mantida |

**Decisão Arquitetural (ADR-102):** O projeto **separa propositalmente** a fonte de verdade:
- `docs/` (AIUP) = artefatos de domínio (UC, RN, TC, ADRs, stack)
- `openspec/changes/` = controle de mudança de código (proposal, design, tasks, delta specs)
- OpenSpec changes **referenciam** artefatos AIUP sem duplicá-los

Isso é uma **melhoria** em relação ao OpenSpec padrão para projetos brownfield:
- Evita duplicação de especificações de domínio
- Permite que AIUP evolua independentemente de changes específicas
- Mantém `docs/` como fonte canônica para múltiplos consumers (documentação, treinamento, agentes)

### 1.2 Nível de Maturidade SDD Atual

Conforme a taxonomia de Birgitta Böckeler (Thoughtworks):

| Nível | Definição | Características | Status ia-core |
|-------|-----------|-----------------|----------------|
| **Spec-First** | Escrever spec antes, usar durante desenvolvimento, descartar depois | Spec é temporário, congelado no tempo, arquivado ou deletado | ❌ Não aplica |
| **Spec-Anchored** | Spec é mantido após desenvolvimento e evolui com a feature | Spec e código mantidos consistentes, desafio de sincronização | ✅ **Nível atual** |
| **Spec-as-Source** | Humanos editam apenas specs, código é regenerado | Spec é a única fonte de verdade, código nunca editado diretamente | ❌ Não aplica |

**Análise:**

O ia-core opera em **Spec-Anchored** com características avançadas:

1. **Specs são mantidas e atualizadas:**
   - UCs em `docs/use_cases/` têm status (Approved/Draft) e são atualizadas
   - RNs em `docs/business-rules/` evoluem com o domínio
   - TCs em `docs/test_cases/` são revisados e mantidos
   - ADRs prospectivos e retroativos documentam decisões arquiteturais

2. **Rastreabilidade bidirecional:**
   - `rastreabilidade/code-spec-matrix.md` (código → spec)
   - `rastreabilidade/spec-impact-matrix.md` (spec → código)
   - Cada UC/RN/TC tem rastreabilidade explícita

3. **Sincronização via gates:**
   - `validate_change_readiness.py` valida rastreabilidade antes de implementar
   - `update_change_task.py` sincroniza `status.json` com `tasks.md`
   - `archive_change.py` exige consentimento explícito

4. **Confiança explícita (Reversa):**
   - 🟢 CONFIRMED (extraído do código com arquivo+linha)
   - 🟡 INFERRED (deduzido de padrões)
   - 🔴 GAP (requer validação humana)
   - 230+ ocorrências de marcações de confiança em 102 arquivos

**Limitações atuais (gaps para Spec-as-Source):**
- Código ainda é editado diretamente por humanos e agentes
- Não há geração automática de código a partir de specs
- Sincronização manual entre specs e código (embora automatizada por gates)

**Conclusão:** O ia-core está **no nível Spec-Anchored avançado**, com infraestrutura sólida para eventual evolução para Spec-as-Source se desejado.

---

## 2. COBERTURA DO LEGADO E RASTREABILIDADE (Reversa Framework)

### 2.1 Lacunas de Documentação e Regras de Negócio Implícitas

#### Aplicação da Escala de Confiança do Reversa

O projeto **implementa corretamente** a escala de confiança do Reversa:

| Marca | Significado | Aplicação no ia-core | Exemplos |
|-------|-------------|---------------------|----------|
| 🟢 CONFIRMED | Extraído diretamente do código com evidência | 40+ UCs marcadas como CONFIRMED | UC-056, UC-057, UC-059, UC-060 (extraídas de código existente) |
| 🟡 INFERRED | Deduzido de padrões, pode estar incorreto | 2 UCs marcadas como INFERRED | UC-058 (gap identificado em `TokenRefreshManager`), UC-066 (baseado em requisitos) |
| 🔴 GAP | Não determinável, requer validação humana | 10 questões em `open_questions.md` | OQ-004 a OQ-010 (gaps de confiança, specs de UI, banco, ADRs retroativos) |

#### Lacunas Identificadas em `docs/open_questions.md`

| ID | Questão | Categoria | Prioridade |
|----|---------|----------|------------|
| OQ-001 | Integração múltiplos provedores LLM | Arquitetura | Alta |
| OQ-002 | Estado atual do fluxo de code review | Processo | Média |
| OQ-003 | Sincronização state.json com código | Processo | Alta |
| OQ-004 | Afirmacoes com confiança GAP | Rastreabilidade | Crítica |
| OQ-005 | Módulos legado sem specs extraídas | Legado | Alta |
| OQ-006 | Traceabilidade causal SPEC↔CODE↔TEST↔BUG | Rastreabilidade | Alta |
| OQ-007 | Telas Vaadin sem specs via Visor | UI | Média |
| OQ-008 | Artefatos de banco sem specs em docs/database/ | Banco | Média |
| OQ-009 | Estágio físico dos artefatos em docs/ | Rastreabilidade | Alta |
| OQ-010 | Decisões arquiteturais implícitas sem ADR retroativo | Arquitetura | Alta |

**Análise:** As lacunas estão **bem documentadas** e categorizadas, seguindo o princípio do Reversa de "honestidade sobre incerteza". A existência de `open_questions.md` é um sinal positivo de maturidade.

#### Regras de Negócio Implícitas no Código Legado

O projeto tem **12 ADRs retroativos** em `docs/architecture/decisions/retroativos/`:

- ADR-200: Padrão entidade base TSID
- ADR-201: Padrão Business Rule Chain
- ADR-202: Padrão Service Validator
- ADR-203: Padrão exceções domínio
- ADR-204: Padrão especificação dinâmica
- ADR-205: Padrão contexto execução
- ADR-206: Padrão eventos domínio
- ADR-207: Padrão annotations transação
- ADR-208: Padrão filtros dinâmicos
- ADR-209: Padrão tradutor i18n
- ADR-210: Padrão DTO mapper
- (mais 1 não listado no README)

**Gaps identificados:** O README indica que a tabela de status está vazia ("*(aguardando extracao)*"), sugerindo que o processo de extração de ADRs retroativos está **incompleto**.

### 2.2 Rastreabilidade Bidirecional Código ↔ Especificação

#### Matrizes de Rastreabilidade Implementadas

**1. code-spec-matrix.md** (79 linhas, 50+ entradas):

```
| Arquivo de Código | Spec ID | Nível de Confiança |
|------------------|---------|-------------------|
| ContextoImutavelAposPersistenciaRule.java | RN-CTX_001 | 🟢 CONFIRMED |
| BusinessRuleChain.java | RN-BR_002 | 🟢 CONFIRMED |
| BaseServiceEvent.java | RN-EV_001 | 🟢 CONFIRMED |
| BaseEntity.java | RN-ID_001 | 🟢 CONFIRMED |
| ... (50+ entradas) |
```

**2. spec-impact-matrix.md** (similar, sentido inverso)

**3. Rastreabilidade em artefatos individuais:**
- Cada UC tem seção "Rastreabilidade" com:
  - Fonte (OpenSpec change)
  - RNs vinculadas
  - TCs vinculados
  - Linked OpenSpec change
- Cada RN tem rastreabilidade para código
- Cada TC tem referência ao UC e RN

#### Avaliação da Rastreabilidade

| Critério Reversa | Status ia-core | Evidência |
|------------------|----------------|-----------|
| **Marcação de confiança em cada afirmação** | ✅ Parcial | Implementado em UCs, mas não em todos os artefatos |
| **Evidência de arquivo+linha para CONFIRMED** | ✅ Sim | Exemplos: UC-056 cita `LoginView.java:linha` |
| **Consolidação de GAPs em questions.md** | ✅ Sim | `docs/open_questions.md` com 10 questões |
| **Matriz code→spec** | ✅ Sim | `rastreabilidade/code-spec-matrix.md` |
| **Matriz spec→code** | ✅ Sim | `rastreabilidade/spec-impact-matrix.md` |
| **Traceabilidade causal SPEC↔CODE↔TEST↔BUG** | ⚠️ Planejado | OQ-006 solicita implementação |

**Gaps identificados:**
- Nem todos os artefatos têm marcação de confiança (confidence-report.md mostra 0 afirmacoes registradas)
- Traceabilidade causal para bugs (SPEC↔CODE↔TEST↔BUG) está planejada mas não implementada (OQ-006)
- Estágio físico dos artefatos (G-011) não está implementado em `state.json`

### 2.3 Índices de Confiança para Asserções Geradas por Agentes

#### Implementação Atual

O projeto tem **infraestrutura completa** para gestão de confiança:

1. **Skill `validate-confidence-levels`** (`.agents/skills/validate-confidence-levels/SKILL.md`)
2. **Agente `validador-confianca`** (`.agents/agents/validador-confianca.md`)
3. **Relatório de confiança** (`docs/coverage/confidence-report.md`)
4. **Consolidação em open_questions.md** via skill `open-questions`

#### Status do Confidence Report

```
## Distribuição Geral
| Nível | Quantidade |
|-------|------------|
| CONFIRMED | 0 |
| INFERRED | 0 |
| GAP | 0 |
| Total | 0
```

**Análise:** O relatório está vazio, indicando que:
- A infraestrutura existe mas não está sendo usada sistematicamente
- As marcações de confiança nos UCs (🟢/🟡/🔴) são manuais, não registradas no relatório central
- A skill `validador-confianca` precisa ser invocada para consolidar as marcações

**Recomendação:** Automatizar a geração do confidence report a partir das marcações manuais nos UCs/RNs/TCs.

---

## 3. AVALIAÇÃO DO LOOP DE EVOLUÇÃO E TESTES

### 3.1 Qualidade da Estrutura de Especificações de Novas Funcionalidades

#### Análise da Change Ativa: `2026-12-07-revisao-tradutor-ia-core`

**Proposal.md:**
- ✅ Seção "Why" clara (identificação de gaps de i18n)
- ✅ Seção "What Changes" detalhada (7 mudanças listadas)
- ✅ Seção "Capabilities" (novas capacidades)
- ✅ Seção "Impact" (módulos afetados)

**Spec.md:**
- ✅ Objetivo claro e mensurável
- ✅ 6 Requisitos Funcionais (RF-001 a RF-006) com IDs estáveis
- ✅ 5 Critérios de Aceite (incluindo métrica: cobertura ≥ 85%)
- ✅ Tabela de rastreabilidade com módulos
- ✅ Seção "Artefatos AIUP vinculados" (7 UCs, 5 RNs, 7 TCs)

**Tasks.md:**
- ✅ 9 tasks com IDs estáveis (T-001 a T-009)
- ✅ Cada task referencia UCs, RNs, TCs com caminhos canônicos
- ✅ Critério de conclusão claro
- ✅ Sincronização com `status.json`

**Design.md:**
- ✅ Abordagem técnica documentada
- ✅ Estratégia de implementação por camada

#### Comparação com Padrões da Indústria

| Elemento | GitHub Spec Kit | OpenSpec | ia-core | Conformidade |
|----------|----------------|----------|---------|--------------|
| Outcomes | ✅ | ❌ | ✅ (Critérios de Aceite) | ✅ |
| In-Scope/Out-of-Scope | ✅ | ❌ | ⚠️ (implícito em What Changes) | ⚠️ |
| Constraints | ✅ | ❌ | ✅ (ADRs, stack.md) | ✅ |
| "Done When" criteria | ✅ | ✅ | ✅ (Critérios de Aceite) | ✅ |
| Functional Requirements | ✅ | ✅ | ✅ (RF-XXX) | ✅ |
| Non-Functional Requirements | ✅ | ❌ | ⚠️ (implícito em ADRs) | ⚠️ |

**Gaps identificados:**
- Seção explícita "In-Scope/Out-of-Scope" ausente (embora implícita)
- Requisitos não-funcionais não estão explícitos no spec.md (estão em ADRs)

### 3.2 Adequação da Decomposição em Plano de Ação e Tarefas Atômicas

#### Estrutura de Tasks

A change `2026-12-07-revisao-tradutor-ia-core` tem 9 tasks:

| Task | Descrição | Dependências | Granularidade |
|------|----------|--------------|--------------|
| T-001 | Inventário de strings hardcoded | Nenhuma | ✅ Atômica |
| T-002 | Substituição service | Depende de T-001 | ✅ Atômica |
| T-003 | Substituição view | Depende de T-001 | ✅ Atômica |
| T-004 | Arquivos properties | Depende de T-002, T-003 | ✅ Atômica |
| T-005 | Multi-idioma | Depende de T-004 | ✅ Atômica |
| T-006 | Validação build | Depende de T-004 | ✅ Atômica |
| T-007 | Testes de tradução | Depende de T-006 | ✅ Atômica |
| T-008 | Revisão de código | Depende de T-001 a T-007 | ✅ Atômica |
| T-009 | Validação OpenSpec/AIUP | Depende de T-001 a T-008 | ✅ Atômica |

**Avaliação:**
- ✅ Tasks são atômicas e focadas
- ✅ Dependências explícitas (ordem lógica)
- ✅ Cada task tem rastreabilidade para UC/RN/TC
- ✅ Critério de conclusão claro

#### Sincronização com status.json

O `status.json` rastreia:
- Status de cada task (pending/in_progress/done)
- Timestamps (started_at, completed_at, updated_at)
- Evidência de conclusão
- Sincronização com checkbox em tasks.md (markdown_sync)

**Script de validação:** `validate_change_readiness.py` verifica:
- Formato válido de tasks (T-NNN)
- Presença de UC/RN/TC em cada task
- Caminhos canônicos válidos
- Aprovação dos artefatos AIUP
- Sincronização entre tasks.md e status.json

**Conclusão:** A decomposição e gestão de tarefas é **excelente** e superior à maioria das implementações SDD observadas.

### 3.3 Alinhamento da Estratégia de Testes com Especificações

#### Formato de Test Cases

Os TCs em `docs/test_cases/` seguem **estilo Gherkin**:

```markdown
**Dado** que o sistema ia-core está em execução
**E** o endpoint `/authenticate` está disponível
**Quando** o usuário acessa a página de login
**Então** o sistema valida localmente os campos
```

**Análise:**
- ✅ Uso consistente de Dado/Quando/Então (Gherkin)
- ✅ Pré-condições documentadas
- ✅ Passos detalhados
- ✅ Resultado esperado claro
- ✅ Rastreabilidade para UC e RN

#### Paridade Comportamental

Comparação entre UC-061 (Inventário de Strings) e TC-CDU061:

| Aspecto UC-061 | Aspecto TC-CDU061 | Paridade |
|----------------|-------------------|----------|
| Fluxo principal: 5 passos | TC-CDU061-001: 4 passos | ✅ Coberto |
| Fluxo alternativo AF-1 | (implícito no passo 2) | ⚠️ Parcial |
| Fluxo alternativo AF-2 | (implícito no passo 3) | ⚠️ Parcial |
| Fluxo de exceção EX-1 | (não coberto explicitamente) | ❌ Gap |
| Fluxo de exceção EX-2 | (não coberto explicitamente) | ❌ Gap |

**Gaps identificados:**
- Nem todos os fluxos alternativos e exceções têm TCs dedicados
- Alguns TCs cobrem múltiplos cenários implicitamente

#### Estratégia de Testes Executáveis

Conforme ADR-012 (Cobertura de Código):

| Tipo de Módulo | Cobertura Alvo | Status Atual |
|----------------|----------------|--------------|
| Model (DTOs simples) | 0-50% | 59% (ia-core-service-model) |
| Service (lógica negócio) | 90-95% | Não medido recentemente |
| REST (controllers) | 70-80% | Não medido recentemente |
| View (Vaadin) | 75-80% | Não medido recentemente |

**Ferramentas de teste:**
- JUnit 5, Mockito, AssertJ, Instancio
- Testcontainers para integração
- Vaadin Testbench para E2E
- JaCoCo para cobertura

**Conclusão:** A estratégia de testes está **bem definida** mas a medição recente de cobertura não está disponível nos artefatos analisados.

---

## 4. PLANO DE RECOMENDAÇÕES E MELHORIAS PRÁTICAS

### 4.1 Ajustes Necessários nas Regras Globais (AGENTS.md)

#### Recomendação 1: Adicionar Seção "SDD Maturity Level"

**Local:** `AGENTS.md` → Seção "Conventions" → Nova subseção

**Conteúdo sugerido:**
```markdown
### SDD Maturity Level

O ia-core opera no nível **Spec-Anchored** (conforme taxonomia Thoughtworks):
- Specs em `docs/` (AIUP) são mantidas e atualizadas com o código
- Rastreabilidade bidirecional entre specs e código é obrigatória
- Gates de validação (`validate_change_readiness.py`) sincronizam specs e implementação
- Confiança explícita (🟢/🟡/🔴) é aplicada a afirmações de specs

Evolução para Spec-as-Source não é planejada atualmente.
```

#### Recomendação 2: Documentar Separação AIUP ↔ OpenSpec

**Local:** `AGENTS.md` → Seção "AIUP, OpenSpec e metodologia de codificação"

**Conteúdo sugerido:**
```markdown
### Separação de Responsabilidades

- **AIUP (`docs/`)**: Fonte canônica de artefatos de domínio
  - UCs (casos de uso), RNs (regras de negócio), TCs (casos de teste)
  - ADRs (decisões arquiteturais), stack.md (stack técnica)
  - Evolução independente de changes específicas

- **OpenSpec (`openspec/changes/`)**: Controle de mudança de código
  - proposal.md, design.md, spec.md, tasks.md por change
  - Delta specs descrevem o que muda (não duplicam AIUP)
  - Referenciam artefatos AIUP por caminho canônico

Esta separação (ADR-102) evita duplicação e permite múltiplos consumers.
```

#### Recomendação 3: Adicionar Gate de Confiança

**Local:** `.agents/rules/coding-methodology-governance.md` → Gate 2 (AIUP)

**Conteúdo sugerido:**
```markdown
- **Confiança por Afirmação (G-001):** cada afirmação nas specs deve ser marcada
  individualmente com 🟢 CONFIRMED (arquivo+linha), 🟡 INFERRED ou 🔴 GAP.
  GAPs são registrados como questões em aberto em `docs/open_questions.md`.
  Gere `docs/coverage/confidence-report.md` como output da validação.
  **NOVO:** Execute `python3 scripts/generate_confidence_report.py` antes de
  implementar para consolidar marcações de confiança dos artefatos AIUP.
```

### 4.2 Melhorias nos Templates de Especificação e Fluxo de Deltas

#### Recomendação 4: Adicionar Seção "In-Scope/Out-of-Scope" ao Template de Proposal

**Local:** Template de `proposal.md` (skill `openspec-create-domain-artifacts`)

**Conteúdo sugerido:**
```markdown
## In-Scope

- [Funcionalidades incluídas nesta change]
- [Módulos afetados]
- [Tipos de mudança: novo, modificação, refatoração]

## Out-of-Scope

- [Funcionalidades explicitamente excluídas]
- [Módulos não afetados]
- [Mudanças deixadas para changes futuras]
```

#### Recomendação 5: Adicionar Seção "Non-Functional Requirements" ao Template de Spec

**Local:** Template de `spec.md` (skill `openspec-create-domain-artifacts`)

**Conteúdo sugerido:**
```markdown
## Requisitos Não-Funcionais

- **Performance:** [métricas específicas]
- **Segurança:** [requisitos de segurança aplicáveis]
- **Disponibilidade:** [SLA se aplicável]
- **Manutenibilidade:** [ADRs aplicáveis]
- **Escalabilidade:** [requisitos de escala]
```

#### Recomendação 6: Implementar Estágio Físico em state.json

**Local:** `status.json` → seção `changes` → cada change

**Conteúdo sugerido:**
```json
{
  "changes": {
    "2026-12-07-revisao-tradutor-ia-core": {
      "tasks": { ... },
      "archive_approval": { ... },
      "estagio_fisico": {
        "docs/use_cases/UC-061-inventario-strings.md": {
          "existe": true,
          "modificado_em": "2026-12-07T10:00:00Z",
          "tamanho_bytes": 2455,
          "status": "Approved"
        },
        "docs/business-rules/RN-I18N-001-strings-traduzidas.md": {
          "existe": true,
          "modificado_em": "2026-12-07T10:05:00Z",
          "tamanho_bytes": 1234,
          "status": "Approved"
        }
        // ... todos os artefatos referenciados
      }
    }
  }
}
```

**Script necessário:** `scripts/update_physical_stage.py` para escanear `docs/` e atualizar `state.json`.

### 4.3 Passos Concretos para Automatizar Captura Contínua do Legado

#### Recomendação 7: Completar Extração de ADRs Retroativos

**Ação:**
1. Executar skill `reverse-engineer` em módulos sem specs:
   - `ia-core-communication-*`
   - `ia-core-flyway-*`
   - `ia-core-quartz-*`
   - `ia-core-report`
   - `ia-core-resilience4j`
2. Para cada padrão identificado, criar ADR retroativo em `docs/architecture/decisions/retroativos/`
3. Atualizar tabela de status no README
4. Registrar em matrizes de rastreabilidade

**Prioridade:** Alta (OQ-010)

#### Recomendação 8: Implementar Extração de Specs de UI via Visor

**Ação:**
1. Identificar views Vaadin sem specs em `docs/ui/`
2. Usar skill `reverse-engineer` ou ferramenta `/visordocs` para extrair specs
3. Gerar arquivos `docs/ui/<UC-ID>-<nome-view>.md`
4. Vincular ao UC correspondente

**Prioridade:** Média (OQ-007)

#### Recomendação 9: Implementar Extração de Specs de Banco de Dados

**Ação:**
1. Executar skill `reverse-engineer` para gerar entity model e ERD
2. Extrair DDL de migrations Flyway
3. Documentar triggers, procedures (se existirem)
4. Gerar arquivos `docs/database/<entidade>.md`

**Prioridade:** Média (OQ-008)

#### Recomendação 10: Implementar Traceabilidade Causal para Bugs

**Ação:**
1. Criar estrutura `rastreabilidade/bugs-traceability.md`
2. Para cada bug reportado, registrar:
   - Spec relacionada (UC/RN)
   - Código afetado (arquivo+linha)
   - Test que falhou
   - Fix implementado
3. Criar skill `bug-traceability` para automatizar

**Prioridade:** Alta (OQ-006)

#### Recomendação 11: Automatizar Geração de Confidence Report

**Ação:**
1. Criar script `scripts/generate_confidence_report.py` que:
   - Escaneia todos os UCs, RNs, TCs em `docs/`
   - Extrai marcações 🟢/🟡/🔴
   - Consolida em `docs/coverage/confidence-report.md`
   - Atualiza `docs/open_questions.md` com novos GAPs
2. Integrar ao preflight de implementação (antes de `validate_change_readiness.py`)

**Prioridade:** Alta (OQ-004)

### 4.4 Melhorias na Estratégia de Testes E2E e Agentes Visuais

#### Recomendação 12: Avaliar Adoção de Midscene.js ou Playwright com NLP

**Contexto:** O projeto usa Vaadin Testbench (Selenium-based) para E2E.

**Ação:**
1. Avaliar Midscene.js (agentes visuais guiados por linguagem natural)
2. Comparar com Playwright + visão computacional
3. Considerar migração se:
   - Testes atuais são frágeis (seletores CSS instáveis)
   - Manutenção de testes E2E é custosa
   - Há demanda para testes mais declarativos

**Prioridade:** Baixa (investigação)

#### Recomendação 13: Melhorar Cobertura de Fluxos Alternativos em TCs

**Ação:**
1. Revisar todos os UCs e identificar fluxos alternativos/exceções sem TC dedicado
2. Criar TCs adicionais seguindo padrão Gherkin
3. Vincular ao UC principal

**Prioridade:** Média

### 4.5 Resumo Priorizado de Ações

| Prioridade | Ação | Impacto | Esforço |
|------------|------|---------|---------|
| **Crítica** | Recomendação 11: Automatizar confidence report | Alta | Médio |
| **Alta** | Recomendação 7: Completar ADRs retroativos | Alta | Alto |
| **Alta** | Recomendação 10: Traceabilidade causal bugs | Alta | Médio |
| **Alta** | Recomendação 6: Implementar estágio físico | Alta | Médio |
| **Média** | Recomendação 8: Specs de UI via Visor | Média | Médio |
| **Média** | Recomendação 9: Specs de banco de dados | Média | Médio |
| **Média** | Recomendação 13: Melhorar cobertura TCs | Média | Médio |
| **Baixa** | Recomendação 1-3: Documentação AGENTS.md | Baixa | Baixo |
| **Baixa** | Recomendação 4-5: Templates de spec | Baixa | Baixo |
| **Baixa** | Recomendação 12: Avaliar Midscene.js/Playwright | Baixa | Alto |

---

## 5. CONCLUSÃO

### 5.1 Avaliação Global

O fluxo OpenSpec + AIUP do ia-core é **maduro e bem estruturado**, com várias práticas que excedem as referências da indústria:

**Pontos Fortes:**
- ✅ Separação clara entre domínio (AIUP) e controle de mudança (OpenSpec)
- ✅ Rastreabilidade bidirecional implementada (matrizes code-spec e spec-code)
- ✅ Confiança explícita aplicada (escala Reversa 🟢/🟡/🔴)
- ✅ Gates automatizados de validação (scripts Python)
- ✅ ADRs retroativos para capturar decisões implícitas
- ✅ Tasks atômicas com rastreabilidade UC/RN/TC
- ✅ Sincronização state.json ↔ tasks.md
- ✅ Test cases em estilo Gherkin bem estruturados

**Pontos a Melhorar:**
- ⚠️ Confidence report vazio (infraestrutura existe mas não usada)
- ⚠️ ADRs retroativos incompletos (README vazio)
- ⚠️ Specs de UI e banco de dados não extraídas
- ⚠️ Traceabilidade causal para bugs não implementada
- ⚠️ Estágio físico dos artefatos não rastreado
- ⚠️ Seções In-Scope/Out-of-Scope e NFR ausentes dos templates

### 5.2 Nível de Maturidade SDD

**Classificação:** Spec-Anchored Avançado

O projeto está no nível Spec-Anchored com características que o aproximam de Spec-as-Source:
- Specs são mantidas e atualizadas
- Rastreabilidade bidirecional forte
- Gates automatizados de validação
- Confiança explícita em afirmações

**Evolução para Spec-as-Source:** Não é recomendada no momento, pois exigiria:
- Geração automática de código a partir de specs
- Abandono de edição direta de código
- Investimento significativo em ferramentas

O nível atual é **apropriado para um projeto brownfield** com código legado extenso.

### 5.3 Alinhamento com Referências Externas

| Referência | Alinhamento | Observações |
|------------|-------------|-------------|
| GitHub Spec Kit | ✅ Superior | Separação AIUP/OpenSpec mais granular |
| OpenSpec | ✅ Compatível | Separação proposital de fonte de verdade |
| Reversa (arXiv:2605.18684) | ✅ Implementado | Escala de confiança, matrizes, GAPs |
| SDD Maturity (Thoughtworks) | ✅ Spec-Anchored | Nível apropriado para brownfield |
| Testes E2E (Midscene.js/Playwright) | ⚠️ Avaliar | Vaadin Testbench atual é adequado |

### 5.4 Próximos Passos Imediatos

1. **Implementar script de confidence report** (Recomendação 11)
2. **Completar extração de ADRs retroativos** (Recomendação 7)
3. **Implementar estágio físico em state.json** (Recomendação 6)
4. **Documentar separação AIUP/OpenSpec em AGENTS.md** (Recomendação 2)

Essas ações de alto impacto/baixo esforço consolidarão a infraestratura existente e resolverão os gaps mais críticos identificados.

---

**Fim do Relatório**
