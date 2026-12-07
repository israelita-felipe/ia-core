# Inventário do harness

`.agents/` é a fonte canônica de instruções, regras, ADRs, skills, comandos,
agentes, scripts e artefatos OpenSpec. Configurações MCP compartilhadas também
devem residir em `.agents/mcp/`.

## Política de versões

Dependências de harness devem usar versões exatas e lockfiles versionados; o
health check valida consistência entre manifestos e lockfiles. Comandos MCP
baseados em npm devem fixar a versão do pacote, sem tags móveis como `latest`.
Exceções somente podem ser usadas quando justificadas e registradas neste
inventário.

| Diretório | Situação | Conteúdo consumido |
|---|---|---|
| `.agents/` | Obrigatório; fonte canônica | Conteúdo completo do harness |
| `.kilo/` | Adaptador obrigatório | Regras, ADRs e skills |
| `.kilocode/` | Adaptador obrigatório | Regras, ADRs e skills |
| `.aiassistant/` | Adaptador obrigatório | Regras, ADRs e skills |
| `.ai/` | Adaptador obrigatório | ADRs e skills |
| `.github/skills/` | Opcional; não configurado | Espelho de skills para GitHub Copilot |

O ia-core não possui configuração MCP compartilhada atualmente. Se uma for
adotada, `.agents/mcp/` será sua fonte canônica.

## Roteamento de tarefas

Todas as tarefas e subtarefas delegadas passam pela configuração global do
Alethe (`${XDG_CONFIG_HOME}/alethe` ou `~/.config/alethe`), nunca por cópias
específicas de agente, workspace ou provedor. Antes de cada despacho, classifique
a tarefa como `baixa`, `media`, `alta` ou `critica` e inclua a classificação no
brief. Alethe escolhe o destino elegível; o chamador não fixa provider, modelo
ou esforço. Subtarefas também usam Alethe, e o worker pai aguarda o resultado;
limite a uma única camada aninhada. Consulte a skill canônica
`.agents/skills/delegate-tasks-via-alethe/SKILL.md` e a regra
`.agents/rules/delegate-tasks-via-alethe.md`.

## Gate de codificação

Antes do código, `scripts/validate_change_readiness.py <change>` valida formato,
aprovação e rastreabilidade AIUP/OpenSpec. `scripts/update_change_task.py` mantém
progresso/evidências em `state.json` sincronizados com `tasks.md` por task. O
arquivamento exige pergunta/resposta afirmativa e passa por
`scripts/archive_change.py`; o histórico nunca é removido.

CDU (casos de uso), RN (regras de negócio) e TC (casos de teste) são gerenciados
pelo AIUP em `docs/use_cases/`, `docs/business-rules/` e `docs/test_cases/`
respectivamente — o OpenSpec apenas vincula a tarefa a esses artefatos por
referência, sem duplicar nem mover a fonte de verdade.

Toda mudança de código segue também a regra canônica
`.agents/rules/coding-methodology-governance.md`, aplicada pelo orquestrador,
implementador e revisor. Ela integra o percurso Reversa, artefatos e skills AIUP
em `docs/`, tasks OpenSpec e delegação global Alethe. O health check valida a
presença da regra e seus vínculos às personas para evitar regressão silenciosa.
