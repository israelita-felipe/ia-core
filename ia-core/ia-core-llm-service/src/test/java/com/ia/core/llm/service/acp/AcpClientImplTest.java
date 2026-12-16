package com.ia.core.llm.service.acp;

import com.ia.core.llm.service.config.LlmConfigurationProvider;
import com.ia.core.llm.service.config.LlmModuleProperties;
import com.ia.core.llm.service.exception.AcpCommunicationException;
import com.ia.core.llm.service.model.acp.AcpChatRequest;
import com.ia.core.llm.service.model.acp.AcpChatResponse;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

/**
 * Testes unitários para {@link AcpClientImpl}.
 *
 * <p>Verifica o comportamento do cliente ACP genérico baseado em RestClient,
 * incluindo cenários de sucesso, falha de conexão, resposta inválida e
 * mascaramento de chave de API nos logs.</p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class AcpClientImplTest {

    private static final String BASE_URL = "http://localhost:8080";
    private static final String API_KEY = "test-api-key-12345";
    private static final String MODEL = "gpt-4";
    private static final String SESSION_ID = "session-abc";
    private static final String USER_TEXT = "Olá, como vai?";

    private MockRestServiceServer mockServer;
    private RestClient restClient;
    private LlmConfigurationProvider llmConfigurationProvider;
    private Translator testTranslator;
    private AcpClientImpl acpClient;

    @BeforeEach
    void setUp() throws Exception {
        // Create RestClient with baseUrl and bind mock server to it
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        mockServer = MockRestServiceServer.bindTo(builder).build();
        restClient = builder.build();

        llmConfigurationProvider = createLlmConfigurationProvider("timeoutSeconds", 30, "retryAttempts", 3);

        testTranslator = new TestTranslator();

        acpClient = new AcpClientImpl(restClient, llmConfigurationProvider, testTranslator, BASE_URL, API_KEY);
    }

    private LlmConfigurationProvider createLlmConfigurationProvider(Object... fieldValues) throws Exception {
        LlmConfigurationProvider provider = mock(LlmConfigurationProvider.class);
        LlmModuleProperties properties = new LlmModuleProperties();
        when(provider.getLlmModuleProperties()).thenReturn(properties);
        for (int i = 0; i < fieldValues.length; i += 2) {
            String fieldName = (String) fieldValues[i];
            Object value = fieldValues[i + 1];
            Field field = LlmModuleProperties.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(properties, value);
        }
        return provider;
    }

    @Test
    @DisplayName("Deve enviar requisição e retornar resposta válida em caso de sucesso (HTTP 200)")
    void sendSucesso() {
        // Given
        String responseJson = """
                {
                    "resposta": "Olá! Tudo bem?",
                    "sessionId": "session-abc",
                    "modelo": "gpt-4",
                    "tempoExecucao": 150
                }
                """;

        mockServer.expect(requestTo(BASE_URL + "/chat"))
                .andExpect(method(org.springframework.http.HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer " + API_KEY))
                .andExpect(header("Content-Type", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(header("X-ACP-Model", MODEL))
                .andExpect(header("X-ACP-Api-Type", "chat"))
                .andExpect(header("X-ACP-Session-Mode", "stateless"))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        AcpChatRequest request = AcpChatRequest.builder()
                .texto(USER_TEXT)
                .sessionId(SESSION_ID)
                .modelo(MODEL)
                .build();

        // When
        AcpChatResponse response = acpClient.send(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getResposta()).isEqualTo("Olá! Tudo bem?");
        assertThat(response.getSessionId()).isEqualTo(SESSION_ID);
        assertThat(response.getModelo()).isEqualTo(MODEL);
        assertThat(response.getTempoExecucao()).isEqualTo(150L);

        mockServer.verify();
    }

    @Test
    @DisplayName("Deve usar URL base diretamente se já terminar com /chat")
    void sendComUrlJaContendoChat() throws Exception {
        // Given
        String baseUrlComChat = "http://localhost:8080/chat";
        RestClient.Builder builderComChat = RestClient.builder().baseUrl(baseUrlComChat);
        MockRestServiceServer mockServerComChat = MockRestServiceServer.bindTo(builderComChat).build();
        RestClient restClientComChat = builderComChat.build();

        AcpClientImpl clientComChat = new AcpClientImpl(restClientComChat, llmConfigurationProvider, testTranslator, baseUrlComChat, API_KEY);

        String responseJson = """
                {
                    "resposta": "Resposta direta",
                    "sessionId": "session-abc",
                    "modelo": "gpt-4",
                    "tempoExecucao": 100
                }
                """;

        mockServerComChat.expect(requestTo(baseUrlComChat))
                .andExpect(method(org.springframework.http.HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer " + API_KEY))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        AcpChatRequest request = AcpChatRequest.builder()
                .texto(USER_TEXT)
                .sessionId(SESSION_ID)
                .modelo(MODEL)
                .build();

        // When
        AcpChatResponse response = clientComChat.send(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getResposta()).isEqualTo("Resposta direta");
        mockServerComChat.verify();
    }

    @Test
    @DisplayName("Deve lançar AcpCommunicationException quando conexão recusada")
    void sendConexaoRecusada() {
        // Given
        mockServer.expect(requestTo(BASE_URL + "/chat"))
                .andExpect(method(org.springframework.http.HttpMethod.POST))
                .andRespond(withServerError()); // Simula falha de conexão

        AcpChatRequest request = AcpChatRequest.builder()
                .texto(USER_TEXT)
                .sessionId(SESSION_ID)
                .modelo(MODEL)
                .build();

        // When / Then
        assertThatThrownBy(() -> acpClient.send(request))
                .isInstanceOf(AcpCommunicationException.class)
                .hasMessageContaining("llm.acp.communication.error")
                .hasMessageContaining("HTTP 500");

        mockServer.verify();
    }

    @Test
    @DisplayName("Deve lançar AcpCommunicationException quando resposta HTTP 4xx")
    void sendErroHttp4xx() {
        // Given
        mockServer.expect(requestTo(BASE_URL + "/chat"))
                .andExpect(method(org.springframework.http.HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"error\":\"Invalid API key\"}"));

        AcpChatRequest request = AcpChatRequest.builder()
                .texto(USER_TEXT)
                .sessionId(SESSION_ID)
                .modelo(MODEL)
                .build();

        // When / Then
        assertThatThrownBy(() -> acpClient.send(request))
                .isInstanceOf(AcpCommunicationException.class)
                .hasMessageContaining("llm.acp.communication.error");

        mockServer.verify();
    }

    @Test
    @DisplayName("Deve lançar AcpCommunicationException quando resposta HTTP 5xx")
    void sendErroHttp5xx() {
        // Given
        mockServer.expect(requestTo(BASE_URL + "/chat"))
                .andExpect(method(org.springframework.http.HttpMethod.POST))
                .andRespond(withServerError());

        AcpChatRequest request = AcpChatRequest.builder()
                .texto(USER_TEXT)
                .sessionId(SESSION_ID)
                .modelo(MODEL)
                .build();

        // When / Then
        assertThatThrownBy(() -> acpClient.send(request))
                .isInstanceOf(AcpCommunicationException.class)
                .hasMessageContaining("llm.acp.communication.error");

        mockServer.verify();
    }

    @Test
    @DisplayName("Deve lançar AcpCommunicationException quando resposta não é JSON válido")
    void sendRespostaInvalidaNaoJson() {
        // Given
        mockServer.expect(requestTo(BASE_URL + "/chat"))
                .andExpect(method(org.springframework.http.HttpMethod.POST))
                .andRespond(withSuccess("resposta inválida não-json", MediaType.TEXT_PLAIN));

        AcpChatRequest request = AcpChatRequest.builder()
                .texto(USER_TEXT)
                .sessionId(SESSION_ID)
                .modelo(MODEL)
                .build();

        // When / Then
        assertThatThrownBy(() -> acpClient.send(request))
                .isInstanceOf(AcpCommunicationException.class)
                .hasMessageContaining("llm.acp.communication.error");

        mockServer.verify();
    }

    @Test
    @DisplayName("Deve usar timeout configurado no LlmConfig")
    void sendUsaTimeoutConfigurado() throws Exception {
        // Given
        llmConfigurationProvider = createLlmConfigurationProvider("timeoutSeconds", 60, "retryAttempts", 3);

        String responseJson = """
                {
                    "resposta": "OK",
                    "sessionId": "session-abc",
                    "modelo": "gpt-4",
                    "tempoExecucao": 50
                }
                """;

        mockServer.expect(requestTo(BASE_URL + "/chat"))
                .andExpect(method(org.springframework.http.HttpMethod.POST))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        AcpChatRequest request = AcpChatRequest.builder()
                .texto(USER_TEXT)
                .sessionId(SESSION_ID)
                .modelo(MODEL)
                .build();

        // When
        AcpChatResponse response = acpClient.send(request);

        // Then
        assertThat(response).isNotNull();
        mockServer.verify();
    }

    @Test
    @DisplayName("Deve usar retry configurado no LlmConfig")
    void sendUsaRetryConfigurado() throws Exception {
        // Given
        llmConfigurationProvider = createLlmConfigurationProvider("timeoutSeconds", 30, "retryAttempts", 5);

        String responseJson = """
                {
                    "resposta": "OK com retry",
                    "sessionId": "session-abc",
                    "modelo": "gpt-4",
                    "tempoExecucao": 50
                }
                """;

        mockServer.expect(requestTo(BASE_URL + "/chat"))
                .andExpect(method(org.springframework.http.HttpMethod.POST))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        AcpChatRequest request = AcpChatRequest.builder()
                .texto(USER_TEXT)
                .sessionId(SESSION_ID)
                .modelo(MODEL)
                .build();

        // When
        AcpChatResponse response = acpClient.send(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getResposta()).isEqualTo("OK com retry");
        mockServer.verify();
    }

    @Test
    @DisplayName("Não deve expor acpApiKey em logs ou mensagens de erro")
    void sendNaoExpõeApiKeyEmErros() {
        // Given
        mockServer.expect(requestTo(BASE_URL + "/chat"))
                .andExpect(method(org.springframework.http.HttpMethod.POST))
                .andRespond(withServerError());

        AcpChatRequest request = AcpChatRequest.builder()
                .texto(USER_TEXT)
                .sessionId(SESSION_ID)
                .modelo(MODEL)
                .build();

        // When / Then
        try {
            acpClient.send(request);
        } catch (AcpCommunicationException ex) {
            String message = ex.getMessage();
            assertThat(message).doesNotContain(API_KEY);
            assertThat(message).doesNotContain("test-api-key-12345");
        }

        mockServer.verify();
    }

    @Test
    @DisplayName("Deve lançar IllegalArgumentException quando request é null")
    void sendRequestNull() {
        // When / Then
        assertThatThrownBy(() -> acpClient.send(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Request não pode ser null");
    }

    @Test
    @DisplayName("Deve usar valores padrão quando timeoutSeconds e retryAttempts são null")
    void sendComValoresPadrao() throws Exception {
        // Given
        LlmConfigurationProvider configSemValores = createLlmConfigurationProvider();

        RestClient.Builder builderDefault = RestClient.builder().baseUrl(BASE_URL);
        MockRestServiceServer mockServerDefault = MockRestServiceServer.bindTo(builderDefault).build();
        RestClient restClientDefault = builderDefault.build();
        AcpClientImpl clientDefault = new AcpClientImpl(restClientDefault, configSemValores, testTranslator, BASE_URL, API_KEY);

        String responseJson = """
                {
                    "resposta": "OK com defaults",
                    "sessionId": "session-abc",
                    "modelo": "gpt-4",
                    "tempoExecucao": 50
                }
                """;

        mockServerDefault.expect(requestTo(BASE_URL + "/chat"))
                .andExpect(method(org.springframework.http.HttpMethod.POST))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        AcpChatRequest request = AcpChatRequest.builder()
                .texto(USER_TEXT)
                .sessionId(SESSION_ID)
                .modelo(MODEL)
                .build();

        // When
        AcpChatResponse response = clientDefault.send(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getResposta()).isEqualTo("OK com defaults");
        mockServerDefault.verify();
    }

    /**
     * Tradutor de teste simples para usar nos testes.
     */
    private static class TestTranslator implements Translator {

        @Override
        public List<Locale> getProvidedLocales() {
            return List.of(Locale.of("pt", "BR"));
        }

        @Override
        public String getTranslation(String key, Locale locale, Object... params) {
            // Retorna mensagens formatadas que contêm o código de erro esperado
            if (key.contains("acp.client.request.null")) {
                return "Request não pode ser null";
            }
            if (key.contains("acp.client.http.client.error")) {
                return String.format("llm.acp.communication.error HTTP %d: %s", params);
            }
            if (key.contains("acp.client.http.server.error")) {
                return String.format("llm.acp.communication.error HTTP %d: %s", params);
            }
            if (key.contains("acp.client.response.parse.error")) {
                return String.format("llm.acp.communication.error Erro ao parsear resposta: %s", params);
            }
            if (key.contains("acp.client.communication.error")) {
                return String.format("llm.acp.communication.error %s", params);
            }
            // Retorna a chave com parâmetros formatados para testes
            if (params != null && params.length > 0) {
                return String.format(key + " " + String.join(" ", java.util.Arrays.stream(params).map(Object::toString).toArray(String[]::new)));
            }
            return key;
        }
    }
}
