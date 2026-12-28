package com.ia.core.view.theme;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propriedades de configuração do tema da camada View.
 *
 * <pre>
 * ia-core:
 *   view:
 *     theme: lumo        # lumo (padrão) | md3 | aura
 *     dark-mode: false   # aparência inicial
 * </pre>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ConfigurationProperties(prefix = "ia-core.view")
public class IaCoreViewThemeProperties {

    /** Tema padrão do Vaadin. */
    public static final String THEME_LUMO = "lumo";

    /** Tema Material Design 3. */
    public static final String THEME_MD3 = "md3";

    /** Tema Aura do Vaadin 24+. */
    public static final String THEME_AURA = "aura";

    private String theme = THEME_LUMO;
    private boolean darkMode = false;

    /**
     * @return tema configurado ({@code lumo}, {@code md3} ou {@code aura})
     */
    public String getTheme() {
        return theme;
    }

    /**
     * Define o tema, normalizando para minúsculas e validando o valor.
     *
     * @param theme {@code lumo}, {@code md3} ou {@code aura}
     * @throws IllegalArgumentException quando o valor é desconhecido
     */
    public void setTheme(String theme) {
        if (theme == null) {
            throw new IllegalArgumentException("ia-core.view.theme não pode ser nulo");
        }
        String normalized = theme.trim().toLowerCase();
        if (!THEME_LUMO.equals(normalized)
            && !THEME_MD3.equals(normalized)
            && !THEME_AURA.equals(normalized)) {
            throw new IllegalArgumentException(
                "ia-core.view.theme inválido: '" + theme + "' (esperado: lumo|md3|aura)");
        }
        this.theme = normalized;
    }

    /**
     * @return {@code true} quando a aparência inicial é escura
     */
    public boolean isDarkMode() {
        return darkMode;
    }

    /**
     * @param darkMode aparência inicial escura
     */
    public void setDarkMode(boolean darkMode) {
        this.darkMode = darkMode;
    }
}
