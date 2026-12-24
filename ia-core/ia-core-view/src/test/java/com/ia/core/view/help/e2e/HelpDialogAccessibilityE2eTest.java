package com.ia.core.view.help.e2e;

import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.dialog.Dialog;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de acessibilidade do diálogo de ajuda, migrados de Selenium/TestBench
 * para Browserless Testing (ADR-105, T-044).
 *
 * <p>Verifica os atributos ARIA do diálogo, a live region, o contrato de
 * focus trap (diálogo modal) e o CSS de high contrast/reduced motion. O
 * comportamento real de foco e teclado no navegador é coberto por Playwright
 * quando um E2E real for necessário (ver TESTBENCH_MIGRATION_MAP.md).</p>
 *
 * @author Israel Araújo
 */
@DisplayName("Help Dialog Accessibility Tests (Browserless)")
class HelpDialogAccessibilityE2eTest extends BrowserlessTest {

    private final HelpDialogViewFactory viewFactory = new HelpDialogViewFactory();

    private Dialog openDialog() {
        viewFactory.show("Ajuda de Teste",
                "<p>Conteúdo de ajuda para teste de acessibilidade.</p>");
        return find(Dialog.class).first();
    }

    @Nested
    @DisplayName("Teste de Atributos ARIA do Diálogo")
    class DialogAriaAttributesTests {

        @Test
        @DisplayName("Deve ter aria-modal='true' no diálogo")
        void shouldHaveAriaModalTrue() {
            assertEquals("true", openDialog().getElement().getAttribute("aria-modal"),
                    "O diálogo deve ter aria-modal='true' para indicar que é modal");
        }

        @Test
        @DisplayName("Deve ter role='dialog' no diálogo")
        void shouldHaveRoleDialog() {
            assertEquals("dialog", openDialog().getElement().getAttribute("role"),
                    "O diálogo deve ter role='dialog' para semântica apropriada");
        }

        @Test
        @DisplayName("Deve ter título acessível no diálogo")
        void shouldHaveAriaLabelledBy() {
            assertEquals("Ajuda de Teste", openDialog().getHeaderTitle(),
                    "O diálogo deve expor o título que rotula o dialog");
        }
    }

    @Nested
    @DisplayName("Teste de Live Region")
    class LiveRegionTests {

        private Html liveRegion() {
            return openDialog().getChildren()
                    .filter(Html.class::isInstance)
                    .map(Html.class::cast)
                    .filter(html -> "polite".equals(
                            html.getElement().getAttribute("aria-live")))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError(
                            "O conteúdo do diálogo deve ser uma live region"));
        }

        @Test
        @DisplayName("Deve ter aria-live='polite' no conteúdo do diálogo")
        void shouldHaveAriaLivePolite() {
            assertEquals("polite", liveRegion().getElement().getAttribute("aria-live"),
                    "O conteúdo do diálogo deve ter aria-live='polite' para screen readers");
        }

        @Test
        @DisplayName("Deve ter aria-atomic='true' no conteúdo do diálogo")
        void shouldHaveAriaAtomicTrue() {
            assertEquals("true", liveRegion().getElement().getAttribute("aria-atomic"),
                    "O conteúdo do diálogo deve ter aria-atomic='true'");
        }
    }

    @Nested
    @DisplayName("Teste de Foco no Diálogo")
    class DialogFocusTests {

        @Test
        @DisplayName("Deve travar foco no diálogo quando aberto")
        void shouldTrapFocusInDialog() {
            assertTrue(openDialog().isModal(),
                    "O diálogo deve ser modal: é o contrato que ativa o focus trap no cliente");
        }

        @Test
        @DisplayName("Deve fechar o diálogo quando solicitado")
        void shouldCloseDialog() {
            Dialog dialog = openDialog();
            dialog.close();
            assertFalse(dialog.isOpened(), "O diálogo deve fechar");
        }
    }

    @Nested
    @DisplayName("Teste de aria-expanded do botão de ajuda")
    class AriaExpandedTests {

        @Test
        @DisplayName("Deve marcar aria-expanded='true' ao abrir o diálogo")
        void shouldSetAriaExpandedTrueWhenDialogOpens() {
            HelpThemeCss.assertJavascriptSent(() -> openDialog(),
                    ".help-button", "setAttribute('aria-expanded', 'true')");
        }

        @Test
        @DisplayName("Deve marcar aria-expanded='false' ao fechar o diálogo")
        void shouldSetAriaExpandedFalseWhenDialogCloses() {
            Dialog dialog = openDialog();

            HelpThemeCss.assertJavascriptSent(dialog::close,
                    ".help-button", "setAttribute('aria-expanded', 'false')");
        }
    }

    @Nested
    @DisplayName("Teste de High Contrast e Reduced Motion (CSS)")
    class HighContrastAndMotionTests {

        @Test
        @DisplayName("Deve ter borda visível no diálogo em high contrast mode")
        void shouldHaveVisibleBorderInHighContrast() throws IOException {
            String block = HelpThemeCss.mediaBlock(HelpThemeCss.themeCss("component-styles.css"),
                    "prefers-contrast: high", "vaadin-dialog-overlay::part(dialog)");

            assertTrue(HelpThemeCss.declaration(block, "border").contains("2px"),
                    "Em high contrast o diálogo deve ter borda reforçada");
        }

        @Test
        @DisplayName("Deve ter outline de foco visível em high contrast mode")
        void shouldHaveVisibleFocusOutlineInHighContrast() throws IOException {
            String block = HelpThemeCss.mediaBlock(HelpThemeCss.themeCss("component-styles.css"),
                    "prefers-contrast: high", ".help-button:focus-visible");

            assertTrue(HelpThemeCss.declaration(block, "outline").contains("3px"),
                    "Em high contrast o outline de foco deve ser visível");
        }

        @Test
        @DisplayName("Deve respeitar prefers-reduced-motion")
        void shouldRespectReducedMotion() throws IOException {
            String block = HelpThemeCss.mediaBlock(HelpThemeCss.themeCss("component-styles.css"),
                    "prefers-reduced-motion: reduce", "vaadin-dialog-overlay::part(dialog)");

            assertEquals("0.01ms", HelpThemeCss.declaration(block, "animation-duration").split("\\s+")[0],
                    "Com reduced motion o diálogo não deve animar");
        }
    }
}
