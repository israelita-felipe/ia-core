# Spec de UI: ExceptionDialogViewFactory (Diálogo de Exceção)

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regra: VIW_001, VIW_002, VIW_007, VIW_008 (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)
Tipo: Especificação de interface extraída de código-fonte (baseline)

## Identificação

| Campo | Valor |
|-------|-------|
| Nome do Componente | ExceptionDialogViewFactory |
| Classe Java | `com.ia.core.view.components.dialog.exception.ExceptionDialogViewFactory` |
| Pacote | `ia-core-view/src/main/java/com/ia/core/view/components/dialog/exception/` |
| Tipo | Fábrica de diálogo de exceção com detalhes expansíveis |
| UC Vinculado | UC-085 |

## Descrição

Fábrica que cria diálogos de exceção Vaadin (`Dialog`) exibindo título "Erro", código do erro, mensagem curta, lista de erros, seção colapsível de detalhes técnicos e botão OK. Implementa `HasTranslator` para internacionalização.

## Estrutura do Diálogo

### Cabeçalho
- Título: `$(CoreApplicationTranslator.TITLE.ERROR)` (via DialogHeaderBar)
- Close on ESC: habilitado

### Conteúdo (VerticalLayout)

1. **Cabeçalho de erro** (BUG-002 / VIW_008) - exibido quando há errorCode ou correlationId:
   - `Código do erro: <errorCode>`
   - `Trace-ID: <correlationId>`
   - Estilo: negrito, white-space pre-wrap, margem inferior

2. **Mensagem de erro** (BUG-001 / VIW_007):
   - Exibida via `Span` dentro de `Div` com classe `error-dialog-content`
   - Cor: `var(--lumo-error-text-color)`
   - white-space: pre-wrap (preserva quebras de linha)
   - Sem tags HTML (texto simples com bullets `•` separados por nova linha)

3. **Detalhes técnicos** (opcional, colapsível):
   - Componente `Details` com label `$(CoreApplicationTranslator.LABEL.DETALHAR)`
   - Conteúdo em `Div` com `white-space: pre-wrap`, `word-break: break-word`, max-height 200px
   - Inclui Correlation ID e Tipo do erro

### Rodapé

- Botão OK com `ButtonVariant.LUMO_ERROR` (vermelho)
- Label: `$(CoreApplicationTranslator.ACTION.OK)`

## Bugs Corrigidos (Esta Change)

| Bug | Descrição | Correção |
|-----|-----------|----------|
| BUG-001 | Tags HTML exibidas como texto cru em mensagens de erro | `formatServiceExceptionMessage` retorna texto simples com bullets |
| BUG-002 | Diálogo exibe nome da classe Java em vez de código de erro e trace-id | `formatErrorHeader` exibe Código do erro e Trace-ID |

## Regras (VIW_*)

- VIW_001: Cores via CSS custom properties (var(--lumo-error-text-color))
- VIW_002: Contraste WCAG 2.2 AA para texto de erro
- VIW_007: Mensagens de erro sem tags HTML (texto legível)
- VIW_008: Código de erro e trace-id exibidos no diálogo de exceção

## Nível de Confiança

🟢 CONFIRMED - Especificação extraída diretamente do código-fonte (ExceptionDialogViewFactory.java, linhas 1-332).
