---
name: delegate-tasks-via-alethe
description: >
  Classifica cada tarefa e subtarefa antes do despacho e orienta o uso exclusivo
  da configuração global do Alethe, incluindo espera pelo resultado aninhado.
category: orchestration
when_to_use: Antes de encaminhar qualquer tarefa ou subtarefa do ia-core-harness.
tools:
  - Read
  - Grep
  - Glob
  - List
  - Bash
schema_version: "1"
protocol: skill
readonly: false
metadata:
  version: "1.0.0"
  argument-hint: "[tarefa] | [classificacao: baixa|media|alta|critica]"
  fase: "classificar_e_delegar"
  rede: "ia-core-harness"
---

# Delegar tarefas via Alethe

## Objetivo

Classificar a tarefa antes de cada despacho e entregá-la ao Alethe do sistema.
O Alethe global escolhe o destino elegível; este skill nunca seleciona nem fixa
provider, modelo ou esforço.

## Procedimento obrigatório

1. **Classifique antes de despachar.** Atribua uma classificação a cada tarefa,
   inclusive a cada subtarefa, antes de encaminhá-la:

   | Classificação | Critério |
   | --- | --- |
   | `baixa` | Leitura, consulta ou mudança pequena com escopo evidente. |
   | `media` | Implementação delimitada com testes e critérios de aceite claros. |
   | `alta` | Investigação ou mudança que cruza módulos, contratos ou fluxos. |
   | `critica` | Alto impacto, risco de dados/segurança ou várias decisões relevantes. |

   A classificação informa o planejamento do Alethe; não determina provider,
   modelo, esforço, quantidade de workers ou permissão para executar.

2. **Prepare um brief executável.** Inclua objetivo, contexto, arquivos/áreas
   permitidos, restrições, critérios verificáveis de conclusão e a classificação.
   Coloque a classificação no brief de cada worker; ela orienta o planejamento,
   mas não fixa a seleção do Alethe. Separe subtarefas independentes e classifique
   cada uma individualmente. Não inclua credenciais, tokens ou conteúdo
   confidencial no brief.

3. **Use somente o Alethe global.** Resolva a configuração em
   `${XDG_CONFIG_HOME}/alethe` quando `XDG_CONFIG_HOME` estiver definido; caso
   contrário, em `~/.config/alethe`. A skill canônica fica em
   `~/.agents/skills/alethe`. Consulte `policy show` e siga o backend e o fluxo
   descritos pela skill canônica. No backend `skill`, use o runner global:
   `python3 ~/.agents/skills/alethe/scripts/orchestrate.py`. Crie/valide o plano,
   execute `run <plano> --in current --detach` e chame `wait [--timeout N]` até
   `done` ser verdadeiro. Omita `--policy` para preservar a configuração global
   efetiva. Respeite as verificações de quota e privacidade da política; se
   exigirem aprovação, pause e reporte o bloqueio. Nunca use cópias em diretórios
   de agentes, workspaces ou provedores.

4. **Deixe o Alethe escolher.** Encaminhe o brief e a classificação ao Alethe
   para cada tarefa. Não fixe provider, modelo, esforço ou seleção do pai na
   subtarefa. A allowlist e o playbook da configuração global são a autoridade.
   Não invoque diretamente CLIs de provider, subagentes ou ferramentas de outro
   agente como substituto do despacho pelo Alethe.

5. **Espere pelo resultado.** Se um worker de profundidade zero delegar uma
   subtarefa, classifique-a e inicie-a pela configuração global do Alethe
   conforme o fluxo canônico; no backend `skill`, execute `wait` para a
   orquestração iniciada. Só então prossiga ou devolva o próprio resultado.
   Avalie e inclua o resultado da subtarefa no handoff pai.

6. **Respeite o limite.** É permitida no máximo uma camada aninhada. Um worker
   aninhado não pode iniciar outra orquestração. Se a configuração global estiver
   ausente, a classificação estiver faltando, a validação falhar ou o limite for
   atingido, não faça fallback para um provider direto nem para uma configuração
   local; reporte o bloqueio ao chamador.

## Handoff esperado

Informe ao Alethe a classificação, o brief, o resultado esperado e os limites de
execução. No retorno, registre o status da orquestração, o resultado do worker e
quais critérios de aceite foram satisfeitos. Não declare sucesso se a execução
ou uma subtarefa aguardada tiver falhado ou não tiver terminado.
