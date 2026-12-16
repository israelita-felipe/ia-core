package com.ia.core.llm.service.acp;

import com.ia.core.llm.service.config.LlmConfigurationProvider;
import com.ia.core.llm.service.exception.AcpCommunicationException;
import com.ia.core.llm.service.model.acp.AcpChatRequest;
import com.ia.core.llm.service.model.acp.AcpChatResponse;
import com.ia.core.service.translator.Translator;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;

/**
 * Implementação do cliente ACP (Agent Communication Protocol) baseada em {@link RestClient}
 * do Spring Boot.
 * <p>
 * Esta classe fornece comunicação HTTP síncrona com agentes via protocolo ACP,
 * utilizando configurações centralizadas em {@link LlmConfigurationProvider} para timeout, retry
 * e outros parâmetros de conexão.
 * </p>
 *
 * <p><b>Características principais:</b></p>
 * <ul>
 *   <li>Usa {@link RestClient} (não Spring AI nem Ollama) para desacoplamento de provedores</li>
 *   <li>Injeta {@link LlmConfigurationProvider} para configurações de timeout e retry</li>
 *   <li>Mascaramento automático da API Key em logs e mensagens de erro</li>
 *   <li>Serialização JSON via Jackson (padrão do Spring Boot)</li>
 *   <li>Tratamento padronizado de erros via {@link AcpCommunicationException}</li>
 * </ul>
 *
 * <p><b>Exemplo de configuração YAML:</b></p>
 * <pre>
 * ia-core:
 *   llm:
 *     timeoutSeconds: 30
 *     retryAttempts: 3
 * </pre>
 *
 * <p><b>Exemplo de uso:</b></p>
 * <pre>{@code
 *   RestClient restClient = RestClient.builder()
 *       .baseUrl("http://agente-acp:8080")
 *       .build();
 *
 *   AcpClient client = new AcpClientImpl(restClient, llmConfigurationProvider,
 *       "http://agente-acp:8080", "minha-api-key");
 *
 *   AcpChatRequest request = AcpChatRequest.builder()
 *       .texto("Olá!")
 *       .sessionId("sessao-123")
 *       .modelo("gpt-4")
 *       .build();
 *
 *   AcpChatResponse response = client.send(request);
 * }</pre>
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AcpClient
 * @see AcpChatRequest
 * @see AcpChatResponse
 * @see AcpCommunicationException
 * @see LlmConfigurationProvider
 */
public class AcpClientImpl implements AcpClient {

    private static final Logger log = LoggerFactory.getLogger(AcpClientImpl.class);

    private static final String CHAT_ENDPOINT = "/chat";
    private static final String HEADER_AUTHORIZATION = "Authorization";
    private static final String HEADER_CONTENT_TYPE = "Content-Type";
    private static final String HEADER_ACP_MODEL = "X-ACP-Model";
    private static final String HEADER_ACP_API_TYPE = "X-ACP-Api-Type";
    private static final String HEADER_ACP_SESSION_MODE = "X-ACP-Session-Mode";

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String API_TYPE_CHAT = "chat";
    private static final String SESSION_MODE_STATELESS = "stateless";

    private static final int DEFAULT_TIMEOUT_SECONDS = 30;
    private static final int DEFAULT_RETRY_ATTEMPTS = 3;

    private static final String MASKED_API_KEY = "****";

    private final RestClient restClient;
    private final LlmConfigurationProvider llmConfigurationProvider;
    private final Translator translator;
    private final String baseUrl;
    private final String apiKey;
    private final ObjectMapper objectMapper;

    /**
     * Constrói uma nova instância de AcpClientImpl.
     *
     * @param restClient  cliente REST configurado com URL base; não pode ser {@code null}
     * @param llmConfigurationProvider provedor de configuração do módulo LLM (timeout, retry); não pode ser {@code null}
     * @param translator  tradutor para mensagens de erro; não pode ser {@code null}
     * @param baseUrl     URL base do agente ACP; não pode ser {@code null} ou vazio
     * @param apiKey      chave de API para autenticação; pode ser {@code null} ou vazio quando o ACP não usa autenticação
     * @throws IllegalArgumentException se qualquer parâmetro obrigatório for {@code null}
     */
    public AcpClientImpl(RestClient restClient, LlmConfigurationProvider llmConfigurationProvider, Translator translator,
                         String baseUrl, String apiKey) {
        if (restClient == null) {
            throw new IllegalArgumentException("restClient não pode ser null");
        }
        if (llmConfigurationProvider == null) {
            throw new IllegalArgumentException("llmConfigurationProvider não pode ser null");
        }
        if (translator == null) {
            throw new IllegalArgumentException("translator não pode ser null");
        }
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("baseUrl não pode ser null ou vazio");
        }
        if (apiKey == null) {
            throw new IllegalArgumentException("apiKey não pode ser null");
        }

        this.restClient = restClient;
        this.llmConfigurationProvider = llmConfigurationProvider;
        this.translator = translator;
        this.baseUrl = baseUrl.endsWith(CHAT_ENDPOINT) ? baseUrl : baseUrl + CHAT_ENDPOINT;
        this.apiKey = apiKey;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public AcpChatResponse send(AcpChatRequest request) {
        if (request == null) {
            throw new IllegalArgumentException(translator.getTranslation("acp.client.request.null"));
        }

        log.debug("Enviando requisição ACP para {}: sessionId={}, modelo={}",
                maskUrl(baseUrl), request.getSessionId(), request.getModelo());

        try {
            return restClient.post()
                    .uri(baseUrl)
                    .header(HEADER_AUTHORIZATION, BEARER_PREFIX + apiKey)
                    .header(HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .header(HEADER_ACP_MODEL, request.getModelo() != null ? request.getModelo() : "")
                    .header(HEADER_ACP_API_TYPE, API_TYPE_CHAT)
                    .header(HEADER_ACP_SESSION_MODE, SESSION_MODE_STATELESS)
                    .body(request)
                    .exchange((req, res) -> {
                        HttpStatus status = HttpStatus.valueOf(res.getStatusCode().value());

                        // Ler o corpo da resposta
                        String responseBody = res.getBody() != null
                                ? new String(res.getBody().readAllBytes())
                                : "";

                        // Verificar erros HTTP 4xx/5xx
                        if (status.is4xxClientError()) {
                            throw new AcpCommunicationException(
                                    AcpCommunicationException.ERROR_CODE,
                                    translator.getTranslation("acp.client.http.client.error",
                                            res.getStatusCode().value(), responseBody));
                        }
                        if (status.is5xxServerError()) {
                            throw new AcpCommunicationException(
                                    AcpCommunicationException.ERROR_CODE,
                                    translator.getTranslation("acp.client.http.server.error",
                                            res.getStatusCode().value(), responseBody));
                        }

                        // Tentar parsear JSON
                        try {
                            AcpChatResponse response = objectMapper.readValue(responseBody, AcpChatResponse.class);

                            log.debug("Resposta ACP recebida: sessionId={}, modelo={}, tempoExecucao={}ms",
                                    response.getSessionId(), response.getModelo(), response.getTempoExecucao());

                            return response;
                        } catch (Exception ex) {
                            log.error("Erro ao parsear resposta ACP como JSON: {}", maskApiKey(responseBody));
                            throw new AcpCommunicationException(
                                    AcpCommunicationException.ERROR_CODE,
                                    translator.getTranslation("acp.client.response.parse.error",
                                            maskApiKey(ex.getMessage())),
                                    ex);
                        }
                    });

        } catch (RestClientException ex) {
            log.error("Erro de comunicação com agente ACP: {}", maskApiKey(ex.getMessage()));
            throw new AcpCommunicationException(
                    AcpCommunicationException.ERROR_CODE,
                    translator.getTranslation("acp.client.communication.error", maskApiKey(ex.getMessage())),
                    ex);
        }
    }

    /**
     * Mascara a chave de API em uma string para logging seguro.
     *
     * @param input string que pode conter a API key
     * @return string com a API key substituída por asteriscos
     */
    private String maskApiKey(String input) {
        if (input == null || apiKey == null) {
            return input;
        }
        return input.replace(apiKey, MASKED_API_KEY);
    }

    /**
     * Mascara a URL removendo a chave de API se presente.
     *
     * @param url URL a ser mascarada
     * @return URL mascarada
     */
    private String maskUrl(String url) {
        if (url == null || apiKey == null) {
            return url;
        }
        return url.replace(apiKey, MASKED_API_KEY);
    }

    /**
     * Obtém o timeout configurado em segundos.
     *
     * @return timeout em segundos (padrão: 30)
     */
    private int getTimeoutSeconds() {
        return llmConfigurationProvider.getLlmModuleProperties().getTimeoutSeconds() != null
            ? llmConfigurationProvider.getLlmModuleProperties().getTimeoutSeconds()
            : DEFAULT_TIMEOUT_SECONDS;
    }

    /**
     * Obtém o número de tentativas de retry configurado.
     *
     * @return número de tentativas de retry (padrão: 3)
     */
    private int getRetryAttempts() {
        return llmConfigurationProvider.getLlmModuleProperties().getRetryAttempts() != null
            ? llmConfigurationProvider.getLlmModuleProperties().getRetryAttempts()
            : DEFAULT_RETRY_ATTEMPTS;
    }
}
