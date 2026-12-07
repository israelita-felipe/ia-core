# Proposal: Fluxo de Desenvolvimento Multiagente via Alethe

## Identificação

| Campo | Valor |
|-------|-------|
| Change | fluxo-desenvolvimento-multiagente-alethe |
| Nome | Fluxo de Desenvolvimento Multiagente via Alethe |
| Tipo | Evolução de processo - Orquestração de desenvolvimento multiagente |
| Módulo alvo | ia-core-harness (orquestra trabalho no repositório ia-core) |
| Domínio | Processo de desenvolvimento de software assistido por IA |
| Status | Proposed |
| Versão | 1.1.0 |
| Data | 2026-12-05 |
| Autor | DevAssist |

## Resumo Executivo

Este fluxo integra três frameworks comprovados (Reversa, AI Unified Process e OpenSpec) em um pipeline multiagente orquestrado por Alethe. O objetivo é garantir que nenhuma linha de código seja escrita sem antes:

1. **Explorar** o código existente (persona Explorador - extrair lógica e regras de negócio)
2. **Extrair conhecimento** com nível de confiança (persona Extrator de Conhecimento)
3. **Validar confiança** das regras extraídas (persona Validador de Confiança)
4. **Elicitar requisitos** e gerar casos de uso/teste (persona Analista - AI Unified Process)
5. **Especificar CDU/TC** no AI Unified Process (docs/use_cases/, docs/test_cases/)
6. **Gerar tasks OpenSpec** apenas para implementação de código (persona Gerador OpenSpec)
7. **Implementar** apenas tasks aprovadas via Alethe (persona Codificador)
8. **Revisar** código antes de avançar (persona CodeReview)
9. **Sincronizar** rastreabilidade (persona Sincronizador de Rastreabilidade)
10. **Persistir** estado em JSON para rastreabilidade (tipo Reversa `.reversa/state.json`)

## Motivação

Atualmente o fluxo de desenvolvimento no ia-core está fragmentado:
- CDU/TC existem em `docs/` mas não geram automaticamente tasks OpenSpec para implementação
- Tasks OpenSpec existem mas não são marcadas como concluídas automaticamente após implementação aprovada
- Não há gate de code review entre tarefas
- Não há estado persistente do projeto que indique em que fase cada mudança está
- Não há separação clara entre responsabilidades do AIUP (CDU/TC) e OpenSpec (tasks de código)

## Escopo

### Incluído

1. **Projeto `ia-core-harness`** - orquestração centralizada, não modifica o ia-core
2. **Estado do projeto** - `state.json` na raiz com fase atual, tasks, providers, aprovações
3. **Personas de agente** - Explorador, Extrator de Conhecimento, Validador de Confiança, Analista, Gerador OpenSpec, Codificador, CodeReview, Arquiteto, Sincronizador de Rastreabilidade, Orquestrador
4. **Script de instalação** - `scripts/install-harness.sh` instala CLIs (kilo, junie, claude, codex, openspec, aiup, alethe)
5. **Change OpenSpec** - `fluxo-desenvolvimento-multiagente-alethe` com todos os artefatos
6. **Script de harness** que trabalha no ia-core sem modificá-lo diretamente
7. **Rastreabilidade** - matrizes em `rastreabilidade/`

### Não Incluído

1. **CDU, RN e Casos de Teste** - são artefatos do AI Unified Process (AIUP), gerenciados em `docs/use_cases/`, `docs/test_cases/` e `docs/business-rules/`, NÃO são responsabilidade do fluxo OpenSpec
2. Implementação dos providers de LLM (Kilo, OpenAI, Anthropic) - change separada
3. Alteração no modelo de dados do ia-core
4. Alteração na UI (Vaadin views)
5. Configuração de MCP compartilhada (será adicionada posteriormente)

## Resultados Esperados

- Cada mudança de código no ia-core reflita uma task OpenSpec marcada como concluída
- Progresso verificável via `state.json`
- Code review obrigatório antes de avançar para a próxima task
- Multiagente: alethe escolhe provider/modelo por complexidade da tarefa
- Delegação paralela de tarefas independentes ao alethe
- Nenhuma modificação direta no repositório ia-core pelo harness
- CDU/TC/RN permanecem sob responsabilidade do AIUP em `docs/`

## Riscos e Mitigações

| Risco | Probabilidade | Impacto | Mitigação |
|-------|---------------|---------|-----------|
| Desvio entre estado JSON e realidade do código | Média | Alto | Sincronização periódica do estado com git status |
| Code review se torna gargalo | Média | Médio | CodeReview usa modelo forte (claude) para avaliação rápida |
| Alethe escolhe provider inadequado | Baixa | Médio | Critérios de complexidade documentados no state.json |
| Herança híbrida (symlinks) quebrar | Baixa | Médio | Documentar caminhos absolutos no config/projects.json |
| Confusão entre CDU/TC (AIUP) e tasks (OpenSpec) | Média | Médio | Documentar separação clara de responsabilidades |

## Artefatos Relacionados

- ADR CORE-098: Ciclo de Implementação de Agentes
- ADR CORE-102: Separação OpenSpec/AUP
- Reversa: `.reversa/state.json` (inspiração para state.json)
- AIUP: `docs/use_cases/`, `docs/test_cases/` (CDU/TC - responsabilidade do AIUP)
- OpenSpec: `openspec/changes/` (tasks de implementação - responsabilidade do OpenSpec)
- Business Rules: `docs/business-rules/` (RN - responsabilidade do AIUP)
- Rastreabilidade: `rastreabilidade/`

## Aprovação

Pendente aprovação do usuário.
