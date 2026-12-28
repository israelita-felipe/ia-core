package com.ia.core.view.theme;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ThemeConfigurationTest {

    private final ApplicationContextRunner runner =
        new ApplicationContextRunner().withUserConfiguration(ThemeConfiguration.class);

    @Test
    void shouldBindDefaultsAndCreateInitializer() {
        runner.run(context -> {
            IaCoreViewThemeProperties properties =
                context.getBean(IaCoreViewThemeProperties.class);
            assertEquals(IaCoreViewThemeProperties.THEME_LUMO, properties.getTheme());
            assertTrue(!properties.isDarkMode());
            assertNotNull(context.getBean(ThemeRuntimeInitializer.class));
        });
    }

    @Test
    void shouldBindMd3AndDarkMode() {
        runner.withPropertyValues(
                "ia-core.view.theme=md3",
                "ia-core.view.dark-mode=true")
            .run(context -> {
                IaCoreViewThemeProperties properties =
                    context.getBean(IaCoreViewThemeProperties.class);
                assertEquals(IaCoreViewThemeProperties.THEME_MD3, properties.getTheme());
                assertTrue(properties.isDarkMode());
            });
    }

    @Test
    void shouldBindAuraTheme() {
        runner.withPropertyValues("ia-core.view.theme=aura")
            .run(context -> {
                IaCoreViewThemeProperties properties =
                    context.getBean(IaCoreViewThemeProperties.class);
                assertEquals(IaCoreViewThemeProperties.THEME_AURA, properties.getTheme());
            });
    }

    @Test
    void shouldFailStartupForInvalidTheme() {
        runner.withPropertyValues("ia-core.view.theme=invalido")
            .run(context -> assertNotNull(context.getStartupFailure()));
    }
}
