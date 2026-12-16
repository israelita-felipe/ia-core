# Spec de UI: FrameDialogViewFactory (Diálogo de Frame/Impressão)

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regra: VIW_001, VIW_002, VIW_009 (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)
Tipo: Especificação de interface extraída de código-fonte (baseline)

## Identificação

| Campo | Valor |
|-------|-------|
| Nome do Componente | FrameDialogViewFactory |
| Classe Java | `com.ia.core.view.components.dialog.frame.FrameDialogViewFactory` |
| Pacote | `ia-core-view/src/main/java/com/ia/core/view/components/dialog/frame/` |
| Tipo | Fábrica de diálogo de frame (IFrame) para impressão PDF |
| UC Vinculado | UC-085 |

## Descrição

Fábrica que cria diálogos de frame Vaadin (`Dialog` com `IFrame`) para exibir conteúdo, principalmente PDFs de relatórios. Implementa `HasTranslator`. O diálogo usa `DialogVariant.LUMO_NO_PADDING` e é maximizado por padrão.

## Estrutura do Diálogo

### Conteúdo
- `IFrame` com `src` fornecido (geralmente data: URL com base64 do PDF)
- Border: 0
- Tamanho: full (setSizeFull)

### Cabeçalho
- Título fornecido no parâmetro `title`
- `DialogHeaderBar` com `setMaximized(true)`
- Tema: `DialogVariant.LUMO_NO_PADDING`

## Comportamento (BUG-003 / VIW_009)

- Clicar em imprimir deve abrir diálogo com PDF contendo os dados da listagem
- Se a fonte (src) for nula ou vazia, o diálogo não é aberto (evita conteúdo em branco) - `isRenderableSource()` retorna false
- Em caso de erro na geração do PDF, `ReportUtils` delega para `ExceptionViewFactory.handle()` (mensagem de erro clara, não conteúdo em branco)

## Regras (VIW_*)

- VIW_001: Diálogo segue padrão visual do tema ativo
- VIW_002: Acessibilidade do diálogo modal (aria-modal, role="dialog")
- VIW_009: Diálogo de impressão exibe PDF com dados da tela, não conteúdo em branco

## Nível de Confiança

🟢 CONFIRMED - Especificação extraída diretamente do código-fonte (FrameDialogViewFactory.java, linhas 1-51).
