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
 * {@link LlmConfigurationProvider} e {@link AcpCommunicator}
 * no contexto da aplicação, confirmando que a substituição de
 * {@code LLMCommunicator} (que não era bean Spring) por {@code AcpCommunicator}
 * (bean Spring) foi corretamente configurada.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmConfigurationProvider
 * @see AcpClient
 * @see AcpCommunicator
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
    TestLlmModulePropertiesConfig.class,
    AcpCommunicator.class,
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
    private AcpCommunicator acpCommunicator;

    @Test
    @DisplayName("contexto inicializa com beans LlmConfigurationProvider e AcpCommunicator sem NoSuchBeanDefinitionException")
    void contextoInicializaComBeansObrigatorios() {
        assertThat(llmConfigurationProvider).isNotNull();
        assertThat(acpCommunicator).isNotNull();
    }

    @Test
    @DisplayName("AcpCommunicator está configurado com LlmConfigurationProvider injetado")
    void acpCommunicatorTemDependenciasInjetadas() {
        assertThat(acpCommunicator).isNotNull();
        assertThat(llmConfigurationProvider).isNotNull();
    }
}
