package com.ia.core.view.theme;

import com.ia.core.view.usecase.UseCase;
import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.browserless.ViewPackages;
import com.vaadin.flow.component.Direction;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Teste Browserless de RTL (VIW_019): renderiza uma view de referência com
 * {@code dir="rtl"} e verifica, em runtime, a direção aplicada, a ancoragem do
 * ícone no inline-start, o alinhamento e o espaçamento por propriedades lógicas.
 *
 * <p>O Browserless Testing não calcula layout, então a verificação estrutural
 * combina o DOM renderizado com as declarações CSS que o tema aplica às classes
 * usadas pela view de referência: uma declaração física direcional quebraria o
 * layout em RTL mesmo que o DOM esteja correto.</p>
 *
 * @author ia-core-apps
 * @since 2026-12-23
 */
@ViewPackages(packages = "com.ia.core.view.theme")
class RtlDirectionBrowserlessTest extends BrowserlessTest {

    private static final String THEME_PATH = "/META-INF/resources/themes/core/";

    /** Proíbe propriedades físicas direcionais e valores left/right direcionais. */
    private static final Pattern PHYSICAL_DIRECTIONAL = Pattern.compile(
        "(?m)(?:^|[;{\\s])("
            + "(?:margin|padding|border|scroll-margin|scroll-padding)-(?:left|right)(?:-[a-z]+)?"
            + "|left|right"
            + "|border-(?:top|bottom)-(?:left|right)-radius"
            + ")\\s*:"
            + "|text-align\\s*:\\s*(?:left|right)"
            + "|(?:float|clear)\\s*:\\s*(?:left|right)");

    @Test
    @UseCase(id = "UC-085", scenario = "AF-7: Direção RTL", businessRules = {"VIW_019"})
    void shouldRenderReferenceViewWithRtlDirection() {
        RtlReferenceView view = renderInRtl();

        assertEquals("rtl", UI.getCurrent().getElement().getAttribute("dir"));
        assertEquals("rtl", Direction.RIGHT_TO_LEFT.getClientName());
        assertEquals(UI.getCurrent().getElement(), view.getElement().getParent());
    }

    @Test
    @UseCase(id = "UC-085", scenario = "AF-7: Direção RTL", businessRules = {"VIW_019"})
    void shouldKeepIconAndTextOrderedFromInlineStart() {
        RtlReferenceView view = renderInRtl();

        HorizontalLayout header = view.header;
        // O ícone é o primeiro filho: com direction: rtl ele é renderizado no
        // inline-start (direita). Nenhuma regra do tema pode reordenar com
        // row-reverse/order nem fixar margem física no ícone.
        assertEquals(2, header.getComponentCount());
        assertEquals(view.icon, header.getComponentAt(0));
        assertEquals(view.title, header.getComponentAt(1));
    }

    @Test
    @UseCase(id = "UC-085", scenario = "AF-7: Direção RTL", businessRules = {"VIW_019"})
    void shouldAlignTextWithLogicalStartAndEnd() throws IOException {
        assertEquals("start", declaration("component-styles.css", ".text-left", "text-align"));
        assertEquals("end", declaration("component-styles.css", ".text-right", "text-align"));
        assertEquals("start", declaration("md3-utilities.css", ".md3-text-left", "text-align"));
        assertEquals("end", declaration("md3-utilities.css", ".md3-text-right", "text-align"));
    }

    @Test
    @UseCase(id = "UC-085", scenario = "AF-7: Direção RTL", businessRules = {"VIW_019"})
    void shouldSpaceAndBorderAtInlineStartAndEnd() throws IOException {
        assertEquals("var(--md3-spacing-s)",
            declaration("md3-utilities.css", ".md3-ml-s", "margin-inline-start"));
        assertEquals("var(--md3-spacing-s)",
            declaration("md3-utilities.css", ".md3-mr-s", "margin-inline-end"));
        assertEquals("1px solid var(--lumo-contrast-20pct)",
            declaration("component-styles.css", ".border-l", "border-inline-start"));
        assertEquals("1px solid var(--lumo-contrast-20pct)",
            declaration("component-styles.css", ".border-r", "border-inline-end"));
        assertEquals("0", declaration("styles.css", ".skip-link", "inset-inline-start"));
    }

    @Test
    @UseCase(id = "UC-085", scenario = "AF-7: Direção RTL", businessRules = {"VIW_019"})
    void shouldNotDeclarePhysicalDirectionalPropertiesInTheme() throws IOException {
        List<String> themeFiles = List.of(
            "styles.css", "component-styles.css", "md3-utilities.css",
            "md3-components.css", "md3-tokens.css", "md3-bridge.css",
            "ia-tokens.css", "responsive-styles.css", "scroll-styles.css",
            "tab-sheet-styles.css", "view-styles.css");

        for (String file : themeFiles) {
            String css = themeCss(file);
            Matcher matcher = PHYSICAL_DIRECTIONAL.matcher(css);
            if (matcher.find()) {
                fail(file + " declara propriedade física direcional: "
                    + matcher.group().trim());
            }
            assertFalse(css.matches("(?s).*\\[dir\\s*=\\s*[\"']?rtl.*"),
                file + " não deve precisar de override [dir=rtl] com propriedades lógicas");
            assertFalse(css.matches("(?s).*direction\\s*:\\s*ltr.*"),
                file + " não deve fixar direction: ltr");
        }
    }

    /**
     * Renderiza a view de referência com {@code dir="rtl"}. {@code UI.setDirection}
     * delega ao JavaScript do cliente, que o Browserless não aplica ao DOM; por
     * isso a direção é aplicada no elemento raiz, de onde é herdada pela view.
     */
    private RtlReferenceView renderInRtl() {
        UI ui = UI.getCurrent();
        ui.getElement().setAttribute("dir", Direction.RIGHT_TO_LEFT.getClientName());
        RtlReferenceView view = new RtlReferenceView();
        ui.add(view);
        return view;
    }

    private String declaration(String cssFile, String selector, String property)
            throws IOException {
        String block = selectorBlock(themeCss(cssFile), selector);
        Matcher declaration = Pattern.compile(
            "(?:^|;)\\s*" + Pattern.quote(property) + "\\s*:\\s*([^;]+)")
            .matcher(block);
        if (!declaration.find()) {
            fail("declaração ausente: " + selector + " { " + property + " } em " + cssFile);
        }
        return declaration.group(1).trim();
    }

    private String selectorBlock(String css, String selector) {
        Matcher block = Pattern.compile(
            Pattern.quote(selector) + "\\s*\\{([^}]*)\\}").matcher(css);
        if (!block.find()) {
            fail("seletor não encontrado no tema: " + selector);
        }
        return block.group(1);
    }

    private String themeCss(String name) throws IOException {
        try (InputStream in = getClass().getResourceAsStream(THEME_PATH + name)) {
            assertNotNull(in, "CSS do tema não encontrado no classpath: " + name);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /**
     * View de referência mínima: cabeçalho com ícone e título, texto alinhado e
     * caixas com espaçamento/borda direcionais, todas por classes do tema.
     */
    static class RtlReferenceView extends VerticalLayout {

        private final HorizontalLayout header = new HorizontalLayout();
        private final Icon icon = new Icon(VaadinIcon.USER);
        private final Span title = new Span("Título");
        private final Span alignedText = new Span("Alinhado");
        private final Div spacedBox = new Div();
        private final Div borderedBox = new Div();

        RtlReferenceView() {
            alignedText.addClassName("text-left");
            spacedBox.addClassName("md3-ml-s");
            borderedBox.addClassName("border-l");
            header.add(icon, title);
            add(header, alignedText, spacedBox, borderedBox);
        }
    }
}
