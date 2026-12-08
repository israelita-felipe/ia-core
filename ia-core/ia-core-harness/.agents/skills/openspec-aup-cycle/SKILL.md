---
name: openspec-aup-cycle
description: >-
  Orquestra o ciclo completo SDD (Specification-Driven Development) integrando
  OpenSpec (controle de changes e tasks), AIUP (fonte de verdade dos requisitos
  e artefatos de domínio) e Alethe (orquestração de workers). OpenSpec controla
  a mudança; AIUP mantém os casos de uso, regras, testes e stack canônicos; Alethe
  despacha para os workers permitidos pela configuração global.
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - openspec
  - aup
  - alethe
  - sdd
  - implementation-cycle
  - traceability
  - java
  - spring-boot
---

# Ciclo SDD OpenSpec + AIUP (Specification-Driven Development)

## Propósito

Unir as quatro práticas em um único fluxo de trabalho:

- **OpenSpec** (`openspec/changes/<change>/`): proposal/design/specs e tasks que controlam a mudança de código; não substitui os artefatos de domínio.
- **AIUP** (`docs/`): fonte canônica de requisitos, use cases/CDUs, business rules/RNs, test cases, stack e guias; skills AIUP orientam a implementação e o teste de cada camada.
- **Reversa**: reconhecimento → escavação → interpretação → geração → revisão, usando o código, os testes e a documentação reais como evidência.
- **Alethe**: despacho exclusivamente pela configuração global para implementar tasks OpenSpec; classifica briefs, limita aninhamento e aguarda resultados.

## Quando Usar

- Ao iniciar uma nova change que envolva código + documentação
- Ao continuar uma change existente e precisar sincronizar referências OpenSpec ↔ AIUP
- Ao implementar via alethe e precisar garantir que docs/ esteja atualizado

## Pré-requisitos

1. Change OpenSpec e task de implementação aprovadas em `openspec/changes/<change>/`
2. Artefatos AIUP relevantes aprovados em `docs/`, incluindo `docs/architecture/stack.md`
3. Regra `.agents/rules/coding-methodology-governance.md` carregada
4. Configuração e skill do Alethe globais disponíveis se houver delegação

## O Ciclo (7 Fases)

### Fase 1 — Reversa e entendimento

1. Reconhecer repositório, worktree, módulos, stack e pontos de entrada.
2. Escavar código, callers, testes, ADRs e documentação; registrar caminhos/linhas relevantes.
3. Interpretar evidências contra o pedido e separar fatos, inferências e gaps; bloqueie ambiguidades relevantes.

### Fase 2 — AIUP: especificar e aprovar

1. A partir do pedido/requisitos e evidências Reversa, localizar ou criar UC em `docs/use_cases/`.
2. Identificar/criar RN em `docs/business-rules/` e TC em `docs/test_cases/`; o TC cobre fluxos principais, alternativos e negativos aplicáveis e referencia UC/RN.
3. Validar formato e rastreabilidade e obter aprovação nos artefatos antes de codificar. Use as skills `use-case-spec`, `test-case` e a skill da camada AIUP apropriada.
4. Se artefato estiver ausente, inválido ou não aprovado, parar; não copiar artefatos de domínio para OpenSpec.

### Fase 3 — OpenSpec: planejar

1. Criar `proposal.md`, `design.md`, specs/deltas e `tasks.md` com IDs estáveis `T-NNN`.
2. Em cada task, incluir os IDs e caminhos dos UC/RN/TC aprovados; OpenSpec mantém plano, não duplicatas AIUP.
3. Inicializar `state.json.change_tracking` com `python3 scripts/update_change_task.py --root . --change <change> --initialize`.
4. Rodar `python3 scripts/validate_change_readiness.py <change>` e só avançar se OpenSpec/AIUP passarem.

### Fase 4 — Planejamento e dispatch (Alethe)

1. Antes de cada task, marcar `in_progress` em `state.json.change_tracking` com `update_change_task.py`.
2. Decompor tarefas/subtarefas e classificar cada brief `baixa`, `media`, `alta` ou `critica`.
3. Executar `python3 scripts/validate_alethe.py` e `python3 ~/.agents/skills/alethe/scripts/orchestrate.py doctor`; se falhar, bloquear sem fallback direto.
4. Gerar e validar plano pela skill global Alethe; executar `orchestrate.py run <plano> --in current --detach` sem `--policy` e aguardar `orchestrate.py wait [--timeout N]` até `done`.
5. Incluir brief verificável e classificação em cada worker; não escolha provider/modelo. Aguardar subtarefas aninhadas conforme limite global e registrar resultado/evidência em `state.json.change_tracking`.

### Fase 5 — Implementar (TDD via Alethe)

1. Para cada TC aprovado, criar/executar teste primeiro (Red) quando executável.
2. Implementar o mínimo com a ordem/skills de `docs/architecture/stack.md` (Green), depois refatorar.
3. O pai revisa diff/checks e registra evidências Reversa/AIUP; worker não commita nem faz push.
4. Ao concluir cada task, atualizar `tasks.md` e `state.json.change_tracking` juntos com `update_change_task.py --status done --evidence "..."`. Só então iniciar a próxima.

### Fase 6 — Sincronização e validação

1. Atualizar `docs/use_cases/`, `docs/business-rules/` e `docs/test_cases/` somente pelo workflow AIUP aprovado; uma mudança de comportamento exige revalidação antes de continuar a implementação.
2. Atualizar `docs/user_guide/` pelo workflow AIUP se necessário.
3. Verificar rastreabilidade bidirecional, `openspec validate` e testes relevantes; tarefas sem evidência não podem ser concluídas.

### Fase 7 — Aprovação de arquivamento

1. Confirmar todas as tasks `done`, revisão aprovada, validações e testes finais.
2. Registrar `archive_approval=pending` com `update_change_task.py` e evidência da validação final.
3. Perguntar ao usuário: “Todas as tarefas foram concluídas. Posso arquivar esta change?”
4. Só após resposta afirmativa, registrar `approved` em `state.json.change_tracking` e executar `python3 scripts/archive_change.py <change>`; arquivar move a pasta para `openspec/changes/archive/`, não apagar o histórico.
5. Se a autorização for negada ou não vier, manter a change ativa e registrar `archive_approval` como `denied` ou `pending`.

## Rastreabilidade Obrigatória

```
docs/use_cases/UC-XXX.md (AIUP)
  └── docs/business-rules/RN-YYY.md (AIUP)
       └── docs/test_cases/TC-ZZZ.md (AIUP)
            └── Teste executável (skill da stack)
                 └── Código de produção (task OpenSpec)
```

## Guardrails

- ❌ Não escrever código de produção antes de concluir Reversa e validar/aprovar os artefatos AIUP relevantes.
- ❌ Workers alethe não committam, não pusham, não abrem PR.
- ❌ Não modificar CDU/RN/TC aprovados sem passar pelo workflow AIUP; OpenSpec não substitui sua aprovação.
- ❌ Não começar implementação sem passar `scripts/validate_change_readiness.py <change>`.
- ❌ Não deixar task concluída sem atualizar, no mesmo fluxo, `tasks.md` e `state.json.change_tracking` com evidência.
- ❌ Não arquivar nem excluir change sem autorização explícita após conclusão.
- ✅ Todo código de produção deve ter teste executável prévio (TDD).
- ✅ Toda task OpenSpec referencia os artefatos AIUP que implementa; docs AIUP não precisam duplicar a task e permanecem como fonte de domínio.

## Arquivos Relacionados

- **ADR-102 / CORE-102:** Separação de responsabilidades entre AIUP e OpenSpec
- **ADR-053 / CORE-053:** CDU para Documentação de Casos de Uso
- **ADR-054 / CORE-054:** RN para Regras de Negócio
- **ADR-066 / CORE-066:** OpenSpec para Especificação de Mudanças
- **Skill migrate-openspec-to-aup:** Migração de docs para AUP
- **Skill openspec-implementation-cycle:** Ciclo de implementação OpenSpec-driven (v1.1.0)
- **Skill alethe:** Orquestração de workers CLI
