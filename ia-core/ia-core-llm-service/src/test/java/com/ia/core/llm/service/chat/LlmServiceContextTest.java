package com.ia.core.llm.service.chat;

import com.ia.core.llm.service.acp.AcpClient;
import com.ia.core.llm.service.config.LlmConfigurationProvider;
import com.ia.core.llm.service.config.TestLlmModulePropertiesConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Teste de inicialização do contexto Spring para o módulo LLM.
 * <p>
 * Verifica que não há {@code NoSuchBeanDefinitionException} para os beans
 * {@link LlmConfigurationProvider} e {@link AcpClient} no contexto.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmConfigurationProvider
 * @see AcpClient
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
    TestLlmModulePropertiesConfig.class,
    LlmServiceContextTest.TestAcpClientConfig.class
})
class LlmServiceContextTest {

    @Configuration
    static class TestAcpClientConfig {
        @Bean
        public AcpClient acpClient() {
            return Mockito.mock(AcpClient.class);
        }
    }

    @Autowired
    private LlmConfigurationProvider llmConfigurationProvider;

    @Autowired
    private AcpClient acpClient;

    @Test
    @DisplayName("contexto inicializa com LlmConfigurationProvider e AcpClient sem NoSuchBeanDefinitionException")
    void contextoInicializaComBeansObrigatorios() {
        assertThat(llmConfigurationProvider).isNotNull();
        assertThat(acpClient).isNotNull();
    }
}
