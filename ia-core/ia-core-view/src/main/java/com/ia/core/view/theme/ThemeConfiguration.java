package com.ia.core.view.theme;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Auto-configuração do tema da camada View.
 *
 * <p>Expõe {@link IaCoreViewThemeProperties} e registra o
 * {@link ThemeRuntimeInitializer} que aplica o tema em cada UI. O bean é
 * opcional: uma aplicação pode sobrescrever o inicializador declarando o seu
 * próprio {@link ThemeRuntimeInitializer}.</p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Configuration
@EnableConfigurationProperties(IaCoreViewThemeProperties.class)
public class ThemeConfiguration {

    /**
     * @param properties propriedades do tema
     * @return inicializador do tema em runtime
     */
    @Bean
    @ConditionalOnMissingBean
    public ThemeRuntimeInitializer themeRuntimeInitializer(IaCoreViewThemeProperties properties) {
        return new ThemeRuntimeInitializer(properties);
    }
}
