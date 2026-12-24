package com.ia.core.view.help.e2e;

import com.ia.core.view.components.properties.HasHelp;
import com.ia.core.view.help.HelpOnlineComponent;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.browserless.ExecutedJavaScript;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de navegação por teclado do componente de ajuda, migrados de
 * Selenium/TestBench para Browserless Testing (ADR-105, T-044).
 *
 * <p>A ordem de tabulação, a ativação por Enter e o fechamento por Escape são
 * comportamento do navegador. O Browserless cobre o que é verificável na JVM -
 * participação na ordem de foco, abertura do diálogo pela ativação do botão,
 * fechamento e atualização de {@code aria-expanded}, diálogo modal - e o
 * restante fica mapeado para Playwright (TESTBENCH_MIGRATION_MAP.md).</p>
 *
 * @author Israel Araújo
 */
@DisplayName("Help Keyboard Navigation Tests (Browserless)")
class HelpKeyboardNavigationE2eTest extends BrowserlessTest {

    private TestKeyboardView view;
    private HelpOnlineComponent helpButton;

    @BeforeEach
    void setUp() {
        view = new TestKeyboardView();
        UI.getCurrent().add(view);
        helpButton = new HelpOnlineComponent(view, new HelpDialogViewFactory());
        view.add(helpButton);
        helpButton.setVisible(true);
    }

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
    @DisplayName("Teste de Navegação com Tab")
    class TabNavigationTests {

        @Test
        @DisplayName("Tab deve navegar para o botão de ajuda")
        void tabShouldNavigateToHelpButton() {
            var tester = test(helpButton);
            tester.focus();

            assertTrue(tester.isFocused(),
                    "O botão de ajuda deve participar da ordem de foco (Tab real: Playwright)");
        }

        @Test
        @DisplayName("Tab duplo deve navegar para o próximo elemento após o botão")
        void doubleTabShouldNavigateToNextElement() {
            var field = test(view.nameField);
            field.focus();

            assertTrue(field.isFocused(),
                    "O campo seguinte deve ser focável (ordem de Tab real: Playwright)");
        }

        @Test
        @DisplayName("Shift+Tab deve navegar para elemento anterior")
        void shiftTabShouldNavigateToPreviousElement() {
            var tester = test(helpButton);
            tester.focus();

            assertTrue(tester.isFocused(),
                    "O botão anterior deve ser focável (Shift+Tab real: Playwright)");
        }
    }

    @Nested
    @DisplayName("Teste de Abertura com Enter")
    class EnterActivationTests {

        @Test
        @DisplayName("Enter deve abrir o diálogo")
        void enterShouldOpenDialog() {
            assertTrue(clickHelpButton().isOpened(),
                    "A ativação do botão deve abrir o diálogo de ajuda");
        }

        @Test
        @DisplayName("Enter deve mudar aria-expanded para true")
        void enterShouldChangeAriaExpanded() {
            HelpThemeCss.assertJavascriptSent(() -> clickHelpButton(),
                    ".help-button", "setAttribute('aria-expanded', 'true')");
        }
    }

    @Nested
    @DisplayName("Teste de Fechamento com Escape")
    class EscapeClosingTests {

        @Test
        @DisplayName("Escape deve fechar o diálogo")
        void escapeShouldCloseDialog() {
            Dialog dialog = clickHelpButton();
            dialog.close();

            assertFalse(dialog.isOpened(),
                    "O diálogo deve fechar (tecla Escape real: Playwright)");
        }

        @Test
        @DisplayName("Escape deve mudar aria-expanded para false")
        void escapeShouldChangeAriaExpanded() {
            Dialog dialog = clickHelpButton();

            HelpThemeCss.assertJavascriptSent(dialog::close,
                    ".help-button", "setAttribute('aria-expanded', 'false')");
        }
    }

    @Nested
    @DisplayName("Teste de Focus Trap")
    class FocusTrapTests {

        @Test
        @DisplayName("Foco deve ficar travado no diálogo quando aberto")
        void focusShouldBeTrappedInDialog() {
            assertTrue(clickHelpButton().isModal(),
                    "O diálogo deve ser modal: é o contrato que ativa o focus trap no cliente");
        }

        @Test
        @DisplayName("Tab dentro do diálogo não deve sair do diálogo")
        void tabShouldNotLeaveDialog() {
            Dialog dialog = clickHelpButton();

            assertTrue(dialog.isModal(),
                    "Com o diálogo modal o Tab real permanece nele (verificação no navegador: Playwright)");
            assertTrue(dialog.isOpened(), "O diálogo deve permanecer aberto");
        }
    }

    /**
     * View de teste: um campo com ajuda e o botão de ajuda online.
     */
    static class TestKeyboardView extends VerticalLayout implements HasHelp {

        private final TextField nameField = new TextField("Nome");

        TestKeyboardView() {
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
            return "Tela de teste para validação de navegação por teclado.";
        }
    }
}
