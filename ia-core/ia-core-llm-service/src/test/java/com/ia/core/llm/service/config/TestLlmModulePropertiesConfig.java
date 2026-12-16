package com.ia.core.llm.service.config;

import com.ia.core.llm.service.config.LlmModuleProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração de teste para habilitar {@link LlmModuleProperties}
 * e criar o bean {@link LlmConfigurationProvider}.
 */
@Configuration
@EnableConfigurationProperties(LlmModuleProperties.class)
public class TestLlmModulePropertiesConfig {

    @Bean
    public LlmConfigurationProvider llmConfigurationProvider(LlmModuleProperties llmModuleProperties) {
        return new LlmConfigurationProvider(llmModuleProperties);
    }
}
