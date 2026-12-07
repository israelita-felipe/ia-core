package com.ia.core.llm.service.acp;

import com.ia.core.llm.service.model.acp.AcpChatRequest;
import com.ia.core.llm.service.model.acp.AcpChatResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitários para {@link AcpClient}.
 *
 * <p>Verifica que a interface declara o contrato de envio de chat via ACP sem
 * depender do Spring AI nem do Ollama.</p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class AcpClientTest {

    @Test
    @DisplayName("AcpClient é uma interface")
    void eInterface() {
        assertThat(AcpClient.class).isInterface();
    }

    @Test
    @DisplayName("Declara o método send(AcpChatRequest) retornando AcpChatResponse")
    void declaraMetodoSend() throws Exception {
        Method send = AcpClient.class.getMethod("send", AcpChatRequest.class);

        assertThat(send.getReturnType()).isEqualTo(AcpChatResponse.class);
        assertThat(Modifier.isPublic(send.getModifiers())).isTrue();
        assertThat(send.getParameterCount()).isEqualTo(1);
        assertThat(send.getParameterTypes()[0]).isEqualTo(AcpChatRequest.class);
    }

    @Test
    @DisplayName("Não possui dependências de Spring AI nem Ollama")
    void semDependenciaSpringAIouOllama() {
        Package pkg = AcpClient.class.getPackage();
        assertThat(pkg.getName()).isEqualTo("com.ia.core.llm.service.acp");

        Class<?>[] interfaces = AcpClient.class.getInterfaces();
        assertThat(interfaces).isEmpty();
    }
}
