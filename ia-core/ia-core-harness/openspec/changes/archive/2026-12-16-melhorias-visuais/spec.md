# Spec: Melhorias Visuais na Camada Vaadin View

## Context (Estado Atual)

| Componente | Estado | Confiança |
|------------|--------|-----------|
| **Views Vaadin** | ~245 views em 6 módulos view | 🟢 CONFIRMED (stack.md) |
| **Design System** | CSS existente em themes/core/ (ADR-056) | 🟢 CONFIRMED (ADR-056) |
| **Acessibilidade** | WCAG 2.2 em andamento (ADR-057) | 🟡 INFERRED (parcialmente implementado) |
| **Tokens de Design** | Não documentados centralizadamente | 🔴 GAP |
| **Specs de UI** | docs/ui/ existe mas incompleto | 🟡 INFERRED |
| **Internacionalização** | Translator padrão (ADR-003) | 🟢 CONFIRMED |
| **Padronização de Componentes** | ADR-100 e ADR-101 definidos | 🟢 CONFIRMED |
| **Tratamento de Erros** | ExceptionDialogViewFactory com tags HTML não renderizadas | 🔴 GAP |
| **Impressão PDF** | FrameDialogViewFactory com IFrame data: URL em branco | 🔴 GAP |
| **Null Safety ViewFactory** | viewFactory.help() pode retornar null causando NPE | 🔴 GAP |

## Goals / Non-Goals

### Goals

1. Definir tokens de design centralizados em docs/design-system/ (cores, tipografia, espaçamento, temas)
2. Criar specs de UI em docs/ui/ para views sem especificação (via Visor)
3. Aplicar identidade visual consistente em todas as views Vaadin (ADR-056, ADR-100)
4. Garantir conformidade WCAG 2.2 nível AA (ADR-057)
5. Garantir responsividade mobile-first (ADR-056)
6. Internacionalizar todos os elementos visuais via Translator (ADR-003)
7. Padronizar componentes de view conforme 5 camadas (ADR-101)
8. Integrar validação automatizada de acessibilidade no pipeline
9. Corrigir BUG-001: Remover tags HTML de mensagens de erro, exibir texto formatado
10. Corrigir BUG-002: Exibir código de erro, trace-id e informações de suporte no diálogo de exceção
11. Corrigir BUG-003: Corrigir diálogo de impressão para exibir PDF com dados da tela
12. Corrigir BUG-004: Adicionar null safety no ViewFactory para evitar NullPointerException

### Non-Goals

- Refatorar arquitetura de classes view (apenas melhorar aparência e acessibilidade)
- Mudar comportamento de negócio das views
- Adicionar novos módulos view
- Alterar esquema de banco de dados
- Substituir Vaadin por outro framework de UI

## Decisions

### D-01: Estrutura de Tokens de Design

**Decisão**: Tokens de design definidos em docs/design-system/ separados por categoria: cores, tipografia, espaçamento, temas.

**Justificativa**: Centraliza a definição visual, facilita manutenção e evolução do design system.

### D-02: Abordagem de Acessibilidade

**Decisão**: WCAG 2.2 nível AA como padrão mínimo, com validação automatizada (axe-core/Pa11y) e testes manuais com screen readers.

**Justificativa**: Level AA é o padrão exigido por legislações (ADA, EAA, AODA) e equilibra acessibilidade com viabilidade técnica.

### D-03: Prioridade de Módulos

**Decisão**: Implementar na ordem: ia-core-view → ia-core-security-view → ia-core-llm-view → ia-core-quartz-view → ia-core-flyway-view → ia-core-communication-view.

**Justificativa**: ia-core-view é o módulo base; alterações nele impactam todos os outros módulos view.

### D-04: CSS Custom Properties

**Decisão**: Usar CSS custom properties do tema Vaadin (Lumo/Aura) para cores, tipografia e espaçamento, conforme ADR-056.

**Justificativa**: Mantém compatibilidade com o framework, facilita theming e garante consistência.

### D-05: Internacionalização Obrigatória

**Decisão**: Todo texto visível na UI deve usar $(Translator.*) conforme ADR-003 e ADR-100.

**Justificativa**: Elimina strings hardcoded, permite suporte a múltiplos idiomas.

### D-06: Tratamento de Mensagens de Erro (BUG-001)

**Decisão**: Converter HTML gerado por `formatServiceExceptionMessage` para texto simples antes de exibir no componente Vaadin `Span`, ou usar componente `Html` do Vaadin para renderização adequada.

**Justificativa**: O componente `Span` do Vaadin não renderiza HTML, exibindo tags como `<ol>` e `<li>` como texto cru. O usuário final não deve ver markup HTML.

### D-07: Código de Erro e Trace-ID no Diálogo (BUG-002)

**Decisão**: Melhorar `extractMessage` e `extractDetails` em `ExceptionDialogViewFactory` para exibir código de erro (errorCode), correlation ID / trace-id, nome da classe da exceção e informações de suporte de forma visível no diálogo.

**Justificativa**: Usuário precisa de informações suficientes para fazer print de tela e enviar para suporte investigar erros. Exibir apenas o nome da classe Java não é suficiente.

### D-08: Impressão PDF (BUG-003)

**Decisão**: Investigar e corrigir renderização de PDF no `FrameDialogViewFactory` usando `IFrame` com `data:` URL. Adicionar tratamento de erro visível quando o PDF não puder ser gerado.

**Justificativa**: Clicar em imprimir resulta em diálogo em branco. O usuário não consegue imprimir listagens de dados.

### D-09: Null Safety no ViewFactory (BUG-004)

**Decisão**: Adicionar validação de dependências não-nulas no construtor de `ViewFactory` e fornecer fallback para `helpDialogViewFactory`. Adicionar null safety em chamadas a `viewFactory.help()` em `PageView` e `FormView`.

**Justificativa**: NullPointerException em `viewFactory.help()` impede navegação em views como `evento-periodo`. A fábrica nunca deve retornar null.

## Components

### Design System Tokens

| Categoria | Arquivo | Conteúdo |
|-----------|---------|----------|
| Cores | `docs/design-system/cores.md` | Cores primárias, secundárias, de estado, fundo, texto |
| Tipografia | `docs/design-system/tipografia.md` | Família, tamanhos, pesos, line-height, breakpoints |
| Espaçamento | `docs/design-system/espacamento.md` | var(--lumo-space-*), margins, paddings |
| Temas | `docs/design-system/temas.md` | Temas Lumo/Aura, temas alternativos (alto contraste) |

### Specs de UI

| Spec | Caminho | UC Vinculado |
|------|---------|--------------|
| Specs de views sem especificação | `docs/ui/` | UC-085-MelhoriasVisuais |

### Componentes Afetados por Bugs

| Componente | Arquivo | Bug | Correção |
|------------|---------|-----|----------|
| ExceptionDialogViewFactory | `ia-core-view/.../exception/ExceptionDialogViewFactory.java` | BUG-001, BUG-002 | Remover tags HTML, exibir error code e trace-id |
| FrameDialogViewFactory | `ia-core-view/.../dialog/frame/FrameDialogViewFactory.java` | BUG-003 | Corrigir renderização de PDF no IFrame |
| ReportUtils | `ia-core-view/.../utils/ReportUtils.java` | BUG-003 | Tratamento de erro visível na geração de PDF |
| PageView | `ia-core-view/.../page/PageView.java` | BUG-003, BUG-004 | Null safety em viewFactory.help(), correção de impressão |
| FormView | `ia-core-view/.../form/FormView.java` | BUG-004 | Null safety em viewFactory.help() |
| ViewFactory | `ia-core-view/.../dialog/factory/ViewFactory.java` | BUG-004 | Validação de dependências não-nulas, fallback para help |

### Validação de Acessibilidade

| Ferramenta | Uso | Frequência |
|------------|-----|------------|
| axe-core | Validação automatizada em CI/CD | A cada build |
| Pa11y | Validação de acessibilidade | A cada build |
| NVDA/JAWS/VoiceOver | Testes manuais com screen readers | Antes de release |

## Impact

| Módulo | Ação Principal |
|--------|---------------|
| ia-core-view | Aplicar design system, acessibilidade, responsividade, i18n em ~100 views |
| ia-core-security-view | Aplicar design system, acessibilidade, i18n em ~60 views |
| ia-core-llm-view | Aplicar design system, acessibilidade em ~40 views |
| ia-core-quartz-view | Aplicar design system, responsividade em ~20 views |
| ia-core-flyway-view | Aplicar design system, responsividade em ~5 views |
| ia-core-communication-view | Aplicar design system, acessibilidade, i18n em ~20 views |

### Recursos

- **Tokens de Design**: `docs/design-system/`
- **Specs de UI**: `docs/ui/`
- **CDU**: `docs/use_cases/UC-085-melhorias-visuais.md`
- **RN**: `docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md`
- **TC**: `docs/test_cases/TC-CDU085-melhorias-visuais.md`

### Banco de Dados

- Nenhuma alteração necessária

## Referências

- **ADR-008**: Arquitetura MVVM com ViewModel e ViewModelConfig
- **ADR-056**: Padrão de Customização de Componentes Vaadin com CSS
- **ADR-057**: Implementar WCAG 2.2 para Acessibilidade em Aplicações Vaadin
- **ADR-100**: Padrão de Padronização de Componentes de View
- **ADR-101**: Padrão de Construção de Views CRUD
- **ADR-003**: Usar Translator para Internacionalização
- **ADR-040**: Usar Classe CAMPOS Aninhada para Constantes de DTO
- **ADR-099**: Padrão de Coleções em Formulários via CollectionPageView
- **arXiv:2506.10324**: Comfort Mode para acessibilidade personalizável
- **arXiv:2205.10713**: Design systems bottom-up
- **arXiv:2502.10884**: CodeA11y - validação automatizada de acessibilidade
- **arXiv:2411.01606**: DesignRepair - diretrizes de design como base de conhecimento
- **arXiv:2311.16601**: ELEMENTS - Web Components acessíveis
- **arXiv:2506.06251**: DesignBench - avaliação multi-dimensão de UI
