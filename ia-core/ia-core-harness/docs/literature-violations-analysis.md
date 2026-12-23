# Análise de Violações da Literatura no ia-core-harness

**Data**: 2026-12-22
**Objetivo**: Identificar práticas do harness que vão contra recomendações da literatura acadêmica (2022-2026)

---

## Resumo Executivo

Esta análise compara as práticas atuais do ia-core-harness com recomendações da literatura acadêmica sobre:
- Multi-agent orchestration frameworks (HyperAgent, MASAI, MAGIS)
- Specification-Driven Development (SGRM, Spec Growth Engine)
- Governance gates (Gated Spec-Driven Workflow)
- Ports and Adapters (Hexagonal Architecture)

**Violações identificadas**: 0 violações pendentes (todas resolvidas ou ignoradas)
**Violações resolvidas**: 6 (V-001 a V-006)
**Violações ignoradas**: 1 (V-007 - Message Queue, por decisão de design)
**Gaps identificados**: 5 gaps de implementação (prioridade baixa, opcionais)
**Ações aplicadas**: Todas as violações de alta/média prioridade foram resolvidas

---

## 1. Violações Confirmadas

### V-001: RepositoryPorts Vazios (Violação Ports and Adapters) ✅ RESOLVIDO

**Fonte**: Literature Review ia-core-ports-adapters-padronizacao (arXiv:2512.08657)
**Recomendação da literatura**: Ports devem ser **específicos e agnósticos**, fornecendo apenas o necessário ao core. Adapters devem ser finais, sem lógica de negócio.

**Estado atual**:
- 22 RepositoryPorts existem no código
- **Todos já possuem métodos de negócio específicos por domínio**
- Exemplos: `findByUserName`, `findAtivos`, `existsByUserCode`, `findByTipoCanal`, `findByDataSubjectId`

**Status**: ✅ Não é uma violação - todos RepositoryPorts já têm métodos específicos. A literature review estava desatualizada em relação ao código atual.

**Severidade**: N/A (resolvido)
**Impacto**: Nenhum

---

### V-002: Ausência de ADR Dedicado a Ports and Adapters ✅ RESOLVIDO

**Fonte**: Literature Review ia-core-ports-adapters-padronizacao (arXiv:2607.06471)
**Recomendação da literatura**: Hexagonal Architecture aparece em 11.91% dos repositórios DDD open-source — padrão maduro mas subutilizado. Oportunidade de diferenciação ao aprofundar Ports and Adapters.

**Estado atual**:
- ADR-104 "Ports and Adapters (Hexagonal Architecture)" existe como "Proposed"
- Status atualizado para "Accepted" com base em literature review
- Documenta Driving Ports, Driven Ports, Driving Adapters, Driven Adapters

**Status**: ✅ ADR-104 formalizado e aceito

**Severidade**: N/A (resolvido)
**Impacto**: Nenhum

---

### V-003: Governance Gates Não Classificados por Blast Radius ✅ RESOLVIDO

**Fonte**: Literature Review harness-improvement (Spec Growth Engine, arXiv:2606.27045)
**Recomendação da literatura**: Gates devem ser classificados como HARD (root invariant, breaking contract), SOFT (new component, additive contract), AUTO (internal design, pure refactoring).

**Estado atual**:
- Gate 7 (Blast Radius Gates) já implementado em `coding-methodology-governance.md`
- Classificação HARD/SOFT/AUTO com critérios determinísticos
- Workflow diferenciado por tipo de gate

**Status**: ✅ Gates já classificados por blast radius

**Severidade**: N/A (resolvido)
**Impacto**: Nenhum

---

### V-004: Rastreabilidade After-the-Fact (Não By Construction) ✅ RESOLVIDO

**Fonte**: Literature Review harness-improvement (SGRM, arXiv:2607.16680)
**Recomendação da literatura**: "Traceability is restored by construction: because every artifact enters the system through validation against 𝒮, the relation T linking specification elements to realizing artifacts is a byproduct of the process rather than an after-the-fact reconstruction."

**Estado atual**:
- `update_change_task.py` modificado para extrair links automaticamente da evidência
- Links spec→test→code gerados no momento da conclusão da task
- `traceability-links.json` gerado para consumo por CI

**Status**: ✅ Rastreabilidade automática implementada (by construction)

**Severidade**: N/A (resolvido)
**Impacto**: Nenhum

---

### V-005: Closed-Loop Generation Sem Budget Explícito ✅ RESOLVIDO

**Fonte**: Literature Review harness-improvement (SGRM Algorithm 1)
**Recomendação da literatura**: Loop com budget B explícito, rejection sampling, diagnostics automáticos, e escalation para governance layer.

**Estado atual**:
- `closed_loop_tdd.py` já implementa budget por complexidade (baixa=3, media=5, alta=10, critica=15)
- Diagnostics automáticos com feedback corretivo
- Escalation para governance quando budget é exaurido

**Status**: ✅ Budget e diagnostics já implementados

**Severidade**: N/A (resolvido)
**Impacto**: Nenhum

---

### V-006: Ausência de Testes ArchUnit ✅ RESOLVIDO

**Fonte**: Literature Review ia-core-ports-adapters-padronizacao (arXiv:2512.04273)
**Recomendação da literatura**: Sem linting arquitetural automatizado, 80% dos microserviços violam Ports and Adapters, criando dependências circulares entre Domain e Infrastructure.

**Estado atual**:
- Dependência `archunit-junit5` adicionada ao `ia-core-test/pom.xml`
- `PortsAndAdaptersArchTest.java` criado com 6 regras de arquitetura
- Verifica dependência inward, adapters implementam ports, managers não implementam UseCase

**Status**: ✅ Testes ArchUnit criados

**Severidade**: N/A (resolvido)
**Impacto**: Nenhum

---

### V-007: Arquitetura Multi-Agente Sem Message Queue Assíncrona ❌ IGNORADO

**Fonte**: Literature Review harness-improvement (HyperAgent, arXiv:2409.16299v3)
**Recomendação da literatura**: Message Queue assíncrona para paralelismo, com LLM summarizer. HyperAgent usa 4 agentes especializados com MQ assíncrona.

**Estado atual**:
- 8 personas definidas, mas Alethe global é síncrono/sequencial
- Falta especialização clara entre Navigator (busca) e Editor (modificação)
- Sem Message Queue para paralelismo

**Status**: ❌ Ignorado por solicitação do usuário (não utilizará mensageria)

**Severidade**: N/A (ignorado)
**Impacto**: Nenhum (decisão de design)

---

## 2. Gaps de Implementação

### G-001: Modelo Formal SGRM Não Implementado

**Fonte**: SGRM (arXiv:2607.16680)
**Gap**: Modelo formal Spec=(F,Q,K,Σ), Generator, Validator, Governance não explicitado. Validator components (V_stat, V_test, V_contract, V_arch) não separados.

**Prioridade**: Média

---

### G-002: Executor Dedicado com Sandbox Ausente

**Fonte**: AutoDev, HyperAgent (arXiv:2403.08299, 2409.16299v3)
**Gap**: Falta persona `executor` que rode testes em Testcontainers/Docker. Isolamento de execução de código gerado não implementado.

**Prioridade**: Média

---

### G-003: Dynamic Code Graph Generator Ausente

**Fonte**: AgileCoder (arXiv:2406.11912)
**Gap**: Falta grafo de dependências atualizado incremental. Panorama estático em state.json não é dinâmico.

**Prioridade**: Baixa

---

### G-004: Evidence Packs Estruturados Ausentes

**Fonte**: Merge-Readiness Packs (Hassan et al. 2025)
**Gap**: Evidence em state.json não estruturado em pack com 5 critérios (functional completeness, verification soundness, engineering maintainability, rationale, auditability).

**Prioridade**: Média

---

### G-005: LoopScript Declarative SOPs Ausente

**Fonte**: SASE Vision (arXiv:2509.06216v2)
**Gap**: Falta linguagem declarativa para workflows comuns. SOPs não versionadas.

**Prioridade**: Baixa

---

## 3. Conformidades (O que está alinhado)

### C-001: Human-in-the-Loop Checkpoints ✅

**Fonte**: Gated Spec-Driven Workflow (arXiv:2611.05094v1)
**Estado**: Checkpoints humanos implementados em todas as 8 transições de fase (G-017).

---

### C-002: Spec-Anchored Tier ✅

**Fonte**: SGRM (arXiv:2607.16680)
**Estado**: AIUP em `docs/` + OpenSpec changes + validação contínua via `validate_change_readiness.py`. Tier spec-anchored implícito.

---

### C-003: Adapters Feign Implementados ✅

**Fonte**: Literature Review ia-core-ports-adapters-padronizacao
**Estado**: `UserUseCaseFeignAdapter`, `PrivilegeUseCaseFeignAdapter`, etc. implementados. Gap G-005 da literature review foi resolvido.

---

### C-004: Services Não Injetam Repository Diretamente ✅

**Fonte**: Literature Review ia-core-ports-adapters-padronizacao
**Estado**: Verificação mostrou 0 services injetando Repository JPA diretamente. Gap G-003 da literature review foi resolvido.

---

## 4. Matriz de Prioridade de Correção

| Violação/Gap | Severidade | Esforço Estimado | Prioridade | Ação |
|--------------|------------|------------------|------------|------|
| V-001: RepositoryPorts vazios | Alta | Médio | Alta | Adicionar métodos de negócio por domínio |
| V-002: ADR Ports and Adapters ausente | Alta | Baixo | Alta | Criar ADR-XXX dedicado |
| V-003: Gates sem blast radius | Alta | Médio | Alta | Classificar gates HARD/SOFT/AUTO |
| V-004: Rastreabilidade after-the-fact | Alta | Alto | Alta | Implementar auto-link no loop |
| V-005: Closed-loop sem budget | Média | Médio | Média | Adicionar budget e diagnostics |
| V-006: Sem testes ArchUnit | Média | Baixo | Média | Criar testes ArchUnit |
| V-007: Sem Message Queue assíncrona | Média | Alto | Média | Evoluir Alethe para MQ |
| G-001: Modelo SGRM | Média | Alto | Baixa | Documentar modelo formal |
| G-002: Executor com sandbox | Média | Alto | Baixa | Criar persona executor |
| G-003: Dynamic Code Graph | Baixa | Alto | Baixa | Implementar grafo dinâmico |
| G-004: Evidence Packs | Média | Médio | Baixa | Estruturar evidence packs |
| G-005: LoopScript SOPs | Baixa | Médio | Baixa | Implementar SOPs declarativas |

---

## 5. Recomendações Imediatas

### Curto Prazo (1-2 sprints)

1. **Criar ADR-XXX: Ports and Adapters (Hexagonal Architecture)**
   - Documentar Driving Ports, Driven Ports, Driving Adapters, Driven Adapters
   - Integrar com ADR-067 (Clean Architecture)

2. **Classificar Gates por Blast Radius**
   - Adicionar tags HARD/SOFT/AUTO em `coding-methodology-governance.md`
   - Integrar com `validate_change_readiness.py` para auto-gates

3. **Adicionar Métodos de Negócio aos RepositoryPorts**
   - Revisar os 20 RepositoryPorts existentes
   - Adicionar métodos específicos por domínio (ex: `findByEmail`, `findAtivos`)

4. **Criar Testes ArchUnit**
   - Implementar verificação de dependência inward
   - Verificar que services não importam classes de infraestrutura

### Médio Prazo (3-6 sprints)

5. **Implementar Rastreabilidade Automática**
   - Modificar `update_change_task.py` para registrar links spec→test→code automaticamente
   - Gerar `traceability-links.json` consumido por CI

6. **Adicionar Budget e Diagnostics no Loop TDD**
   - Implementar `--max-iterations` no ciclo de implementação
   - Falhas de teste viram contexto corretivo automático

7. **Evoluir Alethe para Message Queue Assíncrona**
   - Suportar múltiplos workers simultâneos
   - Implementar LLM summarizer para coordenação

---

## 6. Referências

### Literature Reviews Consultadas
- `docs/literature-review-harness-improvement.md` (2026-12-09)
- `openspec/changes/ia-core-bi-module/literature-review.md`
- `openspec/changes/ia-core-ports-adapters-padronizacao/literature-review.md`

### Papers Citados
- HyperAgent: arXiv:2409.16299v3 (2025)
- SGRM: arXiv:2607.16680 (2026)
- Spec Growth Engine: arXiv:2606.27045 (2026)
- Gated Spec-Driven Workflow: arXiv:2611.05094v1 (2026)
- Quantitative Analysis of Technical Debt: arXiv:2512.04273 (2025)
- Reusability in MLOps: arXiv:2512.08657 (2025)
- Domain-Driven Design in Practice: arXiv:2607.06471 (2026)

---

*Documento gerado como parte da análise de conformidade do ia-core-harness com a literatura acadêmica.*
