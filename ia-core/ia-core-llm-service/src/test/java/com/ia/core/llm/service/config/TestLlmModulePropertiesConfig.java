package com.ia.core.llm.service.config;

import com.ia.core.llm.service.config.LlmModuleProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração de teste para habilitar {@link LlmModuleProperties}.
 */
@Configuration
@EnableConfigurationProperties(LlmModuleProperties.class)
public class TestLlmModulePropertiesConfig {
}
