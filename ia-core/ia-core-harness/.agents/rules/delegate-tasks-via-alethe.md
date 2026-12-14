---
name: delegate-tasks-via-alethe
description: >
  Estabelece que todas as tarefas delegadas, inclusive subtarefas, passam pela
  configuração global do Alethe, sem seleção direta de provider/modelo ou
  subagentes específicos de provedor; o pai aguarda o resultado.
category: governance
when_to_use: Ative para todo roteamento de tarefa do harness e antes de cada delegação ou subtarefa.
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
  persona: "delegate-tasks-via-alethe"
  argument-hint: "[descrição da tarefa] | [classificação: baixa|media|alta|critica]"
  fase: "governanca"
  rede: "ia-core-harness"
  permissions:
    read: allow
    glob: allow
    grep: allow
    list: allow
---

# Regra: Delegação de Tarefas via Alethe

## Escopo
Todo roteamento de tarefa do harness e toda delegação ou subtarefa devem usar a
configuração GLOBAL do Alethe. Nunca use cópias específicas de provedor ou
workspace, nem invoque diretamente subagentes/tools de um provedor.

## Regras Obrigatórias

1. **Configuração global**: Use `${XDG_CONFIG_HOME}/alethe` quando XDG_CONFIG_HOME estiver definido; caso contrário, use `~/.config/alethe`. A skill canônica é `~/.agents/skills/alethe`.
2. **Passive mode por padrão**: Alethe opera em modo passivo, aguardando aprovação humana antes de executar ações destrutivas.
3. **Dry-run obrigatório**: Para orquestração não solicitada, dry-run deve ser executado primeiro.
4. **Rastreabilidade de briefs**: Toda tarefa deve ter um brief vinculado ao CDU/TC de origem.
5. **Proibição de commit por workers**: Workers da Alethe NÃO podem fazer commit. O commit é feito pelo humano ou por processo separado após aprovação.
6. **Classificação obrigatória**: antes de cada despacho, classifique a tarefa ou subtarefa como `baixa`, `media`, `alta` ou `critica` e inclua essa classificação no brief do worker.
7. **Seleção delegada**: o chamador passa a descrição e classificação; Alethe escolhe entre Kilo `kilo-auto/free` e Junie `junie-lite` para cada tarefa, sem provider/modelo fixado pelo chamador.
8. **Delegações exclusivamente por Alethe**: Toda subtarefa também é enviada ao Alethe, que seleciona seu destino independentemente. Não invoque subagentes ou ferramentas de provedor diretamente.
9. **Limite aninhado e espera**: Permita no máximo uma camada aninhada; o worker pai deve aguardar o resultado antes de prosseguir. Um worker aninhado não pode iniciar outra delegação Alethe.

## Classificação de Complexidade (entregue ao Alethe)

| Classificação | Uso típico |
|-------------|------------|
| Baixa | Exploração simples, leitura de código |
| Media | Geração de specs, implementação simples |
| Alta | Code review, análise complexa, arquitetura |
| Critica | Implementação de tasks complexas |

## Fluxo de Delegação

1. Orquestrador recebe uma tarefa.
2. Orquestrador classifica a tarefa e prepara um brief verificável.
3. Orquestrador envia tarefa pela configuração GLOBAL do Alethe, sem pin de provider/modelo.
4. Alethe decide provider/modelo dentro da allowlist aprovada.
5. Antes de cada despacho de subtarefa, o worker pai a classifica e envia pelo Alethe global.
6. O worker pai aguarda o resultado; um worker aninhado não pode delegar novamente.
7. Código é revisado no fluxo aprovado.
8. Após aprovação, a tarefa é marcada como concluída no estado-projeto.json.

Consulte `.agents/skills/delegate-tasks-via-alethe/SKILL.md` para o fluxo de
execução do runner global e os critérios de classificação.

## Arquivos Relacionados
- `.agents/estado-projeto.json` - estado do projeto com provider_por_tarefa e aprovacao_code_review
- `.agents/skills/codificador/SKILL.md` - skill do codificador
- `.agents/skills/codereview/SKILL.md` - skill do code review
- Change: fluxo-desenvolvimento-multiagente-alethe
