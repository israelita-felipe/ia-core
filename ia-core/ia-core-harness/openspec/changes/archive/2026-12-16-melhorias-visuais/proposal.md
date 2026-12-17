# Proposal: Melhorias Visuais na Camada Vaadin View

## Why

### Problema Atual

O módulo `ia-core-view` e outros módulos com camada view (`ia-core-security-view`, `ia-core-llm-view`, etc.) possuem mais de 300 classes Java de interface Vaadin, mas não há um padrão unificado de:

- **Identidade Visual**: cores, tipografia e espaçamento variam entre views, criando inconsistência na experiência do usuário
- **Acessibilidade**: nem todas as views atendem WCAG 2.2 nível AA (contraste, focus indicators, navegação por teclado)
- **Responsividade**: algumas views não se adaptam adequadamente a dispositivos móveis
- **Internacionalização**: algumas strings de UI estão hardcoded em vez de usar o Translator (ADR-003)
- **Padronização de Componentes**: nem todas as views seguem o padrão de 5 camadas (ADR-101) e padronização de componentes (ADR-100)
- **Tokens de Design**: não há documentação centralizada de cores, tipografia e espaçamento em docs/design-system/

### Bugs Identificados e a Corrigir

| Bug | Descrição | Severidade | Arquivos Afetados |
|-----|-----------|------------|-------------------|
| BUG-001 | Tags HTML exibidas como texto cru em mensagens de erro de validação (ex: `<ol><li>...</li></ol>`) | Alta | `ExceptionDialogViewFactory.java` |
| BUG-002 | Diálogo de erro exibe nome da classe Java em vez de código de erro e trace-id | Alta | `ExceptionDialogViewFactory.java` |
| BUG-003 | Diálogo de impressão exibe conteúdo em branco em vez de PDF com dados da tela | Alta | `FrameDialogViewFactory.java`, `ReportUtils.java`, `PageView.java` |
| BUG-004 | NullPointerException em `ViewFactory.help()` quando viewFactory não está injetado | Crítica | `ViewFactory.java`, `PageView.java`, `FormView.java` |

### Oportunidade

Aplicar melhorias visuais traz benefícios imediatos:

- **Experiência do Usuário**: interface consistente, profissional e acessível
- **Conformidade Legal**: atendimento a ADA, EAA, AODA via WCAG 2.2 AA
- **Manutenibilidade**: design system documentado facilita manutenção e onboarding
- **Responsividade**: funcionamento em todos os dispositivos (mobile-first)
- **Internacionalização**: suporte completo a múltiplos idiomas via Translator

## What Changes

### Escopo

Todas as views Vaadin nos módulos listados no `.openspec.yaml` (ia-core-view, ia-core-security-view, ia-core-llm-view, ia-core-quartz-view, ia-core-flyway-view, ia-core-communication-view).

### Regras de Melhorias Visuais

| Regra | Descrição | Severidade | RN Vinculado |
|-------|-----------|------------|--------------|
| VIW-001 | Identidade visual consistente (design system) | Alta | VIW_001 |
| VIW-002 | Acessibilidade WCAG 2.2 Nível AA | Alta | VIW_002 |
| VIW-003 | Responsividade mobile-first | Alta | VIW_003 |
| VIW-004 | Internacionalização de elementos visuais | Alta | VIW_004 |
| VIW-005 | Padronização de componentes de view | Alta | VIW_005 |
| VIW-006 | Tokens de design documentados | Média | VIW_006 |
| VIW-007 | Mensagem de erro sem tags HTML | Alta | VIW_007 |
| VIW-008 | Código de erro e trace-id no diálogo de exceção | Alta | VIW_008 |
| VIW-009 | Impressão PDF com dados da tela | Alta | VIW_009 |
| VIW-010 | ViewFactory nunca retorna null | Crítica | VIW_010 |

### Artefatos a Criar/Atualizar

| Artefato | Caminho | Descrição |
|----------|---------|-----------|
| Tokens de Design | `docs/design-system/cores.md` | Cores primárias, secundárias, de estado |
| Tokens de Design | `docs/design-system/tipografia.md` | Escala tipográfica, pesos, tamanhos |
| Tokens de Design | `docs/design-system/espacamento.md` | Espaçamento padronizado (var(--lumo-space-*)) |
| Tokens de Design | `docs/design-system/temas.md` | Temas Lumo/Aura configurados |
| Specs de UI | `docs/ui/` | Specs de views sem especificação via Visor |
| Regras de Negócio | `docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md` | Criado (canônico AIUP) |
| Caso de Uso | `docs/use_cases/UC-085-melhorias-visuais.md` | Criado (canônico AIUP) |
| Caso de Teste | `docs/test_cases/TC-CDU085-melhorias-visuais.md` | Criado (canônico AIUP) |

### Bancos de Dados

- Nenhuma alteração de schema necessária
- Nenhuma tabela JPA nova

### Migração

- Não há migração de dados
- Apenas alterações de código-fonte (CSS, Java, documentação)

## Impact

| Módulo | Views Estimadas | Impacto |
|--------|----------------|---------|
| ia-core-view | ~100 | Design system, acessibilidade, responsividade, i18n |
| ia-core-security-view | ~60 | Design system, acessibilidade, i18n |
| ia-core-llm-view | ~40 | Design system, acessibilidade |
| ia-core-quartz-view | ~20 | Design system, responsividade |
| ia-core-flyway-view | ~5 | Design system, responsividade |
| ia-core-communication-view | ~20 | Design system, acessibilidade, i18n |
| **Total** | **~245 views** | **Melhorias visuais completas** |

## Referências

- **ADR-008**: Arquitetura MVVM com ViewModel e ViewModelConfig
- **ADR-056**: Padrão de Customização de Componentes Vaadin com CSS
- **ADR-057**: Implementar WCAG 2.2 para Acessibilidade em Aplicações Vaadin
- **ADR-100**: Padrão de Padronização de Componentes de View
- **ADR-101**: Padrão de Construção de Views CRUD
- **ADR-003**: Usar Translator para Internacionalização
- **ADR-040**: Usar Classe CAMPOS Aninhada para Constantes de DTO
- **ADR-099**: Padrão de Coleções em Formulários via CollectionPageView
- **WCAG 2.2**: https://www.w3.org/TR/WCAG22/
- **arXiv:2506.10324**: Beyond Compliance - User-Autonomy Framework for Accessibility
- **arXiv:2205.10713**: Understanding and Supporting the Design Systems Practice
- **arXiv:2502.10884**: CodeA11y - AI Coding Assistants for Accessible Web Development
