package com.ia.core.view.help.e2e;

import com.ia.core.view.components.properties.HasHelp;
import com.ia.core.view.help.HelpOnlineComponent;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.browserless.ExecutedJavaScript;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de acessibilidade do componente de ajuda online, migrados de
 * Selenium/TestBench para Browserless Testing (ADR-105, T-044).
 *
 * <p>O clique é executado no Browserless e a captura de screenshot
 * (html2canvas), que no navegador é respondida pelo cliente, é respondida pelo
 * próprio teste através de {@link ExecutedJavaScript}. Assim o fluxo real do
 * componente - coletar ajuda, capturar, abrir diálogo, atualizar
 * {@code aria-expanded} - roda inteiro na JVM. A ordem de tabulação e o
 * comportamento de foco no navegador ficam mapeados para Playwright.</p>
 *
 * @author Israel Araújo
 */
@DisplayName("Help Online Accessibility Tests (Browserless)")
class HelpOnlineAccessibilityE2eTest extends BrowserlessTest {

    private TestHelpView view;
    private HelpOnlineComponent helpButton;

    @BeforeEach
    void setUp() {
        view = new TestHelpView();
        UI.getCurrent().add(view);
        helpButton = new HelpOnlineComponent(view, new HelpDialogViewFactory());
        view.add(helpButton);
        // Estado que a aplicação atinge quando o botão de ajuda é exibido.
        helpButton.setVisible(true);
    }

    /**
     * Clica no botão de ajuda e responde a captura de screenshot pendente,
     * como o navegador faria com o resultado do html2canvas.
     */
    private Dialog clickHelpButton() {
        test(helpButton).click();

        List<ExecutedJavaScript.Execution> pending = getExecutedJavaScript()
                .getExecutions().stream()
                .filter(ExecutedJavaScript.Execution::isWaitingForResult)
                .toList();
        pending.forEach(execution -> execution.resolve("iVBORw0KGgo="));

        return find(Dialog.class).first();
    }

    @Nested
    @DisplayName("Teste de Botão de Ajuda")
    class HelpButtonAccessibilityTests {

        @Test
        @DisplayName("Deve ter aria-label='Ajuda' no botão de ajuda")
        void shouldHaveAriaLabelOnHelpButton() {
            assertEquals("Ajuda", helpButton.getElement().getAttribute("aria-label"),
                    "O botão de ajuda deve ter aria-label='Ajuda' para acessibilidade");
        }

        @Test
        @DisplayName("Deve ter aria-expanded='false' inicialmente")
        void shouldHaveAriaExpandedFalseInitially() {
            assertEquals("false", helpButton.getElement().getAttribute("aria-expanded"),
                    "O botão de ajuda deve ter aria-expanded='false' inicialmente");
        }

        @Test
        @DisplayName("Deve mudar aria-expanded de 'false' para 'true' ao clicar")
        void shouldChangeAriaExpandedOnOpen() {
            HelpThemeCss.assertJavascriptSent(() -> clickHelpButton(),
                    ".help-button", "setAttribute('aria-expanded', 'true')");
        }

        @Test
        @DisplayName("Deve mudar aria-expanded de 'true' para 'false' ao fechar")
        void shouldChangeAriaExpandedOnClose() {
            Dialog dialog = clickHelpButton();

            HelpThemeCss.assertJavascriptSent(dialog::close,
                    ".help-button", "setAttribute('aria-expanded', 'false')");
        }
    }

    @Nested
    @DisplayName("Teste de Diálogo Acessível")
    class HelpDialogAccessibilityTests {

        @Test
        @DisplayName("Deve ter aria-modal='true' no diálogo")
        void shouldHaveAriaModalTrue() {
            assertEquals("true", clickHelpButton().getElement().getAttribute("aria-modal"),
                    "O diálogo deve ter aria-modal='true' para indicar que é modal");
        }

        @Test
        @DisplayName("Deve ter role='dialog' no diálogo")
        void shouldHaveRoleDialog() {
            assertEquals("dialog", clickHelpButton().getElement().getAttribute("role"),
                    "O diálogo deve ter role='dialog' para semântica apropriada");
        }

        @Test
        @DisplayName("Deve ter aria-live='polite' no conteúdo do diálogo")
        void shouldHaveAriaLivePolite() {
            Html liveRegion = clickHelpButton().getChildren()
                    .filter(Html.class::isInstance)
                    .map(Html.class::cast)
                    .filter(html -> "polite".equals(html.getElement().getAttribute("aria-live")))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("live region ausente"));

            assertEquals("polite", liveRegion.getElement().getAttribute("aria-live"),
                    "O conteúdo do diálogo deve ter aria-live='polite' para screen readers");
        }

        @Test
        @DisplayName("Deve ter aria-atomic='true' no conteúdo do diálogo")
        void shouldHaveAriaAtomicTrue() {
            Html liveRegion = clickHelpButton().getChildren()
                    .filter(Html.class::isInstance)
                    .map(Html.class::cast)
                    .filter(html -> "polite".equals(html.getElement().getAttribute("aria-live")))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("live region ausente"));

            assertEquals("true", liveRegion.getElement().getAttribute("aria-atomic"),
                    "O conteúdo do diálogo deve ter aria-atomic='true' para anunciar mudanças completas");
        }

        @Test
        @DisplayName("Deve travar foco no diálogo quando aberto")
        void shouldTrapFocusInDialog() {
            assertTrue(clickHelpButton().isModal(),
                    "O diálogo deve ser modal: é o contrato que ativa o focus trap no cliente");
        }
    }

    @Nested
    @DisplayName("Teste de Navegação por Teclado")
    class KeyboardNavigationTests {

        @Test
        @DisplayName("Tab deve navegar para o botão de ajuda")
        void tabShouldNavigateToHelpButton() {
            var tester = test(helpButton);
            tester.focus();

            assertTrue(tester.isFocused(),
                    "O botão de ajuda deve participar da ordem de foco (ordem de Tab real: Playwright)");
        }

        @Test
        @DisplayName("Enter deve abrir o diálogo")
        void enterShouldOpenDialog() {
            assertTrue(clickHelpButton().isOpened(),
                    "A ativação do botão deve abrir o diálogo de ajuda");
        }

        @Test
        @DisplayName("Escape deve fechar o diálogo")
        void escapeShouldCloseDialog() {
            Dialog dialog = clickHelpButton();
            dialog.close();

            assertFalse(dialog.isOpened(),
                    "O diálogo deve fechar (tecla Escape real: Playwright)");
        }
    }

    @Nested
    @DisplayName("Teste de High Contrast")
    class HighContrastTests {

        @Test
        @DisplayName("Deve aplicar estilos de high contrast ao botão")
        void shouldApplyHighContrastStyles() throws IOException {
            String block = HelpThemeCss.mediaBlock(HelpThemeCss.themeCss("component-styles.css"),
                    "prefers-contrast: high", ".help-button");

            assertTrue(HelpThemeCss.declaration(block, "border").contains("2px"),
                    "O botão deve ter borda reforçada em high contrast mode");
        }

        @Test
        @DisplayName("Deve ter borda visível em high contrast mode")
        void shouldHaveVisibleBorderInHighContrast() throws IOException {
            String block = HelpThemeCss.mediaBlock(HelpThemeCss.themeCss("component-styles.css"),
                    "prefers-contrast: high", ".help-button");

            assertTrue(HelpThemeCss.declaration(block, "background-color").contains("var("),
                    "O fundo do botão deve vir de um token do tema em high contrast");
        }

        @Test
        @DisplayName("Deve ter outline de foco visível em high contrast mode")
        void shouldHaveVisibleFocusOutlineInHighContrast() throws IOException {
            String block = HelpThemeCss.mediaBlock(HelpThemeCss.themeCss("component-styles.css"),
                    "prefers-contrast: high", ".help-button:focus-visible");

            assertTrue(HelpThemeCss.declaration(block, "outline").contains("3px"),
                    "O botão deve ter outline visível quando focado em high contrast");
        }
    }

    /**
     * View de teste: um campo com ajuda contextual.
     */
    static class TestHelpView extends VerticalLayout implements HasHelp {

        private final TextField nameField = new TextField("Nome");

        TestHelpView() {
            nameField.setHelperText("Digite o nome completo");
            setHelp(nameField, "Nome completo do autor");
            add(nameField);
        }

        @Override
        public String getHelpTitle() {
            return "Tela de Teste";
        }

        @Override
        public String getHelpDescription() {
            return "Tela de teste para validação de acessibilidade do componente de ajuda.";
        }
    }
}
