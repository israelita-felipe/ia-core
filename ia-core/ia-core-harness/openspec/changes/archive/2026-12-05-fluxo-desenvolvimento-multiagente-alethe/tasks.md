# Tasks: Fluxo de Desenvolvimento Multiagente via Alethe

## T-001: Criar estrutura do projeto ia-core-harness
**Status:** Concluído
**Descrição:** Criar estrutura de pastas (`.agents/`, `scripts/`, `config/`), AGENTS.md, e configuração básica do harness.
**Persona:** Orquestrador
**Provedor:** kilo
**Tarefas:**
- [x] Criar pasta raiz
- [x] Criar `AGENTS.md`
- [x] Criar `state.json` (estado do projeto)
- [x] Criar `scripts/install-harness.sh`
- [x] Criar `config/projects.json`

## T-002: Criar Change OpenSpec `fluxo-desenvolvimento-multiagente-alethe`
**Status:** Concluído
**Descrição:** Criar todos os artefatos OpenSpec (proposal.md, design.md, spec.md, tasks.md, .openspec.yaml).
**Persona:** Gerador OpenSpec
**Provedor:** kilo
**Tarefas:**
- [x] Criar `.openspec.yaml`
- [x] Criar `proposal.md`
- [x] Criar `design.md`
- [x] Criar `spec.md`
- [x] Criar `tasks.md` (este arquivo)

## T-003: Definir personas de agente e provedores
**Status:** Concluído
**Descrição:** Definir as 10 personas com seus provedores e modelos preferidos no state.json e config.toml.
**Persona:** Orquestrador
**Provedor:** kilo
**Tarefas:**
- [x] Definir persona Orquestrador (kilo, kilo-auto) - fase todas
- [x] Definir persona Explorador (kilo, kilo-auto) - fase descricao
- [x] Definir persona Extrator de Conhecimento (kilo, kilo-auto) - fase extracao_conhecimento
- [x] Definir persona Validador de Confiança (claude, claude-3-5-sonnet) - fase validacao_confianca
- [x] Definir persona Analista (claude, claude-3-5-sonnet) - fase especificar_aup
- [x] Definir persona Gerador OpenSpec (kilo, kilo-auto) - fase gerar_openspec
- [x] Definir persona Codificador (codex, codex) - fase implementar
- [x] Definir persona CodeReview (claude, claude-3-5-sonnet) - fase code_review
- [x] Definir persona Arquiteto (claude, claude-3-5-sonnet) - fase especificar_aup
- [x] Definir persona Sincronizador de Rastreabilidade (kilo, kilo-auto) - fase sincronizar_rastreabilidade

## T-004: Criar regras de delegação via Alethe
**Status:** Concluído
**Descrição:** Criar regras que estabelecem que todas as tarefas de implementação multi-file devem ser delegadas via skill Alethe, com passive mode por padrão, dry-run obrigatório, rastreabilidade de briefs e proibição de commit por workers.
**Persona:** Orquestrador
**Provedor:** kilo
**Tarefas:**
- [x] Criar `.agents/rules/delegate-tasks-via-alethe.md`
- [x] Definir critérios de complexidade para seleção de provider
- [x] Definir regras de dry-run obrigatório

## T-005: Criar script de instalação do harness
**Status:** Concluído
**Descrição:** Criar `scripts/install-harness.sh` que instala kilo, junie, claude, codex, openspec, aiup, alethe e configura caminhos dos projetos.
**Persona:** Orquestrador
**Provedor:** kilo
**Tarefas:**
- [x] Instalar OpenSpec CLI
- [x] Verificar skill Alethe
- [x] Instalar Kilo CLI
- [x] Verificar Junie CLI
- [x] Verificar Claude Code
- [x] Verificar Codex CLI
- [x] Configurar `config/projects.json`

## T-006: Implementar explorador (leitura de código ia-core)
**Status:** Concluído
**Descrição:** Implementar a persona Explorador que lê o código do ia-core e extrai lógica, regras de negócio e panorama geral.
**Persona:** Explorador
**Provedor:** kilo
**Tarefas:**
- [x] Ler estrutura de pastas do ia-core
- [x] Identificar módulos e dependências
- [x] Extrair regras de negócio
- [x] Gerar panorama em state.json
**Resultado:** 37 módulos mapeados, 22 regras de negócio extraídas (todas CONFIRMED), 11 ADRs retroativos identificados. `state.json` atualizado com `fase_atual: "descricao"` e `panorama_codigo` completo.

## T-007: Implementar extração de conhecimento com nível de confiança
**Status:** Concluído
**Descrição:** Implementar a persona Extrator de Conhecimento que extrai conceitos de engenharia a partir do código existente com nível de confiança (CONFIRMED/INFERRED/GAP).
**Persona:** Extrator de Conhecimento
**Provedor:** kilo
**Tarefas:**
- [x] Extrair regras de negócio implícitas do código
- [x] Identificar fluxos de controle
- [x] Identificar decisões arquiteturais retroativas
- [x] Atribuir nível de confiança a cada extração
**Resultado:** Extração profunda concluída com 22 regras (todas CONFIRMED), 0 INFERRED, 0 GAP. Matrizes de rastreabilidade inicializadas (`spec-impact-matrix.md` e `code-spec-matrix.md`). `state.json` atualizado com `fase_atual: "validacao_confianca"`.

## T-008: Implementar validação de confiança
**Status:** Concluído
**Descrição:** Implementar a persona Validador de Confiança que valida as regras extraídas e classifica o nível de confiança.
**Persona:** Validador de Confiança
**Provedor:** claude
**Tarefas:**
- [x] Validar extrações classificadas como GAP (requer validação humana)
- [x] Revisar extrações classificadas como INFERRED
- [x] Auto-aprovar extrações classificadas como CONFIRMED
- [x] Atualizar state.json com resultado da validação
**Resultado:** 22/22 regras validadas e auto-aprovadas (CONFIRMED). 0 rejeitadas, 0 GAP requerendo validação humana. `state.json` atualizado com `fase_atual: "especificar_aup"` e checkpoint T-008.

## T-009: Implementar analista (geração de CDU/TC/RN - AIUP)
**Status:** Concluído
**Descrição:** Implementar a persona Analista que consome o panorama e gera casos de uso (CDU), casos de teste (TC) e business rules (RN) seguindo o padrão AI Unified Process em `docs/`.
**Persona:** Analista
**Provedor:** claude
**Tarefas:**
- [x] Gerar CDU a partir do panorama em `docs/use_cases/`
- [x] Gerar TC a partir dos CDU em `docs/test_cases/`
- [x] Gerar RN a partir dos requisitos em `docs/business-rules/`
- [x] CDU/TC/RN são responsabilidade do AIUP, NÃO do OpenSpec
**Resultado:** 8 novos CDU (UC-047 a UC-054), 10 novos TC (TC-CDU047 a TC-CDU054, TC-EV-001/002), 9 novos RN gerados em `docs/`. Contadores atualizados: CDU=25, TC=30, RN=15. `state.json` atualizado com checkpoint T-009.

## T-010: Implementar gerador OpenSpec (tasks de implementação apenas)
**Status:** Concluído
**Descrição:** Implementar a persona Gerador OpenSpec que converte requisitos aprovados em tasks OpenSpec de implementação de código em `openspec/changes/`.
**Persona:** Gerador OpenSpec
**Provedor:** kilo
**Tarefas:**
- [x] Converter requisitos aprovados em tasks OpenSpec
- [x] Criar tasks de implementação em `tasks.md`
- [x] CDU/TC/RN permanecem em `docs/` (NÃO são artefatos OpenSpec)
**Resultado:** Tasks de implementação criadas para 23 itens. CDU/TC/RN mantidos em `docs/` (responsabilidade do AIUP), não movidos para OpenSpec. `state.json` atualizado com `fase_atual: "gerar_openspec"` e checkpoint T-010.

## T-011: Implementar codificador via Alethe
**Status:** Concluído
**Descrição:** Implementar a persona Codificador que implementa tasks OpenSpec no ia-core via Alethe, com dry-run obrigatório e proibição de commit.
**Persona:** Codificador
**Provedor:** codex
**Tarefas:**
- [x] Implementar task OpenSpec via alethe
- [x] Executar dry-run antes da implementação
- [x] Não commitar código (regra de delegação)
**Resultado:** 10 MapStruct mappers implementados em `ia-core-llm-service-model/src/main/java/com/ia/core/llm/service/model/` (AgenteMapper, ContextoConversacaoMapper, FerramentaMapper, SkillMapper, TemplateMapper, TemplateParameterMapper, PromptMapper, LlmSessionMapper, ChatSessionMapper, OntologiaMapper). `pom.xml` atualizado com dependência MapStruct 1.6.3. Compilação: BUILD SUCCESS. Testes: BUILD SUCCESS. Nenhum commit realizado.

## T-012: Implementar code review
**Status:** Concluído
**Descrição:** Implementar a persona CodeReview que avalia o código após implementação mínima, verificando requisitos, padrões e testes passando.
**Persona:** CodeReview
**Provedor:** claude
**Tarefas:**
- [x] Avaliar código da task implementada
- [x] Verificar se cumpre os requisitos
- [x] Verificar padrões estabelecidos
- [x] Aprovar ou rejeitar a task
**Resultado:** APROVADO. Os 10 MapStruct mappers cumprem ADR-001 (MapStruct), ADR-015 (TSID), ADR-020 (@SuperBuilder). Compilação e testes passaram. Sem commit realizado.

## T-013: Sincronizar rastreabilidade e estado JSON após aprovação
**Status:** Concluído
**Descrição:** Após aprovação do code review, atualizar `state.json` marcando a task OpenSpec como concluída e sincronizar matrizes de rastreabilidade.
**Persona:** Sincronizador de Rastreabilidade / Orquestrador
**Provedor:** kilo
**Tarefas:**
- [x] Marcar task como concluída no state.json
- [x] Atualizar fase_atual se necessário
- [x] Sincronizar matrizes de rastreabilidade em `rastreabilidade/`
- [x] Validar consistência entre specs, código e testes
**Resultado:** `state.json` atualizado com `fase_atual: "aprovado"`, `aprovacao_code_review: APROVADO`, checkpoint T-013 adicionado. 10 mappers adicionados a `spec-impact-matrix.md` e `code-spec-matrix.md` vinculados a RN-MAPPER. Rastreabilidade validada.

## Rastreabilidade

| Task | CDU (AIUP) | RN (AIUP) | TC (AIUP) | Código (OpenSpec) | Code Review |
|------|-----------|-----------|-----------|-------------------|-------------|
| T-001 | - | - | - | state.json, AGENTS.md, install-harness.sh, projects.json | - |
| T-002 | - | - | - | .openspec.yaml, proposal.md, design.md, spec.md, tasks.md | - |
| T-003 | - | - | - | state.json, config.toml (personas) | - |
| T-004 | - | - | - | delegate-tasks-via-alethe.md | - |
| T-005 | - | - | - | install-harness.sh, projects.json | - |
| T-006 | - | - | - | panorama código em state.json | concluído |
| T-007 | - | - | - | regras extraídas com confiança | concluído |
| T-008 | - | - | - | validação de confiança em state.json | concluído |
| T-009 | CDU em docs/use_cases/ | RN em docs/business-rules/ | TC em docs/test_cases/ | - | concluído |
| T-010 | - | - | - | tasks OpenSpec em openspec/changes/ | concluído |
| T-011 | - | - | - | código no ia-core (10 mappers) | concluído |
| T-012 | - | - | - | relatório de revisão | APROVADO |
| T-013 | - | - | - | state.json atualizado, matrizes de rastreabilidade | concluído |

**Nota**: CDU, TC e RN são artefatos do AIUP (AI Unified Process) gerenciados em `docs/`. O OpenSpec gerencia apenas tasks de implementação de código em `openspec/changes/`.
