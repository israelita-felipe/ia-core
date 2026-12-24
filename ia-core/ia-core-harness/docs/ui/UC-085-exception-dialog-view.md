# Spec de UI: ExceptionDialogViewFactory (Diálogo de Exceção)

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regras: VIW_001, VIW_002, VIW_007, VIW_008, VIW_013 a VIW_025 (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)
Padrão: [docs/design-system/README.md](../design-system/README.md)
Tipo: Especificação de interface extraída de código-fonte (baseline)

## Identificação

| Campo | Valor |
|-------|-------|
| Nome do Componente | ExceptionDialogViewFactory |
| Classe Java | `com.ia.core.view.components.dialog.exception.ExceptionDialogViewFactory` |
| Pacote | `ia-core-view/src/main/java/com/ia/core/view/components/dialog/exception/` |
| Tipo | Fábrica de diálogo de exceção com detalhes expansíveis |
| UC Vinculado | UC-085 |
| Tema | Lumo (padrão) ou MD3 (tema suportado) |

## Descrição

Fábrica que cria diálogos de exceção Vaadin (`Dialog`) exibindo título "Erro", código do erro, mensagem curta, lista de erros, seção colapsível de detalhes técnicos e botão OK. Implementa `HasTranslator` e `HasViewVariants` para internacionalização e variante agnóstica.

## Anatomia do Diálogo

Padrão D-08: **diálogo = `DialogHeaderBar` + conteúdo + rodapé de ações**.

| Região | Implementação | Padrão aplicável |
|--------|----------------|------------------|
| Cabeçalho | `dialog.setHeaderTitle($(CoreApplicationTranslator.TITLE.ERROR))` + `DialogHeaderBar.addTo(dialog)` | D-08; [components.md](../design-system/components.md) §3.2.4 |
| Conteúdo | `Div.error-dialog-content` com mensagem e `Details` | [components.md](../design-system/components.md) §3.2.3 |
| Rodapé | Botão OK com `ViewVariant.ERROR` | [md3.md](../design-system/md3.md) - variante agnóstica |

## Estrutura do Diálogo

### Cabeçalho

- Título: `$(CoreApplicationTranslator.TITLE.ERROR)`
- `DialogHeaderBar` com ações de maximizar/fechar
- Close on ESC: habilitado

### Conteúdo (`VerticalLayout`)

1. **Mensagem de erro** (BUG-001 / VIW_007):
   - Exibida via `Span` dentro de `Div` com classe `error-dialog-content`
   - Cor pelos tokens semânticos de erro (via `--ia-color-error*`)
   - white-space: pre-wrap (preserva quebras de linha)
   - Sem tags HTML (texto simples com bullets `•` separados por nova linha)

2. **Detalhes técnicos** (opcional, colapsível):
   - Componente `Details` com label `$(CoreApplicationTranslator.LABEL.DETALHAR)`
   - Cabeçalho do erro (BUG-002 / VIW_008), quando houver: `Código do erro: <errorCode>`, `Trace-ID: <correlationId>`
   - Tipo do erro traduzido: `$(CoreApplicationTranslator.EXCEPTION.TYPE, <tipo>)`
   - Conteúdo em `Div` com `white-space: pre-wrap`, `word-break: break-word`, max-height 200px

### Rodapé

- Botão OK com `ViewVariant.ERROR` (resolvido para a variante do tema ativo: Lumo ou MD3)
- Label: `$(CoreApplicationTranslator.ACTION.OK)`

## Bugs Corrigidos (Esta Change)

| Bug | Descrição | Correção |
|-----|-----------|----------|
| BUG-001 | Tags HTML exibidas como texto cru em mensagens de erro | `formatServiceExceptionMessage` retorna texto simples com bullets |
| BUG-002 | Diálogo exibe nome da classe Java em vez de código de erro e trace-id | `formatErrorHeader` exibe Código do erro e Trace-ID |

## Conformidade com o Padrão de View

| Requisito | Referência | Situação |
|-----------|------------|----------|
| Token único `--ia-*` | [tokens.md](../design-system/tokens.md), VIW_013 | ✅ Cores de erro via `ViewVariant` -> tokens `--ia-color-error*`. |
| Componente do catálogo gratuito | [components.md](../design-system/components.md), VIW_015 | ✅ Dialog, Details, Span e Div têm entrada no catálogo; nenhum Pro. |
| Criação via fábrica | components.md R-05, VIW_016 | ✅ Acesso por `ViewFactory.exception()`; componentes internos do diálogo pertencem à fábrica. |
| Variante agnóstica | [md3.md](../design-system/md3.md), VIW_017 | ✅ `ViewVariant.ERROR`; sem `LUMO_*`. |
| CSS-first | ADR-056, VIW_018 | ✅ Classes `error-dialog-*` em `themes/core/`; sem `getStyle().set(...)`. |
| i18n | ADR-003, VIW_004 | ✅ Título, labels e tipo de exceção via Translator. |
| Abas ≤ 2 níveis | [tabs.md](../design-system/tabs.md), VIW_020 | n/a - o diálogo não cria abas. |
| Breakpoints e matriz | [responsividade.md](../design-system/responsividade.md), VIW_021 | ⚠️ Largura automática limitada à viewport; alvo de 16 px no `DialogHeaderBar` (DIV-RSP-09). |

## Declaração de Responsividade

| Campo | Valor |
|-------|-------|
| Breakpoints | XS < 640 / S 640 / M 768 / L 1024 / XL 1440 |
| FormLayout | n/a |
| Container queries | n/a - diálogo responde à viewport |
| Tamanho fluido | Largura automática (`max-content`) limitada à viewport pelo overlay; detalhes com scroll e quebra de palavra |
| Alvo de toque mínimo | 24x24 px; atual 16 px nos botões do `DialogHeaderBar` (DIV-RSP-09) |
| Matriz | 320/360/640/768/1024/1440 px + 200% de zoom + `dir="rtl"` |
| Evidência | Auditoria em [responsividade.md](../design-system/responsividade.md) §7.12; matriz browserless pendente (T-048) |
| Divergências | DIV-RSP-09 (alvo de toque) |

## Regras (VIW_*)

- VIW_001: Cores via tokens semânticos `--ia-*` (erro)
- VIW_002: Contraste WCAG 2.2 AA para texto de erro
- VIW_007: Mensagens de erro sem tags HTML (texto legível)
- VIW_008: Código de erro e trace-id exibidos no diálogo de exceção
- VIW_013 a VIW_025: Contrato da padronização de view

## Nível de Confiança

🟢 CONFIRMED - Especificação extraída diretamente do código-fonte
(ExceptionDialogViewFactory.java), reconciliada com o padrão da change em
2026-12-23.
