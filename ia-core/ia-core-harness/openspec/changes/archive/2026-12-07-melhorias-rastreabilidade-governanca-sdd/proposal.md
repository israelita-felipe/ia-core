# Proposal: Melhorias de Rastreabilidade e Governança SDD

## Why

A avaliação do fluxo OpenSpec + AIUP identificou gaps críticos que impactam a maturidade do Spec-Driven Development no ia-core:

- **Confidence report vazio:** A infraestrutura de marcação de confiança (🟢/🟡/🔴) existe mas não é usada sistematicamente, impedindo visibilidade da qualidade das asserções
- **ADRs retroativos incompletos:** O processo de extração de decisões arquiteturais implícitas do código legado está parado, deixando decisões importantes não documentadas
- **Traceabilidade causal ausente:** Não há rastreamento SPEC ↔ CODE ↔ TEST ↔ BUG para defeitos, dificultando análise de impacto e debugging
- **Estágio físico não rastreado:** O estado atual dos artefatos em `docs/` não é monitorado, impedindo detecção de divergências
- **Specs de UI e banco vazias:** Estruturas preparadas mas não populadas, deixando lacunas na documentação de legado

Esses gaps impedem que o projeto atinja seu potencial de maturidade Spec-Anchored e reduzem a eficácia dos gates de governança.

## What Changes

Implementar as melhorias críticas e de alta prioridade identificadas no relatório de avaliação:

1. **Automatizar geração de confidence report:** Script que consolida marcações 🟢/🟡/🔴 de todos os artefatos AIUP
2. **Completar extração de ADRs retroativos:** Executar reverse-engineer em módulos sem specs e documentar decisões implícitas
3. **Implementar traceabilidade causal para bugs:** Criar estrutura e skill para rastrear SPEC ↔ CODE ↔ TEST ↔ BUG
4. **Implementar estágio físico em state.json:** Rastrear existência, modificação e status dos artefatos em `docs/`
5. **Extrair specs de UI via Visor:** Documentar views Vaadin sem especificação correspondente
6. **Extrair specs de banco de dados:** Documentar migrations Flyway, DDL, ERD, triggers e procedures
7. **Documentar separação AIUP/OpenSpec em AGENTS.md:** Adicionar seções explicativas sobre a arquitetura híbrida

## Capabilities

### New Capabilities
- `confidence-report-automation`: geração automática de relatório de confiança a partir de marcações manuais
- `retroactive-adr-extraction`: extração sistemática de ADRs de código legado
- `bug-causal-traceability`: rastreamento completo de defeitos através da stack
- `physical-stage-tracking`: monitoramento do estado físico dos artefatos de domínio
- `ui-spec-extraction`: documentação automática de interfaces Vaadin
- `database-spec-extraction`: documentação automática de esquema de banco

### Improved Capabilities
- `governance-gates`: gates mais robustos com estágio físico e confidence report
- `legacy-coverage`: cobertura mais completa de código legado com specs
- `documentation-quality`: documentação mais completa e rastreável

## Impact

Afeta principalmente o harness (`ia-core-harness`) e a documentação em `docs/`:
- Scripts Python adicionais em `scripts/`
- Novos skills em `.agents/skills/`
- Atualizações em `AGENTS.md` e regras de governança
- Novos artefatos AIUP (UCs, RNs, TCs) para as melhorias
- Novos ADRs retroativos em `docs/architecture/decisions/retroativos/`
- Novos specs em `docs/ui/` e `docs/database/`

Não altera código de produção dos módulos ia-core-*. Não introduz novas dependências de runtime.
