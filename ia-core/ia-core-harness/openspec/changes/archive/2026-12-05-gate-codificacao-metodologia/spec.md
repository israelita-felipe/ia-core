# Spec: Gate de metodologia de codificação

## Objetivo

Garantir que toda tarefa que cria, corrige ou refatora código aplique as evidências e responsabilidades de Reversa, AIUP, OpenSpec e Alethe, em vez de considerar a existência de uma task OpenSpec suficiente.

## Requisitos Funcionais

- **RF-001 — Reversa antes da geração:** antes de editar código, o agente deve reconhecer o estado real do repositório, escavar padrões e testes existentes, interpretar requisitos/gaps com evidências e registrar o plano de implementação; depois deve revisar o diff contra essas evidências.
- **RF-002 — AIUP como fonte de domínio:** requisitos, CDU/use cases, regras de negócio, test cases e stack/layer skills seguem a estrutura AIUP do projeto (`docs/`). Ausências, ambiguidades ou questões bloqueantes impedem a implementação até resolução/aprovação.
- **RF-003 — OpenSpec como change/task:** OpenSpec controla proposta, design, specs/tarefas de implementação, verificação e arquivamento. Não substitui os artefatos nem as validações AIUP.
- **RF-004 — Implementação alinhada à stack:** o código segue ADRs, arquitetura e skills das camadas documentadas em `docs/architecture/stack.md`, respeitando os padrões do projeto e TDD Red→Green→Refactor.
- **RF-005 — Alethe obrigatório para delegação:** tarefas e subtarefas delegadas usam somente o Alethe global, com classificação e brief verificável; limita-se a uma camada aninhada, o pai aguarda os resultados, e workers não fazem commit.
- **RF-006 — Revisão como gate:** o revisor verifica evidências de RF-001 a RF-005, os testes e o diff. Falha/ausência em item aplicável bloqueia aprovação e avanço da task.
- **RF-007 — Verificação de harness:** health check falha quando a regra canônica, sua vinculação às personas ou os critérios metodológicos obrigatórios estiverem ausentes.
- **RF-008 — Progresso por task:** cada task OpenSpec tem ID estável e, ao iniciar/concluir/bloquear, atualiza `status.json`; conclusão sincroniza a checkbox de `tasks.md` e registra evidência.
- **RF-009 — Prontidão antes do código:** o preflight executa validação OpenSpec e valida UC/RN/TC AIUP existentes, aprovados, em formato válido e rastreáveis a cada task; qualquer falha bloqueia implementação.
- **RF-010 — Alethe verificável:** o health check valida runner, configuração global e ao menos um worker da allowlist sem executar worker; dispatch usa o runner global, espera resultado e não faz fallback direto.
- **RF-011 — Consentimento de arquivamento:** após tasks, testes e revisão concluídos, o agente pergunta ao usuário; arquivamento só é permitido com aprovação explícita registrada e validação final, preservando o histórico.

## Critérios de Aceite

- Agentes de orquestração, implementação e revisão apontam para a regra canônica obrigatória.
- A regra documenta as fases Reversa, as responsabilidades AIUP/OpenSpec e os limites de delegação Alethe.
- O revisor tem critérios explícitos para bloquear código sem evidências do gate.
- `scripts/harness-health.sh` executa a validação de governança e retorna falha se a regra ou seus vínculos obrigatórios forem removidos.
- A validação passa no harness atual e não requer instalação de dependências.
- Concluir task sincroniza checkbox e registro de status; ausência de evidência ou divergência bloqueia o preflight.
- Artefato AIUP ausente, inválido ou não aprovado bloqueia implementação antes de alterar código.
- O wrapper de arquivamento recusa change sem aprovação explícita e sem tasks/validações concluídas.
