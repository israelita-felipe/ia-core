# Especificações das Recomendações R1–R5

Define o comportamento esperado de cada recomendação da `literature-review.md` para
implementação em changes subsequentes. Nenhum elemento do harness é removido por
estas especificações; elas apenas descrevem contratos, dados e critérios de aceite.

Convenções: caminhos relativos à raiz `ia-core-harness/`; JSON em UTF-8; todo prune
exige aprovação humana explícita (ver R4).

---

## R1 — `detect_harness_orphans.py` (T-010)

### Objetivo
Detectar elementos do harness sem referência viva (skills, personas, regras,
scripts e templates), produzindo um relatório de candidatos a prune.

### Entradas
- `.agents/skills/`, `.agents/agents/`, `.agents/rules/`, `scripts/`, `templates/`
- `openspec/changes/**` (ativas) e `openspec/changes/archive/**` (histórico)
- `state.json` (`change_tracking`, `provider_por_tarefa`, `fluxo`)
- `.agents/HARNESS.md`, `config.toml`, `config/projects.json`
- `docs/`, `rastreabilidade/`

### Processamento
1. Indexar os elementos por tipo e caminho.
2. Construir o grafo de referências: para cada elemento, procurar o nome/ID/caminho em
   changes ativas, state.json, configs, docs, rastreabilidade e em outros elementos vivos (profundidade 1).
3. Classificar cada elemento:
   - `VIVO`: referenciado por change ativa ou configuração;
   - `HISTORICO`: referenciado apenas por changes arquivadas;
   - `ORFAO_PROVAVEL`: sem referência e sem uso há mais de `--min-age-days` (default 90);
   - `AMBIGUO`: sem referência textual, mas com dependência indireta ou nome genérico.
4. Gerar relatório em Markdown e `--json`.

### Saídas
```
ENVELHECIMENTO DO HARNESS
tipo           elemento                          classificacao   ultima_ref   idade(dias)
skill          alethe                            VIVO            ...
persona        harness-orchestrator              VIVO            ...
script         refresh_kilo_pricing.py           HISTORICO       archive/...
skill          skill-sem-uso                     ORFAO_PROVAVEL  ...
```
Cada candidato traz as referências encontradas (arquivo:linha) e a justificativa.

### Critérios de aceite
- [ ] Nunca remove ou move arquivos (somente leitura e relatório).
- [ ] `--json` com uma entrada por elemento e os campos `tipo`, `elemento`, `classificacao`, `referencias`, `ultima_referencia`, `idade_dias`.
- [ ] Lista de proteção: skills/personas declaradas em `HARNESS.md` como essenciais nunca viram órfão provável.
- [ ] Executável sem argumentos a partir de `ia-core-harness/`.

### Integração
Chamado por `harness-health.sh` e pelo gate PRUNE (R5). Não altera o build.

### Riscos
Falsos órfãos por referências indiretas (ex.: nome citado só em frontmatter) → mitigar com
casamento de nome + caminho e classificação `AMBIGUO` em vez de `ORFAO_PROVAVEL`.

---

## R2 — Avaliação de saliência de módulos (SHarP) (T-011)

### Objetivo
Medir a contribuição de cada módulo do harness (skill, persona, regra) para desempenho e
custo, por ablação de módulo único, para apoiar decisões de prune com evidência.

### Entradas
- Conjunto de tarefas de avaliação representativas do uso do harness
- Conjunto de validação held-out
- Módulos candidatos (saída do R1, classificados `HISTORICO`/`AMBIGUO`/`ORFAO_PROVAVEL`)
- Metas: taxa de sucesso da tarefa, tokens consumidos, tempo

### Processamento
1. Executar o baseline (todos os módulos habilitados) nas tarefas de avaliação.
2. Para cada módulo candidato, habilitar o baseline menos aquele módulo (ablação única) e executar o mesmo conjunto.
3. Calcular por módulo: `Δdesempenho = sucesso_base - sucesso_ablado`, `Δcusto = tokens_base - tokens_ablado`, `saliência = Δdesempenho / max(Δcusto, ε)`.
4. Repetir N vezes por configuração e usar média/desvio para reduzir variância do LLM.
5. Classificar: `MANTER` (saliência alta), `REVISAR` (custo alto e ganho baixo), `PODAR` (saliência ~0 e custo alto), sempre limitado a `--max-prune-ratio` (default 0.10) por rodada.
6. Após qualquer poda efetiva, revalidar no held-out.

### Saídas
Matriz de saliência (Markdown + JSON):
```
modulo                          sucesso_base  sucesso_ablado  delta_desempenho  tokens_delta  saliencia  classificacao
skill/alethe                        0.82          0.81            +0.01            +820        0.000012   MANTER
skill/skill-sem-uso                 0.82          0.82             0.00             40        0.0        PODAR
```

### Critérios de aceite
- [ ] Baseline reproduzível (mesmo modelo, temperatura e conjunto de tarefas registrados).
- [ ] Cada módulo avaliado isoladamente, com repetições e desvio-padrão registrados.
- [ ] Limite de poda por rodada respeitado e validação held-out obrigatória após poda.
- [ ] Nenhum módulo é removido: o resultado é insumo para aprovação humana.

### Riscos
Custo alto de execução; ruído do LLM. Mitigação: subconjunto representativo, repetições,
critério conservador (`PODAR` só com saliência ~0 e custo alto consistente).

---

## R3 — Loop de envelhecimento do harness (T-012)

### Objetivo
Estender a persona `harness-orchestrator` com um ciclo periódico de monitoramento de
envelhecimento, diagnóstico e proposta de prune.

### Gatilhos
- Manual: `harness-orchestrator` invocada com a fase `harness_prune`.
- Periódico: mensal (configurável em `config.toml`).
- Evento: após N changes arquivadas (default 10) ou queda no `harness-health.sh`.

### Ciclo (MEDIR → DIAGNOSTICAR → PROPOR → APROVAR → PODAR → VALIDAR)
1. **MEDIR**: executar R1 (órfãos) e, se autorizado, R2 (saliência).
2. **DIAGNOSTICAR**: classificar cada candidato pela taxonomia de envelhecimento:
   `compression` (detalhe perdido), `interference` (elementos similares se sobrepondo),
   `revision` (estado não atualizado / valor superado), `maintenance` (regressão pós-evento).
3. **PROPOR**: plano de prune priorizado (elemento, evidência, blast radius, ação).
4. **APROVAR**: checkpoint humano (G-017) obrigatório; registrar no state.
5. **PODAR**: executar conforme R4/R5 (quarentena, dry-run, validação).
6. **VALIDAR**: rodar `harness-health.sh` e registradores da governança; fechar o ciclo.

### Estado em `state.json`
```json
"harness_aging": {
  "last_run_at": "2026-12-21T12:00:00Z",
  "trigger": "manual",
  "findings": {"orfaos_provaveis": 0, "ambiguos": 0, "podados": 0},
  "pending_prune_plan": "openspec/changes/<change>/prune-plan.md",
  "last_decision": {"approved_by": "...", "approved_at": "...", "result": "no-op"}
}
```

### Critérios de aceite
- [ ] Nenhuma poda ocorre sem plano aprovado e registrado.
- [ ] Cada ciclo produz relatório com diagnóstico pela taxonomia e resultado final.
- [ ] `harness_aging` no `state.json` reflete o último ciclo.
- [ ] Ciclo sem candidatos registra `no-op` e encerra.

### Riscos
Loop "auto-destrutivo" sem aprovação → mitigado por R4 e pelo checkpoint G-017.

---

## R4 — Guardrails para prune (T-013)

### Objetivo
Definir as regras de governança que tornam qualquer remoção de elemento do harness segura e auditável.

### Regras
| ID | Regra | Severidade |
|----|-------|-----------|
| PRUNE-001 | Sem remoção sem aprovação humana explícita e registrada em `state.json` | HARD |
| PRUNE-002 | Dry-run obrigatório: relatório do que seria removido antes de qualquer ação | HARD |
| PRUNE-003 | Blast radius do prune: regras/personas/fluxo = HARD; skills não referenciadas = SOFT; documentos de referência = AUTO | HARD |
| PRUNE-004 | Working tree limpo e commit/tag de segurança antes do prune | HARD |
| PRUNE-005 | Quarentena: mover para `.agents/_attic/<data>/` por `--quarantine-days` (default 30) em vez de excluir direto | SOFT |
| PRUNE-006 | Nunca podar elemento referenciado por change ativa, `state.json`, config ou rastreabilidade | HARD |
| PRUNE-007 | Validação pós-prune: `harness-health.sh`, `validate-skills.py`, `validate-engineering-governance.py`, `validate_alethe.py` | HARD |
| PRUNE-008 | Registrar decisão (evidência + aprovação) em ADR/evidence pack e no `state.json` | HARD |
| PRUNE-009 | Restauração: a quarentena deve permitir rollback documentado | SOFT |

### Critérios de aceite
- [ ] Toda remoção tem dry-run, aprovação, quarentena e validação pós-prune registrados.
- [ ] Blast radius classificado e gates correspondentes aplicados.
- [ ] Rollback documentado no plano de prune.
- [ ] Histórico de decisões preservado (nada é apagado do histórico arquivado).

---

## R5 — Templates de gate PRUNE (T-014)

### Objetivo
Padronizar a evidência e a aprovação do prune com templates reutilizáveis.

### Artefatos
- `templates/gate-checklists/prune-gate.md`:
  ```markdown
  # Gate PRUNE - <change>
  ## Contexto
  <trigger, data, responsavel>
  ## Evidencia
  - [ ] Relatorio R1 (orfaos) anexado
  - [ ] Avaliacao R2 (saliência) anexada, quando aplicavel
  - [ ] Blast radius classificado: HARD | SOFT | AUTO
  - [ ] Dry-run executado e anexado
  ## Candidatos
  | Elemento | Tipo | Evidencia | Blast radius | Acao proposta |
  ## Aprovacao
  - Aprovado por: <nome> em <data>
  - [ ] Working tree limpo e tag de seguranca criada
  ## Plano de rollback
  ## Validacao pos-prune
  - [ ] harness-health.sh
  - [ ] validate-skills.py
  - [ ] validate-engineering-governance.py
  ```
- `templates/prune-plan.md`: tabela de itens (elemento, ação, justificativa, risco),
  cronograma de quarentena e critérios de restauração.

### Critérios de aceite
- [ ] Templates ficam em `templates/` e são referenciados pela persona `harness-orchestrator`.
- [ ] O gate cobre evidência, aprovação, rollback e validação.
- [ ] Nenhum prune é executado com o gate incompleto.

---

## Sequenciamento sugerido (changes subsequentes)

| Ordem | Change | Depende de |
|-------|--------|-----------|
| 1 | R1 + R4 + R5 (detector, guardrails e templates) | esta change |
| 2 | R2 (saliência) | R1 |
| 3 | R3 (loop de envelhecimento) | R1, R2, R4 |
