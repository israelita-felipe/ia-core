---
name: domain-artifacts-governance
description: >
  Requer CDU, RN e Test-Case OpenSpec antes de implementar uma change.
category: governance
when_to_use: Ative antes de implementar qualquer mudança funcional no projeto, validando a presença de cdu/, rn/ e test-cases/ na change ativa de OpenSpec.
tools:
  - Read
  - Grep
  - Glob
  - List
schema_version: "1"
protocol: rules
readonly: true
metadata:
  version: "1.0.0"
  persona: "domain-artifacts-governance"
  argument-hint: "[nome da change] | [módulo alvo]"
  fase: "governanca"
  rede: "ia-core-harness"
  permissions:
    read: allow
    glob: allow
    grep: allow
    list: allow
---

# Governança de artefatos AIUP e OpenSpec

Antes de implementar uma mudança funcional, identifique a change ativa/aprovada
em `openspec/changes/` e valide os artefatos padrão OpenSpec (`proposal.md`,
`spec.md` ou `specs/`, `design.md`, `tasks.md`). CDU/use cases, regras de negócio,
test cases e stack são artefatos AIUP, com fonte canônica em `docs/`; não exija
cópias deles dentro da change OpenSpec. A task deve referenciar os artefatos AIUP
relevantes e só pode avançar quando o contrato e as decisões necessárias estiverem
completos e aprovados.

## Localização e rastreabilidade

- Mantenha use cases em `docs/use_cases/`, business rules em
  `docs/business-rules/` e test cases em `docs/test_cases/`, conforme o AIUP.
- Mantenha a stack técnica em `docs/architecture/stack.md` e consulte skills
  AIUP apropriadas para as camadas e testes afetados.
- Os testes executáveis permanecem em `src/test/java/`; `src/test/resources/`
  contém somente recursos de teste, não novos documentos Test-Case.
- Cada cenário documentado deve mapear para um teste executável e preservar a
  rastreabilidade ao use case/CDU e à RN aplicável; a task OpenSpec referencia
  esses artefatos, mas não passa a ser sua fonte canônica.

## Rastreabilidade com ADRs
- Quando houver **decisão arquitetural significativa** com trade-offs (impacto em múltiplos módulos, mudança estrutural, definição de padrões), crie/atualize um ADR seguindo a governança em `Biblia/.agents/adr/README.md` ou `ia-core/.agents/adr/README.md`.
- Adicione **`Linked OpenSpec change: <nome-change>`** ao ADR criado/atualizado no contexto da change.
- **Nunca delete ADRs históricos** - marque como `Superseded` com links cruzados.
- Use `.agents/rules/` para guias operacionais/constraints; use `docs/architecture/decisions/` para decisões arquiteturais.

## Validação e ciclo de vida
- Valide a change com `openspec validate <change>` antes de considerar pronta para aplicação/arquivamento.
- Utilize skills OpenSpec quando apropriado (`openspec-create-domain-artifacts`, `openspec-apply-change`, `openspec-verify-change`, `openspec-archive-change`).
- Mantenha rastreabilidade entre CDU/RN/Test-Case, ADRs (quando aplicável) e implementação.

## Aprovação

Não inicie a implementação até que a change OpenSpec e os artefatos AIUP
necessários estejam completos, validados e aprovados pelo usuário. Se um artefato
AIUP estiver ausente, encaminhe sua criação/atualização ao fluxo AIUP; não o
substitua por instruções inline nem crie uma cópia concorrente na change.
