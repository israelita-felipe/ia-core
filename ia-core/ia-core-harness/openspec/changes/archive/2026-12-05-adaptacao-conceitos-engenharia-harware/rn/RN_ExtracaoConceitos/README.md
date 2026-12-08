# RN — Extração de Conceitos de Engenharia

## Visão Geral

Este documento especifica as regras de negócio para a adaptação de conceitos de engenharia ao ia-core-harness, garantindo rastreabilidade, não destrutividade e nível de confiança em todas as especificações geradas a partir de código existente.

## Referência

| Campo | Valor |
|-------|-------|
| CDU | CDU001-ExtracaoConceitosEngenharia |
| Service | Orquestrador do harware |
| Módulo | ia-core-harness |
| Change Fonte | adaptacao-conceitos-engenharia-harware |

## Regras de Negócio

### RN-ENG-001: Não Destrutividade do Projeto Alvo

| Campo | Valor |
|-------|-------|
| Nome | Não Destrutividade |
| Descrição | Agentes de extração NUNCA modificam ou excluem arquivos existentes do projeto alvo. Toda escrita fica restrita a `docs/`, `openspec/`, `state.json`, `config.toml`, `plan.md`, `rastreabilidade/`. |
| Critérios | Nenhum arquivo do projeto alvo é modificado durante a extração |
| Severidade | ERRO |
| Referência CDU | CDU001-ExtracaoConceitosEngenharia |

**Padrão de Implementação**: Antes de qualquer operação de escrita, o agente deve verificar se o caminho de destino está dentro das pastas permitidas (`docs/`, `openspec/`, `rastreabilidade/` ou raiz para `state.json`, `config.toml`, `plan.md`).

### RN-ENG-002: Nível de Confiança Obrigatório

| Campo | Valor |
|-------|-------|
| Nome | Nível de Confiança |
| Descrição | Toda afirmação na especificação DEVE ser classificada com um dos níveis: 🟢 CONFIRMED (extraída diretamente do código com arquivo e linha), 🟡 INFERRED (deduzida de padrões, pode estar incorreta), 🔴 GAP (não determinável do código, requer validação humana). |
| Critérios | 100% das afirmações na especificação têm nível de confiança definido |
| Severidade | ERRO |
| Referência CDU | CDU001-ExtracaoConceitosEngenharia |

**Padrão de Implementação**: Cada entrada na especificação deve incluir o campo `confianca` com um dos valores: `confirmado`, `inferido`, `gap`. Especificações com nível `gap` não podem ser aprovadas sem validação humana explícita.

### RN-ENG-003: Rastreabilidade Bidirecional Obrigatória

| Campo | Valor |
|-------|-------|
| Nome | Rastreabilidade Bidirecional |
| Descrição | Toda especificação gerada a partir de código existente DEVE ter entrada em ambas as matrizes: `rastreabilidade/spec-impact-matrix.md` (qual spec impacta qual código) e `rastreabilidade/code-spec-matrix.md` (qual arquivo de código corresponde a qual spec). |
| Critérios | 100% das specs têm entrada em ambas as matrizes |
| Severidade | ERRO |
| Referência CDU | CDU001-ExtracaoConceitosEngenharia |

**Padrão de Implementação**: Após cada implementação, o Sincronizador de Rastreabilidade deve atualizar ambas as matrizes antes de permitir a aprovação da change.

### RN-ENG-004: Persistência de Estado entre Sessões

| Campo | Valor |
|-------|-------|
| Nome | Persistência de Estado |
| Descrição | `state.json` DEVE ser persistido na raiz do projeto antes de qualquer mudança de fase. O arquivo deve conter: fase atual, última atualização, tasks OpenSpec, provider por tarefa, aprovações, matriz de rastreabilidade e checkpoints. |
| Critérios | state.json existe e é atualizado a cada mudança de fase |
| Severidade | ERRO |
| Referência CDU | CDU001-ExtracaoConceitosEngenharia |

**Padrão de Implementação**: Antes de transitar de uma fase para outra, o Orquestrador deve gravar o `state.json` com a fase atual, checkpoint e timestamp.

### RN-ENG-005: Migração de CDU/RN/TC para AIUP

| Campo | Valor |
|-------|-------|
| Nome | Migração para AIUP |
| Descrição | Após aprovação de uma change OpenSpec, CDU, RN e TC DEVEM ser migrados do OpenSpec para o AIUP: CDU → `docs/use_cases/`, RN → `openspec/specs/<modulo>/specification/`, TC → `docs/test_cases/`. |
| Critérios | Após aprovação, as pastas `cdu/`, `rn/`, `test-cases/` não existem mais em `openspec/changes/<change>/` |
| Severidade | AVISO |
| Referência CDU | CDU001-ExtracaoConceitosEngenharia |

**Padrão de Implementação**: O Sincronizador de Rastreabilidade é responsável por copiar os artefatos do OpenSpec para o AIUP após aprovação e remover as pastas de origem no OpenSpec.

### RN-ENG-006: Controle de Sessão (CONTINUAR)

| Campo | Valor |
|-------|-------|
| Nome | Controle de Sessão |
| Descrição | O Orquestrador DEVE pausar entre agentes e aguardar confirmação explícita (`CONTINUAR`) antes de avançar para a próxima fase. |
| Critérios | Nenhuma transição de fase ocorre sem confirmação explícita |
| Severidade | AVISO |
| Referência CDU | CDU001-ExtracaoConceitosEngenharia |

**Padrão de Implementação**: O Orquestrador exibe o estado atual e aguarda input do usuário antes de delegar para o próximo agente.

### RN-ENG-007: Dry-run Obrigatório

| Campo | Valor |
|-------|-------|
| Nome | Dry-run Obrigatório |
| Descrição | Para orquestração não solicitada pelo usuário, dry-run DEVE ser executado antes da implementação real. |
| Critérios | Toda orquestração não solicitada executa dry-run primeiro |
| Severidade | AVISO |
| Referência CDU | CDU001-ExtracaoConceitosEngenharia |

**Padrão de Implementação**: Antes de qualquer ação destrutiva ou de escrita, o agente executa em modo dry-run para validar o impacto.

### RN-ENG-008: Proibição de Commit por Workers

| Campo | Valor |
|-------|-------|
| Nome | Proibição de Commit |
| Descrição | Workers da Alethe NÃO podem fazer commit. O commit é feito pelo humano ou por processo separado após aprovação do CodeReview. |
| Critérios | Nenhum commit é feito por workers automatizados |
| Severidade | ERRO |
| Referência CDU | CDU001-ExtracaoConceitosEngenharia |

**Padrão de Implementação**: Workers deixam o código pronto para revisão. O commit é feito apenas após aprovação explícita do CodeReview.

## Padrão de Implementação

Todas as regras de negócio desta change seguem o padrão Business Rule Chain (ADR-018) e Service Validator (ADR-019), com interface `BusinessRule<T>` e código único no formato `ENG_XXX`.

## Rastreabilidade

- Change: adaptacao-conceitos-engenharia-harware
- CDU: CDU001-ExtracaoConceitosEngenharia
- Especificação: spec.md
- Design: design.md