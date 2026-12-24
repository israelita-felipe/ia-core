package com.ia.core.view.validation;

import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import com.ia.core.view.components.configuracao.page.ConfigurationPageView;
import com.ia.core.view.components.configuracao.page.ConfigurationPageViewModel;
import com.ia.core.view.components.dialog.exception.ExceptionDialogViewFactory;
import com.ia.core.view.components.form.FormView;
import com.ia.core.view.components.form.IFormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.components.list.IListView;
import com.ia.core.view.components.list.ListView;
import com.ia.core.view.components.list.viewModel.IListViewModel;
import com.ia.core.view.components.page.PageView;
import com.ia.core.view.components.page.viewModel.IPageViewModel;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.ia.core.view.usecase.UseCase;
import com.ia.core.view.utils.ViewSizeTokens;
import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.browserless.ViewPackages;
import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.i18n.I18NProvider;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Matriz de responsividade das views de referência no Browserless Testing
 * (T-048 / D-17 / B-01 a B-12 de {@code docs/design-system/responsividade.md}).
 *
 * <p>Executa {@code 320/360/640/768/1024/1440 px}, {@code 200%} de zoom e
 * {@code dir="rtl"} sobre {@link PageView} com formulário e lista,
 * {@link FormView}, {@link ListView} (modo Card), {@code HelpDialog},
 * {@code ExceptionDialog} e {@code ConfigurationPageView}, e verifica o alvo
 * de toque mínimo de 24px.</p>
 *
 * <p><b>O que o Browserless não mede:</b> ele executa a UI na JVM, sem
 * navegador - não há layout computado, zoom real nem medição de alvo clicável.
 * Onde a medição real é impossível, este teste verifica o contrato do lado do
 * servidor equivalente, documentado item a item no relatório gerado em
 * {@code target/responsiveness-matrix-report.md} e em
 * {@code view-conformance.md}:
 * <ul>
 *   <li><b>viewport:</b> as colunas efetivas do {@code FormLayout} são
 *       avaliadas para cada largura a partir dos {@code ResponsiveStep}
 *       declarados (a decisão de colunas é do servidor);</li>
 *   <li><b>overflow:</b> cada largura declarada é resolvida (incluindo
 *       {@code var(--ia-size-*)}) e avaliada na viewport, comparada à área
 *       disponível do overlay;</li>
 *   <li><b>200% de zoom:</b> equivale a metade da viewport efetiva
 *       (1280px -> 640px), avaliado no mesmo contrato de colunas e larguras;</li>
 *   <li><b>RTL:</b> a direção é aplicada no elemento raiz (o Browserless não
 *       aplica o JavaScript de {@code UI.setDirection}) e a árvore renderizada
 *       não pode ter estilo inline físico direcional nem {@code direction}
 *       fixa;</li>
 *   <li><b>alvo de toque:</b> mede-se o tamanho declarado no componente
 *       (o mínimo real depende do layout, medido na revisão manual T-046);
 *       alvos abaixo de 24px são aceitos apenas os do baseline documentado,
 *       com ratchet.</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 2026-12-23
 */
@ViewPackages(packages = "com.ia.core.view.validation")
@DisplayName("Matriz de responsividade: 320-1440px, 200% zoom, RTL e alvos de toque (Browserless)")
class ViewResponsivenessMatrixTest extends BrowserlessTest {

  /** Viewports da matriz B-11. */
  private static final int[] VIEWPORTS = {320, 360, 640, 768, 1024, 1440};

  /** Inset de 8px por lado do overlay do diálogo (Vaadin 25.4). */
  private static final int OVERLAY_INSET = 16;

  /** Alvo de toque mínimo (WCAG 2.2 2.5.8 / B-06). */
  private static final int TOUCH_TARGET_MIN = 24;

  /** Tela de referência para a linha de 200% de zoom (metade = 640px). */
  private static final int ZOOM_SCREEN_WIDTH = 1280;

  /** Raiz de classpath do tema core. */
  private static final String THEME_PATH = "/META-INF/resources/themes/core/";

  /** Arquivos CSS do tema, os mesmos do teste RTL. */
  private static final List<String> THEME_FILES = List.of(
      "styles.css", "component-styles.css", "md3-utilities.css",
      "md3-components.css", "md3-tokens.css", "md3-bridge.css",
      "ia-tokens.css", "responsive-styles.css", "scroll-styles.css",
      "tab-sheet-styles.css", "view-styles.css");

  /** Breakpoints canônicos (B-01). */
  private static final List<Integer> CANONICAL_BREAKPOINTS =
      List.of(0, 640, 768, 1024, 1440);

  /**
   * Alvos de toque abaixo de 24px aceitos no baseline, com o tamanho
   * declarado. Ratchet: se a divergência for corrigida, o teste falha e a
   * entrada deve ser removida. DIV-RSP-09 - revisão manual T-046.
   */
  private static final Map<String, Integer> KNOWN_TARGET_DIVERGENCES =
      Map.of("HeaderBarButton", 16);

  /** Relatório da execução, anexado como evidência em view-conformance.md. */
  private static final Map<String, String> REPORT = new TreeMap<>();

  /** Provider determinístico: devolve a própria chave, sem depender de UI. */
  private static final I18NProvider I18N = new I18NProvider() {
    @Override
    public List<Locale> getProvidedLocales() {
      return List.of(Locale.forLanguageTag("pt-BR"));
    }

    @Override
    public String getTranslation(String key, Locale locale, Object... params) {
      return key;
    }
  };

  /** Estilo inline físico direcional, que quebra o layout em RTL. */
  private static final Pattern PHYSICAL_INLINE_STYLE = Pattern.compile(
      "(?:margin|padding|border|scroll-margin|scroll-padding)-(?:left|right)(?:-[a-z]+)?\\s*:"
          + "|(?:^|;)\\s*(?:left|right)\\s*:"
          + "|text-align\\s*:\\s*(?:left|right)"
          + "|(?:float|clear)\\s*:\\s*(?:left|right)"
          + "|border-(?:top|bottom)-(?:left|right)-radius\\s*:"
          + "|direction\\s*:");

  @AfterAll
  static void writeReport() throws IOException {
    StringBuilder report = new StringBuilder("""
        # Relatório da matriz de responsividade (ViewResponsivenessMatrixTest)

        Gerado por `ia-core-view` no profile `view-conformance` (T-048).
        Diretriz: `docs/design-system/responsividade.md` (B-01 a B-12).
        Executor: Browserless Testing (`com.vaadin.browserless`), sem navegador.

        ## Limitações do Browserless (contrato equivalente verificado)

        | Item da matriz | Não medível no Browserless | Contrato verificado |
        |---|---|---|
        | Colunas por viewport | largura real do `FormLayout` | colunas efetivas calculadas dos `ResponsiveStep` (decisão é do servidor) |
        | Overflow em 320px | layout computado | largura declarada resolvida (`var(--ia-size-*)`) e comparada à viewport |
        | 200% de zoom | zoom do navegador | viewport efetiva de metade da largura (1280px -> 640px) |
        | RTL | direção computada herdada | `dir="rtl"` no elemento raiz, ausência de estilo inline físico e de `direction` fixa |
        | Alvo de toque >= 24px | tamanho renderizado | tamanho declarado no componente + baseline documentado com ratchet |

        """);
    REPORT.values().forEach(section -> report.append(section).append('\n'));
    Path file = Path.of("target", "responsiveness-matrix-report.md");
    Files.createDirectories(file.getParent());
    Files.writeString(file, report.toString());
  }

  @Test
  @DisplayName("FormView: colunas progressivas 1/2/4/6/6 na matriz")
  @UseCase(id = "UC-085", scenario = "Responsividade mobile-first",
      businessRules = {"VIW_003", "VIW_021"})
  void formViewStepsAreProgressiveAcrossViewports() {
    MatrixFormView form = new MatrixFormView();
    UI.getCurrent().add(form);

    List<ResponsiveStep> steps = form.getResponsiveSteps();

    assertEquals(List.of("0px", "640px", "768px", "1024px", "1440px"),
        stepWidths(steps), "breakpoints canônicos de IFormView.ScreenSize");
    assertEquals(List.of(1, 2, 4, 6, 6), stepColumns(steps));
    assertProgressive("FormView", steps);
  }

  @Test
  @DisplayName("ConfigurationPageView: herda a matriz progressiva, sem etapa única")
  @UseCase(id = "UC-085", scenario = "Responsividade mobile-first",
      businessRules = {"VIW_003", "VIW_021"})
  @SuppressWarnings("unchecked")
  void configurationPageViewInheritsProgressiveSteps() {
    ConfigurationPageViewModel<ConfiguracaoSistemaDTO<?>> viewModel =
        mock(ConfigurationPageViewModel.class);
    when(viewModel.getModulosConfiguracao()).thenReturn(List.of());
    MatrixConfigurationPageView view = new MatrixConfigurationPageView(viewModel);
    UI.getCurrent().add(view);

    List<ResponsiveStep> steps = view.getResponsiveSteps();

    assertEquals(List.of("0px", "640px", "768px", "1024px", "1440px"),
        stepWidths(steps), "ConfigurationPageView não pode sobrescrever os passos");
    assertEquals(List.of(1, 2, 4, 6, 6), stepColumns(steps));
    assertProgressive("ConfigurationPageView", steps);
  }

  @Test
  @DisplayName("HelpDialog: largura fluida cabe em todas as viewports")
  @UseCase(id = "UC-085", scenario = "Responsividade mobile-first",
      businessRules = {"VIW_003", "VIW_021"})
  void helpDialogFitsEveryViewport() throws IOException {
    new HelpDialogViewFactory().show("Ajuda de Teste",
        "<p>Conteúdo de ajuda da matriz.</p>");
    Dialog dialog = find(Dialog.class).first();

    String declared = dialog.getWidth();
    assertNotNull(declared);
    String resolved = resolveTokens(declared);
    assertTrue(hasViewportLimit(resolved),
        () -> "HelpDialog deve ter limite de viewport: " + declared + " -> " + resolved);

    StringBuilder table = new StringBuilder("| Viewport | Largura efetiva | Disponível | Resultado |\n"
        + "|---|---|---|---|\n");
    for (int viewport : VIEWPORTS) {
      double effective = evaluate(resolved, viewport);
      double available = viewport - OVERLAY_INSET;
      assertTrue(effective <= available,
          () -> "HelpDialog transborda em " + viewport + "px: " + effective
              + "px > " + available + "px (" + declared + ")");
      table.append("| ").append(viewport).append("px | ")
          .append(format(effective)).append("px | ")
          .append(format(available)).append("px | conforme |\n");
    }
    REPORT.put("02-help-dialog", "## HelpDialog\n\n- largura declarada: `" + declared
        + "` (resolvida: `" + resolved + "`)\n\n" + table);
  }

  @Test
  @DisplayName("ExceptionDialog: largura automática limitada e detalhes roláveis")
  @UseCase(id = "UC-085", scenario = "Responsividade mobile-first",
      businessRules = {"VIW_003", "VIW_021"})
  void exceptionDialogFitsEveryViewport() throws IOException {
    new TestExceptionDialogViewFactory().show(
        new IllegalStateException("Falha ao salvar o registro"),
        "Não foi possível salvar o registro", "Detalhe técnico da falha");
    Dialog dialog = find(Dialog.class).first();

    String declared = dialog.getWidth();
    assertTrue(declared == null || declared.isEmpty() || hasViewportLimit(declared),
        () -> "ExceptionDialog não pode ter largura fixa: " + declared);

    String details = selectorBlock(themeCss("view-styles.css"), ".error-details-content");
    assertTrue(details.contains("overflow: auto"),
        "detalhes técnicos devem rolar em vez de estourar a largura");
    assertTrue(details.contains("word-break: break-word"),
        "detalhes técnicos devem quebrar palavras longas");
    REPORT.put("03-exception-dialog", "## ExceptionDialog\n\n- largura declarada: `"
        + (declared == null || declared.isEmpty() ? "auto (padrão do Dialog)" : declared)
        + "`\n- detalhes técnicos: `overflow: auto` + `word-break: break-word`\n");
  }

  @Test
  @DisplayName("ListView: modo Card abaixo de 640px e tabela a partir dele")
  @UseCase(id = "UC-085", scenario = "Grid em tela pequena",
      businessRules = {"VIW_003", "VIW_021"})
  void listViewSwitchesToCardModeBelow640() {
    MatrixListView list = new MatrixListView();
    UI.getCurrent().add(list);
    int dataColumns = list.getColumns().size();

    StringBuilder table = new StringBuilder("| Viewport | Modo | Colunas de dados | Coluna Card |\n"
        + "|---|---|---|---|\n");
    for (int viewport : VIEWPORTS) {
      list.applyWidth(viewport);
      boolean cardMode = list.getClassNames().contains("list-view--card-mode");
      boolean expectedCard = viewport < 640;

      assertEquals(expectedCard, cardMode, "modo em " + viewport + "px");
      List<com.vaadin.flow.component.grid.Grid.Column<SampleItem>> columns =
          list.getColumns();
      for (int i = 0; i < dataColumns; i++) {
        assertEquals(!expectedCard, columns.get(i).isVisible(),
            "coluna de dados " + i + " em " + viewport + "px");
      }
      assertEquals(expectedCard, columns.get(dataColumns).isVisible(),
          "coluna Card em " + viewport + "px");
      table.append("| ").append(viewport).append("px | ")
          .append(expectedCard ? "Card" : "Tabela").append(" | ")
          .append(expectedCard ? "ocultas" : "visíveis").append(" | ")
          .append(expectedCard ? "visível" : "oculta").append(" |\n");
    }

    list.applyWidth(320);
    Card card = list.card(new SampleItem("Maria", "maria@example.com"));
    assertEquals(2, card.getComponentCount(), "card tem uma linha por coluna de dados");
    REPORT.put("04-list-view", "## ListView (modo Card)\n\n" + table);
  }

  @Test
  @DisplayName("Nenhuma largura declarada transborda em 320px")
  @UseCase(id = "UC-085", scenario = "Responsividade mobile-first",
      businessRules = {"VIW_003", "VIW_021"})
  void noDeclaredWidthOverflowsAt320() {
    List<String> checked = new ArrayList<>();
    for (Component view : referenceViews()) {
      forEachComponent(view, component -> {
        String declared = nullSafe(getComponentSize(component, "width"));
        if (declared == null || declared.isEmpty()) {
          return;
        }
        String resolved = resolveTokens(declared);
        double effective = evaluate(resolved, 320);
        checked.add(component.getClass().getSimpleName() + ": " + declared + " -> "
            + format(effective) + "px");
        assertTrue(effective <= 320,
            () -> component.getClass().getSimpleName() + " declara " + declared
                + " (" + resolved + ") = " + format(effective) + "px > 320px");
      });
    }
    assertFalse(checked.isEmpty(), "a matriz não pode passar por vacuidade");
    REPORT.put("05-overflow-320", "## Overflow em 320px\n\n"
        + checked.size() + " larguras declaradas avaliadas, todas <= 320px:\n\n"
        + checked.stream().map(line -> "- " + line).reduce("", (a, b) -> a + b + "\n"));
  }

  @Test
  @DisplayName("RTL: direção no raiz e nenhum estilo inline físico")
  @UseCase(id = "UC-085", scenario = "AF-7: Direção RTL",
      businessRules = {"VIW_019"})
  void rtlKeepsLogicalDirectionWithoutPhysicalInlineStyles() {
    UI.getCurrent().getElement().setAttribute("dir", "rtl");
    assertEquals("rtl", UI.getCurrent().getElement().getAttribute("dir"));

    for (Component view : referenceViews()) {
      forEachComponent(view, component -> {
        String style = component.getElement().getAttribute("style");
        if (style.isEmpty()) {
          return;
        }
        Matcher physical = PHYSICAL_INLINE_STYLE.matcher(style);
        if (physical.find()) {
          fail(component.getClass().getSimpleName()
              + " usa estilo inline físico/direcional: " + physical.group());
        }
      });
    }

    MatrixFormView form = new MatrixFormView();
    UI.getCurrent().add(form);
    assertEquals(form.icon, form.header.getComponentAt(0),
        "o ícone permanece no inline-start; nenhuma regra pode reordenar em RTL");
    assertEquals(form.title, form.header.getComponentAt(1));
    REPORT.put("06-rtl", "## RTL\n\n- `dir=\"rtl\"` aplicado no elemento raiz\n"
        + "- nenhum estilo inline físico/direcional nas views de referência\n"
        + "- ordem do cabeçalho preservada (ícone no inline-start)\n");
  }

  @Test
  @DisplayName("200% de zoom equivale à metade da viewport")
  @UseCase(id = "UC-085", scenario = "Responsividade mobile-first",
      businessRules = {"VIW_003", "VIW_021"})
  void zoom200BehavesLikeHalfViewport() {
    int effectiveViewport = ZOOM_SCREEN_WIDTH / 2;

    MatrixFormView form = new MatrixFormView();
    UI.getCurrent().add(form);
    int columns = columnsAt(form.getResponsiveSteps(), effectiveViewport);
    assertEquals(2, columns,
        "em 200% de zoom a tela de 1280px vira 640px -> 2 colunas (nunca 6)");

    double helpWidth = evaluate(resolveTokens("var(--ia-size-dialog-width-l)"),
        effectiveViewport);
    assertTrue(helpWidth <= effectiveViewport - OVERLAY_INSET,
        "HelpDialog em zoom 200%: " + helpWidth + "px");

    MatrixListView list = new MatrixListView();
    UI.getCurrent().add(list);
    list.applyWidth(effectiveViewport);
    assertFalse(list.getClassNames().contains("list-view--card-mode"),
        "640px efetivos ficam no modo tabela");
    REPORT.put("07-zoom", "## 200% de zoom\n\n- tela de referência: "
        + ZOOM_SCREEN_WIDTH + "px -> viewport efetiva " + effectiveViewport + "px\n"
        + "- FormView: 2 colunas\n- HelpDialog: " + format(helpWidth)
        + "px <= " + (effectiveViewport - OVERLAY_INSET) + "px\n"
        + "- ListView: modo tabela\n");
  }

  @Test
  @DisplayName("Alvos de toque: >= 24px, exceto baseline documentado com ratchet")
  @UseCase(id = "UC-085", scenario = "Acessibilidade WCAG 2.2 AA",
      businessRules = {"VIW_002"})
  void interactiveTargetsMeet24pxOrKnownDivergence() {
    Map<String, Integer> below = new TreeMap<>();
    for (Component view : referenceViews()) {
      forEachComponent(view, component -> {
        int declared = declaredTargetPx(component);
        if (declared <= 0 || declared >= TOUCH_TARGET_MIN) {
          return;
        }
        if (component instanceof Button || component instanceof NativeButton) {
          fail("alvo de toque abaixo de 24px em botão: "
              + component.getClass().getSimpleName() + " = " + declared + "px");
        }
        below.merge(component.getClass().getSimpleName(), declared, Math::max);
      });
    }

    KNOWN_TARGET_DIVERGENCES.forEach((name, size) ->
        assertEquals(size, below.get(name),
            "DIV-RSP-09 corrigida? remova " + name + " do baseline"));

    Map<String, Integer> newDivergences = new TreeMap<>(below);
    newDivergences.keySet().removeAll(KNOWN_TARGET_DIVERGENCES.keySet());
    assertTrue(newDivergences.isEmpty(),
        () -> "novos alvos de toque abaixo de " + TOUCH_TARGET_MIN + "px: "
            + newDivergences);

    REPORT.put("08-touch-targets", "## Alvos de toque\n\n"
        + "- mínimo WCAG 2.2 (2.5.8): " + TOUCH_TARGET_MIN + "px\n"
        + "- abaixo do mínimo no baseline: " + KNOWN_TARGET_DIVERGENCES
        + " (DIV-RSP-09, correção em T-046)\n"
        + "- novos abaixo do mínimo: nenhum\n");
  }

  @Test
  @DisplayName("Breakpoints do CSS do tema são canônicos")
  @UseCase(id = "UC-085", scenario = "Responsividade mobile-first",
      businessRules = {"VIW_003", "VIW_021"})
  void themeBreakpointsAreCanonical() throws IOException {
    Pattern widthQuery = Pattern.compile(
        "@(?:media|container)[^{]*?\\((?:min|max)-width\\s*:\\s*([\\d.]+)(px|em|rem)");
    Map<String, String> found = new LinkedHashMap<>();
    for (String file : THEME_FILES) {
      Matcher matcher = widthQuery.matcher(themeCss(file));
      while (matcher.find()) {
        double value = Double.parseDouble(matcher.group(1));
        int pixels = (int) Math.round("px".equals(matcher.group(2)) ? value : value * 16);
        found.put(file + ": " + matcher.group(), pixels + "px");
        assertTrue(CANONICAL_BREAKPOINTS.contains(pixels),
            () -> file + " usa breakpoint não canônico: " + matcher.group()
                + " (" + pixels + "px)");
      }
    }
    REPORT.put("09-css-breakpoints", "## Breakpoints no CSS do tema\n\n"
        + (found.isEmpty() ? "- nenhuma media/container query de largura\n"
            : found.entrySet().stream()
                .map(entry -> "- " + entry.getKey() + " -> " + entry.getValue())
                .reduce("", (a, b) -> a + b + "\n")));
  }

  @Test
  @DisplayName("Controle negativo: uma violação injetada é detectada")
  @UseCase(id = "UC-085", scenario = "Responsividade mobile-first",
      businessRules = {"VIW_003", "VIW_021"})
  void negativeControlDetectsInjectedViolations() {
    assertTrue(evaluate("980px", 320) > 320 - OVERLAY_INSET,
        "largura fixa de 980px transborda em 320px");
    assertTrue(columnsAt(List.of(new ResponsiveStep("0px", 1),
            new ResponsiveStep("640px", 6)), 640) > expectedColumns(640),
        "salto de 1 para 6 colunas em 640px viola B-03");
    assertTrue(isCardMode(320), "320px exige modo Card");
    assertFalse(isCardMode(640), "640px fica no modo tabela");
  }

  // ---------------------------------------------------------------------
  // Matriz e helpers
  // ---------------------------------------------------------------------

  /**
   * Verifica a matriz de colunas e a progressão dos passos.
   *
   * @param name  nome da view de referência
   * @param steps passos declarados
   */
  private static void assertProgressive(String name, List<ResponsiveStep> steps) {
    StringBuilder table = new StringBuilder("| Viewport | Colunas | Máximo B-03 | Resultado |\n"
        + "|---|---|---|---|\n");
    int previous = 0;
    for (int viewport : VIEWPORTS) {
      int columns = columnsAt(steps, viewport);
      int max = expectedColumns(viewport);
      assertEquals(max, columns, name + " em " + viewport + "px");
      assertTrue(columns <= max, name + " excede " + max + " colunas em " + viewport + "px");
      assertTrue(columns >= previous, name + " regride em " + viewport + "px");
      previous = columns;
      table.append("| ").append(viewport).append("px | ").append(columns)
          .append(" | ").append(max).append(" | conforme |\n");
    }
    for (int i = 1; i < steps.size(); i++) {
      int growth = stepColumns(steps).get(i) - stepColumns(steps).get(i - 1);
      assertTrue(growth <= 2,
          name + ": salto de " + growth + " colunas em " + stepWidths(steps).get(i));
    }
    REPORT.put("01-" + name.toLowerCase(Locale.ROOT), "## " + name
        + "\n\n" + table);
  }

  /**
   * @param viewport largura em pixels
   * @return colunas máximas do B-03 na viewport
   */
  private static int expectedColumns(int viewport) {
    if (viewport < 640) {
      return 1;
    }
    if (viewport < 768) {
      return 2;
    }
    if (viewport < 1024) {
      return 4;
    }
    return 6;
  }

  /**
   * @param steps    passos declarados
   * @param viewport largura em pixels
   * @return colunas efetivas (último passo que se aplica)
   */
  private static int columnsAt(List<ResponsiveStep> steps, int viewport) {
    int columns = 1;
    for (ResponsiveStep step : steps) {
      if (pixels(step.toJson().get("minWidth").asText()) <= viewport) {
        columns = step.toJson().get("columns").asInt();
      }
    }
    return columns;
  }

  private static List<String> stepWidths(List<ResponsiveStep> steps) {
    return steps.stream().map(step -> step.toJson().get("minWidth").asText()).toList();
  }

  private static List<Integer> stepColumns(List<ResponsiveStep> steps) {
    return steps.stream().map(step -> step.toJson().get("columns").asInt()).toList();
  }

  private static int pixels(String width) {
    Matcher matcher = Pattern.compile("(\\d+)").matcher(width);
    return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
  }

  /** @return modo Card esperado para a viewport (B-08: abaixo de 640px) */
  private static boolean isCardMode(int viewport) {
    return viewport > 0 && viewport < 640;
  }

  /**
   * @param value expressão CSS
   * @return true quando há limite de viewport ({@code min}/{@code max}/
   *     {@code clamp} ou unidade relativa)
   */
  private static boolean hasViewportLimit(String value) {
    String lower = value.toLowerCase(Locale.ROOT);
    return lower.contains("min(") || lower.contains("max(") || lower.contains("clamp(")
        || lower.contains("%") || lower.contains("vw") || lower.contains("vh")
        || lower.contains("em");
  }

  /**
   * Avalia uma expressão de tamanho CSS em pixels para uma viewport.
   *
   * <p>Suporta {@code min()}, {@code max()} e {@code clamp()} aninhados,
   * {@code px}, {@code %}/{@code vw}/{@code dvw} (largura), {@code vh}/{@code dvh}
   * (altura de referência de 800px), {@code em}/{@code rem} (16px) e número puro.
   * Não é um interpretador CSS completo: cobre as expressões do tema.
   *
   * @param expression expressão declarada
   * @param viewport   largura da viewport em pixels
   * @return tamanho efetivo em pixels
   */
  static double evaluate(String expression, int viewport) {
    String expr = expression == null ? "" : expression.trim();
    if (expr.isEmpty()) {
      return 0;
    }
    int open = expr.indexOf('(');
    if (open > 0 && expr.endsWith(")")) {
      String function = expr.substring(0, open).trim().toLowerCase(Locale.ROOT);
      List<Double> values = splitArgs(expr.substring(open + 1, expr.length() - 1))
          .stream().map(argument -> evaluate(argument, viewport)).toList();
      return switch (function) {
        case "min" -> values.stream().mapToDouble(Double::doubleValue).min().orElse(0);
        case "max" -> values.stream().mapToDouble(Double::doubleValue).max().orElse(0);
        case "clamp" -> Math.max(values.get(0), Math.min(values.get(1), values.get(2)));
        case "calc" -> values.get(0);
        default -> values.get(0);
      };
    }
    Matcher matcher = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*(px|vw|dvw|vh|dvh|%|em|rem)?")
        .matcher(expr.toLowerCase(Locale.ROOT));
    if (!matcher.find()) {
      return 0;
    }
    double number = Double.parseDouble(matcher.group(1));
    String unit = matcher.group(2) == null ? "" : matcher.group(2);
    return switch (unit) {
      case "vw", "dvw", "%" -> number * viewport / 100.0;
      case "vh", "dvh" -> number * 8.0;
      case "em", "rem" -> number * 16.0;
      default -> number;
    };
  }

  private static List<String> splitArgs(String arguments) {
    List<String> result = new ArrayList<>();
    int depth = 0;
    int start = 0;
    for (int i = 0; i < arguments.length(); i++) {
      char c = arguments.charAt(i);
      if (c == '(') {
        depth++;
      } else if (c == ')') {
        depth--;
      } else if (c == ',' && depth == 0) {
        result.add(arguments.substring(start, i));
        start = i + 1;
      }
    }
    result.add(arguments.substring(start));
    return result;
  }

  private static String format(double value) {
    return String.format(Locale.ROOT, "%.1f", value);
  }

  /**
   * Resolve {@code var(--ia-*)} pelos tokens declarados em
   * {@code ia-tokens.css} (primeira declaração vence, como no modo Lumo).
   *
   * @param value valor declarado
   * @return valor com os tokens resolvidos
   */
  private static String resolveTokens(String value) {
    Map<String, String> tokens = tokens();
    String resolved = value;
    Matcher matcher = Pattern.compile("var\\(\\s*(--[a-z0-9-]+)[^)]*\\)").matcher(resolved);
    int depth = 0;
    while (matcher.find() && depth++ < 4) {
      String token = tokens.get(matcher.group(1));
      if (token == null) {
        return resolved;
      }
      resolved = resolved.substring(0, matcher.start()) + token
          + resolved.substring(matcher.end());
      matcher = Pattern.compile("var\\(\\s*(--[a-z0-9-]+)[^)]*\\)").matcher(resolved);
    }
    return resolved;
  }

  private static Map<String, String> tokens() {
    Map<String, String> tokens = new LinkedHashMap<>();
    String css = withoutComments(themeCssUnchecked("ia-tokens.css"));
    Matcher matcher = Pattern.compile("(--[a-z0-9-]+)\\s*:\\s*([^;]+);").matcher(css);
    while (matcher.find()) {
      tokens.putIfAbsent(matcher.group(1), matcher.group(2).trim());
    }
    return tokens;
  }

  private static String themeCssUnchecked(String name) {
    try {
      return themeCss(name);
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  private static String withoutComments(String css) {
    return css.replaceAll("(?s)/\\*.*?\\*/", "");
  }

  private static String themeCss(String name) throws IOException {
    try (InputStream input = ViewResponsivenessMatrixTest.class
        .getResourceAsStream(THEME_PATH + name)) {
      assertNotNull(input, "CSS do tema não encontrado no classpath: " + name);
      return new String(input.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static String selectorBlock(String css, String selector) {
    Matcher block = Pattern.compile(
        Pattern.quote(selector) + "\\s*\\{([^}]*)\\}").matcher(css);
    if (!block.find()) {
      fail("seletor não encontrado no tema: " + selector);
    }
    return block.group(1);
  }

  /**
   * @param component componente
   * @return menor tamanho declarado (largura/altura em px), ou 0 se não há
   */
  private static int declaredTargetPx(Component component) {
    int size = 0;
    for (String value : List.of(nullSafe(getComponentSize(component, "width")),
        nullSafe(getComponentSize(component, "height")),
        nullSafe(getComponentSize(component, "min-width")),
        nullSafe(getComponentSize(component, "min-height")))) {
      Matcher matcher = Pattern.compile("(\\d+(?:\\.\\d+)?)px").matcher(value);
      if (matcher.find()) {
        int pixels = (int) Math.round(Double.parseDouble(matcher.group(1)));
        size = size == 0 ? pixels : Math.min(size, pixels);
      }
    }
    return size;
  }

  private static String nullSafe(String value) {
    return value == null ? "" : value;
  }

  /**
   * Percorre o componente e seus filhos.
   *
   * @param root   raiz
   * @param action ação por componente
   */
  private static void forEachComponent(Component root, java.util.function.Consumer<Component> action) {
    action.accept(root);
    root.getChildren().forEach(child -> forEachComponent(child, action));
  }

  /**
   * Cria as views de referência da matriz (sem diálogos).
   *
   * @return views renderizadas na UI atual
   */
  @SuppressWarnings("unchecked")
  private List<Component> referenceViews() {
    MatrixFormView form = new MatrixFormView();
    IPageViewModel<SampleItem> pageViewModel = mock(IPageViewModel.class);
    when(pageViewModel.getType()).thenReturn(SampleItem.class);
    when(pageViewModel.isReadOnly()).thenReturn(false);
    MatrixPageView page = new MatrixPageView(pageViewModel);
    MatrixListView list = new MatrixListView();
    ConfigurationPageViewModel<ConfiguracaoSistemaDTO<?>> configurationViewModel =
        mock(ConfigurationPageViewModel.class);
    when(configurationViewModel.getModulosConfiguracao()).thenReturn(List.of());
    MatrixConfigurationPageView configuration =
        new MatrixConfigurationPageView(configurationViewModel);

    List<Component> views = List.of(form, page, list, configuration);
    views.forEach(view -> UI.getCurrent().add(view));

    new HelpDialogViewFactory().show("Ajuda de Teste", "<p>Conteúdo</p>");
    new TestExceptionDialogViewFactory().show(
        new IllegalStateException("Falha"), "Mensagem", "Detalhe");
    List<Component> all = new ArrayList<>(views);
    all.addAll(find(Dialog.class).all());
    return all;
  }

  // ---------------------------------------------------------------------
  // Views de referência
  // ---------------------------------------------------------------------

  /** Item de exemplo das views de referência. */
  public static class SampleItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name = "";
    private String email = "";

    public SampleItem() {
    }

    public SampleItem(String name, String email) {
      this.name = name;
      this.email = email;
    }

    public String getName() {
      return name;
    }

    public void setName(String name) {
      this.name = name;
    }

    public String getEmail() {
      return email;
    }

    public void setEmail(String email) {
      this.email = email;
    }
  }

  /** View model mínimo de lista, sem mocks de comportamento. */
  static class SampleListViewModel implements IListViewModel<SampleItem> {

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    @Override
    public Class<SampleItem> getType() {
      return SampleItem.class;
    }

    @Override
    public boolean isReadOnly() {
      return false;
    }

    @Override
    public void setReadOnly(boolean readOnly) {
      // view de referência sem estado de somente leitura
    }

    @Override
    public PropertyChangeSupport getPropertyChangeSupport() {
      return support;
    }

    @Override
    public I18NProvider getI18NProvider() {
      return I18N;
    }
  }

  /** View model mínimo de formulário, com um modelo real para o Binder. */
  static class SampleFormViewModel implements IFormViewModel<SampleItem> {

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private SampleItem model = new SampleItem("Maria", "maria@example.com");

    @Override
    public SampleItem getModel() {
      return model;
    }

    @Override
    public void setModel(SampleItem model) {
      this.model = model;
    }

    @Override
    public boolean isReadOnly() {
      return false;
    }

    @Override
    public void setReadOnly(boolean readOnly) {
      // view de referência sem estado de somente leitura
    }

    @Override
    public PropertyChangeSupport getPropertyChangeSupport() {
      return support;
    }

    @Override
    public I18NProvider getI18NProvider() {
      return I18N;
    }
  }

  /** Formulário de referência: cabeçalho com ícone e texto, dois campos e ação. */
  static class MatrixFormView extends FormView<SampleItem> {

    private static final long serialVersionUID = 1L;

    final HorizontalLayout header = new HorizontalLayout();
    final Icon icon = new Icon(VaadinIcon.USER);
    final Span title = new Span("Título");

    MatrixFormView() {
      super(new SampleFormViewModel(), null);
    }

    @Override
    public I18NProvider getI18NProvider() {
      return I18N;
    }

    @Override
    public void createLayout() {
      header.add(icon, title);
      add((Component) header, new TextField("Nome"), new TextField("E-mail"),
          new Button("Salvar"));
    }
  }

  /** Lista de referência com duas colunas de dados e modo Card habilitado. */
  static class MatrixListView extends ListView<SampleItem> {

    private static final long serialVersionUID = 1L;

    MatrixListView() {
      super(new SampleListViewModel());
    }

    @Override
    protected void createColumns() {
      addColumn(SampleItem::getName).setHeader("Nome").setKey("name");
      addColumn(SampleItem::getEmail).setHeader("E-mail").setKey("email");
    }

    void applyWidth(int viewport) {
      applyResponsiveMode(viewport);
    }

    Card card(SampleItem item) {
      return createCard(item);
    }
  }

  /** Página de referência: toolbar, formulário de filtro e lista. */
  static class MatrixPageView extends PageView<SampleItem> {

    private static final long serialVersionUID = 1L;

    MatrixPageView(IPageViewModel<SampleItem> viewModel) {
      super(viewModel, null);
    }

    @Override
    public I18NProvider getI18NProvider() {
      return I18N;
    }

    @Override
    public IFormView<SampleItem> createFormView(IFormViewModel<SampleItem> formViewModel) {
      return new MatrixFormView();
    }

    @Override
    public IListView<SampleItem> createListView(IListViewModel<SampleItem> listViewModel) {
      return new MatrixListView();
    }

    @Override
    public void createListView(VerticalLayout dataWrapper) {
      dataWrapper.add(createListView(new SampleListViewModel()).cast(Component.class));
    }

    @Override
    protected void createFilter(HorizontalLayout wrapper) {
      wrapper.add(createFormView(new SampleFormViewModel()).cast(Component.class));
    }
  }

  /** Página de configuração de referência, sem módulos. */
  static class MatrixConfigurationPageView
      extends ConfigurationPageView<ConfiguracaoSistemaDTO<?>> {

    private static final long serialVersionUID = 1L;

    MatrixConfigurationPageView(
        ConfigurationPageViewModel<ConfiguracaoSistemaDTO<?>> viewModel) {
      super(viewModel, null);
    }

    @Override
    public I18NProvider getI18NProvider() {
      return I18N;
    }
  }

  /** Fábrica de exceção com o provider determinístico do teste. */
  static class TestExceptionDialogViewFactory extends ExceptionDialogViewFactory {

    private static final long serialVersionUID = 1L;

    @Override
    public I18NProvider getI18NProvider() {
      return I18N;
    }
  }

  /** Resolve o tamanho declarado de um componente via HasSize. */
  private static String getComponentSize(Component component, String property) {
    if (component instanceof HasSize hs) {
      return switch (property) {
        case "width" -> hs.getWidth();
        case "height" -> hs.getHeight();
        case "min-width" -> hs.getMinWidth();
        case "min-height" -> hs.getMinHeight();
        default -> null;
      };
    }
    return null;
  }
}
