# UC-055 - Implementar mudança seguindo a metodologia do harness

## Identificador
UC-055

## Objetivo
Garantir que toda implementação do harness seja orientada pelo código existente,
por requisitos/artefatos AIUP aprovados e pela stack, controlada por tasks
OpenSpec e delegada pelo Alethe global quando necessário.

## Atores
- Orquestrador/desenvolvedor
- Agente implementador
- Revisor de código

## Pré-condições
- Change e task OpenSpec aprovadas.
- Requisitos, regras, test cases e stack AIUP relevantes disponíveis e aprovados.
- ADRs aplicáveis identificados.
- Alethe global disponível se houver delegação.

## Fluxo principal
1. Confirmar repositório, worktree, escopo permitido e pontos de entrada.
2. Escavar código, callers, testes, documentação e padrões; registrar evidências.
3. Interpretar requisitos AIUP e identificar ambiguidades/gaps; bloquear se houver
   decisão impeditiva ausente.
4. Preparar brief Alethe classificado, com caminhos, critérios, checks e restrições;
   aguardar resultado quando houver worker.
5. Criar e executar o teste de comportamento (Red), implementar o incremento mínimo
   (Green) e refatorar seguindo stack/skills das camadas.
6. Revisar diff, rastreabilidade, testes e restrições antes de avançar a task.

## Pós-condições
- Código e testes satisfazem os critérios aprovados.
- Evidências, checks e eventuais limitações são reportados.
- Gaps bloqueantes permanecem explícitos e impedem aprovação.

## Metadados
- Status: Approved

## Fluxo principal
1. Registrar a evidência Reversa e identificar os artefatos UC, RN e TC aplicáveis.
2. Validar formato, aprovação e rastreabilidade AIUP/OpenSpec antes de editar código.
3. Atualizar status da task para `in_progress`; implementar com TDD e Alethe quando houver dispatch.
4. Ao concluir, registrar evidência em `state.json.change_tracking` e sincronizar a task em `tasks.md`.
5. Revisar e executar validações/testes; quando todas as tasks terminarem, solicitar autorização explícita antes de arquivar.

## Fluxos alternativos
- **A1 - Artefato ou stack ausente:** parar antes de editar código e encaminhar ao
  workflow AIUP para completar e aprovar a fonte canônica.
- **A2 - Implementação delegada:** usar apenas Alethe global; limitar aninhamento
  a uma camada; workers não escolhem provider/modelo nem fazem commit/push.
- **A3 - Revisão reprovada:** corrigir a causa ou resolver o contrato pelo fluxo
  responsável e repetir a revisão.

## Rastreabilidade
- Regra: `docs/business-rules/RN-HARNESS-001-metodologia-de-codificacao.md`
- Test case: `docs/test_cases/TC-CDU055-metodologia-de-codificacao.md`
- Status: `Approved` para esta change, conforme solicitação explícita do usuário de corrigir o fluxo metodológico.
- Change OpenSpec: `openspec/changes/2026-12-05-gate-codificacao-metodologia/`
- Gate: `.agents/rules/coding-methodology-governance.md`

---
*Documento canônico AIUP; OpenSpec changes devem referenciar este arquivo.*
