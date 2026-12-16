package com.ia.core.llm.service.chat;

import com.ia.core.llm.service.acp.AcpClient;
import com.ia.core.llm.service.config.LlmConfigurationProvider;
import com.ia.core.llm.service.config.LlmModuleProperties;
import com.ia.core.llm.service.model.acp.AcpChatRequest;
import com.ia.core.llm.service.model.acp.AcpChatResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatcher;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários para {@link AcpCommunicator}.
 * <p>
 * Verifica que {@code AcpCommunicator} é um bean Spring {@link Component}
 * que delega o envio de requisições ao {@link AcpClient}, sem dependência
 * do Spring AI nem do Ollama.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AcpCommunicator
 * @see AcpClient
 * @see LlmConfigurationProvider
 * @see LlmModuleProperties
 */
@ExtendWith(MockitoExtension.class)
class AcpCommunicatorTest {

    @Mock
    private AcpClient acpClient;

    @Mock
    private LlmConfigurationProvider llmConfigurationProvider;

    @InjectMocks
    private AcpCommunicator communicator;

    @Test
    @DisplayName("deve delegar envio de requisição para AcpClient")
    void send_delegaParaAcpClient() {
        // Given
        AcpChatRequest request = AcpChatRequest.builder()
            .texto("Qual é a capital do Brasil?")
            .sessionId("sessao-teste-001")
            .modelo("llama3")
            .build();
        AcpChatResponse respostaEsperada = AcpChatResponse.builder()
            .resposta("A capital do Brasil é Brasília.")
            .sessionId("sessao-teste-001")
            .modelo("llama3")
            .tempoExecucao(1250L)
            .build();
        when(acpClient.send(any(AcpChatRequest.class))).thenReturn(respostaEsperada);

        // When
        AcpChatResponse resultado = communicator.send(request);

        // Then
        assertThat(resultado).isNotNull();
        assertThat(resultado.getResposta()).isEqualTo("A capital do Brasil é Brasília.");
        assertThat(resultado.getSessionId()).isEqualTo("sessao-teste-001");
        verify(acpClient).send(request);
    }

    @Test
    @DisplayName("sendChat deve construir AcpChatRequest com valores padrão do LlmModuleProperties e delegar")
    void sendChat_constroiRequestComValoresPadraoEDelega() {
        // Given
        LlmModuleProperties properties = new LlmModuleProperties();
        properties.setTemperature(0.7);
        properties.setMaxTokens(2048);
        when(llmConfigurationProvider.getLlmModuleProperties()).thenReturn(properties);
        AcpChatResponse respostaEsperada = AcpChatResponse.builder()
            .resposta("Resposta do agente")
            .sessionId("sid")
            .modelo("llama3")
            .tempoExecucao(100L)
            .build();
        when(acpClient.send(any(AcpChatRequest.class))).thenReturn(respostaEsperada);

        ArgumentMatcher<AcpChatRequest> requestMatcher = req ->
            "Olá".equals(req.getTexto())
                && "sid".equals(req.getSessionId())
                && "llama3".equals(req.getModelo())
                && req.getTemperatura() != null && req.getTemperatura() == 0.7
                && req.getMaxTokens() != null && req.getMaxTokens() == 2048;

        // When
        AcpChatResponse resultado = communicator.sendChat("Olá", "sid", "llama3", null, null);

        // Then
        assertThat(resultado).isNotNull();
        assertThat(resultado.getResposta()).isEqualTo("Resposta do agente");
        verify(acpClient).send(org.mockito.ArgumentMatchers.argThat(requestMatcher));
    }

    @Test
    @DisplayName("sendChat usa valores fornecidos quando temperatura e maxTokens informados")
    void sendChat_usaValoresFornecidos() {
        // Given — llmConfig não é consultado quando valores são informados explicitamente
        AcpChatResponse respostaEsperada = AcpChatResponse.builder()
            .resposta("Resposta")
            .sessionId("sid")
            .build();
        when(acpClient.send(any(AcpChatRequest.class))).thenReturn(respostaEsperada);

        ArgumentMatcher<AcpChatRequest> requestMatcher = req ->
            req.getTemperatura() != null && req.getTemperatura() == 0.3
                && req.getMaxTokens() != null && req.getMaxTokens() == 1024;

        // When
        communicator.sendChat("Olá", "sid", null, 0.3, 1024);

        // Then
        verify(acpClient).send(org.mockito.ArgumentMatchers.argThat(requestMatcher));
    }

    @Test
    @DisplayName("send com request null lança NullPointerException")
    void sendRequestNull() {
        // When / Then
        assertThatThrownBy(() -> communicator.send(null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("sendChat com texto null lança NullPointerException")
    void sendChatTextoNull() {
        // When / Then
        assertThatThrownBy(() -> communicator.sendChat(null, "sid", null, null, null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("sendChat com sessionId null lança NullPointerException")
    void sendChatSessionIdNull() {
        // When / Then
        assertThatThrownBy(() -> communicator.sendChat("texto", null, null, null, null))
            .isInstanceOf(NullPointerException.class);
    }
}
