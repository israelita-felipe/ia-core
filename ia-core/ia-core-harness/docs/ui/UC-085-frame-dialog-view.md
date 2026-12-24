# Spec de UI: FrameDialogViewFactory (Diálogo de Frame/Impressão)

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regras: VIW_001, VIW_002, VIW_009, VIW_013 a VIW_025 (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)
Padrão: [docs/design-system/README.md](../design-system/README.md)
Tipo: Especificação de interface extraída de código-fonte (baseline)

## Identificação

| Campo | Valor |
|-------|-------|
| Nome do Componente | FrameDialogViewFactory |
| Classe Java | `com.ia.core.view.components.dialog.frame.FrameDialogViewFactory` |
| Pacote | `ia-core-view/src/main/java/com/ia/core/view/components/dialog/frame/` |
| Tipo | Fábrica de diálogo de frame (IFrame) para impressão PDF |
| UC Vinculado | UC-085 |
| Tema | Lumo (padrão) ou MD3 (tema suportado) |

## Descrição

Fábrica que cria diálogos de frame Vaadin (`Dialog` com `IFrame`) para exibir conteúdo, principalmente PDFs de relatórios. Implementa `HasTranslator`. O diálogo usa `DialogVariant.NO_PADDING` (variante estrutural agnóstica de tema) e é maximizado por padrão.

## Anatomia do Diálogo

Padrão D-08: **diálogo = `DialogHeaderBar` + conteúdo + rodapé de ações**. Este diálogo é uma exceção justificada: é um visualizador de conteúdo (PDF), com ações no cabeçalho (maximizar/fechar) e sem rodapé de ações.

| Região | Implementação | Padrão aplicável |
|--------|----------------|------------------|
| Cabeçalho | Título do parâmetro + `DialogHeaderBar` maximizado | D-08; [components.md](../design-system/components.md) §3.2.4 |
| Conteúdo | `IFrame` com `src` (PDF) | [components.md](../design-system/components.md) §3.4 |
| Rodapé | Não há (ações no cabeçalho) | Exceção justificada |

## Estrutura do Diálogo

### Conteúdo

- `IFrame` com `src` fornecido (geralmente data: URL com base64 do PDF)
- Classe CSS `frame-dialog-iframe`; border 0
- Tamanho: full (`setSizeFull`)

### Cabeçalho

- Título fornecido no parâmetro `title`
- `DialogHeaderBar` com `setMaximized(true)`
- Variante: `DialogVariant.NO_PADDING`

## Comportamento (BUG-003 / VIW_009)

- Clicar em imprimir deve abrir diálogo com PDF contendo os dados da listagem
- Se a fonte (src) for nula ou vazia, o diálogo não é aberto (evita conteúdo em branco) - `isRenderableSource()` retorna false
- Em caso de erro na geração do PDF, `ReportUtils` delega para `ExceptionViewFactory.handle()` (mensagem de erro clara, não conteúdo em branco)

## Conformidade com o Padrão de View

| Requisito | Referência | Situação |
|-----------|------------|----------|
| Token único `--ia-*` | [tokens.md](../design-system/tokens.md), VIW_013 | ✅ Estilos do tema; nenhum valor de paleta em Java. |
| Componente do catálogo gratuito | [components.md](../design-system/components.md), VIW_015 | ✅ Dialog, IFrame e DialogHeaderBar têm entrada no catálogo; nenhum Pro. |
| Criação via fábrica | components.md R-05, VIW_016 | ✅ Acesso por `ViewFactory.frame()`; componentes internos pertencem à fábrica. |
| Variante agnóstica | [md3.md](../design-system/md3.md), VIW_017 | ✅ `DialogVariant.NO_PADDING` é variante estrutural comum aos temas; sem `LUMO_*`. |
| CSS-first | ADR-056, VIW_018 | ✅ Classe `frame-dialog-iframe` em `themes/core/`; sem `getStyle().set(...)`. |
| i18n | ADR-003, VIW_004 | ✅ Título vem do chamador traduzido; fábrica implementa `HasTranslator`. |
| Abas ≤ 2 níveis | [tabs.md](../design-system/tabs.md), VIW_020 | n/a - o diálogo não cria abas. |
| Breakpoints e matriz | [responsividade.md](../design-system/responsividade.md), VIW_021 | ⚠️ Frame full-size acompanha o overlay; alvo de 16 px no `DialogHeaderBar` (DIV-RSP-09). |

## Declaração de Responsividade

| Campo | Valor |
|-------|-------|
| Breakpoints | XS < 640 / S 640 / M 768 / L 1024 / XL 1440 |
| FormLayout | n/a |
| Container queries | n/a - o frame ocupa o overlay |
| Tamanho fluido | 100% do overlay do diálogo; conteúdo do PDF com scroll/zoom nativos |
| Alvo de toque mínimo | 24x24 px; atual 16 px nos botões do `DialogHeaderBar` (DIV-RSP-09) |
| Matriz | 320/360/640/768/1024/1440 px + 200% de zoom + `dir="rtl"` |
| Evidência | Auditoria estática; matriz browserless pendente (T-048) |
| Divergências | DIV-RSP-09 (alvo de toque) |

## Regras (VIW_*)

- VIW_001: Diálogo segue padrão visual do tema ativo (Lumo ou MD3)
- VIW_002: Acessibilidade do diálogo modal (aria-modal, role="dialog", iframe com title)
- VIW_009: Diálogo de impressão exibe PDF com dados da tela, não conteúdo em branco
- VIW_013 a VIW_025: Contrato da padronização de view

## Nível de Confiança

🟢 CONFIRMED - Especificação extraída diretamente do código-fonte
(FrameDialogViewFactory.java), reconciliada com o padrão da change em
2026-12-23.
