# Tasks: Melhorias Visuais na Camada Vaadin View

## Fase 1: Design System e Tokens

- [x] T-010 Criar `docs/design-system/cores.md` com tokens de cor primária, secundária e de estado [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-001] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [x] T-011 Criar `docs/design-system/tipografia.md` com escala tipográfica [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-001] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [x] T-012 Criar `docs/design-system/espacamento.md` com espaçamento padronizado [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-001] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [x] T-013 Criar `docs/design-system/temas.md` com temas Lumo/Aura e alternativos (alto contraste, movimento reduzido) [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-001] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md

**Gate 1:** Tokens de design documentados em docs/design-system/

## Fase 2: Specs de UI para Views Sem Especificação

- [x] T-020 Identificar views Vaadin sem specs de UI correspondentes em docs/ui/ [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-001] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [x] T-021 Criar specs de UI em docs/ui/ para views identificadas (via Visor/screenshots) [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-001] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [x] T-022 Vincular cada spec ao UC correspondente em docs/use_cases/ [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-001] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md

**Gate 2:** Specs de UI criadas para todas as views sem especificação

## Fase 3: Aplicar Identidade Visual e Acessibilidade nos Módulos View

- [ ] T-030 Aplicar design system e acessibilidade em `ia-core-view` (~100 views) [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-002] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [ ] T-031 Aplicar design system e acessibilidade em `ia-core-security-view` (~60 views) [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-002] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [ ] T-032 Aplicar design system e acessibilidade em `ia-core-llm-view` (~40 views) [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-002] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md

**Gate 3:** Módulos de view principais com identidade visual e acessibilidade aplicadas

## Fase 4: Aplicar Melhorias nos Módulos Restantes

- [ ] T-040 Aplicar design system e responsividade em `ia-core-quartz-view` (~20 views) [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-003] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [ ] T-041 Aplicar design system e responsividade em `ia-core-flyway-view` (~5 views) [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-003] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [ ] T-042 Aplicar design system, acessibilidade e i18n em `ia-core-communication-view` (~20 views) [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-004] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md

**Gate 4:** Todos os módulos view com melhorias visuais aplicadas

## Fase 5: Validação Automatizada de Acessibilidade

- [ ] T-050 Integrar axe-core no pipeline de build para validação WCAG 2.2 AA [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-002] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [ ] T-051 Integrar Pa11y no pipeline de build para validação de acessibilidade [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-002] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [ ] T-052 Configurar falha do build em caso de violações críticas de acessibilidade [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-002] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md

**Gate 5:** Validação automatizada de acessibilidade integrada no CI/CD

## Fase 6: Testes e Verificação

- [ ] T-060 Executar testes de acessibilidade automatizados em todas as views [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-002] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [ ] T-061 Executar testes de responsividade em diferentes tamanhos de tela [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-003] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [ ] T-062 Verificar internacionalização de elementos visuais (nenhuma string hardcoded) [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-004] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [ ] T-063 Verificar padronização de componentes (5 camadas ADR-101) [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-005] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [ ] T-064 Gerar relatório final de melhorias visuais (antes e depois) [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-006] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md

**Gate 6:** Todos os testes passando; relatório final gerado

## Fase 7: Correção de Bugs de Erro, Impressão e Null Safety

- [x] T-070 Corrigir BUG-001: Remover tags HTML de mensagens de erro em ExceptionDialogViewFactory.formatServiceExceptionMessage [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-009] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [x] T-071 Corrigir BUG-002: Exibir código de erro, trace-id e informações de suporte no diálogo de exceção [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-010] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [x] T-072 Corrigir BUG-003: Corrigir diálogo de impressão PDF em branco em FrameDialogViewFactory e ReportUtils [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-011] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [x] T-073 Corrigir BUG-004: Adicionar null safety no ViewFactory para evitar NullPointerException em viewFactory.help() [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-012] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md
- [x] T-074 Executar testes de regressão para todos os 4 bugs corrigidos [UC-085] [RN-VIEW-001-MelhoriasVisuais] [TC-CDU085-009] docs/use_cases/UC-085-melhorias-visuais.md docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md docs/test_cases/TC-CDU085-melhorias-visuais.md

**Gate 7:** Todos os 4 bugs corrigidos e testes passando

---

## Workflow de Execução

1. **Validar readiness:** `python3 scripts/validate_change_readiness.py 2026-12-16-melhorias-visuais`
2. **Sincronizar tasks:** `scripts/update_change_task.py` a cada task concluída
3. **Ao concluir Fase 6:** Declarar change concluída
4. **Arquivar:** Somente com consentimento explícito via `scripts/archive_change.py`

---

## Referências CDU/RN/TC

| CDU | Descrição |
|-----|-----------|
| UC-085 | Melhorias Visuais na Camada Vaadin View |

| RN | Descrição |
|----|-----------|
| RN-VIEW-001 | Regras de Melhorias Visuais para Views Vaadin |

| TC | Descrição |
|----|-----------|
| TC-CDU085-001 | Identidade Visual Consistente |
| TC-CDU085-002 | Acessibilidade WCAG 2.2 Nível AA |
| TC-CDU085-003 | Responsividade Mobile-First |
| TC-CDU085-004 | Internacionalização de Elementos Visuais |
| TC-CDU085-005 | Padronização de Componentes de View |
| TC-CDU085-006 | Tokens de Design |
| TC-CDU085-007 | Fluxo de Exceção - Tradução Ausente |
| TC-CDU085-008 | Fluxo de Exceção - Erro de Renderização |
| TC-CDU085-009 | Mensagem de erro sem tags HTML (formatação de texto) |
| TC-CDU085-010 | Código de erro, trace-id e informações de suporte no diálogo de erro |
| TC-CDU085-011 | Diálogo de impressão exibe PDF com dados da tela |
| TC-CDU085-012 | ViewFactory.help() não retorna null (sem NPE) |
