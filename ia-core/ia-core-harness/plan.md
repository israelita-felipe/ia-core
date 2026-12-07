# Plano de Exploração e Extração — ia-core

> **Plano editável** — Preencha e ajuste conforme a extração progride.
> Este documento vive na raiz do projeto e é referenciado no `state.json` e `config.toml`.
> Change: `adaptacao-conceitos-engenharia-harware`
> CDU: `CDU001-ExtracaoConceitosEngenharia`

---

## 1. Objetivos da Extração

| ID | Objetivo | Descrição | Critério de Sucesso | Prioridade |
|----|----------|-----------|---------------------|------------|
| EXT-001 | Mapear estrutura superficial | Pastas, linguagens, frameworks, dependências, pontos de entrada | Documento `docs/architecture/stack.md` atualizado | Alta |
| EXT-002 | Analisar módulos core | Algoritmos, fluxos de controle, estruturas de dados por módulo | Matrizes populadas com ≥ 80% módulos | Alta |
| EXT-003 | Extrair regras de negócio implícitas | Validações, constraints, invariantes não documentadas | RN extraídos com nível de confiança | Alta |
| EXT-004 | Identificar decisões arquiteturais retroativas | Padrões de projeto, escolhas tecnológicas, convenções | ADRs retroativos em `docs/architecture/decisions/retroativos/` | Alta |
| EXT-005 | Gerar CDU/TC AIUP | Converter extrações em casos de uso e testes | `docs/use_cases/`, `docs/test_cases/` populados | Média |
| EXT-006 | Gerar spec/design/tasks OpenSpec | Artefatos de mudança para implementação | `openspec/changes/adaptacao-conceitos-engenharia-harware/` completo | Média |
| EXT-007 | Validar rastreabilidade bidirecional | 100% specs em ambas matrizes | `validate-rastreabilidade.py` passa | Alta |

---

## 2. Escopo da Análise

### 2.1 Módulos Prioritários (Fase 1)

| Módulo | Caminho | Foco da Extração | Status |
|--------|---------|------------------|--------|
| ia-core-harness | `/home/israel/git/ia-core-apps/ia-core/ia-core-harness` | Orquestração, skills, Alethe, OpenSpec, health checks | 🔄 Planejado |
| ia-core-llm-service | `../ia-core-llm-service` | Agentes LLM, tools, providers, configuração | ⏳ Pendente |
| ia-core-test | `../ia-core-test` | Fixtures, base classes, Testcontainers, Cucumber | ⏳ Pendente |
| ia-core-model | `../ia-core-model` | Entities, enums, interfaces, TSID, SuperBuilder | ⏳ Pendente |
| ia-core-service | `../ia-core-service` | Business rules, validators, service config, events | ⏳ Pendente |

### 2.2 Módulos Secundários (Fase 2+)

| Módulo | Caminho | Foco da Extração | Status |
|--------|---------|------------------|--------|
| ia-core-rest | `../ia-core-rest` | Controllers, filters, exception handlers, OpenAPI | ⏳ Pendente |
| ia-core-view | `../ia-core-view` | Vaadin MVVM, PageView, FormView, ListView | ⏳ Pendente |
| ia-core-grammar | `../ia-core-grammar` | ANTLR, parsers, visitors | ⏳ Pendente |
| ia-core-nlp | `../ia-core-nlp` | Sentiment analysis, event extraction | ⏳ Pendente |

### 2.3 Fora de Escopo Inicial

- Módulos de exemplo/demo
- Scripts de CI/CD (GitHub Actions, etc.)
- Documentação já existente em `docs/` (exceto gaps)
- Testes (serão analisados para extrair TC, não para extrair lógica)

---

## 3. Cronograma Estimado

| Fase | Atividades | Duração Estimada | Início | Fim | Status |
|------|------------|------------------|--------|-----|--------|
| **Descricao** | Criar state.json, config.toml, plan.md, vision.md, matrizes, retroativos/ | 1 sessão | 2026-12-05 | 2026-12-05 | ✅ Concluído |
| **Extracao Conhecimento** | Explorador mapeia estrutura → Extrator analisa módulos prioritários | 3-5 sessões | 2026-12-06 | 2026-12-12 | ⏳ Pendente |
| **Validacao Confianca** | Validador revisa cada afirmação, classifica 🟢🟡🔴 | 2-3 sessões | 2026-12-13 | 2026-12-15 | ⏳ Pendente |
| **Especificar AUP** | Analista cria CDU/TC em docs/use_cases/, docs/test_cases/ | 2-3 sessões | 2026-12-16 | 2026-12-18 | ⏳ Pendente |
| **Gerar OpenSpec** | Gerador cria spec.md, design.md, tasks.md em openspec/changes/ | 1-2 sessões | 2026-12-19 | 2026-12-20 | ⏳ Pendente |
| **Implementar** | Codificador implementa tasks via Alethe (fases 3.x) | Múltiplas sprints | 2026-12-21 | TBD | ⏳ Pendente |
| **Code Review** | CodeReview valida rastreabilidade e confiança | Por PR | Contínuo | Contínuo | ⏳ Pendente |
| **Sincronizar Rastreabilidade** | Sincronizador atualiza matrizes, migra CDU/RN/TC para AIUP | Pós-aprovação | Contínuo | Contínuo | ⏳ Pendente |
| **Aprovado** | Health check final, change pronta para arquivamento | 1 sessão | TBD | TBD | ⏳ Pendente |

---

## 4. Riscos e Mitigações

| ID | Risco | Probabilidade | Impacto | Mitigação | Responsável |
|----|-------|---------------|---------|-----------|-------------|
| RIS-001 | Código muito complexo para extrair regras automáticas | Alta | Alto | Foco em padrões claros; gaps marcados para validação humana | Extrator |
| RIS-002 | Muitos GAPs (🔴) bloqueando aprovação | Média | Alto | Priorizar módulos com código auto-documentado; timebox para validação humana | Validador |
| RIS-003 | Inconsistência entre matrizes spec↔código | Média | Médio | `validate-rastreabilidade.py` rodado a cada fase; correção imediata | Sincronizador |
| RIS-004 | Modificação acidental de arquivo do projeto alvo | Baixa | Crítico | Verificação de paths em `config.toml`; testes automatizados | Orquestrador |
| RIS-005 | Perda de estado entre sessões | Baixa | Alto | `state.json` persistido a cada mudança de fase (RN-ENG-005) | Orquestrador |
| RIS-006 | ADRs retroativos conflitam com ADRs prospectivos existentes | Média | Médio | Arquiteto valida cruzadamente; documenta relação | Arquiteto |

---

## 5. Entregáveis por Fase

### Fase: descricao ✅
- [x] `state.json` na raiz com fase `descricao`
- [x] `config.toml` na raiz
- [x] `plan.md` na raiz (este arquivo)
- [x] `docs/vision.md` template AIUP
- [x] `rastreabilidade/spec-impact-matrix.md`
- [x] `rastreabilidade/code-spec-matrix.md`
- [x] `docs/architecture/decisions/retroativos/README.md`
- [x] `scripts/validate-rastreabilidade.py` (Task 1.6)
- [x] `scripts/harness-health.sh` atualizado (Task 1.7)

### Fase: extracao_conhecimento 🔄
- [ ] Estrutura superficial mapeada (`docs/architecture/stack.md` atualizado)
- [ ] Módulos prioritários analisados
- [ ] Regras de negócio extraídas (com nível de confiança)
- [ ] Decisões arquiteturais candidatas identificadas
- [ ] `state.json` atualizado com `modulos_analisados`, `regras_extraidas`, `decisoes_arquiteturais`

### Fase: validacao_confianca ⏳
- [ ] Cada afirmação classificada (🟢🟡🔴)
- [ ] GAPs documentados para validação humana
- [ ] `state.json` atualizado com fase `validacao_confianca`

### Fase: especificar_aup ⏳
- [ ] CDU criados em `docs/use_cases/`
- [ ] TC criados em `docs/test_cases/`
- [ ] Rastreabilidade registrada nas matrizes
- [ ] `state.json` atualizado com fase `especificar_aup`

### Fase: gerar_openspec ⏳
- [ ] `openspec/changes/adaptacao-conceitos-engenharia-harware/spec.md`
- [ ] `openspec/changes/adaptacao-conceitos-engenharia-harware/design.md`
- [ ] `openspec/changes/adaptacao-conceitos-engenharia-harware/tasks.md` (fases 2.x, 3.x)
- [ ] `state.json` atualizado com fase `gerar_openspec`

### Fase: implementar ⏳
- [ ] Tasks 2.x implementadas (personas, skills)
- [ ] Tasks 3.x implementadas (adaptações code-implementer, code-review, arquiteto, install-harness.sh)
- [ ] Testes criados para cada TC
- [ ] `state.json` atualizado com fase `implementar`

### Fase: code_review ⏳
- [ ] CodeReview aprova ou rejeita com feedback
- [ ] `state.json` atualizado com `aprovacao_code_review`

### Fase: sincronizar_rastreabilidade ⏳
- [ ] Matrizes `spec-impact-matrix.md` e `code-spec-matrix.md` atualizadas
- [ ] CDU/RN/TC migrados para AIUP (`docs/use_cases/`, `docs/test_cases/`, `openspec/specs/`)
- [ ] Pastas `cdu/`, `rn/`, `test-cases/` removidas do OpenSpec change
- [ ] `state.json` atualizado com fase `sincronizar_rastreabilidade`

### Fase: aprovado ⏳
- [ ] `bash scripts/harness-health.sh` retorna `HARNESS SAUDAVEL`
- [ ] `state.json` atualizado com fase `aprovado`
- [ ] Change pronta para arquivamento via `openspec-archive-change`

---

## 6. Checkpoints de Retomada

Conforme `state.json` → `checkpoints`:

| Checkpoint | Fase | Timestamp | Descrição |
|------------|------|-----------|-----------|
| CP-001 | descricao | 2026-12-05T17:59:30Z | Iniciando change - criacao de state.json |
| CP-002 | descricao | TBD | Todos arquivos base criados (Tasks 1.1-1.7) |
| CP-003 | extracao_conhecimento | TBD | Mapeamento superficial concluído |
| CP-004 | extracao_conhecimento | TBD | Módulos prioritários analisados |
| CP-005 | validacao_confianca | TBD | Classificação de confiança concluída |
| CP-006 | especificar_aup | TBD | CDU/TC AIUP criados |
| CP-007 | gerar_openspec | TBD | Artefatos OpenSpec gerados |
| CP-008 | implementar | TBD | Tasks 2.x implementadas |
| CP-009 | implementar | TBD | Tasks 3.x implementadas |
| CP-010 | code_review | TBD | CodeReview aprovado |
| CP-011 | sincronizar_rastreabilidade | TBD | Matrizes sincronizadas, migração AIUP feita |
| CP-012 | aprovado | TBD | Health check passando, change aprovada |

---

## 7. Métricas de Progresso

| Métrica | Atual | Meta | Fonte |
|---------|-------|------|-------|
| Módulos analisados | 0/9 | 9/9 | `state.json` → `extracao.modulos_analisados` |
| Regras extraídas | 0 | >50 | `state.json` → `extracao.regras_extraidas` |
| Decisões arquiteturais | 0 | >20 | `state.json` → `extracao.decisoes_arquiteturais` |
| Afirmações 🟢 CONFIRMED | 0% | >70% | `rastreabilidade/*.md` |
| Afirmações 🟡 INFERRED | 0% | <25% | `rastreabilidade/*.md` |
| Afirmações 🔴 GAP | 0% | <5% | `rastreabilidade/*.md` |
| CDU criados | 0 | >10 | `docs/use_cases/` |
| TC criados | 0 | >20 | `docs/test_cases/` |
| ADRs retroativos | 0 | >15 | `docs/architecture/decisions/retroativos/` |
| Cobertura matrizes | 0% | 100% | `validate-rastreabilidade.py` |
| Health check | FALHA | SAUDAVEL | `harness-health.sh` |

---

## 8. Próximos Passos Imediatos

1. **Executar Task 1.6**: Criar `scripts/validate-rastreabilidade.py`
2. **Executar Task 1.7**: Atualizar `scripts/harness-health.sh`
3. **Iniciar Fase `extracao_conhecimento`**:
   - Delegar para **Explorador** (mapear estrutura)
   - Delegar para **Extrator de Conhecimento** (analisar módulos)
4. **Aguardar `CONTINUAR`** entre cada delegação (RN-ENG-006)

---

## 9. Referências

- **Change**: `adaptacao-conceitos-engenharia-harware`
- **CDU**: `CDU001-ExtracaoConceitosEngenharia`
- **RN**: `RN_ExtracaoConceitos` (RN-ENG-001 a RN-ENG-008)
- **TC**: `TC-ExtracaoConceitos-Engenharia` (TC-001 a TC-010)
- **Spec**: `openspec/changes/adaptacao-conceitos-engenharia-harware/spec.md`
- **Design**: `openspec/changes/adaptacao-conceitos-engenharia-harware/design.md`
- **Tasks**: `openspec/changes/adaptacao-conceitos-engenharia-harware/tasks.md`
- **State**: `state.json`
- **Config**: `config.toml`
- **Vision**: `docs/vision.md`
- **Matrizes**: `rastreabilidade/spec-impact-matrix.md`, `rastreabilidade/code-spec-matrix.md`

---

> **Nota**: Este plano é um documento vivo. Atualize conforme a extração progride. Cada atualização significativa deve ser refletida no `state.json` → `checkpoints`.