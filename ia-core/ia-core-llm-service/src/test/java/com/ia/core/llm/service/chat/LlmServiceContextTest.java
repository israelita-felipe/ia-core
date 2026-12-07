package com.ia.core.llm.service.chat;

import com.ia.core.llm.service.acp.AcpClient;
import com.ia.core.llm.service.config.LlmConfig;
import com.ia.core.llm.service.config.TestLlmModulePropertiesConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Teste de inicialização do contexto Spring para o módulo LLM.
 * <p>
 * Verifica que não há {@code NoSuchBeanDefinitionException} para os beans
 * {@link LlmConfig}, {@link AcpClient} e {@link AcpCommunicator} no contexto
 * da aplicação, confirmando que a substituição de {@code LLMCommunicator}
 * (que não era bean Spring) por {@code AcpCommunicator} (bean Spring) foi
 * corretamente configurada.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmConfig
 * @see AcpClient
 * @see AcpCommunicator
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
    TestLlmModulePropertiesConfig.class,
    com.ia.core.llm.service.config.LlmConfigConfiguration.class,
    com.ia.core.llm.service.config.AcpClientConfig.class,
    AcpCommunicator.class
})
class LlmServiceContextTest {

    @Autowired
    private LlmConfig llmConfig;

    @Autowired
    private AcpClient acpClient;

    @Autowired
    private AcpCommunicator acpCommunicator;

    @Test
    @DisplayName("contexto inicializa com beans LlmConfig, AcpClient e AcpCommunicator sem NoSuchBeanDefinitionException")
    void contextoInicializaComBeansObrigatorios() {
        assertThat(llmConfig).isNotNull();
        assertThat(acpClient).isNotNull();
        assertThat(acpCommunicator).isNotNull();
    }

    @Test
    @DisplayName("AcpCommunicator está configurado com AcpClient e LlmConfig injetados")
    void acpCommunicatorTemDependenciasInjetadas() {
        assertThat(acpCommunicator).isNotNull();
        assertThat(acpClient).isInstanceOf(com.ia.core.llm.service.acp.AcpClient.class);
        assertThat(llmConfig).isNotNull();
    }
}
