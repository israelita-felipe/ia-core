---
name: openspec-implementation-cycle
description: >-
  Gate operacional para implementar uma task OpenSpec: Reversa, AIUP validado,
  progresso sincronizado, TDD, dispatch Alethe, revisão e encerramento consentido.
version: 2.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - openspec
  - aiup
  - alethe
  - implementation
  - tdd
  - traceability
---

# Ciclo operacional de implementação

Esta skill executa uma task; `.agents/skills/openspec-aup-cycle/SKILL.md` governa
o ciclo da change inteira. Para código, a regra `.agents/rules/coding-methodology-governance.md`
é obrigatória.

## Gate 0 — Estado e escopo

1. Confirme raiz do repositório, worktree, arquivos permitidos e change ativa.
2. Leia proposal, design, spec(s), tasks, estado em `state.json.change_tracking` e artefatos AIUP.
3. Faça Reversa: reconheça módulos/entry points, escave código/callers/testes/ADRs,
   interprete fatos/inferências/gaps e registre caminhos/linhas relevantes.

## Gate 1 — AIUP/OpenSpec antes de código

1. Para o comportamento afetado, identifique/crie UC, RN e TC canônicos em `docs/`,
   pela ordem UC → RN → TC e skills AIUP aplicáveis.
2. Confirme seções e status `Approved`; TC referencia UC/RN e tem passos e resultados
   esperados verificáveis. Não atribua aprovação por inferência.
3. Confirme que cada task `T-NNN` tem referências e caminhos para UC/RN/TC.
4. Execute obrigatoriamente:

   ```bash
   python3 scripts/validate_change_readiness.py <change>
   ```

   A validação OpenSpec/AIUP falhou ou faltam evidências? Pare antes de editar código.

## Gate 2 — Progresso da task

1. Registre início antes de trabalhar:

   ```bash
   python3 scripts/update_change_task.py --change <change> --task T-001 --status in_progress
   ```

2. Classifique e, se delegar, despache exclusivamente pelo runner global Alethe;
    inclua objetivo, classificação, escopo, restrições, critérios e checks. Aguarde
    todos os resultados e confira diff/checks; worker não commita nem faz push. Só o
    agente pai/orquestrador atualiza `state.json.change_tracking`/`tasks.md`; workers retornam
    evidências ao pai para evitar gravações concorrentes ou progresso divergente.
3. No fim, registre evidência e sincronize checkbox e status em uma chamada:

   ```bash
   python3 scripts/update_change_task.py --change <change> --task T-001 --status done --evidence "Reversa: ...; Red: ...; Green: ...; checks: ...; review: ..."
   ```

   Para bloqueio/falha use `--status blocked` e evidência; nunca marque como done.
   Não inicie a task seguinte até confirmar a sincronização.

## Gate 3 — TDD, revisão e validação

1. Para cada cenário TC executável, demonstre Red antes de alterar produção; então
   implemente o mínimo (Green) e refatore.
2. Siga ADRs, arquitetura e ordem de camadas descritas em `docs/architecture/stack.md`.
3. Revisor confere diff, Reversa, UC/RN/TC, skills de camada, testes, status e todos
   os critérios; qualquer falha bloqueia a conclusão.
4. Ao fim, rode testes relevantes, validação AIUP/OpenSpec e `openspec validate`.

## Gate 4 — Encerramento

Só conclua se todas as tasks estiverem done com evidência, sincronizadas, revisão
aprovada e validações/testes finais passarem. Pergunte explicitamente se o usuário
autoriza arquivar; antes, registre a solicitação pendente:

```bash
python3 scripts/update_change_task.py --change <change> --archive-approval pending --evidence "Validações finais passaram; autorização solicitada em <data>."
```

Registre a resposta afirmativa:

```bash
python3 scripts/update_change_task.py --change <change> --archive-approval approved --evidence "Usuário autorizou arquivar em <data>."
```

Sem resposta afirmativa, registre `pending`/`denied` e deixe a change ativa. Após
aprovação, use `python3 scripts/archive_change.py <change>`. Esse wrapper exige
consentimento registrado e prontidão válida; OpenSpec move a change para o arquivo
histórico, que não deve ser apagado.
