---
adr: ADR-098
title: core-098:-ciclo-de-implementação-de-agentes-(openspec-driven-agent-implementation-cycle)
status: Superseded
deciders: ## Deciders
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-098
title: "CORE-098: Ciclo de Implementação de Agentes (OpenSpec-Driven Agent Implementation Cycle)"
status: Superseded
deciders: ## Deciders
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# CORE-098: Ciclo de Implementação de Agentes (OpenSpec-Driven Agent Implementation Cycle)

## Status

✅ Aceito

## Deciders

- DevAssist (assistente de desenvolvimento pessoal)
- Israel Felipe de Lima Araújo Silva (arquiteto / proprietário do gateway)

## Data

2026-11-13

## Tags

[architecture, methodology, agent-workflow, openspec, tdd, lifecycle]

## Contexto e Problema

O harness do ia-core (e o projeto Biblia, que herda via symlinks) já define padrões sólidos para especificação de mudanças (OpenSpec via CORE-066), casos de uso (CDU via CORE-053), regras de negócio (RN via CORE-054), TDD guiado por Test-Cases (CORE-097), Business Rule Chain (CORE-018) e Service Validator (CORE-019). No entanto, não existe um **ciclo de trabalho padronizado que o agente (humano ou IA) deve seguir** para implementar uma change do início ao fim, garantindo que cada fase valide a anterior antes de prosseguir.

O ciclo esperado pelos desenvolvedores é:

1. **Análise** — ler specs, CDU, RN, test-cases e código existente; entender o escopo.
2. **Levantamento de requisitos** — confirmar que todos os artefatos OpenSpec obrigatórios existem e estão aprovados; identificar gaps.
3. **Implementação** — escrever código de produção seguindo os padrões do módulo (JPA, DTO, Translator, Service Validator, Business Rule Chain, etc.).
4. **Teste** — escrever e executar testes executáveis guiados pelos TC-XXX aprovados (TDD Red → Green → Refactor).
5. **Correção** — ajustar código e testes até todos os cenários aprovados passarem.
6. **Recomeço** — validar a change como um todo, sincronizar specs consolidadas e, se houver novos gaps detectados, voltar à fase de análise.

Sem este ciclo formalizado, agentes tendem a pular etapas (ex: implementar antes de validar requisitos, ou testar apenas exemplos visíveis), gerando regressões e perda de rastreabilidade entre requisito, teste e código.

## Drivers de Decisão

- Manter CDU, RN e Test-Cases como fontes rastreáveis da intenção funcional (CORE-053, CORE-054, CORE-097).
- Garantir que nenhum código de produção seja escrito antes dos artefatos OpenSpec obrigatórios existirem e serem aprovados (CORE-097).
- Aplicar TDD em fatias pequenas, respeitando os padrões de testes e ferramentas do módulo (CORE-012).
- Reduzir regressões e perda de rastreabilidade entre requisito → teste → código.
- Permitir que o ciclo seja seguido tanto por desenvolvedores humanos quanto por agentes de IA (skill Alethe, Codex, Claude Code, etc.).

## Opções Consideradas

| Opção | Prós | Contras |
|-------|------|---------|
| Manter o ciclo implícito (cada agente improvise) | Simples no curto prazo | Inconsistência entre agentes; regressões; perda de rastreabilidade |
| Documentar o ciclo apenas em AGENTS.md | Visível, mas não tem status de decisão arquitetural | Pode ser ignorado; não é aplicável via governança |
| Criar ADR formalizando o ciclo + skill operacional | Decisão arquitetural registrada; skill automatiza o ciclo; aplicável a humanos e IA | Requer manutenção da skill e do ADR |

## Decisão

Os agentes e desenvolvedores **MUST** seguir o **Ciclo de Implementação de Agentes** (OpenSpec-Driven Agent Implementation Cycle) para toda mudança funcional especificada em OpenSpec:

```
┌─────────┐     ┌──────────────┐     ┌─────────────┐
│ ANÁLISE │────→│ REQUISITOS   │────→│ IMPLEMENTAÇÃO │
│         │     │ (gaps OpenSpec)│     │ (código prod) │
└─────────┘     └──────────────┘     └─────────────┘
      ▲                                       │
      │                                       ▼
┌─────────┐     ◀─────── CORREÇÃO ◀───────│ TESTE   │
│ REINÍCIO│     (ajustes até passar)      │ (TDD)   │
└─────────┘     └──────────────┘     └─────────────┘
```

### Fases Obrigatórias

| Fase | Artefatos de entrada | Artefatos de saída | Critério de avanço |
|------|---------------------|--------------------|-------------------|
| **1. Análise** | proposal.md, design.md, spec.md, tasks.md, código existente | Mapa de dependências, lista de gaps | Todos os arquivos OpenSpec da change lidos e understood |
| **2. Requisitos** | CDU, RN, Test-Cases aprovados | Lista de requisitos rastreáveis (CDU-XXX → RN-YYY → TC-ZZZ) | Todos os CDU/RN/TC aprovados validados contra o código existente |
| **3. Implementação** | Requisitos rastreáveis, padrões do módulo | Código de produção, DTOs, Translators, Validadores, Repositórios, Controllers, Views | Código compila; nenhuma regressão em testes existentes |
| **4. Teste** | TC-XXX aprovados, código implementado | Testes executáveis (Red → Green → Refactor) | Todos os cenários aprovados passam; cobertura ≥ 85% |
| **5. Correção** | Falhas de teste, revisão de código | Código ajustado, testes ajustados | Todos os testes passam; zero falhas |
| **6. Reinício / Sincronização** | Change implementada e testada | Specs consolidadas atualizadas, change arquivada ou próxima fase | Specs sincronizadas com código; change aprovada para arquivamento |

### Regras Obrigatórias (MUST / SHALL)

1. **Nenhum código de produção antes dos requisitos validados** — antes de escrever qualquer classe, serviço ou controller, o agente deve confirmar que CDU, RN e Test-Cases da change existem e estão aprovados. Se um artefato estiver ausente ou incompleto, interromper e corrigir a change pelo workflow OpenSpec.
2. **TDD obrigatório** — os testes executáveis devem ser escritos e executados **antes** do código de produção correspondente, com falha observável no ciclo Red (CORE-097).
3. **Cada TC-XXX deve ter pelo menos um teste executável** — a rastreabilidade entre Test-Case aprovado e teste executável deve ser mantida.
4. **Scripts Flyway idempotentes** — quando a change produzir migrations, o teste de migration deve demonstrar idempotência no dialeto de banco alvo (CORE-017).
5. **Regras de negócio via Business Rule Chain** — validações de negócio devem usar o padrão BusinessRule/BusinessRuleChain (CORE-018).
6. **Validações de serviço via Service Validator** — validações de serviço devem usar IServiceValidator/HasValidation (CORE-019).
7. **Não commitar sem testes passando** — nenhum commit é aceito sem a suíte de testes da change passando.
8. **Sincronizar specs consolidadas** — após conclusão, atualizar specs em `openspec/specs/<domínio>/<módulo>/` para refletir o estado final do código.

### Regras Recomendadas (SHOULD)

1. **Derivar testes de borda e negativos** — além dos TC-XXX aprovados, o agente SHOULD criar testes de casos de borda e negativos a partir do contrato aprovado.
2. **Usar skill operacional** — quando disponível, a skill `openspec-implementation-cycle` SHOULD ser usada para guiar o agente pelas fases.
3. **Revisão de pares** — antes de arquivar a change, pelo menos um revisor deve validar a implementação contra os artefatos OpenSpec.

## Consequências

### Positivas

- Cada change tem rastreabilidade completa: CDU → RN → TC → teste executável → código.
- Ambiguidades funcionais aparecem antes da implementação de produção.
- Agentes (humanos e IA) seguem o mesmo fluxo, reduzindo inconsistências.
- Regressões são detectadas na fase de Teste, antes do commit.

### Negativas

- O fluxo exige execução adicional de testes e pode aumentar o tempo inicial de uma mudança.
- Cenários de teste mal especificados ainda podem codificar expectativas incompletas.

### Riscos

- Agentes podem tentar "atalhar" o ciclo pulando a fase de Análise ou Requisitos. Mitigação: revisão de pares e verificação de artefatos antes de qualquer commit.

## Links

- **Supersedes:** (nenhum)
- **Superseded-by:** (nenhum)
- **Related ADRs:** CORE-066 (OpenSpec), CORE-053 (CDU), CORE-054 (RN), CORE-097 (TDD com Test-Cases OpenSpec), CORE-012 (Testing Patterns), CORE-018 (Business Rule Chain), CORE-019 (Service Validator)
- **Linked OpenSpec change:** (nenhuma — ADR de metodologia)
- **Skill operacional:** `.agents/skills/openspec-implementation-cycle/SKILL.md`

## Notas

Este ciclo se aplica tanto a desenvolvedores humanos quanto a agentes de IA. A skill correspondente (`openspec-implementation-cycle`) automatiza o roteiro para agentes, mas o ADR é a fonte normativa da decisão.

## Referências

1. CORE-097 — TDD guiado por Test-Cases em changes OpenSpec.
2. CORE-066 — Usar OpenSpec para Especificação.
3. CORE-053 — Usar CDU para Documentação de Casos de Uso.
4. CORE-054 — Usar RN para Documentação de Regras de Negócio.
5. CORE-012 — Testing Patterns.
6. CORE-018 — Usar Business Rule Chain para Validações de Negócio.
7. CORE-019 — Usar Service Validator Pattern para Validações de Serviço.
8. MADR: https://adr.github.io/madr/
9. RFC 2119 — Key words for use in RFCs to Indicate Requirement Levels.
