---
name: coding-methodology-governance
description: >-
  Gate obrigatório de engenharia para mudanças de código, integrando o percurso
  Reversa, os artefatos e skills AIUP, as tasks OpenSpec e a delegação Alethe.
category: governance
when_to_use: Antes, durante e depois de toda implementação, correção ou refatoração.
schema_version: "1"
protocol: rules
readonly: true
metadata:
  version: "1.0.0"
  persona: "coding-methodology-governance"
  fase: "governanca"
  rede: "ia-core-harness"
---

# Gate obrigatório da metodologia de codificação

## Encerramento da change

- Só conclua depois de todas as tasks estarem `done`, sincronizadas em
  `tasks.md`/`state.json.change_tracking`, revisão aprovada, validação OpenSpec/AIUP e testes
  concluídos.
- Então pergunte explicitamente ao usuário se autoriza arquivar a change. Não rode
  `openspec archive` diretamente: após resposta afirmativa, use
  `scripts/archive_change.py`; sem consentimento, não arquive nem remova arquivos.
  Arquivamento move a change para `openspec/changes/archive/`; não apague o histórico.

## Escopo e precedência

Esta regra se aplica a toda criação, correção ou refatoração de código. Ative-a
antes de editar e mantenha-a ativa até a revisão. Uma task OpenSpec aprovada é
necessária, mas não suficiente: OpenSpec governa proposal/design/spec/tasks,
verificação e arquivamento; não substitui exploração Reversa, requisitos AIUP,
ADRs, stack ou testes. Em conflito, pare e peça resolução; não escolha em silêncio
um método nem invente comportamento.

## Gate 1 — Reversa: entender antes de gerar

Siga o percurso **Reconhecimento → Escavação → Interpretação → Geração → Revisão**:

1. **Reconhecimento:** confirme repositório, módulos, stack, pontos de entrada,
   estado do worktree e escopo permitido.
2. **Escavação:** leia implementação, testes, ADRs e documentação existentes;
   rastreie callers/fluxos e extraia invariantes/padrões com arquivos e linhas.
3. **Interpretação:** relacione evidências ao requisito; distinga confirmado,
   inferido e gap. Registre riscos e dependências. GAP ou ambiguidade bloqueante
   exige esclarecimento humano antes da alteração.
4. **Reverse-Engineer (G-006):** quando código existente não possui specs em
   `docs/use_cases/`, aplique a skill `reverse-engineer` para gerar
   `docs/use_cases.puml`, `docs/use_cases/UC-XXX-*.md` e `docs/entity_model.md`
   antes de qualquer modificação. Isso estabelece o baseline de especificação do
   código legado.
5. **ADRs Retroativos (G-012):** decisões arquiteturais implícitas no código
   existente que não tenham ADR em `docs/architecture/decisions/` devem ser
   extraídas como ADRs retroativos, seguindo o ciclo de vida
   Proposed → Accepted/Rejected → Superseded.
6. **Geração:** implemente o menor incremento que satisfaz o contrato, usando a
   arquitetura e as skills específicas das camadas.
7. **Revisão:** reavalie o diff inteiro contra os requisitos, invariantes,
   restrições do repositório e os checks executados.

## Gate 2 — AIUP: domínio e stack orientam o código

- Para comportamento novo ou alterado, identifique ou produza primeiro um UC, RN e
  TC canônicos em `docs/use_cases/`, `docs/business-rules/` e `docs/test_cases/`
  (AIUP), nessa ordem. O analista usa `use-case-spec`, a skill
  aplicável de regra de negócio e `test-case`; cada TC referencia UC/RN e define
  pré-condições, passos e resultados esperados verificáveis. Registre a aprovação
  nos próprios artefatos antes de avançar.
- **Especificação de UI (G-009):** views Vaadin devem ter specs extraídas via
  screenshots (Visor) em `docs/ui/` e tokens de design em
  `docs/design-system/`, vinculados ao UC correspondente.
- **Especificação de Banco de Dados (G-010):** migrations Flyway, esquema, ERD,
  triggers e procedures devem ter specs em `docs/database/`, vinculadas aos UC de
  persistência.
- **Confiança por Afirmação (G-001):** cada afirmação nas specs deve ser marcada
  individualmente com 🟢 CONFIRMED (arquivo+linha), 🟡 INFERRED ou 🔴 GAP.
  GAPs são registrados como questoes em aberto em `docs/open_questions.md`.
  Gere `docs/coverage/confidence-report.md` como output da validacao.
- Antes de qualquer código de produção, execute
  `python3 scripts/validate_change_readiness.py <change>`; ele valida OpenSpec,
  formato, existência, aprovação e rastreabilidade dos artefatos AIUP. Falha ou
  ausência de artefato bloqueia a implementação.

- Consulte os requisitos, use cases/CDUs, business rules/RNs, test cases e
  `docs/architecture/stack.md` relevantes em `docs/`; use as skills AIUP da stack
  para implementação e teste de cada camada.
- Siga a ordem de camadas e a integração documentadas pela stack, implementando
  dependências de baixo para cima e testes da integração para fora quando a skill
  da camada assim determinar. Não imponha uma arquitetura genérica sobre o projeto.
- Derive o comportamento de requisitos aprovados e cubra fluxos principais,
  alternativos, erros e regras aplicáveis. Se artefatos/stack faltarem, use a
  atividade AIUP apropriada para completá-los e obtenha aprovação antes de codar.
- Pratique TDD **Red → Green → Refactor**: crie/execute o teste de comportamento
  antes do código sempre que executável; registre eventual impossibilidade técnica
  em vez de declarar TDD concluído sem evidência.

## Gate 3 — OpenSpec: change e tarefas de implementação

- Cada task tem ID estável `T-NNN` e referências aos caminhos canônicos de UC/RN/TC
  em `docs/use_cases/`, `docs/business-rules/` e `docs/test_cases/` (AIUP).
  Inicialize `state.json` ao criar a change; antes de iniciar, registrar
  `in_progress`; ao terminar, registrar evidência e marcar a checkbox concluída
  pela ferramenta `scripts/update_change_task.py`. Registre bloqueios/falhas sem
  marcar a task como concluída. Só o agente pai/orquestrador grava o progresso;
  workers retornam evidências ao pai. Nunca atualize somente um dos dois arquivos.

- **Traceabilidade Causal de Bugs (G-007):** defeitos devem ter YAML front matter
  rastreável à spec (`SPEC ↔ CODE ↔ TEST ↔ BUG`), visual fix plan aprovado antes
  da mudança, e `DONE.md` lock ao fechar. Mantenha a matriz em
  `rastreabilidade/bugs-traceability.md`.
- **Estágio Físico (G-011):** o `state.json` deve incluir detecção de estado físico
  dos artefatos em `docs/` (seção `stagio_fisico`). O próximo passo do fluxo é
  sugerido com base na existência e atualização dos arquivos, não apenas em
  metadados de status.
- Exija change/tarefa OpenSpec aprovada para mudanças de comportamento e mantenha
  o progresso/resultado sincronizado com `tasks.md` e `openspec-verify-change`.
- Mantenha OpenSpec como plano e controle da mudança de código. Os artefatos de
  domínio AIUP permanecem na localização canônica `docs/`; ligue-os à tarefa por
  referências, sem duplicar ou mover sua fonte de verdade para satisfazer a task.

## Gate 4 — Alethe: delegação controlada

- Encaminhe tarefas e subtarefas exclusivamente pela configuração global do
  Alethe (`${XDG_CONFIG_HOME}/alethe` ou `~/.config/alethe`); não invoque workers
  diretamente nem fixe provider/modelo.
- Antes de cada despacho, classifique como `baixa`, `media`, `alta` ou `critica`.
  Inclua no brief objetivo, evidências/contexto, caminhos sob responsabilidade,
  critérios de aceite, comandos de validação, restrições e handoff.
- Limite a uma camada de delegação aninhada. O agente pai aguarda o resultado,
  verifica o diff/checks e decide o próximo passo. Worker não commita nem faz push.
- Faça dry-run quando exigido pela regra global do Alethe; não contorne aprovação
  humana para ações destrutivas.

## Gate 5 — Checkpoints de Confirmação Humana (G-017)

- Entre cada fase do fluxo (`descricao → extracao_conhecimento →
  validacao_confianca → especificar_aup → gerar_openspec → implementar →
  code_review → sincronizar_rastreabilidade → aprovado`), o estado em
  `state.json` deve registrar se o checkpoint foi confirmado ou está pendente.
- O agente deve pausar após cada checkpoint e solicitar explicitamente `CONTINUE`
  antes de avançar para a próxima fase. Respostas vagas ("ok", "certo", "pode
  continuar") não são aceitas como confirmação.
- Este checkpoint se mescla com o fluxo incremental da skill
  `execucao-incremental`: uma etapa por vez, estado persistente, retomável,
  idempotente.
- O `state.json` deve registrar timestamps de cada checkpoint e a fase atual
  (`fase_atual`).

## Gate 6 — Evidência e revisão

- Verifique a disponibilidade e a política do runner global antes do despacho; use
  `python3 ~/.agents/skills/alethe/scripts/orchestrate.py` e registre status,
  resultado e worker escolhido pelo Alethe. Nunca substitua falha/ausência do runner
  por chamada direta a um worker.

Antes de encerrar a task, informe de forma concisa: artefatos/requisitos usados,
evidências do reconhecimento/escavação, skills/camadas aplicadas, teste Red→Green
quando executável, comandos e resultados, limitações/gaps e estado da revisão.
O revisor deve verificar esses itens contra o diff. Ausência de evidência aplicável,
teste falhando, contrato não aprovado, regressão ou violação de ADR/stack/Alethe
**bloqueia a aprovação**; corrija e revise novamente antes de avançar OpenSpec.

## Gate 7 — Blast Radius Gates: autoridade segue blast radius e reversibilidade

Toda mudança DEVE ser classificada em exatamente uma de três categorias de blast radius
antes de qualquer implementação, usando `scripts/blast_radius.py` com regras determinísticas:

### HARD — Alto blast radius, baixa reversibilidade
**Requer aprovação humana explícita antes de merge.**
Critérios (qualquer um dispara):
- Modifica root invariants: `BaseEntity`, `TSID`, `HasVersion`, ADRs core, `coding-methodology-governance.md`, `HARNESS.md`, `state.json`, `validate_change_readiness.py`, `update_change_task.py`, `archive_change.py`
- Afeta segurança/autenticação: JWT, TokenRefresh, AuthenticationDetails, SecurityUtils, LoginView, Logout, Feign Interceptor, 401, SecurityContext, autorização
- Quebra contratos públicos: remove/modifica endpoints REST (`@RequestMapping`, `@GetMapping`, etc.), interfaces públicas (`Repository`, `Service`, `Controller`), DTOs/Records/enums públicos, entidades JPA (`@Entity`, `@Table`, `@Column`, `@Id`, `@Version`)
- Cria novo container boundary: novo módulo, novo package boundary

**Workflow:** Classificação HARD → checkpoint humano obrigatório → aprovação registrada em `state.json.change_tracking.<change>.blast_radius_gates` → só então implementação.

### SOFT — Médio blast radius, média reversibilidade
**Requer review assíncrono (notificação), não bloqueia merge.**
Critérios (qualquer um dispara):
- Mudanças aditivas a contratos: novos endpoints, novos campos opcionais com default, novos parâmetros opcionais
- Novo component boundary: nova feature, novo endpoint, nova entity, novo service (sem quebrar existentes)

**Workflow:** Classificação SOFT → registra review assíncrono em `state.json` → prossegue implementação → review humano pós-merge.

### AUTO — Baixo blast radius, alta reversibilidade
**Prossegue sob engine policy, sem intervenção humana.**
Critérios (todos devem se aplicar):
- Apenas refatoração interna: `private`/`protected` members, `@Component`, `@Service`, `@Repository`, `@Configuration`, `impl` blocks
- Testes, docs, formatação, lint, comments, README
- Otimizações, cleanup, refactor sem impacto em contratos públicos
- Adições puras a `provides` (novas funcionalidades sem modificar existentes)

**Workflow:** Classificação AUTO → engine policy aprova automaticamente → registra em `state.json` → prossegue.

### Regras de Classificação
1. **Prioridade:** HARD > SOFT > AUTO (primeira correspondência vence)
2. **Determinística:** `scripts/blast_radius.py` usa regras baseadas em AST e padrões textuais, sem LLM
3. **Validação:** `validate_change_readiness.py` bloqueia implementação se `state.json.change_tracking.<change>.blast_radius_gates` ausente ou classificação divergente
4. **Registro:** Classificação, reasons, affected_components, confidence, timestamp salvos em `state.json.change_tracking.<change>.blast_radius_gates`
5. **Migração:** `scripts/migrate_state_v2.py` classifica changes arquivadas retroativamente

### Gate Checklists
Templates em `templates/gate-checklists/`:
- `HARD-checklist.md`: aprovação humana, evidence pack completo, rollback plan
- `SOFT-checklist.md`: review assíncrono, evidence pack, monitoramento pós-merge
- `AUTO-checklist.md`: engine policy, evidence pack automático, smoke tests

## Rastreabilidade

- Fonte canônica: `.agents/HARNESS.md`
- Gate obrigatório: `.agents/rules/coding-methodology-governance.md`
- Stack: `docs/architecture/stack.md`
- ADRs: `docs/architecture/decisions/`
- Scripts: `scripts/blast_radius.py`, `scripts/validate_change_readiness.py`, `scripts/migrate_state_v2.py`
