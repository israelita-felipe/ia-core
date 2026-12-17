# Design: Melhorias Visuais na Camada Vaadin View

## Context (Estado Atual)

O projeto ia-core possui ~245 views Vaadin distribuídas em 6 módulos view. O CSS base existe em `themes/core/` conforme ADR-056, mas tokens de design não estão documentados centralizadamente, nem todas as views atendem WCAG 2.2 AA, e algumas strings de UI estão hardcoded.

## Goals / Non-Goals

**Goals:**
1. Documentar tokens de design em docs/design-system/
2. Criar specs de UI em docs/ui/ para views sem especificação
3. Aplicar identidade visual consistente em todas as views
4. Garantir conformidade WCAG 2.2 nível AA
5. Garantir responsividade mobile-first
6. Internacionalizar todos os elementos visuais
7. Padronizar componentes conforme 5 camadas (ADR-101)
8. Corrigir BUG-001: Remover tags HTML de mensagens de erro
9. Corrigir BUG-002: Exibir código de erro, trace-id e informações de suporte
10. Corrigir BUG-003: Corrigir diálogo de impressão PDF em branco
11. Corrigir BUG-004: Adicionar null safety no ViewFactory

**Non-Goals:**
- Refatorar arquitetura de classes view
- Mudar comportamento de negócio
- Adicionar novos módulos view
- Alterar esquema de banco de dados

## Decisions

### D-01: Tokens de Design

**Decisão**: Criar 4 arquivos de tokens de design:
- `docs/design-system/cores.md` - cores primárias, secundárias, de estado
- `docs/design-system/tipografia.md` - escala tipográfica
- `docs/design-system/espacamento.md` - espaçamento padronizado
- `docs/design-system/temas.md` - temas Lumo/Aura e alternativos

**Justificativa**: Centraliza definição visual, facilita manutenção e evolução.

### D-02: Implementação de Melhorias por Módulo

**Decisão**: Implementar módulo por módulo, começando por ia-core-view (base).

**Justificativa**: Minimiza risco, permite validação incremental, ia-core-view é a base para outros módulos view.

### D-03: Validação de Acessibilidade

**Decisão**: Integrar axe-core e Pa11y no pipeline de build para validação automatizada de WCAG 2.2 AA.

**Justificativa**: Detecção precoce de regressões de acessibilidade, conforme recomendação do arXiv:2502.10884 (CodeA11y).

### D-04: Temas Alternativos (Comfort Mode)

**Decisão**: Suportar temas alternativos via CSS custom properties (alto contraste, fonte ampliada), inspirado em arXiv:2506.10324 (Comfort Mode).

**Justificativa**: Permite personalização visual para usuários com necessidades especiais sem quebrar identidade visual.

### D-05: Remoção de Tags HTML em Mensagens de Erro (BUG-001)

**Decisão**: Substituir o uso de `Span` por `Html` ou converter o HTML gerado por `formatServiceExceptionMessage` para texto simples com quebras de linha antes de exibir no diálogo de erro.

**Justificativa**: O componente `Span` do Vaadin não renderiza HTML. O usuário vê `<ol><li>...</li></ol>` como texto cru em vez de uma lista formatada.

**Implementação**: Em `ExceptionDialogViewFactory.formatServiceExceptionMessage`, retornar texto simples com quebras de linha (`\n`) em vez de HTML, ou usar `com.vaadin.flow.component.html.HexHtml` / `Html` component.

### D-06: Código de Erro e Trace-ID no Diálogo de Exceção (BUG-002)

**Decisão**: Melhorar `extractMessage` e `extractDetails` em `ExceptionDialogViewFactory` para:
- Exibir `errorCode` no cabeçalho ou acima da mensagem
- Exibir correlation ID / trace-id quando disponível
- Exibir nome da classe da exceção para identificação técnica
- Manter stack trace em seção colapsível

**Justificativa**: Usuário precisa de informações suficientes para print de tela e investigação de suporte. Exibir apenas `com.ia.core.view.exception.ValidationException` não é útil.

### D-07: Correção de Impressão PDF em Branco (BUG-003)

**Decisão**: Investigar por que `FrameDialogViewFactory.show()` com IFrame e `data:` URL exibe conteúdo em branco. Adicionar fallback de download quando a renderização no IFrame falhar. Adicionar tratamento de erro visível em `ReportUtils.viewReport`.

**Justificativa**: Clicar em imprimir resulta em diálogo em branco. O usuário não consegue visualizar ou imprimir listagens de dados.

### D-08: Null Safety no ViewFactory (BUG-004)

**Decisão**: Adicionar validação de dependências não-nulas no construtor de `ViewFactory` com `Objects.requireNonNull`. Fornecer instância fallback (no-op) para `helpDialogViewFactory` se não injetado. Adicionar null safety em chamadas a `viewFactory.help()` em `PageView.createLayout()` (linha 534) e `FormView` construtor (linha 65).

**Justificativa**: `NullPointerException: Cannot invoke "ViewFactory.help()" because "viewFactory" is null` impede navegação em views como `evento-periodo`.

## Components

### Tokens de Design

#### 1. Cores (`docs/design-system/cores.md`)

```markdown
# Tokens de Cor

## Cores Primárias
- --lumo-primary-color: cor primária da marca
- --lumo-primary-color-contrast: texto sobre cor primária

## Cores Secundárias
- --lumo-secondary-color: cor secundária
- --lumo-secondary-color-contrast: texto sobre cor secundária

## Cores de Estado
- --lumo-success-color: sucesso
- --lumo-error-color: erro
- --lumo-warning-color: aviso
- --lumo-info-color: informação

## Cores de Fundo e Texto
- --lumo-base-color: fundo principal
- --lumo-contrast: texto principal
- --lumo-secondary-text-color: texto secundário
- --lumo-tertiary-text-color: texto terciário
```

#### 2. Tipografia (`docs/design-system/tipografia.md`)

```markdown
# Tokens de Tipografia

## Família
- --lumo-font-family: família principal

## Tamanhos
- --lumo-font-size-xs: texto extra pequeno
- --lumo-font-size-s: texto pequeno
- --lumo-font-size-m: texto médio
- --lumo-font-size-l: texto grande
- --lumo-font-size-xl: texto extra grande

## Pesos
- --lumo-font-weight-light: peso leve
- --lumo-font-weight-normal: peso normal
- --lumo-font-weight-bold: peso negrito

## Line Height
- --lumo-line-height-s: linha apertada
- --lumo-line-height-m: linha normal
- --lumo-line-height-l: linha espaçada
```

#### 3. Espaçamento (`docs/design-system/espacamento.md`)

```markdown
# Tokens de Espaçamento

- --lumo-space-xs: espaçamento extra pequeno (4px)
- --lumo-space-s: espaçamento pequeno (8px)
- --lumo-space-m: espaçamento médio (16px)
- --lumo-space-l: espaçamento grande (24px)
- --lumo-space-xl: espaçamento extra grande (32px)
```

#### 4. Temas (`docs/design-system/temas.md`)

```markdown
# Tokens de Tema

## Tema Padrão (Lumo/Aura)
- Cores, tipografia e espaçamento definidos acima

## Tema Alto Contraste (prefers-contrast: high)
- Bordas mais grossas (2px)
- Cores de contraste máximo

## Tema Movimento Reduzido (prefers-reduced-motion: reduce)
- Animações desabilitadas
- Transições instantâneas
```

### Specs de UI

Specs serão criadas em `docs/ui/` para cada view Vaadin sem especificação, vinculadas ao UC-085.

### Validação de Acessibilidade

Integração de axe-core e Pa11y no pipeline de build, com falha do build se houver violações WCAG 2.2 AA críticas.

### Componentes Afetados por Correções de Bug

| Componente | Arquivo | Bug | Correção Planejada |
|------------|---------|-----|-------------------|
| ExceptionDialogViewFactory | `ia-core-view/src/main/java/com/ia/core/view/components/dialog/exception/ExceptionDialogViewFactory.java` | BUG-001, BUG-002 | Converter HTML para texto simples; exibir errorCode e correlationId |
| FrameDialogViewFactory | `ia-core-view/src/main/java/com/ia/core/view/components/dialog/frame/FrameDialogViewFactory.java` | BUG-003 | Corrigir renderização de PDF no IFrame; adicionar fallback |
| ReportUtils | `ia-core-view/src/main/java/com/ia/core/view/utils/ReportUtils.java` | BUG-003 | Tratamento de erro visível na geração de PDF |
| PageView | `ia-core-view/src/main/java/com/ia/core/view/components/page/PageView.java` | BUG-003, BUG-004 | Null safety em viewFactory.help(); correção de ação de impressão |
| FormView | `ia-core-view/src/main/java/com/ia/core/view/components/form/FormView.java` | BUG-004 | Null safety em viewFactory.help() no construtor |
| ViewFactory | `ia-core-view/src/main/java/com/ia/core/view/components/dialog/factory/ViewFactory.java` | BUG-004 | Validação de dependências não-nulas; fallback para helpDialogViewFactory |

## Impact

| Módulo | Views | Ações |
|--------|-------|-------|
| ia-core-view | ~100 | Design system, acessibilidade, responsividade, i18n |
| ia-core-security-view | ~60 | Design system, acessibilidade, i18n |
| ia-core-llm-view | ~40 | Design system, acessibilidade |
| ia-core-quartz-view | ~20 | Design system, responsividade |
| ia-core-flyway-view | ~5 | Design system, responsividade |
| ia-core-communication-view | ~20 | Design system, acessibilidade, i18n |

### Banco de Dados

- Nenhuma alteração necessária

## Referências

- ADR-008, ADR-056, ADR-057, ADR-100, ADR-101, ADR-003, ADR-040, ADR-099
- arXiv:2506.10324 (Comfort Mode)
- arXiv:2205.10713 (Design Systems Practice)
- arXiv:2502.10884 (CodeA11y)
- arXiv:2411.01606 (DesignRepair)
- arXiv:2311.16601 (ELEMENTS Web Components)
- arXiv:2506.06251 (DesignBench)
