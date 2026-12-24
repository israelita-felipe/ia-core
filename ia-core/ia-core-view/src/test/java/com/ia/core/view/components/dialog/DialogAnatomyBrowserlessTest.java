package com.ia.core.view.components.dialog;

import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.NativeButton;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Teste Browserless de anatomia de diálogos e formulários (T-024).
 *
 * <p>Valida:
 * <ul>
 *   <li>Dialog pode ser criado com DialogHeaderBar no cabeçalho e ação no rodapé</li>
 *   <li>CSS do tema define classes de tamanho {@code .dialog-size-m} e {@code .dialog-size-l}</li>
 *   <li>Classes de tamanho referenciam tokens {@code --ia-size-dialog-*}</li>
 *   <li>FormView usa ResponsiveStep com breakpoints canônicos (640/768/1024/1440)</li>
 * </ul>
 *
 * <p>O Browserless Testing roda na JVM sem navegador real; a validação de
 * viewport (640px/1024px) é feita indiretamente pelos breakpoints canônicos
 * de {@link com.ia.core.view.components.form.IFormView.ScreenSize} e pelas
 * classes CSS que referenciam os tokens de tamanho.
 *
 * @author ia-core-apps
 * @since 2026-12-24
 */
class DialogAnatomyBrowserlessTest extends BrowserlessTest {

    private static final String THEME_PATH = "/META-INF/resources/themes/core/";

    private static final Pattern DIALOG_SIZE_TOKEN = Pattern.compile(
        "--ia-size-dialog-(width|height)-[ml]");

    @Test
    @DisplayName("Dialog com DialogHeaderBar tem header estruturado e rodapé com ação")
    void dialogWithHeaderBarHasHeaderAndFooterAction() {
        Dialog dialog = new Dialog();
        DialogHeaderBar header = DialogHeaderBar.addTo(dialog);
        header.setCaption("Título do diálogo");

        Div content = new Div("Conteúdo");
        dialog.add(content);

        NativeButton close = new NativeButton("Fechar", e -> dialog.close());
        dialog.getFooter().add(close);

        UI.getCurrent().add(dialog);
        dialog.open();

        // Cabeçalho existe
        assertNotNull(dialog.getHeader(),
            "Dialog deve ter cabeçalho");

        // DialogHeaderBar foi adicionado ao cabeçalho (não lança exceção)
        assertNotNull(header);
        assertEquals("Título do diálogo", header.getCaption());

        // Rodapé existe e contém o botão de ação
        assertNotNull(dialog.getFooter());
        assertTrue(dialog.getFooter().getElement().getChildren().findAny().isPresent(),
            "Rodapé deve conter elementos (botão de ação)");

        // Diálogo foi aberto e está no UI
        assertTrue(dialog.isOpened());
    }

    @Test
    @DisplayName("CSS de tamanho de diálogo referencia tokens --ia-size-dialog-*")
    void dialogSizeCssReferencesIaSizeDialogTokens() throws IOException {
        String viewStyles = themeCss("view-styles.css");

        // Deve haver classes de tamanho de diálogo
        assertTrue(viewStyles.contains(".dialog-size-m") ||
                viewStyles.contains(".dialog-size-l"),
            "view-styles.css deve definir classes .dialog-size-m e/ou .dialog-size-l");

        // As classes devem referenciar tokens --ia-size-dialog-*
        Matcher m = DIALOG_SIZE_TOKEN.matcher(viewStyles);
        assertTrue(m.find(),
            "CSS deve referenciar tokens --ia-size-dialog-width/height-[ml]");
    }

    @Test
    @DisplayName("CSS de tamanho de diálogo não duplica valores em literais")
    void dialogSizeCssNoLiteralDuplication() throws IOException {
        String viewStyles = themeCss("view-styles.css");

        // Se houver classes de tamanho, não devem conter valores de px hardcoded
        // além dos tokens (exceto nos próprios tokens definidos em ia-tokens.css)
        String sizeBlock = extractBlock(viewStyles, ".dialog-size-m");
        if (sizeBlock != null) {
            // O valor deve ser var(--ia-size-dialog-*), não um literal fixo
            assertTrue(sizeBlock.contains("var(--ia-size-dialog-"),
                "dialog-size-m deve usar var(--ia-size-dialog-*), não literal");
        }
    }

    @Test
    @DisplayName("FormView usa ResponsiveStep com breakpoints canônicos")
    void formViewUsesResponsiveSteps() {
        // ScreenSize está definido em IFormView com breakpoints canônicos
        com.ia.core.view.components.form.IFormView.ScreenSize[] sizes =
            com.ia.core.view.components.form.IFormView.ScreenSize.values();

        assertEquals(5, sizes.length);
        assertEquals(0, sizes[0].getWidth());   // XSM
        assertEquals(640, sizes[1].getWidth()); // SM
        assertEquals(768, sizes[2].getWidth()); // MD
        assertEquals(1024, sizes[3].getWidth()); // LG
        assertEquals(1440, sizes[4].getWidth()); // XLG
    }

    // ========================================================================
    // Helpers
    // ========================================================================

    private String themeCss(String name) throws IOException {
        try (InputStream in = getClass().getResourceAsStream(THEME_PATH + name)) {
            assertNotNull(in, "CSS do tema não encontrado no classpath: " + name);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private String extractBlock(String css, String selector) {
        Pattern block = Pattern.compile(
            Pattern.quote(selector) + "\\s*\\{([^}]*)\\}");
        Matcher matcher = block.matcher(css);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
}
