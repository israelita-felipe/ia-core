package com.ia.core.llm.service.acp;

import com.agentclientprotocol.sdk.client.AcpSyncClient;
import com.agentclientprotocol.sdk.client.transport.StreamableHttpAcpClientTransport;
import com.agentclientprotocol.sdk.json.AcpJsonMapper;
import com.agentclientprotocol.sdk.spec.AcpClientTransport;
import com.agentclientprotocol.sdk.spec.AcpSchema;
import com.ia.core.llm.service.config.LlmConfigurationProvider;
import com.ia.core.llm.service.exception.AcpCommunicationException;
import com.ia.core.llm.service.model.acp.AcpChatRequest;
import com.ia.core.llm.service.model.acp.AcpChatResponse;
import com.ia.core.service.translator.Translator;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.net.http.HttpClient;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementação do {@link AcpClient} sobre o SDK Java oficial do Agent Client
 * Protocol ({@code com.agentclientprotocol:acp-core}).
 * <p>
 * Usa o transporte Streamable HTTP e mantém, por sessão de chat, o cliente ACP e
 * o identificador de sessão do protocolo. As mensagens do agente chegam por
 * notificações {@code session/update} ({@link AcpSchema.AgentMessageChunk}) e são
 * acumuladas para compor a resposta.
 * <p>
 * O token do provider é obtido do ambiente ({@code ACP_API_KEY}) por quem cria o
 * cliente; ele nunca é gravado no repositório.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AcpClient
 * @see com.agentclientprotocol.sdk.client.AcpClient
 */
@Slf4j
public class AcpSdkClient implements AcpClient {

  private final LlmConfigurationProvider configurationProvider;
  private final Translator translator;
  private final String baseUrl;
  private final String apiKey;
  private final AcpClientTransport transport;

  private final Map<String, AcpSyncClient> clients = new ConcurrentHashMap<>();
  private final Map<String, String> acpSessions = new ConcurrentHashMap<>();
  private final Map<String, StringBuilder> respostas = new ConcurrentHashMap<>();

  /**
   * @param configurationProvider provedor de configuração do módulo LLM
   * @param translator            tradutor de mensagens
   * @param baseUrl               URL base do endpoint ACP
   * @param apiKey                token do provider (pode ser vazio quando não houver autenticação)
   */
  public AcpSdkClient(LlmConfigurationProvider configurationProvider, Translator translator,
                      String baseUrl, String apiKey) {
    this(configurationProvider, translator, baseUrl, apiKey, null);
  }

  /**
   * Construtor que permite injetar o transporte ACP (usado em testes com
   * transporte em memória).
   *
   * @param configurationProvider provedor de configuração do módulo LLM
   * @param translator            tradutor de mensagens
   * @param baseUrl               URL base do endpoint ACP
   * @param apiKey                token do provider
   * @param transport             transporte ACP (ou {@code null} para Streamable HTTP)
   */
  public AcpSdkClient(LlmConfigurationProvider configurationProvider, Translator translator,
                      String baseUrl, String apiKey, AcpClientTransport transport) {
    this.configurationProvider = Objects.requireNonNull(configurationProvider,
        "configurationProvider não pode ser null");
    this.translator = Objects.requireNonNull(translator, "translator não pode ser null");
    this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl não pode ser null");
    this.apiKey = apiKey != null ? apiKey : "";
    this.transport = transport;
  }

  /**
   * Construtor para testes com transporte ACP em memória.
   *
   * @param configurationProvider provedor de configuração do módulo LLM
   * @param translator            tradutor de mensagens
   * @param transport             transporte ACP
   */
  public AcpSdkClient(LlmConfigurationProvider configurationProvider, Translator translator,
                      AcpClientTransport transport) {
    this(configurationProvider, translator, "in-memory", "", transport);
  }

  @Override
  public AcpChatResponse send(AcpChatRequest request) {
    Objects.requireNonNull(request, "request não pode ser null");
    try {
      AcpSyncClient client = clients.computeIfAbsent(request.getSessionId(), this::createClient);
      String acpSession = acpSessions.computeIfAbsent(request.getSessionId(),
          id -> client.newSession(new AcpSchema.NewSessionRequest(
              System.getProperty("user.dir"), mcpServers())).sessionId());
      respostas.put(request.getSessionId(), new StringBuilder());
      AcpSchema.PromptResponse response = client.prompt(promptRequest(acpSession, request));
      if (response.stopReason() == AcpSchema.StopReason.REFUSAL) {
        throw new AcpCommunicationException("ACP_REFUSAL",
            translator.getTranslation("acp.client.refusal"));
      }
      return AcpChatResponse.builder()
          .sessionId(request.getSessionId())
          .resposta(respostas.getOrDefault(request.getSessionId(),
              new StringBuilder()).toString())
          .build();
    } catch (AcpCommunicationException e) {
      throw e;
    } catch (RuntimeException e) {
      log.error("Falha na comunicação ACP via SDK: {}", e.getMessage(), e);
      throw new AcpCommunicationException("ACP_COMMUNICATION_ERROR",
          "Falha na comunicação ACP: " + e.getMessage(), e);
    }
  }

  /**
   * Monta a requisição de prompt incluindo skills/tools em {@code _meta}
   * (extensão ACP) quando informadas.
   *
   * @param acpSession sessão ACP
   * @param request    requisição do projeto
   * @return requisição de prompt do SDK
   */
  private AcpSchema.PromptRequest promptRequest(String acpSession, AcpChatRequest request) {
    Map<String, Object> meta = new HashMap<>();
    if (request.getSkills() != null && !request.getSkills().isEmpty()) {
      meta.put(AcpChatRequest.CAMPOS.SKILLS, request.getSkills());
    }
    if (request.getTools() != null && !request.getTools().isEmpty()) {
      meta.put(AcpChatRequest.CAMPOS.TOOLS, request.getTools());
    }
    return meta.isEmpty()
        ? AcpSchema.PromptRequest.text(acpSession, request.getTexto())
        : new AcpSchema.PromptRequest(acpSession,
            List.of(new AcpSchema.TextContent(request.getTexto())), meta);
  }

  /**
   * Converte os endpoints MCP configurados em servidores MCP da sessão ACP.
   *
   * @return servidores MCP a disponibilizar ao agente
   */
  private List<AcpSchema.McpServer> mcpServers() {
    List<AcpSchema.McpServer> servers = new ArrayList<>();
    if (configurationProvider.getLlmModuleProperties() == null) {
      return servers;
    }
    List<String> endpoints = configurationProvider.getLlmModuleProperties().getMcpEndpoints();
    if (endpoints == null) {
      return servers;
    }
    int indice = 0;
    for (String endpoint : endpoints) {
      if (endpoint != null && !endpoint.isBlank()) {
        indice++;
        servers.add(new AcpSchema.McpServerHttp("mcp-" + indice, endpoint, List.of()));
      }
    }
    return servers;
  }

  /**
   * Cria (e inicializa) o cliente ACP do SDK para uma sessão de chat.
   *
   * @param sessionId identificador da sessão de chat
   * @return cliente ACP inicializado
   */
  private AcpSyncClient createClient(String sessionId) {
    AcpClientTransport used = transport != null
        ? transport
        : new StreamableHttpAcpClientTransport(URI.create(baseUrl),
            AcpJsonMapper.createDefault(), HttpClient.newHttpClient());
    AcpSyncClient client = com.agentclientprotocol.sdk.client.AcpClient.sync(used)
        .sessionUpdateHandler(notification -> capturar(sessionId, notification))
        .build();
    AcpSchema.InitializeResponse init = client.initialize();
    autenticar(client, init);
    log.info("Cliente ACP SDK inicializado: sessionId={}, baseUrl={}", sessionId, baseUrl);
    return client;
  }

  /**
   * Autentica no agente quando ele anuncia um método de autenticação do tipo
   * agente e há token configurado. O token vai nos parâmetros do método ACP,
   * nunca em log.
   *
   * @param client cliente ACP inicializado
   * @param init   resposta do initialize com os métodos de autenticação
   */
  private void autenticar(AcpSyncClient client, AcpSchema.InitializeResponse init) {
    if (apiKey.isBlank() || init.authMethods() == null) {
      return;
    }
    init.authMethods().stream()
        .filter(method -> method instanceof AcpSchema.AuthMethodAgent)
        .findFirst()
        .ifPresent(method -> {
          client.authenticate(new AcpSchema.AuthenticateRequest(method.id(),
              Map.of("apiKey", apiKey)));
          log.info("Autenticação ACP realizada com o método {}", method.id());
        });
  }

  /**
   * Acumula o texto enviado pelo agente em notificações de atualização.
   *
   * @param sessionId    sessão de chat
   * @param notification notificação do protocolo
   */
  private void capturar(String sessionId, AcpSchema.SessionNotification notification) {
    if (notification.update() instanceof AcpSchema.AgentMessageChunk chunk
        && chunk.content() instanceof AcpSchema.TextContent text) {
      respostas.computeIfAbsent(sessionId, id -> new StringBuilder()).append(text.text());
    }
  }

  /**
   * Encerra os clientes ACP abertos.
   */
  public void close() {
    clients.values().forEach(AcpSyncClient::close);
    clients.clear();
    acpSessions.clear();
  }

  /**
   * @return provedor de configuração usado pelo cliente
   */
  public LlmConfigurationProvider getConfigurationProvider() {
    return configurationProvider;
  }

  /**
   * @return token configurado (nunca é logado)
   */
  public String getApiKey() {
    return apiKey;
  }
}
