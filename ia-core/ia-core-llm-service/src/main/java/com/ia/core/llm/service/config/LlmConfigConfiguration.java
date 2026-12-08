package com.ia.core.llm.service.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração de injeção de dependências para as propriedades do módulo LLM.
 * <p>
 * Registra {@link LlmConfigurationProvider} e {@link LlmConfig} como beans
 * Spring a partir das propriedades {@code ia-core.llm.*}, seguindo o padrão
 * {@code *Config} utilizado por todos os módulos do ia-core (ex.:
 * {@code CoreCommunicationConfig}).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmConfigurationProvider
 * @see LlmConfig
 */
@Configuration
@EnableConfigurationProperties(LlmModuleProperties.class)
public class LlmConfigConfiguration {

    /**
     * Cria o bean {@link LlmConfigurationProvider} a partir de
     * {@link LlmModuleProperties}.
     *
     * @param properties propriedades do módulo LLM
     * @return instância configurada de {@link LlmConfigurationProvider}
     */
    @Bean
    public LlmConfigurationProvider llmConfigurationProvider(LlmModuleProperties properties) {
        return new LlmConfigurationProvider(properties);
    }

    /**
     * Cria o bean {@link LlmConfig} com as propriedades injetadas via
     * {@code @Value} e o {@link LlmConfigurationProvider}.
     *
     * @param provider provedor de configuração do módulo LLM
     * @return instância configurada de {@link LlmConfig}
     */
    @Bean
    public LlmConfig llmConfig(LlmConfigurationProvider provider) {
        return new LlmConfig(provider);
    }
}
