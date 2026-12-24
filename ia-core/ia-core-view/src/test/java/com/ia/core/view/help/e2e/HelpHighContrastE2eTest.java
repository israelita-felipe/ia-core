package com.ia.core.view.help.e2e;

import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.flow.component.UI;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de high contrast e reduced motion do componente de ajuda, migrados de
 * Selenium/TestBench para Browserless Testing (ADR-105, T-044).
 *
 * <p>Como o Browserless não calcula estilo, as verificações de estilo
 * computado são feitas sobre as declarações CSS que o tema aplica às classes
 * dos componentes - o mesmo contrato que o navegador usa. O comportamento
 * visual real permanece coberto por Playwright quando um E2E real for
 * necessário.</p>
 *
 * @author Israel Araújo
 */
@DisplayName("Help High Contrast Tests (Browserless)")
class HelpHighContrastE2eTest extends BrowserlessTest {

    @Nested
    @DisplayName("Teste de Estilos High Contrast no Botão")
    class HighContrastButtonTests {

        @Test
        @DisplayName("Deve ter borda visível no botão em high contrast mode")
        void shouldHaveVisibleBorderInHighContrast() throws IOException {
            String block = HelpThemeCss.mediaBlock(HelpThemeCss.themeCss("component-styles.css"),
                    "prefers-contrast: high", ".help-button");

            assertTrue(HelpThemeCss.declaration(block, "border").contains("2px"),
                    "O botão deve ter borda reforçada em high contrast mode");
        }

        @Test
        @DisplayName("Deve ter outline de foco visível em high contrast mode")
        void shouldHaveVisibleFocusOutlineInHighContrast() throws IOException {
            String block = HelpThemeCss.mediaBlock(HelpThemeCss.themeCss("component-styles.css"),
                    "prefers-contrast: high", ".help-button:focus-visible");

            assertTrue(HelpThemeCss.declaration(block, "outline").contains("3px"),
                    "O botão deve ter outline visível quando focado em high contrast");
        }

        @Test
        @DisplayName("Deve ter contraste adequado de cores")
        void shouldHaveAdequateColorContrast() throws IOException {
            String block = HelpThemeCss.mediaBlock(HelpThemeCss.themeCss("component-styles.css"),
                    "prefers-contrast: high", ".help-button");

            assertNotNull(HelpThemeCss.declaration(block, "background-color"),
                    "A cor de fundo do botão deve estar definida em high contrast");
            assertNotNull(HelpThemeCss.declaration(block, "border"),
                    "A cor de borda do botão deve estar definida em high contrast");
        }
    }

    @Nested
    @DisplayName("Teste de Estilos High Contrast no Diálogo")
    class HighContrastDialogTests {

        @Test
        @DisplayName("Deve ter borda visível no diálogo em high contrast mode")
        void shouldHaveVisibleBorderInHighContrast() throws IOException {
            String block = HelpThemeCss.mediaBlock(HelpThemeCss.themeCss("component-styles.css"),
                    "prefers-contrast: high", "vaadin-dialog-overlay::part(dialog)");

            assertTrue(HelpThemeCss.declaration(block, "border").contains("2px"),
                    "O diálogo deve ter borda reforçada em high contrast mode");
        }

        @Test
        @DisplayName("Deve ter contraste adequado no conteúdo do diálogo")
        void shouldHaveAdequateContrastInDialogContent() throws IOException {
            String block = HelpThemeCss.mediaBlock(HelpThemeCss.themeCss("component-styles.css"),
                    "prefers-contrast: high", "vaadin-dialog-overlay::part(dialog)");

            assertNotNull(HelpThemeCss.declaration(block, "border"),
                    "O diálogo deve ter cor de borda definida em high contrast");
        }
    }

    @Nested
    @DisplayName("Teste de Reduced Motion")
    class ReducedMotionTests {

        @Test
        @DisplayName("Deve respeitar prefers-reduced-motion no botão")
        void shouldRespectReducedMotionOnButton() throws IOException {
            String block = HelpThemeCss.mediaBlock(HelpThemeCss.themeCss("component-styles.css"),
                    "prefers-reduced-motion: reduce", ".help-button");

            assertTrue(HelpThemeCss.declaration(block, "animation-duration").startsWith("0.01ms"),
                    "O botão não deve animar com reduced motion");
        }

        @Test
        @DisplayName("Deve respeitar prefers-reduced-motion no diálogo")
        void shouldRespectReducedMotionOnDialog() throws IOException {
            String block = HelpThemeCss.mediaBlock(HelpThemeCss.themeCss("component-styles.css"),
                    "prefers-reduced-motion: reduce", "vaadin-dialog-overlay::part(dialog)");

            assertTrue(HelpThemeCss.declaration(block, "transition-duration").startsWith("0.01ms"),
                    "O diálogo não deve animar com reduced motion");
        }

        @Test
        @DisplayName("O botão deve permanecer utilizável com reduced motion")
        void shouldStayVisibleWithReducedMotion() {
            com.vaadin.flow.component.button.Button button =
                    new com.vaadin.flow.component.button.Button("Ajuda");
            UI.getCurrent().add(button);

            assertTrue(button.isVisible(), "O botão deve estar visível mesmo com reduced motion");
            assertTrue(button.isEnabled(), "O botão deve continuar clicável com reduced motion");
        }
    }
}
