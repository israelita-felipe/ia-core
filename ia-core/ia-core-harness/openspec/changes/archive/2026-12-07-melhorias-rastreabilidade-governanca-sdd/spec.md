# Spec: Melhorias de Rastreabilidade e Governança SDD

## Objetivo

Implementar as melhorias críticas de rastreabilidade e governança identificadas na avaliação SDD do ia-core, elevando a maturidade do fluxo OpenSpec + AIUP e consolidando a infraestrutura de governança.

## Requisitos Funcionais

- **RF-001 — Automação de Confidence Report:** Script Python que escaneia artefatos AIUP, extrai marcações de confiança (🟢/🟡/🔴) e gera relatório consolidado em `docs/coverage/confidence-report.md`.
- **RF-002 — Extração de ADRs Retroativos:** Skill que analisa código legado de módulos sem specs, identifica padrões de design e decisões arquiteturais, e gera ADRs retroativos em `docs/architecture/decisions/retroativos/`.
- **RF-003 — Traceabilidade Causal para Bugs:** Estrutura e skill para rastrear SPEC ↔ CODE ↔ TEST ↔ BUG, permitindo análise de impacto e debugging de defeitos.
- **RF-004 — Estágio Físico em state.json:** Script que monitora existência, modificação e status dos artefatos em `docs/`, atualizando a seção `estagio_fisico` em `status.json`.
- **RF-005 — Extração de Specs de UI:** Skill que documenta views Vaadin sem especificação, gerando specs em `docs/ui/` com componentes, validações e navegação.
- **RF-006 — Extração de Specs de Banco:** Skill que documenta migrations Flyway, DDL, ERD, triggers e procedures, gerando specs em `docs/database/`.
- **RF-007 — Documentação AGENTS.md:** Atualização de `AGENTS.md` com seções sobre nível de maturidade SDD e separação de responsabilidades AIUP/OpenSpec.

## Requisitos Não-Funcionais

- **Performance:** Script de estágio físico deve executar em < 5 segundos para repositórios com < 1000 artefatos
- **Manutenibilidade:** Scripts Python devem ter testes unitários com cobertura ≥ 80%
- **Confiabilidade:** Skills de extração devem ter fallback para análise manual quando ferramentas externas não estiverem disponíveis
- **Usabilidade:** Scripts devem ter CLI clara com help e exemplos de uso

## Critérios de Aceite

- Confidence report gerado automaticamente com distribuição de 🟢/🟡/🔴 e lista de GAPs
- Pelo menos 5 ADRs retroativos extraídos, aprovados e registrados nas matrizes de rastreabilidade
- Estrutura `rastreabilidade/bugs-traceability.md` criada com template documentado
- Estágio físico rastreado para todos os artefatos referenciados pela change
- Pelo menos 3 specs de UI extraídas para views Vaadin sem documentação
- Pelo menos 2 specs de banco extraídas para migrations Flyway
- AGENTS.md atualizado com seções "SDD Maturity Level" e "Separação de Responsabilidades"
- Todos os scripts têm testes unitários com cobertura ≥ 80%
- Integração com `validate_change_readiness.py` funcionando (confidence report executado antes da validação)

## In-Scope

- Scripts Python em `scripts/` para automação de rastreabilidade
- Skills em `.agents/skills/` para extração de specs e ADRs
- Atualizações em `AGENTS.md` e regras de governança
- Novos artefatos AIUP (UCs, RNs, TCs) para as melhorias implementadas
- Novos ADRs retroativos em `docs/architecture/decisions/retroativos/`
- Novos specs em `docs/ui/` e `docs/database/`
- Estrutura de traceabilidade de bugs em `rastreabilidade/bugs-traceability.md`

## Out-of-Scope

- Alterações em código de produção dos módulos ia-core-*
- Novas dependências de runtime
- Migração de ferramentas existentes (Vaadin Testbench, etc.)
- Integração com sistemas externos (JIRA, GitHub Issues, etc.)
- Geração automática de código a partir de specs (Spec-as-Source)

## Rastreabilidade com Módulos

| Módulo | Camada | Responsabilidade |
|--------|--------|------------------|
| ia-core-harness | scripts | Scripts Python de automação |
| ia-core-harness | .agents/skills | Skills de extração e traceabilidade |
| ia-core-harness | docs | Atualização de documentação |
| ia-core-harness | docs/architecture/decisions | ADRs retroativos |
| ia-core-harness | docs/ui | Specs de interfaces Vaadin |
| ia-core-harness | docs/database | Specs de banco de dados |
| ia-core-harness | rastreabilidade | Estrutura de bugs-traceability |

## Artefatos AIUP Vinculados

- UC: UC-068 (Automatizar Confidence Report), UC-069 (Extrair ADRs Retroativos), UC-070 (Traceabilidade Causal Bugs), UC-071 (Estágio Físico), UC-072 (Specs UI), UC-073 (Specs Banco), UC-074 (Documentação AGENTS.md)
- RN: RN-TRAC-001 (Confiança Obrigatória), RN-TRAC-002 (ADRs Retroativos), RN-TRAC-003 (Traceabilidade Bugs), RN-TRAC-004 (Estágio Físico), RN-TRAC-005 (Specs Completas)
- TC: TC-TRAC-001 a TC-TRAC-007 (um por UC)
