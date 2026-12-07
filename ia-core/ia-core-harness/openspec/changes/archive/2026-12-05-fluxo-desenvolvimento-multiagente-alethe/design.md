# Design: Fluxo de Desenvolvimento Multiagente via Alethe

## Visão Geral

O fluxo segue o padrão Reversa (Reconhecimento → Escavação → Interpretação → Geração → Revisão) adaptado para o contexto do ia-core, com integração ao AI Unified Process (CDU/TC/RN em `docs/`) e OpenSpec (tasks de implementação em `openspec/changes/`).

**Separação clara de responsabilidades**:
- **AI Unified Process (AIUP)**: CDU, Casos de Teste e Business Rules em `docs/use_cases/`, `docs/test_cases/`, `docs/business-rules/`
- **OpenSpec**: apenas tasks de implementação de código em `openspec/changes/`
- **Harness**: orquestra o fluxo entre AIUP e OpenSpec via Alethe

## Personas e Responsabilidades

| Persona | Provedor | Modelo | Fase | Responsabilidades |
|---------|----------|--------|------|-------------------|
| Orquestrador | kilo | kilo-auto | todas | Alethe, escolhe provider/modelo por complexidade, delega em paralelo |
| Explorador | kilo | kilo-auto | descricao | Lê código do ia-core, extrai lógica e regras de negócio |
| Extrator de Conhecimento | kilo | kilo-auto | extracao_conhecimento | Extrai conceitos de engenharia com nível de confiança |
| Validador de Confiança | claude | claude-3-5-sonnet | validacao_confianca | Valida regras extraídas, classifica nível de confiança |
| Analista | claude | claude-3-5-sonnet | especificar_aup | Gera CDU, TC, RN em `docs/` (AIUP) |
| Gerador OpenSpec | kilo | kilo-auto | gerar_openspec | Converte requisitos aprovados em tasks OpenSpec de código |
| Codificador | codex | codex | implementar | Implementa tasks OpenSpec no ia-core via Alethe |
| CodeReview | claude | claude-3-5-sonnet | code_review | Avalia código após implementação mínima |
| Arquiteto | claude | claude-3-5-sonnet | especificar_aup | Decisões arquiteturais e ADRs |
| Sincronizador de Rastreabilidade | kilo | kilo-auto | sincronizar_rastreabilidade | Atualiza matrizes de rastreabilidade em `rastreabilidade/` |

## Fluxo de Fases

```
Fase 1: Descrição
  └─> Explorador lê código → gera panorama inicial

Fase 2: Extração de Conhecimento
  └─> Extrator de Conhecimento extrai regras com nível de confiança

Fase 3: Validação de Confiança
  └─> Validador de Confiança classifica regras (CONFIRMED/INFERRED/GAP)

Fase 4: Especificação AUP
  └─> Analista gera CDU/TC/RN em docs/ (AIUP)
  └─> Arquiteto valida decisões arquiteturais

Fase 5: Geração OpenSpec
  └─> Gerador OpenSpec cria tasks de implementação em openspec/changes/
  └─> CDU/TC/RN permanecem em docs/ (NÃO são artefatos OpenSpec)

Fase 6: Implementação
  └─> Codificador implementa task OpenSpec (dry-run primeiro)

Fase 7: Code Review
  └─> CodeReview avalia código → aprova ou rejeita

Fase 8: Sincronização de Rastreabilidade
  └─> Sincronizador atualiza matrizes em rastreabilidade/

Fase 9: Aprovação
  └─> Task OpenSpec marcada como concluída
  └─> state.json atualizado
```

## Estado do Projeto (JSON)

Arquivo: `state.json` (raiz do harness)

Campos principais:
- `fase_atual`: fase em que o projeto se encontra
- `tasks_openspec`: lista de tasks com status (pendente, em_andamento, concluída, aprovada_code_review)
- `provider_por_tarefa`: mapeamento task → provedor/modelo
- `aprovacao_code_review`: task → aprovado/rejeitado
- `personas`: configuração de provedor/modelo por persona
- `fluxo`: sequência ordenada de fases
- `checkpoints`: histórico de timestamps por fase

## Regras Obrigatórias

1. **Nenhum código de produção antes dos requisitos validados** (ADR CORE-098)
2. **TDD obrigatório** (Red→Green→Refactor) para cada task
3. **Cada TC-XXX com pelo menos um teste executável** (responsabilidade do AIUP)
4. **Flyway idempotente** quando houver mudança de banco
5. **Não commitar sem testes passando**
6. **Sincronizar rastreabilidade ao final** (responsabilidade do Sincronizador)
7. **Code review obrigatório** antes de avançar para próxima task
8. **Dry-run obrigatório** para orquestração não solicitada
9. **Workers não fazem commit** (regra de delegação via Alethe)
10. **CDU/TC/RN são do AIUP, não do OpenSpec** (separação de responsabilidades)

## Integração com Repositórios

### ia-core (repositório de código)
- Não é modificado diretamente pelo harness
- Código de produção fica aqui
- Tasks OpenSpec podem ser geradas em `openspec/changes/` via symlink

### Biblia (herança híbrida)
- Herda de ia-core via symlinks
- Tem suas próprias changes

## Script de Harness

`scripts/install-harness.sh` instala:
- OpenSpec CLI (`@fission-ai/openspec`)
- Alethe skill (do workspace)
- Kilo CLI
- Junie CLI
- Claude Code
- Codex CLI
- Configura `config/projects.json` com caminhos dos projetos

## Critérios de Complexidade para Seleção de Provider

| Complexidade | Provedor | Modelo | Uso |
|-------------|----------|--------|-----|
| Baixa | kilo | kilo-auto | Exploração simples, leitura de código |
| Média | kilo | kilo-balanced | Geração de specs, implementação simples |
| Alta | claude | claude-3-5-sonnet | Code review, análise complexa, arquitetura |
| Crítica | codex | codex | Implementação de tasks complexas |
