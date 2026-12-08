# Proposta — Adaptação de Conceitos de Engenharia ao ia-core-harness

## Resumo Executivo

Integrar práticas de extração de especificações a partir de código existente, rastreabilidade spec-código-teste, decisões arquiteturais documentadas e progresso persistido entre sessões ao fluxo atual do ia-core-harness (AIUP + OpenSpec + Alethe como orquestrador).

## Problema

O ia-core-harness atualmente opera com fluxo OpenSpec (proposal → spec → design → tasks → implementação) mas não possui:
- Extração de conhecimento implícito de código existente
- Rastreabilidade bidirecional entre especificação, código e testes
- Nível de confiança nas afirmações das especificações
- Progresso persistido entre sessões para retomada segura
- CDU, RN e TC padronizados no AIUP (estão dispersos no OpenSpec)

## Objetivo

Adaptar conceitos de engenharia de software ao harness para permitir:
1. Extrair especificações a partir de código existente sem modificá-lo
2. Manter rastreabilidade bidirecional spec ↔ código ↔ teste
3. Persistir estado entre sessões via state.json na raiz do projeto
4. Consolidar CDU, RN e TC no AIUP, removendo-os do OpenSpec

## Escopo

### Incluído
- Criação de `state.json` na raiz do projeto
- Criação de pasta `rastreabilidade/` com matrizes spec-código e código-spec
- Criação de pasta `docs/architecture/decisions/retroativos/` para ADRs extraídos
- Criação de personas: Extrator de Conhecimento, Validador de Confiança, Sincronizador de Rastreabilidade
- Migração de CDU, RN e TC do OpenSpec para o AIUP
- Fluxo de extração: descrição → extração_conhecimento → validacao_confianca → especificar_aup → gerar_openspec → implementar → code_review → sincronizar_rastreabilidade → aprovado

### Não Incluído
- Modificação de código existente do projeto alvo
- Manifesto SHA-256 para atualizações seguras
- Pastas `conhecimento/`, `especificacoes/`, `addenda/` (cobertas por AIUP e OpenSpec)

## Stakeholders

- Orquestrador do harware
- Time de desenvolvimento ia-core
- Time de desenvolvimento biblia

## Critérios de Sucesso

- state.json criado e funcional na raiz do projeto
- Matrizes de rastreabilidade criadas e populadas
- CDU, RN e TC migrados do OpenSpec para o AIUP
- Pelo menos 1 extração de conhecimento executada com sucesso
- Health check do harness passando (HARNESS SAUDAVEL)